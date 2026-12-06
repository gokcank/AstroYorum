package com.gokcank.astroyorum.receiver

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationReceiverTest {

    private lateinit var context: Context
    private lateinit var notificationManager: NotificationManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            InstrumentationRegistry.getInstrumentation().uiAutomation.grantRuntimePermission(
                context.packageName,
                Manifest.permission.POST_NOTIFICATIONS
            )
        }
        notificationManager.cancelAll()
    }

    @After
    fun tearDown() {
        notificationManager.cancel(1001)
    }

    @Test
    fun horoscopeNotificationReceiver_postsDailyNotificationAndChainsAlarm() {
        HoroscopeNotificationReceiver().onReceive(
            context,
            Intent(context, HoroscopeNotificationReceiver::class.java)
        )

        val posted = notificationManager.activeNotifications.firstOrNull { it.id == 1001 }
        assertNotNull("Expected notification id 1001 to be posted", posted)
        assertEquals("daily_horoscope_channel", posted!!.notification.channelId)
        assertEquals(
            "Günlük Burç Yorumun Hazır! ✨",
            posted.notification.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        )

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, HoroscopeNotificationReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        assertNotNull("Expected daily alarm PendingIntent to remain armed", pendingIntent)
    }

    @Test
    fun bootReceiver_rearmsNotificationAlarmOnBootCompleted() {
        BootReceiver().onReceive(context, Intent(Intent.ACTION_BOOT_COMPLETED))

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, HoroscopeNotificationReceiver::class.java),
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        assertTrue("Expected BootReceiver to keep daily alarm armed", pendingIntent != null)
    }
}
