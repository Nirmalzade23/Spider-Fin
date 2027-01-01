package com.example.spider_fin.listner

import com.example.spider_fin.data.local.TransactionEntity
import com.example.spider_fin.data.local.TransactionType
import java.security.MessageDigest
import kotlin.math.roundToLong

object NameFirstMessageParser {
    private val UPI_PACKAGES = setOf(
        "com.google.android.apps.nbu.paisa.user",
        "com.phonepe.app",
        "net.one97.paytm",
        "in.org.npci.upiapp",
        "com.dreamplug.androidapp",
        "com.whatsapp"
    )
    private val GENERIC_TITLES = setOf(
        "google pay", "gpay", "phonepe", "paytm", "bhim", "cred",
        "whatsapp", "messages", "bank alert", "transaction alert", "upi alert"
    )
    private val NOISE_KEYWORDS = listOf(
        "otp", "one time password", "has requested", "requested money",
        "payment request", "declined", "failed", "unsuccessful",
        "offer", "cashback up to", "win ", "kyc", "expire", "due date"
    )
    private val AMOUNT_REGEX = Regex(
        """(?:rs\.?|inr|₹)\s*([0-9]{1,3}(?:,[0-9]{2,3})*(?:\.[0-9]{1,2})?|[0-9]+(?:\.[0-9]{1,2})?)""",
        RegexOption.IGNORE_CASE
    )
    private val CREDIT_REGEX = Regex(
        """\b(credited|received|deposited|refund|paid you|sent you|cashback received)\b""",
        RegexOption.IGNORE_CASE
    )
    private val DEBIT_REGEX = Regex(
        """\b(debited|spent|paid|sent|withdrawn|transferred|you paid)\b""",
        RegexOption.IGNORE_CASE
    )
    // Ordered by specificity
    private val NAME_PATTERNS = listOf(
        Regex("""(?:paid to|sent to|transferred to)\s+([A-Za-z0-9 .&_-]{2,40})""", RegexOption.IGNORE_CASE),
        Regex("""(?:received from|credited by)\s+([A-Za-z0-9 .&_-]{2,40})""", RegexOption.IGNORE_CASE),
        Regex("""VPA\s+[a-z0-9._-]+@[a-z]+\s*\(([^)]+)\)""", RegexOption.IGNORE_CASE),
        Regex("""(?:UPI|IMPS|NEFT)[/-](?:P2P|P2M)?[/-]?[0-9]*[/-]([A-Za-z][A-Za-z0-9 ._-]{1,35})""", RegexOption.IGNORE_CASE),
        Regex("""\b(?:to|from)\s+([A-Z][A-Za-z0-9 .&_-]{2,35})""")
    )
    private val VPA_REGEX = Regex("""([a-zA-Z0-9._-]+)@[a-zA-Z]+""")
    private val TRAILING_NOISE_REGEX = Regex(
        """\b(on|via|ref|upi|avl|bal|using|through|a/c|acct|info|utr|xx\d+)\b.*$""",
        RegexOption.IGNORE_CASE
    )
    fun parse(
        title: String,
        body: String,
        sourcePackage: String,
        timestampMillis: Long = System.currentTimeMillis()
    ): TransactionEntity? {
        val fullText = "$title $body".trim()
        val lower = fullText.lowercase()
        // 1. Filter noise (OTPs, requests, failures, spam)
        if (NOISE_KEYWORDS.any { it in lower }) return null
        // 2. Classify transaction direction
        val type = when {
            CREDIT_REGEX.containsMatchIn(lower) -> TransactionType.CREDIT
            DEBIT_REGEX.containsMatchIn(lower) -> TransactionType.DEBIT
            else -> return null
        }
        // 3. Extract ₹ amount into Long paise
        val amountMatch = AMOUNT_REGEX.find(fullText) ?: return null
        val numericStr = amountMatch.groupValues[1].replace(",", "")
        val rupees = numericStr.toDoubleOrNull() ?: return null
        val amountPaise = (rupees * 100.0).roundToLong()
        if (amountPaise <= 0L) return null
        // 4. Multi-stage Name-First extraction (no bank/account mask clutter)
        val rawCandidate = extractCounterpartyName(title, body, sourcePackage)
        val cleanName = cleanDisplayName(rawCandidate)
        val normalized = cleanName.lowercase()
        val isPerson = inferIsPerson(cleanName)
        val category = inferCategory(cleanName, type, isPerson)
        // 5. Deduplication hash: same amount + direction + person within same 2-minute bucket
        val twoMinuteBucket = timestampMillis / 120_000L
        val hash = sha256("$amountPaise|${type.name}|$normalized|$twoMinuteBucket")
        return TransactionEntity(
            messageHash = hash,
            amountPaise = amountPaise,
            type = type,
            personName = cleanName,
            normalizedName = normalized,
            rawCounterparty = rawCandidate,
            isPerson = isPerson,
            category = category,
            sourceApp = sourcePackage,
            createdAtMillis = timestampMillis
        )
    }
    private fun extractCounterpartyName(title: String, body: String, pkg: String): String {
        val cleanTitle = title.trim()
        // Stage 1: UPI apps often put contact name directly in notification title
        if (pkg in UPI_PACKAGES &&
            cleanTitle.length in 2..40 &&
            cleanTitle.lowercase() !in GENERIC_TITLES &&
            !AMOUNT_REGEX.containsMatchIn(cleanTitle)
        ) {
            return cleanTitle
        }
        // Stage 2: Regex body extraction
        for (pattern in NAME_PATTERNS) {
            val match = pattern.find(body)
            if (match != null) {
                val extracted = match.groupValues[1]
                    .replace(TRAILING_NOISE_REGEX, "")
                    .trim(' ', '-', '.', ':', '/')
                if (extracted.length >= 2) return extracted
            }
        }
        // Stage 3: Humanize VPA handle (rahul.sharma99@okicici -> Rahul Sharma)
        val vpa = VPA_REGEX.find(body)?.groupValues?.get(1)
        if (!vpa.isNullOrBlank()) {
            val words = vpa.replace(Regex("[0-9]+"), " ")
                .split('.', '_', '-', ' ')
                .filter { it.length >= 2 }
            if (words.isNotEmpty()) {
                return words.joinToString(" ") { w ->
                    w.lowercase().replaceFirstChar { it.uppercase() }
                }
            }
        }
        return "Unknown Contact"
    }
    private fun cleanDisplayName(raw: String): String {
        return raw.replace(TRAILING_NOISE_REGEX, "")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .split(" ")
            .filter { it.isNotBlank() }
            .joinToString(" ") { word ->
                if (word.all { it.isUpperCase() } && word.length <= 4) word
                else word.lowercase().replaceFirstChar { it.uppercase() }
            }
            .ifBlank { "Unknown Contact" }
    }
    private fun inferIsPerson(name: String): Boolean {
        val lower = name.lowercase()
        val merchants = listOf(
            "swiggy", "zomato", "uber", "ola", "amazon", "flipkart",
            "netflix", "spotify", "airtel", "jio", "bescom", "blinkit",
            "zepto", "irctc", "petrol", "mart", "store", "cafe", "pvt", "ltd"
        )
        return merchants.none { it in lower } && name != "Unknown Contact"
    }
    private fun inferCategory(name: String, type: TransactionType, isPerson: Boolean): String {
        if (type == TransactionType.CREDIT) return "Income"
        val lower = name.lowercase()
        return when {
            listOf("swiggy", "zomato", "cafe", "restaurant", "blinkit", "zepto").any { it in lower } -> "Food"
            listOf("uber", "ola", "rapido", "metro", "irctc", "petrol", "fuel").any { it in lower } -> "Travel"
            listOf("amazon", "flipkart", "myntra", "store", "mart").any { it in lower } -> "Shopping"
            listOf("airtel", "jio", "electricity", "bescom", "netflix", "recharge").any { it in lower } -> "Bills"
            isPerson -> "Transfer"
            else -> "Other"
        }
    }
    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}