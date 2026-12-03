package com.example.aquaintel.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aquaintel.data.model.HealthMetricData
import com.example.aquaintel.data.model.User
import com.example.aquaintel.navigation.Screen
import com.example.aquaintel.ui.components.AppBottomNav
import com.example.aquaintel.ui.components.MetricTile
import com.example.aquaintel.ui.components.SectionHeader
import com.example.aquaintel.ui.components.TopBarWithBack
import com.example.aquaintel.ui.theme.*

@Composable
fun HomeScreen(user: User, onNavigate: (Screen) -> Unit, onBack: () -> Unit) {
    val metrics = listOf(
        HealthMetricData(
            "Heart Rate",
            user.heartRate.ifBlank { "72" },
            "bpm",
            Icons.Rounded.Favorite,
            CardPink,
            listOf(0.5f, 0.65f, 0.55f, 0.72f, 0.68f, 0.8f, 0.72f)
        ),
        HealthMetricData("Blood Pressure", user.bloodPressure.ifBlank { "121/80" }, "mmHg", Icons.Rounded.MonitorHeart, CardYellow, listOf(0.62f, 0.65f, 0.7f, 0.6f, 0.68f, 0.72f, 0.7f)),
        HealthMetricData("Oxygen Level", user.oxygenLevel.ifBlank { "98" }, "%", Icons.Rounded.Air, CardBlue, listOf(0.9f, 0.92f, 0.95f, 0.93f, 0.97f, 0.97f, 0.98f)),
        HealthMetricData("Calories", "1,840", "kcal", Icons.Rounded.LocalFireDepartment, CardGreen, listOf(0.4f, 0.5f, 0.6f, 0.55f, 0.7f, 0.65f, 0.75f))
    )

    val screens = listOf(
        Triple(Icons.Rounded.MonitorHeart, "Blood Pressure", Screen.BloodPressure),
        Triple(Icons.Rounded.Favorite, "Heart Rate", Screen.HeartRate),
        Triple(Icons.Rounded.Bedtime, "Sleep", Screen.Sleep),
        Triple(Icons.Rounded.Restaurant, "Nutrition", Screen.Nutrition),
        Triple(Icons.Rounded.DirectionsRun, "Activity", Screen.Activity),
        Triple(Icons.Rounded.BarChart, "Reports", Screen.Report)
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { TopBarWithBack("Health Hub", onBack) },
        bottomBar = {
            AppBottomNav(
                selectedIndex = 1,
                onDashboard = { onNavigate(Screen.Dashboard) },
                onHealth = {},
                onChat = { onNavigate(Screen.Chat) },
                onReport = { onNavigate(Screen.Report) },
                onProfile = { onNavigate(Screen.Profile) }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(screens) { (icon, label, dest) ->
                        Column(
                            Modifier
                                .width(84.dp)
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                                .border(1.dp, CreamDark, RoundedCornerShape(16.dp))
                                .clickable { onNavigate(dest) }
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(icon, contentDescription = label, tint = LeafGreen, modifier = Modifier.size(24.dp))
                            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            item {
                SectionHeader(
                    "All Health Metrics",
                    Modifier.fillMaxWidth(),
                    "See All"
                ) { onNavigate(Screen.Home) }
            }

            items(metrics.chunked(2)) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { m ->
                        MetricTile(m, Modifier.weight(1f)) {
                            onNavigate(
                                when (m.title) {
                                    "Heart Rate" -> Screen.HeartRate
                                    "Blood Pressure" -> Screen.BloodPressure
                                    "Sleep" -> Screen.Sleep
                                    else -> Screen.BloodPressure
                                }
                            )
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
