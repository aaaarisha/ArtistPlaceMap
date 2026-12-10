package com.vasilkovamgkct.artistplacemap.Last;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vasilkovamgkct.artistplacemap.Adapter.PhotoPagerAdapter;
import com.vasilkovamgkct.artistplacemap.MainActivity;
import com.vasilkovamgkct.artistplacemap.R;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;
import com.vasilkovamgkct.artistplacemap.utilities.PreferenceManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SettingsUserActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private PreferenceManager preferenceManager;
    private String userId;
    private List<String> photoUrls = new ArrayList<>();
    private PhotoPagerAdapter adapter;
    private ViewPager2 photoViewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings_user);

        db = FirebaseFirestore.getInstance();
        preferenceManager = new PreferenceManager(this);
        userId = preferenceManager.getString(Constanst.KEY_USER_ID);

        // Настройка кнопки назад
        ImageView backButton = findViewById(R.id.backButton); // Замените на ваш ID кнопки назад
        backButton.setOnClickListener(v -> finish());

        // Инициализация ViewPager2 для фотографий пользователя
        photoViewPager = findViewById(R.id.photoViewPager2);
        adapter = new PhotoPagerAdapter(this, photoUrls);
        photoViewPager.setAdapter(adapter);

        // Кнопка удаления последней фотографии
        ImageView trashImageView = findViewById(R.id.trashImageView);
        trashImageView.setOnClickListener(v -> deleteLastPhoto());

        // Загрузка данных пользователя в поля EditText
        loadUserData();

        // Настройка кнопки "Сохранить"
        Button saveButton = findViewById(R.id.saveButton); // Замените на ваш ID кнопки Сохранить
        saveButton.setOnClickListener(v -> saveUserData());

        // Настройка кнопки "Удалить аккаунт"
        TextView deleteAccountTextView = findViewById(R.id.deleteAccountTextView); // Замените на ваш ID текста Удалить аккаунт
        deleteAccountTextView.setOnClickListener(v -> deleteAccount());
    }

    // Метод для загрузки данных пользователя
    private void loadUserData() {
        db.collection(Constanst.KEY_COLLECTION_USERS).document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String username = documentSnapshot.getString(Constanst.KEY_NAME);
                        String email = documentSnapshot.getString(Constanst.KEY_EMAIL);
                        String password = documentSnapshot.getString(Constanst.KEY_PASSWORD);
                        List<String> photos = (List<String>) documentSnapshot.get(Constanst.KEY_PHOTOS);

                        // Устанавливаем данные в EditText
                        EditText usernameEditText = findViewById(R.id.login_username);
                        EditText emailEditText = findViewById(R.id.signup_email);
                        EditText passwordEditText = findViewById(R.id.login_password);
                        EditText confirmPasswordEditText = findViewById(R.id.login_confirmpassword); // Поле для подтверждения пароля

                        usernameEditText.setText(username);
                        emailEditText.setText(email);
                        passwordEditText.setText(password); // Установка пароля
                        confirmPasswordEditText.setText(""); // Очищаем поле подтверждения пароля

                        // Перевернуть порядок фотографий
                        if (photos != null) {
                            Collections.reverse(photos);
                            photoUrls.clear();
                            photoUrls.addAll(photos);
                            adapter.notifyDataSetChanged();
                        }
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Ошибка загрузки данных", Toast.LENGTH_SHORT).show());
    }


    // Метод для удаления последней фотографии
    private void deleteLastPhoto() {
        if (!photoUrls.isEmpty()) {
            // Получаем URL последней фотографии, которая отображается
            String lastPhotoUrl = photoUrls.get(0);

            // Удаление фотографии из Firestore
            db.collection(Constanst.KEY_COLLECTION_USERS)
                    .document(userId)
                    .update(Constanst.KEY_PHOTOS, FieldValue.arrayRemove(lastPhotoUrl))
                    .addOnSuccessListener(aVoid -> {
                        // Удаление из списка отображаемых фотографий

                        photoUrls.remove(photoUrls.size() - 1); // Удаляем последний элемент в отображаемом списке

                        adapter.notifyDataSetChanged();// Обновляем адаптер, чтобы изменения отобразились
                        setupViewPager(photoUrls);
                        loadUserData();
                        Toast.makeText(this, "Последняя фотография удалена", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> Toast.makeText(this, "Ошибка удаления фотографии", Toast.LENGTH_SHORT).show());
        } else {
            Toast.makeText(this, "Нет фотографий для удаления", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupViewPager(List<String> photos) {
        PhotoPagerAdapter adapter = new PhotoPagerAdapter(this, photos);
        photoViewPager.setAdapter(adapter);
    }

    // Метод для сохранения обновленных данных пользователя
    private void saveUserData() {
        String updatedUsername = ((EditText) findViewById(R.id.login_username)).getText().toString();
        String updatedEmail = ((EditText) findViewById(R.id.signup_email)).getText().toString();
        String updatedPassword = ((EditText) findViewById(R.id.login_password)).getText().toString();
        String confirmPassword = ((EditText) findViewById(R.id.login_confirmpassword)).getText().toString();

        // Проверка, что пароли совпадают
        if (!updatedPassword.equals(confirmPassword)) {
            Toast.makeText(this, "Пароли не совпадают", Toast.LENGTH_SHORT).show();
            return; // Остановить сохранение, если пароли не совпадают
        }

        Map<String, Object> updates = new HashMap<>();
        updates.put(Constanst.KEY_NAME, updatedUsername);
        updates.put(Constanst.KEY_EMAIL, updatedEmail);

        // Добавить обновление пароля, если оно было введено
        if (!updatedPassword.isEmpty()) {
            updates.put(Constanst.KEY_PASSWORD, updatedPassword);
        }

        db.collection(Constanst.KEY_COLLECTION_USERS).document(userId)
                .update(updates)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Данные сохранены", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Ошибка сохранения данных", Toast.LENGTH_SHORT).show());
    }


    // Метод для удаления аккаунта пользователя
    private void deleteAccount() {
        db.collection(Constanst.KEY_COLLECTION_USERS).document(userId)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    // Очистка локальных данных
                    preferenceManager.clear();

                    // Переход на MainActivity
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Очищаем стек активностей
                    startActivity(intent);

                    Toast.makeText(this, "Аккаунт удален", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Ошибка удаления аккаунта", Toast.LENGTH_SHORT).show());
    }

}
