package com.astroeventos.util

import astronomy.Astronomy
import astronomy.Observer
import java.util.*

/**
 * Utilidad para cálculos astronómicos reales usando Astronomy Engine
 */
object AstronomicalCalculator {
    
    /**
     * Calcula la salida y puesta del sol para una fecha y ubicación específicas
     */
    fun calculateSunTimes(
        latitude: Double,
        longitude: Double,
        elevation: Double = 0.0,
        date: Date = Date()
    ): SunTimes {
        val observer = Observer(latitude, longitude, elevation)
        val theDate = toAstronomyDate(date)
        
        val sunrise = Astronomy.SearchSunrise(observer, theDate, 1.0)
        val sunset = Astronomy.SearchSunset(observer, theDate, 1.0)
        
        return SunTimes(
            sunrise = if (sunrise.status == astronomy.AstroStatus.Success) fromAstronomyDate(sunrise.time) else null,
            sunset = if (sunset.status == astronomy.AstroStatus.Success) fromAstronomyDate(sunset.time) else null
        )
    }
    
    /**
     * Calcula la fase lunar actual
     */
    fun calculateMoonPhase(date: Date = Date()): MoonPhaseInfo {
        val theDate = toAstronomyDate(date)
        val phase = Astronomy.MoonPhase(theDate)
        val illumination = Astronomy.Illumination(theDate)
        
        val phaseName = when {
            phase < 1.0 -> "Luna Nueva"
            phase < 7.4 -> "Creciente"
            phase < 14.8 -> "Llena"
            phase < 22.1 -> "Menguante"
            else -> "Luna Nueva"
        }
        
        return MoonPhaseInfo(
            phase = phase,
            phaseName = phaseName,
            illumination = illumination.fraction
        )
    }
    
    /**
     * Calcula la salida y puesta de la luna
     */
    fun calculateMoonTimes(
        latitude: Double,
        longitude: Double,
        elevation: Double = 0.0,
        date: Date = Date()
    ): MoonTimes {
        val observer = Observer(latitude, longitude, elevation)
        val theDate = toAstronomyDate(date)
        
        val moonrise = Astronomy.SearchMoonrise(observer, theDate, 1.0)
        val moonset = Astronomy.SearchMoonset(observer, theDate, 1.0)
        
        return MoonTimes(
            moonrise = if (moonrise.status == astronomy.AstroStatus.Success) fromAstronomyDate(moonrise.time) else null,
            moonset = if (moonset.status == astronomy.AstroStatus.Success) fromAstronomyDate(moonset.time) else null
        )
    }
    
    /**
     * Busca eclipses solares en un rango de fechas
     */
    fun findSolarEclipses(startDate: Date, endDate: Date): List<EclipseInfo> {
        val eclipses = mutableListOf<EclipseInfo>()
        var currentDate = startDate
        
        while (currentDate.before(endDate)) {
            val theDate = toAstronomyDate(currentDate)
            val eclipse = Astronomy.SearchGlobalSolarEclipse(theDate)
            
            if (eclipse.status == astronomy.AstroStatus.Success) {
                eclipses.add(
                    EclipseInfo(
                        date = fromAstronomyDate(eclipse.peak),
                        type = getEclipseType(eclipse.kind),
                        visibility = "Variable según ubicación"
                    )
                )
                // Avanzar al menos un día después del eclipse encontrado
                currentDate = Date(fromAstronomyDate(eclipse.peak).time + 86400000)
            } else {
                // Avanzar un día
                currentDate = Date(currentDate.time + 86400000)
            }
        }
        
        return eclipses
    }
    
    /**
     * Busca eclipses lunares en un rango de fechas
     */
    fun findLunarEclipses(startDate: Date, endDate: Date): List<EclipseInfo> {
        val eclipses = mutableListOf<EclipseInfo>()
        var currentDate = startDate
        
        while (currentDate.before(endDate)) {
            val theDate = toAstronomyDate(currentDate)
            val eclipse = Astronomy.SearchLunarEclipse(theDate)
            
            if (eclipse.status == astronomy.AstroStatus.Success) {
                eclipses.add(
                    EclipseInfo(
                        date = fromAstronomyDate(eclipse.peak),
                        type = getEclipseType(eclipse.kind),
                        visibility = "Visible desde todo el hemisferio nocturno"
                    )
                )
                // Avanzar al menos un día después del eclipse encontrado
                currentDate = Date(fromAstronomyDate(eclipse.peak).time + 86400000)
            } else {
                // Avanzar un día
                currentDate = Date(currentDate.time + 86400000)
            }
        }
        
        return eclipses
    }
    
    /**
     * Calcula los crepúsculos (civil, náutico, astronómico)
     */
    fun calculateTwilights(
        latitude: Double,
        longitude: Double,
        elevation: Double = 0.0,
        date: Date = Date()
    ): TwilightTimes {
        val observer = Observer(latitude, longitude, elevation)
        val theDate = toAstronomyDate(date)
        
        val dawnCivil = Astronomy.SearchDaylightBegin(observer, theDate, -6.0)
        val duskCivil = Astronomy.SearchDaylightEnd(observer, theDate, -6.0)
        
        val dawnNautical = Astronomy.SearchDaylightBegin(observer, theDate, -12.0)
        val duskNautical = Astronomy.SearchDaylightEnd(observer, theDate, -12.0)
        
        val dawnAstronomical = Astronomy.SearchDaylightBegin(observer, theDate, -18.0)
        val duskAstronomical = Astronomy.SearchDaylightEnd(observer, theDate, -18.0)
        
        return TwilightTimes(
            civilDawn = if (dawnCivil.status == astronomy.AstroStatus.Success) fromAstronomyDate(dawnCivil.time) else null,
            civilDusk = if (duskCivil.status == astronomy.AstroStatus.Success) fromAstronomyDate(duskCivil.time) else null,
            nauticalDawn = if (dawnNautical.status == astronomy.AstroStatus.Success) fromAstronomyDate(dawnNautical.time) else null,
            nauticalDusk = if (duskNautical.status == astronomy.AstroStatus.Success) fromAstronomyDate(duskNautical.time) else null,
            astronomicalDawn = if (dawnAstronomical.status == astronomy.AstroStatus.Success) fromAstronomyDate(dawnAstronomical.time) else null,
            astronomicalDusk = if (duskAstronomical.status == astronomy.AstroStatus.Success) fromAstronomyDate(duskAstronomical.time) else null
        )
    }
    
    private fun toAstronomyDate(date: Date): astronomy.Date {
        val calendar = Calendar.getInstance().apply { time = date }
        return astronomy.Date(
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH) + 1,
            calendar.get(Calendar.DAY_OF_MONTH),
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            calendar.get(Calendar.SECOND).toDouble() + calendar.get(Calendar.MILLISECOND) / 1000.0
        )
    }
    
    private fun fromAstronomyDate(date: astronomy.Date): Date {
        val calendar = Calendar.getInstance().apply {
            set(date.year, date.month - 1, date.day, date.hour, date.minute, date.second.toInt())
            set(Calendar.MILLISECOND, ((date.second - date.second.toInt()) * 1000).toInt())
        }
        return calendar.time
    }
    
    private fun getEclipseType(kind: Int): String {
        return when (kind) {
            1 -> "Parcial"
            2 -> "Total"
            3 -> "Anular"
            4 -> "Híbrido"
            else -> "Desconocido"
        }
    }
}

/**
 * Datos de salida y puesta del sol
 */
data class SunTimes(
    val sunrise: Date?,
    val sunset: Date?
)

/**
 * Datos de salida y puesta de la luna
 */
data class MoonTimes(
    val moonrise: Date?,
    val moonset: Date?
)

/**
 * Información de fase lunar
 */
data class MoonPhaseInfo(
    val phase: Double,
    val phaseName: String,
    val illumination: Double
)

/**
 * Información de eclipse
 */
data class EclipseInfo(
    val date: Date,
    val type: String,
    val visibility: String
)

/**
 * Tiempos de crepúsculo
 */
data class TwilightTimes(
    val civilDawn: Date?,
    val civilDusk: Date?,
    val nauticalDawn: Date?,
    val nauticalDusk: Date?,
    val astronomicalDawn: Date?,
    val astronomicalDusk: Date?
)
