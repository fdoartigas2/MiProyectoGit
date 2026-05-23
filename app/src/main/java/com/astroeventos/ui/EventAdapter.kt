package com.astroeventos.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.astroeventos.R
import com.astroeventos.model.AstroEvent
import com.astroeventos.model.EventType
import java.text.SimpleDateFormat
import java.util.*

class EventAdapter(
    private val onItemClick: (AstroEvent) -> Unit
) : ListAdapter<AstroEvent, EventAdapter.EventViewHolder>(EventDiffCallback()) {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_event, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position), onItemClick)
    }

    class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val textTitle: TextView = itemView.findViewById(R.id.textEventTitle)
        private val textDate: TextView = itemView.findViewById(R.id.textEventDate)
        private val textTime: TextView = itemView.findViewById(R.id.textEventTime)
        private val textLocation: TextView = itemView.findViewById(R.id.textEventLocation)
        private val textDescription: TextView = itemView.findViewById(R.id.textEventDescription)
        private val textEventType: TextView = itemView.findViewById(R.id.textEventType)

        fun bind(event: AstroEvent, onItemClick: (AstroEvent) -> Unit) {
            textTitle.text = event.title
            textDate.text = dateFormat.format(Date(event.dateTime))
            textTime.text = timeFormat.format(Date(event.dateTime))
            textLocation.text = event.locationName
            textDescription.text = event.description
            textEventType.text = event.eventType.displayName

            // Set event type color
            val colorRes = when (event.eventType) {
                EventType.SUNRISE, EventType.SUNSET, EventType.DAWN, EventType.DUSK -> R.color.sun_events
                EventType.MOONRISE, EventType.MOONSET -> R.color.moon_events
                EventType.NEW_MOON, EventType.FIRST_QUARTER, 
                EventType.FULL_MOON, EventType.LAST_QUARTER,
                EventType.WAXING_CRESCENT, EventType.WAXING_GIBBOUS,
                EventType.WANING_GIBBOUS, EventType.WANING_CRESCENT -> R.color.moon_phases
                EventType.SOLAR_ECLIPSE, EventType.LUNAR_ECLIPSE -> R.color.eclipse_events
                else -> R.color.other_events
            }
            textEventType.setTextColor(ContextCompat.getColor(itemView.context, colorRes))

            itemView.setOnClickListener {
                onItemClick(event)
            }
        }
    }

    class EventDiffCallback : DiffUtil.ItemCallback<AstroEvent>() {
        override fun areItemsTheSame(oldItem: AstroEvent, newItem: AstroEvent): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: AstroEvent, newItem: AstroEvent): Boolean {
            return oldItem == newItem
        }
    }
}
