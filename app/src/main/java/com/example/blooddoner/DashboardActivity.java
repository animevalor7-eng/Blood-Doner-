package com.example.blooddoner;

import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.view.WindowCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Main Dashboard featuring emergency request hero card, statistics GridLayout,
 * urgent requests list, and all 5 dashboard modules.
 */
public class DashboardActivity extends AppCompatActivity {

    private SessionManager session;
    private TextView tvGreeting;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        session = new SessionManager(this);
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_dashboard);
        SessionManager.applySystemBarInsets(findViewById(R.id.main));

        tvGreeting = findViewById(R.id.tvDashGreeting);
        updateGreeting();

        FrameLayout btnNotifications = findViewById(R.id.btnNotifications);
        FrameLayout btnProfileIcon = findViewById(R.id.btnProfileIcon);
        ConstraintLayout cardEmergencyHero = findViewById(R.id.cardEmergencyHero);
        MaterialButton btnViewEmergency = findViewById(R.id.btnViewEmergency);
        TextView tvSeeAll = findViewById(R.id.tvSeeAllRequests);
        MaterialCardView cardUrgentOne = findViewById(R.id.cardUrgentOne);
        MaterialCardView cardUrgentTwo = findViewById(R.id.cardUrgentTwo);

        MaterialCardView modFindDonors = findViewById(R.id.modFindDonors);
        MaterialCardView modBloodRequests = findViewById(R.id.modBloodRequests);
        MaterialCardView modBecomeDonor = findViewById(R.id.modBecomeDonor);
        MaterialCardView modDonationHistory = findViewById(R.id.modDonationHistory);
        MaterialCardView modMyProfile = findViewById(R.id.modMyProfile);

        btnNotifications.setOnClickListener(v -> showNotificationsDialog());
        btnProfileIcon.setOnClickListener(v -> openProfile());
        modMyProfile.setOnClickListener(v -> openProfile());

        Runnable openPrimaryEmergency = () -> openEmergencyDetails(
                "O−",
                "Holy Family Hospital, Rawalpindi",
                "2 Units",
                "8 mins ago"
        );
        cardEmergencyHero.setOnClickListener(v -> openPrimaryEmergency.run());
        btnViewEmergency.setOnClickListener(v -> openPrimaryEmergency.run());
        tvSeeAll.setOnClickListener(v -> openPrimaryEmergency.run());
        modBloodRequests.setOnClickListener(v -> openPrimaryEmergency.run());

        cardUrgentOne.setOnClickListener(v -> openEmergencyDetails(
                "B+",
                "Benazir Bhutto Hospital, Rawalpindi",
                "1 Unit",
                "12 mins ago"
        ));
        cardUrgentTwo.setOnClickListener(v -> openEmergencyDetails(
                "A−",
                "PIMS Hospital, Islamabad",
                "3 Units",
                "28 mins ago"
        ));

        modFindDonors.setOnClickListener(v -> showFindDonorsDialog());
        modBecomeDonor.setOnClickListener(v -> showBecomeDonorDialog());
        modDonationHistory.setOnClickListener(v -> showDonationHistoryDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateGreeting();
    }

    private void updateGreeting() {
        tvGreeting.setText(getString(R.string.greeting_format, session.getActiveFirstName()));
    }

    private void openProfile() {
        startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
    }

    private void openEmergencyDetails(String bloodGroup, String hospital, String units, String posted) {
        Intent intent = new Intent(DashboardActivity.this, EmergencyDetailsActivity.class);
        intent.putExtra(EmergencyDetailsActivity.EXTRA_BLOOD_GROUP, bloodGroup);
        intent.putExtra(EmergencyDetailsActivity.EXTRA_HOSPITAL, hospital);
        intent.putExtra(EmergencyDetailsActivity.EXTRA_UNITS, units);
        intent.putExtra(EmergencyDetailsActivity.EXTRA_POSTED, posted);
        startActivity(intent);
    }

    private void showNotificationsDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Recent Blood Alerts")
                .setMessage("• O− Critical — Holy Family Hospital (8 mins ago)\n\n"
                        + "• B+ Urgent — Benazir Bhutto Hospital (12 mins ago)\n\n"
                        + "• A− Needed — PIMS Hospital, Islamabad (28 mins ago)")
                .setPositiveButton("View Critical Alert", (d, w) -> openEmergencyDetails(
                        "O−", "Holy Family Hospital, Rawalpindi", "2 Units", "8 mins ago"))
                .setNegativeButton("Close", null)
                .show();
    }

    private void showFindDonorsDialog() {
        final String[] bloodTypes = {"A+", "A−", "B+", "B−", "AB+", "AB−", "O+", "O−"};
        new MaterialAlertDialogBuilder(this)
                .setTitle("Find Donors by Blood Group")
                .setItems(bloodTypes, (dialog, which) -> {
                    String selected = bloodTypes[which];
                    new MaterialAlertDialogBuilder(this)
                            .setTitle(selected + " Donors Nearby (Demo)")
                            .setMessage("• Hamza Malik — Rawalpindi (Available)\n"
                                    + "• Sana Tariq — Islamabad (Available)\n"
                                    + "• Bilal Ahmed — Rawalpindi (Available)\n\n"
                                    + "Note: Full MySQL donor directory will connect in the next milestone.")
                            .setPositiveButton("OK", null)
                            .show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showBecomeDonorDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Become a Volunteer Donor")
                .setMessage("Your profile (" + session.getActiveName()
                        + ", Blood Group: " + session.getActiveBloodGroup()
                        + ") is marked available to donate.\n\n"
                        + "Update your blood group anytime from My Profile.")
                .setPositiveButton("Open Profile", (d, w) -> openProfile())
                .setNegativeButton("Done", (d, w) ->
                        Toast.makeText(this, "Thank you for volunteering!", Toast.LENGTH_SHORT).show())
                .show();
    }

    private void showDonationHistoryDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Donation History")
                .setMessage("Sample Records for " + session.getActiveFirstName() + ":\n\n"
                        + "• 14 Sep 2026 — Holy Family Hospital (" + session.getActiveBloodGroup() + ", 1 Unit)\n"
                        + "• 02 May 2026 — Shifa International (" + session.getActiveBloodGroup() + ", 1 Unit)\n\n"
                        + "Total impact: Up to 6 lives helped.")
                .setPositiveButton("Close", null)
                .show();
    }
}
