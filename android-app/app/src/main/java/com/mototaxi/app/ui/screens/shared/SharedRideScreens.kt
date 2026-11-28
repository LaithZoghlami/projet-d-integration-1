package com.mototaxi.app.ui.screens.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mototaxi.app.data.local.UserSession
import com.mototaxi.app.data.model.ChatMessage
import com.mototaxi.app.data.model.RideResponse
import com.mototaxi.app.data.repository.MotoTaxiRepository
import com.mototaxi.app.ui.components.ElevatedCard
import com.mototaxi.app.ui.components.RideStatusBadge
import com.mototaxi.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RideDetailScreen(
    rideId: Long,
    repository: MotoTaxiRepository,
    onBack: () -> Unit,
    onOpenChat: (Long, String) -> Unit
) {
    var ride by remember { mutableStateOf<RideResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(rideId) {
        isLoading = true
        ride = repository.getRideById(rideId).getOrNull()
        isLoading = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détails Course #$rideId", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = LightBg
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            if (isLoading) {
                CircularProgressIndicator(color = PrimaryYellow, modifier = Modifier.align(Alignment.Center))
            } else if (ride == null) {
                Text("Course introuvable", color = TextMuted, modifier = Modifier.align(Alignment.Center))
            } else {
                val r = ride!!
                ElevatedCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Course #${r.id}", fontWeight = FontWeight.Black, fontSize = 18.sp)
                        RideStatusBadge(r.status)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Départ : ${r.originAddress}", fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Destination : ${r.destAddress}", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Véhicule : ${r.vehicleType}", fontSize = 13.sp, color = TextMuted)
                    Text("Client : ${r.customerName ?: "—"}", fontSize = 13.sp, color = TextMuted)
                    Text("Chauffeur : ${r.driverName ?: "Non assigné"} (${r.driverPlate ?: "—"})", fontSize = 13.sp, color = TextMuted)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Montant : ${String.format(Locale.US, "%.2f", r.finalPrice ?: r.estimatedPrice)} TND",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = DarkBg
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { onOpenChat(r.id, r.driverName ?: r.customerName ?: "Discussion") },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryYellow, contentColor = DarkBg),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Chat, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ouvrir le chat de la course", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    rideId: Long,
    peerName: String,
    session: UserSession,
    repository: MotoTaxiRepository,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var inputText by remember { mutableStateOf("") }

    LaunchedEffect(rideId) {
        while (true) {
            repository.getChatMessages(rideId).onSuccess { messages = it }
            delay(3000)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(peerName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("Course #$rideId", fontSize = 11.sp, color = TextMuted)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = LightBg
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                items(messages) { msg ->
                    val isMe = msg.senderId == session.userId
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            color = if (isMe) DarkBg else Color.White,
                            shape = RoundedCornerShape(16.dp),
                            shadowElevation = 1.dp
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = msg.senderName,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isMe) PrimaryYellow else TextMuted
                                )
                                Text(
                                    text = msg.content,
                                    fontSize = 14.sp,
                                    color = if (isMe) Color.White else TextMain
                                )
                            }
                        }
                    }
                }
            }

            Surface(color = Color.White, shadowElevation = 6.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text("Votre message...") },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    )
                    FilledIconButton(
                        onClick = {
                            val text = inputText.trim()
                            if (text.isNotEmpty()) {
                                inputText = ""
                                scope.launch {
                                    repository.sendChatMessage(
                                        rideId = rideId,
                                        content = text,
                                        senderName = session.fullName.ifBlank { "Moi" },
                                        senderRole = session.role?.name ?: "CUSTOMER",
                                        senderId = session.userId
                                    ).onSuccess { sent ->
                                        messages = messages + sent
                                    }
                                }
                            }
                        },
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = PrimaryYellow, contentColor = DarkBg)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Envoyer")
                    }
                }
            }
        }
    }
}
