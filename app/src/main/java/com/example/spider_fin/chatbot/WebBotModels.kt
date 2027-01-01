package com.example.spider_fin.chatbot

import com.example.spider_fin.data.local.PersonTotalRow
import com.example.spider_fin.data.local.TransactionEntity
import com.example.spider_fin.data.local.TransactionType

sealed interface WebBotReply {
    data class PersonLedger(
        val personName: String,
        val normalizedName: String,
        val sentPaise: Long,
        val receivedPaise: Long,
        val netPaise: Long,
        val transactions: List<TransactionEntity>,
        val activeFilter: TransactionType? = null
    ) : WebBotReply

    data class Disambiguation(
        val rawQuery: String,
        val options: List<Pair<String, Int>>
    ) : WebBotReply

    data class TopPeople(
        val title: String,
        val rows: List<PersonTotalRow>
    ) : WebBotReply

    data class SpendSummary(
        val title: String,
        val inflowPaise: Long,
        val outflowPaise: Long,
        val txCount: Int
    ) : WebBotReply

    data class PlainText(val message: String) : WebBotReply
}

data class WebBotMessageUi(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val reply: WebBotReply? = null,
    val timestampMillis: Long
)
