-- ============================================================
-- NÂNG CẤP DATABASE ĐÃ CÓ (an toàn khi chạy nhiều lần, không mất dữ liệu)
-- Gồm: quầy bán vé nhân viên + sửa lỗi hủy vé/đổi mật khẩu + ghế đôi
--       + bắp nước & quà lưu niệm + soát vé + phim hot trên banner
-- ============================================================
USE cinema_db;
GO

-- 1) Quầy bán vé: khách vãng lai không tài khoản
ALTER TABLE bookings ALTER COLUMN user_id INT NULL;
GO
IF COL_LENGTH('bookings','customer_name')  IS NULL ALTER TABLE bookings ADD customer_name  NVARCHAR(100) NULL;
IF COL_LENGTH('bookings','customer_phone') IS NULL ALTER TABLE bookings ADD customer_phone VARCHAR(15)   NULL;
IF COL_LENGTH('bookings','staff_id')       IS NULL ALTER TABLE bookings ADD staff_id       INT           NULL;
IF COL_LENGTH('bookings','channel')        IS NULL ALTER TABLE bookings ADD channel        VARCHAR(10)   NOT NULL DEFAULT 'ONLINE';
IF COL_LENGTH('bookings','payment_method') IS NULL ALTER TABLE bookings ADD payment_method VARCHAR(10)   NOT NULL DEFAULT 'ONLINE';
GO
IF OBJECT_ID('fk_bookings_staff') IS NULL ALTER TABLE bookings ADD CONSTRAINT fk_bookings_staff FOREIGN KEY (staff_id) REFERENCES users(user_id);
IF OBJECT_ID('ck_bookings_channel') IS NULL ALTER TABLE bookings ADD CONSTRAINT ck_bookings_channel CHECK (channel IN ('ONLINE','COUNTER'));
GO

-- 2) Ghi lý do hủy vé
IF COL_LENGTH('bookings','cancel_reason') IS NULL ALTER TABLE bookings ADD cancel_reason NVARCHAR(200) NULL;
IF COL_LENGTH('bookings','cancelled_at')  IS NULL ALTER TABLE bookings ADD cancelled_at  DATETIME NULL;
IF COL_LENGTH('bookings','cancelled_by')  IS NULL ALTER TABLE bookings ADD cancelled_by  INT NULL;
GO

-- 3) Bắt khách đổi mật khẩu lần đầu khi nhân viên tạo hộ tài khoản
IF COL_LENGTH('users','must_change_password') IS NULL ALTER TABLE users ADD must_change_password BIT NOT NULL DEFAULT 0;
GO

-- 4) Bắp nước & quà lưu niệm
IF COL_LENGTH('combos','category') IS NULL ALTER TABLE combos ADD category VARCHAR(10) NOT NULL DEFAULT 'COMBO';
IF COL_LENGTH('combos','stock')    IS NULL ALTER TABLE combos ADD stock    INT NULL;                 -- NULL = không giới hạn
IF COL_LENGTH('combos','active')   IS NULL ALTER TABLE combos ADD active   BIT NOT NULL DEFAULT 1;
IF COL_LENGTH('booking_combos','unit_price') IS NULL ALTER TABLE booking_combos ADD unit_price DECIMAL(10,0) NOT NULL DEFAULT 0;
GO

-- 5) Phim hot trên banner
IF COL_LENGTH('movies','is_featured') IS NULL ALTER TABLE movies ADD is_featured BIT NOT NULL DEFAULT 0;
GO

-- 6) Soát vé tại cửa phòng chiếu
IF OBJECT_ID('ticket_checkins') IS NULL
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
