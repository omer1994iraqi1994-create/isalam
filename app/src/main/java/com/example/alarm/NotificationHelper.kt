package com.example.alarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.ui.wakeup.WakeUpActivity

object NotificationHelper {

    const val CHANNEL_ALARM = "fajr_alarm_channel"
    const val CHANNEL_PRE_ALARM = "fajr_pre_alarm_channel"
    const val ALARM_NOTIFICATION_ID = 1001
    const val PRE_ALARM_NOTIFICATION_ID = 1002

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val alarmChannel = NotificationChannel(
            CHANNEL_ALARM,
            context.getString(R.string.notif_channel_alarm_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notif_channel_alarm_desc)
            setBypassDnd(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(null, null) // Sound played via MediaPlayer with USAGE_ALARM
            enableVibration(false)
        }

        val chimeUri = Uri.parse("android.resource://${context.packageName}/${R.raw.pre_alarm_chime}")
        val preAlarmChannel = NotificationChannel(
            CHANNEL_PRE_ALARM,
            context.getString(R.string.notif_channel_pre_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notif_channel_pre_desc)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            setSound(
                chimeUri,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            enableVibration(true)
        }

        manager.createNotificationChannel(alarmChannel)
        manager.createNotificationChannel(preAlarmChannel)
    }

    fun buildAlarmNotification(
        context: Context,
        cityName: String,
        fajrTimeText: String,
        isTest: Boolean,
        isSnooze: Boolean
    ): Notification {
        ensureChannels(context)

        val wakeIntent = Intent(context, WakeUpActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(FajrAlarmService.EXTRA_CITY_NAME, cityName)
            putExtra(FajrAlarmService.EXTRA_FAJR_TIME_TEXT, fajrTimeText)
            putExtra(FajrAlarmService.EXTRA_IS_TEST, isTest)
            putExtra(FajrAlarmService.EXTRA_IS_SNOOZE, isSnooze)
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context,
            2001,
            wakeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(context, FajrAlarmService::class.java).apply {
            action = FajrAlarmService.ACTION_STOP_ALARM
            putExtra(FajrAlarmService.EXTRA_IS_TEST, isTest)
            putExtra(FajrAlarmService.EXTRA_IS_SNOOZE, isSnooze)
        }
        val stopPendingIntent = PendingIntent.getService(
            context,
            2002,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, FajrAlarmService::class.java).apply {
            action = FajrAlarmService.ACTION_SNOOZE_ALARM
        }
        val snoozePendingIntent = PendingIntent.getService(
            context,
            2003,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val subtitle = if (cityName.isNotBlank()) {
            "أذان الفجر — $cityName ($fajrTimeText)"
        } else {
            context.getString(R.string.wake_up_subtitle)
        }

        return NotificationCompat.Builder(context, CHANNEL_ALARM)
            .setSmallIcon(R.drawable.ic_fajr_notif)
            .setContentTitle(context.getString(R.string.wake_up_title))
            .setContentText(subtitle)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .addAction(0, context.getString(R.string.stop_adhan), stopPendingIntent)
            .addAction(0, context.getString(R.string.snooze_5_min), snoozePendingIntent)
            .build()
    }

    fun showPreAlarmNotification(context: Context, minutesBefore: Int, cityName: String, fajrTimeText: String) {
        ensureChannels(context)
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            2010,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_PRE_ALARM)
            .setSmallIcon(R.drawable.ic_fajr_notif)
            .setContentTitle("اقترب موعد صلاة الفجر")
            .setContentText("متبقي $minutesBefore دقائق على أذان الفجر في $cityName ($fajrTimeText)")
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(PRE_ALARM_NOTIFICATION_ID, notification)
    }
}
