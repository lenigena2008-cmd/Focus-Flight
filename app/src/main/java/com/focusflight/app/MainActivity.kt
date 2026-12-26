package com.focusflight.app

import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.focusflight.app.audio.CabinSoundPlayer
import com.focusflight.app.data.AirportCatalog
import com.focusflight.app.data.FlightPlan
import com.focusflight.app.service.FlightBlockerService
import com.focusflight.app.ui.screens.AppBlockerScreen
import com.focusflight.app.ui.screens.ArrivalScreen
import com.focusflight.app.ui.screens.DestinationScreen
import com.focusflight.app.ui.screens.InFlightScreen
import com.focusflight.app.ui.theme.FocusFlightTheme
import com.focusflight.app.util.SystemUtils
import kotlinx.coroutines.delay

enum class AppScreen { DESTINATION, BLOCKER, IN_FLIGHT, ARRIVAL }

class MainActivity : ComponentActivity() {

    private val cabinSound = CabinSoundPlayer()
    private val blockedAttemptState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)

        setContent {
            FocusFlightTheme {
                var screen by remember { mutableStateOf(AppScreen.DESTINATION) }
                var origin by remember { mutableStateOf(AirportCatalog.all.first { it.code == "CDG" }) }
                var destination by remember { mutableStateOf(AirportCatalog.all.first { it.code == "MAN" }) }
                var userSeat by remember { mutableStateOf("12C") }
                var blockedPackages by remember { mutableStateOf(setOf<String>()) }

                var activePlan by remember { mutableStateOf<FlightPlan?>(null) }
                var secondsLeft by remember { mutableLongStateOf(0L) }
                var cloudOffset by remember { mutableFloatStateOf(0f) }
                var cabinSoundOn by remember { mutableStateOf(false) }
                var dndOn by remember { mutableStateOf(false) }
                var showWindow by remember { mutableStateOf(true) }
                var shutterClosed by remember { mutableStateOf(false) }
                var earlyExit by remember { mutableStateOf(false) }

                // Tick flight timer & drifting clouds while in flight
                LaunchedEffect(screen) {
                    if (screen == AppScreen.IN_FLIGHT) {
                        var subTicks = 0
                        while (screen == AppScreen.IN_FLIGHT && secondsLeft > 0) {
                            delay(200L)
                            cloudOffset += 0.014f
                            subTicks++
                            if (subTicks >= 5) {
                                subTicks = 0
                                secondsLeft = (secondsLeft - 1L).coerceAtLeast(0L)
                            }
                        }
                        if (screen == AppScreen.IN_FLIGHT && secondsLeft <= 0L) {
                            earlyExit = false
                            stopFlightEffects()
                            cabinSoundOn = false
                            dndOn = false
                            screen = AppScreen.ARRIVAL
                        }
                    }
                }

                when (screen) {
                    AppScreen.DESTINATION -> DestinationScreen(
                        origin = origin,
                        destination = destination,
                        userSeat = userSeat,
                        blockedCount = blockedPackages.size,
                        onOriginChange = { origin = it },
                        onDestinationChange = { destination = it },
                        onSeatChange = { userSeat = it },
                        onOpenBlocker = { screen = AppScreen.BLOCKER },
                        onTakeoff = {
                            val dist = AirportCatalog.distanceKm(origin, destination)
                            val dur = AirportCatalog.estimateDurationSeconds(dist)
                            val plan = FlightPlan(
                                origin = origin,
                                destination = destination,
                                distanceKm = dist,
                                durationSeconds = dur,
                                userSeat = userSeat,
                                passengers = AirportCatalog.generatePassengers(dist + dur.toInt(), userSeat),
                                blockedPackages = blockedPackages
                            )
                            activePlan = plan
                            secondsLeft = dur
                            showWindow = true
                            shutterClosed = false
                            earlyExit = false
                            startBlockerService(plan)
                            if (SystemUtils.isDndPermissionGranted(this@MainActivity)) {
                                dndOn = SystemUtils.setDoNotDisturb(this@MainActivity, true)
                            }
                            screen = AppScreen.IN_FLIGHT
                        }
                    )

                    AppScreen.BLOCKER -> AppBlockerScreen(
                        selectedPackages = blockedPackages,
                        onTogglePackage = { pkg ->
                            blockedPackages = if (blockedPackages.contains(pkg)) {
                                blockedPackages - pkg
                            } else {
                                blockedPackages + pkg
                            }
                        },
                        onDone = { screen = AppScreen.DESTINATION }
                    )

                    AppScreen.IN_FLIGHT -> activePlan?.let { plan ->
                        InFlightScreen(
                            plan = plan,
                            secondsLeft = secondsLeft,
                            cloudOffset = cloudOffset,
                            cabinSoundOn = cabinSoundOn,
                            dndOn = dndOn,
                            showWindow = showWindow,
                            shutterClosed = shutterClosed,
                            blockedNotice = blockedAttemptState.value,
                            onDismissBlockedNotice = { blockedAttemptState.value = null },
                            onToggleCabinSound = {
                                cabinSoundOn = !cabinSoundOn
                                if (cabinSoundOn) cabinSound.start() else cabinSound.stop()
                            },
                            onToggleDnd = {
                                if (!SystemUtils.isDndPermissionGranted(this@MainActivity)) {
                                    SystemUtils.openDndPermissionSettings(this@MainActivity)
                                } else {
                                    val target = !dndOn
                                    if (SystemUtils.setDoNotDisturb(this@MainActivity, target)) {
                                        dndOn = target
                                    }
                                }
                            },
                            onToggleWindowMap = { showWindow = !showWindow },
                            onToggleShutter = { shutterClosed = !shutterClosed },
                            onEndFlightEarly = {
                                earlyExit = true
                                stopFlightEffects()
                                cabinSoundOn = false
                                dndOn = false
                                screen = AppScreen.ARRIVAL
                            }
                        )
                    }

                    AppScreen.ARRIVAL -> activePlan?.let { plan ->
                        ArrivalScreen(
                            plan = plan,
                            earlyExit = earlyExit,
                            onNewFlight = { screen = AppScreen.DESTINATION }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val blockedPkg = intent?.getStringExtra(FlightBlockerService.EXTRA_BLOCKED_ATTEMPT)
        if (!blockedPkg.isNullOrBlank()) {
            blockedAttemptState.value = blockedPkg
        }
    }

    private fun startBlockerService(plan: FlightPlan) {
        val intent = Intent(this, FlightBlockerService::class.java).apply {
            putStringArrayListExtra(
                FlightBlockerService.EXTRA_BLOCKED_PACKAGES,
                ArrayList(plan.blockedPackages)
            )
            putExtra(
                FlightBlockerService.EXTRA_ROUTE_LABEL,
                "${plan.origin.code} → ${plan.destination.code}"
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun stopFlightEffects() {
        cabinSound.stop()
        SystemUtils.setDoNotDisturb(this, false)
        stopService(Intent(this, FlightBlockerService::class.java))
    }

    override fun onDestroy() {
        cabinSound.stop()
        super.onDestroy()
    }
}
