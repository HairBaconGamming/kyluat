from __future__ import annotations

import fnmatch
from dataclasses import dataclass
from datetime import datetime

from .store import Store

DAILY_QUOTA_MINUTES = 120
DAILY_QUOTA_SECONDS = DAILY_QUOTA_MINUTES * 60
FOCUS_WORKOUT_MIN_SECONDS = 25 * 60
GYM_WORKOUT_SECONDS = 600
CAMERA_WORKOUT_POINTS = 10

USED_KEY = "social_used_seconds"
DAY_KEY = "social_date"
WORKOUT_KEY = "social_workout_date"

BROWSER_PROCESSES = frozenset(
    {"chrome.exe", "msedge.exe", "firefox.exe", "brave.exe", "opera.exe", "vivaldi.exe"}
)
SITE_TITLE_WORDS = {
    "youtube.com": ("youtube",),
    "youtu.be": ("youtube",),
    "facebook.com": ("facebook",),
    "instagram.com": ("instagram",),
    "tiktok.com": ("tiktok",),
    "reddit.com": ("reddit",),
    "x.com": ("x.com", "twitter", " / x"),
    "twitter.com": ("twitter", "x.com"),
}


@dataclass(frozen=True)
class SocialStatus:
    day: str
    used_seconds: int
    remaining_seconds: int
    workout_done: bool
    gate: str


def day_key(now: datetime | None = None) -> str:
    return (now or datetime.now()).date().isoformat()


def _sync_day(store: Store, today: str) -> None:
    if store.get_state(DAY_KEY) != today:
        store.set_state(DAY_KEY, today)
        store.set_state(USED_KEY, "0")
    worked = store.get_state(WORKOUT_KEY) or ""
    if worked and worked != today:
        store.set_state(WORKOUT_KEY, "")


def _used(store: Store) -> int:
    try:
        value = int(store.get_state(USED_KEY) or "0")
    except ValueError:
        value = 0
    return min(max(value, 0), DAILY_QUOTA_SECONDS)


def workout_done(store: Store, now: datetime | None = None) -> bool:
    today = day_key(now)
    _sync_day(store, today)
    return (store.get_state(WORKOUT_KEY) or "") == today


def mark_workout_done(store: Store, now: datetime | None = None) -> bool:
    """Ghi nhận buổi tập hợp lệ của hôm nay. Trả về True nếu là lần đầu trong ngày."""
    today = day_key(now)
    _sync_day(store, today)
    if (store.get_state(WORKOUT_KEY) or "") == today:
        return False
    store.set_state(WORKOUT_KEY, today)
    return True


def record_focus_completed(store: Store, total_seconds: int, now: datetime | None = None) -> bool:
    """Phiên focus thủ công chạy hết giờ, từ 25 phút trở lên, tính là một buổi tập."""
    if total_seconds < FOCUS_WORKOUT_MIN_SECONDS:
        return False
    return mark_workout_done(store, now)


def used_seconds(store: Store, now: datetime | None = None) -> int:
    _sync_day(store, day_key(now))
    return _used(store)


def remaining_seconds(store: Store, now: datetime | None = None) -> int:
    return max(0, DAILY_QUOTA_SECONDS - used_seconds(store, now))


def is_exhausted(store: Store, now: datetime | None = None) -> bool:
    return remaining_seconds(store, now) <= 0


def consume(store: Store, seconds: int, now: datetime | None = None) -> bool:
    """Trừ thời gian dùng mạng xã hội. Chưa tập xong thì không trừ. Trả về True khi đã hết 2 giờ."""
    today = day_key(now)
    _sync_day(store, today)
    if seconds <= 0:
        return _used(store) >= DAILY_QUOTA_SECONDS
    if (store.get_state(WORKOUT_KEY) or "") != today:
        return False
    used = min(DAILY_QUOTA_SECONDS, _used(store) + int(seconds))
    store.set_state(USED_KEY, str(used))
    return used >= DAILY_QUOTA_SECONDS


def gate(store: Store, now: datetime | None = None, focus_active: bool = False) -> str:
    """Thứ tự quyết định: focus, rồi chưa tập, rồi mới hết 2 giờ."""
    today = day_key(now)
    _sync_day(store, today)
    if focus_active:
        return "focus"
    if (store.get_state(WORKOUT_KEY) or "") != today:
        return "workout"
    if _used(store) >= DAILY_QUOTA_SECONDS:
        return "exhausted"
    return "open"


def web_blocked(store: Store, now: datetime | None = None) -> bool:
    """DNS chặn web mạng xã hội khi chưa tập hoặc đã hết 2 giờ."""
    return gate(store, now) in ("workout", "exhausted")


def status(store: Store, now: datetime | None = None, focus_active: bool = False) -> SocialStatus:
    today = day_key(now)
    _sync_day(store, today)
    used = _used(store)
    return SocialStatus(
        day=today,
        used_seconds=used,
        remaining_seconds=max(0, DAILY_QUOTA_SECONDS - used),
        workout_done=(store.get_state(WORKOUT_KEY) or "") == today,
        gate=gate(store, now, focus_active=focus_active),
    )


def social_title_matches(title: str, domains: tuple[str, ...]) -> bool:
    """Đoán trang mạng xã hội đang mở dựa trên tiêu đề cửa sổ trình duyệt."""
    if not title:
        return False
    lowered = f" {title.lower()} "
    for domain in domains:
        base = domain.strip().lower().strip(".")
        if base.startswith("www."):
            base = base[4:]
        words = SITE_TITLE_WORDS.get(base)
        if words is None:
            stem = base.split(".", 1)[0]
            if len(stem) < 2:
                continue
            words = (stem,)
        if any(word in lowered for word in words):
            return True
    return False


def is_social_foreground(config, process_name: str, window_title: str) -> bool:
    """Cửa sổ đang hiện có phải app/trang mạng xã hội không."""
    lowered = (process_name or "").lower()
    if any(fnmatch.fnmatch(lowered, pattern.lower()) for pattern in config.social_apps):
        return True
    if lowered in BROWSER_PROCESSES and social_title_matches(window_title, config.social_domains):
        return True
    return False


def foreground_window() -> tuple[int, str, str]:
    """Trả về (hwnd, tên tiến trình, tiêu đề cửa sổ) đang ở trước. Hỏng thì trả rỗng."""
    try:
        import ctypes
        from ctypes import wintypes

        import psutil

        user32 = ctypes.windll.user32
        hwnd = int(user32.GetForegroundWindow())
        if not hwnd:
            return 0, "", ""
        pid = wintypes.DWORD()
        user32.GetWindowThreadProcessId(hwnd, ctypes.byref(pid))
        try:
            name = (psutil.Process(pid.value).name() or "").lower()
        except psutil.Error:
            name = ""
        length = int(user32.GetWindowTextLengthW(hwnd))
        buffer = ctypes.create_unicode_buffer(max(1, length + 1))
        user32.GetWindowTextW(hwnd, buffer, len(buffer))
        return hwnd, name, buffer.value
    except (AttributeError, OSError, ValueError):
        return 0, "", ""


def minimize_window(hwnd: int) -> None:
    try:
        import ctypes

        ctypes.windll.user32.ShowWindow(hwnd, 6)
    except (AttributeError, OSError):
        pass
