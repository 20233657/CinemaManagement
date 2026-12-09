package com.cinema.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Một phim trên trang Lịch chiếu: các suất đã nhóm theo định dạng (2D / 3D / IMAX / 4DX). */
public class ScheduleMovie {
    private int movieId;
    private String title;
    private String posterUrl;
    private String genre;
    private String ageRating;
    private int duration;
    private final Map<String, List<Showtime>> formats = new LinkedHashMap<>();

    public int getMovieId() { return movieId; }
    public void setMovieId(int movieId) { this.movieId = movieId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getPosterUrl() { return posterUrl; }
    public void setPosterUrl(String posterUrl) { this.posterUrl = posterUrl; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getAgeRating() { return ageRating; }
    public void setAgeRating(String ageRating) { this.ageRating = ageRating; }
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }
    public Map<String, List<Showtime>> getFormats() { return formats; }
}
