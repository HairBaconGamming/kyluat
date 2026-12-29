import Icon from "@/components/icon";
import { ANDROID } from "@/lib/site";

export const metadata = {
  title: "Hướng dẫn",
  description:
    "Cài Kỷ luật trên Windows và Android từng bước, kèm lệnh kiểm tra và cách gỡ sạch.",
  alternates: { canonical: "/huong-dan" },
  openGraph: { title: "Hướng dẫn cài Kỷ luật", description: "Sáu bước cho Windows, chín bước cho Android.", url: "/huong-dan" },
};

const APK_FILENAME = ANDROID.file;
const APK_URL = ANDROID.url;

export default function Page() {
  return (
    <main id="main">
      <section className="hero compact">
          <div className="wrap">
            <div>
              <p className="eyebrow">Hướng dẫn</p>
              <h1>Mười phút là vào nền nếp</h1>
              <p className="lede below">Bạn chỉ cần làm phần Windows. Phần Android là tuỳ chọn, dùng khi bạn muốn quản luôn điện thoại.</p>
            </div>
          </div>
        </section>

        <section className="alt tight" id="windows">
          <div className="wrap prose">
            <h2>Windows</h2>

            <div className="block">
              <h3>1. Chạy bộ cài</h3>
              <p>Mở <code>KYLUAT-Setup-v1.9.exe</code>. App đặt vào <code>%LOCALAPPDATA%\Programs\Kyluat</code> và có lối tắt trong Start Menu; bộ cài không đòi quyền Administrator.</p>
              <p>Không muốn cài gì thì tải bản <code>.zip</code>, giải nén thư mục <code>Kyluat</code> vào nơi bạn muốn rồi mở <code>Kyluat.exe</code>. Ở cách nào, dữ liệu cũng nằm trong <code>data\</code> cạnh file exe, chép cả thư mục là chuyển được máy.</p>
              <p>Lần mở đầu tiên, app hiện bộ thiết lập: chọn app và trang web, đặt lịch, mục tiêu, tuỳ chọn chặn web và ghép điện thoại. Bước chọn mục chặn là bắt buộc, các bước còn lại bỏ qua được. Mở lại bằng <strong>Cài đặt</strong> → <strong>Chạy lại thiết lập</strong>.</p>
            </div>

            <div className="block">
              <h3>2. Khai ra thứ làm bạn xao nhãng</h3>
              <p>Vào màn <strong>Bảo vệ</strong>. Gạt công tắc với app có sẵn, hoặc chọn <strong>Thêm app khác</strong> để lấy đúng app đang cài trên máy.</p>
              <p>Cùng màn hình đó có mục <strong>Trang web</strong> cho tên miền. Thêm tên miền là chặn luôn các trang con.</p>
              <p>Ngay đầu màn là khối <strong>Nội dung 18+</strong>. Gạt <strong>Chặn trang người lớn</strong> là chặn hơn 200.000 tên miền có sẵn suốt ngày đêm, không chờ giờ tập trung. Luật này cần bật chặn web: bấm nút <strong>Bật chặn web</strong> ngay dưới công tắc (cần Administrator), hoặc làm ở bước 4. Tắt công tắc thì chờ 60 giây suy nghĩ, không cần gõ cam kết.</p>
              <p>Bên dưới là công tắc <strong>Chặn ảnh 18+ trên trình duyệt</strong>. Bật thì daemon chụp cửa sổ trình duyệt đang mở khoảng 4 giây một lần, chấm bằng mô hình ngay trên máy; thấy nội dung thì thu nhỏ cửa sổ và báo. Ảnh không được lưu hay gửi đi, tắt công tắc là dừng ngay. Có thể nhận nhầm ảnh bơi lội hoặc em bé.</p>
              <figure className="shot below">
                <img src="/assets/img/desktop-them-app.png" alt="Hộp thoại Thêm app với danh sách ứng dụng đang cài trên máy, có ô tìm kiếm" width="580" height="620" loading="lazy" />
                <figcaption>Hộp thoại Thêm app: chọn từ danh sách cài thật, không có gợi ý tự động.</figcaption>
              </figure>
            </div>

            <div className="block">
              <h3>3. Đặt giờ tập trung</h3>
              <p>Ở cột phải màn Bảo vệ, chọn <strong>Sửa lịch</strong>. Mỗi khung giờ có tên, các ngày trong tuần và giờ bắt đầu, kết thúc.</p>
              <p>Bắt đầu với hai khung mỗi ngày là đủ. Thêm khung giờ có hiệu lực ngay, bỏ khung giờ phải chờ 24 giờ.</p>
            </div>

            <div className="block">
              <h3>4. Bật chặn trang web (một lần, cần quyền Administrator)</h3>
              <p>Chặn web hoạt động bằng cách trỏ DNS của máy về chính nó. Danh sách trang bạn tự thêm chỉ bị chặn trong giờ tập trung, còn luật 18+ chạy cả ngày. Mở PowerShell bằng quyền Administrator rồi chạy:</p>
              <p><code>cd $env:LOCALAPPDATA\Programs\Kyluat</code><br /><code>.\Kyluat-cli.exe net install</code></p>
              <p>Muốn tắt: <code>.\Kyluat-cli.exe net uninstall</code>. Lệnh này khôi phục đúng DNS bạn đang dùng.</p>
              <p>Đang bật 18+ thì máy hỏi bộ lọc gia đình AdGuard (<code>94.140.14.14</code>) thay vì Cloudflare; <code>.\Kyluat-cli.exe adult status</code> đọc rõ đang dùng DNS nào.</p>
              <p>Bật xong, bấm <strong>Kiểm tra chặn thử</strong> ở màn Bảo vệ hoặc chạy <code>.\Kyluat-cli.exe adult test</code>. Nếu trình duyệt tự bật DoH, trang vẫn có thể mở dù DNS của máy đã bị chặn. Muốn kiểm tra mô hình nhận diện ảnh đã nạp được, chạy <code>.\Kyluat-cli.exe adult visual</code>.</p>
            </div>

            <div className="block">
              <h3>5. Kiểm tra xem máy đã vào nền nếp chưa</h3>
              <p><code>.\Kyluat-cli.exe doctor</code> đọc to mọi thứ: luật đang chạy, daemon còn sống, DNS có khớp, hôm nay chặn được bao nhiêu lần.</p>
              <p>Nếu bạn đổi Wi-Fi hoặc router làm lại DNS, chạy <code>.\Kyluat-cli.exe net repair</code>.</p>
            </div>

            <div className="block">
              <h3>6. Gỡ sạch khi không dùng nữa</h3>
              <p>Trong app: màn <strong>Nâng cao</strong> → <strong>Tắt bảo vệ</strong>, gõ lại đoạn cam kết và chờ 60 giây. Hết giờ, app tự kiểm tra lại DNS, task và daemon rồi mới báo đã tắt; nếu chưa tắt được nó nói rõ và đưa lệnh để bạn tự chạy.</p>
              <p>Rồi mở Add or remove programs, gỡ <strong>Kỷ luật</strong>. Bộ gỡ tự chạy <code>turn-off</code> trước nên DNS được khôi phục, task và rule tường lửa bị xóa; <code>data\</code> vẫn ở lại cho tới khi bạn tự xóa thư mục.</p>
            </div>

            <p className="note warn">
              <Icon name="alert" />
              <span>File exe chưa có chữ ký số. Windows SmartScreen sẽ hiện cảnh báo lần đầu: chọn More info rồi Run anyway, sau khi đã so SHA-256 ở trang tải về. Muốn xem app đụng vào gì trên máy, đọc <a href="/an-toan">Vì sao an toàn</a>.</span>
            </p>
          </div>
        </section>

        <section id="android">
          <div className="wrap prose">
            <h2>Android</h2>
            <p>Bản Android tự giữ luật trên chính cái máy bạn cầm, không cần máy tính bật suốt. Mười ba bước dưới đây là toàn bộ những gì phải làm.</p>

            <div className="block">
              <h3>1. Cài file APK</h3>
              <p>Tải <code>{APK_FILENAME}</code> từ <a href={APK_URL} target="_blank" rel="noopener">release GitHub v3.28</a> rồi mở file trên điện thoại. Máy sẽ hỏi quyền cài từ nguồn không xác định, cho phép một lần là đủ.</p>
              <p><a className="btn primary" href={APK_URL} target="_blank" rel="noopener">Tải app-release.apk (3.28)</a></p>
              <p className="note warn">
                <Icon name="alert" />
                <span>APK là file Android, không chạy trên web. Trang này chỉ dán link để tải; mở link bằng trình duyệt không cài được app. Cần một điện thoại Android 8.0 trở lên.</span>
              </p>
              <p>Lần mở đầu tiên có bộ thiết lập: cấp hai quyền cốt lõi, chọn app cần chặn, đặt quỹ và app gym, rồi tuỳ chọn ghép máy tính và lọc 18+. Sau đó app tự kiểm tra bản mới hằng ngày khi bạn để bật; tắt trong <strong>Cài đặt</strong> → <strong>Cập nhật</strong>. Bước đặt quỹ chỉ hỏi thời gian mạng xã hội bạn đang dùng mỗi ngày: hôm đó dùng đúng số đã nhập, mỗi ngày sau giảm 30 phút cho tới khi còn 2 giờ/ngày, rồi dừng. Trên điện thoại, trong khung giờ tập phải tập xong một buổi mới vào app; đổi khung giờ phải qua cổng 60 giây hoặc khi bảo vệ đang tắt. Ngày không mở app vẫn giảm. Người đã cài bản cũ có mục <strong>Lộ trình mạng xã hội</strong> trong <strong>Cài đặt</strong> để xem các ngày tới và nhập lại số ban đầu.</p>
              <p>Android 8.0 trở lên. Không lên CH Play.</p>
              <p>File phát hành trên GitHub nên Google không nhận ra người gửi và hiện cảnh báo <strong>Ứng dụng chưa được xác minh</strong>; trên vài máy phải bấm <strong>Chi tiết khác</strong> rồi mới thấy <strong>Vẫn cài</strong>. Trước khi bấm, so dãy SHA-256 ở trang <a href="/tai-nguyen">Tải về</a> với file vừa tải để chắc nó không bị sửa giữa đường.</p>
              <p>Bản 3.6 trở lên cài đè nhau bình thường. Máy đang cài bản 3.5 thì gỡ bản đó trước, vì hai bản ký bằng hai key khác nhau.</p>
            </div>

            <div className="block">
              <h3>2. Cấp hai quyền bắt buộc</h3>
              <p>App sẽ dẫn bạn qua <strong>Hiển thị trên ứng dụng khác</strong> và <strong>Trợ năng</strong>. Trợ năng chỉ nhận sự kiện đổi cửa sổ để biết app nào đang ở phía trước; app không theo dõi chạm, cuốn hay gõ phím, và quyền đọc cây nội dung cửa sổ vẫn tắt trong khai báo. Khi bạn bật nhận diện ảnh, Android cấp thêm quyền chụp màn hình cho đúng service đó.</p>
              <p>Quyền thông báo là tuỳ chọn, cần nếu bạn muốn đồng hồ buổi tập hiện trên thanh trạng thái.</p>
              <p>Nếu Trợ năng tự tắt — hay gặp nhất là ngay sau khi cài bản APK mới, vì Android thu hồi quyền của app vừa được cập nhật — mở Kỷ luật: app hiện ô cảnh báo và dẫn thẳng tới chỗ bật lại. Nếu lần chạy trước app bị sập thì Kỷ luật tự hiện hộp thoại chứa nhật ký lỗi để bạn gửi cho tác giả; đó là cách phân biệt "máy tắt quyền" với "app có lỗi".</p>
            </div>

            <div className="block">
              <h3>3. Chọn app bị chặn</h3>
              <p>Ở tab <strong>Bảo vệ</strong>, app đang cài trên máy hiện ra để bạn gạt công tắc. Không có danh sách tự động, không có gợi ý app nào "nên chặn".</p>
              <p>Bấm <strong>Thêm app khác</strong> nếu app bạn cần không nằm trong danh sách đang hiện.</p>
              <p>Có những thứ app loại trừ cứng và bạn không chọn được: quay số, tin nhắn, Cài đặt và màn hình chính. App ngoài danh sách luôn mở bình thường.</p>
              <figure className="shot phone-shot inline-phone">
                <img src="/assets/img/android-bao-ve.png" alt="Tab Bảo vệ trên điện thoại: mỗi ứng dụng một dòng kèm công tắc" width="1080" height="2548" loading="lazy" />
                <figcaption>Tab Bảo vệ: một dòng một app, gạt là chặn.</figcaption>
              </figure>
            </div>

            <div className="block">
              <h3>4. Bật bộ lọc nội dung 18+ (tuỳ chọn)</h3>
              <p>Ở tab <strong>Bảo vệ</strong>, gạt <strong>Chặn trang người lớn</strong>. Android hỏi duyệt quyền VPN một lần: đây là đường hầm chỉ mang truy vấn DNS, không phải VPN đi web.</p>
              <p>Tên nào khớp danh sách hơn 200.000 tên miền bị trả lời là không tồn tại; trang còn lại đi hỏi bộ lọc gia đình AdGuard. Luật chạy suốt ngày đêm, không cần phiên tập trung.</p>
              <p>Cần Android 8.1 trở lên. Máy Android 8.0 không hiện công tắc này, vì mở đường hầm an toàn kiểu đó cần bản mới hơn.</p>
              <p>Bộ lọc tự rút nếu không gọi được máy chủ DNS và không tự bật lại sau khi lỗi. Thông báo đang chạy có nút <strong>Tắt bộ lọc</strong>; tắt bảo vệ trong app cũng tháo đường hầm. Trang trong app tự tra DNS riêng, ví dụ Chrome bật DoH, thì đi vòng qua bộ lọc.</p>
              <p>Bên dưới còn công tắc <strong>Chặn ảnh 18+ trên màn hình</strong>, cần Android 11 trở lên. Bật thì app đọc màn hình khoảng 5 giây một lần khi bạn đang ở trình duyệt, YouTube hoặc app mạng xã hội đã chọn, chạy mô hình ngay trên máy và đưa bạn về màn hình chính khi thấy nội dung. Ảnh chỉ nằm trong bộ nhớ, không lưu, không gửi đi; tắt công tắc là dừng ngay. Có thể nhận nhầm ảnh bơi lội hoặc em bé.</p>
              <p>Đây là lớp lọc tên miền: nội dung nằm trong YouTube hoặc trong một trang được phép không đi qua bộ lọc. Lớp nhận diện ảnh bổ sung cho khoảng trống đó nhưng không bảo đảm tuyệt đối. Danh sách mở rộng tham khảo BlockNSFW (MIT); bản 3.12 thêm nhận diện ảnh và giữ phần sửa đường hầm DNS của 3.11.</p>
            </div>

            <div className="block">
              <h3>5. Hạn mức mạng xã hội giảm dần và một buổi tập trong khung giờ</h3>
              <p>Hạn mức bắt đầu từ thời gian bạn nhập lúc thiết lập (dưới 2 giờ tính là 2 giờ) cho tất cả app mạng xã hội đã chọn. Mở một app là thời gian bắt đầu trừ ngay; 0:00 thì làm mới và bớt 30 phút cho tới khi còn 2 giờ/ngày, rồi dừng. Hết hạn mức thì app bị khoá tới 0:00 hôm sau. Không cộng thêm phút, kể cả khi tập thêm. Người chưa nhập số dùng cố định 2 giờ/ngày.</p>
              <p>Mỗi thứ có một khung giờ tập riêng, mặc định 17:00–20:00, sửa trong <strong>Cài đặt</strong> → <strong>Khung giờ tập</strong> (bật/tắt từng thứ, đổi khung giờ phải qua cổng cam kết 60 giây hoặc khi bảo vệ đang tắt). Trong khung giờ, trước khi vào mạng xã hội bạn cần hoàn thành một buổi tập hợp lệ: camera đủ 10 điểm trong một lần bật, giữ app tập trên màn hình đủ 10 phút liên tục, hoặc chạy hết một phiên tập trung (ít nhất 25 phút). Chỉ tính buổi hoàn thành trong khung giờ; buổi tập ngoài khung giờ vẫn cộng điểm nhưng không mở khoá. Rời màn giữa chừng là đếm lại từ đầu. Xong buổi trong khung giờ là mở khoá tới hết ngày, và hôm sau phải tập lại trong khung giờ mới. Ngoài khung giờ không bắt tập, mạng xã hội vẫn trừ hạn mức mỗi ngày; hôm nay không đặt khung giờ thì cả ngày không bắt tập.</p>
              <p>Điểm học vẫn cộng từ phiên tập trung, buổi tập và bài tập camera: phiên 25/45/60 phút được 25/50/70 điểm; buổi tập 10/20/30/45/60 phút liên tục được 20/40/50/70/100 điểm; camera 3 chống đẩy = 1 điểm, 5 squat = 1 điểm, 10 giây plank = 1 điểm. Điểm chỉ dùng cho chuỗi ngày và thống kê, không còn đổi ra phút mạng xã hội.</p>
              <p>Khi chưa tập trong khung giờ hoặc đã hết hạn mức, màn khoá có nút <strong>Đi tập</strong> mở thẳng màn Buổi tập và nút <strong>Dùng app khác</strong> về màn hình chính.</p>
              <p>Muốn <em>nới lỏng</em> luật — bỏ bớt app bị chặn, tắt hẳn bảo vệ, nhập lại số ban đầu, đổi khung giờ tập, hoặc vào <strong>Trợ năng</strong> — bạn phải qua cổng cam kết 60 giây: đọc cảnh báo, gõ lại đúng đoạn cam kết (dán văn bản không được tính), chờ đủ 60 giây. Một lần mở áp dụng cho mọi luật trong 10 phút rồi tự khoá lại; hết 10 phút mà bạn còn đứng ở trang Trợ năng thì màn khoá hiện lại. Cổng cam kết không thay cho buổi tập; siết luật thì làm ngay, không cần mở cổng.</p>
              <p>Đang chạy phiên tập trung thì app mạng xã hội bị khoá và không trừ quỹ, kể cả khi quỹ còn dư.</p>
            </div>

            <div className="block">
              <h3>6. Màn khoá nói cho bạn biết vì sao bị chặn</h3>
              <p>Lớp phủ hiện ngay trên mặt app với tiêu đề và lý do, trong ba trường hợp: đang chạy phiên tập trung, chưa tập trong khung giờ hôm nay, hoặc đã hết hạn mức. Khi chưa tập, nút chính là <strong>Đi tập</strong>; khi hết hạn mức, màn khoá ghi hạn mức hôm nay và còn bao lâu tới 0:00. Còn buổi tập và còn giờ thì app mở bình thường, chỉ có đồng hồ nhỏ đếm số phút còn lại. Khi bảo vệ đang bật, Kỷ luật cũng chặn vào <strong>Trợ năng</strong> trong Cài đặt: bạn phải qua cổng 60 giây. Gọi và nhắn tin vẫn mở.</p>
              <p>Nút <strong>Dùng app khác</strong> luôn còn và đưa bạn về màn hình chính; mở lại Kỷ luật từ màn hình chính thì màn khoá tự tắt. Màn khoá không giữ bạn ở lại.</p>
              <figure className="shot phone-shot inline-phone">
                <img src="/assets/img/android-man-khoa.png" alt="Lớp phủ màn khoá màu đậm với hai nút Quay lại Kỷ luật và Dùng app khác" width="1080" height="2400" loading="lazy" />
                <figcaption>Màn khoá thật, vẽ bằng chính app Kỷ luật.</figcaption>
              </figure>
            </div>

            <div className="block">
              <h3>7. Buổi tập gym</h3>
              <p>Ở tab <strong>Hôm nay</strong>, chọn app tập của bạn rồi bấm bắt đầu. Giữ app đó trên màn hình đủ 10 phút liên tục thì được tính một buổi, mở khoá mạng xã hội hôm nay, đồng thời là bậc điểm đầu tiên: 10/20/30/45/60 phút = 20/40/50/70/100 điểm.</p>
              <p>Rời app hoặc tắt màn hình là đếm lại từ đầu. Trong lúc tập, một đồng hồ nhỏ ở giữa mép trên màn hình hiện thời gian đã tập, số điểm đang có và thời gian còn lại tới bậc kế tiếp, kèm thông báo đếm ngược ở thanh trạng thái. Ngoài giờ tập, đúng đồng hồ đó hiện số phút quỹ còn lại khi bạn đang ở app mạng xã hội.</p>
              <p>Buổi tập theo thời gian được ghi sang máy tính khi hai máy đang ghép nối và cùng có mạng. Điểm ở các bậc đã đạt được giữ lại khi bạn rời app.</p>
              <h4>Tập với camera</h4>
              <p>Vào <strong>Hôm nay → Buổi tập → Tập với camera</strong>, chọn Chống đẩy, Squat hoặc Plank rồi bấm <strong>Bắt đầu</strong>. Nếu được hỏi, cấp quyền camera rồi bấm Bắt đầu lần nữa. Đặt điện thoại cố định; squat và plank thấy đủ vai, hông, gối và mắt cá chân, riêng chống đẩy từ 3.21 chỉ cần vai, khuỷu tay, cổ tay và hông nên đặt máy gần vẫn đếm được. App tự nhận góc nhìn bên hông, chính diện hoặc chếch 45°. Khi đang tập, bảng đếm thu thành thanh mỏng để không che bàn chân; chạm thanh để mở lại bảng đầy đủ. Với squat/plank, nếu bàn chân vẫn khuất sau bảng, app nhắc đặt máy xa hơn hoặc nâng camera; chống đẩy không cần đưa chân vào khung. Squat đếm được cả khi khoanh tay trước ngực hoặc nhìn chính diện; plank cần góc bên hông hoặc chếch 45°; chống đẩy đếm được cả chính diện khi có khớp 3D, nhưng thân phải gần song song sàn để không đếm nhầm.</p>
              <p><strong>3 chống đẩy = 1 điểm; 5 squat = 1 điểm; 10 giây plank = 1 điểm.</strong> Squat phải đủ một nhịp từ tư thế thẳng, hạ xuống rồi trở lại. Chống đẩy từ 3.22 đếm mỗi lần hạ đủ sâu rồi đẩy lên, không bắt buộc duỗi thẳng tay hết cỡ nên tập nhanh hoặc chưa chuẩn form vẫn đếm được; app tự chống đếm lặp khi bạn nảy người ở đáy. Từ 3.23, chống đẩy theo dõi thân trên liên tục dù chân khuất hoặc tay bị che thoáng qua, đồng thời chấp nhận biên độ nhỏ hơn. Từ 3.24, đặt máy nằm ngang khi đã khoá xoay màn hình vẫn nhận đúng tư thế; ở góc bên hông, khuỷu tay chỉ cần gập tới khoảng 125° miễn là vai hạ xuống thật. Từ 3.25, ở đáy mỗi lần chống đẩy, vai cần hạ xuống thật ở mọi góc nhìn và thân chỉ nghiêng nhẹ so với sàn; plank cần thân gần song song sàn, cánh tay trên đủ đứng và hông không võng hay chổng quá mức. Sai tiêu chí thì app không đếm và hiện câu sửa; đặt máy nghiêng làm số đo độ nghiêng thân lệch theo. Nếu app nhắc <strong>Dựng máy đứng hơn</strong>, dựng điện thoại gần thẳng đứng, camera hướng về phía bạn. Plank dùng cẳng tay, chấp nhận hông/gối hơi lệch và khuỷu tay không đúng vuông góc; vẫn không tính tư thế đứng, gập người quá mức hoặc tay duỗi thẳng. Mất tư thế bỏ phần chưa đủ 10 giây. Khớp được làm mượt và giữ tối đa 400ms khi mất dấu thoáng qua; nhãn góc chỉ đổi sau 600ms ổn định nên không xoá nhịp đang đếm. Khi tư thế chưa ổn, app hiện câu sửa và có thể đọc bằng giọng tiếng Việt — nút loa trên màn tập để tắt, máy thiếu giọng thì chỉ còn chữ. Đủ 10 điểm trong một lần bật camera sẽ mở khoá mạng xã hội hôm nay. Điểm cộng vào tổng điểm học trên điện thoại; không cộng thêm điểm thời gian app tập trong màn camera.</p>
              <p>Bấm <strong>Dừng</strong>, rời màn tập, chuyển sang ô app khác khi chia đôi màn hình, xoay máy khi màn hình tự xoay hoặc khoá máy là tắt camera (khi đã khoá xoay, xoay máy chỉ bỏ nhịp đang dở); bấm Bắt đầu là buổi mới và phải đủ 10 điểm lại, điểm đã nhận vẫn còn. Lỗi camera hoặc từ chối quyền chỉ làm tính năng này dừng, các phần khác vẫn dùng được. Ảnh xử lý trên máy, không lưu/gửi; từ 3.20 bộ nhận diện MediaPipe chạy cục bộ, không gửi số liệu đi đâu (các bản 3.17–3.19 dùng ML Kit có gửi số liệu kỹ thuật tới Google), xem <a href="/an-toan#camera-bai-tap">trang an toàn</a>. Bộ đếm chưa được kiểm chứng trên điện thoại thật; thiếu sáng hoặc khuất người có thể làm đếm sai.</p>
            </div>

            <div className="block">
              <h3>8. Chuỗi ngày và ngày cứu</h3>
              <p>Tab <strong>Hôm nay</strong> có thẻ chuỗi: số ngày đạt liên tiếp, bảy ô ngày gần nhất và thanh tiến độ tới ngày cứu kế tiếp. Chạm vào thẻ để đọc lại luật.</p>
              <p>Một ngày được tính là <strong>đạt</strong> khi bạn có điểm học trong ngày (hoàn thành một phiên tập trung hoặc một buổi tập có điểm) <em>và</em> không tắt bảo vệ ngày đó. Chỉ lướt mà không học thì ngày đó không đạt.</p>
              <p>Giữ đủ 7 ngày đạt liên tiếp thì được tặng 1 <strong>ngày cứu</strong>, giữ tối đa 2. Lỡ một ngày, app tự dùng 1 ngày cứu và chuỗi không gãy; hết ngày cứu mà lỡ thì chuỗi về 0 và bắt đầu lại từ ngày đạt kế tiếp. Ngày đã tắt bảo vệ thì không được cứu, kể cả khi bạn còn ngày cứu và có điểm học.</p>
              <p>Chuỗi nằm trên điện thoại và chốt lúc 0:00. Nhiều ngày không mở máy thì app chốt lại từng ngày đã qua theo đúng luật trên, không cộng gộp.</p>
            </div>

            <div className="block">
              <h3>9. Bạn đồng hành (tuỳ chọn)</h3>
              <p>Vào <strong>Cài đặt</strong> → <strong>Bạn đồng hành</strong> → <strong>Chia sẻ tiến độ</strong>, nhập tên bạn muốn người kia thấy rồi bấm tạo lời mời. App đưa ra mã QR và một cái link; gửi cho người bạn muốn nhờ giữ ranh giới cùng.</p>
              <p>Người ấy <strong>không cần cài Kỷ luật</strong>: chỉ cần app ntfy miễn phí, hoặc mở link bằng trình duyệt là đọc được tin. Không có tài khoản, không có máy chủ của tác giả.</p>
              <p>Tin gửi đi gồm: lúc bạn tắt bảo vệ hoặc nới luật, lúc chuỗi gãy hoặc vừa dùng một ngày cứu, tổng kết cuối ngày (chuỗi, điểm học, số phút mạng xã hội đã dùng), và một tin nhắc khoảng 21 giờ khi ngày sắp gãy mà bạn chưa đạt. Không có tên ứng dụng, không có nội dung màn hình, không có ảnh.</p>
              <p><strong>Ai có link đều đọc được</strong>, vì kênh trên ntfy là kênh công cộng. Chỉ gửi cho đúng người, đừng đăng công khai. Muốn dừng thì bấm <strong>Ngừng chia sẻ</strong> và qua cổng cam kết 60 giây; người ấy nhận một tin cuối, kênh bị xoá khỏi máy, còn chuỗi và ngày cứu của bạn vẫn giữ.</p>
            </div>

            <div className="block">
              <h3>10. Widget màn hình chính</h3>
              <p>Nhấn giữ khoảng trống trên màn hình chính, chọn <strong>Widget</strong>, tìm <strong>Kỷ luật</strong> rồi kéo ô <strong>Chuỗi ngày</strong> ra. Widget hiện chuỗi và số ngày cứu, số phút mạng xã hội còn lại và điểm học hôm nay; chạm vào là mở app.</p>
              <p>Kéo rộng ra thì đủ hai cột, thu hẹp thì còn một cột gọn. Widget tự làm mới mỗi 30 phút và ngay khi bạn mở app hoặc đổi trạng thái bảo vệ.</p>
            </div>

            <div className="block">
              <h3>11. Tự mở khi mở khoá máy</h3>
              <p>Trợ năng tắt thì Kỷ luật không biết app nào đang mở, tức là bảo vệ hở. Từ 3.26, khi bảo vệ đang bật mà Trợ năng tắt, <strong>mở khoá máy là app tự mở</strong> để nhắc bạn bật lại. Công tắc ở <strong>Cài đặt</strong> → <strong>Quyền</strong> → <strong>Tự mở khi mở khoá máy</strong>, bật sẵn.</p>
              <p>Android không cho app nghe sự kiện mở khoá nếu app không còn chạy, nên tính năng này cần một thông báo nền <strong>Trợ năng đang tắt</strong>. Thông báo có nút <strong>Bật Trợ năng</strong> và nút <strong>Tắt nhắc</strong>; bật lại Trợ năng thì nó tự mất.</p>
              <p>App không mở đè cuộc gọi đang nghe hay đang đổ chuông, không mở khi máy còn khoá, không mở lại khi Kỷ luật đã sẵn trên màn hình, và để bạn yên 5 phút sau khi bạn bấm sang màn hình Cài đặt. Bạn chủ động tắt bảo vệ thì không nhắc. Đây là lời nhắc chứ không phải lớp chặn: bấm Về là thoát được ngay.</p>
              <p>Gạt công tắc hoặc bấm <strong>Tắt nhắc</strong> là dừng hẳn. App không tự chạy lại khi khởi động điện thoại, nên sau khi khởi động lại, nhắc hoạt động từ lần mở Kỷ luật kế tiếp. Xem <a href="/an-toan#nhac-tro-nang">trang an toàn</a> để biết quyền và giới hạn.</p>
            </div>

            <div className="block">
              <h3>12. Ghép với máy tính (tuỳ chọn)</h3>
              <p>Trên máy tính, mở <strong>Cài đặt</strong> → <strong>Tạo mã kết nối</strong>. Hai máy phải dùng chung một mạng Wi-Fi.</p>
              <p>Trên điện thoại, quét mã QR hoặc nhập 6 số. Mã hết hạn sau 5 phút và sai 5 lần thì phải lấy mã mới.</p>
              <p>Sau khi ghép, điện thoại hiện lịch học và lịch tập của máy tính, bấm bắt đầu phiên focus 25, 45 hoặc 60 phút từ điện thoại, và mục tiêu tuần hiển thị chung ở cả hai bên.</p>
              <p>Không ghép thì mọi thứ ở bước 3 đến bước 7 vẫn chạy đầy đủ.</p>
            </div>

            <div className="block">
              <h3>13. Tắt bảo vệ trên điện thoại</h3>
              <p>Trong app, màn <strong>Cài đặt</strong> → <strong>An toàn</strong> có lối tắt bảo vệ. Tắt theo cách này là ba bước: đọc cảnh báo 60 giây, gõ lại đúng đoạn cam kết (dán văn bản không được tính), chờ nốt 60 giây. Đường hầm lọc 18+ cũng bị tháo trong một lần đó. Bật lại thì một chạm, không chờ gì.</p>
              <p>Không có thời gian chờ 24 giờ trên điện thoại, và cũng không cần máy tính. Nhanh nhất là thu hồi quyền Trợ năng trong Cài đặt của máy: màn khoá biến mất lập tức. Khi bảo vệ đang bật, vào Trợ năng hay tắt bảo vệ đều phải qua cổng 60 giây này; chỉ thu hồi quyền bằng tay mà app không biết là mất Trợ năng.</p>
              <figure className="shot phone-shot inline-phone">
                <img src="/assets/img/android-cai-dat.png" alt="Màn Cài đặt trên điện thoại: mục Kết nối, Quyền, Mục tiêu và An toàn với dòng Tắt bảo vệ chữ đỏ" width="1080" height="2544" loading="lazy" />
                <figcaption>Màn Cài đặt: mục An toàn ở cuối trang là lối tắt tắt bảo vệ.</figcaption>
              </figure>
            </div>

            <p className="note">
              <Icon name="info" />
              <span>Điện thoại chỉ lọc được nội dung 18+ qua DNS. Muốn chặn một trang web tuỳ ý thì vẫn phải dùng bản Windows.</span>
            </p>
            <p className="note warn">
              <Icon name="alert" />
              <span>Năm ảnh điện thoại trong phần này dựng lại bằng code từ đúng màu, chữ và số đo trong mã giao diện, không phải ảnh chụp từ máy thật.</span>
            </p>
          </div>
        </section>

        <section className="alt" id="su-co">
          <div className="wrap prose">
            <h2>Gặp trục trặc</h2>
            <div className="grid two">
              <div className="card">
                <h3>Trang web không bị chặn</h3>
                <p className="muted">Kiểm tra <code>Kyluat-cli.exe net status</code>. Firefox tắt DoH thủ công trong Settings → Privacy &amp; Security.</p>
              </div>
              <div className="card">
                <h3>Điện thoại không tìm thấy máy tính</h3>
                <p className="muted">Mở firewall bằng PowerShell Administrator: <code>.\Kyluat-cli.exe phone firewall</code>. Router bật cách ly thiết bị thì không ghép được.</p>
              </div>
              <div className="card">
                <h3>Màn khoá Android không hiện lên app</h3>
                <p className="muted">Kiểm tra hai quyền ở màn <strong>Cài đặt</strong> → <strong>Quyền</strong>, rồi mở tab <strong>Bảo vệ</strong> xác nhận app đó đã được gạt công tắc. Thiếu một trong hai thì không có màn khoá.</p>
              </div>
              <div className="card">
                <h3>Bộ lọc 18+ trên Android chưa chặn được</h3>
                <p className="muted">Tab <strong>Bảo vệ</strong> phải ghi <strong>Đang lọc từng truy vấn DNS của máy</strong>. Máy dưới Android 8.1 không hiện công tắc này. Công tắc tự tắt nghĩa là không mở được đường hầm hoặc không gọi được máy chủ phân giải, lý do nằm trong thông báo. App tự tra DNS riêng, ví dụ Chrome bật DoH, thì đi vòng qua bộ lọc.</p>
              </div>
              <div className="card">
                <h3>Mạng bị mất sau khi tắt máy đột ngột</h3>
                <p className="muted">DNS còn trỏ về máy bạn. Chạy <code>.\Kyluat-cli.exe net uninstall</code> bằng quyền Administrator là về cũ.</p>
              </div>
              <div className="card">
                <h3>Mở khoá máy mà app không tự mở</h3>
                <p className="muted">Nhắc chỉ chạy khi bảo vệ đang bật, Trợ năng đang tắt và công tắc <strong>Tự mở khi mở khoá máy</strong> đang gạt. Sau khi khởi động lại điện thoại, app phải được mở một lần thì nhắc mới chạy lại. Máy hãng nào dọn nền gắt có thể dọn mất service: mở Kỷ luật là dựng lại. Đang có cuộc gọi hoặc máy còn khoá thì app cố tình không mở.</p>
              </div>
              <div className="card">
                <h3>Người đồng hành không nhận được tin</h3>
                <p className="muted">Mở <strong>Cài đặt</strong> → <strong>Bạn đồng hành</strong>: dòng trạng thái ghi <strong>Chờ mạng</strong> nghĩa là tin còn xếp hàng, có mạng là đi. Bấm <strong>Gửi tin thử</strong> để kiểm tra kênh. Người nhận phải mở đúng link mời, hoặc cài app ntfy và dán tên kênh; link cũ không dùng lại được sau khi bạn đã ngừng chia sẻ.</p>
              </div>
              <div className="card">
                <h3>Muốn biết hôm nay máy đã chặn gì</h3>
                <p className="muted">Màn <strong>Nâng cao</strong> → <strong>Nhật ký gần đây</strong>. Lịch sử nằm trong <code>data\enforcer.db</code>.</p>
              </div>
            </div>
            <p className="note below">
              <Icon name="info" />
              <span>Đây là dự án cá nhân, không có kênh hỗ trợ. Bạn tự đọc lỗi và tự sửa là chính.</span>
            </p>
          </div>
        </section>

        <section id="gioi-han">
          <div className="wrap prose">
            <h2>Giới hạn của bản này</h2>
            <ul>
              <li>Không có bản iOS, không có đồng bộ đám mây.</li>
              <li>Không có trí tuệ nhân tạo nào đoán app gây nghiện cho bạn.</li>
              <li>Dữ liệu không được mã hoá, ai mở được máy bạn thì đọc được lịch sử.</li>
              <li>Chặn theo tên miền nên phụ thuộc DNS: trình duyệt bật DoH hay app tự tra máy chủ phân giải riêng đều đi vòng qua được.</li>
              <li>Bộ lọc 18+ trên Android cần Android 8.1 trở lên.</li>
              <li>Kênh Bạn đồng hành nằm trên máy chủ công cộng <code>ntfy.sh</code>: ai có link đều đọc được tin, và tin không tới được nếu máy chủ đó chặn hoặc mất mạng.</li>
              <li>Nhắc bật Trợ năng cần một thông báo nền, không tự chạy lại sau khi khởi động điện thoại, và có thể bị máy dọn nền gắt tắt mất.</li>
              <li>Không có gì là không thể vượt qua. Người quyết định gỡ vẫn là bạn.</li>
            </ul>
            <div className="actions below">
              <a className="btn primary" href="/tai-nguyen">Tải về</a>
              <a className="btn" href="/?q=faq-tat#hoi-dap">Cách tắt hẳn bảo vệ</a>
            </div>
          </div>
        </section>
    </main>
  );
}
