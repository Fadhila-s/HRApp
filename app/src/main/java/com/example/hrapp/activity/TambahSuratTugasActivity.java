package com.example.hrapp.activity;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.hrapp.Db_Contract;
import com.example.hrapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class TambahSuratTugasActivity extends BaseActivity {

    private TextInputEditText etNomorSurat, etTanggal,
            etWaktuMulai, etWaktuSelesai,
            etNama, etKeperluan;

    private MaterialAutoCompleteTextView etKendaraan, etJabatan;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_surat_tugas);

        ImageView icBack = findViewById(R.id.icArrow);
        ImageView icDropdownKendaraan = findViewById(R.id.icDropdownKendaraan);
        ImageView icDropdownJabatan = findViewById(R.id.icDropdownJabatan);

        MaterialButton btnAdd = findViewById(R.id.btnAdd);

        etNomorSurat   = findViewById(R.id.etNomorSurat);
        etTanggal      = findViewById(R.id.etTanggal);
        etWaktuMulai   = findViewById(R.id.etWaktuMulai);
        etWaktuSelesai = findViewById(R.id.etWaktuSelesai);
        etNama         = findViewById(R.id.etNama);
        etJabatan      = findViewById(R.id.etJabatan);
        etKeperluan    = findViewById(R.id.etKeperluan);
        etKendaraan    = findViewById(R.id.etKendaraan);

        userId = getIntent().getStringExtra("id_kary");

        if (userId == null) {
            Toast.makeText(this, "User tidak valid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupDropdown();

        icDropdownKendaraan.setOnClickListener(v -> etKendaraan.showDropDown());
        etKendaraan.setOnClickListener(v -> etKendaraan.showDropDown());

        icDropdownJabatan.setOnClickListener(v -> etJabatan.showDropDown());
        etJabatan.setOnClickListener(v -> etJabatan.showDropDown());

        etTanggal.setFocusable(false);
        etTanggal.setOnClickListener(v -> showDatePicker());

        icBack.setOnClickListener(v -> finish());

        btnAdd.setOnClickListener(v -> insertSurat());
    }

    /* ==========================================
       SETUP DROPDOWN KENDARAAN
    ========================================== */
    private void setupDropdown() {

        String[] kendaraanList = {
                "Umum",
                "Pribadi",
                "Dinas"
        };

        ArrayAdapter<String> adapterKendaraan =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_dropdown_item_1line,
                        kendaraanList
                );

        etKendaraan.setAdapter(adapterKendaraan);

        String[] jabatanList = {
                "AO Pusat",
                "AO Boyolali",
                "AO Wonogiri",
                "AO Karanganyar",
                "AO Grobogan",
                "Marketing Pusat",
                "Marketing Boyolali",
                "Marketing Wonogiri",
                "Marketing Karanganyar",
                "Marketing Grobogan",
                "Marketing Gemolong",
                "Marketing Sragen Kota",
                "Marketing Sambungmacan",
                "Marketing Kerjo",
                "Marketing Sukodono",
                "Teller Pusat",
                "Teller Boyolali",
                "Teller Wonogiri",
                "Teller Karanganyar",
                "Teller Grobogan",
                "Teller Gemolong",
                "Teller Sragen Kota",
                "Teller Sambungmacan",
                "Teller Kerjo",
                "Teller Sukodono",
                "CS Pusat",
                "CS Boyolali",
                "CS Wonogiri",
                "CS Karanganyar",
                "CS Grobogan",
                "CS Gemolong",
                "CS Sragen Kota",
                "CS Sambungmacan",
                "CS Kerjo",
                "CS Sukodono",
                "Admin Pusat",
                "Admin Boyolali",
                "Admin Wonogiri",
                "Admin Karanganyar",
                "Admin Grobogan",
                "Legal Pusat",
                "Legal Boyolali",
                "Legal Wonogiri",
                "Legal Karanganyar",
                "Legal Grobogan",
                "AI",
                "SDM",
                "Operasional",
                "MR",
                "Pinkas Gemolong",
                "Pinkas Sragen Kota",
                "Pinkas Sambungmacan",
                "Pinkas Kerjo",
                "Pinkas Sukodono",
                "Kadiv AI",
                "Kadiv SDM",
                "Kadiv Operasional",
                "Kadiv MR",
                "Pincab Pusat",
                "Pincab Boyolali",
                "Pincab Wonogiri",
                "Pincab Karanganyar",
                "Pincab Grobogan",
                "Direksi"
        };

        ArrayAdapter<String> adapterJabatan =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_dropdown_item_1line,
                        jabatanList
                );

        etJabatan.setAdapter(adapterJabatan);
    }

    /* ==========================================
       INSERT SURAT TUGAS
    ========================================== */
    private void insertSurat() {

        String nomor   = etNomorSurat.getText().toString().trim();
        String tanggal = etTanggal.getText().toString().trim();
        String mulai   = etWaktuMulai.getText().toString().trim();
        String selesai = etWaktuSelesai.getText().toString().trim();
        String nama    = etNama.getText().toString().trim();
        String jabatan  = etJabatan.getText().toString().trim();
        String perlu   = etKeperluan.getText().toString().trim();
        String kendaraan = etKendaraan.getText().toString().trim();

        if (nomor.isEmpty() || tanggal.isEmpty() || mulai.isEmpty()
                || selesai.isEmpty() || nama.isEmpty()
                || jabatan.isEmpty() || perlu.isEmpty()
                || kendaraan.isEmpty()) {

            Toast.makeText(this,
                    "Semua field wajib diisi",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        StringRequest request = new StringRequest(
                Request.Method.POST,
                Db_Contract.urlTambahSuratTugas,
                response -> {
                    Log.d("SERVER_RESPONSE", response);
                    try {
                        org.json.JSONObject obj =
                                new org.json.JSONObject(response);

                        if (obj.optString("status").equals("success")) {

                            Toast.makeText(this,
                                    "Berhasil ditambahkan",
                                    Toast.LENGTH_SHORT).show();

                            setResult(RESULT_OK);
                            finish();

                        } else {
                            Toast.makeText(this,
                                    obj.optString("message"),
                                    Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this,
                                "Format respon salah",
                                Toast.LENGTH_SHORT).show();
                    }

                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this,
                            "Gagal koneksi",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> params = new HashMap<>();

                params.put("id_kry", userId);
                params.put("no_surat", nomor);
                params.put("hari_tanggal", tanggal);
                params.put("waktu_mulai", mulai);
                params.put("waktu_selesai", selesai);
                params.put("nama", nama);
                params.put("jabatan", jabatan);
                params.put("keperluan", perlu);
                params.put("kendaraan", kendaraan);

                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void showDatePicker() {
        Calendar c = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String tanggal = String.format(
                            Locale.getDefault(),
                            "%04d-%02d-%02d",
                            year, month + 1, dayOfMonth
                    );
                    etTanggal.setText(tanggal);
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }
}