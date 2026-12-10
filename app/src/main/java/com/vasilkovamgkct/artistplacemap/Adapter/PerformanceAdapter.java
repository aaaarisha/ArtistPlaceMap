package com.vasilkovamgkct.artistplacemap.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.vasilkovamgkct.artistplacemap.Model.Performance;
import com.vasilkovamgkct.artistplacemap.R;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class PerformanceAdapter extends RecyclerView.Adapter<PerformanceAdapter.PerformanceViewHolder> {
    private List<Performance> performanceList;
    private OnItemClickListener listener;

    public PerformanceAdapter(List<Performance> performanceList, OnItemClickListener listener) {
        this.performanceList = performanceList;
        this.listener = listener;
    }

    public interface OnItemClickListener {
        void onItemClick(Performance performance);
    }

    // Method to update the list with new performances
    public void addPerformance(List<Performance> newPerformances) {
        this.performanceList.addAll(newPerformances);
        notifyDataSetChanged();
    }

    // Method to remove a performance from the list
    public void removePerformance(int position) {
        performanceList.remove(position);
        notifyItemRemoved(position);
    }

    @NonNull
    @Override
    public PerformanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.performance_item, parent, false);
        return new PerformanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PerformanceViewHolder holder, int position) {
        Performance performance = performanceList.get(position);
        holder.bind(performance);
    }

    @Override
    public int getItemCount() {
        return performanceList.size();
    }

    class PerformanceViewHolder extends RecyclerView.ViewHolder {
        TextView titleTextView, descriptionTextView, dateTimeTextView;

        public PerformanceViewHolder(@NonNull View itemView) {
            super(itemView);
            titleTextView = itemView.findViewById(R.id.performanceTitle);
            descriptionTextView = itemView.findViewById(R.id.performanceDescription);
            dateTimeTextView = itemView.findViewById(R.id.performanceDateTime);
        }

        public void bind(Performance performance) {
            titleTextView.setText(performance.getTitle());
            descriptionTextView.setText(performance.getDescription());
            dateTimeTextView.setText(new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(performance.getDateTime()));

            // Handle click event
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(performance);
                }
            });
        }
    }
}
