package com.example.hrapp.utils;

import android.graphics.Color;
import android.widget.TextView;

import com.example.hrapp.R;

public class StatusSuratColor {
    public static void setStatusColor(TextView tv, String status) {
        switch (status) {
            case "menunggu":
                tv.setBackgroundResource(R.drawable.bg_kuning);
                tv.setTextColor(Color.parseColor("#000000"));
                break;
            case "disetujui":
                tv.setBackgroundResource(R.drawable.bg_green);
                tv.setTextColor(Color.parseColor("#000000"));
                break;
            case "ditolak":
                tv.setBackgroundResource(R.drawable.bg_red);
                tv.setTextColor(Color.parseColor("#000000"));
                break;
        }
    }
}
