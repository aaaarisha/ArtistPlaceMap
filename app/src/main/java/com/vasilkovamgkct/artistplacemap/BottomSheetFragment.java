package com.vasilkovamgkct.artistplacemap;

import static android.app.Activity.RESULT_OK;
import static com.yandex.runtime.Runtime.getApplicationContext;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.makeramen.roundedimageview.RoundedImageView;
import com.squareup.picasso.Picasso;
import com.vasilkovamgkct.artistplacemap.Adapter.PhotoPagerAdapter;
import com.vasilkovamgkct.artistplacemap.Adapter.SubscribAdapter;
import com.vasilkovamgkct.artistplacemap.Last.ArtistProfileActivity;
import com.vasilkovamgkct.artistplacemap.Last.ReviewActivity;
import com.vasilkovamgkct.artistplacemap.Model.Performance;
import com.vasilkovamgkct.artistplacemap.Model.Subscrib;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;
import com.vasilkovamgkct.artistplacemap.utilities.PreferenceManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BottomSheetFragment extends BottomSheetDialogFragment {

    private PreferenceManager preferenceManager;

    private static final String ARG_INDEX = "index";
    private Performance performance;  // Для хранения текущего события
    private int index;
    private int currentRating = 0; // Текущий рейтинг
    private String performanceId; // ID текущего выступления

    private ImageView star1, star2, star3, star4, star5;
    private RoundedImageView imageArtistProfile;
    private ViewPager2 photoViewPager;
    private ImageView cameraIcon, trashImageView;
    private static final int PICK_IMAGE_REQUEST = 1;
    private static SubscribAdapter subscribAdapter;

    // Firebase Firestore
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private static final int REQUEST_CODE_READ_EXTERNAL_STORAGE = 1001;
    private static final int REQUEST_CODE_READ_MEDIA_IMAGES = 1002;

    public static BottomSheetFragment newInstance(int index) {
        BottomSheetFragment fragment = new BottomSheetFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_INDEX, index);
        fragment.setArguments(args);

        return fragment;
    }

    public BottomSheetFragment() {
        // Пустой конструктор
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Инициализация PreferenceManager
        subscribAdapter = new SubscribAdapter(getActivity(), new ArrayList<>());
        preferenceManager = new PreferenceManager(getApplicationContext());
        setStyle(STYLE_NORMAL, R.style.TransparentBottomSheet);
        if (getArguments() != null) {
            index = getArguments().getInt(ARG_INDEX); // Получаем переданный индекс
        }
    }

    public void setPerformance(Performance performance) {
        this.performance = performance;
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bottom_sheet, container, false);
        // Находим звезды по их ID
// Инициализация кнопки для отзыва
        Button reviewButton = view.findViewById(R.id.reviewButton);
        // Обработчик нажатия на кнопку отзыва
        reviewButton.setOnClickListener(v -> {
            // Получаем performanceId, artistId, и другие параметры
            String performanceTitle = performance.getTitle();
            String artistName = performance.getArtist();

            // Находим performanceId по названию перфоманса
            db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                    .whereEqualTo(Constanst.KEY_PERFORMANCE_TITLE, performanceTitle)
                    .get()
                    .addOnSuccessListener(performanceSnapshots -> {
                        if (!performanceSnapshots.isEmpty()) {
                            String performanceId = performanceSnapshots.getDocuments().get(0).getId(); // Получаем performanceId

                            // Теперь находим artistId по имени артиста
                            db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                                    .whereEqualTo(Constanst.KEY_ARTIST_NAME, artistName)
                                    .get()
                                    .addOnSuccessListener(queryDocumentSnapshots -> {
                                        if (!queryDocumentSnapshots.isEmpty()) {
                                            String artistId = queryDocumentSnapshots.getDocuments().get(0).getId(); // Получаем artistId

                                            // Запускаем ReviewActivity с переданными параметрами
                                            Intent intent = new Intent(getActivity(), ReviewActivity.class);
                                            intent.putExtra(Constanst.KEY_PERFORMANCE_ID, performanceId);
                                            intent.putExtra(Constanst.KEY_ARTIST_ID, artistId);
                                            intent.putExtra(Constanst.KEY_USER_ID, preferenceManager.getString(Constanst.KEY_USER_ID));
                                            intent.putExtra(Constanst.KEY_REVIEW_RATING, currentRating);
                                            startActivity(intent);
                                        } else {
                                            Toast.makeText(getActivity(), "Артист не найден", Toast.LENGTH_SHORT).show();
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        Toast.makeText(getActivity(), "Ошибка получения данных артиста", Toast.LENGTH_SHORT).show();
                                    });
                        } else {
                            Toast.makeText(getActivity(), "Выступление не найдено", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getActivity(), "Ошибка получения данных выступления", Toast.LENGTH_SHORT).show();
                    });
        });
        photoViewPager = view.findViewById(R.id.photoViewPager3);
        cameraIcon = view.findViewById(R.id.camera3);
        trashImageView = view.findViewById(R.id.trashImageView);
        // Обработка нажатия на иконку камеры
        cameraIcon.setOnClickListener(v -> openGallery());

        // Загрузка фотографий для текущего выступления
        loadPerformancePhotos();
        imageArtistProfile = view.findViewById(R.id.imageArtistProfile);
        // Инициализация звезд
        star1 = view.findViewById(R.id.star1);
        star2 = view.findViewById(R.id.star2);
        star3 = view.findViewById(R.id.star3);
        star4 = view.findViewById(R.id.star4);
        star5 = view.findViewById(R.id.star5);

        // Устанавливаем обработчики нажатий на звезды
        star1.setOnClickListener(v -> updateRating(1));
        star2.setOnClickListener(v -> updateRating(2));
        star3.setOnClickListener(v -> updateRating(3));
        star4.setOnClickListener(v -> updateRating(4));
        star5.setOnClickListener(v -> updateRating(5));

        // Отображаем данные на экране
        TextView titleView = view.findViewById(R.id.title);
        TextView descriptionView = view.findViewById(R.id.descriptionTxt);
        TextView artistView = view.findViewById(R.id.artistName);
        TextView dateView = view.findViewById(R.id.DateNum);
        TextView timeView = view.findViewById(R.id.TimeNum);
        // Внутри onCreateView

        Button subscriptionButton = view.findViewById(R.id.subscribition);
        if (!"Бесплатная".equals(performance.getSubscriptionType())) {
            subscriptionButton.setVisibility(View.GONE);
            Toast.makeText(getActivity(), "Чтобы подписаться, выберите тариф в профиле пользователя.", Toast.LENGTH_SHORT).show();
        } else {
            // Проверка состояния подписки
            String userId = preferenceManager.getString(Constanst.KEY_USER_ID);
            String artistName = performance.getArtist(); // Получаем имя артиста

            // Находим artistId по имени артиста
            db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                    .whereEqualTo(Constanst.KEY_ARTIST_NAME, artistName)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            String artistId = queryDocumentSnapshots.getDocuments().get(0).getId(); // Получаем artistId

                            // Проверяем существование подписки
                            db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                                    .whereEqualTo(Constanst.KEY_USER_ID, userId)
                                    .whereEqualTo("artistId", artistId)
                                    .get()
                                    .addOnSuccessListener(subscriptions -> {
                                        if (!subscriptions.isEmpty()) {
                                            // Подписка уже существует
                                            subscriptionButton.setEnabled(false);
                                            subscriptionButton.setBackgroundColor(ContextCompat.getColor(getContext(), R.color.middle_blue));
                                            subscriptionButton.setText("Подписка оформлена");
                                        } else {
                                            // Устанавливаем обработчик нажатия
                                            subscriptionButton.setOnClickListener(v -> {
                                                handleSubscription(subscriptionButton, artistId); // Передаем artistId
                                            });
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.e("SubscriptionCheck", "Ошибка проверки подписки", e);
                                    });
                        } else {
                            Toast.makeText(getContext(), "Артист не найден", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e("ArtistLookup", "Ошибка поиска артиста", e);
                        Toast.makeText(getContext(), "Ошибка поиска артиста", Toast.LENGTH_SHORT).show();
                    });
        }

        if (performance != null) { // Проверяем, есть ли данные
            titleView.setText(performance.getTitle());
            descriptionView.setText(performance.getDescription());
            artistView.setText(performance.getArtist());

            // Форматируем дату и время
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Date dateTime = performance.getDateTime();

            if (dateTime != null) {
                dateView.setText(dateFormat.format(dateTime)); // Устанавливаем дату
                timeView.setText(timeFormat.format(dateTime)); // Устанавливаем время
            } else {
                dateView.setText("Invalid Date");
                timeView.setText("Invalid Time");
            }

            subscriptionButton.setText(performance.getSubscriptionType() + " подписка");
            loadCurrentRating();
            checkPermissionAndLoadImage(); // Запрос разрешения перед загрузкой изображения
            // Обработка нажатия на title
            String artistName = performance.getArtist();
            String performanceTitle = performance.getTitle(); // Получаем название перфоманса

// Сначала находим performanceId по названию
            db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                    .whereEqualTo(Constanst.KEY_PERFORMANCE_TITLE, performanceTitle)
                    .get()
                    .addOnSuccessListener(performanceSnapshots -> {
                        if (!performanceSnapshots.isEmpty()) {
                            String performanceId = performanceSnapshots.getDocuments().get(0).getId(); // Получаем ID выступления

                            // Теперь находим artistId по имени артиста
                            db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                                    .whereEqualTo(Constanst.KEY_ARTIST_NAME, artistName)
                                    .get()
                                    .addOnSuccessListener(queryDocumentSnapshots -> {
                                        if (!queryDocumentSnapshots.isEmpty()) {
                                            String artistId = queryDocumentSnapshots.getDocuments().get(0).getId(); // Получаем ID артиста

                                            // Устанавливаем OnClickListener для titleView
                                            titleView.setOnClickListener(v -> {
                                                Intent intent = new Intent(getActivity(), ReviewActivity.class);
                                                intent.putExtra(Constanst.KEY_PERFORMANCE_ID, performanceId); // Передача ID перфоманса
                                                intent.putExtra(Constanst.KEY_ARTIST_ID, artistId); // Передача ID артиста
                                                intent.putExtra(Constanst.KEY_USER_ID, preferenceManager.getString(Constanst.KEY_USER_ID)); // Передача ID пользователя
                                                intent.putExtra(Constanst.KEY_REVIEW_RATING, currentRating); // Передача текущего рейтинга
                                                startActivity(intent);
                                            });
                                        } else {
                                            // Обработка случая, когда артист не найден
                                            Toast.makeText(getActivity(), "Артист не найден", Toast.LENGTH_SHORT).show();
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        // Обработка ошибки при получении данных артиста
                                        Toast.makeText(getActivity(), "Ошибка получения данных артиста", Toast.LENGTH_SHORT).show();
                                    });
                        } else {
                            // Обработка случая, когда выступление не найдено
                            Toast.makeText(getActivity(), "Выступление не найдено", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> {
                        // Обработка ошибки при получении данных выступления
                        Toast.makeText(getActivity(), "Ошибка получения данных выступления", Toast.LENGTH_SHORT).show();
                    });

            // Обработка нажатия на artistName
            artistView.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), ArtistProfileActivity.class);
                intent.putExtra("artistName", performance.getArtist()); // Передача имени артиста
                intent.putExtra("subscriptionType", performance.getSubscriptionType());
                intent.putExtra("performanceTitle", performance.getTitle());
                startActivity(intent);
            });
        }

        // Установка кнопки закрытия
        ImageView closeButton = view.findViewById(R.id.button_close);
        closeButton.setOnClickListener(v -> dismiss());
        checkUserRole();
        return view;
    }

    private void checkUserRole() {
        String userId = preferenceManager.getString(Constanst.KEY_USER_ID);
        db.collection(Constanst.KEY_COLLECTION_USERS)
                .document(userId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String userRole = documentSnapshot.getString(Constanst.KEY_ROLE);
                        if ("admin".equals(userRole)) {
                            trashImageView.setVisibility(View.VISIBLE);
                            trashImageView.setOnClickListener(v -> deleteLastPhoto());
                            cameraIcon.setVisibility(View.GONE);
                        } else {
                            trashImageView.setVisibility(View.GONE);
                            cameraIcon.setVisibility(View.VISIBLE);
                        }
                    }
                });
    }

    private void deleteLastPhoto() {
        if (performance != null) {
            String performanceTitle = performance.getTitle();
            db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                    .whereEqualTo(Constanst.KEY_PERFORMANCE_TITLE, performanceTitle)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            String performanceId = queryDocumentSnapshots.getDocuments().get(0).getId();
                            List<String> photoUrls = (List<String>) queryDocumentSnapshots.getDocuments().get(0).get(Constanst.KEY_PERFORMANCE_PHOTO);

                            if (photoUrls != null && !photoUrls.isEmpty()) {
                                String lastPhotoUrl = photoUrls.get(0);
                                db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                                        .document(performanceId)
                                        .update(Constanst.KEY_PERFORMANCE_PHOTO, FieldValue.arrayRemove(lastPhotoUrl))
                                        .addOnSuccessListener(aVoid -> {
                                            // Удаляем фотографию из локального списка
                                            photoUrls.remove(photoUrls.size() - 1);
                                            // Обновляем адаптер
                                            PhotoPagerAdapter adapter = (PhotoPagerAdapter) photoViewPager.getAdapter();
                                            if (adapter != null) {
                                                adapter.notifyDataSetChanged(); // Уведомляем адаптер об изменении данных
                                            }
                                            setupViewPager(photoUrls); // Обновляем ViewPager с новым списком
                                            Toast.makeText(getActivity(), "Первая фотография удалена", Toast.LENGTH_SHORT).show();
                                        })
                                        .addOnFailureListener(e -> Toast.makeText(getActivity(), "Ошибка удаления фотографии", Toast.LENGTH_SHORT).show());
                            } else {
                                Toast.makeText(getActivity(), "Нет фотографий для удаления", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(getActivity(), "Выступление не найдено", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e -> Toast.makeText(getActivity(), "Ошибка получения данных выступления", Toast.LENGTH_SHORT).show());
        } else {
            Toast.makeText(getActivity(), "Нет доступной информации о выступлении", Toast.LENGTH_SHORT).show();
        }
    }


    private void handleSubscription(Button subscriptionButton, String artistId) {
        String userId = preferenceManager.getString(Constanst.KEY_USER_ID);

        // Проверяем наличие подписки для artistId
        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                .whereEqualTo(Constanst.KEY_USER_ID, userId)
                .whereEqualTo("artistId", artistId) // Используем переданный artistId
                .get()
                .addOnSuccessListener(subscriptionSnapshots -> {
                    if (subscriptionSnapshots.isEmpty()) {
                        // Создаем новую подписку
                        Map<String, Object> subscriptionData = new HashMap<>();
                        subscriptionData.put("startDate", new Date());
                        subscriptionData.put("artistId", artistId); // Сохраняем artistId
                        subscriptionData.put(Constanst.KEY_USER_ID, userId);
                        subscriptionData.put("subscriptionType", performance.getSubscriptionType());
                        subscriptionData.put("isActive", true);

                        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION).add(subscriptionData)
                                .addOnSuccessListener(documentReference -> {
                                    Toast.makeText(getActivity(), "Подписка оформлена", Toast.LENGTH_SHORT).show();

                                    // Создаем экземпляр Subscrib
                                    Subscrib newSubscription = new Subscrib(
                                            userId,
                                            artistId, // Сохраняем artistId в объект подписки
                                            false,    // isPaid
                                            0.0,      // amount
                                            performance.getSubscriptionType(),
                                            new Date(), // subscriptionStartDate
                                            null,       // subscriptionEndDate (можно задать при необходимости)
                                            true        // isActive
                                    );

                                    // Добавляем новую подписку в адаптер
                                    subscribAdapter.addSubscription(newSubscription);
                                    subscribAdapter.notifyDataSetChanged(); // Обновляем адаптер

                                    // Меняем цвет кнопки на middle_blue
                                    subscriptionButton.setBackgroundColor(ContextCompat.getColor(getContext(), R.color.middle_blue));
                                    subscriptionButton.setEnabled(false);
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(getActivity(), "Ошибка оформления подписки", Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        Toast.makeText(getActivity(), "Вы уже подписаны на этого артиста!", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getActivity(), "Ошибка проверки подписок", Toast.LENGTH_SHORT).show();
                });
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK);
        galleryIntent.setType("image/*");
        startActivityForResult(galleryIntent, PICK_IMAGE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            savePhotoToDatabase(imageUri); // Сохранение фото в базу данных
            PhotoPagerAdapter adapter = (PhotoPagerAdapter) photoViewPager.getAdapter();
            if (adapter != null) {
                adapter.uploadPhoto(imageUri); // Загрузка в Firebase Storage
            }
        }
    }

    private void savePhotoToDatabase(Uri imageUri) {
        if (performance != null && performance.getTitle() != null) {
            String performanceTitle = performance.getTitle();

            // Query Firestore to find the performance document by title
            db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                    .whereEqualTo(Constanst.KEY_PERFORMANCE_TITLE, performanceTitle)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            // Get the performance ID from the first matching document
                            String performanceId = queryDocumentSnapshots.getDocuments().get(0).getId();

                            // Now update the document to add the new photo URL
                            db.collection(Constanst.KEY_COLLECTION_PERFORMANCES).document(performanceId)
                                    .update(Constanst.KEY_PERFORMANCE_PHOTO, FieldValue.arrayUnion(imageUri.toString()))
                                    .addOnSuccessListener(aVoid -> {
                                        // Refresh photos after successfully adding new one
                                        loadPerformancePhotos();
                                    })
                                    .addOnFailureListener(e -> Log.e("BottomSheetFragment", "Error saving photo: ", e));
                        } else {
                            Log.e("BottomSheetFragment", "Performance not found by title: " + performanceTitle);
                        }
                    })
                    .addOnFailureListener(e -> Log.e("BottomSheetFragment", "Error finding performance ID: ", e));
        } else {
            Log.e("BottomSheetFragment", "Performance title is null");
        }
    }


    private void loadPerformancePhotos() {
        if (performance != null && performance.getTitle() != null) {
            String performanceTitle = performance.getTitle();

            // Запрос Firestore для нахождения документа выступления по названию
            db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                    .whereEqualTo(Constanst.KEY_PERFORMANCE_TITLE, performanceTitle)
                    .get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            // Получаем ID выступления из первого найденного документа
                            String performanceId = queryDocumentSnapshots.getDocuments().get(0).getId();

                            // Теперь извлекаем фотографии с найденным ID выступления
                            db.collection(Constanst.KEY_COLLECTION_PERFORMANCES).document(performanceId)
                                    .get()
                                    .addOnSuccessListener(documentSnapshot -> {
                                        if (documentSnapshot.exists()) {
                                            List<String> photos = (List<String>) documentSnapshot.get(Constanst.KEY_PERFORMANCE_PHOTO);
                                            if (photos == null) {
                                                photos = new ArrayList<>();
                                            }

                                            // Перевернуть порядок фотографий, чтобы последние добавленные были первыми
                                            Collections.reverse(photos);

                                            setupViewPager(photos);
                                        }
                                    })
                                    .addOnFailureListener(e -> Log.e("BottomSheetFragment", "Error loading photos: ", e));
                        } else {
                            Log.e("BottomSheetFragment", "Performance not found by title: " + performanceTitle);
                        }
                    })
                    .addOnFailureListener(e -> Log.e("BottomSheetFragment", "Error finding performance ID: ", e));
        } else {
            Log.e("BottomSheetFragment", "Performance title is null");
        }
    }


    private void setupViewPager(List<String> photos) {
        PhotoPagerAdapter adapter = new PhotoPagerAdapter(getActivity(), photos);
        photoViewPager.setAdapter(adapter);
    }
    private void checkPermissionAndLoadImage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13 и выше
            //Проверяем разрешение для чтения изображений
            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(getActivity(),
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES}, REQUEST_CODE_READ_MEDIA_IMAGES);
            } else {
                loadArtistImage(); // Разрешение уже предоставлено, загружаем изображение
            }
        } else { // Для Android ниже 13
            if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(getActivity(), new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, REQUEST_CODE_READ_EXTERNAL_STORAGE);
            } else {
                loadArtistImage(); // Разрешение уже предоставлено, загружаем изображение
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == REQUEST_CODE_READ_MEDIA_IMAGES) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadArtistImage(); // Разрешение предоставлено, загружаем изображение
            } else {
                Toast.makeText(getContext(), "Permission denied to read media images", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQUEST_CODE_READ_EXTERNAL_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                loadArtistImage(); // Разрешение предоставлено, загружаем изображение
            } else {
                Toast.makeText(getContext(), "Permission denied to read external storage", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadCurrentRating() {
        String performanceTitle = performance.getTitle();

        // Поиск ID артиста по имени
        db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                .whereEqualTo(Constanst.KEY_ARTIST_NAME, performance.getArtist())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String artistId = queryDocumentSnapshots.getDocuments().get(0).getId();

                        // Получаем ID пользователя из PreferenceManager
                        String userId = preferenceManager.getString(Constanst.KEY_USER_ID);
                        if (userId != null && !userId.isEmpty()) {
                            // Поиск ID выступления по названию
                            db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                                    .whereEqualTo(Constanst.KEY_PERFORMANCE_TITLE, performanceTitle)
                                    .get()
                                    .addOnSuccessListener(performanceSnapshots -> {
                                        if (!performanceSnapshots.isEmpty()) {
                                            String performanceId = performanceSnapshots.getDocuments().get(0).getId();

                                            // Проверяем существование отзыва для данного пользователя и артиста
                                            db.collection(Constanst.KEY_COLLECTION_REVIEWS)
                                                    .whereEqualTo(Constanst.KEY_USER_ID, userId)
                                                    .whereEqualTo(Constanst.KEY_ARTIST_ID, artistId)
                                                    .whereEqualTo(Constanst.KEY_PERFORMANCE_ID, performanceId)
                                                    .get()
                                                    .addOnSuccessListener(reviewSnapshots -> {
                                                        if (!reviewSnapshots.isEmpty()) {
                                                            // Если отзыв существует, получаем рейтинг
                                                            currentRating = reviewSnapshots.getDocuments().get(0).getLong(Constanst.KEY_REVIEW_RATING).intValue();
                                                            updateStarImages(currentRating); // Обновляем звезды на основе загруженного рейтинга
                                                        }
                                                    });
                                        }
                                    });
                        }
                    }
                });
    }
    private void updateRating(int rating) {
        currentRating = rating;
        updateStarImages(rating);
        String performanceTitle = performance.getTitle();
        // Поиск ID артиста по имени
        db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                .whereEqualTo(Constanst.KEY_ARTIST_NAME, performance.getArtist())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String artistId = queryDocumentSnapshots.getDocuments().get(0).getId();

                        // Получаем ID пользователя из PreferenceManager
                        String userId = preferenceManager.getString(Constanst.KEY_USER_ID);

                        // Проверяем, что userId не пустой
                        if (userId != null && !userId.isEmpty()) {
                            // Поиск ID выступления по названию
                            db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                                    .whereEqualTo(Constanst.KEY_PERFORMANCE_TITLE, performanceTitle)
                                    .get()
                                    .addOnSuccessListener(performanceSnapshots -> {
                                        if (!performanceSnapshots.isEmpty()) {
                                            String performanceId = performanceSnapshots.getDocuments().get(0).getId();

                                            // Проверяем, существует ли отзыв для данного пользователя и артиста
                                            db.collection(Constanst.KEY_COLLECTION_REVIEWS)
                                                    .whereEqualTo(Constanst.KEY_USER_ID, userId)
                                                    .whereEqualTo(Constanst.KEY_ARTIST_ID, artistId)
                                                    .whereEqualTo(Constanst.KEY_PERFORMANCE_ID, performanceId)
                                                    .get()
                                                    .addOnSuccessListener(reviewSnapshots -> {
                                                        if (!reviewSnapshots.isEmpty()) {
                                                            // Если отзыв существует, обновляем его
                                                            String reviewId = reviewSnapshots.getDocuments().get(0).getId();
                                                            db.collection(Constanst.KEY_COLLECTION_REVIEWS).document(reviewId)
                                                                    .update(Constanst.KEY_REVIEW_RATING, currentRating)
                                                                    .addOnSuccessListener(aVoid -> {
                                                                        // Успешно обновлено
                                                                    })
                                                                    .addOnFailureListener(e -> {
                                                                        // Обработка ошибки
                                                                    });
                                                        } else {
                                                            // Если отзыва нет, создаем новый
                                                            Map<String, Object> reviewData = new HashMap<>();
                                                            reviewData.put(Constanst.KEY_REVIEW_RATING, currentRating);
                                                            reviewData.put(Constanst.KEY_USER_ID, userId);
                                                            reviewData.put(Constanst.KEY_ARTIST_ID, artistId);
                                                            reviewData.put(Constanst.KEY_PERFORMANCE_ID, performanceId);
                                                            // Сохранение в Firestore
                                                            db.collection(Constanst.KEY_COLLECTION_REVIEWS).add(reviewData)
                                                                    .addOnSuccessListener(documentReference -> {
                                                                        // Успешно добавлено
                                                                    })
                                                                    .addOnFailureListener(e -> {
                                                                        // Обработка ошибки
                                                                    });
                                                        }
                                                    })
                                                    .addOnFailureListener(e -> {
                                                        // Обработка ошибки при поиске отзыва
                                                    });
                                        } else {
                                            // Выступление не найдено
                                        }
                                    })
                                    .addOnFailureListener(e -> {
                                        // Обработка ошибки при поиске выступления
                                    });
                        } else {
                            // Обработка случая, когда userId не найден
                        }
                    } else {
                        // Артист не найден
                    }
                })
                .addOnFailureListener(e -> {
                    // Обработка ошибки при поиске артиста
                });
    }




    private void loadArtistImage() {
        String artistName = performance.getArtist();
        db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                .whereEqualTo(Constanst.KEY_ARTIST_NAME, artistName)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String artistId = queryDocumentSnapshots.getDocuments().get(0).getId();
                        db.collection(Constanst.KEY_COLLECTION_ARTISTS).document(artistId)
                                .get()
                                .addOnSuccessListener(documentSnapshot -> {
                                    if (documentSnapshot.exists()) {
                                        List<String> imageUrls = (List<String>) documentSnapshot.get(Constanst.KEY_PROFILE_PHOTO);
                                        if (imageUrls != null && !imageUrls.isEmpty()) {
                                            String latestImageUrl = imageUrls.get(imageUrls.size() - 1);
                                            Log.d("ImagePath", "Latest image URL: " + latestImageUrl);
                                            // Используем Picasso для загрузки изображения
                                            Picasso.get()
                                                    .load(Uri.parse(latestImageUrl)) // Загружаем изображение
                                                    .into(imageArtistProfile); // Устанавливаем в ImageView
                                        }
                                    }
                                });
                    }
                });
    }





    // Update star images based on rating
    private void updateStarImages(int rating) {
        star1.setImageResource(rating >= 1 ? R.drawable.star_out : R.drawable.star_in);
        star2.setImageResource(rating >= 2 ? R.drawable.star_out : R.drawable.star_in);
        star3.setImageResource(rating >= 3 ? R.drawable.star_out : R.drawable.star_in);
        star4.setImageResource(rating >= 4 ? R.drawable.star_out : R.drawable.star_in);
        star5.setImageResource(rating >= 5 ? R.drawable.star_out : R.drawable.star_in);
    }
    @Override
    public void onStart() {
        super.onStart();

        // Анимация появления
        View view = getView();
        if (view != null) {
            Animation slideIn = AnimationUtils.loadAnimation(getContext(), R.anim.slide_in_bottom);
            view.startAnimation(slideIn);
        }

        // Настройка BottomSheetDialog
        BottomSheetDialog dialog = (BottomSheetDialog) getDialog();
        FrameLayout bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);

        if (bottomSheet != null) {
            BottomSheetBehavior<FrameLayout> behavior = BottomSheetBehavior.from(bottomSheet);

            // Устанавливаем поведение BottomSheet
            behavior.setHideable(true); // Позволяет скрывать при прокрутке вниз
            behavior.setState(BottomSheetBehavior.STATE_EXPANDED); // Разворачиваем по умолчанию

            // Убираем фон
            bottomSheet.setBackgroundColor(Color.TRANSPARENT); // Прозрачный фон
        }
    }

    @Override
    public void onPause() {
        super.onPause();
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }
}
