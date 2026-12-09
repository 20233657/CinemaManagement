# CinemaManagement - Ứng dụng quản lý vận hành rạp chiếu phim

Ứng dụng web viết bằng **Java Servlet + JSP + JSTL + JDBC + MySQL**, gồm 2 phần:
- **Web chính**: khách xem danh sách phim, xem chi tiết phim, chọn ghế và đặt vé.
- **Web admin**: quản trị viên đăng nhập để quản lý (thêm/sửa/xóa) phim, phòng chiếu, lịch chiếu và **vé**.

Dự án dùng **Maven** nên có thể mở và chạy được trên cả **NetBeans** và **VS Code**.

---

## 1. Yêu cầu môi trường

- JDK 11 trở lên
- Apache Maven 3.6+
- **GlassFish Server 6.x hoặc 7.x** (Jakarta EE — dự án đã dùng namespace `jakarta.*`)
- MySQL 5.7 hoặc 8.0
- (VS Code) Extension: **Extension Pack for Java**, **Community Server Connectors**

> ⚠️ Dự án này đã được chuyển sang chuẩn **Jakarta EE** (namespace `jakarta.servlet`, JSTL taglib `jakarta.tags.*`) để tương thích với **GlassFish 6/7**. Nếu bạn muốn chạy trên **Tomcat**, phải dùng **Tomcat 10 trở lên** (Tomcat 9 vẫn dùng `javax.*` nên sẽ KHÔNG chạy được với code hiện tại).

---

## 2. Cài đặt cơ sở dữ liệu

1. Mở MySQL Workbench / phpMyAdmin / dòng lệnh `mysql`.
2. Chạy toàn bộ nội dung file `database/cinema.sql` (file này tự tạo database `cinema_db`, các bảng và dữ liệu mẫu).

```bash
mysql -u root -p < database/cinema.sql
```

3. Tài khoản admin mặc định:
   - **Tên đăng nhập:** `admin`
   - **Mật khẩu:** `admin123`

---

## 3. Cấu hình kết nối CSDL

Mở file:
```
src/main/java/com/cinema/util/DBUtil.java
```
Sửa 2 dòng sau cho khớp với MySQL trên máy bạn:
```java
private static final String USERNAME = "root";
private static final String PASSWORD = "123456"; // đổi thành mật khẩu MySQL của bạn
```
Nếu MySQL chạy ở cổng khác 3306, sửa luôn trong biến `URL`.

---

## 4. Chạy dự án trên NetBeans với GlassFish

### Bước 1: Cài đặt GlassFish trong NetBeans
1. Tải GlassFish 6.x hoặc 7.x (bản Full Platform) tại: https://glassfish.org/download.html
2. Giải nén ra một thư mục bất kỳ, ví dụ `C:\glassfish7`.
3. Trong NetBeans: **Tools → Servers → Add Server** → chọn **GlassFish Server** → Next.
4. Ở **Server Location**, trỏ tới thư mục `glassfish7\glassfish` vừa giải nén → Next → Finish (để nguyên cổng mặc định 8080, admin port 4848).

### Bước 2: Gán server cho project
1. Mở project `CinemaManagement` trong NetBeans (Open Project, chọn thư mục gốc — NetBeans tự nhận Maven project).
2. Click phải vào project → **Properties → Run** → mục **Server** chọn đúng GlassFish vừa thêm → OK.
3. Nếu trước đó hiện hộp thoại **"Select deployment server"** với `<No Server Selected>`, chọn GlassFish trong dropdown **Server**, tick **Remember Permanently**, rồi OK.

### Bước 3: Chạy project
- Click phải vào project → **Clean and Build**.
- Sau đó bấm **Run** (hoặc phím **F6**).
- NetBeans sẽ tự khởi động GlassFish, deploy ứng dụng, và mở trình duyệt tới `http://localhost:8080/CinemaManagement/`.

> Nếu deploy báo lỗi liên quan tới JSTL (`jakarta.tags.core` not found), vào **Properties → Libraries** của project, đảm bảo có dependency `jakarta.servlet.jsp.jstl-api` và `org.glassfish.web:jakarta.servlet.jsp.jstl` (đã khai báo sẵn trong `pom.xml`) — NetBeans sẽ tự tải khi build lần đầu (cần internet).

---

## 5. Chạy dự án trên VS Code với GlassFish

VS Code không có tích hợp sâu với GlassFish như NetBeans, nên cách đơn giản nhất là **build file WAR bằng Maven rồi deploy thủ công qua GlassFish Admin Console**:

1. Build file WAR:
   ```bash
   cd CinemaManagement
   mvn clean package
   ```
   File `target/CinemaManagement.war` sẽ được tạo ra.

2. Khởi động GlassFish (từ thư mục cài đặt):
   ```bash
   cd glassfish7/bin
   ./asadmin start-domain
   ```

3. Deploy file WAR:
   ```bash
   ./asadmin deploy --contextroot CinemaManagement /đường-dẫn-tới/CinemaManagement.war
   ```
   Hoặc mở **GlassFish Admin Console** tại `http://localhost:4848` → **Applications → Deploy** → chọn file `.war` → OK.

4. Truy cập ứng dụng tại `http://localhost:8080/CinemaManagement/`.

5. Khi sửa code xong, build lại WAR và deploy lại (`asadmin redeploy` hoặc deploy đè lên qua Admin Console).

---

## 6. Kiến trúc phân lớp (4 lớp)

Dự án được tổ chức theo mô hình phân lớp chuẩn, tách biệt rõ trách nhiệm từng lớp:

```
┌─────────────────────────────────────────────────────────┐
│  PRESENTATION LAYER (Trình bày)                          │
│  com.cinema.servlet, com.cinema.servlet.admin            │
│  + JSP (src/main/webapp/WEB-INF/views)                   │
│  → Nhận request, gọi BLL, forward sang JSP hiển thị       │
└───────────────────────┬───────────────────────────────────┘
                         │ gọi xuống
┌───────────────────────▼───────────────────────────────────┐
│  BLL - BUSINESS LOGIC LAYER (Nghiệp vụ)                   │
│  com.cinema.bll                                           │
│  PhimService, PhongChieuService, GheService,              │
│  LichChieuService, VeService, TaiKhoanService             │
│  → Validate dữ liệu, xử lý nghiệp vụ (VD: kiểm tra trùng  │
│    ghế khi đặt vé, kiểm tra thời lượng phim > 0...)       │
└───────────────────────┬───────────────────────────────────┘
                         │ gọi xuống
┌───────────────────────▼───────────────────────────────────┐
│  DAL - DATA ACCESS LAYER (Truy xuất dữ liệu)              │
│  com.cinema.dal                                            │
│  PhimDAO, PhongChieuDAO, GheDAO, LichChieuDAO,             │
│  VeDAO, TaiKhoanDAO                                        │
│  → Chỉ chứa câu lệnh JDBC (SELECT/INSERT/UPDATE/DELETE)    │
└───────────────────────┬───────────────────────────────────┘
                         │ dùng chung
┌───────────────────────▼───────────────────────────────────┐
│  MODEL / ENTITY LAYER (Thực thể)                           │
│  com.cinema.model                                           │
│  Phim, PhongChieu, Ghe, LichChieu, Ve, TaiKhoan             │
│  → Các lớp POJO ánh xạ 1-1 với bảng trong CSDL, được dùng   │
│    xuyên suốt cả 3 lớp trên                                 │
└─────────────────────────────────────────────────────────┘
```

**Nguyên tắc quan trọng:** Servlet (Presentation) **không được gọi thẳng xuống DAL** — mọi thao tác dữ liệu đều phải đi qua BLL. Điều này giúp:
- Logic nghiệp vụ (validate, kiểm tra trùng ghế...) tập trung một chỗ, không lặp code ở nhiều Servlet.
- Dễ viết unit test cho BLL mà không cần Servlet/JSP.
- Khi đổi CSDL hoặc đổi công nghệ trình bày (VD: thêm REST API), chỉ cần viết lại lớp tương ứng, không ảnh hưởng các lớp khác.

Ví dụ luồng đặt vé: `BookingServlet` (Presentation) → `VeService.datVe()` (BLL, kiểm tra ghế trống, validate tên khách) → `VeDAO.insert()` (DAL, ghi CSDL) → `Ve` (Model).

---

## 7. Cấu trúc thư mục chính

```
CinemaManagement/
├── pom.xml
├── database/
│   └── cinema.sql                # Script tạo CSDL + dữ liệu mẫu
├── src/main/java/com/cinema/
│   ├── model/                    # LỚP MODEL: Phim, Ve, LichChieu, Ghe, PhongChieu, TaiKhoan
│   ├── dal/                      # LỚP DAL: các *DAO.java thao tác JDBC trực tiếp
│   ├── bll/                      # LỚP BLL: các *Service.java xử lý nghiệp vụ + validate
│   ├── util/DBUtil.java          # Quản lý kết nối JDBC (dùng bởi DAL)
│   ├── filter/AdminAuthFilter.java  # Bảo vệ khu vực /admin/*
│   ├── servlet/                  # LỚP PRESENTATION - web chính (khách xem phim, đặt vé)
│   └── servlet/admin/            # LỚP PRESENTATION - web admin (gọi BLL, không gọi thẳng DAL)
└── src/main/webapp/
    ├── css/                      # style.css (web chính), admin.css (web admin)
    └── WEB-INF/
        ├── web.xml
        └── views/
            ├── home.jsp, movie_detail.jsp, booking.jsp, booking_success.jsp
            └── admin/            # login.jsp, dashboard.jsp, phim_*.jsp, phong_*.jsp,
                                   # lichchieu_*.jsp, ve_*.jsp (CRUD vé)
```

---

## 8. Chức năng chính

### Web chính (khách hàng)
- Xem danh sách phim đang chiếu / sắp chiếu.
- Xem chi tiết phim + lịch chiếu.
- Chọn ghế trực quan (sơ đồ ghế: ghế thường, ghế VIP, ghế đã đặt) và đặt vé.

### Web admin (`/admin/login`)
- Đăng nhập / đăng xuất, bảo vệ bằng Filter + Session.
- Dashboard: thống kê số phim, số lịch chiếu, số vé, doanh thu.
- **Quản lý phim**: thêm, sửa, xóa phim.
- **Quản lý phòng chiếu**: thêm phòng (tự sinh sơ đồ ghế), xóa phòng.
- **Quản lý lịch chiếu**: thêm, sửa, xóa suất chiếu (gán phim + phòng + giờ + giá vé).
- **Quản lý vé**: xem danh sách, tìm kiếm, **thêm vé thủ công (chọn ghế trực quan qua AJAX)**, **sửa vé**, **xóa vé** — đúng theo yêu cầu đề bài.

---

## 9. Ghi chú mở rộng

Bạn có thể phát triển thêm:
- Chức năng tra cứu vé đã đặt theo số điện thoại (web chính).
- Thanh toán online (VNPay/Momo sandbox).
- Phân quyền nhiều loại tài khoản admin (nhân viên bán vé, quản lý...).
- Xuất báo cáo doanh thu theo ngày/tháng (Excel/PDF).
- Mã hóa mật khẩu admin (hiện tại lưu plain-text cho đơn giản, môi trường thực tế nên dùng BCrypt).
