package com.cainghien.companion

import android.os.SystemClock
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

class QuotaManager(private val prefs: Prefs) {
    private val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    /** Quỹ mạng xã hội cố định 120 phút mỗi ngày, không chỉnh được. */
    val limitMinutes: Int
        @Synchronized get() = DAILY_QUOTA_MINUTES

    val limitSeconds: Int get() = DAILY_QUOTA_SECONDS

    @Synchronized
    fun pointsToday(): Int = prefs.studyPointsToday

    /** Cộng điểm học để tính chuỗi ngày và thống kê; điểm không còn đổi ra phút mạng xã hội. */
    @Synchronized
    fun awardSession(points: Int, now: Long = System.currentTimeMillis()) = synchronized(pointsLock) {
        resetIfNeeded(now)
        prefs.studyPointsToday = prefs.studyPointsToday + points
    }

    /** Ghi nhận buổi tập hợp lệ của ngày hôm nay. Trả về true nếu đây là lần đầu trong ngày. */
    @Synchronized
    fun markWorkoutDone(now: Long = System.currentTimeMillis()): Boolean {
        resetIfNeeded(now)
        val today = formatter.format(Date(now))
        if (workoutDoneOn(prefs.workoutDoneDate, today)) return false
        prefs.workoutDoneDate = today
        return true
    }

    @Synchronized
    fun workoutDone(now: Long = System.currentTimeMillis()): Boolean {
        resetIfNeeded(now)
        val today = formatter.format(Date(now))
        return workoutDoneOn(prefs.workoutDoneDate, today)
    }

    /** Quỹ thực tế luôn cố định 120 phút, không cộng thêm phút thưởng. */
    @Synchronized
    fun totalLimitSeconds(now: Long = System.currentTimeMillis()): Int {
        resetIfNeeded(now)
        return limitSeconds
    }

    @Synchronized
    fun resetIfNeeded(now: Long = System.currentTimeMillis()) = synchronized(pointsLock) {
        val today = formatter.format(Date(now))
        val closing = prefs.quotaDate
        if (closing != today) {
            // Chốt chuỗi trước khi xoá số liệu: ngày cũ chỉ còn đọc được điểm và phút ở đây.
            if (closing.isNotEmpty()) {
                Streak.closeDay(
                    prefs, closing, today, prefs.studyPointsToday, prefs.quotaUsedSeconds,
                    limitMinutes, now,
                )
            }
            prefs.quotaDate = today
            prefs.quotaUsedSeconds = 0
            prefs.studyPointsToday = 0
            // Qua ngày mới phải tập lại trước khi vào mạng xã hội.
            prefs.workoutDoneDate = ""
        }
    }

    @Synchronized
    fun usedSeconds(now: Long = System.currentTimeMillis()): Int {
        resetIfNeeded(now)
        return prefs.quotaUsedSeconds.coerceIn(0, limitSeconds)
    }

    @Synchronized
    fun remainingSeconds(now: Long = System.currentTimeMillis()): Int =
        max(0, limitSeconds - usedSeconds(now))

    @Synchronized
    fun isExhausted(now: Long = System.currentTimeMillis()): Boolean = remainingSeconds(now) <= 0

    /** Lý do khoá mạng xã hội hiện tại, theo đúng thứ tự ưu tiên của màn khoá. */
    @Synchronized
    fun gateState(focusActive: Boolean, now: Long = System.currentTimeMillis()): SocialGate {
        resetIfNeeded(now)
        return socialGate(focusActive, workoutDone(now), remainingSeconds(now))
    }

    /**
     * Trừ thời gian đang dùng mạng xã hội. Chưa tập xong thì không trừ và không cho dùng.
     * Trả về true khi quỹ đã cạn.
     */
    @Synchronized
    fun consume(seconds: Int, now: Long = System.currentTimeMillis()): Boolean {
        resetIfNeeded(now)
        if (seconds <= 0) return isExhausted(now)
        if (!workoutDone(now)) return false
        val used = (prefs.quotaUsedSeconds + seconds).coerceAtMost(limitSeconds)
        prefs.quotaUsedSeconds = used
        return used >= limitSeconds
    }

    fun secondsUntilReset(now: Long = System.currentTimeMillis()): Int {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = now
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return max(0, ((calendar.timeInMillis - now) / 1000).toInt())
    }

    companion object {
        private val pointsLock = Any()
    }
}

object Runtime {
    @Volatile var focusActive = false

    /** Phiên thủ công do máy tính báo về. Chỉ loại này mới khoá app và cấm dùng quỹ. */
    @Volatile var remoteManualFocus = false
    @Volatile var focusText = ""
    @Volatile var lastSyncElapsed = 0L
    @Volatile var currentPackage = ""
    @Volatile var screenOn = true
    @Volatile var keyguardLocked = false
    @Volatile var gymStartElapsed = 0L
    @Volatile var gymAwarded = false
    @Volatile var lastGymSeconds = 0
    @Volatile var lastGymAwarded = false
    @Volatile var adultFilter = false

    /** MainActivity đang hiện: nhắc mở khoá không được mở đè lên chính nó. */
    @Volatile var mainVisible = false

    /** Lúc app bàn giao người dùng sang màn hình quyền của hệ thống, để nhắc không kéo ngược lại. */
    @Volatile var permissionSettingsElapsed = 0L

    fun resetGym() {
        gymStartElapsed = 0L
        gymAwarded = false
    }

    fun finishGym() {
        if (gymStartElapsed > 0L) {
            lastGymSeconds = ((SystemClock.elapsedRealtime() - gymStartElapsed) / 1000).toInt()
            lastGymAwarded = gymAwarded
        }
        resetGym()
    }
}
