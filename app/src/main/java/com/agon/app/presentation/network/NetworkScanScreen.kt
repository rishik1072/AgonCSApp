package com.agon.app.presentation.network

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agon.app.domain.model.NetworkHost
import com.agon.app.presentation.components.GlowPrimaryButton
import com.agon.app.presentation.components.HackerSubCard
import com.agon.app.presentation.theme.HackerPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkScanScreen() {
    val vm: NetworkScanViewModel = viewModel { NetworkScanViewModel() }
    val ui by vm.state.collectAsState()
    var showInfo by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Network scanner") },
                actions = {
                    IconButton(onClick = { showInfo = !showInfo }) {
                        Icon(Icons.Filled.Info, null)
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                if (showInfo) {
                    Text(
                        text = "Discovers hosts on your /24 and probes TCP 21, 22, 80, 443. " +
                            "On Android, ICMP is often limited—fallback data may be shown. Authorized networks only.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }
            item {
                ui.summary?.errorMessage?.let { msg ->
                    HackerSubCard(Modifier.fillMaxWidth()) {
                        Text(
                            text = "Note: $msg",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
            item {
                Column(Modifier.padding(4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = ui.summary?.let { "Target: ${it.subnet} · simulated: ${it.usedSimulation}" }
                            ?: "No scan yet. Tap Run scan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = HackerPrimary,
                    )
                    GlowPrimaryButton(
                        text = if (ui.isLoading) "Scanning…" else "Run scan",
                        onClick = { vm.runScan() },
                        enabled = !ui.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (ui.isLoading) {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = HackerPrimary,
                        )
                    }
                }
            }
            items(ui.summary?.hosts.orEmpty(), key = { it.ip }) { h -> HostRow(h) }
        }
    }
}

@Composable
private fun HostRow(host: NetworkHost) {
    HackerSubCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val status = if (host.status == NetworkHost.HostStatus.Up) "UP" else "DOWN"
            Text(text = "${host.ip}  ·  $status", color = HackerPrimary)
            Text(
                text = "MAC: ${host.mac}  ·  sim=${host.simulated}",
                style = MaterialTheme.typography.labelSmall,
            )
            if (host.openPorts.isNotEmpty()) {
                Text(
                    text = "Open: ${host.openPorts.joinToString()}",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}
