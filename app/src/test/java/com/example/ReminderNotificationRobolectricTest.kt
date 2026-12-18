package com.example

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ApplicationProvider
import com.example.core.data.DisplayLanguage
import com.example.core.data.DistrictRegistry
import com.example.core.reminder.ReminderKind
import com.example.core.reminder.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ReminderNotificationRobolectricTest {

    @Test
    fun `channels use high importance and public lockscreen visibility and remove legacy channels`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Seed legacy channels first
        ReminderKind.entries.forEach { kind ->
            manager.createNotificationChannel(
                android.app.NotificationChannel(
                    kind.legacyChannelId,
                    "Legacy",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }

        ReminderScheduler.ensureChannels(context)

        ReminderKind.entries.forEach { kind ->
            assertNull(
                "Legacy channel ${kind.legacyChannelId} should be cleaned up",
                manager.getNotificationChannel(kind.legacyChannelId)
            )
            val channel = manager.getNotificationChannel(kind.channelId)
            assertNotNull("Expected upgraded channel ${kind.channelId}", channel)
            assertEquals(NotificationManager.IMPORTANCE_HIGH, channel!!.importance)
            assertEquals(Notification.VISIBILITY_PUBLIC, channel.lockscreenVisibility)
            assertTrue(channel.canShowBadge())
            assertTrue(channel.shouldVibrate())
        }
    }

    @Test
    fun `built notification configures monochrome icon and public lockscreen visibility`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ReminderScheduler.ensureChannels(context)

        val notification = ReminderScheduler.buildReminderNotification(
            context = context,
            kind = ReminderKind.IFTAR,
            title = "Iftar in 10 min · ইফতার",
            body = "Noakhali (নোয়াখালী) · Iftar 5:50 PM BST",
            subText = "Ramadan 2027"
        )

        assertEquals(R.drawable.ic_notification_moon, notification.smallIcon.resId)
        assertEquals(Notification.VISIBILITY_PUBLIC, notification.visibility)
        assertEquals(NotificationCompat.CATEGORY_REMINDER, notification.category)
        assertEquals(NotificationCompat.PRIORITY_HIGH, notification.priority)
        assertEquals(
            "Iftar in 10 min · ইফতার",
            notification.extras.getCharSequence(Notification.EXTRA_TITLE)
        )
        assertEquals(
            "Noakhali (নোয়াখালী) · Iftar 5:50 PM BST",
            notification.extras.getCharSequence(Notification.EXTRA_TEXT)
        )
    }

    @Test
    fun `localized messages format properly for English Bengali and Bilingual`() {
        val noakhali = DistrictRegistry.defaultDistrict

        val bn = ReminderScheduler.formatReminderMessage(
            kind = ReminderKind.SEHRI,
            leadMin = 20,
            district = noakhali,
            eventTimeMinutes = 5 * 60 + 15,
            language = DisplayLanguage.BENGALI
        )
        assertTrue(bn.title.contains("২০"))
        assertTrue(bn.body.contains("নোয়াখালী"))
        assertTrue(bn.body.contains("৫:১৫"))

        val en = ReminderScheduler.formatReminderMessage(
            kind = ReminderKind.IFTAR,
            leadMin = 10,
            district = noakhali,
            eventTimeMinutes = 17 * 60 + 50,
            language = DisplayLanguage.ENGLISH,
            isTest = true
        )
        assertTrue(en.title.startsWith("Test Alert"))
        assertTrue(en.body.contains("Noakhali"))
        assertTrue(en.body.contains("5:50 PM"))

        val bi = ReminderScheduler.formatReminderMessage(
            kind = ReminderKind.IFTAR,
            leadMin = 10,
            district = noakhali,
            eventTimeMinutes = 17 * 60 + 50,
            language = DisplayLanguage.BILINGUAL
        )
        assertTrue(bi.title.contains("Iftar") && bi.title.contains("ইফতার"))
        assertTrue(bi.body.contains("Noakhali") && bi.body.contains("নোয়াখালী"))
    }

    @Test
    fun `reschedule receiver recognizes boot package replace and time changes`() {
        assertTrue(ReminderScheduler.isRescheduleAction(Intent.ACTION_BOOT_COMPLETED))
        assertTrue(ReminderScheduler.isRescheduleAction(Intent.ACTION_MY_PACKAGE_REPLACED))
        assertTrue(ReminderScheduler.isRescheduleAction(Intent.ACTION_TIME_CHANGED))
        assertTrue(ReminderScheduler.isRescheduleAction(Intent.ACTION_TIMEZONE_CHANGED))
        assertFalse(ReminderScheduler.isRescheduleAction(Intent.ACTION_AIRPLANE_MODE_CHANGED))
        assertFalse(ReminderScheduler.isRescheduleAction(null))
    }
}
