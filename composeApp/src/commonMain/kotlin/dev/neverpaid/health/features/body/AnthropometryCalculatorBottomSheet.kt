package dev.neverpaid.health.features.body

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.neverpaid.health.core.designsystem.AccentLime
import dev.neverpaid.health.core.designsystem.AmberWarm
import dev.neverpaid.health.core.designsystem.DarkSurface
import dev.neverpaid.health.core.designsystem.DarkSurfaceElevated
import dev.neverpaid.health.core.designsystem.DarkSurfaceHigh
import dev.neverpaid.health.core.designsystem.GymIconBadge
import dev.neverpaid.health.core.designsystem.GymInnerWell
import dev.neverpaid.health.core.designsystem.GymLabeledField
import dev.neverpaid.health.core.designsystem.GymPillTab
import dev.neverpaid.health.core.designsystem.GymPrimaryButton
import dev.neverpaid.health.core.designsystem.TextMuted
import dev.neverpaid.health.core.designsystem.TextPrimary
import dev.neverpaid.health.core.designsystem.TextSecondary
import dev.neverpaid.health.core.i18n.LocalDudaStrings
import dev.neverpaid.health.core.math.AnthropometryEngine

data class AnthropometrySavePayload(
    val weightKg: Double,
    val heightCm: Double,
    val bodyFatPct: Double,
    val adonisRatio: Double,
    val neckCm: Double?,
    val waistCm: Double?,
    val hipCm: Double?,
    val shouldersCm: Double?,
    val wristCm: Double?,
    val ankleCm: Double?,
    val chestCm: Double?
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnthropometryCalculatorBottomSheet(
    isOpen: Boolean,
    currentHeightCm: Double,
    currentWeightKg: Double,
    onDismiss: () -> Unit,
    onSaveMetrics: (AnthropometrySavePayload) -> Unit
) {
    if (!isOpen) return

    val strings = LocalDudaStrings.current
    val lang = strings.languageCode.lowercase()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var isMale by remember { mutableStateOf(true) }
    var heightCmText by remember(currentHeightCm) { mutableStateOf(if (currentHeightCm > 0) currentHeightCm.toInt().toString() else "") }
    var weightKgText by remember(currentWeightKg) { mutableStateOf(if (currentWeightKg > 0) currentWeightKg.toInt().toString() else "") }
    var neckCmText by remember { mutableStateOf("") }
    var waistCmText by remember { mutableStateOf("") }
    var hipCmText by remember { mutableStateOf("") }
    var shoulderCmText by remember { mutableStateOf("") }
    var wristCmText by remember { mutableStateOf("") }
    var ankleCmText by remember { mutableStateOf("") }

    val height = heightCmText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val weight = weightKgText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val neck = neckCmText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val waist = waistCmText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val hip = hipCmText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val shoulder = shoulderCmText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val wrist = wristCmText.replace(',', '.').toDoubleOrNull() ?: 0.0
    val ankle = ankleCmText.replace(',', '.').toDoubleOrNull() ?: 0.0

    val navyBf = remember(isMale, height, neck, waist, hip, weight) {
        if (height > 0.0 && neck > 0.0 && waist > 0.0 && weight > 0.0 && (isMale || hip > 0.0)) {
            AnthropometryEngine.calculateNavyBodyFat(
                isMale = isMale,
                heightCm = height,
                neckCm = neck,
                waistCm = waist,
                hipCm = hip,
                weightKg = weight
            )
        } else null
    }

    val adonis = remember(height, waist, shoulder) {
        if (height > 0.0 && waist > 0.0 && shoulder > 0.0) {
            AnthropometryEngine.calculateAdonisIndex(
                heightCm = height,
                waistCm = waist,
                shouldersCm = shoulder,
                chestCm = waist * 1.33
            )
        } else null
    }

    val naturalLimit = remember(height, wrist, ankle, weight, navyBf) {
        if (height > 0.0 && wrist > 0.0 && ankle > 0.0) {
            AnthropometryEngine.calculateMaxMuscularPotential(
                heightCm = height,
                wristCm = wrist,
                ankleCm = ankle,
                currentWeightKg = weight.takeIf { it > 0.0 } ?: 75.0,
                currentBodyFatPct = navyBf?.bodyFatPercentage ?: 15.0
            )
        } else null
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DarkSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 4.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(DarkSurfaceElevated)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    GymIconBadge(
                        icon = Icons.Default.Straighten,
                        size = 42.dp
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = strings.navyBodyFatTitle,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (-0.4).sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "US Navy BF% · ${strings.adonisIndexTitle}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = strings.cancel, tint = TextMuted)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Gender Selection
                item(key = "gender_tabs") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GymPillTab(
                            text = when (lang) { "uz" -> "Erkak"; "en" -> "Male"; else -> "Мужчина" },
                            selected = isMale,
                            onClick = { isMale = true },
                            modifier = Modifier.weight(1f)
                        )
                        GymPillTab(
                            text = when (lang) { "uz" -> "Ayol"; "en" -> "Female"; else -> "Женщина" },
                            selected = !isMale,
                            onClick = { isMale = false },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Summary Hero Tiles
                item(key = "summary_tiles") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(DarkSurfaceHigh)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.calculatedBodyFat,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary
                            )
                            Text(
                                text = navyBf?.let { "${((it.bodyFatPercentage * 10).toInt() / 10.0)}%" } ?: "—",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = if (navyBf != null) AccentLime else TextMuted,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                            Text(
                                text = navyBf?.let { "${strings.leanMass}: ${it.leanMassKg.toInt()} ${strings.unitKg}" } ?: "—",
                                fontSize = 12.sp,
                                color = TextMuted,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(DarkSurfaceHigh)
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = strings.adonisIndexTitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary
                            )
                            Text(
                                text = adonis?.let { "${((it.shoulderToWaistRatio * 100).toInt() / 100.0)}" } ?: "—",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = if (adonis != null) AmberWarm else TextMuted,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                            Text(
                                text = strings.goldenRatioTarget,
                                fontSize = 12.sp,
                                color = TextMuted,
                                style = TextStyle(fontFeatureSettings = "tnum")
                            )
                        }
                    }
                }

                // Casey Butt Natural Muscular Limit
                if (naturalLimit != null) {
                    item(key = "natural_limit") {
                        GymInnerWell {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = strings.naturalPotentialTitle,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "≤ ${naturalLimit.maxWeightAt10PercentFatKg.toInt()} ${strings.unitKg}",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = AccentLime,
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LimitStatPill(
                                    label = strings.muscleBiceps,
                                    value = "${naturalLimit.maxBicepsCm.toInt()} ${strings.unitCm}",
                                    modifier = Modifier.weight(1f)
                                )
                                LimitStatPill(
                                    label = strings.muscleChest,
                                    value = "${naturalLimit.maxChestCm.toInt()} ${strings.unitCm}",
                                    modifier = Modifier.weight(1f)
                                )
                                LimitStatPill(
                                    label = strings.muscleQuads,
                                    value = "${naturalLimit.maxThighCm.toInt()} ${strings.unitCm}",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Inputs Row 1: Height & Weight
                item(key = "inputs_1") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GymLabeledField(
                            label = "${strings.bodyHeight}, ${strings.unitCm}",
                            value = heightCmText,
                            onValueChange = { heightCmText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                            placeholder = "178",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        GymLabeledField(
                            label = strings.workoutColWeightKg,
                            value = weightKgText,
                            onValueChange = { weightKgText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                            placeholder = "78",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Inputs Row 2: Neck & Waist
                item(key = "inputs_2") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GymLabeledField(
                            label = "${strings.neckCircumference}, ${strings.unitCm}",
                            value = neckCmText,
                            onValueChange = { neckCmText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                            placeholder = "39",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        GymLabeledField(
                            label = "${strings.waistCircumference}, ${strings.unitCm}",
                            value = waistCmText,
                            onValueChange = { waistCmText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                            placeholder = "82",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Inputs Row 3: Shoulder & Hip
                item(key = "inputs_3") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GymLabeledField(
                            label = "${when (lang) { "uz" -> "Yelka"; "en" -> "Shoulders"; else -> "Плечи" }}, ${strings.unitCm}",
                            value = shoulderCmText,
                            onValueChange = { shoulderCmText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                            placeholder = "122",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        GymLabeledField(
                            label = "${strings.hipCircumference}, ${strings.unitCm}",
                            value = hipCmText,
                            onValueChange = { hipCmText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                            placeholder = "96",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Inputs Row 4: Wrist & Ankle
                item(key = "inputs_4") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GymLabeledField(
                            label = "${strings.wristCircumference}, ${strings.unitCm}",
                            value = wristCmText,
                            onValueChange = { wristCmText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                            placeholder = "17.5",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                        GymLabeledField(
                            label = "${strings.ankleCircumference}, ${strings.unitCm}",
                            value = ankleCmText,
                            onValueChange = { ankleCmText = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                            placeholder = "22",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            GymPrimaryButton(
                text = strings.save,
                enabled = weight > 0.0,
                onClick = {
                    onSaveMetrics(
                        AnthropometrySavePayload(
                            weightKg = weight,
                            heightCm = height,
                            bodyFatPct = navyBf?.bodyFatPercentage ?: 0.0,
                            adonisRatio = adonis?.shoulderToWaistRatio ?: 0.0,
                            neckCm = neck.takeIf { it > 0.0 },
                            waistCm = waist.takeIf { it > 0.0 },
                            hipCm = hip.takeIf { it > 0.0 },
                            shouldersCm = shoulder.takeIf { it > 0.0 },
                            wristCm = wrist.takeIf { it > 0.0 },
                            ankleCm = ankle.takeIf { it > 0.0 },
                            chestCm = null
                        )
                    )
                    onDismiss()
                },
                fillWidth = true
            )
        }
    }
}

@Composable
private fun LimitStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(DarkSurface)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            color = TextMuted
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            color = TextPrimary,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
    }
}
