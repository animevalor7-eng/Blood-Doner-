package com.example.blooddoner;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom RecyclerView Adapter displaying SQLite BloodRequest records with PopupMenu actions.
 */
public class BloodRequestAdapter extends RecyclerView.Adapter<BloodRequestAdapter.RequestViewHolder> {

    public interface RequestActionListener {
        void onViewRequest(BloodRequest request);
        void onDeleteRequest(BloodRequest request);
        void onShareRequest(BloodRequest request);
    }

    private final Context context;
    private final RequestActionListener listener;
    private final List<BloodRequest> requests = new ArrayList<>();

    public BloodRequestAdapter(Context context, RequestActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setRequests(List<BloodRequest> newRequests) {
        requests.clear();
        if (newRequests != null) {
            requests.addAll(newRequests);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_blood_request, parent, false);
        return new RequestViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        BloodRequest req = requests.get(position);
        holder.tvBloodBadge.setText(req.getBloodGroup());
        holder.tvHospital.setText(req.getHospitalName());
        holder.tvMeta.setText(req.getUnitsLabel() + "  •  " + req.getCity() + "  •  " + req.getPostedAgo());
        holder.tvPriority.setText(req.getPriority());

        String p = req.getPriority().toUpperCase();
        if (p.equals("CRITICAL")) {
            holder.tvPriority.setBackgroundResource(R.drawable.bg_pill_red_soft);
            holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.brand_red));
        } else if (p.equals("URGENT")) {
            holder.tvPriority.setBackgroundResource(R.drawable.bg_pill_warning);
            holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.status_warning_text));
        } else {
            holder.tvPriority.setBackgroundResource(R.drawable.bg_pill_neutral);
            holder.tvPriority.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        }

        holder.card.setOnClickListener(v -> listener.onViewRequest(req));
        holder.btnMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, v);
            popup.getMenuInflater().inflate(R.menu.menu_card_popup, popup.getMenu());
            MenuItem editItem = popup.getMenu().findItem(R.id.popup_edit);
            if (editItem != null) {
                editItem.setVisible(false);
            }
            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.popup_view) {
                    listener.onViewRequest(req);
                    return true;
                } else if (id == R.id.popup_delete) {
                    listener.onDeleteRequest(req);
                    return true;
                } else if (id == R.id.popup_share) {
                    listener.onShareRequest(req);
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final TextView tvBloodBadge, tvHospital, tvMeta, tvPriority;
        final ImageButton btnMore;

        RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardRequestItem);
            tvBloodBadge = itemView.findViewById(R.id.tvRequestBloodBadge);
            tvHospital = itemView.findViewById(R.id.tvRequestHospital);
            tvMeta = itemView.findViewById(R.id.tvRequestMeta);
            tvPriority = itemView.findViewById(R.id.tvRequestPriority);
            btnMore = itemView.findViewById(R.id.btnRequestMore);
        }
    }
}
