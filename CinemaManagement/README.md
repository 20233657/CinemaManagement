# Cinema Management System (mô hình như CGV)

Ứng dụng web quản lý vận hành rạp chiếu phim: **Java Servlet + JSP + JSTL + JDBC + SQL Server**.

## 1. Yêu cầu
- JDK 17 (NetBeans 23 yêu cầu JDK 17 trở lên)
- Apache NetBeans 23
- **Apache Tomcat 10.1.x** (bắt buộc bản 10 trở lên vì dự án dùng `jakarta.*`)
- SQL Server + SQL Server Management Studio (SSMS)

## 2. Chuẩn bị SQL Server (làm 1 lần)
1. **Bật Mixed Mode:** trong SSMS, chuột phải tên server > Properties > Security > chọn
   *SQL Server and Windows Authentication mode*.
2. **Đặt mật khẩu cho `sa`:** Security > Logins > `sa` > Properties: đặt Password, ở tab Status chọn Login = *Enabled*.
3. **Bật TCP/IP:** mở *SQL Server Configuration Manager* > SQL Server Network Configuration >
   Protocols for ... > TCP/IP = *Enabled* > Properties > IP Addresses > kéo xuống mục IPAll, đặt TCP Port = `1433`.
4. **Restart** dịch vụ SQL Server (SQL Server Configuration Manager > SQL Server Services > chuột phải > Restart).

## 3. Tạo database
Trong SSMS: `File > Open > File...` chọn `sql/cinema_db_sqlserver.sql`, bấm **Execute (F5)**.
Script tạo database `cinema_db`, các bảng và dữ liệu mẫu.

## 4. Cấu hình kết nối
Mở `src/main/java/com/cinema/util/DBConnection.java`, sửa `USER` và `PASSWORD` cho đúng
(mặc định `sa` / `123456`).

## 5. Chạy trên NetBeans
1. `File > Open Project` chọn thư mục `CinemaManagement`.
2. Tab `Services` > chuột phải `Servers` > `Add Server` > Apache Tomcat > trỏ tới thư mục Tomcat 10.1.
3. Chuột phải project > **Clean and Build** (lần đầu cần internet để tải thư viện).
4. Chuột phải project > **Run**, rồi mở `http://localhost:8080/CinemaManagement/`.

## 6. Tài khoản demo (mật khẩu 123456)
| Vai trò | Tên đăng nhập | Vào trang |
|---|---|---|
| Quản trị | `admin` | `/admin/dashboard` |
| Nhân viên | `nhanvien` | `/staff/counter` (quầy bán vé) |
| Khách hàng | `khachhang1` | trang khách hàng |

## 7. Lỗi thường gặp
- **`The TCP/IP connection to the host localhost, port 1433 has failed`**: chưa bật TCP/IP hoặc chưa restart SQL Server (mục 2).
- **`Login failed for user 'sa'`**: sai mật khẩu, chưa bật Mixed Mode hoặc tài khoản `sa` đang Disabled.
- **`Cannot open database "cinema_db"`**: chưa chạy file SQL ở mục 3.
- **Lỗi `jakarta` / `ClassNotFoundException`**: đang dùng Tomcat 9, hãy đổi sang Tomcat 10.1.

## 8. Chức năng
**Khách hàng:** xem phim đang chiếu / sắp chiếu, tìm kiếm, chi tiết phim và lịch chiếu theo ngày,
chọn ghế trên sơ đồ, đặt vé, xem và hủy vé, đăng ký / đăng nhập.

**Quản trị:** dashboard thống kê, CRUD phim, quản lý suất chiếu, xem đơn đặt vé, khóa / mở khóa khách hàng.

## 9. Ghi chú kỹ thuật
- Đặt vé chạy trong một **transaction** và kiểm tra lại ghế trống để tránh 2 người đặt trùng ghế.
- Mật khẩu băm SHA-256 (sản phẩm thật nên dùng BCrypt).
- SQL Server không cho nhiều đường `CASCADE` vào cùng một bảng, nên `showtimes.room_id` và
  `booking_seats.seat_id` để `NO ACTION`: muốn xóa phòng phải xóa suất chiếu của phòng đó trước.

## 10. Quầy bán vé cho nhân viên (mới)
Đăng nhập bằng tài khoản `nhanvien` sẽ vào thẳng **Quầy bán vé** (`/staff/counter`), không phải trang mua vé của khách.

Quy trình khi khách đến rạp:
1. Chọn suất chiếu -> chọn ghế trên sơ đồ.
2. Chọn 1 trong 3 cách xử lý khách:
   - **Không tạo tài khoản**: bán vé và in luôn (tên/SĐT khách không bắt buộc).
   - **Đã có tài khoản**: nhập tên đăng nhập / SĐT / email, bấm *Tìm*, vé được gắn vào tài khoản đó.
   - **Tạo tài khoản mới**: nhập họ tên + SĐT (tên đăng nhập mặc định = SĐT, mật khẩu để trống = tự tạo 6 số).
     Thông tin đăng nhập hiện **1 lần** trên màn hình để nhân viên đưa cho khách; vé có ghi tên tài khoản.
3. Chọn hình thức thanh toán (tiền mặt / thẻ / chuyển khoản) -> *Thanh toán & in vé*.
4. Màn hình vé: **In vé & hóa đơn** (Ctrl+P, có thể lưu PDF) hoặc **Tải file Word (.doc)**.
   File gồm 1 hóa đơn + mỗi ghế 1 vé riêng (mã vé dạng `CDA000123-A5`).
5. Mục **Đơn đã bán / In lại vé**: in lại vé, hủy đơn bán tại quầy, hoặc nhập mã đơn (kể cả đơn khách đặt online) để in vé.

Quản trị viên (`admin`) cũng vào được quầy bán vé; nhân viên **không** vào được trang `/admin/*`.

## 11. Bản cập nhật mới nhất

**Nâng cấp database đã có:** chạy `sql/upgrade_existing_db.sql` trong SSMS (chạy lại nhiều lần vẫn an toàn, không mất dữ liệu).
Cài mới thì dùng `sql/cinema_db_sqlserver.sql`. Lần build đầu cần mạng để Maven tải thêm thư viện ZXing (mã QR).

**Ghế đôi:** hàng F của mỗi phòng có 4 ghế đôi (2 người). Bảng giá nằm trong `util/PricingUtil.java`:
ghế thường = giá suất chiếu; VIP = +15.000đ; ghế đôi = 2 x giá + 20.000đ. Đổi hằng số để đổi giá.

**Bắp nước & quà lưu niệm:** chọn ngay ở bước chọn ghế (cả khách online lẫn quầy). Admin quản lý tại *Bắp nước & quà*
(giá, tồn kho, bật/tắt bán). Quà lưu niệm có tồn kho, tự trừ khi bán và hoàn lại khi hủy đơn.
Hiện hàng chỉ bán kèm đơn vé (chưa có đơn chỉ mua bắp/quà).

**Banner phim hot:** admin tick "🔥 Phim hot" trong form sửa phim. Banner chỉ hiện với khách vãng lai và tài khoản khách hàng,
ẩn với nhân viên/quản trị. Dữ liệu mẫu đã đánh dấu sẵn 6 phim.

**Vé có mã QR + soát vé:** vé in/Word có QR (nội dung = mã vé, VD `CDA000123-A5`). Nhân viên vào *Soát vé*, quét hoặc gõ mã:
mỗi ghế vào được 1 lần, từ 45 phút trước giờ chiếu đến hết suất, vé hủy bị từ chối. Khách online xem vé QR tại *Vé của tôi*.

**Các sửa lỗi:**
- Khách chỉ tự hủy được vé **online** và còn cách giờ chiếu ít nhất 60 phút. Vé mua tại quầy phải nhờ nhân viên.
- Nhân viên hủy vé phải ghi lý do, chỉ hủy được trước giờ chiếu (admin hủy được mọi lúc). Có lưu ai hủy, lúc nào.
- Tài khoản do nhân viên tạo hộ bị bắt đổi mật khẩu ở lần đăng nhập đầu. Có thêm nút *Đổi mật khẩu* trên thanh đầu trang.
- Quầy bán vé đến 10 phút sau giờ chiếu; khách online chỉ đặt trước giờ chiếu.
- Chống bán trùng ghế: mỗi lần bán khóa suất chiếu nên 2 người bấm cùng lúc sẽ xếp hàng lần lượt.
- Giá do server tính, kiểm tra ghế thuộc đúng phòng; trang "đặt vé thành công" chỉ chủ đơn mới xem được.

## 9. Tính năng mới (cập nhật)
- **Trang Lịch chiếu** (`/schedule`, menu "Lịch chiếu" trên thanh công cụ): chọn ngày (7 ngày tới), rạp, định dạng 2D/3D/IMAX/4DX; bấm giờ chiếu để vào chọn ghế. Giờ đã qua được làm mờ.
- **Tự động tạo suất chiếu** (`ShowtimeAutoScheduler`): phim ở trạng thái *Đang chiếu* mà chưa có suất từ hôm nay sẽ được tự xếp 7 ngày tới (tối thiểu 3 suất/ngày, phim hot 4 suất). Chạy khi: khởi động ứng dụng, mỗi 3 giờ, khi admin đổi phim sang "Đang chiếu", và khi khách mở trang chủ / Lịch chiếu / chi tiết phim (tối đa 10 phút một lần). Chỉ bổ sung, không xóa suất cũ. Cách làm thủ công tương đương: chạy `sql/add_showtimes.sql`.
- **Chatbot** (nút chat góc dưới bên phải, hiện cho khách và tài khoản khách hàng): tự trả lời về phim đang/sắp chiếu, giờ chiếu theo tên phim, giá vé, bắp nước, cách đặt/hủy vé, thanh toán, độ tuổi, ghế, địa chỉ/hotline, và tiếp nhận phản ánh (trừ tiền, không nhận vé, thái độ nhân viên, phòng chiếu, lỗi website). Code: `com.cinema.chatbot.ChatbotService` (thêm câu hỏi mới ở danh sách `INTENTS`), giao diện `assets/js/chatbot.js`, `assets/css/chatbot.css`.

## 10. Chatbot AI (truy xuất CSDL)
- Mở `src/main/webapp/WEB-INF/chatbot.properties`, điền `ai.base.url`, `ai.api.key`, `ai.model` do nhà cung cấp API cấp (kiểu Anthropic hoặc OpenAI đều được, `ai.style=auto` tự dò), rồi Clean and Build + Run lại. Console NetBeans sẽ in `[Chatbot] Chế độ AI: BẬT`.
- Khi có key, mọi câu khách gõ được gửi tới Claude kèm các công cụ chỉ-đọc: tìm phim, suất chiếu theo ngày/phim/rạp, giá vé, bắp nước, danh sách rạp, và đơn đặt vé của chính khách đang đăng nhập. AI gọi công cụ → nhận dữ liệu thật từ SQL Server → mới soạn câu trả lời.
- Không có key, hết hạn mức hoặc mất mạng: tự quay về bộ trả lời từ khóa (`ChatbotService`), chatbot không bị chết.
- Giới hạn 20 lượt hỏi AI / 10 phút / phiên để tránh tốn tiền API. AI không có công cụ ghi/sửa/xóa dữ liệu.
- Code: `chatbot/AiChatService.java` (gọi API + vòng lặp công cụ + system prompt), `chatbot/ChatTools.java` (các công cụ truy vấn), `servlet/ChatbotServlet.java`.

**Kiểm tra AI có chạy không:** sau khi chạy project, mở `http://localhost:8080/CinemaManagement/chatbot?debug=1` (xem cấu hình + lỗi AI gần nhất) hoặc `...chatbot?debug=test` (gọi thử AI thật một câu và hiện kết quả/lỗi). Chỉ mở được từ chính máy chạy server, không hiện API key.
