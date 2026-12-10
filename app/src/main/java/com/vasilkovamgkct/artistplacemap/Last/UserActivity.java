package com.vasilkovamgkct.artistplacemap.Last;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vasilkovamgkct.artistplacemap.Adapter.PhotoPagerAdapter;
import com.vasilkovamgkct.artistplacemap.MainActivity;
import com.vasilkovamgkct.artistplacemap.MainActivity2;
import com.vasilkovamgkct.artistplacemap.R;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;
import com.vasilkovamgkct.artistplacemap.utilities.PreferenceManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UserActivity extends AppCompatActivity {

    private TextView loginUsername, count;
    private ViewPager2 photoViewPager;
    private ImageView cameraIcon;
    private TextView exitIcon, description;
    private EditText editdescription;
    private PhotoPagerAdapter adapter; // Адаптер для фото
    private TextView artistChange; // Объявите переменную
    private FirebaseFirestore db;
    private String userId;
    private static final int PICK_IMAGE_REQUEST = 1;
    private ImageView checkIcon; // Новый элемент для галочки

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        // Инициализация Firestore
        db = FirebaseFirestore.getInstance();

        // Инициализация PreferenceManager
        PreferenceManager preferenceManager = new PreferenceManager(this);
        userId = preferenceManager.getString(Constanst.KEY_USER_ID);

        // Загрузка данных пользователя сразу при создании активности
        loadUserData();

        // Инициализация элементов
        initializeViews();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation1);
        bottomNavigationView.setSelectedItemId(R.id.bottom_profile);

        // Настройка навигации
        setupNavigation(bottomNavigationView);

        // Добавление нового фото
        cameraIcon.setOnClickListener(v -> openGallery());

        // Выход из аккаунта
        exitIcon.setOnClickListener(v -> {
            preferenceManager.clear();
            // Переход на MainActivity
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK); // Очищаем стек активностей
            startActivity(intent);
        });

        // Редактирование описания
        setupDescriptionEdit();
        // Получение закодированного изображения через Intent
        String encodedImage = getIntent().getStringExtra("encodedImage");

        // Инициализация ViewPager2 с полученным изображением
        setupViewPager(encodedImage);
        // Обработка нажатия на настройки
        ImageView settingIcon = findViewById(R.id.Setting);
        settingIcon.setOnClickListener(v -> {
            Intent intent = new Intent(UserActivity.this, SettingsUserActivity.class);
            startActivity(intent);
        });

        // Обработка нажатия на Donation
        TextView donationText = findViewById(R.id.donation);
        donationText.setOnClickListener(v -> {
            Intent intent = new Intent(UserActivity.this, DonationActivity.class);
            intent.putExtra(Constanst.KEY_USER_ID, userId);
            startActivity(intent);
        });

        // Обработка нажатия на Subscribition
        TextView subscribitionText = findViewById(R.id.Subscribition);
        subscribitionText.setOnClickListener(v -> {
            Intent intent = new Intent(UserActivity.this, SubscribActivity.class);
            startActivity(intent);
        });

        // Обработка нажатия на Review
        TextView reviewText = findViewById(R.id.Review);
        reviewText.setOnClickListener(v -> {
            Intent intent = new Intent(UserActivity.this, ReviewUserActivity.class);
            intent.putExtra(Constanst.KEY_USER_ID, preferenceManager.getString(Constanst.KEY_USER_ID));
            startActivity(intent);
        });

        // Обработка нажатия на баланс
        count.setOnClickListener(v -> showAddBalanceDialog());
    }

    private void setupViewPager(String encodedImage) {
        // Проверка на наличие изображения
        if (encodedImage != null && !encodedImage.isEmpty()) {
            List<String> images = new ArrayList<>();
            images.add(encodedImage);

            // Настройка адаптера для ViewPager2
            adapter = new PhotoPagerAdapter(this, images);
            photoViewPager.setAdapter(adapter);
        } else {
            Log.e("UserActivity", "Encoded image is null or empty");
        }
    }

    private void setupNavigation(BottomNavigationView bottomNavigationView) {
        bottomNavigationView.findViewById(R.id.bottom_profile).setOnClickListener(v -> {
            navigateToActivity(UserActivity.class);
        });

        bottomNavigationView.findViewById(R.id.bottom_search).setOnClickListener(v -> {
            navigateToActivity(SearchActivity.class);
        });

        bottomNavigationView.findViewById(R.id.bottom_home).setOnClickListener(v -> {
            navigateToActivity(MainActivity2.class);
        });
    }

    // Инициализация элементов
    private void initializeViews() {
        loginUsername = findViewById(R.id.login_username);
        photoViewPager = findViewById(R.id.photoViewPager);
        description = findViewById(R.id.description);
        count = findViewById(R.id.count);
        artistChange = findViewById(R.id.artistChange);
        // Добавьте переход на ArtistActivity при нажатии
        artistChange.setOnClickListener(v -> {
            Intent intent = new Intent(UserActivity.this, ArtistActivity.class);
            startActivity(intent);
            finish();
        });
        editdescription = findViewById(R.id.edit_description);
        cameraIcon = findViewById(R.id.camera);
        exitIcon = findViewById(R.id.exit);
        checkIcon = findViewById(R.id.image_check); // Инициализация ImageView для галочки
    }

    private void setupDescriptionEdit() {
        description.setOnClickListener(v -> {
            description.setVisibility(View.GONE);
            editdescription.setVisibility(View.VISIBLE);
            editdescription.setText(description.getText().toString());
            editdescription.requestFocus();

            // Показываем галочку при редактировании
            checkIcon.setVisibility(View.VISIBLE);
        });

        // Обработка нажатия на иконку галочки
        checkIcon.setOnClickListener(v -> {
            saveDescription(); // Сохраняем описание при нажатии на галочку
        });

        // Если фокус уходит с EditText, также сохраняем описание
        editdescription.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                saveDescription();
            }
        });

        // Обработка нажатия на клавишу Enter
        editdescription.setOnEditorActionListener((v, actionId, event) -> {
            if (event != null && event.getAction() == KeyEvent.ACTION_DOWN) {
                saveDescription();
                return true;
            }
            return false;
        });
    }

    private void saveDescription() {
        String newDescription = editdescription.getText().toString();

        // Обновляем текст описания
        description.setText(newDescription);

        // Скрываем EditText и иконку галочки
        editdescription.setVisibility(View.GONE);
        checkIcon.setVisibility(View.GONE);

        // Показываем TextView с описанием
        description.setVisibility(View.VISIBLE);

        // Скрываем клавиатуру
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(editdescription.getWindowToken(), 0);

        // Сохраняем новое описание в базе данных
        db.collection(Constanst.KEY_COLLECTION_USERS).document(userId)
                .update(Constanst.KEY_BIO, newDescription)
                .addOnSuccessListener(aVoid -> {
                    // Успешно сохранено, ничего больше делать не нужно
                })
                .addOnFailureListener(e -> Log.e("UserActivity", "Ошибка при сохранении описания: ", e));
    }

    private void navigateToActivity(Class<?> targetActivity) {
        Intent intent = new Intent(getApplicationContext(), targetActivity);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    // Метод загрузки данных пользователя и фотографий
    private void loadUserData() {
        if (userId != null) {
            db.collection(Constanst.KEY_COLLECTION_USERS).document(userId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            // Сначала загружаем имя пользователя
                            String username = documentSnapshot.getString(Constanst.KEY_NAME);
                            loginUsername.setText(username);

                            // Затем загружаем фото
                            ArrayList<String> photos = (ArrayList<String>) documentSnapshot.get(Constanst.KEY_PHOTOS);
                            if (photos == null) {
                                photos = new ArrayList<>();
                            }

                            // Перевернуть порядок фотографий
                            Collections.reverse(photos);

                            // Если фотографий нет, можно установить другой контент
                            if (!photos.isEmpty()) {
                                adapter = new PhotoPagerAdapter(this, photos);
                                photoViewPager.setAdapter(adapter);
                            } else {
                                photoViewPager.setAdapter(null); // Установи пустой адаптер, если нет фотографий
                            }

                            // Установка описания
                            String bio = documentSnapshot.getString(Constanst.KEY_BIO);
                            description.setText(bio);
                        }
                    });
            // Загрузка баланса и другое
            loadUserBalance();
        } else {
            Log.e("UserActivity", "User ID is null");
        }

        // Сохранение времени последнего входа
        db.collection(Constanst.KEY_COLLECTION_USERS).document(userId)
                .update(Constanst.KEY_LAST_LOGIN, FieldValue.serverTimestamp());
    }

    private void loadUserBalance() {
        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                .whereEqualTo(Constanst.KEY_USER_ID, userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot subscriptionSnapshot = queryDocumentSnapshots.getDocuments().get(0);
                        Double userBalance = subscriptionSnapshot.getDouble(Constanst.KEY_BALANCE);

                        if (userBalance != null) {
                            // Установить значение баланса в TextView в формате BYN
                            count.setText(String.format("%.2f BYN", userBalance));
                        }
                    }
                })
                .addOnFailureListener(e -> Log.e("UserActivity", "Ошибка при загрузке баланса: ", e));
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK);
        galleryIntent.setType("image/*");
        startActivityForResult(galleryIntent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            savePhotoToDatabase(imageUri); // Сохранение фото в базу
            PhotoPagerAdapter adapter = (PhotoPagerAdapter) photoViewPager.getAdapter();
            if (adapter != null) {
                adapter.uploadPhoto(imageUri); // Загрузка в Firebase Storage
            }
        }
    }

    private void savePhotoToDatabase(Uri imageUri) {
        db.collection(Constanst.KEY_COLLECTION_USERS).document(userId)
                .update(Constanst.KEY_PHOTOS, FieldValue.arrayUnion(imageUri.toString()))
                .addOnSuccessListener(aVoid -> {
                    loadUserData(); // Перезагружаем данные после добавления фото
                })
                .addOnFailureListener(e -> Log.e("UserActivity", "Error saving photo: ", e));
    }

    private void showAddBalanceDialog() {
        // Создаем диалоговое окно
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Пополнение баланса");

        // Поле ввода для суммы
        final EditText input = new EditText(this);
        input.setHint("Введите сумму");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        builder.setView(input);

        // Кнопка подтверждения
        builder.setPositiveButton("Пополнить", (dialog, which) -> {
            String amountStr = input.getText().toString();
            if (!amountStr.isEmpty()) {
                try {
                    double amount = Double.parseDouble(amountStr);
                    if (amount > 0) {
                        // Обновляем баланс в базе данных
                        updateBalance(amount);
                    } else {
                        showToast("Введите положительное значение");
                    }
                } catch (NumberFormatException e) {
                    showToast("Некорректный формат суммы");
                }
            } else {
                showToast("Поле не должно быть пустым");
            }
        });

        // Кнопка отмены
        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.dismiss());

        // Показываем диалог
        builder.show();
    }

    private void updateBalance(double amount) {
        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                .whereEqualTo(Constanst.KEY_USER_ID, userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        DocumentSnapshot subscriptionSnapshot = queryDocumentSnapshots.getDocuments().get(0);
                        String subscriptionId = subscriptionSnapshot.getId();
                        Double currentBalance = subscriptionSnapshot.getDouble(Constanst.KEY_BALANCE);

                        if (currentBalance == null) {
                            currentBalance = 0.0;
                        }

                        double newBalance = currentBalance + amount;

                        // Обновляем баланс в базе данных
                        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION).document(subscriptionId)
                                .update(Constanst.KEY_BALANCE, newBalance)
                                .addOnSuccessListener(aVoid -> {
                                    // Обновляем отображаемый баланс
                                    count.setText(String.format("%.2f BYN", newBalance));
                                    showToast("Баланс успешно пополнен");
                                })
                                .addOnFailureListener(e -> Log.e("UserActivity", "Ошибка при обновлении баланса: ", e));
                    }
                })
                .addOnFailureListener(e -> Log.e("UserActivity", "Ошибка при загрузке подписки: ", e));
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData(); // Обновляем данные пользователя, когда активность возвращается на передний план
    }
}