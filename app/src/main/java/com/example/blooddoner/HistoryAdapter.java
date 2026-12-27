package com.example.blooddoner;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom RecyclerView Adapter displaying SQLite donation history records.
 */
public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private final List<DonationHistory> records = new ArrayList<>();

    public void setHistory(List<DonationHistory> newRecords) {
        records.clear();
        if (newRecords != null) {
            records.addAll(newRecords);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new HistoryViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        DonationHistory item = records.get(position);
        holder.tvHospital.setText(item.getHospitalName());
        String unitLabel = item.getUnitsDonated() == 1 ? "1 Unit" : item.getUnitsDonated() + " Units";
        holder.tvMeta.setText(item.getDonorName() + "  •  " + unitLabel + "  •  " + item.getDonationDate());
        holder.tvBlood.setText(item.getBloodGroup());
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {
        final TextView tvHospital, tvMeta, tvBlood;

        HistoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHospital = itemView.findViewById(R.id.tvHistoryHospital);
            tvMeta = itemView.findViewById(R.id.tvHistoryMeta);
            tvBlood = itemView.findViewById(R.id.tvHistoryBlood);
        }
    }
}
