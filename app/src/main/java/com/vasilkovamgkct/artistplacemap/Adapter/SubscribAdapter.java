package com.vasilkovamgkct.artistplacemap.Adapter;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vasilkovamgkct.artistplacemap.Last.ArtistProfileActivity;
import com.vasilkovamgkct.artistplacemap.Model.Subscrib;
import com.vasilkovamgkct.artistplacemap.R;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;
import com.vasilkovamgkct.artistplacemap.utilities.PreferenceManager;

import java.util.List;

public class SubscribAdapter extends RecyclerView.Adapter<SubscribAdapter.SubscribViewHolder> {

    private final Context context;
    private final List<Subscrib> subscribList;
    private final FirebaseFirestore db;
    private final PreferenceManager preferenceManager;

    public SubscribAdapter(Context context, List<Subscrib> subscribList) {
        this.context = context;
        this.subscribList = subscribList;
        this.db = FirebaseFirestore.getInstance();
        this.preferenceManager = new PreferenceManager(context);
    }

    // Метод для добавления подписки
    public void addSubscription(Subscrib newSubscription) {
        subscribList.add(newSubscription);
        notifyItemInserted(subscribList.size() - 1);
    }

    // Метод для удаления подписки
    public void removeSubscription(int position) {
        subscribList.remove(position);
        notifyItemRemoved(position);
    }

    @NonNull
    @Override
    public SubscribViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_subscrib, parent, false);
        return new SubscribViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubscribViewHolder holder, int position) {
        Subscrib subscrib = subscribList.get(position);
        String userId = preferenceManager.getString(Constanst.KEY_USER_ID);
        String artistId = subscrib.getArtistId();
        Log.e("SubscribAdapter", "Ошибка загрузки имени артиста"+artistId);
        // Отображаем имя артиста
        db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                .document(artistId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    String artistName = documentSnapshot.getString(Constanst.KEY_ARTIST_NAME);
                    holder.artistName.setText(artistName != null ? artistName : "Unknown Artist");
                    // Переход в профиль артиста
                    holder.artistProfile.setOnClickListener(v -> {
                        Intent intent = new Intent(context, ArtistProfileActivity.class);
                        intent.putExtra("artistName", artistName);
                        context.startActivity(intent);
                    });
                })
                .addOnFailureListener(e -> {

                });
        // Удаление подписки
        holder.artistType.setOnClickListener(v -> {
            db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                    .whereEqualTo("userId", userId)
                    .whereEqualTo("artistId", artistId)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            for (DocumentSnapshot doc : queryDocumentSnapshots) {
                                String subscriptionId = doc.getId();
                                db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                                        .document(subscriptionId)
                                        .delete()
                                        .addOnSuccessListener(aVoid -> {
                                            removeSubscription(position);
                                            Toast.makeText(context, "Подписка отменена", Toast.LENGTH_SHORT).show();
                                        })
                                        .addOnFailureListener(e -> {
                                            Log.e("SubscribAdapter", "Ошибка удаления подписки", e);
                                        });
                            }
                        }
                    });
        });

        // Загрузка фотографий
        loadArtistPhotos(subscrib.getArtistId(), holder.photoViewPager);
    }

    private void loadArtistPhotos(String artistId, ViewPager2 photoViewPager) {
        db.collection(Constanst.KEY_COLLECTION_ARTISTS).document(artistId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<String> photoUrls = (List<String>) documentSnapshot.get(Constanst.KEY_PROFILE_PHOTO);
                        if (photoUrls != null && !photoUrls.isEmpty()) {
                            PhotoPagerAdapter adapter = new PhotoPagerAdapter(context, photoUrls);
                            photoViewPager.setAdapter(adapter);
                            photoViewPager.setVisibility(View.VISIBLE);
                        } else {
                            photoViewPager.setVisibility(View.GONE);
                        }
                    } else {
                        photoViewPager.setVisibility(View.GONE);
                    }
                })
                .addOnFailureListener(e -> {
                    photoViewPager.setVisibility(View.GONE);
                    Log.e("SubscribAdapter", "Ошибка загрузки фотографий", e);
                });
    }

    @Override
    public int getItemCount() {
        return subscribList.size();
    }

    public static class SubscribViewHolder extends RecyclerView.ViewHolder {
        TextView artistName, artistType, artistProfile;
        ViewPager2 photoViewPager;

        public SubscribViewHolder(@NonNull View itemView) {
            super(itemView);
            artistName = itemView.findViewById(R.id.artistName);
            artistType = itemView.findViewById(R.id.ArtistType);
            artistProfile = itemView.findViewById(R.id.ArtistProfile);
            photoViewPager = itemView.findViewById(R.id.photoViewPager2);
        }
    }
}
