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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import rs.bg.parking.data.ParkingSchedule
import rs.bg.parking.data.ParkingZone
import rs.bg.parking.data.ZoneColors
import rs.bg.parking.ui.theme.AppTheme
import rs.bg.parking.ui.theme.LocalAppTheme

private sealed class ConfirmAction {
    data class Pay(val zone: ParkingZone) : ConfirmAction()
    data class Extend(val zone: ParkingZone) : ConfirmAction()
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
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
    selectedTheme: AppTheme,
    onThemeChange: (AppTheme) -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var lastZone by remember { mutableStateOf<ParkingZone?>(null) }
    var confirmAction by remember { mutableStateOf<ConfirmAction?>(null) }
    var plateRequiredDialog by remember { mutableStateOf(false) }
    val extendZone = lastZone ?: suggestedZone

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            Color.Transparent,
                        ),
                        center = Offset(120f, -40f),
                        radius = 920f,
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 16.dp, bottom = 12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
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
                    }
                    IconButton(onClick = { showSettings = true }) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = "Podešavanja",
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }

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
                    LocationNoteCard(
                        note = locationNote.orEmpty(),
                        suggestedZone = suggestedZone,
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

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    zones.forEach { zone ->
                        ZoneButton(
                            zone = zone,
                            highlighted = zone == suggestedZone,
                            enabled = true,
                            modifier = Modifier.fillMaxWidth(),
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
                }
            }

            ExtendBar(
                zone = extendZone,
                onClick = {
                    when {
                        extendZone == null -> Unit
                        selectedPlate.isNullOrBlank() -> plateRequiredDialog = true
                        else -> confirmAction = ConfirmAction.Extend(extendZone)
                    }
                },
            )
        }
    }

    if (showSettings) {
        SettingsSheet(
            selected = selectedTheme,
            onSelect = onThemeChange,
            onDismiss = { showSettings = false },
        )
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
        NoPlateSheet(
            onDismiss = { plateRequiredDialog = false },
            onAddPlate = {
                plateRequiredDialog = false
                showAddDialog = true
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
        ConfirmPaymentSheet(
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConfirmPaymentSheet(
    plate: String,
    zone: ParkingZone,
    isExtend: Boolean,
    hours: ParkingSchedule.Status,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    var readyToSend by remember { mutableStateOf(hours.isCharged) }
    val dark = LocalAppTheme.current.isDark
    val ready = if (dark) Color(0xFF6FCF97) else Color(0xFF2F6B45)
    val readyContent = if (dark) Color(0xFF141210) else Color.White
    val warn = if (dark) Color(0xFFE0B44A) else Color(0xFFB8860B)
    val warnContent = if (dark) Color(0xFF141210) else Color.White
    val containerColor by animateColorAsState(
        targetValue = if (readyToSend) ready else warn,
        animationSpec = tween(420),
        label = "confirmBtnColor",
    )
    val contentColor by animateColorAsState(
        targetValue = if (readyToSend) readyContent else warnContent,
        animationSpec = tween(420),
        label = "confirmBtnContent",
    )
    val scale by animateFloatAsState(
        targetValue = if (readyToSend) 1f else 0.98f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "confirmBtnScale",
    )
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = if (isExtend) "Produženje" else "Plaćanje",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (isExtend) {
                    "SMS * na ${zone.smsNumber}"
                } else {
                    "SMS na ${zone.smsNumber}"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )

            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                LicensePlateBadge(plate = plate, large = true)
            }

            Spacer(Modifier.height(16.dp))

            ZoneSummaryCard(zone = zone)

            Spacer(Modifier.height(12.dp))

            ScheduleBanner(hours = hours, chargedColor = ready, warnColor = warn)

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
                    .height(56.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
                colors = ButtonDefaults.buttonColors(
                    containerColor = containerColor,
                    contentColor = contentColor,
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 1.dp,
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
                        text = when {
                            sending -> "Pošalji SMS"
                            else -> "Pošalji ipak"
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
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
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
private fun ZoneSummaryCard(zone: ParkingZone) {
    val colors = zoneThemeColors(zone)
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(shape)
            .background(colors.surface)
            .border(1.5.dp, colors.accent.copy(alpha = 0.7f), shape),
    ) {
        Box(
            modifier = Modifier
                .width(6.dp)
                .fillMaxHeight()
                .background(colors.accent),
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            Text(
                text = zone.label,
                color = colors.onSurface,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${zone.priceLabel}  ·  ${zone.durationHint}",
                color = colors.onSurface.copy(alpha = 0.82f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = zone.smsNumber,
                color = colors.onSurface,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 0.6.sp,
            )
        }
    }
}

@Composable
private fun ScheduleBanner(
    hours: ParkingSchedule.Status,
    chargedColor: Color,
    warnColor: Color,
) {
    val tint = if (hours.isCharged) chargedColor else warnColor
    val shape = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(tint.copy(alpha = 0.16f))
            .border(1.dp, tint.copy(alpha = 0.45f), shape)
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Icon(
            imageVector = if (hours.isCharged) Icons.Outlined.CheckCircle else Icons.Outlined.WarningAmber,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = hours.summary,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
            )
            Text(
                text = hours.scheduleHint,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun LicensePlateBadge(
    plate: String,
    large: Boolean = false,
    placeholder: Boolean = false,
) {
    val shape = RoundedCornerShape(if (large) 9.dp else 7.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(shape)
            .border(1.5.dp, Color(0xFF1A2332).copy(alpha = 0.75f), shape)
            .background(Color(0xFFF7F7F2))
            .padding(end = if (large) 16.dp else 12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(if (large) 32.dp else 26.dp)
                .height(if (large) 48.dp else 38.dp)
                .background(Color(0xFF003399).copy(alpha = 0.88f)),
        ) {
            Text(
                text = "SRB",
                color = Color.White.copy(alpha = 0.9f),
                fontSize = if (large) 8.sp else 7.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.3.sp,
            )
        }
        Spacer(Modifier.width(if (large) 14.dp else 10.dp))
        Text(
            text = plate,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (large) 22.sp else 18.sp,
            letterSpacing = 1.2.sp,
            color = Color(0xFF1A2332).copy(alpha = if (placeholder) 0.35f else 0.88f),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NoPlateSheet(
    onDismiss: () -> Unit,
    onAddPlate: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = "Nema tablice",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Prvo dodaj i izaberi registarsku oznaku, pa plati zonu.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
            Spacer(Modifier.height(22.dp))
            Button(
                onClick = onAddPlate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Dodaj tablicu", fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                ),
            ) {
                Text("Zatvori")
            }
        }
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
private fun LocationNoteCard(
    note: String,
    suggestedZone: ParkingZone?,
    modifier: Modifier = Modifier,
) {
    val zoneColors = suggestedZone?.let { zoneThemeColors(it) }
    val found = suggestedZone != null
    val tint = zoneColors?.accent ?: run {
        val dark = LocalAppTheme.current.isDark
        if (dark) Color(0xFFE0B44A) else Color(0xFFB8860B)
    }
    val shape = RoundedCornerShape(14.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (found) zoneColors?.surface ?: tint.copy(alpha = 0.14f)
                else tint.copy(alpha = 0.14f),
            )
            .border(1.dp, tint.copy(alpha = 0.5f), shape)
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.22f)),
        ) {
            Icon(
                imageVector = if (found) Icons.Default.MyLocation else Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = note,
            style = MaterialTheme.typography.bodyMedium,
            color = zoneColors?.onSurface ?: MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ExtendBar(
    zone: ParkingZone?,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Button(
                onClick = onClick,
                enabled = zone != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Icon(Icons.Default.Schedule, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (zone != null) {
                        "Produži (*) → ${zone.smsNumber}"
                    } else {
                        "Produži parking (*)"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                )
            }
        }
    }
}

@Composable
private fun PlateChip(
    plate: String,
    selected: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    val plateInk = Color(0xFF1A2332)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(46.dp)
            .clip(shape)
            .background(Color(0xFFF7F7F2))
            .border(
                width = if (selected) 2.5.dp else 1.5.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else plateInk.copy(alpha = 0.75f),
                shape = shape,
            )
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(22.dp)
                .fillMaxHeight()
                .background(Color(0xFF003399).copy(alpha = 0.88f)),
        ) {
            Text(
                text = "SRB",
                color = Color.White.copy(alpha = 0.92f),
                fontSize = 6.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp,
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = plate,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            letterSpacing = 0.8.sp,
            color = plateInk.copy(alpha = 0.9f),
        )
        IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
            Icon(
                Icons.Default.Close,
                contentDescription = "Ukloni",
                tint = plateInk.copy(alpha = 0.45f),
                modifier = Modifier.size(15.dp),
            )
        }
    }
}

@Composable
private fun AddPlateChip(onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(46.dp)
            .clip(shape)
            .background(Color(0xFFF7F7F2))
            .border(1.5.dp, MaterialTheme.colorScheme.primary, shape)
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
private fun zoneThemeColors(zone: ParkingZone): ZoneColors =
    zone.colors(isDark = LocalAppTheme.current.isDark)

@Composable
private fun GpsPill(accent: Color) {
    val onAccent = if (LocalAppTheme.current.isDark) Color(0xFF141210) else Color.White
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(accent)
            .padding(horizontal = 7.dp, vertical = 3.dp),
    ) {
        Icon(
            Icons.Default.MyLocation,
            contentDescription = null,
            tint = onAccent,
            modifier = Modifier.size(10.dp),
        )
        Spacer(Modifier.width(3.dp))
        Text(
            text = "GPS",
            color = onAccent,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 0.5.sp,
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
    val colors = zoneThemeColors(zone)
    val shape = RoundedCornerShape(12.dp)
    val borderWidth = if (highlighted) 2.dp else 1.5.dp
    val borderColor = when {
        highlighted -> colors.accent
        else -> colors.accent.copy(alpha = 0.55f)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .height(56.dp)
            .clip(shape)
            .background(colors.surface.copy(alpha = if (enabled) 1f else 0.5f))
            .border(borderWidth, borderColor, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(end = 12.dp),
    ) {
        Box(
            modifier = Modifier
                .width(if (highlighted) 6.dp else 4.dp)
                .fillMaxSize()
                .background(colors.accent.copy(alpha = if (enabled) 1f else 0.4f)),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = zone.label,
                    color = colors.onSurface.copy(alpha = if (enabled) 1f else 0.55f),
                    fontWeight = if (highlighted) FontWeight.Bold else FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (highlighted) {
                    Spacer(Modifier.width(8.dp))
                    GpsPill(accent = colors.accent)
                }
            }
            Text(
                text = "${zone.priceLabel} · ${zone.durationHint}",
                color = colors.onSurface.copy(alpha = 0.72f),
                fontSize = 11.sp,
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = zone.smsNumber,
            color = colors.onSurface,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddPlateDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var text by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val preview = text.ifBlank { "BG123AB" }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    fun submit() {
        if (text.isBlank() || text.replace("\\s".toRegex(), "").length < 4) {
            error = "Unesi validnu tablicu"
        } else {
            onConfirm(text)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = "Nova tablica",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Kao na tablici, bez razmaka. Ćirilika ili latinica (Š Č Ć Ž Đ).",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )

            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                LicensePlateBadge(
                    plate = preview,
                    large = true,
                    placeholder = text.isBlank(),
                )
            }

            Spacer(Modifier.height(18.dp))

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
                keyboardActions = KeyboardActions(onDone = { submit() }),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = { submit() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text("Sačuvaj", fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                ),
            ) {
                Text("Otkaži")
            }
        }
    }
}
