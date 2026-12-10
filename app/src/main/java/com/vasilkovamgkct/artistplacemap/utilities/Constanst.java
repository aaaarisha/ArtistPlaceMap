package com.vasilkovamgkct.artistplacemap.utilities;

public class Constanst {
    public static final String KEY_PREFERENCE_NAME = "ArtistPlaceMap";
    public static final String KEY_COLLECTION_USERS = "users"; // Коллекция пользователей
    public static final String KEY_COLLECTION_SUBSCRIPTION = "subscription"; // Коллекция подписок
    public static final String KEY_NAME = "name"; // Поле имени пользователя
    public static final String KEY_EMAIL = "email"; // Поле email
    public static final String KEY_PASSWORD = "password"; // Поле пароля
    public static final String KEY_USER_ID = "userId"; // Идентификатор пользователя
    public static final String KEY_ROLE = "role"; // Поле роли (user/admin)
    public static final String KEY_USER_ROLE = "user"; // Значение роли пользователя
    public static final String KEY_ADMIN_ROLE = "admin"; // Значение роли администратора
    public static final String KEY_BIO = "bio"; // Поле для биографии пользователя
    public static final String KEY_LAST_LOGIN = "lastLogin"; // Поле для времени последнего входа
    public static final String KEY_BALANCE = "count"; // Поле для баланса пользователя
    public static final String KEY_PHOTOS = "photos"; // Поле для хранения фотографий пользователя

    // Поля документа в коллекции выступлений
    public static final String KEY_COLLECTION_PERFORMANCES = "performances";
    public static final String KEY_PERFORMANCE_ID = "performanceId";
    public static final String KEY_PERFORMANCE_TITLE = "title";
    public static final String KEY_PERFORMANCE_DESCRIPTION = "description";
    public static final String KEY_PERFORMANCE_DATE_TIME = "dateTime";
    public static final String KEY_PERFORMANCE_LATITUDE = "latitude";
    public static final String KEY_PERFORMANCE_LONGITUDE = "longitude";
    public static final String KEY_PERFORMANCE_ARTIST = "artist";
    public static final String KEY_PERFORMANCE_SUBSCRIPTION_TYPE = "subscriptionType";

    public static final String KEY_PERFORMANCE_PHOTO="performancePhoto";
    // Поля документа в коллекции постов
    public static final String KEY_COLLECTION_POSTS = "posts"; // Коллекция постов
    public static final String KEY_POST_ARTIST_NAME = "artistName"; // Идентификатор артиста
    public static final String KEY_POST_DESCRIPTION = "description"; // Описание поста
    public static final String KEY_POST_IMAGE_URL = "imageUrl"; // URL изображения
    public static final String KEY_POST_TIMESTAMP = "timestamp"; // Время создания поста
    public static final String KEY_POST_LIKE_COUNT = "likeCount"; // Количество лайков
    public static final String KEY_POST_COMMENT_COUNT = "commentCount"; // Количество комментариев
    // Поля документа в коллекции лайков
    public static final String KEY_COLLECTION_LIKES = "likes"; // Коллекция лайков
    public static final String KEY_LIKE_USER_ID = "userId"; // Идентификатор пользователя, который поставил лайк
    public static final String KEY_LIKE_POST_ID = "postId"; // Идентификатор поста, которому поставили лайк
    // Поля документа в коллекции артистов
    public static final String KEY_COLLECTION_ARTISTS = "artists";
    public static final String KEY_ARTIST_ID = "artistId";
    public static final String KEY_ARTIST_NAME = "artistName"; // Имя артиста
    public static final String KEY_PORTFOLIO = "portfolio"; // Поле портфолио
    public static final String KEY_ABOUT_ME = "aboutMe"; // Поле "О себе"
    public static final String KEY_PROFILE_PHOTO = "profilePhoto";
    public static final String KEY_ARTIST_TYPE = "artistType";

    // Поля документа в коллекции отзывов
    public static final String KEY_COLLECTION_REVIEWS = "reviews"; // Коллекция отзывов
    public static final String KEY_REVIEW_RATING = "rating"; // Поле для рейтинга в отзыве
    public static final String KEY_REVIEW_TEXT = "reviewText"; // Поле для текста отзыва



}
