# -*- coding: utf-8 -*-
"""
Lấy ảnh poster + ảnh nền (backdrop) của phim từ TMDB (themoviedb.org) qua API chính thức,
rồi tạo file SQL cap_nhat_anh_phim.sql để chạy trong SSMS.

Cách dùng (cần Python 3, không cần cài thêm thư viện):
    python tmdb_posters.py API_KEY_CUA_BAN

API key miễn phí: đăng ký tài khoản tại themoviedb.org > Settings > API > tạo key
(dùng cho mục đích cá nhân/học tập). Có thể dùng "API Key" (v3) hoặc "API Read Access Token".
"""
import json
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

API = "https://api.themoviedb.org/3"
IMG_POSTER = "https://image.tmdb.org/t/p/w500"
IMG_BACKDROP = "https://image.tmdb.org/t/p/w1280"
OUT_FILE = "cap_nhat_anh_phim.sql"

# (tên phim TRONG DATABASE, [các từ khóa tìm trên TMDB, thử lần lượt], năm phát hành nếu biết)
MOVIES = [
    ("Lật Mặt 8", ["Lật Mặt 8"], None),
    ("Mai", ["Mai Trấn Thành", "Mai"], 2024),
    ("Digger", ["Digger"], 2026),
    ("Trái Tim Quái Thú", ["Trái Tim Quái Thú"], None),
    ("Quỷ Dắt Tay", ["Quỷ Dắt Tay"], None),
    ("Thần Sư Chung Quỳ: Linh Giới Đại Chiến", ["Thần Sư Chung Quỳ", "Zhong Kui"], None),
    ("Quyết Cưa Anh Này", ["Quyết Cưa Anh Này"], None),
    ("Án Mạng Karaoke", ["Án Mạng Karaoke"], None),
    ("Quỷ Ăn Tạng 4: Hổ Tinh", ["Quỷ Ăn Tạng 4", "Quỷ Ăn Tạng"], None),
    ("Án Mạng Xém Hoàn Hảo", ["Án Mạng Xém Hoàn Hảo"], None),
    ("Chị Chị Em Em 3", ["Chị Chị Em Em 3"], None),
    ("Người Nhện: Một Ngày Mới (Spider-Man: Brand New Day)", ["Spider-Man: Brand New Day"], 2026),
    ("Dune: Phần Ba (Dune: Part Three)", ["Dune: Part Three"], 2026),
    ("Avengers: Doomsday", ["Avengers: Doomsday"], 2026),
    ("Godzilla Trừ Không (Godzilla Minus Zero)", ["Godzilla Minus Zero"], None),
    ("Thỏ Ơi!", ["Thỏ Ơi!"], 2025),
    ("Khóa Chặt Cửa Nào Suzume", ["Suzume", "Suzume no Tojimari"], 2022),
]


def call(path, params, key):
    params = dict(params)
    headers = {"Accept": "application/json"}
    if key.startswith("eyJ"):                 # Read Access Token (v4)
        headers["Authorization"] = "Bearer " + key
    else:                                      # API key (v3)
        params["api_key"] = key
    url = API + path + "?" + urllib.parse.urlencode(params)
    req = urllib.request.Request(url, headers=headers)
    with urllib.request.urlopen(req, timeout=20) as r:
        return json.loads(r.read().decode("utf-8"))


def year_of(item):
    d = (item.get("release_date") or "")[:4]
    return int(d) if d.isdigit() else None


def find(queries, year, key):
    """Trả về kết quả TMDB đầu tiên có poster, ưu tiên đúng năm."""
    for q in queries:
        for use_year in ([True, False] if year else [False]):
            params = {"query": q, "language": "vi-VN", "include_adult": "false"}
            if use_year:
                params["year"] = year
            data = call("/search/movie", params, key)
            results = [r for r in data.get("results", []) if r.get("poster_path")]
            if year:
                same = [r for r in results if year_of(r) and abs(year_of(r) - year) <= 1]
                if same:
                    return same[0]
                if use_year is False and results:
                    pass  # chấp nhận kết quả đầu tiên khi không khớp năm
            if results:
                return results[0]
            time.sleep(0.25)
    return None


def sql_str(s):
    return "N'" + s.replace("'", "''") + "'"


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(1)
    key = sys.argv[1].strip()
    lines = [
        "-- Tạo bởi tmdb_posters.py - ảnh phim lấy từ TMDB (themoviedb.org)",
        "USE cinema_db;",
        "GO",
        "IF COL_LENGTH('movies', 'backdrop_url') IS NULL",
        "    ALTER TABLE movies ADD backdrop_url VARCHAR(255) NULL;",
        "GO",
    ]
    found, missing = 0, []
    for db_title, queries, year in MOVIES:
        try:
            item = find(queries, year, key)
        except urllib.error.HTTPError as e:
            if e.code == 401:
                print("API key không đúng hoặc chưa kích hoạt (lỗi 401). Kiểm tra lại key.")
                sys.exit(2)
            print("Lỗi HTTP %s khi tìm '%s'" % (e.code, db_title))
            missing.append(db_title)
            continue
        except urllib.error.URLError as e:
            print("Không kết nối được tới TMDB: %s" % e.reason)
            sys.exit(3)
        if not item:
            print("[KHÔNG THẤY] %s" % db_title)
            missing.append(db_title)
            continue
        poster = IMG_POSTER + item["poster_path"]
        backdrop = IMG_BACKDROP + item["backdrop_path"] if item.get("backdrop_path") else None
        print("[OK] %-55s -> %s (%s)" % (db_title, item.get("title"), (item.get("release_date") or "?")[:4]))
        sets = "poster_url = '%s'" % poster
        if backdrop:
            sets += ", backdrop_url = '%s'" % backdrop
        lines.append("UPDATE movies SET %s WHERE title = %s;" % (sets, sql_str(db_title)))
        found += 1
        time.sleep(0.25)
    lines += ["GO", "SELECT movie_id, title, poster_url, backdrop_url FROM movies ORDER BY movie_id;", "GO"]
    with open(OUT_FILE, "w", encoding="utf-8-sig") as f:   # utf-8-sig để SSMS đọc đúng tiếng Việt
        f.write("\n".join(lines) + "\n")
    print("\nĐã tạo %s: %d phim có ảnh, %d phim không tìm thấy." % (OUT_FILE, found, len(missing)))
    if missing:
        print("Phim không tìm thấy sẽ giữ ảnh cũ:", "; ".join(missing))
    print("Kiểm tra dòng [OK] ở trên: tên phim TMDB phải đúng phim bạn muốn trước khi chạy file SQL.")


if __name__ == "__main__":
    main()
