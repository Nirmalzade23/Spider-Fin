package com.example.spider_fin.chatbot

import com.example.spider_fin.data.local.TransactionType
import com.example.spider_fin.data.repository.LocalLedgerRepository
import java.util.Calendar

class WebBotEngine(private val repo: LocalLedgerRepository) {

    private val stopWords = setOf(
        "show", "me", "the", "all", "transactions", "transaction", "tx",
        "with", "for", "history", "of", "from", "to", "paid", "pay",
        "sent", "send", "received", "receive", "got", "how", "much",
        "did", "i", "money", "this", "month", "last", "7", "days", "today", "week"
    )

    suspend fun processQuery(rawInput: String): WebBotReply {
        val cleaned = rawInput.trim()
        if (cleaned.isEmpty()) {
            return WebBotReply.PlainText("Type a person's name like \"Rahul\" or \"today spend\".")
        }

        val lower = cleaned.lowercase()

        if ("top people" in lower || "who did i pay" in lower || "most paid" in lower) {
            val rows = repo.getTopPeople(TransactionType.DEBIT, limit = 5)
            return if (rows.isEmpty()) {
                WebBotReply.PlainText("No person-to-person transfers recorded yet.")
            } else {
                WebBotReply.TopPeople("Top People You Paid", rows)
            }
        }

        if ("today spend" in lower || "monthly summary" in lower || lower == "summary") {
            val since = if ("today" in lower) startOfTodayMillis() else startOfMonthMillis()
            val txs = repo.queryByPerson("", null, since)
            val inflow = txs.filter { it.type == TransactionType.CREDIT }.sumOf { it.amountPaise }
            val outflow = txs.filter { it.type == TransactionType.DEBIT }.sumOf { it.amountPaise }
            val title = if ("today" in lower) "Today's Summary" else "This Month's Summary"
            return WebBotReply.SpendSummary(title, inflow, outflow, txs.size)
        }

        val filterType = when {
            listOf("paid", "sent", "pay", "send", "debit").any { Regex("""\b$it\b""").containsMatchIn(lower) } ->
                TransactionType.DEBIT
            listOf("received", "receive", "from", "got", "credit").any { Regex("""\b$it\b""").containsMatchIn(lower) } ->
                TransactionType.CREDIT
            else -> null
        }

        val sinceMillis = when {
            "this month" in lower -> startOfMonthMillis()
            "last 7 days" in lower || "this week" in lower ->
                System.currentTimeMillis() - 7L * 86_400_000L
            "today" in lower -> startOfTodayMillis()
            else -> null
        }

        val extractedName = lower
            .replace(Regex("[^a-z0-9 ]"), " ")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() && it !in stopWords }
            .joinToString(" ")
            .trim()

        if (extractedName.isEmpty()) {
            return WebBotReply.PlainText("Try typing a name like \"Rahul\", \"Priya\", or \"transactions with Amit\".")
        }

        var matchedPeople = repo.findMatchingPeople(extractedName)

        if (matchedPeople.isEmpty() && extractedName.length >= 4) {
            val allNorms = repo.getAllNormalizedNames()
            val fuzzyMatch = allNorms
                .flatMap { full ->
                    full.split(" ").map { token -> full to levenshtein(extractedName, token) }
                }
                .filter { (_, dist) -> dist <= 2 }
                .minByOrNull { (_, dist) -> dist }
                ?.first

            if (fuzzyMatch != null) {
                matchedPeople = repo.findMatchingPeople(fuzzyMatch)
            }
        }

        if (matchedPeople.isEmpty()) {
            return WebBotReply.PlainText("No transactions found matching \"$extractedName\".")
        }

        val distinctPeople = matchedPeople.distinctBy { it.lowercase() }
        if (distinctPeople.size > 1 && distinctPeople.none { it.equals(extractedName, ignoreCase = true) }) {
            val options = distinctPeople.map { person ->
                val count = repo.queryByPerson(person.lowercase(), null, null).size
                person to count
            }
            return WebBotReply.Disambiguation(extractedName, options)
        }

        val targetPerson = distinctPeople.firstOrNull { it.equals(extractedName, ignoreCase = true) }
            ?: distinctPeople.first()

        return buildPersonLedger(targetPerson, filterType, sinceMillis)
    }

    suspend fun buildPersonLedger(
        personName: String,
        filterType: TransactionType? = null,
        sinceMillis: Long? = null
    ): WebBotReply.PersonLedger {
        val norm = personName.trim().lowercase()
        val allForPerson = repo.queryByPerson(norm, null, sinceMillis)
        val filtered = if (filterType == null) allForPerson else allForPerson.filter { it.type == filterType }

        val sent = allForPerson.filter { it.type == TransactionType.DEBIT }.sumOf { it.amountPaise }
        val received = allForPerson.filter { it.type == TransactionType.CREDIT }.sumOf { it.amountPaise }

        return WebBotReply.PersonLedger(
            personName = filtered.firstOrNull()?.personName ?: personName,
            normalizedName = norm,
            sentPaise = sent,
            receivedPaise = received,
            netPaise = received - sent,
            transactions = filtered,
            activeFilter = filterType
        )
    }

    private fun levenshtein(a: String, b: String): Int {
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prevDiag = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val temp = dp[j]
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prevDiag + cost)
                prevDiag = temp
            }
        }
        return dp[b.length]
    }

    private fun startOfTodayMillis(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun startOfMonthMillis(): Long = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}
