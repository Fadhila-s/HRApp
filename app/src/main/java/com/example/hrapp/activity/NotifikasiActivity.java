package com.example.hrapp.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;


public class NotifikasiActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences userPref =
                getSharedPreferences("pref_user", MODE_PRIVATE);

        String jabatan = userPref.getString("jabatan", "");

        // STAFF
        if (isStaff(jabatan)) {

            startActivity(new Intent(this,
                    NotificationStatusActivity.class));

        }
        // DIREKSI
        else if (jabatan.equals("Direksi")) {

            startActivity(new Intent(this,
                    NotificationApprovalActivity.class));

        }
        // PINKAS / KADIV / PINCAB
        else {

            // Bisa lihat approval & status
            startActivity(new Intent(this,
                    NotificationHybridActivity.class));
        }
    }

    private boolean isStaff(String jabatan) {

        return jabatan.startsWith("AO Pusat")
                || jabatan.startsWith("AO Boyolali")
                || jabatan.startsWith("AO Wonogiri")
                || jabatan.startsWith("AO Karanganyar")
                || jabatan.startsWith("AO Grobogan")
                || jabatan.startsWith("Marketing Pusat")
                || jabatan.startsWith("Marketing Boyolali")
                || jabatan.startsWith("Marketing Wonogiri")
                || jabatan.startsWith("Marketing Karanganyar")
                || jabatan.startsWith("Marketing Grobogan")
                || jabatan.startsWith("Marketing Gemolong")
                || jabatan.startsWith("Marketing Sragen Kota")
                || jabatan.startsWith("Marketing Sambungmacan")
                || jabatan.startsWith("Marketing Kerjo")
                || jabatan.startsWith("Marketing Sukodono")
                || jabatan.startsWith("Teller Pusat")
                || jabatan.startsWith("Teller Boyolali")
                || jabatan.startsWith("Teller Wonogiri")
                || jabatan.startsWith("Teller Karanganyar")
                || jabatan.startsWith("Teller Grobogan")
                || jabatan.startsWith("Teller Gemolong")
                || jabatan.startsWith("Teller Sragen Kota")
                || jabatan.startsWith("Teller Sambungmacan")
                || jabatan.startsWith("Teller Kerjo")
                || jabatan.startsWith("Teller Sukodono")
                || jabatan.startsWith("CS Pusat")
                || jabatan.startsWith("CS Boyolali")
                || jabatan.startsWith("CS Wonogiri")
                || jabatan.startsWith("CS Karanganyar")
                || jabatan.startsWith("CS Grobogan")
                || jabatan.startsWith("CS Gemolong")
                || jabatan.startsWith("CS Sragen Kota")
                || jabatan.startsWith("CS Sambungmacan")
                || jabatan.startsWith("CS Kerjo")
                || jabatan.startsWith("CS Sukodono")
                || jabatan.startsWith("Admin Pusat")
                || jabatan.startsWith("Admin Boyolali")
                || jabatan.startsWith("Admin Wonogiri")
                || jabatan.startsWith("Admin Karanganyar")
                || jabatan.startsWith("Admin Grobogan")
                || jabatan.startsWith("Legal Pusat")
                || jabatan.startsWith("Legal Boyolali")
                || jabatan.startsWith("Legal Wonogiri")
                || jabatan.startsWith("Legal Karanganyar")
                || jabatan.startsWith("Legal Grobogan")
                || jabatan.equals("AI")
                || jabatan.equals("SDM")
                || jabatan.equals("Operasional")
                || jabatan.equals("MR");
    }
}