package com.example.aquaintel.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aquaintel.data.model.WaterQualityMetric
import com.example.aquaintel.ui.theme.CardAqua
import com.example.aquaintel.ui.theme.Charcoal
import com.example.aquaintel.ui.theme.ForestGreen
import com.example.aquaintel.ui.theme.GrayMid

@Composable
fun MetricTile(
    data: WaterQualityMetric,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.aspectRatio(0.88f).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(CardAqua),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(14.dp), Arrangement.SpaceBetween) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.WaterDrop, contentDescription = data.title, tint = ForestGreen, modifier = Modifier.size(16.dp))
                Text(data.title, fontSize = 11.sp, color = GrayMid, maxLines = 1)
            }
            MiniSparkline(data.historicalValues, Modifier.fillMaxWidth().height(30.dp))
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(data.value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Charcoal)
                Text(data.unit, fontSize = 10.sp, color = GrayMid, modifier = Modifier.padding(bottom = 2.dp))
            }
        }
    }
}
