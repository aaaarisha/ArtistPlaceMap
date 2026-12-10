package com.vasilkovamgkct.artistplacemap.Adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.firebase.firestore.FirebaseFirestore;
import com.vasilkovamgkct.artistplacemap.Last.ReviewUserActivity;
import com.vasilkovamgkct.artistplacemap.Model.Review;
import com.vasilkovamgkct.artistplacemap.R;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;

import java.util.ArrayList;
import java.util.List;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private final Context context;
    private final List<Review> reviewList;
    private final FirebaseFirestore db;
    private final boolean isDeleteEnabled; // Флаг для управления видимостью кнопки удаления

    public ReviewAdapter(Context context, List<Review> reviewList, boolean isDeleteEnabled) {
        this.context = context;
        this.reviewList = reviewList;
        this.db = FirebaseFirestore.getInstance();
        this.isDeleteEnabled = isDeleteEnabled; // Сохраняем флаг
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviewList.get(position);
        Log.d("ReviewAdapter", "Binding review: " + review.getReviewText() + " | UserID: " + review.getUserId());

        // Загрузка имени пользователя
        db.collection(Constanst.KEY_COLLECTION_USERS)
                .document(review.getUserId())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String userName = documentSnapshot.getString(Constanst.KEY_NAME);
                        holder.userName.setText(userName != null ? userName : "Неизвестный пользователь");
                    } else {
                        holder.userName.setText("Неизвестный пользователь");
                    }
                })
                .addOnFailureListener(e -> holder.userName.setText("Ошибка загрузки имени"));

        // Текст отзыва
        holder.reviewText.setText(review.getReviewText());

        // Установка звезд
        int rating = review.getRating();
        holder.star1.setImageResource(rating >= 1 ? R.drawable.star_out : R.drawable.star_in);
        holder.star2.setImageResource(rating >= 2 ? R.drawable.star_out : R.drawable.star_in);
        holder.star3.setImageResource(rating >= 3 ? R.drawable.star_out : R.drawable.star_in);
        holder.star4.setImageResource(rating >= 4 ? R.drawable.star_out : R.drawable.star_in);
        holder.star5.setImageResource(rating >= 5 ? R.drawable.star_out : R.drawable.star_in);

        // Получение последней фотографии пользователя
        loadLastPhoto(review.getUserId(), holder.photoViewPager2);

        // Установка слушателя удаления
        if (isDeleteEnabled) {
            holder.deleteButton.setVisibility(View.VISIBLE);
            holder.deleteButton.setOnClickListener(v -> {
                if (context instanceof ReviewUserActivity) {
                    ((ReviewUserActivity) context).deleteReview(review.getId());
                }
            });
        } else {
            holder.deleteButton.setVisibility(View.GONE);
        }
    }

    private void loadLastPhoto(String userId, ViewPager2 photoViewPager2) {
        db.collection(Constanst.KEY_COLLECTION_USERS)
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<String> photoUrls = (List<String>) documentSnapshot.get(Constanst.KEY_PHOTOS);
                        if (photoUrls != null && !photoUrls.isEmpty()) {
                            String lastPhotoUrl = photoUrls.get(photoUrls.size() - 1); // Получаем последний URL

                            // Инициализация адаптера
                            PhotoPagerAdapter adapter = new PhotoPagerAdapter(context, new ArrayList<>());
                            photoViewPager2.setAdapter(adapter);
                            adapter.updatePhoto(lastPhotoUrl); // Обновляем только для отзывов
                            photoViewPager2.setVisibility(View.VISIBLE); // Убедитесь, что он видим
                        } else {
                            photoViewPager2.setVisibility(View.GONE); // Скрываем, если фотографий нет
                        }
                    } else {
                        photoViewPager2.setVisibility(View.GONE); // Скрываем, если пользователь не найден
                    }
                })
                .addOnFailureListener(e -> {
                    photoViewPager2.setVisibility(View.GONE); // Скрываем, если произошла ошибка
                    Log.e("FirestoreError", "Error fetching photos: ", e);
                });
    }

    @Override
    public int getItemCount() {
        return reviewList.size();
    }

    public static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView userName, reviewText;
        ImageView star1, star2, star3, star4, star5, deleteButton; // Добавляем кнопку удаления
        ViewPager2 photoViewPager2;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.UserName);
            reviewText = itemView.findViewById(R.id.ArtistType);
            star1 = itemView.findViewById(R.id.star1);
            star2 = itemView.findViewById(R.id.star2);
            star3 = itemView.findViewById(R.id.star3);
            star4 = itemView.findViewById(R.id.star4);
            star5 = itemView.findViewById(R.id.star5);
            deleteButton = itemView.findViewById(R.id.closeButton); // Инициализация кнопки удаления
            photoViewPager2 = itemView.findViewById(R.id.photoViewPager2); // Инициализация с правильным ID
        }
    }
}
