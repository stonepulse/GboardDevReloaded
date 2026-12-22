package com.gboarddev.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.gboarddev.R
import com.gboarddev.ui.MainTab
import com.gboarddev.ui.icons.AppIcons
import com.gboarddev.ui.theme.LocalM3EEmphasizedTypography
import com.gboarddev.ui.theme.M3ETokens

/**
 * M3 Expressive shape-morphing toggle chip / preset button:
 * - Unselected resting: Full pill (24dp)
 * - Selected resting: Squircle (12dp)
 * - Pressed: Tight square (8dp)
 * Shape uses M3E fastSpatial spring (bounces); color uses fastEffects (no overshoot).
 */
@Composable
fun ExpressiveMorphChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    selectedContainerColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    selectedContentColor: Color = MaterialTheme.colorScheme.onSecondaryContainer,
    unselectedContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    unselectedContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    borderColor: Color = Color.Transparent,
    selectedBorderColor: Color = Color.Transparent,
    monoFont: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val emph = LocalM3EEmphasizedTypography.current

    val targetRadius by animateDpAsState(
        targetValue = when {
            pressed -> M3ETokens.CornerSmall
            selected -> M3ETokens.CornerMedium
            else -> 24.dp
        },
        animationSpec = M3ETokens.fastSpatial(),
        label = "chipRadius"
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) selectedContainerColor else unselectedContainerColor,
        animationSpec = M3ETokens.fastEffects(),
        label = "chipBg"
    )
    val fgColor by animateColorAsState(
        targetValue = if (selected) selectedContentColor else unselectedContentColor,
        animationSpec = M3ETokens.fastEffects(),
        label = "chipFg"
    )
    val strokeColor = if (selected) selectedBorderColor else borderColor
    val shape = RoundedCornerShape(targetRadius)

    Surface(
        modifier = modifier
            .height(40.dp)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = shape,
        color = bgColor,
        contentColor = fgColor,
        border = if (strokeColor != Color.Transparent) {
            BorderStroke(if (selected) 1.8.dp else 1.dp, strokeColor)
        } else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                leadingIcon()
            }
            Text(
                text = label,
                style = (if (selected) emph.labelLargeEmphasized else MaterialTheme.typography.labelLarge).copy(
                    fontFamily = if (monoFont) FontFamily.Monospace else null
                        ?: MaterialTheme.typography.labelLarge.fontFamily
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * M3 Expressive connected morphing button group:
 * Outer ends stay rounded (24dp), inner unselected seams stay tight (4dp),
 * and the selected option morphs all 4 corners to a full pill (24dp) with fastSpatial bounce.
 */
@Composable
fun <T> ConnectedMorphButtonGroup(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val emph = LocalM3EEmphasizedTypography.current

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEachIndexed { index, (value, label) ->
            val isSelected = value == selected
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()

            val outer = 24.dp
            val innerUnselected = M3ETokens.CornerExtraSmall
            val startBase = if (index == 0 || isSelected) outer else innerUnselected
            val endBase = if (index == options.lastIndex || isSelected) outer else innerUnselected

            val startRadius by animateDpAsState(
                targetValue = if (pressed) M3ETokens.CornerSmall else startBase,
                animationSpec = M3ETokens.fastSpatial(),
                label = "btnGrpStart"
            )
            val endRadius by animateDpAsState(
                targetValue = if (pressed) M3ETokens.CornerSmall else endBase,
                animationSpec = M3ETokens.fastSpatial(),
                label = "btnGrpEnd"
            )
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surfaceContainerHighest,
                animationSpec = M3ETokens.fastEffects(),
                label = "btnGrpBg"
            )
            val fgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = M3ETokens.fastEffects(),
                label = "btnGrpFg"
            )

            val shape = RoundedCornerShape(
                topStart = startRadius,
                bottomStart = startRadius,
                topEnd = endRadius,
                bottomEnd = endRadius
            )

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(shape)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onSelect(value) }
                    ),
                shape = shape,
                color = bgColor,
                contentColor = fgColor
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = label,
                        style = if (isSelected) emph.labelLargeEmphasized else MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * M3 Expressive floating navigation dock resting over a lightweight vertical gradient scrim
 * (zero GPU blur cost over the 2,137-item LazyColumn -> locked 120 fps scrolling).
 */
@Composable
fun ExpressiveFloatingNavDock(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onReselectCurrentTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val surface = MaterialTheme.colorScheme.surface
    val emph = LocalM3EEmphasizedTypography.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        surface.copy(alpha = 0.78f),
                        surface.copy(alpha = 0.96f)
                    )
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(M3ETokens.CornerExtraLargeIncreased),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 6.dp,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val label = stringResource(tab.titleRes)
                    val icon: ImageVector = when (tab) {
                        MainTab.CATEGORIES -> AppIcons.VisualTweaks
                        MainTab.POPULAR -> AppIcons.Popular
                        MainTab.DIFF -> AppIcons.Diff
                        MainTab.TIME_MACHINE -> AppIcons.Backup
                        MainTab.SETTINGS -> AppIcons.Settings
                    }

                    val indicatorWidth by animateDpAsState(
                        targetValue = if (isSelected) 54.dp else 0.dp,
                        animationSpec = M3ETokens.fastSpatial(),
                        label = "navIndW"
                    )
                    val indicatorColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.secondaryContainer
                        else Color.Transparent,
                        animationSpec = M3ETokens.fastEffects(),
                        label = "navIndBg"
                    )
                    val iconColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = M3ETokens.fastEffects(),
                        label = "navIconFg"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = M3ETokens.fastEffects(),
                        label = "navLabelFg"
                    )

                    Column(
                        modifier = Modifier
                            .weight(if (tab == MainTab.TIME_MACHINE) 1.35f else 0.92f)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (isSelected) onReselectCurrentTab(tab) else onSelectTab(tab)
                            }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier.height(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(indicatorWidth)
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(indicatorColor)
                            )
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = iconColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = if (isSelected) emph.labelSmallEmphasized else MaterialTheme.typography.labelSmall,
                            color = labelColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * M3 Expressive connected SplitButton in the TopAppBar:
 * Leading pill opens confirmation/status; trailing pill reveals quick sync actions.
 */
@Composable
fun ExpressiveActionSplitButton(
    label: String,
    containerColor: Color,
    contentColor: Color,
    hasPending: Boolean,
    onPrimaryClick: () -> Unit,
    onRereadLive: () -> Unit,
    onRestartGboard: () -> Unit,
    onClearQueue: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val emph = LocalM3EEmphasizedTypography.current
    val leadingInteraction = remember { MutableInteractionSource() }
    val leadingPressed by leadingInteraction.collectIsPressedAsState()

    val innerLeading by animateDpAsState(
        targetValue = if (leadingPressed) M3ETokens.CornerSmall else M3ETokens.CornerExtraSmall,
        animationSpec = M3ETokens.fastSpatial(),
        label = "splitLeadInner"
    )
    val trailingShape = RoundedCornerShape(
        topStart = M3ETokens.CornerExtraSmall,
        bottomStart = M3ETokens.CornerExtraSmall,
        topEnd = 20.dp,
        bottomEnd = 20.dp
    )
    val leadingShape = RoundedCornerShape(
        topStart = 20.dp,
        bottomStart = 20.dp,
        topEnd = innerLeading,
        bottomEnd = innerLeading
    )

    val bgAnim by animateColorAsState(containerColor, M3ETokens.fastEffects(), label = "splitBg")
    val fgAnim by animateColorAsState(contentColor, M3ETokens.fastEffects(), label = "splitFg")

    Box(modifier = Modifier.padding(end = 8.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .height(38.dp)
                    .clip(leadingShape)
                    .clickable(
                        interactionSource = leadingInteraction,
                        indication = null,
                        onClick = onPrimaryClick
                    ),
                shape = leadingShape,
                color = bgAnim,
                contentColor = fgAnim
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                ) {
                    Text(
                        text = label,
                        style = emph.labelLargeEmphasized,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .height(38.dp)
                    .width(26.dp)
                    .clip(trailingShape)
                    .clickable { menuExpanded = true },
                shape = trailingShape,
                color = bgAnim,
                contentColor = fgAnim
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "▾",
                        style = emph.labelLargeEmphasized,
                        color = fgAnim
                    )
                }
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            shape = RoundedCornerShape(M3ETokens.CornerLargeIncreased)
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.review_reread_btn)) },
                onClick = {
                    menuExpanded = false
                    onRereadLive()
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.review_restart_btn)) },
                onClick = {
                    menuExpanded = false
                    onRestartGboard()
                }
            )
            if (hasPending) {
                HorizontalDivider()
                DropdownMenuItem(
                    text = {
                        Text(
                            stringResource(R.string.review_clear_queue),
                            color = MaterialTheme.colorScheme.error
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onClearQueue()
                    }
                )
            }
        }
    }
}

/**
 * M3 Expressive high-emphasis primary action CTA button.
 * Morphs corner radius on press (16dp -> 10dp) with fastSpatial spring bounce,
 * visually separating the primary action from secondary tonal/outlined controls.
 */
@Composable
fun ExpressiveHeroActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    height: Dp = 50.dp,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val emph = LocalM3EEmphasizedTypography.current

    val corner by animateDpAsState(
        targetValue = if (pressed && enabled) 10.dp else M3ETokens.CornerLarge,
        animationSpec = M3ETokens.fastSpatial(),
        label = "heroBtnCorner"
    )
    val bg by animateColorAsState(
        targetValue = if (enabled) containerColor else containerColor.copy(alpha = 0.38f),
        animationSpec = M3ETokens.fastEffects(),
        label = "heroBtnBg"
    )
    val fg by animateColorAsState(
        targetValue = if (enabled) contentColor else contentColor.copy(alpha = 0.6f),
        animationSpec = M3ETokens.fastEffects(),
        label = "heroBtnFg"
    )
    val shape = RoundedCornerShape(corner)

    Surface(
        modifier = modifier
            .height(height)
            .clip(shape)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = shape,
        color = bg,
        contentColor = fg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = emph.titleSmallEmphasized,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Official M3 Expressive 7-shape morphing loading indicator. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveLoadingBadge(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    ContainedLoadingIndicator(
        modifier = modifier.size(size)
    )
}

/** Reusable grouped item container following M3E outer=24dp / inner=4dp geometry. */
@Composable
fun ExpressiveGroupedItemSurface(
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    outerRadius: Dp = 24.dp,
    innerRadius: Dp = M3ETokens.CornerExtraSmall,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    border: BorderStroke? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = M3ETokens.groupedCardShape(index = index, count = count, outer = outerRadius, inner = innerRadius),
        color = containerColor,
        border = border,
        content = content
    )
}
