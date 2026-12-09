-- ============================================================
-- THÊM SUẤT CHIẾU CHO TẤT CẢ PHIM ĐANG CHIẾU (7 ngày tới)
-- Chạy trong SSMS, trên database cinema_db.
-- An toàn khi chạy lại: không tạo suất trùng, không chồng giờ trong cùng phòng.
-- Không xóa dữ liệu cũ.
-- ============================================================
USE cinema_db;
GO

SET NOCOUNT ON;

DECLARE @today DATE = CAST(GETDATE() AS DATE);
DECLARE @movie_id INT, @duration INT;
DECLARE @day INT, @slot INT, @room INT;
DECLARE @date DATE, @start TIME, @end TIME, @price DECIMAL(10,0);
DECLARE @inserted INT = 0;

-- 3 khung giờ chiếu mỗi ngày cho mỗi phim
DECLARE @slots TABLE (slot_no INT, start_time TIME);
INSERT INTO @slots VALUES (1, '10:00'), (2, '15:00'), (3, '20:00');

DECLARE movie_cur CURSOR FOR
    SELECT movie_id, duration FROM movies WHERE status = 'SHOWING' ORDER BY movie_id;

OPEN movie_cur;
FETCH NEXT FROM movie_cur INTO @movie_id, @duration;

WHILE @@FETCH_STATUS = 0
BEGIN
    SET @day = 0;
    WHILE @day < 7
    BEGIN
        SET @date = DATEADD(DAY, @day, @today);
        SET @slot = 1;
        WHILE @slot <= 3
        BEGIN
            SELECT @start = start_time FROM @slots WHERE slot_no = @slot;
            SET @end = DATEADD(MINUTE, @duration, @start);

            -- Bỏ qua nếu phim này đã có suất đúng giờ đó trong ngày
            IF NOT EXISTS (SELECT 1 FROM showtimes
                           WHERE movie_id = @movie_id AND show_date = @date AND start_time = @start)
            BEGIN
                -- Tìm phòng đầu tiên còn trống (cách suất khác >= 15 phút dọn phòng)
                SET @room = NULL;
                SELECT TOP 1 @room = r.room_id
                FROM rooms r
                WHERE NOT EXISTS (
                    SELECT 1 FROM showtimes s
                    WHERE s.room_id = r.room_id
                      AND s.show_date = @date
                      AND s.start_time < DATEADD(MINUTE, 15, @end)
                      AND DATEADD(MINUTE, 15, s.end_time) > @start
                )
                ORDER BY ((r.room_id + @movie_id + @slot) % 3), r.room_id;

                IF @room IS NOT NULL
                BEGIN
                    SELECT @price = CASE room_type WHEN 'IMAX' THEN 95000
                                                   WHEN '3D'   THEN 85000
                                                   ELSE 75000 END
                    FROM rooms WHERE room_id = @room;

                    INSERT INTO showtimes (movie_id, room_id, show_date, start_time, end_time, base_price)
                    VALUES (@movie_id, @room, @date, @start, @end, @price);
                    SET @inserted += 1;
                END
            END

            SET @slot += 1;
        END
        SET @day += 1;
    END
    FETCH NEXT FROM movie_cur INTO @movie_id, @duration;
END

CLOSE movie_cur;
DEALLOCATE movie_cur;

PRINT N'Đã thêm ' + CAST(@inserted AS NVARCHAR(10)) + N' suất chiếu.';
GO

-- Kiểm tra: mỗi phim đang chiếu có bao nhiêu suất từ hôm nay trở đi
SELECT m.movie_id, m.title, COUNT(s.showtime_id) AS so_suat_chieu
FROM movies m
LEFT JOIN showtimes s ON s.movie_id = m.movie_id AND s.show_date >= CAST(GETDATE() AS DATE)
WHERE m.status = 'SHOWING'
GROUP BY m.movie_id, m.title
ORDER BY m.movie_id;
GO
