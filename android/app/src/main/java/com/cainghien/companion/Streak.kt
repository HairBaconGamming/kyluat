package com.cainghien.companion

import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Date
import java.util.Locale

/**
 * Chuỗi ngày tính trên điện thoại, không cần ghép nối máy tính.
 * [count] là chuỗi đã chốt tới hôm qua; hôm nay chỉ được cộng vào số hiển thị khi đã đạt.
 */
internal data class StreakState(
    val count: Int = 0,
    val rescues: Int = 0,
    val run: Int = 0,
    val best: Int = 0,
    val lastDate: String = "",
    val history: List<String> = emptyList(),
)

internal data class StreakDay(val label: String, val code: Char)

internal data class StreakView(
    val count: Int,
    val rescues: Int,
    val run: Int,
    val best: Int,
    val line: String,
    val tone: Tone,
    val days: List<StreakDay>,
    val achieved: Boolean,
    val off: Boolean,
)

internal const val RESCUE_EVERY = 7
internal const val MAX_RESCUES = 2
internal const val STREAK_HISTORY = 14
internal const val STREAK_WEEK = 7

/** Quá khoảng này ngày không đoán bù từng ngày nữa: đồng hồ nhảy hoặc máy tắt quá lâu. */
internal const val STREAK_GAP_LIMIT = 60

/** A đạt, R dùng ngày cứu, M lỡ, X tắt bảo vệ, T hôm nay chưa đạt, - ngày không có dữ liệu. */
internal fun streakOutcome(points: Int, protectionOff: Boolean, rescues: Int): Char = when {
    protectionOff -> 'X'
    points > 0 -> 'A'
    rescues > 0 -> 'R'
    else -> 'M'
}

/**
 * Ngày tắt bảo vệ không được cứu: đúng câu cam kết "chấp nhận mất chuỗi ngày".
 * Ngày cứu chỉ giữ chuỗi chứ không tăng, và ngắt mạch ngày đạt liên tiếp.
 */
internal fun streakApply(state: StreakState, date: String, outcome: Char): StreakState {
    if (date.isEmpty() || date <= state.lastDate) return state
    var count = state.count
    var rescues = state.rescues
    var run = state.run
    when (outcome) {
        'A' -> {
            count += 1
            run += 1
            if (run % RESCUE_EVERY == 0) rescues = (rescues + 1).coerceAtMost(MAX_RESCUES)
        }
        'R' -> {
            rescues = (rescues - 1).coerceAtLeast(0)
            run = 0
        }
        else -> {
            count = 0
            run = 0
        }
    }
    return StreakState(
        count = count,
        rescues = rescues,
        run = run,
        best = maxOf(state.best, count),
        lastDate = date,
        history = (state.history + "$date:$outcome").takeLast(STREAK_HISTORY),
    )
}

internal fun streakNextDate(date: String): String = LocalDate.parse(date).plusDays(1).toString()

internal fun streakPrevDate(date: String): String = LocalDate.parse(date).minusDays(1).toString()

internal fun streakGapDays(from: String, to: String): Long =
    ChronoUnit.DAYS.between(LocalDate.parse(from), LocalDate.parse(to))

internal fun streakHistoryText(history: List<String>): String = history.joinToString(",")

internal fun streakHistoryParse(text: String): List<String> =
    text.split(',').filter { it.length == 12 && it[10] == ':' }

internal fun streakHistoryCode(history: List<String>, date: String): Char? =
    history.lastOrNull { it.startsWith("$date:") }?.get(11)

/**
 * Chốt ngày [closing] bằng số liệu thật, rồi tính bù những ngày máy tắt ở giữa.
 * Ngày lùi hoặc trùng ngày đã chốt thì bỏ qua, nên gọi lại nhiều lần không cộng hai lần.
 */
internal fun streakCloseGap(
    state: StreakState,
    closing: String,
    today: String,
    points: Int,
    closingOff: Boolean,
    protectionOff: Boolean,
    offDay: String,
): StreakState {
    if (closing.isEmpty() || today <= closing) return state
    var next = streakApply(state, closing, streakOutcome(points, closingOff, state.rescues))
    val gap = streakGapDays(closing, today) - 1
    if (gap > STREAK_GAP_LIMIT) {
        return next.copy(count = 0, run = 0, lastDate = streakPrevDate(today))
    }
    var date = closing
    for (index in 1..gap) {
        date = streakNextDate(date)
        val dayOff = protectionOff && offDay.isNotEmpty() && offDay <= date
        next = streakApply(next, date, streakOutcome(0, dayOff, next.rescues))
    }
    return next
}

internal fun streakDayLabel(date: LocalDate): String =
    if (date.dayOfWeek.value == 7) "CN" else "T${date.dayOfWeek.value + 1}"

internal fun streakShortDate(date: String): String {
    val parsed = LocalDate.parse(date)
    return "${parsed.dayOfMonth}/${parsed.monthValue}"
}

/** Chuỗi hiển thị, số ngày cứu và 7 ô ngày gần nhất kể cả hôm nay. */
internal object Streak {
    private val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun load(prefs: Prefs): StreakState = StreakState(
        count = prefs.streakCount,
        rescues = prefs.streakRescues,
        run = prefs.streakRun,
        best = prefs.streakBest,
        lastDate = prefs.streakLastDate,
        history = streakHistoryParse(prefs.streakHistory),
    )

    fun save(prefs: Prefs, state: StreakState) {
        prefs.streakCount = state.count
        prefs.streakRescues = state.rescues
        prefs.streakRun = state.run
        prefs.streakBest = state.best
        prefs.streakLastDate = state.lastDate
        prefs.streakHistory = streakHistoryText(state.history)
    }

    fun today(nowMs: Long): String = formatter.format(Date(nowMs))

    /** Ngày đang mở bị coi là tắt bảo vệ nếu đang tắt, hoặc trong ngày đã có lần tắt. */
    fun offToday(prefs: Prefs, today: String): Boolean =
        !prefs.protectionEnabled || prefs.protectionOffDay == today

    fun markProtectionOff(prefs: Prefs, nowMs: Long) {
        prefs.protectionOffDay = today(nowMs)
        prefs.protectionOffAtMs = nowMs
    }

    /**
     * Gọi ngay trước khi quỹ xoá số liệu ngày cũ. Trả về mã của ngày vừa chốt
     * ('?' nếu không chốt ngày nào) để nơi gọi gửi tin cho người đồng hành.
     */
    fun closeDay(
        prefs: Prefs,
        closing: String,
        today: String,
        points: Int,
        usedSeconds: Int,
        limitMinutes: Int,
        nowMs: Long,
    ): Char {
        val before = load(prefs)
        val protectionOff = !prefs.protectionEnabled
        val offDay = prefs.protectionOffDay
        // Đang tắt lúc sang ngày mới thì ngày vừa chốt cũng mất, đúng như cam kết khi tắt.
        val closingOff = protectionOff || offDay == closing
        val after = streakCloseGap(before, closing, today, points, closingOff, protectionOff, offDay)
        save(prefs, after)
        prefs.protectionOffDay = if (protectionOff) today else ""
        val code = streakHistoryCode(after.history, closing) ?: return '?'
        Buddy.dayClosed(prefs, closing, code, before.count, after, points, usedSeconds, limitMinutes, nowMs)
        return code
    }

    fun view(prefs: Prefs, points: Int, nowMs: Long, secondsToReset: Int): StreakView {
        val state = load(prefs)
        val today = today(nowMs)
        val off = offToday(prefs, today)
        val achieved = points > 0 && !off
        val count = state.count + if (achieved) 1 else 0
        val run = state.run + if (achieved) 1 else 0
        val date = LocalDate.parse(today)
        val days = (STREAK_WEEK - 1 downTo 0).map { back ->
            val day = date.minusDays(back.toLong())
            val text = day.toString()
            val code = when {
                back == 0 -> if (off) 'X' else if (achieved) 'A' else 'T'
                else -> streakHistoryCode(state.history, text) ?: '-'
            }
            StreakDay(streakDayLabel(day), code)
        }
        val hoursLeft = ((secondsToReset + 3599) / 3600).coerceAtLeast(0)
        val line: String
        val tone: Tone
        when {
            off -> {
                val clock = SimpleDateFormat("HH:mm", Locale.US).format(Date(prefs.protectionOffAtMs))
                line = if (prefs.protectionOffAtMs > 0L) {
                    "Bảo vệ tắt lúc $clock. Ngày cứu không dùng cho ngày này."
                } else {
                    "Bảo vệ đang tắt. Ngày cứu không dùng cho ngày này."
                }
                tone = Tone.DANGER
            }
            achieved -> {
                line = "Hôm nay đã đạt. Chuỗi vẫn tiếp tục."
                tone = Tone.ACCENT
            }
            count == 0 -> {
                line = if (state.best > 0) {
                    "Chuỗi dừng ở ${state.best} ngày. Có điểm học hôm nay là bắt đầu lại."
                } else {
                    "Có điểm học hôm nay là bắt đầu chuỗi."
                }
                tone = Tone.NEUTRAL
            }
            else -> {
                line = "Chưa có điểm học. Còn $hoursLeft giờ để giữ chuỗi."
                tone = Tone.WARN
            }
        }
        return StreakView(count, state.rescues, run, state.best, line, tone, days, achieved, off)
    }

    /** Lời giải thích hiện khi chạm vào thẻ chuỗi. */
    fun rules(): List<String> = listOf(
        "Một ngày đạt khi có điểm học (một phiên tập trung hoặc buổi tập có điểm) và không tắt bảo vệ ngày đó.",
        "Cứ $RESCUE_EVERY ngày đạt liên tiếp được 1 ngày cứu, giữ tối đa $MAX_RESCUES.",
        "Lỡ một ngày thì tự dùng 1 ngày cứu: chuỗi giữ nguyên nhưng không tăng. Hết ngày cứu thì chuỗi về 0.",
        "Ngày đã tắt bảo vệ thì không cứu được, đúng như cam kết khi tắt.",
        "Ngày chốt lúc 0:00. Máy tắt nhiều ngày thì app tính bù từng ngày khi mở lại.",
        "Chuỗi này tính trên điện thoại, không cần ghép nối máy tính.",
    )
}