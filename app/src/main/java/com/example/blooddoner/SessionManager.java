package com.example.blooddoner;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.view.View;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

/**
 * Local SharedPreferences-based session and mock authentication manager.
 * Keeps Assignment 2 fully functional offline without requiring a backend server.
 */
public class SessionManager {

    private static final String PREF_NAME = "blood_donor_prefs";
    private static final String KEY_LOGGED_IN = "is_logged_in";
    private static final String KEY_ACTIVE_NAME = "active_name";
    private static final String KEY_ACTIVE_EMAIL = "active_email";
    private static final String KEY_ACTIVE_BLOOD = "active_blood_group";
    private static final String KEY_DARK_MODE = "dark_mode_enabled";

    private static final String PREFIX_USER_NAME = "user_name_";
    private static final String PREFIX_USER_PASS = "user_pass_";
    private static final String PREFIX_USER_BLOOD = "user_blood_";

    public static final String DEMO_NAME = "Areesha Aftab";
    public static final String DEMO_EMAIL = "areesha@blooddonor.app";
    public static final String DEMO_USERNAME = "areesha";
    public static final String DEMO_PASSWORD_DEFAULT = "Blood@123";
    public static final String DEMO_BLOOD_GROUP = "O+";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        ensureDemoAccount();
    }

    private void ensureDemoAccount() {
        String key = DEMO_EMAIL.toLowerCase();
        if (!prefs.contains(PREFIX_USER_PASS + key)) {
            prefs.edit()
                    .putString(PREFIX_USER_NAME + key, DEMO_NAME)
                    .putString(PREFIX_USER_PASS + key, DEMO_PASSWORD_DEFAULT)
                    .putString(PREFIX_USER_BLOOD + key, DEMO_BLOOD_GROUP)
                    .apply();
        }
    }

    public boolean registerUser(String name, String email, String password, String bloodGroup) {
        String normalized = email.trim().toLowerCase();
        if (prefs.contains(PREFIX_USER_PASS + normalized)) {
            return false;
        }
        prefs.edit()
                .putString(PREFIX_USER_NAME + normalized, name.trim())
                .putString(PREFIX_USER_PASS + normalized, password)
                .putString(PREFIX_USER_BLOOD + normalized, bloodGroup)
                .apply();
        return true;
    }

    public boolean authenticate(String emailOrUsername, String password) {
        String normalized = emailOrUsername.trim().toLowerCase();
        if (normalized.equals(DEMO_USERNAME)) {
            normalized = DEMO_EMAIL.toLowerCase();
        }
        String storedPass = prefs.getString(PREFIX_USER_PASS + normalized, null);
        if (storedPass == null || !storedPass.equals(password)) {
            return false;
        }
        String name = prefs.getString(PREFIX_USER_NAME + normalized, DEMO_NAME);
        String blood = prefs.getString(PREFIX_USER_BLOOD + normalized, DEMO_BLOOD_GROUP);
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_ACTIVE_NAME, name)
                .putString(KEY_ACTIVE_EMAIL, normalized)
                .putString(KEY_ACTIVE_BLOOD, blood)
                .apply();
        return true;
    }

    public boolean resetPassword(String email, String newPassword) {
        String normalized = email == null ? "" : email.trim().toLowerCase();
        if (normalized.isEmpty()) {
            normalized = DEMO_EMAIL.toLowerCase();
        }
        if (normalized.equals(DEMO_USERNAME)) {
            normalized = DEMO_EMAIL.toLowerCase();
        }
        prefs.edit()
                .putString(PREFIX_USER_PASS + normalized, newPassword)
                .apply();
        if (!prefs.contains(PREFIX_USER_NAME + normalized)) {
            prefs.edit()
                    .putString(PREFIX_USER_NAME + normalized, capitalizeFromEmail(normalized))
                    .putString(PREFIX_USER_BLOOD + normalized, DEMO_BLOOD_GROUP)
                    .apply();
        }
        return true;
    }

    public void updateActiveBloodGroup(String bloodGroup) {
        String email = getActiveEmail().toLowerCase();
        prefs.edit()
                .putString(KEY_ACTIVE_BLOOD, bloodGroup)
                .putString(PREFIX_USER_BLOOD + email, bloodGroup)
                .apply();
    }

    public String getActiveName() {
        return prefs.getString(KEY_ACTIVE_NAME, DEMO_NAME);
    }

    public String getActiveFirstName() {
        String full = getActiveName().trim();
        int space = full.indexOf(' ');
        return space > 0 ? full.substring(0, space) : full;
    }

    public String getActiveEmail() {
        return prefs.getString(KEY_ACTIVE_EMAIL, DEMO_EMAIL);
    }

    public String getActiveBloodGroup() {
        return prefs.getString(KEY_ACTIVE_BLOOD, DEMO_BLOOD_GROUP);
    }

    public void logout() {
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, false)
                .remove(KEY_ACTIVE_NAME)
                .remove(KEY_ACTIVE_EMAIL)
                .remove(KEY_ACTIVE_BLOOD)
                .apply();
    }

    public boolean isDarkModeEnabled() {
        return prefs.getBoolean(KEY_DARK_MODE, false);
    }

    public void setDarkModeEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
        AppCompatDelegate.setDefaultNightMode(
                enabled ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    public void applySavedTheme() {
        AppCompatDelegate.setDefaultNightMode(
                isDarkModeEnabled() ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    private String capitalizeFromEmail(String email) {
        int at = email.indexOf('@');
        String base = at > 0 ? email.substring(0, at) : email;
        if (base.isEmpty()) return "Donor";
        return Character.toUpperCase(base.charAt(0)) + base.substring(1);
    }

    public static void applySystemBarInsets(View root) {
        if (root.getContext() instanceof Activity) {
            Activity activity = (Activity) root.getContext();
            int uiMode = activity.getResources().getConfiguration().uiMode
                    & Configuration.UI_MODE_NIGHT_MASK;
            boolean isNight = (uiMode == Configuration.UI_MODE_NIGHT_YES);
            WindowInsetsControllerCompat controller =
                    WindowCompat.getInsetsController(activity.getWindow(), activity.getWindow().getDecorView());
            controller.setAppearanceLightStatusBars(!isNight);
            controller.setAppearanceLightNavigationBars(!isNight);
        }
        int baseLeft = root.getPaddingLeft();
        int baseTop = root.getPaddingTop();
        int baseRight = root.getPaddingRight();
        int baseBottom = root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime()
            );
            v.setPadding(
                    baseLeft + bars.left,
                    baseTop + bars.top,
                    baseRight + bars.right,
                    baseBottom + bars.bottom
            );
            return insets;
        });
    }
}
