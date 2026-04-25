package com.agon.app.presentation.chat

import androidx.lifecycle.ViewModel
import com.agon.app.data.ai.MockCyberAssistant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ChatMessage(
    val fromUser: Boolean,
    val text: String,
)

data class ChatUiState(
    val input: String = "",
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            fromUser = false,
            text = "Ask about XSS, SQLi, Wi‑Fi, ports, or ethical testing. (Offline mock; no data leaves the device.)",
        ),
    ),
)

class ChatViewModel(
    private val assistant: MockCyberAssistant = MockCyberAssistant(),
) : ViewModel() {
    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    fun onInput(s: String) = _state.update { it.copy(input = s) }

    fun send() {
        val q = _state.value.input.trim()
        if (q.isEmpty()) return
        _state.update {
            it.copy(
                input = "",
                messages = it.messages + ChatMessage(true, q),
            )
        }
        val reply = assistant.respond(q)
        _state.update { it.copy(messages = it.messages + ChatMessage(false, reply)) }
    }
}
