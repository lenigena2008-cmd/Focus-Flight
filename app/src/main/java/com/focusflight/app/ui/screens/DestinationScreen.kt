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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.EventSeat
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusflight.app.data.Airport
import com.focusflight.app.data.AirportCatalog
import com.focusflight.app.data.formatCountdown
import com.focusflight.app.ui.theme.AccentBlue
import com.focusflight.app.ui.theme.BgDark
import com.focusflight.app.ui.theme.CardBorder
import com.focusflight.app.ui.theme.CardDark
import com.focusflight.app.ui.theme.TextPrimary
import com.focusflight.app.ui.theme.TextSecondary
import com.focusflight.app.util.SystemUtils

@Composable
fun DestinationScreen(
    origin: Airport,
    destination: Airport,
    userSeat: String,
    blockedCount: Int,
    onOriginChange: (Airport) -> Unit,
    onDestinationChange: (Airport) -> Unit,
    onSeatChange: (String) -> Unit,
    onOpenBlocker: () -> Unit,
    onTakeoff: () -> Unit
) {
    val context = LocalContext.current
    var selectingOrigin by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }

    val distanceKm = AirportCatalog.distanceKm(origin, destination)
    val durationSec = AirportCatalog.estimateDurationSeconds(distanceKm)
    val airplaneOn = SystemUtils.isAirplaneModeOn(context)

    val seatOptions = listOf("4A", "7F", "10A", "12C", "14F", "18A")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text(
            text = "FocusFlight",
            color = TextPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Choisis ta destination et prépare ton vol",
            color = TextSecondary,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Route selection card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(CardDark)
                .border(1.dp, CardBorder, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AirportSelectorChip(
                    label = "DÉPART",
                    airport = origin,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selectingOrigin = true
                        showPicker = true
                    }
                )
                IconButton(
                    onClick = {
                        val tmp = origin
                        onOriginChange(destination)
                        onDestinationChange(tmp)
                    }
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Inverser", tint = AccentBlue)
                }
                AirportSelectorChip(
                    label = "ARRIVÉE",
                    airport = destination,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        selectingOrigin = false
                        showPicker = true
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("DISTANCE", color = TextSecondary, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text("$distanceKm km", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("DURÉE ESTIMÉE", color = TextSecondary, fontSize = 11.sp, letterSpacing = 1.sp)
                    Text(formatCountdown(durationSec), color = AccentBlue, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Seat picker
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.EventSeat, contentDescription = null, tint = AccentBlue)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Siège hublot : $userSeat", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            seatOptions.forEach { seat ->
                val selected = seat == userSeat
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) AccentBlue else CardDark)
                        .border(1.dp, if (selected) AccentBlue else CardBorder, RoundedCornerShape(12.dp))
                        .clickable { onSeatChange(seat) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = seat,
                        color = if (selected) Color(0xFF0E1420) else TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // App Blocker button
        OutlinedButton(
            onClick = onOpenBlocker,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Rounded.Block, contentDescription = null, tint = AccentBlue)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Bloquer des applications ($blockedCount sélectionnée${if (blockedCount > 1) "s" else ""})",
                color = TextPrimary
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Airplane mode shortcut button
        OutlinedButton(
            onClick = { SystemUtils.openAirplaneModeSettings(context) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Rounded.AirplanemodeActive, contentDescription = null, tint = if (airplaneOn) Color(0xFF5BD78A) else AccentBlue)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (airplaneOn) "Mode avion activé ✓" else "Activer le mode avion (réglages)",
                color = TextPrimary
            )
        }

        if (showPicker) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (selectingOrigin) "Choisir l'aéroport de départ" else "Choisir la destination",
                color = AccentBlue,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardDark)
                    .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            ) {
                items(AirportCatalog.all) { ap ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (selectingOrigin) {
                                    if (ap.code != destination.code) onOriginChange(ap)
                                } else {
                                    if (ap.code != origin.code) onDestinationChange(ap)
                                }
                                showPicker = false
                            }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${ap.city}, ${ap.country}", color = TextPrimary, fontSize = 14.sp)
                        Text(ap.code, color = AccentBlue, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onTakeoff,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
        ) {
            Icon(Icons.Rounded.FlightTakeoff, contentDescription = null, tint = Color(0xFF0E1420))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Décoller  ${origin.code} → ${destination.code}",
                color = Color(0xFF0E1420),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun AirportSelectorChip(
    label: String,
    airport: Airport,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(BgDark)
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Text(label, color = TextSecondary, fontSize = 10.sp, letterSpacing = 1.sp)
        Text(airport.code, color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(airport.city, color = TextSecondary, fontSize = 12.sp)
    }
}
