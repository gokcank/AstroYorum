package com.gokcank.astroyorum.scheduler

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.gokcank.astroyorum.receiver.HoroscopeNotificationReceiver
import java.util.Calendar
import java.util.TimeZone

/**
 * Schedules the daily 09:00-09:30 local horoscope reminder without exact-alarm permissions.
 */
class NotificationScheduler {

    /**
     * Schedules the next daily notification window. If [forceNextDay] is true, always schedules
     * for tomorrow at 09:00 even if the clock is currently before 09:00.
     */
    fun scheduleDailyHoroscopeNotification(
        context: Context,
        forceNextDay: Boolean = false
    ) {
        if (!hasNotificationPermission(context)) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, HoroscopeNotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerAtMillis = computeNextTriggerMillis(
            nowMillis = System.currentTimeMillis(),
            forceNextDay = forceNextDay
        )

        // 30-minute window keeps notifications in the morning without requiring SCHEDULE_EXACT_ALARM.
        alarmManager.setWindow(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            WINDOW_LENGTH_MILLIS,
            pendingIntent
        )
    }

    companion object {
        private const val REQUEST_CODE = 0
        const val WINDOW_LENGTH_MILLIS = 30L * 60L * 1000L

        /** Returns true if the app holds runtime notification permission (always true below API 33). */
        fun hasNotificationPermission(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        }

        /**
         * Computes the next 09:00:00.000 trigger timestamp in [timeZone].
         * Advances to tomorrow when [nowMillis] is already at or past 09:00, or when [forceNextDay] is true.
         */
        fun computeNextTriggerMillis(
            nowMillis: Long,
            timeZone: TimeZone = TimeZone.getDefault(),
            forceNextDay: Boolean = false
        ): Long {
            val calendar = Calendar.getInstance(timeZone).apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            if (forceNextDay || calendar.timeInMillis <= nowMillis) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }

            return calendar.timeInMillis
        }
    }
}
