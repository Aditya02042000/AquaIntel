package com.example.aquaintel.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aquaintel.data.local.ThemeManager
import com.example.aquaintel.data.model.User
import com.example.aquaintel.navigation.Screen
import com.example.aquaintel.ui.components.AppBottomNav
import com.example.aquaintel.ui.components.AppTextField
import com.example.aquaintel.ui.components.SettingsRow
import com.example.aquaintel.ui.components.SettingsSection
import com.example.aquaintel.ui.components.ToggleSetting
import com.example.aquaintel.ui.components.TopBarWithBack
import com.example.aquaintel.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    user: User,
    onUpdate: (User) -> Unit,
    onNavigate: (Screen) -> Unit,
    onBack: () -> Unit
) {
    var name by remember(user.name) { mutableStateOf(user.name) }
    var organization by remember(user.organization) { mutableStateOf(user.organization) }
    var location by remember(user.location) { mutableStateOf(user.location) }
    var editing by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { TopBarWithBack("My Profile", onBack) },
        bottomBar = {
            AppBottomNav(
                selectedIndex = 4,
                onDashboard = { onNavigate(Screen.Dashboard) },
                onHistory = { onNavigate(Screen.SampleHistory) },
                onAddSample = { onNavigate(Screen.Dashboard) },
                onChat = { onNavigate(Screen.Chat) },
                onProfile = {}
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(Modifier.fillMaxWidth(), RoundedCornerShape(24.dp), CardDefaults.cardColors(MaterialTheme.colorScheme.surface), CardDefaults.cardElevation(2.dp)) {
                    Column(Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val userInitial = (user.name.trim().firstOrNull() ?: 'A').toString()
                        Box(
                            Modifier.size(88.dp).background(Brush.radialGradient(listOf(LeafGreen, ForestGreen)), CircleShape),
                            Alignment.Center
                        ) { Text(userInitial, fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, color = White) }
                        Text(if (user.name.isNotBlank()) user.name else "AquaIntel Analyst", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Star, null, Modifier.size(14.dp), tint = GoldYellow)
                            Text(user.organization.ifBlank { "Independent Researcher" }, fontSize = 13.sp, color = LeafGreen, fontWeight = FontWeight.SemiBold)
                        }
                        if (user.email.isNotBlank()) {
                            Text(user.email, fontSize = 12.sp, color = GrayLight)
                        }
                    }
                }
            }

            item {
                Card(Modifier.fillMaxWidth(), RoundedCornerShape(20.dp), CardDefaults.cardColors(MaterialTheme.colorScheme.surface), CardDefaults.cardElevation(2.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                            Text("Organization & Profile", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            TextButton(onClick = {
                                if (editing) onUpdate(user.copy(name = name, organization = organization, location = location))
                                editing = !editing
                            }) {
                                Text(if (editing) "Save" else "Edit", color = LeafGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (editing) {
                            AppTextField(name, { name = it }, "Full Name")
                            AppTextField(organization, { organization = it }, "Organization / Affiliation")
                            AppTextField(location, { location = it }, "Location / Region")
                        } else {
                            listOf(
                                Triple(Icons.Rounded.Person, "Name", name.ifBlank { "Not set" }),
                                Triple(Icons.Rounded.Email, "Email", user.email.ifBlank { "Not set" }),
                                Triple(Icons.Rounded.Business, "Organization", organization.ifBlank { "Independent" }),
                                Triple(Icons.Rounded.LocationOn, "Region", location.ifBlank { "Central Water Board" })
                            ).forEach { (icon, lbl, val_) ->
                                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(icon, contentDescription = lbl, tint = LeafGreen, modifier = Modifier.size(16.dp))
                                        Text(lbl, fontSize = 13.sp, color = GrayMid)
                                    }
                                    Text(val_, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(Modifier.fillMaxWidth(), RoundedCornerShape(20.dp), CardDefaults.cardColors(MaterialTheme.colorScheme.surface), CardDefaults.cardElevation(1.dp)) {
                    Column(Modifier.padding(4.dp)) {
                        listOf(
                            Triple(Icons.Default.Notifications, "Water Alerts & Reminders", LeafGreen),
                            Triple(Icons.Default.Lock, "Data Privacy & Rules", SageGreen),
                            Triple(Icons.Default.Edit, "Appearance & Theme", SoftOrange),
                            Triple(Icons.Default.Info, "WHO Standards Reference", GoldYellow),
                            Triple(Icons.Default.Settings, "Application Settings", GrayMid)
                        ).forEachIndexed { i, (icon, label, tint) ->
                            Row(
                                Modifier.fillMaxWidth().clickable { onNavigate(Screen.Settings) }.padding(horizontal = 18.dp, vertical = 14.dp),
                                Arrangement.SpaceBetween, Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(36.dp).background(tint.copy(0.12f), CircleShape), Alignment.Center) {
                                        Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
                                    }
                                    Text(label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GrayLight, modifier = Modifier.size(18.dp))
                            }
                            if (i < 4) HorizontalDivider(color = MaterialTheme.colorScheme.background, modifier = Modifier.padding(horizontal = 18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val themeManager = remember { ThemeManager(context) }
    val darkModeFlow = themeManager.isDarkMode.collectAsState(initial = false)

    var notifs by remember { mutableStateOf(true) }
    var autoSync by remember { mutableStateOf(true) }

    Scaffold(containerColor = MaterialTheme.colorScheme.background, topBar = { TopBarWithBack("Settings", onBack) }) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SettingsSection("Notifications") {
                    ToggleSetting("Water Quality Alerts", "Notify on unsafe parameters", notifs, { notifs = it })
                }
            }
            item {
                SettingsSection("Security & Storage") {
                    ToggleSetting("Firebase Cloud Sync", "Sync measurements across devices", autoSync, { autoSync = it })
                }
            }
            item {
                SettingsSection("Appearance") {
                    ToggleSetting(
                        "Dark Theme",
                        "Switch to dark mode",
                        darkModeFlow.value,
                        { enabled ->
                            scope.launch { themeManager.setDarkMode(enabled) }
                        }
                    )
                }
            }
            item {
                Card(Modifier.fillMaxWidth(), RoundedCornerShape(16.dp), CardDefaults.cardColors(MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("AquaIntel v2.0", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = GrayMid)
                        Text("Water Quality Data Management & Analysis", fontSize = 11.sp, color = GrayLight)
                    }
                }
            }
        }
    }
}
