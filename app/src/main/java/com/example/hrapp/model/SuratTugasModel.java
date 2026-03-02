package com.example.hrapp.model;

import java.io.Serializable;

public class SuratTugasModel implements Serializable {

    private String idSuratTugas;
    private String nomor;
    private String approveName;
    private String keperluan;
    private String tanggal;
    private String status;
    private boolean canApprove;   // 🔥 FLAG DARI SERVER

    // ===== CONSTRUCTOR =====
    public SuratTugasModel(String idSuratTugas,
                           String nomor,
                           String approveName,
                           String keperluan,
                           String tanggal,
                           String status,
                           boolean canApprove) {

        this.idSuratTugas = idSuratTugas;
        this.nomor = nomor;
        this.approveName = approveName;
        this.keperluan = keperluan;
        this.tanggal = tanggal;
        this.status = status;
        this.canApprove = canApprove;
    }

    // ===== GETTER =====
    public String getIdSuratTugas() { return idSuratTugas; }
    public String getNomor() { return nomor; }
    public String getApproveName() { return approveName; }
    public String getKeperluan() { return keperluan; }
    public String getTanggal() { return tanggal; }
    public String getStatus() { return status; }
    public boolean isCanApprove() { return canApprove; }

    // ===== SETTER =====
    public void setStatus(String status) {
        this.status = status;
    }

    public void setCanApprove(boolean canApprove) {
        this.canApprove = canApprove;
    }
}