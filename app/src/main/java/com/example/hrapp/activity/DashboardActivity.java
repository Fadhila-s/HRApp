package com.example.hrapp.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.cardview.widget.CardView;

import com.example.hrapp.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DashboardActivity extends BaseActivity {

    private TextView tvTanggal, tvJam, tvJabatan;
    private CardView navSuratTugas, navSuratLembur;

    private Handler handler = new Handler(Looper.getMainLooper());

    private String userId;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        getOnBackPressedDispatcher().addCallback(this,
                new androidx.activity.OnBackPressedCallback(true) {

                    private boolean doubleBackToExitPressedOnce = false;

                    @Override
                    public void handleOnBackPressed() {

                        if (doubleBackToExitPressedOnce) {
                            finishAffinity();
                            return;
                        }

                        doubleBackToExitPressedOnce = true;

                        Toast.makeText(DashboardActivity.this,
                                "Tekan sekali lagi untuk keluar",
                                Toast.LENGTH_SHORT).show();

                        new android.os.Handler().postDelayed(() ->
                                        doubleBackToExitPressedOnce = false,
                                2000
                        );
                    }
                });

        // ================= SESSION =================
        SharedPreferences userPref = getSharedPreferences("pref_user", MODE_PRIVATE);
        userId = userPref.getString("Id_kary", "");
        userRole = userPref.getString("jabatan", "");

        if (userId.isEmpty() || userRole.isEmpty()) {
            Toast.makeText(this, "Session tidak valid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // ================= INIT VIEW =================
        tvJabatan = findViewById(R.id.tvJabatan);
        tvTanggal = findViewById(R.id.tvTanggal);
        tvJam = findViewById(R.id.tvJam);
        navSuratTugas = findViewById(R.id.navSuratTugas);
        navSuratLembur = findViewById(R.id.navSuratLembur);

        tvJabatan.setText(userRole);

        setupMenuByRole(userRole);

        updateDate();
        updateClock();

        // ================= NAVIGATION =================
        navSuratTugas.setOnClickListener(v -> {
            Intent intent = new Intent(this, SuratTugasActivity.class);
            intent.putExtra("id_kary", userId);
            intent.putExtra("role", userRole);
            startActivity(intent);
        });

        navSuratLembur.setOnClickListener(v -> {
            Intent intent = new Intent(this, SuratLemburActivity.class);
            intent.putExtra("id_kary", userId);
            intent.putExtra("role", userRole);
            startActivity(intent);
        });

        setupBottomNav("home");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }

    // ================= DATE =================
    private void updateDate() {
        Locale localeID = new Locale("id", "ID");
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM yyyy", localeID);
        tvTanggal.setText(sdf.format(new Date()));
    }

    // ================= CLOCK =================
    private void updateClock() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
                tvJam.setText(sdf.format(new Date()));
                handler.postDelayed(this, 1000);
            }
        });
    }

    // ================= ROLE CONTROL =================
    private void setupMenuByRole(String jabatan) {

        navSuratTugas.setVisibility(View.GONE);
        navSuratLembur.setVisibility(View.GONE);

        switch (jabatan) {

            case "Direksi":
                navSuratTugas.setVisibility(View.GONE);
                navSuratLembur.setVisibility(View.GONE);
                break;

            case "Kadiv AI":
            case "Kadiv SDM":
            case "Kadiv Operasional":
            case "Kadiv Marketing":
            case "Pincab Pusat":
            case "Pincab Boyolali":
            case "Pincab Wonogiri":
            case "Pincab Karanganyar":
            case "Pincab Grobogan":
                navSuratTugas.setVisibility(View.VISIBLE);
                navSuratLembur.setVisibility(View.VISIBLE);
                break;

            case "Pinkas Gemolong":
            case "Pinkas Sragen Kota":
            case "Pinkas Sambungmacan":
            case "Pinkas Kerjo":
            case "Pinkas Sukodono":
                navSuratTugas.setVisibility(View.VISIBLE);
                navSuratLembur.setVisibility(View.VISIBLE);
                break;

            case "AO Pusat":
            case "AO Boyolali":
            case "AO Wonogiri":
            case "AO Karanganyar":
            case "AO Grobogan":
            case "Marketing Pusat":
            case "Marketing Boyolali":
            case "Marketing Wonogiri":
            case "Marketing Karanganyar":
            case "Marketing Grobogan":
            case "Marketing Gemolong":
            case "Marketing Sragen Kota":
            case "Marketing Sambungmacan":
            case "Marketing Kerjo":
            case "Marketing Sukodono":
            case "Teller Pusat":
            case "Teller Boyolali":
            case "Teller Wonogiri":
            case "Teller Karanganyar":
            case "Teller Grobogan":
            case "Teller Gemolong":
            case "Teller Sragen Kota":
            case "Teller Sambungmacan":
            case "Teller Kerjo":
            case "Teller Sukodono":
            case "CS Pusat":
            case "CS Boyolali":
            case "CS Wonogiri":
            case "CS Karanganyar":
            case "CS Grobogan":
            case "CS Gemolong":
            case "CS Sragen Kota":
            case "CS Sambungmacan":
            case "CS Kerjo":
            case "CS Sukodono":
            case "Admin Pusat":
            case "Admin Boyolali":
            case "Admin Wonogiri":
            case "Admin Karanganyar":
            case "Admin Grobogan":
            case "Legal Pusat":
            case "Legal Boyolali":
            case "Legal Wonogiri":
            case "Legal Karanganyar":
            case "Legal Grobogan":
                navSuratTugas.setVisibility(View.VISIBLE);
                navSuratLembur.setVisibility(View.VISIBLE);
                break;

            case "AI":
            case "SDM":
            case "Operasional":
            case "MR":
                navSuratTugas.setVisibility(View.VISIBLE);
                navSuratLembur.setVisibility(View.VISIBLE);
                break;

            default:
                navSuratTugas.setVisibility(View.VISIBLE);
                navSuratLembur.setVisibility(View.VISIBLE);
                break;
        }
    }
}