package com.focusflight.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.focusflight.app.ui.theme.AccentBlue
import com.focusflight.app.ui.theme.BgDark
import com.focusflight.app.ui.theme.CardBorder
import com.focusflight.app.ui.theme.CardDark
import com.focusflight.app.ui.theme.TextPrimary
import com.focusflight.app.ui.theme.TextSecondary
import com.focusflight.app.util.SystemUtils

@Composable
fun AppBlockerScreen(
    selectedPackages: Set<String>,
    onTogglePackage: (String) -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current
    val allApps = remember { SystemUtils.getLaunchableApps(context) }
    var search by remember { mutableStateOf("") }

    val filtered = remember(search, allApps) {
        if (search.isBlank()) allApps
        else allApps.filter { it.label.contains(search, ignoreCase = true) }
    }

    val hasUsagePermission = SystemUtils.hasUsageStatsPermission(context)
    val hasDndPermission = SystemUtils.isDndPermissionGranted(context)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Text(
            text = "Applications bloquées",
            color = TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Sélectionne les apps interdites pendant le vol.",
            color = TextSecondary,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (!hasUsagePermission) {
            OutlinedButton(
                onClick = { SystemUtils.openUsageStatsSettings(context) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Autoriser l'accès à l'utilisation (requis)", color = Color(0xFFF5C451))
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (!hasDndPermission) {
            OutlinedButton(
                onClick = { SystemUtils.openDndPermissionSettings(context) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Autoriser Ne pas déranger (optionnel)", color = AccentBlue)
            }
            Spacer(modifier = Modifier.height(6.dp))
        }

        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Rechercher une application...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CardDark)
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
        ) {
            items(filtered, key = { it.packageName }) { app ->
                val checked = selectedPackages.contains(app.packageName)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTogglePackage(app.packageName) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.label, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text(app.packageName, color = TextSecondary, fontSize = 11.sp)
                    }
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onTogglePackage(app.packageName) },
                        colors = CheckboxDefaults.colors(checkedColor = AccentBlue)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
        ) {
            Text(
                text = "Valider (${selectedPackages.size} bloquée${if (selectedPackages.size > 1) "s" else ""})",
                color = Color(0xFF0E1420),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}
