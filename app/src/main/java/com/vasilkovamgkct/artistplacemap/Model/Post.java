package com.vasilkovamgkct.artistplacemap.Model;

import java.util.List;

public class Post {
    private String id;
    private String artistName;
    private String description; // Описание поста
    private long timestamp; // Время создания поста
    private int likeCount; // Количество лайков
    private int commentCount; // Количество комментариев
    private List<String> imageUrl; // Список URL изображений

    // Конструктор без параметров (необходим для Firestore)
    public Post() {}

    // Конструктор с параметрами
    public Post(String artistName, String description, long timestamp, int likeCount, int commentCount, List<String> imageUrl) {
        this.artistName = artistName;
        this.description = description;
        this.timestamp = timestamp;
        this.likeCount = likeCount;
        this.commentCount = commentCount;
        this.imageUrl = imageUrl; // Инициализация imageUrls
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public int getCommentCount() { return commentCount; }
    public void setCommentCount(int commentCount) { this.commentCount = commentCount; }

    public List<String> getImageUrl() { return imageUrl; }
    public void setImageUrl(List<String> imageUrl) { this.imageUrl = imageUrl; }
}