package com.example.hrapp.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;

import com.example.hrapp.R;
import com.google.android.material.appbar.MaterialToolbar;

public class AccountActivity extends BaseActivity {
    private Switch themeModeSwitch, fontSizeSwitch;

    private MaterialToolbar toolbar;
    private LinearLayout profileLayout;

    private TextView usernameTV, icProfileTV;
    private SharedPreferences userPref, settingPref;
    private static final String PREF_ACCOUNT = "pref_account";
    private static final String KEY_THEME = "theme_mode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        settingPref = getSharedPreferences(PREF_ACCOUNT, MODE_PRIVATE);
        int themeMode = settingPref.getInt(
                KEY_THEME,
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        );
        AppCompatDelegate.setDefaultNightMode(themeMode);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);

        LinearLayout logoutLayout = findViewById(R.id.container6);

        logoutLayout.setOnClickListener(v -> {

            new androidx.appcompat.app.AlertDialog.Builder(AccountActivity.this)
                    .setTitle("Konfirmasi Logout")
                    .setMessage("Yakin ingin logout dari akun?")
                    .setCancelable(false)

                    .setPositiveButton("Ya", (dialog, which) -> {

                        // Hapus login lama
                        SharedPreferences loginPref =
                                getSharedPreferences("login_pref", MODE_PRIVATE);
                        loginPref.edit().clear().apply();

                        SharedPreferences userPref =
                                getSharedPreferences("pref_user", MODE_PRIVATE);
                        userPref.edit().clear().apply();

                        // Optional kalau memang dipakai
                        SharedPreferences accountPref =
                                getSharedPreferences("pref_account", MODE_PRIVATE);
                        accountPref.edit()
                                .putBoolean("is_logged_in", false)
                                .apply();

                        // Pindah ke Login
                        Intent intent = new Intent(AccountActivity.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    })

                    .setNegativeButton("Tidak", (dialog, which) -> {
                        dialog.dismiss();
                    })

                    .show();
        });


        userPref = getSharedPreferences("pref_user", MODE_PRIVATE);

        usernameTV = findViewById(R.id.Username);
        icProfileTV = findViewById(R.id.icProfile);

        settingPref = getSharedPreferences("pref_account", MODE_PRIVATE);
        themeModeSwitch = findViewById(R.id.themeMode);

        // ===== SYNC SWITCH DENGAN KONDISI =====
        int savedMode = settingPref.getInt(KEY_THEME, -1);

        boolean isDark;

        if (savedMode == AppCompatDelegate.MODE_NIGHT_YES) {
            isDark = true;
        } else if (savedMode == AppCompatDelegate.MODE_NIGHT_NO) {
            isDark = false;
        } else {
            // FOLLOW SYSTEM → cek HP
            isDark = isSystemDarkMode();
        }

        themeModeSwitch.setChecked(isDark);

        // ===== SWITCH LISTENER =====
        themeModeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {

            int newMode = isChecked
                    ? AppCompatDelegate.MODE_NIGHT_YES
                    : AppCompatDelegate.MODE_NIGHT_NO;

            settingPref.edit()
                    .putInt(KEY_THEME, newMode)
                    .apply();

            AppCompatDelegate.setDefaultNightMode(newMode);
            recreate(); // apply langsung
        });

        fontSizeSwitch = findViewById(R.id.FontSize);

        // ===== LOAD PREF =====
        fontSizeSwitch.setChecked(userPref.getBoolean("fontsize", false));

        // ===== SWITCH ACCESSIBILITY =====
        fontSizeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            userPref.edit().putBoolean("fontsize", isChecked).apply();
            recreate(); // apply langsung
            Toast.makeText(this,
                    isChecked
                            ? "Mode fontsize diaktifkan"
                            : "Mode fontsize dimatikan",
                    Toast.LENGTH_SHORT).show();
        });

        String username = userPref.getString("username", "User");

        usernameTV.setText(username.isEmpty() ? "Unknown User" : username);
        icProfileTV.setText(username.isEmpty() ? "?" : String.valueOf(username.charAt(0)).toUpperCase());
        setupBottomNav("account");
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(AccountActivity.this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private boolean isSystemDarkMode() {
        int nightModeFlags =
                getResources().getConfiguration().uiMode
                        & Configuration.UI_MODE_NIGHT_MASK;

        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
    }
}
