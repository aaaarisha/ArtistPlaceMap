package com.vasilkovamgkct.artistplacemap.Last;

import android.os.Bundle;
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
import java.util.List;

public class ReviewUserActivity extends AppCompatActivity {

    private RecyclerView reviewRecyclerView;
    private ReviewAdapter reviewAdapter;
    private FirebaseFirestore db;
    private List<Review> reviewList;
    private String userId;
    private String userRole; // Для хранения роли пользователя
    private ImageView backButton;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review_user);

        // Инициализация
        reviewRecyclerView = findViewById(R.id.RecyclerView);
        reviewRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        reviewList = new ArrayList<>();

        // Передаем флаг для отображения кнопки удаления
        reviewAdapter = new ReviewAdapter(this, reviewList, true);
        reviewRecyclerView.setAdapter(reviewAdapter);

        db = FirebaseFirestore.getInstance();
        userId = getIntent().getStringExtra("userId");
// Инициализация кнопки назад
        backButton = findViewById(R.id.backButton);  // Добавлено
        backButton.setOnClickListener(v -> finish());  // Закрытие активности
        // Получаем роль пользователя
        loadUserRole();
    }

    private void loadUserRole() {
        db.collection(Constanst.KEY_COLLECTION_USERS)
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        userRole = documentSnapshot.getString(Constanst.KEY_ROLE);
                        loadReviews(); // После получения роли загружаем отзывы
                    } else {
                        Toast.makeText(this, "Пользователь не найден", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Ошибка при получении роли пользователя", Toast.LENGTH_SHORT).show();
                });
    }

    private void loadReviews() {
        if ("admin".equals(userRole)) {
            // Если администратор, загружаем все отзывы
            db.collection(Constanst.KEY_COLLECTION_REVIEWS)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            reviewList.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Review review = document.toObject(Review.class);
                                review.setId(document.getId()); // Устанавливаем ID документа

                                // Проверяем, есть ли текст отзыва
                                if (review.getReviewText() != null && !review.getReviewText().isEmpty()) {
                                    reviewList.add(review); // Добавляем отзыв только если текст не пустой
                                }
                            }
                            reviewAdapter = new ReviewAdapter(this, reviewList, true); // Передаем true для отображения кнопки удаления
                            reviewRecyclerView.setAdapter(reviewAdapter);
                            reviewAdapter.notifyDataSetChanged();  // Уведомляем адаптер об изменениях
                        } else {
                            Toast.makeText(this, "Ошибка загрузки отзывов", Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            // Если пользователь, загружаем только его отзывы без кнопки удаления
            db.collection(Constanst.KEY_COLLECTION_REVIEWS)
                    .whereEqualTo(Constanst.KEY_USER_ID, userId)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            reviewList.clear();
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Review review = document.toObject(Review.class);
                                review.setId(document.getId()); // Устанавливаем ID документа

                                // Проверяем, есть ли текст отзыва
                                if (review.getReviewText() != null && !review.getReviewText().isEmpty()) {
                                    reviewList.add(review); // Добавляем отзыв только если текст не пустой
                                }
                            }
                            reviewAdapter = new ReviewAdapter(this, reviewList, false); // Передаем false для скрытия кнопки удаления
                            reviewRecyclerView.setAdapter(reviewAdapter);
                            reviewAdapter.notifyDataSetChanged(); // Уведомляем адаптер об изменениях
                        } else {
                            Toast.makeText(this, "Ошибка загрузки отзывов", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }



    public void deleteReview(String reviewId) {
        db.collection(Constanst.KEY_COLLECTION_REVIEWS).document(reviewId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Отзыв успешно удален", Toast.LENGTH_SHORT).show();
                    loadReviews(); // Обновляем список отзывов
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Ошибка удаления отзыва", Toast.LENGTH_SHORT).show();
                });
    }
}
