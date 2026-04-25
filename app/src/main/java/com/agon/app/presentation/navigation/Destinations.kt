package com.agon.app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
) {
    data object Dashboard : BottomDestination("dash", "Home", Icons.Filled.Dashboard)
    data object Network : BottomDestination("net", "Net", Icons.Filled.NetworkCheck)
    data object Wifi : BottomDestination("wifi", "Wi‑Fi", Icons.Filled.Wifi)
    data object Terminal : BottomDestination("term", "Term", Icons.Filled.Terminal)
    data object Report : BottomDestination("report", "Report", Icons.Filled.PictureAsPdf)

    companion object {
        val items = listOf(Dashboard, Network, Wifi, Terminal, Report)
    }
}

object ExtraRoutes {
    const val VULN = "vuln"
    const val PACKET = "packet"
    const val CHAT = "chat"
    const val EDU = "education"
    const val DISCLAIMER = "disclaimer"
}
