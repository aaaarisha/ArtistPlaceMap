package com.vasilkovamgkct.artistplacemap.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.vasilkovamgkct.artistplacemap.Model.Performance;
import com.vasilkovamgkct.artistplacemap.R;

import java.util.List;

public class ArtistPerformanceAdapter extends RecyclerView.Adapter<ArtistPerformanceAdapter.ViewHolder> {

    private List<Performance> performances;

    public ArtistPerformanceAdapter(List<Performance> performances) {
        this.performances = performances;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_artist, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Performance performance = performances.get(position);
        holder.artistNameTextView.setText(performance.getArtist());
        holder.performanceTitleTextView.setText(performance.getTitle());
    }

    @Override
    public int getItemCount() {
        return performances.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView artistNameTextView;
        TextView performanceTitleTextView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            artistNameTextView = itemView.findViewById(R.id.artistNameTextView);
            performanceTitleTextView = itemView.findViewById(R.id.performanceNameTextView);
        }
    }
}