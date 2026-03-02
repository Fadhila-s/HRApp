package com.example.hrapp.model;

public class NotificationModel {

    private String id;
    private String jenis;
    private String noSurat;
    private String nama;
    private String keperluan;
    private String status;
    private String tanggal;
    private String mode; // approval / status

    public NotificationModel(String id,
                             String jenis,
                             String noSurat,
                             String nama,
                             String keperluan,
                             String status,
                             String tanggal,
                             String mode) {

        this.id = id;
        this.jenis = jenis;
        this.noSurat = noSurat;
        this.nama = nama;
        this.keperluan = keperluan;
        this.status = status;
        this.tanggal = tanggal;
        this.mode = mode;
    }

    public String getId() { return id; }
    public String getJenis() { return jenis; }
    public String getNoSurat() { return noSurat; }
    public String getNama() { return nama; }
    public String getKeperluan() { return keperluan; }
    public String getStatus() { return status; }
    public String getTanggal() { return tanggal; }
    public String getMode() { return mode; }
}