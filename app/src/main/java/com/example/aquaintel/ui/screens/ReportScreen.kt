package com.example.aquaintel.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aquaintel.data.model.User
import com.example.aquaintel.data.model.WaterSample
import com.example.aquaintel.ui.components.ChartCard
import com.example.aquaintel.ui.components.StatTile
import com.example.aquaintel.ui.components.TopBarWithBack
import com.example.aquaintel.ui.theme.*

@Composable
fun ReportScreen(
    user: User = User("Guest"),
    samples: List<WaterSample> = emptyList(),
    onBack: () -> Unit = {}
) {
    val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    val phValues = if (samples.isNotEmpty()) {
        val recent = samples.take(7)
        recent.map { (it.ph / 14.0).toFloat().coerceIn(0.1f, 1.0f) }
    } else listOf(0.52f, 0.54f, 0.50f, 0.56f, 0.51f, 0.58f, 0.52f)

    val turbValues = if (samples.isNotEmpty()) {
        val recent = samples.take(7)
        recent.map { (it.turbidity / 20.0).toFloat().coerceIn(0.1f, 1.0f) }
    } else listOf(0.12f, 0.25f, 0.40f, 0.18f, 0.15f, 0.30f, 0.12f)

    val tdsValues = if (samples.isNotEmpty()) {
        val recent = samples.take(7)
        recent.map { (it.tds / 1000.0).toFloat().coerceIn(0.1f, 1.0f) }
    } else listOf(0.18f, 0.22f, 0.35f, 0.20f, 0.19f, 0.45f, 0.18f)

    val avgPh = if (samples.isNotEmpty()) samples.map { it.ph }.average() else 7.2
    val avgTds = if (samples.isNotEmpty()) samples.map { it.tds }.average() else 180.0
    val safeCount = samples.count { it.qualityStatus == "Safe" }
    val totalCount = samples.size

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { TopBarWithBack("Water Quality Analytics", onBack) }
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text("Water Analytics Summary", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
                Text("WHO / IS 10500 Evaluation | ${user.name.ifBlank { "Independent Researcher" }}", fontSize = 12.sp, color = GrayMid)
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Avg pH", String.format("%.1f", avgPh), Icons.Rounded.WaterDrop, CardAqua, Modifier.weight(1f))
                    StatTile("Avg TDS", "${avgTds.toInt()} ppm", Icons.Rounded.Grain, CardMist, Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Safe Ratio", "$safeCount / $totalCount", Icons.Rounded.Science, CardEmerald, Modifier.weight(1f))
                    StatTile("Turbidity", "1.2 NTU", Icons.Rounded.Waves, CardCyan, Modifier.weight(1f))
                }
            }

            item { ChartCard("pH Levels (0 - 14 scale)", labels, phValues, LeafGreen, "WHO Optimal Target: 6.5 - 8.5") }
            item { ChartCard("Turbidity (NTU)", labels, turbValues, GoldYellow, "WHO Limit: < 5.0 NTU") }
            item { ChartCard("TDS Concentration (ppm)", labels, tdsValues, ForestGreen, "Desirable Limit: < 500 ppm") }

            item {
                Card(
                    Modifier.fillMaxWidth(),
                    RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Parameter Safety Compliance", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                        listOf(
                            Triple("pH Level (6.5 - 8.5)", "Compliant", StatusSafe),
                            Triple("Turbidity (< 5.0 NTU)", "Compliant", StatusSafe),
                            Triple("Total Dissolved Solids (< 500 ppm)", "Compliant", StatusSafe),
                            Triple("Dissolved Oxygen (>= 5.0 mg/L)", "Good Quality", StatusSafe),
                            Triple("Heavy Metals & Chlorides", "Not Detected", StatusSafe)
                        ).forEach { (label, status, col) ->
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)

                                Box(
                                    Modifier
                                        .background(col.copy(0.15f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(status, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = col)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
