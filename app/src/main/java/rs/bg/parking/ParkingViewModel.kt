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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import rs.bg.parking.data.ParkingZone
import rs.bg.parking.data.PlateStore
import rs.bg.parking.data.SmsSender
import rs.bg.parking.data.StreetMatch
import rs.bg.parking.data.StreetZoneIndex
import rs.bg.parking.location.GpsStreetResolver
import rs.bg.parking.location.ZoneDetector

class ParkingViewModel(application: Application) : AndroidViewModel(application) {
    private val store = PlateStore(application)
    private val streetIndex = StreetZoneIndex.get(application)
    private val gpsResolver = GpsStreetResolver(streetIndex)

    val plates = store.plates.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val selectedPlate = store.selectedPlate.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _suggestedZone = MutableStateFlow<ParkingZone?>(null)
    val suggestedZone: StateFlow<ParkingZone?> = _suggestedZone.asStateFlow()

    private val _locationNote = MutableStateFlow<String?>(null)
    val locationNote: StateFlow<String?> = _locationNote.asStateFlow()

    private val _locating = MutableStateFlow(false)
    val locating: StateFlow<Boolean> = _locating.asStateFlow()

    private val _streetQuery = MutableStateFlow("")
    val streetQuery: StateFlow<String> = _streetQuery.asStateFlow()

    private val _streetMatches = MutableStateFlow<List<StreetMatch>>(emptyList())
    val streetMatches: StateFlow<List<StreetMatch>> = _streetMatches.asStateFlow()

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

    fun pay(zone: ParkingZone) {
        val plate = selectedPlate.value ?: return
        SmsSender.sendOrCompose(getApplication(), zone.smsNumber, plate)
    }

    fun extendParking(zone: ParkingZone) {
        SmsSender.sendOrCompose(getApplication(), zone.smsNumber, "*")
    }

    fun detectZone() {
        val app = getApplication<Application>()
        val fine = ContextCompat.checkSelfPermission(app, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(app, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine != PackageManager.PERMISSION_GRANTED && coarse != PackageManager.PERMISSION_GRANTED) {
            _locationNote.value = "Potrebna je dozvola za lokaciju."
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

                if (resolved != null) {
                    _suggestedZone.value = resolved.match.zone
                    _streetQuery.value = resolved.match.street
                    _streetMatches.value = listOf(resolved.match)
                    _locationNote.value =
                        "GPS ${"%.5f".format(lat)}, ${"%.5f".format(lng)}\n" +
                            "${resolved.source}: ${resolved.geocodedStreet}\n" +
                            "PS: ${resolved.match.street} → ${resolved.match.zoneLabel} → SMS ${resolved.match.zone.smsNumber}"
                } else {
                    val suggestion = ZoneDetector.suggest(lat, lng)
                    if (suggestion == null) {
                        _suggestedZone.value = null
                        _locationNote.value =
                            "GPS ${"%.5f".format(lat)}, ${"%.5f".format(lng)} — van BG / nema PS ulice."
                    } else {
                        _suggestedZone.value = suggestion.zone
                        _locationNote.value =
                            "GPS ${"%.5f".format(lat)}, ${"%.5f".format(lng)}\n" +
                                "Nema pouzdan PS match — grubi predlog: ${suggestion.confidenceNote}"
                    }
                }
            } catch (e: Exception) {
                _locationNote.value = "Greška lokacije: ${e.message}"
            } finally {
                _locating.value = false
            }
        }
    }

    fun onStreetQueryChange(query: String) {
        _streetQuery.value = query
        _streetMatches.value = streetIndex.search(query, limit = 8)
    }

    fun applyStreetMatch(match: StreetMatch) {
        _suggestedZone.value = match.zone
        _streetQuery.value = match.street
        _streetMatches.value = listOf(match)
        val sub = if (match.subzone.isNotBlank()) " · ${match.subzone}" else ""
        _locationNote.value =
            "PS: ${match.street} → ${match.zoneLabel}$sub → SMS ${match.zone.smsNumber}"
    }
}
