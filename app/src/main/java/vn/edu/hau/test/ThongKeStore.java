package vn.edu.hau.test;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ThongKeStore {
    private static final String PREFS = "thong_ke";
    private final SharedPreferences prefs;
    private final SimpleDateFormat fmtNgay = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    public ThongKeStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Cộng thêm thời gian học (ms) cho hôm nay và tổng tất cả */
    public void congGioHoc(long soMs) {
        if (soMs <= 0) return;
        String keyNgay = "ngay_" + fmtNgay.format(new Date());
        long tong = prefs.getLong("tong_ms_hoc", 0) + soMs;
        long homNay = prefs.getLong(keyNgay, 0) + soMs;
        prefs.edit()
                .putLong("tong_ms_hoc", tong)
                .putLong(keyNgay, homNay)
                .apply();
    }

    public long layTongMs() {
        return prefs.getLong("tong_ms_hoc", 0);
    }

    /** Mảng 7 phần tử: T2 (0) -> CN (6) của tuần hiện tại */
    public long[] lay7NgayTrongTuan() {
        long[] res = new long[7];
        Calendar cal = Calendar.getInstance();
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
        for (int i = 0; i < 7; i++) {
            String key = "ngay_" + fmtNgay.format(cal.getTime());
            res[i] = prefs.getLong(key, 0);
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }
        return res;
    }

    /** Mảng 12 phần tử: Tháng 1 (0) -> Tháng 12 (11) của năm hiện tại */
    public long[] lay12ThangTrongNam() {
        long[] res = new long[12];
        int nam = Calendar.getInstance().get(Calendar.YEAR);
        for (String key : prefs.getAll().keySet()) {
            if (key.startsWith("ngay_" + nam + "-")) {
                try {
                    int thang = Integer.parseInt(key.substring(10, 12)); // 01..12
                    if (thang >= 1 && thang <= 12) {
                        res[thang - 1] += prefs.getLong(key, 0);
                    }
                } catch (Exception ignored) {}
            }
        }
        return res;
    }

    /** Format ms -> HH:mm:ss */
    public static String dinhDang(long ms) {
        long tongGiay = ms / 1000;
        long gio = tongGiay / 3600;
        long phut = (tongGiay % 3600) / 60;
        long giay = tongGiay % 60;
        return String.format(Locale.getDefault(), "%02d:%02d:%02d", gio, phut, giay);
    }

    // Chỉ thời gian học được tính cho deadline & thống kê, thời gian nghỉ thì không
}