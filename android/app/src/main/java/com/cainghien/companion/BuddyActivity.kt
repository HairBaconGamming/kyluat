package com.cainghien.companion

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.InputFilter
import android.view.Gravity
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Bạn đồng hành: một người bạn tin tưởng nhận tin khi mình nới luật, gãy chuỗi hoặc hết ngày.
 * Tin đi qua kênh ntfy công cộng; app không gửi tên ứng dụng, nội dung hay ảnh màn hình.
 */
class BuddyActivity : Activity() {
    private lateinit var prefs: Prefs
    private lateinit var container: LinearLayout
    private val handler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()
    private val clock = SimpleDateFormat("HH:mm", Locale.US)
    private var mode = MODE_SETUP
    private var destroyed = false
    private var manualShown = false
    private var signature = ""
    private var nameField: EditText? = null

    private val ticker = object : Runnable {
        override fun run() {
            if (destroyed) return
            if (mode == MODE_ACTIVE) flushSoon()
            handler.postDelayed(this, 10_000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        Ui.chrome(this)
        val page = Ui.screen(this)
        container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        page.addView(container)
        setContentView(Ui.scroll(page))
        mode = if (prefs.buddyEnabled || prefs.buddyFarewell) MODE_ACTIVE else MODE_SETUP
        show()
        handler.postDelayed(ticker, 4000)
    }

    override fun onResume() {
        super.onResume()
        flushSoon()
    }

    override fun onDestroy() {
        destroyed = true
        handler.removeCallbacksAndMessages(null)
        executor.shutdownNow()
        super.onDestroy()
    }

    private fun show() {
        container.removeAllViews()
        nameField = null
        when (mode) {
            MODE_SETUP -> buildSetup()
            MODE_INVITE -> buildInvite()
            else -> buildActive()
        }
        signature = activeSignature()
    }

    private fun activeSignature(): String =
        "${prefs.buddyQueue}|${prefs.buddyLog}|${prefs.buddyEnabled}|${prefs.buddyFarewell}"

    private fun flushSoon() {
        executor.execute {
            Buddy.flush(this, prefs)
            Buddy.flushLoosen(prefs)
            handler.post {
                if (!destroyed && mode == MODE_ACTIVE && activeSignature() != signature) show()
            }
        }
    }

    private fun buildSetup() {
        container.addView(Ui.backHeader(this, "Bạn đồng hành", "Một người bạn tin tưởng") { finish() })

        val intro = Ui.card(this)
        intro.addView(Ui.label(this, "Người ấy sẽ biết khi bạn nới luật", 14f, Ui.TEXT, true))
        intro.addView(Ui.label(
            this,
            "Không cần tài khoản, không cần cài Kỷ luật. Chỉ cần app ntfy miễn phí hoặc mở một trang web.",
            12f, Ui.TEXT_3,
        ).apply {
            setPadding(0, Ui.dp(this@BuddyActivity, 6), 0, 0)
            setLineSpacing(0f, 1.3f)
        })
        container.addView(intro)

        if (Buddy.reusing(this)) {
            container.addView(Ui.note(
                this,
                "Đang dùng lại kênh cũ nên người cũ vẫn nhận tin. Muốn đổi hẳn sang người khác: " +
                    "ngừng chia sẻ rồi tạo lời mời mới.",
                R.drawable.ic_info,
                Tone.WARN,
            ).apply { setPadding(0, 0, 0, Ui.dp(this@BuddyActivity, 11)) })
        }

        container.addView(Ui.section(this, "Tên hiện trong tin nhắn"))
        val field = Ui.field(this, "Ví dụ: Minh")
        field.setText(prefs.buddyName)
        field.filters = arrayOf(InputFilter.LengthFilter(24))
        nameField = field
        container.addView(field, Ui.match(this, bottomMarginDp = 11))

        container.addView(Ui.section(this, "Họ sẽ nhận"))
        val events = Ui.group(this)
        events.addView(eventRow(R.drawable.ic_shield_alert, Tone.DANGER, "Khi bạn tắt bảo vệ", "Gửi ngay, kèm giờ tắt"))
        events.addView(eventRow(R.drawable.ic_gear, Tone.WARN, "Khi bạn nới luật", "Tăng quỹ, bỏ chặn app, hạ tỷ lệ điểm, tắt lọc 18+, tắt chặn gỡ"))
        events.addView(eventRow(R.drawable.ic_flame, Tone.WARN, "Khi chuỗi gãy hoặc dùng ngày cứu", "Kèm số ngày cứu còn lại"))
        events.addView(eventRow(R.drawable.ic_clock, Tone.NEUTRAL, "Lúc 21:00 nếu chưa đạt", "Chỉ khi đang có chuỗi để mất và hết ngày cứu"))
        events.addView(eventRow(R.drawable.ic_calendar, Tone.NEUTRAL, "Tổng kết cuối ngày", "Chuỗi, điểm học, phút mạng xã hội đã dùng"))
        container.addView(events)

        container.addView(Ui.section(this, "Không bao giờ gửi"))
        val never = Ui.group(this)
        never.addView(eventRow(R.drawable.ic_block, Tone.NEUTRAL, "Tên app bạn mở", "Chỉ có tổng số phút"))
        never.addView(eventRow(R.drawable.ic_image, Tone.NEUTRAL, "Ảnh màn hình và nội dung bạn xem", "App không lưu cũng không gửi hình ảnh"))
        container.addView(never)

        container.addView(Ui.note(
            this,
            "Tin đi qua ntfy.sh, một dịch vụ công cộng của bên thứ ba. Ai có đường link đều đọc được, " +
                "nên chỉ gửi cho người bạn tin.",
            R.drawable.ic_info,
            Tone.WARN,
        ))
        val next = Ui.button(this, "Tạo lời mời", Variant.PRIMARY, big = true)
        next.setOnClickListener { createInvite() }
        container.addView(next, Ui.match(this, topMarginDp = 10))
    }

    private fun eventRow(icon: Int, tone: Tone, title: String, subtitle: String): UiRow {
        val row = Ui.row(this, Ui.tile(this, icon, tone))
        row.title(title)
        row.subtitle(subtitle)
        return row
    }

    private fun createInvite() {
        val raw = nameField?.text?.toString()?.trim() ?: ""
        if (raw.isEmpty()) {
            Toast.makeText(this, "Nhập tên để người ấy biết tin của ai.", Toast.LENGTH_LONG).show()
            return
        }
        if (!Buddy.start(this, prefs, raw)) {
            Toast.makeText(this, "Không tạo được kênh an toàn trên máy này. Thử lại sau.", Toast.LENGTH_LONG).show()
            return
        }
        mode = MODE_INVITE
        show()
        flushSoon()
    }

    private fun buildInvite() {
        container.addView(Ui.backHeader(this, "Lời mời", "Đưa cho người bạn chọn") {
            mode = MODE_SETUP
            show()
        })
        val topic = Buddy.topic(this)
        if (topic == null) {
            container.addView(Ui.note(this, "Không đọc được kênh. Quay lại và tạo lời mời lần nữa.", R.drawable.ic_info, Tone.WARN))
            return
        }

        val qrCard = Ui.card(this)
        val bitmap = qrBitmap(buddyWebUrl(topic), Ui.dp(this, 176))
        if (bitmap != null) {
            val image = ImageView(this)
            image.setImageBitmap(bitmap)
            image.setBackgroundColor(Color.WHITE)
            image.contentDescription = "Mã QR của lời mời"
            qrCard.addView(image, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { gravity = Gravity.CENTER_HORIZONTAL })
        } else {
            qrCard.addView(Ui.label(this, "Không vẽ được mã QR. Dùng nút gửi link bên dưới.", 12f, Ui.TEXT_3))
        }
        qrCard.addView(Ui.label(this, "Quét bằng app ntfy hoặc mở camera điện thoại", 11.5f, Ui.TEXT_3).apply {
            gravity = Gravity.CENTER
            setPadding(0, Ui.dp(this@BuddyActivity, 9), 0, 0)
        })
        container.addView(qrCard)

        val steps = Ui.card(this)
        steps.addView(Ui.eyebrow(this, "Người ấy làm 3 bước"))
        steps.addView(Ui.label(
            this,
            "1. Cài app ntfy miễn phí, hoặc mở link bằng trình duyệt.\n" +
                "2. Quét mã này. Kênh riêng của hai người mở ra ngay.\n" +
                "3. Bấm chuông để bật thông báo cho kênh đó.",
            12.5f, Ui.TEXT_2,
        ).apply {
            setPadding(0, Ui.dp(this@BuddyActivity, 8), 0, 0)
            setLineSpacing(0f, 1.4f)
        })
        container.addView(steps)

        val share = Ui.button(this, "Gửi link mời", Variant.PRIMARY)
        share.setOnClickListener { shareInvite() }
        container.addView(share, Ui.match(this))

        val test = Ui.button(this, "Gửi tin thử", Variant.GHOST)
        test.setOnClickListener { sendTest() }
        container.addView(test, Ui.match(this, topMarginDp = 7))

        val manual = Ui.button(this, if (manualShown) "Ẩn cách nhập tay" else "Không quét được? Nhập tay", Variant.QUIET)
        manual.setOnClickListener { manualShown = !manualShown; show() }
        container.addView(manual, Ui.match(this, topMarginDp = 7))

        if (manualShown) {
            val box = Ui.card(this)
            box.addView(Ui.label(this, topic, 12f, Ui.TEXT_2).apply {
                typeface = android.graphics.Typeface.MONOSPACE
                setLineSpacing(0f, 1.3f)
            })
            val copy = Ui.button(this, "Chép tên kênh", Variant.GHOST)
            copy.setOnClickListener { copyTopic(topic) }
            box.addView(copy, Ui.match(this, topMarginDp = 9))
            box.addView(Ui.label(
                this,
                "Trong app ntfy, bấm dấu cộng rồi dán tên kênh này.",
                11.5f, Ui.TEXT_3,
            ).apply { setPadding(0, Ui.dp(this@BuddyActivity, 8), 0, 0) })
            container.addView(box, Ui.match(this, topMarginDp = 7))
        }

        val done = Ui.button(this, "Xong, bắt đầu chia sẻ", Variant.PRIMARY, big = true)
        done.setOnClickListener { mode = MODE_ACTIVE; show() }
        container.addView(done, Ui.match(this, topMarginDp = 13))

        container.addView(Ui.note(
            this,
            "Kênh đã mở nên tin bắt đầu đi ngay. Gửi lời mời để người ấy nhận được.",
            R.drawable.ic_info,
        ).apply { setPadding(0, Ui.dp(this@BuddyActivity, 10), 0, 0) })
    }

    private fun buildActive() {
        val pending = Buddy.pendingCount(prefs)
        container.addView(Ui.backHeader(
            this, "Bạn đồng hành",
            if (prefs.buddyFarewell) "Đang gửi tin cuối" else "Đang chia sẻ",
        ) { finish() })

        val status = Ui.group(this)
        val statusRow = Ui.row(this, Ui.tile(this, R.drawable.ic_people, Tone.ACCENT))
        statusRow.title(if (prefs.buddyFarewell) "Đang gửi tin cuối" else "Đang bật")
        statusRow.subtitle("Người ấy thấy tên ${Buddy.displayName(prefs)} trong mỗi tin")
        statusRow.trailing(
            Ui.pill(this, if (pending > 0) "Chờ mạng" else "Đã kết nối", if (pending > 0) Tone.WARN else Tone.ACCENT),
            leftMarginDp = 8,
        )
        status.addView(statusRow)
        container.addView(status)

        if (pending > 0) {
            container.addView(Ui.note(
                this,
                "$pending tin đang chờ. App sẽ gửi lại khi có mạng; tin quá 48 giờ bị bỏ.",
                R.drawable.ic_clock,
                Tone.WARN,
            ).apply { setPadding(0, 0, 0, Ui.dp(this@BuddyActivity, 11)) })
        }

        container.addView(Ui.section(this, "Tin gần đây"))
        val logs = Ui.group(this)
        val waiting = buddyQueueParse(prefs.buddyQueue).reversed()
        val sent = Buddy.log(prefs).reversed()
        waiting.forEach { logs.addView(logRow(clock.format(Date(it.atMs)), it.body, "Đang chờ mạng", true)) }
        sent.forEach { logs.addView(logRow(clock.format(Date(it.atMs)), it.text, "Đã gửi", false)) }
        if (waiting.isEmpty() && sent.isEmpty()) {
            logs.addView(logRow("—", "Chưa có tin nào. Tổng kết đầu tiên đi lúc 0:00.", "", false))
        }
        container.addView(logs)

        container.addView(Ui.section(this, "Gửi khi"))
        val kinds = Ui.group(this)
        kinds.addView(kindRow(R.drawable.ic_shield_alert, Tone.DANGER, "Tắt bảo vệ", "Gửi ngay, không chờ"))
        kinds.addView(kindRow(R.drawable.ic_gear, Tone.WARN, "Nới luật", "Gộp lại khi hết 10 phút mở khoá"))
        kinds.addView(kindRow(R.drawable.ic_flame, Tone.WARN, "Chuỗi gãy hoặc dùng ngày cứu", "Gửi lúc sang ngày mới"))
        kinds.addView(kindRow(R.drawable.ic_calendar, Tone.NEUTRAL, "Tổng kết và nhắc lúc 21:00", "Tin tổng kết để im lặng"))
        container.addView(kinds)

        container.addView(Ui.note(
            this,
            "Không tắt riêng từng loại được. Nhờ vậy người ấy luôn biết khi bạn nới luật.",
            R.drawable.ic_info,
        ))

        val again = Ui.button(this, "Mời lại", Variant.GHOST)
        again.setOnClickListener { mode = MODE_SETUP; show() }
        container.addView(again, Ui.match(this, topMarginDp = 10))

        val test = Ui.button(this, "Gửi tin thử", Variant.GHOST)
        test.setOnClickListener { sendTest() }
        container.addView(test, Ui.match(this, topMarginDp = 7))

        if (!prefs.buddyFarewell) {
            val stop = Ui.button(this, "Ngừng chia sẻ", Variant.DANGER)
            stop.setOnClickListener { confirmStop() }
            container.addView(stop, Ui.match(this, topMarginDp = 7))
        }

        container.addView(Ui.note(
            this,
            "Đường link là chìa khoá. Ai có link đều đọc được tin, nên đừng đăng công khai.",
            R.drawable.ic_info,
            Tone.WARN,
        ).apply { setPadding(0, Ui.dp(this@BuddyActivity, 10), 0, 0) })
    }

    private fun kindRow(icon: Int, tone: Tone, title: String, subtitle: String): UiRow {
        val row = eventRow(icon, tone, title, subtitle)
        row.trailing(Ui.icon(this, R.drawable.ic_check, Ui.ACCENT, 16), leftMarginDp = 8)
        return row
    }

    private fun logRow(time: String, text: String, state: String, waiting: Boolean): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        row.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10))
        row.addView(Ui.label(this, time, 11.5f, Ui.TEXT_3), LinearLayout.LayoutParams(
            Ui.dp(this, 40), ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.addView(Ui.label(this, text, 12.5f, Ui.TEXT_2).apply { setLineSpacing(0f, 1.3f) })
        if (state.isNotEmpty()) {
            box.addView(Ui.label(this, state, 11f, if (waiting) Ui.WARN else Ui.TEXT_3).apply {
                setPadding(0, Ui.dp(this@BuddyActivity, 2), 0, 0)
            })
        }
        row.addView(box, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        return row
    }

    private fun shareInvite() {
        val topic = Buddy.topic(this) ?: return
        val send = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_TEXT, buddyShareText(Buddy.displayName(prefs), topic))
        try {
            startActivity(Intent.createChooser(send, "Gửi lời mời"))
        } catch (error: Exception) {
            Toast.makeText(this, "Máy không mở được bảng chia sẻ.", Toast.LENGTH_LONG).show()
        }
    }

    private fun copyTopic(topic: String) {
        try {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("Kênh Kỷ luật", topic))
            if (Build.VERSION.SDK_INT < 33) {
                Toast.makeText(this, "Đã chép tên kênh.", Toast.LENGTH_SHORT).show()
            }
        } catch (error: Exception) {
            Toast.makeText(this, "Không chép được. Hãy gõ lại tên kênh.", Toast.LENGTH_LONG).show()
        }
    }

    private fun sendTest() {
        Buddy.test(prefs)
        executor.execute {
            val ok = Buddy.flush(this, prefs)
            handler.post {
                if (destroyed) return@post
                show()
                Toast.makeText(
                    this,
                    if (ok) "Đã gửi tin thử." else "Chưa gửi được. Tin sẽ đi khi có mạng.",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    private fun confirmStop() {
        AlertDialog.Builder(this)
            .setTitle("Ngừng chia sẻ?")
            .setMessage(
                "Giống như nới luật, việc này phải qua cổng cam kết 60 giây. Khi xong: " +
                    "người ấy nhận tin cuối, kênh bị xoá khỏi máy và link mời cũ không dùng lại được. " +
                    "Chuỗi ngày và ngày cứu vẫn giữ nguyên."
            )
            .setPositiveButton("Bắt đầu cam kết") { _, _ ->
                if (prefs.rulesUnlocked(System.currentTimeMillis(), SystemClock.elapsedRealtime())) {
                    doStop()
                } else {
                    startActivityForResult(
                        Intent(this, UnlockActivity::class.java)
                            .putExtra(UnlockActivity.EXTRA_PURPOSE, UnlockActivity.PURPOSE_BUDDY),
                        STOP_REQUEST,
                    )
                }
            }
            .setNegativeButton("Để sau", null)
            .show()
    }

    private fun doStop() {
        Toast.makeText(this, "Đang gửi tin cuối…", Toast.LENGTH_SHORT).show()
        executor.execute {
            Buddy.stop(this, prefs)
            handler.post {
                if (destroyed) return@post
                StreakWidget.refresh(this, force = true)
                setResult(RESULT_OK)
                finish()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != STOP_REQUEST) return
        if (resultCode == RESULT_OK) doStop() else show()
    }

    private fun qrBitmap(text: String, size: Int): Bitmap? = try {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8",
        )
        val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size, hints)
        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            for (x in 0 until size) {
                pixels[y * size + x] = if (matrix[x, y]) Color.BLACK else Color.WHITE
            }
        }
        Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    } catch (error: Exception) {
        null
    }

    companion object {
        private const val MODE_SETUP = 0
        private const val MODE_INVITE = 1
        private const val MODE_ACTIVE = 2
        private const val STOP_REQUEST = 71
    }
}