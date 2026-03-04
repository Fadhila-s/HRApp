package com.example.hrapp.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.hrapp.R;

public class BaseActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstance) {
        SharedPreferences pref = getSharedPreferences("pref_account", MODE_PRIVATE);

        int themeMode = pref.getInt(
                "theme_mode",
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        );

        AppCompatDelegate.setDefaultNightMode(themeMode);
        super.onCreate(savedInstance);
    }

    @Override
    public void setContentView(int layoutResID) {
        super.setContentView(layoutResID);

        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(android.R.id.content),
                (v, insets) -> {

                    Insets systemBars =
                            insets.getInsets(WindowInsetsCompat.Type.systemBars());

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                });
    }

    @Override
    protected void attachBaseContext(Context newBase) {

        SharedPreferences pref =
                newBase.getSharedPreferences("pref_user", MODE_PRIVATE);

        boolean accessibilityOn =
                pref.getBoolean("fontsize", false);

        Configuration config = new Configuration(newBase.getResources().getConfiguration());

        if (accessibilityOn) {
            config.fontScale = 1.2f; // BESAR
        } else {
            config.fontScale = 0.9f; // NORMAL
        }

        super.attachBaseContext(newBase.createConfigurationContext(config));
    }

    protected void setupBottomNav(String activeMenu) {
        LinearLayout navHome = findViewById(R.id.navHome);
        LinearLayout navNotifikasi = findViewById(R.id.navNotifikasi);
        LinearLayout navAccount = findViewById(R.id.navAccount);

        ImageView icHome = findViewById(R.id.icHome);
        ImageView icNotifikasi = findViewById(R.id.icNotifikasi);
        ImageView icAccount = findViewById(R.id.icAccount);

        TextView txtHome = findViewById(R.id.txtHome);
        TextView txtNotifikasi = findViewById(R.id.txtNotifikasi);
        TextView txtAccount = findViewById(R.id.txtAccount);

        resetNavColor(icHome, icNotifikasi, icAccount,
                txtHome, txtNotifikasi, txtAccount);

        switch (activeMenu) {
            case "home":
                setActive(icHome, txtHome);
                break;
            case "notifikasi":
                setActive(icNotifikasi, txtNotifikasi);
                break;
            case "account":
                setActive(icAccount, txtAccount);
                break;
        }

        navHome.setOnClickListener(v -> {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        });

        navNotifikasi.setOnClickListener(v -> {
            startActivity(new Intent(this, NotifikasiActivity.class));
            finish();
        });

        navAccount.setOnClickListener(v -> {
            startActivity(new Intent(this, AccountActivity.class));
            finish();
        });
    }

    private void resetNavColor(ImageView icHome, ImageView icNotifikasi, ImageView icAccount,
                               TextView txtHome, TextView txtNotifikasi, TextView txtAccount) {
        int normal = getColor(R.color.text);

        icHome.setColorFilter(normal);
        icNotifikasi.setColorFilter(normal);
        icAccount.setColorFilter(normal);

        txtHome.setTextColor(normal);
        txtNotifikasi.setTextColor(normal);
        txtAccount.setTextColor(normal);
    }

    private void setActive(ImageView ic, TextView txt) {
        int active = getColor(R.color.primaryBlue);

        ic.setColorFilter(active);
        txt.setTextColor(active);
    }
}
