package com.example.spider_fin.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SpiderPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("spiderfin_prefs", Context.MODE_PRIVATE)
    private val _dailyLimitPaise = MutableStateFlow(
        prefs.getLong(KEY_DAILY_LIMIT, 2_000_00L) // Default ₹2,000/day
    )
    val dailyLimitPaise: StateFlow<Long> = _dailyLimitPaise.asStateFlow()
    private val _amoledStealth = MutableStateFlow(
        prefs.getBoolean(KEY_AMOLED, false)
    )
    val amoledStealth: StateFlow<Boolean> = _amoledStealth.asStateFlow()
    fun setDailyLimitPaise(paise: Long) {
        val clamped = paise.coerceAtLeast(100_00L)
        prefs.edit().putLong(KEY_DAILY_LIMIT, clamped).apply()
        _dailyLimitPaise.value = clamped
    }
    fun setAmoledStealth(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AMOLED, enabled).apply()
        _amoledStealth.value = enabled
    }
    companion object {
        private const val KEY_DAILY_LIMIT = "daily_limit_paise"
        private const val KEY_AMOLED = "amoled_stealth"
    }
}