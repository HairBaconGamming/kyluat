package com.cainghien.companion

/**
 * Nhắc bật Trợ năng. Android không phát sự kiện mở khoá cho receiver khai trong manifest,
 * nên muốn biết lúc người dùng mở máy thì phải có một service nền sống mà nghe.
 * Mọi điều kiện ở đây đều là "thiếu một cái thì thôi": nhắc là tiện ích, không phải lớp chặn.
 */
internal const val NUDGE_COOLDOWN_MS = 15_000L
internal const val NUDGE_SETTINGS_GRACE_MS = 5 * 60_000L
internal const val NUDGE_RECHECK_MS = 60_000L

/** Service chỉ nên sống khi còn việc để nhắc; hết việc là tự tắt, không nằm lại. */
internal fun nudgeNeeded(
    enabled: Boolean,
    protectionOn: Boolean,
    accessibilityOn: Boolean,
    onboardingDone: Boolean,
): Boolean = enabled && protectionOn && !accessibilityOn && onboardingDone

internal fun nudgeShouldOpen(
    enabled: Boolean,
    protectionOn: Boolean,
    accessibilityOn: Boolean,
    onboardingDone: Boolean,
    keyguardLocked: Boolean,
    inCall: Boolean,
    appVisible: Boolean,
    lastOpenElapsedMs: Long,
    settingsHandoffElapsedMs: Long,
    nowElapsedMs: Long,
): Boolean {
    if (!nudgeNeeded(enabled, protectionOn, accessibilityOn, onboardingDone)) return false
    // Không mở đè cuộc gọi, không mở khi máy còn khoá, không mở lại chính mình.
    if (keyguardLocked || inCall || appVisible) return false
    if (nudgeWithin(NUDGE_SETTINGS_GRACE_MS, settingsHandoffElapsedMs, nowElapsedMs)) return false
    return !nudgeWithin(NUDGE_COOLDOWN_MS, lastOpenElapsedMs, nowElapsedMs)
}

/** Mốc 0 là chưa có; mốc lớn hơn hiện tại là đồng hồ vừa đặt lại, coi như chưa có. */
private fun nudgeWithin(windowMs: Long, sinceMs: Long, nowMs: Long): Boolean =
    sinceMs > 0L && sinceMs <= nowMs && nowMs - sinceMs < windowMs

internal fun nudgeStatusText(enabled: Boolean, protectionOn: Boolean, accessibilityOn: Boolean): String = when {
    !enabled -> "Tắt · không tự mở và không có thông báo nền"
    !protectionOn -> "Bảo vệ đang tắt nên chưa nhắc"
    accessibilityOn -> "Trợ năng đang bật nên chưa cần nhắc"
    else -> "Đang nhắc · mở khoá máy là Kỷ luật tự mở"
}