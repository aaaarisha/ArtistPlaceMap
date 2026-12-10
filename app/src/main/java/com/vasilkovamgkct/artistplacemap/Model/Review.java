package com.vasilkovamgkct.artistplacemap.Model;

public class Review {
    private String id; // Поле для хранения ID отзыва
    private String userId;
    private String performanceId;
    private String artistId;
    private String reviewText;
    private int rating;

    // Конструктор по умолчанию (нужен для Firestore)
    public Review() {}

    // Конструктор с параметрами
    public Review(String id, String userId, String performanceId, String artistId, String reviewText, int rating) {
        this.id = id; // Инициализация ID отзыва
        this.userId = userId;
        this.performanceId = performanceId;
        this.artistId = artistId;
        this.reviewText = reviewText;
        this.rating = rating;
    }

    // Геттеры и сеттеры
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id; // Сеттер для ID отзыва
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPerformanceId() {
        return performanceId;
    }

    public void setPerformanceId(String performanceId) {
        this.performanceId = performanceId;
    }

    public String getArtistId() {
        return artistId;
    }

    public void setArtistId(String artistId) {
        this.artistId = artistId;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }
}