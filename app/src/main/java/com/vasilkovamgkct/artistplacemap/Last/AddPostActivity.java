package com.vasilkovamgkct.artistplacemap.Last;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.vasilkovamgkct.artistplacemap.Adapter.ImageAdapter;
import com.vasilkovamgkct.artistplacemap.R;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

public class AddPostActivity extends AppCompatActivity {
    private EditText editTextDescription;
    private RecyclerView recyclerViewImages;
    private ImageAdapter imageAdapter;
    private List<Uri> imageUris = new ArrayList<>();
    private Button buttonUpload, buttonNext;
    private FirebaseFirestore db;
    private String artistName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_post);

        // Инициализация Firestore
        db = FirebaseFirestore.getInstance();

        // Инициализация Views
        editTextDescription = findViewById(R.id.editTextPost);
        recyclerViewImages = findViewById(R.id.recyclerViewImages);
        buttonUpload = findViewById(R.id.buttonUpload);
        buttonNext = findViewById(R.id.buttonNext);
        ImageView buttonClose = findViewById(R.id.button_close);

        artistName = getIntent().getStringExtra("artistName");



        imageAdapter = new ImageAdapter(this, imageUris);
        recyclerViewImages.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerViewImages.setAdapter(imageAdapter);

        // Лаунчер для выбора изображений
        ActivityResultLauncher<Intent> getContent = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        if (result.getData().getClipData() != null) {
                            int count = result.getData().getClipData().getItemCount();
                            for (int i = 0; i < count; i++) {
                                Uri uri = result.getData().getClipData().getItemAt(i).getUri();
                                imageUris.add(uri);
                            }
                        } else {
                            Uri uri = result.getData().getData();
                            if (uri != null) {
                                imageUris.add(uri);
                            }
                        }
                        imageAdapter.notifyDataSetChanged(); // Обновляем RecyclerView
                        recyclerViewImages.setVisibility(View.VISIBLE); // Показываем RecyclerView
                    }
                });

        // Обработчик нажатия на кнопку загрузки изображений
        buttonUpload.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            getContent.launch(intent);
        });

        // Обработчик нажатия на кнопку следующего шага
        buttonNext.setOnClickListener(v -> savePost());

        // Обработчик нажатия на кнопку закрытия
        buttonClose.setOnClickListener(v -> finish());
    }

    private void savePost() {
        String description = editTextDescription.getText().toString().trim();
        if (description.isEmpty() || imageUris.isEmpty()) {
            Toast.makeText(this, "Пожалуйста, добавьте описание и изображения.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Загружаем фотографии в Firebase
        for (Uri imageUri : imageUris) {
            imageAdapter.uploadPhoto(imageUri); // Загрузка фотографии
        }

        // Сохраняем пост в Firestore
        savePostToFirestore(artistName, description);
    }

    private void savePostToFirestore(String artistName, String description) {
        long timestamp = System.currentTimeMillis();  // Получаем текущий timestamp

        List<String> imageUrl = new ArrayList<>();

        // Добавляем локальные URI в список
        for (Uri uri : imageUris) {
            imageUrl.add(uri.toString()); // Сохраняем URI как строку
        }

        // Генерируем новый ID поста
        String postId = db.collection(Constanst.KEY_COLLECTION_POSTS).document().getId();

        // Сохраняем пост в Firestore
        db.collection(Constanst.KEY_COLLECTION_POSTS).document(postId).set(new HashMap<String, Object>() {{
                    put(Constanst.KEY_POST_ARTIST_NAME, artistName); // ID артиста
                    put(Constanst.KEY_POST_DESCRIPTION, description);
                    put(Constanst.KEY_POST_TIMESTAMP, timestamp); // Сохраняем уже отформатированную дату
                    put(Constanst.KEY_POST_LIKE_COUNT, 0);
                    put(Constanst.KEY_POST_COMMENT_COUNT, 0);
                    put(Constanst.KEY_POST_IMAGE_URL, imageUrl); // Сохраняем массив URL
                }})
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Пост успешно сохранен.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, ArtistActivity.class);
                    setResult(RESULT_OK, intent);
                    finish(); // Закрываем текущую активность, чтобы вернуться в ArtistActivity
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Ошибка сохранения поста.", Toast.LENGTH_SHORT).show();
                    Log.e("AddPostActivity", "Ошибка сохранения поста: ", e); // Логируем ошибку
                });
    }
    // Метод для преобразования timestamp в читаемую дату
    private String convertTimestampToDate(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());
        return sdf.format(new java.util.Date(timestamp));
    }
}