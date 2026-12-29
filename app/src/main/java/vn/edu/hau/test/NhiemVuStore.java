package vn.edu.hau.test;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class NhiemVuStore {

    private static final String PREFS = "sturee_nhiemvu";
    private final SharedPreferences prefs;

    // Tên mã của 4 nhiệm vụ
    public static final String NV_PHIEN_HOC = "phien_hoc";          // cần 2 lần
    public static final String NV_THEM_DEADLINE = "them_deadline";  // cần 1 lần
    public static final String NV_XONG_DEADLINE = "xong_deadline";  // cần 1 lần
    public static final String NV_TUOI_CAY = "tuoi_cay";            // cần 1 lần

    public static final String[] KEYS = {
            NV_PHIEN_HOC, NV_THEM_DEADLINE, NV_XONG_DEADLINE, NV_TUOI_CAY
    };
    public static final int[] MUC_TIEU = {2, 1, 1, 1};

    public NhiemVuStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        resetNeuSangNgayMoi();
    }

    // Qua ngày mới tự xóa để người dùng làm lại từ đầu
    private void resetNeuSangNgayMoi() {
        String homNay = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String ngayCu = prefs.getString("ngay_luu", "");
        if (!homNay.equals(ngayCu)) {
            prefs.edit().clear().putString("ngay_luu", homNay).apply();
        }
    }

    // Gọi hàm này KHI người dùng vừa làm xong hành động
    public void tangTienDo(String key) {
        int hienTai = prefs.getInt("tiendo_" + key, 0);
        prefs.edit().putInt("tiendo_" + key, hienTai + 1).apply();
    }

    public int layTienDo(String key) {
        return prefs.getInt("tiendo_" + key, 0);
    }

    public boolean daHoanThanh(int index) {
        return layTienDo(KEYS[index]) >= MUC_TIEU[index];
    }

    public boolean daNhanThuong(int index) {
        return prefs.getBoolean("da_nhan_" + index, false);
    }

    public void danhDauDaNhan(int index) {
        prefs.edit().putBoolean("da_nhan_" + index, true).apply();
    }
}