package com.cainghien.companion

import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings

/**
 * Giữ cho app còn một tiến trình sống để nghe lúc mở khoá máy, rồi tự mở Kỷ luật
 * nếu Trợ năng đang tắt. Chỉ nhắc khi bảo vệ đang bật; tắt công tắc là service dừng
 * và thông báo biến mất. Không có receiver khởi động cùng máy.
 */
class NudgeService : Service() {
    private lateinit var prefs: Prefs
    private val handler = Handler(Looper.getMainLooper())
    private var lastOpenElapsed = 0L
    private var listening = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            try {
                when (intent?.action) {
                    Intent.ACTION_USER_PRESENT, Intent.ACTION_SCREEN_ON -> maybeOpen()
                }
            } catch (error: Exception) {
            }
        }
    }

    /** Lưới an toàn: lỡ người dùng đổi trạng thái ở nơi khác thì service vẫn tự dọn. */
    private val recheck = object : Runnable {
        override fun run() {
            try {
                if (!needed()) {
                    shut()
                    return
                }
            } catch (error: Exception) {
            }
            handler.postDelayed(this, NUDGE_RECHECK_MS)
        }
    }

    override fun onCreate() {
        super.onCreate()
        prefs = Prefs(this)
        running = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            // Đăng thông báo trước tiên: Android 14 buộc service nền làm việc này trong 5 giây,
            // kể cả khi lệnh vừa nhận là lệnh tắt.
            startForeground(ID, notification())
            if (intent?.action == ACTION_STOP) {
                prefs.unlockNudge = false
                shut()
                return START_NOT_STICKY
            }
            if (!needed()) {
                shut()
                return START_NOT_STICKY
            }
            if (!listening) {
                listening = true
                registerReceiver(receiver, IntentFilter().apply {
                    addAction(Intent.ACTION_USER_PRESENT)
                    addAction(Intent.ACTION_SCREEN_ON)
                })
                handler.postDelayed(recheck, NUDGE_RECHECK_MS)
            }
        } catch (error: Exception) {
            // Không dựng được thì thôi: app vẫn chạy bình thường, chỉ mất phần nhắc.
            shut()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    private fun needed(): Boolean = nudgeNeeded(
        prefs.unlockNudge,
        prefs.protectionEnabled,
        Apps.accessibilityEnabled(this),
        prefs.onboardingDone,
    )

    private fun maybeOpen() {
        val now = SystemClock.elapsedRealtime()
        // Đọc không được thì coi như đang khoá / đang gọi: thà không nhắc còn hơn mở đè.
        val locked = try {
            (getSystemService(KEYGUARD_SERVICE) as KeyguardManager).isKeyguardLocked
        } catch (error: Exception) {
            true
        }
        val inCall = try {
            when ((getSystemService(AUDIO_SERVICE) as AudioManager).mode) {
                AudioManager.MODE_IN_CALL, AudioManager.MODE_IN_COMMUNICATION, AudioManager.MODE_RINGTONE -> true
                else -> false
            }
        } catch (error: Exception) {
            true
        }
        val allowed = nudgeShouldOpen(
            prefs.unlockNudge,
            prefs.protectionEnabled,
            Apps.accessibilityEnabled(this),
            prefs.onboardingDone,
            locked,
            inCall,
            Runtime.mainVisible,
            lastOpenElapsed,
            Runtime.permissionSettingsElapsed,
            now,
        )
        if (!allowed) return
        lastOpenElapsed = now
        startActivity(
            Intent(this, MainActivity::class.java)
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
                .putExtra(MainActivity.EXTRA_NUDGE, true)
        )
    }

    private fun notification(): Notification {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "Nhắc bật Trợ năng", NotificationManager.IMPORTANCE_LOW)
        )
        val open = PendingIntent.getActivity(
            this, 1,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        // Nút "Bật Trợ năng" mở Kỷ luật trước; Kỷ luật mới hỏi cổng 60 giây rồi mới mở trang Trợ năng.
        val settings = PendingIntent.getActivity(
            this, 2,
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .putExtra(MainActivity.EXTRA_OPEN_ACCESS, true),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val stop = PendingIntent.getService(
            this, 3,
            Intent(this, NudgeService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_accessibility)
            .setContentTitle("Trợ năng đang tắt")
            .setContentText("Mở khoá máy là Kỷ luật tự mở để bạn bật lại.")
            .setOngoing(true)
            .setShowWhen(false)
            .setContentIntent(open)
            .addAction(Notification.Action.Builder(R.drawable.ic_accessibility, "Bật Trợ năng", settings).build())
            .addAction(Notification.Action.Builder(R.drawable.ic_close, "Tắt nhắc", stop).build())
            .build()
    }

    private fun shut() {
        handler.removeCallbacksAndMessages(null)
        dropReceiver()
        try {
            stopForeground(Service.STOP_FOREGROUND_REMOVE)
        } catch (error: Exception) {
        }
        stopSelf()
    }

    private fun dropReceiver() {
        if (!listening) return
        listening = false
        try {
            unregisterReceiver(receiver)
        } catch (error: Exception) {
        }
    }

    override fun onDestroy() {
        running = false
        handler.removeCallbacksAndMessages(null)
        dropReceiver()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_STOP = "com.cainghien.companion.NUDGE_STOP"
        private const val CHANNEL = "nudge"
        private const val ID = 46

        @Volatile
        private var running = false

        /** Gọi được mỗi giây: chỉ khởi động khi chưa chạy, chỉ tắt khi đang chạy. */
        fun sync(context: Context, want: Boolean) {
            try {
                if (want) {
                    if (!running) context.startForegroundService(Intent(context, NudgeService::class.java))
                } else if (running) {
                    context.stopService(Intent(context, NudgeService::class.java))
                }
            } catch (error: Exception) {
                // Máy từ chối service nền thì bỏ qua, không làm hỏng phần còn lại của app.
            }
        }
    }
}