from datetime import datetime, timedelta
from pathlib import Path

from enforcer import config_writer, sessions, social
from enforcer.config import Config, load_config, weakening_changes
from enforcer.net import Sinkhole
from enforcer.store import Store


def make_config(**extra) -> Config:
    values = {
        "poll_seconds": 3,
        "cooldown_hours": 24,
        "kill_browsers": False,
        "processes": (),
        "web_domains": ("youtube.com",),
        "windows": (),
    }
    values.update(extra)
    return Config(**values)


def test_quota_is_fixed_and_requires_a_workout(tmp_path):
    store = Store(tmp_path / "social.db")
    now = datetime(2026, 12, 28, 9, 0)
    assert social.DAILY_QUOTA_MINUTES == 120
    assert social.remaining_seconds(store, now) == 7200
    assert social.gate(store, now) == "workout"
    assert social.web_blocked(store, now)
    # Chưa tập thì không được trừ giờ, cũng không mở khoá.
    assert social.consume(store, 60, now) is False
    assert social.used_seconds(store, now) == 0
    assert social.mark_workout_done(store, now) is True
    assert social.mark_workout_done(store, now) is False
    assert social.gate(store, now) == "open"
    assert social.web_blocked(store, now) is False
    store.close()


def test_quota_counts_foreground_seconds_and_locks_at_two_hours(tmp_path):
    store = Store(tmp_path / "social.db")
    now = datetime(2026, 12, 28, 9, 0)
    social.mark_workout_done(store, now)
    assert social.consume(store, 3600, now) is False
    assert social.remaining_seconds(store, now) == 3600
    assert social.consume(store, 3600, now) is True
    assert social.gate(store, now) == "exhausted"
    assert social.web_blocked(store, now)
    # Hết 2 giờ thì không cộng thêm, kể cả khi gọi consume lần nữa.
    assert social.consume(store, 300, now) is True
    assert social.used_seconds(store, now) == 7200
    store.close()


def test_new_day_resets_usage_and_workout(tmp_path):
    store = Store(tmp_path / "social.db")
    day1 = datetime(2026, 12, 28, 22, 0)
    day2 = datetime(2026, 12, 29, 0, 1)
    social.mark_workout_done(store, day1)
    social.consume(store, 7200, day1)
    assert social.gate(store, day1) == "exhausted"
    assert social.workout_done(store, day2) is False
    assert social.used_seconds(store, day2) == 0
    assert social.remaining_seconds(store, day2) == 7200
    assert social.gate(store, day2) == "workout"
    assert social.gate(store, day2, focus_active=True) == "focus"
    store.close()


def test_focus_session_unlocks_only_when_it_runs_to_the_end(tmp_path):
    store = Store(tmp_path / "social.db")
    start = datetime(2026, 12, 28, 8, 0)
    session = sessions.start(store, 25, "Học", start)
    assert sessions.current(store, start + timedelta(minutes=25)) is None
    assert social.workout_done(store, start + timedelta(minutes=25))
    store.event("check", f"{session.label}")
    store.close()


def test_early_stop_and_short_session_do_not_unlock(tmp_path):
    store = Store(tmp_path / "social.db")
    start = datetime(2026, 12, 28, 8, 0)
    sessions.start(store, 30, "Học", start)
    sessions.request_stop(store, 10, start)
    assert sessions.current(store, start + timedelta(minutes=11)) is None
    assert not social.workout_done(store, start + timedelta(minutes=11))

    store2 = Store(tmp_path / "short.db")
    sessions.start(store2, 20, "Ngắn", start)
    assert sessions.current(store2, start + timedelta(minutes=20)) is None
    assert not social.workout_done(store2, start + timedelta(minutes=20))
    store.close()
    store2.close()


def test_foreground_detection_uses_apps_and_window_titles():
    config = make_config(social_apps=("zalo.exe",), social_domains=("youtube.com", "x.com"))
    assert social.is_social_foreground(config, "Zalo.EXE", "")
    assert social.is_social_foreground(config, "chrome.exe", "YouTube - Google Chrome")
    assert social.is_social_foreground(config, "msedge.exe", "(1) Home / X")
    assert social.is_social_foreground(config, "firefox.exe", "Twitter / Home")
    assert not social.is_social_foreground(config, "chrome.exe", "Python documentation")
    assert not social.is_social_foreground(config, "notepad.exe", "YouTube")


def test_dns_blocks_social_domains_until_workout_and_until_exhausted(tmp_path):
    config = make_config(web_domains=("example.org",), social_domains=("youtube.com", "facebook.com"))
    blocking = {"value": True}
    hole = Sinkhole(lambda: config, lambda: blocking["value"], tmp_path / "dns.db", port=0)
    now = datetime.now()
    assert hole.blocked("www.youtube.com")
    assert hole.blocked("facebook.com")
    social.mark_workout_done(hole.store, now)
    assert not hole.blocked("www.youtube.com")
    assert not hole.blocked("facebook.com")
    social.consume(hole.store, 7200, now)
    assert hole.blocked("youtube.com")
    assert hole.blocked("facebook.com")
    blocking["value"] = False
    assert not hole.blocked("facebook.com")
    hole.store.close()


def test_guard_blocks_until_workout_and_counts_when_unlocked(tmp_path, monkeypatch):
    import time

    from enforcer import guard as guard_module
    from enforcer.guard import Guard

    config = make_config(social_apps=("zalo.exe",))
    store = Store(tmp_path / "guard.db")
    minimized = []
    monkeypatch.setattr(guard_module.social, "foreground_window", lambda: (42, "zalo.exe", ""))
    monkeypatch.setattr(guard_module.social, "minimize_window", lambda hwnd: minimized.append(hwnd))
    monkeypatch.setattr(guard_module.notify, "toast_async", lambda *args, **kwargs: None)
    monkeypatch.setattr(guard_module, "flush_dns", lambda: None)
    guard = Guard(store, config, tmp_path / "config.toml")
    guard._check_social()
    assert minimized == [42]
    assert social.used_seconds(store) == 0
    social.mark_workout_done(store)
    guard._last_social_tick = time.monotonic() - 4
    guard._check_social()
    guard._last_social_tick = time.monotonic() - 4
    guard._check_social()
    assert social.used_seconds(store) >= 3
    store.close()


def test_config_loads_social_section_and_removing_is_weakening(tmp_path):
    path = tmp_path / "config.toml"
    path.write_text(
        "[general]\npoll_seconds = 3\ncooldown_hours = 24\n"
        "[block]\nprocesses = []\n"
        "[web]\ndomains = [\"youtube.com\"]\n"
        "[social]\napps = [\"zalo.exe\"]\ndomains = [\"facebook.com\", \"https://bad\"]\n",
        encoding="utf-8",
    )
    try:
        load_config(path)
        raise AssertionError("domain sai phải bị từ chối")
    except Exception as error:
        assert "domain mạng xã hội" in str(error)

    path.write_text(
        "[general]\npoll_seconds = 3\ncooldown_hours = 24\n"
        "[block]\nprocesses = []\n"
        "[web]\ndomains = [\"youtube.com\"]\n"
        "[social]\napps = [\"zalo.exe\"]\ndomains = [\"facebook.com\"]\n",
        encoding="utf-8",
    )
    loaded = load_config(path)
    assert loaded.social_apps == ("zalo.exe",)
    assert loaded.social_domains == ("facebook.com",)
    weaker = make_config(social_apps=(), social_domains=("facebook.com",))
    reasons = weakening_changes(weaker, loaded)
    assert any("bỏ chặn mạng xã hội app" in reason for reason in reasons)

    config_writer.write_rules(path, loaded)
    again = load_config(path)
    assert again.social_apps == loaded.social_apps
    assert again.social_domains == loaded.social_domains
