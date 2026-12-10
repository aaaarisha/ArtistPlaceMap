package com.vasilkovamgkct.artistplacemap.Model;

public class Donation {
    private String from;  // Имя отправителя
    private String to;    // Имя получателя
    private double amount; // Сумма доната
    private String rewardTitle; // Название награды
    private String date;  // Дата доната (опционально)

    // Конструктор по умолчанию (нужен для Firebase)
    public Donation() {}

    // Конструктор с параметрами
    public Donation(String from, String to, double amount, String rewardTitle, String date) {
        this.from = from;
        this.to = to;
        this.amount = amount;
        this.rewardTitle = rewardTitle;
        this.date = date;
    }

    // Геттеры и сеттеры
    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getRewardTitle() {
        return rewardTitle;
    }

    public void setRewardTitle(String rewardTitle) {
        this.rewardTitle = rewardTitle;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}

