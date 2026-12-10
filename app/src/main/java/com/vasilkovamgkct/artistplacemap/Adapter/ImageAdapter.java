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

import com.bumptech.glide.Glide;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.vasilkovamgkct.artistplacemap.R;

import java.util.ArrayList;
import java.util.List;

public class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.ImageViewHolder> {
    private List<Uri> imageUris;
    private List<String> photos = new ArrayList<>(); // Список для хранения URL загруженных фотографий
    private Context context;

    public ImageAdapter(Context context, List<Uri> imageUris) {
        this.context = context;
        this.imageUris = imageUris;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_image, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        Uri imageUri = imageUris.get(position);
        Glide.with(context).load(imageUri).into(holder.imageView);

        // Обработка нажатия на кнопку закрытия
        holder.closeButton.setOnClickListener(v -> {
            imageUris.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, imageUris.size());
        });
    }

    @Override
    public int getItemCount() {
        return imageUris.size();
    }

    // Метод для загрузки фотографии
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
                photos.add(photoUrl); // Сохраняем URL
                notifyDataSetChanged();  // Обновляем адаптер
            });
        }).addOnFailureListener(e -> {
            Log.e("FirebaseStorage", "Upload failed", e);
        });
    }

    static class ImageViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        ImageView closeButton;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.imageView);
            closeButton = itemView.findViewById(R.id.closeButton);
        }
    }
}