package com.example.notifications

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import com.example.MainActivity
import com.example.R
import com.example.data.WorldLanguagesCatalog
import com.example.ui.i18n.AppLanguagePrefs
import com.example.ui.i18n.AppUiLanguage
import com.example.ui.i18n.localizedName

sealed interface PracticeReminderDecision {
    data object Cancel : PracticeReminderDecision
    data object SkipAlreadyNotified : PracticeReminderDecision
    data class ScheduleAt(val triggerAtMs: Long) : PracticeReminderDecision
    data object NotifyNow : PracticeReminderDecision
}

fun evaluateReminderAction(
    enabled: Boolean,
    lastOpenTimestampMs: Long,
    nowMs: Long,
    alreadySentForLastOpen: Boolean,
    inactivityThresholdMs: Long = PracticeReminderScheduler.INACTIVITY_THRESHOLD_MS
): PracticeReminderDecision {
    if (!enabled) return PracticeReminderDecision.Cancel
    if (lastOpenTimestampMs <= 0L) {
        return PracticeReminderDecision.ScheduleAt(nowMs + inactivityThresholdMs)
    }
    val elapsedMs = (nowMs - lastOpenTimestampMs).coerceAtLeast(0L)
    if (elapsedMs >= inactivityThresholdMs) {
        return if (alreadySentForLastOpen) {
            PracticeReminderDecision.SkipAlreadyNotified
        } else {
            PracticeReminderDecision.NotifyNow
        }
    }
    return PracticeReminderDecision.ScheduleAt(lastOpenTimestampMs + inactivityThresholdMs)
}

object PracticeReminderScheduler {
    private const val TAG = "PracticeReminder"
    private const val PREFS_NAME = "nomadiclingo_practice_reminders"
    private const val KEY_ENABLED = "reminders_enabled"
    private const val KEY_LAST_OPEN_MS = "last_open_ms"
    private const val KEY_SENT_FOR_WINDOW = "sent_for_window"
    private const val KEY_NEXT_SCHEDULED_MS = "next_scheduled_ms"
    private const val KEY_ACTIVE_LANG_CODE = "active_lang_code"
    private const val KEY_STREAK_DAYS = "streak_days"

    const val INACTIVITY_THRESHOLD_MS: Long = 24L * 60L * 60L * 1000L
    const val CHANNEL_ID: String = "practice_reminders"
    const val NOTIFICATION_ID: Int = 2026
    private const val ALARM_REQUEST_CODE: Int = 4041

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isPermissionGranted(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context.applicationContext,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun isRemindersEnabled(context: Context): Boolean {
        val p = prefs(context)
        return p.getBoolean(KEY_ENABLED, true)
    }

    fun getNextScheduledAtMs(context: Context): Long =
        prefs(context).getLong(KEY_NEXT_SCHEDULED_MS, 0L)

    fun setRemindersEnabled(
        context: Context,
        enabled: Boolean,
        nowMs: Long = System.currentTimeMillis()
    ) {
        val appContext = context.applicationContext
        prefs(appContext).edit {
            putBoolean(KEY_ENABLED, enabled)
            if (enabled && prefs(appContext).getLong(KEY_LAST_OPEN_MS, 0L) <= 0L) {
                putLong(KEY_LAST_OPEN_MS, nowMs)
                putBoolean(KEY_SENT_FOR_WINDOW, false)
            }
        }
        if (enabled) {
            ensureChannel(appContext)
            val triggerAt = nowMs + INACTIVITY_THRESHOLD_MS
            prefs(appContext).edit {
                putLong(KEY_LAST_OPEN_MS, nowMs)
                putBoolean(KEY_SENT_FOR_WINDOW, false)
                putLong(KEY_NEXT_SCHEDULED_MS, triggerAt)
            }
            scheduleAlarmAt(appContext, triggerAt)
        } else {
            cancelScheduledReminder(appContext)
        }
    }

    fun recordAppOpened(
        context: Context,
        nowMs: Long = System.currentTimeMillis(),
        languageCode: String? = null,
        streakDays: Long? = null
    ) {
        val appContext = context.applicationContext
        ensureChannel(appContext)
        dismissNotification(appContext)

        val enabled = isRemindersEnabled(appContext)
        val triggerAt = if (enabled) nowMs + INACTIVITY_THRESHOLD_MS else 0L
        prefs(appContext).edit {
            putLong(KEY_LAST_OPEN_MS, nowMs)
            putBoolean(KEY_SENT_FOR_WINDOW, false)
            putLong(KEY_NEXT_SCHEDULED_MS, triggerAt)
            if (!languageCode.isNullOrBlank()) {
                putString(KEY_ACTIVE_LANG_CODE, languageCode)
            }
            if (streakDays != null) {
                putLong(KEY_STREAK_DAYS, streakDays.coerceAtLeast(0L))
            }
        }

        if (enabled) {
            scheduleAlarmAt(appContext, triggerAt)
        } else {
            cancelScheduledReminder(appContext)
        }
    }

    fun updateContextMetadata(
        context: Context,
        languageCode: String? = null,
        streakDays: Long? = null
    ) {
        val appContext = context.applicationContext
        prefs(appContext).edit {
            if (!languageCode.isNullOrBlank()) {
                putString(KEY_ACTIVE_LANG_CODE, languageCode)
            }
            if (streakDays != null) {
                putLong(KEY_STREAK_DAYS, streakDays.coerceAtLeast(0L))
            }
        }
    }

    fun handleAlarmOrBoot(context: Context, nowMs: Long = System.currentTimeMillis()) {
        val appContext = context.applicationContext
        val p = prefs(appContext)
        val decision = evaluateReminderAction(
            enabled = p.getBoolean(KEY_ENABLED, true),
            lastOpenTimestampMs = p.getLong(KEY_LAST_OPEN_MS, 0L),
            nowMs = nowMs,
            alreadySentForLastOpen = p.getBoolean(KEY_SENT_FOR_WINDOW, false)
        )
        when (decision) {
            PracticeReminderDecision.Cancel -> cancelScheduledReminder(appContext)
            PracticeReminderDecision.SkipAlreadyNotified -> Unit
            is PracticeReminderDecision.ScheduleAt -> {
                p.edit { putLong(KEY_NEXT_SCHEDULED_MS, decision.triggerAtMs) }
                scheduleAlarmAt(appContext, decision.triggerAtMs)
            }
            PracticeReminderDecision.NotifyNow -> {
                p.edit {
                    putBoolean(KEY_SENT_FOR_WINDOW, true)
                    putLong(KEY_NEXT_SCHEDULED_MS, 0L)
                }
                showReminderNotification(appContext)
            }
        }
    }

    fun ensureChannel(context: Context) {
        val appContext = context.applicationContext
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val uiLang = AppLanguagePrefs.current.value
        val name = if (uiLang == AppUiLanguage.EN) {
            "Daily Practice Reminders"
        } else {
            "Давтлагын сануулга"
        }
        val desc = if (uiLang == AppUiLanguage.EN) {
            "Reminds you to practice when you have not opened the app for over 24 hours."
        } else {
            "Аппыг 24 цагаас дээш хугацаанд нээгээгүй үед давтлага сануулна."
        }
        runCatching {
            val channel = NotificationChannel(
                CHANNEL_ID,
                name,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = desc
            }
            manager.createNotificationChannel(channel)
        }.onFailure { err ->
            Log.w(TAG, "Failed to create notification channel", err)
        }
    }

    @SuppressLint("MissingPermission")
    fun showReminderNotification(context: Context) {
        val appContext = context.applicationContext
        if (!isPermissionGranted(appContext)) return
        ensureChannel(appContext)
        AppLanguagePrefs.init(appContext)

        val p = prefs(appContext)
        val uiLang = AppLanguagePrefs.current.value
        val langCode = p.getString(KEY_ACTIVE_LANG_CODE, "en").orEmpty().ifBlank { "en" }
        val streak = p.getLong(KEY_STREAK_DAYS, 0L)
        val targetLang = WorldLanguagesCatalog.findByCode(langCode)
        val langName = targetLang.localizedName(uiLang)

        val title = if (uiLang == AppUiLanguage.EN) {
            "Time for ${targetLang.flagEmoji} $langName practice!"
        } else {
            "${targetLang.flagEmoji} $langName хэлээ давтах цаг боллоо!"
        }
        val body = if (uiLang == AppUiLanguage.EN) {
            if (streak > 0L) {
                "You haven't opened NomadicLingo in 24+ hours. Complete a quick 2-minute lesson to protect your $streak-day streak!"
            } else {
                "You haven't opened NomadicLingo in over 24 hours. Jump back in for a quick lesson or flashcard session."
            }
        } else {
            if (streak > 0L) {
                "Та 24 цагаас дээш хугацаанд хичээллээгүй байна. $streak өдрийн цуваагаа хадгалахын тулд 2 минутын хичээл хийгээрэй!"
            } else {
                "Та аппыг 24 цагаас дээш хугацаанд нээгээгүй байна. Богино хичээл эсвэл флаш картаар мэдлэгээ сэргээгээрэй!"
            }
        }

        val launchIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            appContext,
            ALARM_REQUEST_CODE + 1,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
        }.onFailure { err ->
            Log.w(TAG, "Unable to show reminder notification", err)
        }
    }

    fun dismissNotification(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context.applicationContext).cancel(NOTIFICATION_ID)
        }
    }

    private fun scheduleAlarmAt(context: Context, triggerAtMs: Long) {
        runCatching {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val pendingIntent = reminderPendingIntent(context)
            alarmManager.cancel(pendingIntent)
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMs,
                pendingIntent
            )
        }.onFailure { err ->
            Log.w(TAG, "Unable to schedule inactivity reminder alarm", err)
        }
    }

    fun cancelScheduledReminder(context: Context) {
        val appContext = context.applicationContext
        runCatching {
            val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            alarmManager?.cancel(reminderPendingIntent(appContext))
        }.onFailure { err ->
            Log.w(TAG, "Unable to cancel scheduled reminder", err)
        }
        prefs(appContext).edit { putLong(KEY_NEXT_SCHEDULED_MS, 0L) }
    }

    private fun reminderPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, PracticeReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class PracticeReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        PracticeReminderScheduler.handleAlarmOrBoot(context)
    }
}

class PracticeBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            PracticeReminderScheduler.handleAlarmOrBoot(context)
        }
    }
}
