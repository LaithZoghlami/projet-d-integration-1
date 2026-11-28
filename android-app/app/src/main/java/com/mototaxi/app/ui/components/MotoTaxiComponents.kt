package com.mototaxi.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mototaxi.app.data.model.DriverStatus
import com.mototaxi.app.data.model.RideStatus
import com.mototaxi.app.data.model.VehicleType
import com.mototaxi.app.ui.theme.*

@Composable
fun MotoTaxiLogo(modifier: Modifier = Modifier, compact: Boolean = false) {
    Surface(
        modifier = modifier,
        color = DarkBg,
        shape = RoundedCornerShape(50),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 12.dp else 16.dp,
                vertical = if (compact) 6.dp else 8.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 22.dp else 26.dp)
                    .clip(CircleShape)
                    .background(PrimaryYellow),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TwoWheeler,
                    contentDescription = "MotoTaxi",
                    tint = DarkBg,
                    modifier = Modifier.size(if (compact) 14.dp else 16.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "MOTO",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = if (compact) 13.sp else 16.sp,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "TAXI",
                    color = PrimaryYellow,
                    fontWeight = FontWeight.Black,
                    fontSize = if (compact) 13.sp else 16.sp,
                    letterSpacing = (-0.5).sp
                )
            }
            Surface(
                color = PrimaryYellow.copy(alpha = 0.2f),
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = "TN",
                    color = PrimaryYellow,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@Composable
fun YellowButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = PrimaryYellow,
            contentColor = DarkBg,
            disabledContainerColor = PrimaryYellow.copy(alpha = 0.5f),
            disabledContentColor = DarkBg.copy(alpha = 0.6f)
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = DarkBg,
                strokeWidth = 2.5.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
        } else if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(text = text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun ElevatedCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CardBg,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, Color(0xFFF0F1F3))
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun RideStatusBadge(status: RideStatus) {
    val (bg, fg, label) = when (status) {
        RideStatus.PENDING -> Triple(Color(0xFFFEF3C7), Color(0xFF92400E), "En attente")
        RideStatus.ACCEPTED -> Triple(Color(0xFFDBEAFE), Color(0xFF1E40AF), "Acceptée")
        RideStatus.IN_PROGRESS -> Triple(Color(0xFFE0E7FF), Color(0xFF3730A3), "En cours")
        RideStatus.COMPLETED -> Triple(Color(0xFFD1FAE5), Color(0xFF065F46), "Terminée")
        RideStatus.CANCELLED -> Triple(Color(0xFFFEE2E2), Color(0xFF991B1B), "Annulée")
    }
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Text(
            text = label,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun DriverStatusBadge(status: DriverStatus) {
    val (bg, fg, label) = when (status) {
        DriverStatus.PENDING -> Triple(Color(0xFFFEF3C7), Color(0xFF92400E), "En attente")
        DriverStatus.VALIDATED -> Triple(Color(0xFFD1FAE5), Color(0xFF065F46), "Validé")
        DriverStatus.REFUSED -> Triple(Color(0xFFFEE2E2), Color(0xFF991B1B), "Refusé")
    }
    Surface(color = bg, shape = RoundedCornerShape(50)) {
        Text(
            text = label,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun VehicleTypeChip(
    type: VehicleType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (label, icon) = when (type) {
        VehicleType.MOTO -> "MotoTaxi" to Icons.Default.TwoWheeler
        VehicleType.TAXI -> "Taxi" to Icons.Default.LocalTaxi
        VehicleType.EXPRESS -> "Express" to Icons.Default.Bolt
    }
    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) DarkBg else Color.White,
        border = BorderStroke(1.5.dp, if (selected) PrimaryYellow else BorderGray),
        shadowElevation = if (selected) 3.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) PrimaryYellow else TextMuted,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                color = if (selected) Color.White else TextMain,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun StatCard(
    label: String,
    value: String,
    icon: ImageVector,
    accentColor: Color = PrimaryYellow,
    modifier: Modifier = Modifier
) {
    ElevatedCard(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextMain,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MotoTaxiTopBar(
    roleLabel: String,
    darkTheme: Boolean = false,
    onRefresh: (() -> Unit)? = null,
    onOpenServerSettings: () -> Unit,
    onLogout: () -> Unit,
    extraAction: (@Composable () -> Unit)? = null
) {
    var menuExpanded by remember { mutableStateOf(false) }

    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = if (darkTheme) DarkBg else Color.White,
            titleContentColor = if (darkTheme) Color.White else TextMain
        ),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MotoTaxiLogo(compact = true)
                Surface(
                    color = if (darkTheme) PrimaryYellow else Color(0xFFFEF3C7),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = roleLabel,
                        color = DarkBg,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        },
        actions = {
            extraAction?.invoke()
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu",
                        tint = if (darkTheme) Color.White else TextMain
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    if (onRefresh != null) {
                        DropdownMenuItem(
                            text = { Text("Actualiser") },
                            leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onRefresh()
                            }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Serveur Backend") },
                        leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onOpenServerSettings()
                        }
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Déconnexion", color = DangerRed, fontWeight = FontWeight.Bold) },
                        leadingIcon = { Icon(Icons.Default.Logout, contentDescription = null, tint = DangerRed) },
                        onClick = {
                            menuExpanded = false
                            onLogout()
                        }
                    )
                }
            }
        }
    )
}

@Composable
fun ServerSettingsDialog(
    currentUrl: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var urlText by remember(currentUrl) { mutableStateOf(currentUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("URL du Backend Spring Boot", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Par défaut sur émulateur Android : http://10.0.2.2:8080/api/\nSur téléphone réel via USB (adb reverse) : http://localhost:8080/api/",
                    fontSize = 12.sp,
                    color = TextMuted
                )
                OutlinedTextField(
                    value = urlText,
                    onValueChange = { urlText = it },
                    label = { Text("URL API") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = { urlText = "http://10.0.2.2:8080/api/" },
                        label = { Text("Émulateur", fontSize = 11.sp) }
                    )
                    AssistChip(
                        onClick = { urlText = "http://localhost:8080/api/" },
                        label = { Text("USB Localhost", fontSize = 11.sp) }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(urlText.trim()) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryYellow, contentColor = DarkBg)
            ) {
                Text("Enregistrer", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
