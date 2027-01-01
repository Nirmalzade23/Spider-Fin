package com.example.spider_fin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.spider_fin.data.local.BudgetCapEntity
import com.example.spider_fin.data.local.CategoryTotalRow
import com.example.spider_fin.data.local.SpiderPrefs
import com.example.spider_fin.data.local.TransactionEntity
import com.example.spider_fin.data.local.TransactionType
import com.example.spider_fin.data.repository.LocalLedgerRepository
import com.example.spider_fin.listner.NameFirstMessageParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class Timeframe(val label: String, val days: Int) {
    W1("1W", 7), M1("1M", 30), M3("3M", 90), Y1("1Y", 365)
}

data class DashboardUiState(
    val transactions: List<TransactionEntity> = emptyList(),
    val budgetCaps: List<BudgetCapEntity> = emptyList(),
    val categoryTotals: List<CategoryTotalRow> = emptyList(),
    val monthlyInflowPaise: Long = 0L,
    val monthlyOutflowPaise: Long = 0L,
    val todaySpentPaise: Long = 0L,
    val dailyLimitPaise: Long = 2_000_00L,
    val selectedTimeframe: Timeframe = Timeframe.M1,
    val amoledStealth: Boolean = false
) {
    val netFlowPaise: Long get() = monthlyInflowPaise - monthlyOutflowPaise
    val dailyBudgetRatio: Float
        get() = if (dailyLimitPaise <= 0L) 0f
        else (todaySpentPaise.toFloat() / dailyLimitPaise).coerceIn(0f, 1.5f)
}

class DashboardViewModel(
    private val repo: LocalLedgerRepository,
    private val prefs: SpiderPrefs
) : ViewModel() {

    private val timeframe = MutableStateFlow(Timeframe.M1)

    private val monthStartMillis: Long
        get() = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    private val todayStartMillis: Long
        get() = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    val uiState: StateFlow<DashboardUiState> = combine(
        repo.allTransactions,
        repo.budgetCaps,
        repo.observeCategoryTotals(monthStartMillis),
        prefs.dailyLimitPaise,
        prefs.amoledStealth,
        timeframe
    ) { array ->
        @Suppress("UNCHECKED_CAST")
        val txs = array[0] as List<TransactionEntity>
        @Suppress("UNCHECKED_CAST")
        val caps = array[1] as List<BudgetCapEntity>
        @Suppress("UNCHECKED_CAST")
        val catTotals = array[2] as List<CategoryTotalRow>
        val dailyLimit = array[3] as Long
        val amoled = array[4] as Boolean
        val tf = array[5] as Timeframe

        val mStart = monthStartMillis
        val tStart = todayStartMillis
        val monthly = txs.filter { it.createdAtMillis >= mStart }
        val inflow = monthly.filter { it.type == TransactionType.CREDIT }.sumOf { it.amountPaise }
        val outflow = monthly.filter { it.type == TransactionType.DEBIT }.sumOf { it.amountPaise }
        val today = txs.filter { it.type == TransactionType.DEBIT && it.createdAtMillis >= tStart }
            .sumOf { it.amountPaise }

        DashboardUiState(
            transactions = txs,
            budgetCaps = caps,
            categoryTotals = catTotals,
            monthlyInflowPaise = inflow,
            monthlyOutflowPaise = outflow,
            todaySpentPaise = today,
            dailyLimitPaise = dailyLimit,
            selectedTimeframe = tf,
            amoledStealth = amoled
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun selectTimeframe(tf: Timeframe) {
        timeframe.value = tf
    }

    fun setBudgetLimit(category: String, limitPaise: Long) {
        viewModelScope.launch { repo.setBudgetCap(category, limitPaise) }
    }

    fun renamePerson(oldName: String, newName: String) {
        viewModelScope.launch { repo.renameAndAliasPerson(oldName, newName) }
    }

    fun updateCategory(txId: Long, category: String) {
        viewModelScope.launch { repo.updateCategory(txId, category) }
    }

    fun deleteTransaction(txId: Long) {
        viewModelScope.launch { repo.deleteTransaction(txId) }
    }

    fun simulateIncomingMessage(title: String, body: String, onInserted: () -> Unit) {
        val parsed = NameFirstMessageParser.parse(
            title = title,
            body = body,
            sourcePackage = "com.google.android.apps.nbu.paisa.user"
        ) ?: return
        viewModelScope.launch {
            if (repo.insertParsedTransaction(parsed)) onInserted()
        }
    }

    class Factory(
        private val repo: LocalLedgerRepository,
        private val prefs: SpiderPrefs
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DashboardViewModel(repo, prefs) as T
    }
}
