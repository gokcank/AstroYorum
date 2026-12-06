package com.gokcank.astroyorum.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.gokcank.astroyorum.MainActivity
import com.gokcank.astroyorum.R
import com.gokcank.astroyorum.scheduler.NotificationScheduler

class HoroscopeNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val scheduler = NotificationScheduler()
        // Always chain tomorrow's 09:00-09:30 window since setWindow is one-shot.
        scheduler.scheduleDailyHoroscopeNotification(context, forceNextDay = true)

        if (!NotificationScheduler.hasNotificationPermission(context)) return

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "daily_horoscope_channel"

        val name = "Günlük Burç Yorumları"
        val descriptionText = "Her sabah günlük burç yorumunuzu hatırlatır"
        val importance = NotificationManager.IMPORTANCE_DEFAULT
        val channel = NotificationChannel(channelId, name, importance).apply {
            description = descriptionText
        }
        notificationManager.createNotificationChannel(channel)

        // Create an explicit intent for an Activity in your app
        val resultIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            resultIntent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher) 
            .setContentTitle("Günlük Burç Yorumun Hazır! ✨")
            .setContentText("Bugün yıldızlar senin için ne diyor? Hemen öğrenmek için dokun.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        // Show the notification
        notificationManager.notify(1001, builder.build())
    }
}
