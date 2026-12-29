package com.cainghien.companion

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Các hàm thuần của lớp điểm học và cổng 60 giây. Tách khỏi Context để kiểm thử trên JVM.
 */
class StudyTest {
    @Test
    fun `own overlay window is filtered but own activity is not`() {
        val own = "com.cainghien.companion"
        assertTrue(isOwnOverlayEvent(own, "android.widget.FrameLayout", own))
        assertTrue(isOwnOverlayEvent(own, "android.widget.LinearLayout", own))
        assertTrue(isOwnOverlayEvent(own, null, own))
        assertFalse(isOwnOverlayEvent(own, "$own.MainActivity", own))
        assertFalse(isOwnOverlayEvent("com.google.android.youtube", "android.widget.FrameLayout", own))
    }

    @Test
    fun `local session scores only when it runs to the end`() {
        val end = 1_000_000L
        // Chạy hết giờ, không xin dừng → có điểm.
        assertTrue(localSessionCompleted(end, 0L, end))
        assertTrue(localSessionCompleted(end, 0L, end + 60_000L))
        // Chưa tới giờ kết thúc → chưa có điểm.
        assertFalse(localSessionCompleted(end, 0L, end - 1))
        // Xin dừng sớm (có mốc mở khoá) → bỏ giữa chừng, không có điểm.
        assertFalse(localSessionCompleted(end, end - 60_000L, end))
        // Không có phiên nào.
        assertFalse(localSessionCompleted(0L, 0L, end))
    }

    @Test
    fun `remote session scores only when it ran down to the last minute`() {
        // Máy tính báo phiên biến mất khi còn 0–1 phút → coi như chạy hết giờ.
        assertTrue(remoteSessionCompleted(wasActive = true, nowActive = false, lastRemainingMinutes = 0))
        assertTrue(remoteSessionCompleted(wasActive = true, nowActive = false, lastRemainingMinutes = 1))
        // Dừng sớm: lần cuối còn thấy là 12 phút.
        assertFalse(remoteSessionCompleted(true, false, 12))
        // Chưa từng thấy phiên, hoặc phiên vẫn đang chạy.
        assertFalse(remoteSessionCompleted(false, false, 0))
        assertFalse(remoteSessionCompleted(true, true, 0))
    }

    @Test
    fun `focus points follow the length of the session`() {
        // Không hẹn giờ (phiên cũ trước khi nâng cấp) → không có điểm.
        assertEquals(0, focusPointsFor(0))
        assertEquals(0, focusPointsFor(20 * 60))
        // Đúng ba bậc người dùng chọn trên điện thoại.
        assertEquals(25, focusPointsFor(25 * 60))
        assertEquals(50, focusPointsFor(45 * 60))
        assertEquals(70, focusPointsFor(60 * 60))
        // Phiên máy tính: tính ở bậc cao nhất nó chạm tới, dài hơn 60 phút vẫn là 70.
        assertEquals(25, focusPointsFor(30 * 60))
        assertEquals(70, focusPointsFor(90 * 60))
    }

    @Test
    fun `gym points follow the continuous minutes`() {
        assertEquals(0, gymPointsFor(9 * 60 + 59))
        assertEquals(20, gymPointsFor(10 * 60))
        assertEquals(40, gymPointsFor(20 * 60))
        assertEquals(50, gymPointsFor(30 * 60))
        assertEquals(70, gymPointsFor(45 * 60))
        assertEquals(100, gymPointsFor(60 * 60))
        assertEquals(100, gymPointsFor(75 * 60))
    }

    @Test
    fun `gym pays only the difference between tiers`() {
        // Buổi 60 phút đi qua cả năm bậc nhưng tổng điểm phải đúng 100, không phải cộng dồn 280.
        var paid = 0
        for (minute in listOf(10, 20, 30, 45, 60)) {
            paid += gymTopUp(minute * 60, paid)
        }
        assertEquals(100, paid)
        // Cùng bậc thì không trả thêm, kể cả khi đồng hồ vẫn chạy.
        assertEquals(0, gymTopUp(15 * 60, 20))
        assertEquals(0, gymTopUp(10 * 60, 20))
        assertEquals(0, gymTopUp(60 * 60, 100))
        // Rơi từ bậc cao xuống (buổi mới đếm lại từ đầu) không được trừ điểm đã cộng.
        assertEquals(0, gymTopUp(10 * 60, 40))
    }

    @Test
    fun `gym pill counts down to the next tier`() {
        assertEquals(600, gymSecondsToNextTier(0))
        assertEquals(60, gymSecondsToNextTier(9 * 60))
        assertEquals(600, gymSecondsToNextTier(10 * 60))
        assertEquals(900, gymSecondsToNextTier(30 * 60))
        assertEquals(0, gymSecondsToNextTier(60 * 60))
    }

    @Test
    fun `daily quota floor is two hours`() {
        assertEquals(120, DAILY_QUOTA_MINUTES)
        assertEquals(7200, DAILY_QUOTA_SECONDS)
    }

    @Test
    fun `quota tapers 30 minutes a day down to the two hour floor`() {
        assertEquals(300, taperedQuotaMinutes(300, 0))
        assertEquals(270, taperedQuotaMinutes(300, 1))
        assertEquals(150, taperedQuotaMinutes(300, 5))
        assertEquals(120, taperedQuotaMinutes(300, 6))
        assertEquals(120, taperedQuotaMinutes(300, 30))
        // Số lẻ giữ tới ngày cuối rồi xuống đúng 2 giờ.
        assertEquals(listOf(195, 165, 135, 120, 120), List(5) { taperedQuotaMinutes(195, it) })
        // Dưới 2 giờ tính là 2 giờ; số ngày âm coi như hôm bắt đầu.
        assertEquals(120, taperedQuotaMinutes(90, 0))
        assertEquals(300, taperedQuotaMinutes(300, -3))
    }

    @Test
    fun `quota schedule counts days and stops at the floor`() {
        assertEquals(6, daysUntilQuotaFloor(300, 0))
        assertEquals(2, daysUntilQuotaFloor(300, 4))
        assertEquals(3, daysUntilQuotaFloor(195, 0))
        assertEquals(0, daysUntilQuotaFloor(120, 4))
        assertEquals(listOf(150, 120, 120), quotaSchedule(300, 5, 3))
        assertEquals(1, daysBetweenDates("2026-12-28", "2026-12-29"))
        assertEquals(0, daysBetweenDates("2026-12-29", "2026-12-29"))
        assertEquals(0, daysBetweenDates("bad", "2026-12-29"))
        assertEquals("3 giờ 30 phút", quotaMinutesLabel(210))
        assertEquals("2 giờ", quotaMinutesLabel(120))
        assertEquals("45 phút", quotaMinutesLabel(45))
        assertEquals("3g30", quotaShortLabel(210))
    }

    @Test
    fun `social gate checks focus, then workout inside its window, then remaining quota`() {
        assertEquals(SocialGate.FOCUS, socialGate(focusActive = true, workoutDone = false, remainingSeconds = 0, workoutRequired = true))
        assertEquals(SocialGate.WORKOUT, socialGate(false, false, 7200, true))
        assertEquals(SocialGate.WORKOUT, socialGate(false, false, 0, true))
        // Ngoài khung giờ tập thì không bắt tập nữa, chỉ còn quỹ.
        assertEquals(SocialGate.EXHAUSTED, socialGate(false, false, 0, false))
        assertEquals(SocialGate.OPEN, socialGate(false, false, 7200, false))
        assertEquals(SocialGate.EXHAUSTED, socialGate(false, true, 0, true))
        assertEquals(SocialGate.OPEN, socialGate(false, true, 1, true))
    }

    @Test
    fun `workout window defaults to seven afternoon slots`() {
        val windows = parseWorkoutWindows("")
        assertEquals(7, windows.size)
        assertTrue(windows.all { it.enabled })
        assertEquals(DEFAULT_WINDOW_START_MINUTE, windows[0].startMinute)
        assertEquals(DEFAULT_WINDOW_END_MINUTE, windows[0].endMinute)
    }

    @Test
    fun `workout windows round trip and fall back per bad day`() {
        val custom = defaultWorkoutWindows().toMutableList()
        custom[0] = WorkoutWindow(true, 6 * 60, 7 * 60 + 30)
        custom[6] = WorkoutWindow(false, 9 * 60, 10 * 60)
        assertEquals(custom, parseWorkoutWindows(serializeWorkoutWindows(custom)))
        // Một ngày hỏng không kéo theo các ngày còn lại.
        val fallback = parseWorkoutWindows("1,360,420;1,500,100;x")
        assertEquals(WorkoutWindow(true, 360, 420), fallback[0])
        assertEquals(defaultWorkoutWindows()[1], fallback[1])
        assertEquals(defaultWorkoutWindows()[2], fallback[2])
    }

    @Test
    fun `workout window covers start but not end and ignores disabled days`() {
        val window = WorkoutWindow(true, 17 * 60, 20 * 60)
        assertFalse(inWorkoutWindow(window, 16 * 60 + 59))
        assertTrue(inWorkoutWindow(window, 17 * 60))
        assertTrue(inWorkoutWindow(window, 19 * 60 + 59))
        assertFalse(inWorkoutWindow(window, 20 * 60))
        assertFalse(inWorkoutWindow(window.copy(enabled = false), 18 * 60))
    }

    @Test
    fun `weekday index starts on monday and minute counts from midnight`() {
        val monday = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 28, 17, 30, 0) }
        val sunday = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 27, 12, 0, 0) }
        assertEquals(0, workoutDayIndex(monday))
        assertEquals(6, workoutDayIndex(sunday))
        assertEquals(17 * 60 + 30, minuteOfDay(monday))
        assertEquals(sunday.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY, workoutDayIndex(sunday) == 6)
    }

    @Test
    fun `window status names before, inside, and after the slot`() {
        val window = WorkoutWindow(true, 17 * 60, 20 * 60)
        assertEquals("Chưa tới khung giờ tập (17:00–20:00)", workoutWindowStatus(window, 9 * 60))
        assertEquals("Trong khung giờ tập tới 20:00", workoutWindowStatus(window, 18 * 60))
        assertEquals("Đã qua khung giờ tập (17:00–20:00)", workoutWindowStatus(window, 21 * 60))
        assertEquals("Hôm nay không bắt tập", workoutWindowStatus(window.copy(enabled = false), 18 * 60))
    }

    @Test
    fun `accessibility page is blocked only while protection is on and rules are locked`() {
        assertTrue(accessibilityPageBlocked(protectionOn = true, onboardingDone = true, rulesUnlocked = false))
        // Qua cổng 60 giây thì vào được trong 10 phút; bảo vệ tắt hoặc đang thiết lập lần đầu cũng không chặn.
        assertFalse(accessibilityPageBlocked(true, true, true))
        assertFalse(accessibilityPageBlocked(false, true, false))
        assertFalse(accessibilityPageBlocked(true, false, false))
        // Tên trang chỉ tính khi nằm ở phần đầu màn hình; dòng trong danh sách Cài đặt không bị chặn nhầm.
        assertTrue(isAccessibilityTitle("Trợ năng", topPx = 120, screenHeightPx = 2400))
        assertTrue(isAccessibilityTitle("Accessibility", topPx = 80, screenHeightPx = 2400))
        assertFalse(isAccessibilityTitle("Trợ năng", topPx = 1600, screenHeightPx = 2400))
        assertTrue(accessibilityPageMarker("TalkBack"))
        assertTrue(accessibilityPageMarker("Cỡ chữ"))
        assertFalse(accessibilityPageMarker("Mạng và Internet"))
        assertTrue(mentionsAccessibility("Cài đặt Trợ năng"))
        assertFalse(mentionsAccessibility("Màn hình"))
    }

    @Test
    fun `a valid workout comes from camera, gym app, or completed focus session`() {
        // Camera: đủ 10 điểm trong một lần bật camera.
        assertFalse(cameraWorkoutDone(9))
        assertTrue(cameraWorkoutDone(10))
        // App tập: giữ đủ 10 phút liên tục.
        assertFalse(gymWorkoutValid(10 * 60 - 1))
        assertTrue(gymWorkoutValid(10 * 60))
        // Phiên tập trung: chạy hết ít nhất 25 phút.
        assertFalse(focusWorkoutValid(25 * 60 - 1))
        assertTrue(focusWorkoutValid(25 * 60))
    }

    @Test
    fun `workout status only counts for its own day`() {
        assertFalse(workoutDoneOn("", "2026-12-28"))
        assertFalse(workoutDoneOn("2026-12-27", "2026-12-28"))
        assertTrue(workoutDoneOn("2026-12-28", "2026-12-28"))
    }

    @Test
    fun `unlock window opens once and closes on either clock`() {
        val wall = 1_000_000L
        val elapsed = 500_000L
        val openWall = wall + UNLOCK_MINUTES * 60_000L
        val openElapsed = elapsed + UNLOCK_MINUTES * 60_000L
        assertTrue(unlockWindowOpen(openWall, openElapsed, wall, elapsed))
        assertEquals(UNLOCK_MINUTES * 60, unlockRemainingSeconds(openWall, openElapsed, wall, elapsed))
        // Hết giờ máy → đóng.
        assertFalse(unlockWindowOpen(openWall, openElapsed, openWall + 1, elapsed))
        // Khởi động lại (elapsed vượt mốc) → đóng.
        assertFalse(unlockWindowOpen(openWall, openElapsed, wall, openElapsed + 1))
        // Đúng 10 phút sau, cả hai đồng hồ cùng chạy tới mốc → đóng.
        assertFalse(unlockWindowOpen(openWall, openElapsed, openWall, openElapsed))
    }
}
