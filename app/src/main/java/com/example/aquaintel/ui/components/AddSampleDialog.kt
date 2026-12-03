package com.example.aquaintel.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.aquaintel.ui.theme.CoralRed
import com.example.aquaintel.ui.theme.ForestGreen

@Composable
fun AddSampleDialog(
    onDismiss: () -> Unit,
    onSave: (sourceName: String, ph: String, turbidity: String, tds: String, temp: String, doLevel: String, notes: String) -> Unit
) {
    var sourceName by remember { mutableStateOf("") }
    var ph by remember { mutableStateOf("7.2") }
    var turbidity by remember { mutableStateOf("1.0") }
    var tds by remember { mutableStateOf("180") }
    var temp by remember { mutableStateOf("25.0") }
    var doLevel by remember { mutableStateOf("6.5") }
    var notes by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Log Water Quality Sample", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppTextField(sourceName, { sourceName = it }, "Water Source (e.g. Tap Water, Well #2)")
                AppTextField(ph, { ph = it }, "pH Level (0.0 - 14.0)", keyType = KeyboardType.Decimal)
                AppTextField(turbidity, { turbidity = it }, "Turbidity (NTU)", keyType = KeyboardType.Decimal)
                AppTextField(tds, { tds = it }, "TDS (ppm / mg/L)", keyType = KeyboardType.Number)
                AppTextField(temp, { temp = it }, "Temperature (°C)", keyType = KeyboardType.Decimal)
                AppTextField(doLevel, { doLevel = it }, "Dissolved Oxygen (mg/L)", keyType = KeyboardType.Decimal)
                AppTextField(notes, { notes = it }, "Notes / Observations (Optional)")

                if (localError.isNotEmpty()) {
                    Text(localError, color = CoralRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val phVal = ph.toDoubleOrNull()
                    if (phVal == null || phVal !in 0.0..14.0) {
                        localError = "Please enter a valid pH between 0 and 14."
                        return@Button
                    }
                    onSave(sourceName, ph, turbidity, tds, temp, doLevel, notes)
                },
                colors = ButtonDefaults.buttonColors(ForestGreen),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Save Record") }
        },
        dismissButton = {
            TextButton(onDismiss) { Text("Cancel") }
        }
    )
}
