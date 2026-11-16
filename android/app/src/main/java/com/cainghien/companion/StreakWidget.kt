package com.cainghien.companion

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.widget.RemoteViews

/**
 * Widget màn hình chính: chuỗi ngày, ngày cứu, phút mạng xã hội còn lại và điểm học.
 * Không cần quyền nào; chạm vào là mở app. Kéo ngang nhỏ hơn 200dp thì đổi sang bản 2×1.
 */
class StreakWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { render(context, manager, it) }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        manager: AppWidgetManager,
        id: Int,
        newOptions: Bundle?,
    ) {
        render(context, manager, id)
    }

    private fun render(context: Context, manager: AppWidgetManager, id: Int) {
        try {
            val prefs = Prefs(context)
            val quota = QuotaManager(prefs)
            val now = System.currentTimeMillis()
            val points = quota.pointsToday()
            val view = Streak.view(prefs, points, now, quota.secondsUntilReset(now))
            val remaining = (quota.remainingSeconds(now) + 59) / 60
            val wide = isWide(manager, id)
            val views = RemoteViews(
                context.packageName,
                if (wide) R.layout.widget_streak else R.layout.widget_streak_small,
            )
            views.setImageViewResource(
                R.id.widget_flame,
                when {
                    view.off -> R.drawable.widget_flame_danger
                    view.count > 0 && !view.achieved -> R.drawable.widget_flame_warn
                    else -> R.drawable.widget_flame_accent
                },
            )
            views.setTextViewText(R.id.widget_streak_value, "${view.count} ngày")
            views.setTextColor(
                R.id.widget_streak_value,
                when {
                    view.off -> Ui.DANGER
                    view.count == 0 -> Ui.TEXT_2
                    view.achieved -> Ui.TEXT
                    else -> Ui.WARN
                },
            )
            if (wide) {
                views.setTextViewText(R.id.widget_streak_sub, streakSub(view))
                views.setTextViewText(R.id.widget_quota_value, "$remaining phút")
                views.setTextViewText(R.id.widget_quota_sub, "$points điểm học")
            } else {
                views.setTextViewText(R.id.widget_streak_sub, "$remaining phút · $points điểm")
            }
            views.setOnClickPendingIntent(R.id.widget_root, openApp(context))
            manager.updateAppWidget(id, views)
        } catch (error: Exception) {
            // Widget không bao giờ được làm chết tiến trình đang chạy bảo vệ.
        }
    }

    private fun streakSub(view: StreakView): String = when {
        view.off -> "đã tắt bảo vệ"
        view.achieved -> if (view.rescues > 0) "${view.rescues} ngày cứu" else "hết ngày cứu"
        view.count == 0 -> "bắt đầu lại"
        else -> "chưa đạt hôm nay"
    }

    @Suppress("DEPRECATION")
    private fun isWide(manager: AppWidgetManager, id: Int): Boolean {
        val options = manager.getAppWidgetOptions(id)
        if (Build.VERSION.SDK_INT >= 31) {
            val sizes = options.getParcelableArrayList<Bundle>(AppWidgetManager.OPTION_APPWIDGET_SIZES)
            if (!sizes.isNullOrEmpty()) {
                return sizes.any { it.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0) >= WIDE_DP }
            }
        }
        val max = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0)
        val min = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0)
        // Launcher chưa báo kích thước thì dùng bản đầy đủ, đúng như initialLayout.
        if (max <= 0 && min <= 0) return true
        return max >= WIDE_DP || min >= WIDE_DP
    }

    private fun openApp(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    companion object {
        private const val WIDE_DP = 200
        private const val THROTTLE_MS = 60_000L

        @Volatile
        private var lastElapsed = 0L

        /** Gọi khi số liệu đổi; tự chặn còn tối đa mỗi phút một lần, trừ khi [force]. */
        fun refresh(context: Context, force: Boolean = false) {
            try {
                val now = SystemClock.elapsedRealtime()
                if (!force && lastElapsed > 0L && now - lastElapsed < THROTTLE_MS) return
                lastElapsed = now
                val manager = AppWidgetManager.getInstance(context) ?: return
                val ids = manager.getAppWidgetIds(ComponentName(context, StreakWidget::class.java))
                if (ids.isEmpty()) return
                StreakWidget().onUpdate(context, manager, ids)
            } catch (error: Exception) {
            }
        }
    }
}