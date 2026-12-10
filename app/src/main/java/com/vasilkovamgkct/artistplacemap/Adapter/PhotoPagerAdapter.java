package com.vasilkovamgkct.artistplacemap.Adapter;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.vasilkovamgkct.artistplacemap.R;

import java.util.List;

public class PhotoPagerAdapter extends RecyclerView.Adapter<PhotoPagerAdapter.ViewHolder> {
    private Context context;
    private List<String> photos; // Список URL-ов фотографий

    // Конструктор адаптера
    public PhotoPagerAdapter(Context context, List<String> photos) {
        this.context = context;
        this.photos = photos;
    }

    // Метод для обновления одной фотографии
    public void updatePhoto(String photoUrl) {
        photos.clear();  // Очищаем текущий список
        photos.add(photoUrl);  // Добавляем новую фотографию
        notifyDataSetChanged();  // Обновляем адаптер
    }

    // Метод для загрузки фотографии в Firebase Storage
    public void uploadPhoto(Uri fileUri) {
        FirebaseStorage storage = FirebaseStorage.getInstance();
        StorageReference storageRef = storage.getReference();

        // Генерация уникального имени для файла
        StorageReference photoRef = storageRef.child("photos/" + System.currentTimeMillis() + ".jpg");

        // Загрузка файла в Firebase Storage
        UploadTask uploadTask = photoRef.putFile(fileUri);
        uploadTask.addOnSuccessListener(taskSnapshot -> {
            // Получаем URL фотографии после загрузки
            photoRef.getDownloadUrl().addOnSuccessListener(uri -> {
                String photoUrl = uri.toString();
                // Обновляем список с новой фотографией
                photos.add(photoUrl);
                notifyDataSetChanged();  // Обновляем адаптер
            });
        }).addOnFailureListener(e -> {
            Log.e("FirebaseStorage", "Upload failed", e);
        });
    }

    // Метод для удаления фотографии из Firebase Storage
    // Метод для удаления фотографии по URL


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Загружаем макет с CardView
        View view = LayoutInflater.from(context).inflate(R.layout.photo_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // Загружаем изображение в ImageView с помощью Glide
        Glide.with(context)
                .load(photos.get(position))
                .into(holder.imageView);
    }

    @Override
    public int getItemCount() {
        return photos.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        CardView cardView;  // CardView для закругленных углов

        public ViewHolder(View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.photoImageView);
            cardView = itemView.findViewById(R.id.cardView);
        }
    }
}
