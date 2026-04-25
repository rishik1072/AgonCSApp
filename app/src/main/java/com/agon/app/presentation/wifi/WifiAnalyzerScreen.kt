package com.agon.app.presentation.wifi

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agon.app.domain.model.VulnerabilityHint
import com.agon.app.presentation.components.HackerSubCard
import com.agon.app.presentation.theme.HackerPrimary
import com.agon.app.presentation.theme.HackerRed
import com.agon.app.presentation.theme.HackerYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WifiAnalyzerScreen() {
    val app = LocalContext.current.applicationContext as Application
    val vm: WifiAnalyzerViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(app),
    )
    val ui by vm.state.collectAsState()
    LaunchedEffect(Unit) { vm.refresh() }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wi‑Fi analyzer") },
                actions = {
                    IconButton(onClick = { vm.refresh() }, enabled = !ui.isLoading) {
                        Icon(Icons.Filled.Refresh, "Refresh", tint = HackerPrimary)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (ui.isLoading) {
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = HackerPrimary)
            }
            if (ui.needsLocation) {
                HackerSubCard(Modifier.fillMaxWidth()) {
                    Text(
                        text = "On Android 10+, viewing SSID can require location permission. " +
                            "Grant location for full detail; otherwise label may be hidden.",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
            val info = ui.info
            if (info == null) {
                Text("Loading…", color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                HackerSubCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("SSID: ${info.ssid}", color = HackerPrimary)
                        Text("BSSID: ${info.bssid}", style = MaterialTheme.typography.labelSmall)
                        Text("IP: ${info.ipAddress}  |  Gateway: ${info.gateway}")
                        Text("Signal: ${info.signalDbm} dBm  |  sim=${info.isSimulated}")
                        info.linkSpeedMbps?.let { Text("Link speed: $it Mbps", style = MaterialTheme.typography.labelSmall) }
                        info.frequencyMhz?.let { Text("Freq: $it MHz", style = MaterialTheme.typography.labelSmall) }
                    }
                }
                HackerSubCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        val c = when (info.hint.level) {
                            VulnerabilityHint.RiskLevel.Low -> HackerPrimary
                            VulnerabilityHint.RiskLevel.Medium -> HackerYellow
                            VulnerabilityHint.RiskLevel.High -> HackerRed
                        }
                        Text("Vulnerability hint [${info.hint.level}]", color = c)
                        Text(info.hint.title, style = MaterialTheme.typography.bodySmall, color = c)
                        Text(info.hint.detail, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
