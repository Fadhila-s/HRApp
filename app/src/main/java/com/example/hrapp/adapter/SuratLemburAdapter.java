package com.example.hrapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.hrapp.Db_Contract;
import com.example.hrapp.R;
import com.example.hrapp.activity.DetailSuratLemburActivity;
import com.example.hrapp.activity.DetailSuratTugasActivity;
import com.example.hrapp.model.SuratLemburModel;
import com.example.hrapp.model.SuratTugasModel;
import com.example.hrapp.utils.StatusSuratColor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SuratLemburAdapter extends RecyclerView.Adapter<SuratLemburAdapter.ViewHolder> {

    private Context context;
    private List<SuratLemburModel> listAll = new ArrayList<>();
    private List<SuratLemburModel> listDisplay = new ArrayList<>();

    private String userId; // 🔥 hanya simpan userId

    private SuratLemburModel selectedSuratLembur= null;
    private String searchKeyword = "";

    // ================= CONSTRUCTOR =================
    public SuratLemburAdapter(Context context,
                              List<SuratLemburModel> data,
                              String userId) {

        this.context = context;
        this.userId = userId;
        setData(data);
    }

    // ================= SET DATA =================
    public void setData(List<SuratLemburModel> data) {
        listAll.clear();
        listAll.addAll(data);

        listDisplay.clear();
        listDisplay.addAll(data);

        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return listDisplay.size();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_surat_lembur, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        SuratLemburModel model = listDisplay.get(position);
        holder.tvNomor.setText(model.getNomor());
        holder.tvApprove.setText(model.getApproveName());
        holder.tvKeperluan.setText(model.getKeperluan());
        holder.tvTanggal.setText(model.getTanggal());
        holder.tvStatus.setText(model.getStatus());

        StatusSuratColor.setStatusColor(holder.tvStatus, model.getStatus());

        // 🔥 APPROVE HANYA JIKA:
        // 1. Status belum final
        // 2. approved_by == userId login
        if (canApprove(model)) {
            holder.tvStatus.setOnClickListener(v ->
                    showApprovalDialog(model, holder.tvStatus));
        } else {
            holder.tvStatus.setOnClickListener(null);
        }

        // 🔥 BUKA DETAIL
        holder.cardLihatDetail.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailSuratLemburActivity.class);
            intent.putExtra("id", model.getIdSuratLembur());
            intent.putExtra("id_kry", userId);
            context.startActivity(intent);
        });

        holder.cardUnduh.setOnClickListener(v -> {
            new androidx.appcompat.app.AlertDialog.Builder(context)
                    .setTitle("Konfirmasi Unduh")
                    .setMessage("Yakin ingin mengunduh surat?")
                    .setCancelable(false)

                    .setPositiveButton("Ya", (dialog, which) -> {
                        String url = Db_Contract.urlGenerateLemburPdf
                                + "?id=" + model.getIdSuratLembur();

                        android.app.DownloadManager.Request request =
                                new android.app.DownloadManager.Request(Uri.parse(url));

                        request.setTitle("Surat Lembur" + model.getNomor());
                        request.setDescription("Sedang mengunduh PDF...");
                        request.setNotificationVisibility(
                                android.app.DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED
                        );

                        request.setDestinationInExternalPublicDir(
                                android.os.Environment.DIRECTORY_DOWNLOADS,
                                "Surat_Lembur_" + model.getNomor() + ".pdf"
                        );

                        android.app.DownloadManager manager =
                                (android.app.DownloadManager)
                                        context.getSystemService(Context.DOWNLOAD_SERVICE);

                        manager.enqueue(request);

                        Toast.makeText(context,
                                "Download dimulai...",
                                Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Tidak", (dialog, which) -> {
                        dialog.dismiss();
                    })

                    .show();
        });

        // ===== HIGHLIGHT SELECT =====
        if (selectedSuratLembur!= null &&
                selectedSuratLembur.getIdSuratLembur().equals(model.getIdSuratLembur())) {

            holder.cardRoot.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.surface)
            );

        } else {

            holder.cardRoot.setCardBackgroundColor(
                    ContextCompat.getColor(context, R.color.bg_card)
            );
        }

        // ===== SEARCH HIGHLIGHT =====
        String nomor = model.getNomor();

        if (!searchKeyword.isEmpty() &&
                nomor != null &&
                nomor.contains(searchKeyword)) {

            SpannableString spannable = new SpannableString(nomor);
            int start = nomor.indexOf(searchKeyword);
            int end = start + searchKeyword.length();

            spannable.setSpan(
                    new ForegroundColorSpan(
                            ContextCompat.getColor(context, R.color.primaryBlue)
                    ),
                    start,
                    end,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            );

            holder.tvNomor.setText(spannable);

        } else {
            holder.tvNomor.setText(nomor);
        }
    }

    public void setSearchKeyword(String keyword) {
        this.searchKeyword = keyword == null ? "" : keyword;
        notifyDataSetChanged();
    }

    // ================= SEARCH =================
    public void filterByNomor(String keyword) {

        searchKeyword = keyword == null ? "" : keyword;
        listDisplay.clear();

        if (searchKeyword.isEmpty()) {
            listDisplay.addAll(listAll);
        } else {
            for (SuratLemburModel a : listAll) {
                if (a.getNomor() != null &&
                        a.getNomor().contains(searchKeyword)) {
                    listDisplay.add(a);
                }
            }
        }

        notifyDataSetChanged();
    }

    public void filterByStatus(String status) {
        listDisplay.clear();

        Log.d("FILTER_DEBUG",
                "Filter: '" + status + "' | totalAll=" + listAll.size());

        if (status == null || status.trim().equalsIgnoreCase("Semua")) {
            listDisplay.addAll(listAll);
        } else {
            for (SuratLemburModel a : listAll) {
                if (a.getStatus() != null &&
                        a.getStatus()
                                .contains(status)) {

                    listDisplay.add(a);
                }
            }
        }

        Log.d("FILTER_DEBUG", "Hasil tampil = " + listDisplay.size());
        notifyDataSetChanged();
    }


    // ================= LOGIC APPROVE =================
    private boolean canApprove(SuratLemburModel model) {
        return model.isCanApprove();
    }

    // ================= DIALOG =================
    private void showApprovalDialog(
            SuratLemburModel item,
            TextView tvStatus) {

        String[] labels = {"menunggu", "✔️ setujui", "✖️ tolak"};
        String[] values = {"menunggu", "disetujui", "ditolak"};

        new androidx.appcompat.app.AlertDialog.Builder(context)
                .setTitle("Approval Surat Lembur")
                .setItems(labels, (dialog, which) -> {

                    String newStatus = values[which];

                    updateStatusToServer(
                            item.getIdSuratLembur(),
                            newStatus
                    );

                    item.setStatus(newStatus);
                    tvStatus.setText(newStatus);
                    StatusSuratColor.setStatusColor(tvStatus, newStatus);

                })
                .show();
    }

    // ================= API UPDATE =================
    private void updateStatusToServer(String idSurat, String status) {

        StringRequest req = new StringRequest(
                Request.Method.POST,
                Db_Contract.urlUpdateStatus,
                r -> Log.d("APPROVE_API", "Berhasil"),
                e -> Toast.makeText(context,
                        "Gagal update status",
                        Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("id", idSurat);
                p.put("status", status);
                p.put("approved_by", userId);
                return p;
            }
        };

        Volley.newRequestQueue(context).add(req);
    }

    // ================= VIEW HOLDER =================
    static class ViewHolder extends RecyclerView.ViewHolder {

        CardView cardRoot, cardLihatDetail, cardUnduh;
        TextView tvNomor, tvApprove, tvKeperluan, tvTanggal, tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            cardLihatDetail = itemView.findViewById(R.id.cardLihatDetail);
            cardUnduh = itemView.findViewById(R.id.cardUnduh);
            cardRoot = itemView.findViewById(R.id.cardRoot);
            tvNomor = itemView.findViewById(R.id.tvNoSuratLembur);
            tvApprove = itemView.findViewById(R.id.tvApprove);
            tvKeperluan = itemView.findViewById(R.id.tvKeperluan);
            tvTanggal = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}