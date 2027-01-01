package com.example.spider_fin.data.local

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Insert
import kotlinx.coroutines.flow.Flow



data class CategoryTotalRow(
    val category: String,
    val totalPaise: Long
)
data class PersonTotalRow(
    @ColumnInfo(name = "person_name") val personName: String,
    @ColumnInfo(name = "normalized_name") val normalizedName: String,
    val totalPaise: Long,
    val txCount: Int
)

@Dao
interface TransactionDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnore(tx: TransactionEntity): Long
    @Query("SELECT * FROM transactions ORDER BY created_at_millis DESC")
    fun observeAll(): Flow<List<TransactionEntity>>
    @Query("SELECT * FROM transactions ORDER BY created_at_millis DESC LIMIT :limit")
    suspend fun getRecentOnce(limit: Int): List<TransactionEntity>
    @Query("""
        SELECT COALESCE(SUM(amount_paise), 0) FROM transactions
        WHERE type = 'DEBIT' AND created_at_millis >= :startMillis
    """)
    suspend fun getTotalDebitSinceOnce(startMillis: Long): Long
    @Query("""
        SELECT DISTINCT person_name FROM transactions
        WHERE normalized_name LIKE '%' || :query || '%'
        ORDER BY created_at_millis DESC
    """)
    suspend fun findMatchingPeople(query: String): List<String>
    @Query("SELECT DISTINCT normalized_name FROM transactions")
    suspend fun getAllNormalizedNames(): List<String>
    @Query("""
        SELECT * FROM transactions
        WHERE normalized_name LIKE '%' || :normalizedQuery || '%'
          AND (:type IS NULL OR type = :type)
          AND (:sinceMillis IS NULL OR created_at_millis >= :sinceMillis)
        ORDER BY created_at_millis DESC
    """)
    suspend fun queryByPerson(
        normalizedQuery: String,
        type: TransactionType? = null,
        sinceMillis: Long? = null
    ): List<TransactionEntity>
    @Query("""
        SELECT person_name, normalized_name,
               SUM(amount_paise) AS totalPaise,
               COUNT(*) AS txCount
        FROM transactions
        WHERE type = :type AND is_person = 1
        GROUP BY normalized_name
        ORDER BY totalPaise DESC
        LIMIT :limit
    """)
    suspend fun getTopPeople(type: TransactionType, limit: Int = 5): List<PersonTotalRow>
    @Query("""
        UPDATE transactions
        SET person_name = :newName, normalized_name = :newNormalized
        WHERE normalized_name = :oldNormalized
    """)
    suspend fun renamePerson(oldNormalized: String, newName: String, newNormalized: String)
    @Query("UPDATE transactions SET category = :category WHERE id = :id")
    suspend fun updateCategory(id: Long, category: String)
    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)
    @Query("""
        SELECT category, SUM(amount_paise) AS totalPaise
        FROM transactions
        WHERE type = 'DEBIT' AND created_at_millis >= :startMillis
        GROUP BY category
        ORDER BY totalPaise DESC
    """)
    fun observeCategoryTotals(startMillis: Long): Flow<List<CategoryTotalRow>>
}