package com.example.spider_fin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.spider_fin.chatbot.WebBotEngine
import com.example.spider_fin.chatbot.WebBotMessageUi
import com.example.spider_fin.chatbot.WebBotReply
import com.example.spider_fin.data.local.TransactionType
import com.example.spider_fin.data.repository.LocalLedgerRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WebBotViewModel(private val repo: LocalLedgerRepository) : ViewModel() {
    private val engine = WebBotEngine(repo)
    private var nextId = 1L

    private val welcomeText =
        "WebBot here. Type a name and I'll pull up every transaction with that person. " +
            "Nothing leaves your phone."

    private val _messages = MutableStateFlow(
        listOf(
            WebBotMessageUi(
                id = nextId++,
                isUser = false,
                text = welcomeText,
                reply = WebBotReply.PlainText(welcomeText),
                timestampMillis = System.currentTimeMillis()
            )
        )
    )
    val messages: StateFlow<List<WebBotMessageUi>> = _messages.asStateFlow()

    private val _typing = MutableStateFlow(false)
    val typing: StateFlow<Boolean> = _typing.asStateFlow()

    fun sendQuery(text: String, onPersonMatched: () -> Unit = {}) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        val userMsg = WebBotMessageUi(
            id = nextId++,
            isUser = true,
            text = trimmed,
            timestampMillis = System.currentTimeMillis()
        )
        _messages.update { it + userMsg }

        answer {
            val reply = engine.processQuery(trimmed)
            if (reply is WebBotReply.PersonLedger) onPersonMatched()
            reply
        }
    }

    fun selectDisambiguatedPerson(personName: String, filterType: TransactionType? = null) {
        answer { engine.buildPersonLedger(personName, filterType) }
    }


    private fun answer(reply: suspend () -> WebBotReply) {
        _typing.value = true
        viewModelScope.launch {
            try {
                val startedAt = System.currentTimeMillis()
                val result = reply()
                val remaining = MIN_THINK_MILLIS - (System.currentTimeMillis() - startedAt)
                if (remaining > 0) delay(remaining)
                _messages.update {
                    it + WebBotMessageUi(
                        id = nextId++,
                        isUser = false,
                        text = "",
                        reply = result,
                        timestampMillis = System.currentTimeMillis()
                    )
                }
            } finally {
                _typing.value = false
            }
        }
    }

    private companion object {
        // Local lookups finish in a few ms; holding the indicator briefly lets the reply land
        const val MIN_THINK_MILLIS = 450L
    }

    class Factory(private val repo: LocalLedgerRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            WebBotViewModel(repo) as T
    }
}
