package com.example.blooddoner;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Editorial Dark Emergency Request Details Screen inspired by the UI design language.
 */
public class EmergencyDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_BLOOD_GROUP = "extra_blood_group";
    public static final String EXTRA_HOSPITAL = "extra_hospital";
    public static final String EXTRA_UNITS = "extra_units";
    public static final String EXTRA_POSTED = "extra_posted";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_emergency_details);
        SessionManager.applySystemBarInsets(findViewById(R.id.main));

        // Always use light status/navigation bar icons on this dark editorial screen
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);

        String bloodGroup = getIntent().getStringExtra(EXTRA_BLOOD_GROUP);
        String hospital = getIntent().getStringExtra(EXTRA_HOSPITAL);
        String units = getIntent().getStringExtra(EXTRA_UNITS);
        String posted = getIntent().getStringExtra(EXTRA_POSTED);

        if (TextUtils.isEmpty(bloodGroup)) bloodGroup = "O−";
        if (TextUtils.isEmpty(hospital)) hospital = "Holy Family Hospital, Rawalpindi";
        if (TextUtils.isEmpty(units)) units = "2 Units";
        if (TextUtils.isEmpty(posted)) posted = "8 mins ago";

        TextView tvBloodGroup = findViewById(R.id.tvEmergencyBloodGroup);
        TextView tvSubtitle = findViewById(R.id.tvEmergencySubtitle);
        TextView tvUnits = findViewById(R.id.tvEmergencyUnits);
        TextView tvPosted = findViewById(R.id.tvEmergencyPosted);
        TextView tvLocation = findViewById(R.id.tvEmergencyLocation);

        tvBloodGroup.setText(bloodGroup);
        tvSubtitle.setText(hospital);
        tvUnits.setText(units);
        tvPosted.setText(posted);
        tvLocation.setText(hospital);

        ImageButton btnBack = findViewById(R.id.btnBackEmergency);
        MaterialButton btnPledge = findViewById(R.id.btnPledgeDonate);
        MaterialButton btnShare = findViewById(R.id.btnShareRequest);

        final String shareBlood = bloodGroup;
        final String shareHospital = hospital;
        final String shareUnits = units;

        btnBack.setOnClickListener(v -> finish());
        btnPledge.setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Thank You for Stepping Up")
                        .setMessage(getString(R.string.msg_pledge_recorded)
                                + "\n\nRequest: " + shareBlood + " (" + shareUnits + ") at " + shareHospital)
                        .setPositiveButton("Done", (d, w) ->
                                Toast.makeText(this, "Pledge saved locally", Toast.LENGTH_SHORT).show())
                        .show());

        btnShare.setOnClickListener(v -> {
            String shareText = "URGENT BLOOD REQUEST: " + shareBlood + " (" + shareUnits
                    + ") needed at " + shareHospital
                    + ". Contact: +92 300 555 0194 — Shared via Blood Donor Finder.";
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.setType("text/plain");
            sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
            startActivity(Intent.createChooser(sendIntent, "Share Blood Request"));
        });
    }
}
