package com.example.spider_fin.data.repository

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.example.spider_fin.data.local.SpiderPrefs
import com.example.spider_fin.data.local.SpiderFinDatabase

class SpiderFinApp: Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val database by lazy { SpiderFinDatabase.getInstance(this) }
    val prefs by lazy { SpiderPrefs(this) }
    val repository by lazy { LocalLedgerRepository(database.transactionDao(), database.budgetDao()) }
    override fun onCreate() {
        super.onCreate()
        appScope.launch { repository.ensureDefaultBudgets() }
    }
}