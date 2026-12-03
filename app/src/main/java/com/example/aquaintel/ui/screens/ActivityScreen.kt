package com.example.aquaintel.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aquaintel.data.model.ActivityRecord
import com.example.aquaintel.navigation.Screen
import com.example.aquaintel.ui.components.AppTextField
import com.example.aquaintel.ui.components.SectionHeader
import com.example.aquaintel.ui.components.SmallInfoCard
import com.example.aquaintel.ui.components.TopBarWithBack
import com.example.aquaintel.ui.theme.*

@Composable
fun ActivityScreen(onNavigate: (Screen) -> Unit) {
    val activities = remember {
        mutableStateListOf(
            ActivityRecord("Morning Run", "30 min", 320, Icons.Rounded.DirectionsRun, CardGreen),
            ActivityRecord("Yoga Session", "45 min", 180, Icons.Rounded.SelfImprovement, CardBlue),
            ActivityRecord("Evening Walk", "20 min", 120, Icons.Rounded.DirectionsWalk, CardYellow),
            ActivityRecord("Cycling", "60 min", 450, Icons.Rounded.DirectionsBike, CardPink),
            ActivityRecord("Weight Training", "40 min", 280, Icons.Rounded.FitnessCenter, CardOrange)
        )
    }
    val totalCal = activities.sumOf { it.calories }
    var showAdd by remember { mutableStateOf(false) }
    var newAct by remember { mutableStateOf("") }
    var newDur by remember { mutableStateOf("") }
    var newCal by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopBarWithBack("Activity", { onNavigate(Screen.Home) })
        },
        floatingActionButton = {
            FloatingActionButton({ showAdd = true }, shape = CircleShape, containerColor = ForestGreen) {
                Icon(Icons.Default.Add, null, tint = White)
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(Modifier.fillMaxWidth(), RoundedCornerShape(22.dp), CardDefaults.cardColors(CardGreen), CardDefaults.cardElevation(0.dp)) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Today's Activity", fontSize = 13.sp, color = ForestGreen)
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Column {
                                Text("$totalCal", fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = ForestGreen)
                                Text("kcal burned", fontSize = 12.sp, color = ForestGreen.copy(0.7f))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${activities.size}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = LeafGreen)
                                Text("workouts", fontSize = 12.sp, color = LeafGreen.copy(0.7f))
                            }
                        }
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SmallInfoCard("Steps", "8,240", Icons.Rounded.DirectionsWalk, CardBlue, Modifier.weight(1f))
                    SmallInfoCard("Distance", "6.2km", Icons.Rounded.LocationOn, CardYellow, Modifier.weight(1f))
                    SmallInfoCard("Active", "2h 15m", Icons.Rounded.Timer, CardPink, Modifier.weight(1f))
                }
            }
            item {
                SectionHeader("Workout Log", Modifier.fillMaxWidth(), "See All") {
                    onNavigate(Screen.Home)
                }
            }
            items(activities) { act ->
                Card(Modifier.fillMaxWidth(), RoundedCornerShape(16.dp), CardDefaults.cardColors(MaterialTheme.colorScheme.surface), CardDefaults.cardElevation(1.dp)) {
                    Row(Modifier.padding(14.dp).fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(44.dp).background(act.color, CircleShape), Alignment.Center) {
                                Icon(act.icon, contentDescription = act.name, tint = ForestGreen, modifier = Modifier.size(22.dp))
                            }
                            Column {
                                Text(act.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(act.duration, fontSize = 11.sp, color = GrayLight)
                            }
                        }
                        Text("${act.calories} kcal", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = LeafGreen)
                    }
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            shape = RoundedCornerShape(24.dp),
            title = { Text("Log Activity", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AppTextField(newAct, { newAct = it }, "Activity (e.g. Swimming)")
                    AppTextField(newDur, { newDur = it }, "Duration (e.g. 30 min)")
                    AppTextField(newCal, { newCal = it }, "Calories burned", keyType = KeyboardType.Number)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newAct.isNotBlank()) {
                            activities.add(ActivityRecord(newAct, newDur.ifBlank { "-" }, newCal.toIntOrNull() ?: 0, Icons.Rounded.EmojiEvents, CardGreen))
                            showAdd = false; newAct = ""; newDur = ""; newCal = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(ForestGreen), shape = RoundedCornerShape(12.dp)
                ) { Text("Save") }
            },
            dismissButton = { TextButton({ showAdd = false }) { Text("Cancel") } }
        )
    }
}
