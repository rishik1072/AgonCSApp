package com.agon.app.presentation.chat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.agon.app.presentation.components.GlowPrimaryButton
import com.agon.app.presentation.components.HackerSubCard
import com.agon.app.presentation.theme.HackerPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen() {
    val vm: ChatViewModel = viewModel { ChatViewModel() }
    val ui by vm.state.collectAsState()
    Scaffold(
        topBar = { TopAppBar(title = { Text("AI assistant (mock / offline)") }) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(12.dp),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                ui.messages.forEach { m ->
                    HackerSubCard(Modifier.fillMaxWidth()) {
                        Text(
                            text = (if (m.fromUser) "You: " else "Assistant: ") + m.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (m.fromUser) MaterialTheme.colorScheme.onSurface
                            else HackerPrimary,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }
            OutlinedTextField(
                value = ui.input,
                onValueChange = { vm.onInput(it) },
                label = { Text("Ask a cybersecurity question") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                textStyle = MaterialTheme.typography.bodySmall,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = HackerPrimary,
                    focusedLabelColor = HackerPrimary,
                ),
            )
            GlowPrimaryButton("Send", onClick = { vm.send() }, modifier = Modifier.fillMaxWidth())
        }
    }
}
