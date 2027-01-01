package vn.edu.hau.test;

import android.content.Context;
import android.content.SharedPreferences;

import vn.edu.hau.test.taikhoanlog.PhienDangNhap;
import vn.edu.hau.test.taikhoanlog.TaiKhoan;

/** Hồ sơ người dùng lưu trên máy. Tên đăng nhập và email lấy từ tài khoản. */
public class HoSo {

    public static final String GIOI_TINH_NU = "nu";
    public static final String GIOI_TINH_NAM = "nam";
    public static final String GIOI_TINH_KHAC = "khac";

    private static final String PREFS = "ho_so";
    private static final String KEY_TEN = "ten_hien_thi";
    private static final String KEY_SDT = "so_dien_thoai";
    private static final String KEY_NGAY_SINH = "ngay_sinh"; // lưu dạng yyyy-MM-dd
    private static final String KEY_GIOI_TINH = "gioi_tinh";

    /** Tên hiển thị. Chưa đổi thì lấy tên đăng nhập. */
    public static String layTen(Context context) {
        String ten = prefs(context).getString(KEY_TEN, null);
        if (ten != null) return ten;
        TaiKhoan tk = PhienDangNhap.layTaiKhoan(context);
        return tk != null ? tk.tenDangNhap : "";
    }

    /** Email lấy từ tài khoản đăng ký. */
    public static String layEmail(Context context) {
        TaiKhoan tk = PhienDangNhap.layTaiKhoan(context);
        return tk != null ? tk.email : ""; // Kiểm tra lại tên trường trong TaiKhoan.java
    }

    public static String laySdt(Context context) {
        return prefs(context).getString(KEY_SDT, "");
    }

    public static String layNgaySinh(Context context) {
        return prefs(context).getString(KEY_NGAY_SINH, "");
    }

    public static String layGioiTinh(Context context) {
        return prefs(context).getString(KEY_GIOI_TINH, "");
    }

    public static void luu(Context context, String ten, String sdt,
                           String ngaySinhIso, String gioiTinh) {
        prefs(context).edit()
                .putString(KEY_TEN, ten.trim())
                .putString(KEY_SDT, sdt.trim())
                .putString(KEY_NGAY_SINH, ngaySinhIso)
                .putString(KEY_GIOI_TINH, gioiTinh)
                .apply();
    }

    public static void xoa(Context context) {
        prefs(context).edit().clear().apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}