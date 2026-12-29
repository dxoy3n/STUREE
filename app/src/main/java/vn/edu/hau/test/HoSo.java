package vn.edu.hau.test;

import android.content.Context;
import android.content.SharedPreferences;

import vn.edu.hau.test.taikhoanlog.PhienDangNhap;
import vn.edu.hau.test.taikhoanlog.TaiKhoan;

/** Tên hiển thị của người dùng, lưu trên máy. Mặc định lấy tên đăng nhập. */
public class HoSo {

    private static final String PREFS = "ho_so";
    private static final String KEY_TEN = "ten_hien_thi";

    public static String layTen(Context context) {
        String ten = prefs(context).getString(KEY_TEN, null);
        if (ten != null) return ten;
        TaiKhoan tk = PhienDangNhap.layTaiKhoan(context);
        return tk != null ? tk.tenDangNhap : "";
    }

    public static void luuTen(Context context, String ten) {
        prefs(context).edit().putString(KEY_TEN, ten.trim()).apply();
    }

    public static void xoa(Context context) {
        prefs(context).edit().clear().apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}