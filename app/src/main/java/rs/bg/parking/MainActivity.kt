package rs.bg.parking

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import rs.bg.parking.ui.MainScreen
import rs.bg.parking.ui.theme.ParkingTheme

class MainActivity : ComponentActivity() {
    private val viewModel: ParkingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val theme by viewModel.theme.collectAsState()
            ParkingTheme(theme = theme) {
                val plates by viewModel.plates.collectAsState()
                val selected by viewModel.selectedPlate.collectAsState()
                val suggested by viewModel.suggestedZone.collectAsState()
                val locationNote by viewModel.locationNote.collectAsState()
                val locating by viewModel.locating.collectAsState()

                val locationPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions(),
                ) { grants ->
                    val locationOk = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                    if (locationOk) {
                        viewModel.detectZone()
                    } else {
                        viewModel.onLocationPermissionDenied()
                    }
                }

                val smsPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission(),
                ) {
                    // Payment will fall back to composer if denied.
                }

                fun requestOrDetectZone() {
                    val fine = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.ACCESS_FINE_LOCATION,
                    )
                    val coarse = ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.ACCESS_COARSE_LOCATION,
                    )
                    if (fine == PackageManager.PERMISSION_GRANTED ||
                        coarse == PackageManager.PERMISSION_GRANTED
                    ) {
                        viewModel.detectZone()
                    } else {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            ),
                        )
                    }
                }

                LaunchedEffect(Unit) {
                    smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                    requestOrDetectZone()
                }

                MainScreen(
                    plates = plates,
                    selectedPlate = selected,
                    suggestedZone = suggested,
                    locationNote = locationNote,
                    locating = locating,
                    onAddPlate = viewModel::addPlate,
                    onSelectPlate = viewModel::selectPlate,
                    onRemovePlate = viewModel::removePlate,
                    onPay = viewModel::pay,
                    onExtend = viewModel::extendParking,
                    onDetectZone = { requestOrDetectZone() },
                    selectedTheme = theme,
                    onThemeChange = viewModel::setTheme,
                )
            }
        }
    }
}
