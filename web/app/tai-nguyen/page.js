import Icon from "@/components/icon";
import { WINDOWS, WINDOWS_ZIP, ANDROID } from "@/lib/site";

export const metadata = {
  title: "Tải về",
  description:
    "Tải Kỷ luật cho Windows và Android. Kèm dung lượng, mã SHA-256 và cách vượt cảnh báo SmartScreen, Play Protect.",
  alternates: { canonical: "/tai-nguyen" },
  openGraph: {
    title: "Tải về Kỷ luật cho Windows và Android",
    description: "Ba file, có dung lượng và SHA-256 để bạn tự kiểm tra.",
    url: "/tai-nguyen",
  },
};

export default function Page() {
  return (
    <main id="main">
      <section className="hero compact">
          <div className="wrap">
            <div>
              <p className="eyebrow">Tải về</p>
              <h1>Ba file, có số để kiểm tra</h1>
              <p className="lede below">File phát hành nằm trên GitHub. Sau khi tải, chạy <code>certutil -hashfile ten_file SHA256</code> rồi so với dãy bên dưới.</p>
            </div>
          </div>
        </section>

        <section className="alt tight" id="windows">
          <div className="wrap">
            <div className="panel">
              <div className="top">
                <span className="ico"><Icon name="desktop" /></span>
                <div>
                  <h3>Windows 10 và 11, bản 64-bit</h3>
                  <p className="lede sm">Chạy <code>KYLUAT-Setup-v1.9.exe</code>: app cài vào thư mục của riêng bạn, có lối tắt trong Start Menu, gỡ bằng Add or remove programs. Không đòi quyền quản trị, không cần cài Python.</p>
                </div>
              </div>
              <div className="files">
                <div className="file">
                  <span className="name">{WINDOWS.file}</span>
                  <span className="meta">{`${WINDOWS.size} · ${WINDOWS.note}`}</span>
                  <span className="meta">SHA-256</span>
                  <span className="hash">{WINDOWS.sha256}</span>
                </div>
                <div className="file">
                  <span className="name">{WINDOWS_ZIP.file}</span>
                  <span className="meta">{`${WINDOWS_ZIP.size} · ${WINDOWS_ZIP.note}`}</span>
                  <span className="meta">SHA-256</span>
                  <span className="hash">{WINDOWS_ZIP.sha256}</span>
                </div>
              </div>
              <div className="grid two">
                <div className="card">
                  <h3>Máy bạn nhận được gì</h3>
                  <ul>
                    <li><code>Kyluat.exe</code> trong <code>%LOCALAPPDATA%\Programs\Kyluat</code>: mở app, không có cửa sổ command prompt chớp lúc khởi động.</li>
                    <li><code>Kyluat-cli.exe</code>: cùng phần mềm nhưng để gõ lệnh, ví dụ <code>.\Kyluat-cli.exe doctor</code>.</li>
                    <li><code>config.toml</code>: luật mẫu, bạn sửa trong app là được. Cài đè bản mới không ghi đè luật cũ.</li>
                    <li>Lần mở đầu tiên có bộ thiết lập: chọn app và trang web, đặt lịch, mục tiêu, bật chặn web và ghép điện thoại.</li>
                    <li><code>data\</code>: lịch sử và sổ tay, chỉ sinh ra khi bạn dùng. Gỡ app vẫn giữ lại.</li>
                  </ul>
                </div>
                <div className="card">
                  <h3>Windows sẽ cảnh báo một lần</h3>
                  <p className="muted">File chưa mua chứng chỉ chữ ký số nên SmartScreen hiện "Unknown publisher". Chọn <strong>More info</strong> rồi <strong>Run anyway</strong> sau khi đã so SHA-256 ở trên. Vì sao file này không phải virus thì giải thích từng câu ở <a href="/an-toan">trang an toàn</a>.</p>
                </div>
              </div>
              <div className="actions">
                <a className="btn primary" href={WINDOWS.url}>Tải bộ cài .exe</a>
                <a className="btn" href={WINDOWS_ZIP.url}>Tải bản nén .zip</a>
                <a className="btn" href="/huong-dan#windows">Xem hướng dẫn cài</a>
              </div>
            </div>
          </div>
        </section>

        <section id="android">
          <div className="wrap">
            <div className="panel">
              <div className="top">
                <span className="ico"><Icon name="phone" /></span>
                <div>
                  <h3>Android 8.0 trở lên</h3>
                  <p className="lede sm">Cài file APK thủ công. Không lên CH Play. APK là file Android, không chạy trên web; trang này chỉ dán link để tải.</p>
                </div>
              </div>
              <div className="file">
                <span className="name">{ANDROID.file}</span>
                <span className="meta">{`${ANDROID.size} · ${ANDROID.note}`}</span>
                <span className="meta">SHA-256</span>
                <span className="hash">{ANDROID.sha256}</span>
              </div>
              <div className="grid two">
                <div className="card">
                  <h3>Cài thế nào</h3>
                  <ul>
                    <li>Mở file vừa tải, cho phép "cài từ nguồn không xác định" nếu máy hỏi.</li>
                    <li>Bật Quyền Trợ năng cho Kỷ luật trong phần Cài đặt điện thoại. Khi bảo vệ đang bật, mở Trợ năng phải qua cổng cam kết 60 giây.</li>
                    <li>Muốn lọc nội dung 18+ thì gạt thêm <strong>Chặn trang người lớn</strong> ở tab <strong>Bảo vệ</strong>; mục này cần Android 8.1 trở lên.</li>
                    <li>Android 11 trở lên có thêm công tắc <strong>Chặn ảnh 18+ trên màn hình</strong>: chỉ đọc màn hình trình duyệt, YouTube và app mạng xã hội bạn chọn, ảnh không lưu và không gửi đi.</li>
                    <li>Đã cài bản cũ thì cài đè được, dữ liệu giữ nguyên. Lần mở đầu tiên vào Cài đặt → Quyền để màn khoá và cổng 60 giây hoạt động; nếu máy đã cài trước 3.28, mở <strong>Lộ trình mạng xã hội</strong> trong <strong>Cài đặt</strong> để xem các ngày tới và nhập lại số ban đầu.</li>
                    <li>Lần mở đầu tiên có bộ thiết lập; mở lại được từ <strong>Cài đặt</strong>.</li>
                    <li>Tự kiểm tra bản mới hằng ngày khi bạn để bật, tắt được trong <strong>Cài đặt</strong>.</li>
                    <li>Từ 3.26 có thẻ <strong>chuỗi ngày kèm ngày cứu</strong> ở tab Hôm nay, <strong>Bạn đồng hành</strong> để chia sẻ tiến độ cho một người (tuỳ chọn, mặc định tắt), và widget <strong>Chuỗi ngày</strong> cho màn hình chính.</li>
                    <li>Từ 3.26, khi bảo vệ bật mà Trợ năng tắt thì mở khoá máy là app tự mở để nhắc. Có một thông báo nền kèm nút <strong>Tắt nhắc</strong>; gạt công tắc <strong>Tự mở khi mở khoá máy</strong> trong <strong>Cài đặt</strong> → <strong>Quyền</strong> là dừng.</li>
                  </ul>
                </div>
                <div className="card">
                  <h3>Play Protect có thể hỏi bạn một lần</h3>
                  <p className="muted">File được ký bằng key phát hành riêng, không phải chữ ký debug, nhưng app không lên CH Play nên Google vẫn chưa nhận ra người gửi. Nếu máy báo "ứng dụng chưa được xác minh", so SHA-256 ở trên rồi chọn cài tiếp.</p>
                </div>
              </div>
              <div className="actions">
                <a className="btn primary" href={ANDROID.url}>Tải file .apk</a>
                <a className="btn" href="/huong-dan#android">Xem hướng dẫn cài</a>
              </div>
            </div>
          </div>
        </section>

        <section className="alt">
          <div className="wrap">
            <div className="head">
              <p className="eyebrow">Phiên bản</p>
              <h2>Lịch sử phát hành</h2>
            </div>
            <div className="block table-wrap">
              <table className="stack timeline">
                <caption>Bản Windows 1.1 là bản đầu tiên có bộ cài đặt.</caption>
                <thead>
                  <tr><th scope="col">Bản</th><th scope="col">Ngày</th><th scope="col">Thay đổi</th></tr>
                </thead>
                <tbody>
                  <tr>
                    <td className="yes">Android 3.28</td>
                    <td>29/12/2026</td>
                    <td><strong>Hạn mức giảm dần từ số bạn nhập, khung giờ tập riêng từng thứ, và màn khoá chặn Trợ năng.</strong> Hạn mức bắt đầu từ số bạn nhập lúc cài, giảm 30 phút mỗi ngày tới khi còn 2 giờ/ngày rồi dừng; đếm từ 0:00 kể cả ngày không mở app, người chưa nhập lấy 2 giờ/ngày, và 120 phút vẫn là sàn chứ không phải mức cố định. Trong khung giờ tập, chưa tập xong thì app bị khoá; đổi khung giờ phải qua cổng cam kết 60 giây. Khi bảo vệ đang bật, mở <strong>Trợ năng</strong> trong Cài đặt cũng phải qua cổng đó; tắt bảo vệ bằng app hay thu hồi quyền thì vẫn 60 giây, còn tắt quyền Trợ năng thì dừng ngay. Có màn <strong>Lộ trình mạng xã hội</strong> trong <strong>Cài đặt</strong> để xem vài ngày tới và nhập lại số ban đầu; qua cổng 60 giây hoặc khi bảo vệ đang tắt. 206 unit test chạy trên JVM, gồm các test cho luật lộ trình, khung giờ và cổng Trợ năng. Chưa kiểm chứng trên điện thoại thật.</td>
                  </tr>

                  <tr>
                    <td className="yes">Android 3.26</td>
                    <td>16/11/2026</td>
                    <td><strong>Bạn đồng hành, chuỗi có ngày cứu, widget màn hình chính và tự mở khi mở khoá máy.</strong> Thẻ chuỗi ở tab <strong>Hôm nay</strong>: một ngày đạt khi có điểm học và không tắt bảo vệ; giữ 7 ngày đạt liên tiếp được tặng 1 ngày cứu (giữ tối đa 2), lỡ ngày thì app tự dùng để chuỗi không gãy, hết ngày cứu mà lỡ thì chuỗi về 0. Ngày đã tắt bảo vệ không được cứu. <strong>Bạn đồng hành</strong> gửi tin qua <code>ntfy.sh</code> cho một người bạn chọn: lúc tắt bảo vệ hoặc nới luật, lúc chuỗi gãy hoặc dùng ngày cứu, tổng kết cuối ngày, và nhắc khoảng 21 giờ khi ngày sắp gãy. Không gửi tên ứng dụng, nội dung màn hình hay ảnh; người nhận không cần cài Kỷ luật. Kênh là công cộng nên ai có link đều đọc được — chỉ gửi riêng. Ngừng chia sẻ qua cổng cam kết 60 giây, người ấy nhận tin cuối rồi kênh bị xoá khỏi máy. Widget <strong>Chuỗi ngày</strong> hiện chuỗi, ngày cứu, phút mạng xã hội còn lại và điểm học; chạm để mở app. Khi bảo vệ đang bật mà Trợ năng tắt, <strong>mở khoá máy là app tự mở</strong> để nhắc (công tắc bật sẵn ở Cài đặt → Quyền), kèm thông báo nền "Trợ năng đang tắt" có nút <strong>Tắt nhắc</strong>; không mở đè cuộc gọi, không mở khi máy còn khoá, và để yên 5 phút sau khi bạn bấm sang màn hình Cài đặt. Thêm hai quyền cấp lúc cài là <code>FOREGROUND_SERVICE</code> và <code>FOREGROUND_SERVICE_SPECIAL_USE</code>; không có receiver khởi động cùng máy nên sau khi khởi động lại, nhắc chạy từ lần mở app kế tiếp. 195 unit test chạy trên JVM. Chưa kiểm chứng trên điện thoại thật.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.25</td>
                    <td>15/11/2026</td>
                    <td><strong>Chống đẩy và plank được kiểm so với mặt sàn, ngưỡng nới rộng.</strong> Ở đáy mỗi nhịp chống đẩy, vai phải hạ ít nhất 8% chiều dài cả cánh tay ở mọi góc nhìn (3.24 là 5% và chỉ ở góc bên hông), và đường vai–hông nghiêng không quá 35° so với sàn. Plank đo so với đường khuỷu tay–cổ chân: thân vai–cổ chân nghiêng không quá 25°, cánh tay trên tạo với sàn ít nhất 40°, hông cao 0,3–1,6 lần độ cao vai. Sai tiêu chí thì không đếm và hiện câu sửa; khớp tay nhảy trong khi vai đứng yên thì không đếm và không nhắc. Đặt máy nghiêng làm số đo độ nghiêng thân lệch theo. Replay video pushup đếm 4/4 và plank 11 giây; các mẫu khác giữ app_test 4/4, 76/76, 87/86, 2/2, 4/4 và squat 7/7. Không thêm quyền hoặc lưu/gửi hình ảnh. Chưa kiểm chứng trên điện thoại thật.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.24</td>
                    <td>14/11/2026</td>
                    <td><strong>Nhận đúng tư thế khi khoá xoay màn hình và đếm chống đẩy bên hông chính xác hơn.</strong> App đọc hướng cầm máy bằng cảm biến gia tốc và xoay khung hình cho thẳng trước khi nhận diện, nên đặt máy nằm ngang khi đã khoá xoay không còn bị báo sai tư thế; máy gần nằm phẳng thì app ngừng đếm và nhắc dựng máy đứng hơn. Ở góc bên hông, chống đẩy được tính khi khuỷu tay gập tới 125° (trước là 100°) và vai hạ ít nhất 5% chiều dài tay, nên khớp tay nhận nhầm khi vai đứng yên không tạo lần đếm giả; góc chếch/chính diện vẫn cần khớp 3D gập tới 100°. Replay video app_test đếm 4/4, đúng thời điểm từng lần (bản cũ đếm 4 nhưng chỉ 1 lần đúng); các mẫu cũ giữ 76/76, 87/86, 2/2, 4/4, 4/4, squat 7/7 và plank 11 giây. Không thêm quyền hoặc lưu/gửi hình ảnh. Chưa kiểm chứng trên điện thoại thật.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.23</td>
                    <td>14/11/2026</td>
                    <td><strong>Chống đẩy và plank dễ nhận hơn khi tư thế chưa hoàn hảo.</strong> Chống đẩy theo dõi thân trên liên tục, không đổi bộ lọc khi chân khuất; tay bị che thoáng qua không còn xoá nhịp, biên độ tối thiểu giảm từ 35° xuống 30°. Góc 2D/3D được theo dõi riêng để đổi góc nhìn không tạo thêm lần đếm. App không nhắc đưa chân vào khung khi chống đẩy. Plank chấp nhận hông, gối và khuỷu tay lệch vừa phải, vẫn loại tư thế đứng, gập người quá mức và tay duỗi thẳng. Replay dữ liệu LIVE_STREAM của pushup5 đếm 4/4; các mẫu cũ giữ kết quả 76/76, 87/86, 2/2, 4/4, squat 7/7 và plank 11 giây. Không thêm quyền hoặc lưu/gửi hình ảnh. Chưa kiểm chứng trên điện thoại thật.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.22</td>
                    <td>14/11/2026</td>
                    <td><strong>Khung xương đủ hai bên + đếm chống đẩy thông minh.</strong> Overlay vẽ đủ 33 khớp của cả hai bên tay và chân thay vì chỉ một bên; nhận diện ưu tiên GPU cho nhanh hơn và tự chuyển về CPU khi máy không hỗ trợ. Chống đẩy không còn bắt buộc duỗi thẳng tay hay giữ một nhịp tối thiểu 800ms: mỗi lần hạ đủ sâu rồi đẩy lên được tính một nhịp, nên tập nhanh (cỡ 1 nhịp/giây) hoặc chưa duỗi hết tay vẫn đếm đúng. Có khoảng nghỉ 300ms giữa hai nhịp để chống nảy, và chỉ đếm lại sau khi đã lên đủ cao nên nghỉ ở đáy rồi đứng lên không bị tính thêm. Squat và plank giữ nguyên. Trên video thử nghiệm: chống đẩy 76/76 và 87/86 (lệch một lần nảy người), squat 7/7, plank 11 giây. Chưa kiểm chứng trên điện thoại thật.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.21</td>
                    <td>13/11/2026</td>
                    <td><strong>Sửa khung xương vẽ sai trên máy thật + chống đẩy linh hoạt.</strong> Khớp overlay trước đây chiếu sai hệ tọa độ nên vẽ lệch khỏi người; nay chiếu thẳng từ ảnh camera vào khung nhìn (FILL_CENTER, lật gương camera trước) nên khung xương bám đúng. Chống đẩy không còn bắt buộc thấy cả chân: chỉ cần vai, khuỷu tay, cổ tay và hông, đặt máy gần bên hông vẫn đếm; đếm được cả góc chính diện khi có khớp 3D, với điều kiện thân gần song song sàn để không đếm nhầm động tác khác. Khi thấy đủ chân vẫn kiểm tra thân thẳng như cũ. Squat/plank giữ nguyên. Giữ tỉ lệ 3/5/10. Chưa kiểm chứng trên điện thoại thật.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.20</td>
                    <td>12/11/2026</td>
                    <td><strong>Bảng đếm thu gọn khi đang tập.</strong> Trong lúc tập, bảng dưới cùng thu thành thanh mỏng (số đếm + điểm + Dừng) để không che bàn chân và khung xương; chạm thanh để mở lại bảng đầy đủ, bấm "Thu gọn bảng" để thu lại. Nếu bàn chân vẫn khuất sau bảng, app hiện và đọc câu nhắc đặt máy xa hơn hoặc nâng camera. Giữ nguyên tỉ lệ 3/5/10 và các sửa nhận diện khớp của 3.19. Thay tầng nhận diện bằng MediaPipe Pose Landmarker (Apache-2.0, chạy cục bộ, không telemetry) với góc khớp 3D không phụ thuộc góc camera; bỏ ML Kit nên APK nhẹ hơn còn 60,60 MB. Chưa kiểm chứng trên điện thoại thật.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.19</td>
                    <td>12/11/2026</td>
                    <td><strong>Sửa nhận diện khớp cho màn tập camera.</strong> Khung xương vẽ đúng hệ tọa độ của khung xem trước thay vì phép đổi tự đoán; khớp được làm mượt, giữ tối đa 400ms khi mất dấu thoáng qua và đổi bên chỉ sau 600ms bằng chứng. Squat không cần thấy tay (khoanh tay vẫn đếm) và đo được góc chính diện bằng độ hạ hông; chống đẩy/plank nhìn chính diện sẽ được hướng dẫn xoay máy. Nhãn góc chỉ đổi sau 600ms ổn định nên không xoá nhịp đang đếm. Tỉ lệ điểm giữ nguyên 3/5/10. Chưa kiểm chứng trên điện thoại thật.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.18</td>
                    <td>11/11/2026</td>
                    <td><strong>Màn tập camera toàn màn hình, đa góc và giọng sửa tư thế.</strong> Camera tràn màn hình, tự nhận góc bên hông / chính diện / chếch 45°; giọng tiếng Việt chỉ đọc câu sửa tư thế khi chưa ổn (tắt được bằng nút loa, máy thiếu giọng thì còn chữ). Đổi tỉ lệ điểm: 3 chống đẩy = 1 điểm, 5 squat = 1 điểm, 10 giây plank = 1 điểm. Camera vẫn chỉ bật khi bấm Bắt đầu, dừng khi rời màn; ảnh không lưu/gửi, SDK ML Kit có gửi số liệu kỹ thuật tới Google. Chưa kiểm chứng trên điện thoại thật.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.17</td>
                    <td>11/11/2026</td>
                    <td><strong>Điểm theo thời gian và bài tập camera.</strong> Phiên tập trung 25/45/60 phút = 25/50/70 điểm; buổi tập 10/20/30/45/60 phút liên tục = 20/40/50/70/100 điểm (chỉ cộng phần chênh). Thêm chống đẩy 1 cái = 1 điểm, mỗi 2 squat = 2 điểm, mỗi 5 giây plank = 1 điểm. Camera chỉ bật khi bấm Bắt đầu, dừng khi rời màn; ảnh không lưu/gửi, SDK ML Kit có gửi số liệu kỹ thuật tới Google. Bộ đếm chưa được kiểm chứng trên điện thoại thật.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.16</td>
                    <td>10/11/2026</td>
                    <td><strong>Điểm học chỉ đến từ phiên tập trung.</strong> Hoàn thành một phiên tập trung — trên điện thoại hay trên máy tính đã ghép — được 25 điểm, đổi ra phút quỹ thưởng; bỏ hết cách cộng điểm bằng không chạm điện thoại và bằng app AI, nên Trợ năng không còn theo dõi thao tác chạm. Trợ năng chỉ nhận sự kiện đổi cửa sổ như bản 3.14, và mọi lỗi trong service được nuốt lại để Android không tắt quyền.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.15</td>
                    <td>08/11/2026</td>
                    <td><strong>Quỹ là của cả ngày.</strong> Mở app mạng xã hội là thời gian lướt trừ vào quỹ ngay, bỏ hẳn bước xin <em>Nghỉ có kiểm soát</em>; màn khoá chỉ còn hiện khi đang tập trung hoặc đã hết quỹ, và không còn tự ẩn vì chính cửa sổ của app. Đồng hồ đếm ngược nhỏ hiện số phút quỹ còn lại khi bạn đang lướt và đếm tới 10 phút khi đang tập. Điểm học thưởng thêm quỹ: 1 phút không chạm điện thoại = 5 điểm, 1 phút trong app AI (Gemini, ChatGPT, Claude...) = 2 điểm, 5 điểm đổi được 1 phút quỹ, trần 120 phút mỗi ngày. Mọi thao tác nới lỏng dùng chung một cổng cam kết 60 giây: mở một lần là chỉnh được hết trong 10 phút.</td>
                  </tr>
                  <tr>
                    <td className="yes">Windows 1.9</td>
                    <td>04/11/2026</td>
                    <td><strong>Không để mất mạng vì bộ lọc chết.</strong> Máy chỉ trỏ DNS về bộ lọc khi bộ lọc đã trả lời được, và nếu bộ lọc dừng giữa chừng thì app tự trả DNS về máy trong khoảng hai phút rồi báo cho bạn biết. Nút <strong>Tắt bảo vệ</strong> và lệnh gỡ đọc thẳng card mạng, nên cứu được máy kể cả khi dữ liệu app bị mất dấu; màn hình hiện ô đỏ khi mạng đang bị chặn. Chạy nhầm bản Python giờ hiện câu hướng dẫn thay vì lỗi kỹ thuật.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.14</td>
                    <td>03/11/2026</td>
                    <td>Lịch focus trên máy tính không còn khoá điện thoại: chỉ phiên bật tay mới chặn app và cấm tiêu quỹ, nên <strong>Nghỉ có kiểm soát</strong> mở được bình thường; khi vẫn bị chặn thì hộp thoại nêu đúng nguyên nhân. Nút <strong>Tắt bảo vệ</strong> thay bằng công tắc <strong>Bảo vệ</strong>, tắt vẫn phải qua 3 bước cản. Tự cập nhật lấy bản APK lớn nhất trong release và kiểm tra mỗi 12 giờ dù không mở app. Sửa icon bị ẩn trong ô app.</td>
                  </tr>
                  <tr>
                    <td className="yes">Windows 1.8</td>
                    <td>03/11/2026</td>
                    <td>Thêm công tắc <strong>Chặn ảnh 18+ trên trình duyệt</strong>: mô hình chạy trên máy đọc cửa sổ trình duyệt đang mở, thu nhỏ cửa sổ khi phát hiện. Ảnh không lưu, không gửi đi; lệnh kiểm tra <code>adult visual</code>.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.12</td>
                    <td>03/11/2026</td>
                    <td>Thêm <strong>Chặn ảnh 18+ trên màn hình</strong> cho Android 11+: chỉ đọc trình duyệt, YouTube và app mạng xã hội đã chọn, đưa về màn hình chính khi phát hiện. Model 17 MB làm APK tăng lên khoảng 27 MB.</td>
                  </tr>
                  <tr>
                    <td className="yes">Windows 1.7</td>
                    <td>02/11/2026</td>
                    <td>Danh sách 18+ mở rộng lên 204.935 tên miền (nguồn BlockNSFW, MIT), thêm nút <strong>Kiểm tra chặn thử</strong> và lệnh <code>adult test</code>.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.11</td>
                    <td>02/11/2026</td>
                    <td>Cùng danh sách lớn; sửa đường hầm DNS để không làm hỏng YouTube: xử lý truy vấn song song và hạ EDNS về 1232 để tránh chuyển sang TCP.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.10</td>
                    <td>02/11/2026</td>
                    <td>Sửa nhận diện quyền Trợ năng (Android lưu tên service dạng rút gọn), sửa icon app phình to, và làm lại bước chọn app: ô tìm, icon 38dp, công tắc và phụ đề "Ứng dụng đã cài" cho app ngoài nhóm mạng xã hội.</td>
                  </tr>
                  <tr>
                    <td className="yes">Windows 1.6</td>
                    <td>02/11/2026</td>
                    <td>Thêm nút <strong>Bật chặn web</strong> ngay dưới công tắc 18+ ở màn Bảo vệ, kèm trạng thái Cần bật hoặc Đang bật.</td>
                  </tr>
                  <tr>
                    <td className="yes">Windows 1.5</td>
                    <td>02/11/2026</td>
                    <td>Sửa bộ cài: đóng cưỡng bức tiến trình Kỷ luật đang chạy trước khi cài đè, không còn hộp thoại "unable to close applications" giữa chừng.</td>
                  </tr>
                  <tr>
                    <td className="yes">Windows 1.4</td>
                    <td>02/11/2026</td>
                    <td>Bộ thiết lập lần đầu: chọn app và web, đặt lịch, mục tiêu, bật chặn web và ghép điện thoại. Công tắc 18+ tắt được sau 60 giây suy nghĩ, mở lại wizard từ Cài đặt.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.9</td>
                    <td>02/11/2026</td>
                    <td>Bộ thiết lập lần đầu, tự kiểm tra bản mới hằng ngày, mục Thông tin app và bước cản gỡ cài đặt tuỳ chọn. Sửa công tắc 18+ không tắt được, màn khoá chớp khi mở app và hiện quỹ tiêu dần trong phiên nghỉ.</td>
                  </tr>
                  <tr>
                    <td className="yes">Windows 1.2</td>
                    <td>02/11/2026</td>
                    <td>Luật chặn nội dung 18+ chạy suốt ngày đêm: 81 tên miền có sẵn, công tắc ở màn <strong>Bảo vệ</strong>, thêm lệnh <code>Kyluat-cli.exe adult on|off|status</code>.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.7</td>
                    <td>02/11/2026</td>
                    <td>Cùng danh sách 18+ đó, lọc qua một đường hầm chỉ mang truy vấn DNS. Cần Android 8.1 trở lên và tự rút khi không gọi được máy chủ phân giải.</td>
                  </tr>
                  <tr>
                    <td className="yes">Windows 1.1</td>
                    <td>01/11/2026</td>
                    <td>Bộ cài riêng, gỡ sạch bằng Add or remove programs. Sửa lỗi app chết ngay khi mở (<code>WinError 50</code>), không còn cửa sổ command prompt chớp lúc mở app, tách <code>Kyluat-cli.exe</code> cho lệnh dòng lệnh.</td>
                  </tr>
                  <tr>
                    <td className="yes">Windows v1</td>
                    <td>01/11/2026</td>
                    <td>Đóng gói thành một file exe chạy độc lập, thêm lệnh <code>Kyluat.exe turn-off</code>.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.6</td>
                    <td>01/11/2026</td>
                    <td>Ký bằng key phát hành riêng thay cho chữ ký debug. Máy đang cài bản 3.5 phải gỡ rồi cài lại một lần.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.5</td>
                    <td>01/11/2026</td>
                    <td>Quỹ mạng xã hội đổi được trong khoảng 15–120 phút, kèm đoạn cam kết gõ tay.</td>
                  </tr>
                  <tr>
                    <td className="yes">Android 3.4</td>
                    <td>01/11/2026</td>
                    <td>Giữ màn khoá ổn định khi app khác chèn cửa sổ phụ, viết lại câu chữ cho ngắn.</td>
                  </tr>
                </tbody>
              </table>
            </div>
            <p className="note">
              <Icon name="info" />
              <span>Không có kênh cập nhật. Muốn lên bản mới, bạn tải file mới và cài đè.</span>
            </p>
          </div>
        </section>
    </main>
  );
}
