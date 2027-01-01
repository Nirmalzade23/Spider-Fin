package com.example.spider_fin.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budget_caps ORDER BY category ASC")
    fun observeCaps(): Flow<List<BudgetCapEntity>>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCap(cap: BudgetCapEntity)
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun seedDefaults(caps: List<BudgetCapEntity>)
    @Query("SELECT * FROM person_aliases WHERE raw_key = :rawKey LIMIT 1")
    suspend fun findAlias(rawKey: String): PersonAliasEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAlias(alias: PersonAliasEntity)
    @Query("SELECT * FROM chat_messages ORDER BY created_at_millis ASC")
    fun observeChat(): Flow<List<ChatMessageEntity>>
    @Insert
    suspend fun insertChat(msg: ChatMessageEntity): Long
    @Query("DELETE FROM chat_messages")
    suspend fun clearChat()
}