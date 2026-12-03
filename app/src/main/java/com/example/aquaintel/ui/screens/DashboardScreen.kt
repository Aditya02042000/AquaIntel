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
import androidx.compose.material.icons.filled.Add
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
import com.example.aquaintel.data.model.User
import com.example.aquaintel.data.model.WaterSample
import com.example.aquaintel.navigation.Screen
import com.example.aquaintel.ui.components.AddSampleDialog
import com.example.aquaintel.ui.components.AppBottomNav
import com.example.aquaintel.ui.components.SampleRow
import com.example.aquaintel.ui.components.SectionHeader
import com.example.aquaintel.ui.theme.*

@Composable
fun DashboardScreen(
    user: User,
    samples: List<WaterSample>,
    onNavigate: (Screen) -> Unit,
    onAddSample: (source: String, ph: String, turb: String, tds: String, temp: String, doVal: String, notes: String) -> Unit,
    onDeleteSample: (String) -> Unit,
    onLogout: () -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    val safeCount = samples.count { it.qualityStatus == "Safe" }
    val totalCount = samples.size
    val safeRatio = if (totalCount > 0) safeCount.toFloat() / totalCount else 1.0f
    val safetyScore = (safeRatio * 100).toInt()

    val avgPh = if (totalCount > 0) samples.map { it.ph }.average() else 7.2
    val avgTds = if (totalCount > 0) samples.map { it.tds }.average() else 180.0
    val avgTurbidity = if (totalCount > 0) samples.map { it.turbidity }.average() else 1.2

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AppBottomNav(
                selectedIndex = 0,
                onDashboard = {},
                onHistory = { onNavigate(Screen.SampleHistory) },
                onAddSample = { showAddDialog = true },
                onChat = { onNavigate(Screen.Chat) },
                onProfile = { onNavigate(Screen.Profile) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = ForestGreen,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Log Water Sample", tint = White)
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(ForestGreen, LeafGreen)))
                        .padding(horizontal = 22.dp, vertical = 26.dp)
                ) {
                    Column {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Top) {
                            Column {
                                Text("AquaIntel Overview,", fontSize = 13.sp, color = White.copy(0.75f))
                                val displayName = if (user.name.isNotBlank()) user.name.split(" ")[0] else "User"
                                Text(displayName, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = White)
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Default.Star, null, Modifier.size(14.dp), tint = GoldYellow)
                                    Text(
                                        user.organization.ifBlank { "Independent Researcher" },
                                        fontSize = 12.sp, color = White.copy(0.85f)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val userInitial = (user.name.trim().firstOrNull() ?: 'A').toString()
                                Box(
                                    Modifier
                                        .size(38.dp)
                                        .background(White.copy(0.2f), CircleShape)
                                        .clickable { onNavigate(Screen.Profile) },
                                    Alignment.Center
                                ) {
                                    Text(userInitial, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = White)
                                }
                                Box(
                                    Modifier
                                        .size(38.dp)
                                        .background(White.copy(0.2f), CircleShape)
                                        .clickable { onLogout() },
                                    Alignment.Center
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Spacer(Modifier.height(20.dp))

                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(White.copy(0.15f), RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            Arrangement.SpaceBetween, Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Water Safety Index", fontSize = 13.sp, color = White.copy(0.8f))
                                Text("$safetyScore%", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = White)
                                Text(
                                    if (safetyScore >= 80) "Optimal Compliance" else if (safetyScore >= 50) "Moderate Caution" else "High Contamination Risk",
                                    fontSize = 11.sp, color = GoldYellow, fontWeight = FontWeight.Medium
                                )
                            }
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(72.dp)) {
                                var animScore by remember { mutableFloatStateOf(0f) }
                                LaunchedEffect(safetyScore) { animScore = safetyScore / 100f }
                                val sc by animateFloatAsState(animScore, tween(1400, easing = FastOutSlowInEasing), label = "sc")
                                Canvas(Modifier.fillMaxSize()) {
                                    val sw = 6.dp.toPx(); val ins = sw / 2
                                    val sz = Size(size.width - sw, size.height - sw)
                                    drawArc(White.copy(0.25f), -90f, 360f, false, Offset(ins, ins), sz, style = Stroke(sw, cap = StrokeCap.Round))
                                    drawArc(GoldYellow, -90f, sc * 360f, false, Offset(ins, ins), sz, style = Stroke(sw, cap = StrokeCap.Round))
                                }
                                Text("${(sc * 100).toInt()}%", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = White)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(20.dp))
                SectionHeader("Parameter Summary", Modifier.padding(horizontal = 22.dp), "View Logs") {
                    onNavigate(Screen.SampleHistory)
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        listOf(
                            Triple(Icons.Rounded.WaterDrop, String.format("%.1f", avgPh), "Avg pH"),
                            Triple(Icons.Rounded.Grain, "${avgTds.toInt()} ppm", "Avg TDS"),
                            Triple(Icons.Rounded.Waves, String.format("%.1f NTU", avgTurbidity), "Turbidity"),
                            Triple(Icons.Rounded.Science, "$safeCount / $totalCount", "Safe Samples"),
                            Triple(Icons.Rounded.Thermostat, "24.5 °C", "Avg Temp")
                        )
                    ) { (icon, val_, lab) ->
                        Card(
                            Modifier.width(110.dp), RoundedCornerShape(16.dp),
                            CardDefaults.cardColors(MaterialTheme.colorScheme.surface), CardDefaults.cardElevation(1.dp)
                        ) {
                            Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(icon, contentDescription = lab, tint = LeafGreen, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.height(6.dp))
                                Text(val_, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
                                Text(lab, fontSize = 10.sp, color = GrayMid, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(20.dp))
                SectionHeader("Quick Actions", Modifier.padding(horizontal = 22.dp))
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(
                        listOf(
                            Triple(Icons.Rounded.Add, "Log Sample", Screen.AddSample),
                            Triple(Icons.Rounded.FormatListBulleted, "Sample Log", Screen.SampleHistory),
                            Triple(Icons.Rounded.Analytics, "Analytics", Screen.Report),
                            Triple(Icons.Rounded.FileUpload, "AI Report Upload", Screen.ReportUpload),
                            Triple(Icons.Rounded.AutoAwesome, "AI Advisor", Screen.Chat)
                        )
                    ) { (icon, label, dest) ->
                        Box(
                            Modifier
                                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
                                .border(1.dp, CreamDark, RoundedCornerShape(14.dp))
                                .clickable {
                                    if (dest == Screen.AddSample) showAddDialog = true
                                    else onNavigate(dest)
                                }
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
                SectionHeader("Recent Sample Logs", Modifier.padding(horizontal = 22.dp), "See All") {
                    onNavigate(Screen.SampleHistory)
                }
                Spacer(Modifier.height(10.dp))
            }

            if (samples.isEmpty()) {
                item {
                    Card(
                        Modifier.padding(horizontal = 22.dp).fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.WaterDrop, null, tint = GrayLight, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("No Water Samples Recorded Yet", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Tap 'Log Water Sample' to record your first measurement.", fontSize = 12.sp, color = GrayMid)
                        }
                    }
                }
            } else {
                items(samples.take(5)) { sample ->
                    Box(Modifier.padding(horizontal = 22.dp).padding(bottom = 8.dp)) {
                        SampleRow(
                            sample = sample,
                            onClick = { onNavigate(Screen.SampleHistory) },
                            onDelete = { onDeleteSample(sample.id) }
                        )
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
                            Text("AI Water Advisor", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = White)
                            Text("Ask about WHO standards & filtration", fontSize = 12.sp, color = White.copy(0.75f))
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddSampleDialog(
            onDismiss = { showAddDialog = false },
            onSave = { src, ph, turb, tds, temp, doVal, notes ->
                onAddSample(src, ph, turb, tds, temp, doVal, notes)
                showAddDialog = false
            }
        )
    }
}
