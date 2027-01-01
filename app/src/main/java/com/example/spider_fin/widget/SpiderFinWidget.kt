package com.example.spider_fin.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.spider_fin.MainActivity
import com.example.spider_fin.data.local.SpiderFinDatabase
import com.example.spider_fin.data.local.SpiderPrefs
import com.example.spider_fin.data.local.TransactionEntity
import com.example.spider_fin.data.local.TransactionType
import com.example.spider_fin.ui.theme.SpiderFinPalette
import com.example.spider_fin.util.Formatters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

class SpiderFinWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = SpiderFinDatabase.getInstance(context)
        val prefs = SpiderPrefs(context)
        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val todaySpent = db.transactionDao().getTotalDebitSinceOnce(todayStart)
        val dailyLimit = prefs.dailyLimitPaise.value
        val recent = db.transactionDao().getRecentOnce(4)

        provideContent {
            WidgetContent(
                todaySpent = todaySpent,
                spideyAlert = todaySpent >= (dailyLimit * 0.85).toLong(),
                recent = recent
            )
        }
    }

    @Composable
    private fun WidgetContent(
        todaySpent: Long,
        spideyAlert: Boolean,
        recent: List<TransactionEntity>
    ) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(SpiderFinPalette.InkBlack))
                .clickable(actionStartActivity<MainActivity>())
                .padding(12.dp)
        ) {
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                Text(
                    text = "TODAY: ${Formatters.formatInr(todaySpent)}",
                    style = TextStyle(
                        color = ColorProvider(SpiderFinPalette.InkWhite),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    modifier = GlanceModifier.defaultWeight()
                )
                if (spideyAlert) {
                    Text(
                        text = "SPIDEY-SENSE!",
                        style = TextStyle(
                            color = ColorProvider(SpiderFinPalette.SpiderRed),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    )
                }
            }
            Spacer(GlanceModifier.height(8.dp))
            if (recent.isEmpty()) {
                Text(
                    text = "No transactions yet",
                    style = TextStyle(
                        color = ColorProvider(SpiderFinPalette.DarkMutedText),
                        fontSize = 12.sp
                    )
                )
            } else {
                recent.forEach { tx ->
                    val sign = if (tx.type == TransactionType.CREDIT) "+" else "-"
                    Row(modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp)) {
                        Text(
                            text = tx.personName,
                            style = TextStyle(
                                color = ColorProvider(SpiderFinPalette.DarkOnSurface),
                                fontSize = 12.sp
                            ),
                            modifier = GlanceModifier.defaultWeight()
                        )
                        Text(
                            text = Formatters.formatInr(tx.amountPaise, sign),
                            style = TextStyle(
                                color = ColorProvider(
                                    if (tx.type == TransactionType.CREDIT) SpiderFinPalette.DarkSuccess
                                    else SpiderFinPalette.SpiderRed
                                ),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}

class SpiderFinWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = SpiderFinWidget()
}

object SpiderFinWidgetUpdater {
    fun requestUpdate(context: Context) {
        CoroutineScope(Dispatchers.IO).launch {
            val manager = GlanceAppWidgetManager(context)
            manager.getGlanceIds(SpiderFinWidget::class.java).forEach { id ->
                SpiderFinWidget().update(context, id)
            }
        }
    }
}
