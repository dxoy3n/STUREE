package vn.edu.hau.test.taikhoanlog;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.annotation.Nullable;

/** Nhớ ai đang đăng nhập. Chỉ lưu id tài khoản, không lưu mật khẩu. */
public final class PhienDangNhap {

    private static final String PREFS = "phien_dang_nhap";
    private static final String KEY_ID = "id_tai_khoan";
    /** Tài khoản đăng nhập gần nhất, giữ lại cả khi không tick "Lưu mật khẩu". */
    private static final String KEY_ID_GAN_NHAT = "id_gan_nhat";
    private static final long CHUA_DANG_NHAP = -1;

    /** Dùng khi không tick "Lưu mật khẩu": mất khi app tắt hẳn. */
    private static long idTamThoi = CHUA_DANG_NHAP;

    private PhienDangNhap() {
    }

    public static void dangNhap(Context context, TaiKhoan taiKhoan, boolean luu) {
        dangXuat(context);
        idTamThoi = taiKhoan.id;
        SharedPreferences.Editor editor = prefs(context).edit();
        editor.putLong(KEY_ID_GAN_NHAT, taiKhoan.id);
        if (luu) {
            editor.putLong(KEY_ID, taiKhoan.id);
        }
        editor.apply();
    }

    /** Màn Cài đặt gọi hàm này khi người dùng xác nhận đăng xuất, rồi mở LoginActivity. */
    public static void dangXuat(Context context) {
        idTamThoi = CHUA_DANG_NHAP;
        prefs(context).edit().remove(KEY_ID).apply();
    }

    /** Tài khoản đang đăng nhập, hoặc null nếu chưa đăng nhập. */
    @Nullable
    public static TaiKhoan layTaiKhoan(Context context) {
        long id = layId(context);
        return id == CHUA_DANG_NHAP ? null : TaiKhoanDatabase.lay(context).timTheoId(id);
    }

    /**
     * Id để chọn đúng kho dữ liệu. Phiên đã mất (Android tắt app khi đang học dở) thì dùng
     * tài khoản gần nhất, để giờ học không bị ghi nhầm chỗ.
     */
    public static long layIdDuLieu(Context context) {
        long id = layId(context);
        return id != CHUA_DANG_NHAP ? id : prefs(context).getLong(KEY_ID_GAN_NHAT, CHUA_DANG_NHAP);
    }

    private static long layId(Context context) {
        return idTamThoi != CHUA_DANG_NHAP
                ? idTamThoi
                : prefs(context).getLong(KEY_ID, CHUA_DANG_NHAP);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
