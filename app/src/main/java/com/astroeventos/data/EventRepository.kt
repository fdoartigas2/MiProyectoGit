package com.astroeventos.data

import android.util.Log
import com.astroeventos.model.AstroEvent
import com.astroeventos.model.EventFilter
import com.astroeventos.model.EventType
import com.astroeventos.model.UserLocation
import com.astroeventos.util.AstronomicalCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

/**
 * Repository for managing astronomical events with real calculations
 */
class EventRepository(private val locationManager: LocationManager) {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    private val calculator = AstronomicalCalculator()
    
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
        
        // Get cached address from LocationManager (reverse geocoding)
        val locationName = locationManager.getCurrentAddress() 
            ?: String.format("%.4f°, %.4f°", location.latitude, location.longitude)
        
        Log.d("EventRepository", "Generando eventos para: $locationName")
        
        // Generate events based on filter
        when (filter) {
            EventFilter.DAILY -> generateDailyEvents(location, locationName, calendar, now, events)
            EventFilter.WEEKLY -> generateWeeklyEvents(location, locationName, calendar, now, events)
            EventFilter.MONTHLY -> generateMonthlyEvents(location, locationName, calendar, now, events)
        }
        
        events.sortedBy { it.dateTime }
    }
    
    private fun generateDailyEvents(
        location: UserLocation,
        locationName: String,
        calendar: Calendar,
        now: Long,
        events: MutableList<AstroEvent>
    ) {
        calendar.timeInMillis = now
        
        // Calculate real sunrise time
        val sunriseTime = calculator.calculateSunrise(location.latitude, location.longitude, calendar)
        if (sunriseTime != null) {
            events.add(createSunriseEvent(sunriseTime, location, locationName))
        }
        
        // Calculate real sunset time
        val sunsetTime = calculator.calculateSunset(location.latitude, location.longitude, calendar)
        if (sunsetTime != null) {
            events.add(createSunsetEvent(sunsetTime, location, locationName))
        }
        
        // Calculate moon phase for today
        addMoonPhaseEvents(calendar, location, locationName, events)
        
        // Add twilight events
        addTwilightEvents(calendar, location, locationName, events)
    }
    
    private fun generateWeeklyEvents(
        location: UserLocation,
        locationName: String,
        calendar: Calendar,
        now: Long,
        events: MutableList<AstroEvent>
    ) {
        for (i in 0 until 7) {
            val dayCalendar = Calendar.getInstance().apply {
                timeInMillis = now + (i * 24 * 60 * 60 * 1000L)
            }
            
            // Daily sunrise and sunset with real calculations
            val sunriseTime = calculator.calculateSunrise(location.latitude, location.longitude, dayCalendar)
            if (sunriseTime != null) {
                events.add(createSunriseEvent(sunriseTime, location, locationName))
            }
            
            val sunsetTime = calculator.calculateSunset(location.latitude, location.longitude, dayCalendar)
            if (sunsetTime != null) {
                events.add(createSunsetEvent(sunsetTime, location, locationName))
            }
            
            // Add moon phases throughout the week
            if (i % 2 == 0) {
                addMoonPhaseEvents(dayCalendar, location, locationName, events)
            }
        }
    }
    
    private fun generateMonthlyEvents(
        location: UserLocation,
        locationName: String,
        calendar: Calendar,
        now: Long,
        events: MutableList<AstroEvent>
    ) {
        // Generate daily sun events for the month with real calculations
        for (i in 0 until 30) {
            val dayCalendar = Calendar.getInstance().apply {
                timeInMillis = now + (i * 24 * 60 * 60 * 1000L)
            }
            
            val sunriseTime = calculator.calculateSunrise(location.latitude, location.longitude, dayCalendar)
            if (sunriseTime != null) {
                events.add(createSunriseEvent(sunriseTime, location, locationName))
            }
            
            val sunsetTime = calculator.calculateSunset(location.latitude, location.longitude, dayCalendar)
            if (sunsetTime != null) {
                events.add(createSunsetEvent(sunsetTime, location, locationName))
            }
        }
        
        // Add all moon phases for the month with real calculations
        addAllMoonPhases(calendar, location, locationName, events)
        
        // Add special events (eclipses, meteor showers, etc.)
        addSpecialEvents(calendar, location, locationName, events)
    }
    
    private fun createSunriseEvent(timestamp: Long, location: UserLocation, locationName: String): AstroEvent {
        return AstroEvent(
            id = "sunrise_${timestamp}",
            title = "Salida del Sol",
            description = "El sol aparece en el horizonte oriental",
            dateTime = timestamp,
            latitude = location.latitude,
            longitude = location.longitude,
            locationName = locationName,
            eventType = EventType.SUNRISE
        )
    }
    
    private fun createSunsetEvent(timestamp: Long, location: UserLocation, locationName: String): AstroEvent {
        return AstroEvent(
            id = "sunset_${timestamp}",
            title = "Puesta del Sol",
            description = "El sol desaparece en el horizonte occidental",
            dateTime = timestamp,
            latitude = location.latitude,
            longitude = location.longitude,
            locationName = locationName,
            eventType = EventType.SUNSET
        )
    }
    
    private fun addTwilightEvents(
        calendar: Calendar,
        location: UserLocation,
        locationName: String,
        events: MutableList<AstroEvent>
    ) {
        // Add dawn (astronomical twilight)
        val dawnTime = calculator.calculateDawn(location.latitude, location.longitude, calendar)
        if (dawnTime != null) {
            events.add(
                AstroEvent(
                    id = "dawn_${dawnTime}",
                    title = "Amanecer Astronómico",
                    description = "Inicio del crepúsculo matutino, ideal para observación astronómica",
                    dateTime = dawnTime,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    locationName = locationName,
                    eventType = EventType.DAWN
                )
            )
        }
        
        // Add dusk (astronomical twilight)
        val duskTime = calculator.calculateDusk(location.latitude, location.longitude, calendar)
        if (duskTime != null) {
            events.add(
                AstroEvent(
                    id = "dusk_${duskTime}",
                    title = "Anochecer Astronómico",
                    description = "Fin del crepúsculo vespertino, comienza la noche astronómica",
                    dateTime = duskTime,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    locationName = locationName,
                    eventType = EventType.DUSK
                )
            )
        }
    }
    
    private fun addMoonPhaseEvents(
        calendar: Calendar,
        location: UserLocation,
        locationName: String,
        events: MutableList<AstroEvent>
    ) {
        // Calculate real moon phase
        val moonPhase = calculator.calculateMoonPhase(calendar)
        val phaseInfo = getMoonPhaseInfo(moonPhase)
        
        val moonEvent = calendar.clone() as Calendar
        moonEvent.set(Calendar.HOUR_OF_DAY, 22)
        moonEvent.set(Calendar.MINUTE, 0)
        
        events.add(
            AstroEvent(
                id = "moon_${moonPhase.name}_${moonEvent.timeInMillis}",
                title = phaseInfo.first,
                description = phaseInfo.second,
                dateTime = moonEvent.timeInMillis,
                latitude = location.latitude,
                longitude = location.longitude,
                locationName = locationName,
                eventType = phaseInfo.third
            )
        )
    }
    
    private fun addAllMoonPhases(
        calendar: Calendar,
        location: UserLocation,
        locationName: String,
        events: MutableList<AstroEvent>
    ) {
        // Calculate real moon phases for the next 30 days
        for (i in 0 until 30) {
            val dayCalendar = Calendar.getInstance().apply {
                timeInMillis = calendar.timeInMillis + (i * 24 * 60 * 60 * 1000L)
            }
            
            val moonPhase = calculator.calculateMoonPhase(dayCalendar)
            val phaseInfo = getMoonPhaseInfo(moonPhase)
            
            // Only add significant phase changes
            if (moonPhase == AstronomicalCalculator.MoonPhase.NEW_MOON ||
                moonPhase == AstronomicalCalculator.MoonPhase.FIRST_QUARTER ||
                moonPhase == AstronomicalCalculator.MoonPhase.FULL_MOON ||
                moonPhase == AstronomicalCalculator.MoonPhase.LAST_QUARTER) {
                
                val moonEvent = dayCalendar.clone() as Calendar
                moonEvent.set(Calendar.HOUR_OF_DAY, 22)
                moonEvent.set(Calendar.MINUTE, 0)
                
                events.add(
                    AstroEvent(
                        id = "moon_${moonPhase.name}_${moonEvent.timeInMillis}",
                        title = phaseInfo.first,
                        description = phaseInfo.second,
                        dateTime = moonEvent.timeInMillis,
                        latitude = location.latitude,
                        longitude = location.longitude,
                        locationName = locationName,
                        eventType = phaseInfo.third
                    )
                )
            }
        }
    }
    
    private fun getMoonPhaseInfo(phase: AstronomicalCalculator.MoonPhase): Triple<String, String, EventType> {
        return when (phase) {
            AstronomicalCalculator.MoonPhase.NEW_MOON -> 
                Triple("Luna Nueva", "La Luna no es visible desde la Tierra", EventType.NEW_MOON)
            AstronomicalCalculator.MoonPhase.WAXING_CRESCENT -> 
                Triple("Luna Creciente", "La Luna comienza a ser visible como una fina media luna", EventType.WAXING_CRESCENT)
            AstronomicalCalculator.MoonPhase.FIRST_QUARTER -> 
                Triple("Cuarto Creciente", "La mitad derecha de la Luna está iluminada", EventType.FIRST_QUARTER)
            AstronomicalCalculator.MoonPhase.WAXING_GIBBOUS -> 
                Triple("Luna Gibosa Creciente", "Más de la mitad de la Luna está iluminada", EventType.WAXING_GIBBOUS)
            AstronomicalCalculator.MoonPhase.FULL_MOON -> 
                Triple("Luna Llena", "La Luna está completamente iluminada", EventType.FULL_MOON)
            AstronomicalCalculator.MoonPhase.WANING_GIBBOUS -> 
                Triple("Luna Gibosa Menguante", "La Luna comienza a disminuir su iluminación", EventType.WANING_GIBBOUS)
            AstronomicalCalculator.MoonPhase.LAST_QUARTER -> 
                Triple("Cuarto Menguante", "La mitad izquierda de la Luna está iluminada", EventType.LAST_QUARTER)
            AstronomicalCalculator.MoonPhase.WANING_CRESCENT -> 
                Triple("Luna Menguante", "La Luna es visible como una fina media luna antes de la Luna Nueva", EventType.WANING_CRESCENT)
        }
    }
    
    private fun addSpecialEvents(
        calendar: Calendar,
        location: UserLocation,
        locationName: String,
        events: MutableList<AstroEvent>
    ) {
        // Check for solar eclipses
        val solarEclipse = calculator.checkSolarEclipse(calendar)
        if (solarEclipse != null) {
            events.add(
                AstroEvent(
                    id = "solar_eclipse_${calendar.timeInMillis}",
                    title = "Eclipse Solar",
                    description = solarEclipse,
                    dateTime = calendar.timeInMillis,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    locationName = locationName,
                    eventType = EventType.SOLAR_ECLIPSE
                )
            )
        }
        
        // Check for lunar eclipses
        val lunarEclipse = calculator.checkLunarEclipse(calendar)
        if (lunarEclipse != null) {
            events.add(
                AstroEvent(
                    id = "lunar_eclipse_${calendar.timeInMillis}",
                    title = "Eclipse Lunar",
                    description = lunarEclipse,
                    dateTime = calendar.timeInMillis,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    locationName = locationName,
                    eventType = EventType.LUNAR_ECLIPSE
                )
            )
        }
        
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
                locationName = locationName,
                eventType = EventType.METEOR_SHOWER
            )
        )
    }
}
