import Icon from "@/components/icon";

export const metadata = {
  title: "Vì sao an toàn",
  description:
    "Kỷ luật chạm vào những gì trên Windows, lớp nhận diện ảnh tuỳ chọn đọc gì, vì sao SmartScreen vẫn cảnh báo, và năm lệnh để bạn tự kiểm tra file tải về.",
  alternates: { canonical: "/an-toan" },
  openGraph: {
    title: "Kỷ luật không phải virus: những gì app thay đổi trên máy bạn",
    description: "Liệt kê đầy đủ task, DNS, registry, firewall, cùng lệnh tự kiểm chứng.",
    url: "/an-toan",
  },
};

export default function Page() {
  return (
    <main id="main">
      <section className="hero">
        <div className="wrap">
          <div>
            <p className="eyebrow">Vì sao an toàn</p>
            <h1>Không phải virus, và bạn kiểm tra được từng câu</h1>
            <p className="lede below">
              Trang này liệt kê mọi thứ Kỷ luật đụng vào trên Windows và Android, cái nào cần quyền quản trị, và cách hoàn tác từng cái.
            </p>
            <p className="note below">
              <Icon name="shield" />
              <span>Toàn bộ mã nguồn mở nằm ở <a href="https://github.com/HairBaconGamming/kyluat">github.com/HairBaconGamming/kyluat</a>. Không có mã nào chỉ chạy trên máy chủ người bán.</span>
            </p>
          </div>
        </div>
      </section>

      <section className="alt">
        <div className="wrap">
          <div className="grid three">
            <div className="card">
              <h3>Không tài khoản, không máy chủ của tác giả</h3>
              <p>App không đăng nhập đâu cả, không có đường truyền nào tới tác giả. Số liệu học và luật chỉ nằm trong một file SQLite trên máy bạn. Riêng tính năng <strong>Bạn đồng hành</strong> là tuỳ chọn và mặc định tắt: bật thì tin đi qua máy chủ công cộng <code>ntfy.sh</code>, không phải máy chủ của tác giả.</p>
            </div>
            <div className="card">
              <h3>Không tải mã lạ</h3>
              <p>Bản Windows không tự tải gì: exe đã chứa sẵn mọi thứ, không chạy script từ mạng, không cài thêm runtime. Bản Android chỉ đọc danh sách bản phát hành trên GitHub mỗi ngày, và chỉ tải đúng file APK của repo này khi bạn bấm Cập nhật.</p>
            </div>
            <div className="card">
              <h3>Gỡ là sạch</h3>
              <p>Bộ gỡ tắt bảo vệ, xóa task và bỏ rule tường lửa. Sổ tay và luật cũ được giữ lại cho tới khi bạn tự xóa thư mục.</p>
            </div>
          </div>
        </div>
      </section>

      <section>
        <div className="wrap">
          <div className="head">
            <p className="eyebrow">Những gì app chạm vào</p>
            <h2>Mười thứ thay đổi, và cách hoàn tác</h2>
            <p className="lede">Phần mềm chặn xao nhãng phải đụng vào hệ thống nhiều hơn một app ghi chú. Nên danh sách này là đủ, không có mục ẩn.</p>
          </div>
          <div className="block table-wrap">
            <table className="stack">
              <caption>Mặc định app chỉ ghi trong thư mục của riêng bạn. Chỉ mục DNS và registry cần quyền Administrator, và chỉ bật khi bạn chủ động chọn chặn web.</caption>
              <thead>
                <tr><th scope="col">Thành phần</th><th scope="col">Khi nào có</th><th scope="col">Hoàn tác</th></tr>
              </thead>
              <tbody>
                <tr>
                  <td>Thư mục <code>%LOCALAPPDATA%\Programs\Kyluat</code></td>
                  <td data-label="Khi nào có">Khi chạy bộ cài</td>
                  <td data-label="Hoàn tác">Add or remove programs, không đòi quyền quản trị</td>
                </tr>
                <tr>
                  <td><code>data\enforcer.db</code> và <code>data\backups\</code></td>
                  <td data-label="Khi nào có">Lần chạy đầu, rồi mỗi ngày</td>
                  <td data-label="Hoàn tác">Xóa thư mục <code>data</code> là mất hết lịch sử</td>
                </tr>
                <tr>
                  <td>Scheduled Task <code>CaiNghienEnforcer</code></td>
                  <td data-label="Khi nào có">Khi bạn bấm giữ cho app tự bật lại</td>
                  <td data-label="Hoàn tác">Nút Tắt bảo vệ, hoặc <code>Kyluat-cli.exe turn-off</code></td>
                </tr>
                <tr>
                  <td>DNS của card mạng trỏ về <code>127.0.0.1</code></td>
                  <td data-label="Khi nào có">Chỉ khi bật chặn web (cần Administrator)</td>
                  <td data-label="Hoàn tác">Tắt bảo vệ đọc thẳng card mạng rồi trả DNS về máy; nếu bộ lọc chết giữa chừng, app tự trả DNS trong khoảng hai phút</td>
                </tr>
                <tr>
                  <td>Chính sách DoH của Chrome và Edge trong registry</td>
                  <td data-label="Khi nào có">Chỉ khi bật chặn web (cần Administrator)</td>
                  <td data-label="Hoàn tác">Tắt bảo vệ trả về giá trị cũ của từng trình duyệt</td>
                </tr>
                <tr>
                  <td>Rule tường lửa <code>CaiNghienPhone8766</code></td>
                  <td data-label="Khi nào có">Chỉ khi ghép nối điện thoại, áp dụng cho mạng riêng tư</td>
                  <td data-label="Hoàn tác">Tắt bảo vệ xóa rule này</td>
                </tr>
                <tr>
                  <td>Ảnh màn hình, chỉ trong bộ nhớ</td>
                  <td data-label="Khi nào có">Chỉ khi bật <strong>Chặn ảnh 18+</strong>, mặc định tắt</td>
                  <td data-label="Hoàn tác">Tắt công tắc là dừng ngay; không có ảnh nào được ghi ra đĩa</td>
                </tr>
                <tr>
                  <td>Thông báo nền <strong>Trợ năng đang tắt</strong> trên Android</td>
                  <td data-label="Khi nào có">Chỉ khi bảo vệ đang bật mà Trợ năng tắt; công tắc bật sẵn từ 3.26</td>
                  <td data-label="Hoàn tác">Bật lại Trợ năng, gạt công tắc <strong>Tự mở khi mở khoá máy</strong>, hoặc bấm <strong>Tắt nhắc</strong> ngay trên thông báo</td>
                </tr>
                <tr>
                  <td>Kênh tin Bạn đồng hành trên <code>ntfy.sh</code></td>
                  <td data-label="Khi nào có">Chỉ khi bạn tự tạo lời mời, mặc định tắt</td>
                  <td data-label="Hoàn tác">Ngừng chia sẻ qua cổng cam kết 60 giây; tin cuối gửi xong thì tên kênh bị xoá khỏi máy</td>
                </tr>
                <tr>
                  <td>Lối tắt Start Menu và màn hình nền</td>
                  <td data-label="Khi nào có">Khi chạy bộ cài</td>
                  <td data-label="Hoàn tác">Bộ gỡ xóa cả hai</td>
                </tr>
              </tbody>
            </table>
          </div>
          <p className="note">
            <Icon name="lock" />
            <span>App không sửa file <code>hosts</code>, không cài service hay driver, không chạm kernel, không đọc file ảnh hay tài liệu của bạn. Khi bạn bật <strong>Chặn ảnh 18+</strong>, app chỉ đọc pixel của cửa sổ trình duyệt đang mở trong bộ nhớ; không ghi ảnh ra đĩa, không gửi lên mạng. Ngoài thư mục cài, bộ cài chỉ thêm lối tắt Start Menu và một mục trong Add or remove programs; bộ gỡ xóa cả hai.</span>
          </p>
        </div>
      </section>

      <section className="alt">
        <div className="wrap">
          <div className="head">
            <p className="eyebrow">Mạch mạng</p>
            <h2>Có gì đi ra ngoài</h2>
          </div>
          <div className="grid two">
            <div className="card">
              <h3>Trong mạng nhà</h3>
              <p>Khi bạn bật ghép nối, máy tính quảng bá dịch vụ <code>KyLuat-</code> bằng mDNS và mở cổng <code>8766</code> cho điện thoại trong cùng mạng. Hai thiết bị đổi dữ liệu với nhau bằng mã ghép nối bạn vừa quét.</p>
            </div>
            <div className="card">
              <h3>Ra ngoài internet</h3>
              <p>Khi chặn web đang bật, trình phân giải cục bộ hỏi DNS công cộng cho những tên miền không bị chặn, mặc định là <code>1.1.1.1</code> rồi <code>8.8.8.8</code>, đổi sang <code>94.140.14.14</code> và <code>94.140.14.15</code> của bộ lọc gia đình AdGuard khi bạn bật luật 18+. Trên Android, bộ lọc 18+ cũng gửi đúng câu hỏi DNS tới hai địa chỉ AdGuard đó.</p>
              <p>Ngoài DNS, bản Android còn gọi <code>api.github.com</code> mỗi ngày một lần nếu bạn để bật tự kiểm tra bản mới. Từ bản 3.20, bộ đếm bài tập dùng MediaPipe Pose Landmarker (Apache-2.0) chạy hoàn toàn trên máy và không gửi số liệu đi đâu; các bản 3.17–3.19 dùng Google ML Kit có gửi số liệu sử dụng, hiệu năng và thông tin kỹ thuật của thiết bị/app tới Google (ảnh và kết quả nhận diện không gửi). Xem <a href="https://developers.google.com/ml-kit/android-data-disclosure">công bố dữ liệu của ML Kit</a> cho các bản cũ.</p>
              <p>Từ 3.26, nếu bạn bật <strong>Bạn đồng hành</strong> thì app gửi tin tới <code>ntfy.sh</code>, một dịch vụ thông báo đẩy công cộng và miễn phí. Đây là máy chủ của bên thứ ba, không phải của tác giả, và mặc định tắt. Không bật thì không có kết nối nào tới đó.</p>
            </div>
          </div>
          <p className="note warn">
            <Icon name="alert" />
            <span>Vì đường đó tồn tại, bật chặn web đồng nghĩa nhà cung cấp DNS của bạn chuyển từ nhà mạng sang Cloudflare hoặc Google, và sang AdGuard Family khi luật 18+ bật. Tắt chặn web là trả về cũ.</span>
          </p>
          <div className="block below">
            <h3>Tự kiểm tra bản mới gửi gì</h3>
            <p>Bản Android đọc danh sách bản phát hành công khai trên GitHub, giống mở trang release bằng trình duyệt. GitHub thấy địa chỉ IP và tên app gửi kèm; không có mã thiết bị, không danh sách app, không số liệu sử dụng.</p>
            <p>Khi bạn bấm Cập nhật, app tải đúng file <code>kyluat-android-vX.apk</code> của repo này. Android kiểm tra chữ ký trước khi cài nên file ký bằng key khác bị từ chối, và bạn vẫn phải xác nhận trong hộp thoại cài đặt của hệ thống.</p>
            <p>Tắt ở <strong>Cài đặt</strong> → <strong>Cập nhật</strong> → <strong>Tự kiểm tra bản mới</strong>. Bản Windows không có cơ chế này, exe không tự tải gì.</p>
          </div>
          <div className="block below">
            <h3>Bạn đồng hành gửi gì, và ai đọc được</h3>
            <p>Tin chỉ gồm bốn loại: bạn vừa tắt bảo vệ hoặc nới luật, chuỗi ngày bị gãy hoặc vừa dùng một ngày cứu, tổng kết cuối ngày (chuỗi, điểm học, số phút mạng xã hội đã dùng), và một tin nhắc lúc 21 giờ khi ngày sắp gãy. Không có tên ứng dụng, không có nội dung màn hình, không có ảnh, không có vị trí, không có danh bạ.</p>
            <p>Tên kênh là một dãy 24 ký tự ngẫu nhiên sinh trên máy và được mã hoá trong Android Keystore. Nhưng <code>ntfy.sh</code> là kênh công cộng: <strong>ai biết tên kênh đều đọc được tin</strong>, không cần mật khẩu. Vì vậy chỉ gửi link cho đúng người bạn muốn chia sẻ, đừng đăng công khai. Máy chủ ntfy thấy địa chỉ IP của điện thoại và nội dung tin; app không gửi thêm mã thiết bị nào.</p>
            <p>Tắt ở <strong>Cài đặt</strong> → <strong>Bạn đồng hành</strong> → <strong>Ngừng chia sẻ</strong>, qua cổng cam kết 60 giây như mọi luật nới khác. Người ấy nhận một tin cuối, rồi tên kênh bị xoá khỏi máy; link cũ không dùng lại được. Tin chưa gửi được thì nằm trong hàng đợi tối đa 48 giờ, quá hạn bị bỏ chứ không gửi dồn.</p>
          </div>
        </div>
      </section>

      <section>
        <div className="wrap">
          <div className="head">
            <p className="eyebrow">Cảnh báo của Windows</p>
            <h2>Vì sao SmartScreen vẫn chặn một lần</h2>
          </div>
          <div className="prose">
            <p>
              File phát hành chưa mua chứng chỉ chữ ký số, nên Windows không biết ai làm ra nó và hiện "Unknown publisher". Đây là hành vi bình thường của phần mềm cá nhân, không phải bằng chứng app có hại.
            </p>
            <p>
              Một lý do nữa: exe được gói bằng PyInstaller, một định dạng hay bị công cụ diệt virus đoán mò vì nó giải mã mã thực thi lúc chạy. Tỷ lệ báo nhầm cao hơn nhiều so với app cài bằng MSI đã ký.
            </p>
            <ul>
              <li>Tải từ <a href="https://github.com/HairBaconGamming/kyluat/releases">GitHub Releases</a> của repo chính thức, không tải từ link gọn hay file đính kèm trong chat.</li>
              <li>So SHA-256 với dãy ở <a href="/tai-nguyen">trang Tải về</a> trước khi chạy.</li>
              <li>Còn nghi thì chạy trong máy ảo hoặc một tài khoản Windows trắng trước.</li>
              <li>Đừng tắt Windows Defender để app chạy. Nếu Defender chặn hẳn, gửi file cho Microsoft ở mục "Report a false positive".</li>
            </ul>
          </div>
        </div>
      </section>

      <section className="alt">
        <div className="wrap">
          <div className="head">
            <p className="eyebrow">Tự kiểm chứng</p>
            <h2>Năm lệnh trong PowerShell</h2>
            <p className="lede">Chạy sau khi cài để xem app đã để lại những gì. Mở PowerShell thường, không cần quyền quản trị.</p>
          </div>
          <pre className="code"><code>{`# 1. Dung lượng và dấu vân tay của bộ cài
certutil -hashfile "$env:USERPROFILE\\Downloads\\KYLUAT-Setup-v1.9.exe" SHA256

# 2. App cài ở đâu, trong đó có những file nào
Get-ChildItem "$env:LOCALAPPDATA\\Programs\\Kyluat"

# 3. Task tự bật lại, nếu có thì mới thấy
schtasks /Query /TN CaiNghienEnforcer

# 4. Rule tường lửa cho điện thoại
netsh advfirewall firewall show rule name=CaiNghienPhone8766

# 5. DNS hiện tại của card mạng đang lên internet
Get-DnsClientServerAddress -AddressFamily IPv4`}</code></pre>
          <p className="note">
            <Icon name="info" />
            <span>Câu 3, 4 và 5 trả về trống hoặc là DNS nhà mạng khi bạn chưa bật tính năng tương ứng.</span>
          </p>
        </div>
      </section>

      <section>
        <div className="wrap">
          <div className="head">
            <p className="eyebrow">Android</p>
            <h2>Bộ lọc 18+ có dùng VPN, và chỉ làm đúng một việc</h2>
            <p className="lede">Android không cho app chặn trang web theo kiểu của Windows. Cách duy nhất hợp lệ là một đường hầm chỉ nhận truy vấn DNS. Nó là tuỳ chọn: không gạt công tắc ở tab <strong>Bảo vệ</strong> thì máy không đổi gì.</p>
          </div>
          <div className="grid three">
            <div className="card">
              <h3>Chỉ đúng truy vấn DNS</h3>
              <p>Đường hầm chỉ mang gói tin gửi tới một địa chỉ DNS nội bộ giả định. Ảnh, video, tin nhắn và mọi app khác vẫn ra Wi-Fi như cũ, không đi qua ngả nào khác.</p>
            </div>
            <div className="card">
              <h3>Không giữ nội dung</h3>
              <p>Câu hỏi DNS chỉ đi qua bộ nhớ trong lúc trả lời. App không ghi lịch sử truy vấn, không dựng biểu mẫu, không có máy chủ của tác giả; nơi phân giải nhờ tới là AdGuard Family, một DNS lọc công cộng.</p>
            </div>
            <div className="card">
              <h3>Tự rút khi có vấn đề</h3>
              <p>Bốn lần hỏi trong nửa phút mà không máy chủ nào trả lời thì đường hầm bị tháo, DNS máy về bình thường và app không tự bật lại. Thà chưa chặn còn hơn mất mạng.</p>
            </div>
          </div>
          <p className="note">
            <Icon name="info" />
            <span>Đây là lớp lọc tên miền: nội dung nằm trong YouTube hoặc trong một trang được phép, hoặc trình duyệt tự bật DoH, không đi qua bộ lọc. Danh sách mở rộng tham khảo BlockNSFW (MIT).</span>
          </p>
          <p className="note warn">
            <Icon name="alert" />
            <span>Tắt bằng một chạm: nút <strong>Tắt bộ lọc</strong> trên thông báo, công tắc ở tab <strong>Bảo vệ</strong>, hoặc màn <strong>Tắt bảo vệ</strong> trong app. Muốn kiểm từ hệ thống, mở Cài đặt → Mạng và Internet → VPN và tắt Kỷ luật ở đó. Cần Android 8.1 trở lên.</span>
          </p>
        </div>
      </section>

      <section>
        <div className="wrap">
          <div className="head">
            <p className="eyebrow">Nhận diện ảnh</p>
            <h2>Lớp thứ hai chỉ đọc đúng chỗ, và không giữ ảnh</h2>
            <p className="lede">DNS không thấy nội dung bên trong một trang đã mở. Lớp nhận diện ảnh bổ sung khoảng trống đó, nhưng là tuỳ chọn và mặc định tắt.</p>
          </div>
          <div className="grid three">
            <div className="card">
              <h3>Đúng phạm vi</h3>
              <p>Trên Windows, nó chỉ chụp cửa sổ trình duyệt đang ở phía trước. Trên Android 11+, nó chỉ đọc màn hình khi app đang mở là trình duyệt, YouTube hoặc app mạng xã hội bạn đã chọn — không quét ngân hàng, tin nhắn hay ảnh riêng.</p>
            </div>
            <div className="card">
              <h3>Không lưu, không gửi</h3>
              <p>Mô hình chạy ngay trên máy. Ảnh chỉ nằm trong bộ nhớ trong lúc chấm điểm, không ghi ra file, không có máy chủ của tác giả. Mô hình lấy từ Déchaîner, giấy phép Apache-2.0; văn bản giấy phép đi kèm bản cài.</p>
            </div>
            <div className="card">
              <h3>Tự nhường khi có lỗi</h3>
              <p>Không xin được ảnh hoặc mô hình lỗi thì bỏ qua lần quét và tạm dừng 5 phút. Trên Android, app đưa bạn về màn hình chính khi phát hiện; tắt công tắc là dừng ngay, không chờ 60 giây.</p>
            </div>
          </div>
          <p className="note warn">
            <Icon name="alert" />
            <span>Có thể nhận nhầm ảnh bơi lội hoặc em bé. Windows chỉ thấy cửa sổ trình duyệt; Android chỉ thấy màn hình đang hiển thị và cần Android 11 trở lên. Video bị DRM làm đen hoặc đoạn hình ngắn hơn nhịp quét có thể lọt. Đây là lớp giảm thiểu, không phải bảo đảm tuyệt đối.</span>
          </p>
        </div>
      </section>

      <section className="alt" id="camera-bai-tap">
        <div className="wrap">
          <div className="head">
            <p className="eyebrow">Camera bài tập · Android 3.26</p>
            <h2>Đếm động tác trên máy, không lưu hình ảnh</h2>
          </div>
          <div className="prose">
            <p>Quyền <strong>Camera</strong> là tuỳ chọn, dùng để quét mã ghép nối hoặc đếm chống đẩy, squat và plank. Màn bài tập chỉ mở camera sau khi bạn bấm <strong>Bắt đầu</strong>; không xin quyền micro, không quay video, không đọc ảnh có sẵn. Mô hình nhận diện được đóng gói trong APK.</p>
            <p>Bấm <strong>Dừng</strong>, chuyển sang app khác (kể cả chia đôi màn hình), xoay máy khi màn hình tự xoay, khoá máy hoặc gặp lỗi nhận diện là dừng đếm và tắt camera. Nếu đã khoá xoay màn hình, xoay máy chỉ bỏ nhịp đang dở rồi đếm tiếp theo hướng mới. Bạn luôn rời màn tập được; từ chối quyền không ảnh hưởng tính năng khác. Điểm đã nhận được giữ lại, phần động tác hoặc 10 giây plank còn dở không được cộng.</p>
            <p>Ảnh và kết quả nhận diện được xử lý ngay trên điện thoại, không gửi tới tác giả hay Google. Từ 3.20, bộ nhận diện là <strong>MediaPipe Pose Landmarker (Apache-2.0) chạy hoàn toàn cục bộ, không có telemetry</strong>; chống đẩy dùng góc 2D ở bên hông và ưu tiên khớp 3D khi nhìn chếch hoặc chính diện; hai nguồn giữ lịch sử riêng để không trộn góc khi đổi nhãn. Các bản 3.17–3.19 dùng Google ML Kit, SDK này có gửi số liệu sử dụng, hiệu năng, thông tin thiết bị/app và mã định danh kỹ thuật tới Google; chi tiết trong <a href="https://developers.google.com/ml-kit/terms">điều khoản ML Kit</a> và <a href="https://developers.google.com/ml-kit/android-data-disclosure">công bố dữ liệu SDK Android</a>. Giọng sửa tư thế dùng bộ đọc chữ có sẵn của máy (TTS), không gửi âm thanh đi.</p>
            <p>Bộ đếm chưa được kiểm chứng trên điện thoại thật. Góc đặt máy, thiếu sáng và khuất người có thể làm đếm sai; đây không phải công cụ đánh giá y khoa hay bảo đảm tư thế an toàn. Từ 3.19, khớp được làm mượt và giữ tối đa 400ms khi mất dấu thoáng qua; từ 3.21, khung xương overlay chiếu đúng hệ tọa độ khung nhìn và chống đẩy chỉ cần nửa người trên (vai, khuỷu tay, cổ tay, hông) với thân gần song song sàn. Từ 3.22, overlay vẽ đủ khớp của cả hai bên và chống đẩy đếm theo mỗi lần hạ đủ sâu rồi đẩy lên, không bắt buộc duỗi thẳng tay hết cỡ, có khoảng nghỉ 300ms để chống đếm lặp khi nảy người. Từ 3.23, chống đẩy giữ một luồng theo dõi thân trên khi chân khuất hoặc tay bị che thoáng qua; plank chấp nhận lệch tư thế vừa phải thay vì đòi một đường thẳng hoàn hảo. Từ 3.24, app đọc hướng cầm máy bằng cảm biến gia tốc (không cần quyền) và xoay khung hình cho thẳng trước khi nhận diện; máy gần nằm phẳng thì app ngừng đếm và nhắc dựng máy đứng hơn, máy không có cảm biến thì chạy như bản cũ. Ở góc bên hông, chống đẩy chỉ được tính khi vai thật sự hạ xuống, nên khớp tay nhận nhầm không tạo lần đếm giả. Từ 3.25, chống đẩy và plank được kiểm so với mặt sàn với ngưỡng nới rộng: chống đẩy cần vai hạ đủ so với chiều dài cả cánh tay và thân chỉ nghiêng nhẹ; plank cần thân gần song song sàn, cánh tay trên đủ đứng và hông không võng hay chổng quá mức. Sai tiêu chí thì app không đếm và hiện câu sửa, không khoá hay chặn gì. Đặt máy nghiêng làm số đo độ nghiêng thân lệch theo. Nới điều kiện đếm không có nghĩa tư thế đã được xác nhận an toàn. Phần này chạy trên máy và không thêm quyền nào.</p>
          </div>
        </div>
      </section>

      <section id="nhac-tro-nang">
        <div className="wrap">
          <div className="head">
            <p className="eyebrow">Nhắc bật Trợ năng · Android 3.26</p>
            <h2>Tự mở khi mở khoá máy, và cái giá của nó</h2>
            <p className="lede">Trợ năng tắt thì Kỷ luật không còn biết app nào đang mở, tức là bảo vệ hở. Từ 3.26, app tự mở lại sau khi bạn mở khoá máy để nhắc. Công tắc nằm ở <strong>Cài đặt</strong> → <strong>Quyền</strong> → <strong>Tự mở khi mở khoá máy</strong>, bật sẵn.</p>
          </div>
          <div className="grid three">
            <div className="card">
              <h3>Vì sao phải có thông báo nền</h3>
              <p>Android không phát sự kiện mở khoá cho app khai báo sẵn trong manifest; muốn nghe thì phải có một tiến trình còn sống. Nên app chạy một service nền và Android buộc nó hiện thông báo <strong>Trợ năng đang tắt</strong>. Hai quyền thêm vào là <code>FOREGROUND_SERVICE</code> và <code>FOREGROUND_SERVICE_SPECIAL_USE</code>, cả hai đều cấp lúc cài, không hỏi lại. Thông báo tự mất khi bạn bật lại Trợ năng.</p>
            </div>
            <div className="card">
              <h3>Không mở đè thứ gì</h3>
              <p>App chỉ tự mở khi bảo vệ đang bật mà Trợ năng tắt, máy đã hết khoá, không có cuộc gọi đang nghe hay đang đổ chuông, và Kỷ luật không sẵn trên màn hình. Bấm sang màn hình Cài đặt thì app để bạn yên 5 phút. Chủ động tắt bảo vệ hoặc đang ở bước thiết lập đầu tiên thì không nhắc. Đây là lời nhắc, không phải lớp chặn: bạn vẫn bấm Về được ngay.</p>
            </div>
            <div className="card">
              <h3>Tắt là hết</h3>
              <p>Gạt công tắc, hoặc bấm <strong>Tắt nhắc</strong> ngay trên thông báo, là service dừng và thông báo biến mất. Không có receiver khởi động cùng máy, nên khởi động lại điện thoại là nhắc ngừng; nó chạy lại từ lần mở Kỷ luật kế tiếp. Máy hãng nào dọn nền gắt thì nhắc có thể bị dọn theo — mở app một lần là dựng lại.</p>
            </div>
          </div>
          <p className="note warn">
            <Icon name="alert" />
            <span>Service này không chặn app, không đọc màn hình, không giữ chính sách hệ thống và không có đường nào tự khoá bạn ra ngoài. Nó chỉ mở lại chính Kỷ luật. Phần tự mở chưa được kiểm chứng trên điện thoại thật, vì dự án không chạy emulator hay adb.</span>
          </p>
        </div>
      </section>

      <section className="alt">
        <div className="wrap">
          <div className="head">
            <p className="eyebrow">Chặn gỡ cài đặt</p>
            <h2>Một bước cản tuỳ chọn, không phải khoá vĩnh viễn</h2>
            <p className="lede">Mặc định tính năng này tắt. Bật thì Android hỏi lại khi bạn gỡ Kỷ luật, và bạn luôn tắt được quyền đó trong Cài đặt hệ thống.</p>
          </div>
          <div className="grid three">
            <div className="card">
              <h3>Chỉ khi bạn bật</h3>
              <p>App đăng ký làm trình quản lý thiết bị nhưng không giữ policy nào: không khoá máy, không xoá dữ liệu, không đổi mật khẩu. Không dùng Device Owner.</p>
            </div>
            <div className="card">
              <h3>Android luôn cho tắt</h3>
              <p>Quyền này nằm trong Cài đặt → Bảo mật → Quản lý thiết bị. App không chặn màn Cài đặt và không có đường nào để tự khoá bạn ra ngoài.</p>
            </div>
            <div className="card">
              <h3>Tắt bảo vệ là nhả hết</h3>
              <p>Tắt bảo vệ trong app cũng tắt luôn quyền quản lý. Gỡ app thì Android huỷ VPN, lớp phủ và Trợ năng theo tiến trình, không còn gì chặn máy.</p>
            </div>
          </div>
          <p className="note warn">
            <Icon name="alert" />
            <span>Android không cho app tự đặt thời gian chờ hay ô gõ cam kết vào hộp thoại gỡ của hệ thống. Bước cản hợp pháp duy nhất là quyền quản lý thiết bị ở trên; app cố tình không dùng Device Owner để bạn không bao giờ bị khoá vĩnh viễn.</span>
          </p>
        </div>
      </section>

      <section>
        <div className="wrap">
          <div className="head">
            <p className="eyebrow">Giới hạn thật lòng</p>
            <h2>Những điều app không làm được</h2>
          </div>
          <div className="grid three">
            <div className="card">
              <h3>Không chống được người quyết tâm</h3>
              <p>Bạn đổi DNS thủ công hoặc xóa task bằng quyền quản trị là chặn web hết tác dụng. App chỉ giữ bạn bằng một đoạn cam kết gõ tay và thời gian chờ.</p>
            </div>
            <div className="card">
              <h3>Không mã hóa dữ liệu</h3>
              <p>Ai dùng tài khoản Windows của bạn sẽ đọc được lịch sử chặn và sổ tay. Đặt mật khẩu mở máy là lớp bảo vệ duy nhất.</p>
            </div>
            <div className="card">
              <h3>Không có bảo hành</h3>
              <p>Dự án cá nhân, không nhà hỗ trợ, không cam kết tương thích với mọi bản Windows. Có lỗi thì mở issue trên GitHub.</p>
            </div>
          </div>
          <div className="actions below-lg">
            <a className="btn primary" href="/tai-nguyen">Tải về</a>
            <a className="btn" href="/huong-dan">Hướng dẫn cài đặt</a>
          </div>
        </div>
      </section>
    </main>
  );
}
