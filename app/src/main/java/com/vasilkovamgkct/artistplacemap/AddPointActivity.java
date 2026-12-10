package com.vasilkovamgkct.artistplacemap;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.vasilkovamgkct.artistplacemap.Model.Performance;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AddPointActivity extends AppCompatActivity {

    private EditText editTextLatitude;
    private EditText editTextLongitude;
    private EditText editTextTitle;
    private EditText editTextDescription;
    private EditText editTextDate;
    private EditText editTextTime;
    private Spinner spinnerArtists;
    private Spinner spinnerSubscriptionType;
    private Button buttonSave;

    private FirebaseFirestore db;
    private List<String> artistNames;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_point);
        // Инициализация ImageView
        ImageView locationImage = findViewById(R.id.location);

        // Устанавливаем обработчик клика
        locationImage.setOnClickListener(v -> {
            // Открываем ссылку Яндекс.Карт Конструктор
            String url = "https://yandex.ru/map-constructor/location-tool/";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });
        db = FirebaseFirestore.getInstance();
        artistNames = new ArrayList<>();

        editTextLatitude = findViewById(R.id.editTextLatitude);
        editTextLongitude = findViewById(R.id.editTextLongitude);
        editTextTitle = findViewById(R.id.editTextTitle);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextDate = findViewById(R.id.editTextDate);
        editTextTime = findViewById(R.id.editTextTime);
        spinnerArtists = findViewById(R.id.spinnerArtists);
        spinnerSubscriptionType = findViewById(R.id.spinnerSubscriptionType);
        buttonSave = findViewById(R.id.buttonSave);

        loadArtists();
        setupSubscriptionTypeSpinner();

        buttonSave.setOnClickListener(v -> savePerformance());
    }

    private void loadArtists() {
        db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            artistNames.add(document.getString(Constanst.KEY_ARTIST_NAME)); // Используем константу
                        }
                        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                                android.R.layout.simple_spinner_item, artistNames);
                        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                        spinnerArtists.setAdapter(adapter);
                    }
                });
    }

    private void setupSubscriptionTypeSpinner() {
        String[] subscriptionTypes = {"Платная", "Бесплатная"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, subscriptionTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerSubscriptionType.setAdapter(adapter);
    }

    private void savePerformance() {
        // Проверяем, что поля не пустые
        if (editTextLatitude.getText().toString().isEmpty() ||
                editTextLongitude.getText().toString().isEmpty() ||
                editTextTitle.getText().toString().isEmpty() ||
                editTextDescription.getText().toString().isEmpty() ||
                editTextDate.getText().toString().isEmpty() ||
                editTextTime.getText().toString().isEmpty()) {

            Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show();
            return;
        }

        // Получаем значения из полей ввода
        double latitude = Double.parseDouble(editTextLatitude.getText().toString());
        double longitude = Double.parseDouble(editTextLongitude.getText().toString());
        String title = editTextTitle.getText().toString();
        String description = editTextDescription.getText().toString();
        String dateString = editTextDate.getText().toString();
        String timeString = editTextTime.getText().toString();
        String artist = spinnerArtists.getSelectedItem().toString();
        String subscriptionType = spinnerSubscriptionType.getSelectedItem().toString();

        // Форматируем дату и время
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        Date date;
        Date time;

        try {
            date = dateFormat.parse(dateString);
        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(this, "Неверный формат даты. Ожидается: dd.MM.yyyy", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            time = timeFormat.parse(timeString);
        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(this, "Неверный формат времени. Ожидается: HH:MM", Toast.LENGTH_SHORT).show();
            return;
        }

        // Объединяем дату и время
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        Calendar timeCalendar = Calendar.getInstance();
        timeCalendar.setTime(time);
        calendar.set(Calendar.HOUR_OF_DAY, timeCalendar.get(Calendar.HOUR_OF_DAY));
        calendar.set(Calendar.MINUTE, timeCalendar.get(Calendar.MINUTE));
        Date dateTime = calendar.getTime();

        // Создаем объект Performance
        Performance performance = new Performance(title, description, dateTime, latitude, longitude, artist, subscriptionType);

        // Преобразуем объект Performance в Map с использованием констант
        Map<String, Object> performanceData = new HashMap<>();
        performanceData.put(Constanst.KEY_PERFORMANCE_TITLE, performance.getTitle());
        performanceData.put(Constanst.KEY_PERFORMANCE_DESCRIPTION, performance.getDescription());
        performanceData.put(Constanst.KEY_PERFORMANCE_DATE_TIME, dateTime);
        performanceData.put(Constanst.KEY_PERFORMANCE_LATITUDE, performance.getLatitude());
        performanceData.put(Constanst.KEY_PERFORMANCE_LONGITUDE, performance.getLongitude());
        performanceData.put(Constanst.KEY_PERFORMANCE_ARTIST, performance.getArtist());
        performanceData.put(Constanst.KEY_PERFORMANCE_SUBSCRIPTION_TYPE, performance.getSubscriptionType());

        // Сохраняем данные в Firestore
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        // Изменяем сохранение данных в Firestore
        db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                .add(performanceData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Выступление сохранено!", Toast.LENGTH_SHORT).show();
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("title", title);
                    resultIntent.putExtra("description", description);
                    resultIntent.putExtra("latitude", latitude);
                    resultIntent.putExtra("longitude", longitude);
                    String dateTimeString = dateFormat.format(dateTime);
                    resultIntent.putExtra("dateTime", dateTimeString);
                    resultIntent.putExtra("artist", artist);
                    resultIntent.putExtra("subscriptionType", subscriptionType);
                    setResult(RESULT_OK, resultIntent);
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Ошибка сохранения выступления", Toast.LENGTH_SHORT).show());



    }
}
