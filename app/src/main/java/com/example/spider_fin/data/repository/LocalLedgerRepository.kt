package com.example.spider_fin.data.repository

import com.example.spider_fin.data.local.BudgetCapEntity
import com.example.spider_fin.data.local.BudgetDao
import com.example.spider_fin.data.local.CategoryTotalRow
import com.example.spider_fin.data.local.ChatMessageEntity
import com.example.spider_fin.data.local.PersonAliasEntity
import com.example.spider_fin.data.local.TransactionDao
import com.example.spider_fin.data.local.TransactionEntity
import com.example.spider_fin.data.local.TransactionType
import kotlinx.coroutines.flow.Flow

class LocalLedgerRepository(
    private val txDao: TransactionDao,
    private val budgetDao: BudgetDao
) {
    val allTransactions: Flow<List<TransactionEntity>> = txDao.observeAll()
    val budgetCaps: Flow<List<BudgetCapEntity>> = budgetDao.observeCaps()
    val chatMessages: Flow<List<ChatMessageEntity>> = budgetDao.observeChat()
    fun observeCategoryTotals(startMillis: Long): Flow<List<CategoryTotalRow>> =
        txDao.observeCategoryTotals(startMillis)

    suspend fun ensureDefaultBudgets() {
        budgetDao.seedDefaults(
            listOf(
                BudgetCapEntity("Food", 8_000_00L),
                BudgetCapEntity("Travel", 4_000_00L),
                BudgetCapEntity("Shopping", 6_000_00L),
                BudgetCapEntity("Bills", 5_000_00L),
                BudgetCapEntity("Transfer", 10_000_00L),
                BudgetCapEntity("Other", 3_000_00L)
            )
        )
    }
    suspend fun insertParsedTransaction(tx: TransactionEntity): Boolean {
        val resolvedName = budgetDao.findAlias(tx.normalizedName)?.canonicalName ?: tx.personName
        val normalized = resolvedName.trim().lowercase()
        val rowId = txDao.insertIgnore(
            tx.copy(personName = resolvedName, normalizedName = normalized)
        )
        return rowId != -1L // -1 means OnConflictStrategy.IGNORE skipped a duplicate hash
    }
    suspend fun renameAndAliasPerson(oldName: String, newName: String) {
        val cleanNew = newName.trim()
        if (cleanNew.isEmpty()) return
        val oldNorm = oldName.trim().lowercase()
        val newNorm = cleanNew.lowercase()
        budgetDao.upsertAlias(
            PersonAliasEntity(
                rawKey = oldNorm,
                canonicalName = cleanNew,
                updatedAtMillis = System.currentTimeMillis()
            )
        )
        txDao.renamePerson(oldNorm, cleanNew, newNorm)
    }
    suspend fun setBudgetCap(category: String, limitPaise: Long) {
        budgetDao.upsertCap(
            BudgetCapEntity(category, limitPaise.coerceAtLeast(BudgetCapEntity.MIN_LIMIT_PAISE))
        )
    }
    suspend fun updateCategory(id: Long, category: String) = txDao.updateCategory(id, category)
    suspend fun deleteTransaction(id: Long) = txDao.deleteById(id)
    suspend fun findMatchingPeople(query: String) = txDao.findMatchingPeople(query)
    suspend fun getAllNormalizedNames() = txDao.getAllNormalizedNames()
    suspend fun queryByPerson(norm: String, type: TransactionType?, since: Long?) =
        txDao.queryByPerson(norm, type, since)
    suspend fun getTopPeople(type: TransactionType, limit: Int = 5) =
        txDao.getTopPeople(type, limit)
    suspend fun saveChatMessage(msg: ChatMessageEntity) = budgetDao.insertChat(msg)
    suspend fun clearChat() = budgetDao.clearChat()


}

