package com.mototaxi.app.ui.screens.driver

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mototaxi.app.data.model.RideStatus
import com.mototaxi.app.ui.components.*
import com.mototaxi.app.ui.screens.client.RideSummaryCard
import com.mototaxi.app.ui.theme.*
import java.util.Locale

@Composable
fun DriverDashboardScreen(
    viewModel: DriverViewModel,
    userId: Long,
    onOpenChat: (Long, String) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(userId) { viewModel.loadDriverData(userId) }

    val driver = state.driver
    val stats = state.stats
    val activeRide = state.activeRide

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ElevatedCard(containerColor = DarkBg) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = driver?.user?.let { "${it.firstName} ${it.lastName}" } ?: "Chauffeur Partenaire",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${driver?.vehicleType ?: "MOTO"} • ${driver?.vehiclePlate ?: "—"}",
                            color = Color.Gray,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = driver?.available == true,
                        onCheckedChange = { viewModel.toggleAvailability() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = DarkBg,
                            checkedTrackColor = SuccessGreen,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color.DarkGray
                        )
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (driver?.available == true) "● En service — prêt à recevoir des courses" else "○ Hors service",
                    color = if (driver?.available == true) SuccessGreen else Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (activeRide != null) {
            item {
                ElevatedCard(containerColor = Color(0xFFFEFCE8)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Course active #${activeRide.id}", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        RideStatusBadge(activeRide.status)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Client : ${activeRide.customerName ?: "Client"} (${activeRide.customerPhone ?: ""})", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("De : ${activeRide.originAddress}", fontSize = 12.sp, color = TextMuted)
                    Text("À : ${activeRide.destAddress}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        if (activeRide.status == RideStatus.ACCEPTED) {
                            YellowButton(
                                text = "Démarrer la course",
                                onClick = { viewModel.startRide(activeRide.id) },
                                modifier = Modifier.weight(1f)
                            )
                        } else if (activeRide.status == RideStatus.IN_PROGRESS) {
                            YellowButton(
                                text = "Terminer (${String.format(Locale.US, "%.2f", activeRide.estimatedPrice)} TND)",
                                onClick = { viewModel.completeRide(activeRide.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        FilledIconButton(
                            onClick = { onOpenChat(activeRide.id, activeRide.customerName ?: "Client") },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = DarkBg, contentColor = PrimaryYellow),
                            modifier = Modifier.size(50.dp)
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = "Chat")
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    label = "Gains du jour",
                    value = "${String.format(Locale.US, "%.2f", stats?.todayEarnings ?: 0.0)} TND",
                    icon = Icons.Default.Payments,
                    accentColor = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Courses auj.",
                    value = "${stats?.todayRidesCount ?: 0}",
                    icon = Icons.Default.DirectionsBike,
                    accentColor = PrimaryYellow,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    label = "Note moyenne",
                    value = "${String.format(Locale.US, "%.1f", stats?.averageRating ?: 5.0)} ★",
                    icon = Icons.Default.Star,
                    accentColor = WarningAmber,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Demandes en attente",
                    value = "${state.pendingRides.size}",
                    icon = Icons.Default.NotificationsActive,
                    accentColor = InfoBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun DriverRequestsScreen(
    viewModel: DriverViewModel,
    userId: Long
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(userId) { viewModel.loadDriverData(userId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBg)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Demandes disponibles", style = MaterialTheme.typography.headlineMedium)
            IconButton(onClick = { state.driver?.id?.let { viewModel.refreshForDriver(it) } }) {
                Icon(Icons.Default.Refresh, contentDescription = "Actualiser")
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (state.pendingRides.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Aucune demande en attente pour le moment", color = TextMuted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.pendingRides, key = { it.id }) { ride ->
                    ElevatedCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Course #${ride.id}", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Text(
                                "${String.format(Locale.US, "%.2f", ride.estimatedPrice)} TND",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = SuccessGreen
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Client : ${ride.customerName ?: "Client"}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Départ : ${ride.originAddress}", fontSize = 12.sp, color = TextMuted)
                        Text("Arrivée : ${ride.destAddress}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(10.dp))
                        YellowButton(
                            text = "Accepter la course",
                            isLoading = state.isLoading,
                            onClick = { viewModel.acceptRide(ride.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DriverEarningsScreen(viewModel: DriverViewModel, userId: Long) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(userId) { viewModel.loadDriverData(userId) }

    val completedRides = state.history.filter { it.status == RideStatus.COMPLETED }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(LightBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Mes Gains", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            ElevatedCard(containerColor = DarkBg) {
                Text("Total cumulé", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${String.format(Locale.US, "%.2f", state.totalEarnings)} TND",
                    color = PrimaryYellow,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black
                )
                Text("${completedRides.size} courses terminées", color = Color.LightGray, fontSize = 12.sp)
            }
        }
        items(completedRides, key = { it.id }) { ride ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, BorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ride.destAddress, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(ride.requestedAt.take(16).replace("T", " "), fontSize = 11.sp, color = TextMuted)
                    }
                    Text(
                        "+${String.format(Locale.US, "%.2f", ride.finalPrice ?: ride.estimatedPrice)} TND",
                        fontWeight = FontWeight.ExtraBold,
                        color = SuccessGreen
                    )
                }
            }
        }
    }
}

@Composable
fun DriverHistoryScreen(
    viewModel: DriverViewModel,
    userId: Long,
    onRideClick: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(userId) { viewModel.loadDriverData(userId) }

    Column(
        modifier = Modifier.fillMaxSize().background(LightBg).padding(16.dp)
    ) {
        Text("Historique Chauffeur", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(10.dp))
        if (state.history.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Aucune course effectuée", color = TextMuted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.history, key = { it.id }) { ride ->
                    RideSummaryCard(ride = ride, onClick = { onRideClick(ride.id) })
                }
            }
        }
    }
}
