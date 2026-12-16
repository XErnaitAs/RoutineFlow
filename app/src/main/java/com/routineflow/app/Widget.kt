package com.routineflow.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class RoutineWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) { Widget.refresh(context) }
}

object Widget {
    fun refresh(ctx: Context) {
        try {
            val m = AppWidgetManager.getInstance(ctx)
            val ids = m.getAppWidgetIds(ComponentName(ctx, RoutineWidget::class.java))
            if (ids.isEmpty()) return
            Store.init(ctx)
            val goal = ctx.getSharedPreferences("routineflow", Context.MODE_PRIVATE).getInt("goal", 3)
            val rv = RemoteViews(ctx.packageName, R.layout.widget)
            rv.setTextViewText(R.id.w_title, "RoutineFlow")
            rv.setTextViewText(R.id.w_count, "${Store.history[Store.today()] ?: 0} / $goal tâches")
            rv.setTextViewText(R.id.w_streak, "🔥 ${Store.streak()} jours")
            val open = PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
            rv.setOnClickPendingIntent(R.id.w_root, open)
            m.updateAppWidget(ids, rv)
        } catch (e: Exception) { }
    }
}
