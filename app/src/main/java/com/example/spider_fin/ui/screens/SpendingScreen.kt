package com.example.spider_fin.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spider_fin.data.local.CategoryTotalRow
import com.example.spider_fin.data.local.TransactionType
import com.example.spider_fin.ui.animations.countUpRupees
import com.example.spider_fin.ui.animations.pressScale
import com.example.spider_fin.ui.theme.CategoryPalette
import com.example.spider_fin.ui.theme.SpiderFinPalette
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkMutedText
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkOnSurface
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkSurfaceContainer
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkSurfaceHigh
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkSurfaceHighest
import com.example.spider_fin.ui.theme.SpiderFinPalette.InkWhite
import com.example.spider_fin.ui.theme.SpiderFinPalette.SpiderRed
import com.example.spider_fin.ui.theme.TabularNumStyle
import com.example.spider_fin.ui.viewmodel.DashboardUiState
import com.example.spider_fin.util.Formatters
import kotlin.math.max

@Composable
fun SpendingScreen(state: DashboardUiState) {
    val categories = listOf("All", "Food", "Travel", "Shopping", "Bills", "Transfer", "Other")
    var selectedCategory by remember { mutableStateOf("All") }

    val totalDebit = state.categoryTotals.sumOf { it.totalPaise }.coerceAtLeast(1L)
    val totalRupees = countUpRupees(state.categoryTotals.sumOf { it.totalPaise })
    val selectedRow = state.categoryTotals.firstOrNull { it.category == selectedCategory }

    val filteredTxs = state.transactions.filter {
        it.type == TransactionType.DEBIT && (selectedCategory == "All" || it.category == selectedCategory)
    }

    // The donut sweeps in once on entry; picking a category dims everything else
    val sweep = remember { Animatable(0f) }
    LaunchedEffect(Unit) { sweep.animateTo(1f, tween(900, easing = EaseOutCubic)) }
    val focus by animateFloatAsState(
        targetValue = if (selectedCategory == "All") 0f else 1f,
        animationSpec = tween(300),
        label = "sliceFocus"
    )

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    CategoryChip(
                        label = cat,
                        active = cat == selectedCategory,
                        onClick = { selectedCategory = cat }
                    )
                }
            }
        }

        item {
            Surface(
                color = DarkSurfaceContainer,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp)) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val ringWidth = 20.dp.toPx()
                            // Strokes are centred on their path, so inset the ring by a bit more
                            // than half its width — that leaves room for the selected slice to thicken
                            val inset = ringWidth * 0.65f
                            val ringSize = Size(size.minDimension - inset * 2f, size.minDimension - inset * 2f)
                            val ringTopLeft = Offset(inset, inset)
                            if (state.categoryTotals.isEmpty()) {
                                drawArc(
                                    color = DarkSurfaceHighest,
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = ringWidth, cap = StrokeCap.Butt),
                                    topLeft = ringTopLeft,
                                    size = ringSize
                                )
                            } else {
                                var startAngle = -90f
                                val gap = if (state.categoryTotals.size > 1) 2.5f else 0f
                                state.categoryTotals.forEach { row ->
                                    val fullSweep = (row.totalPaise.toFloat() / totalDebit) * 360f
                                    val isSel = row.category == selectedCategory
                                    val alpha = if (focus == 0f || isSel) 1f else 1f - 0.72f * focus
                                    val width = ringWidth * (if (isSel) 1f + 0.22f * focus else 1f)
                                    drawArc(
                                        color = CategoryPalette.colorFor(row.category).copy(alpha = alpha),
                                        startAngle = startAngle + gap / 2f,
                                        sweepAngle = max(fullSweep * sweep.value - gap, 0.5f),
                                        useCenter = false,
                                        style = Stroke(width = width, cap = StrokeCap.Butt),
                                        topLeft = ringTopLeft,
                                        size = ringSize
                                    )
                                    startAngle += fullSweep
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (selectedCategory == "All") "TOTAL SPENT" else selectedCategory.uppercase(),
                                color = DarkMutedText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = Formatters.formatInr(
                                    if (selectedCategory == "All") totalRupees * 100L
                                    else selectedRow?.totalPaise ?: 0L
                                ),
                                style = TabularNumStyle.copy(
                                    color = InkWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                maxLines = 1
                            )
                            if (selectedRow != null) {
                                Text(
                                    text = "${(selectedRow.totalPaise * 100 / totalDebit)}% of spending",
                                    color = DarkMutedText,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(18.dp))
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (state.categoryTotals.isEmpty()) {
                            Text("No spending data yet.", color = DarkMutedText, fontSize = 12.sp)
                        } else {
                            state.categoryTotals.take(6).forEach { row ->
                                LegendRow(
                                    row = row,
                                    total = totalDebit,
                                    active = row.category == selectedCategory,
                                    onClick = {
                                        selectedCategory = if (selectedCategory == row.category) "All" else row.category
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        items(filteredTxs, key = { it.id }) { tx ->
            PersonTransactionRow(tx = tx, modifier = Modifier.animateItem())
        }
    }
}

@Composable
private fun CategoryChip(label: String, active: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val background by animateColorAsState(
        if (active) SpiderRed else DarkSurfaceHigh,
        label = "chipBackground"
    )
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(999.dp),
        color = background,
        modifier = Modifier.pressScale(interaction)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (label != "All") {
                Box(
                    Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (active) InkWhite else CategoryPalette.colorFor(label))
                )
                Spacer(Modifier.width(7.dp))
            }
            Text(
                text = label,
                color = InkWhite,
                fontSize = 12.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}

@Composable
private fun LegendRow(row: CategoryTotalRow, total: Long, active: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = LocalIndication.current) { onClick() }
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(CategoryPalette.colorFor(row.category))
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = row.category,
            color = if (active) InkWhite else DarkOnSurface,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${row.totalPaise * 100 / total}%",
            style = TabularNumStyle.copy(color = DarkMutedText, fontSize = 12.sp)
        )
    }
}
