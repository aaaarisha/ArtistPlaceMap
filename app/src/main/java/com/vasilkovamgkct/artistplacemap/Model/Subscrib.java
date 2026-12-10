package com.vasilkovamgkct.artistplacemap.Model;

import java.util.Date;

public class Subscrib {
    private String userId;              // Идентификатор пользователя
    private String artistId;            // Идентификатор артиста
    private boolean isPaid;              // Флаг, указывающий, платная ли подписка
    private double amount;               // Сумма подписки (0 для бесплатной)
    private String subscriptionType;     // Тип подписки (например, "бесплатная", "месяц", "квартал")
    private Date subscriptionStartDate;  // Дата начала подписки (для платной)
    private Date subscriptionEndDate;    // Дата окончания подписки (для платной)
    private boolean isActive;            // Флаг активности подписки

    // Конструктор по умолчанию
    public Subscrib() {
    }

    // Конструктор с параметрами
    public Subscrib(String userId, String artistId, boolean isPaid, double amount,
                    String subscriptionType, Date subscriptionStartDate,
                    Date subscriptionEndDate, boolean isActive) {
        this.userId = userId;
        this.artistId = artistId;
        this.isPaid = isPaid;
        this.amount = amount;
        this.subscriptionType = subscriptionType;
        this.subscriptionStartDate = subscriptionStartDate;
        this.subscriptionEndDate = subscriptionEndDate;
        this.isActive = isActive;
    }

    // Геттеры и сеттеры
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getArtistId() {
        return artistId;
    }

    public void setArtistId(String artistId) {
        this.artistId = artistId;
    }

    public boolean isPaid() {
        return isPaid;
    }

    public void setPaid(boolean paid) {
        isPaid = paid;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getSubscriptionType() {
        return subscriptionType;
    }

    public void setSubscriptionType(String subscriptionType) {
        this.subscriptionType = subscriptionType;
    }

    public Date getSubscriptionStartDate() {
        return subscriptionStartDate;
    }

    public void setSubscriptionStartDate(Date subscriptionStartDate) {
        this.subscriptionStartDate = subscriptionStartDate;
    }

    public Date getSubscriptionEndDate() {
        return subscriptionEndDate;
    }

    public void setSubscriptionEndDate(Date subscriptionEndDate) {
        this.subscriptionEndDate = subscriptionEndDate;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}