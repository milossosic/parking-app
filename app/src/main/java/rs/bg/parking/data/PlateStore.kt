package rs.bg.parking.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "parking_prefs")

class PlateStore(private val context: Context) {
    private val platesKey = stringSetPreferencesKey("plates")
    private val selectedKey = stringPreferencesKey("selected_plate")
    private val themeKey = stringPreferencesKey("theme")

    val plates: Flow<List<String>> = context.dataStore.data.map { prefs ->
        prefs[platesKey].orEmpty().sorted()
    }

    val selectedPlate: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[selectedKey]
    }

    val themeId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[themeKey].orEmpty()
    }

    suspend fun addPlate(raw: String) {
        val plate = normalizePlate(raw) ?: return
        context.dataStore.edit { prefs ->
            val current = prefs[platesKey].orEmpty().toMutableSet()
            current.add(plate)
            prefs[platesKey] = current
            prefs[selectedKey] = plate
        }
    }

    suspend fun removePlate(plate: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[platesKey].orEmpty().toMutableSet()
            current.remove(plate)
            prefs[platesKey] = current
            if (prefs[selectedKey] == plate) {
                val next = current.firstOrNull()
                if (next == null) prefs.remove(selectedKey) else prefs[selectedKey] = next
            }
        }
    }

    suspend fun selectPlate(plate: String) {
        context.dataStore.edit { prefs ->
            prefs[selectedKey] = plate
        }
    }

    suspend fun setThemeId(id: String) {
        context.dataStore.edit { prefs ->
            prefs[themeKey] = id
        }
    }

    companion object {
        fun normalizePlate(raw: String): String? {
            val cleaned = raw
                .uppercase()
                .replace("\\s+".toRegex(), "")
                .replace("-", "")
                .trim()
            if (cleaned.length < 4) return null
            return cleaned
        }
    }
}
