package rs.bg.parking.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import rs.bg.parking.data.ParkingSchedule
import rs.bg.parking.data.ParkingZone

private sealed class ConfirmAction {
    data class Pay(val zone: ParkingZone) : ConfirmAction()
    data class Extend(val zone: ParkingZone) : ConfirmAction()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainScreen(
    plates: List<String>,
    selectedPlate: String?,
    suggestedZone: ParkingZone?,
    locationNote: String?,
    locating: Boolean,
    onAddPlate: (String) -> Unit,
    onSelectPlate: (String) -> Unit,
    onRemovePlate: (String) -> Unit,
    onPay: (ParkingZone) -> Unit,
    onExtend: (ParkingZone) -> Unit,
    onDetectZone: () -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var lastZone by remember { mutableStateOf<ParkingZone?>(null) }
    var confirmAction by remember { mutableStateOf<ConfirmAction?>(null) }
    var plateRequiredDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface,
                    ),
                ),
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            Text(
                text = "Parking BG",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "SMS plaćanje zona u Beogradu",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(Modifier.height(24.dp))

            SectionLabel("Tablica")
            Spacer(Modifier.height(8.dp))

            if (plates.isEmpty()) {
                Text(
                    text = "Dodaj tablicu da bi platio parking jednim klikom.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                plates.forEach { plate ->
                    PlateChip(
                        plate = plate,
                        selected = plate == selectedPlate,
                        onClick = { onSelectPlate(plate) },
                        onRemove = { onRemovePlate(plate) },
                    )
                }
                AddPlateChip(onClick = { showAddDialog = true })
            }

            Spacer(Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionLabel("Zona")
                TextButton(
                    onClick = onDetectZone,
                    enabled = !locating,
                    contentPadding = PaddingValues(horizontal = 8.dp),
                ) {
                    if (locating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            Icons.Default.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(if (locating) "Tražim…" else "Osveži")
                }
            }

            AnimatedVisibility(
                visible = locationNote != null,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Text(
                    text = locationNote.orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            }

            val zones = listOf(
                ParkingZone.PURPLE,
                ParkingZone.RED,
                ParkingZone.WHITE,
                ParkingZone.YELLOW,
                ParkingZone.GREEN,
                ParkingZone.BLUE_HOUR,
                ParkingZone.BLUE_DAY,
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                zones.chunked(2).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        row.forEach { zone ->
                            ZoneButton(
                                zone = zone,
                                highlighted = zone == suggestedZone,
                                enabled = true,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (selectedPlate.isNullOrBlank()) {
                                        plateRequiredDialog = true
                                    } else {
                                        lastZone = zone
                                        confirmAction = ConfirmAction.Pay(zone)
                                    }
                                },
                            )
                        }
                        if (row.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            val extendZone = lastZone ?: suggestedZone
            Button(
                onClick = {
                    when {
                        extendZone == null -> Unit
                        selectedPlate.isNullOrBlank() -> plateRequiredDialog = true
                        else -> confirmAction = ConfirmAction.Extend(extendZone)
                    }
                },
                enabled = extendZone != null,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Icon(Icons.Default.Schedule, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (extendZone != null) {
                        "Produži (*) → ${extendZone.smsNumber}"
                    } else {
                        "Produži parking (*)"
                    },
                )
            }

            Spacer(Modifier.height(8.dp))
        }
    }

    if (showAddDialog) {
        AddPlateDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { raw ->
                onAddPlate(raw)
                showAddDialog = false
            },
        )
    }

    if (plateRequiredDialog) {
        AlertDialog(
            onDismissRequest = { plateRequiredDialog = false },
            title = { Text("Nema tablice") },
            text = { Text("Prvo dodaj i izaberi registarsku oznaku.") },
            confirmButton = {
                TextButton(onClick = { plateRequiredDialog = false }) { Text("U redu") }
            },
        )
    }

    confirmAction?.let { action ->
        val zone = when (action) {
            is ConfirmAction.Pay -> action.zone
            is ConfirmAction.Extend -> action.zone
        }
        val plate = selectedPlate.orEmpty()
        val hours = ParkingSchedule.status(zone)
        ConfirmPaymentDialog(
            plate = plate,
            zone = zone,
            isExtend = action is ConfirmAction.Extend,
            hours = hours,
            onDismiss = { confirmAction = null },
            onConfirm = {
                confirmAction = null
                when (action) {
                    is ConfirmAction.Pay -> onPay(action.zone)
                    is ConfirmAction.Extend -> onExtend(action.zone)
                }
            },
        )
    }
}

@Composable
private fun ConfirmPaymentDialog(
    plate: String,
    zone: ParkingZone,
    isExtend: Boolean,
    hours: ParkingSchedule.Status,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    var readyToSend by remember { mutableStateOf(hours.isCharged) }
    val ready = Color(0xFF4A6B58)
    val idle = Color(0xFF6B7280)
    val containerColor by animateColorAsState(
        targetValue = if (readyToSend) ready else idle,
        animationSpec = tween(420),
        label = "confirmBtnColor",
    )
    val scale by animateFloatAsState(
        targetValue = if (readyToSend) 1f else 0.98f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "confirmBtnScale",
    )

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = if (isExtend) "PRODUŽENJE" else "PLAĆANJE",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                letterSpacing = 1.6.sp,
            )

            Spacer(Modifier.height(14.dp))

            LicensePlateBadge(plate = plate)

            Spacer(Modifier.height(10.dp))

            ZoneBadge(zone = zone)

            Spacer(Modifier.height(22.dp))

            Button(
                onClick = {
                    when {
                        readyToSend -> onConfirm()
                        else -> readyToSend = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
                colors = ButtonDefaults.buttonColors(
                    containerColor = containerColor,
                    contentColor = Color.White,
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 2.dp,
                ),
                shape = RoundedCornerShape(16.dp),
            ) {
                AnimatedContent(
                    targetState = readyToSend,
                    transitionSpec = {
                        (fadeIn(tween(280)) + scaleIn(
                            initialScale = 0.92f,
                            animationSpec = tween(280),
                        )) togetherWith
                            (fadeOut(tween(180)) + scaleOut(
                                targetScale = 1.04f,
                                animationSpec = tween(180),
                            ))
                    },
                    label = "confirmBtnLabel",
                ) { sending ->
                    Text(
                        text = if (sending) {
                            "Pošalji SMS"
                        } else {
                            "Van vremena naplate"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        letterSpacing = 0.3.sp,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.18f),
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                ),
            ) {
                Text(
                    text = if (readyToSend && !hours.isCharged) "Ipak ne" else "Otkaži",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun LicensePlateBadge(plate: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .border(1.5.dp, Color(0xFF1A2332).copy(alpha = 0.75f), RoundedCornerShape(7.dp))
            .background(Color(0xFFF7F7F2))
            .padding(end = 12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(26.dp)
                .height(38.dp)
                .background(Color(0xFF003399).copy(alpha = 0.88f)),
        ) {
            Text(
                text = "SRB",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 7.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = plate,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            letterSpacing = 1.sp,
            color = Color(0xFF1A2332).copy(alpha = 0.82f),
        )
    }
}

@Composable
private fun ZoneBadge(zone: ParkingZone) {
    val shape = RoundedCornerShape(10.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(shape)
            .background(zone.color.copy(alpha = 0.72f))
            .border(1.dp, zone.accent.copy(alpha = 0.18f), shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(50))
                .background(zone.accent.copy(alpha = 0.85f)),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = zone.label,
            color = zone.onColor.copy(alpha = 0.78f),
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "·",
            color = zone.onColor.copy(alpha = 0.35f),
            fontSize = 12.sp,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "${zone.durationHint} · ${zone.smsNumber}",
            color = zone.onColor.copy(alpha = 0.55f),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        letterSpacing = 1.2.sp,
    )
}

@Composable
private fun PlateChip(
    plate: String,
    selected: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(48.dp)
            .clip(shape)
            .background(
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant,
            )
            .border(
                width = if (selected) 0.dp else 1.dp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 4.dp),
    ) {
        Text(
            text = plate,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = if (selected) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurface,
        )
        IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Ukloni",
                tint = if (selected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f)
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun AddPlateChip(onClick: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.primary, shape)
            .clickable(onClick = onClick),
    ) {
        Icon(
            Icons.Default.Add,
            contentDescription = "Dodaj tablicu",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun ZoneButton(
    zone: ParkingZone,
    highlighted: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    val borderColor = when {
        highlighted -> zone.accent
        else -> zone.accent.copy(alpha = 0.22f)
    }
    Row(
        modifier = modifier
            .height(84.dp)
            .clip(shape)
            .background(zone.color.copy(alpha = if (enabled) 1f else 0.5f))
            .border(1.5.dp, borderColor, shape)
            .clickable(enabled = enabled, onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxSize()
                .background(zone.accent.copy(alpha = if (enabled) 1f else 0.4f)),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = zone.label,
                color = zone.onColor.copy(alpha = if (enabled) 1f else 0.55f),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = zone.durationHint,
                    color = zone.onColor.copy(alpha = 0.55f),
                    fontSize = 12.sp,
                )
                Text(
                    text = zone.smsNumber,
                    color = zone.onColor.copy(alpha = 0.85f),
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@Composable
private fun AddPlateDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nova tablica") },
        text = {
            Column {
                Text(
                    text = "Upis kao na tablici, bez razmaka. Ćirilika/latinica sa dijakriticima (Š Č Ć Ž Đ).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = text,
                    onValueChange = {
                        text = it.uppercase()
                        error = null
                    },
                    singleLine = true,
                    label = { Text("npr. BG123AB") },
                    isError = error != null,
                    supportingText = error?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Characters,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (text.isBlank() || text.replace("\\s".toRegex(), "").length < 4) {
                                error = "Unesi validnu tablicu"
                            } else {
                                onConfirm(text)
                            }
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (text.isBlank() || text.replace("\\s".toRegex(), "").length < 4) {
                        error = "Unesi validnu tablicu"
                    } else {
                        onConfirm(text)
                    }
                },
            ) { Text("Sačuvaj") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Otkaži") }
        },
    )
}
