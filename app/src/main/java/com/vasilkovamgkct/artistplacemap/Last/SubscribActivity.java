package com.vasilkovamgkct.artistplacemap.Last;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.vasilkovamgkct.artistplacemap.Adapter.SubscribAdapter;
import com.vasilkovamgkct.artistplacemap.Model.Subscrib;
import com.vasilkovamgkct.artistplacemap.R;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;
import com.vasilkovamgkct.artistplacemap.utilities.PreferenceManager;

import java.util.ArrayList;
import java.util.List;

public class SubscribActivity extends AppCompatActivity {

    private RecyclerView artistRecyclerView;
    private SubscribAdapter subscribAdapter;
    private FirebaseFirestore db;
    private List<Subscrib> subscribList;
    private ImageView backButton;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subscrib);

        // Initialize RecyclerView
        artistRecyclerView = findViewById(R.id.artistRecyclerView);
        artistRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        subscribList = new ArrayList<>();
        subscribAdapter = new SubscribAdapter(this, subscribList);
        artistRecyclerView.setAdapter(subscribAdapter);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Load subscription data
        loadSubscriptions();

        // Back button
        backButton = findViewById(R.id.backButton);
        backButton.setOnClickListener(v -> finish());
    }

    private void loadSubscriptions() {
        db.collection(Constanst.KEY_COLLECTION_SUBSCRIPTION)
                .whereEqualTo("userId", getUserId()) // Загружаем подписки для текущего пользователя
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        subscribList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Subscrib newSubscription = document.toObject(Subscrib.class);

                            // Фильтруем подписки, оставляя только с корректным artistId
                            if (newSubscription.getArtistId() != null && !newSubscription.getArtistId().isEmpty()) {
                                subscribList.add(newSubscription);
                            } else {
                                Log.i("SubscribActivity", "Пропущена подписка без artistId: " + document.getId());
                            }
                        }
                        subscribAdapter.notifyDataSetChanged();

                        if (subscribList.isEmpty()) {
                            Toast.makeText(this, "У вас нет подписок с действующими артистами", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Ошибка загрузки подписок: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private String getUserId() {
        // Retrieve the user ID directly from Firestore using the logged-in user's document
        PreferenceManager preferenceManager = new PreferenceManager(this);
        String loggedInUserId = preferenceManager.getString(Constanst.KEY_USER_ID);

        if (loggedInUserId != null && !loggedInUserId.isEmpty()) {
            return loggedInUserId;
        }

        db.collection(Constanst.KEY_COLLECTION_USERS)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String email = preferenceManager.getString(Constanst.KEY_EMAIL);
                            if (email != null && email.equals(document.getString(Constanst.KEY_EMAIL))) {
                                String userId = document.getId(); // Use document ID as userId
                                preferenceManager.putString(Constanst.KEY_USER_ID, userId);
                            }
                        }
                    } else {
                        Toast.makeText(this, "Ошибка получения идентификатора пользователя", Toast.LENGTH_SHORT).show();
                    }
                });

        return preferenceManager.getString(Constanst.KEY_USER_ID); // Return the cached ID
    }
}