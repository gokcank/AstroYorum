package com.gokcank.astroyorum.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.gokcank.astroyorum.scheduler.NotificationScheduler

/**
 * Re-arms the daily 09:00-09:30 horoscope alarm after device reboot or app update.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED || action == Intent.ACTION_MY_PACKAGE_REPLACED) {
            NotificationScheduler().scheduleDailyHoroscopeNotification(context)
        }
    }
}
