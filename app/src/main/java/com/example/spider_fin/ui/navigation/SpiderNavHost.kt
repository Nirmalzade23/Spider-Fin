package com.example.spider_fin.ui.navigation

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.DonutLarge
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SpaceDashboard
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.SpaceDashboard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.spider_fin.R
import com.example.spider_fin.data.local.TransactionEntity
import com.example.spider_fin.listner.BankNotificationListener
import com.example.spider_fin.ui.animations.HeaderSpideyAvatar
import com.example.spider_fin.ui.animations.WebShooterBurstOverlay
import com.example.spider_fin.ui.screens.BudgetsScreen
import com.example.spider_fin.ui.screens.LedgerScreen
import com.example.spider_fin.ui.screens.OverviewScreen
import com.example.spider_fin.ui.screens.SpendingScreen
import com.example.spider_fin.ui.screens.WebBotScreen
import com.example.spider_fin.ui.theme.SpiderFinPalette
import com.example.spider_fin.ui.viewmodel.DashboardViewModel
import com.example.spider_fin.ui.viewmodel.WebBotViewModel

enum class SpiderTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    OVERVIEW("Overview", Icons.Filled.SpaceDashboard, Icons.Outlined.SpaceDashboard),
    SPENDING("Spending", Icons.Filled.DonutLarge, Icons.Outlined.DonutLarge),
    BUDGETS("Budgets", Icons.Filled.Savings, Icons.Outlined.Savings),
    LEDGER(
        "Ledger",
        Icons.AutoMirrored.Filled.ReceiptLong,
        Icons.AutoMirrored.Outlined.ReceiptLong
    ),
    WEBBOT("WebBot", Icons.Filled.SmartToy, Icons.Outlined.SmartToy)
}

@Composable
fun SpiderFinRoot(
    dashboardVm: DashboardViewModel,
    webBotVm: WebBotViewModel,
    onExportCsv: (List<TransactionEntity>) -> Unit
) {
    val context = LocalContext.current
    val dashState by dashboardVm.uiState.collectAsState()
    val botMessages by webBotVm.messages.collectAsState()
    val botTyping by webBotVm.typing.collectAsState()

    var currentTab by remember { mutableStateOf(SpiderTab.OVERVIEW) }
    var burstTrigger by remember { mutableIntStateOf(0) }
    var listenerEnabled by remember { mutableStateOf(BankNotificationListener.isEnabled(context)) }

    // The listener can only be switched on in system settings, so re-check whenever we come back
    LifecycleResumeEffect(Unit) {
        listenerEnabled = BankNotificationListener.isEnabled(context)
        onPauseOrDispose { }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Surface(color = SpiderFinPalette.InkBlack) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeaderSpideyAvatar(
                            drawableResId = R.drawable.spidey_noir_emblem,
                            spideySenseActive = dashState.dailyBudgetRatio >= 0.85f,
                            onTap = { burstTrigger++ }
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "SPIDER-FIN",
                                color = SpiderFinPalette.InkWhite,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                letterSpacing = 1.5.sp
                            )
                            Text(
                                "100% ON-DEVICE",
                                color = SpiderFinPalette.DarkMutedText,
                                fontSize = 10.sp,
                                letterSpacing = 1.2.sp
                            )
                        }
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = SpiderFinPalette.InkBlack) {
                    SpiderTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.15f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "tabIconPop"
                        )
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                Icon(
                                    if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label,
                                    modifier = Modifier.graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                                )
                            },
                            label = { Text(tab.label, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SpiderFinPalette.SpiderRed,
                                selectedTextColor = SpiderFinPalette.SpiderRed,
                                indicatorColor = SpiderFinPalette.DarkSurfaceHigh,
                                unselectedIconColor = SpiderFinPalette.DarkMutedText,
                                unselectedTextColor = SpiderFinPalette.DarkMutedText
                            )
                        )
                    }
                }
            }
        ) { padding ->
            val ease = CubicBezierEasing(0.2f, 0f, 0f, 1f)
            AnimatedContent(
                targetState = currentTab,
                transitionSpec = {
                    // Slide in the direction you're travelling, like pages in a book
                    val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
                    (slideInHorizontally(tween(360, easing = ease)) { it / 5 * direction } +
                        fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(200, easing = ease)) { -it / 8 * direction } +
                            fadeOut(tween(150)))
                },
                modifier = Modifier
                    .padding(padding)
                    .consumeWindowInsets(padding),
                label = "tabSwitch"
            ) { tab ->
                when (tab) {
                    SpiderTab.OVERVIEW -> OverviewScreen(
                        state = dashState,
                        listenerEnabled = listenerEnabled,
                        onGrantListenerClick = {
                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        },
                        onSelectTimeframe = dashboardVm::selectTimeframe,
                        onOpenFullLedger = { currentTab = SpiderTab.LEDGER }
                    )

                    SpiderTab.SPENDING -> SpendingScreen(state = dashState)

                    SpiderTab.BUDGETS -> BudgetsScreen(
                        state = dashState,
                        onEditBudget = dashboardVm::setBudgetLimit
                    )

                    SpiderTab.LEDGER -> LedgerScreen(
                        state = dashState,
                        onSimulateMessage = { t, b ->
                            dashboardVm.simulateIncomingMessage(t, b) { burstTrigger++ }
                        },
                        onRenamePerson = dashboardVm::renamePerson,
                        onUpdateCategory = dashboardVm::updateCategory,
                        onDeleteTx = dashboardVm::deleteTransaction,
                        onExportCsv = onExportCsv
                    )

                    SpiderTab.WEBBOT -> WebBotScreen(
                        messages = botMessages,
                        isTyping = botTyping,
                        onSendQuery = { q -> webBotVm.sendQuery(q) { burstTrigger++ } },
                        onPickPerson = { name, filter ->
                            webBotVm.selectDisambiguatedPerson(name, filter)
                        }
                    )
                }
            }
        }

        WebShooterBurstOverlay(triggerId = burstTrigger)
    }
}
