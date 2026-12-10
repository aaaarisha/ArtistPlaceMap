package com.vasilkovamgkct.artistplacemap;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentManager;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.vasilkovamgkct.artistplacemap.Last.SearchActivity;
import com.vasilkovamgkct.artistplacemap.Last.UserActivity;
import com.vasilkovamgkct.artistplacemap.Model.Performance;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;
import com.yandex.mapkit.Animation;
import com.yandex.mapkit.MapKitFactory;
import com.yandex.mapkit.geometry.Point;
import com.yandex.mapkit.map.CameraPosition;
import com.yandex.mapkit.map.MapObject;
import com.yandex.mapkit.map.MapObjectCollection;
import com.yandex.mapkit.map.MapObjectTapListener;
import com.yandex.mapkit.map.PlacemarkMapObject;
import com.yandex.mapkit.mapview.MapView;
import com.yandex.runtime.image.ImageProvider;

import java.util.ArrayList;
import java.util.List;

class mapObjListener implements MapObjectTapListener {
    private FragmentManager mg;
    private List<Performance> performances; // Список объектов Performance

    public mapObjListener(FragmentManager mg, List<Performance> performances) {
        this.mg = mg;
        this.performances = performances;
    }

    @Override
    public boolean onMapObjectTap(@NonNull MapObject mapObject, @NonNull Point point) {
        // Получаем индекс Performance из UserData маркера
        Integer index = (Integer) mapObject.getUserData();
        if (index != null && index >= 0 && index < performances.size()) {
            Performance performance = performances.get(index); // Получаем объект Performance по индексу
            BottomSheetFragment bottomSheetFragment = BottomSheetFragment.newInstance(index);
            bottomSheetFragment.setPerformance(performance); // Передаем Performance в BottomSheet
            bottomSheetFragment.show(mg, bottomSheetFragment.getTag());
        }
        return true;
    }
}

public class MainActivity2 extends AppCompatActivity {

    private MapView mapview;
    private List<PlacemarkMapObject> placemarks = new ArrayList<>();
    private List<Performance> performances = new ArrayList<>(); // Список Performance

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private FusedLocationProviderClient fusedLocationClient;
    private mapObjListener nobjl;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);


        setContentView(R.layout.activity_main2);
        mapview = findViewById(R.id.mapview);

        // Инициализация меню навигации
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigation);
        bottomNavigationView.setSelectedItemId(R.id.bottom_home);
        bottomNavigationView.findViewById(R.id.bottom_profile).setOnClickListener(v -> navigateToActivity(UserActivity.class));
        bottomNavigationView.findViewById(R.id.bottom_search).setOnClickListener(v -> navigateToActivity(SearchActivity.class));
        bottomNavigationView.findViewById(R.id.bottom_home).setOnClickListener(v -> navigateToActivity(MainActivity2.class));

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getLocation();
        }

        initMap();

        // Обработка данных, если они пришли из другой Activity
        handleIncomingIntent(getIntent());

        // Инициализация listener и передача данных Performance
        nobjl = new mapObjListener(getSupportFragmentManager(), performances);
    }

    private void handleIncomingIntent(Intent intent) {
        if (intent != null) {
            double latitude = intent.getDoubleExtra("latitude", 0.0);
            double longitude = intent.getDoubleExtra("longitude", 0.0);
            if (latitude != 0.0 && longitude != 0.0) {
                addMarkerToMap(latitude, longitude);
            }
        }
    }

    private void navigateToActivity(Class<?> targetActivity) {
        Intent intent = new Intent(getApplicationContext(), targetActivity);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private void initMap() {
        mapview.getMap().move(new CameraPosition(new Point(53.9000, 27.5592), 11.0f, 0.0f, 0.0f), new Animation(Animation.Type.SMOOTH, 0), null);
        mapview.getMap().addCameraListener((map, cameraPosition, reason, payload) -> updateMarkerVisibility(cameraPosition.getZoom()));
    }

    private void addMarkerToMap(double latitude, double longitude) {
        MapObjectCollection mapObjects = mapview.getMap().getMapObjects();
        PlacemarkMapObject placemark = mapObjects.addPlacemark(new Point(latitude, longitude));
        placemark.setIcon(ImageProvider.fromResource(this, R.drawable.artist_marker_25));
        placemark.setUserData(placemarks.size()); // Устанавливаем индекс маркера как UserData
        placemark.addTapListener(nobjl);
        placemarks.add(placemark);
    }

    private void getLocation() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
                if (location != null) {
                    mapview.getMap().move(new CameraPosition(new Point(location.getLatitude(), location.getLongitude()), 14.0f, 0.0f, 0.0f), new Animation(Animation.Type.SMOOTH, 0), null);
                }
            });
        }
    }

    private void updateMarkerVisibility(float zoom) {
        for (PlacemarkMapObject placemark : placemarks) {
            placemark.setVisible(zoom >= 10);
        }
    }

    private void loadMarkersOnMap(List<Performance> performanceList) {
        placemarks.clear();
        performances.clear();
        performances.addAll(performanceList); // Обновляем список performances для nobjl

        for (int i = 0; i < performances.size(); i++) {
            Performance performance = performances.get(i);
            MapObjectCollection mapObjects = mapview.getMap().getMapObjects();
            PlacemarkMapObject placemark = mapObjects.addPlacemark(new Point(performance.getLatitude(), performance.getLongitude()));
            placemark.setIcon(ImageProvider.fromResource(this, R.drawable.artist_marker_25));
            placemark.setUserData(i); // Устанавливаем индекс Performance как UserData
            placemark.addTapListener(nobjl);
            placemarks.add(placemark);
        }
    }

    private void getMarkersFromFirestore() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection(Constanst.KEY_COLLECTION_PERFORMANCES)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<Performance> performanceList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Performance performance = document.toObject(Performance.class);
                            performanceList.add(performance);
                        }
                        loadMarkersOnMap(performanceList); // Загружаем маркеры на карте
                    } else {
                        Log.w("Firestore", "Ошибка при получении документов.", task.getException());
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getLocation();
        }
    }
    public void removeMarker(String title) {
        for (int i = 0; i < placemarks.size(); i++) {
            PlacemarkMapObject placemark = placemarks.get(i);
            // Если title совпадает, удаляем маркер
            if (performances.get(i).getTitle().equals(title)) {
                // Удаляем маркер с карты, используя метод, который поддерживается библиотекой
                placemark.setVisible(false);

                // Удаляем из списков
                placemarks.remove(i);
                performances.remove(i);
                break; // Выходим из цикла после удаления
            }
        }
    }

    @Override
    protected void onStop() {
        mapview.onStop();
        MapKitFactory.getInstance().onStop();
        super.onStop();
    }

    @Override
    protected void onStart() {
        super.onStart();
        MapKitFactory.getInstance().onStart();
        mapview.onStart();
        getMarkersFromFirestore(); // Обновляем маркеры при старте
    }
}
