package com.example.hrapp.activity;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.hrapp.Db_Contract;
import com.example.hrapp.R;
import com.example.hrapp.model.SuratTugasModel;
import com.example.hrapp.utils.StatusSuratColor;

import org.json.JSONObject;

import java.net.URLEncoder;

public class DetailSuratTugasActivity extends BaseActivity {

    TextView tvStatus, tvNoSuratTugas, tvApprove, tvTanggal,
            tvWaktuMulai, tvWaktuSelesai, tvNama, tvJabatan,
            tvKeperluan, tvKendaraan;

    ImageView toolbar;

    String idSuratTugas, idKry;

    private SuratTugasModel model;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_surat_tugas);

        tvStatus = findViewById(R.id.tvStatus);
        tvNoSuratTugas = findViewById(R.id.tvNoSuratTugas);
        tvApprove = findViewById(R.id.tvApprove);
        tvTanggal = findViewById(R.id.tvTanggal);
        tvWaktuMulai = findViewById(R.id.tvWaktuMulai);
        tvWaktuSelesai = findViewById(R.id.tvWaktuSelesai);
        tvNama = findViewById(R.id.tvNama);
        tvJabatan = findViewById(R.id.tvJabatan);
        tvKeperluan = findViewById(R.id.tvKeperluan);
        tvKendaraan = findViewById(R.id.tvKendaraan);

        toolbar = findViewById(R.id.icArrow);
        toolbar.setOnClickListener(v -> finish());

        idSuratTugas = getIntent().getStringExtra("id");
        idKry = getIntent().getStringExtra("id_kry");

        if (idSuratTugas == null || idSuratTugas.isEmpty()) {
            Toast.makeText(this, "ID surat tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String id = getIntent().getStringExtra("id");
        Log.d("DETAIL_DEBUG", "ID TUGAS = " + id);

        loadDetail();
    }

    private void loadDetail() {

        try {

            String url = Db_Contract.urlGetDetailSuratTugas
                    + "?id=" + URLEncoder.encode(idSuratTugas, "UTF-8")
                    + "&id_kry=" + URLEncoder.encode(idKry, "UTF-8");

            StringRequest request = new StringRequest(
                    Request.Method.GET,
                    url,
                    response -> {
                        try {

                            JSONObject obj = new JSONObject(response);

                            if (!obj.getString("status").equals("success")) {
                                Toast.makeText(this,
                                        "Data tidak ditemukan",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            JSONObject data = obj.getJSONObject("data");

                            String status = data.optString("status_approve");

                            tvStatus.setText(status);
                            StatusSuratColor.setStatusColor(tvStatus, status);
                            tvNoSuratTugas.setText(data.optString("no_surat"));
                            tvApprove.setText(data.optString("approved_by"));
                            tvTanggal.setText(data.optString("hari_tanggal"));
                            tvWaktuMulai.setText(data.optString("waktu_mulai"));
                            tvWaktuSelesai.setText(data.optString("waktu_selesai"));
                            tvNama.setText(data.optString("nama"));
                            tvJabatan.setText(data.optString("jabatan"));
                            tvKeperluan.setText(data.optString("keperluan"));
                            tvKendaraan.setText(data.optString("kendaraan"));

                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this,
                                    "Format data salah",
                                    Toast.LENGTH_SHORT).show();
                        }
                    },
                    error -> Toast.makeText(this,
                            "Gagal ambil data",
                            Toast.LENGTH_SHORT).show()
            );

            Volley.newRequestQueue(this).add(request);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}