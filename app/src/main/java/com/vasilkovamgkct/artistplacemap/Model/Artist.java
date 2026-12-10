package com.vasilkovamgkct.artistplacemap.Model;

public class Artist {
    private String artistName;
    private String portfolio;
    private String aboutMe;
    private String artistType; // Добавляем поле для типа артиста
    // Конструктор
    public Artist(String artistName, String portfolio, String aboutMe,String artistType) {
        this.artistName = artistName;
        this.portfolio = portfolio;
        this.aboutMe = aboutMe;
        this.artistType=artistType;
    }

    // Геттеры и сеттеры
    public String getName() {
        return artistName;
    }

    public String getPortfolio() {
        return portfolio;
    }

    public String getAboutMe() {
        return aboutMe;
    }
    public String getArtistType(){return artistType;}
}
