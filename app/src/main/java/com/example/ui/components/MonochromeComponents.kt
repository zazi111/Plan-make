package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.YearlyProjection
import com.example.ui.theme.BlackDeep
import com.example.ui.theme.Gray200
import com.example.ui.theme.Gray400
import com.example.ui.theme.Gray600
import com.example.ui.theme.Gray800
import com.example.ui.theme.PureWhite

/**
 * Interactive text that enlarges by 20% when pointed/hovered or pressed before release,
 * and cycles through high-contrast monochrome text colors when pushed/clicked.
 */
@Composable
fun InteractiveText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    baseColor: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Clip,
    centerOrigin: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isPressed by interactionSource.collectIsPressedAsState()
    var colorStep by remember { mutableIntStateOf(0) }

    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val palette = remember(baseColor, isDarkSurface) {
        if (isDarkSurface) {
            listOf(baseColor, Gray400, Gray200, Color(0xFFD1D5DB))
        } else {
            listOf(baseColor, Gray600, Gray800, BlackDeep)
        }
    }

    val targetScale = if (isHovered || isPressed) 1.20f else 1.0f
    val animScale by animateFloatAsState(
        targetValue = targetScale,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioNoBouncy),
        label = "textEnlarge20"
    )

    val targetColor = palette[colorStep % palette.size]
    val animColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "textTapColor"
    )

    Text(
        text = text,
        style = style,
        color = animColor,
        fontWeight = fontWeight ?: style.fontWeight,
        maxLines = maxLines,
        overflow = overflow,
        modifier = modifier
            .hoverable(interactionSource = interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button
            ) {
                colorStep = (colorStep + 1) % palette.size
            }
            .graphicsLayer {
                scaleX = animScale
                scaleY = animScale
                transformOrigin = if (centerOrigin) TransformOrigin.Center else TransformOrigin(0f, 0.5f)
            }
    )
}

/**
 * Executive monochrome card with interactive GPU-accelerated 3D perspective tilt.
 */
@Composable
fun TiltCard(
    modifier: Modifier = Modifier,
    darkSurface: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    var targetRotX by remember { mutableFloatStateOf(0f) }
    var targetRotY by remember { mutableFloatStateOf(0f) }

    val animRotX by animateFloatAsState(
        targetValue = targetRotX,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tiltRotX"
    )
    val animRotY by animateFloatAsState(
        targetValue = targetRotY,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "tiltRotY"
    )

    val containerColor = if (darkSurface) BlackDeep else MaterialTheme.colorScheme.surface
    val contentColor = if (darkSurface) PureWhite else MaterialTheme.colorScheme.onSurface
    val borderColor = if (darkSurface) Gray800 else MaterialTheme.colorScheme.outline

    Surface(
        modifier = modifier
            .graphicsLayer {
                rotationX = animRotX
                rotationY = animRotY
                cameraDistance = 12f * density
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        targetRotX = 0f
                        targetRotY = 0f
                    },
                    onDragCancel = {
                        targetRotX = 0f
                        targetRotY = 0f
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        targetRotY = (targetRotY + dragAmount.x * 0.08f).coerceIn(-6f, 6f)
                        targetRotX = (targetRotX - dragAmount.y * 0.08f).coerceIn(-6f, 6f)
                    }
                )
            },
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = if (darkSurface) 4.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

enum class BadgeStyle { SOLID, OUTLINE, SUBTLE }

@Composable
fun MonochromeBadge(
    text: String,
    style: BadgeStyle = BadgeStyle.SUBTLE,
    modifier: Modifier = Modifier
) {
    val bg: Color
    val fg: Color
    val border: Color
    when (style) {
        BadgeStyle.SOLID -> {
            bg = MaterialTheme.colorScheme.primary
            fg = MaterialTheme.colorScheme.onPrimary
            border = MaterialTheme.colorScheme.primary
        }
        BadgeStyle.OUTLINE -> {
            bg = MaterialTheme.colorScheme.surface
            fg = MaterialTheme.colorScheme.onSurface
            border = MaterialTheme.colorScheme.primary
        }
        BadgeStyle.SUBTLE -> {
            bg = MaterialTheme.colorScheme.surfaceVariant
            fg = MaterialTheme.colorScheme.onSurfaceVariant
            border = MaterialTheme.colorScheme.outline
        }
    }

    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(4.dp))
            .border(1.dp, border, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun AiSampleNoticeBanner(
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    if (!visible) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(8.dp))
        InteractiveText(
            text = stringResource(R.string.ai_placeholder_notice),
            style = MaterialTheme.typography.bodySmall,
            baseColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun MonochromeRiskGauge(
    score: Int,
    modifier: Modifier = Modifier
) {
    val animatedScore by animateFloatAsState(
        targetValue = score.coerceIn(0, 100).toFloat(),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "riskGauge"
    )
    val trackColor = MaterialTheme.colorScheme.outline
    val fillColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onSurface
    val subColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .width(176.dp)
            .height(108.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Canvas(
            modifier = Modifier
                .width(164.dp)
                .height(92.dp)
                .align(Alignment.TopCenter)
        ) {
            val strokeWidth = 14.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, (size.height - inset) * 2f)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            drawArc(
                color = fillColor,
                startAngle = 180f,
                sweepAngle = 180f * (animatedScore / 100f),
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            InteractiveText(
                text = "$score",
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp, lineHeight = 32.sp),
                fontWeight = FontWeight.ExtraBold,
                baseColor = textColor,
                centerOrigin = true
            )
            InteractiveText(
                text = "TRUST INDEX / 100",
                style = MaterialTheme.typography.labelSmall,
                baseColor = subColor,
                centerOrigin = true
            )
        }
    }
}

@Composable
fun MonochromeFinancialChart(
    projections: List<YearlyProjection>,
    modifier: Modifier = Modifier
) {
    if (projections.isEmpty()) return
    val maxVal = (projections.maxOf { maxOf(it.revenueThousands, it.costThousands) } * 1.15f)
        .coerceAtLeast(100f)

    val gridColor = MaterialTheme.colorScheme.outline
    val revColor = MaterialTheme.colorScheme.primary
    val opexColor = MaterialTheme.colorScheme.tertiary

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            InteractiveText(
                text = "3-YEAR REVENUE VS. OPEX ($ USD K)",
                style = MaterialTheme.typography.labelSmall,
                baseColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendSwatch(color = revColor, label = "Revenue")
                LegendSwatch(color = opexColor, label = "OpEx")
            }
        }
        Spacer(Modifier.height(12.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
        ) {
            val chartBottom = size.height - 8.dp.toPx()
            val chartHeight = chartBottom - 12.dp.toPx()

            listOf(0f, 0.5f, 1f).forEach { ratio ->
                val y = chartBottom - chartHeight * ratio
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.dp.toPx()
                )
            }

            val groupWidth = size.width / projections.size
            val barWidth = (groupWidth * 0.24f).coerceAtMost(32.dp.toPx())
            val gap = 6.dp.toPx()

            projections.forEachIndexed { idx, p ->
                val centerX = groupWidth * idx + groupWidth / 2f
                val revH = (p.revenueThousands / maxVal) * chartHeight
                val costH = (p.costThousands / maxVal) * chartHeight

                drawRoundRect(
                    color = revColor,
                    topLeft = Offset(centerX - barWidth - gap / 2f, chartBottom - revH),
                    size = Size(barWidth, revH),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )
                drawRoundRect(
                    color = opexColor,
                    topLeft = Offset(centerX + gap / 2f, chartBottom - costH),
                    size = Size(barWidth, costH),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            projections.forEach { p ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    InteractiveText(
                        text = p.label,
                        style = MaterialTheme.typography.labelMedium,
                        baseColor = MaterialTheme.colorScheme.onSurface,
                        centerOrigin = true
                    )
                    InteractiveText(
                        text = "$${p.revenueThousands}K / $${p.costThousands}K",
                        style = MaterialTheme.typography.labelSmall,
                        baseColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        centerOrigin = true
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendSwatch(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, RoundedCornerShape(2.dp))
        )
        Spacer(Modifier.width(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
