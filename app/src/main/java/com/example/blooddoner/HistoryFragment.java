package com.example.blooddoner;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Donation History tab displaying past donation records from SQLite.
 */
public class HistoryFragment extends Fragment {

    private BloodDonorDbHelper dbHelper;
    private HistoryAdapter adapter;
    private RecyclerView recyclerView;
    private LinearLayout emptyState;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_list_tab, container, false);
        dbHelper = BloodDonorDbHelper.getInstance(requireContext());

        recyclerView = view.findViewById(R.id.recyclerTabList);
        emptyState = view.findViewById(R.id.layoutEmptyState);
        TextView tvEmptyTitle = view.findViewById(R.id.tvEmptyTitle);
        TextView tvEmptySub = view.findViewById(R.id.tvEmptySubtitle);
        tvEmptyTitle.setText("No Donation History Yet");
        tvEmptySub.setText("Completed blood donations will appear here.");

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new HistoryAdapter();
        recyclerView.setAdapter(adapter);

        refreshData();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    public void refreshData() {
        if (dbHelper == null || adapter == null) return;
        List<DonationHistory> records = dbHelper.getAllHistory();
        adapter.setHistory(records);
        boolean empty = records.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}
