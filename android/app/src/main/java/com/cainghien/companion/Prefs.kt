package com.cainghien.companion

import android.content.Context
import android.os.Build

internal fun localFocusActive(endMs: Long, stopAfterMs: Long, nowMs: Long): Boolean =
    endMs > 0L && endMs > nowMs && (stopAfterMs == 0L || stopAfterMs > nowMs)

/** Lịch máy tính không nằm ở đây: chỉ phiên thủ công mới khoá app và cấm dùng quỹ. */
internal fun manualFocusActive(protection: Boolean, remoteManual: Boolean, localActive: Boolean): Boolean =
    protection && (remoteManual || localActive)

internal fun localFocusRemainingSeconds(endMs: Long, stopAfterMs: Long, nowMs: Long): Int {
    if (!localFocusActive(endMs, stopAfterMs, nowMs)) return 0
    val until = if (stopAfterMs in 1 until endMs) stopAfterMs else endMs
    return (((until - nowMs) + 999) / 1000).toInt().coerceAtLeast(0)
}

internal fun localFocusFinished(endMs: Long, stopAfterMs: Long, nowMs: Long): Boolean =
    endMs > 0L && (endMs <= nowMs || (stopAfterMs > 0L && stopAfterMs <= nowMs))

internal fun localFocusText(endMs: Long, stopAfterMs: Long, nowMs: Long): String {
    if (!localFocusActive(endMs, stopAfterMs, nowMs)) return ""
    val pendingStop = stopAfterMs > 0L && stopAfterMs < endMs
    val until = if (pendingStop) stopAfterMs else endMs
    val clock = java.text.SimpleDateFormat("HH:mm", java.util.Locale.US).format(java.util.Date(until))
    return if (pendingStop) "Đang chờ dừng · mở khóa lúc $clock" else "Đang focus «Điện thoại» · đến $clock"
}

class Prefs(context: Context) {
    private val store = context.getSharedPreferences("cainghien", Context.MODE_PRIVATE)

    var protectionEnabled: Boolean
        get() = store.getBoolean("protection_enabled", true)
        set(value) = store.edit().putBoolean("protection_enabled", value).apply()

    var adultFilterEnabled: Boolean
        get() = store.getBoolean("adult_filter", false)
        set(value) = store.edit().putBoolean("adult_filter", value).apply()

    var visualFilterEnabled: Boolean
        get() = store.getBoolean("visual_filter", false)
        set(value) = store.edit().putBoolean("visual_filter", value).apply()

    var gymPackage: String
        get() = store.getString("gym_package", DEFAULT_GYM) ?: DEFAULT_GYM
        set(value) = store.edit().putString("gym_package", value).apply()

    var socialPackages: Set<String>
        get() = store.getStringSet("social_packages", DEFAULT_SOCIAL)?.toSet() ?: DEFAULT_SOCIAL
        set(value) = store.edit().putStringSet("social_packages", value).apply()

    var extraPackages: Set<String>
        get() = store.getStringSet("extra_packages", emptySet())?.toSet() ?: emptySet()
        set(value) = store.edit().putStringSet("extra_packages", value).apply()

    var quotaDate: String
        get() = store.getString("quota_date", "") ?: ""
        set(value) = store.edit().putString("quota_date", value).apply()

    var quotaUsedSeconds: Int
        get() = store.getInt("quota_used_seconds", 0)
        set(value) = store.edit().putInt("quota_used_seconds", value).apply()

    /** Điểm học hôm nay: phiên tập trung và buổi tập cộng theo bậc thời gian, về 0 lúc 0:00. */
    var studyPointsToday: Int
        get() = store.getInt("study_points_today", 0)
        set(value) = store.edit().putInt("study_points_today", value.coerceAtLeast(0)).apply()

    /** Ngày đã hoàn thành buổi tập hợp lệ gần nhất, dạng yyyy-MM-dd. Không có thì rỗng. */
    var workoutDoneDate: String
        get() = store.getString("workout_done_date", "") ?: ""
        set(value) = store.edit().putString("workout_done_date", value).apply()

    /** Số phút mạng xã hội mỗi ngày người dùng nhập lúc thiết lập; 0 = chưa nhập (dùng 2 giờ). */
    var quotaStartMinutes: Int
        get() = store.getInt("quota_start_minutes", 0)
        set(value) = store.edit().putInt("quota_start_minutes", value.coerceAtLeast(0)).apply()

    /** Ngày bắt đầu lộ trình giảm hạn mức, dạng yyyy-MM-dd; rỗng = chưa nhập. */
    var quotaStartDate: String
        get() = store.getString("quota_start_date", "") ?: ""
        set(value) = store.edit().putString("quota_start_date", value).apply()

    fun quotaPlanSet(): Boolean = quotaStartMinutes > 0 && quotaStartDate.isNotEmpty()

    /** Đặt lộ trình: số phút bắt đầu từ hôm nay (tối thiểu 2 giờ), sau đó mỗi ngày giảm 30 phút. */
    fun setQuotaPlan(startMinutes: Int, nowMs: Long = System.currentTimeMillis()) {
        quotaStartMinutes = startMinutes.coerceAtLeast(DAILY_QUOTA_MINUTES)
        quotaStartDate = Streak.today(nowMs)
    }

    /** Lịch 7 ngày, mỗi ngày một khung giờ bắt tập; để trống thì mặc định 17:00–20:00. */
    var workoutWindowsRaw: String
        get() = store.getString("workout_windows", "") ?: ""
        set(value) = store.edit().putString("workout_windows", value).apply()

    fun workoutWindows(): List<WorkoutWindow> = parseWorkoutWindows(workoutWindowsRaw)

    fun saveWorkoutWindows(windows: List<WorkoutWindow>) {
        workoutWindowsRaw = serializeWorkoutWindows(windows)
    }

    /**
     * Cổng 60 giây: một lần cam kết mở quyền chỉnh mọi luật nới trong [UNLOCK_MINUTES] phút.
     * Giữ cả mốc giờ máy và mốc từ lúc mở máy để đổi giờ hệ thống không kéo dài cổng.
     */
    var unlockWallMs: Long
        get() = store.getLong("unlock_wall_ms", 0L)
        set(value) = store.edit().putLong("unlock_wall_ms", value).apply()

    var unlockElapsedMs: Long
        get() = store.getLong("unlock_elapsed_ms", 0L)
        set(value) = store.edit().putLong("unlock_elapsed_ms", value).apply()

    var localFocusEndMs: Long
        get() = store.getLong("local_focus_end_ms", 0L)
        set(value) = store.edit().putLong("local_focus_end_ms", value).apply()

    var localFocusStopAfterMs: Long
        get() = store.getLong("local_focus_stop_after_ms", 0L)
        set(value) = store.edit().putLong("local_focus_stop_after_ms", value).apply()

    var localFocusTotalSeconds: Int
        get() = store.getInt("local_focus_total_seconds", 0)
        set(value) = store.edit().putInt("local_focus_total_seconds", value).apply()

    var pendingGymCheckin: Boolean
        get() = store.getBoolean("pending_gym_checkin", false)
        set(value) = store.edit().putBoolean("pending_gym_checkin", value).apply()

    /** Điểm đã trả cho buổi tập đang chạy, để vượt bậc cao hơn chỉ cộng thêm phần chênh. */
    var gymSessionPoints: Int
        get() = store.getInt("gym_session_points", 0)
        set(value) = store.edit().putInt("gym_session_points", value.coerceAtLeast(0)).apply()

    /** Giọng nói sửa tư thế khi tập với camera. Tắt vẫn còn chữ trên màn hình. */
    var exerciseVoice: Boolean
        get() = store.getBoolean("exercise_voice", true)
        set(value) = store.edit().putBoolean("exercise_voice", value).apply()

    var autoUpdate: Boolean
        get() = store.getBoolean("auto_update", true)
        set(value) = store.edit().putBoolean("auto_update", value).apply()

    var updateLastCheckMs: Long
        get() = store.getLong("update_last_check", 0L)
        set(value) = store.edit().putLong("update_last_check", value).apply()

    /** Bản mới hơn bản đang cài, đã phát hiện nhưng người dùng chưa quyết định. "" = không có. */
    var updateAvailableVersion: String
        get() = store.getString("update_available", "") ?: ""
        set(value) = store.edit().putString("update_available", value).apply()

    /** Bản đã hiện thông báo rồi, để không nhắc lại cùng một lần cập nhật. */
    var updateNotifiedVersion: String
        get() = store.getString("update_notified", "") ?: ""
        set(value) = store.edit().putString("update_notified", value).apply()

    var uninstallGuard: Boolean
        get() = store.getBoolean("uninstall_guard", false)
        set(value) = store.edit().putBoolean("uninstall_guard", value).apply()

    /** Tự mở Kỷ luật sau khi mở khoá máy nếu Trợ năng đang tắt. Bật sẵn để máy đang hở được nhắc ngay. */
    var unlockNudge: Boolean
        get() = store.getBoolean("unlock_nudge", true)
        set(value) = store.edit().putBoolean("unlock_nudge", value).apply()

    var onboardingDone: Boolean
        get() = store.getBoolean("onboarding_done", false)
        set(value) = store.edit().putBoolean("onboarding_done", value).apply()

    var onboardingMigrated: Boolean
        get() = store.getBoolean("onboarding_migrated", false)
        set(value) = store.edit().putBoolean("onboarding_migrated", value).apply()

    /** Chưa ai chạm vào danh sách chặn, quỹ hay ghép nối: coi như bản cài mới. */
    fun looksUntouched(): Boolean =
        quotaDate.isEmpty() && extraPackages.isEmpty() && socialPackages == DEFAULT_SOCIAL

    var deviceName: String
        get() = store.getString("device_name", Build.MODEL) ?: Build.MODEL
        set(value) = store.edit().putString("device_name", value).apply()

    /** Chuỗi ngày của riêng điện thoại, chốt lúc 0:00 trong [QuotaManager.resetIfNeeded]. */
    var streakCount: Int
        get() = store.getInt("streak_count", 0)
        set(value) = store.edit().putInt("streak_count", value.coerceAtLeast(0)).apply()

    var streakRescues: Int
        get() = store.getInt("streak_rescues", 0)
        set(value) = store.edit().putInt("streak_rescues", value.coerceIn(0, MAX_RESCUES)).apply()

    var streakRun: Int
        get() = store.getInt("streak_run", 0)
        set(value) = store.edit().putInt("streak_run", value.coerceAtLeast(0)).apply()

    var streakBest: Int
        get() = store.getInt("streak_best", 0)
        set(value) = store.edit().putInt("streak_best", value.coerceAtLeast(0)).apply()

    var streakLastDate: String
        get() = store.getString("streak_last_date", "") ?: ""
        set(value) = store.edit().putString("streak_last_date", value).apply()

    /** 14 ngày gần nhất, mỗi phần tử "yyyy-MM-dd:A|R|M|X". */
    var streakHistory: String
        get() = store.getString("streak_history", "") ?: ""
        set(value) = store.edit().putString("streak_history", value).apply()

    /** Ngày bị đánh dấu đã tắt bảo vệ. Bật lại trong ngày vẫn giữ dấu, nên ngày đó không được cứu. */
    var protectionOffDay: String
        get() = store.getString("protection_off_day", "") ?: ""
        set(value) = store.edit().putString("protection_off_day", value).apply()

    var protectionOffAtMs: Long
        get() = store.getLong("protection_off_at", 0L)
        set(value) = store.edit().putLong("protection_off_at", value).apply()

    var buddyEnabled: Boolean
        get() = store.getBoolean("buddy_enabled", false)
        set(value) = store.edit().putBoolean("buddy_enabled", value).apply()

    /** Tin cuối chưa đi xong thì giữ kênh lại để gửi cho bằng được rồi mới xoá. */
    var buddyFarewell: Boolean
        get() = store.getBoolean("buddy_farewell", false)
        set(value) = store.edit().putBoolean("buddy_farewell", value).apply()

    var buddyName: String
        get() = store.getString("buddy_name", "") ?: ""
        set(value) = store.edit().putString("buddy_name", value).apply()

    var buddyQueue: String
        get() = store.getString("buddy_queue", "") ?: ""
        set(value) = store.edit().putString("buddy_queue", value).apply()

    var buddyLog: String
        get() = store.getString("buddy_log", "") ?: ""
        set(value) = store.edit().putString("buddy_log", value).apply()

    var buddyWarnDate: String
        get() = store.getString("buddy_warn_date", "") ?: ""
        set(value) = store.edit().putString("buddy_warn_date", value).apply()

    var buddyLoosen: String
        get() = store.getString("buddy_loosen", "") ?: ""
        set(value) = store.edit().putString("buddy_loosen", value).apply()

    var buddyLoosenUntilMs: Long
        get() = store.getLong("buddy_loosen_until", 0L)
        set(value) = store.edit().putLong("buddy_loosen_until", value).apply()

    fun clearLocalFocus() {
        localFocusEndMs = 0L
        localFocusStopAfterMs = 0L
        localFocusTotalSeconds = 0
    }

    fun setSocialPackage(packageName: String, enabled: Boolean) {
        val current = socialPackages.toMutableSet()
        if (enabled) current.add(packageName) else current.remove(packageName)
        socialPackages = current
    }

    fun setExtraPackage(packageName: String, added: Boolean) {
        val extras = extraPackages.toMutableSet()
        val blocked = socialPackages.toMutableSet()
        if (added) {
            extras.add(packageName)
            blocked.add(packageName)
        } else {
            extras.remove(packageName)
            blocked.remove(packageName)
        }
        extraPackages = extras
        socialPackages = blocked
    }

    /**
     * Cổng 60 giây còn mở hay không. Bảo vệ tắt hoặc đang thiết lập lần đầu thì coi như mở;
     * còn lại phải qua cổng và chỉ mở trong [UNLOCK_MINUTES] phút.
     */
    fun rulesUnlocked(nowWallMs: Long, nowElapsedMs: Long): Boolean =
        !protectionEnabled || !onboardingDone ||
            unlockWindowOpen(unlockWallMs, unlockElapsedMs, nowWallMs, nowElapsedMs)

    fun grantUnlock(nowWallMs: Long, nowElapsedMs: Long) {
        unlockWallMs = nowWallMs + UNLOCK_MINUTES * 60_000L
        unlockElapsedMs = nowElapsedMs + UNLOCK_MINUTES * 60_000L
    }

    fun lockRules() {
        unlockWallMs = 0L
        unlockElapsedMs = 0L
    }

    companion object {
        const val DEFAULT_GYM = "com.google.android.apps.fitness"
        val DEFAULT_SOCIAL = setOf(
            "com.zhiliaoapp.musically",
            "com.google.android.youtube",
            "com.facebook.katana",
            "com.instagram.android",
            "com.reddit.frontpage",
            "com.twitter.android",
        )
        val SOCIAL_LABELS = mapOf(
            "com.zhiliaoapp.musically" to "TikTok",
            "com.google.android.youtube" to "YouTube",
            "com.facebook.katana" to "Facebook",
            "com.instagram.android" to "Instagram",
            "com.reddit.frontpage" to "Reddit",
            "com.twitter.android" to "X (Twitter)",
        )
    }
}
