package com.agon.app.data.report

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.agon.app.domain.model.NetworkHost
import com.agon.app.domain.model.SecurityReport
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class PdfReportExporter(private val appContext: Context) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)

    fun exportToCache(report: SecurityReport): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        var page = doc.startPage(pageInfo)
        var canvas = page.canvas
        var y = 48f
        val margin = 48f
        val width = pageInfo.pageWidth - margin * 2
        val titlePaint = Paint().apply {
            textSize = 16f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            textSize = 9f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }
        val lineHeight = 12f

        fun drawLine(text: String) {
            if (y > pageInfo.pageHeight - 64f) {
                doc.finishPage(page)
                val p2 = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, doc.pages.size + 1).create())
                page = p2
                canvas = p2.canvas
                y = 48f
            }
            var remaining = text
            while (remaining.isNotEmpty()) {
                val count = bodyPaint.breakText(remaining, true, width, null)
                if (count <= 0) break
                val line = remaining.take(count)
                canvas.drawText(line, margin, y, bodyPaint)
                y += lineHeight
                remaining = remaining.drop(count)
                if (y > pageInfo.pageHeight - 64f) {
                    doc.finishPage(page)
                    val p2 = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, doc.pages.size + 1).create())
                    page = p2
                    canvas = p2.canvas
                    y = 48f
                }
            }
        }

        fun section(title: String) {
            y += 8f
            canvas.drawText(title, margin, y, titlePaint)
            y += 20f
        }

        canvas.drawText("AGON / CyberLearn – Security report", margin, y, titlePaint)
        y += 24f
        drawLine("Generated: ${dateFormat.format(Date(report.timestampMs))}")
        drawLine("Report ID: ${report.id}")
        drawLine("Overall risk: ${report.riskLabel()} (${report.riskScore}/100)")

        section("Network")
        val net = report.networkScan
        if (net == null) {
            drawLine("No network scan data captured yet. Run a scan on the Network screen.")
        } else {
            drawLine("Subnet: ${net.subnet} | Simulation: ${net.usedSimulation}")
            net.errorMessage?.let { drawLine("Note: $it") }
            net.hosts.forEach { h: NetworkHost ->
                val ports = h.openPorts.joinToString()
                val sim = if (h.simulated) " [simulated]" else ""
                val status = if (h.status == NetworkHost.HostStatus.Up) "UP" else "DOWN"
                drawLine("${h.ip} $status MAC ${h.mac} Open: $ports$sim")
            }
        }

        section("Wi‑Fi / link")
        val w = report.wifi
        if (w == null) {
            drawLine("No Wi‑Fi analysis captured. Open the WiFi Analyzer and refresh.")
        } else {
            drawLine("SSID: ${w.ssid}  BSSID: ${w.bssid}  (simulation=${w.isSimulated})")
            drawLine("IP: ${w.ipAddress}  Gateway: ${w.gateway}  RSSI: ${w.signalDbm} dBm")
            drawLine("Hint: ${w.hint.title} [${w.hint.level}] — ${w.hint.detail}")
        }

        section("Vulnerabilities (educational / simulated)")
        val v = report.vulnerabilities
        if (v == null) {
            drawLine("No vulnerability analysis captured. Run the scanner with a test URL.")
        } else {
            drawLine("Target: ${v.targetUrl}")
            v.findings.forEach { f ->
                drawLine("- ${f.type} [${f.riskLevel}] Payload example: ${f.testPayload}")
                drawLine("  ${f.explanation}")
                drawLine("  Prevention: ${f.prevention}")
            }
        }

        section("Disclaimer")
        drawLine(DISCLAIMER_TEXT)

        doc.finishPage(page)
        val out = File(appContext.cacheDir, "agon_security_report_${report.timestampMs}.pdf")
        FileOutputStream(out).use { outStream ->
            doc.writeTo(outStream)
        }
        doc.close()
        return out
    }

    companion object {
        const val DISCLAIMER_TEXT =
            "This application is for education and authorized security testing only. " +
                "Do not use against systems without written permission. Simulated and UI-only data may be included."
    }
}
