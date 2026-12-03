package com.example.aquaintel.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.aquaintel.data.model.ChatMessage
import com.example.aquaintel.data.remote.AquaIntelChatModel
import com.example.aquaintel.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(onBack: () -> Unit = {}) {
    val scope = rememberCoroutineScope()

    val msgs = remember {
        mutableStateListOf(
            ChatMessage(
                "Welcome to AquaIntel AI Advisor! Ask me anything about water quality parameters (pH, TDS, Turbidity, DO), WHO standards, or filtration methods.",
                false
            )
        )
    }

    var input by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }

    val suggestions = listOf(
        "WHO Drinking Standards",
        "How to lower high TDS?",
        "Ideal pH for safe water",
        "Acceptable Turbidity NTU"
    )

    val chatModel = remember { AquaIntelChatModel() }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        msgs.add(ChatMessage(text, true))
        input = ""
        isTyping = true

        scope.launch {
            val response = chatModel.getChatResponse(text) ?: "I'm sorry, I couldn't process your request right now."
            isTyping = false
            msgs.add(ChatMessage(response, false))
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(34.dp).background(MintGreen, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                        }

                        Spacer(Modifier.width(8.dp))

                        Column {
                            Text("AI Water Quality Advisor", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(if (isTyping) "Thinking..." else "Online", fontSize = 10.sp, color = LeafGreen)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(msgs) { msg ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                    ) {
                        Box(
                            Modifier
                                .background(
                                    if (msg.isUser) ForestGreen else MaterialTheme.colorScheme.surface,
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(12.dp)
                        ) {
                            Text(
                                msg.text,
                                color = if (msg.isUser) White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }

            LazyRow(
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(suggestions) { s ->
                    Box(
                        Modifier
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(20.dp))
                            .border(1.dp, CreamDark, RoundedCornerShape(20.dp))
                            .clickable { sendMessage(s) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(s, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ask about water quality...") },
                    singleLine = true,
                    enabled = !isTyping
                )

                Spacer(Modifier.width(8.dp))

                IconButton(
                    onClick = { sendMessage(input) },
                    enabled = !isTyping && input.isNotBlank()
                ) {
                    if (isTyping) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Send")
                    }
                }
            }
        }
    }
}
