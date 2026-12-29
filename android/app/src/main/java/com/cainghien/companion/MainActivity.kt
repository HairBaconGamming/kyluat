package com.cainghien.companion

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.NotificationManager
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.net.Uri
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

internal fun hasManualSession(sessionLabel: String?): Boolean = !sessionLabel.isNullOrBlank()

class MainActivity : Activity() {
    private lateinit var prefs: Prefs
    private lateinit var quota: QuotaManager
    private lateinit var secure: SecureStore
    private val handler = Handler(Looper.getMainLooper())
    private val executor = Executors.newSingleThreadExecutor()
    private val updateExecutor = Executors.newSingleThreadExecutor()

    private lateinit var nav: UiNav
    private val pages = mutableListOf<ScrollView>()
    private var summary: Summary? = null
    private var selectedMinutes = 25
    private var sessionEndElapsed = 0L
    private var sessionTotalSeconds = 0
    private var tickCount = 0

    private lateinit var setupCard: LinearLayout
    private lateinit var setupText: TextView
    private lateinit var setupButton: UiButton
    private lateinit var dateLabel: TextView
    private lateinit var statusPill: UiPill
    private lateinit var heroEyebrow: TextView
    private lateinit var heroTime: TextView
    private lateinit var heroCaption: TextView
    private lateinit var heroRing: RingStack
    private lateinit var idleBox: LinearLayout
    private lateinit var activeBox: LinearLayout
    private lateinit var sessionBar: UiBar
    private lateinit var sessionButtons: LinearLayout
    private lateinit var sessionNote: TextView
    private lateinit var startButton: UiButton
    private lateinit var stopButton: UiButton
    private lateinit var cancelButton: UiButton
    private lateinit var quotaRing: RingStack
    private lateinit var quotaSub: TextView
    private lateinit var quotaPill: UiPill
    private lateinit var quotaBanner: LinearLayout
    private lateinit var quotaBannerIcon: ImageView
    private lateinit var quotaWorkout: TextView
    private lateinit var quotaWorkoutSub: TextView
    private lateinit var quotaWorkoutButton: UiButton
    private lateinit var studyTile: UiStat
    private lateinit var gymTile: UiStat
    private lateinit var streakCard: StreakCard
    private var lastStreakView: StreakView? = null
    private lateinit var studyRow: UiRow
    private lateinit var gymRow: UiRow
    private lateinit var blockRow: UiRow
    private lateinit var protectQuotaRow: UiRow

    private lateinit var protectCount: UiPill
    private lateinit var protectGroup: UiGroup
    private lateinit var adultRow: UiRow
    private lateinit var adultToggle: UiToggle
    private lateinit var visualRow: UiRow
    private lateinit var visualToggle: UiToggle
    private val socialToggles = mutableMapOf<String, UiToggle>()
    private val protectPackages = mutableListOf<String>()
    private var protectSignature = ""

    private lateinit var settingsPill: UiPill
    private lateinit var pcRow: UiRow
    private lateinit var syncRow: UiRow
    private lateinit var buddyRow: UiRow
    private lateinit var overlayRow: UiRow
    private lateinit var accessibilityRow: UiRow
    private lateinit var nudgeRow: UiRow
    private lateinit var nudgeToggle: UiToggle
    private var restrictedCard: View? = null
    private lateinit var notificationRow: UiRow
    private lateinit var gymSettingRow: UiRow
    private lateinit var quotaSettingRow: UiRow
    private lateinit var quotaPlanRow: UiRow
    private lateinit var windowSettingRow: UiRow
    private lateinit var rulesRow: UiRow
    private lateinit var protectionRow: UiRow
    private lateinit var protectionToggle: UiToggle
    private lateinit var guardRow: UiRow
    private lateinit var guardToggle: UiToggle
    private lateinit var autoUpdateRow: UiRow
    private lateinit var autoUpdateToggle: UiToggle
    private lateinit var checkUpdateRow: UiRow
    private lateinit var versionRow: UiRow
    private var updateBusy = false
    private var pendingRelease: UpdateChecker.Release? = null
    private var pendingUnlockAction: (() -> Unit)? = null
    private val offerUpdateRunnable = Runnable { maybeOfferUpdate() }
    private val appVersion: String by lazy {
        try {
            packageManager.getPackageInfo(packageName, 0).versionName ?: "?"
        } catch (error: Exception) {
            "?"
        }
    }
    private val appVersionLabel: String by lazy {
        val code = try {
            val info = packageManager.getPackageInfo(packageName, 0)
            if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
        } catch (error: Exception) {
            0L
        }
        "$appVersion ($code)"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)
        quota = QuotaManager(prefs)
        secure = SecureStore(this)
        Ui.chrome(this)

        val untouched = prefs.looksUntouched() && secure.load() == null
        if (!prefs.onboardingMigrated) {
            // Bản cài đã dùng từ trước 3.9 không bị đẩy vào wizard sau khi cập nhật.
            prefs.onboardingMigrated = true
            if (!untouched) prefs.onboardingDone = true
        }
        val showSetup = !prefs.onboardingDone

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Ui.BG)
        val content = FrameLayout(this)
        root.addView(content, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        pages.add(buildHome())
        pages.add(buildProtect())
        pages.add(buildSettings())
        pages.forEach { content.addView(it) }
        nav = Ui.nav(
            this,
            listOf(
                "Hôm nay" to R.drawable.ic_home,
                "Bảo vệ" to R.drawable.ic_shield,
                "Cài đặt" to R.drawable.ic_gear,
            ),
            0,
        ) { index -> selectTab(index) }
        root.addView(nav, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))
        setContentView(root)
        selectTab(0)

        if (showSetup) {
            startActivity(Intent(this, OnboardingActivity::class.java))
        } else if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 51)
        }
        handler.post(ticker)
        refreshNetwork()
        refreshUpdateRows()
        handler.postDelayed({ showCrashLog() }, 700)
        handler.postDelayed({ maybeCheckUpdate() }, 2500)
    }

    private fun selectTab(index: Int) {
        pages.forEachIndexed { position, page ->
            page.visibility = if (position == index) View.VISIBLE else View.GONE
        }
        nav.highlight(index)
        refreshAll()
    }

    private fun buildHome(): ScrollView {
        val page = Ui.screen(this)
        val head = LinearLayout(this)
        head.orientation = LinearLayout.HORIZONTAL
        head.gravity = Gravity.CENTER_VERTICAL
        head.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 12))
        val titles = LinearLayout(this)
        titles.orientation = LinearLayout.VERTICAL
        dateLabel = Ui.eyebrow(this, todayLabel())
        titles.addView(dateLabel)
        val title = Ui.label(this, "Hôm nay", 23f, Ui.TEXT, true)
        title.letterSpacing = -0.01f
        title.setPadding(0, Ui.dp(this, 3), 0, 0)
        titles.addView(title)
        head.addView(titles, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        statusPill = Ui.pill(this, "Đang kiểm tra…", Tone.NEUTRAL)
        head.addView(statusPill)
        page.addView(head)

        setupCard = LinearLayout(this)
        setupCard.orientation = LinearLayout.VERTICAL
        setupCard.background = Ui.rounded(Ui.WARN_SOFT, 14, this, Ui.WARN_LINE)
        setupCard.setPadding(Ui.dp(this, 13), Ui.dp(this, 12), Ui.dp(this, 13), Ui.dp(this, 12))
        val setupHead = LinearLayout(this)
        setupHead.orientation = LinearLayout.HORIZONTAL
        setupHead.addView(
            Ui.icon(this, R.drawable.ic_shield_alert, Ui.WARN, 18),
            LinearLayout.LayoutParams(Ui.dp(this, 18), Ui.dp(this, 18)).apply {
                rightMargin = Ui.dp(this@MainActivity, 9)
                topMargin = Ui.dp(this@MainActivity, 1)
            }
        )
        setupText = Ui.label(this, "", 13f, Ui.TEXT, true)
        setupHead.addView(setupText, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        setupCard.addView(setupHead)
        setupButton = Ui.button(this, "Hoàn tất thiết lập", Variant.PRIMARY)
        setupButton.setOnClickListener {
            if (prefs.protectionEnabled || permissionsReady()) {
                startActivity(Intent(this, SetupActivity::class.java))
            } else {
                prefs.protectionEnabled = true
                Toast.makeText(this, "Đã bật bảo vệ", Toast.LENGTH_SHORT).show()
                refreshAll()
            }
        }
        setupCard.addView(setupButton, Ui.match(this, topMarginDp = 10))
        page.addView(setupCard, Ui.match(this, bottomMarginDp = 11))

        val hero = Ui.hero(this)
        heroRing = Ui.ringStack(this, 74, 7f)
        heroRing.setValueSize(16f)
        val heroTop = LinearLayout(this)
        heroTop.orientation = LinearLayout.HORIZONTAL
        val heroText = LinearLayout(this)
        heroText.orientation = LinearLayout.VERTICAL
        heroEyebrow = Ui.eyebrow(this, "Tập trung")
        heroText.addView(heroEyebrow)
        heroTime = Ui.label(this, "25:00", 44f, Ui.TEXT, true)
        heroTime.letterSpacing = -0.04f
        heroTime.setPadding(0, Ui.dp(this, 5), 0, 0)
        heroText.addView(heroTime)
        heroCaption = Ui.label(this, "", 12f, Ui.TEXT_3)
        heroCaption.setPadding(0, Ui.dp(this, 4), 0, 0)
        heroText.addView(heroCaption)
        heroTop.addView(heroText, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        heroTop.addView(heroRing)
        heroTop.gravity = Gravity.CENTER_VERTICAL
        hero.addView(heroTop)

        idleBox = LinearLayout(this)
        idleBox.orientation = LinearLayout.VERTICAL
        val segmented = Ui.segmented(this, listOf("25 phút", "45 phút", "60 phút"), 0) { index ->
            selectedMinutes = listOf(25, 45, 60)[index]
            refreshAll()
        }
        idleBox.addView(segmented, Ui.match(this, topMarginDp = 13))
        startButton = Ui.button(this, "Bắt đầu phiên", Variant.PRIMARY, big = true)
        startButton.setOnClickListener { startSession() }
        idleBox.addView(startButton, Ui.match(this, topMarginDp = 10))
        hero.addView(idleBox)

        activeBox = LinearLayout(this)
        activeBox.orientation = LinearLayout.VERTICAL
        activeBox.visibility = View.GONE
        sessionBar = UiBar(this, 6)
        activeBox.addView(sessionBar, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 6)
        ).apply { topMargin = Ui.dp(this@MainActivity, 14) })
        sessionButtons = LinearLayout(this)
        sessionButtons.orientation = LinearLayout.HORIZONTAL
        stopButton = Ui.button(this, "Dừng sớm", Variant.GHOST)
        stopButton.setOnClickListener { sessionAction("stop") }
        cancelButton = Ui.button(this, "Hủy yêu cầu", Variant.QUIET)
        cancelButton.setOnClickListener { sessionAction("cancel_stop") }
        sessionButtons.addView(stopButton, Ui.weight(this, 1f))
        sessionButtons.addView(cancelButton, Ui.weight(this, 1f, leftMarginDp = 8))
        activeBox.addView(sessionButtons, Ui.match(this, topMarginDp = 11))
        sessionNote = Ui.label(this, "Dừng sớm vẫn khóa đến hết thời gian chờ đã cam kết.", 11f, Ui.TEXT_3)
        sessionNote.gravity = Gravity.CENTER
        activeBox.addView(sessionNote, Ui.match(this, topMarginDp = 8))
        hero.addView(activeBox)
        page.addView(hero)

        val quotaCard = Ui.card(this)
        val quotaRow = LinearLayout(this)
        quotaRow.orientation = LinearLayout.HORIZONTAL
        quotaRow.gravity = Gravity.CENTER_VERTICAL
        quotaRing = Ui.ringStack(this, 74, 7f)
        quotaRing.setValueSize(19f)
        quotaRow.addView(quotaRing)
        val quotaText = LinearLayout(this)
        quotaText.orientation = LinearLayout.VERTICAL
        quotaText.setPadding(Ui.dp(this, 13), 0, 0, 0)
        val quotaHead = LinearLayout(this)
        quotaHead.orientation = LinearLayout.HORIZONTAL
        quotaHead.gravity = Gravity.CENTER_VERTICAL
        quotaHead.addView(
            Ui.label(this, "Quỹ mạng xã hội", 14f, Ui.TEXT, true),
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
        )
        quotaPill = Ui.pill(this, "", Tone.WARN)
        quotaHead.addView(quotaPill)
        quotaText.addView(quotaHead)
        quotaSub = Ui.label(this, "", 12f, Ui.TEXT_3)
        quotaSub.setPadding(0, Ui.dp(this, 3), 0, 0)
        quotaText.addView(quotaSub)
        quotaRow.addView(quotaText, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        quotaCard.addView(quotaRow)

        quotaBanner = LinearLayout(this)
        quotaBanner.orientation = LinearLayout.HORIZONTAL
        quotaBanner.gravity = Gravity.CENTER_VERTICAL
        quotaBanner.setPadding(Ui.dp(this, 12), Ui.dp(this, 9), Ui.dp(this, 10), Ui.dp(this, 9))
        quotaBannerIcon = ImageView(this)
        quotaBanner.addView(quotaBannerIcon, LinearLayout.LayoutParams(Ui.dp(this, 20), Ui.dp(this, 20)))
        val bannerText = LinearLayout(this)
        bannerText.orientation = LinearLayout.VERTICAL
        bannerText.setPadding(Ui.dp(this, 10), 0, Ui.dp(this, 8), 0)
        quotaWorkout = Ui.label(this, "", 13f, Ui.WARN, true)
        bannerText.addView(quotaWorkout)
        quotaWorkoutSub = Ui.label(this, "", 11.5f, Ui.TEXT_2)
        quotaWorkoutSub.setPadding(0, Ui.dp(this, 2), 0, 0)
        bannerText.addView(quotaWorkoutSub)
        quotaBanner.addView(bannerText, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        quotaWorkoutButton = Ui.button(this, "Đi tập", Variant.GHOST)
        quotaWorkoutButton.setOnClickListener { startActivity(Intent(this, GymActivity::class.java)) }
        quotaBanner.addView(quotaWorkoutButton)
        quotaCard.addView(quotaBanner, Ui.match(this, topMarginDp = 12))
        page.addView(quotaCard)

        streakCard = StreakCard(this) { showStreakRules() }
        page.addView(streakCard)

        studyTile = Ui.stat(this, "Học hôm nay")
        gymTile = Ui.stat(this, "Gym tuần")
        page.addView(statRow(listOf(studyTile, gymTile)))

        val activity = Ui.group(this)
        studyRow = Ui.row(this, Ui.tile(this, R.drawable.ic_flash, Tone.ACCENT))
        studyRow.title("Điểm học hôm nay")
        studyRow.subtitle("Hoàn thành một phiên tập trung để có điểm")
        studyRow.trailing(Ui.chevron(this))
        studyRow.makeClickable { selectTab(2) }
        activity.addView(studyRow)
        gymRow = Ui.row(this, Ui.tile(this, R.drawable.ic_dumbbell, Tone.NEUTRAL))
        gymRow.title("Buổi tập")
        gymRow.subtitle("Đủ 10 phút liên tục trong app tập")
        gymRow.trailing(Ui.chevron(this))
        gymRow.makeClickable { startActivity(Intent(this, GymActivity::class.java)) }
        activity.addView(gymRow)
        blockRow = Ui.row(this, Ui.tile(this, R.drawable.ic_block, Tone.ACCENT))
        blockRow.title("Đã chặn hôm nay")
        blockRow.subtitle("App và web gây xao nhãng")
        activity.addView(blockRow)
        page.addView(activity)

        page.addView(Ui.note(
            this,
            "Hạn mức mạng xã hội bắt đầu từ thời gian bạn nhập lúc thiết lập, mỗi ngày giảm 30 phút tới khi còn 2 giờ/ngày. " +
                "Mở app là bắt đầu trừ. Trong khung giờ tập (mặc định 17:00–20:00, đổi theo từng thứ ở Cài đặt), " +
                "phải tập xong một buổi (camera đủ 10 điểm, 10 phút trong app tập, hoặc hết một phiên tập trung từ 25 phút) " +
                "mới vào được mạng xã hội; buổi tập ngoài khung giờ chỉ cộng điểm. Ngoài khung giờ, mạng xã hội vẫn dùng hạn mức. " +
                "Điểm học không đổi ra phút. Hạn mức làm mới lúc 0:00; vào Trợ năng hoặc tắt bảo vệ phải qua cổng 60 giây.",
        ))
        return Ui.scroll(page)
    }

    private fun statRow(tiles: List<UiStat>): LinearLayout {
        val row = LinearLayout(this)
        row.orientation = LinearLayout.HORIZONTAL
        tiles.forEachIndexed { index, tile ->
            row.addView(tile, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                if (index > 0) leftMargin = Ui.dp(this@MainActivity, 8)
            })
        }
        val params = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        params.bottomMargin = Ui.dp(this, 11)
        row.layoutParams = params
        return row
    }

    private fun buildProtect(): ScrollView {
        val page = Ui.screen(this)
        val head = LinearLayout(this)
        head.orientation = LinearLayout.HORIZONTAL
        head.gravity = Gravity.CENTER_VERTICAL
        head.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 12))
        val title = Ui.label(this, "Bảo vệ", 23f, Ui.TEXT, true)
        title.letterSpacing = -0.01f
        head.addView(title, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        protectCount = Ui.pill(this, "0 app", Tone.NEUTRAL, dot = false)
        head.addView(protectCount)
        page.addView(head)

        val explainer = Ui.group(this)
        protectQuotaRow = Ui.row(this, Ui.tile(this, R.drawable.ic_shield_check, Tone.ACCENT))
        protectQuotaRow.title("Trong khung giờ, tập xong mới mở mạng xã hội")
        protectQuotaRow.subtitle("Ngoài khung giờ vẫn dùng hạn mức mỗi ngày")
        explainer.addView(protectQuotaRow)
        page.addView(explainer)

        page.addView(Ui.section(this, "Nội dung 18+"))
        val adultGroup = Ui.group(this)
        adultRow = Ui.row(this, Ui.tile(this, R.drawable.ic_shield_alert, Tone.WARN))
        adultRow.title("Chặn trang người lớn")
        adultRow.subtitle("Đang kiểm tra…")
        adultToggle = UiToggle(this)
        adultToggle.onChange = { checked -> setAdultFilter(checked) }
        adultRow.trailing(adultToggle, leftMarginDp = 10)
        adultGroup.addView(adultRow)

        visualRow = Ui.row(this, Ui.tile(this, R.drawable.ic_scan, Tone.ACCENT))
        visualRow.title("Chặn ảnh 18+ trên màn hình")
        visualRow.subtitle("Đang kiểm tra…")
        visualToggle = UiToggle(this)
        visualToggle.onChange = { checked -> setVisualFilter(checked) }
        visualRow.trailing(visualToggle, leftMarginDp = 10)
        adultGroup.addView(visualRow)
        page.addView(adultGroup)
        page.addView(
            Ui.note(
                this,
                "Chặn suốt ngày đêm, không cần giờ tập trung. " +
                    "App nào tự tra DNS riêng thì đi đường khác, ví dụ Chrome bật DoH.",
                R.drawable.ic_info,
            )
        )

        page.addView(Ui.section(this, "App bị chặn"))
        protectGroup = Ui.group(this)
        page.addView(protectGroup)
        rebuildProtectRows()

        val safety = Ui.card(this, padDp = 13)
        safety.addView(
            Ui.note(
                this,
                "Kỷ luật không tự đoán app: bạn chọn cái nào, chặn đúng cái đó. " +
                    "Cuộc gọi, Tin nhắn, màn hình chính và app hệ thống không bao giờ bị chặn; Cài đặt chỉ bị che trang Trợ năng khi bảo vệ đang bật.",
                R.drawable.ic_info,
            )
        )
        page.addView(safety)
        return Ui.scroll(page)
    }

    private fun rebuildProtectRows() {
        protectGroup.removeAllViews()
        socialToggles.clear()
        protectPackages.clear()

        val entries = LinkedHashMap<String, String>()
        Prefs.SOCIAL_LABELS.forEach { (packageName, label) -> entries[packageName] = label }
        prefs.extraPackages.sorted().forEach { packageName ->
            entries[packageName] = Apps.label(this, packageName)
        }

        entries.forEach { (packageName, label) ->
            val custom = !Prefs.SOCIAL_LABELS.containsKey(packageName)
            protectPackages.add(packageName)

            val tile = Ui.tile(this, R.drawable.ic_grid, Tone.NEUTRAL)
            Apps.icon(this, packageName)?.let { tile.setDrawable(it) }
            val row = Ui.row(this, tile)
            row.title(label)
            val installed = Apps.isInstalled(this, packageName)
            row.subtitle(
                when {
                    custom && !installed -> "Đã gỡ cài đặt · chạm dấu × để xóa"
                    custom -> "App bạn tự thêm"
                    installed -> Apps.category(packageName)
                    else -> "Chưa cài trên máy này"
                }
            )
            if (!installed) row.status("—", Ui.TEXT_3)

            if (custom) {
                val remove = FrameLayout(this)
                remove.background = Ui.ripple(Ui.rounded(Color.TRANSPARENT, 8, this), 0x14000000)
                val pad = Ui.dp(this, 7)
                remove.setPadding(pad, pad, pad, pad)
                remove.addView(Ui.icon(this, R.drawable.ic_close, Ui.TEXT_3, 15))
                remove.setOnClickListener {
                    // Bỏ một app khỏi danh sách chặn là nới luật, phải qua cổng 60 giây.
                    requireUnlock {
                        prefs.setExtraPackage(packageName, false)
                        Buddy.noteLoosen(prefs, "unblock", "")
                        Toast.makeText(this, "Đã xóa $label khỏi danh sách", Toast.LENGTH_SHORT).show()
                        rebuildProtectRows()
                        refreshAll()
                    }
                }
                row.trailing(remove, leftMarginDp = 2)
            }

            val toggle = UiToggle(this)
            toggle.setChecked(prefs.socialPackages.contains(packageName))
            toggle.onChange = { checked ->
                if (checked) {
                    prefs.setSocialPackage(packageName, true)
                    refreshAll()
                } else {
                    // Tắt chặn một app là nới luật; giữ công tắc bật cho tới khi qua cổng.
                    if (!prefs.rulesUnlocked(System.currentTimeMillis(), SystemClock.elapsedRealtime())) {
                        toggle.setChecked(true, animate = true)
                    }
                    requireUnlock {
                        prefs.setSocialPackage(packageName, false)
                        Buddy.noteLoosen(prefs, "unblock", "")
                        refreshAll()
                    }
                }
            }
            socialToggles[packageName] = toggle
            row.trailing(toggle, leftMarginDp = if (custom) 6 else 10)
            protectGroup.addView(row)
        }

        val addRow = Ui.row(this, Ui.tile(this, R.drawable.ic_plus, Tone.ACCENT))
        addRow.title("Thêm app khác")
        addRow.subtitle("Tự chọn từ app đã cài trên máy")
        addRow.trailing(Ui.chevron(this))
        addRow.makeClickable { startActivity(Intent(this, BlockPickerActivity::class.java)) }
        protectGroup.addView(addRow)

        protectSignature = signature()
    }

    private fun signature(): String = prefs.extraPackages.toList().sorted().joinToString(",")

    private fun setAdultFilter(checked: Boolean) {
        if (!checked) {
            prefs.adultFilterEnabled = false
            Buddy.noteLoosen(prefs, "adult", "")
            stopService(Intent(this, AdultDnsVpnService::class.java))
            refreshAdult()
            // Nếu onDestroy của service bị kẹt, ép nó tự đóng đường hầm qua ACTION_STOP.
            handler.postDelayed({
                if (!prefs.adultFilterEnabled && Runtime.adultFilter) {
                    try {
                        startService(
                            Intent(this, AdultDnsVpnService::class.java)
                                .setAction(AdultDnsVpnService.ACTION_STOP)
                        )
                    } catch (error: Exception) {
                        Runtime.adultFilter = false
                    }
                }
            }, 1500)
            return
        }
        val consent = try {
            VpnService.prepare(this)
        } catch (error: Exception) {
            null
        }
        if (consent != null) startActivityForResult(consent, ADULT_REQUEST) else startAdultFilter()
    }

    private fun startAdultFilter() {
        prefs.adultFilterEnabled = true
        wakeAdultFilter()
        refreshAdult()
    }

    /** Công tắc bám ý định người dùng; Runtime chỉ dùng để mô tả đường hầm đã mở hay chưa. */
    private fun refreshAdult() {
        // setBlocking(false) cần API 27. Dưới 8.1 thì đường hầm chỉ nhận DNS sẽ thành VPN chiếm
        // toàn bộ traffic, nên ẩn công tắc thay vì để người dùng bấm vào thứ máy không làm được.
        val supported = Build.VERSION.SDK_INT >= 27
        val wanted = prefs.adultFilterEnabled
        adultToggle.visibility = if (supported) View.VISIBLE else View.GONE
        adultToggle.setChecked(supported && wanted)
        adultRow.subtitle(
            when {
                !supported -> "Cần Android 8.1 trở lên để lọc DNS mà không mất mạng"
                wanted && Runtime.adultFilter -> "Đang lọc từng truy vấn DNS của máy"
                wanted -> "Đang khởi động…"
                Runtime.adultFilter -> "Đang tắt…"
                else -> "Tắt · bật để chặn suốt ngày đêm"
            }
        )
        refreshVisual()
    }

    private fun setVisualFilter(checked: Boolean) {
        if (!checked) {
            prefs.visualFilterEnabled = false
            Buddy.noteLoosen(prefs, "visual", "")
            refreshVisual()
            return
        }
        if (Build.VERSION.SDK_INT < 30) {
            visualToggle.setChecked(false)
            return
        }
        if (!accessibilityEnabled()) {
            visualToggle.setChecked(false)
            AlertDialog.Builder(this)
                .setTitle("Cần bật Trợ năng")
                .setMessage(
                    "Android chỉ cho Kỷ luật đọc màn hình khi quyền Trợ năng đang bật. " +
                        "Bật xong, quay lại đây gạt công tắc."
                )
                .setPositiveButton("Mở Cài đặt") { _, _ ->
                    requireUnlock {
                        Apps.openPermissionSettings(this, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                    }
                }
                .setNegativeButton("Để sau", null)
                .show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Chặn ảnh 18+?")
            .setMessage(
                "Kỷ luật sẽ đọc màn hình khoảng 5 giây một lần khi bạn đang ở trình duyệt, " +
                    "YouTube hoặc app mạng xã hội đã chọn, rồi chạy mô hình ngay trên máy. " +
                    "Ảnh chỉ nằm trong bộ nhớ, không lưu, không gửi đi. Khi thấy nội dung 18+, " +
                    "app đưa bạn về màn hình chính.\n\n" +
                    "Có thể nhận nhầm ảnh bơi lội hoặc em bé. Tắt công tắc này bất cứ lúc nào."
            )
            .setPositiveButton("Bật") { _, _ ->
                prefs.visualFilterEnabled = true
                refreshVisual()
            }
            .setNegativeButton("Để sau") { _, _ -> visualToggle.setChecked(false) }
            .setOnCancelListener { visualToggle.setChecked(false) }
            .show()
    }

    private fun refreshVisual() {
        val supported = Build.VERSION.SDK_INT >= 30
        visualRow.visibility = if (supported) View.VISIBLE else View.GONE
        if (!supported) return
        val wanted = prefs.visualFilterEnabled
        val access = accessibilityEnabled()
        visualToggle.setChecked(wanted)
        visualToggle.alpha = if (access) 1f else 0.55f
        visualRow.subtitle(
            when {
                !wanted -> "Tắt · nhận diện ảnh ngay trên máy"
                !access -> "Cần bật Trợ năng để đọc màn hình"
                else -> "Đang quét trình duyệt và app mạng xã hội"
            }
        )
    }

    private fun buildSettings(): ScrollView {
        val page = Ui.screen(this)
        val head = LinearLayout(this)
        head.orientation = LinearLayout.HORIZONTAL
        head.gravity = Gravity.CENTER_VERTICAL
        head.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 12))
        val title = Ui.label(this, "Cài đặt", 23f, Ui.TEXT, true)
        title.letterSpacing = -0.01f
        head.addView(title, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        settingsPill = Ui.pill(this, "Đang kiểm tra…", Tone.NEUTRAL, dot = false)
        head.addView(settingsPill)
        page.addView(head)

        page.addView(Ui.section(this, "Kết nối"))
        val connection = Ui.group(this)
        pcRow = Ui.row(this, Ui.tile(this, R.drawable.ic_desktop, Tone.ACCENT))
        pcRow.title("Máy tính")
        pcRow.subtitle("Chưa kết nối")
        pcRow.trailing(Ui.chevron(this))
        pcRow.makeClickable { startActivity(Intent(this, SetupActivity::class.java)) }
        connection.addView(pcRow)
        syncRow = Ui.row(this, Ui.tile(this, R.drawable.ic_refresh, Tone.NEUTRAL))
        syncRow.title("Đồng bộ")
        syncRow.subtitle("Chưa có dữ liệu")
        connection.addView(syncRow)
        page.addView(connection)

        page.addView(Ui.section(this, "Bạn đồng hành"))
        val buddyGroup = Ui.group(this)
        buddyRow = Ui.row(this, Ui.tile(this, R.drawable.ic_people, Tone.ACCENT))
        buddyRow.title("Chia sẻ tiến độ")
        buddyRow.subtitle("Chưa chọn ai")
        buddyRow.trailing(Ui.chevron(this))
        buddyRow.makeClickable { startActivity(Intent(this, BuddyActivity::class.java)) }
        buddyGroup.addView(buddyRow)
        page.addView(buddyGroup)

        page.addView(Ui.section(this, "Quyền"))
        val permissions = Ui.group(this)
        overlayRow = Ui.row(this, Ui.tile(this, R.drawable.ic_layers, Tone.ACCENT))
        overlayRow.title("Hiển thị trên ứng dụng khác")
        overlayRow.subtitle("Để phủ màn hình cảnh báo")
        overlayRow.trailing(Ui.chevron(this))
        overlayRow.makeClickable {
            Apps.openPermissionSettings(
                this,
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")),
            )
        }
        permissions.addView(overlayRow)
        accessibilityRow = Ui.row(this, Ui.tile(this, R.drawable.ic_accessibility, Tone.ACCENT))
        accessibilityRow.title("Trợ năng")
        accessibilityRow.subtitle("Đọc tên app đang mở · vào phải qua cổng 60 giây")
        accessibilityRow.trailing(Ui.chevron(this))
        accessibilityRow.makeClickable {
            requireUnlock {
                Apps.openPermissionSettings(this, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        permissions.addView(accessibilityRow)
        nudgeRow = Ui.row(this, Ui.tile(this, R.drawable.ic_power, Tone.NEUTRAL))
        nudgeRow.title("Tự mở khi mở khoá máy")
        nudgeRow.subtitle("Chỉ khi bảo vệ bật mà Trợ năng tắt")
        nudgeToggle = UiToggle(this)
        nudgeToggle.onChange = { checked ->
            prefs.unlockNudge = checked
            NudgeService.sync(
                this,
                nudgeNeeded(checked, prefs.protectionEnabled, accessibilityEnabled(), prefs.onboardingDone),
            )
            refreshAll()
        }
        nudgeRow.trailing(nudgeToggle, leftMarginDp = 10)
        nudgeRow.makeClickable { nudgeToggle.setChecked(!nudgeToggle.checked, notify = true) }
        permissions.addView(nudgeRow)
        notificationRow = Ui.row(this, Ui.tile(this, R.drawable.ic_bell, Tone.NEUTRAL))
        notificationRow.title("Thông báo")
        notificationRow.subtitle("Đồng hồ buổi tập")
        notificationRow.trailing(Ui.chevron(this))
        notificationRow.makeClickable {
            if (Build.VERSION.SDK_INT >= 33) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 51)
            } else {
                startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                )
            }
        }
        permissions.addView(notificationRow)
        page.addView(permissions)
        page.addView(Ui.note(
            this,
            "Tự mở khi mở khoá máy cần một thông báo nền \"Trợ năng đang tắt\" để app còn biết lúc bạn mở máy. " +
                "Bật lại Trợ năng hoặc gạt công tắc là thông báo mất. Không mở đè cuộc gọi, không mở khi máy còn khoá, " +
                "và để bạn yên 5 phút sau khi bấm sang màn hình Cài đặt. Khởi động lại máy thì nhắc chạy lại " +
                "từ lần mở Kỷ luật kế tiếp.",
            R.drawable.ic_info,
        ))

        val restricted = Ui.restrictedCard(this) { Apps.openAppInfo(this) }
        restricted.visibility = View.GONE
        restrictedCard = restricted
        page.addView(restricted)

        page.addView(Ui.section(this, "Mục tiêu"))
        val goals = Ui.group(this)
        quotaSettingRow = Ui.row(this, Ui.tile(this, R.drawable.ic_clock, Tone.ACCENT))
        quotaSettingRow.title("Hạn mức hôm nay")
        quotaSettingRow.subtitle("120 phút mỗi ngày · cố định")
        quotaSettingRow.status("Cố định", Ui.TEXT_3)
        goals.addView(quotaSettingRow)
        quotaPlanRow = Ui.row(this, Ui.tile(this, R.drawable.ic_flame, Tone.WARN))
        quotaPlanRow.title("Lộ trình mạng xã hội")
        quotaPlanRow.subtitle("Nhập thời gian hiện tại để giảm dần")
        quotaPlanRow.status("Xem", Ui.TEXT_3)
        quotaPlanRow.trailing(Ui.chevron(this))
        quotaPlanRow.makeClickable { startActivity(Intent(this, QuotaPlanActivity::class.java)) }
        goals.addView(quotaPlanRow)
        windowSettingRow = Ui.row(this, Ui.tile(this, R.drawable.ic_calendar, Tone.NEUTRAL))
        windowSettingRow.title("Khung giờ tập")
        windowSettingRow.subtitle("Mỗi thứ một khung giờ")
        windowSettingRow.status("Đổi", Ui.TEXT_3)
        windowSettingRow.trailing(Ui.chevron(this))
        windowSettingRow.makeClickable {
            requireUnlock { startActivity(Intent(this, WorkoutWindowActivity::class.java)) }
        }
        goals.addView(windowSettingRow)
        gymSettingRow = Ui.row(this, Ui.tile(this, R.drawable.ic_dumbbell, Tone.NEUTRAL))
        gymSettingRow.title("App tập gym")
        gymSettingRow.subtitle(Apps.label(this, prefs.gymPackage))
        gymSettingRow.status("Đổi", Ui.TEXT_3)
        gymSettingRow.trailing(Ui.chevron(this))
        gymSettingRow.makeClickable { startActivity(Intent(this, GymPickerActivity::class.java)) }
        goals.addView(gymSettingRow)
        page.addView(goals)

        page.addView(Ui.section(this, "Điểm học"))
        val studyGroup = Ui.group(this)
        val studyInfoRow = Ui.row(this, Ui.tile(this, R.drawable.ic_flash, Tone.ACCENT))
        studyInfoRow.title("Điểm không đổi ra phút mạng xã hội")
        studyInfoRow.subtitle("Vẫn cộng điểm để tính chuỗi ngày và thống kê")
        studyGroup.addView(studyInfoRow)
        page.addView(studyGroup)
        page.addView(Ui.note(
            this,
            "Phiên tập trung 25/45/60 phút = 25/50/70 điểm học, cộng cả phiên chạy trên máy tính. " +
                "Buổi tập 10/20/30/45/60 phút liên tục = 20/40/50/70/100 điểm. " +
                "Camera: 3 chống đẩy = 1 điểm, 5 squat = 1 điểm, 10 giây plank = 1 điểm. " +
                "Dừng phiên tập trung giữa chừng thì không có điểm; điểm về 0 lúc 0:00 và không cộng thêm phút mạng xã hội.",
            R.drawable.ic_info,
        ))

        page.addView(Ui.section(this, "An toàn"))
        val safety = Ui.group(this)
        rulesRow = Ui.row(this, Ui.tile(this, R.drawable.ic_gear, Tone.WARN))
        rulesRow.title("Chỉnh luật")
        rulesRow.subtitle("Một lần cam kết 60 giây mở khoá mọi chỉnh sửa nới luật")
        rulesRow.trailing(Ui.chevron(this))
        rulesRow.makeClickable { onRulesRow() }
        safety.addView(rulesRow)
        protectionRow = Ui.row(this, Ui.tile(this, R.drawable.ic_power, Tone.WARN))
        protectionRow.title("Bảo vệ")
        protectionRow.subtitle("Đang chặn app trong danh sách · tắt phải xác nhận 3 bước")
        protectionToggle = UiToggle(this)
        protectionToggle.onChange = { checked -> onProtectionToggle(checked) }
        protectionRow.trailing(protectionToggle, leftMarginDp = 10)
        protectionRow.makeClickable { protectionToggle.setChecked(!protectionToggle.checked, notify = true) }
        safety.addView(protectionRow)
        guardRow = Ui.row(this, Ui.tile(this, R.drawable.ic_shield_alert, Tone.WARN))
        guardRow.title("Chặn gỡ cài đặt")
        guardRow.subtitle("Tắt · thêm bước xác nhận khi gỡ app")
        guardToggle = UiToggle(this)
        guardToggle.onChange = { checked -> onUninstallGuard(checked) }
        guardRow.trailing(guardToggle, leftMarginDp = 10)
        safety.addView(guardRow)
        val setupRow = Ui.row(this, Ui.tile(this, R.drawable.ic_grid, Tone.NEUTRAL))
        setupRow.title("Chạy lại thiết lập")
        setupRow.subtitle("Xem lại quyền, app chặn, luật tập và ghép nối")
        setupRow.trailing(Ui.chevron(this))
        setupRow.makeClickable { startActivity(Intent(this, OnboardingActivity::class.java)) }
        safety.addView(setupRow)
        page.addView(safety)

        page.addView(Ui.section(this, "Cập nhật"))
        val updates = Ui.group(this)
        autoUpdateRow = Ui.row(this, Ui.tile(this, R.drawable.ic_refresh, Tone.ACCENT))
        autoUpdateRow.title("Tự kiểm tra bản mới")
        autoUpdateRow.subtitle("Hỏi GitHub 12 giờ một lần")
        autoUpdateToggle = UiToggle(this)
        autoUpdateToggle.onChange = { checked ->
            prefs.autoUpdate = checked
            refreshUpdateRows()
            if (checked) checkUpdate(manual = false)
        }
        autoUpdateRow.trailing(autoUpdateToggle, leftMarginDp = 10)
        updates.addView(autoUpdateRow)
        checkUpdateRow = Ui.row(this, Ui.tile(this, R.drawable.ic_search, Tone.NEUTRAL))
        checkUpdateRow.title("Kiểm tra ngay")
        checkUpdateRow.subtitle("Chưa kiểm tra lần nào")
        checkUpdateRow.trailing(Ui.chevron(this))
        checkUpdateRow.makeClickable {
            if (prefs.updateAvailableVersion.isNotBlank()) maybeOfferUpdate() else checkUpdate(manual = true)
        }
        updates.addView(checkUpdateRow)
        page.addView(updates)

        page.addView(Ui.section(this, "Thông tin app"))
        val about = Ui.group(this)
        versionRow = Ui.row(this, Ui.tile(this, R.drawable.ic_shield, Tone.ACCENT))
        versionRow.title("Kỷ luật")
        versionRow.subtitle("Máy chặn xao nhãng, chạy hoàn toàn trên máy bạn")
        about.addView(versionRow)
        val sourceRow = Ui.row(this, Ui.tile(this, R.drawable.ic_grid, Tone.NEUTRAL))
        sourceRow.title("Mã nguồn")
        sourceRow.subtitle("github.com/HairBaconGamming/kyluat")
        sourceRow.trailing(Ui.chevron(this))
        sourceRow.makeClickable { openUrl("https://github.com/HairBaconGamming/kyluat") }
        about.addView(sourceRow)
        val siteRow = Ui.row(this, Ui.tile(this, R.drawable.ic_desktop, Tone.NEUTRAL))
        siteRow.title("Hướng dẫn và tải về")
        siteRow.subtitle("kyluat.vercel.app")
        siteRow.trailing(Ui.chevron(this))
        siteRow.makeClickable { openUrl("https://kyluat.vercel.app") }
        about.addView(siteRow)
        page.addView(about)

        page.addView(
            Ui.note(
                this,
                "Mã kết nối được mã hoá trong Android Keystore, chỉ dùng trong mạng nội bộ. " +
                    "Kỷ luật không đọc nội dung app khác; chỉ đọc chữ trên màn hình Cài đặt để chặn trang Trợ năng khi bảo vệ đang bật.",
                R.drawable.ic_info,
            )
        )
        page.addView(
            Ui.note(
                this,
                "Dự án cá nhân, không bán, không bảo hành. Bản mới chỉ được cài khi bạn bấm qua trình cài đặt của Android.",
                R.drawable.ic_info,
            )
        )
        return Ui.scroll(page)
    }

    private fun todayLabel(): String {
        val calendar = java.util.Calendar.getInstance()
        val weekdays = arrayOf("Chủ nhật", "Thứ hai", "Thứ ba", "Thứ tư", "Thứ năm", "Thứ sáu", "Thứ bảy")
        val format = SimpleDateFormat("dd/MM", Locale.US)
        return "${weekdays[calendar.get(java.util.Calendar.DAY_OF_WEEK) - 1]} · ${format.format(Date(calendar.timeInMillis))}"
    }

    private val ticker = object : Runnable {
        override fun run() {
            refreshAll()
            tickCount += 1
            if (tickCount % 15 == 0) refreshNetwork()
            handler.postDelayed(this, 1000)
        }
    }

    private fun sessionRemainingSeconds(): Int {
        if (sessionEndElapsed == 0L) return (summary?.sessionRemaining ?: 0) * 60
        return ((sessionEndElapsed - SystemClock.elapsedRealtime()) / 1000).toInt().coerceAtLeast(0)
    }

    private fun isLocalFocusActive(): Boolean = localFocusActive(
        prefs.localFocusEndMs,
        prefs.localFocusStopAfterMs,
        System.currentTimeMillis(),
    )

    private fun manualRemainingSeconds(): Int = if (isLocalFocusActive()) {
        localFocusRemainingSeconds(
            prefs.localFocusEndMs,
            prefs.localFocusStopAfterMs,
            System.currentTimeMillis(),
        )
    } else {
        sessionRemainingSeconds()
    }

    private fun updateRuntimeFocus() {
        val local = isLocalFocusActive()
        if (local && !Runtime.remoteManualFocus) {
            Runtime.focusText = localFocusText(
                prefs.localFocusEndMs,
                prefs.localFocusStopAfterMs,
                System.currentTimeMillis(),
            )
        }
        Runtime.focusActive = manualFocusActive(prefs.protectionEnabled, Runtime.remoteManualFocus, local)
    }

    private fun maybeExpireLocalFocus() {
        // Phiên chạy hết giờ thì cộng điểm học và mở khoá mạng xã hội cho hôm nay.
        val now = System.currentTimeMillis()
        val wasDone = quota.workoutDone(now)
        val points = settleLocalFocus(prefs, quota, now)
        if (points > 0) {
            val unlocked = !wasDone && quota.workoutDone(now)
            val tail = if (unlocked) " · đã mở khoá mạng xã hội hôm nay" else ""
            Toast.makeText(this, "Xong phiên tập trung · +$points điểm học$tail", Toast.LENGTH_LONG).show()
        }
    }

    private fun refreshAll() {
        quota.resetIfNeeded()
        refreshAdult()
        maybeExpireLocalFocus()
        updateRuntimeFocus()
        val paired = secure.load() != null
        val overlay = Settings.canDrawOverlays(this)
        val accessibility = accessibilityEnabled()
        val notifications = notificationsEnabled()
        val ready = listOf(overlay, accessibility).count { it }
        val remaining = quota.remainingSeconds()
        val protectionOn = prefs.protectionEnabled

        setupCard.visibility = if (ready == 2 && protectionOn) View.GONE else View.VISIBLE
        setupButton.text = if (!protectionOn && ready == 2) "Bật bảo vệ" else "Hoàn tất thiết lập"
        setupText.text = when {
            !protectionOn -> "Bảo vệ đang tắt — bật lại để tiếp tục giữ cam kết."
            !overlay -> "Cần quyền Hiển thị trên ứng dụng khác để phủ cảnh báo."
            else -> "Cần bật Trợ năng để nhận biết ứng dụng đang mở."
        }

        val localSessionActive = protectionOn && isLocalFocusActive()
        val remoteSessionActive = protectionOn && hasManualSession(summary?.sessionLabel)
        val focusActive = localSessionActive || remoteSessionActive
        val scheduled = summary?.scheduledActive == true
        if (focusActive) {
            idleBox.visibility = View.GONE
            activeBox.visibility = View.VISIBLE
            val left = manualRemainingSeconds()
            heroEyebrow.text = "Đang tập trung"
            heroTime.text = Ui.clockText(left)
            heroCaption.text = if (localSessionActive) {
                localFocusText(
                    prefs.localFocusEndMs,
                    prefs.localFocusStopAfterMs,
                    System.currentTimeMillis(),
                ).ifBlank { Runtime.focusText.ifBlank { "Phiên đang chạy trên điện thoại." } }
            } else {
                summary?.let {
                    listOf(it.sessionLabel ?: it.focusLabel, it.focusDetail)
                        .filter { part -> part.isNotBlank() }
                        .distinct()
                        .joinToString(" · ")
                }?.ifBlank { Runtime.focusText } ?: Runtime.focusText.ifBlank { "Phiên đang chạy trên máy tính." }
            }
            val total = if (localSessionActive) {
                prefs.localFocusTotalSeconds.coerceAtLeast(1)
            } else {
                if (sessionTotalSeconds > 0) sessionTotalSeconds else (left + 1)
            }
            sessionBar.setProgress(1f - (left.toFloat() / total), Ui.ACCENT)
            sessionBar.visibility = View.VISIBLE
            sessionButtons.visibility = View.VISIBLE
            sessionNote.text = if (localSessionActive) {
                "Dừng sớm không mở khóa ngay; bạn vẫn phải chờ hết hạn dừng đã hẹn."
            } else {
                "Dừng sớm không mở khóa ngay; bạn vẫn phải chờ như đã cam kết."
            }
        } else {
            heroEyebrow.text = "Tập trung"
            heroTime.text = Ui.clockText(selectedMinutes * 60)
            heroCaption.text = if (scheduled) {
                val detail = listOf(summary?.focusLabel, summary?.focusDetail)
                    .filterNotNull()
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                if (detail.isBlank()) {
                    "Đang trong khung giờ trên máy tính · điện thoại không bị khoá"
                } else {
                    "$detail · lịch máy tính, điện thoại không bị khoá"
                }
            } else if (paired) {
                "Khóa app và web gây xao nhãng trên cả hai thiết bị"
            } else {
                "Bắt đầu phiên trực tiếp trên điện thoại, không cần máy tính"
            }
            idleBox.visibility = View.VISIBLE
            activeBox.visibility = View.GONE
            startButton.isEnabled = protectionOn && overlay && accessibility
        }

        val studyDone = summary?.studyToday ?: 0
        val studyGoal = (summary?.studyGoal ?: 0).coerceAtLeast(1)
        heroRing.value.text = "$studyDone′"
        heroRing.caption.text = "phút học"
        heroRing.setProgress(studyDone.toFloat() / studyGoal)

        val total = quota.totalLimitSeconds()
        val nowMs = System.currentTimeMillis()
        val workoutDone = quota.workoutDone()
        val window = quota.windowToday()
        val minuteNow = minuteOfDay(java.util.Calendar.getInstance())
        val required = inWorkoutWindow(window, minuteNow)
        val exhausted = remaining <= 0
        quotaRing.value.text = "${(remaining + 59) / 60}"
        quotaRing.caption.text = "phút còn"
        quotaRing.setProgress(if (total > 0) remaining.toFloat() / total else 0f)
        quotaRing.setArcColor(
            when {
                exhausted -> Ui.DANGER
                required && !workoutDone -> Ui.WARN
                remaining < 15 * 60 -> Ui.WARN
                else -> Ui.ACCENT
            }
        )
        quotaPill.set(
            when {
                exhausted -> "Hết giờ"
                required && !workoutDone -> "Chưa tập"
                workoutDone -> "Đã mở"
                else -> if (window.enabled) "Ngoài giờ" else "Không bắt tập"
            },
            when {
                exhausted -> Tone.DANGER
                required && !workoutDone -> Tone.WARN
                workoutDone -> Tone.ACCENT
                else -> Tone.NEUTRAL
            },
        )
        val limitMin = quota.limitMinutes(nowMs)
        val limitLabel = quotaMinutesLabel(limitMin)
        quotaSub.text = when {
            exhausted -> "Hết hạn mức hôm nay ($limitLabel) · làm mới lúc 0:00"
            required && !workoutDone -> "Khung giờ tới ${minuteLabel(window.endMinute)} · hạn mức $limitLabel/ngày"
            workoutDone -> "Còn ${(remaining + 59) / 60} phút · làm mới lúc 0:00"
            else -> "${workoutWindowStatus(window, minuteNow)} · hạn mức $limitLabel/ngày"
        }
        val bannerTone = when {
            exhausted -> Tone.DANGER
            required && !workoutDone -> Tone.WARN
            workoutDone -> Tone.ACCENT
            else -> Tone.NEUTRAL
        }
        val bannerColors = Ui.toneColors(bannerTone)
        quotaBanner.background = Ui.rounded(bannerColors.first, 12, this, bannerColors.second)
        quotaBannerIcon.setImageResource(if (workoutDone) R.drawable.ic_shield_check else R.drawable.ic_dumbbell)
        quotaBannerIcon.imageTintList = ColorStateList.valueOf(bannerColors.third)
        quotaWorkout.text = when {
            exhausted -> "Đã dùng hết hạn mức"
            required && !workoutDone -> "Chưa tập trong khung giờ"
            workoutDone -> "Đã tập hôm nay"
            !window.enabled -> "Hôm nay không bắt tập"
            minuteNow < window.startMinute -> "Chưa tới khung giờ tập"
            else -> "Ngoài khung giờ tập"
        }
        quotaWorkout.setTextColor(bannerColors.third)
        quotaWorkoutSub.text = when {
            exhausted -> "Quay lại lúc 0:00 · ngày mai ${quotaMinutesLabel(quota.nextDayLimitMinutes(nowMs))}."
            required && !workoutDone -> "Tập xong trước ${minuteLabel(window.endMinute)} để mở khoá mạng xã hội."
            workoutDone -> "Mạng xã hội đã mở khoá tới 0:00."
            !window.enabled -> "Mạng xã hội vẫn dùng hạn mức $limitLabel/ngày."
            minuteNow < window.startMinute -> "Khung giờ hôm nay ${workoutWindowRange(window)} · ngoài khung giờ vẫn tính hạn mức $limitLabel."
            else -> "Đã qua khung giờ ${workoutWindowRange(window)} · mai tập lại đúng khung giờ."
        }
        quotaWorkoutButton.visibility = if (workoutDone) View.GONE else View.VISIBLE

        studyRow.subtitle(studyHomeSubtitle())
        studyRow.status("${quota.pointsToday()} điểm", Ui.TEXT_3)

        val pointsToday = quota.pointsToday()
        studyTile.value.text = "$pointsToday điểm"
        studyTile.setBar((pointsToday.coerceAtMost(100)) / 100f)
        val gymDone = summary?.gymWeek ?: 0
        val gymGoal = (summary?.gymGoal ?: 0).coerceAtLeast(1)
        gymTile.value.text = if (summary == null) "—" else "$gymDone/$gymGoal"
        gymTile.setBar(gymDone.toFloat() / gymGoal)
        val streakNow = System.currentTimeMillis()
        val streakView = Streak.view(prefs, quota.pointsToday(), streakNow, quota.secondsUntilReset(streakNow))
        if (streakView != lastStreakView) {
            lastStreakView = streakView
            streakCard.bind(streakView)
        }

        gymRow.subtitle(
            when {
                Runtime.gymStartElapsed > 0L ->
                    "Đang đếm · ${Ui.clockText(gymSeconds())} · ${gymPointsFor(gymSeconds())} điểm"
                Runtime.lastGymAwarded -> "Đã tính 1 buổi · ${Ui.clockText(Runtime.lastGymSeconds)}"
                Runtime.lastGymSeconds > 0 -> "Lần trước ${Ui.clockText(Runtime.lastGymSeconds)} · chưa đủ 10 phút"
                else -> "Tập với camera hoặc theo dõi thời gian trong app tập"
            }
        )
        gymRow.status(if (Runtime.gymStartElapsed > 0L) "Đang chạy" else "Mở", if (Runtime.gymStartElapsed > 0L) Ui.ACCENT else Ui.TEXT_3)
        blockRow.status(if (summary == null) "—" else "${summary?.blocksToday ?: 0} lần", Ui.TEXT_3)

        statusPill.set(
            when {
                !protectionOn -> "Bảo vệ đang tắt"
                !overlay || !accessibility -> "Cần cấp quyền"
                focusActive -> "Đang tập trung"
                else -> "Đang bảo vệ"
            },
            when {
                !protectionOn -> Tone.DANGER
                !overlay || !accessibility -> Tone.WARN
                else -> Tone.ACCENT
            },
        )

        if (signature() != protectSignature) rebuildProtectRows()
        protectCount.set(
            "${protectPackages.count { prefs.socialPackages.contains(it) }} app đang chặn",
            Tone.NEUTRAL,
            showDot = false,
        )

        settingsPill.set(
            if (ready == 2) "Sẵn sàng 2/2" else "Cần $ready/2",
            if (ready == 2) Tone.ACCENT else Tone.WARN,
            showDot = false,
        )
        val pair = secure.load()
        pcRow.status(
            if (pair == null) "Không bắt buộc" else "Đã nối",
            if (pair == null) Ui.TEXT_3 else Ui.ACCENT,
        )
        pcRow.subtitle(pair?.baseUrl?.removePrefix("http://") ?: "Chạm để kết nối với máy tính")
        syncRow.subtitle(
            if (Runtime.lastSyncElapsed == 0L) "Chưa có dữ liệu" else "Lần cuối ${sinceSync()} · ${summary?.date ?: ""}".trim()
        )
        syncRow.status(if (summary == null) "" else "OK", Ui.ACCENT)
        buddyRow.subtitle(
            when {
                prefs.buddyEnabled -> "Đang chia sẻ với ${Buddy.displayName(prefs)}"
                prefs.buddyFarewell -> "Đang gửi tin cuối…"
                else -> "Chưa chọn ai"
            }
        )

        overlayRow.status(if (overlay) "Đã cấp" else "Cấp quyền", if (overlay) Ui.ACCENT else Ui.DANGER)
        accessibilityRow.status(if (accessibility) "Đã bật" else "Bật", if (accessibility) Ui.ACCENT else Ui.DANGER)
        accessibilityRow.subtitle(
            if (!protectionOn || !prefs.onboardingDone) "Đọc tên app đang mở"
            else "Đọc tên app đang mở · vào phải qua cổng 60 giây"
        )
        if (nudgeToggle.checked != prefs.unlockNudge) nudgeToggle.setChecked(prefs.unlockNudge)
        nudgeRow.subtitle(nudgeStatusText(prefs.unlockNudge, protectionOn, accessibility))
        NudgeService.sync(this, nudgeNeeded(prefs.unlockNudge, protectionOn, accessibility, prefs.onboardingDone))
        restrictedCard?.visibility = if (accessibility) View.GONE else View.VISIBLE
        notificationRow.status(if (notifications) "Đã bật" else "Tắt", if (notifications) Ui.ACCENT else Ui.TEXT_3)
        gymSettingRow.subtitle(Apps.label(this, prefs.gymPackage))
        val planSet = prefs.quotaPlanSet()
        quotaSettingRow.subtitle(
            if (planSet) "Hôm nay $limitLabel · giảm 30 phút mỗi ngày tới 2 giờ"
            else "120 phút mỗi ngày · cố định"
        )
        quotaSettingRow.status(if (planSet) "Lộ trình" else "Cố định", if (planSet) Ui.ACCENT else Ui.TEXT_3)
        if (planSet) {
            val planOffset = daysBetweenDates(prefs.quotaStartDate, Streak.today(nowMs))
            val daysLeft = daysUntilQuotaFloor(prefs.quotaStartMinutes, planOffset)
            quotaPlanRow.subtitle(
                if (daysLeft > 0) "Hôm nay $limitLabel · còn $daysLeft ngày tới 2 giờ/ngày"
                else "Bắt đầu từ ${quotaMinutesLabel(prefs.quotaStartMinutes)} · đã ở mức 2 giờ/ngày"
            )
            quotaPlanRow.status("Xem", Ui.TEXT_3)
        } else {
            quotaPlanRow.subtitle("Đang dùng 2 giờ/ngày · nhập thời gian hiện tại để giảm dần")
            quotaPlanRow.status("Chưa nhập", Ui.WARN)
        }
        windowSettingRow.subtitle(
            if (window.enabled) "Hôm nay: ${workoutWindowRange(window)} · mỗi thứ một khung giờ"
            else "Hôm nay không bắt tập · mỗi thứ một khung giờ"
        )
        protectQuotaRow.subtitle(
            when {
                !protectionOn -> "Bảo vệ đang tắt · hạn mức $limitLabel/ngày"
                required && !workoutDone -> "Trong khung giờ tới ${minuteLabel(window.endMinute)} · chưa tập hôm nay"
                workoutDone -> "Đã tập trong khung giờ hôm nay · còn ${(remaining + 59) / 60} phút trong $limitLabel"
                else -> "${workoutWindowStatus(window, minuteNow)} · hạn mức $limitLabel/ngày"
            }
        )

        val unlocked = prefs.rulesUnlocked(System.currentTimeMillis(), SystemClock.elapsedRealtime())
        when {
            !protectionOn -> {
                rulesRow.status("Bảo vệ tắt", Ui.TEXT_3)
                rulesRow.subtitle("Bảo vệ đang tắt nên chỉnh luật nào cũng được")
            }
            unlocked -> {
                val left = unlockRemainingSeconds(
                    prefs.unlockWallMs, prefs.unlockElapsedMs,
                    System.currentTimeMillis(), SystemClock.elapsedRealtime(),
                )
                rulesRow.status("Còn ${(left + 59) / 60}′", Ui.ACCENT)
                rulesRow.subtitle("Đang mở khoá · chạm để khoá lại sớm")
            }
            else -> {
                rulesRow.status("Đang khoá", Ui.TEXT_3)
                rulesRow.subtitle("Một lần cam kết 60 giây mở khoá mọi chỉnh sửa nới luật")
            }
        }

        if (protectionToggle.checked != protectionOn) protectionToggle.setChecked(protectionOn)
        protectionRow.subtitle(
            if (protectionOn) "Đang chặn app trong danh sách · tắt phải qua cổng cam kết 60 giây"
            else "Đang tắt do bạn chủ động dừng · bật lại khi sẵn sàng"
        )

        socialToggles.forEach { (pkg, toggle) ->
            val checked = prefs.socialPackages.contains(pkg)
            if (toggle.checked != checked) toggle.setChecked(checked)
        }
        StreakWidget.refresh(this)
    }

    private fun studyHomeSubtitle(): String =
        "Phiên $selectedMinutes phút = ${focusPointsFor(selectedMinutes * 60)} điểm · " +
            "dùng cho chuỗi ngày, không đổi ra phút mạng xã hội"

    private fun gymSeconds(): Int =
        if (Runtime.gymStartElapsed == 0L) 0 else ((SystemClock.elapsedRealtime() - Runtime.gymStartElapsed) / 1000).toInt()

    private fun sinceSync(): String {
        val seconds = ((SystemClock.elapsedRealtime() - Runtime.lastSyncElapsed) / 1000).toInt()
        return when {
            seconds < 5 -> "vừa xong"
            seconds < 60 -> "$seconds giây trước"
            seconds < 3600 -> "${seconds / 60} phút trước"
            else -> "${seconds / 3600} giờ trước"
        }
    }

    private fun accessibilityEnabled(): Boolean = Apps.accessibilityEnabled(this)

    private fun permissionsReady(): Boolean = Settings.canDrawOverlays(this) && accessibilityEnabled()

    private fun notificationsEnabled(): Boolean {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        return manager.areNotificationsEnabled()
    }

    private fun refreshNetwork() {
        val pair = secure.load() ?: run {
            summary = null
            Runtime.remoteManualFocus = false
            updateRuntimeFocus()
            sessionEndElapsed = 0L
            return
        }
        executor.execute {
            try {
                val result = Api.summary(pair.baseUrl, pair.token)
                Runtime.lastSyncElapsed = SystemClock.elapsedRealtime()
                runOnUiThread {
                    summary = result
                    Runtime.remoteManualFocus = hasManualSession(result.sessionLabel)
                    if (result.focusActive) Runtime.focusText = result.focusText
                    updateRuntimeFocus()
                    if (hasManualSession(result.sessionLabel)) {
                        val minutes = result.sessionRemaining.coerceAtLeast(1)
                        sessionTotalSeconds = minutes * 60
                        sessionEndElapsed = SystemClock.elapsedRealtime() + minutes * 60_000L
                    } else {
                        sessionEndElapsed = 0L
                        sessionTotalSeconds = 0
                    }
                    refreshAll()
                }
            } catch (error: Exception) {
                // Giữ dữ liệu cũ; quỹ và chặn cục bộ vẫn hoạt động.
                runOnUiThread { updateRuntimeFocus(); refreshAll() }
            }
        }
    }

    private fun startSession() {
        if (!prefs.protectionEnabled || !Settings.canDrawOverlays(this) || !accessibilityEnabled()) {
            startActivity(Intent(this, SetupActivity::class.java))
            return
        }
        if (isLocalFocusActive() || hasManualSession(summary?.sessionLabel)) {
            Toast.makeText(this, "Đang có phiên focus chạy.", Toast.LENGTH_SHORT).show()
            refreshAll()
            return
        }
        val now = System.currentTimeMillis()
        prefs.localFocusEndMs = now + selectedMinutes * 60_000L
        prefs.localFocusStopAfterMs = 0L
        prefs.localFocusTotalSeconds = selectedMinutes * 60
        updateRuntimeFocus()
        refreshAll()
        Toast.makeText(this, "Đã bắt đầu phiên $selectedMinutes phút trên điện thoại", Toast.LENGTH_SHORT).show()

        val pair = secure.load() ?: return
        executor.execute {
            try {
                Api.session(pair.baseUrl, pair.token, "start", selectedMinutes, "Phone focus")
                runOnUiThread { handler.postDelayed({ refreshNetwork() }, 1200) }
            } catch (error: Exception) {
                runOnUiThread {
                    Toast.makeText(
                        this,
                        "Phiên vẫn chạy trên điện thoại; chưa đồng bộ được máy tính.",
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
    }

    private fun sessionAction(action: String) {
        maybeExpireLocalFocus()
        val local = isLocalFocusActive()
        val remote = hasManualSession(summary?.sessionLabel)
        if (!local && !remote) {
            Toast.makeText(this, "Không có phiên thủ công đang chạy để thực hiện thao tác này.", Toast.LENGTH_SHORT).show()
            refreshNetwork()
            return
        }

        if (local) {
            val now = System.currentTimeMillis()
            when (action) {
                "stop" -> if (prefs.localFocusStopAfterMs == 0L) {
                    val delay = (summary?.sessionStopDelayMinutes ?: 10).coerceAtLeast(1)
                    prefs.localFocusStopAfterMs = now + delay * 60_000L
                }
                "cancel_stop" -> prefs.localFocusStopAfterMs = 0L
            }
            updateRuntimeFocus()
            refreshAll()
        }

        if (!remote) {
            Toast.makeText(
                this,
                if (action == "stop") "Đã hẹn dừng phiên trên điện thoại" else "Đã hủy hẹn dừng phiên",
                Toast.LENGTH_SHORT,
            ).show()
            return
        }

        val pair = secure.load() ?: return
        executor.execute {
            try {
                Api.session(pair.baseUrl, pair.token, action, selectedMinutes, "Phone focus")
                runOnUiThread {
                    Toast.makeText(
                        this,
                        if (action == "stop") {
                            if (local) "Đã hẹn dừng · đồng bộ với máy tính" else "Đã yêu cầu dừng (có trễ)"
                        } else {
                            if (local) "Đã hủy hẹn dừng · đồng bộ với máy tính" else "Đã hủy yêu cầu dừng"
                        },
                        Toast.LENGTH_SHORT,
                    ).show()
                    handler.postDelayed({ refreshNetwork() }, 1200)
                }
            } catch (error: Exception) {
                runOnUiThread {
                    if (local) {
                        Toast.makeText(
                            this,
                            "Thao tác đã áp dụng trên điện thoại; chưa đồng bộ được máy tính.",
                            Toast.LENGTH_LONG,
                        ).show()
                    } else {
                        Toast.makeText(this, "Không thực hiện được: ${error.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    /** Chạy [then] ngay nếu cổng đang mở; nếu không thì mở cổng 60 giây rồi chạy khi qua cổng. */
    private fun requireUnlock(then: () -> Unit) {
        if (prefs.rulesUnlocked(System.currentTimeMillis(), SystemClock.elapsedRealtime())) {
            then()
            return
        }
        startUnlock(UnlockActivity.PURPOSE_UNLOCK, then)
    }

    private fun startUnlock(purpose: String, then: (() -> Unit)?) {
        pendingUnlockAction = then
        startActivityForResult(
            Intent(this, UnlockActivity::class.java).putExtra(UnlockActivity.EXTRA_PURPOSE, purpose),
            UNLOCK_REQUEST,
        )
    }

    private fun onRulesRow() {
        if (!prefs.protectionEnabled) {
            Toast.makeText(this, "Bảo vệ đang tắt nên chỉnh luật nào cũng được.", Toast.LENGTH_SHORT).show()
            return
        }
        if (prefs.rulesUnlocked(System.currentTimeMillis(), SystemClock.elapsedRealtime())) {
            val left = unlockRemainingSeconds(
                prefs.unlockWallMs, prefs.unlockElapsedMs,
                System.currentTimeMillis(), SystemClock.elapsedRealtime(),
            )
            AlertDialog.Builder(this)
                .setTitle("Đang mở khoá")
                .setMessage("Còn ${(left + 59) / 60} phút nữa Kỷ luật tự khoá lại. Trong lúc này bạn chỉnh được mọi luật nới: bỏ chặn app, tắt bộ lọc 18+, nhập lại thời gian mạng xã hội, đổi khung giờ tập, vào Trợ năng, tắt bảo vệ.")
                .setPositiveButton("Khoá lại ngay") { _, _ ->
                    prefs.lockRules()
                    Toast.makeText(this, "Đã khoá lại các luật.", Toast.LENGTH_SHORT).show()
                    refreshAll()
                }
                .setNegativeButton("Để nguyên", null)
                .show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Mở khoá chỉnh luật?")
            .setMessage("Qua cổng cam kết 60 giây một lần, bạn được chỉnh mọi luật nới trong $UNLOCK_MINUTES phút: bỏ chặn app, tắt bộ lọc 18+, nhập lại thời gian mạng xã hội, đổi khung giờ tập, vào Trợ năng, hoặc tắt bảo vệ. Siết luật thì luôn miễn phí.")
            .setPositiveButton("Bắt đầu cam kết") { _, _ -> startUnlock(UnlockActivity.PURPOSE_UNLOCK, null) }
            .setNegativeButton("Để sau", null)
            .show()
    }

    private fun showStreakRules() {
        val text = Streak.rules().mapIndexed { index, item -> "${index + 1}. $item" }.joinToString("\n\n")
        AlertDialog.Builder(this)
            .setTitle("Chuỗi ngày tính thế nào")
            .setMessage(text)
            .setPositiveButton("Đã hiểu", null)
            .show()
    }

    private fun onProtectionToggle(checked: Boolean) {
        if (checked) {
            prefs.protectionEnabled = true
            Toast.makeText(this, "Đã bật bảo vệ", Toast.LENGTH_SHORT).show()
            refreshAll()
            return
        }
        // Tắt bảo vệ là nới luật mạnh nhất: giữ công tắc bật cho tới khi xác nhận xong.
        protectionToggle.setChecked(true, animate = true)
        if (prefs.rulesUnlocked(System.currentTimeMillis(), SystemClock.elapsedRealtime())) {
            confirmTurnOffProtection()
        } else {
            startUnlock(UnlockActivity.PURPOSE_OFF, null)
        }
    }

    private fun confirmTurnOffProtection() {
        AlertDialog.Builder(this)
            .setTitle("Tắt bảo vệ ngay?")
            .setMessage("Cổng chỉnh luật đang mở. Tắt bây giờ sẽ ngừng chặn app, ngừng trừ quỹ và ngừng cộng điểm học cho đến khi bạn bật lại.")
            .setPositiveButton("Tắt bảo vệ") { _, _ ->
                turnOffProtection(prefs)
                Toast.makeText(this, "Đã tắt bảo vệ. Bạn có thể bật lại trong Cài đặt.", Toast.LENGTH_LONG).show()
                refreshAll()
                refreshUpdateRows()
            }
            .setNegativeButton("Giữ bảo vệ", null)
            .show()
    }

    private fun showCrashLog() {
        val file = File(getExternalFilesDir(null) ?: filesDir, "crash.txt")
        if (!file.exists()) return
        val text = try {
            file.readText().takeLast(6000)
        } catch (error: Exception) {
            return
        }
        if (text.isBlank()) {
            file.delete()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Log lỗi gần nhất")
            .setMessage(text)
            .setPositiveButton("Chia sẻ") { _, _ ->
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                startActivity(Intent.createChooser(share, "Gửi log Kỷ luật"))
                file.delete()
            }
            .setNegativeButton("Đóng") { _, _ -> file.delete() }
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ADULT_REQUEST) {
            if (resultCode == RESULT_OK) startAdultFilter() else prefs.adultFilterEnabled = false
            refreshAdult()
        }
        if (requestCode == UNLOCK_REQUEST) {
            if (resultCode == RESULT_OK) pendingUnlockAction?.invoke()
            pendingUnlockAction = null
            refreshAll()
            refreshUpdateRows()
        }
    }

    /** Hệ thống có thể thu hồi đường hầm khi đổi mạng hoặc hết pin. Mở Kỷ luật là lúc duy nhất
     *  hợp lý để bật lại; nếu lỗi thật thì service tự ghi tắt nên không thành vòng lặp. */
    private fun wakeAdultFilter() {
        if (!prefs.adultFilterEnabled || Runtime.adultFilter || Build.VERSION.SDK_INT < 27) return
        try {
            startService(Intent(this, AdultDnsVpnService::class.java))
        } catch (error: Exception) {
            prefs.adultFilterEnabled = false
        }
    }

    override fun onResume() {
        super.onResume()
        Runtime.mainVisible = true
        wakeAdultFilter()
        refreshAll()
        refreshNetwork()
        refreshUpdateRows()
        handler.removeCallbacks(offerUpdateRunnable)
        handler.postDelayed(offerUpdateRunnable, 600)
        // App tự mở thì phải nói vì sao, không thì người dùng tưởng máy bị gì.
        if (intent?.getBooleanExtra(EXTRA_NUDGE, false) == true) {
            intent?.removeExtra(EXTRA_NUDGE)
            Toast.makeText(this, "Kỷ luật tự mở vì Trợ năng đang tắt.", Toast.LENGTH_LONG).show()
        }
        handleOpenAccessExtra()
    }

    override fun onPause() {
        Runtime.mainVisible = false
        super.onPause()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleOpenAccessExtra()
    }

    /** Mở Trợ năng từ thông báo nhắc: bảo vệ đang bật thì vẫn phải qua cổng 60 giây trước. */
    private fun handleOpenAccessExtra() {
        if (intent?.getBooleanExtra(EXTRA_OPEN_ACCESS, false) != true) return
        intent?.removeExtra(EXTRA_OPEN_ACCESS)
        requireUnlock {
            Apps.openPermissionSettings(this, Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }

    private fun openUrl(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (error: Exception) {
            Toast.makeText(this, "Không mở được trình duyệt", Toast.LENGTH_SHORT).show()
        }
    }

    private fun refreshUpdateRows() {
        if (::autoUpdateToggle.isInitialized) {
            autoUpdateToggle.setChecked(prefs.autoUpdate)
            autoUpdateRow.subtitle(
                if (prefs.autoUpdate) "Hỏi GitHub 12 giờ một lần, không có telemetry"
                else "Tắt · chỉ kiểm tra khi bạn bấm"
            )
            val available = prefs.updateAvailableVersion
            checkUpdateRow.subtitle(
                when {
                    available.isNotBlank() -> "Có bản mới $available · chạm để tải"
                    prefs.updateLastCheckMs == 0L -> "Chưa kiểm tra lần nào · đang dùng $appVersion"
                    else -> "Lần cuối ${timeAgo(prefs.updateLastCheckMs)} · đang dùng $appVersion"
                }
            )
        }
        if (::versionRow.isInitialized) {
            versionRow.status(appVersionLabel, Ui.TEXT_3)
        }
        if (::guardRow.isInitialized) {
            val active = guardActive()
            if (guardToggle.checked != active) guardToggle.setChecked(active)
            if (prefs.uninstallGuard != active) prefs.uninstallGuard = active
            guardRow.subtitle(
                if (active) "Đang bật · gỡ app phải tắt quyền quản lý thiết bị trước"
                else "Tắt · thêm bước xác nhận khi gỡ app"
            )
        }
    }

    private fun timeAgo(wallClockMs: Long): String {
        val seconds = ((System.currentTimeMillis() - wallClockMs) / 1000).toInt().coerceAtLeast(0)
        return when {
            seconds < 60 -> "vừa xong"
            seconds < 3600 -> "${seconds / 60} phút trước"
            seconds < 86400 -> "${seconds / 3600} giờ trước"
            else -> "${seconds / 86400} ngày trước"
        }
    }

    private fun guardActive(): Boolean = try {
        dpm().isAdminActive(ComponentName(this, GuardAdminReceiver::class.java))
    } catch (error: Exception) {
        false
    }

    private fun dpm(): DevicePolicyManager =
        getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager

    private fun onUninstallGuard(enabled: Boolean) {
        val component = ComponentName(this, GuardAdminReceiver::class.java)
        if (enabled && !prefs.protectionEnabled) {
            Toast.makeText(this, "Hãy bật bảo vệ trước khi dùng bước cản gỡ.", Toast.LENGTH_LONG).show()
            refreshUpdateRows()
            return
        }
        if (enabled) {
            AlertDialog.Builder(this)
                .setTitle("Chặn gỡ cài đặt?")
                .setMessage(
                    "Kỷ luật sẽ được đăng ký làm trình quản lý thiết bị để Android thêm bước xác nhận khi gỡ. " +
                        "App không khoá máy, không xoá dữ liệu, và bạn luôn tắt được quyền này trong Cài đặt hệ thống, " +
                        "kể cả khi app gặp lỗi. Android không cho app tự đặt thời gian chờ ở hộp thoại gỡ; " +
                        "đây là bước cản duy nhất hệ thống cho phép."
                )
                .setPositiveButton("Bật") { _, _ ->
                    val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                        putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, component)
                        putExtra(
                            DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                            "Kỷ luật chỉ dùng quyền này để Android hỏi lại khi gỡ app. " +
                                "Không khoá máy, không xoá dữ liệu."
                        )
                    }
                    try {
                        startActivityForResult(intent, GUARD_REQUEST)
                    } catch (error: Exception) {
                        Toast.makeText(this, "Máy không mở được màn hình quản lý thiết bị.", Toast.LENGTH_LONG).show()
                    }
                }
                .setNegativeButton("Để sau") { _, _ -> refreshUpdateRows() }
                .setOnCancelListener { refreshUpdateRows() }
                .show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Tắt bước cản gỡ?")
            .setMessage("Sau khi tắt, Android cho gỡ Kỷ luật như mọi app khác. Việc chặn app và bộ lọc 18+ giữ nguyên.")
            .setPositiveButton("Tắt") { _, _ ->
                try {
                    dpm().removeActiveAdmin(component)
                } catch (error: Exception) {
                    Toast.makeText(this, "Không tắt được: ${error.message}", Toast.LENGTH_LONG).show()
                }
                prefs.uninstallGuard = false
                Buddy.noteLoosen(prefs, "guard", "")
                refreshUpdateRows()
            }
            .setNegativeButton("Giữ") { _, _ -> refreshUpdateRows() }
            .setOnCancelListener { refreshUpdateRows() }
            .show()
    }

    private fun maybeCheckUpdate() {
        if (!prefs.autoUpdate) return
        if (System.currentTimeMillis() - prefs.updateLastCheckMs < UPDATE_INTERVAL_MS) return
        checkUpdate(manual = false)
    }

    private fun checkUpdate(manual: Boolean) {
        if (updateBusy) return
        updateBusy = true
        if (manual) Toast.makeText(this, "Đang kiểm tra bản mới…", Toast.LENGTH_SHORT).show()
        updateExecutor.execute {
            val release = try {
                UpdateChecker.latest()
            } catch (error: Exception) {
                null
            }
            val newer = release != null && UpdateChecker.isNewer(release.version, appVersion)
            if (release != null) {
                // Chỉ ghi mốc khi lấy được dữ liệu; mất mạng thì lần mở sau được thử lại ngay.
                prefs.updateLastCheckMs = System.currentTimeMillis()
                prefs.updateAvailableVersion = if (newer) release.version else ""
            }
            val offer = if (newer) release else null
            runOnUiThread {
                updateBusy = false
                pendingRelease = offer
                refreshUpdateRows()
                when {
                    offer != null -> offerUpdate(offer)
                    release == null -> if (manual) {
                        Toast.makeText(this, "Không kiểm tra được, thử lại khi có mạng.", Toast.LENGTH_LONG).show()
                    }
                    manual -> AlertDialog.Builder(this)
                        .setTitle("Bản mới nhất")
                        .setMessage("Bạn đang dùng bản $appVersion.")
                        .setPositiveButton("Đóng", null)
                        .show()
                }
            }
        }
    }

    /** Notification từ service chỉ mang số bản; mở app là lúc duy nhất hợp lý để hỏi và tải. */
    private fun maybeOfferUpdate() {
        val version = prefs.updateAvailableVersion
        if (version.isBlank()) return
        if (!UpdateChecker.isNewer(version, appVersion)) {
            prefs.updateAvailableVersion = ""
            refreshUpdateRows()
            return
        }
        val release = pendingRelease?.takeIf { it.version == version }
        if (release == null) checkUpdate(manual = false) else offerUpdate(release)
    }

    private fun offerUpdate(release: UpdateChecker.Release) {
        AlertDialog.Builder(this)
            .setTitle("Đã có bản ${release.version}")
            .setMessage("Bản đang dùng: $appVersion. Tải bản mới rồi mở trình cài đặt? Dữ liệu và mã kết nối được giữ nguyên.")
            .setPositiveButton("Cập nhật") { _, _ -> downloadUpdate(release) }
            .setNegativeButton("Để sau") { _, _ ->
                prefs.updateAvailableVersion = ""
                refreshUpdateRows()
            }
            .show()
    }

    private fun downloadUpdate(release: UpdateChecker.Release) {
        if (!packageManager.canRequestPackageInstalls()) {
            AlertDialog.Builder(this)
                .setTitle("Cần cho phép cài đặt")
                .setMessage("Android chặn cài app ngoài cửa hàng cho tới khi bạn bật mục cho phép cài đặt cho Kỷ luật.")
                .setPositiveButton("Mở cài đặt") { _, _ ->
                    startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:$packageName")
                        )
                    )
                }
                .setNegativeButton("Để sau", null)
                .show()
            return
        }
        val progress = AlertDialog.Builder(this)
            .setTitle("Đang tải bản ${release.version}")
            .setMessage("Đang tải file cài đặt…")
            .setCancelable(false)
            .create()
        progress.show()
        updateExecutor.execute {
            val file = File(cacheDir, "kyluat-update.apk")
            file.delete()
            val ok = UpdateChecker.download(release.url, file) &&
                UpdateChecker.verified(this, file, appVersion)
            runOnUiThread {
                try {
                    progress.dismiss()
                } catch (error: Exception) {
                }
                if (ok) {
                    installUpdate(file)
                } else {
                    file.delete()
                    Toast.makeText(this, "Tải bản mới thất bại, thử lại khi có mạng.", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun installUpdate(file: File) {
        try {
            val uri = FileProvider.getUriForFile(this, "$packageName.updates", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (error: Exception) {
            Toast.makeText(this, "Không mở được trình cài đặt: ${error.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        executor.shutdownNow()
        updateExecutor.shutdownNow()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_NUDGE = "nudge"
        const val EXTRA_OPEN_ACCESS = "open_accessibility"
        private const val ADULT_REQUEST = 71
        private const val GUARD_REQUEST = 72
        private const val UPDATE_INTERVAL_MS = 12L * 60 * 60 * 1000
        private const val UNLOCK_REQUEST = 73
    }
}
