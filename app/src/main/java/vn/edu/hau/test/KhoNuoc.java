package vn.edu.hau.test;

import android.content.Context;
import android.content.SharedPreferences;

/** Số nước của người dùng, lưu trên máy. Các màn khác (Vườn cây, Pomodoro...) có thể dùng chung lớp này. */
public class KhoNuoc {

    private static final String PREFS = "nuoc";
    private static final String KEY_SO_NUOC = "so_nuoc";

    private final SharedPreferences prefs;

    public KhoNuoc(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public int lay() {
        return prefs.getInt(KEY_SO_NUOC, 0);
    }

    /** Truyền số âm để trừ. Số nước không xuống dưới 0. */
    public void thayDoi(int soNuoc) {
        prefs.edit().putInt(KEY_SO_NUOC, Math.max(0, lay() + soNuoc)).apply();
    }
}
