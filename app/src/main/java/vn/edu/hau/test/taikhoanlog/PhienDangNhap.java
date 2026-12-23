package vn.edu.hau.test.taikhoanlog;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

/** Nhớ ai đang đăng nhập. Chỉ lưu id tài khoản, không lưu mật khẩu. */
public final class PhienDangNhap {

    private static final String PREFS = "phien_dang_nhap";
    private static final String KEY_ID = "id_tai_khoan";
    private static final long CHUA_DANG_NHAP = -1;

    /** Dùng khi không tick "Lưu mật khẩu": mất khi app tắt hẳn. */
    private static long idTamThoi = CHUA_DANG_NHAP;

    private PhienDangNhap() {
    }

    public static void dangNhap(Context context, TaiKhoan taiKhoan, boolean luu) {
        dangXuat(context);
        idTamThoi = taiKhoan.id;
        if (luu) {
            prefs(context).edit().putLong(KEY_ID, taiKhoan.id).apply();
        }
    }

    /** Màn Cài đặt gọi hàm này khi người dùng xác nhận đăng xuất, rồi mở LoginActivity. */
    public static void dangXuat(Context context) {
        idTamThoi = CHUA_DANG_NHAP;
        prefs(context).edit().remove(KEY_ID).apply();
    }

    /** Tài khoản đang đăng nhập, hoặc null nếu chưa đăng nhập. */
    @Nullable
    public static TaiKhoan layTaiKhoan(Context context) {
        long id = idTamThoi != CHUA_DANG_NHAP
                ? idTamThoi
                : prefs(context).getLong(KEY_ID, CHUA_DANG_NHAP);
        return id == CHUA_DANG_NHAP ? null : TaiKhoanDatabase.lay(context).timTheoId(id);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
