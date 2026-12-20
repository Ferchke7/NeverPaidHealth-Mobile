package dev.neverpaid.health.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.neverpaid.health.core.i18n.LocalDudaStrings
import dev.neverpaid.health.core.math.StrengthCalculator

// ============================================================================
// Royal Violet & Clean White Design System: Shared Primitives
// Canvas #F4F3FA, Elevated White #FFFFFF, Lilac Hairline #ECEAF6,
// Royal Violet Primary #6D28D9 -> #8B5CF6, Deep Hero Gradient #1B0552..#6D28D9.
// ============================================================================

private val CardRadius = 20.dp
private val ControlRadius = 14.dp
private val TileRadius = 12.dp

@Composable
private fun brandWordmark(): AnnotatedString = buildAnnotatedString {
    withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.ExtraBold)) { append("duda") }
    withStyle(SpanStyle(color = VioletInk, fontWeight = FontWeight.ExtraBold)) { append(".uz") }
}

@Composable
fun GymHeaderBar(
    menuLabel: String,
    title: String = "",
    showBack: Boolean = false,
    isDarkTheme: Boolean = false,
    hasActiveWorkout: Boolean = false,
    isWorkoutScreen: Boolean = false,
    hasFocusOpen: Boolean = false,
    onBackClick: () -> Unit = {},
    onLogoClick: () -> Unit = {},
    onHistoryClick: (() -> Unit)? = null,
    onToggleTheme: () -> Unit = {},
    onLiveClick: () -> Unit = {},
    onFocusClick: () -> Unit = {},
    onMenuClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = RoyalCanvas,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (showBack) {
                        RoundIconButton(
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = LocalDudaStrings.current.back,
                            tint = TextPrimary,
                            onClick = onBackClick
                        )
                    }
                    if (title.isNotBlank()) {
                        Text(
                            text = title,
                            fontSize = if (showBack) 21.sp else 26.sp,
                            lineHeight = 31.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.6).sp,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onLogoClick)
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(CtaBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "d",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = CtaFg
                                )
                            }
                            Text(
                                text = brandWordmark(),
                                fontSize = 20.sp,
                                letterSpacing = (-0.6).sp
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (hasActiveWorkout && !isWorkoutScreen) {
                        Row(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(EmeraldBg)
                                .border(1.dp, EmeraldBorder, RoundedCornerShape(10.dp))
                                .clickable(onClick = onLiveClick)
                                .padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldInk)
                            )
                            Text(
                                text = LocalDudaStrings.current.widgetLiveBadge,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldInk
                            )
                        }
                    }

                    if (hasFocusOpen) {
                        RoundIconButton(
                            icon = Icons.Default.Timer,
                            contentDescription = LocalDudaStrings.current.todoPomodoroTitle,
                            tint = VioletInk,
                            onClick = onFocusClick
                        )
                    }

                    if (onHistoryClick != null) {
                        RoundIconButton(
                            icon = Icons.Default.History,
                            contentDescription = LocalDudaStrings.current.navHistory,
                            tint = TextPrimary,
                            onClick = onHistoryClick
                        )
                    }

                    RoundIconButton(
                        icon = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                        contentDescription = LocalDudaStrings.current.profileThemeLabel,
                        tint = TextPrimary,
                        onClick = onToggleTheme
                    )

                    RoundIconButton(
                        icon = Icons.Default.Apps,
                        contentDescription = menuLabel,
                        tint = TextPrimary,
                        onClick = onMenuClick
                    )
                }
            }
            HorizontalDivider(thickness = 1.dp, color = BorderLilac)
        }
    }
}

@Composable
private fun RoundIconButton(
    icon: ImageVector,
    contentDescription: String?,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(SurfaceWhite)
            .border(1.dp, BorderLilac, RoundedCornerShape(11.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(19.dp)
        )
    }
}

data class GymNavDestination(
    val route: String,
    val label: String,
    val icon: ImageVector? = null
)

@Composable
fun GymBottomNavBar(
    items: List<GymNavDestination>,
    selectedRoute: String,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(thickness = 1.dp, color = BorderLilac)
        NavigationBar(
            modifier = Modifier.fillMaxWidth(),
            containerColor = SurfaceWhite,
            contentColor = TextPrimary,
            tonalElevation = 0.dp
        ) {
            items.forEach { item ->
                val isSelected = item.route == selectedRoute
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onSelectRoute(item.route) },
                    icon = {
                        if (item.icon != null) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    label = {
                        Text(
                            text = item.label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VioletInk,
                        selectedTextColor = VioletInk,
                        indicatorColor = SurfaceLilac,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GymSectionMenuSheet(
    title: String,
    subtitle: String,
    destinations: List<GymNavDestination>,
    currentRoute: String,
    onSelectRoute: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(36.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(BorderLilacStrong)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp,
                    color = TextPrimary
                )
                if (subtitle.isNotBlank()) {
                    Text(text = subtitle, fontSize = 13.sp, color = TextSecondary)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                destinations.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { dest ->
                            val isSelected = dest.route == currentRoute
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) SurfaceLilac else RoyalWell)
                                    .border(
                                        1.dp,
                                        if (isSelected) VioletInk else BorderLilac,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable {
                                        onSelectRoute(dest.route)
                                        onDismiss()
                                    }
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (dest.icon != null) {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = null,
                                        tint = VioletInk,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Text(
                                    text = dest.label,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isSelected) VioletInk else TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/**
 * Clean Minimalist Hero Surface (Obsidian Precision / Clean Paper — DESIGN.html .hero-surface).
 */
@Composable
fun RoyalHeroCard(
    modifier: Modifier = Modifier,
    bottomExtraPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CardRadius))
            .background(SurfaceWhite)
            .border(1.dp, BorderLilac, RoundedCornerShape(CardRadius))
            .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = bottomExtraPadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

/**
 * Overlapping floating White Card dock placed beneath RoyalHeroCard (-24.dp offset).
 */
@Composable
fun FloatingQuickDock(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .offset(y = (-24).dp)
            .shadow(10.dp, RoundedCornerShape(22.dp)),
        shape = RoundedCornerShape(22.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, BorderLilac)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly,
            content = content
        )
    }
}

@Composable
fun GymPageHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 32.sp,
            letterSpacing = (-0.8).sp,
            color = TextPrimary
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = TextSecondary
            )
        }
    }
}

/** Section heading inside a screen, with an optional Royal Violet action on the right. */
@Composable
fun GymSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 19.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.4).sp,
            color = TextPrimary,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = VioletPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

/** Small uppercase caption above a title. */
@Composable
fun GymKicker(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = VioletPrimary
) {
    Text(
        text = text.uppercase(),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        color = color,
        modifier = modifier
    )
}

/** Rounded square icon holder used in list rows and card headers. */
@Composable
fun GymIconBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color = VioletPrimary,
    background: Color = SurfaceLilac,
    size: Dp = 44.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(TileRadius))
            .background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

/** Compact metric tile: caption, big figure, optional unit. */
@Composable
fun GymStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String = "",
    valueColor: Color = TextPrimary
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(CardRadius))
            .background(SurfaceWhite)
            .border(1.dp, BorderLilac, RoundedCornerShape(CardRadius))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.5).sp,
                color = valueColor,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            if (unit.isNotEmpty()) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = unit,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }
    }
}

@Composable
fun GymCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = SurfaceWhite,
    borderColor: Color = BorderLilac,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val effectiveBorder = if (borderColor == Color.Transparent) BorderLilac else borderColor
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, effectiveBorder, RoundedCornerShape(CardRadius)),
        shape = RoundedCornerShape(CardRadius),
        color = backgroundColor,
        tonalElevation = 0.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
fun GymDivider(
    modifier: Modifier = Modifier,
    color: Color = BorderLilac
) {
    HorizontalDivider(
        modifier = modifier.fillMaxWidth(),
        thickness = 1.dp,
        color = color
    )
}

@Composable
private fun GymButtonLabel(text: String) {
    Text(
        text = text,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

private val ButtonPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
private val ButtonMinHeight = 50.dp

@Composable
fun GymPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillWidth: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(ControlRadius),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CtaBg,
            contentColor = CtaFg,
            disabledContainerColor = RoyalWell,
            disabledContentColor = TextMuted
        ),
        contentPadding = ButtonPadding,
        modifier = (if (fillWidth) modifier.fillMaxWidth() else modifier)
            .defaultMinSize(minHeight = ButtonMinHeight)
    ) {
        GymButtonLabel(text)
    }
}

/** Secondary action: Clean Well surface with hairline border. */
@Composable
fun GymOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillWidth: Boolean = false,
    textColor: Color = TextPrimary,
    borderColor: Color = BorderLilac
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(ControlRadius),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.buttonColors(
            containerColor = SurfaceWhite,
            contentColor = textColor,
            disabledContainerColor = RoyalWell,
            disabledContentColor = TextMuted
        ),
        contentPadding = ButtonPadding,
        modifier = (if (fillWidth) modifier.fillMaxWidth() else modifier)
            .defaultMinSize(minHeight = ButtonMinHeight)
    ) {
        GymButtonLabel(text)
    }
}

@Composable
fun GymWhiteButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillWidth: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(ControlRadius),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        border = BorderStroke(1.dp, BorderLilacStrong),
        colors = ButtonDefaults.buttonColors(
            containerColor = SurfaceWhite,
            contentColor = VioletInk,
            disabledContainerColor = RoyalWell,
            disabledContentColor = TextMuted
        ),
        contentPadding = ButtonPadding,
        modifier = (if (fillWidth) modifier.fillMaxWidth() else modifier)
            .defaultMinSize(minHeight = ButtonMinHeight)
    ) {
        GymButtonLabel(text)
    }
}

/** Filter / tab chip: Theme CTA when selected, crisp Surface with hairline border otherwise. */
@Composable
fun GymPillTab(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) CtaBg else SurfaceWhite)
            .border(1.dp, if (selected) CtaBg else BorderLilac, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) CtaFg else TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
fun GymTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 15.sp,
                color = TextMuted
            )
        },
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        textStyle = TextStyle(
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = TextPrimary,
            fontFeatureSettings = "tnum"
        ),
        shape = RoundedCornerShape(ControlRadius),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SurfaceWhite,
            unfocusedContainerColor = RoyalWell,
            focusedBorderColor = VioletPrimary,
            unfocusedBorderColor = BorderLilac,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = VioletPrimary
        ),
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
    )
}

@Composable
fun GymLabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    singleLine: Boolean = true,
    minLines: Int = 1
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary
        )
        GymTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            keyboardOptions = keyboardOptions,
            singleLine = singleLine,
            minLines = minLines
        )
    }
}

@Composable
fun GymInnerWell(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ControlRadius))
            .background(RoyalWell)
            .border(1.dp, BorderLilac, RoundedCornerShape(ControlRadius))
            .padding(14.dp),
        content = content
    )
}

@Composable
fun GymProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    heightDp: Int = 8,
    color: Color = VioletPrimary,
    trackColor: Color = SurfaceLilac
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .height(heightDp.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun GymLoadingCard(
    title: String,
    hint: String,
    modifier: Modifier = Modifier
) {
    GymCard(modifier = modifier) {
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary
        )
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(16.dp)
                    .clip(CircleShape)
                    .background(SurfaceLilac)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(ControlRadius))
                    .background(RoyalWell)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(ControlRadius))
                    .background(RoyalWell)
            )
        }
        Text(
            text = hint,
            fontSize = 14.sp,
            color = TextSecondary
        )
    }
}

@Composable
fun GymEmptyCard(
    title: String,
    description: String,
    primaryActionLabel: String? = null,
    onPrimaryAction: (() -> Unit)? = null,
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    GymCard(modifier = modifier) {
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            color = TextPrimary
        )
        Text(
            text = description,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = TextSecondary
        )
        if (primaryActionLabel != null && onPrimaryAction != null) {
            GymPrimaryButton(
                text = primaryActionLabel,
                onClick = onPrimaryAction,
                fillWidth = true
            )
        }
        if (secondaryActionLabel != null && onSecondaryAction != null) {
            GymOutlineButton(
                text = secondaryActionLabel,
                onClick = onSecondaryAction,
                fillWidth = true
            )
        }
    }
}

// ============================================================================
// Domain components (names kept for call-site compatibility)
// ============================================================================

@Composable
fun DudaBrandLogo(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: () -> Unit = {}
) {
    Text(
        text = brandWordmark(),
        fontSize = if (compact) 20.sp else 26.sp,
        letterSpacing = (-0.8).sp,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(4.dp)
    )
}

@Composable
fun DudaTopHeader(
    streakDays: Int = 4,
    onLogoClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    GymHeaderBar(
        menuLabel = LocalDudaStrings.current.menuButton,
        onLogoClick = onLogoClick,
        onMenuClick = onProfileClick,
        modifier = modifier
    )
}

data class QuickNavPillItem(
    val id: String,
    val title: String,
    val icon: ImageVector? = null
)

@Composable
fun DudaQuickNavPills(
    items: List<QuickNavPillItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items, key = { it.id }) { item ->
            GymPillTab(
                text = item.title,
                selected = item.id == selectedId,
                onClick = { onSelect(item.id) }
            )
        }
    }
}

@Composable
fun AthleticCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(CardRadius),
    backgroundColor: Color = SurfaceWhite,
    borderColor: Color = BorderLilac,
    content: @Composable () -> Unit
) {
    val effectiveBorder = if (borderColor == Color.Transparent) BorderLilac else borderColor
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = effectiveBorder, shape = shape),
        shape = shape,
        color = backgroundColor,
        tonalElevation = 0.dp,
        shadowElevation = 2.dp
    ) {
        content()
    }
}

@Composable
fun SetTypeBadge(
    type: String, // "warmup", "normal", "drop", "failure"
    setIndex: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val (badgeText, badgeColor, textColor) = when (type.lowercase()) {
        "warmup", "w" -> Triple("W", AmberSubtle, AmberDark)
        "drop", "d" -> Triple("D", InfoAccentLight, InfoAccent)
        "failure", "f" -> Triple("F", CrimsonSubtle, CrimsonDark)
        else -> Triple("$setIndex", SurfaceLilac, TextPrimary)
    }

    Box(
        modifier = modifier
            .size(36.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(badgeColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = badgeText,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            color = textColor
        )
    }
}

@Composable
fun PrimaryAthleticButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = ButtonMinHeight),
        enabled = enabled,
        shape = RoundedCornerShape(ControlRadius),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CtaBg,
            contentColor = CtaFg,
            disabledContainerColor = RoyalWell,
            disabledContentColor = TextMuted
        ),
        contentPadding = ButtonPadding
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        GymButtonLabel(text)
    }
}

@Composable
fun SecondaryAthleticButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = ButtonMinHeight),
        enabled = enabled,
        shape = RoundedCornerShape(ControlRadius),
        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp, 0.dp, 0.dp),
        border = BorderStroke(1.dp, BorderLilac),
        colors = ButtonDefaults.buttonColors(
            containerColor = SurfaceWhite,
            contentColor = TextPrimary,
            disabledContainerColor = RoyalWell,
            disabledContentColor = TextMuted
        ),
        contentPadding = ButtonPadding
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
        }
        GymButtonLabel(text)
    }
}

@Composable
fun StatCounter(
    title: String,
    value: String,
    unit: String = "",
    modifier: Modifier = Modifier,
    accentColor: Color = TextPrimary
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = TextSecondary
        )
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                fontWeight = FontWeight.Black,
                fontSize = 24.sp,
                letterSpacing = (-0.5).sp,
                color = accentColor,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
            if (unit.isNotEmpty()) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = unit,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = accentColor,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }
    }
}

@Composable
fun RestTimerFloatingBar(
    secondsRemaining: Int,
    onAddSeconds: (Int) -> Unit,
    onSkip: () -> Unit,
    totalSeconds: Int = 90,
    modifier: Modifier = Modifier
) {
    val strings = LocalDudaStrings.current
    val minutes = secondsRemaining / 60
    val seconds = secondsRemaining % 60
    val timeFormatted = StrengthCalculator.formatTime(minutes, seconds)
    val safeTotal = totalSeconds.coerceAtLeast(15)
    val progress = (secondsRemaining.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = SurfaceWhite,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(BorderLilac)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(3.dp)
                        .background(VioletInk)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = VioletInk,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = timeFormatted,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.5).sp,
                        color = TextPrimary,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(-15 to "−15${strings.unitSec}", 30 to "+30${strings.unitSec}").forEach { (delta, label) ->
                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(RoyalWell)
                                .border(1.dp, BorderLilac, RoundedCornerShape(10.dp))
                                .clickable { onAddSeconds(delta) }
                                .padding(horizontal = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .height(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(CtaBg)
                            .clickable(onClick = onSkip)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.focusSkipLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CtaFg
                        )
                    }
                }
            }
        }
    }
}
