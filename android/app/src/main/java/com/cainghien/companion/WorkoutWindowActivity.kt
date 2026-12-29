package com.cainghien.companion

import android.app.Activity
import android.app.TimePickerDialog
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

/**
 * Sửa khung giờ tập theo từng thứ. Đổi khung giờ là nới luật nên chỉ mở được khi bảo vệ tắt
 * hoặc trong 10 phút sau cổng 60 giây; hết 10 phút thì màn tự đóng và mọi thay đổi ngừng lại.
 */
class WorkoutWindowActivity : Activity() {
    private lateinit var prefs: Prefs
    private lateinit var container: LinearLayout
    private lateinit var unlockNote: TextView
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        Ui.chrome(this)
        val page = Ui.screen(this)
        container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        page.addView(container)
        setContentView(Ui.scroll(page))
        if (!canEdit(silent = true)) {
            finish()
            return
        }
        render()
        handler.postDelayed(ticker, 1000)
    }

    private val ticker = object : Runnable {
        override fun run() {
            if (!canEdit(silent = true)) {
                Toast.makeText(
                    this@WorkoutWindowActivity,
                    "Đã hết 10 phút mở khoá. Qua cổng 60 giây để chỉnh khung giờ tiếp.",
                    Toast.LENGTH_LONG,
                ).show()
                finish()
                return
            }
            unlockNote.text = unlockLabel()
            handler.postDelayed(this, 1000)
        }
    }

    private fun canEdit(silent: Boolean = false): Boolean {
        if (prefs.rulesUnlocked(System.currentTimeMillis(), SystemClock.elapsedRealtime())) return true
        if (!silent) {
            Toast.makeText(this, "Cần qua cổng 60 giây để đổi khung giờ.", Toast.LENGTH_LONG).show()
        }
        return false
    }

    private fun unlockLabel(): String = when {
        !prefs.protectionEnabled -> "Bảo vệ đang tắt nên chỉnh khung giờ tự do."
        !prefs.onboardingDone -> "Đang thiết lập lần đầu nên chỉnh khung giờ tự do."
        else -> {
            val left = unlockRemainingSeconds(
                prefs.unlockWallMs,
                prefs.unlockElapsedMs,
                System.currentTimeMillis(),
                SystemClock.elapsedRealtime(),
            )
            "Đang mở khoá · còn ${(left + 59) / 60} phút để chỉnh. Hết giờ màn tự đóng."
        }
    }

    private fun render() {
        container.removeAllViews()
        container.addView(
            Ui.backHeader(this, "Khung giờ tập", "Mỗi thứ một khung giờ · đổi phải qua cổng 60 giây") { finish() }
        )
        unlockNote = Ui.label(this, unlockLabel(), 12f, Ui.TEXT_2)
        unlockNote.setPadding(Ui.dp(this, 2), 0, Ui.dp(this, 2), Ui.dp(this, 10))
        container.addView(unlockNote)

        val windows = prefs.workoutWindows()
        val group = Ui.group(this)
        windows.forEachIndexed { index, window ->
            group.addView(dayBlock(index, window))
        }
        container.addView(group)

        container.addView(
            Ui.note(
                this,
                "Trong khung giờ: chưa tập xong thì chưa vào được mạng xã hội. Chỉ tính buổi tập hoàn thành " +
                    "trong khung giờ, theo cả ba cách: camera đủ 10 điểm, giữ app tập 10 phút liên tục, hoặc chạy hết " +
                    "phiên tập trung từ 25 phút. Ngoài khung giờ: không bắt tập, mạng xã hội vẫn dùng hạn mức mỗi ngày. " +
                    "Ngày tắt: cả ngày không bắt tập. Buổi tập ngoài khung giờ vẫn cộng điểm học.",
                R.drawable.ic_info,
            )
        )
    }

    private fun dayBlock(index: Int, window: WorkoutWindow): View {
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(0, Ui.dp(this, 9), 0, Ui.dp(this, 9))

        val head = LinearLayout(this)
        head.orientation = LinearLayout.HORIZONTAL
        head.gravity = Gravity.CENTER_VERTICAL
        val titles = LinearLayout(this)
        titles.orientation = LinearLayout.VERTICAL
        titles.addView(Ui.label(this, WORKOUT_DAY_NAMES[index], 14f, Ui.TEXT, true))
        titles.addView(
            Ui.label(
                this,
                if (window.enabled) workoutWindowRange(window) else "Không bắt tập",
                12f,
                if (window.enabled) Ui.TEXT_3 else Ui.TEXT_2,
            )
        )
        head.addView(titles, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val toggle = UiToggle(this)
        toggle.setChecked(window.enabled)
        toggle.onChange = { checked -> save(index) { it.copy(enabled = checked) } }
        head.addView(toggle, LinearLayout.LayoutParams(Ui.dp(this, 46), Ui.dp(this, 26)).apply {
            leftMargin = Ui.dp(this@WorkoutWindowActivity, 10)
        })
        box.addView(head)

        if (window.enabled) {
            val times = LinearLayout(this)
            times.orientation = LinearLayout.HORIZONTAL
            times.gravity = Gravity.CENTER_VERTICAL
            times.setPadding(0, Ui.dp(this, 8), 0, 0)
            times.addView(Ui.label(this, "Từ", 12f, Ui.TEXT_3))
            times.addView(
                timeChip(window.startMinute) { pickTime(index, start = true, window = window) },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    leftMargin = Ui.dp(this@WorkoutWindowActivity, 8)
                },
            )
            times.addView(Ui.label(this, "–", 13f, Ui.TEXT_3).apply {
                setPadding(Ui.dp(this@WorkoutWindowActivity, 7), 0, Ui.dp(this@WorkoutWindowActivity, 7), 0)
            })
            times.addView(
                timeChip(window.endMinute) { pickTime(index, start = false, window = window) },
                LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
            )
            box.addView(times)
        }
        return box
    }

    private fun timeChip(minute: Int, onClick: () -> Unit): TextView {
        val chip = Ui.label(this, minuteLabel(minute), 14f, Ui.TEXT, true)
        chip.gravity = Gravity.CENTER
        chip.setPadding(Ui.dp(this, 10), Ui.dp(this, 9), Ui.dp(this, 10), Ui.dp(this, 9))
        chip.background = Ui.ripple(Ui.rounded(Ui.SURFACE_2, 10, this, Ui.LINE), 0x14000000)
        chip.isClickable = true
        chip.isFocusable = true
        chip.setOnClickListener { onClick() }
        return chip
    }

    private fun pickTime(index: Int, start: Boolean, window: WorkoutWindow) {
        val current = if (start) window.startMinute else window.endMinute
        TimePickerDialog(this, { _, hour, minute ->
            val picked = hour * 60 + minute
            if (start) {
                if (picked >= window.endMinute) {
                    Toast.makeText(this, "Giờ bắt đầu phải trước giờ kết thúc.", Toast.LENGTH_SHORT).show()
                    return@TimePickerDialog
                }
                save(index) { it.copy(startMinute = picked) }
            } else {
                if (picked <= window.startMinute) {
                    Toast.makeText(this, "Giờ kết thúc phải sau giờ bắt đầu.", Toast.LENGTH_SHORT).show()
                    return@TimePickerDialog
                }
                save(index) { it.copy(endMinute = picked) }
            }
        }, current / 60, current % 60, true).show()
    }

    private fun save(index: Int, change: (WorkoutWindow) -> WorkoutWindow) {
        if (!canEdit()) {
            render()
            return
        }
        val windows = prefs.workoutWindows().toMutableList()
        val current = windows.getOrNull(index) ?: return
        windows[index] = change(current)
        prefs.saveWorkoutWindows(windows)
        render()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
