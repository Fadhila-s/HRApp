package com.example.hrapp.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.hrapp.Db_Contract;
import com.example.hrapp.R;
import com.example.hrapp.adapter.HybridNotificationAdapter;
import com.example.hrapp.model.NotificationModel;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class NotificationHybridActivity extends BaseActivity {

    RecyclerView recyclerView;
    List<NotificationModel> list = new ArrayList<>();
    String userId, jabatan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.hybrid_notification);

        recyclerView = findViewById(R.id.recyclerNotificationHybrid);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        SharedPreferences pref =
                getSharedPreferences("pref_user", MODE_PRIVATE);

        userId = pref.getString("Id_kary", "");
        jabatan = pref.getString("jabatan", "");

        loadHybridNotification();
        setupBottomNav("notifikasi");
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(NotificationHybridActivity.this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void loadHybridNotification() {

        String url = Db_Contract.urlNotifHybrid
                + "?id_kry=" + userId
                + "&jabatan=" + jabatan;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    Log.d("RESPON_SERVER", response);
                    try {
                        JSONArray array = new JSONArray(response);
                        list.clear();

                        for (int i = 0; i < array.length(); i++) {

                            JSONObject obj = array.getJSONObject(i);

                            NotificationModel model =
                                    new NotificationModel(
                                            obj.getString("id"),
                                            obj.getString("jenis"),
                                            obj.getString("no_surat"),
                                            obj.getString("nama"),
                                            obj.getString("keperluan"),
                                            obj.getString("status"),
                                            obj.getString("tanggal"),
                                            obj.getString("mode")
                                    );

                            list.add(model);
                        }

                        recyclerView.setAdapter(
                                new HybridNotificationAdapter(
                                        this,
                                        list,
                                        userId
                                )
                        );

                    } catch (Exception e) {
                        Toast.makeText(this,
                                "Format salah",
                                Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this,
                        "Gagal ambil notif",
                        Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(this).add(request);
    }
}