package com.example.hrapp.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.hrapp.Db_Contract;
import com.example.hrapp.R;
import com.example.hrapp.activity.DetailSuratLemburActivity;
import com.example.hrapp.activity.DetailSuratTugasActivity;
import com.example.hrapp.model.NotificationModel;
import com.example.hrapp.utils.StatusSuratColor;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NotificationAdapter
        extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private Context context;
    private List<NotificationModel> list;
    private String mode; // status / approval
    private String userId;

    public NotificationAdapter(Context context,
                               List<NotificationModel> list,
                               String mode,
                               String userId) {

        this.context = context;
        this.list = list;
        this.mode = mode;
        this.userId = userId;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        int layout = mode.equals("status")
                ? R.layout.item_notification_status
                : R.layout.item_notification_approval;

        View view = LayoutInflater.from(context)
                .inflate(layout, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position) {

        NotificationModel model = list.get(position);

        holder.tvJenisSurat.setText(
                model.getJenis().equals("tugas")
                        ? "Surat Tugas"
                        : "Surat Lembur"
        );

        holder.tvNoSurat.setText(model.getNoSurat());
        holder.tvNama.setText(model.getNama());
        holder.tvKeperluan.setText(model.getKeperluan());
        holder.tvWaktu.setText(model.getTanggal());

        // ================= MODE STATUS =================
        if (mode.equals("status")) {

            holder.tvStatus.setText(model.getStatus());

            StatusSuratColor.setStatusColor(holder.tvStatus, model.getStatus());

            holder.icarrowright.setOnClickListener(v ->
                    openDetail(model));

        }
        // ================= MODE APPROVAL =================
        else {

            holder.cardSetujui.setOnClickListener(v -> {

                new AlertDialog.Builder(context)
                        .setTitle("Konfirmasi")
                        .setMessage("Yakin ingin menyetujui surat ini?")
                        .setPositiveButton("Ya", (d, i) ->
                                updateStatus(model, "Disetujui"))
                        .setNegativeButton("Batal", null)
                        .show();

            });
            holder.cardTolak.setOnClickListener(v -> {

                new AlertDialog.Builder(context)
                        .setTitle("Konfirmasi")
                        .setMessage("Yakin ingin menolak surat ini?")
                        .setPositiveButton("Ya", (d, i) ->
                                updateStatus(model, "Ditolak"))
                        .setNegativeButton("Batal", null)
                        .show();

            });

            holder.cardLihatDetail.setOnClickListener(v ->
                    openDetail(model));
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // ================= OPEN DETAIL =================
    private void openDetail(NotificationModel model) {

        Intent intent;

        if (model.getJenis().equals("tugas")) {
            intent = new Intent(context,
                    DetailSuratTugasActivity.class);
        } else {
            intent = new Intent(context,
                    DetailSuratLemburActivity.class);
        }

        intent.putExtra("id", model.getId());
        intent.putExtra("id_kry", userId);
        intent.putExtra("jenis", model.getJenis()); // TAMBAHKAN INI

        context.startActivity(intent);
    }

    // ================= UPDATE STATUS =================
    private void updateStatus(NotificationModel model,
                              String status) {

        StringRequest request = new StringRequest(
                Request.Method.POST,
                Db_Contract.urlUpdateStatus,
                response -> {

                    if (response.equals("success")) {

                        Toast.makeText(context,
                                "Berhasil " + status,
                                Toast.LENGTH_SHORT).show();

                        int position = list.indexOf(model);
                        if (position != -1) {
                            list.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, list.size());
                        }

                    } else {
                        Toast.makeText(context,
                                "Gagal update",
                                Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(context,
                        "Server error",
                        Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {

                Map<String, String> p = new HashMap<>();
                p.put("id", model.getId());
                p.put("status", status);
                p.put("approved_by", userId);
                p.put("jenis", model.getJenis());
                return p;
            }
        };

        Volley.newRequestQueue(context).add(request);
    }

    // ================= VIEW HOLDER =================
    static class ViewHolder extends RecyclerView.ViewHolder {

        CardView cardSetujui,
                cardTolak,
                cardLihatDetail;

        TextView tvJenisSurat,
                tvWaktu,
                tvNoSurat,
                tvNama,
                tvKeperluan,
                tvStatus;

        ImageView icarrowright;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvJenisSurat = itemView.findViewById(R.id.tvJenisSurat);
            tvWaktu = itemView.findViewById(R.id.tvTanggal);
            tvNoSurat = itemView.findViewById(R.id.tvNoSurat);
            tvNama = itemView.findViewById(R.id.tvNama);
            tvKeperluan = itemView.findViewById(R.id.tvKeperluan);

            tvStatus = itemView.findViewById(R.id.tvStatus);

            cardSetujui = itemView.findViewById(R.id.cardSetujui);
            cardTolak = itemView.findViewById(R.id.cardTolak);
            cardLihatDetail = itemView.findViewById(R.id.cardLihatDetail);

            icarrowright = itemView.findViewById(R.id.icArrowRight);
        }
    }
}