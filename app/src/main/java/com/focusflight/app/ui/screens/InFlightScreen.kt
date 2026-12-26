package com.focusflight.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusflight.app.data.FlightPlan
import com.focusflight.app.data.formatCountdown
import com.focusflight.app.ui.components.AirplaneWindowView
import com.focusflight.app.ui.components.LiveFlightMapView
import com.focusflight.app.ui.theme.AccentBlue
import com.focusflight.app.ui.theme.BgDark
import com.focusflight.app.ui.theme.CardBorder
import com.focusflight.app.ui.theme.CardDark
import com.focusflight.app.ui.theme.MoonGold
import com.focusflight.app.ui.theme.TextPrimary
import com.focusflight.app.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InFlightScreen(
    plan: FlightPlan,
    secondsLeft: Long,
    cloudOffset: Float,
    cabinSoundOn: Boolean,
    dndOn: Boolean,
    showWindow: Boolean,
    shutterClosed: Boolean,
    blockedNotice: String?,
    onDismissBlockedNotice: () -> Unit,
    onToggleCabinSound: () -> Unit,
    onToggleDnd: () -> Unit,
    onToggleWindowMap: () -> Unit,
    onToggleShutter: () -> Unit,
    onEndFlightEarly: () -> Unit
) {
    var showPassengers by remember { mutableStateOf(false) }
    var confirmEnd by remember { mutableStateOf(false) }

    val totalSec = plan.durationSeconds.coerceAtLeast(1L)
    val elapsedSec = (totalSec - secondsLeft).coerceIn(0L, totalSec)
    val progress = elapsedSec.toFloat() / totalSec.toFloat()
    val kmFlown = (plan.distanceKm * progress).toInt()
    val kmToGo = (plan.distanceKm - kmFlown).coerceAtLeast(0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header: CDG -> MAN  [IN FLIGHT]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${plan.origin.code}  →  ${plan.destination.code}",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.5.dp, AccentBlue, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "IN FLIGHT",
                    color = AccentBlue,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Main visual: Oval Window or Live Map
        if (showWindow) {
            AirplaneWindowView(
                progress = progress,
                cloudOffset = cloudOffset,
                shutterClosed = shutterClosed,
                onToggleShutter = onToggleShutter
            )
        } else {
            LiveFlightMapView(
                origin = plan.origin,
                destination = plan.destination,
                progress = progress
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Bottom control card (matching screenshots)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(CardDark)
                .border(1.dp, CardBorder, RoundedCornerShape(28.dp))
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "TIME TO LANDING",
                color = TextSecondary,
                fontSize = 12.sp,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = formatCountdown(secondsLeft),
                color = TextPrimary,
                fontSize = 48.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF2D323E))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(AccentBlue)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("$kmFlown km flown", color = TextSecondary, fontSize = 13.sp)
                Text("$kmToGo km to go", color = TextSecondary, fontSize = 13.sp)
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Row 1 of pills: Cabin sound | Do Not Disturb
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlightPillButton(
                    text = "🔊 Cabin sound",
                    active = cabinSoundOn,
                    modifier = Modifier.weight(1f),
                    onClick = onToggleCabinSound
                )
                FlightPillButton(
                    text = "🌙 Do Not Disturb",
                    active = dndOn,
                    accentDot = MoonGold,
                    modifier = Modifier.weight(1f),
                    onClick = onToggleDnd
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Row 2 of pills: Window/Map | Volet | Passagers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlightPillButton(
                    text = if (showWindow) "🗺 Map" else "🪟 Window",
                    active = !showWindow,
                    modifier = Modifier.weight(1f),
                    onClick = onToggleWindowMap
                )
                FlightPillButton(
                    text = if (shutterClosed) "Ouvrir volet" else "Fermer volet",
                    active = shutterClosed,
                    modifier = Modifier.weight(1f),
                    onClick = onToggleShutter
                )
                FlightPillButton(
                    text = "👥 ${plan.passengers.size}",
                    active = false,
                    modifier = Modifier.width(74.dp),
                    onClick = { showPassengers = true }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "End flight early",
                color = TextSecondary,
                fontSize = 14.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { confirmEnd = true }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }

    // Passengers simulation bottom sheet
    if (showPassengers) {
        ModalBottomSheet(
            onDismissRequest = { showPassengers = false },
            containerColor = CardDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Passagers à bord (${plan.passengers.size})",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Vol ${plan.origin.code} → ${plan.destination.code} · Votre siège : ${plan.userSeat}",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                ) {
                    items(plan.passengers) { p ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (p.isUser) "${p.name} (Toi)" else p.name,
                                    color = if (p.isUser) AccentBlue else TextPrimary,
                                    fontWeight = if (p.isUser) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp
                                )
                                Text(p.activity, color = TextSecondary, fontSize = 12.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(BgDark)
                                    .border(1.dp, if (p.isUser) AccentBlue else CardBorder, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(p.seat, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (confirmEnd) {
        AlertDialog(
            onDismissRequest = { confirmEnd = false },
            containerColor = CardDark,
            title = { Text("Quitter le vol ?", color = TextPrimary) },
            text = { Text("Tu vas atterrir en avance et désactiver le blocage d'applications.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmEnd = false
                        onEndFlightEarly()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE05D5D))
                ) { Text("Arrêter", color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { confirmEnd = false }) { Text("Continuer le vol", color = AccentBlue) }
            }
        )
    }

    if (blockedNotice != null) {
        AlertDialog(
            onDismissRequest = onDismissBlockedNotice,
            containerColor = CardDark,
            title = { Text("Application bloquée en vol", color = TextPrimary) },
            text = { Text("Reste concentré jusqu'à l'atterrissage à ${plan.destination.city} !", color = TextSecondary) },
            confirmButton = {
                Button(onClick = onDismissBlockedNotice) { Text("Retour au hublot") }
            }
        )
    }
}

@Composable
private fun FlightPillButton(
    text: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    accentDot: Color? = null,
    onClick: () -> Unit
) {
    val bg = if (active) AccentBlue else Color(0xFF1F232C)
    val fg = if (active) Color(0xFF0E1420) else TextPrimary
    val borderColor = if (active) AccentBlue else CardBorder

    Box(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}
