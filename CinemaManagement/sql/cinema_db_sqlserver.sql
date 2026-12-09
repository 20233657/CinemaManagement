-- ============================================================
-- CINEMA MANAGEMENT SYSTEM - SQL SERVER (T-SQL)
-- Chạy toàn bộ file này trong SQL Server Management Studio (SSMS)
-- ============================================================

USE master;
GO

IF DB_ID('cinema_db') IS NOT NULL
BEGIN
    ALTER DATABASE cinema_db SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE cinema_db;
END
GO

CREATE DATABASE cinema_db;
GO

USE cinema_db;
GO

-- 1. TÀI KHOẢN
CREATE TABLE users (
    user_id     INT IDENTITY(1,1) PRIMARY KEY,
    username    VARCHAR(50)   NOT NULL UNIQUE,
    password    VARCHAR(255)  NOT NULL,          -- SHA-256 hex
    full_name   NVARCHAR(100) NOT NULL,
    email       VARCHAR(100)  NOT NULL UNIQUE,
    phone       VARCHAR(15)   NULL,
    role        VARCHAR(10)   NOT NULL DEFAULT 'CUSTOMER' CHECK (role IN ('CUSTOMER','ADMIN','STAFF')),
    must_change_password BIT NOT NULL DEFAULT 0,
    status      VARCHAR(10)   NOT NULL DEFAULT 'ACTIVE'   CHECK (status IN ('ACTIVE','LOCKED')),
    created_at  DATETIME      NOT NULL DEFAULT GETDATE()
);
GO

-- 2. RẠP
CREATE TABLE cinemas (
    cinema_id   INT IDENTITY(1,1) PRIMARY KEY,
    cinema_name NVARCHAR(150) NOT NULL,
    address     NVARCHAR(255) NOT NULL,
    hotline     VARCHAR(15)   NULL
);
GO

-- 3. PHÒNG CHIẾU
CREATE TABLE rooms (
    room_id     INT IDENTITY(1,1) PRIMARY KEY,
    cinema_id   INT NOT NULL,
    room_name   NVARCHAR(50) NOT NULL,
    room_type   VARCHAR(10)  NOT NULL DEFAULT '2D' CHECK (room_type IN ('2D','3D','IMAX','4DX')),
    total_seats INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_rooms_cinema FOREIGN KEY (cinema_id) REFERENCES cinemas(cinema_id) ON DELETE CASCADE
);
GO

-- 4. GHẾ
CREATE TABLE seats (
    seat_id     INT IDENTITY(1,1) PRIMARY KEY,
    room_id     INT NOT NULL,
    seat_row    VARCHAR(5) NOT NULL,
    seat_number INT NOT NULL,
    seat_type   VARCHAR(10) NOT NULL DEFAULT 'NORMAL' CHECK (seat_type IN ('NORMAL','VIP','COUPLE')),
    CONSTRAINT fk_seats_room FOREIGN KEY (room_id) REFERENCES rooms(room_id) ON DELETE CASCADE,
    CONSTRAINT uq_seat UNIQUE (room_id, seat_row, seat_number)
);
GO

-- 5. PHIM
CREATE TABLE movies (
    movie_id     INT IDENTITY(1,1) PRIMARY KEY,
    title        NVARCHAR(200) NOT NULL,
    description  NVARCHAR(MAX) NULL,
    duration     INT NOT NULL,
    genre        NVARCHAR(100) NULL,
    director     NVARCHAR(100) NULL,
    actors       NVARCHAR(255) NULL,
    poster_url   VARCHAR(255)  NULL,
    trailer_url  VARCHAR(255)  NULL,
    release_date DATE NULL,
    age_rating   VARCHAR(10) NOT NULL DEFAULT 'P',
    status       VARCHAR(15) NOT NULL DEFAULT 'COMING_SOON' CHECK (status IN ('SHOWING','COMING_SOON','ENDED')),
    is_featured  BIT NOT NULL DEFAULT 0,          -- phim hot: hiện trên banner trang khách
    created_at   DATETIME NOT NULL DEFAULT GETDATE()
);
GO

-- 6. SUẤT CHIẾU
-- Lưu ý: SQL Server không cho phép nhiều đường CASCADE tới cùng một bảng,
-- nên room_id dùng NO ACTION (muốn xóa phòng phải xóa suất chiếu trước).
CREATE TABLE showtimes (
    showtime_id INT IDENTITY(1,1) PRIMARY KEY,
    movie_id    INT NOT NULL,
    room_id     INT NOT NULL,
    show_date   DATE NOT NULL,
    start_time  TIME NOT NULL,
    end_time    TIME NOT NULL,
    base_price  DECIMAL(10,0) NOT NULL DEFAULT 75000,
    CONSTRAINT fk_showtimes_movie FOREIGN KEY (movie_id) REFERENCES movies(movie_id) ON DELETE CASCADE,
    CONSTRAINT fk_showtimes_room  FOREIGN KEY (room_id)  REFERENCES rooms(room_id)
);
GO

-- 7. ĐẶT VÉ
CREATE TABLE bookings (
    booking_id   INT IDENTITY(1,1) PRIMARY KEY,
    user_id      INT NULL,                       -- NULL = khách vãng lai mua tại quầy, không tài khoản
    showtime_id  INT NOT NULL,
    booking_date DATETIME NOT NULL DEFAULT GETDATE(),
    total_amount DECIMAL(12,0) NOT NULL DEFAULT 0,
    status       VARCHAR(10) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING','PAID','CANCELLED')),
    cancel_reason  NVARCHAR(200) NULL,
    cancelled_at   DATETIME      NULL,
    cancelled_by   INT           NULL,
    customer_name  NVARCHAR(100) NULL,
    customer_phone VARCHAR(15)   NULL,
    staff_id       INT           NULL,
    channel        VARCHAR(10)   NOT NULL DEFAULT 'ONLINE' CHECK (channel IN ('ONLINE','COUNTER')),
    payment_method VARCHAR(10)   NOT NULL DEFAULT 'ONLINE',
    CONSTRAINT fk_bookings_staff    FOREIGN KEY (staff_id)    REFERENCES users(user_id),
    CONSTRAINT fk_bookings_user     FOREIGN KEY (user_id)     REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_bookings_showtime FOREIGN KEY (showtime_id) REFERENCES showtimes(showtime_id) ON DELETE CASCADE
);
GO

-- 8. GHẾ ĐÃ ĐẶT
CREATE TABLE booking_seats (
    booking_seat_id INT IDENTITY(1,1) PRIMARY KEY,
    booking_id      INT NOT NULL,
    seat_id         INT NOT NULL,
    price           DECIMAL(10,0) NOT NULL,
    CONSTRAINT fk_bs_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE,
    CONSTRAINT fk_bs_seat    FOREIGN KEY (seat_id)    REFERENCES seats(seat_id),
    CONSTRAINT uq_booking_seat UNIQUE (booking_id, seat_id)
);
GO

-- 9. COMBO BẮP NƯỚC (mở rộng)
CREATE TABLE combos (
    combo_id    INT IDENTITY(1,1) PRIMARY KEY,
    combo_name  NVARCHAR(150) NOT NULL,
    description NVARCHAR(255) NULL,
    price       DECIMAL(10,0) NOT NULL,
    image_url   VARCHAR(255)  NULL,
    category    VARCHAR(10)   NOT NULL DEFAULT 'COMBO',   -- COMBO | POPCORN | DRINK | MERCH
    stock       INT           NULL,                       -- NULL = không giới hạn
    active      BIT           NOT NULL DEFAULT 1
);
GO

CREATE TABLE booking_combos (
    booking_combo_id INT IDENTITY(1,1) PRIMARY KEY,
    booking_id INT NOT NULL,
    combo_id   INT NOT NULL,
    quantity   INT NOT NULL DEFAULT 1,
    unit_price DECIMAL(10,0) NOT NULL DEFAULT 0,          -- giá tại thời điểm bán
    CONSTRAINT fk_bc_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE,
    CONSTRAINT fk_bc_combo   FOREIGN KEY (combo_id)   REFERENCES combos(combo_id) ON DELETE CASCADE
);
GO

-- ============================================================
-- DỮ LIỆU MẪU
-- ============================================================

-- Mật khẩu gốc "123456" (SHA-256)
INSERT INTO users (username, password, full_name, email, phone, role) VALUES
('admin',      '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Quản trị viên', 'admin@cinema.vn',   '0900000000', 'ADMIN'),
('khachhang1', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Nguyễn Văn A',  'khach1@gmail.com', '0901111111', 'CUSTOMER');

INSERT INTO cinemas (cinema_name, address, hotline) VALUES
(N'Cinema Đông Á - Long Biên', N'123 Nguyễn Văn Cừ, Long Biên, Hà Nội', '19006017'),
(N'Cinema Đông Á - Cầu Giấy',  N'45 Trần Duy Hưng, Cầu Giấy, Hà Nội',   '19006018');

INSERT INTO rooms (cinema_id, room_name, room_type, total_seats) VALUES
(1, N'Phòng 1', '2D',   40),
(1, N'Phòng 2', 'IMAX', 40),
(2, N'Phòng 1', '3D',   40);

-- Sinh ghế: mỗi phòng 5 hàng (A-E) x 8 ghế, hàng D-E là VIP
INSERT INTO seats (room_id, seat_row, seat_number, seat_type)
SELECT r.room_id, x.seat_row, n.num,
       CASE WHEN x.seat_row IN ('D','E') THEN 'VIP' ELSE 'NORMAL' END
FROM rooms r
CROSS JOIN (VALUES ('A'),('B'),('C'),('D'),('E')) AS x(seat_row)
CROSS JOIN (VALUES (1),(2),(3),(4),(5),(6),(7),(8)) AS n(num);

INSERT INTO movies (title, description, duration, genre, director, actors, poster_url, trailer_url, release_date, age_rating, status) VALUES
(N'Lật Mặt 8', N'Bộ phim hành động - hài hước của đạo diễn Lý Hải.', 120, N'Hành động, Hài', N'Lý Hải', N'Lý Hải, Kaity Nguyễn',
 'https://placehold.co/300x420?text=Lat+Mat+8', '', '2026-04-30', 'C13', 'SHOWING'),
(N'Mai', N'Câu chuyện tình cảm đầy cảm xúc.', 131, N'Tâm lý, Tình cảm', N'Trấn Thành', N'Phương Anh Đào, Trấn Thành',
 'https://placehold.co/300x420?text=Mai', '', '2026-02-10', 'C16', 'SHOWING'),
(N'Godzilla x Kong 2', N'Cuộc chiến giữa hai quái vật huyền thoại tiếp tục.', 115, N'Hành động, Viễn tưởng', N'Adam Wingard', N'Rebecca Hall',
 'https://placehold.co/300x420?text=Godzilla+x+Kong', '', '2026-11-01', 'C13', 'COMING_SOON');

DECLARE @today DATE = CAST(GETDATE() AS DATE);
INSERT INTO showtimes (movie_id, room_id, show_date, start_time, end_time, base_price) VALUES
(1, 1, @today,                    '18:00', '20:00', 75000),
(1, 2, @today,                    '20:30', '22:30', 90000),
(2, 1, @today,                    '20:30', '22:41', 75000),
(1, 1, DATEADD(DAY, 1, @today),   '18:00', '20:00', 75000);

INSERT INTO combos (combo_name, description, price, image_url) VALUES
(N'Combo 1 - Bắp ngọt + Nước', N'Bắp rang bơ ngọt size L + 1 nước ngọt size L', 79000, ''),
(N'Combo 2 - Đôi bạn',         N'2 nước + 1 bắp lớn dùng chung',                109000, '');
GO

-- Phim hot + tài khoản nhân viên (thêm sau)
INSERT INTO movies (title, description, duration, genre, director, actors, poster_url, trailer_url, release_date, age_rating, status) VALUES
(N'Digger', N'Rockwell, một ông trùm dầu mỏ quyền lực do Tom Cruise thủ vai, bị cuốn vào cuộc chơi quyền lực không khoan nhượng.', 150, N'Hành động, Chính kịch', N'Alejandro G. Iñárritu', N'Tom Cruise', '/assets/img/posters/digger.svg', '', '2026-10-02', 'C16', 'SHOWING'),
(N'Trái Tim Quái Thú', N'Bộ phim ra rạp ngày 02/10/2026 tại Việt Nam.', 110, N'Tình cảm, Giả tưởng', N'Đang cập nhật', N'Đang cập nhật', '/assets/img/posters/trai-tim-quai-thu.svg', '', '2026-10-02', 'C13', 'SHOWING'),
(N'Quỷ Dắt Tay', N'Phim kinh dị ra rạp ngày 02/10/2026.', 100, N'Kinh dị', N'Đang cập nhật', N'Đang cập nhật', '/assets/img/posters/quy-dat-tay.svg', '', '2026-10-02', 'C18', 'SHOWING'),
(N'Thần Sư Chung Quỳ: Linh Giới Đại Chiến', N'Cuộc chiến giữa người và quỷ giới do Chung Quỳ dẫn dắt.', 105, N'Hành động, Giả tưởng', N'Đang cập nhật', N'Đang cập nhật', '/assets/img/posters/than-su-chung-quy.svg', '', '2026-10-02', 'C13', 'SHOWING'),
(N'Quyết Cưa Anh Này', N'Phim hài tình cảm ra rạp ngày 02/10/2026.', 105, N'Hài, Tình cảm', N'Đang cập nhật', N'Đang cập nhật', '/assets/img/posters/quyet-cua-anh-nay.svg', '', '2026-10-02', 'C13', 'SHOWING'),
(N'Án Mạng Karaoke', N'Vụ án bí ẩn xảy ra trong một quán karaoke.', 100, N'Trinh thám, Kinh dị', N'Đang cập nhật', N'Đang cập nhật', '/assets/img/posters/an-mang-karaoke.svg', '', '2026-10-02', 'C16', 'SHOWING'),
(N'Quỷ Ăn Tạng 4: Hổ Tinh', N'Phần 4 của loạt phim kinh dị Quỷ Ăn Tạng, khởi chiếu 09/10/2026.', 110, N'Kinh dị', N'Đang cập nhật', N'Đang cập nhật', '/assets/img/posters/quy-an-tang-4.svg', '', '2026-10-09', 'C18', 'COMING_SOON'),
(N'Án Mạng Xém Hoàn Hảo', N'Vụ án mạng tưởng chừng hoàn hảo, khởi chiếu 09/10/2026.', 105, N'Trinh thám, Hài', N'Đang cập nhật', N'Đang cập nhật', '/assets/img/posters/an-mang-xem-hoan-hao.svg', '', '2026-10-09', 'C16', 'COMING_SOON'),
(N'Chị Chị Em Em 3', N'Phần 3 của loạt phim Chị Chị Em Em, khởi chiếu 16/10/2026.', 115, N'Tâm lý, Kinh dị', N'Đang cập nhật', N'Đang cập nhật', '/assets/img/posters/chi-chi-em-em-3.svg', '', '2026-10-16', 'C18', 'COMING_SOON'),
(N'Người Nhện: Một Ngày Mới (Spider-Man: Brand New Day)', N'Peter Parker bắt đầu một chương mới trong vai trò người hùng nhện.', 130, N'Hành động, Viễn tưởng', N'Destin Daniel Cretton', N'Tom Holland, Zendaya', '/assets/img/posters/spider-man-brand-new-day.svg', '', '2026-07-31', 'C13', 'SHOWING'),
(N'Dune: Phần Ba (Dune: Part Three)', N'Chương kết của sử thi Dune trên hành tinh sa mạc Arrakis.', 160, N'Viễn tưởng, Phiêu lưu', N'Denis Villeneuve', N'Timothée Chalamet, Zendaya', '/assets/img/posters/dune-3.svg', '', '2026-12-18', 'C13', 'COMING_SOON'),
(N'Avengers: Doomsday', N'Các siêu anh hùng đối đầu với Doctor Doom.', 150, N'Hành động, Siêu anh hùng', N'Anthony Russo, Joe Russo', N'Robert Downey Jr., Chris Hemsworth', '/assets/img/posters/avengers-doomsday.svg', '', '2026-12-18', 'C13', 'COMING_SOON'),
(N'Godzilla Trừ Không (Godzilla Minus Zero)', N'Phần tiếp theo của Godzilla Minus One.', 125, N'Hành động, Viễn tưởng', N'Takashi Yamazaki', N'Ryunosuke Kamiki', '/assets/img/posters/godzilla-minus-zero.svg', '', '2026-11-06', 'C13', 'COMING_SOON'),
(N'Thỏ Ơi!', N'Phim Việt đã tạo tiếng vang tại phòng vé.', 110, N'Hài, Gia đình', N'Đang cập nhật', N'Đang cập nhật', '/assets/img/posters/thoi-oi.svg', '', '2026-03-01', 'P', 'SHOWING'),
(N'Khóa Chặt Cửa Nào Suzume', N'Phim hoạt hình của Makoto Shinkai, công chiếu lại.', 122, N'Hoạt hình, Phiêu lưu', N'Makoto Shinkai', N'Nanoka Hara', '/assets/img/posters/khoa-chat-cua-nao-suzume.svg', '', '2026-10-02', 'P', 'SHOWING');

-- Tài khoản nhân viên (mật khẩu: 123456)
IF NOT EXISTS (SELECT 1 FROM users WHERE username='nhanvien')
INSERT INTO users (username, password, full_name, email, phone, role) VALUES
('nhanvien', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Nhân viên quầy vé', 'nhanvien@cinema.vn', '0902222222', 'STAFF');
GO

-- Soát vé
CREATE TABLE ticket_checkins (
    checkin_id INT IDENTITY(1,1) PRIMARY KEY,
    booking_id INT NOT NULL,
    seat_id    INT NOT NULL,
    checked_at DATETIME NOT NULL DEFAULT GETDATE(),
    staff_id   INT NULL,
    CONSTRAINT uq_checkin UNIQUE (booking_id, seat_id),
    CONSTRAINT fk_checkin_booking FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE,
    CONSTRAINT fk_checkin_seat    FOREIGN KEY (seat_id)    REFERENCES seats(seat_id)
);
GO
-- Ghế đôi (hàng F, 4 ghế đôi mỗi phòng) - chỉ thêm nếu phòng chưa có hàng F
INSERT INTO seats (room_id, seat_row, seat_number, seat_type)
SELECT r.room_id, 'F', n.num, 'COUPLE'
FROM rooms r CROSS JOIN (VALUES (1),(2),(3),(4)) AS n(num)
WHERE NOT EXISTS (SELECT 1 FROM seats s WHERE s.room_id = r.room_id AND s.seat_row = 'F');
GO
UPDATE rooms SET total_seats = (SELECT COUNT(*) FROM seats s WHERE s.room_id = rooms.room_id);
GO

-- Bắp nước & quà lưu niệm
UPDATE combos SET category='COMBO' WHERE category IS NULL OR category='';
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Combo Gia đình')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Combo Gia đình', N'2 bắp lớn + 4 nước ngọt', 219000, '/assets/img/products/combo-gia-dinh.svg', 'COMBO', NULL, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Bắp rang bơ ngọt (L)')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Bắp rang bơ ngọt (L)', N'Bắp rang bơ truyền thống, size lớn', 59000, '/assets/img/products/bap-bo-ngot.svg', 'POPCORN', NULL, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Bắp caramel (L)')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Bắp caramel (L)', N'Bắp phủ caramel giòn ngọt', 69000, '/assets/img/products/bap-caramel.svg', 'POPCORN', NULL, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Bắp phô mai (L)')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Bắp phô mai (L)', N'Bắp rang vị phô mai béo', 69000, '/assets/img/products/bap-pho-mai.svg', 'POPCORN', NULL, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Bắp mix 2 vị')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Bắp mix 2 vị', N'Một nửa caramel, một nửa phô mai', 79000, '/assets/img/products/bap-mix.svg', 'POPCORN', NULL, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Pepsi (L)')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Pepsi (L)', N'Nước ngọt Pepsi ly lớn', 39000, '/assets/img/products/pepsi.svg', 'DRINK', NULL, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Coca-Cola (L)')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Coca-Cola (L)', N'Nước ngọt Coca-Cola ly lớn', 39000, '/assets/img/products/coca-cola.svg', 'DRINK', NULL, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'7Up (L)')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'7Up (L)', N'Nước ngọt 7Up ly lớn', 39000, '/assets/img/products/7up.svg', 'DRINK', NULL, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Soda chanh')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Soda chanh', N'Soda chanh tươi mát', 45000, '/assets/img/products/soda-chanh.svg', 'DRINK', NULL, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Soda dâu')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Soda dâu', N'Soda vị dâu', 45000, '/assets/img/products/soda-dau.svg', 'DRINK', NULL, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Nước suối')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Nước suối', N'Nước suối 500ml', 25000, '/assets/img/products/nuoc-suoi.svg', 'DRINK', NULL, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Mô hình Conan Edogawa 10cm')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Mô hình Conan Edogawa 10cm', N'Mô hình PVC sưu tầm, hộp quà', 189000, '/assets/img/products/mo-hinh-conan.svg', 'MERCH', 20, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Mô hình Pikachu 12cm')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Mô hình Pikachu 12cm', N'Mô hình Pokémon sưu tầm, hộp quà', 229000, '/assets/img/products/mo-hinh-pikachu.svg', 'MERCH', 15, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Móc khóa Pikachu')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Móc khóa Pikachu', N'Móc khóa Pokémon cao su mềm', 79000, '/assets/img/products/moc-khoa-pikachu.svg', 'MERCH', 50, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Ly Cinema Đông Á x Người Nhện')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Ly Cinema Đông Á x Người Nhện', N'Ly sưu tầm in logo rạp và chủ đề phim, kèm nắp và ống hút', 249000, '/assets/img/products/ly-nguoi-nhen.svg', 'MERCH', 30, 1);
IF NOT EXISTS (SELECT 1 FROM combos WHERE combo_name=N'Ly Cinema Đông Á x Dune')
  INSERT INTO combos (combo_name, description, price, image_url, category, stock, active) VALUES (N'Ly Cinema Đông Á x Dune', N'Ly sưu tầm in logo rạp và chủ đề phim, kèm nắp và ống hút', 249000, '/assets/img/products/ly-dune.svg', 'MERCH', 30, 1);
GO

-- Phim hot hiển thị trên banner trang khách
UPDATE movies SET is_featured = 1
WHERE title IN (N'Digger', N'Người Nhện: Một Ngày Mới (Spider-Man: Brand New Day)', N'Dune: Phần Ba (Dune: Part Three)', N'Avengers: Doomsday', N'Thỏ Ơi!', N'Chị Chị Em Em 3');
GO
