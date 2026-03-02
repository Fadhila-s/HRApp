package com.example.hrapp;

public class Db_Contract {
    public static String ip = "192.168.0.105";

    public static final String urlLogin = "http://"+ip+"//hr_app/api-login.php";
    public static final String urlGetSuratTugas = "http://"+ip+"//hr_app/get-surat-tugas.php";
    public static final String urlGetSuratLembur = "http://"+ip+"//hr_app/get-surat-lembur.php";
    public static final String urlUpdateStatus = "http://"+ip+"//hr_app/update-status.php";
    public static final String urlGetDetailSuratTugas = "http://"+ip+"//hr_app/get-detail-surat-tugas.php";
    public static final String urlGetDetailSuratLembur = "http://"+ip+"//hr_app/get-detail-surat-lembur.php";
    public static final String urlTambahSuratTugas = "http://"+ip+"//hr_app/add-surat-tugas.php";
    public static final String urlTambahSuratLembur = "http://"+ip+"//hr_app/add-surat-lembur.php";
    public static final String urlGenerateTugasPdf = "http://"+ip+"//hr_app/generate-surat-tugas-pdf.php";
    public static final String urlGenerateLemburPdf = "http://"+ip+"//hr_app/generate-surat-lembur-pdf.php";
    public static final String urlNotifStatus = "http://"+ip+"//hr_app/notif-status.php";
    public static final String urlNotifApproval = "http://"+ip+"//hr_app/notif-approval.php";
    public static final String urlNotifHybrid = "http://"+ip+"//hr_app/notif-hybrid.php";
}
