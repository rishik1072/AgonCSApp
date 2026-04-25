package com.agon.app.presentation.wifi

import android.app.Application
import android.content.Context
import androidx.core.content.ContextCompat
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.agon.app.data.report.ReportAggregator
import com.agon.app.data.wifi.WifiInfoReader
import com.agon.app.domain.model.WifiNetworkInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WifiUiState(
    val isLoading: Boolean = false,
    val info: WifiNetworkInfo? = null,
    val needsLocation: Boolean = false,
)

class WifiAnalyzerViewModel(app: Application) : AndroidViewModel(app) {
    private val reader = WifiInfoReader(app.applicationContext)

    private val _state = MutableStateFlow(WifiUiState())
    val state: StateFlow<WifiUiState> = _state.asStateFlow()

    fun refresh() {
        val ctx: Context = getApplication()
        val hasWifi = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_WIFI_STATE) ==
            PackageManager.PERMISSION_GRANTED
        val hasLoc = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        _state.update {
            it.copy(
                needsLocation = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasLoc,
            )
        }
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val info = reader.readOrSimulate(
                    hasLocationPermission = hasLoc,
                    hasWifiStatePermission = hasWifi,
                )
                ReportAggregator.lastWifi = info
                _state.update { it.copy(isLoading = false, info = info) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}
