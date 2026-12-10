package com.vasilkovamgkct.artistplacemap.Last;

import android.os.Bundle;
import android.support.annotation.NonNull;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.vasilkovamgkct.artistplacemap.Adapter.ReviewAdapter;
import com.vasilkovamgkct.artistplacemap.Model.Review;
import com.vasilkovamgkct.artistplacemap.R;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReviewActivity extends AppCompatActivity {

    private RecyclerView reviewRecyclerView;
    private ReviewAdapter reviewAdapter;
    private FirebaseFirestore db;
    private List<Review> reviewList;
    private EditText inputReview;
    private ImageView sendReview;

    private String performanceId;
    private String artistId;
    private int currentRating;
    private String performanceTitle;
    private String artistName;
    private ImageView backButton;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review);

        if (savedInstanceState != null) {
            performanceId = savedInstanceState.getString("performanceId");
            artistId = savedInstanceState.getString("artistId");
            Log.d("ReviewActivity", "Восстановлен performanceId: " + performanceId);
        } else {
            performanceId = getIntent().getStringExtra(Constanst.KEY_PERFORMANCE_ID);
            artistId = getIntent().getStringExtra(Constanst.KEY_ARTIST_ID);
        }

        String userId = getIntent().getStringExtra(Constanst.KEY_USER_ID);
        currentRating = getIntent().getIntExtra(Constanst.KEY_REVIEW_RATING, 0);
        performanceTitle = getIntent().getStringExtra(Constanst.KEY_PERFORMANCE_TITLE);
        artistName = getIntent().getStringExtra(Constanst.KEY_ARTIST_NAME);
        backButton = findViewById(R.id.backButton);
        if (performanceId == null || performanceId.isEmpty()) {
            Log.e("ReviewActivity", "performanceId не передан!");
        } else {
            Log.d("ReviewActivity", "Получен performanceId: " + performanceId);
        }

        reviewRecyclerView = findViewById(R.id.RecyclerView);
        inputReview = findViewById(R.id.inputReview);
        sendReview = findViewById(R.id.SendReview);
        reviewRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        reviewList = new ArrayList<>();
        reviewAdapter = new ReviewAdapter(this, reviewList, false); // Передаем false, чтобы скрыть кнопку удаления
        reviewRecyclerView.setAdapter(reviewAdapter);
        db = FirebaseFirestore.getInstance();

        backButton.setOnClickListener(v -> finish());
        sendReview.setOnClickListener(v -> {
            if (performanceId == null || artistId == null) {
                fetchIdsAndSendReview(userId);
            } else {
                sendOrUpdateReview(userId);
            }
        });

        loadReviews();
    }

    private void loadReviews() {
        if (performanceId == null || performanceId.isEmpty()) {
            Log.e("ReviewActivity", "performanceId не задан! Невозможно загрузить отзывы.");
            Toast.makeText(this, "Ошибка: performanceId отсутствует", Toast.LENGTH_SHORT).show();
            return; // Прерываем выполнение
        }

        Log.d("ReviewActivity", "Загрузка отзывов для performanceId: " + performanceId);

        db.collection(Constanst.KEY_COLLECTION_REVIEWS)
                .whereEqualTo(Constanst.KEY_PERFORMANCE_ID, performanceId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        reviewList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Review review = new Review();
                            review.setId(document.getId());
                            review.setReviewText(document.getString(Constanst.KEY_REVIEW_TEXT));
                            Long ratingValue = document.getLong(Constanst.KEY_REVIEW_RATING);
                            review.setRating(ratingValue != null ? ratingValue.intValue() : 0);
                            review.setPerformanceId(document.getString(Constanst.KEY_PERFORMANCE_ID));
                            review.setUserId(document.getString(Constanst.KEY_USER_ID));
                            review.setArtistId(document.getString(Constanst.KEY_ARTIST_ID));

                            // Проверяем, есть ли текст отзыва, прежде чем добавлять его в список
                            if (review.getReviewText() != null && !review.getReviewText().isEmpty()) {
                                reviewList.add(review);
                            }
                        }
                        Log.d("ReviewActivity", "Loaded reviews count: " + reviewList.size());
                        reviewAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Ошибка загрузки отзывов", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchIdsAndSendReview(String userId) {
        if (performanceTitle == null || artistName == null) {
            Toast.makeText(this, "Название выступления или имя артиста не указаны", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                .whereEqualTo(Constanst.KEY_PERFORMANCE_TITLE, performanceTitle)
                .get()
                .addOnSuccessListener(performanceSnapshots -> {
                    if (!performanceSnapshots.isEmpty()) {
                        performanceId = performanceSnapshots.getDocuments().get(0).getId();

                        db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                                .whereEqualTo(Constanst.KEY_ARTIST_NAME, artistName)
                                .get()
                                .addOnSuccessListener(artistSnapshots -> {
                                    if (!artistSnapshots.isEmpty()) {
                                        artistId = artistSnapshots.getDocuments().get(0).getId();
                                        sendOrUpdateReview(userId);
                                    } else {
                                        Toast.makeText(this, "Артист не найден", Toast.LENGTH_SHORT).show();
                                    }
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(this, "Ошибка при поиске артиста", Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        Toast.makeText(this, "Выступление не найдено", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Ошибка при поиске выступления", Toast.LENGTH_SHORT).show();
                });
    }

    private void sendOrUpdateReview(String userId) {
        String reviewText = inputReview.getText().toString().trim();

        db.collection(Constanst.KEY_COLLECTION_REVIEWS)
                .whereEqualTo(Constanst.KEY_USER_ID, userId)
                .whereEqualTo(Constanst.KEY_ARTIST_ID, artistId)
                .whereEqualTo(Constanst.KEY_PERFORMANCE_ID, performanceId)
                .get()
                .addOnSuccessListener(reviewSnapshots -> {
                    if (!reviewSnapshots.isEmpty()) {
                        // Если отзыв существует, проверяем наличие текста
                        String reviewId = reviewSnapshots.getDocuments().get(0).getId();
                        String existingText = reviewSnapshots.getDocuments().get(0).getString(Constanst.KEY_REVIEW_TEXT);
                        if (existingText == null || existingText.isEmpty()) {
                            // Если текст пустой, обновляем документ
                            updateReview(reviewId, reviewText, currentRating);
                        } else {
                            // Если текст уже существует, создаем новый документ
                            createReview(userId, reviewText, currentRating);
                        }
                    } else {
                        // Если отзыва нет, создаем новый
                        createReview(userId, reviewText, currentRating);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Ошибка при поиске отзыва", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateReview(String reviewId, String reviewText, int rating) {
        Map<String, Object> updateData = new HashMap<>();
        updateData.put(Constanst.KEY_REVIEW_TEXT, reviewText);
        updateData.put(Constanst.KEY_REVIEW_RATING, rating);

        db.collection(Constanst.KEY_COLLECTION_REVIEWS).document(reviewId)
                .update(updateData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Отзыв успешно обновлен", Toast.LENGTH_SHORT).show();
                    inputReview.setText("");
                    loadReviews();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Ошибка при обновлении отзыва", Toast.LENGTH_SHORT).show();
                });
    }

    private void createReview(String userId, String reviewText, int rating) {
        Map<String, Object> reviewData = new HashMap<>();
        reviewData.put(Constanst.KEY_REVIEW_TEXT, reviewText);
        reviewData.put(Constanst.KEY_REVIEW_RATING, rating);
        reviewData.put(Constanst.KEY_USER_ID, userId);
        reviewData.put(Constanst.KEY_ARTIST_ID, artistId);
        reviewData.put(Constanst.KEY_PERFORMANCE_ID, performanceId);

        db.collection(Constanst.KEY_COLLECTION_REVIEWS).add(reviewData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Отзыв успешно добавлен", Toast.LENGTH_SHORT).show();
                    inputReview.setText("");
                    loadReviews();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Ошибка при добавлении отзыва", Toast.LENGTH_SHORT).show();
                });
    }
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        // Сохраняем performanceId и artistId
        outState.putString("performanceId", performanceId);
        outState.putString("artistId", artistId);
        Log.d("ReviewActivity", "Сохранён performanceId: " + performanceId);
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        // Восстанавливаем performanceId и artistId
        performanceId = savedInstanceState.getString("performanceId");
        artistId = savedInstanceState.getString("artistId");
        Log.d("ReviewActivity", "Восстановлен performanceId: " + performanceId);
        loadReviews(); // Загружаем отзывы после восстановления
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d("ReviewActivity", "onResume called, loading reviews.");
        if (performanceId != null) {
            loadReviews();
        } else {
            Log.e("ReviewActivity", "performanceId отсутствует в onResume.");
        }
    }
}
