package com.focusflight.app.data

import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class Airport(
    val code: String,
    val city: String,
    val country: String,
    val lat: Double,
    val lon: Double,
    // Normalized coords on our stylized Europe map (0..1)
    val mapX: Float,
    val mapY: Float
)

data class Passenger(
    val name: String,
    val seat: String,
    val activity: String,
    val isUser: Boolean = false
)

data class CabinEvent(
    val timeLabel: String,
    val message: String
)

data class FlightPlan(
    val origin: Airport,
    val destination: Airport,
    val distanceKm: Int,
    val durationSeconds: Long,
    val userSeat: String,
    val passengers: List<Passenger>,
    val blockedPackages: Set<String>
)

object AirportCatalog {
    val all = listOf(
        Airport("BRU", "Bruxelles", "Belgique", 50.9010, 4.4844, 0.44f, 0.50f),
        Airport("CDG", "Paris", "France", 49.0097, 2.5479, 0.41f, 0.58f),
        Airport("MAN", "Manchester", "Royaume-Uni", 53.3537, -2.2750, 0.29f, 0.37f),
        Airport("LHR", "Londres", "Royaume-Uni", 51.4700, -0.4543, 0.33f, 0.47f),
        Airport("AMS", "Amsterdam", "Pays-Bas", 52.3105, 4.7683, 0.46f, 0.43f),
        Airport("FRA", "Francfort", "Allemagne", 50.0379, 8.5622, 0.56f, 0.53f),
        Airport("ZRH", "Zurich", "Suisse", 47.4647, 8.5492, 0.56f, 0.65f),
        Airport("GVA", "Genève", "Suisse", 46.2381, 6.1090, 0.50f, 0.68f),
        Airport("NCE", "Nice", "France", 43.6584, 7.2159, 0.53f, 0.77f),
        Airport("BCN", "Barcelone", "Espagne", 41.2974, 2.0833, 0.39f, 0.85f),
        Airport("MAD", "Madrid", "Espagne", 40.4983, -3.5676, 0.24f, 0.87f),
        Airport("LIS", "Lisbonne", "Portugal", 38.7742, -9.1342, 0.11f, 0.90f),
        Airport("FCO", "Rome", "Italie", 41.8003, 12.2389, 0.67f, 0.83f),
        Airport("MXP", "Milan", "Italie", 45.6306, 8.7281, 0.57f, 0.71f),
        Airport("VIE", "Vienne", "Autriche", 48.1103, 16.5697, 0.76f, 0.60f),
        Airport("BER", "Berlin", "Allemagne", 52.3667, 13.5033, 0.68f, 0.42f),
        Airport("CPH", "Copenhague", "Danemark", 55.6180, 12.6560, 0.66f, 0.26f),
        Airport("DUB", "Dublin", "Irlande", 53.4213, -6.2701, 0.19f, 0.37f),
        Airport("ATH", "Athènes", "Grèce", 37.9364, 23.9445, 0.89f, 0.90f),
        Airport("WAW", "Varsovie", "Pologne", 52.1657, 20.9671, 0.85f, 0.43f)
    )

    fun distanceKm(a: Airport, b: Airport): Int {
        val r = 6371.0
        val dLat = Math.toRadians(b.lat - a.lat)
        val dLon = Math.toRadians(b.lon - a.lon)
        val lat1 = Math.toRadians(a.lat)
        val lat2 = Math.toRadians(b.lat)
        val h = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        val km = 2 * r * asin(sqrt(h))
        return km.toInt().coerceAtLeast(15)
    }

    /** Approximate flight duration at ~820 km/h cruise + 15 min takeoff/landing buffer. */
    fun estimateDurationSeconds(distanceKm: Int): Long {
        val hours = distanceKm / 820.0
        val totalMinutes = (hours * 60.0 + 15.0).toLong().coerceIn(20L, 600L)
        return totalMinutes * 60L
    }

    fun bearingDegrees(a: Airport, b: Airport): Float {
        val dx = b.mapX - a.mapX
        val dy = b.mapY - a.mapY
        val angleRad = atan2(dy.toDouble(), dx.toDouble())
        return Math.toDegrees(angleRad).toFloat() + 90f
    }

    private val passengerNames = listOf(
        "Lucas M.", "Chloé D.", "Noah V.", "Emma L.", "Hugo B.",
        "Léa R.", "Théo P.", "Camille G.", "Nathan S.", "Manon T.",
        "Tom K.", "Inès C.", "Louis W.", "Sarah F.", "Arthur N.",
        "Jade H.", "Maxime J.", "Zoé A.", "Alex B.", "Clara E."
    )

    private val activities = listOf(
        "Regarde par le hublot",
        "Écoute de la musique",
        "Travaille / Révise",
        "Lit un livre",
        "Se repose",
        "Écrit des notes"
    )

    fun generatePassengers(seed: Int, userSeat: String): List<Passenger> {
        val rng = kotlin.random.Random(seed)
        val seats = buildList {
            for (row in 1..12) {
                for (col in listOf("A", "B", "C", "D", "E", "F")) {
                    add("$row$col")
                }
            }
        }.filter { it != userSeat }.shuffled(rng)

        val othersCount = rng.nextInt(10, 17)
        val others = (0 until othersCount).map { i ->
            Passenger(
                name = passengerNames[i % passengerNames.size],
                seat = seats[i],
                activity = activities[rng.nextInt(activities.size)],
                isUser = false
            )
        }
        return listOf(Passenger("Vous", userSeat, "En vol concentré", isUser = true)) + others
    }
}

fun formatCountdown(secondsLeft: Long): String {
    val s = secondsLeft.coerceAtLeast(0L)
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return "%d:%02d:%02d".format(h, m, sec)
}
