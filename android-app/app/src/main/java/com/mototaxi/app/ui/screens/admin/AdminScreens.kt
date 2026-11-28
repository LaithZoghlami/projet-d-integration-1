package com.mototaxi.app.ui.screens.admin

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
import com.mototaxi.app.data.model.DriverStatus
import com.mototaxi.app.data.model.Tariff
import com.mototaxi.app.ui.components.*
import com.mototaxi.app.ui.screens.client.RideSummaryCard
import com.mototaxi.app.ui.theme.*
import java.util.Locale

@Composable
fun AdminDashboardScreen(viewModel: AdminViewModel) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadAll() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(LightBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Supervision Centrale", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard("Courses actives", "${state.stats.activeRides}", Icons.Default.Route, InfoBlue, Modifier.weight(1f))
                StatCard("Chauffeurs en ligne", "${state.stats.onlineDrivers}", Icons.Default.TwoWheeler, SuccessGreen, Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatCard(
                    "Revenu auj.",
                    "${String.format(Locale.US, "%.2f", state.stats.revenueToday)} TND",
                    Icons.Default.Payments,
                    PrimaryYellow,
                    Modifier.weight(1f)
                )
                StatCard("En attente", "${state.stats.pendingDrivers}", Icons.Default.PendingActions, WarningAmber, Modifier.weight(1f))
            }
        }
        item {
            Text("Activité récente (${state.rides.size} courses)", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        }
        items(state.rides.take(5), key = { it.id }) { ride ->
            RideSummaryCard(ride = ride, onClick = {})
        }
    }
}

@Composable
fun AdminDriversScreen(viewModel: AdminViewModel) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadAll() }

    Column(modifier = Modifier.fillMaxSize().background(LightBg).padding(16.dp)) {
        Text("Gestion des Chauffeurs", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.drivers, key = { it.id }) { driver ->
                ElevatedCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                driver.user?.let { "${it.firstName} ${it.lastName}" } ?: "Chauffeur #${driver.id}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                            Text("${driver.vehicleType} • ${driver.vehiclePlate} • Permis ${driver.licenseNumber}", fontSize = 12.sp, color = TextMuted)
                        }
                        DriverStatusBadge(driver.status)
                    }
                    if (driver.status == DriverStatus.PENDING) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.validateDriver(driver.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Valider", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { viewModel.refuseDriver(driver.id) },
                                border = BorderStroke(1.dp, DangerRed),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Refuser", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminRidesScreen(viewModel: AdminViewModel, onRideClick: (Long) -> Unit) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadAll() }

    Column(modifier = Modifier.fillMaxSize().background(LightBg).padding(16.dp)) {
        Text("Toutes les Courses", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.rides, key = { it.id }) { ride ->
                RideSummaryCard(ride = ride, onClick = { onRideClick(ride.id) })
            }
        }
    }
}

@Composable
fun AdminTariffsScreen(viewModel: AdminViewModel) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadAll() }

    var editingTariff by remember { mutableStateOf<Tariff?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(LightBg).padding(16.dp)) {
        Text("Grille Tarifaire", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.tariffs, key = { it.vehicleType.name }) { tariff ->
                ElevatedCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(tariff.vehicleType.name, fontWeight = FontWeight.Black, fontSize = 17.sp)
                            Text("Prise en charge : ${tariff.basePrice} TND", fontSize = 13.sp, color = TextMuted)
                            Text("Prix / km : ${tariff.pricePerKm} TND", fontSize = 13.sp, color = TextMuted)
                        }
                        IconButton(onClick = { editingTariff = tariff }) {
                            Icon(Icons.Default.Edit, contentDescription = "Modifier", tint = DarkBg)
                        }
                    }
                }
            }
        }
    }

    editingTariff?.let { tariff ->
        var baseText by remember(tariff) { mutableStateOf(tariff.basePrice.toString()) }
        var kmText by remember(tariff) { mutableStateOf(tariff.pricePerKm.toString()) }
        AlertDialog(
            onDismissRequest = { editingTariff = null },
            title = { Text("Modifier Tarif ${tariff.vehicleType}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = baseText, onValueChange = { baseText = it }, label = { Text("Prix de base (TND)") })
                    OutlinedTextField(value = kmText, onValueChange = { kmText = it }, label = { Text("Prix par km (TND)") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val b = baseText.toDoubleOrNull() ?: tariff.basePrice
                        val k = kmText.toDoubleOrNull() ?: tariff.pricePerKm
                        viewModel.updateTariff(tariff.vehicleType, b, k)
                        editingTariff = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryYellow, contentColor = DarkBg)
                ) { Text("Enregistrer", fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { editingTariff = null }) { Text("Annuler") } }
        )
    }
}

@Composable
fun AdminAccountsScreen(viewModel: AdminViewModel) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadAll() }

    Column(modifier = Modifier.fillMaxSize().background(LightBg).padding(16.dp)) {
        Text("Comptes Utilisateurs", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(state.users, key = { it.id }) { user ->
                ElevatedCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${user.firstName} ${user.lastName}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${user.email} • ${user.phone}", fontSize = 12.sp, color = TextMuted)
                            Surface(color = Color(0xFFF3F4F6), shape = RoundedCornerShape(6.dp)) {
                                Text(user.role.name, fontSize = 10.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                        IconButton(onClick = { viewModel.deleteUser(user.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = DangerRed)
                        }
                    }
                }
            }
        }
    }
}
