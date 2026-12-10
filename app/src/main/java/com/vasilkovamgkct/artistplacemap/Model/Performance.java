package com.vasilkovamgkct.artistplacemap.Model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Performance {

    private String title;
    private String description;
    private Date dateTime;
    private double latitude;
    private double longitude;
    private String artist;
    private String subscriptionType;

    // Пустой конструктор (нужен для Firestore)
    public Performance() {
        // Этот конструктор должен быть пустым
    }

    // Конструктор с параметрами
    public Performance(String title, String description, Date dateTime, double latitude, double longitude, String artist, String subscriptionType) {
        this.title = title;
        this.description = description;
        this.dateTime = dateTime;
        this.latitude = latitude;
        this.longitude = longitude;
        this.artist = artist;
        this.subscriptionType = subscriptionType;
    }
    // Новый конструктор для поиска
    public Performance(String artist, String title) {
        this.artist = artist;
        this.title = title;
    }

    // Возвращает дату в формате "yyyy-MM-dd"
    public String getDate() {
        final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        return dateFormat.format(dateTime);
    }

    // Возвращает время в формате "HH:mm"
    public String getTime() {
        final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        return timeFormat.format(dateTime);
    }

    // Возвращает полную дату и время
    public Date getDateTime() {
        return dateTime;
    }

    public void setDateTime(Date dateTime) {
        this.dateTime = dateTime;
    }

    // Остальные геттеры и сеттеры
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getSubscriptionType() {
        return subscriptionType;
    }

    public void setSubscriptionType(String subscriptionType) {
        this.subscriptionType = subscriptionType;
    }
}
