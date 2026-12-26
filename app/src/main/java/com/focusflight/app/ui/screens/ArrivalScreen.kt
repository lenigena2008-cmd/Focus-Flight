package com.focusflight.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.focusflight.app.data.FlightPlan
import com.focusflight.app.ui.theme.AccentBlue
import com.focusflight.app.ui.theme.BgDark
import com.focusflight.app.ui.theme.CardBorder
import com.focusflight.app.ui.theme.CardDark
import com.focusflight.app.ui.theme.TextPrimary
import com.focusflight.app.ui.theme.TextSecondary

@Composable
fun ArrivalScreen(
    plan: FlightPlan,
    earlyExit: Boolean,
    onNewFlight: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(CardDark)
                .border(1.dp, CardBorder, RoundedCornerShape(26.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (earlyExit) "Vol interrompu" else "Atterrissage réussi ✈️",
                color = if (earlyExit) Color(0xFFF5C451) else AccentBlue,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${plan.origin.code} → ${plan.destination.code}",
                color = TextPrimary,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Distance : ${plan.distanceKm} km · Siège ${plan.userSeat}",
                color = TextSecondary,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onNewFlight,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
            ) {
                Text(
                    text = "Planifier un nouveau vol",
                    color = Color(0xFF0E1420),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
