package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.PrayerTimesDay
import java.util.Calendar

object NotificationHelper {
    const val CHANNEL_PRAYER = "jamia_prayer_channel"
    const val CHANNEL_UPDATES = "jamia_updates_channel"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val prayerChannel = NotificationChannel(
                CHANNEL_PRAYER,
                "اوقاتِ نماز اور اذان",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "پانچ وقت کی نمازوں اور اذان کی یاد دہانی"
                enableVibration(true)
            }
            val updatesChannel = NotificationChannel(
                CHANNEL_UPDATES,
                "کتب خانہ اور اعلانات",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "نئی کتب، دعاؤں، اسلامی مضامین اور ایڈمن کے پیغامات"
            }
            manager.createNotificationChannel(prayerChannel)
            manager.createNotificationChannel(updatesChannel)
        }
    }

    fun showNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String
    ) {
        ensureChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setSound(soundUri)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (se: SecurityException) {
            Log.w("NotifHelper", "Notification permission missing: ${se.message}")
        }
    }

    fun scheduleDailyPrayers(context: Context, day: PrayerTimesDay, enabled: Boolean) {
        ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prayers = listOf(
            101 to ("فجر" to day.fajr),
            102 to ("ظہر" to day.dhuhr),
            103 to ("عصر" to day.asr),
            104 to ("مغرب" to day.maghribIftar),
            105 to ("عشاء" to day.isha)
        )

        prayers.forEach { (reqCode, pair) ->
            val (name, hhmm) = pair
            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra("prayer_name", name)
                putExtra("prayer_time", hhmm)
                putExtra("city_name", day.city.urduName)
            }
            val pending = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pending)
            if (enabled) {
                val parts = hhmm.split(":")
                if (parts.size == 2) {
                    val h = parts[0].toIntOrNull() ?: return@forEach
                    val m = parts[1].toIntOrNull() ?: return@forEach
                    val cal = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, h)
                        set(Calendar.MINUTE, m)
                        set(Calendar.SECOND, 0)
                        if (timeInMillis <= System.currentTimeMillis()) {
                            add(Calendar.DAY_OF_YEAR, 1)
                        }
                    }
                    alarmManager.set(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pending)
                }
            }
        }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra("prayer_name") ?: "نماز"
        val time = intent.getStringExtra("prayer_time") ?: ""
        val city = intent.getStringExtra("city_name") ?: ""
        NotificationHelper.showNotification(
            context = context,
            channelId = NotificationHelper.CHANNEL_PRAYER,
            notificationId = name.hashCode(),
            title = "حیّ علی الصلاۃ — وقتِ نمازِ $name",
            body = "$city میں نمازِ $name کا وقت ($time) شروع ہو گیا ہے۔"
        )
    }
}
