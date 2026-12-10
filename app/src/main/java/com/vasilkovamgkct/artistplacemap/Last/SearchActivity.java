package com.vasilkovamgkct.artistplacemap.Last;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.vasilkovamgkct.artistplacemap.Adapter.ArtistPerformanceAdapter;
import com.vasilkovamgkct.artistplacemap.MainActivity2;
import com.vasilkovamgkct.artistplacemap.Model.Performance;
import com.vasilkovamgkct.artistplacemap.R;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;

import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private EditText searchEditText;
    private RecyclerView artistRecyclerView;
    private ArtistPerformanceAdapter adapter;
    private ImageButton searchButton;

    private List<Performance> filteredPerformances = new ArrayList<>();

    // Инициализация Firestore
    private FirebaseFirestore db = FirebaseFirestore.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        searchEditText = findViewById(R.id.searchEditText);
        artistRecyclerView = findViewById(R.id.artistRecyclerView);
        searchButton = findViewById(R.id.searchButton);

        artistRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ArtistPerformanceAdapter(filteredPerformances);
        artistRecyclerView.setAdapter(adapter);
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation3);
        bottomNavigationView.setSelectedItemId(R.id.bottom_search);

        // Настройка навигации
        setupNavigation(bottomNavigationView);

        // Настройка слушателя нажатия на кнопку поиска
        searchButton.setOnClickListener(v -> {
            String query = searchEditText.getText().toString().trim();
            searchPerformances(query);
        });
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

    private void navigateToActivity(Class<?> targetActivity) {
        Intent intent = new Intent(getApplicationContext(), targetActivity);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }
    // Метод для поиска и фильтрации выступлений по имени артиста
    private void searchPerformances(String query) {
        if (query.isEmpty()) {
            filteredPerformances.clear();
            adapter.notifyDataSetChanged();
            return;
        }

        String lowerCaseQuery = query.toLowerCase();

        db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                .get() // Изменено: убран фильтр по артисту
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        filteredPerformances.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String artistName = document.getString(Constanst.KEY_PERFORMANCE_ARTIST);
                            String performanceTitle = document.getString(Constanst.KEY_PERFORMANCE_TITLE);
                            if (artistName != null && performanceTitle != null) {
                                // Сравнение имен артистов, игнорируя регистр
                                if (artistName.toLowerCase().contains(lowerCaseQuery)) {
                                    filteredPerformances.add(new Performance(artistName,performanceTitle));
                                }
                            }
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(SearchActivity.this, "Ошибка при получении данных", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}