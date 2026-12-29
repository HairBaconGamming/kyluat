package com.cainghien.companion

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.text.InputFilter
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.Toast
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Xem lộ trình giảm hạn mức mạng xã hội: hôm nay dùng bao nhiêu, các ngày tới còn bao nhiêu,
 * và nhập lại số ban đầu. Nhập lại là nới luật nên phải qua cổng 60 giây (hoặc khi bảo vệ tắt).
 */
class QuotaPlanActivity : Activity() {
    private lateinit var prefs: Prefs
    private lateinit var container: LinearLayout
    private var pendingUnlockAction: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        Ui.chrome(this)
        val page = Ui.screen(this)
        container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        page.addView(container)
        setContentView(Ui.scroll(page))
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    /** Chạy [then] ngay nếu cổng đang mở; nếu không thì mở cổng 60 giây rồi chạy khi qua cổng. */
    private fun requireUnlock(then: () -> Unit) {
        if (prefs.rulesUnlocked(System.currentTimeMillis(), SystemClock.elapsedRealtime())) {
            then()
            return
        }
        pendingUnlockAction = then
        startActivityForResult(
            Intent(this, UnlockActivity::class.java)
                .putExtra(UnlockActivity.EXTRA_PURPOSE, UnlockActivity.PURPOSE_UNLOCK),
            UNLOCK_REQUEST,
        )
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == UNLOCK_REQUEST) {
            val action = pendingUnlockAction
            pendingUnlockAction = null
            render()
            if (resultCode == RESULT_OK) action?.invoke()
        }
    }

    private fun render() {
        container.removeAllViews()
        container.addView(
            Ui.backHeader(this, "Lộ trình mạng xã hội", "Giảm 30 phút mỗi ngày tới 2 giờ/ngày") { finish() }
        )

        val planSet = prefs.quotaPlanSet()
        val today = LocalDate.now()
        val start = prefs.quotaStartMinutes
        val offset = if (planSet) daysBetweenDates(prefs.quotaStartDate, today.toString()) else 0
        val todayLimit = if (planSet) taperedQuotaMinutes(start, offset) else DAILY_QUOTA_MINUTES

        val hero = Ui.hero(this)
        hero.addView(Ui.eyebrow(this, if (planSet) "Hôm nay" else "Chưa nhập thời gian hiện tại"))
        hero.addView(Ui.label(this, quotaMinutesLabel(todayLimit), 32f, Ui.TEXT, true).apply {
            setPadding(0, Ui.dp(this@QuotaPlanActivity, 4), 0, 0)
        })
        val description = if (planSet) {
            val left = daysUntilQuotaFloor(start, offset)
            val head = "Bắt đầu từ ${quotaMinutesLabel(start)} ngày ${prettyDate(prefs.quotaStartDate)} · " +
                "hôm nay là ngày ${offset + 1}."
            if (left > 0) "$head Còn $left ngày nữa tới mức 2 giờ/ngày."
            else "$head Đã ở mức tối thiểu 2 giờ/ngày."
        } else {
            "Bạn đang dùng hạn mức cố định 2 giờ/ngày. Nhập thời gian mạng xã hội bạn đang dùng mỗi ngày " +
                "để bắt đầu lộ trình giảm dần."
        }
        hero.addView(Ui.label(this, description, 12.5f, Ui.TEXT_2).apply {
            setLineSpacing(0f, 1.45f)
            setPadding(0, Ui.dp(this@QuotaPlanActivity, 6), 0, 0)
        })
        container.addView(hero)

        if (planSet) {
            container.addView(Ui.section(this, "Những ngày tới"))
            val group = Ui.group(this)
            quotaSchedule(start, offset, 8).forEachIndexed { index, minutes ->
                val date = today.plusDays(index.toLong())
                val row = Ui.row(
                    this,
                    Ui.tile(this, R.drawable.ic_calendar, if (index == 0) Tone.ACCENT else Tone.NEUTRAL),
                )
                row.title(
                    when (index) {
                        0 -> "Hôm nay"
                        1 -> "Mai"
                        else -> WORKOUT_DAY_NAMES[(date.dayOfWeek.value - 1).coerceIn(0, 6)]
                    }
                )
                row.subtitle(prettyDate(date.toString()))
                row.status(
                    if (minutes <= DAILY_QUOTA_MINUTES) "${quotaMinutesLabel(minutes)} · mức thấp nhất"
                    else quotaMinutesLabel(minutes),
                    if (index == 0) Ui.ACCENT else Ui.TEXT_2,
                )
                group.addView(row)
            }
            container.addView(group)
        }

        container.addView(Ui.section(this, "Số ban đầu"))
        val startCard = Ui.card(this)
        startCard.addView(Ui.eyebrow(this, "Thời gian bạn nhập lúc bắt đầu"))
        startCard.addView(
            Ui.label(
                this,
                if (planSet) "${quotaMinutesLabel(start)} · từ ${prettyDate(prefs.quotaStartDate)}"
                else "Chưa nhập · đang dùng cố định 2 giờ/ngày",
                15f,
                Ui.TEXT,
                true,
            ).apply { setPadding(0, Ui.dp(this@QuotaPlanActivity, 5), 0, 0) }
        )
        val edit = Ui.button(this, if (planSet) "Nhập lại số ban đầu" else "Nhập số hiện tại", Variant.PRIMARY)
        edit.setOnClickListener { requireUnlock { showEditDialog() } }
        startCard.addView(edit, Ui.match(this, topMarginDp = 11))
        container.addView(startCard)

        container.addView(
            Ui.note(
                this,
                "Mỗi ngày qua 0:00 hạn mức giảm 30 phút, kể cả ngày không mở app, cho tới khi còn 2 giờ/ngày thì dừng. " +
                    "Số lẻ giữ nguyên tới ngày cuối rồi xuống đúng 2 giờ (ví dụ 3 giờ 15 phút → 2 giờ 45 phút → 2 giờ 15 phút → 2 giờ). " +
                    "Nhập dưới 2 giờ tính là 2 giờ/ngày. Nhập lại số ban đầu là nới luật nên phải qua cổng 60 giây hoặc khi bảo vệ tắt.",
                R.drawable.ic_info,
            )
        )
    }

    private fun prettyDate(iso: String): String = try {
        LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US))
    } catch (error: Exception) {
        iso
    }

    private fun showEditDialog() {
        if (!prefs.rulesUnlocked(System.currentTimeMillis(), SystemClock.elapsedRealtime())) {
            Toast.makeText(this, "Cần qua cổng 60 giây để nhập lại số ban đầu.", Toast.LENGTH_LONG).show()
            render()
            return
        }
        val initial = if (prefs.quotaStartMinutes > 0) prefs.quotaStartMinutes else DAILY_QUOTA_MINUTES
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.setPadding(Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 20), 0)
        box.addView(Ui.label(this, "Thời gian mạng xã hội bạn đang dùng mỗi ngày", 13f, Ui.TEXT_2))
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.gravity = Gravity.CENTER_VERTICAL
        val hours = Ui.field(this, "Giờ", numeric = true).apply {
            filters = arrayOf(InputFilter.LengthFilter(2))
            setText((initial / 60).toString())
        }
        val minutes = Ui.field(this, "Phút", numeric = true).apply {
            filters = arrayOf(InputFilter.LengthFilter(2))
            setText((initial % 60).toString().padStart(2, '0'))
        }
        row.addView(hours, Ui.weight(this, 1f))
        row.addView(Ui.label(this, "giờ", 13f, Ui.TEXT_2).apply {
            setPadding(Ui.dp(this@QuotaPlanActivity, 7), 0, Ui.dp(this@QuotaPlanActivity, 7), 0)
        })
        row.addView(minutes, Ui.weight(this, 1f))
        row.addView(Ui.label(this, "phút", 13f, Ui.TEXT_2).apply {
            setPadding(Ui.dp(this@QuotaPlanActivity, 7), 0, 0, 0)
        })
        box.addView(row, Ui.match(this, topMarginDp = 9))
        box.addView(
            Ui.label(this, "Nhập dưới 2 giờ tính là 2 giờ/ngày. Lộ trình bắt đầu lại từ hôm nay.", 11.5f, Ui.TEXT_3).apply {
                setPadding(0, Ui.dp(this@QuotaPlanActivity, 8), 0, 0)
            }
        )
        val dialog = AlertDialog.Builder(this)
            .setTitle("Nhập lại số ban đầu")
            .setView(box)
            .setPositiveButton("Lưu", null)
            .setNegativeButton("Huỷ", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                if (!prefs.rulesUnlocked(System.currentTimeMillis(), SystemClock.elapsedRealtime())) {
                    Toast.makeText(
                        this@QuotaPlanActivity,
                        "Đã hết 10 phút mở khoá. Qua cổng 60 giây để nhập lại.",
                        Toast.LENGTH_LONG,
                    ).show()
                    dialog.dismiss()
                    render()
                    return@setOnClickListener
                }
                val h = hours.text?.toString()?.trim()?.toIntOrNull() ?: 0
                val m = minutes.text?.toString()?.trim()?.toIntOrNull() ?: 0
                val total = (h.coerceIn(0, 24) * 60 + m.coerceIn(0, 59)).coerceAtLeast(DAILY_QUOTA_MINUTES)
                prefs.setQuotaPlan(total)
                val days = daysUntilQuotaFloor(total, 0)
                val tail = if (days > 0) " Giảm 30 phút mỗi ngày, còn $days ngày tới 2 giờ/ngày." else ""
                Toast.makeText(
                    this@QuotaPlanActivity,
                    "Đã đặt hạn mức hôm nay ${quotaMinutesLabel(total)}.$tail",
                    Toast.LENGTH_LONG,
                ).show()
                dialog.dismiss()
                render()
            }
        }
        dialog.show()
    }

    companion object {
        private const val UNLOCK_REQUEST = 86
    }
}
