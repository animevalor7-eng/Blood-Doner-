package com.example.blooddoner;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.List;

/**
 * Donors tab displaying SQLite donor records with custom RecyclerView Adapter,
 * ContextMenu (long-press), PopupMenu (three-dot icon), and full CRUD dialogs.
 */
public class DonorsFragment extends Fragment implements DonorAdapter.DonorActionListener {

    private static final String[] BLOOD_GROUPS = {"A+", "A−", "B+", "B−", "AB+", "AB−", "O+", "O−"};
    private static final String[] AVAILABILITY_OPTIONS = {"Available", "Busy"};

    private BloodDonorDbHelper dbHelper;
    private DonorAdapter adapter;
    private RecyclerView recyclerView;
    private LinearLayout emptyState;
    private Donor contextTargetDonor;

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
        tvEmptyTitle.setText("No Donors Registered");
        tvEmptySub.setText("Tap the + button below to add a blood donor to SQLite.");

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new DonorAdapter(requireContext(), this);
        recyclerView.setAdapter(adapter);
        registerForContextMenu(recyclerView);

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
        List<Donor> donors = dbHelper.getAllDonors();
        adapter.setDonors(donors);
        boolean empty = donors.isEmpty();
        emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
        if (getActivity() instanceof DashboardActivity) {
            ((DashboardActivity) getActivity()).updateStatsFromDatabase();
        }
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (contextTargetDonor == null) {
            return super.onContextItemSelected(item);
        }
        int id = item.getItemId();
        if (id == R.id.ctx_view_donor) {
            onViewDonor(contextTargetDonor);
            return true;
        } else if (id == R.id.ctx_edit_donor) {
            onEditDonor(contextTargetDonor);
            return true;
        } else if (id == R.id.ctx_delete_donor) {
            onDeleteDonor(contextTargetDonor);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    @Override
    public void onContextMenuTarget(Donor donor) {
        this.contextTargetDonor = donor;
    }

    @Override
    public void onViewDonor(Donor donor) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(donor.getName())
                .setMessage("Blood Group: " + donor.getBloodGroup()
                        + "\nCity: " + donor.getCity()
                        + "\nPhone: " + donor.getPhone()
                        + "\nAvailability: " + donor.getAvailability()
                        + "\n\nRecord ID: #" + donor.getDonorId() + " (SQLite)")
                .setPositiveButton("Edit", (d, w) -> onEditDonor(donor))
                .setNeutralButton("Share", (d, w) -> onShareDonor(donor))
                .setNegativeButton("Close", null)
                .show();
    }

    @Override
    public void onEditDonor(Donor donor) {
        showDonorFormDialog(donor);
    }

    @Override
    public void onDeleteDonor(Donor donor) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Delete Donor?")
                .setMessage("Remove " + donor.getName() + " (" + donor.getBloodGroup() + ") from the local SQLite database?")
                .setPositiveButton("Delete", (d, w) -> {
                    dbHelper.deleteDonor(donor.getDonorId());
                    Toast.makeText(requireContext(), donor.getName() + " deleted", Toast.LENGTH_SHORT).show();
                    refreshData();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onShareDonor(Donor donor) {
        String text = "Blood Donor: " + donor.getName()
                + " | Group: " + donor.getBloodGroup()
                + " | City: " + donor.getCity()
                + " | Phone: " + donor.getPhone()
                + " | Status: " + donor.getAvailability()
                + " — Shared via Blood Donor Finder.";
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(intent, "Share Donor Details"));
    }

    public void showDonorFormDialog(@Nullable Donor existingDonor) {
        View form = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_donor_form, null);
        TextInputEditText etName = form.findViewById(R.id.etDialogDonorName);
        TextInputEditText etCity = form.findViewById(R.id.etDialogDonorCity);
        TextInputEditText etPhone = form.findViewById(R.id.etDialogDonorPhone);
        Spinner spBlood = form.findViewById(R.id.spinnerDialogBloodGroup);
        Spinner spAvail = form.findViewById(R.id.spinnerDialogAvailability);

        spBlood.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, BLOOD_GROUPS));
        spAvail.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, AVAILABILITY_OPTIONS));

        boolean isEdit = existingDonor != null;
        if (isEdit) {
            etName.setText(existingDonor.getName());
            etCity.setText(existingDonor.getCity());
            etPhone.setText(existingDonor.getPhone());
            for (int i = 0; i < BLOOD_GROUPS.length; i++) {
                if (BLOOD_GROUPS[i].equals(existingDonor.getBloodGroup())) {
                    spBlood.setSelection(i);
                    break;
                }
            }
            spAvail.setSelection(existingDonor.isAvailable() ? 0 : 1);
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(isEdit ? "Edit Donor Record" : "Add New Blood Donor")
                .setView(form)
                .setPositiveButton(isEdit ? "Update" : "Save Donor", (dialog, which) -> {
                    String name = etName.getText() == null ? "" : etName.getText().toString().trim();
                    String city = etCity.getText() == null ? "" : etCity.getText().toString().trim();
                    String phone = etPhone.getText() == null ? "" : etPhone.getText().toString().trim();
                    String blood = BLOOD_GROUPS[spBlood.getSelectedItemPosition()];
                    String avail = AVAILABILITY_OPTIONS[spAvail.getSelectedItemPosition()];

                    if (TextUtils.isEmpty(name) || TextUtils.isEmpty(city) || TextUtils.isEmpty(phone)) {
                        Toast.makeText(requireContext(), "Please complete all donor fields", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (isEdit) {
                        existingDonor.setName(name);
                        existingDonor.setCity(city);
                        existingDonor.setPhone(phone);
                        existingDonor.setBloodGroup(blood);
                        existingDonor.setAvailability(avail);
                        dbHelper.updateDonor(existingDonor);
                        Toast.makeText(requireContext(), "Donor updated in SQLite", Toast.LENGTH_SHORT).show();
                    } else {
                        dbHelper.insertDonor(new Donor(name, blood, city, phone, avail));
                        Toast.makeText(requireContext(), "Donor added to SQLite", Toast.LENGTH_SHORT).show();
                    }
                    refreshData();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
