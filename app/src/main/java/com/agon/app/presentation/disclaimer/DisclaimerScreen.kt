package com.agon.app.presentation.disclaimer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.agon.app.data.report.PdfReportExporter
import com.agon.app.presentation.components.HackerSubCard
import com.agon.app.presentation.theme.HackerPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisclaimerScreen() {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Ethical use") }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HackerSubCard(Modifier.fillMaxWidth()) {
                Text(
                    text = PdfReportExporter.DISCLAIMER_TEXT,
                    style = MaterialTheme.typography.bodySmall,
                    color = HackerPrimary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(14.dp),
                )
            }
            Text(
                "You must only use these tools on systems you own or are explicitly permitted to test. " +
                    "Unlawful access is a crime in most jurisdictions. This app may simulate data when a feature is restricted on-device.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
