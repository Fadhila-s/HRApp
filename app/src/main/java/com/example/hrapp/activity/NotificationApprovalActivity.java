package com.example.hrapp.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.hrapp.Db_Contract;
import com.example.hrapp.R;
import com.example.hrapp.adapter.NotificationAdapter;
import com.example.hrapp.model.NotificationModel;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class NotificationApprovalActivity extends BaseActivity {

    RecyclerView recyclerView;
    List<NotificationModel> list = new ArrayList<>();
    String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_approval);

        recyclerView = findViewById(R.id.recyclerNotificationApproval);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        SharedPreferences userPref =
                getSharedPreferences("pref_user", MODE_PRIVATE);

        userId = userPref.getString("Id_kary", "");

        loadNotification();
        setupBottomNav("notifikasi");
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        Intent intent = new Intent(NotificationApprovalActivity.this, DashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    private void loadNotification() {

        String url = Db_Contract.urlNotifApproval
                + "?id_kry=" + userId;

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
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
                                            "approval"
                                    );

                            list.add(model);
                        }

                        recyclerView.setAdapter(
                                new NotificationAdapter(
                                        this,
                                        list,
                                        "approval",
                                        userId
                                )
                        );
                    } catch (Exception e) {
                        e.printStackTrace();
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