/** Một chỗ duy nhất cho tên miền và các file phát hành, để sitemap/og/trang tải về không lệch nhau. */

const DEFAULT_URL = "https://kyluat.vercel.app";

// Ô env của Vercel cho phép nhập host trần ("kyluat.vercel.app") còn new URL() thì từ chối,
// nên miền luôn được chuẩn hoá về dạng có scheme trước khi export.
const configured = (process.env.NEXT_PUBLIC_SITE_URL ?? "").trim();
const base = !configured
  ? DEFAULT_URL
  : /^[a-z][a-z\d+.-]*:\/\//i.test(configured)
    ? configured
    : `https://${configured}`;

export const SITE_URL = base.replace(/\/+$/, "");

export const TITLE = "Kỷ luật — máy chặn xao nhãng cho Windows và Android";
export const DESCRIPTION =
  "Kỷ luật chặn app và trang web bạn tự chọn trong giờ tập trung, kèm bộ lọc 18+ bằng DNS và lớp nhận diện ảnh tuỳ chọn chạy trên máy. Không tài khoản, không máy chủ của tác giả. Nới lỏng luật phải chờ 24 giờ.";

const RELEASE = "https://github.com/HairBaconGamming/kyluat/releases/download/v1.0";

// Bộ cài là bản khuyên dùng; bản nén để dành cho máy không muốn cài hoặc cần chép tay.
export const WINDOWS = {
  file: "KYLUAT-Setup-v1.9.exe",
  url: `${RELEASE}/KYLUAT-Setup-v1.9.exe`,
  size: "53,90 MB",
  note: "bản 1.9, có installer",
  bytes: "53.904.736",
  sha256: "0b3e741951bb1119b5559a62818106e35402e3d7a1e754003c4035a3340fb3d2",
};

export const WINDOWS_ZIP = {
  file: "KYLUAT-windows-x64-v1.9.zip",
  url: `${RELEASE}/KYLUAT-windows-x64-v1.9.zip`,
  size: "103,77 MB",
  note: "bản 1.9, không cần cài",
  bytes: "103.765.584",
  sha256: "d7a7f5effce99c260ba13bf17074f956bb54ce4f9907ed76cc84e3db7002bce7",
};

// Bản 3.28: build từ commit 2183448, versionCode 32, versionName 3.28.
const RELEASE_328 = "https://github.com/HairBaconGamming/kyluat/releases/tag/v3.28";

// File APK nằm ở repo local; người dùng tải qua asset của release GitHub.
const APK_FILE = "app-release.apk";

export const ANDROID = {
  file: APK_FILE,
  versionName: "3.28",
  versionCode: 32,
  url: `${RELEASE_328}/download/${APK_FILE}`,
  size: "60,68 MB",
  note: "phiên bản 3.28 (số 32)",
  bytes: "60.679.417",
  sha256: "e93a88436c0d6f3108b9bddb0b1c51110d4e2a07c514657de1f167e3b4578dac",
};

// Bản 3.27 cũ, để link cũ không chết.
const RELEASE_327 = "https://github.com/HairBaconGamming/kyluat/releases/tag/c7001db";
export const LEGACY_ANDROID_327 = {
  file: APK_FILE,
  versionName: "3.27",
  versionCode: 31,
  url: `${RELEASE_327}/download/${APK_FILE}`,
  size: "60,66 MB",
  note: "bản 3.27 cũ, số 31",
  bytes: "60.662.777",
  sha256: "bcaf7234571f531614e5fc6dcbb5d1f83ba27a701ba364b854bcc069921516da",
};

// Bản 3.26 cũ để trỏ link đúng, tránh link chết nếu ai vẫn lưu đường cũ.
export const LEGACY_ANDROID_326 = {
  file: "kyluat-android-v3.26.apk",
  url: `${RELEASE}/kyluat-android-v3.26.apk`,
  size: "60,66 MB",
  note: "phiên bản 3.26 (số 31)",
  bytes: "60.662.705",
  sha256: "dac389efe3165055d8ef2305759ba4a29093efa5d293b1e54afb4f4257ee83f5",
};
