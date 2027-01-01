package com.example.spider_fin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NorthEast
import androidx.compose.material.icons.filled.SouthWest
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spider_fin.data.local.TransactionEntity
import com.example.spider_fin.data.local.TransactionType
import com.example.spider_fin.ui.theme.CategoryPalette
import com.example.spider_fin.ui.theme.SpiderFinPalette
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkMutedText
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkOnSurface
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkSuccess
import com.example.spider_fin.ui.theme.SpiderFinPalette.InkWhite
import com.example.spider_fin.ui.theme.SpiderFinPalette.SpiderRed
import com.example.spider_fin.ui.theme.SpiderFinPalette.SpiderRedBright
import com.example.spider_fin.ui.theme.SpiderFinPalette.SpiderRedDeep
import com.example.spider_fin.ui.theme.TabularNumStyle
import com.example.spider_fin.util.Formatters


@Composable
fun PersonTransactionRow(
    tx: TransactionEntity,
    modifier: Modifier = Modifier,
    showPerson: Boolean = true,
    onClick: (() -> Unit)? = null
) {
    val isCredit = tx.type == TransactionType.CREDIT
    val direction = if (isCredit) "Received" else "Sent"
    val accent = if (isCredit) DarkSuccess else SpiderRedBright
    val sign = if (isCredit) "+" else "-"
    val note = tx.note.trim()

    Surface(
        color = SpiderFinPalette.DarkSurfaceContainer,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (isCredit) DarkSuccess.copy(alpha = 0.14f) else SpiderRed.copy(alpha = 0.18f))
            ) {
                Icon(
                    imageVector = if (isCredit) Icons.Filled.SouthWest else Icons.Filled.NorthEast,
                    contentDescription = direction,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (showPerson) {
                    Text(
                        text = tx.personName,
                        color = InkWhite,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "$direction • ${tx.category} • ${Formatters.formatDateTime(tx.createdAtMillis)}",
                        color = DarkMutedText,
                        fontSize = 12.sp,
                        maxLines = 1
                    )
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(direction, color = accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Spacer(Modifier.width(8.dp))
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(CategoryPalette.colorFor(tx.category))
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(tx.category, color = DarkOnSurface, fontSize = 13.sp)
                    }
                    Text(
                        text = buildString {
                            append(Formatters.formatDateTime(tx.createdAtMillis))
                            if (note.isNotEmpty()) append(" • ").append(note.take(60))
                        },
                        color = DarkMutedText,
                        fontSize = 12.sp,
                        maxLines = 2
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = Formatters.formatInr(tx.amountPaise, sign),
                style = TabularNumStyle.copy(
                    color = if (isCredit) DarkSuccess else InkWhite,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            )
        }
    }
}


@Composable
fun InitialBadge(name: String, modifier: Modifier = Modifier, size: Int = 40) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size.dp)
            .background(
                brush = Brush.linearGradient(listOf(SpiderRedBright, SpiderRedDeep)),
                shape = CircleShape
            )
    ) {
        Text(
            text = name.take(1).uppercase().ifEmpty { "?" },
            color = InkWhite,
            fontWeight = FontWeight.Bold,
            fontSize = (size * 0.45f).sp
        )
    }
}
