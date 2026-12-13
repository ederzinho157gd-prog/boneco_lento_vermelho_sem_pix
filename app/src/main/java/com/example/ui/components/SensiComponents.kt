package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SensiBorderSubtle
import com.example.ui.theme.SensiCarbon
import com.example.ui.theme.SensiMutedGray
import com.example.ui.theme.SensiObsidian
import com.example.ui.theme.SensiSuccessGreen
import com.example.ui.theme.SensiSurfaceCard
import com.example.ui.theme.SensiSurfaceElevated
import com.example.ui.theme.SensiWhite
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SensiGamerCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    neonGlow: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val accent = MaterialTheme.colorScheme.primary
    val borderColor = if (highlighted) accent else SensiBorderSubtle
    val glowModifier = if (highlighted && neonGlow) {
        Modifier.drawBehind {
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = maxOf(size.width, size.height) * 0.72f
                )
            )
        }
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .then(glowModifier)
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = if (highlighted) SensiSurfaceElevated else SensiSurfaceCard,
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = borderColor
        )
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun SensiPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    neonGlow: Boolean = true,
    hapticEnabled: Boolean = true,
    testTag: String? = null
) {
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(16.dp)
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary

    val glowMod = if (enabled && neonGlow) {
        Modifier.drawBehind {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.28f), Color.Transparent),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = center
            )
        }
    } else {
        Modifier
    }

    Button(
        onClick = {
            if (hapticEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            onClick()
        },
        enabled = enabled,
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = accent,
            contentColor = onAccent,
            disabledContainerColor = SensiSurfaceElevated,
            disabledContentColor = SensiMutedGray
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .height(56.dp)
            .then(glowMod)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SensiSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    accentRed: Boolean = true,
    hapticEnabled: Boolean = true,
    testTag: String? = null
) {
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(16.dp)
    val accent = MaterialTheme.colorScheme.primary
    val glow = MaterialTheme.colorScheme.secondary
    val borderColor = if (accentRed) accent else SensiBorderSubtle

    OutlinedButton(
        onClick = {
            if (hapticEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            onClick()
        },
        shape = shape,
        border = BorderStroke(1.5.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SensiCarbon,
            contentColor = SensiWhite
        ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
            .height(52.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (accentRed) glow else SensiWhite,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SensiSectionHeader(
    title: String,
    subtitle: String? = null,
    badge: String? = null,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val deep = MaterialTheme.colorScheme.primaryContainer

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .background(accent, RoundedCornerShape(2.dp))
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = SensiWhite,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (badge != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = deep,
                    border = BorderStroke(1.dp, accent)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = SensiWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
        if (subtitle != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SensiMutedGray
            )
        }
    }
}

@Composable
fun TelemetryChipCard(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val deep = MaterialTheme.colorScheme.primaryContainer
    val dark = MaterialTheme.colorScheme.outlineVariant
    val glow = MaterialTheme.colorScheme.secondary

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = SensiSurfaceCard,
        border = BorderStroke(1.dp, SensiBorderSubtle)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 10.dp else 12.dp,
                vertical = if (compact) 8.dp else 10.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 30.dp else 34.dp)
                    .background(deep, RoundedCornerShape(10.dp))
                    .border(1.dp, dark, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = glow,
                    modifier = Modifier.size(if (compact) 16.dp else 18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = SensiMutedGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = SensiWhite
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SensiProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    barColor: Color = MaterialTheme.colorScheme.primary
) {
    val clamped = progress.coerceIn(0f, 1f)
    val dark = MaterialTheme.colorScheme.outlineVariant
    val glow = MaterialTheme.colorScheme.secondary

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(SensiObsidian)
            .border(1.dp, SensiBorderSubtle, RoundedCornerShape(50))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(clamped)
                .height(height)
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(dark, barColor, glow)
                    )
                )
        )
    }
}

@Composable
fun FuturisticRadarPulse(
    isDone: Boolean,
    neonEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val dark = MaterialTheme.colorScheme.outlineVariant
    val glow = MaterialTheme.colorScheme.secondary

    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_rotation"
    )
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "radar_pulse"
    )

    Box(
        modifier = modifier.size(168.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(168.dp)) {
            val radius = size.minDimension / 2f
            if (neonEnabled) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.25f * pulse),
                            Color.Transparent
                        ),
                        radius = radius
                    ),
                    radius = radius
                )
            }

            drawCircle(
                color = SensiBorderSubtle,
                radius = radius * 0.88f,
                style = Stroke(width = 3f)
            )
            drawCircle(
                color = dark.copy(alpha = 0.75f),
                radius = radius * 0.64f,
                style = Stroke(width = 2.5f)
            )
            drawCircle(
                color = accent.copy(alpha = 0.9f),
                radius = radius * 0.36f,
                style = Stroke(width = 2f)
            )

            if (!isDone) {
                drawArc(
                    color = glow,
                    startAngle = rotation,
                    sweepAngle = 90f,
                    useCenter = false,
                    style = Stroke(width = 6f, cap = StrokeCap.Round),
                    topLeft = Offset(size.width * 0.06f, size.height * 0.06f),
                    size = size * 0.88f
                )

                val rad = Math.toRadians(rotation.toDouble())
                val endX = center.x + (radius * 0.82f * cos(rad)).toFloat()
                val endY = center.y + (radius * 0.82f * sin(rad)).toFloat()
                drawLine(
                    color = accent.copy(alpha = 0.8f),
                    start = center,
                    end = Offset(endX, endY),
                    strokeWidth = 3f
                )
            }

            drawLine(
                color = SensiWhite.copy(alpha = 0.55f),
                start = Offset(center.x - radius * 0.92f, center.y),
                end = Offset(center.x - radius * 0.48f, center.y),
                strokeWidth = 2.5f
            )
            drawLine(
                color = SensiWhite.copy(alpha = 0.55f),
                start = Offset(center.x + radius * 0.48f, center.y),
                end = Offset(center.x + radius * 0.92f, center.y),
                strokeWidth = 2.5f
            )
            drawLine(
                color = SensiWhite.copy(alpha = 0.55f),
                start = Offset(center.x, center.y - radius * 0.92f),
                end = Offset(center.x, center.y - radius * 0.48f),
                strokeWidth = 2.5f
            )
            drawLine(
                color = SensiWhite.copy(alpha = 0.55f),
                start = Offset(center.x, center.y + radius * 0.48f),
                end = Offset(center.x, center.y + radius * 0.92f),
                strokeWidth = 2.5f
            )

            drawCircle(
                color = if (isDone) SensiSuccessGreen else accent,
                radius = 9f * pulse
            )
        }

        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(if (isDone) SensiSuccessGreen else SensiWhite)
        )
    }
}
