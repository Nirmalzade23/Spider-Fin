package com.example.spider_fin.ui.animations

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.spider_fin.ui.theme.SpiderFinPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HeaderSpideyAvatar(
    drawableResId: Int,
    spideySenseActive: Boolean,
    onTap: () -> Unit,
    size: Dp = 38.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "avatarPulse")
    val haloAlpha by infiniteTransition.animateFloat(
        initialValue = 0.20f,
        targetValue = if (spideySenseActive) 0.85f else 0.50f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (spideySenseActive) 550 else 1800,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "haloAlpha"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size + 10.dp)
            .clickable { onTap() }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = SpiderFinPalette.SpiderRed.copy(alpha = haloAlpha),
                radius = this.size.minDimension / 2f
            )
        }
        Image(
            painter = painterResource(id = drawableResId),
            contentDescription = "Spider-Noir Emblem",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(SpiderFinPalette.InkBlack)
                .border(1.5.dp, SpiderFinPalette.SpiderRed, CircleShape)
        )
    }
}

@Composable
fun CornerComicWebOverlay(
    modifier: Modifier = Modifier,
    lineColor: Color = SpiderFinPalette.InkWhite
) {
    val pulse by rememberInfiniteTransition(label = "webShimmer").animateFloat(
        initialValue = 0.08f,
        targetValue = 0.20f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "webAlpha"
    )

    Canvas(modifier = modifier) {
        val origin = Offset(size.width, 0f)
        val maxR = size.minDimension * 0.95f
        val spokeAngles = listOf(100f, 120f, 140f, 160f, 175f)

        spokeAngles.forEach { deg ->
            val rad = deg * (PI / 180.0)
            val end = Offset(
                x = origin.x + (maxR * cos(rad)).toFloat(),
                y = origin.y + (maxR * sin(rad)).toFloat()
            )
            drawLine(lineColor.copy(alpha = pulse), origin, end, strokeWidth = 1.2f)
        }

        listOf(0.32f, 0.58f, 0.85f).forEach { factor ->
            val r = maxR * factor
            val path = Path()
            spokeAngles.forEachIndexed { idx, deg ->
                val rad = deg * (PI / 180.0)
                val pt = Offset(
                    x = origin.x + (r * cos(rad)).toFloat(),
                    y = origin.y + (r * sin(rad)).toFloat()
                )
                if (idx == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
            }
            drawPath(path, lineColor.copy(alpha = pulse), style = Stroke(width = 1.2f))
        }
    }
}

@Composable
fun SwingingSpideyMascot(
    budgetUsedRatio: Float,
    modifier: Modifier = Modifier
) {
    val spideySense = budgetUsedRatio >= 0.85f
    val transition = rememberInfiniteTransition(label = "pendulum")
    val swingAngle by transition.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "swingAngle"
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
        animationSpec = tween(400),
        label = "eyeNarrow"
    )

    Canvas(modifier = modifier.size(72.dp)) {
        val r = size.minDimension * 0.27f
        val headCenter = Offset(size.width / 2f, size.height * 0.60f)
        val pivot = Offset(size.width / 2f, 0f)

        rotate(degrees = swingAngle, pivot = pivot) {
            drawLine(
                color = SpiderFinPalette.InkWhite.copy(alpha = 0.55f),
                start = pivot,
                end = Offset(headCenter.x, headCenter.y - r * 1.08f),
                strokeWidth = 1.5f
            )
            if (spideySense) {
                drawCircle(
                    color = SpiderFinPalette.SpiderRedBright.copy(alpha = (1f - sensePulse) * 0.6f),
                    radius = r * (1.15f + sensePulse * 0.55f),
                    center = headCenter,
                    style = Stroke(width = 2.5f)
                )
            }
            drawSpiderManHead(headCenter, r, eyeOpen)
        }
    }
}

@Composable
fun WebShooterBurstOverlay(triggerId: Int) {
    if (triggerId <= 0) return
    val progress = remember(triggerId) { Animatable(0f) }

    LaunchedEffect(triggerId) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
    }

    if (progress.value < 1f) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = progress.value
            val alpha = (1f - t).coerceIn(0f, 1f)
            val center = Offset(size.width / 2f, size.height * 0.25f)
            val maxRadius = size.maxDimension * 0.7f * t

            drawCircle(
                color = SpiderFinPalette.SpiderRed.copy(alpha = alpha * 0.6f),
                radius = maxRadius * 0.65f,
                center = center,
                style = Stroke(width = 6f * (1f - t) + 1f)
            )

            repeat(10) { i ->
                val angle = (i * 36.0) * (PI / 180.0)
                val end = Offset(
                    x = center.x + (maxRadius * cos(angle)).toFloat(),
                    y = center.y + (maxRadius * sin(angle)).toFloat()
                )
                drawLine(
                    color = SpiderFinPalette.InkWhite.copy(alpha = alpha * 0.8f),
                    start = center,
                    end = end,
                    strokeWidth = 2.5f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
