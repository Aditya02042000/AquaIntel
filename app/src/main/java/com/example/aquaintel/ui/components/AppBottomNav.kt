package com.example.aquaintel.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aquaintel.ui.theme.ForestGreen
import com.example.aquaintel.ui.theme.GrayLight
import com.example.aquaintel.ui.theme.MintGreen

@Composable
fun AppBottomNav(
    selectedIndex: Int,
    onDashboard: () -> Unit = {},
    onHistory: () -> Unit = {},
    onAddSample: () -> Unit = {},
    onChat: () -> Unit = {},
    onReport: () -> Unit = {},
    onProfile: () -> Unit = {}
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 8.dp) {
        listOf(
            Triple(Icons.Default.Home, "Dashboard", 0),
            Triple(Icons.AutoMirrored.Filled.List, "Samples", 1),
            Triple(Icons.Default.AddCircle, "New Log", 2),
            Triple(Icons.Default.AutoAwesome, "AI Advisor", 3),
            Triple(Icons.Default.Person, "Profile", 4)
        ).forEach { (icon, label, index) ->
            NavigationBarItem(
                selected = selectedIndex == index,
                onClick = {
                    when (index) {
                        0 -> onDashboard()
                        1 -> onHistory()
                        2 -> onAddSample()
                        3 -> onChat()
                        4 -> onProfile()
                    }
                },
                icon = { Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp)) },
                label = { Text(label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ForestGreen,
                    selectedTextColor = ForestGreen,
                    unselectedIconColor = GrayLight,
                    unselectedTextColor = GrayLight,
                    indicatorColor = MintGreen
                )
            )
        }
    }
}
