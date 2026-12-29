package vn.edu.hau.test;

import android.content.Context;
import android.content.SharedPreferences;

public class Setting {

    private static final String PREFS = "cai_dat";

    public static boolean thongBaoBat(Context context) {
        return prefs(context).getBoolean("thong_bao", true);
    }

    public static boolean amThanhBat(Context context) {
        return prefs(context).getBoolean("am_thanh", true);
    }

    public static void datThongBao(Context context, boolean bat) {
        prefs(context).edit().putBoolean("thong_bao", bat).apply();
    }

    public static void datAmThanh(Context context, boolean bat) {
        prefs(context).edit().putBoolean("am_thanh", bat).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}