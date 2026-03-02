package com.example.hrapp.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.hrapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.example.hrapp.Db_Contract;

import org.json.JSONObject;

import java.util.HashMap;

public class LoginActivity extends BaseActivity{
    private TextInputEditText etUsername, etPassword;
    private MaterialButton btnLogin;

    private SharedPreferences loginPref, userPref;
    private SharedPreferences accountPref;
    private static final String PREF_NAME = "login_pref";
    private static final String PREF_USER  = "pref_user";
    private static final String KEY_REMEMBER = "remember";
    private static final int RC_SIGN_IN = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        accountPref = getSharedPreferences("pref_account", MODE_PRIVATE);

        // ===== INIT PREF =====
        loginPref = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        userPref  = getSharedPreferences(PREF_USER, MODE_PRIVATE);

        // ===== AUTO LOGIN (AMAN) =====
        if (!userPref.getString("Id_kary", "").isEmpty()) {
            redirectByRole(userPref.getString("jabatan", ""));
            return;
        }

        // Init View
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);


        // LOGIN MANUAL (MYSQL)
        btnLogin.setOnClickListener(v -> loginManual());
    }

    // ================= LOGIN MANUAL =================
    private void loginManual() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Username dan password wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                Db_Contract.urlLogin,
                response -> {
                    try {
                        Toast.makeText(this, response, Toast.LENGTH_LONG).show();
                        Log.d("LOGIN_RESPONSE", response);

                        JSONObject obj = new JSONObject(response);

                        if (obj.getString("status").equals("success")) {

                            String idUser   = obj.getString("Id_kary");
                            String role        = obj.getString("role");
                            String jabatan     = obj.getString("jabatan");
                            String kodeKantor  = obj.getString("kode_kantor");
                            String divisi      = obj.getString("divisi");

                            userPref.edit()
                                    .putString("Id_kary", idUser)
                                    .putString("username", username)
                                    .putString("role", role)
                                    .putString("jabatan", jabatan)
                                    .putString("kode_kantor", kodeKantor)
                                    .putString("divisi", divisi)
                                    .apply();

                            accountPref.edit()
                                    .putBoolean("is_logged_in", true)
                                    .apply();
                            redirectByRole(role);
                        } else {
                            Toast.makeText(this,
                                    obj.getString("message"),
                                    Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Response error", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this,
                        "Koneksi gagal",
                        Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected HashMap<String, String> getParams() {
                HashMap<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("password", password);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    // ================= REDIRECT BERDASARKAN ROLE =================
    private void redirectByRole(String jabatan) {

        Intent intent;

        switch (jabatan) {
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
                intent = new Intent(this, DashboardActivity.class);
                intent.putExtra("Jabatan", jabatan);
                break;

            case "AI":
            case "SDM":
            case "Operasional":
            case "MR":
                intent = new Intent(this, DashboardActivity.class);
                intent.putExtra("Jabatan", jabatan);
                break;

            case "Pinkas Gemolong":
            case "Pinkas Sragen Kota":
            case "Pinkas Sambungmacan":
            case "Pinkas Kerjo":
            case "Pinkas Sukodono":
                intent = new Intent(this, DashboardActivity.class);
                intent.putExtra("Jabatan", jabatan);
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
                intent = new Intent(this, DashboardActivity.class);
                intent.putExtra("Jabatan", jabatan);
                break;

            case "Direksi":
                intent = new Intent(this, DashboardActivity.class);
                intent.putExtra("Jabatan", jabatan);
                break;

            default:
                intent = new Intent(this, DashboardActivity.class);
                intent.putExtra("Jabatan", jabatan);
                break;
        }

        startActivity(intent);
        finish();
    }
}
