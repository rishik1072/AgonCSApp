package com.agon.app.presentation.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.agon.app.presentation.components.HackerPanel
import com.agon.app.presentation.navigation.BottomDestination
import com.agon.app.presentation.navigation.ExtraRoutes
import com.agon.app.presentation.theme.HackerPrimary

@Composable
fun DashboardScreen(nav: NavController) {
    val tiles = listOf(
        ToolTile("Network Scanner", Icons.Filled.Security, "module_network", BottomDestination.Network.route),
        ToolTile("WiFi Analyzer", Icons.Filled.Insights, "module_wifi", BottomDestination.Wifi.route),
        ToolTile("Vulnerability Scanner", Icons.Filled.Campaign, "module_vuln", ExtraRoutes.VULN),
        ToolTile("Packet Monitor", Icons.Filled.Analytics, "module_packet", ExtraRoutes.PACKET),
        ToolTile("Terminal", Icons.Filled.Terminal, "module_term", BottomDestination.Terminal.route),
        ToolTile("AI Assistant", Icons.Filled.SmartToy, "module_ai", ExtraRoutes.CHAT),
        ToolTile("Education", Icons.Filled.School, "module_edu", "${ExtraRoutes.EDU}/basics"),
        ToolTile("Ethics & disclaimer", Icons.Filled.VerifiedUser, "module_dis", ExtraRoutes.DISCLAIMER),
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            text = "AGON // Ops deck",
            style = MaterialTheme.typography.displayLarge,
            color = HackerPrimary,
        )
        Text(
            text = "Tools run locally; dangerous actions stay simulated. Authorized testing only.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp),
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            items(tiles, key = { it.contentDesc }) { t ->
                HackerPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clickable { nav.navigate(t.route) },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Icon(
                            imageVector = t.icon,
                            contentDescription = t.contentDesc,
                            tint = HackerPrimary,
                        )
                        Text(
                            text = t.label,
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }
            }
        }
    }
}

private data class ToolTile(
    val label: String,
    val icon: ImageVector,
    val contentDesc: String,
    val route: String,
)
