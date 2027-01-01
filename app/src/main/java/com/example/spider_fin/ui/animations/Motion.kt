package com.example.spider_fin.ui.animations

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import com.example.spider_fin.ui.theme.SpiderFinPalette
import com.example.spider_fin.ui.theme.SpiderFinPalette.InkWhite
import com.example.spider_fin.ui.theme.SpiderFinPalette.SpiderRed
import com.example.spider_fin.ui.theme.SpiderFinPalette.SpiderRedBright
import com.example.spider_fin.ui.theme.SpiderFinPalette.SpiderRedDeep
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin


@Composable
fun Modifier.pressScale(interactionSource: InteractionSource, pressedScale: Float = 0.94f): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "pressScale"
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}


@Composable
fun countUpRupees(targetPaise: Long, durationMillis: Int = 900): Int {
    val target = (targetPaise / 100).coerceIn(Int.MIN_VALUE.toLong(), Int.MAX_VALUE.toLong()).toInt()
    val anim = remember { Animatable(0f) }
    LaunchedEffect(target) {
        anim.animateTo(
            targetValue = target.toFloat(),
            animationSpec = tween(durationMillis, easing = LinearOutSlowInEasing)
        )
    }
    return if (anim.value == target.toFloat()) target else anim.value.toInt()
}

private val LensInk = Color(0xFF1B0004)
private val MaskWebInk = Color(0xFF5A0B10)


fun DrawScope.drawSpiderManHead(
    center: Offset,
    radius: Float,
    eyeOpen: Float = 1f,
    rotationDegrees: Float = 0f
) {
    rotate(rotationDegrees, pivot = center) {
        val headRect = Rect(
            left = center.x - radius,
            top = center.y - radius * 1.08f,
            right = center.x + radius,
            bottom = center.y + radius * 1.08f
        )
        val head = Path().apply { addOval(headRect) }

        drawOval(
            color = Color.Black.copy(alpha = 0.30f),
            topLeft = Offset(headRect.left + radius * 0.10f, headRect.top + radius * 0.16f),
            size = Size(headRect.width, headRect.height)
        )

        clipPath(head) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(SpiderRedBright, SpiderRed, SpiderRedDeep),
                    start = Offset(headRect.left, headRect.top),
                    end = Offset(headRect.right, headRect.bottom)
                ),
                size = Size(headRect.width * 2f, headRect.height * 2f)
            )
            // Mask webbing radiates from a hub on the forehead
            val hub = Offset(center.x, center.y - radius * 0.55f)
            val lineW = radius * 0.055f
            val reach = radius * 2.6f
            repeat(12) { i ->
                val a = PI * 2.0 * i / 12.0
                drawLine(
                    color = MaskWebInk,
                    start = hub,
                    end = Offset(hub.x + reach * cos(a).toFloat(), hub.y + reach * sin(a).toFloat()),
                    strokeWidth = lineW
                )
            }
            var ring = radius * 0.30f
            while (ring <= radius * 2.2f) {
                drawCircle(MaskWebInk, radius = ring, center = hub, style = Stroke(width = lineW))
                ring += radius * 0.33f
            }
        }
        drawPath(head, SpiderRedDeep, style = Stroke(width = radius * 0.06f))

        listOf(-1, 1).forEach { side ->
            val lens = spiderLensPath(center, radius, side, eyeOpen)
            drawPath(lens, InkWhite)
            drawPath(lens, LensInk, style = Stroke(width = radius * 0.07f))
        }
    }
}


private fun spiderLensPath(center: Offset, r: Float, side: Int, open: Float): Path {
    fun p(x: Float, y: Float): Offset {
        val squeezedY = -0.02f + (y + 0.02f) * open
        return Offset(center.x + side * x * r, center.y + squeezedY * r)
    }

    return Path().apply {
        val outerTop = p(0.82f, -0.36f)
        val upperCtrl = p(0.40f, -0.34f)
        val innerTip = p(0.14f, 0.02f)
        val lowerCtrl = p(0.34f, 0.28f)
        val outerBottom = p(0.64f, 0.30f)
        val outerCtrl = p(0.88f, 0.20f)
        moveTo(outerTop.x, outerTop.y)
        quadraticTo(upperCtrl.x, upperCtrl.y, innerTip.x, innerTip.y)
        quadraticTo(lowerCtrl.x, lowerCtrl.y, outerBottom.x, outerBottom.y)
        quadraticTo(outerCtrl.x, outerCtrl.y, outerTop.x, outerTop.y)
        close()
    }
}


@Composable
fun SpiderManHead(
    modifier: Modifier = Modifier,
    eyeOpen: Float = 1f,
    rotationDegrees: Float = 0f
) {
    Canvas(modifier = modifier) {
        drawSpiderManHead(
            center = Offset(size.width / 2f, size.height / 2f),
            radius = size.minDimension / 2.2f,
            eyeOpen = eyeOpen,
            rotationDegrees = rotationDegrees
        )
    }
}


@Composable
fun SwingingSpiderMan(
    modifier: Modifier = Modifier,
    spideySense: Boolean = false
) {
    val swing = rememberInfiniteTransition(label = "webSwing")
    val phase by swing.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "phase"
    )
    val roam by swing.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "roam"
    )
    // Only keep a pulse animation running while the sense is actually triggered
    val sensePulse = if (spideySense) {
        val pulse by rememberInfiniteTransition(label = "spideySense").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing)),
            label = "sensePulse"
        )
        pulse
    } else {
        0f
    }
    val eyeOpen by animateFloatAsState(
        targetValue = if (spideySense) 0.4f else 1f,
        animationSpec = tween(300),
        label = "eyeOpen"
    )

    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val r = h * 0.23f
        val anchorX = w / 2f + roam * w * 0.33f
        val anchor = Offset(anchorX, 0f)
        val threadLen = h * 0.50f
        val angle = (26.0 * PI / 180.0) * sin(phase).toDouble()
        val threadEnd = Offset(
            x = anchorX + threadLen * sin(angle).toFloat(),
            y = threadLen * cos(angle).toFloat()
        )
        val headCenter = Offset(
            x = threadEnd.x + r * 1.08f * sin(angle).toFloat(),
            y = threadEnd.y + r * 1.08f * cos(angle).toFloat()
        )

        // Web line and the little splat where it sticks to the "ceiling"
        drawLine(InkWhite.copy(alpha = 0.70f), anchor, threadEnd, strokeWidth = 1.5f)
        drawCircle(InkWhite.copy(alpha = 0.85f), radius = r * 0.12f, center = threadEnd)
        repeat(6) { i ->
            val a = PI * i / 3.0 + PI / 6.0
            drawLine(
                color = InkWhite.copy(alpha = 0.75f),
                start = anchor,
                end = Offset(anchor.x + r * 0.30f * cos(a).toFloat(), anchor.y + r * 0.30f * sin(a).toFloat()),
                strokeWidth = 1.2f,
                cap = StrokeCap.Round
            )
        }

        if (spideySense) {
            drawCircle(
                color = SpiderRedBright.copy(alpha = (1f - sensePulse) * 0.70f),
                radius = r * (1.25f + sensePulse * 0.90f),
                center = headCenter,
                style = Stroke(width = 2f)
            )
        }

        drawSpiderManHead(
            center = headCenter,
            radius = r,
            eyeOpen = eyeOpen,
            rotationDegrees = Math.toDegrees(angle).toFloat() * 1.2f
        )
    }
}
