-- ============================================================
-- CSDL QUẢN LÝ RẠP CHIẾU PHIM (CinemaManagement)
-- Chạy toàn bộ file này trong MySQL Workbench / phpMyAdmin / cmd
-- ============================================================

DROP DATABASE IF EXISTS cinema_db;
CREATE DATABASE cinema_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinema_db;

-- Bảng tài khoản admin
CREATE TABLE tai_khoan (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    ho_ten VARCHAR(100),
    vai_tro VARCHAR(20) DEFAULT 'ADMIN'
);

-- Bảng phim
CREATE TABLE phim (
    id INT PRIMARY KEY AUTO_INCREMENT,
    ten_phim VARCHAR(200) NOT NULL,
    mo_ta TEXT,
    the_loai VARCHAR(100),
    dao_dien VARCHAR(150),
    dien_vien VARCHAR(255),
    thoi_luong INT NOT NULL COMMENT 'Thời lượng (phút)',
    ngay_khoi_chieu DATE,
    poster_url VARCHAR(500),
    trang_thai VARCHAR(20) DEFAULT 'DANG_CHIEU' COMMENT 'DANG_CHIEU, SAP_CHIEU, NGUNG_CHIEU'
);

-- Bảng phòng chiếu
CREATE TABLE phong_chieu (
    id INT PRIMARY KEY AUTO_INCREMENT,
    ten_phong VARCHAR(50) NOT NULL,
    so_hang INT NOT NULL DEFAULT 5,
    so_cot INT NOT NULL DEFAULT 8
);

-- Bảng ghế (sinh tự động theo phòng)
CREATE TABLE ghe (
    id INT PRIMARY KEY AUTO_INCREMENT,
    phong_id INT NOT NULL,
    ma_ghe VARCHAR(10) NOT NULL COMMENT 'VD: A1, A2, B1...',
    loai_ghe VARCHAR(20) DEFAULT 'THUONG' COMMENT 'THUONG hoặc VIP',
    FOREIGN KEY (phong_id) REFERENCES phong_chieu(id) ON DELETE CASCADE,
    UNIQUE KEY uk_ghe (phong_id, ma_ghe)
);

-- Bảng lịch chiếu
CREATE TABLE lich_chieu (
    id INT PRIMARY KEY AUTO_INCREMENT,
    phim_id INT NOT NULL,
    phong_id INT NOT NULL,
    ngay_chieu DATE NOT NULL,
    gio_chieu TIME NOT NULL,
    gia_ve DECIMAL(10,0) NOT NULL DEFAULT 75000,
    FOREIGN KEY (phim_id) REFERENCES phim(id) ON DELETE CASCADE,
    FOREIGN KEY (phong_id) REFERENCES phong_chieu(id) ON DELETE CASCADE
);

-- Bảng vé
CREATE TABLE ve (
    id INT PRIMARY KEY AUTO_INCREMENT,
    lich_chieu_id INT NOT NULL,
    ghe_id INT NOT NULL,
    ten_khach VARCHAR(150) NOT NULL,
    sdt_khach VARCHAR(20),
    gia_ve DECIMAL(10,0) NOT NULL,
    ngay_dat DATETIME DEFAULT CURRENT_TIMESTAMP,
    trang_thai VARCHAR(20) DEFAULT 'DA_DAT' COMMENT 'DA_DAT, DA_HUY, DA_THANH_TOAN',
    FOREIGN KEY (lich_chieu_id) REFERENCES lich_chieu(id) ON DELETE CASCADE,
    FOREIGN KEY (ghe_id) REFERENCES ghe(id) ON DELETE CASCADE,
    UNIQUE KEY uk_ve (lich_chieu_id, ghe_id)
);

-- ============================================================
-- DỮ LIỆU MẪU
-- ============================================================

-- Tài khoản admin mặc định: username=admin, password=admin123
INSERT INTO tai_khoan (username, password, ho_ten, vai_tro) VALUES
('admin', 'admin123', 'Quản trị viên', 'ADMIN');

-- Phim mẫu
INSERT INTO phim (ten_phim, mo_ta, the_loai, dao_dien, dien_vien, thoi_luong, ngay_khoi_chieu, poster_url, trang_thai) VALUES
('Nhà Bà Nữ', 'Câu chuyện hài - cảm động về ba thế hệ trong một gia đình.', 'Tâm lý, Hài', 'Trấn Thành', 'Trấn Thành, Lê Giang, Nhã Phương', 116, '2024-01-20', 'https://via.placeholder.com/300x420?text=Nha+Ba+Nu', 'DANG_CHIEU'),
('Mai', 'Chuyện tình của cô gái làm massage tên Mai.', 'Tâm lý, Tình cảm', 'Trấn Thành', 'Phương Anh Đào, Tuấn Trần', 131, '2024-02-10', 'https://via.placeholder.com/300x420?text=Mai', 'DANG_CHIEU'),
('Lật Mặt 7', 'Hành trình của người mẹ vì con cái.', 'Hành động, Tâm lý', 'Lý Hải', 'Thanh Hiền, Trọng Hiếu', 135, '2024-04-26', 'https://via.placeholder.com/300x420?text=Lat+Mat+7', 'DANG_CHIEU'),
('Godzilla x Kong', 'Cuộc đại chiến giữa hai quái vật khổng lồ.', 'Hành động, Viễn tưởng', 'Adam Wingard', 'Rebecca Hall, Dan Stevens', 115, '2024-03-29', 'https://via.placeholder.com/300x420?text=Godzilla+x+Kong', 'SAP_CHIEU');

-- Phòng chiếu mẫu
INSERT INTO phong_chieu (ten_phong, so_hang, so_cot) VALUES
('Phòng 1', 5, 8),
('Phòng 2', 4, 6);

-- Sinh ghế cho Phòng 1 (5 hàng A-E, 8 cột)
INSERT INTO ghe (phong_id, ma_ghe, loai_ghe)
SELECT 1, CONCAT(CHAR(64 + hang), cot), IF(hang >= 4, 'VIP', 'THUONG')
FROM (SELECT 1 AS hang UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5) h
CROSS JOIN (SELECT 1 AS cot UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8) c;

-- Sinh ghế cho Phòng 2 (4 hàng A-D, 6 cột)
INSERT INTO ghe (phong_id, ma_ghe, loai_ghe)
SELECT 2, CONCAT(CHAR(64 + hang), cot), IF(hang >= 3, 'VIP', 'THUONG')
FROM (SELECT 1 AS hang UNION SELECT 2 UNION SELECT 3 UNION SELECT 4) h
CROSS JOIN (SELECT 1 AS cot UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION SELECT 5 UNION SELECT 6) c;

-- Lịch chiếu mẫu
INSERT INTO lich_chieu (phim_id, phong_id, ngay_chieu, gio_chieu, gia_ve) VALUES
(1, 1, CURDATE(), '09:00:00', 75000),
(1, 1, CURDATE(), '13:30:00', 75000),
(1, 2, CURDATE(), '19:00:00', 90000),
(2, 1, CURDATE(), '11:00:00', 75000),
(2, 2, CURDATE(), '20:30:00', 90000),
(3, 2, CURDATE(), '16:00:00', 85000);
