package com.astroeventos.ui

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.astroeventos.R
import com.astroeventos.databinding.ActivityEventDetailBinding
import com.astroeventos.model.AstroEvent
import com.astroeventos.model.EventType
import java.text.SimpleDateFormat
import java.util.*

class EventDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEventDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Detalle del Evento"

        val event = intent.getParcelableExtra<AstroEvent>("event")
        event?.let { displayEventDetails(it) }
    }

    private fun displayEventDetails(event: AstroEvent) {
        // Configurar color según tipo de evento
        val colorRes = when (event.type) {
            EventType.SUNRISE -> R.color.sunrise_color
            EventType.SUNSET -> R.color.sunset_color
            EventType.MOONRISE -> R.color.moonrise_color
            EventType.MOONSET -> R.color.moonset_color
            EventType.FULL_MOON -> R.color.full_moon_color
            EventType.NEW_MOON -> R.color.new_moon_color
            EventType.ECLIPSE_SOLAR -> R.color.eclipse_solar_color
            EventType.ECLIPSE_LUNAR -> R.color.eclipse_lunar_color
            else -> R.color.primary
        }

        val color = ContextCompat.getColor(this, colorRes)
        binding.eventTypeIcon.setBackgroundColor(color)

        // Establecer icono según tipo
        val iconRes = when (event.type) {
            EventType.SUNRISE -> "🌅"
            EventType.SUNSET -> "🌇"
            EventType.MOONRISE -> "🌙↑"
            EventType.MOONSET -> "🌙↓"
            EventType.FULL_MOON -> "🌕"
            EventType.NEW_MOON -> "🌑"
            EventType.ECLIPSE_SOLAR -> "🌒☀️"
            EventType.ECLIPSE_LUNAR -> "🌗🌕"
            else -> "⭐"
        }
        binding.eventTypeIcon.text = iconRes

        // Título y descripción
        binding.eventTitle.text = event.title
        binding.eventDescription.text = getEventDescription(event)

        // Fecha formateada
        val dateFormat = SimpleDateFormat("EEEE, dd 'de' MMMM 'de' yyyy", Locale("es", "ES"))
        binding.eventDate.text = dateFormat.format(event.dateTime)

        // Hora formateada
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        binding.eventTime.text = timeFormat.format(event.dateTime)

        // Lugar
        binding.eventLocation.text = event.location
        binding.eventCoordinates.text = String.format(
            Locale.getDefault(),
            "Lat: %.4f, Lon: %.4f",
            event.latitude,
            event.longitude
        )

        // Información adicional según tipo
        binding.additionalInfo.text = getAdditionalInfo(event)
    }

    private fun getEventDescription(event: AstroEvent): String {
        return when (event.type) {
            EventType.SUNRISE -> "El sol aparece por el horizonte este. Momento ideal para fotografía matutina."
            EventType.SUNSET -> "El sol desaparece por el horizonte oeste. Espectáculo visual garantizado."
            EventType.MOONRISE -> "La luna emerge sobre el horizonte. Visible durante la noche."
            EventType.MOONSET -> "La luna se oculta bajo el horizonte. Fin del período de visibilidad lunar."
            EventType.FULL_MOON -> "La luna está completamente iluminada. Máxima visibilidad nocturna."
            EventType.NEW_MOON -> "La luna no es visible desde la Tierra. Cielo oscuro ideal para observación estelar."
            EventType.ECLIPSE_SOLAR -> "La luna pasa frente al sol. Usar protección ocular adecuada."
            EventType.ECLIPSE_LUNAR -> "La tierra proyecta su sombra sobre la luna. Visible a simple vista."
            else -> "Evento astronómico programado."
        }
    }

    private fun getAdditionalInfo(event: AstroEvent): String {
        val sb = StringBuilder()
        
        sb.append("• Tipo: ${getEventTypeName(event.type)}\n")
        sb.append("• Duración estimada: ${getEventDuration(event.type)}\n")
        sb.append("• Visibilidad: ${getVisibilityInfo(event.type)}\n")
        
        if (event.type == EventType.ECLIPSE_SOLAR || event.type == EventType.ECLIPSE_LUNAR) {
            sb.append("• ⚠️ Importante: ${getEclipseWarning(event.type)}\n")
        }
        
        return sb.toString()
    }

    private fun getEventTypeName(type: EventType): String {
        return when (type) {
            EventType.SUNRISE -> "Salida del Sol"
            EventType.SUNSET -> "Puesta del Sol"
            EventType.MOONRISE -> "Salida de la Luna"
            EventType.MOONSET -> "Puesta de la Luna"
            EventType.FULL_MOON -> "Luna Llena"
            EventType.NEW_MOON -> "Luna Nueva"
            EventType.ECLIPSE_SOLAR -> "Eclipse Solar"
            EventType.ECLIPSE_LUNAR -> "Eclipse Lunar"
        }
    }

    private fun getEventDuration(type: EventType): String {
        return when (type) {
            EventType.SUNRISE, EventType.SUNSET -> "2-5 minutos"
            EventType.MOONRISE, EventType.MOONSET -> "3-7 minutos"
            EventType.FULL_MOON, EventType.NEW_MOON -> "Todo el día"
            EventType.ECLIPSE_SOLAR, EventType.ECLIPSE_LUNAR -> "1-3 horas"
        }
    }

    private fun getVisibilityInfo(type: EventType): String {
        return when (type) {
            EventType.SUNRISE, EventType.SUNSET -> "Visible en todo el hemisferio diurno"
            EventType.MOONRISE, EventType.MOONSET -> "Depende de la fase lunar"
            EventType.FULL_MOON -> "Visible toda la noche si el cielo está despejado"
            EventType.NEW_MOON -> "No visible"
            EventType.ECLIPSE_SOLAR -> "Visible solo en zona de totalidad/parcialidad"
            EventType.ECLIPSE_LUNAR -> "Visible desde todo el hemisferio nocturno"
        }
    }

    private fun getEclipseWarning(type: EventType): String {
        return when (type) {
            EventType.ECLIPSE_SOLAR -> "Nunca mires directamente al sol sin protección certificada"
            EventType.ECLIPSE_LUNAR -> "Seguro para observar a simple vista"
            else -> ""
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
