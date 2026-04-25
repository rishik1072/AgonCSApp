package com.agon.app.presentation.packet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agon.app.data.packet.SimulatedPacketStream
import com.agon.app.domain.model.SimulatedPacket
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PacketMonitorUiState(
    val isRunning: Boolean = false,
    val packets: List<SimulatedPacket> = emptyList(),
)

class PacketMonitorViewModel : ViewModel() {
    private var job: Job? = null
    private val _state = MutableStateFlow(PacketMonitorUiState())
    val state: StateFlow<PacketMonitorUiState> = _state.asStateFlow()

    fun start() {
        if (_state.value.isRunning) return
        job = viewModelScope.launch {
            _state.update { it.copy(isRunning = true) }
            while (isActive) {
                delay((80..400).random().toLong())
                val p = SimulatedPacketStream.next()
                _state.update { s -> s.copy(packets = listOf(p) + s.packets.take(100)) }
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
        _state.update { it.copy(isRunning = false) }
    }

    override fun onCleared() {
        super.onCleared()
        stop()
    }
}
