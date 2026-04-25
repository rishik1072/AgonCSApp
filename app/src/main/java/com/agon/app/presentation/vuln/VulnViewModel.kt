package com.agon.app.presentation.vuln

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agon.app.data.report.ReportAggregator
import com.agon.app.data.vuln.EduVulnerabilityAnalyzer
import com.agon.app.domain.model.VulnerabilityScanResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VulnUiState(
    val isLoading: Boolean = false,
    val url: String = "https://example.com",
    val result: VulnerabilityScanResult? = null,
    val error: String? = null,
)

class VulnViewModel(
    private val analyzer: EduVulnerabilityAnalyzer = EduVulnerabilityAnalyzer(),
) : ViewModel() {
    private val _state = MutableStateFlow(VulnUiState())
    val state: StateFlow<VulnUiState> = _state.asStateFlow()

    fun onUrlChange(s: String) = _state.update { it.copy(url = s) }

    fun scan() {
        val url = _state.value.url.trim()
        if (url.isEmpty()) {
            _state.update { it.copy(error = "Enter a target URL (lab / authorized only).") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, result = null) }
            try {
                val r = analyzer.analyze(url)
                ReportAggregator.lastVulns = r
                _state.update { it.copy(isLoading = false, result = r) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
}
