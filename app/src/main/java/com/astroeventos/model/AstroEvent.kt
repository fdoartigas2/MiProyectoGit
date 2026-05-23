package com.astroeventos.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Represents an astronomical event
 */
@Parcelize
data class AstroEvent(
    val id: String,
    val title: String,
    val description: String,
    val dateTime: Long, // Unix timestamp in milliseconds
    val latitude: Double,
    val longitude: Double,
    val locationName: String,
    val eventType: EventType,
    val isVisible: Boolean = true
) : Parcelable

/**
 * Types of astronomical events
 */
enum class EventType(val displayName: String) : Parcelable {
    SUNRISE("Salida del Sol"),
    SUNSET("Puesta del Sol"),
    MOONRISE("Salida de la Luna"),
    MOONSET("Puesta de la Luna"),
    SOLAR_ECLIPSE("Eclipse Solar"),
    LUNAR_ECLIPSE("Eclipse Lunar"),
    NEW_MOON("Luna Nueva"),
    FIRST_QUARTER("Cuarto Creciente"),
    FULL_MOON("Luna Llena"),
    LAST_QUARTER("Cuarto Menguante"),
    METEOR_SHOWER("Lluvia de Meteoros"),
    PLANET_CONJUNCTION("Conjunción Planetaria"),
    EQUINOX("Equinoccio"),
    SOLSTICE("Solsticio"),
    DAWN("Amanecer Civil"),
    DUSK("Atardecer Civil")
}

/**
 * Filter type for displaying events
 */
enum class EventFilter(val displayName: String, val days: Int) {
    DAILY("Diario", 1),
    WEEKLY("Semanal", 7),
    MONTHLY("Mensual", 30)
}

/**
 * User location data
 */
data class UserLocation(
    val latitude: Double,
    val longitude: Double,
    val altitude: Double? = null,
    val accuracy: Float? = null,
    val timestamp: Long = System.currentTimeMillis()
)
