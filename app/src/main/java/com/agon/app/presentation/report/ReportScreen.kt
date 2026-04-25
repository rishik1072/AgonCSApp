package com.agon.app.presentation.report

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agon.app.presentation.components.GlowPrimaryButton
import com.agon.app.presentation.components.HackerSubCard
import com.agon.app.presentation.theme.HackerPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen() {
    val app = LocalContext.current.applicationContext as Application
    val vm: ReportViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(app),
    )
    val ui by vm.state.collectAsState()
    val report = ui.preview
    Scaffold(
        topBar = { TopAppBar(title = { Text("Security report") }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                "Aggregates the latest in-app results (Network, Wi‑Fi, Vuln). Export a PDF to share in lab write-ups.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (report != null) {
                HackerSubCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Risk: ${report.riskLabel()} (${report.riskScore}/100)", color = HackerPrimary)
                        Text("Report ID: ${report.id}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            ui.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            GlowPrimaryButton(
                text = if (ui.isExporting) "Exporting…" else "Build & export PDF",
                onClick = { vm.exportPdf() },
                enabled = !ui.isExporting,
                modifier = Modifier.fillMaxWidth(),
            )
            GlowPrimaryButton(
                text = "Share last PDF",
                onClick = { vm.shareLastPdf() },
                enabled = ui.lastPdf != null,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
