package com.vasilkovamgkct.artistplacemap;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.Transaction;
import com.vasilkovamgkct.artistplacemap.Model.Performance;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class  PerformanceDetailActivity extends AppCompatActivity {

    private FirebaseFirestore db;

    // Views
    private TextView latitudeTextView, longitudeTextView, titleTextView, dateTextView, timeTextView, descriptionTextView, artistTextView, subscriptionTypeTextView, buttonDelete;
    private EditText editTextLatitude, editTextLongitude, editTextTitle, editTextDate, editTextTime, editTextDescription;
    private Spinner spinnerArtists, spinnerSubscriptionType;
    private Button buttonSave;

    private String title, description, artist, subscriptionType;
    private Date dateTime;
    private double latitude, longitude;
    private List<String> artistNames = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_performance_detail);

        db = FirebaseFirestore.getInstance();

        // Получение данных о перформансе из интента
        title = getIntent().getStringExtra("title");
        description = getIntent().getStringExtra("description");
        dateTime = new Date(getIntent().getLongExtra("dateTime", 0));
        latitude = getIntent().getDoubleExtra("latitude", 0.0);
        longitude = getIntent().getDoubleExtra("longitude", 0.0);
        artist = getIntent().getStringExtra("artist");
        subscriptionType = getIntent().getStringExtra("subscriptionType");

        // Инициализация элементов интерфейса
        initializeViews();
        loadPerformanceDetails();
        // Заполнение полей данными
        fillFields();

        // Загрузка данных для спиннеров
        loadArtists();
        setupSubscriptionTypeSpinner();

        // Обработчики для показа полей редактирования
        setOnClickListeners();

        // Кнопка удаления события
        buttonDelete.setOnClickListener(v -> deletePerformance());
    }

    private void initializeViews() {
        latitudeTextView = findViewById(R.id.latitudeTextView);
        longitudeTextView = findViewById(R.id.longitudeTextView);
        titleTextView = findViewById(R.id.titleTextView);
        dateTextView = findViewById(R.id.dateTextView);
        timeTextView = findViewById(R.id.timeTextView);
        descriptionTextView = findViewById(R.id.descriptionTextView);
        artistTextView = findViewById(R.id.artistTextView);
        subscriptionTypeTextView = findViewById(R.id.SubscriptionTypeTextView);

        editTextLatitude = findViewById(R.id.editTextLatitude);
        editTextLongitude = findViewById(R.id.editTextLongitude);
        editTextTitle = findViewById(R.id.editTextTitle);
        editTextDate = findViewById(R.id.editTextDate);
        editTextTime = findViewById(R.id.editTextTime);
        editTextDescription = findViewById(R.id.editTextDescription);

        spinnerArtists = findViewById(R.id.spinnerArtists);
        spinnerSubscriptionType = findViewById(R.id.spinnerSubscriptionType);

        buttonSave = findViewById(R.id.buttonSave);
        buttonDelete = findViewById(R.id.buttonDelete);

        hideEditFields();
    }

    private void fillFields() {
        latitudeTextView.setText("Широта: " + latitude);
        longitudeTextView.setText("Долгота: " + longitude);
        titleTextView.setText("Название: " + title);

        // Отдельно отображаем дату и время
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        // Получаем отдельные значения даты и времени
        String formattedDate = dateFormat.format(dateTime);
        String formattedTime = timeFormat.format(dateTime);

        dateTextView.setText("Дата: " + formattedDate);
        timeTextView.setText("Время: " + formattedTime);

        descriptionTextView.setText("Описание: " + description);
        artistTextView.setText("Назначенный артист: " + artist);
        subscriptionTypeTextView.setText("Тип подписки: " + subscriptionType);

        editTextLatitude.setText(String.valueOf(latitude));
        editTextLongitude.setText(String.valueOf(longitude));
        editTextTitle.setText(title);
        editTextDate.setText(formattedDate); // Используем отформатированную дату
        editTextTime.setText(formattedTime); // Используем отформатированное время
        editTextDescription.setText(description);

        hideSpinnersAndSaveButton();
    }

    private void hideEditFields() {
        editTextLatitude.setVisibility(View.GONE);
        editTextLongitude.setVisibility(View.GONE);
        editTextTitle.setVisibility(View.GONE);
        editTextDate.setVisibility(View.GONE);
        editTextTime.setVisibility(View.GONE);
        editTextDescription.setVisibility(View.GONE);
    }

    private void hideSpinnersAndSaveButton() {
        spinnerArtists.setVisibility(View.GONE);
        spinnerSubscriptionType.setVisibility(View.GONE);
        buttonSave.setVisibility(View.GONE);
    }

    private void setOnClickListeners() {
        latitudeTextView.setOnClickListener(v -> toggleEditField(editTextLatitude, latitudeTextView));
        longitudeTextView.setOnClickListener(v -> toggleEditField(editTextLongitude, longitudeTextView));
        titleTextView.setOnClickListener(v -> toggleEditField(editTextTitle, titleTextView));
        dateTextView.setOnClickListener(v -> toggleEditField(editTextDate, dateTextView));
        timeTextView.setOnClickListener(v -> toggleEditField(editTextTime, timeTextView));
        descriptionTextView.setOnClickListener(v -> toggleEditField(editTextDescription, descriptionTextView));
        artistTextView.setOnClickListener(v -> toggleSpinner(artistTextView, spinnerArtists));
        subscriptionTypeTextView.setOnClickListener(v -> toggleSpinner(subscriptionTypeTextView, spinnerSubscriptionType));
        buttonSave.setOnClickListener(v -> updatePerformance());
    }

    private void toggleEditField(EditText editText, TextView textView) {
        // Убираем добавленную часть текста
        String originalText = textView.getText().toString();
        String[] parts = originalText.split(": ");
        textView.setText(parts[0] + ": "); // Оставляем только метку

        // Показать поле редактирования
        editText.setVisibility(View.VISIBLE);
        editText.requestFocus();
        buttonSave.setVisibility(View.VISIBLE);
    }

    private void toggleSpinner(TextView textView, Spinner spinner) {
        String originalText = textView.getText().toString();
        String[] parts = originalText.split(": ");

        if (spinner.getVisibility() == View.GONE) {
            // Убираем добавленную часть текста
            textView.setText(parts[0] + ": "); // Оставляем только метку

            // Показываем спиннер
            spinner.setVisibility(View.VISIBLE);
            buttonSave.setVisibility(View.VISIBLE);
        } else {
            // Скрываем спиннер и восстанавливаем текстовое поле
            spinner.setVisibility(View.GONE);
            // Можно восстановить текст, если это нужно
            textView.setText(originalText); // Восстанавливаем полный текст
        }
    }

    private void loadArtists() {
        db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            artistNames.add(document.getString(Constanst.KEY_ARTIST_NAME));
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

    private void updatePerformance() {
        // Сначала ищем документ по заголовку
        db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                .whereEqualTo(Constanst.KEY_PERFORMANCE_TITLE, title)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String documentId = document.getId();

                            // Получаем новые данные из полей
                            Performance newPerformanceData = collectPerformanceData();
                            if (newPerformanceData == null) return; // В случае ошибок, например, формат даты/времени

                            // Обновляем Firestore
                            updateFirestoreDocument(documentId, newPerformanceData);
                            break;
                        }
                    } else {
                        Toast.makeText(this, "Документ не найден", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Log.e("PerformanceDetailActivity", "Ошибка при получении документа", e));
    }

    private Performance collectPerformanceData() {
        try {
            String newLatitude = editTextLatitude.getText().toString();
            String newLongitude = editTextLongitude.getText().toString();
            String newTitle = editTextTitle.getText().toString();
            String newDescription = editTextDescription.getText().toString();
            String newDate = editTextDate.getText().toString();
            String newTime = editTextTime.getText().toString();
            String newArtist = spinnerArtists.getSelectedItem().toString();
            String newSubscriptionType = spinnerSubscriptionType.getSelectedItem().toString();

            // Валидация данных
            if (newLatitude.isEmpty() || newLongitude.isEmpty() || newTitle.isEmpty() || newDescription.isEmpty() || newDate.isEmpty() || newTime.isEmpty()) {
                Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show();
                return null;
            }

            // Преобразование координат в числа с обработкой ошибок
            double latitude, longitude;
            try {
                latitude = Double.parseDouble(newLatitude);
                longitude = Double.parseDouble(newLongitude);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Некорректный формат координат", Toast.LENGTH_SHORT).show();
                return null;
            }

            // Форматируем дату и время
            Date combinedDateTime;
            try {
                combinedDateTime = combineDateAndTime(newDate, newTime);
            } catch (ParseException e) {
                Toast.makeText(this, "Неверный формат даты или времени", Toast.LENGTH_SHORT).show();
                return null;
            }

            // Создаем объект Performance
            return new Performance(newTitle, newDescription, combinedDateTime, latitude, longitude, newArtist, newSubscriptionType);
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка ввода данных: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return null;
        }
    }


    private Date combineDateAndTime(String date, String time) throws ParseException {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

        Date datePart = dateFormat.parse(date);
        Date timePart = timeFormat.parse(time);

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(datePart);
        Calendar timeCalendar = Calendar.getInstance();
        timeCalendar.setTime(timePart);

        calendar.set(Calendar.HOUR_OF_DAY, timeCalendar.get(Calendar.HOUR_OF_DAY));
        calendar.set(Calendar.MINUTE, timeCalendar.get(Calendar.MINUTE));

        return calendar.getTime();
    }

    private void updateFirestoreDocument(String documentId, Performance performance) {
        db.runTransaction((Transaction.Function<Void>) transaction -> {
            transaction.update(db.collection(Constanst.KEY_COLLECTION_PERFORMANCES).document(documentId),
                    Constanst.KEY_PERFORMANCE_LATITUDE, performance.getLatitude());
            transaction.update(db.collection(Constanst.KEY_COLLECTION_PERFORMANCES).document(documentId),
                    Constanst.KEY_PERFORMANCE_LONGITUDE, performance.getLongitude());
            transaction.update(db.collection(Constanst.KEY_COLLECTION_PERFORMANCES).document(documentId),
                    Constanst.KEY_PERFORMANCE_TITLE, performance.getTitle());
            transaction.update(db.collection(Constanst.KEY_COLLECTION_PERFORMANCES).document(documentId),
                    Constanst.KEY_PERFORMANCE_DESCRIPTION, performance.getDescription());
            transaction.update(db.collection(Constanst.KEY_COLLECTION_PERFORMANCES).document(documentId),
                    Constanst.KEY_PERFORMANCE_DATE_TIME, performance.getDateTime());
            transaction.update(db.collection(Constanst.KEY_COLLECTION_PERFORMANCES).document(documentId),
                    Constanst.KEY_PERFORMANCE_ARTIST, performance.getArtist());
            transaction.update(db.collection(Constanst.KEY_COLLECTION_PERFORMANCES).document(documentId),
                    Constanst.KEY_PERFORMANCE_SUBSCRIPTION_TYPE, performance.getSubscriptionType());
            return null;
        }).addOnSuccessListener(aVoid -> {
            Toast.makeText(this, "Изменения сохранены", Toast.LENGTH_SHORT).show();
            // Обновляем UI с новыми данными
            loadPerformanceDetails(); // сразу обновляем UI
        }).addOnFailureListener(e -> Log.e("PerformanceDetailActivity", "Ошибка сохранения изменений", e));
    }



    private void deletePerformance() {
        // Сначала ищем документ по заголовку
        db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                .whereEqualTo(Constanst.KEY_PERFORMANCE_TITLE, title)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Получаем ID документа
                            String documentId = document.getId();

                            // Удаляем документ по documentId
                            db.collection(Constanst.KEY_COLLECTION_PERFORMANCES).document(documentId)
                                    .delete()
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(this, "Перформанс удален", Toast.LENGTH_SHORT).show();
                                        Intent resultIntent = new Intent();
                                        resultIntent.putExtra("title", title); // Передаем заголовок удаленного перформанса
                                        Log.d("PerformanceDetailActivity", "Удаляем перформанс: " + title);
                                        setResult(RESULT_OK, resultIntent);
                                        finish();
                                    })
                                    .addOnFailureListener(e -> Log.e("PerformanceDetailActivity", "Ошибка при удалении", e));
                            break; // Выходим из цикла после удаления
                        }
                    } else {
                        Toast.makeText(this, "Документ не найден", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Log.e("PerformanceDetailActivity", "Ошибка при получении документа", e));
    }

    private void loadPerformanceDetails() {
        // Ищем документ в Firestore по заголовку
        db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                .whereEqualTo(Constanst.KEY_PERFORMANCE_TITLE, title)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            // Обновляем внутренние переменные
                            latitude = document.getDouble(Constanst.KEY_PERFORMANCE_LATITUDE);
                            longitude = document.getDouble(Constanst.KEY_PERFORMANCE_LONGITUDE);
                            title = document.getString(Constanst.KEY_PERFORMANCE_TITLE);
                            description = document.getString(Constanst.KEY_PERFORMANCE_DESCRIPTION);
                            artist = document.getString(Constanst.KEY_PERFORMANCE_ARTIST);
                            subscriptionType = document.getString(Constanst.KEY_PERFORMANCE_SUBSCRIPTION_TYPE);

                            // Получаем дату и время как объект Date
                            dateTime = document.getDate(Constanst.KEY_PERFORMANCE_DATE_TIME);


                            break; // После первого совпадения выходим
                        }
                    } else {
                        Toast.makeText(this, "Данные не найдены", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> Log.e("PerformanceDetailActivity", "Ошибка загрузки данных", e));
    }

}