package com.example.spider_fin.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class SpiderConverters {
    @TypeConverter fun fromTxType(v: TransactionType): String = v.name
    @TypeConverter
    fun toTxType(v: String): TransactionType = TransactionType.valueOf(v)
    @TypeConverter fun fromSender(v: ChatSender): String = v.name
    @TypeConverter fun toSender(v: String): ChatSender = ChatSender.valueOf(v)
}
@Database(
    entities = [
        TransactionEntity::class,
        PersonAliasEntity::class,
        BudgetCapEntity::class,
        ChatMessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(SpiderConverters::class)
abstract class SpiderFinDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    companion object {
        @Volatile private var INSTANCE: SpiderFinDatabase? = null
        fun getInstance(context: Context): SpiderFinDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SpiderFinDatabase::class.java,
                    "spiderfin_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}