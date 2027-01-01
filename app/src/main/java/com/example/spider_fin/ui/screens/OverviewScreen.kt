package com.example.spider_fin.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spider_fin.data.local.TransactionType
import com.example.spider_fin.ui.animations.CornerComicWebOverlay
import com.example.spider_fin.ui.animations.SwingingSpideyMascot
import com.example.spider_fin.ui.animations.SwingingSpiderMan
import com.example.spider_fin.ui.animations.countUpRupees
import com.example.spider_fin.ui.animations.pressScale
import com.example.spider_fin.ui.theme.SpiderFinPalette
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkMutedText
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkOnSurface
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkSecondary
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkSuccess
import com.example.spider_fin.ui.theme.SpiderFinPalette.InkBlack
import com.example.spider_fin.ui.theme.SpiderFinPalette.InkWhite
import com.example.spider_fin.ui.theme.SpiderFinPalette.RedHairline
import com.example.spider_fin.ui.theme.SpiderFinPalette.SpiderRed
import com.example.spider_fin.ui.theme.SpiderFinPalette.SpiderRedBright
import com.example.spider_fin.ui.theme.TabularNumStyle
import com.example.spider_fin.ui.viewmodel.DashboardUiState
import com.example.spider_fin.ui.viewmodel.Timeframe
import com.example.spider_fin.util.Formatters
import kotlin.math.roundToInt

private const val CHART_BUCKETS = 7

@Composable
fun OverviewScreen(
    state: DashboardUiState,
    listenerEnabled: Boolean,
    onGrantListenerClick: () -> Unit,
    onSelectTimeframe: (Timeframe) -> Unit,
    onOpenFullLedger: () -> Unit
) {
    val netFlowRupees = countUpRupees(state.netFlowPaise)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (!listenerEnabled) {
            item {
                Surface(
                    color = SpiderFinPalette.DarkWarningContainer,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, SpiderFinPalette.DarkWarning)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "Notification Listener Inactive",
                                color = SpiderFinPalette.DarkOnWarningContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Enable local SMS/UPI capture (100% offline).",
                                color = SpiderFinPalette.DarkOnWarningContainer,
                                fontSize = 12.sp
                            )
                        }
                        Button(
                            onClick = onGrantListenerClick,
                            colors = ButtonDefaults.buttonColors(containerColor = SpiderRed)
                        ) { Text("Grant Access") }
                    }
                }
            }
        }

        item {
            Surface(
                color = SpiderFinPalette.DarkSurfaceContainer,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RedHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box {
                    CornerComicWebOverlay(modifier = Modifier.matchParentSize())
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    "MONTHLY NET FLOW",
                                    color = DarkMutedText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = Formatters.formatInr(
                                        netFlowRupees * 100L,
                                        if (state.netFlowPaise >= 0) "+" else ""
                                    ),
                                    style = TabularNumStyle.copy(
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = InkWhite
                                    )
                                )
                            }
                            SwingingSpideyMascot(budgetUsedRatio = state.dailyBudgetRatio)
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            MetricMiniCard(
                                label = "INFLOW",
                                value = Formatters.formatInr(state.monthlyInflowPaise, "+"),
                                valueColor = DarkSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            MetricMiniCard(
                                label = "SPENT",
                                value = Formatters.formatInr(state.monthlyOutflowPaise, "-"),
                                valueColor = SpiderRedBright,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Surface(
                color = SpiderFinPalette.DarkSurfaceContainer,
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Cashflow Analytics",
                            color = InkWhite,
                            fontWeight = FontWeight.Bold
                        )
                        TimeframeSelector(selected = state.selectedTimeframe, onSelect = onSelectTimeframe)
                    }
                    Spacer(Modifier.height(6.dp))
                    CashflowChart(state)
                }
            }
        }

        item {
            val animProgress by animateFloatAsState(
                targetValue = state.dailyBudgetRatio.coerceAtMost(1f),
                animationSpec = tween(650),
                label = "dailyBar"
            )
            Surface(
                color = SpiderFinPalette.DarkSurfaceContainer,
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Daily Spidey-Sense Cap",
                            color = DarkOnSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${Formatters.formatInr(state.todaySpentPaise)} / ${Formatters.formatInr(state.dailyLimitPaise)}",
                            style = TabularNumStyle.copy(
                                fontSize = 12.sp,
                                color = DarkMutedText
                            )
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { animProgress },
                        color = if (state.dailyBudgetRatio >= 0.85f) SpiderRedBright
                        else DarkSecondary,
                        trackColor = SpiderFinPalette.DarkSurfaceHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                }
            }
        }

        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Recent Activity",
                    color = InkWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    "Full Ledger →",
                    color = DarkSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { onOpenFullLedger() }
                )
            }
        }

        if (state.transactions.isEmpty()) {
            item {
                Text(
                    "No transactions yet. Use Ledger → Log to test offline parsing.",
                    color = DarkMutedText,
                    fontSize = 13.sp
                )
            }
        } else {
            items(state.transactions.take(5), key = { it.id }) { tx ->
                PersonTransactionRow(tx = tx, modifier = Modifier.animateItem())
            }
        }
    }
}

@Composable
private fun TimeframeSelector(selected: Timeframe, onSelect: (Timeframe) -> Unit) {
    Surface(
        color = SpiderFinPalette.DarkSurfaceHigh,
        shape = RoundedCornerShape(999.dp)
    ) {
        Row(modifier = Modifier.padding(3.dp)) {
            Timeframe.entries.forEach { tf ->
                val active = tf == selected
                val pill by animateColorAsState(if (active) SpiderRed else Color.Transparent, label = "pill")
                val interaction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(pill)
                        .pressScale(interaction)
                        .clickable(
                            interactionSource = interaction,
                            indication = LocalIndication.current
                        ) { onSelect(tf) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        tf.label,
                        color = InkWhite,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricMiniCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier
) {
    Surface(
        color = InkBlack,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                label,
                color = DarkMutedText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                value,
                style = TabularNumStyle.copy(
                    color = valueColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            )
        }
    }
}

/**
 * Seven-bucket in/out chart. The lines are "woven" in from left to right, Spider-Man swings
 * above them, and a tap or sideways drag reads out a bucket.
 */
@Composable
private fun CashflowChart(state: DashboardUiState) {
    val now = remember { System.currentTimeMillis() }
    val windowMillis = state.selectedTimeframe.days * 86_400_000L
    val step = windowMillis / CHART_BUCKETS
    val windowStart = now - windowMillis

    val inflows = FloatArray(CHART_BUCKETS)
    val outflows = FloatArray(CHART_BUCKETS)
    state.transactions.forEach { tx ->
        val age = now - tx.createdAtMillis
        if (age in 0 until windowMillis) {
            val idx = (CHART_BUCKETS - 1 - (age / step).toInt()).coerceIn(0, CHART_BUCKETS - 1)
            if (tx.type == TransactionType.CREDIT) inflows[idx] += tx.amountPaise / 100f
            else outflows[idx] += tx.amountPaise / 100f
        }
    }
    val maxVal = maxOf(inflows.maxOrNull() ?: 0f, outflows.maxOrNull() ?: 0f, 100f)

    val reveal = remember { Animatable(0f) }
    LaunchedEffect(state.selectedTimeframe, state.transactions.size) {
        reveal.snapTo(0f)
        reveal.animateTo(1f, tween(1000, easing = EaseOutCubic))
    }
    var scrub by remember { mutableStateOf<Int?>(null) }
    val measurer = remember { PathMeasure() }

    Column {
        SwingingSpiderMan(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            spideySense = state.dailyBudgetRatio >= 0.85f
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(InkBlack)
                .pointerInput(CHART_BUCKETS) {
                    val insetPx = 12.dp.toPx()
                    detectTapGestures { pos ->
                        val idx = bucketAt(pos.x, size.width.toFloat(), insetPx)
                        scrub = if (scrub == idx) null else idx
                    }
                }
                .pointerInput(CHART_BUCKETS) {
                    val insetPx = 12.dp.toPx()
                    detectHorizontalDragGestures(
                        onDragStart = { scrub = bucketAt(it.x, size.width.toFloat(), insetPx) }
                    ) { change, _ ->
                        scrub = bucketAt(change.position.x, size.width.toFloat(), insetPx)
                        change.consume()
                    }
                }
        ) {
            val inset = 12.dp
            Canvas(modifier = Modifier.fillMaxSize().padding(inset)) {
                val w = size.width
                val h = size.height
                val progress = reveal.value
                val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 8f))
                listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
                    drawLine(
                        color = SpiderFinPalette.DarkSurfaceHighest,
                        start = Offset(0f, h * frac),
                        end = Offset(w, h * frac),
                        pathEffect = dash,
                        strokeWidth = 1f
                    )
                }
                drawLine(SpiderFinPalette.DarkSurfaceHighest, Offset(0f, h), Offset(w, h), strokeWidth = 1.5f)

                fun linePath(values: FloatArray): Path {
                    val path = Path()
                    values.forEachIndexed { i, v ->
                        val x = (i.toFloat() / (CHART_BUCKETS - 1)) * w
                        val y = h - (v / maxVal) * h * 0.9f
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    return path
                }

                fun point(values: FloatArray, i: Int): Offset = Offset(
                    x = (i.toFloat() / (CHART_BUCKETS - 1)) * w,
                    y = h - (values[i] / maxVal) * h * 0.9f
                )

                // Soft fill under each series fades in as the line finishes weaving
                val fillAlpha = ((progress - 0.4f) / 0.6f).coerceIn(0f, 1f)
                listOf(inflows to DarkSecondary, outflows to SpiderRedBright).forEach { (values, color) ->
                    val area = linePath(values).apply {
                        lineTo(w, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(
                        area,
                        Brush.verticalGradient(
                            colors = listOf(color.copy(alpha = 0.26f * fillAlpha), Color.Transparent),
                            startY = 0f,
                            endY = h
                        )
                    )
                }

                fun weave(values: FloatArray, color: Color, width: Float) {
                    val path = linePath(values)
                    measurer.setPath(path, false)
                    val visible = Path()
                    val length = measurer.length * progress
                    if (length > 0f && measurer.getSegment(0f, length, visible, true)) {
                        drawPath(
                            visible,
                            color,
                            style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }
                weave(inflows, DarkSecondary, 3.5f)
                weave(outflows, SpiderRedBright, 4f)

                scrub?.let { i ->
                    drawLine(
                        color = InkWhite.copy(alpha = 0.30f),
                        start = Offset(point(inflows, i).x, 0f),
                        end = Offset(point(inflows, i).x, h),
                        strokeWidth = 1.5f
                    )
                }
                if (progress >= 0.999f) {
                    val last = CHART_BUCKETS - 1
                    listOf(inflows to DarkSecondary, outflows to SpiderRedBright).forEach { (values, color) ->
                        drawCircle(InkBlack, radius = 7f, center = point(values, last))
                        drawCircle(color, radius = 4.5f, center = point(values, last))
                    }
                }
                scrub?.let { i ->
                    listOf(inflows to DarkSecondary, outflows to SpiderRedBright).forEach { (values, color) ->
                        drawCircle(InkWhite, radius = 6.5f, center = point(values, i))
                        drawCircle(color, radius = 4f, center = point(values, i))
                    }
                }
            }

            scrub?.let { i ->
                Surface(
                    color = Color(0xD91F1F23),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = Formatters.formatDayRange(
                                windowStart + i * step,
                                windowStart + (i + 1) * step
                            ),
                            color = DarkMutedText,
                            fontSize = 10.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "In ${Formatters.formatInr((inflows[i] * 100).toLong(), "+")}",
                                color = DarkSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                "Out ${Formatters.formatInr((outflows[i] * 100).toLong(), "-")}",
                                color = SpiderRedBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LegendDot(DarkSecondary, "In")
                LegendDot(SpiderRedBright, "Out")
            }
            Text(
                text = "${Formatters.formatDay(windowStart)} – today",
                color = DarkMutedText,
                fontSize = 10.sp
            )
        }
    }
}

/** Maps a touch x (in the outer box) to the nearest bucket point drawn on the canvas. */
private fun bucketAt(x: Float, boxWidth: Float, insetPx: Float): Int {
    val inner = (boxWidth - 2 * insetPx).coerceAtLeast(1f)
    val fraction = ((x - insetPx) / inner).coerceIn(0f, 1f)
    return (fraction * (CHART_BUCKETS - 1)).roundToInt()
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(5.dp))
        Text(label, color = DarkMutedText, fontSize = 10.sp)
    }
}
