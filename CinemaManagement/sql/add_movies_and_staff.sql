-- Chạy file này trên database cinema_db đã có sẵn (không xóa dữ liệu cũ)
USE cinema_db;
GO

-- Tài khoản nhân viên (mật khẩu: 123456)
IF NOT EXISTS (SELECT 1 FROM users WHERE username='nhanvien')
INSERT INTO users (username, password, full_name, email, phone, role) VALUES
('nhanvien', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', N'Nhân viên quầy vé', 'nhanvien@cinema.vn', '0902222222', 'STAFF');
GO

-- Phim mới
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
GO
