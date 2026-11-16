package com.cainghien.companion

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView

/** Thẻ chuỗi ngày trong tab Hôm nay: số ngày, ngày cứu, 7 ô ngày gần nhất và mạch ngày đạt. */
internal class StreakCard(context: Context, onOpenRules: () -> Unit) : LinearLayout(context) {
    private val tile = UiTile(context, 36, R.drawable.ic_flame, Tone.ACCENT)
    private val number = Ui.label(context, "", 20f, Ui.TEXT, true)
    private val line = Ui.label(context, "", 12f, Ui.TEXT_2)
    private val rescuePill = UiPill(context)
    private val dots = mutableListOf<TextView>()
    private val labels = mutableListOf<TextView>()
    private val runText = Ui.label(context, "", 11.5f, Ui.TEXT_2)
    private val runBar = UiBar(context, 5)

    init {
        orientation = VERTICAL
        background = Ui.ripple(Ui.rounded(Ui.SURFACE, 16, context, Ui.LINE), 0x14000000)
        elevation = Ui.dp(context, 1).toFloat()
        val pad = Ui.dp(context, 13)
        setPadding(pad, pad, pad, pad)
        layoutParams = Ui.match(context, bottomMarginDp = 11)
        isClickable = true
        isFocusable = true
        setOnClickListener { onOpenRules() }

        val top = LinearLayout(context)
        top.orientation = HORIZONTAL
        top.gravity = Gravity.CENTER_VERTICAL
        top.addView(tile)
        val box = LinearLayout(context)
        box.orientation = VERTICAL
        box.setPadding(Ui.dp(context, 11), 0, Ui.dp(context, 8), 0)
        number.letterSpacing = -0.02f
        box.addView(number)
        line.setPadding(0, Ui.dp(context, 2), 0, 0)
        box.addView(line)
        top.addView(box, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        top.addView(rescuePill)
        addView(top)

        val days = LinearLayout(context)
        days.orientation = HORIZONTAL
        repeat(STREAK_WEEK) {
            val column = LinearLayout(context)
            column.orientation = VERTICAL
            column.gravity = Gravity.CENTER_HORIZONTAL
            val dot = TextView(context)
            dot.textSize = 11f
            dot.typeface = Ui.MEDIUM
            dot.gravity = Gravity.CENTER
            dot.includeFontPadding = false
            column.addView(dot, LinearLayout.LayoutParams(Ui.dp(context, 26), Ui.dp(context, 26)))
            val label = Ui.label(context, "", 11f, Ui.TEXT_2)
            label.gravity = Gravity.CENTER
            label.setPadding(0, Ui.dp(context, 4), 0, 0)
            column.addView(label)
            dots.add(dot)
            labels.add(label)
            days.addView(column, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                if (it > 0) leftMargin = Ui.dp(context, 5)
            })
        }
        addView(days, Ui.match(context, topMarginDp = 12))

        val legend = LinearLayout(context)
        legend.orientation = HORIZONTAL
        val legendItems: List<Triple<String, Int, Int?>> = listOf(
            Triple("đạt", Ui.ACCENT, null),
            Triple("ngày cứu", Ui.WARN_SOFT, Ui.WARN_LINE),
            Triple("lỡ", Ui.RING_TRACK, null),
            Triple("tắt bảo vệ", Ui.DANGER_SOFT, Ui.DANGER_LINE),
        )
        legendItems.forEachIndexed { index, item ->
            val swatch = View(context)
            swatch.background = Ui.rounded(item.second, 3, context, item.third)
            legend.addView(swatch, LinearLayout.LayoutParams(Ui.dp(context, 9), Ui.dp(context, 9)).apply {
                rightMargin = Ui.dp(context, 4)
                gravity = Gravity.CENTER_VERTICAL
            })
            val text = Ui.label(context, item.first, 11f, Ui.TEXT_2)
            legend.addView(text, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                rightMargin = Ui.dp(context, if (index == 3) 0 else 9)
                gravity = Gravity.CENTER_VERTICAL
            })
        }
        addView(legend, Ui.match(context, topMarginDp = 10))

        val divider = View(context)
        divider.setBackgroundColor(Ui.LINE_SOFT)
        addView(divider, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, maxOf(1, Ui.dp(context, 1))).apply {
            topMargin = Ui.dp(context, 12)
        })

        val rescue = LinearLayout(context)
        rescue.orientation = HORIZONTAL
        rescue.gravity = Gravity.CENTER_VERTICAL
        runText.setPadding(0, 0, Ui.dp(context, 8), 0)
        rescue.addView(runText, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        rescue.addView(runBar, LinearLayout.LayoutParams(Ui.dp(context, 74), Ui.dp(context, 5)))
        addView(rescue, Ui.match(context, topMarginDp = 11))
    }

    fun bind(view: StreakView) {
        number.text = if (view.count > 0) "Chuỗi ${view.count} ngày" else "Chuỗi về 0"
        line.text = view.line
        tile.setTone(if (view.off) Tone.DANGER else Tone.ACCENT)
        rescuePill.set(
            if (view.rescues > 0) "${view.rescues} ngày cứu" else "Hết ngày cứu",
            if (view.rescues > 0) Tone.ACCENT else Tone.NEUTRAL,
            showDot = false,
        )
        view.days.forEachIndexed { index, day ->
            val dot = dots[index]
            labels[index].text = day.label
            dot.text = when (day.code) {
                'R' -> "C"
                'X' -> "!"
                else -> ""
            }
            dot.background = when (day.code) {
                'A' -> Ui.rounded(Ui.ACCENT, 9, context)
                'R' -> Ui.rounded(Ui.WARN_SOFT, 9, context, Ui.WARN_LINE)
                'X' -> Ui.rounded(Ui.DANGER_SOFT, 9, context, Ui.DANGER_LINE)
                'M' -> Ui.rounded(Ui.RING_TRACK, 9, context)
                'T' -> Ui.rounded(Ui.SURFACE, 9, context).apply {
                    setStroke(Ui.dp(context, 1), Ui.CHEVRON, Ui.dp(context, 3).toFloat(), Ui.dp(context, 2).toFloat())
                }
                else -> Ui.rounded(Ui.LINE_SOFT, 9, context)
            }
            dot.setTextColor(
                when (day.code) {
                    'A' -> Color.WHITE
                    'R' -> Ui.WARN
                    'X' -> Ui.DANGER
                    else -> Ui.TEXT_3
                }
            )
            dot.contentDescription = "${day.label}: " + when (day.code) {
                'A' -> "đạt"
                'R' -> "dùng ngày cứu"
                'M' -> "lỡ"
                'X' -> "tắt bảo vệ"
                'T' -> "hôm nay, chưa đạt"
                else -> "chưa có dữ liệu"
            }
        }
        val left = if (view.run > 0) "${view.run}/$RESCUE_EVERY ngày đạt liên tiếp" else "Bắt đầu lại từ 0/$RESCUE_EVERY"
        val right = if (view.rescues >= MAX_RESCUES) "đã giữ đủ $MAX_RESCUES" else "đủ $RESCUE_EVERY được +1"
        runText.text = "$left · $right"
        runBar.setProgress(view.run.toFloat() / RESCUE_EVERY, if (view.off) Ui.DANGER else Ui.ACCENT)
        contentDescription = "${number.text}. ${view.line} Còn ${view.rescues} ngày cứu."
    }
}