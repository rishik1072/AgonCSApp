package com.agon.app.presentation.education

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.agon.app.presentation.theme.HackerPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EducationScreen(topic: String) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Learn · $topic") }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                "Ethical hacking basics",
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = HackerPrimary,
                    fontWeight = FontWeight.Bold,
                ),
            )
            section(
                "What is ethical hacking?",
                "Authorized testing to find weaknesses using the same techniques as adversaries, " +
                    "with permission, scope, and safe reporting.",
            )
            section(
                "Recon & scanning",
                "Network and port scans should only be run on assets in scope. Many environments block ICMP; " +
                    "always interpret results in context and avoid noisy scans on shared infrastructure.",
            )
            section(
                "Practical takeaways",
                "Harden services: patch, least privilege, HTTPS, CSP, and prepared SQL statements. " +
                    "Record findings professionally for the asset owner.",
            )
        }
    }
}

@Composable
private fun section(title: String, body: String) {
    Text(title, color = HackerPrimary, style = MaterialTheme.typography.titleSmall)
    Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
}
