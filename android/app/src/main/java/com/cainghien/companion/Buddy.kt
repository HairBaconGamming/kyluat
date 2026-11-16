package com.cainghien.companion

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal data class BuddyMessage(val title: String, val body: String, val priority: Int, val atMs: Long)

internal data class BuddyLog(val atMs: Long, val text: String)

internal const val BUDDY_QUEUE_MAX = 20
internal const val BUDDY_FLUSH_BATCH = 5
internal const val BUDDY_LOG_MAX = 5
internal const val BUDDY_TTL_MS = 48 * 60 * 60_000L
internal const val BUDDY_LOOSEN_BATCH_MS = 60_000L
internal const val BUDDY_WARN_HOUR = 21
internal const val BUDDY_PRIORITY_HIGH = 4
internal const val BUDDY_PRIORITY_DEFAULT = 3
internal const val BUDDY_PRIORITY_LOW = 2

private const val TOPIC_ALPHABET = "abcdefghijklmnopqrstuvwxyz234567"
private const val TOPIC_LENGTH = 24

/** Tên người dùng nhập chỉ được giữ chữ, số và vài dấu câu; ký tự lạ đổi thành khoảng trắng. */
internal fun buddySafeName(raw: String): String {
    val cleaned = raw.map { if (it.isLetterOrDigit() || it == ' ' || it == '.' || it == '-') it else ' ' }
        .joinToString("")
        .replace(Regex("\\s+"), " ")
        .trim()
        .take(24)
    return cleaned.ifEmpty { "Bạn" }
}

internal fun buddyTopicSuffix(bytes: ByteArray): String =
    bytes.joinToString("") { TOPIC_ALPHABET[(it.toInt() and 0xFF) % TOPIC_ALPHABET.length].toString() }

internal fun buddyQueueText(list: List<BuddyMessage>): String =
    list.joinToString("\n") { "${it.atMs}|${it.priority}|${it.title}|${it.body}" }

internal fun buddyQueueParse(text: String): List<BuddyMessage> =
    text.split('\n').mapNotNull { line ->
        val parts = line.split('|', limit = 4)
        if (parts.size != 4) return@mapNotNull null
        val at = parts[0].toLongOrNull() ?: return@mapNotNull null
        BuddyMessage(parts[2], parts[3], parts[1].toIntOrNull() ?: BUDDY_PRIORITY_DEFAULT, at)
    }

/** Tin quá 48 giờ bị bỏ, hàng đợi chỉ giữ [BUDDY_QUEUE_MAX] tin mới nhất. */
internal fun buddyQueuePrune(list: List<BuddyMessage>, nowMs: Long): List<BuddyMessage> =
    list.filter { nowMs - it.atMs <= BUDDY_TTL_MS }.takeLast(BUDDY_QUEUE_MAX)

internal fun buddyLogText(list: List<BuddyLog>): String =
    list.joinToString("\n") { "${it.atMs}|${it.text}" }

internal fun buddyLogParse(text: String): List<BuddyLog> =
    text.split('\n').mapNotNull { line ->
        val parts = line.split('|', limit = 2)
        if (parts.size != 2) return@mapNotNull null
        val at = parts[0].toLongOrNull() ?: return@mapNotNull null
        BuddyLog(at, parts[1])
    }

/**
 * Các thay đổi nới luật trong cùng một cửa sổ được gộp thành một tin.
 * Mỗi dòng là "khoá:tham số"; riêng bỏ chặn app thì đếm số lần.
 */
internal fun buddyLoosenAdd(lines: List<String>, key: String, arg: String): List<String> {
    val kept = lines.filter { it.substringBefore(':') != key }
    val value = if (key == "unblock") {
        val old = lines.firstOrNull { it.startsWith("unblock:") }?.substringAfter(':')?.toIntOrNull() ?: 0
        (old + 1).toString()
    } else {
        arg
    }
    return (kept + "$key:$value").takeLast(8)
}

internal fun buddyLoosenPhrase(line: String): String {
    val key = line.substringBefore(':')
    val arg = line.substringAfter(':', "")
    return when (key) {
        "quota" -> "quỹ mạng xã hội $arg phút từ ngày mai"
        "unblock" -> "bỏ chặn $arg app"
        "rate" -> "hạ quy đổi điểm $arg"
        "adult" -> "tắt bộ lọc web 18+"
        "visual" -> "tắt lọc ảnh 18+ trên màn hình"
        "guard" -> "tắt chặn gỡ cài đặt"
        else -> ""
    }
}

internal fun buddyLoosenOrder(lines: List<String>): List<String> {
    val order = listOf("quota", "unblock", "rate", "adult", "visual", "guard")
    return order.mapNotNull { key -> lines.firstOrNull { it.substringBefore(':') == key } }
}

internal fun buddySummary(name: String, count: Int, points: Int, used: Int, limit: Int, rescues: Int): String =
    "$name đạt · chuỗi $count ngày · $points điểm học · dùng $used/$limit phút mạng xã hội · còn $rescues ngày cứu."

internal fun buddyRescue(name: String, date: String, count: Int, rescues: Int): String =
    "$name lỡ ngày $date. Dùng 1 ngày cứu, chuỗi giữ ở $count ngày. Còn $rescues ngày cứu."

internal fun buddyBroken(name: String, date: String, countBefore: Int): String =
    "$name lỡ ngày $date và hết ngày cứu. Chuỗi dừng ở $countBefore ngày."

internal fun buddyProtectionOff(name: String, clock: String): String =
    "$name vừa tắt bảo vệ lúc $clock. Hôm nay không còn được bảo vệ."

internal fun buddyWarn(name: String, hoursLeft: Int): String =
    "$name chưa đạt ngày hôm nay. Còn $hoursLeft giờ và 0 ngày cứu."

internal fun buddyLoosenBody(name: String, phrases: List<String>): String =
    "$name vừa nới luật: ${phrases.joinToString("; ")}."

internal fun buddyFarewell(name: String): String =
    "$name đã ngừng chia sẻ với bạn. Kênh này sẽ không còn tin mới."

internal fun buddyInviteBody(name: String): String =
    "$name muốn bạn đồng hành cùng Kỷ luật. Mở kênh này để nhận tin."

internal fun buddyTestBody(name: String): String =
    "Kết nối đã thông. Từ giờ bạn sẽ nhận tin khi $name nới luật và tổng kết mỗi tối."

/** Chỉ nhắc khi thật sự sắp mất chuỗi: đang có chuỗi, chưa đạt, và không còn ngày cứu. */
internal fun buddyShouldWarn(
    enabled: Boolean,
    warnedToday: Boolean,
    achieved: Boolean,
    off: Boolean,
    count: Int,
    rescues: Int,
    hour: Int,
): Boolean = enabled && !warnedToday && !achieved && !off && count > 0 && rescues == 0 && hour >= BUDDY_WARN_HOUR

internal fun buddyWebUrl(topic: String): String = "https://ntfy.sh/$topic"

internal fun buddyAppUrl(topic: String, name: String): String {
    val display = URLEncoder.encode("Kỷ luật của $name", "UTF-8")
    return "ntfy://ntfy.sh/$topic?display=$display"
}

internal fun buddyShareText(name: String, topic: String): String =
    "Kỷ luật của $name muốn bạn đồng hành.\n" +
        "Mở trong app ntfy: ${buddyAppUrl(topic, name)}\n" +
        "Hoặc mở bằng trình duyệt: ${buddyWebUrl(topic)}\n" +
        "Ai có link này đều đọc được tin, nên đừng đăng công khai."

/**
 * Kênh đẩy tin cho một người bạn tin tưởng, đi qua ntfy.sh công cộng.
 * Kênh là một chuỗi ngẫu nhiên giữ trong Android Keystore; hàng đợi và nhật ký nằm trong prefs.
 * Mọi lỗi gửi tin đều bị nuốt: không bao giờ chặn hay làm chậm phần bảo vệ.
 */
internal object Buddy {
    private const val HOST = "https://ntfy.sh/"
    private val clock = SimpleDateFormat("HH:mm", Locale.US)

    fun displayName(prefs: Prefs): String = buddySafeName(prefs.buddyName)

    fun topic(context: Context): String? = try {
        SecureStore(context).loadBuddy()
    } catch (error: Exception) {
        null
    }

    fun newTopic(): String {
        val bytes = ByteArray(TOPIC_LENGTH)
        SecureRandom().nextBytes(bytes)
        return "kyluat-" + buddyTopicSuffix(bytes)
    }

    fun pendingCount(prefs: Prefs): Int = buddyQueueParse(prefs.buddyQueue).size

    fun log(prefs: Prefs): List<BuddyLog> = buddyLogParse(prefs.buddyLog)

    /** Đã có kênh thì dùng lại: mời lại không được âm thầm cắt người đang nhận tin. */
    fun reusing(context: Context): Boolean = topic(context) != null

    fun start(context: Context, prefs: Prefs, rawName: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        val name = buddySafeName(rawName)
        val store = SecureStore(context)
        val existing = try {
            store.loadBuddy()
        } catch (error: Exception) {
            null
        }
        if (existing == null) {
            val saved = try {
                store.saveBuddy(newTopic())
            } catch (error: Exception) {
                false
            }
            if (!saved) return false
        }
        prefs.buddyName = name
        prefs.buddyEnabled = true
        prefs.buddyFarewell = false
        enqueue(prefs, "Lời mời từ $name", buddyInviteBody(name), BUDDY_PRIORITY_DEFAULT, nowMs)
        return true
    }

    /** Ngừng chia sẻ: tin cuối vẫn phải tới nơi nên kênh chỉ bị xoá khi hàng đợi đã cạn. */
    fun stop(context: Context, prefs: Prefs, nowMs: Long = System.currentTimeMillis()) {
        val name = displayName(prefs)
        prefs.buddyEnabled = false
        prefs.buddyFarewell = true
        prefs.buddyLoosen = ""
        prefs.buddyLoosenUntilMs = 0L
        enqueue(prefs, "Đã ngừng chia sẻ", buddyFarewell(name), BUDDY_PRIORITY_DEFAULT, nowMs)
        flush(context, prefs, nowMs)
    }

    fun enqueue(prefs: Prefs, title: String, body: String, priority: Int, nowMs: Long) {
        val queue = buddyQueuePrune(buddyQueueParse(prefs.buddyQueue) + BuddyMessage(title, body, priority, nowMs), nowMs)
        prefs.buddyQueue = buddyQueueText(queue)
    }

    fun protectionOff(prefs: Prefs, nowMs: Long = System.currentTimeMillis()) {
        if (!prefs.buddyEnabled) return
        val name = displayName(prefs)
        enqueue(prefs, "Đã tắt bảo vệ", buddyProtectionOff(name, clock.format(Date(nowMs))), BUDDY_PRIORITY_HIGH, nowMs)
    }

    fun test(prefs: Prefs, nowMs: Long = System.currentTimeMillis()) {
        val name = displayName(prefs)
        enqueue(prefs, "Tin thử", buddyTestBody(name), BUDDY_PRIORITY_DEFAULT, nowMs)
    }

    /** Ghi một thay đổi nới luật; tin chỉ đi khi hết cửa sổ mở khoá hoặc hết 60 giây gộp. */
    fun noteLoosen(prefs: Prefs, key: String, arg: String, nowMs: Long = System.currentTimeMillis()) {
        if (!prefs.buddyEnabled || !prefs.protectionEnabled) return
        val lines = prefs.buddyLoosen.split('\n').filter { it.isNotBlank() }
        prefs.buddyLoosen = buddyLoosenAdd(lines, key, arg).joinToString("\n")
        val windowEnd = prefs.unlockWallMs
        val deadline = if (windowEnd > nowMs) windowEnd else nowMs + BUDDY_LOOSEN_BATCH_MS
        prefs.buddyLoosenUntilMs = maxOf(prefs.buddyLoosenUntilMs, deadline)
    }

    fun flushLoosen(prefs: Prefs, nowMs: Long = System.currentTimeMillis()) {
        val lines = prefs.buddyLoosen.split('\n').filter { it.isNotBlank() }
        if (lines.isEmpty()) {
            prefs.buddyLoosenUntilMs = 0L
            return
        }
        if (!prefs.buddyEnabled) {
            prefs.buddyLoosen = ""
            prefs.buddyLoosenUntilMs = 0L
            return
        }
        if (nowMs < prefs.buddyLoosenUntilMs) return
        val phrases = buddyLoosenOrder(lines).map { buddyLoosenPhrase(it) }.filter { it.isNotEmpty() }
        if (phrases.isNotEmpty()) {
            enqueue(prefs, "Đã nới luật", buddyLoosenBody(displayName(prefs), phrases), BUDDY_PRIORITY_DEFAULT, nowMs)
        }
        prefs.buddyLoosen = ""
        prefs.buddyLoosenUntilMs = 0L
    }

    fun maybeWarn(prefs: Prefs, view: StreakView, today: String, hoursLeft: Int, hour: Int, nowMs: Long) {
        if (!buddyShouldWarn(prefs.buddyEnabled, prefs.buddyWarnDate == today, view.achieved, view.off, view.count, view.rescues, hour)) {
            return
        }
        prefs.buddyWarnDate = today
        enqueue(prefs, "Sắp gãy chuỗi", buddyWarn(displayName(prefs), hoursLeft), BUDDY_PRIORITY_DEFAULT, nowMs)
    }

    /** Một tin cho mỗi ngày vừa chốt; ngày tắt bảo vệ đã có tin riêng lúc tắt nên không gửi lại. */
    fun dayClosed(
        prefs: Prefs,
        date: String,
        code: Char,
        countBefore: Int,
        after: StreakState,
        points: Int,
        usedSeconds: Int,
        limitMinutes: Int,
        nowMs: Long,
    ) {
        if (!prefs.buddyEnabled) return
        val name = displayName(prefs)
        val short = try {
            streakShortDate(date)
        } catch (error: Exception) {
            date
        }
        when (code) {
            'A' -> enqueue(
                prefs, "Tổng kết $short",
                buddySummary(name, after.count, points, usedSeconds / 60, limitMinutes, after.rescues),
                BUDDY_PRIORITY_LOW, nowMs,
            )
            'R' -> enqueue(
                prefs, "Đã dùng ngày cứu",
                buddyRescue(name, short, after.count, after.rescues),
                BUDDY_PRIORITY_LOW, nowMs,
            )
            'M' -> enqueue(
                prefs, "Chuỗi đã gãy",
                buddyBroken(name, short, countBefore),
                BUDDY_PRIORITY_LOW, nowMs,
            )
        }
    }

    /** Gửi lần lượt các tin đang chờ. Gặp lỗi thì dừng, phần còn lại giữ nguyên cho lần sau. */
    fun flush(context: Context, prefs: Prefs, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (!prefs.buddyEnabled && !prefs.buddyFarewell) return false
        val topic = topic(context) ?: return false
        val queue = buddyQueuePrune(buddyQueueParse(prefs.buddyQueue), nowMs)
        if (queue.isEmpty()) {
            prefs.buddyQueue = ""
            if (prefs.buddyFarewell) finishStop(context, prefs)
            return true
        }
        val remaining = ArrayList(queue)
        var log = buddyLogParse(prefs.buddyLog)
        var sent = 0
        while (remaining.isNotEmpty() && sent < BUDDY_FLUSH_BATCH) {
            val message = remaining.first()
            try {
                publish(topic, message.title, message.body, message.priority)
            } catch (error: Exception) {
                break
            }
            remaining.removeAt(0)
            sent += 1
            log = (log + BuddyLog(nowMs, message.body)).takeLast(BUDDY_LOG_MAX)
        }
        prefs.buddyQueue = buddyQueueText(remaining)
        prefs.buddyLog = buddyLogText(log)
        if (remaining.isEmpty() && prefs.buddyFarewell) finishStop(context, prefs)
        return remaining.isEmpty()
    }

    private fun finishStop(context: Context, prefs: Prefs) {
        try {
            SecureStore(context).clearBuddy()
        } catch (error: Exception) {
        }
        prefs.buddyFarewell = false
        prefs.buddyQueue = ""
        prefs.buddyLog = ""
        prefs.buddyWarnDate = ""
    }

    private fun publish(topic: String, title: String, body: String, priority: Int) {
        val payload = JSONObject()
            .put("topic", topic)
            .put("title", title)
            .put("message", body)
            .put("priority", priority)
            .toString()
        val connection = URL(HOST).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 5000
            connection.readTimeout = 6000
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true
            connection.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            if (code !in 200..299) {
                val text = connection.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                throw IllegalStateException("HTTP $code: $text")
            }
        } finally {
            connection.disconnect()
        }
    }
}