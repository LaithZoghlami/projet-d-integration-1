package com.mototaxi.app.ui.screens.client

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mototaxi.app.data.model.RideResponse
import com.mototaxi.app.data.model.RideStatus
import com.mototaxi.app.data.model.VehicleType
import com.mototaxi.app.ui.components.*
import com.mototaxi.app.ui.theme.*
import java.util.Locale

@Composable
fun ClientHomeScreen(
    viewModel: ClientViewModel,
    customerId: Long,
    onRideCreated: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val filteredDestinations = remember(searchQuery) {
        if (searchQuery.isBlank()) viewModel.popularDestinations
        else viewModel.popularDestinations.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.subtext.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            // Grand Tunis Hero Route Card
            ElevatedCard(containerColor = DarkBg) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Où allez-vous ?", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text("Grand Tunis • Arrivée rapide en 3–5 min", color = Color.Gray, fontSize = 12.sp)
                    }
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(PrimaryYellow),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.TwoWheeler, contentDescription = null, tint = DarkBg)
                    }
                }
            }
        }

        item {
            GrandTunisMap(
                originLat = state.originLat,
                originLng = state.originLng,
                destLat = state.destLat,
                destLng = state.destLng,
                originTitle = state.originAddress,
                destTitle = state.destAddress,
                height = 220.dp,
                onMapTap = { lat, lng -> viewModel.selectMapDestination(lat, lng) }
            )
        }

        item {
            ElevatedCard {
                Text("Votre trajet", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = state.originAddress,
                    onValueChange = { viewModel.updateOriginAddress(it) },
                    label = { Text("Point de départ") },
                    leadingIcon = { Icon(Icons.Default.MyLocation, contentDescription = null, tint = SuccessGreen) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = state.destAddress,
                    onValueChange = { viewModel.updateDestAddress(it) },
                    label = { Text("Destination") },
                    leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = DangerRed) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text("Choisir un véhicule", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VehicleType.entries) { type ->
                        VehicleTypeChip(
                            type = type,
                            selected = state.selectedVehicle == type,
                            onClick = { viewModel.selectVehicle(type) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Estimate banner
                Surface(
                    color = Color(0xFFFEFCE8),
                    border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Estimation du tarif", fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
                            val est = state.estimate
                            if (state.isEstimating) {
                                Text("Calcul en cours...", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            } else if (est != null) {
                                Text(
                                    text = "${String.format(Locale.US, "%.2f", est.estimatedPrice)} TND",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = DarkBg
                                )
                            }
                        }
                        if (state.estimate != null) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("${String.format(Locale.US, "%.1f", state.estimate!!.distance)} km", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("~${state.estimate!!.durationMinutes} min", color = TextMuted, fontSize = 12.sp)
                            }
                        }
                    }
                }

                if (state.error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(state.error!!, color = DangerRed, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }

                Spacer(modifier = Modifier.height(14.dp))
                YellowButton(
                    text = "Commander maintenant",
                    isLoading = state.isLoading,
                    icon = Icons.Default.DirectionsBike,
                    onClick = { viewModel.orderRide(customerId, onRideCreated) }
                )
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Rechercher une destination (Lac, Marsa, Aéroport...)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Text(
                text = "Destinations populaires • Grand Tunis",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp,
                color = TextMain
            )
        }

        items(filteredDestinations) { dest ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.selectDestination(dest) },
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, BorderGray)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PrimaryYellow.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = DarkBg)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dest.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(dest.subtext, fontSize = 12.sp, color = TextMuted)
                    }
                    Surface(color = Color(0xFFF3F4F6), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = dest.priceHint,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClientTrackingScreen(
    rideId: Long,
    viewModel: ClientViewModel,
    onOpenChat: (Long, String) -> Unit,
    onBackHome: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showSosDialog by remember { mutableStateOf(false) }
    var selectedStars by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }

    LaunchedEffect(rideId) {
        viewModel.loadRide(rideId)
        viewModel.pollRide(rideId)
    }

    val ride = state.activeRide

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            GrandTunisMap(
                originLat = state.originLat,
                originLng = state.originLng,
                destLat = state.destLat,
                destLng = state.destLng,
                originTitle = state.originAddress,
                destTitle = state.destAddress,
                height = 220.dp,
                onMapTap = { lat, lng -> viewModel.selectMapDestination(lat, lng) }
            )
        }

        item {
            ElevatedCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Suivi Course #$rideId", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        Text("Mise à jour automatique en direct", fontSize = 12.sp, color = TextMuted)
                    }
                    if (ride != null) RideStatusBadge(ride.status)
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (ride == null) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryYellow)
                    }
                } else {
                    // Progress steps
                    val progress = when (ride.status) {
                        RideStatus.PENDING -> 0.25f
                        RideStatus.ACCEPTED -> 0.5f
                        RideStatus.IN_PROGRESS -> 0.8f
                        RideStatus.COMPLETED -> 1f
                        RideStatus.CANCELLED -> 0f
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                        color = if (ride.status == RideStatus.CANCELLED) DangerRed else PrimaryYellow,
                        trackColor = Color(0xFFE5E7EB)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Départ : ${ride.originAddress}", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Arrivée : ${ride.destAddress}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tarif : ${String.format(Locale.US, "%.2f", ride.finalPrice ?: ride.estimatedPrice)} TND",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = DarkBg
                    )
                }
            }
        }

        if (ride != null) {
            item {
                GrandTunisMap(
                    originLat = ride.originLat ?: 36.8345,
                    originLng = ride.originLng ?: 10.1800,
                    destLat = ride.destLat ?: 36.8008,
                    destLng = ride.destLng ?: 10.1865,
                    originTitle = ride.originAddress,
                    destTitle = ride.destAddress,
                    height = 200.dp
                )
            }
        }

        if (ride != null && ride.driverName != null) {
            item {
                ElevatedCard(containerColor = DarkBg) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Votre Chauffeur", fontSize = 11.sp, color = PrimaryYellow, fontWeight = FontWeight.Bold)
                            Text(ride.driverName, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            Text(
                                "${ride.vehicleType ?: VehicleType.MOTO} • ${ride.driverPlate ?: "TU"} • ${ride.driverPhone ?: ""}",
                                fontSize = 12.sp,
                                color = Color.LightGray
                            )
                        }
                        FilledIconButton(
                            onClick = { onOpenChat(ride.id, ride.driverName) },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = PrimaryYellow, contentColor = DarkBg)
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = "Chat")
                        }
                    }
                }
            }
        }

        if (ride != null) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    if (ride.status == RideStatus.PENDING || ride.status == RideStatus.ACCEPTED) {
                        OutlinedButton(
                            onClick = { viewModel.cancelRide(ride.id) },
                            modifier = Modifier.weight(1f).height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DangerRed),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
                        ) {
                            Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Annuler", fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
                        onClick = { showSosDialog = true },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, WarningAmber),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFB45309))
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Urgence SOS", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (ride?.status == RideStatus.COMPLETED && !state.ratingSubmitted) {
            item {
                ElevatedCard {
                    Text("Course terminée ! Notez votre chauffeur", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { selectedStars = star }) {
                                Icon(
                                    imageVector = if (star <= selectedStars) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = "$star étoiles",
                                    tint = PrimaryYellow,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Commentaire (optionnel)") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    YellowButton(
                        text = "Confirmer paiement Cash & Noter",
                        isLoading = state.isLoading,
                        onClick = { viewModel.submitRatingAndPayment(ride.id, selectedStars, comment) }
                    )
                }
            }
        }

        if (ride?.status == RideStatus.COMPLETED && state.ratingSubmitted || ride?.status == RideStatus.CANCELLED) {
            item {
                YellowButton(text = "Nouvelle course", onClick = onBackHome)
            }
        }
    }

    if (showSosDialog) {
        AlertDialog(
            onDismissRequest = { showSosDialog = false },
            title = { Text("Alerte SOS MotoTaxi", color = DangerRed, fontWeight = FontWeight.Black) },
            text = {
                Text("En cas d'urgence en Tunisie :\n• Police : 197\n• Protection Civile : 198\n• SAMU : 190\n\nVotre position est enregistrée sur la course #$rideId.")
            },
            confirmButton = {
                Button(
                    onClick = { showSosDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White)
                ) {
                    Text("Fermer")
                }
            }
        )
    }
}

@Composable
fun ClientHistoryScreen(
    viewModel: ClientViewModel,
    customerId: Long,
    onRideClick: (Long) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var filterStatus by remember { mutableStateOf<RideStatus?>(null) }

    LaunchedEffect(customerId) {
        viewModel.loadHistory(customerId)
    }

    val filtered = remember(state.history, filterStatus) {
        if (filterStatus == null) state.history else state.history.filter { it.status == filterStatus }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBg)
            .padding(16.dp)
    ) {
        Text("Historique des courses", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = filterStatus == null,
                    onClick = { filterStatus = null },
                    label = { Text("Toutes") }
                )
            }
            items(listOf(RideStatus.COMPLETED, RideStatus.IN_PROGRESS, RideStatus.PENDING, RideStatus.CANCELLED)) { st ->
                FilterChip(
                    selected = filterStatus == st,
                    onClick = { filterStatus = st },
                    label = { Text(st.name) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = PrimaryYellow)
            }
        } else if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Aucune course trouvée", color = TextMuted)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { ride ->
                    RideSummaryCard(ride = ride, onClick = { onRideClick(ride.id) })
                }
            }
        }
    }
}

@Composable
fun RideSummaryCard(ride: RideResponse, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Course #${ride.id} • ${ride.vehicleType ?: VehicleType.MOTO}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                RideStatusBadge(ride.status)
            }
            Text("De : ${ride.originAddress}", fontSize = 12.sp, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("À : ${ride.destAddress}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(ride.requestedAt.take(16).replace("T", " "), fontSize = 11.sp, color = TextMuted)
                Text(
                    "${String.format(Locale.US, "%.2f", ride.finalPrice ?: ride.estimatedPrice)} TND",
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkBg
                )
            }
        }
    }
}

@Composable
fun ClientProfileScreen(
    viewModel: ClientViewModel,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(Unit) { viewModel.loadProfile() }

    var firstName by remember(state.userProfile) { mutableStateOf(state.userProfile?.firstName.orEmpty()) }
    var lastName by remember(state.userProfile) { mutableStateOf(state.userProfile?.lastName.orEmpty()) }
    var phone by remember(state.userProfile) { mutableStateOf(state.userProfile?.phone.orEmpty()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Mon Profil", style = MaterialTheme.typography.headlineMedium)

        ElevatedCard {
            if (state.message != null) {
                Text(state.message!!, color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
            }
            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("Prénom") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Nom") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Téléphone") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text("Email : ${state.userProfile?.email.orEmpty()}", fontSize = 12.sp, color = TextMuted)
            Spacer(modifier = Modifier.height(14.dp))
            YellowButton(
                text = "Enregistrer les modifications",
                isLoading = state.isLoading,
                onClick = { viewModel.updateProfile(firstName, lastName, phone) }
            )
        }

        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, DangerRed),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed)
        ) {
            Icon(Icons.Default.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Se déconnecter", fontWeight = FontWeight.Bold)
        }
    }
}
