package com.agon.app.presentation.report

import android.app.Application
import android.content.Intent
import androidx.core.app.ShareCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.agon.app.data.report.PdfReportExporter
import com.agon.app.data.report.ReportAggregator
import com.agon.app.domain.model.SecurityReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class ReportUiState(
    val isExporting: Boolean = false,
    val lastPdf: File? = null,
    val message: String? = null,
    val preview: SecurityReport? = null,
)

class ReportViewModel(app: Application) : AndroidViewModel(app) {
    private val exporter = PdfReportExporter(app.applicationContext)

    private val _state = MutableStateFlow(ReportUiState())
    val state: StateFlow<ReportUiState> = _state.asStateFlow()

    init {
        refreshPreview()
    }

    fun refreshPreview() {
        _state.update { it.copy(preview = ReportAggregator.buildCurrentReport(), message = null) }
    }

    fun exportPdf() {
        viewModelScope.launch {
            _state.update { it.copy(isExporting = true, message = null) }
            try {
                val report = ReportAggregator.buildCurrentReport()
                _state.update { it.copy(preview = report) }
                val file = exporter.exportToCache(report)
                _state.update { it.copy(isExporting = false, lastPdf = file, message = "PDF ready") }
            } catch (e: Exception) {
                _state.update { it.copy(isExporting = false, message = e.message) }
            }
        }
    }

    fun shareLastPdf() {
        val app = getApplication<Application>()
        val file = _state.value.lastPdf ?: return
        val uri = FileProvider.getUriForFile(
            app,
            "${app.packageName}.fileprovider",
            file,
        )
        val i = ShareCompat.IntentBuilder(app)
            .setType("application/pdf")
            .setStream(uri)
            .setChooserTitle("Share security report")
            .intent
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        app.startActivity(Intent.createChooser(i, "Share report").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
