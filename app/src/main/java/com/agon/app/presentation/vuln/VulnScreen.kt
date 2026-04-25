package com.agon.app.presentation.vuln

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agon.app.domain.model.VulnerabilityFinding
import com.agon.app.presentation.components.GlowPrimaryButton
import com.agon.app.presentation.components.HackerSubCard
import com.agon.app.presentation.theme.HackerPrimary
import com.agon.app.presentation.theme.HackerRed
import com.agon.app.presentation.theme.HackerYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VulnScreen() {
    val vm: VulnViewModel = viewModel { VulnViewModel() }
    val ui by vm.state.collectAsState()
    Scaffold(
        topBar = { TopAppBar(title = { Text("Vulnerability scanner (educational)") }) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                OutlinedTextField(
                    value = ui.url,
                    onValueChange = { vm.onUrlChange(it) },
                    label = { Text("Target URL (lab / authorized only)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodySmall,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HackerPrimary,
                        focusedLabelColor = HackerPrimary,
                        cursorColor = HackerPrimary,
                    ),
                    enabled = !ui.isLoading,
                )
            }
            item {
                ui.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
            item {
                GlowPrimaryButton(
                    text = if (ui.isLoading) "Analyzing…" else "Start scan (offline mock)",
                    onClick = { vm.scan() },
                    enabled = !ui.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (ui.isLoading) {
                item {
                    LinearProgressIndicator(Modifier.fillMaxWidth(), color = HackerPrimary)
                }
            }
            item {
                Text(
                    "Safe mode: heuristics on the URL; test payloads: ' OR 1=1 -- and <script>…",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            items(ui.result?.findings.orEmpty(), key = { it.id }) { f ->
                VulnRow(f)
            }
        }
    }
}

@Composable
private fun VulnRow(f: VulnerabilityFinding) {
    val c = when (f.riskLevel) {
        VulnerabilityFinding.RiskLevel.High -> HackerRed
        VulnerabilityFinding.RiskLevel.Medium -> HackerYellow
        VulnerabilityFinding.RiskLevel.Low -> HackerPrimary
    }
    HackerSubCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "${f.type}  ·  ${f.riskLevel}",
                color = c,
                style = MaterialTheme.typography.titleSmall,
            )
            Text("Payload: ${f.testPayload}", style = MaterialTheme.typography.labelSmall, color = c)
            Text(f.explanation, style = MaterialTheme.typography.bodySmall)
            Text("Prevention: ${f.prevention}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
