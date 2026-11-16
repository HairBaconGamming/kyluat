package com.cainghien.companion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BuddyTest {
    private val now = 1_800_000_000_000L

    @Test
    fun `name keeps letters and spaces but never delimiters or newlines`() {
        assertEquals("Minh", buddySafeName("  Minh  "))
        assertEquals("Nguyễn Văn An", buddySafeName("Nguyễn   Văn\nAn"))
        assertEquals("a b", buddySafeName("a|b"))
        assertEquals("Bạn", buddySafeName("|||\n"))
        assertEquals(24, buddySafeName("a".repeat(60)).length)
    }

    @Test
    fun `topic suffix uses only lowercase letters and safe digits`() {
        val suffix = buddyTopicSuffix(ByteArray(24) { it.toByte() })
        assertEquals(24, suffix.length)
        assertTrue(suffix.all { it in 'a'..'z' || it in '2'..'7' })
        assertEquals(suffix, buddyTopicSuffix(ByteArray(24) { it.toByte() }))
    }

    @Test
    fun `queue round trips through prefs text`() {
        val queue = listOf(
            BuddyMessage("Tổng kết 15/11", "Minh đạt · chuỗi 12 ngày.", BUDDY_PRIORITY_LOW, now),
            BuddyMessage("Đã tắt bảo vệ", "Minh vừa tắt bảo vệ lúc 20:40.", BUDDY_PRIORITY_HIGH, now + 1),
        )
        assertEquals(queue, buddyQueueParse(buddyQueueText(queue)))
    }

    @Test
    fun `queue parse skips broken lines instead of crashing`() {
        val text = "rác\n1|2\n${now}|3|Tiêu đề|Nội dung"
        val parsed = buddyQueueParse(text)
        assertEquals(1, parsed.size)
        assertEquals("Nội dung", parsed.first().body)
        assertEquals(BUDDY_PRIORITY_DEFAULT, buddyQueueParse("${now}|x|T|B").first().priority)
    }

    @Test
    fun `queue drops messages older than 48 hours and caps at twenty`() {
        val old = BuddyMessage("cũ", "tin cũ", 3, now - BUDDY_TTL_MS - 1)
        val fresh = (1..25).map { BuddyMessage("t$it", "tin $it", 3, now - it * 1000L) }
        val pruned = buddyQueuePrune(listOf(old) + fresh, now)
        assertEquals(BUDDY_QUEUE_MAX, pruned.size)
        assertFalse(pruned.any { it.body == "tin cũ" })
        assertEquals("tin 6", pruned.first().body)
    }

    @Test
    fun `log round trips and keeps order`() {
        val log = listOf(BuddyLog(now, "một"), BuddyLog(now + 1, "hai"))
        assertEquals(log, buddyLogParse(buddyLogText(log)))
        assertEquals(emptyList<BuddyLog>(), buddyLogParse(""))
    }

    @Test
    fun `unblocking several apps counts instead of repeating`() {
        var lines = emptyList<String>()
        lines = buddyLoosenAdd(lines, "unblock", "")
        lines = buddyLoosenAdd(lines, "unblock", "")
        lines = buddyLoosenAdd(lines, "unblock", "")
        assertEquals(listOf("unblock:3"), lines)
        assertEquals("bỏ chặn 3 app", buddyLoosenPhrase(lines.first()))
    }

    @Test
    fun `quota and rate keep only the newest value`() {
        var lines = buddyLoosenAdd(emptyList(), "quota", "60 → 90")
        lines = buddyLoosenAdd(lines, "quota", "60 → 120")
        assertEquals(listOf("quota:60 → 120"), lines)
        assertEquals("quỹ mạng xã hội 60 → 120 phút từ ngày mai", buddyLoosenPhrase(lines.first()))
    }

    @Test
    fun `loosen batch renders in a fixed order`() {
        var lines = emptyList<String>()
        lines = buddyLoosenAdd(lines, "guard", "")
        lines = buddyLoosenAdd(lines, "quota", "60 → 90")
        lines = buddyLoosenAdd(lines, "adult", "")
        lines = buddyLoosenAdd(lines, "unblock", "")
        val phrases = buddyLoosenOrder(lines).map { buddyLoosenPhrase(it) }
        assertEquals(
            listOf(
                "quỹ mạng xã hội 60 → 90 phút từ ngày mai",
                "bỏ chặn 1 app",
                "tắt bộ lọc web 18+",
                "tắt chặn gỡ cài đặt",
            ),
            phrases,
        )
        assertEquals(
            "Minh vừa nới luật: ${phrases.joinToString("; ")}.",
            buddyLoosenBody("Minh", phrases),
        )
    }

    @Test
    fun `summary rescue and broken messages carry the numbers the buddy needs`() {
        assertEquals(
            "Minh đạt · chuỗi 12 ngày · 75 điểm học · dùng 38/60 phút mạng xã hội · còn 1 ngày cứu.",
            buddySummary("Minh", 12, 75, 38, 60, 1),
        )
        assertEquals(
            "Minh lỡ ngày 15/11. Dùng 1 ngày cứu, chuỗi giữ ở 11 ngày. Còn 0 ngày cứu.",
            buddyRescue("Minh", "15/11", 11, 0),
        )
        assertEquals(
            "Minh lỡ ngày 15/11 và hết ngày cứu. Chuỗi dừng ở 11 ngày.",
            buddyBroken("Minh", "15/11", 11),
        )
    }

    @Test
    fun `protection off warn and farewell messages read plainly`() {
        assertEquals(
            "Minh vừa tắt bảo vệ lúc 20:40. Hôm nay không còn được bảo vệ.",
            buddyProtectionOff("Minh", "20:40"),
        )
        assertEquals("Minh chưa đạt ngày hôm nay. Còn 3 giờ và 0 ngày cứu.", buddyWarn("Minh", 3))
        assertEquals(
            "Minh đã ngừng chia sẻ với bạn. Kênh này sẽ không còn tin mới.",
            buddyFarewell("Minh"),
        )
    }

    @Test
    fun `warn only fires when a streak is really about to break`() {
        assertTrue(buddyShouldWarn(true, false, false, false, 11, 0, 21))
        assertFalse(buddyShouldWarn(false, false, false, false, 11, 0, 21))
        assertFalse(buddyShouldWarn(true, true, false, false, 11, 0, 21))
        assertFalse(buddyShouldWarn(true, false, true, false, 11, 0, 21))
        assertFalse(buddyShouldWarn(true, false, false, true, 11, 0, 21))
        assertFalse(buddyShouldWarn(true, false, false, false, 0, 0, 21))
        assertFalse(buddyShouldWarn(true, false, false, false, 11, 1, 21))
        assertFalse(buddyShouldWarn(true, false, false, false, 11, 0, 20))
    }

    @Test
    fun `invite carries both the app link and the web link`() {
        val topic = "kyluat-abc234"
        assertEquals("https://ntfy.sh/$topic", buddyWebUrl(topic))
        assertTrue(buddyAppUrl(topic, "Minh").startsWith("ntfy://ntfy.sh/$topic?display="))
        val text = buddyShareText("Minh", topic)
        assertTrue(text.contains(buddyWebUrl(topic)))
        assertTrue(text.contains("ntfy://ntfy.sh/$topic"))
        assertTrue(text.contains("đừng đăng công khai"))
    }
}