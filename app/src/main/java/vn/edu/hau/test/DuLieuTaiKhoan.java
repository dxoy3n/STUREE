package vn.edu.hau.test;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Map;

import vn.edu.hau.test.taikhoanlog.PhienDangNhap;
import vn.edu.hau.test.taikhoanlog.TaiKhoan;
import vn.edu.hau.test.taikhoanlog.TaiKhoanDatabase;

/**
 * Kho dữ liệu riêng của từng tài khoản: điểm danh, cây, nước, nhiệm vụ, deadline, thống kê...
 * Mỗi tài khoản có file riêng (ví dụ "diemdanh_tk3"), nên tài khoản mới luôn bắt đầu từ đầu.
 * Dữ liệu nào thuộc về người dùng thì lấy qua lớp này, đừng gọi thẳng getSharedPreferences.
 */
public final class DuLieuTaiKhoan {

    private static final String PREFS_CHUYEN = "chuyen_du_lieu";
    private static final String KEY_DA_CHUYEN = "da_chuyen_theo_tai_khoan";
    private static final String PREFS_HO_SO = "ho_so";
    private static final String[] PREFS_TIEN_TRINH = {
            "diemdanh", "sturee_cay", "nuoc", "sturee_nhiemvu", "deadline", "thong_ke", "sturee_lichsu"
    };

    private DuLieuTaiKhoan() {
    }

    /** Dữ liệu tên {@code ten} của tài khoản đang đăng nhập. */
    public static SharedPreferences prefs(Context context, String ten) {
        return prefs(context, ten, PhienDangNhap.layIdDuLieu(context));
    }

    /**
     * Bản cũ lưu một bộ dữ liệu chung cho cả máy. Tiến trình cũ giao cho tài khoản đăng ký đầu tiên,
     * hồ sơ giao cho người đang đăng nhập. Chỉ chạy một lần và phải chạy trước khi đăng ký tài khoản mới.
     */
    public static void chuyenDuLieuCu(Context context) {
        SharedPreferences danhDau = context.getSharedPreferences(PREFS_CHUYEN, Context.MODE_PRIVATE);
        if (danhDau.getBoolean(KEY_DA_CHUYEN, false)) {
            return;
        }
        TaiKhoan cuNhat = TaiKhoanDatabase.lay(context).timCuNhat();
        if (cuNhat != null) {
            for (String ten : PREFS_TIEN_TRINH) {
                saoChep(context, ten, cuNhat.id);
            }
            TaiKhoan dangDung = PhienDangNhap.layTaiKhoan(context);
            saoChep(context, PREFS_HO_SO, dangDung != null ? dangDung.id : cuNhat.id);
        }
        danhDau.edit().putBoolean(KEY_DA_CHUYEN, true).apply();
    }

    private static SharedPreferences prefs(Context context, String ten, long idTaiKhoan) {
        return context.getSharedPreferences(ten + "_tk" + idTaiKhoan, Context.MODE_PRIVATE);
    }

    private static void saoChep(Context context, String ten, long idTaiKhoan) {
        SharedPreferences.Editor dich = prefs(context, ten, idTaiKhoan).edit();
        Map<String, ?> duLieuCu = context.getSharedPreferences(ten, Context.MODE_PRIVATE).getAll();
        for (Map.Entry<String, ?> muc : duLieuCu.entrySet()) {
            Object giaTri = muc.getValue();
            if (giaTri instanceof Integer) {
                dich.putInt(muc.getKey(), (Integer) giaTri);
            } else if (giaTri instanceof Long) {
                dich.putLong(muc.getKey(), (Long) giaTri);
            } else if (giaTri instanceof Boolean) {
                dich.putBoolean(muc.getKey(), (Boolean) giaTri);
            } else if (giaTri instanceof String) {
                dich.putString(muc.getKey(), (String) giaTri);
            }
        }
        dich.apply();
    }
}
