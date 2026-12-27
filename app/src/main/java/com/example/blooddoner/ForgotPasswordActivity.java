package com.example.blooddoner;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Forgot Password Screen with email validation and simulated recovery confirmation.
 */
public class ForgotPasswordActivity extends AppCompatActivity {

    public static final String EXTRA_RECOVERY_EMAIL = "recovery_email";

    private TextInputLayout tilEmail;
    private TextInputEditText etEmail;
    private MaterialCardView cardConfirmation;
    private TextView tvRecoveryMessage;
    private String verifiedEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_forgot_password);
        SessionManager.applySystemBarInsets(findViewById(R.id.main));

        tilEmail = findViewById(R.id.tilForgotEmail);
        etEmail = findViewById(R.id.etForgotEmail);
        cardConfirmation = findViewById(R.id.cardRecoveryConfirmation);
        tvRecoveryMessage = findViewById(R.id.tvRecoveryMessage);

        ImageButton btnBack = findViewById(R.id.btnBackForgot);
        MaterialButton btnSend = findViewById(R.id.btnSendRecovery);
        MaterialButton btnProceed = findViewById(R.id.btnProceedReset);
        TextView tvBackToLogin = findViewById(R.id.tvBackToLoginForgot);

        btnBack.setOnClickListener(v -> finish());
        tvBackToLogin.setOnClickListener(v -> finish());
        btnSend.setOnClickListener(v -> submitRecovery());
        btnProceed.setOnClickListener(v -> {
            Intent intent = new Intent(ForgotPasswordActivity.this, ResetPasswordActivity.class);
            intent.putExtra(EXTRA_RECOVERY_EMAIL, verifiedEmail);
            startActivity(intent);
        });
    }

    private void submitRecovery() {
        tilEmail.setError(null);
        String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError(getString(R.string.err_empty_field));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_invalid_email));
            return;
        }

        verifiedEmail = email;
        tvRecoveryMessage.setText(getString(R.string.msg_recovery_sent_body, verifiedEmail));
        cardConfirmation.setVisibility(View.VISIBLE);
        Toast.makeText(this, "Simulated recovery link sent to " + verifiedEmail, Toast.LENGTH_SHORT).show();
    }
}
