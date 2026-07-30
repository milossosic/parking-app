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
import rs.bg.parking.data.StreetMatch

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
    streetQuery: String,
    streetMatches: List<StreetMatch>,
    onAddPlate: (String) -> Unit,
    onSelectPlate: (String) -> Unit,
    onRemovePlate: (String) -> Unit,
    onPay: (ParkingZone) -> Unit,
    onExtend: (ParkingZone) -> Unit,
    onDetectZone: () -> Unit,
    onStreetQueryChange: (String) -> Unit,
    onStreetMatchClick: (StreetMatch) -> Unit,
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

            SectionLabel("Test ulice (Parking Servis)")
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = streetQuery,
                onValueChange = onStreetQueryChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("npr. Nemanjina, Resavska…") },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Search,
                ),
            )
            AnimatedVisibility(visible = streetMatches.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(vertical = 4.dp),
                ) {
                    streetMatches.forEach { match ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onStreetMatchClick(match) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = match.street,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = buildString {
                                    append(match.zoneLabel)
                                    if (match.subzone.isNotBlank()) {
                                        append(" · ")
                                        append(match.subzone)
                                    }
                                    append(" · ")
                                    append(match.zone.smsNumber)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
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
                    Text("Predloži GPS")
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
    val green = Color(0xFF2E7D32)
    val idle = Color(0xFF8A6A4A)
    val containerColor by animateColorAsState(
        targetValue = if (readyToSend) green else idle,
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
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Text(
                text = if (isExtend) "Produženje" else "Plaćanje",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.4.sp,
            )

            LicensePlateBadge(plate = plate)

            ZoneBadge(zone = zone)

            Button(
                onClick = {
                    when {
                        readyToSend -> onConfirm()
                        else -> readyToSend = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
                colors = ButtonDefaults.buttonColors(
                    containerColor = containerColor,
                    contentColor = Color.White,
                ),
                shape = RoundedCornerShape(14.dp),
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
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    )
                }
            }

            TextButton(onClick = onDismiss) {
                Text(if (readyToSend && !hours.isCharged) "Ipak ne" else "Otkaži")
            }
        }
    }
}

@Composable
private fun LicensePlateBadge(plate: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .border(2.dp, Color(0xFF1A2332), RoundedCornerShape(10.dp))
            .background(Color(0xFFF7F7F2))
            .padding(end = 16.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(36.dp)
                .height(56.dp)
                .background(Color(0xFF003399)),
        ) {
            Text(
                text = "SRB",
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = plate,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            letterSpacing = 1.5.sp,
            color = Color(0xFF1A2332),
        )
    }
}

@Composable
private fun ZoneBadge(zone: ParkingZone) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(zone.color)
            .padding(vertical = 16.dp, horizontal = 18.dp),
    ) {
        Text(
            text = zone.label.uppercase(),
            color = zone.onColor,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            letterSpacing = 0.8.sp,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${zone.durationHint}  ·  ${zone.smsNumber}",
            color = zone.onColor.copy(alpha = 0.85f),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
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
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .height(88.dp)
            .clip(shape)
            .background(zone.color.copy(alpha = if (enabled) 1f else 0.45f))
            .then(
                if (highlighted) {
                    Modifier.border(3.dp, Color.White.copy(alpha = 0.9f), shape)
                } else {
                    Modifier
                },
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = zone.label,
            color = zone.onColor,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = zone.durationHint,
                color = zone.onColor.copy(alpha = 0.85f),
                fontSize = 12.sp,
            )
            Text(
                text = zone.smsNumber,
                color = zone.onColor,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            )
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
