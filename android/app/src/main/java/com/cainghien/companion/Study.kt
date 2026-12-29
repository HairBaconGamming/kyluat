package com.cainghien.companion

import java.util.Calendar

/**
 * Điện thoại tự vẽ cửa sổ overlay của chính nó cũng phát ra TYPE_WINDOW_STATE_CHANGED.
 * Nếu coi đó là "đang mở app Kỷ luật", màn khoá sẽ tự gỡ sau một nhịp — đúng lỗi khoá rồi biến mất.
 * Activity thật của app luôn báo className bắt đầu bằng tên package, còn cửa sổ overlay thì không.
 */
internal fun isOwnOverlayEvent(pkg: String, className: String?, ownPackage: String): Boolean =
    pkg == ownPackage && !(className ?: "").startsWith("$ownPackage.")

/**
 * Cổng 60 giây mở trong [UNLOCK_MINUTES] phút sau một lần cam kết, đủ để chỉnh một loạt luật
 * thay vì mỗi luật phải cam kết lại. Giữ cả mốc giờ máy và mốc từ lúc mở máy: đổi giờ hệ thống
 * về quá khứ không kéo dài cổng, còn khởi động lại thì cổng đóng sớm (an toàn hơn).
 */
internal fun unlockWindowOpen(unlockWallMs: Long, unlockElapsedMs: Long, nowWallMs: Long, nowElapsedMs: Long): Boolean {
    val wallLeft = unlockWallMs - nowWallMs
    if (wallLeft <= 0L) return false
    if (unlockElapsedMs <= 0L) return false
    val elapsedLeft = unlockElapsedMs - nowElapsedMs
    return elapsedLeft > 0L && elapsedLeft <= UNLOCK_MINUTES * 60_000L
}

internal fun unlockRemainingSeconds(unlockWallMs: Long, unlockElapsedMs: Long, nowWallMs: Long, nowElapsedMs: Long): Int {
    if (!unlockWindowOpen(unlockWallMs, unlockElapsedMs, nowWallMs, nowElapsedMs)) return 0
    val wall = (unlockWallMs - nowWallMs) / 1000
    val elapsed = (unlockElapsedMs - nowElapsedMs) / 1000
    return minOf(wall, elapsed).toInt().coerceAtLeast(0)
}

/**
 * Phiên tập trung trên điện thoại chỉ được điểm khi chạy hết giờ. Xin dừng sớm đặt [stopAfterMs]
 * thành mốc mở khoá, nên mốc đó lớn hơn 0 nghĩa là phiên đã bị bỏ giữa chừng.
 */
internal fun localSessionCompleted(endMs: Long, stopAfterMs: Long, nowMs: Long): Boolean =
    endMs > 0L && stopAfterMs <= 0L && endMs <= nowMs

/**
 * Máy tính chỉ báo "có phiên đang chạy" kèm số phút còn lại, không nói phiên hết giờ hay bị dừng.
 * Chỉ thưởng khi lần cuối còn nhìn thấy phiên đã về 0–1 phút, tức nó chạy tới hết giờ; dừng sớm,
 * mất ghép nối hay tắt bảo vệ đều để lại số phút còn lại lớn hơn 1.
 */
internal fun remoteSessionCompleted(wasActive: Boolean, nowActive: Boolean, lastRemainingMinutes: Int): Boolean =
    wasActive && !nowActive && lastRemainingMinutes in 0..1

/** Hạn mức mạng xã hội thấp nhất: 120 phút mỗi ngày, dùng chung cho mọi app đã chọn. */
internal const val DAILY_QUOTA_MINUTES = 120
internal const val DAILY_QUOTA_SECONDS = DAILY_QUOTA_MINUTES * 60

/** Mỗi ngày lộ trình giảm bớt 30 phút so với hôm trước, dừng ở 2 giờ/ngày. */
internal const val QUOTA_STEP_MINUTES = 30

/**
 * Hạn mức mạng xã hội của một ngày trong lộ trình: ngày 0 dùng đúng [startMinutes]
 * (tối thiểu 2 giờ), mỗi ngày sau bớt 30 phút, và không xuống dưới 2 giờ/ngày.
 */
internal fun taperedQuotaMinutes(startMinutes: Int, dayOffset: Int): Int {
    val start = startMinutes.coerceAtLeast(DAILY_QUOTA_MINUTES)
    val days = dayOffset.coerceAtLeast(0)
    return (start - days * QUOTA_STEP_MINUTES).coerceAtLeast(DAILY_QUOTA_MINUTES)
}

/** Số ngày dương lịch giữa hai mốc "yyyy-MM-dd"; mốc hỏng hoặc ngày tương lai tính là 0. */
internal fun daysBetweenDates(startDate: String, today: String): Int = try {
    val start = java.time.LocalDate.parse(startDate)
    val todayDate = java.time.LocalDate.parse(today)
    java.time.temporal.ChronoUnit.DAYS.between(start, todayDate).toInt().coerceAtLeast(0)
} catch (error: Exception) {
    0
}

/** Còn bao nhiêu ngày nữa thì hạn mức chạm sàn 2 giờ/ngày; 0 nghĩa là hôm nay đã ở sàn. */
internal fun daysUntilQuotaFloor(startMinutes: Int, dayOffsetToday: Int): Int {
    val start = startMinutes.coerceAtLeast(DAILY_QUOTA_MINUTES)
    var day = dayOffsetToday.coerceAtLeast(0)
    var count = 0
    while (taperedQuotaMinutes(start, day) > DAILY_QUOTA_MINUTES && count < 10_000) {
        day += 1
        count += 1
    }
    return count
}

/** Các hạn mức kế tiếp kể từ hôm nay: phần tử 0 là hôm nay, 1 là mai… */
internal fun quotaSchedule(startMinutes: Int, dayOffsetToday: Int, days: Int): List<Int> =
    List(days.coerceAtLeast(0)) { index ->
        taperedQuotaMinutes(startMinutes, dayOffsetToday.coerceAtLeast(0) + index)
    }

internal fun quotaMinutesLabel(minutes: Int): String {
    val safe = minutes.coerceAtLeast(0)
    val hours = safe / 60
    val rest = safe % 60
    return when {
        hours <= 0 -> "$rest phút"
        rest == 0 -> "$hours giờ"
        else -> "$hours giờ $rest phút"
    }
}

/** Nhãn ngắn cho pill trên màn hình: "2 giờ", "3g30", "45′". */
internal fun quotaShortLabel(minutes: Int): String {
    val safe = minutes.coerceAtLeast(0)
    val hours = safe / 60
    val rest = safe % 60
    return when {
        hours <= 0 -> "${rest}′"
        rest == 0 -> "$hours giờ"
        else -> "${hours}g${rest}"
    }
}

/** Một buổi tập camera đạt 10 điểm trong một lần tập liên tục mới mở khoá mạng xã hội. */
internal const val CAMERA_WORKOUT_POINTS = 10

/** Giữ app tập đủ 10 phút liên tục thì tính một buổi hợp lệ. */
internal const val GYM_WORKOUT_SECONDS = 600

/** Phiên tập trung tính là buổi hợp lệ khi chạy hết ít nhất 25 phút. */
internal const val FOCUS_WORKOUT_MIN_SECONDS = 25 * 60

/** Khung giờ bắt tập của một ngày, tính theo phút trong ngày: [startMinute, endMinute). */
data class WorkoutWindow(val enabled: Boolean, val startMinute: Int, val endMinute: Int)

internal const val WORKOUT_DAYS = 7
internal const val DEFAULT_WINDOW_START_MINUTE = 17 * 60
internal const val DEFAULT_WINDOW_END_MINUTE = 20 * 60
internal val WORKOUT_DAY_NAMES = arrayOf("Thứ hai", "Thứ ba", "Thứ tư", "Thứ năm", "Thứ sáu", "Thứ bảy", "Chủ nhật")

internal fun defaultWorkoutWindows(): List<WorkoutWindow> =
    List(WORKOUT_DAYS) { WorkoutWindow(true, DEFAULT_WINDOW_START_MINUTE, DEFAULT_WINDOW_END_MINUTE) }

/** Đọc lịch 7 ngày "bật,phút bắt đầu,phút kết thúc" cách nhau bằng ';'. Ngày lỗi dùng mặc định. */
internal fun parseWorkoutWindows(raw: String): List<WorkoutWindow> {
    val parts = raw.split(';')
    val defaults = defaultWorkoutWindows()
    return List(WORKOUT_DAYS) { index ->
        val fields = parts.getOrNull(index)?.split(',')
        val enabled = when (fields?.getOrNull(0)) {
            "1" -> true
            "0" -> false
            else -> return@List defaults[index]
        }
        val start = fields.getOrNull(1)?.toIntOrNull() ?: return@List defaults[index]
        val end = fields.getOrNull(2)?.toIntOrNull() ?: return@List defaults[index]
        if (start !in 0 until 1440 || end !in 1..1440 || end <= start) return@List defaults[index]
        WorkoutWindow(enabled, start, end)
    }
}

internal fun serializeWorkoutWindows(windows: List<WorkoutWindow>): String {
    val defaults = defaultWorkoutWindows()
    return List(WORKOUT_DAYS) { index ->
        val window = windows.getOrNull(index) ?: defaults[index]
        "${if (window.enabled) 1 else 0},${window.startMinute},${window.endMinute}"
    }.joinToString(";")
}

/** Thứ hai = 0 … Chủ nhật = 6 (Calendar.DAY_OF_WEEK có Chủ nhật = 1). */
internal fun workoutDayIndex(calendar: Calendar): Int =
    (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7

internal fun minuteOfDay(calendar: Calendar): Int =
    calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)

internal fun inWorkoutWindow(window: WorkoutWindow, minuteOfDay: Int): Boolean =
    window.enabled && minuteOfDay >= window.startMinute && minuteOfDay < window.endMinute

internal fun workoutWindowFor(windows: List<WorkoutWindow>, calendar: Calendar): WorkoutWindow =
    windows.getOrNull(workoutDayIndex(calendar)) ?: WorkoutWindow(false, 0, 1)

internal fun minuteLabel(minute: Int): String = "%02d:%02d".format(minute / 60, minute % 60)

internal fun workoutWindowRange(window: WorkoutWindow): String =
    if (window.enabled) "${minuteLabel(window.startMinute)}–${minuteLabel(window.endMinute)}" else "Không bắt tập"

/** Mô tả ngắn khung giờ hôm nay cho thẻ quỹ và Cài đặt. */
internal fun workoutWindowStatus(window: WorkoutWindow, minuteOfDay: Int): String = when {
    !window.enabled -> "Hôm nay không bắt tập"
    minuteOfDay < window.startMinute -> "Chưa tới khung giờ tập (${workoutWindowRange(window)})"
    minuteOfDay >= window.endMinute -> "Đã qua khung giờ tập (${workoutWindowRange(window)})"
    else -> "Trong khung giờ tập tới ${minuteLabel(window.endMinute)}"
}

/** Thứ tự ưu tiên khi quyết định màn khoá: focus, rồi chưa tập trong khung giờ, rồi mới hết 2 giờ. */
enum class SocialGate { FOCUS, WORKOUT, EXHAUSTED, OPEN }

internal fun socialGate(
    focusActive: Boolean,
    workoutDone: Boolean,
    remainingSeconds: Int,
    workoutRequired: Boolean,
): SocialGate = when {
    focusActive -> SocialGate.FOCUS
    workoutRequired && !workoutDone -> SocialGate.WORKOUT
    remainingSeconds <= 0 -> SocialGate.EXHAUSTED
    else -> SocialGate.OPEN
}

internal fun cameraWorkoutDone(sessionPoints: Int): Boolean = sessionPoints >= CAMERA_WORKOUT_POINTS

internal fun gymWorkoutValid(seconds: Int): Boolean = seconds >= GYM_WORKOUT_SECONDS

internal fun focusWorkoutValid(totalSeconds: Int): Boolean = totalSeconds >= FOCUS_WORKOUT_MIN_SECONDS

/** Trạng thái đã tập chỉ có giá trị trong đúng ngày đã hoàn thành. */
internal fun workoutDoneOn(doneDate: String, today: String): Boolean =
    doneDate.isNotEmpty() && doneDate == today

/**
 * Bảng điểm phiên tập trung theo giờ đã hẹn: 25 phút = 25, 45 phút = 50, 60 phút = 70 điểm.
 * Bản chọn giờ trên điện thoại đúng ba bậc này; phiên máy tính dài bao nhiêu thì tính theo
 * bậc cao nhất nó chạm tới, dưới 25 phút không có điểm.
 */
internal val FOCUS_TIERS = listOf(1500 to 25, 2700 to 50, 3600 to 70)

/** Bảng điểm buổi tập theo số phút liên tục trong app tập: 10→20, 20→40, 30→50, 45→70, 60→100. */
internal val GYM_TIERS = listOf(600 to 20, 1200 to 40, 1800 to 50, 2700 to 70, 3600 to 100)

internal fun focusPointsFor(totalSeconds: Int): Int = topTierPoints(FOCUS_TIERS, totalSeconds)

internal fun gymPointsFor(seconds: Int): Int = topTierPoints(GYM_TIERS, seconds)

private fun topTierPoints(tiers: List<Pair<Int, Int>>, seconds: Int): Int =
    tiers.lastOrNull { seconds >= it.first }?.second ?: 0

/** Giây còn lại tới bậc điểm kế tiếp của buổi tập; 0 khi đã chạm bậc cao nhất. */
internal fun gymSecondsToNextTier(seconds: Int): Int =
    GYM_TIERS.firstOrNull { it.first > seconds }?.let { it.first - seconds } ?: 0

/**
 * Điểm cộng thêm khi buổi tập vượt qua một bậc mới. Buổi tập chỉ được trả phần chênh giữa
 * hai bậc, nên 60 phút liên tục ra đúng 100 điểm chứ không phải cộng dồn mọi bậc đã đi qua.
 */
internal fun gymTopUp(seconds: Int, alreadyPaid: Int): Int = (gymPointsFor(seconds) - alreadyPaid).coerceAtLeast(0)

internal const val UNLOCK_MINUTES = 10

private val focusSettleLock = Any()

/**
 * Dọn phiên tập trung trên điện thoại đã kết thúc: phiên chạy hết giờ được điểm theo bậc giờ
 * đã hẹn và mở khoá mạng xã hội cho ngày hôm đó, rồi mới xoá dấu vết. Phiên bị dừng sớm thì
 * chỉ xoá. Khoá chung để activity và service không cộng hai lần cho cùng một phiên.
 */
internal fun settleLocalFocus(prefs: Prefs, quota: QuotaManager, nowMs: Long): Int =
    synchronized(focusSettleLock) {
        if (!localFocusFinished(prefs.localFocusEndMs, prefs.localFocusStopAfterMs, nowMs)) {
            return@synchronized 0
        }
        val completed = prefs.protectionEnabled &&
            localSessionCompleted(prefs.localFocusEndMs, prefs.localFocusStopAfterMs, nowMs)
        val points = if (completed) focusPointsFor(prefs.localFocusTotalSeconds) else 0
        if (completed && focusWorkoutValid(prefs.localFocusTotalSeconds)) {
            quota.markWorkoutDone(nowMs)
        }
        if (points > 0) quota.awardSession(points, nowMs)
        prefs.clearLocalFocus()
        points
    }

/** Bảo vệ đang bật và đã qua thiết lập thì trang Trợ năng bị chặn, trừ lúc cổng 60 giây đang mở. */
internal fun accessibilityPageBlocked(
    protectionOn: Boolean,
    onboardingDone: Boolean,
    rulesUnlocked: Boolean,
): Boolean = protectionOn && onboardingDone && !rulesUnlocked

private val ACCESSIBILITY_TITLE_WORDS = listOf("trợ năng", "hỗ trợ tiếp cận", "accessibility")

/** Các mục chỉ có trên trang Trợ năng, dùng để phân biệt với dòng "Trợ năng" trong Cài đặt chính. */
private val ACCESSIBILITY_PAGE_WORDS = listOf(
    "talkback", "chọn để nói", "select to speak", "cỡ chữ", "font size",
    "điều khiển tương tác", "interactive controls", "màu sắc và chuyển động",
    "color and motion", "colour and motion", "trợ năng đã tải", "downloaded apps",
    "ứng dụng đã tải xuống", "nút nổi", "accessibility menu", "switch access",
    "phím tắt trợ năng", "accessibility shortcut", "phóng to", "magnification",
    "nhãn trợ năng", "accessibility labels", "thời gian tương tác", "timing controls",
)

/** Tên trang Trợ năng nằm ở phần đầu màn hình. Dòng "Trợ năng" giữa danh sách Cài đặt không tính. */
internal fun isAccessibilityTitle(text: String, topPx: Int, screenHeightPx: Int): Boolean {
    val normalized = text.trim().lowercase()
    if (normalized.isEmpty() || screenHeightPx <= 0) return false
    val named = ACCESSIBILITY_TITLE_WORDS.any {
        normalized == it || normalized.startsWith("$it ") || normalized.startsWith("$it\n")
    }
    return named && topPx >= 0 && topPx < screenHeightPx * 0.3f
}

internal fun accessibilityPageMarker(text: String): Boolean {
    val normalized = text.trim().lowercase()
    if (normalized.isEmpty()) return false
    return ACCESSIBILITY_PAGE_WORDS.any { normalized.contains(it) }
}

internal fun mentionsAccessibility(text: String): Boolean {
    val normalized = text.trim().lowercase()
    return ACCESSIBILITY_TITLE_WORDS.any { normalized.contains(it) }
}
