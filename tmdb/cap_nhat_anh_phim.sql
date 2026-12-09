-- Tạo bởi tmdb_posters.py - ảnh phim lấy từ TMDB (themoviedb.org)
USE cinema_db;
GO
IF COL_LENGTH('movies', 'backdrop_url') IS NULL
    ALTER TABLE movies ADD backdrop_url VARCHAR(255) NULL;
GO
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/5MRo3arvulO98v27OPO5DXA7UDy.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/aEtvVYN95FDHDP2IzqxaHsFEVWE.jpg' WHERE title = N'Lật Mặt 8';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/2nF8xD200rcDawuCg5ObxxqA2fC.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/zZ6nRdNQNxRnZ1LQ2ttPBZl9AXV.jpg' WHERE title = N'Mai';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/ivaJBdvZiq7An27tKA5Ys2FSHsS.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/b7t3r39Oll5qPxBKzLZ8eHMBD7l.jpg' WHERE title = N'Digger';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/2nVdUaSsD4cV2GwwZpuXbiHIXM.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/bicMU6xVD5deVyKP2azpyx7xkmH.jpg' WHERE title = N'Trái Tim Quái Thú';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/q89FG0yM9Hdf23Ix5cNYPYFU8N5.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/glqP80cgobJTAcnKOaeJX6dVFle.jpg' WHERE title = N'Quỷ Dắt Tay';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/v6alMuGdkpMpgF6rDO3BN2yAH3j.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/3wqcEXkwInpm8u9uu5Vh8tlMQ8.jpg' WHERE title = N'Thần Sư Chung Quỳ: Linh Giới Đại Chiến';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/lFrDNCEspkTMYt6Z81LCyW8eZIl.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/luQZKJZmp92kiwUZeXOpp0SrinL.jpg' WHERE title = N'Quyết Cưa Anh Này';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/o3LCNcEfE0J8qIQ37NKpoOq1Sj5.jpg' WHERE title = N'Án Mạng Karaoke';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/qHUhkGPzMSf6FcQZNbInztr5QkX.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/ssg1qGCCRQEkwBNWHItDppBRQE2.jpg' WHERE title = N'Quỷ Ăn Tạng 4: Hổ Tinh';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/2IBPaHSc0YY55mI9fSyCfcoKi8V.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/uTCA3TcOgFOOPbik0eDzKWhHbOa.jpg' WHERE title = N'Án Mạng Xém Hoàn Hảo';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/qRdoAtvsmg4qNO6uXxoBeH9Z1qO.jpg' WHERE title = N'Chị Chị Em Em 3';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/wqGZVSCUSXE92WH2zyol2REaqT4.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/qeQJx07rK2xm8SD2sJxFKhE7gs0.jpg' WHERE title = N'Người Nhện: Một Ngày Mới (Spider-Man: Brand New Day)';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/dnRsVPYv1WZfcHApkec8fb3NYYf.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/i5E9H7Ik0u61ylDDTbmUpTL3Yw.jpg' WHERE title = N'Dune: Phần Ba (Dune: Part Three)';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/2NRUUSow5XBcmFXJta7W5JrfWk7.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/s4v0UX1anfXm0UvloLsTTJ4v222.jpg' WHERE title = N'Avengers: Doomsday';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/baZ9OVaLuo8rjDkhRPFmOI1rmUb.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/oqrYIDH4tvfEzPe1yqT4jzmAWHQ.jpg' WHERE title = N'Godzilla Trừ Không (Godzilla Minus Zero)';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/rWXJZWweOoDjZXLQuKSsHw14GaO.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/wDUrTRRXh7DzhZtTI1YkAkTc89S.jpg' WHERE title = N'Thỏ Ơi!';
UPDATE movies SET poster_url = 'https://image.tmdb.org/t/p/w500/70f6AyM2U74up5MaPAZJ7AAnKKL.jpg', backdrop_url = 'https://image.tmdb.org/t/p/w1280/4tdV5AeojEdbvn6VpeQrbuDlmzs.jpg' WHERE title = N'Khóa Chặt Cửa Nào Suzume';
GO
SELECT movie_id, title, poster_url, backdrop_url FROM movies ORDER BY movie_id;
GO
