package com.cainghien.companion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StreakTest {
    private fun achieved(count: Int, date: String = "2026-11-01"): StreakState {
        var state = StreakState()
        var day = LocalDate.parse(date)
        repeat(count) {
            state = streakApply(state, day.toString(), 'A')
            day = day.plusDays(1)
        }
        return state
    }

    @Test
    fun `achieved day grows streak and run`() {
        val state = streakApply(StreakState(), "2026-11-01", streakOutcome(25, false, 0))
        assertEquals(1, state.count)
        assertEquals(1, state.run)
        assertEquals(0, state.rescues)
        assertEquals("2026-11-01:A", state.history.last())
    }

    @Test
    fun `seven achieved days grant one rescue and fourteen grant two`() {
        val seven = achieved(7)
        assertEquals(7, seven.count)
        assertEquals(1, seven.rescues)
        val fourteen = achieved(14)
        assertEquals(2, fourteen.rescues)
    }

    @Test
    fun `rescues never exceed two`() {
        val thirty = achieved(30)
        assertEquals(MAX_RESCUES, thirty.rescues)
        assertEquals(30, thirty.count)
    }

    @Test
    fun `missed day spends a rescue and keeps the streak without growing it`() {
        val before = achieved(7)
        val after = streakApply(before, "2026-11-08", streakOutcome(0, false, before.rescues))
        assertEquals(7, after.count)
        assertEquals(0, after.rescues)
        assertEquals(0, after.run)
        assertEquals("2026-11-08:R", after.history.last())
    }

    @Test
    fun `missed day without rescue breaks the streak`() {
        val before = achieved(3)
        val after = streakApply(before, "2026-11-04", streakOutcome(0, false, before.rescues))
        assertEquals(0, after.count)
        assertEquals(0, after.run)
        assertEquals(3, after.best)
        assertEquals("2026-11-04:M", after.history.last())
    }

    @Test
    fun `protection off day is not rescuable even with points and rescues left`() {
        val before = StreakState(count = 9, rescues = 2, run = 9, best = 9, lastDate = "2026-11-07")
        assertEquals('X', streakOutcome(70, true, 2))
        val after = streakApply(before, "2026-11-08", streakOutcome(70, true, before.rescues))
        assertEquals(0, after.count)
        assertEquals(2, after.rescues)
        assertEquals(0, after.run)
    }

    @Test
    fun `rescue day restarts the consecutive run`() {
        val before = achieved(7)
        val rescued = streakApply(before, "2026-11-08", 'R')
        val next = streakApply(rescued, "2026-11-09", 'A')
        assertEquals(1, next.run)
        assertEquals(8, next.count)
        assertEquals(0, next.rescues)
    }

    @Test
    fun `gap closes every missed day in order`() {
        val before = StreakState(count = 4, rescues = 1, run = 4, best = 4, lastDate = "2026-11-01")
        val after = streakCloseGap(before, "2026-11-02", "2026-11-04", 0, false, false, "")
        assertEquals(0, after.count)
        assertEquals(0, after.rescues)
        assertEquals("2026-11-03", after.lastDate)
        assertEquals(listOf("2026-11-02:R", "2026-11-03:M"), after.history.takeLast(2))
    }

    @Test
    fun `gap keeps protection off days marked and spends no rescue`() {
        val before = StreakState(count = 6, rescues = 2, run = 6, best = 6, lastDate = "2026-11-01")
        val after = streakCloseGap(before, "2026-11-02", "2026-11-05", 40, true, true, "2026-11-02")
        assertEquals(0, after.count)
        assertEquals(2, after.rescues)
        assertEquals("2026-11-04", after.lastDate)
        assertTrue(after.history.all { it.endsWith(":X") })
    }

    @Test
    fun `very long gap resets instead of guessing hundreds of days`() {
        val before = StreakState(count = 4, rescues = 2, run = 4, lastDate = "2026-01-01")
        val after = streakCloseGap(before, "2026-01-02", "2026-11-04", 30, false, false, "")
        assertEquals(0, after.count)
        assertEquals(0, after.run)
        assertEquals("2026-11-03", after.lastDate)
    }

    @Test
    fun `same or backwards date is ignored so a day never closes twice`() {
        val before = StreakState(count = 3, run = 3, lastDate = "2026-11-05", history = listOf("2026-11-05:A"))
        assertEquals(before, streakApply(before, "2026-11-05", 'A'))
        assertEquals(before, streakApply(before, "2026-11-04", 'A'))
        assertEquals(before, streakCloseGap(before, "2026-11-05", "2026-11-05", 10, false, false, ""))
        assertEquals(before, streakCloseGap(before, "2026-11-05", "2026-11-03", 10, false, false, ""))
    }

    @Test
    fun `history keeps only the last fourteen days`() {
        val state = achieved(20)
        assertEquals(STREAK_HISTORY, state.history.size)
        assertEquals("2026-11-20:A", state.history.last())
        assertEquals("2026-11-07:A", state.history.first())
    }

    @Test
    fun `history text round trips and drops malformed entries`() {
        val state = achieved(3)
        val parsed = streakHistoryParse(streakHistoryText(state.history))
        assertEquals(state.history, parsed)
        assertEquals(emptyList<String>(), streakHistoryParse("rác,,2026-11-01A"))
    }

    @Test
    fun `history code lookup finds the outcome of a date`() {
        val history = listOf("2026-11-01:A", "2026-11-02:R", "2026-11-03:X")
        assertEquals('R', streakHistoryCode(history, "2026-11-02"))
        assertEquals(null, streakHistoryCode(history, "2026-11-04"))
    }

    @Test
    fun `week labels cover monday to sunday`() {
        val labels = (0..6).map { streakDayLabel(LocalDate.of(2026, 11, 1).plusDays(it.toLong())) }
        assertEquals(setOf("T2", "T3", "T4", "T5", "T6", "T7", "CN"), labels.toSet())
    }

    @Test
    fun `short date drops leading zeros`() {
        assertEquals("5/11", streakShortDate("2026-11-05"))
        assertEquals("16/11", streakShortDate("2026-11-16"))
    }

    @Test
    fun `date helpers step one day across a month boundary`() {
        assertEquals("2026-12-01", streakNextDate("2026-11-30"))
        assertEquals("2026-11-30", streakPrevDate("2026-12-01"))
        assertEquals(3L, streakGapDays("2026-11-01", "2026-11-04"))
    }
}