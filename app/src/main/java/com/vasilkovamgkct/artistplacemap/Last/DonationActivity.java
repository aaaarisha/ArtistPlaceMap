package com.vasilkovamgkct.artistplacemap.Last;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vasilkovamgkct.artistplacemap.Adapter.DonationAdapter;
import com.vasilkovamgkct.artistplacemap.Model.Donation;
import com.vasilkovamgkct.artistplacemap.R;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;

import java.util.ArrayList;
import java.util.List;

public class DonationActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private DonationAdapter donationAdapter;
    private List<Donation> donationList;
    private FirebaseFirestore db;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donation);
        ImageView backButton = findViewById(R.id.backButton);  // Найдите вашу кнопку по ID
        backButton.setOnClickListener(v -> finish());
        recyclerView = findViewById(R.id.recyclerViewDonation); // Add RecyclerView in your XML
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        currentUserId = getIntent().getStringExtra(Constanst.KEY_USER_ID);
        donationList = new ArrayList<>();
        db = FirebaseFirestore.getInstance();

        donationAdapter = new DonationAdapter(this, donationList);
        recyclerView.setAdapter(donationAdapter);

        fetchDonations();
    }

    private void fetchDonations() {
        db.collection("donations")
                .whereEqualTo("from", currentUserId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (DocumentSnapshot document : task.getResult()) {
                            // Manually retrieve data if the document isn't automatically mapped
                            String from = document.getString("from");
                            String to = document.getString("to");
                            double amount = document.getDouble("amount");
                            String rewardTitle = document.getString("rewardTitle");
                            String date = document.getString("date");

                            // If any field is missing, handle it by setting default values
                            if (from == null) from = "Неизвестный отправитель";
                            if (to == null) to = "Неизвестный получатель";
                            if (rewardTitle == null) rewardTitle = "Без награды";
                            if (date == null) date = "Не указана дата";

                            // Create a new Donation object with the retrieved data
                            Donation donation = new Donation(from, to, amount, rewardTitle, date);

                            // Add the donation to the list
                            donationList.add(donation);
                        }
                        donationAdapter.notifyDataSetChanged(); // Notify adapter that data is updated
                    } else {
                        Toast.makeText(DonationActivity.this, "Failed to load donations", Toast.LENGTH_SHORT).show();
                    }
                });
    }

}
