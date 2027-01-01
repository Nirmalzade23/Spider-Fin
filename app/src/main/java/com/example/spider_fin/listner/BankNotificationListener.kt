package com.example.spider_fin.listner

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.provider.Settings
import com.example.spider_fin.data.repository.SpiderFinApp
import com.example.spider_fin.widget.SpiderFinWidgetUpdater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class BankNotificationListener : NotificationListenerService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val notification = sbn?.notification ?: return
        val pkg = sbn.packageName ?: return
        val extras = notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val body = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))?.toString().orEmpty()
        if (body.isBlank()) return
        val parsed = NameFirstMessageParser.parse(
            title = title,
            body = body,
            sourcePackage = pkg,
            timestampMillis = sbn.postTime
        ) ?: return
        val app = applicationContext as SpiderFinApp
        serviceScope.launch {
            val inserted = app.repository.insertParsedTransaction(parsed)
            if (inserted) {
                SpiderFinWidgetUpdater.requestUpdate(app)
            }
        }
    }
    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
    companion object {
        fun isEnabled(context: Context): Boolean {
            val flat = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ) ?: return false
            val target = ComponentName(context, BankNotificationListener::class.java).flattenToString()
            return flat.split(":").any { it.equals(target, ignoreCase = true) }
        }
    }
}