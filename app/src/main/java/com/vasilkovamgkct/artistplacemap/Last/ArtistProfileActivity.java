package com.vasilkovamgkct.artistplacemap.Last;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vasilkovamgkct.artistplacemap.Adapter.PhotoPagerAdapter;
import com.vasilkovamgkct.artistplacemap.Adapter.PostAdapter;
import com.vasilkovamgkct.artistplacemap.Model.Donation;
import com.vasilkovamgkct.artistplacemap.Model.Post;
import com.vasilkovamgkct.artistplacemap.R;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;
import com.vasilkovamgkct.artistplacemap.utilities.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class ArtistProfileActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private TextView artistNameTextView, artistTypeTextView, portfolioTextView, aboutMeTextView;
    private ViewPager2 photoViewPager;
    private Button subscribeButton;
    private RecyclerView artistRecyclerView;
    private PostAdapter postAdapter;
    private List<Post> posts = new ArrayList<>();
    private PreferenceManager preferenceManager;
    private List<Boolean> likedStates = new ArrayList<>();
    private String subscriptionDocId; // Переменная для хранения ID подписки

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_artist_profile);

        // Инициализация Firestore
        db = FirebaseFirestore.getInstance();
        preferenceManager = new PreferenceManager(this);
        // Получение данных из Intent
        String artistName = getIntent().getStringExtra("artistName");
        if (artistName == null || artistName.isEmpty()) {
            Toast.makeText(this, "Имя артиста не указано", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
      
        Button donateButton = findViewById(R.id.donateButton);
        donateButton.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Введите сумму доната");
            final EditText input = new EditText(this);
            input.setInputType(InputType.TYPE_CLASS_NUMBER);
            builder.setView(input);

            builder.setPositiveButton("Подтвердить", (dialog, which) -> {
                double donationAmount = Double.parseDouble(input.getText().toString());
                String fromUserId = preferenceManager.getString(Constanst.KEY_USER_ID);
                getArtistIdAndProcessDonation(artistName, fromUserId, donationAmount);
            });
            builder.setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());
            builder.show();
        });

        ImageView backButton = findViewById(R.id.backButton);  // Найдите вашу кнопку по ID
        backButton.setOnClickListener(v -> finish());
        // Инициализация представлений
        subscribeButton = findViewById(R.id.subscribeButton);
        artistNameTextView = findViewById(R.id.artistName);
        artistTypeTextView = findViewById(R.id.ArtistType);
        portfolioTextView = findViewById(R.id.portfolio);
        aboutMeTextView = findViewById(R.id.about_me);
        photoViewPager = findViewById(R.id.photoViewPager2);
        artistRecyclerView = findViewById(R.id.artistRecyclerView);
        LinearLayout socialMediaLayout = findViewById(R.id.socialMediaLayout);

        // Установка LayoutManager для RecyclerView
        artistRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Загрузка профиля артиста
        loadArtistProfile(artistName);
        // Загрузка ссылок на социальные сети
        loadSocialMediaLinks(socialMediaLayout, artistName);
        fetchArtistIdByName(artistName, new Callback<String>() {
            @Override
            public void onSuccess(String artistId) {
                if (artistId != null && !artistId.isEmpty()) {
                    checkSubscriptionStatus(artistId, subscribeButton);

                } else {
                    Log.e("ArtistProfileActivity", "Artist ID is empty");
                    Toast.makeText(ArtistProfileActivity.this, "Ошибка: ID артиста пустой", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(String errorMessage) {
                Log.e("ArtistProfileActivity", "Error fetching artist ID: " + errorMessage);
                Toast.makeText(ArtistProfileActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
        loadUserSubscription();
    }

    private void checkSubscriptionStatus(String artistId, Button subscribeButton) {
        String userId = preferenceManager.getString(Constanst.KEY_USER_ID);

        // Сначала получаем имя артиста по его ID из коллекции артистов
        db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                .document(artistId)  // Получаем документ артиста по его ID
                .get()
                .addOnSuccessListener(artistDoc -> {
                    if (artistDoc.exists()) {
                        String artistName = artistDoc.getString("artistName"); // Предположим, что имя хранится в поле "name"
                        Log.d("Artist Info", "Artist Name: " + artistName);

                        // Проверяем, есть ли у пользователя активная подписка
                        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                                .whereEqualTo("userId", userId)
                                .whereEqualTo("artistId", artistId)
                                .get()
                                .addOnSuccessListener(subscriptionSnapshots -> {
                                    if (!subscriptionSnapshots.isEmpty()) {
                                        DocumentSnapshot subscriptionDoc = subscriptionSnapshots.getDocuments().get(0);
                                        Boolean isActive = subscriptionDoc.getBoolean("isActive");
                                        String subscriptionType = subscriptionDoc.getString("subscriptionType"); // Получаем тип подписки

                                        if (isActive != null && isActive) {
                                            subscribeButton.setText("Подписка: " + subscriptionType);
                                            subscribeButton.setEnabled(false); // Делаем кнопку неактивной
                                        } else {
                                            // Если подписка неактивна, настраиваем кнопку
                                            setupSubscriptionButton(artistId, subscribeButton);
                                        }
                                    } else {
                                        // Подписка не оформлена, настраиваем кнопку для подписки
                                        setupSubscriptionButton(artistId, subscribeButton);
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this, "Ошибка проверки подписки: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        Toast.makeText(this, "Информация об артисте не найдена", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Ошибка получения данных артиста: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }



    private void deactivateSubscription(String subscriptionId) {
        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                .document(subscriptionId)
                .update("isActive", false)
                .addOnSuccessListener(aVoid -> Log.d("Subscription", "Subscription deactivated"))
                .addOnFailureListener(e -> Log.e("Subscription", "Error deactivating subscription", e));
    }


    private void setupSubscriptionButton(String artistId, Button subscribeButton) {
        Log.d("SetupSubscriptionButton", "Setting up button for artistId: " + artistId);
        subscribeButton.setVisibility(View.VISIBLE);
        subscribeButton.setEnabled(true); // Убедитесь, что кнопка активна

        String userId = preferenceManager.getString(Constanst.KEY_USER_ID);
        if (userId.equals(artistId)) {
            Toast.makeText(this, "Вы не можете подписаться на себя", Toast.LENGTH_SHORT).show();
            subscribeButton.setEnabled(false); // Отключаем кнопку
            return;
        }

        subscribeButton.setOnClickListener(v -> {
            Log.d("SetupSubscriptionButton", "Subscribe button clicked");
            showSubscriptionOptions(artistId, subscribeButton);
        });
    }


    private void showSubscriptionOptions(String artistId, Button subscribeButton) {
        String[] options = {"на день", "на неделю", "на месяц"};
        double[] percentages = {0.05, 0.10, 0.15};

        new AlertDialog.Builder(this)
                .setTitle("Выберите тариф")
                .setItems(options, (dialog, which) -> {
                    String selectedOption = options[which];
                    double percentage = percentages[which];
                    processSubscription(artistId, selectedOption, percentage, subscribeButton);
                })
                .show();
    }

    private void loadUserSubscription() {
        String userId = preferenceManager.getString(Constanst.KEY_USER_ID);

        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot subscription : queryDocumentSnapshots.getDocuments()) {
                            Date endDate = subscription.getDate("subscriptionEndDate");
                            if (endDate != null && new Date().after(endDate)) {
                                deactivateSubscription(subscription.getId());
                            } else {
                                subscriptionDocId = subscription.getId();
                                Log.d("LoadSubscription", "Found subscription ID: " + subscriptionDocId);
                            }
                        }
                    } else {
                        Log.d("LoadSubscription", "No subscription found for user: " + userId);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("LoadSubscription", "Error getting subscription", e);
                });
    }


    private void processSubscription(String artistId, String subscriptionType, double percentage, Button subscribeButton) {
        if (subscriptionDocId == null) {
            Toast.makeText(this, "Подписка не найдена", Toast.LENGTH_SHORT).show();
            return;
        }

        // Получаем баланс пользователя
        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                .document(subscriptionDocId)
                .get()
                .addOnSuccessListener(userDoc -> {
                    if (userDoc.exists()) {
                        Long userBalanceObject = userDoc.getLong(Constanst.KEY_BALANCE);
                        long userBalance = userBalanceObject != null ? userBalanceObject : 0L;


                        double subscriptionCost = userBalance * percentage;

                        // Проверка, достаточно ли средств у пользователя
                        if (userBalance >= subscriptionCost) {
                            // Обновляем баланс пользователя
                            db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                                    .document(subscriptionDocId)
                                    .update(Constanst.KEY_BALANCE, userBalance - subscriptionCost)
                                    .addOnSuccessListener(aVoid -> {
                                        Log.d("Subscription", "User balance updated. New balance: " + (userBalance - subscriptionCost));

                                        // Получаем текущий баланс артиста
                                        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                                                .document(artistId)
                                                .get()
                                                .addOnSuccessListener(artistDoc -> {
                                                    if (artistDoc.exists()) {
                                                        Long artistBalanceObject = artistDoc.getLong(Constanst.KEY_BALANCE);
                                                        long artistBalance = artistBalanceObject != null ? artistBalanceObject : 0L;
                                                        double newArtistBalance = artistBalance + subscriptionCost;

                                                        // Обновляем баланс артиста
                                                        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                                                                .document(artistId)
                                                                .update(Constanst.KEY_BALANCE, newArtistBalance)
                                                                .addOnSuccessListener(aVoid2 -> {
                                                                    Log.d("Subscription", "Artist balance updated. New balance: " + newArtistBalance);
                                                                    // Сохраняем данные о подписке в документе пользователя
                                                                    saveSubscriptionData(subscriptionDocId, artistId, subscriptionType, subscriptionCost, subscribeButton);
                                                                })
                                                                .addOnFailureListener(e -> {
                                                                    Log.e("Subscription", "Error updating artist balance", e);
                                                                    Toast.makeText(this, "Ошибка обновления баланса артиста", Toast.LENGTH_SHORT).show();
                                                                });
                                                    } else {
                                                        Log.e("Subscription", "Artist document does not exist");
                                                        Toast.makeText(this, "Ошибка: документ артиста не найден", Toast.LENGTH_SHORT).show();
                                                    }
                                                })
                                                .addOnFailureListener(e -> {
                                                    Log.e("Subscription", "Error fetching artist balance", e);
                                                    Toast.makeText(this, "Ошибка получения баланса артиста", Toast.LENGTH_SHORT).show();
                                                });
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.e("Subscription", "Error updating user balance", e);
                                        Toast.makeText(this, "Ошибка обновления баланса пользователя", Toast.LENGTH_SHORT).show();
                                    });
                        } else {
                            Toast.makeText(this, "Недостаточно средств", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Ошибка получения подписки", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("Subscription", "Error fetching user subscription", e);
                    Toast.makeText(this, "Ошибка при получении подписки", Toast.LENGTH_SHORT).show();
                });
    }

    private void saveSubscriptionData(String userDocId, String artistId, String subscriptionType, double subscriptionCost, Button subscribeButton) {
        Map<String, Object> subscriptionData = new HashMap<>();
        subscriptionData.put("userId", userDocId);
        subscriptionData.put("artistId", artistId);
        subscriptionData.put("subscriptionType", subscriptionType);
        subscriptionData.put("amount", subscriptionCost);
        subscriptionData.put("isActive", true); // Устанавливаем isActive в true
        subscriptionData.put("subscriptionStartDate", new Date());
        subscriptionData.put("subscriptionEndDate", calculateEndDate(subscriptionType));

        // Обновляем документ пользователя, добавляя информацию о подписке
        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                .add(subscriptionData) // Это обновляет только указанные поля
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Подписка активирована!", Toast.LENGTH_SHORT).show();
                    subscribeButton.setText("Подписка: " + subscriptionType);
                    subscribeButton.setEnabled(false);
                })
                .addOnFailureListener(e -> {
                    Log.e("Subscription", "Error updating user subscription data", e);
                    Toast.makeText(this, "Ошибка при сохранении подписки", Toast.LENGTH_SHORT).show();
                });
    }

    private Date calculateEndDate(String subscriptionType) {
        Calendar calendar = Calendar.getInstance();

        switch (subscriptionType) {
            case "на день":
                calendar.add(Calendar.DAY_OF_YEAR, 1);
                break;
            case "на неделю":
                calendar.add(Calendar.WEEK_OF_YEAR, 1);
                break;
            case "на месяц":
                calendar.add(Calendar.MONTH, 1);
                break;
        }

        return calendar.getTime();
    }

    private void fetchArtistIdByName(String artistName, Callback<String> callback) {
        Log.d("ArtistProfileActivity", "Fetching artist ID for: " + artistName);
        db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                .whereEqualTo(Constanst.KEY_ARTIST_NAME, artistName)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    Log.d("ArtistProfileActivity", "Documents found: " + queryDocumentSnapshots.size());
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String artistId = queryDocumentSnapshots.getDocuments().get(0).getId();
                        Log.d("ArtistProfileActivity", "Artist ID found: " + artistId);
                        callback.onSuccess(artistId);
                    } else {
                        Log.e("ArtistProfileActivity", "Artist not found");
                        callback.onFailure("Артист не найден");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("ArtistProfileActivity", "Error fetching artist: ", e);
                    callback.onFailure("Ошибка при поиске артиста: " + e.getMessage());
                });
    }
    public interface Callback<T> {
        void onSuccess(T result);
        void onFailure(String errorMessage);
    }
    private void getArtistIdAndProcessDonation(String artistName, String fromUserId, double amount) {
        db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                .whereEqualTo(Constanst.KEY_ARTIST_NAME, artistName)

                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String artistId = queryDocumentSnapshots.getDocuments().get(0).getId();
                        // Проверка: нельзя отправить донат самому себе
                        if (fromUserId.equals(artistId)) {
                            Toast.makeText(this, "Нельзя отправить донат самому себе", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        processDonation(fromUserId, artistId, amount);
                    } else {
                        Toast.makeText(this, "Артист не найден", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Ошибка при поиске артиста", Toast.LENGTH_SHORT).show();
                });
    }



    private void processDonation(String fromUserId, String toArtistId, double amount) {
        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                .document(fromUserId)
                .get()
                .addOnSuccessListener(userDoc -> {
                    if (userDoc.exists()) {
                        double userBalance = userDoc.getDouble(Constanst.KEY_BALANCE);
                        if (userBalance >= amount) {
                            db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                                    .document(fromUserId)
                                    .update(Constanst.KEY_BALANCE, userBalance - amount)
                                    .addOnSuccessListener(aVoid -> {
                                        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                                                .document(toArtistId)
                                                .get()
                                                .addOnSuccessListener(artistDoc -> {
                                                    if (artistDoc.exists()) {
                                                        double artistBalance = artistDoc.getDouble(Constanst.KEY_BALANCE);
                                                        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                                                                .document(toArtistId)
                                                                .update(Constanst.KEY_BALANCE, artistBalance + amount)
                                                                .addOnSuccessListener(aVoid1 -> saveDonation(fromUserId, toArtistId, amount));
                                                    }
                                                });
                                    });
                        } else {
                            Toast.makeText(this, "Недостаточно средств", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Ошибка при обработке доната", Toast.LENGTH_SHORT).show();
                });
    }

    private void saveDonation(String fromUserId, String toArtistId, double amount) {
        String date = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(new Date());
        Donation donation = new Donation(fromUserId, toArtistId, amount, null, date);

        db.collection("donations")
                .add(donation)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Донат успешно отправлен", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Ошибка при сохранении доната", Toast.LENGTH_SHORT).show();
                });
    }
    private void loadArtistProfile(String artistName) {
        db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                .whereEqualTo(Constanst.KEY_ARTIST_NAME, artistName)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot document = queryDocumentSnapshots.getDocuments().get(0);
                        String type = document.getString(Constanst.KEY_ARTIST_TYPE);
                        String portfolio = document.getString(Constanst.KEY_PORTFOLIO);
                        String aboutMe = document.getString(Constanst.KEY_ABOUT_ME);
                        List<String> photos = (List<String>) document.get(Constanst.KEY_PROFILE_PHOTO);

                        // Устанавливаем данные в UI
                        artistNameTextView.setText(artistName);
                        artistTypeTextView.setText(type != null ? type : "");
                        portfolioTextView.setText(portfolio != null ? portfolio : "");
                        aboutMeTextView.setText(aboutMe != null ? aboutMe : "");

                        if (photos != null && !photos.isEmpty()) {
                            Collections.reverse(photos); // Последняя фото становится первой
                            PhotoPagerAdapter adapter = new PhotoPagerAdapter(this, photos);
                            photoViewPager.setAdapter(adapter);
                        }

                        // Загрузка постов
                        loadArtistPosts(artistName);
                    } else {
                        Toast.makeText(this, "Артист не найден", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("ArtistProfileActivity", "Ошибка загрузки профиля артиста", e);
                    Toast.makeText(this, "Ошибка загрузки данных", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private Set<String> postIds = new HashSet<>();

    // Замените на передачу artistName как строки
    private void loadArtistPosts(String artistName) {
        posts.clear(); // Очищаем предыдущие данные
        likedStates.clear(); // Очищаем состояние лайков
        postIds.clear(); // Очищаем идентификаторы постов

        // Запрос для получения постов
        db.collection(Constanst.KEY_COLLECTION_POSTS)
                .whereEqualTo(Constanst.KEY_POST_ARTIST_NAME, artistName) // Используем переданное имя артиста
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot document : queryDocumentSnapshots) {
                            Post post = document.toObject(Post.class);
                            if (post != null) {
                                String postId = document.getId();
                                if (!postIds.contains(postId)) { // Проверка на дубликаты по ID
                                    post.setId(postId); // Устанавливаем ID
                                    posts.add(post); // Добавляем пост
                                    likedStates.add(false); // По умолчанию, лайк не установлен
                                    postIds.add(postId); // Добавляем ID в множество
                                }
                            }
                        }

                        updateAdapter(); // Обновляем адаптер
                        checkLikedStates(); // Проверяем лайки для каждого поста
                    } else {
                        Log.d("ArtistActivity", "No posts found for this artist");
                        Toast.makeText(this, "Посты отсутствуют", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("ArtistActivity", "Error loading posts", e);
                    Toast.makeText(this, "Ошибка загрузки постов", Toast.LENGTH_SHORT).show();
                });
    }


    private void updateAdapter() {
        if (postAdapter == null) {
            postAdapter = new PostAdapter(this, posts, likedStates);
            artistRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            artistRecyclerView.setAdapter(postAdapter);
        } else {
            postAdapter.notifyDataSetChanged(); // Обновление адаптера
        }
    }
    private void checkLikedStates() {
        String userId = preferenceManager.getString(Constanst.KEY_USER_ID);
        for (int i = 0; i < posts.size(); i++) {
            Post post = posts.get(i);
            int finalI = i;
            db.collection(Constanst.KEY_COLLECTION_LIKES)
                    .whereEqualTo(Constanst.KEY_LIKE_USER_ID, userId)
                    .whereEqualTo(Constanst.KEY_LIKE_POST_ID, post.getId())
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && !task.getResult().isEmpty()) {
                            likedStates.set(finalI, true);
                        }
                        // Обязательно обновляем состояние лайка в адаптере
                        postAdapter.notifyItemChanged(finalI);
                    });
        }
    }

    private void loadSocialMediaLinks(LinearLayout socialMediaLayout, String artistName) {
        db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                .whereEqualTo(Constanst.KEY_ARTIST_NAME, artistName)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String artistId = queryDocumentSnapshots.getDocuments().get(0).getId();

                        db.collection(Constanst.KEY_COLLECTION_ARTISTS).document(artistId)
                                .get()
                                .addOnSuccessListener(documentSnapshot -> {
                                    if (documentSnapshot.exists()) {
                                        String spotifyLink = documentSnapshot.getString("Spotify");
                                        String youtubeLink = documentSnapshot.getString("YouTube");
                                        String soundCloudLink = documentSnapshot.getString("SoundCloud");
                                        String instagramLink = documentSnapshot.getString("Instagram");

                                        socialMediaLayout.findViewById(R.id.btnSpotify).setOnClickListener(v -> openLink(spotifyLink));
                                        socialMediaLayout.findViewById(R.id.btnYouTube).setOnClickListener(v -> openLink(youtubeLink));
                                        socialMediaLayout.findViewById(R.id.btnSoundCloud).setOnClickListener(v -> openLink(soundCloudLink));
                                        socialMediaLayout.findViewById(R.id.btnInstagram).setOnClickListener(v -> openLink(instagramLink));
                                    }
                                })
                                .addOnFailureListener(e -> Log.e("ArtistProfileActivity", "Ошибка загрузки ссылок", e));
                    } else {
                        Log.e("ArtistProfileActivity", "Артист не найден: " + artistName);
                    }
                })
                .addOnFailureListener(e -> Log.e("ArtistProfileActivity", "Ошибка поиска артиста: ", e));
    }

    private void openLink(String link) {
        if (link != null && !link.isEmpty()) {
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
            startActivity(browserIntent);
        } else {
            Toast.makeText(this, "Ссылка не указана", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();

        String artistName = getIntent().getStringExtra("artistName");
        String performanceTitle = getIntent().getStringExtra("performanceTitle");

        if (artistName != null && performanceTitle != null) {
            fetchArtistIdByName(artistName, new Callback<String>() {
                @Override
                public void onSuccess(String artistId) {
                    if (artistId != null && !artistId.isEmpty()) {
                        checkSubscriptionStatus(artistId,  subscribeButton);
                    }
                }

                @Override
                public void onFailure(String errorMessage) {
                    Log.e("ArtistProfileActivity", "Error fetching artist ID: " + errorMessage);
                }
            });
        }
    }
    @Override
    protected void onStart() {
        super.onStart();
        // Здесь можно загрузить состояние подписки и лайков
        loadUserSubscription();

    }

}
