package com.example.spider_fin.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TransactionType{DEBIT, CREDIT}
enum class ChatSender{USER, WEBOT}

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["message_hash"], unique = true),
        Index(value = ["normalized_name"]),
        Index(value = ["created_at_millis"])
    ]
)

data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    @ColumnInfo(name = "message_hash") val messageHash: String,
    @ColumnInfo(name = "amount_paise") val amountPaise: Long,
    val type: TransactionType,
    @ColumnInfo(name = "person_name") val personName: String,
    @ColumnInfo(name = "normalized_name") val normalizedName: String,
    @ColumnInfo(name = "raw_counterparty") val rawCounterparty: String,
    @ColumnInfo(name = "is_person") val isPerson: Boolean,
    val category: String,
    @ColumnInfo(name = "source_app") val sourceApp: String,
    val note: String = "",
    @ColumnInfo(name = "created_at_millis") val createdAtMillis: Long
)
@Entity(tableName = "person_aliases")
data class PersonAliasEntity(
    @PrimaryKey @ColumnInfo(name = "raw_key") val rawKey: String,
    @ColumnInfo(name = "canonical_name") val canonicalName: String,
    @ColumnInfo(name = "updated_at_millis") val updatedAtMillis: Long
)

@Entity(tableName = "budget_caps")
data class BudgetCapEntity(
    @PrimaryKey val category: String,
    @ColumnInfo(name = "monthly_limit_paise") val monthlyLimitPaise: Long
) {
    companion object {
        /** Smallest monthly cap a category can have, in paise (₹500). */
        const val MIN_LIMIT_PAISE = 500_00L
    }
}

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val sender: ChatSender,
    val text: String,
    @ColumnInfo(name = "matched_person") val matchedPerson: String? = null,
    @ColumnInfo(name = "filter_type") val filterType: TransactionType? = null,
    @ColumnInfo(name = "created_at_millis") val createdAtMillis: Long
)