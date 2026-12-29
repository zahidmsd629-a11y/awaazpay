package com.awaazpay.soundbox.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.awaazpay.soundbox.MainActivity
import com.awaazpay.soundbox.R
import com.awaazpay.soundbox.data.AppDatabase
import com.awaazpay.soundbox.data.PaymentRepository
import com.awaazpay.soundbox.util.Formatters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TodaySummaryWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateAll(context, appWidgetManager, appWidgetIds)
    }

    companion object {
        fun requestRefresh(context: Context) {
            runCatching {
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(ComponentName(context, TodaySummaryWidget::class.java))
                if (ids.isNotEmpty()) {
                    updateAll(context, manager, ids)
                }
            }
        }

        private fun updateAll(
            context: Context,
            manager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            CoroutineScope(Dispatchers.IO).launch {
                val repo = PaymentRepository(AppDatabase.get(context).paymentDao())
                val today = repo.getSinceSync(PaymentRepository.startOfTodayMillis())
                val summary = PaymentRepository.summarize(today)
                val latest = today.firstOrNull()

                val lastLine = if (latest != null) {
                    val arrow = if (latest.isIncoming) "+" else "-"
                    val who = latest.partyName.ifBlank { latest.walletName }
                    "$arrow${Formatters.pkr(latest.amount)} • $who • ${Formatters.relativeTime(latest.timestamp)}"
                } else {
                    "No payments recorded yet today"
                }

                val openIntent = Intent(context, MainActivity::class.java)
                val pending = PendingIntent.getActivity(
                    context,
                    0,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                for (widgetId in appWidgetIds) {
                    val views = RemoteViews(context.packageName, R.layout.widget_today_summary)
                    views.setTextViewText(R.id.widget_total, Formatters.pkr(summary.receivedTotal))
                    views.setTextViewText(R.id.widget_count, "${summary.receivedCount} in")
                    views.setTextViewText(R.id.widget_last_tx, lastLine)
                    views.setOnClickPendingIntent(R.id.widget_root, pending)
                    manager.updateAppWidget(widgetId, views)
                }
            }
        }
    }
}
