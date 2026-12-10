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

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.vasilkovamgkct.artistplacemap.Model.Post;
import com.vasilkovamgkct.artistplacemap.R;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;
import com.vasilkovamgkct.artistplacemap.utilities.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class PostAdapter extends RecyclerView.Adapter<PostAdapter.ViewHolder> {
    private Context context;
    private List<Post> posts;
    private List<Boolean> likedStates;
    private FirebaseFirestore db;
    private PreferenceManager preferenceManager;

    public PostAdapter(Context context, List<Post> posts, List<Boolean> likedStates) {
        this.context = context;
        this.posts = posts;
        this.likedStates = likedStates != null ? likedStates : new ArrayList<>(); // Проверка на null
        db = FirebaseFirestore.getInstance();
        preferenceManager = new PreferenceManager(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_post, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Post post = posts.get(position);
        final boolean[] isLiked = {likedStates.size() > position && likedStates.get(position)};

        holder.textArtistName.setText(post.getArtistName() != null ? post.getArtistName() : "Unknown Artist");
        holder.textDescription.setText(post.getDescription() != null ? post.getDescription() : "No description available");
        holder.textLikesCount.setText(String.valueOf(post.getLikeCount()));
        holder.textCommentsCount.setText(String.valueOf(post.getCommentCount()));
        holder.textCreationTime.setText(convertTimestampToDate(post.getTimestamp()));

        List<String> imageUrl = post.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            holder.imageArtist.setAdapter(new PhotoPagerAdapter(context, imageUrl));
        } else {
            holder.imageArtist.setAdapter(null);
        }

        final String postId = post.getId();

        checkIfLiked(postId, holder, position);

        holder.imageLikes.setImageResource(isLiked[0] ? R.drawable.favorite : R.drawable.like);

        holder.imageLikes.setOnClickListener(v -> {
            if (postId != null && !postId.isEmpty()) {
                // Переключаем состояние лайка
                isLiked[0] = !isLiked[0];
                likedStates.set(position, isLiked[0]);
                holder.imageLikes.setImageResource(isLiked[0] ?  R.drawable.like : R.drawable.favorite);

                // Обновляем количество лайков в Firestore
                updatePostLikeCount(postId, holder, isLiked[0]);
                updateLikeState(postId, isLiked[0]);
            } else {
                Log.e("PostAdapter", "postId is null or empty");
            }
        });
    }

    private void updatePostLikeCount(String postId, ViewHolder holder, boolean isLiked) {
        db.collection(Constanst.KEY_COLLECTION_POSTS).document(postId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            // Получаем текущее количество лайков
                            int currentLikeCount = document.getLong(Constanst.KEY_POST_LIKE_COUNT) != null ?
                                    document.getLong(Constanst.KEY_POST_LIKE_COUNT).intValue() : 0;
                            int newLikeCount = isLiked ? currentLikeCount + 1 : currentLikeCount - 1;

                            // Обновляем количество лайков в Firestore
                            document.getReference().update(Constanst.KEY_POST_LIKE_COUNT, newLikeCount)
                                    .addOnSuccessListener(aVoid -> holder.textLikesCount.setText(String.valueOf(newLikeCount)))
                                    .addOnFailureListener(e -> Log.e("PostAdapter", "Ошибка обновления лайков: ", e));
                        }
                    } else {
                        Log.e("PostAdapter", "Ошибка получения поста: ", task.getException());
                    }
                });
    }

    private void updateLikeState(String postId, boolean isLiked) {
        String userId = preferenceManager.getString(Constanst.KEY_USER_ID);
        Map<String, Object> likeData = new HashMap<>();
        likeData.put(Constanst.KEY_LIKE_USER_ID, userId);
        likeData.put(Constanst.KEY_LIKE_POST_ID, postId);

        if (isLiked) {
            db.collection(Constanst.KEY_COLLECTION_LIKES)
                    .add(likeData)
                    .addOnSuccessListener(documentReference -> Log.d("PostAdapter", "Лайк добавлен"))
                    .addOnFailureListener(e -> Log.e("PostAdapter", "Ошибка добавления лайка: ", e));
        } else {
            db.collection(Constanst.KEY_COLLECTION_LIKES)
                    .whereEqualTo(Constanst.KEY_LIKE_USER_ID, userId)
                    .whereEqualTo(Constanst.KEY_LIKE_POST_ID, postId)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && !task.getResult().isEmpty()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                db.collection(Constanst.KEY_COLLECTION_LIKES).document(document.getId())
                                        .delete()
                                        .addOnSuccessListener(aVoid -> Log.d("PostAdapter", "Лайк удален"))
                                        .addOnFailureListener(e -> Log.e("PostAdapter", "Ошибка удаления лайка: ", e));
                            }
                        }
                    });
        }
    }

    private void checkIfLiked(String postId, ViewHolder holder, int position) {
        String userId = preferenceManager.getString(Constanst.KEY_USER_ID);
        db.collection(Constanst.KEY_COLLECTION_LIKES)
                .whereEqualTo(Constanst.KEY_LIKE_USER_ID, userId)
                .whereEqualTo(Constanst.KEY_LIKE_POST_ID, postId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        likedStates.set(position, true);
                        holder.imageLikes.setImageResource(R.drawable.like);
                    } else {
                        likedStates.set(position, false);
                        holder.imageLikes.setImageResource(R.drawable.favorite);
                    }
                })
                .addOnFailureListener(e -> Log.e("PostAdapter", "Ошибка проверки лайка: ", e));
    }

    private String convertTimestampToDate(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        return sdf.format(new java.util.Date(timestamp));
    }

    @Override
    public int getItemCount() {
        return posts.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textArtistName, textDescription, textLikesCount, textCommentsCount, textCreationTime;
        ViewPager2 imageArtist;
        ImageView imageLikes;

        public ViewHolder(View itemView) {
            super(itemView);
            textArtistName = itemView.findViewById(R.id.textArtistName);
            textDescription = itemView.findViewById(R.id.textDescription);
            textLikesCount = itemView.findViewById(R.id.textLikesCount);
            textCommentsCount = itemView.findViewById(R.id.textCommentsCount);
            textCreationTime = itemView.findViewById(R.id.textCreationTime);
            imageArtist = itemView.findViewById(R.id.imageArtist);
            imageLikes = itemView.findViewById(R.id.imageLikes);
        }
    }
}