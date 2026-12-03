package com.example.aquaintel.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aquaintel.data.model.User
import com.example.aquaintel.ui.components.AppTextField
import com.example.aquaintel.ui.theme.*

@Composable
fun OnboardingScreen(
    user: User,
    onComplete: (User) -> Unit
) {
    var name by remember { mutableStateOf(user.name) }
    var organization by remember { mutableStateOf("Water Board") }
    var location by remember { mutableStateOf("Central Region") }
    var selectedRole by remember { mutableStateOf("Analyst") }

    val roles = listOf("Inspector", "Analyst", "Researcher", "Household")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "Welcome to AquaIntel",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Set up your water research profile",
                fontSize = 14.sp,
                color = GrayMid
            )

            Spacer(modifier = Modifier.height(16.dp))

            AppTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = "Full Name"
            )

            AppTextField(
                value = organization,
                onValueChange = { organization = it },
                placeholder = "Organization / Company / Board"
            )

            AppTextField(
                value = location,
                onValueChange = { location = it },
                placeholder = "Region / City / Site Location"
            )

            Text(
                text = "Your Role",
                modifier = Modifier.align(Alignment.Start),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                roles.forEach { r ->
                    val selected = selectedRole == r
                    Button(
                        onClick = { selectedRole = r },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected) ForestGreen else White,
                            contentColor = if (selected) White else Charcoal
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(if (selected) 4.dp else 0.dp),
                        border = if (!selected) BorderStroke(1.dp, CreamDark) else null
                    ) {
                        Text(r, fontSize = 11.sp, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val updatedUser = user.copy(
                            name = name,
                            organization = organization,
                            location = location
                        )
                        onComplete(updatedUser)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen)
            ) {
                Text("Get Started", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
