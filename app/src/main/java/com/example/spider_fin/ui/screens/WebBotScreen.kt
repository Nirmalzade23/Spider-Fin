package com.example.spider_fin.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spider_fin.chatbot.WebBotMessageUi
import com.example.spider_fin.chatbot.WebBotReply
import com.example.spider_fin.data.local.TransactionType
import com.example.spider_fin.ui.animations.SpiderManHead
import com.example.spider_fin.ui.animations.pressScale
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkMutedText
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkOnSurface
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkSecondary
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkSuccess
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkSurfaceContainer
import com.example.spider_fin.ui.theme.SpiderFinPalette.DarkSurfaceHigh
import com.example.spider_fin.ui.theme.SpiderFinPalette.InkBlack
import com.example.spider_fin.ui.theme.SpiderFinPalette.InkWhite
import com.example.spider_fin.ui.theme.SpiderFinPalette.SpiderRed
import com.example.spider_fin.ui.theme.SpiderFinPalette.SpiderRedBright
import com.example.spider_fin.ui.theme.TabularNumStyle
import com.example.spider_fin.util.Formatters
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun WebBotScreen(
    messages: List<WebBotMessageUi>,
    isTyping: Boolean,
    onSendQuery: (String) -> Unit,
    onPickPerson: (String, TransactionType?) -> Unit
) {
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val totalSlots = messages.sumOf { slotCount(it) } + (if (isTyping) 1 else 0)

    // Keep the conversation in view: follow the typing indicator, and when someone's ledger
    // arrives open it at the header so it reads top-to-bottom like a statement.
    LaunchedEffect(messages.size, isTyping) {
        val last = messages.lastOrNull() ?: return@LaunchedEffect
        val reply = last.reply
        if (!isTyping && reply is WebBotReply.PersonLedger) {
            listState.animateScrollToItem(messages.dropLast(1).sumOf { slotCount(it) })
        } else {
            listState.animateScrollToItem((totalSlots - 1).coerceAtLeast(0))
        }
    }

    fun submit() {
        val query = input.trim()
        if (query.isEmpty()) return
        onSendQuery(query)
        input = ""
    }

    // imePadding lifts the composer above the keyboard; the scaffold's own padding is
    // already consumed upstream so only the keyboard's overlap is applied here.
    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            messages.forEach { msg ->
                when (val reply = msg.reply) {
                    is WebBotReply.PersonLedger -> {
                        item(key = "m${msg.id}") {
                            PersonLedgerHeader(
                                reply = reply,
                                onPickPerson = onPickPerson,
                                modifier = Modifier.animateItem()
                            )
                        }
                        items(reply.transactions, key = { "m${msg.id}-t${it.id}" }) { tx ->
                            PersonTransactionRow(
                                tx = tx,
                                showPerson = false,
                                modifier = Modifier.animateItem()
                            )
                        }
                    }

                    is WebBotReply.TopPeople -> item(key = "m${msg.id}") {
                        BotRow(Modifier.animateItem()) {
                            PersonListCard(
                                title = reply.title,
                                rows = reply.rows.map { row ->
                                    PersonListRow(
                                        name = row.personName,
                                        subtitle = "${row.txCount} transactions",
                                        trailing = Formatters.formatInr(row.totalPaise),
                                        onClick = { onPickPerson(row.personName, null) }
                                    )
                                }
                            )
                        }
                    }

                    is WebBotReply.Disambiguation -> item(key = "m${msg.id}") {
                        BotRow(Modifier.animateItem()) {
                            PersonListCard(
                                title = "Several people match \"${reply.rawQuery}\"",
                                rows = reply.options.map { (name, count) ->
                                    PersonListRow(
                                        name = name,
                                        subtitle = "$count transactions",
                                        onClick = { onPickPerson(name, null) }
                                    )
                                }
                            )
                        }
                    }

                    is WebBotReply.SpendSummary -> item(key = "m${msg.id}") {
                        BotRow(Modifier.animateItem()) { SpendSummaryCard(reply) }
                    }

                    is WebBotReply.PlainText -> item(key = "m${msg.id}") {
                        BotRow(Modifier.animateItem()) { BotTextBubble(reply.message) }
                    }

                    null -> if (msg.isUser) {
                        item(key = "m${msg.id}") {
                            UserBubble(text = msg.text, modifier = Modifier.animateItem())
                        }
                    } else {
                        item(key = "m${msg.id}") {
                            BotRow(Modifier.animateItem()) { BotTextBubble(msg.text) }
                        }
                    }
                }
            }
            if (isTyping) {
                item(key = "typing") {
                    BotRow(Modifier.animateItem()) { TypingDots() }
                }
            }
        }

        Composer(
            input = input,
            onInputChange = { input = it },
            onSend = ::submit
        )
    }
}

/** How many list slots a message occupies; must mirror the LazyColumn below. */
private fun slotCount(msg: WebBotMessageUi): Int = when (val reply = msg.reply) {
    is WebBotReply.PersonLedger -> 1 + reply.transactions.size
    else -> 1
}

/** Bot messages sit beside a small Spider-Man head so the two sides of the chat read at a glance. */
@Composable
private fun BotRow(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        SpiderManHead(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(26.dp)
        )
        Spacer(Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) { content() }
    }
}

@Composable
private fun UserBubble(text: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
        Surface(
            color = SpiderRed,
            shape = RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp),
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(
                text = text,
                color = InkWhite,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@Composable
private fun BotTextBubble(text: String) {
    Surface(
        color = DarkSurfaceContainer,
        shape = RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp),
        modifier = Modifier.widthIn(max = 320.dp)
    ) {
        Text(
            text = text,
            color = DarkOnSurface,
            fontSize = 14.sp,
            lineHeight = 21.sp,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun TypingDots() {
    val t by rememberInfiniteTransition(label = "typing").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "typingPhase"
    )
    Surface(color = DarkSurfaceContainer, shape = RoundedCornerShape(18.dp)) {
        Canvas(
            Modifier
                .padding(horizontal = 14.dp, vertical = 14.dp)
                .size(width = 30.dp, height = 10.dp)
        ) {
            repeat(3) { i ->
                val lift = (sin((t * 2f + i * 2f / 3f) * PI.toFloat()) + 1f) / 2f
                drawCircle(
                    color = InkWhite.copy(alpha = 0.35f + 0.65f * lift),
                    radius = size.height * 0.22f,
                    center = Offset(
                        x = size.width * (0.17f + 0.33f * i),
                        y = size.height * 0.70f - size.height * 0.40f * lift
                    )
                )
            }
        }
    }
}

@Composable
private fun PersonLedgerHeader(
    reply: WebBotReply.PersonLedger,
    onPickPerson: (String, TransactionType?) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DarkSurfaceContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                InitialBadge(name = reply.personName)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = reply.personName,
                        color = InkWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "${reply.transactions.size} transactions",
                        color = DarkMutedText,
                        fontSize = 12.sp
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                StatCell(
                    label = "Sent",
                    value = Formatters.formatInr(reply.sentPaise, "-"),
                    color = SpiderRedBright,
                    modifier = Modifier.weight(1f)
                )
                StatCell(
                    label = "Received",
                    value = Formatters.formatInr(reply.receivedPaise, "+"),
                    color = DarkSuccess,
                    modifier = Modifier.weight(1f)
                )
                StatCell(
                    label = "Net",
                    value = Formatters.formatInr(reply.netPaise, if (reply.netPaise >= 0) "+" else ""),
                    color = DarkSecondary,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "All" to null,
                    "Only sent" to TransactionType.DEBIT,
                    "Only received" to TransactionType.CREDIT
                ).forEach { (label, filter) ->
                    FilterPill(
                        label = label,
                        selected = reply.activeFilter == filter,
                        onClick = { onPickPerson(reply.personName, filter) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCell(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(),
            color = DarkMutedText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = TabularNumStyle.copy(color = color, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(999.dp),
        color = if (selected) SpiderRed else DarkSurfaceHigh,
        modifier = Modifier.pressScale(interaction)
    ) {
        Text(
            text = label,
            color = InkWhite,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

private data class PersonListRow(
    val name: String,
    val subtitle: String,
    val trailing: String? = null,
    val onClick: () -> Unit
)

@Composable
private fun PersonListCard(title: String, rows: List<PersonListRow>) {
    Surface(
        color = DarkSurfaceContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Text(
                text = title,
                color = InkWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 4.dp)
            )
            rows.forEach { row ->
                val interaction = remember { MutableInteractionSource() }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressScale(interaction)
                        .clickable(
                            interactionSource = interaction,
                            indication = LocalIndication.current
                        ) { row.onClick() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InitialBadge(name = row.name, size = 32)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(row.name, color = InkWhite, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(row.subtitle, color = DarkMutedText, fontSize = 12.sp)
                    }
                    row.trailing?.let {
                        Text(
                            text = it,
                            style = TabularNumStyle.copy(color = DarkOnSurface, fontSize = 13.sp)
                        )
                    }
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = DarkMutedText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

@Composable
private fun SpendSummaryCard(reply: WebBotReply.SpendSummary) {
    Surface(
        color = DarkSurfaceContainer,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "${reply.title} · ${reply.txCount} transactions",
                color = InkWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                StatCell(
                    label = "In",
                    value = Formatters.formatInr(reply.inflowPaise, "+"),
                    color = DarkSuccess,
                    modifier = Modifier.weight(1f)
                )
                StatCell(
                    label = "Out",
                    value = Formatters.formatInr(reply.outflowPaise, "-"),
                    color = SpiderRedBright,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun Composer(
    input: String,
    onInputChange: (String) -> Unit,
    onSend: () -> Unit
) {
    val sendInteraction = remember { MutableInteractionSource() }
    val canSend = input.isNotBlank()

    Surface(color = InkBlack, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                placeholder = { Text("Ask about anyone") },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSend() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = DarkSurfaceHigh,
                    unfocusedContainerColor = DarkSurfaceHigh,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    cursorColor = SpiderRedBright
                ),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(10.dp))
            IconButton(
                onClick = onSend,
                enabled = canSend,
                interactionSource = sendInteraction,
                modifier = Modifier
                    .size(46.dp)
                    .pressScale(sendInteraction)
                    .clip(RoundedCornerShape(23.dp))
                    .background(if (canSend) SpiderRed else DarkSurfaceHigh)
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = if (canSend) InkWhite else DarkMutedText
                )
            }
        }
    }
}
