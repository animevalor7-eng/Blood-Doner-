package com.example.blooddoner;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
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
 * Reset Password Screen validating matching passwords and updating local credentials.
 */
public class ResetPasswordActivity extends AppCompatActivity {

    private TextInputLayout tilNewPass, tilConfirmPass;
    private TextInputEditText etNewPass, etConfirmPass;
    private MaterialCardView cardSuccess;
    private SessionManager session;
    private String recoveryEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        session = new SessionManager(this);
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_reset_password);
        SessionManager.applySystemBarInsets(findViewById(R.id.main));

        recoveryEmail = getIntent().getStringExtra(ForgotPasswordActivity.EXTRA_RECOVERY_EMAIL);
        if (TextUtils.isEmpty(recoveryEmail)) {
            recoveryEmail = SessionManager.DEMO_EMAIL;
        }

        TextView tvSubtitle = findViewById(R.id.tvResetSubtitle);
        tvSubtitle.setText("Create a strong new password for " + recoveryEmail + ".");

        tilNewPass = findViewById(R.id.tilNewPassword);
        tilConfirmPass = findViewById(R.id.tilConfirmNewPassword);
        etNewPass = findViewById(R.id.etNewPassword);
        etConfirmPass = findViewById(R.id.etConfirmNewPassword);
        cardSuccess = findViewById(R.id.cardResetSuccess);

        ImageButton btnBack = findViewById(R.id.btnBackReset);
        MaterialButton btnReset = findViewById(R.id.btnResetPassword);
        MaterialButton btnBackToLogin = findViewById(R.id.btnBackToLoginAfterReset);

        btnBack.setOnClickListener(v -> finish());
        btnReset.setOnClickListener(v -> attemptPasswordReset());
        btnBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(ResetPasswordActivity.this, LoginActivity.class);
            intent.putExtra(LoginActivity.EXTRA_PREFILL_EMAIL, recoveryEmail);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void attemptPasswordReset() {
        tilNewPass.setError(null);
        tilConfirmPass.setError(null);

        String newPass = etNewPass.getText() == null ? "" : etNewPass.getText().toString();
        String confirmPass = etConfirmPass.getText() == null ? "" : etConfirmPass.getText().toString();

        boolean valid = true;
        if (TextUtils.isEmpty(newPass)) {
            tilNewPass.setError(getString(R.string.err_empty_field));
            valid = false;
        } else if (newPass.length() < 6) {
            tilNewPass.setError(getString(R.string.err_password_short));
            valid = false;
        }
        if (TextUtils.isEmpty(confirmPass)) {
            tilConfirmPass.setError(getString(R.string.err_empty_field));
            valid = false;
        } else if (!newPass.equals(confirmPass)) {
            tilConfirmPass.setError(getString(R.string.err_password_mismatch));
            valid = false;
        }

        if (!valid) {
            return;
        }

        session.resetPassword(recoveryEmail, newPass);
        cardSuccess.setVisibility(View.VISIBLE);
        Toast.makeText(this, R.string.msg_reset_success_title, Toast.LENGTH_SHORT).show();
    }
}
