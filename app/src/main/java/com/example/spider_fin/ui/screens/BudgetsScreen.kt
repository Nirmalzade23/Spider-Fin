package com.example.spider_fin.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spider_fin.data.local.BudgetCapEntity
import com.example.spider_fin.ui.animations.countUpRupees
import com.example.spider_fin.ui.animations.pressScale
import com.example.spider_fin.ui.theme.SpiderFinPalette
import com.example.spider_fin.ui.theme.TabularNumStyle
import com.example.spider_fin.ui.viewmodel.DashboardUiState
import com.example.spider_fin.util.Formatters

@Composable
fun BudgetsScreen(
    state: DashboardUiState,
    onEditBudget: (category: String, newLimitPaise: Long) -> Unit
) {
    val totalCap = state.budgetCaps.sumOf { it.monthlyLimitPaise }.coerceAtLeast(1L)
    val remaining = totalCap - state.monthlyOutflowPaise
    val remainingRupees = countUpRupees(remaining)
    val spentMap = state.categoryTotals.associate { it.category to it.totalPaise }
    var editingCategory by remember { mutableStateOf<String?>(null) }

    val headroomProgress by animateFloatAsState(
        targetValue = (state.monthlyOutflowPaise.toFloat() / totalCap).coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "headroomProgress"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Surface(
                    color = SpiderFinPalette.DarkSurfaceContainer,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, SpiderFinPalette.RedHairline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "REMAINING HEADROOM",
                            color = SpiderFinPalette.DarkMutedText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            Formatters.formatInr(remainingRupees * 100L),
                            style = TabularNumStyle.copy(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (remaining >= 0) SpiderFinPalette.DarkSuccess
                                else SpiderFinPalette.SpiderRed
                            )
                        )
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { headroomProgress },
                            color = SpiderFinPalette.SpiderRedBright,
                            trackColor = SpiderFinPalette.DarkSurfaceHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    }
                }
            }

            items(state.budgetCaps, key = { it.category }) { cap ->
                val spent = spentMap[cap.category] ?: 0L
                val ratio = (spent.toFloat() / cap.monthlyLimitPaise.coerceAtLeast(1L)).coerceIn(0f, 1f)
                val animatedRatio by animateFloatAsState(
                    targetValue = ratio,
                    animationSpec = tween(700),
                    label = "capRatio"
                )
                val editInteraction = remember { MutableInteractionSource() }
                Surface(
                    color = SpiderFinPalette.DarkSurfaceContainer,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    cap.category,
                                    color = SpiderFinPalette.InkWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "${Formatters.formatInr(spent)} of ${Formatters.formatInr(cap.monthlyLimitPaise)}",
                                    style = TabularNumStyle.copy(
                                        color = SpiderFinPalette.DarkMutedText,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                            FilledTonalButton(
                                onClick = { editingCategory = cap.category },
                                interactionSource = editInteraction,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.pressScale(editInteraction)
                            ) {
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Edit")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { animatedRatio },
                            color = if (ratio >= 0.85f) SpiderFinPalette.DarkWarning
                            else SpiderFinPalette.DarkSuccess,
                            trackColor = SpiderFinPalette.DarkSurfaceHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(999.dp))
                        )
                    }
                }
            }
        }

        editingCategory?.let { category ->
            val cap = state.budgetCaps.firstOrNull { it.category == category }
            if (cap != null) {
                EditBudgetDialog(
                    category = cap.category,
                    currentLimitPaise = cap.monthlyLimitPaise,
                    onDismiss = { editingCategory = null },
                    onSave = { newLimitPaise ->
                        onEditBudget(cap.category, newLimitPaise)
                        editingCategory = null
                    }
                )
            }
        }
    }
}

@Composable
private fun EditBudgetDialog(
    category: String,
    currentLimitPaise: Long,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit
) {
    var amountText by remember(category) {
        mutableStateOf((currentLimitPaise / 100).toString())
    }
    // Amount is typed in whole rupees; cap the input at 9 digits so the paise value fits a Long
    val limitPaise = amountText.toLongOrNull()?.let { it * 100 }
    val isValid = limitPaise != null && limitPaise >= BudgetCapEntity.MIN_LIMIT_PAISE

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit budget") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Monthly limit for $category",
                    color = SpiderFinPalette.DarkMutedText
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { input ->
                        amountText = input.filter { it.isDigit() }.take(9)
                    },
                    prefix = { Text("₹") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { limitPaise?.takeIf { isValid }?.let(onSave) }
                    ),
                    isError = !isValid,
                    supportingText = {
                        if (!isValid) {
                            Text("Enter ₹${BudgetCapEntity.MIN_LIMIT_PAISE / 100} or more")
                        }
                    }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { limitPaise?.takeIf { isValid }?.let(onSave) },
                enabled = isValid
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
