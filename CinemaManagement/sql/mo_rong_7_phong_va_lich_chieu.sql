-- ============================================================
-- MỞ RỘNG LÊN 7 PHÒNG CHIẾU + TẠO LỊCH CHIẾU 7 NGÀY TỚI
-- Chạy trong SSMS trên database cinema_db (bấm F5 một lần cho cả file).
-- Chạy lại nhiều lần vẫn an toàn.
--
-- PHẦN 1: thêm phòng cho đủ 7 phòng (có sơ đồ ghế như các phòng cũ),
--         đánh lại tên phòng thành Phòng 1..7 (không trùng tên giữa 2 rạp).
-- PHẦN 2: xếp lịch cho mọi phim SHOWING:
--   - 5 suất/phòng/ngày: 09:00, 12:00, 15:00, 18:00, 21:00
--   - Mỗi phim có ít nhất 3 suất MỖI NGÀY; phim hot (is_featured) có thêm suất
--   - Phim C16/C18 không chiếu suất 09:00; phim P (mọi lứa tuổi) không chiếu 21:00
--   - Không suất nào kết thúc sau 23:30, cách nhau tối thiểu 15 phút dọn phòng
--   - Giá: 2D 75.000 | 3D 85.000 | IMAX 95.000 | 4DX 110.000
-- Lưu ý: xóa các suất chiếu từ hôm nay trở đi MÀ CHƯA CÓ ĐƠN ĐẶT VÉ rồi tạo lại.
-- ============================================================
USE cinema_db;
GO

SET NOCOUNT ON;
GO

-- ===================== PHẦN 1: PHÒNG CHIẾU =====================
DECLARE @need INT = 7 - (SELECT COUNT(*) FROM rooms);
DECLARE @c1 INT = (SELECT MIN(cinema_id) FROM cinemas);
DECLARE @c2 INT = (SELECT MAX(cinema_id) FROM cinemas);

IF @need > 0
BEGIN
    INSERT INTO rooms (cinema_id, room_name, room_type, total_seats)
    SELECT TOP (@need) v.cinema_id, v.room_name, v.room_type, 0
    FROM (VALUES (@c1, N'Phòng 4', '2D'),
                 (@c1, N'Phòng 5', '4DX'),
                 (@c2, N'Phòng 6', '2D'),
                 (@c2, N'Phòng 7', '3D')) AS v(cinema_id, room_name, room_type)
    ORDER BY v.room_name;
END

-- Ghế thường + VIP (A-E, mỗi hàng 8 ghế; hàng D-E là VIP) cho phòng chưa có ghế
INSERT INTO seats (room_id, seat_row, seat_number, seat_type)
SELECT r.room_id, x.seat_row, n.num,
       CASE WHEN x.seat_row IN ('D','E') THEN 'VIP' ELSE 'NORMAL' END
FROM rooms r
CROSS JOIN (VALUES ('A'),('B'),('C'),('D'),('E')) AS x(seat_row)
CROSS JOIN (VALUES (1),(2),(3),(4),(5),(6),(7),(8)) AS n(num)
WHERE NOT EXISTS (SELECT 1 FROM seats s WHERE s.room_id = r.room_id);

-- Ghế đôi hàng F (4 ghế) cho phòng chưa có hàng F
INSERT INTO seats (room_id, seat_row, seat_number, seat_type)
SELECT r.room_id, 'F', n.num, 'COUPLE'
FROM rooms r CROSS JOIN (VALUES (1),(2),(3),(4)) AS n(num)
WHERE NOT EXISTS (SELECT 1 FROM seats s WHERE s.room_id = r.room_id AND s.seat_row = 'F');

UPDATE rooms SET total_seats = (SELECT COUNT(*) FROM seats s WHERE s.room_id = rooms.room_id);

-- Đánh lại tên: Phòng 1..7 theo thứ tự room_id (tên không trùng giữa các rạp)
UPDATE r SET r.room_name = N'Phòng ' + CAST(x.rn AS NVARCHAR(10))
FROM rooms r
JOIN (SELECT room_id, ROW_NUMBER() OVER (ORDER BY room_id) AS rn FROM rooms) x
  ON x.room_id = r.room_id;
GO

-- ===================== PHẦN 2: LỊCH CHIẾU =====================
DECLARE @today DATE = CAST(GETDATE() AS DATE);
DECLARE @days INT = 7;

DECLARE @mv TABLE (mn INT PRIMARY KEY, movie_id INT, duration INT, age_rating VARCHAR(10), is_featured BIT);
INSERT INTO @mv
SELECT ROW_NUMBER() OVER (ORDER BY movie_id) - 1, movie_id, duration, age_rating, is_featured
FROM movies WHERE status = 'SHOWING';

DECLARE @rm TABLE (rn INT PRIMARY KEY, room_id INT, room_type VARCHAR(10));
INSERT INTO @rm
SELECT ROW_NUMBER() OVER (ORDER BY room_id) - 1, room_id, room_type FROM rooms;

DECLARE @tm TABLE (tn INT PRIMARY KEY, st TIME);
INSERT INTO @tm VALUES (0, '09:00'), (1, '12:00'), (2, '15:00'), (3, '18:00'), (4, '21:00');

DECLARE @N INT = (SELECT COUNT(*) FROM @mv);
DECLARE @R INT = (SELECT COUNT(*) FROM @rm);
DECLARE @T INT = (SELECT COUNT(*) FROM @tm);

IF @N = 0 OR @R = 0
BEGIN
    PRINT N'Không có phim đang chiếu hoặc chưa có phòng chiếu.';
    RETURN;
END

-- Xóa lịch cũ từ hôm nay chưa có đơn đặt
DELETE FROM showtimes
WHERE show_date >= @today
  AND showtime_id NOT IN (SELECT showtime_id FROM bookings);

DECLARE @day INT = 0, @round INT, @k INT, @m INT, @i INT, @j INT, @tn INT, @rn INT;
DECLARE @placed BIT, @ok BIT, @hot BIT;
DECLARE @movie_id INT, @dur INT, @age VARCHAR(10);
DECLARE @room_id INT, @room_type VARCHAR(10);
DECLARE @date DATE, @start TIME, @end TIME, @price DECIMAL(10,0);
DECLARE @inserted INT = 0;

WHILE @day < @days
BEGIN
    SET @date = DATEADD(DAY, @day, @today);
    SET @round = 0;

    WHILE @round < 4          -- vòng 0-2: mọi phim; vòng 3: chỉ phim hot
    BEGIN
        SET @k = 0;
        WHILE @k < @N
        BEGIN
            SET @m = (@k + @day) % @N;   -- xoay thứ tự phim theo ngày để công bằng
            SELECT @movie_id = movie_id, @dur = duration, @age = age_rating, @hot = is_featured
            FROM @mv WHERE mn = @m;

            IF @round < 3 OR @hot = 1
            BEGIN
                SET @placed = 0;
                SET @i = 0;
                WHILE @i < @T AND @placed = 0
                BEGIN
                    SET @tn = (@m + @round * 2 + @i) % @T;
                    SELECT @start = st FROM @tm WHERE tn = @tn;

                    SET @ok = 1;
                    IF @age IN ('C16', 'C18') AND @tn = 0 SET @ok = 0;       -- phim 16+/18+ không chiếu sáng sớm
                    IF @age = 'P' AND @tn = @T - 1 SET @ok = 0;              -- phim mọi lứa tuổi không chiếu khuya
                    IF DATEDIFF(MINUTE, CAST('00:00' AS TIME), @start) + @dur > 1410 SET @ok = 0;  -- kết thúc trước 23:30
                    IF @ok = 1 AND EXISTS (SELECT 1 FROM showtimes
                                           WHERE movie_id = @movie_id AND show_date = @date AND start_time = @start)
                        SET @ok = 0;

                    IF @ok = 1
                    BEGIN
                        SET @end = DATEADD(MINUTE, @dur, @start);
                        SET @j = 0;
                        WHILE @j < @R AND @placed = 0
                        BEGIN
                            SET @rn = (@m + @j + @day) % @R;
                            SELECT @room_id = room_id, @room_type = room_type FROM @rm WHERE rn = @rn;

                            IF NOT EXISTS (SELECT 1 FROM showtimes x
                                           WHERE x.room_id = @room_id
                                             AND x.show_date = @date
                                             AND x.start_time < DATEADD(MINUTE, 15, @end)
                                             AND DATEADD(MINUTE, 15, x.end_time) > @start)
                            BEGIN
                                SET @price = CASE @room_type WHEN 'IMAX' THEN 95000
                                                             WHEN '3D'   THEN 85000
                                                             WHEN '4DX'  THEN 110000
                                                             ELSE 75000 END;
                                INSERT INTO showtimes (movie_id, room_id, show_date, start_time, end_time, base_price)
                                VALUES (@movie_id, @room_id, @date, @start, @end, @price);
                                SET @placed = 1;
                                SET @inserted += 1;
                            END
                            SET @j += 1;
                        END
                    END
                    SET @i += 1;
                END
            END
            SET @k += 1;
        END
        SET @round += 1;
    END
    SET @day += 1;
END

PRINT N'Đã tạo ' + CAST(@inserted AS NVARCHAR(10)) + N' suất chiếu cho ' + CAST(@days AS NVARCHAR(10)) + N' ngày.';
GO

-- ===================== KIỂM TRA =====================
-- 1) Phòng chiếu (phải đủ 7 phòng, mỗi phòng 44 ghế)
SELECT r.room_id, r.room_name, r.room_type, r.total_seats, c.cinema_name
FROM rooms r JOIN cinemas c ON c.cinema_id = r.cinema_id
ORDER BY r.room_id;

-- 2) Mỗi phim đang chiếu: tổng suất 7 ngày và số ngày có suất (phải = 7, không phim nào = 0)
SELECT m.movie_id, m.title,
       COUNT(s.showtime_id)        AS so_suat_7_ngay,
       COUNT(DISTINCT s.show_date) AS so_ngay_co_suat
FROM movies m
LEFT JOIN showtimes s ON s.movie_id = m.movie_id AND s.show_date >= CAST(GETDATE() AS DATE)
WHERE m.status = 'SHOWING'
GROUP BY m.movie_id, m.title
ORDER BY m.movie_id;
GO
