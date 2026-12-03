package com.example.aquaintel.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aquaintel.data.model.HealthMetricData
import com.example.aquaintel.data.model.User
import com.example.aquaintel.navigation.Screen
import com.example.aquaintel.ui.components.AppBottomNav
import com.example.aquaintel.ui.components.MiniSparkline
import com.example.aquaintel.ui.components.SectionHeader
import com.example.aquaintel.ui.theme.*

@Composable
fun DashboardScreen(user: User, onNavigate: (Screen) -> Unit, onLogout: () -> Unit) {
    val metrics = listOf(
        HealthMetricData(
            "Heart Rate",
            user.heartRate,
            "bpm",
            Icons.Rounded.Favorite,
            CardPink,
            listOf(0.5f, 0.65f, 0.55f, 0.72f, 0.68f, 0.8f, 0.72f)
        ),
        HealthMetricData("Blood Pressure", user.bloodPressure, "mmHg", Icons.Rounded.MonitorHeart, CardYellow, listOf(0.62f, 0.65f, 0.7f, 0.6f, 0.68f, 0.72f, 0.7f)),
        HealthMetricData("Oxygen Level", user.oxygenLevel, "%", Icons.Rounded.Air, CardBlue, listOf(0.9f, 0.92f, 0.95f, 0.93f, 0.97f, 0.97f, 0.98f)),
        HealthMetricData("Sleep", user.sleepHours, "hrs", Icons.Rounded.Bedtime, CardGreen, listOf(0.52f, 0.82f, 0.22f, 0.70f, 0.65f, 0.55f, 0.64f))
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AppBottomNav(
                selectedIndex = 0,
                onDashboard = {},
                onHealth = { onNavigate(Screen.Home) },
                onChat = { onNavigate(Screen.Chat) },
                onReport = { onNavigate(Screen.Report) },
                onProfile = { onNavigate(Screen.Profile) }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                Box(
                    Modifier.fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(ForestGreen, LeafGreen)))
                        .padding(horizontal = 22.dp, vertical = 28.dp)
                ) {
                    Column {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Top) {
                            Column {
                                Text("Good Morning,", fontSize = 14.sp, color = White.copy(0.75f))
                                val displayName = if (user.name.isNotBlank()) user.name.split(" ")[0] else "User"
                                Text(displayName, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = White)
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Star, null, Modifier.size(14.dp), tint = GoldYellow)
                                    Text(
                                        if (user.isPro) "Pro Member" else "Free Member",
                                        fontSize = 12.sp, color = White.copy(0.85f)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val userInitial = (user.name.trim().firstOrNull() ?: 'U').toString()
                                Box(Modifier.size(38.dp).background(White.copy(0.2f), CircleShape).clickable { onNavigate(Screen.Profile) }, Alignment.Center) {
                                    Text(userInitial, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = White)
                                }
                                Box(Modifier.size(38.dp).background(White.copy(0.2f), CircleShape).clickable { onLogout() }, Alignment.Center) {
                                    Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        Row(
                            Modifier.fillMaxWidth()
                                .background(White.copy(0.15f), RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            Arrangement.SpaceBetween, Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Health Score", fontSize = 13.sp, color = White.copy(0.8f))
                                Text("${user.healthScore}", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = White)
                                Text("Above Average", fontSize = 11.sp, color = GoldYellow, fontWeight = FontWeight.Medium)
                            }
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp)) {
                                var animScore by remember { mutableFloatStateOf(0f) }
                                LaunchedEffect(user.healthScore) { animScore = user.healthScore / 100f }
                                val sc by animateFloatAsState(animScore, tween(1400, easing = FastOutSlowInEasing), label = "sc")
                                Canvas(Modifier.fillMaxSize()) {
                                    val sw = 6.dp.toPx(); val ins = sw / 2
                                    val sz = Size(size.width - sw, size.height - sw)
                                    drawArc(White.copy(0.25f), -90f, 360f, false, Offset(ins, ins), sz, style = Stroke(sw, cap = StrokeCap.Round))
                                    drawArc(GoldYellow, -90f, sc * 360f, false, Offset(ins, ins), sz, style = Stroke(sw, cap = StrokeCap.Round))
                                }
                                Text("${(sc * 100).toInt()}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = White)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(20.dp))
                SectionHeader(
                    "Today's Summary",
                    Modifier.padding(horizontal = 22.dp),
                    "See All"
                ) { onNavigate(Screen.Home) }
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        listOf(
                            Triple(Icons.Rounded.LocalFireDepartment, "1,840 kcal", "Burned"),
                            Triple(Icons.Rounded.DirectionsWalk, "8,240", "Steps"),
                            Triple(Icons.Rounded.WaterDrop, "2.1L", "Water"),
                            Triple(Icons.Rounded.SelfImprovement, "35 min", "Active"),
                            Triple(Icons.Rounded.Favorite, user.heartRate, "Resting HR")
                        )
                    ) { (icon, val_, lab) ->
                        Card(
                            Modifier.width(104.dp), RoundedCornerShape(16.dp),
                            CardDefaults.cardColors(MaterialTheme.colorScheme.surface), CardDefaults.cardElevation(1.dp)
                        ) {
                            Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(icon, contentDescription = lab, tint = LeafGreen, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(val_, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
                                Text(lab, fontSize = 10.sp, color = GrayLight, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(20.dp))
                SectionHeader(
                    "Quick Actions",
                    Modifier.padding(horizontal = 22.dp),
                    "See All"
                ) { onNavigate(Screen.Home) }
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        listOf(
                            Triple(Icons.Rounded.MonitorHeart, "BP Check", Screen.BloodPressure),
                            Triple(Icons.Rounded.Favorite, "Heart Rate", Screen.HeartRate),
                            Triple(Icons.Rounded.Bedtime, "Sleep", Screen.Sleep),
                            Triple(Icons.Rounded.Restaurant, "Nutrition", Screen.Nutrition),
                            Triple(Icons.Rounded.DirectionsRun, "Activity", Screen.Activity),
                            Triple(Icons.Rounded.BarChart, "Report", Screen.Report),
                            Triple(Icons.Rounded.UploadFile, "Upload", Screen.ReportUpload)
                        )
                    ) { (icon, label, dest) ->
                        Box(
                            Modifier
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
                                .border(1.dp, CreamDark, RoundedCornerShape(14.dp))
                                .clickable { onNavigate(dest) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(icon, contentDescription = label, tint = LeafGreen, modifier = Modifier.size(16.dp))
                                Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(20.dp))
                SectionHeader("Health Metrics", Modifier.padding(horizontal = 22.dp), "See All") { onNavigate(Screen.Home) }
                Spacer(Modifier.height(10.dp))
            }
            items(metrics.chunked(2)) { row ->
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    row.forEach { m ->
                        val metricDest = when (m.title) {
                            "Heart Rate" -> Screen.HeartRate
                            "Blood Pressure" -> Screen.BloodPressure
                            "Sleep" -> Screen.Sleep
                            else -> Screen.Home
                        }
                        Card(
                            Modifier.weight(1f).clickable { onNavigate(metricDest) },
                            RoundedCornerShape(18.dp), CardDefaults.cardColors(m.cardColor), CardDefaults.cardElevation(0.dp)
                        ) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(m.icon, contentDescription = m.title, tint = ForestGreen, modifier = Modifier.size(16.dp))
                                    Text(m.title, fontSize = 11.sp, color = GrayMid, maxLines = 1)
                                }

                                MiniSparkline(m.trend, Modifier.fillMaxWidth().height(30.dp))
                                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(m.value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Charcoal)
                                    Text(m.unit, fontSize = 10.sp, color = GrayMid, modifier = Modifier.padding(bottom = 2.dp))
                                }
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                SectionHeader("Recent Activity", Modifier.padding(horizontal = 22.dp), "View All") { onNavigate(Screen.Activity) }
                Spacer(Modifier.height(10.dp))
                Column(
                    Modifier.padding(horizontal = 22.dp).clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surface)
                ) {
                    listOf(
                        Triple(Icons.Rounded.DirectionsRun, "Morning Run" to "30 min - 320 kcal", LeafGreen),
                        Triple(Icons.Rounded.SelfImprovement, "Yoga Session" to "45 min - 180 kcal", SageGreen),
                        Triple(Icons.Rounded.DirectionsWalk, "Evening Walk" to "20 min - 120 kcal", SoftOrange)
                    ).forEachIndexed { i, (icon, info, col) ->
                        Row(
                            Modifier.fillMaxWidth().padding(16.dp),
                            Arrangement.SpaceBetween, Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(40.dp).background(col.copy(0.15f), CircleShape), Alignment.Center) {
                                    Icon(icon, contentDescription = info.first, tint = col, modifier = Modifier.size(20.dp))
                                }
                                Column {
                                    Text(info.first, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                    Text(info.second, fontSize = 11.sp, color = GrayMid)
                                }
                            }
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GrayLight, modifier = Modifier.size(18.dp))
                        }
                        if (i < 2) HorizontalDivider(color = MaterialTheme.colorScheme.background, modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }

            item {
                Spacer(Modifier.height(18.dp))
                SectionHeader("Sleep Overview", Modifier.padding(horizontal = 22.dp), "See All") { onNavigate(Screen.Sleep) }
                Spacer(Modifier.height(10.dp))
                Card(
                    Modifier.padding(horizontal = 22.dp).fillMaxWidth().clickable { onNavigate(Screen.Sleep) },
                    RoundedCornerShape(20.dp), CardDefaults.cardColors(MintGreen), CardDefaults.cardElevation(0.dp)
                ) {
                    Row(Modifier.padding(18.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                        Box(
                            Modifier.size(52.dp).background(ForestGreen.copy(0.12f), CircleShape),
                            Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Bedtime, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(28.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text("${user.sleepHours}h avg this week", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ForestGreen)
                            Text("Health metrics analyzed by AI", fontSize = 12.sp, color = ForestGreen.copy(0.75f))
                            Spacer(Modifier.height(6.dp))
                            Text("Tap to view AI suggestions", fontSize = 11.sp, color = LeafGreen, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(18.dp))
                Card(
                    Modifier.padding(horizontal = 22.dp).fillMaxWidth().clickable { onNavigate(Screen.Chat) },
                    RoundedCornerShape(20.dp), CardDefaults.cardColors(ForestGreen), CardDefaults.cardElevation(4.dp)
                ) {
                    Row(Modifier.padding(20.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                        Box(
                            Modifier.size(48.dp).background(White.copy(0.18f), CircleShape),
                            Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = White, modifier = Modifier.size(26.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text("AI Health Assistant", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = White)
                            Text("Ask anything about your vitals", fontSize = 12.sp, color = White.copy(0.75f))
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = White, modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
