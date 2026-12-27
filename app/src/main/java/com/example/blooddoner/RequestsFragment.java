package com.example.blooddoner;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

/**
 * Blood Requests tab displaying SQLite request records via BloodRequestAdapter.
 */
public class RequestsFragment extends Fragment implements BloodRequestAdapter.RequestActionListener {

    private BloodDonorDbHelper dbHelper;
    private BloodRequestAdapter adapter;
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
        tvEmptyTitle.setText("No Active Requests");
        tvEmptySub.setText("There are no pending hospital blood requests at this moment.");

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new BloodRequestAdapter(requireContext(), this);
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
        List<BloodRequest> list = dbHelper.getAllBloodRequests();
        adapter.setRequests(list);
        boolean empty = list.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).updateStatsFromDatabase();
        }
    }

    @Override
    public void onViewRequest(BloodRequest request) {
        Intent intent = new Intent(requireContext(), EmergencyDetailsActivity.class);
        intent.putExtra(EmergencyDetailsActivity.EXTRA_BLOOD_GROUP, request.getBloodGroup());
        intent.putExtra(EmergencyDetailsActivity.EXTRA_HOSPITAL, request.getHospitalName() + ", " + request.getCity());
        intent.putExtra(EmergencyDetailsActivity.EXTRA_UNITS, request.getUnitsLabel());
        intent.putExtra(EmergencyDetailsActivity.EXTRA_POSTED, request.getPostedAgo());
        startActivity(intent);
    }

    @Override
    public void onDeleteRequest(BloodRequest request) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Remove Blood Request?")
                .setMessage("Delete the " + request.getBloodGroup() + " request from " + request.getHospitalName() + "?")
                .setPositiveButton("Delete", (d, w) -> {
                    dbHelper.deleteBloodRequest(request.getRequestId());
                    Toast.makeText(requireContext(), "Request removed", Toast.LENGTH_SHORT).show();
                    refreshData();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onShareRequest(BloodRequest request) {
        String text = request.getPriority() + " BLOOD REQUEST: " + request.getBloodGroup()
                + " (" + request.getUnitsLabel() + ") needed at "
                + request.getHospitalName() + ", " + request.getCity()
                + " — Shared via Blood Donor Finder.";
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(intent, "Share Blood Request"));
    }
}
