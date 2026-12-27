package com.example.blooddoner;

import android.content.Context;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuInflater;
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
 * Custom RecyclerView Adapter displaying SQLite Donor records with
 * item click, registered ContextMenu (long-press), and PopupMenu (three-dot icon).
 */
public class DonorAdapter extends RecyclerView.Adapter<DonorAdapter.DonorViewHolder> {

    public interface DonorActionListener {
        void onViewDonor(Donor donor);
        void onEditDonor(Donor donor);
        void onDeleteDonor(Donor donor);
        void onShareDonor(Donor donor);
        void onContextMenuTarget(Donor donor);
    }

    private final Context context;
    private final DonorActionListener listener;
    private final List<Donor> donors = new ArrayList<>();

    public DonorAdapter(Context context, DonorActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setDonors(List<Donor> newDonors) {
        donors.clear();
        if (newDonors != null) {
            donors.addAll(newDonors);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DonorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_donor, parent, false);
        return new DonorViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull DonorViewHolder holder, int position) {
        Donor donor = donors.get(position);
        holder.tvBloodBadge.setText(donor.getBloodGroup());
        holder.tvName.setText(donor.getName());
        holder.tvCity.setText(donor.getCity() + "  •  " + donor.getPhone());
        holder.tvAvailability.setText(donor.getAvailability());

        if (donor.isAvailable()) {
            holder.tvAvailability.setBackgroundResource(R.drawable.bg_pill_success);
            holder.tvAvailability.setTextColor(ContextCompat.getColor(context, R.color.status_success_text));
        } else {
            holder.tvAvailability.setBackgroundResource(R.drawable.bg_pill_neutral);
            holder.tvAvailability.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        }

        holder.card.setOnClickListener(v -> listener.onViewDonor(donor));
        holder.card.setOnLongClickListener(v -> {
            listener.onContextMenuTarget(donor);
            return false; // allow system ContextMenu to open
        });
        holder.card.setOnCreateContextMenuListener((menu, v, menuInfo) -> {
            listener.onContextMenuTarget(donor);
            menu.setHeaderTitle(donor.getName() + " (" + donor.getBloodGroup() + ")");
            new MenuInflater(context).inflate(R.menu.menu_donor_context, menu);
        });

        holder.btnMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, v);
            popup.getMenuInflater().inflate(R.menu.menu_card_popup, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.popup_view) {
                    listener.onViewDonor(donor);
                    return true;
                } else if (id == R.id.popup_edit) {
                    listener.onEditDonor(donor);
                    return true;
                } else if (id == R.id.popup_delete) {
                    listener.onDeleteDonor(donor);
                    return true;
                } else if (id == R.id.popup_share) {
                    listener.onShareDonor(donor);
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return donors.size();
    }

    static class DonorViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final TextView tvBloodBadge, tvName, tvCity, tvAvailability;
        final ImageButton btnMore;

        DonorViewHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.cardDonorItem);
            tvBloodBadge = itemView.findViewById(R.id.tvDonorBloodBadge);
            tvName = itemView.findViewById(R.id.tvDonorName);
            tvCity = itemView.findViewById(R.id.tvDonorCity);
            tvAvailability = itemView.findViewById(R.id.tvDonorAvailability);
            btnMore = itemView.findViewById(R.id.btnDonorMore);
        }
    }
}
