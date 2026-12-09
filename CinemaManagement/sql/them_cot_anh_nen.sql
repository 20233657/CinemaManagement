-- Thêm cột ảnh nền ngang (backdrop) cho banner trang chủ.
-- CHẠY FILE NÀY TRƯỚC KHI CHẠY LẠI WEB (code mới đọc cột backdrop_url).
-- Chạy nhiều lần vẫn an toàn.
USE cinema_db;
GO
IF COL_LENGTH('movies', 'backdrop_url') IS NULL
    ALTER TABLE movies ADD backdrop_url VARCHAR(255) NULL;
GO
SELECT movie_id, title, poster_url, backdrop_url FROM movies ORDER BY movie_id;
GO
