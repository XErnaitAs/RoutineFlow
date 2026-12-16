package com.routineflow.app

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import java.time.LocalDateTime
import java.time.ZoneId

object Reminders {
    const val CH = "routineflow_reminders"

    /** (Re)programme les rappels de toutes les routines. */
    fun scheduleAll(ctx: Context) {
        Store.init(ctx)
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (code in 0 until 50) am.cancel(pi(ctx, code, "", ""))
        Store.routines.forEachIndexed { i, r ->
            if (i < 50 && r.hour >= 0 && r.days.isNotEmpty()) {
                try { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextTrigger(r), pi(ctx, i, r.name, r.icon)) } catch (e: Exception) { }
            }
        }
    }

    private fun nextTrigger(r: Routine): Long {
        val now = LocalDateTime.now()
        for (add in 0..7) {
            val d = now.toLocalDate().plusDays(add.toLong())
            val t = d.atTime(r.hour, r.minute)
            if (r.days.contains(d.dayOfWeek.value) && t.isAfter(now)) return t.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
        return System.currentTimeMillis() + 86_400_000L
    }

    private fun pi(ctx: Context, code: Int, name: String, icon: String): PendingIntent {
        val i = Intent(ctx, ReminderReceiver::class.java).putExtra("name", name).putExtra("icon", icon)
        return PendingIntent.getBroadcast(ctx, code, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val name = intent.getStringExtra("name") ?: return
        val icon = intent.getStringExtra("icon") ?: ""
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel(Reminders.CH, "Rappels de routines", NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(ctx, Reminders.CH)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("$icon $name")
            .setContentText("C'est l'heure de ta routine !")
            .setContentIntent(open).setAutoCancel(true).build()
        nm.notify(name.hashCode(), n)
        Reminders.scheduleAll(ctx)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) { Reminders.scheduleAll(ctx) }
}
