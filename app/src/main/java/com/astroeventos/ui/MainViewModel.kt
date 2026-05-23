package com.astroeventos.ui

import android.app.Application
import androidx.lifecycle.*
import com.astroeventos.data.EventRepository
import com.astroeventos.data.LocationManager
import com.astroeventos.model.AstroEvent
import com.astroeventos.model.EventFilter
import com.astroeventos.model.UserLocation
import kotlinx.coroutines.launch

sealed class LocationStatus {
    object Loading : LocationStatus()
    data class Success(val locationInfo: String) : LocationStatus()
    data class Error(val message: String) : LocationStatus()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val locationManager = LocationManager(application)
    private lateinit var eventRepository: EventRepository

    private val _events = MutableLiveData<List<AstroEvent>>()
    val events: LiveData<List<AstroEvent>> = _events

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _locationStatus = MutableLiveData<LocationStatus>()
    val locationStatus: LiveData<LocationStatus> = _locationStatus
    
    // Expose address from LocationManager for UI
    val address: LiveData<String> = locationManager.address

    var currentFilter: EventFilter = EventFilter.DAILY
        private set

    fun setFilter(filter: EventFilter) {
        currentFilter = filter
        loadEvents()
    }

    fun loadLocation() {
        viewModelScope.launch {
            _locationStatus.value = LocationStatus.Loading
            _isLoading.value = true

            val location = locationManager.requestFreshLocation()
            
            if (location != null) {
                // Get address from reverse geocoding
                val address = locationManager.getCurrentAddress() 
                    ?: String.format("%.4f°, %.4f°", location.latitude, location.longitude)
                
                _locationStatus.value = LocationStatus.Success(address)
                loadEvents(location)
            } else {
                // Use default location (e.g., Madrid) if GPS fails
                val defaultLocation = UserLocation(40.4168, -3.7038)
                val defaultAddress = "Ubicación por defecto: Madrid, España"
                _locationStatus.value = LocationStatus.Success(defaultAddress)
                loadEvents(defaultLocation)
            }
        }
    }

    private fun loadEvents(location: UserLocation? = null) {
        viewModelScope.launch {
            _isLoading.value = true
            
            try {
                // Initialize repository with locationManager to get cached address
                eventRepository = EventRepository(locationManager)
                
                val loc = location ?: locationManager.getCurrentLocation() 
                    ?: UserLocation(40.4168, -3.7038) // Default to Madrid
                
                val eventsList = eventRepository.getEvents(loc, currentFilter)
                _events.value = eventsList
            } catch (e: Exception) {
                _locationStatus.value = LocationStatus.Error(
                    "Error al cargar eventos: ${e.message}"
                )
            } finally {
                _isLoading.value = false
            }
        }
    }
}
