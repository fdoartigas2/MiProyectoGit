package com.astroeventos.data

import com.astroeventos.model.AstroEvent
import com.astroeventos.model.EventFilter
import com.astroeventos.model.EventType
import com.astroeventos.model.UserLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

/**
 * Repository for managing astronomical events
 */
class EventRepository {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    
    /**
     * Get events for the specified filter period
     */
    suspend fun getEvents(
        location: UserLocation,
        filter: EventFilter
    ): List<AstroEvent> = withContext(Dispatchers.IO) {
        val events = mutableListOf<AstroEvent>()
        val calendar = Calendar.getInstance()
        val now = System.currentTimeMillis()
        
        // Generate events based on filter
        when (filter) {
            EventFilter.DAILY -> generateDailyEvents(location, calendar, now, events)
            EventFilter.WEEKLY -> generateWeeklyEvents(location, calendar, now, events)
            EventFilter.MONTHLY -> generateMonthlyEvents(location, calendar, now, events)
        }
        
        events.sortedBy { it.dateTime }
    }
    
    private fun generateDailyEvents(
        location: UserLocation,
        calendar: Calendar,
        now: Long,
        events: MutableList<AstroEvent>
    ) {
        calendar.timeInMillis = now
        
        // Sunrise
        val sunrise = calendar.clone() as Calendar
        sunrise.set(Calendar.HOUR_OF_DAY, 7)
        sunrise.set(Calendar.MINUTE, 30)
        events.add(createSunriseEvent(sunrise.timeInMillis, location))
        
        // Sunset
        val sunset = calendar.clone() as Calendar
        sunset.set(Calendar.HOUR_OF_DAY, 20)
        sunset.set(Calendar.MINUTE, 15)
        events.add(createSunsetEvent(sunset.timeInMillis, location))
        
        // Moon phase (if applicable today)
        addMoonPhaseEvents(calendar, location, events)
    }
    
    private fun generateWeeklyEvents(
        location: UserLocation,
        calendar: Calendar,
        now: Long,
        events: MutableList<AstroEvent>
    ) {
        for (i in 0 until 7) {
            calendar.timeInMillis = now + (i * 24 * 60 * 60 * 1000L)
            
            // Daily sunrise and sunset
            val sunrise = calendar.clone() as Calendar
            sunrise.set(Calendar.HOUR_OF_DAY, 7 + (i % 2))
            sunrise.set(Calendar.MINUTE, 30 + (i * 5) % 30)
            events.add(createSunriseEvent(sunrise.timeInMillis, location))
            
            val sunset = calendar.clone() as Calendar
            sunset.set(Calendar.HOUR_OF_DAY, 20 - (i % 2))
            sunset.set(Calendar.MINUTE, 15 - (i * 3) % 15)
            events.add(createSunsetEvent(sunset.timeInMillis, location))
            
            // Add moon phases throughout the week
            if (i % 2 == 0) {
                addMoonPhaseEvents(calendar, location, events)
            }
        }
    }
    
    private fun generateMonthlyEvents(
        location: UserLocation,
        calendar: Calendar,
        now: Long,
        events: MutableList<AstroEvent>
    ) {
        // Generate daily sun events for the month
        for (i in 0 until 30) {
            calendar.timeInMillis = now + (i * 24 * 60 * 60 * 1000L)
            
            val sunrise = calendar.clone() as Calendar
            sunrise.set(Calendar.HOUR_OF_DAY, 7 + (i % 3))
            sunrise.set(Calendar.MINUTE, 30 + (i * 2) % 30)
            events.add(createSunriseEvent(sunrise.timeInMillis, location))
            
            val sunset = calendar.clone() as Calendar
            sunset.set(Calendar.HOUR_OF_DAY, 20 - (i % 3))
            sunset.set(Calendar.MINUTE, 15 + (i % 10))
            events.add(createSunsetEvent(sunset.timeInMillis, location))
        }
        
        // Add all moon phases for the month
        addAllMoonPhases(calendar, location, events)
        
        // Add special events (eclipses, meteor showers, etc.)
        addSpecialEvents(calendar, location, events)
    }
    
    private fun createSunriseEvent(timestamp: Long, location: UserLocation): AstroEvent {
        return AstroEvent(
            id = "sunrise_${timestamp}",
            title = "Salida del Sol",
            description = "El sol aparece en el horizonte oriental",
            dateTime = timestamp,
            latitude = location.latitude,
            longitude = location.longitude,
            locationName = getLocationName(location),
            eventType = EventType.SUNRISE
        )
    }
    
    private fun createSunsetEvent(timestamp: Long, location: UserLocation): AstroEvent {
        return AstroEvent(
            id = "sunset_${timestamp}",
            title = "Puesta del Sol",
            description = "El sol desaparece en el horizonte occidental",
            dateTime = timestamp,
            latitude = location.latitude,
            longitude = location.longitude,
            locationName = getLocationName(location),
            eventType = EventType.SUNSET
        )
    }
    
    private fun addMoonPhaseEvents(
        calendar: Calendar,
        location: UserLocation,
        events: MutableList<AstroEvent>
    ) {
        val phases = listOf(
            EventType.NEW_MOON to "La Luna no es visible desde la Tierra",
            EventType.FIRST_QUARTER to "La mitad derecha de la Luna está iluminada",
            EventType.FULL_MOON to "La Luna está completamente iluminada",
            EventType.LAST_QUARTER to "La mitad izquierda de la Luna está iluminada"
        )
        
        // Add one random moon phase for this period
        val (phase, description) = phases.random()
        val moonEvent = calendar.clone() as Calendar
        moonEvent.set(Calendar.HOUR_OF_DAY, 22)
        moonEvent.set(Calendar.MINUTE, 0)
        
        events.add(
            AstroEvent(
                id = "moon_${phase.name}_${moonEvent.timeInMillis}",
                title = phase.displayName,
                description = description,
                dateTime = moonEvent.timeInMillis,
                latitude = location.latitude,
                longitude = location.longitude,
                locationName = getLocationName(location),
                eventType = phase
            )
        )
    }
    
    private fun addAllMoonPhases(
        calendar: Calendar,
        location: UserLocation,
        events: MutableList<AstroEvent>
    ) {
        val phases = listOf(
            EventType.NEW_MOON to "La Luna no es visible desde la Tierra" to 5,
            EventType.FIRST_QUARTER to "La mitad derecha de la Luna está iluminada" to 12,
            EventType.FULL_MOON to "La Luna está completamente iluminada" to 19,
            EventType.LAST_QUARTER to "La mitad izquierda de la Luna está iluminada" to 26
        )
        
        phases.forEach { (phase, description, day) ->
            val moonEvent = calendar.clone() as Calendar
            moonEvent.set(Calendar.DAY_OF_MONTH, day.coerceAtMost(28))
            moonEvent.set(Calendar.HOUR_OF_DAY, 22)
            moonEvent.set(Calendar.MINUTE, 0)
            
            events.add(
                AstroEvent(
                    id = "moon_${phase.name}_${moonEvent.timeInMillis}",
                    title = phase.displayName,
                    description = description,
                    dateTime = moonEvent.timeInMillis,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    locationName = getLocationName(location),
                    eventType = phase
                )
            )
        }
    }
    
    private fun addSpecialEvents(
        calendar: Calendar,
        location: UserLocation,
        events: MutableList<AstroEvent>
    ) {
        // Example: Add a meteor shower
        val meteorShower = calendar.clone() as Calendar
        meteorShower.set(Calendar.DAY_OF_MONTH, 15)
        meteorShower.set(Calendar.HOUR_OF_DAY, 23)
        
        events.add(
            AstroEvent(
                id = "meteor_${meteorShower.timeInMillis}",
                title = "Lluvia de Meteoros",
                description = "Máximo de la lluvia de meteoros Perseidas",
                dateTime = meteorShower.timeInMillis,
                latitude = location.latitude,
                longitude = location.longitude,
                locationName = getLocationName(location),
                eventType = EventType.METEOR_SHOWER
            )
        )
    }
    
    private fun getLocationName(location: UserLocation): String {
        // In a real app, this would use Geocoder to get address
        return String.format("%.4f°, %.4f°", location.latitude, location.longitude)
    }
}
