package com.example.core.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.core.config.AppVersionRegistry
import com.example.core.data.BdDistrict
import com.example.core.data.DisplayLanguage
import com.example.core.data.DistrictRegistry
import com.example.core.data.RamadanCalendarRegistry
import com.example.core.data.RamadanTimeFormatter
import com.example.core.preferences.UserPreferences
import com.example.core.preferences.UserPreferencesStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.util.Calendar

enum class ReminderKind(
    val requestCode: Int,
    val testNotificationId: Int,
    val channelId: String,
    val legacyChannelId: String
) {
    SEHRI(1001, 2001, "ramadan_sehri_alerts_v2", "ramadan_sehri_reminders"),
    IFTAR(1002, 2002, "ramadan_iftar_alerts_v2", "ramadan_iftar_reminders")
}

data class ReminderMessage(
    val title: String,
    val body: String,
    val subText: String
)

object ReminderScheduler {

    const val EXTRA_KIND = "extra_reminder_kind"
    const val EXTRA_TITLE = "extra_reminder_title"
    const val EXTRA_BODY = "extra_reminder_body"
    const val EXTRA_SUBTEXT = "extra_reminder_subtext"

    private const val ACCENT_COLOR_EMERALD = 0xFF0F5143.toInt()
    private val VIBRATION_PATTERN = longArrayOf(0L, 250L, 180L, 250L)

    private val RESCHEDULE_ACTIONS = setOf(
        Intent.ACTION_BOOT_COMPLETED,
        Intent.ACTION_MY_PACKAGE_REPLACED,
        Intent.ACTION_TIME_CHANGED,
        Intent.ACTION_TIMEZONE_CHANGED
    )

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Remove older channels so Android Settings shows a clean, upgraded list
        ReminderKind.entries.forEach { kind ->
            if (manager.getNotificationChannel(kind.legacyChannelId) != null) {
                manager.deleteNotificationChannel(kind.legacyChannelId)
            }
        }

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val sehriChannel = NotificationChannel(
            ReminderKind.SEHRI.channelId,
            context.getString(R.string.notification_channel_sehri),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_sehri_desc)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            enableVibration(true)
            vibrationPattern = VIBRATION_PATTERN
            enableLights(true)
            lightColor = ACCENT_COLOR_EMERALD
            setShowBadge(true)
            setSound(soundUri, audioAttributes)
        }

        val iftarChannel = NotificationChannel(
            ReminderKind.IFTAR.channelId,
            context.getString(R.string.notification_channel_iftar),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_iftar_desc)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            enableVibration(true)
            vibrationPattern = VIBRATION_PATTERN
            enableLights(true)
            lightColor = ACCENT_COLOR_EMERALD
            setShowBadge(true)
            setSound(soundUri, audioAttributes)
        }

        manager.createNotificationChannel(sehriChannel)
        manager.createNotificationChannel(iftarChannel)
    }

    fun formatReminderMessage(
        kind: ReminderKind,
        leadMin: Int,
        district: BdDistrict,
        eventTimeMinutes: Int,
        language: DisplayLanguage,
        isTest: Boolean = false
    ): ReminderMessage {
        val timeEn = RamadanTimeFormatter.formatMinutes12h(eventTimeMinutes, bengaliDigits = false)
        val timeBn = RamadanTimeFormatter.formatMinutes12h(eventTimeMinutes, bengaliDigits = true)
        val leadBn = RamadanTimeFormatter.toBengaliDigits(leadMin.toString())
        val testPrefixEn = if (isTest) "Test Alert · " else ""
        val testPrefixBn = if (isTest) "টেস্ট · " else ""

        return when (language) {
            DisplayLanguage.BENGALI -> ReminderMessage(
                title = if (kind == ReminderKind.SEHRI) {
                    "${testPrefixBn}সেহরি শেষ হতে $leadBn মিনিট বাকি"
                } else {
                    "${testPrefixBn}ইফতারের $leadBn মিনিট বাকি"
                },
                body = if (kind == ReminderKind.SEHRI) {
                    "${district.nameBn} · সেহরির শেষ সময় $timeBn"
                } else {
                    "${district.nameBn} · ইফতারের সময় $timeBn"
                },
                subText = AppVersionRegistry.APP_NAME_BN
            )

            DisplayLanguage.ENGLISH -> ReminderMessage(
                title = if (kind == ReminderKind.SEHRI) {
                    "${testPrefixEn}Sehri ends in $leadMin min"
                } else {
                    "${testPrefixEn}Iftar in $leadMin min"
                },
                body = if (kind == ReminderKind.SEHRI) {
                    "${district.nameEn} · Sehri ends at $timeEn BST"
                } else {
                    "${district.nameEn} · Iftar time is $timeEn BST"
                },
                subText = AppVersionRegistry.APP_NAME
            )

            DisplayLanguage.BILINGUAL -> ReminderMessage(
                title = if (kind == ReminderKind.SEHRI) {
                    "${testPrefixEn}Sehri in $leadMin min · সেহরি"
                } else {
                    "${testPrefixEn}Iftar in $leadMin min · ইফতার"
                },
                body = if (kind == ReminderKind.SEHRI) {
                    "${district.nameEn} (${district.nameBn}) · Ends $timeEn BST"
                } else {
                    "${district.nameEn} (${district.nameBn}) · Iftar $timeEn BST"
                },
                subText = AppVersionRegistry.APP_NAME
            )
        }
    }

    fun buildReminderNotification(
        context: Context,
        kind: ReminderKind,
        title: String,
        body: String,
        subText: String = AppVersionRegistry.APP_NAME
    ): Notification {
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            kind.requestCode,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(context, kind.channelId)
            .setSmallIcon(R.drawable.ic_notification_moon)
            .setColor(ACCENT_COLOR_EMERALD)
            .setContentTitle(title)
            .setContentText(body)
            .setSubText(subText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVibrate(VIBRATION_PATTERN)
            .setWhen(System.currentTimeMillis())
            .setShowWhen(true)
            .setAutoCancel(true)
            .setOnlyAlertOnce(false)
            .setContentIntent(contentIntent)
            .build()
    }

    fun syncReminders(context: Context, prefs: UserPreferences) {
        ensureChannels(context)
        if (prefs.sehriReminderEnabled) {
            scheduleNext(context, ReminderKind.SEHRI, prefs)
        } else {
            cancel(context, ReminderKind.SEHRI)
        }

        if (prefs.iftarReminderEnabled) {
            scheduleNext(context, ReminderKind.IFTAR, prefs)
        } else {
            cancel(context, ReminderKind.IFTAR)
        }
    }

    fun scheduleNext(context: Context, kind: ReminderKind, prefs: UserPreferences) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val district = DistrictRegistry.findById(prefs.selectedDistrictId)
        val tz = AppVersionRegistry.bangladeshTimeZone
        val nowMs = System.currentTimeMillis()

        var triggerMs: Long? = null
        var eventTimeMin = 0
        for (dayOffset in 0..1) {
            val cal = Calendar.getInstance(tz).apply {
                timeInMillis = nowMs
                add(Calendar.DAY_OF_MONTH, dayOffset)
            }
            val times = RamadanCalendarRegistry.calculateDayTimes(
                year = cal.get(Calendar.YEAR),
                monthZeroBased = cal.get(Calendar.MONTH),
                dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
                district = district,
                asrMethod = prefs.asrMethod,
                standard = prefs.calculationStandard,
                manualOffsetMinutes = prefs.manualMinuteOffset
            )
            val baseMin = if (kind == ReminderKind.SEHRI) times.sehriEndMin else times.iftarMin
            val leadMin = if (kind == ReminderKind.SEHRI) prefs.sehriLeadMinutes else prefs.iftarLeadMinutes
            val alertMin = (baseMin - leadMin).coerceAtLeast(0)

            val candidate = Calendar.getInstance(tz).apply {
                timeInMillis = nowMs
                add(Calendar.DAY_OF_MONTH, dayOffset)
                set(Calendar.HOUR_OF_DAY, alertMin / 60)
                set(Calendar.MINUTE, alertMin % 60)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            if (candidate.timeInMillis > nowMs + 15_000L) {
                triggerMs = candidate.timeInMillis
                eventTimeMin = baseMin
                break
            }
        }

        val scheduledTime = triggerMs ?: return
        val leadMin = if (kind == ReminderKind.SEHRI) prefs.sehriLeadMinutes else prefs.iftarLeadMinutes
        val message = formatReminderMessage(
            kind = kind,
            leadMin = leadMin,
            district = district,
            eventTimeMinutes = eventTimeMin,
            language = prefs.language
        )

        val intent = Intent(context, RamadanReminderReceiver::class.java).apply {
            putExtra(EXTRA_KIND, kind.name)
            putExtra(EXTRA_TITLE, message.title)
            putExtra(EXTRA_BODY, message.body)
            putExtra(EXTRA_SUBTEXT, message.subText)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            kind.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, scheduledTime, pendingIntent)
        } catch (_: SecurityException) {
            alarmManager.set(AlarmManager.RTC_WAKEUP, scheduledTime, pendingIntent)
        }
    }

    /**
     * Posts an immediate sample alert so the user can preview status bar and lock screen delivery.
     */
    fun sendTestAlert(
        context: Context,
        kind: ReminderKind,
        prefs: UserPreferences
    ): Boolean {
        ensureChannels(context)
        if (!canPostNotifications(context)) return false

        val district = DistrictRegistry.findById(prefs.selectedDistrictId)
        val cal = Calendar.getInstance(AppVersionRegistry.bangladeshTimeZone)
        val times = RamadanCalendarRegistry.calculateDayTimes(
            year = cal.get(Calendar.YEAR),
            monthZeroBased = cal.get(Calendar.MONTH),
            dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
            district = district,
            asrMethod = prefs.asrMethod,
            standard = prefs.calculationStandard,
            manualOffsetMinutes = prefs.manualMinuteOffset
        )
        val eventMin = if (kind == ReminderKind.SEHRI) times.sehriEndMin else times.iftarMin
        val leadMin = if (kind == ReminderKind.SEHRI) prefs.sehriLeadMinutes else prefs.iftarLeadMinutes
        val message = formatReminderMessage(
            kind = kind,
            leadMin = leadMin,
            district = district,
            eventTimeMinutes = eventMin,
            language = prefs.language,
            isTest = true
        )

        val notification = buildReminderNotification(
            context = context,
            kind = kind,
            title = message.title,
            body = message.body,
            subText = message.subText
        )

        return try {
            NotificationManagerCompat.from(context).notify(kind.testNotificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun cancel(context: Context, kind: ReminderKind) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, RamadanReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            kind.requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun canPostNotifications(context: Context): Boolean {
        val hasRuntimePermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return hasRuntimePermission && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun openSystemNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    fun isRescheduleAction(action: String?): Boolean = action != null && action in RESCHEDULE_ACTIONS
}

class RamadanReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val kindName = intent.getStringExtra(ReminderScheduler.EXTRA_KIND) ?: return
        val kind = ReminderKind.entries.firstOrNull { it.name == kindName } ?: return
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: AppVersionRegistry.APP_NAME
        val body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY) ?: ""
        val subText = intent.getStringExtra(ReminderScheduler.EXTRA_SUBTEXT) ?: AppVersionRegistry.APP_NAME

        ReminderScheduler.ensureChannels(context)
        if (ReminderScheduler.canPostNotifications(context)) {
            val notification = ReminderScheduler.buildReminderNotification(
                context = context,
                kind = kind,
                title = title,
                body = body,
                subText = subText
            )

            try {
                NotificationManagerCompat.from(context).notify(kind.requestCode, notification)
            } catch (_: SecurityException) {
                // Permission revoked after scheduling
            }
        }

        // Automatically chain the next day's reminder
        val pendingResult = goAsync()
        Thread {
            try {
                val prefs = runBlocking { UserPreferencesStore(context).preferences.first() }
                val stillEnabled = if (kind == ReminderKind.SEHRI) {
                    prefs.sehriReminderEnabled
                } else {
                    prefs.iftarReminderEnabled
                }
                if (stillEnabled) {
                    ReminderScheduler.scheduleNext(context, kind, prefs)
                }
            } finally {
                pendingResult.finish()
            }
        }.start()
    }
}

class BootRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!ReminderScheduler.isRescheduleAction(intent.action)) return
        val pendingResult = goAsync()
        Thread {
            try {
                val prefs = runBlocking { UserPreferencesStore(context).preferences.first() }
                ReminderScheduler.syncReminders(context, prefs)
            } finally {
                pendingResult.finish()
            }
        }.start()
    }
}
