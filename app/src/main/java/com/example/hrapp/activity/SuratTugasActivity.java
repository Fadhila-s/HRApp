package com.example.hrapp.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.hrapp.Db_Contract;
import com.example.hrapp.R;
import com.example.hrapp.adapter.SuratTugasAdapter;
import com.example.hrapp.model.SuratTugasModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.List;

public class SuratTugasActivity extends BaseActivity {

    private EditText etSearch;
    private LinearLayout containerSearch;
    private RecyclerView rvSuratTugas;

    private SuratTugasAdapter suratTugasAdapter;
    private String userId;

    private final List<SuratTugasModel> suratTugasList = new ArrayList<>();
    private boolean isSearchActive = false;

    private ChipGroup chipGroup;
    private Chip chipSemua;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_surat_tugas);

        etSearch = findViewById(R.id.etSearch);
        containerSearch = findViewById(R.id.search);
        rvSuratTugas = findViewById(R.id.rvSuratTugas);
        ImageView toolbarBack = findViewById(R.id.icArrow);
        chipGroup = findViewById(R.id.chipGroup);
        chipSemua = findViewById(R.id.chipSemua);

        // DEFAULT FILTER = SEMUA
        chipSemua.setChecked(true);

        FloatingActionButton fabAdd = findViewById(R.id.addSuratTugas);
        fabAdd.setOnClickListener(v -> showAddDialog());

        rvSuratTugas.setLayoutManager(new LinearLayoutManager(this));

        userId = getIntent().getStringExtra("id_kary");

        if (userId == null) {
            Toast.makeText(this, "User tidak valid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        suratTugasAdapter = new SuratTugasAdapter(
                this,
                suratTugasList,
                userId
        );

        rvSuratTugas.setAdapter(suratTugasAdapter);

        loadSuratTugas();

        containerSearch.setOnClickListener(v -> activateSearch());

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                suratTugasAdapter.filterByNomor(s.toString());
                suratTugasAdapter.setSearchKeyword(s.toString());
            }

            @Override public void afterTextChanged(Editable s) {}
        });

        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {

                InputMethodManager imm =
                        (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) {
                    imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
                }

                if (suratTugasAdapter.getItemCount() == 0) {
                    Toast.makeText(this,
                            "Tidak ada surat tugas yang sesuai",
                            Toast.LENGTH_SHORT).show();
                }

                return true;
            }
            return false;
        });

        toolbarBack.setOnClickListener(v -> {
            if (isSearchActive) {
                deactivateSearch();
            } else {
                finish();
            }
        });

        setupChipFilter();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK) {
            loadSuratTugas(); // reload data
        }
    }

    private void deactivateSearch() {
        isSearchActive = false;

        etSearch.setText("");
        etSearch.clearFocus();

        InputMethodManager imm =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etSearch.getWindowToken(), 0);
        }
    }

    private void activateSearch() {
        if (isSearchActive) return;

        isSearchActive = true;
        etSearch.setEnabled(true);
        etSearch.setFocusableInTouchMode(true);
        etSearch.requestFocus();

        InputMethodManager imm =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(etSearch, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    private void loadSuratTugas() {

        try {

            String url = Db_Contract.urlGetSuratTugas
                    + "?id_kry=" + URLEncoder.encode(userId, "UTF-8");

            StringRequest request = new StringRequest(
                    Request.Method.GET,
                    url,
                    response -> {

                        try {

                            // DEBUG (hapus kalau sudah aman)
                            android.util.Log.d("SURAT_RESPONSE", response);

                            suratTugasList.clear();

                            JSONObject jsonObject = new JSONObject(response);

                            if (!jsonObject.optString("status").equals("success")) {
                                Toast.makeText(this,
                                        "Data tidak ditemukan",
                                        Toast.LENGTH_SHORT).show();
                                return;
                            }

                            JSONArray array = jsonObject.getJSONArray("data");

                            List<SuratTugasModel> tempList = new ArrayList<>();

                            for (int i = 0; i < array.length(); i++) {

                                JSONObject obj = array.getJSONObject(i);

                                tempList.add(new SuratTugasModel(
                                        obj.optString("id"),
                                        obj.optString("no_surat"),
                                        obj.optString("approved_by"),
                                        obj.optString("keperluan"),
                                        obj.optString("hari_tanggal"),
                                        obj.optString("status_approve"),
                                        obj.optInt("can_approve") == 1
                                ));
                            }
                            suratTugasAdapter.setData(tempList); // 🔥 INI WAJIB

                            for (SuratTugasModel model : suratTugasList) {
                                android.util.Log.d("SURAT_ITEM", model.getIdSuratTugas());
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                            Toast.makeText(this,
                                    "Format data salah",
                                    Toast.LENGTH_SHORT).show();
                        }

                    },
                    error -> {
                        error.printStackTrace();
                        Toast.makeText(this,
                                "Gagal mengambil data",
                                Toast.LENGTH_SHORT).show();
                    }
            );

            request.setShouldCache(false);
            Volley.newRequestQueue(this).add(request);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupChipFilter() {
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;

            Chip chip = findViewById(checkedIds.get(0));
            suratTugasAdapter.filterByStatus(chip.getText().toString());
        });
    }

    private void showAddDialog() {
        Intent i = new Intent(this, TambahSuratTugasActivity.class);
        i.putExtra("id_kary", userId);
        startActivityForResult(i, 100);
    }
}