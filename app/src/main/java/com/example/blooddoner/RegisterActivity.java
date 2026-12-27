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
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/**
 * Registration Screen with input validation, blood group GridLayout selector, and local persistence.
 */
public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirmPassword;
    private TextInputEditText etName, etEmail, etPassword, etConfirmPassword;
    private TextView tvBloodGroupError;
    private TextView[] bloodChips;
    private String selectedBloodGroup = "";
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        session = new SessionManager(this);
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_register);
        SessionManager.applySystemBarInsets(findViewById(R.id.main));

        tilName = findViewById(R.id.tilRegName);
        tilEmail = findViewById(R.id.tilRegEmail);
        tilPassword = findViewById(R.id.tilRegPassword);
        tilConfirmPassword = findViewById(R.id.tilRegConfirmPassword);
        etName = findViewById(R.id.etRegName);
        etEmail = findViewById(R.id.etRegEmail);
        etPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etRegConfirmPassword);
        tvBloodGroupError = findViewById(R.id.tvBloodGroupError);

        bloodChips = new TextView[]{
                findViewById(R.id.chipAPos),
                findViewById(R.id.chipANeg),
                findViewById(R.id.chipBPos),
                findViewById(R.id.chipBNeg),
                findViewById(R.id.chipABPos),
                findViewById(R.id.chipABNeg),
                findViewById(R.id.chipOPos),
                findViewById(R.id.chipONeg)
        };

        for (TextView chip : bloodChips) {
            chip.setOnClickListener(v -> selectBloodChip((TextView) v));
        }

        ImageButton btnBack = findViewById(R.id.btnBackRegister);
        MaterialButton btnRegister = findViewById(R.id.btnRegister);
        TextView tvGoToLogin = findViewById(R.id.tvGoToLogin);

        btnBack.setOnClickListener(v -> finish());
        tvGoToLogin.setOnClickListener(v -> finish());
        btnRegister.setOnClickListener(v -> attemptRegistration());
    }

    private void selectBloodChip(TextView selected) {
        selectedBloodGroup = selected.getText().toString();
        tvBloodGroupError.setVisibility(View.GONE);
        int textPrimary = ContextCompat.getColor(this, R.color.text_primary);
        int white = ContextCompat.getColor(this, R.color.white);
        for (TextView chip : bloodChips) {
            if (chip == selected) {
                chip.setBackgroundResource(R.drawable.bg_blood_chip_selected);
                chip.setTextColor(white);
            } else {
                chip.setBackgroundResource(R.drawable.bg_blood_chip_unselected);
                chip.setTextColor(textPrimary);
            }
        }
    }

    private void attemptRegistration() {
        tilName.setError(null);
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
        tvBloodGroupError.setVisibility(View.GONE);

        String name = etName.getText() == null ? "" : etName.getText().toString().trim();
        String email = etEmail.getText() == null ? "" : etEmail.getText().toString().trim();
        String password = etPassword.getText() == null ? "" : etPassword.getText().toString();
        String confirm = etConfirmPassword.getText() == null ? "" : etConfirmPassword.getText().toString();

        boolean valid = true;
        if (TextUtils.isEmpty(name)) {
            tilName.setError(getString(R.string.err_empty_field));
            valid = false;
        }
        if (TextUtils.isEmpty(email)) {
            tilEmail.setError(getString(R.string.err_empty_field));
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.err_invalid_email));
            valid = false;
        }
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError(getString(R.string.err_empty_field));
            valid = false;
        } else if (password.length() < 6) {
            tilPassword.setError(getString(R.string.err_password_short));
            valid = false;
        }
        if (TextUtils.isEmpty(confirm)) {
            tilConfirmPassword.setError(getString(R.string.err_empty_field));
            valid = false;
        } else if (!password.equals(confirm)) {
            tilConfirmPassword.setError(getString(R.string.err_password_mismatch));
            valid = false;
        }
        if (TextUtils.isEmpty(selectedBloodGroup)) {
            tvBloodGroupError.setVisibility(View.VISIBLE);
            valid = false;
        }

        if (!valid) {
            return;
        }

        boolean created = session.registerUser(name, email, password, selectedBloodGroup);
        if (!created) {
            tilEmail.setError("An account with this email already exists");
            return;
        }

        Toast.makeText(this, R.string.msg_register_success, Toast.LENGTH_LONG).show();
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        intent.putExtra(LoginActivity.EXTRA_PREFILL_EMAIL, email);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
