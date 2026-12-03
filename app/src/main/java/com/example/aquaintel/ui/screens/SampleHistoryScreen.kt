package com.example.aquaintel.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aquaintel.data.model.WaterSample
import com.example.aquaintel.navigation.Screen
import com.example.aquaintel.ui.components.AddSampleDialog
import com.example.aquaintel.ui.components.AppBottomNav
import com.example.aquaintel.ui.components.SampleRow
import com.example.aquaintel.ui.components.TopBarWithBack
import com.example.aquaintel.ui.theme.*

@Composable
fun SampleHistoryScreen(
    samples: List<WaterSample>,
    onNavigate: (Screen) -> Unit,
    onAddSample: (source: String, ph: String, turb: String, tds: String, temp: String, doVal: String, notes: String) -> Unit,
    onDeleteSample: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredSamples = when (selectedFilter) {
        "Safe" -> samples.filter { it.qualityStatus == "Safe" }
        "Moderate" -> samples.filter { it.qualityStatus == "Moderate" }
        "Unsafe" -> samples.filter { it.qualityStatus == "Unsafe" }
        else -> samples
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { TopBarWithBack("Water Quality Log", onBack) },
        bottomBar = {
            AppBottomNav(
                selectedIndex = 1,
                onDashboard = { onNavigate(Screen.Dashboard) },
                onHistory = {},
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
                Icon(Icons.Default.Add, contentDescription = "Log Measurement", tint = White)
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    items(listOf("All", "Safe", "Moderate", "Unsafe")) { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter, fontSize = 12.sp) },
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ForestGreen,
                                selectedLabelColor = White
                            )
                        )
                    }
                }
            }

            if (filteredSamples.isEmpty()) {
                item {
                    Card(
                        Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            Modifier.padding(32.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.WaterDrop, null, tint = GrayLight, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(10.dp))
                            Text("No Water Samples Found", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text("No records match the selected filter '$selectedFilter'.", fontSize = 12.sp, color = GrayMid)
                        }
                    }
                }
            } else {
                items(filteredSamples) { sample ->
                    SampleRow(
                        sample = sample,
                        onDelete = { onDeleteSample(sample.id) }
                    )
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
