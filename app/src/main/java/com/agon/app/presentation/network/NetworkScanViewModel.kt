package com.agon.app.presentation.network

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agon.app.data.network.LocalNetworkScanner
import com.agon.app.data.report.ReportAggregator
import com.agon.app.domain.model.NetworkScanSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NetworkScanUiState(
    val isLoading: Boolean = false,
    val summary: NetworkScanSummary? = null,
    val error: String? = null,
)

class NetworkScanViewModel(
    private val scanner: LocalNetworkScanner = LocalNetworkScanner(),
) : ViewModel() {
    private val _state = MutableStateFlow(NetworkScanUiState())
    val state: StateFlow<NetworkScanUiState> = _state.asStateFlow()

    fun runScan() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val result = scanner.scanLocalSubnet()
                ReportAggregator.lastNetwork = result
                _state.update { it.copy(isLoading = false, summary = result) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.message,
                    )
                }
            }
        }
    }
}
