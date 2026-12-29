package com.cainghien.companion

import android.os.SystemClock
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

class QuotaManager(private val prefs: Prefs) {
    private val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    /**
     * Hạn mức mạng xã hội của ngày [date]: lộ trình giảm dần từ số người dùng nhập lúc thiết lập,
     * mỗi ngày bớt 30 phút, dừng ở 2 giờ/ngày. Chưa nhập lộ trình thì cố định 2 giờ/ngày.
     */
    @Synchronized
    fun limitMinutesForDate(date: String): Int {
        val start = prefs.quotaStartMinutes
        val startDate = prefs.quotaStartDate
        if (start <= 0 || startDate.isEmpty()) return DAILY_QUOTA_MINUTES
        return taperedQuotaMinutes(start, daysBetweenDates(startDate, date))
    }

    /** Hạn mức mạng xã hội hôm nay, tính theo lộ trình. */
    @Synchronized
    fun limitMinutes(now: Long = System.currentTimeMillis()): Int =
        limitMinutesForDate(formatter.format(Date(now)))

    @Synchronized
    fun limitSeconds(now: Long = System.currentTimeMillis()): Int = limitMinutes(now) * 60

    /** Hạn mức của ngày mai; dùng để báo cho người dùng biết ngày mai có giảm tiếp không. */
    fun nextDayLimitMinutes(now: Long = System.currentTimeMillis()): Int {
        val today = formatter.format(Date(now))
        val tomorrow = try {
            java.time.LocalDate.parse(today).plusDays(1).toString()
        } catch (error: Exception) {
            today
        }
        return limitMinutesForDate(tomorrow)
    }

    @Synchronized
    fun pointsToday(): Int = prefs.studyPointsToday

    /** Cộng điểm học để tính chuỗi ngày và thống kê; điểm không còn đổi ra phút mạng xã hội. */
    @Synchronized
    fun awardSession(points: Int, now: Long = System.currentTimeMillis()) = synchronized(pointsLock) {
        resetIfNeeded(now)
        prefs.studyPointsToday = prefs.studyPointsToday + points
    }

    /**
     * Ghi nhận buổi tập hợp lệ của ngày hôm nay. Chỉ tính khi hoàn thành trong khung giờ tập
     * của hôm nay; ngoài khung giờ thì buổi tập vẫn cộng điểm nhưng không mở khoá.
     * Trả về true nếu đây là lần đầu trong ngày.
     */
    @Synchronized
    fun markWorkoutDone(now: Long = System.currentTimeMillis()): Boolean {
        resetIfNeeded(now)
        if (!workoutRequired(now)) return false
        val today = formatter.format(Date(now))
        if (workoutDoneOn(prefs.workoutDoneDate, today)) return false
        prefs.workoutDoneDate = today
        return true
    }

    /** Khung giờ bắt tập của hôm nay, theo lịch từng thứ người dùng đặt. */
    fun windowToday(now: Long = System.currentTimeMillis()): WorkoutWindow {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = now
        return workoutWindowFor(prefs.workoutWindows(), calendar)
    }

    /** Đang trong khung giờ bắt tập hôm nay hay không. */
    fun workoutRequired(now: Long = System.currentTimeMillis()): Boolean {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = now
        return inWorkoutWindow(workoutWindowFor(prefs.workoutWindows(), calendar), minuteOfDay(calendar))
    }

    @Synchronized
    fun workoutDone(now: Long = System.currentTimeMillis()): Boolean {
        resetIfNeeded(now)
        val today = formatter.format(Date(now))
        return workoutDoneOn(prefs.workoutDoneDate, today)
    }

    /** Tổng hạn mức hôm nay theo lộ trình; không cộng thêm phút thưởng. */
    @Synchronized
    fun totalLimitSeconds(now: Long = System.currentTimeMillis()): Int {
        resetIfNeeded(now)
        return limitSeconds(now)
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
                    limitMinutesForDate(closing), now,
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
        return prefs.quotaUsedSeconds.coerceIn(0, limitSeconds(now))
    }

    @Synchronized
    fun remainingSeconds(now: Long = System.currentTimeMillis()): Int =
        max(0, limitSeconds(now) - usedSeconds(now))

    @Synchronized
    fun isExhausted(now: Long = System.currentTimeMillis()): Boolean = remainingSeconds(now) <= 0

    /** Lý do khoá mạng xã hội hiện tại, theo đúng thứ tự ưu tiên của màn khoá. */
    @Synchronized
    fun gateState(focusActive: Boolean, now: Long = System.currentTimeMillis()): SocialGate {
        resetIfNeeded(now)
        return socialGate(focusActive, workoutDone(now), remainingSeconds(now), workoutRequired(now))
    }

    /**
     * Trừ thời gian đang dùng mạng xã hội. Chỉ gọi khi cổng đang mở (đã tập nếu đang trong
     * khung giờ); ngoài khung giờ tập, quỹ vẫn trừ bình thường. Trả về true khi quỹ đã cạn.
     */
    @Synchronized
    fun consume(seconds: Int, now: Long = System.currentTimeMillis()): Boolean {
        resetIfNeeded(now)
        if (seconds <= 0) return isExhausted(now)
        val limit = limitSeconds(now)
        val used = (prefs.quotaUsedSeconds + seconds).coerceAtMost(limit)
        prefs.quotaUsedSeconds = used
        return used >= limit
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

    /** Lớp cửa sổ đang ở trước, dùng để nhận ra trang Trợ năng của Cài đặt. */
    @Volatile var currentWindowClass = ""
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
