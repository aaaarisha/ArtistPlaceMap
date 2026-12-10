package com.vasilkovamgkct.artistplacemap;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.vasilkovamgkct.artistplacemap.Adapter.PerformanceAdapter;
import com.vasilkovamgkct.artistplacemap.Model.Performance;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_ADD_POINT = 1;
    private static final int REQUEST_CODE_DELETE_POINT = 2;
    private PerformanceAdapter performanceAdapter;
    private List<Performance> performanceList; // Список для хранения перформансов
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        db = FirebaseFirestore.getInstance();
        performanceList = new ArrayList<>();

        // Создаем адаптер с обработчиком нажатий
        performanceAdapter = new PerformanceAdapter(performanceList, this::onPerformanceItemClick);

        RecyclerView pointsRecyclerView = findViewById(R.id.pointsRecyclerView);
        pointsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        pointsRecyclerView.setAdapter(performanceAdapter);

        // Загрузка выступлений при открытии активности
        loadPerformances();

        AppCompatImageView imageAddPoint = findViewById(R.id.imageAddPoint);
        imageAddPoint.setOnClickListener(v -> {
            Intent intent = new Intent(AdminActivity.this, AddPointActivity.class);
            startActivityForResult(intent, REQUEST_CODE_ADD_POINT);
        });
    }

    private void loadPerformances() {
        db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        performanceList.clear(); // Очищаем список перед добавлением новых данных
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Извлекаем данные из документа
                            String title = document.getString(Constanst.KEY_PERFORMANCE_TITLE);
                            String description = document.getString(Constanst.KEY_PERFORMANCE_DESCRIPTION);
                            Date dateTime = document.getDate(Constanst.KEY_PERFORMANCE_DATE_TIME);
                            double latitude = document.getDouble(Constanst.KEY_PERFORMANCE_LATITUDE);
                            double longitude = document.getDouble(Constanst.KEY_PERFORMANCE_LONGITUDE);
                            String artist = document.getString(Constanst.KEY_PERFORMANCE_ARTIST);
                            String subscriptionType = document.getString(Constanst.KEY_PERFORMANCE_SUBSCRIPTION_TYPE);

                            // Создаем объект Performance и добавляем его в список
                            Performance performance = new Performance(title, description, dateTime, latitude, longitude, artist, subscriptionType);
                            performanceList.add(performance);
                        }
                        // Обновляем адаптер после загрузки данных
                        performanceAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Ошибка загрузки выступлений", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Log.e("AdminActivity", "Ошибка загрузки данных", e));
    }

    // Метод обработки нажатий на элементы списка
    private void onPerformanceItemClick(Performance performance) {
        Intent intent = new Intent(this, PerformanceDetailActivity.class);
        // Передаем данные о перформансе
        intent.putExtra("title", performance.getTitle());
        intent.putExtra("description", performance.getDescription());
        intent.putExtra("dateTime", performance.getDateTime().getTime()); // Конвертация даты в long
        intent.putExtra("latitude", performance.getLatitude());
        intent.putExtra("longitude", performance.getLongitude());
        intent.putExtra("artist", performance.getArtist());
        intent.putExtra("subscriptionType", performance.getSubscriptionType());

        startActivityForResult(intent, REQUEST_CODE_DELETE_POINT); // Используйте правильный requestCode
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_ADD_POINT && resultCode == RESULT_OK && data != null) {
            loadPerformances(); // Перезагрузка данных из Firestore
        }
        if (requestCode == REQUEST_CODE_DELETE_POINT && resultCode == RESULT_OK && data != null) {
            String deletedTitle = data.getStringExtra("title");

            if (deletedTitle != null) {
                for (int i = 0; i < performanceList.size(); i++) {
                    if (performanceList.get(i).getTitle().equals(deletedTitle)) {
                        performanceAdapter.removePerformance(i);
                        Log.d("AdminActivity", "Перформанс удален из списка: " + deletedTitle);
                        break;
                    }
                }
                performanceAdapter.notifyDataSetChanged(); // Обновление адаптера
            }
        }
    }



}
