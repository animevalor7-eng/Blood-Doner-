package com.example.blooddoner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;

/**
 * Profile Screen showing user details, blood group update, live light/dark theme toggle, and logout.
 */
public class ProfileActivity extends AppCompatActivity {

    private SessionManager session;
    private TextView tvBloodPill, tvBloodGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        session = new SessionManager(this);
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_profile);
        SessionManager.applySystemBarInsets(findViewById(R.id.main));

        String fullName = session.getActiveName();
        String email = session.getActiveEmail();
        String bloodGroup = session.getActiveBloodGroup();

        TextView tvInitials = findViewById(R.id.tvProfileInitials);
        TextView tvHeaderName = findViewById(R.id.tvProfileHeaderName);
        TextView tvHeaderEmail = findViewById(R.id.tvProfileHeaderEmail);
        TextView tvName = findViewById(R.id.tvProfileName);
        TextView tvEmail = findViewById(R.id.tvProfileEmail);
        tvBloodPill = findViewById(R.id.tvProfileBloodPill);
        tvBloodGroup = findViewById(R.id.tvProfileBloodGroup);

        tvInitials.setText(extractInitials(fullName));
        tvHeaderName.setText(fullName);
        tvHeaderEmail.setText(email);
        tvName.setText(fullName);
        tvEmail.setText(email);
        updateBloodGroupViews(bloodGroup);

        ImageButton btnBack = findViewById(R.id.btnBackProfile);
        TextView tvChangeBlood = findViewById(R.id.tvChangeBloodGroup);
        MaterialSwitch switchDark = findViewById(R.id.switchDarkMode);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        btnBack.setOnClickListener(v -> finish());
        tvChangeBlood.setOnClickListener(v -> showBloodGroupPicker());

        switchDark.setChecked(session.isDarkModeEnabled());
        switchDark.setOnCheckedChangeListener((buttonView, isChecked) ->
                session.setDarkModeEnabled(isChecked));

        btnLogout.setOnClickListener(v -> {
            session.logout();
            Toast.makeText(this, R.string.msg_logout_success, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void updateBloodGroupViews(String bloodGroup) {
        String display = (bloodGroup == null || bloodGroup.isEmpty())
                ? getString(R.string.profile_not_set) : bloodGroup;
        tvBloodPill.setText("Blood Group: " + display);
        tvBloodGroup.setText(display);
    }

    private void showBloodGroupPicker() {
        final String[] bloodTypes = {"A+", "A−", "B+", "B−", "AB+", "AB−", "O+", "O−"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Update Blood Group")
                .setItems(bloodTypes, (dialog, which) -> {
                    String selected = bloodTypes[which];
                    session.updateActiveBloodGroup(selected);
                    updateBloodGroupViews(selected);
                    Toast.makeText(this, "Blood group updated to " + selected, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String extractInitials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "BD";
        }
        String[] parts = name.trim().split("\\s+");
        String first = parts[0].substring(0, 1).toUpperCase();
        String second = parts.length > 1 ? parts[parts.length - 1].substring(0, 1).toUpperCase() : "";
        return first + second;
    }
}
