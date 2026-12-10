package com.vasilkovamgkct.artistplacemap.Last;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.vasilkovamgkct.artistplacemap.Adapter.PhotoPagerAdapter;
import com.vasilkovamgkct.artistplacemap.Adapter.PostAdapter;
import com.vasilkovamgkct.artistplacemap.MainActivity2;
import com.vasilkovamgkct.artistplacemap.Model.Artist;
import com.vasilkovamgkct.artistplacemap.Model.Post;
import com.vasilkovamgkct.artistplacemap.R;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;
import com.vasilkovamgkct.artistplacemap.utilities.PreferenceManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ArtistActivity extends AppCompatActivity {
    private static final int ADD_POST_REQUEST = 1;
    private ConstraintLayout textLayout, editLayout,constraintLayout;
    private TextView artistName, portfolio, aboutMe;
    private EditText addArtistName, editPortfolio, addAboutMe;
    private ImageView checkName, checkPortfolio, checkAboutMe, cameraIcon;
    private ViewPager2 photoViewPager;
    private PhotoPagerAdapter adapter;
    private FirebaseFirestore db;
    private String artistId;
    private Spinner spinner;
    private TextView artistType;
    private ArrayAdapter<CharSequence> typeAdapter; // Новый адаптер для Spinner
    private PreferenceManager preferenceManager;
    private static final int PICK_IMAGE_REQUEST = 1;
    private Button createPostButton;
    private RecyclerView artistRecyclerView;
    private PostAdapter postAdapter;
    private List<Post> posts = new ArrayList<>();
    private List<Boolean> likedStates = new ArrayList<>();
    private LinearLayout socialMediaLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_artist);

        db = FirebaseFirestore.getInstance();
        preferenceManager = new PreferenceManager(this);
        artistId = preferenceManager.getString(Constanst.KEY_USER_ID);
        preferenceManager.putString(Constanst.KEY_ARTIST_ID, artistId);
        socialMediaLayout = findViewById(R.id.socialMediaLayout);
        setupSocialMediaButtons(socialMediaLayout);
        initializeViews();

        loadArtistData();

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation1);
        bottomNavigationView.setSelectedItemId(R.id.bottom_profile);
        setupNavigation(bottomNavigationView);

        cameraIcon.setOnClickListener(v -> openGallery());
        setupEditFeature();

    }
    private void setupSocialMediaButtons(LinearLayout socialMediaLayout) {
        socialMediaLayout.findViewById(R.id.btnSpotify).setOnClickListener(v -> showLinkDialog("Spotify", getCurrentLink("Spotify")));
        socialMediaLayout.findViewById(R.id.btnYouTube).setOnClickListener(v -> showLinkDialog("YouTube", getCurrentLink("YouTube")));
        socialMediaLayout.findViewById(R.id.btnSoundCloud).setOnClickListener(v -> showLinkDialog("SoundCloud", getCurrentLink("SoundCloud")));
        socialMediaLayout.findViewById(R.id.btnInstagram).setOnClickListener(v -> showLinkDialog("Instagram", getCurrentLink("Instagram")));
    }

    private void showLinkDialog(String platform, String currentLink) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Введите ссылку на " + platform);

        EditText input = new EditText(this);
        input.setText(currentLink);
        builder.setView(input);

        builder.setPositiveButton("Сохранить", (dialog, which) -> {
            String link = input.getText().toString();
            saveSocialMediaLink(platform, link);
        });

        builder.setNegativeButton("Отмена", (dialog, which) -> dialog.cancel());
        builder.show();
    }
    private boolean validateLink(String link, String platform) {
        String regex = "";

        switch (platform) {
            case "Spotify":
                regex = "^https://open\\.spotify\\.com/.*$"; // Ссылки Spotify
                break;
            case "YouTube":
                regex = "^https://www\\.youtube\\.com/.*$"; // Ссылки YouTube
                break;
            case "SoundCloud":
                regex = "^https://soundcloud\\.com/.*$"; // Ссылки SoundCloud
                break;
            case "Instagram":
                regex = "^https://www\\.instagram\\.com/.*$"; // Ссылки Instagram
                break;
            default:
                return false; // Неизвестная платформа
        }

        return link.matches(regex);
    }

    private void saveSocialMediaLink(String platform, String link) {
        if (!validateLink(link, platform)) {
            Toast.makeText(this, "Некорректная ссылка для " + platform, Toast.LENGTH_SHORT).show();
            return;
        }
        db.collection(Constanst.KEY_COLLECTION_ARTISTS).document(artistId)
                .update(platform, link)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Ссылка сохранена", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Log.e("ArtistActivity", "Error saving link", e));
    }

    private String getCurrentLink(String platform) {
        final String[] link = new String[1];
        db.collection(Constanst.KEY_COLLECTION_ARTISTS).document(artistId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        link[0] = documentSnapshot.getString(platform);
                    }
                });
        return link[0];
    }

    private void checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13 и выше
            List<String> permissionsNeeded = new ArrayList<>();

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.READ_MEDIA_IMAGES);
            }
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.READ_MEDIA_VIDEO);
            }

            if (!permissionsNeeded.isEmpty()) {
                ActivityCompat.requestPermissions(this, permissionsNeeded.toArray(new String[0]), 1);
            } else {
                // Разрешение предоставлено
                loadArtistPosts();
            }
        } else { // Для Android ниже 13
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 1);
            } else {
                // Разрешение предоставлено
                loadArtistPosts();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 1) {
            boolean allGranted = true;

            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }

            if (allGranted) {
                // Если все разрешения предоставлены
                loadArtistPosts();
            } else {
                // Если хотя бы одно разрешение отклонено
                Toast.makeText(this, "Разрешение отклонено", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void initializeViews() {
        artistRecyclerView = findViewById(R.id.artistRecyclerView);
        textLayout = findViewById(R.id.TextLayout);
        editLayout = findViewById(R.id.editLayout);
        constraintLayout = findViewById(R.id.constraintLayout);
        artistName = findViewById(R.id.artistName);
        portfolio = findViewById(R.id.portfolio);
        aboutMe = findViewById(R.id.about_me);
        cameraIcon = findViewById(R.id.camera2);
        addArtistName = findViewById(R.id.add_artistName);
        editPortfolio = findViewById(R.id.edit_portfolio);
        addAboutMe = findViewById(R.id.Add_about_me);
        checkName = findViewById(R.id.checkName);
        checkPortfolio = findViewById(R.id.image_check);
        checkAboutMe = findViewById(R.id.checkAboutMe);
        photoViewPager = findViewById(R.id.photoViewPager2);
        createPostButton = findViewById(R.id.button2); //  кнопка "Создать запись"
        createPostButton.setOnClickListener(v -> {
            Intent intent = new Intent(ArtistActivity.this, AddPostActivity.class);

            intent.putExtra("artistName", artistName.getText().toString()); // Передаем имя артиста
            startActivityForResult(intent, ADD_POST_REQUEST); // Замените на ваш запрос
        });
        SwitchCompat switchArtist = findViewById(R.id.switchArtist);

        // Изначально скрываем элементы
        constraintLayout.setVisibility(View.GONE);
        textLayout.setVisibility(View.GONE);
        artistRecyclerView.setVisibility(View.GONE);

        switchArtist.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                constraintLayout.setVisibility(View.VISIBLE);
                textLayout.setVisibility(View.VISIBLE);
                artistRecyclerView.setVisibility(View.VISIBLE);

            } else {
                constraintLayout.setVisibility(View.GONE);
                textLayout.setVisibility(View.GONE);
                artistRecyclerView.setVisibility(View.GONE);
            }
        });

        artistType = findViewById(R.id.ArtistType); // Подключаем TextView для отображения типа
        spinner = findViewById(R.id.spinner); // Подключаем Spinner
        typeAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.artist_types,
                android.R.layout.simple_spinner_item
        );
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(typeAdapter); // Присваиваем адаптер для Spinner
        editLayout.setVisibility(View.GONE);

    }

    private void setupNavigation(BottomNavigationView bottomNavigationView) {
        bottomNavigationView.findViewById(R.id.bottom_profile).setOnClickListener(v -> navigateToActivity(ArtistActivity.class));
        bottomNavigationView.findViewById(R.id.bottom_search).setOnClickListener(v -> navigateToActivity(SearchActivity.class));
        bottomNavigationView.findViewById(R.id.bottom_home).setOnClickListener(v -> navigateToActivity(MainActivity2.class));
    }

    private void navigateToActivity(Class<?> targetActivity) {
        Intent intent = new Intent(this, targetActivity);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private void setupEditFeature() {
        textLayout.setOnClickListener(v -> {
            textLayout.setVisibility(View.GONE);
            editLayout.setVisibility(View.VISIBLE);

            // Заполняем EditText значениями из TextView
            addArtistName.setText(artistName.getText().toString());
            editPortfolio.setText(portfolio.getText().toString());
            addAboutMe.setText(aboutMe.getText().toString());

            // Устанавливаем фокус на первое поле
            addArtistName.requestFocus();
        });

        checkName.setOnClickListener(v -> saveFields());
        checkPortfolio.setOnClickListener(v -> saveFields());
        checkAboutMe.setOnClickListener(v -> saveFields());

        addArtistName.setOnEditorActionListener((v, actionId, event) -> handleEditorAction(event));
        editPortfolio.setOnEditorActionListener((v, actionId, event) -> handleEditorAction(event));
        addAboutMe.setOnEditorActionListener((v, actionId, event) -> handleEditorAction(event));
    }

    private boolean handleEditorAction(KeyEvent event) {
        if (event != null && event.getAction() == KeyEvent.ACTION_DOWN) {
            saveFields();
            return true;
        }
        return false;
    }

    private void saveFields() {
        String newName = addArtistName.getText().toString();
        String newPortfolio = editPortfolio.getText().toString();
        String newAboutMe = addAboutMe.getText().toString();
        String selectedType = spinner.getSelectedItem().toString(); // Получаем выбранный тип из Spinner
        artistName.setText(newName);
        portfolio.setText(newPortfolio);
        aboutMe.setText(newAboutMe);
        // Добавляем "Тип артиста:" перед выбранным значением
        artistType.setText("Тип артиста: " + selectedType);

        editLayout.setVisibility(View.GONE);
        textLayout.setVisibility(View.VISIBLE);

        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(addArtistName.getWindowToken(), 0);

        db.collection(Constanst.KEY_COLLECTION_ARTISTS).document(artistId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        // Документ существует, обновляем его
                        db.collection(Constanst.KEY_COLLECTION_ARTISTS).document(artistId)
                                .update(
                                        Constanst.KEY_ARTIST_NAME, newName,
                                        Constanst.KEY_PORTFOLIO, newPortfolio,
                                        Constanst.KEY_ABOUT_ME, newAboutMe,
                                        Constanst.KEY_ARTIST_TYPE, selectedType // Сохраняем выбранный тип
                                )
                                .addOnSuccessListener(aVoid -> Log.d("ArtistActivity", "Artist updated successfully"))
                                .addOnFailureListener(e -> Log.e("ArtistActivity", "Error updating artist", e));
                    } else {
                        // Документ не существует, создаем его
                        Artist newArtist = new Artist(newName, newPortfolio, newAboutMe,selectedType);
                        db.collection(Constanst.KEY_COLLECTION_ARTISTS).document(artistId)
                                .set(newArtist, SetOptions.merge())
                                .addOnSuccessListener(aVoid -> Log.d("ArtistActivity", "Artist saved/updated successfully"))
                                .addOnFailureListener(e -> Log.e("ArtistActivity", "Error saving/updating artist", e));
                    }
                })
                .addOnFailureListener(e -> Log.e("ArtistActivity", "Error fetching artist document", e));
    }


    private void loadArtistData() {
        if (artistId != null) {
            db.collection(Constanst.KEY_COLLECTION_ARTISTS).document(artistId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            artistName.setText(documentSnapshot.getString(Constanst.KEY_ARTIST_NAME));
                            portfolio.setText(documentSnapshot.getString(Constanst.KEY_PORTFOLIO));
                            aboutMe.setText(documentSnapshot.getString(Constanst.KEY_ABOUT_ME));
                            artistType.setText(documentSnapshot.getString(Constanst.KEY_ARTIST_TYPE)); // Устанавливаем TextView для типа артиста

                            // Устанавливаем Spinner на сохраненное значение
                            String type = documentSnapshot.getString(Constanst.KEY_ARTIST_TYPE);
                            if (type != null) {
                                int spinnerPosition = typeAdapter.getPosition(type);
                                spinner.setSelection(spinnerPosition);
                            }
                            List<String> photos = (List<String>) documentSnapshot.get(Constanst.KEY_PROFILE_PHOTO);
                            if (photos == null) photos = new ArrayList<>();

                            Collections.reverse(photos);

                            if (!photos.isEmpty()) {
                                adapter = new PhotoPagerAdapter(this, photos);
                                photoViewPager.setAdapter(adapter);
                            } else {
                                photoViewPager.setAdapter(null); // Установить пустой адаптер, если фотографий нет
                            }
                            checkPermissions();
                            loadArtistPosts();
                        } else {
                            Log.d("ArtistActivity", "Artist document does not exist");
                        }

                    })
                    .addOnFailureListener(e -> Log.e("ArtistActivity", "Error loading artist data", e));
        }
    }
    // Метод для преобразования timestamp в читаемую дату

    private Set<String> postIds = new HashSet<>();

    private void loadArtistPosts() {
        posts.clear(); // Очищаем предыдущие данные
        likedStates.clear(); // Очищаем состояние лайков
        postIds.clear(); // Очищаем идентификаторы постов

        db.collection(Constanst.KEY_COLLECTION_POSTS)
                .whereEqualTo(Constanst.KEY_POST_ARTIST_NAME, artistName.getText().toString())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (DocumentSnapshot document : queryDocumentSnapshots) {
                            Post post = document.toObject(Post.class);
                            if (post != null) {
                                String postId = document.getId();
                                if (!postIds.contains(postId)) { // Проверка на дубликаты по ID
                                    post.setId(postId); // Устанавливаем ID
                                    posts.add(post); // Добавляем пост
                                    likedStates.add(false); // По умолчанию, лайк не установлен
                                    postIds.add(postId); // Добавляем ID в множество
                                }
                            }
                        }

                        updateAdapter();
                        checkLikedStates();
                    } else {
                        Log.d("ArtistActivity", "No posts found for this artist");
                        Toast.makeText(this, "Посты отсутствуют", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("ArtistActivity", "Error loading posts", e);
                    Toast.makeText(this, "Ошибка загрузки постов", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateAdapter() {
        if (postAdapter == null) {
            postAdapter = new PostAdapter(this, posts, likedStates);
            artistRecyclerView.setLayoutManager(new LinearLayoutManager(this));
            artistRecyclerView.setAdapter(postAdapter);
        } else {
            postAdapter.notifyDataSetChanged(); // Обновление адаптера
        }
    }
    private void checkLikedStates() {
        String userId = preferenceManager.getString(Constanst.KEY_USER_ID);
        for (int i = 0; i < posts.size(); i++) {
            Post post = posts.get(i);
            int finalI = i;
            db.collection(Constanst.KEY_COLLECTION_LIKES)
                    .whereEqualTo(Constanst.KEY_LIKE_USER_ID, userId)
                    .whereEqualTo(Constanst.KEY_LIKE_POST_ID, post.getId())
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && !task.getResult().isEmpty()) {
                            likedStates.set(finalI, true);
                        }
                        // Обязательно обновляем состояние лайка в адаптере
                        postAdapter.notifyItemChanged(finalI);
                    });
        }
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
            savePhotoToDatabase(imageUri);
            PhotoPagerAdapter adapter = (PhotoPagerAdapter) photoViewPager.getAdapter();
            if (adapter != null) {
                adapter.uploadPhoto(imageUri); // Загрузка в Firebase Storage
                adapter.notifyDataSetChanged();
            }
        }
        if (requestCode == ADD_POST_REQUEST && resultCode == RESULT_OK) {

            loadArtistPosts(); // Обновляем посты после добавления
        }
    }

    private void savePhotoToDatabase(Uri imageUri) {
        db.collection(Constanst.KEY_COLLECTION_ARTISTS).document(artistId)
                .update(Constanst.KEY_PROFILE_PHOTO, FieldValue.arrayUnion(imageUri.toString()))
                .addOnSuccessListener(aVoid -> {
                    Log.d("ArtistActivity", "Photo saved successfully");
                    loadArtistData();  // Перезагружаем данные из базы данных
                })
                .addOnFailureListener(e -> Log.e("ArtistActivity", "Error saving photo", e));
    }


}