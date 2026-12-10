package com.vasilkovamgkct.artistplacemap.Adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.vasilkovamgkct.artistplacemap.Model.Donation;
import com.vasilkovamgkct.artistplacemap.R;
import com.vasilkovamgkct.artistplacemap.utilities.Constanst;

import java.util.List;

public class DonationAdapter extends RecyclerView.Adapter<DonationAdapter.DonationViewHolder> {

    private final Context context;
    private final List<Donation> donationList;
    private final FirebaseFirestore db;

    public DonationAdapter(Context context, List<Donation> donationList) {
        this.context = context;
        this.donationList = donationList;
        this.db = FirebaseFirestore.getInstance();
    }

    @NonNull
    @Override
    public DonationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_donation, parent, false);
        return new DonationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DonationViewHolder holder, int position) {
        Donation donation = donationList.get(position);

        // Установка даты
        if (donation.getDate() != null && !donation.getDate().isEmpty()) {
            holder.donationDate.setText(donation.getDate());
        } else {
            holder.donationDate.setText("Дата не указана");
        }

        // Получение имени отправителя из KEY_COLLECTION_USERS
        db.collection(Constanst.KEY_COLLECTION_USERS)
                .document(donation.getFrom())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        holder.fromName.setText(documentSnapshot.getString(Constanst.KEY_NAME));
                    } else {
                        holder.fromName.setText("Неизвестный отправитель");
                    }
                });

        // Получение имени получателя из KEY_COLLECTION_ARTISTS
        db.collection(Constanst.KEY_COLLECTION_ARTISTS)
                .document(donation.getTo())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        holder.toName.setText(documentSnapshot.getString(Constanst.KEY_ARTIST_NAME));
                    } else {
                        holder.toName.setText("Неизвестный получатель");
                    }
                });

        // Установка суммы доната с префиксами
        holder.donationAmount.setText("- " + donation.getAmount() + " BYN");
        holder.receivedAmount.setText("+ " + donation.getAmount() + " BYN");

        // Установка названия награды и изображения
        String rewardTitle = getRewardTitle(donation.getAmount(), holder.fromName.getText().toString());
        holder.rewardTitle.setText(rewardTitle);
        holder.rewardImage.setImageResource(getRewardImageResource(rewardTitle));
    }


    @Override
    public int getItemCount() {
        return donationList.size();
    }

    public static class DonationViewHolder extends RecyclerView.ViewHolder {
        TextView fromName, toName, rewardTitle, donationDate, donationAmount, receivedAmount;
        ImageView rewardImage;

        public DonationViewHolder(@NonNull View itemView) {
            super(itemView);
            fromName = itemView.findViewById(R.id.fromName);
            toName = itemView.findViewById(R.id.toName);
            rewardTitle = itemView.findViewById(R.id.rewardTitle);
            rewardImage = itemView.findViewById(R.id.rewardImage);
            donationDate = itemView.findViewById(R.id.donationDate); // Поле для даты
            donationAmount = itemView.findViewById(R.id.donationAmount); // Поле для отправленной суммы
            receivedAmount = itemView.findViewById(R.id.receivedAmount); // Поле для полученной суммы
        }
    }


    private String getRewardTitle(double amount, String from) {
        if (from.equals("Аноним")) {
            return "Тайный поклонник";
        } else if (amount <= 100) {
            return "Друг проекта";
        } else if (amount <= 300) {
            return "Поддержал музыканта";
        } else if (amount <= 500) {
            return "Щедрый друг";
        } else if (amount <= 1000) {
            return "Настоящий фанат";
        } else if (amount <= 5000) {
            return "Меценат";
        } else {
            return "Супермеценат";
        }
    }

    private int getRewardImageResource(String rewardTitle) {
        switch (rewardTitle) {
            case "Первый шаг":
                return R.drawable.step;
            case "Постоянный друг":
                return R.drawable.presentation;
            case "Марафонец":
                return R.drawable.champ;
            case "Тайный поклонник":
                return R.drawable.fans;
            case "Друг проекта":
                return R.drawable.friend;
            case "Поддержал музыканта":
                return R.drawable.musician;
            case "Щедрый друг":
                return R.drawable.charity;
            case "Настоящий фанат":
                return R.drawable.true_fan;
            case "Меценат":
                return R.drawable.star_champ;
            case "Супермеценат":
                return R.drawable.money;
            default:
                return R.drawable.ic_launcher_background;
        }
    }
}
