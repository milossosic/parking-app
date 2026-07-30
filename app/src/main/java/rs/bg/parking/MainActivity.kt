package rs.bg.parking

import android.Manifest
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
import rs.bg.parking.ui.MainScreen
import rs.bg.parking.ui.theme.ParkingTheme

class MainActivity : ComponentActivity() {
    private val viewModel: ParkingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ParkingTheme {
                val plates by viewModel.plates.collectAsState()
                val selected by viewModel.selectedPlate.collectAsState()
                val suggested by viewModel.suggestedZone.collectAsState()
                val locationNote by viewModel.locationNote.collectAsState()
                val locating by viewModel.locating.collectAsState()
                val streetQuery by viewModel.streetQuery.collectAsState()
                val streetMatches by viewModel.streetMatches.collectAsState()

                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions(),
                ) { grants ->
                    val locationOk = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
                    if (locationOk) {
                        viewModel.detectZone()
                    }
                }

                val smsPermissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission(),
                ) {
                    // Payment will fall back to composer if denied.
                }

                LaunchedEffect(Unit) {
                    smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
                }

                MainScreen(
                    plates = plates,
                    selectedPlate = selected,
                    suggestedZone = suggested,
                    locationNote = locationNote,
                    locating = locating,
                    streetQuery = streetQuery,
                    streetMatches = streetMatches,
                    onAddPlate = viewModel::addPlate,
                    onSelectPlate = viewModel::selectPlate,
                    onRemovePlate = viewModel::removePlate,
                    onPay = viewModel::pay,
                    onExtend = viewModel::extendParking,
                    onDetectZone = {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            ),
                        )
                    },
                    onStreetQueryChange = viewModel::onStreetQueryChange,
                    onStreetMatchClick = viewModel::applyStreetMatch,
                )
            }
        }
    }
}
