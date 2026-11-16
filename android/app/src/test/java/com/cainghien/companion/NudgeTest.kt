package com.cainghien.companion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NudgeTest {
    private val now = 900_000L

    private fun open(
        enabled: Boolean = true,
        protectionOn: Boolean = true,
        accessibilityOn: Boolean = false,
        onboardingDone: Boolean = true,
        keyguardLocked: Boolean = false,
        inCall: Boolean = false,
        appVisible: Boolean = false,
        lastOpenElapsedMs: Long = 0L,
        settingsHandoffElapsedMs: Long = 0L,
        nowElapsedMs: Long = now,
    ): Boolean = nudgeShouldOpen(
        enabled, protectionOn, accessibilityOn, onboardingDone,
        keyguardLocked, inCall, appVisible,
        lastOpenElapsedMs, settingsHandoffElapsedMs, nowElapsedMs,
    )

    @Test
    fun `opens when protection is on but accessibility is off`() {
        assertTrue(open())
    }

    @Test
    fun `toggle off silences the nudge`() {
        assertFalse(open(enabled = false))
    }

    @Test
    fun `protection off means the user chose to stop so no nagging`() {
        assertFalse(open(protectionOn = false))
    }

    @Test
    fun `accessibility already on leaves nothing to remind`() {
        assertFalse(open(accessibilityOn = true))
    }

    @Test
    fun `first run wizard is not interrupted`() {
        assertFalse(open(onboardingDone = false))
    }

    @Test
    fun `never opens over the lock screen`() {
        assertFalse(open(keyguardLocked = true))
    }

    @Test
    fun `never opens over a call`() {
        assertFalse(open(inCall = true))
    }

    @Test
    fun `never reopens itself while it is already on screen`() {
        assertFalse(open(appVisible = true))
    }

    @Test
    fun `screen on and user present in one unlock only open once`() {
        assertFalse(open(lastOpenElapsedMs = now - 1_000L))
        assertFalse(open(lastOpenElapsedMs = now - NUDGE_COOLDOWN_MS + 1))
        assertTrue(open(lastOpenElapsedMs = now - NUDGE_COOLDOWN_MS))
        assertTrue(open(lastOpenElapsedMs = now - NUDGE_COOLDOWN_MS - 1))
    }

    @Test
    fun `handing over to settings buys five quiet minutes`() {
        assertFalse(open(settingsHandoffElapsedMs = now - 60_000L))
        assertFalse(open(settingsHandoffElapsedMs = now - NUDGE_SETTINGS_GRACE_MS + 1))
        assertTrue(open(settingsHandoffElapsedMs = now - NUDGE_SETTINGS_GRACE_MS))
    }

    @Test
    fun `clock reset is treated as no marker instead of blocking forever`() {
        assertTrue(open(lastOpenElapsedMs = now + 5_000L))
        assertTrue(open(settingsHandoffElapsedMs = now + 5_000L))
    }

    @Test
    fun `service only lives while there is something to remind`() {
        assertTrue(nudgeNeeded(true, true, false, true))
        assertFalse(nudgeNeeded(false, true, false, true))
        assertFalse(nudgeNeeded(true, false, false, true))
        assertFalse(nudgeNeeded(true, true, true, true))
        assertFalse(nudgeNeeded(true, true, false, false))
    }

    @Test
    fun `row subtitle says which of the three states applies`() {
        assertEquals("Tắt · không tự mở và không có thông báo nền", nudgeStatusText(false, true, false))
        assertEquals("Bảo vệ đang tắt nên chưa nhắc", nudgeStatusText(true, false, false))
        assertEquals("Trợ năng đang bật nên chưa cần nhắc", nudgeStatusText(true, true, true))
        assertEquals("Đang nhắc · mở khoá máy là Kỷ luật tự mở", nudgeStatusText(true, true, false))
    }

    @Test
    fun `toggle off wins over every other state in the subtitle`() {
        assertEquals(nudgeStatusText(false, true, false), nudgeStatusText(false, false, true))
    }
}