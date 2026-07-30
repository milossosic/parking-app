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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import rs.bg.parking.data.ParkingZone
import rs.bg.parking.data.PlateStore
import rs.bg.parking.data.SmsSender
import rs.bg.parking.location.ZoneDetector

data class UiMessage(val text: String, val isError: Boolean = false)

class ParkingViewModel(application: Application) : AndroidViewModel(application) {
    private val store = PlateStore(application)

    val plates = store.plates.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val selectedPlate = store.selectedPlate.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _suggestedZone = MutableStateFlow<ParkingZone?>(null)
    val suggestedZone: StateFlow<ParkingZone?> = _suggestedZone.asStateFlow()

    private val _locationNote = MutableStateFlow<String?>(null)
    val locationNote: StateFlow<String?> = _locationNote.asStateFlow()

    private val _message = MutableStateFlow<UiMessage?>(null)
    val message: StateFlow<UiMessage?> = _message.asStateFlow()

    private val _locating = MutableStateFlow(false)
    val locating: StateFlow<Boolean> = _locating.asStateFlow()

    fun addPlate(raw: String) {
        viewModelScope.launch {
            val normalized = PlateStore.normalizePlate(raw)
            if (normalized == null) {
                _message.value = UiMessage("Unesi validnu tablicu (npr. BG123AB)", isError = true)
                return@launch
            }
            store.addPlate(normalized)
            _message.value = UiMessage("Dodata: $normalized")
        }
    }

    fun removePlate(plate: String) {
        viewModelScope.launch { store.removePlate(plate) }
    }

    fun selectPlate(plate: String) {
        viewModelScope.launch { store.selectPlate(plate) }
    }

    fun pay(zone: ParkingZone) {
        val plate = selectedPlate.value
        if (plate.isNullOrBlank()) {
            _message.value = UiMessage("Prvo dodaj / izaberi tablicu", isError = true)
            return
        }
        when (val result = SmsSender.sendOrCompose(getApplication(), zone.smsNumber, plate)) {
            is SmsSender.Result.Sent ->
                _message.value = UiMessage("SMS poslat na ${zone.smsNumber} ($plate)")
            is SmsSender.Result.OpenedComposer ->
                _message.value = UiMessage("Otvori SMS i potvrdi slanje na ${zone.smsNumber}")
            is SmsSender.Result.Failed ->
                _message.value = UiMessage(result.message, isError = true)
        }
    }

    fun extendParking(zone: ParkingZone) {
        when (SmsSender.sendOrCompose(getApplication(), zone.smsNumber, "*")) {
            is SmsSender.Result.Sent ->
                _message.value = UiMessage("Produženje (*) poslato na ${zone.smsNumber}")
            is SmsSender.Result.OpenedComposer ->
                _message.value = UiMessage("Otvori SMS i pošalji * na ${zone.smsNumber}")
            is SmsSender.Result.Failed ->
                _message.value = UiMessage("Neuspelo produženje", isError = true)
        }
    }

    fun detectZone() {
        val app = getApplication<Application>()
        val fine = ContextCompat.checkSelfPermission(app, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(app, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (fine != PackageManager.PERMISSION_GRANTED && coarse != PackageManager.PERMISSION_GRANTED) {
            _message.value = UiMessage("Potrebna je dozvola za lokaciju", isError = true)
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
                    _message.value = UiMessage("Nema GPS fix-a", isError = true)
                    return@launch
                }

                val suggestion = ZoneDetector.suggest(location.latitude, location.longitude)
                if (suggestion == null) {
                    _suggestedZone.value = null
                    _locationNote.value = "Nisi u Beogradu (prema GPS)."
                } else {
                    _suggestedZone.value = suggestion.zone
                    _locationNote.value = suggestion.confidenceNote
                }
            } catch (e: Exception) {
                _message.value = UiMessage("Greška lokacije: ${e.message}", isError = true)
            } finally {
                _locating.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
