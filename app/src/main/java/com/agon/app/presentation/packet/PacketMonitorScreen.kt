package com.agon.app.presentation.packet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agon.app.domain.model.SimulatedPacket
import com.agon.app.presentation.components.GlowPrimaryButton
import com.agon.app.presentation.components.HackerSubCard
import com.agon.app.presentation.theme.HackerPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PacketMonitorScreen() {
    val vm: PacketMonitorViewModel = viewModel { PacketMonitorViewModel() }
    val ui by vm.state.collectAsState()
    Scaffold(
        topBar = { TopAppBar(title = { Text("Packet monitor (simulated)") }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp),
        ) {
            Text(
                "Live list is generated locally for training (no real capture).",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    if (ui.isRunning) "Stream: on" else "Stream: off",
                    color = if (ui.isRunning) HackerPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            GlowPrimaryButton(
                text = if (ui.isRunning) "Stop" else "Start stream",
                onClick = {
                    if (ui.isRunning) vm.stop() else vm.start()
                },
                enabled = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxSize()) {
                items(ui.packets) { p -> PacketLine(p) }
            }
        }
    }
}

@Composable
private fun PacketLine(p: SimulatedPacket) {
    val dir = if (p.direction == SimulatedPacket.Direction.In) "IN " else "OUT"
    HackerSubCard(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "[$dir] ${p.time}  ${p.sourceIp} → ${p.destIp}",
                    style = MaterialTheme.typography.labelSmall,
                )
                Text(
                    p.info,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "${p.protocol} · ${p.length}B",
                color = HackerPrimary,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}
