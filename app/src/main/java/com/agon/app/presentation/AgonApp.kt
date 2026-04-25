package com.agon.app.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.agon.app.data.prefs.AppPreferences
import com.agon.app.data.report.PdfReportExporter
import com.agon.app.presentation.chat.ChatScreen
import com.agon.app.presentation.components.GlowPrimaryButton
import com.agon.app.presentation.dashboard.DashboardScreen
import com.agon.app.presentation.disclaimer.DisclaimerScreen
import com.agon.app.presentation.education.EducationScreen
import com.agon.app.presentation.navigation.BottomDestination
import com.agon.app.presentation.navigation.ExtraRoutes
import com.agon.app.presentation.network.NetworkScanScreen
import com.agon.app.presentation.packet.PacketMonitorScreen
import com.agon.app.presentation.report.ReportScreen
import com.agon.app.presentation.terminal.TerminalScreen
import com.agon.app.presentation.theme.HackerBackground
import com.agon.app.presentation.theme.HackerPrimary
import com.agon.app.presentation.wifi.WifiAnalyzerScreen
import com.agon.app.presentation.vuln.VulnScreen
import kotlinx.coroutines.launch

@Composable
fun AgonApp() {
    val context = LocalContext.current
    val prefs = remember { AppPreferences(context) }
    val scope = rememberCoroutineScope()
    val accepted by prefs.disclaimerAccepted.collectAsState(initial = false)
    if (!accepted) {
        FirstRunDisclaimer(
            onAccept = { scope.launch { prefs.setDisclaimerAccepted(true) } },
        )
        return
    }
    val nav = rememberNavController()
    val backEntry by nav.currentBackStackEntryAsState()
    val dest = backEntry?.destination
    val bottomRoutes = BottomDestination.items.map { it.route }.toSet()
    val showBar = dest?.route in bottomRoutes
    Scaffold(
        containerColor = HackerBackground,
        bottomBar = {
            if (!showBar) return@Scaffold
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                BottomDestination.items.forEach { item ->
                    val selected = dest?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            nav.navigate(item.route) {
                                popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { androidx.compose.material3.Icon(item.icon, item.label) },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = HackerPrimary,
                            selectedTextColor = HackerPrimary,
                            indicatorColor = HackerBackground.copy(0.5f),
                        ),
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = nav,
            startDestination = BottomDestination.Dashboard.route,
            modifier = Modifier
                .fillMaxSize()
                .background(HackerBackground)
                .padding(padding),
        ) {
            composable(BottomDestination.Dashboard.route) { DashboardScreen(nav) }
            composable(BottomDestination.Network.route) { NetworkScanScreen() }
            composable(BottomDestination.Wifi.route) { WifiAnalyzerScreen() }
            composable(BottomDestination.Terminal.route) { TerminalScreen() }
            composable(BottomDestination.Report.route) { ReportScreen() }
            composable(ExtraRoutes.VULN) { VulnScreen() }
            composable(ExtraRoutes.PACKET) { PacketMonitorScreen() }
            composable(ExtraRoutes.CHAT) { ChatScreen() }
            composable(ExtraRoutes.DISCLAIMER) { DisclaimerScreen() }
            composable(
                route = "education/{topic}",
                arguments = listOf(
                    navArgument("topic") {
                        type = NavType.StringType
                        defaultValue = "basics"
                    },
                ),
            ) { e ->
                val t = e.arguments?.getString("topic") ?: "basics"
                EducationScreen(t)
            }
        }
    }
}

@Composable
private fun FirstRunDisclaimer(
    onAccept: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HackerBackground)
            .padding(24.dp),
    ) {
        Text(
            "Welcome to AGON (CyberLearn)",
            style = MaterialTheme.typography.titleLarge,
            color = HackerPrimary,
        )
        Text(
            PdfReportExporter.DISCLAIMER_TEXT,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .weight(1f, fill = true)
                .padding(vertical = 16.dp),
        )
        GlowPrimaryButton(
            "I understand — continue",
            onClick = onAccept,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
