package rs.bg.parking

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import rs.bg.parking.data.ParkingZone
import rs.bg.parking.data.PlateStore
import rs.bg.parking.data.SmsSender
import rs.bg.parking.data.StreetZoneIndex
import rs.bg.parking.location.GpsStreetResolver
import rs.bg.parking.location.ZoneDetector
import rs.bg.parking.ui.theme.AppTheme

class ParkingViewModel(application: Application) : AndroidViewModel(application) {
    private val store = PlateStore(application)
    private val streetIndex = StreetZoneIndex.get(application)
    private val gpsResolver = GpsStreetResolver(streetIndex)

    val plates = store.plates.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val selectedPlate = store.selectedPlate.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val theme = store.themeId
        .map { AppTheme.fromId(it.ifBlank { null }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppTheme.Ink)

    private val _suggestedZone = MutableStateFlow<ParkingZone?>(null)
    val suggestedZone: StateFlow<ParkingZone?> = _suggestedZone.asStateFlow()

    private val _locationNote = MutableStateFlow<String?>(null)
    val locationNote: StateFlow<String?> = _locationNote.asStateFlow()

    private val _locating = MutableStateFlow(false)
    val locating: StateFlow<Boolean> = _locating.asStateFlow()

    fun addPlate(raw: String) {
        viewModelScope.launch {
            val normalized = PlateStore.normalizePlate(raw) ?: return@launch
            store.addPlate(normalized)
        }
    }

    fun removePlate(plate: String) {
        viewModelScope.launch { store.removePlate(plate) }
    }

    fun selectPlate(plate: String) {
        viewModelScope.launch { store.selectPlate(plate) }
    }

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch { store.setThemeId(theme.id) }
    }

    fun pay(zone: ParkingZone) {
        val plate = selectedPlate.value ?: return
        SmsSender.sendOrCompose(getApplication(), zone.smsNumber, plate)
    }

    fun extendParking(zone: ParkingZone) {
        SmsSender.sendOrCompose(getApplication(), zone.smsNumber, "*")
    }

    fun onLocationPermissionDenied() {
        _locationNote.value = "Potrebna je dozvola za lokaciju."
    }

    fun detectZone() {
        val app = getApplication<Application>()
        val fine = ContextCompat.checkSelfPermission(app, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(app, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine != PackageManager.PERMISSION_GRANTED && coarse != PackageManager.PERMISSION_GRANTED) {
            onLocationPermissionDenied()
            return
        }

        viewModelScope.launch {
            _locating.value = true
            try {
                val client = LocationServices.getFusedLocationProviderClient(app)
                val cts = CancellationTokenSource()
                val location = client.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cts.token,
                ).await()

                if (location == null) {
                    _locationNote.value = "Lokacija nije dostupna. Probaj napolju / uključi GPS."
                    return@launch
                }

                val lat = location.latitude
                val lng = location.longitude
                val resolved = withContext(Dispatchers.IO) {
                    gpsResolver.resolve(app, lat, lng)
                }

                val match = resolved?.match
                if (match != null) {
                    _suggestedZone.value = match.zone
                    val sub = if (match.subzone.isNotBlank()) {
                        " · ${match.subzone}"
                    } else {
                        ""
                    }
                    _locationNote.value =
                        "${match.street}$sub → ${match.zoneLabel}"
                } else if (resolved != null && resolved.isAmbiguous) {
                    _suggestedZone.value = null
                    val zoneWords = resolved.ambiguousZones.joinToString(" ili ") { zone ->
                        zone.label.substringBefore(' ').lowercase()
                    }
                    _locationNote.value =
                        "${resolved.geocodedStreet}: $zoneWords — proveri znak na mestu."
                } else {
                    val suggestion = ZoneDetector.suggest(lat, lng)
                    if (suggestion == null) {
                        _suggestedZone.value = null
                        _locationNote.value = "Lokacija van Beograda / zona nije prepoznata."
                    } else {
                        _suggestedZone.value = suggestion.zone
                        _locationNote.value =
                            "Približan predlog: ${suggestion.confidenceNote}"
                    }
                }
            } catch (e: Exception) {
                _locationNote.value = "Greška lokacije: ${e.message}"
            } finally {
                _locating.value = false
            }
        }
    }
}
