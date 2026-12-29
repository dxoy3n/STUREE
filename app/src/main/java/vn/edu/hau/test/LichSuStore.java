package vn.edu.hau.test;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class LichSuStore {

    private static final String PREFS = "sturee_lichsu";
    private static final String KEY_DS = "danh_sach";
    private final SharedPreferences prefs;
    private final SimpleDateFormat fmt = new SimpleDateFormat("HH:mm  dd/MM/yyyy", Locale.getDefault());

    public static class MucLichSu {
        public final String loai;      // "cay" hoặc "pomodoro"
        public final String tieuDe;    // vd: "Chăm cây" / "Hoàn thành phiên Pomodoro"
        public final String moTa;      // vd: "Tưới cây cấp 1" / "Học tập trung"
        public final String thoiGian;  // vd: "08:15  29/12/2026"
        public final String phu;       // vd: "+ 50 nước" hoặc ""

        public MucLichSu(String loai, String tieuDe, String moTa, String thoiGian, String phu) {
            this.loai = loai;
            this.tieuDe = tieuDe;
            this.moTa = moTa;
            this.thoiGian = thoiGian;
            this.phu = phu;
        }
    }

    public LichSuStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    /** Thêm hoạt động mới lên đầu danh sách */
    public void them(String loai, String tieuDe, String moTa, String phu) {
        try {
            JSONArray cu = new JSONArray(prefs.getString(KEY_DS, "[]"));
            JSONObject moi = new JSONObject()
                    .put("loai", loai)
                    .put("tieuDe", tieuDe)
                    .put("moTa", moTa)
                    .put("thoiGian", fmt.format(new Date()))
                    .put("phu", phu == null ? "" : phu);

            JSONArray ketQua = new JSONArray();
            ketQua.put(moi);
            // Giữ tối đa 50 hoạt động gần nhất cho nhẹ máy
            for (int i = 0; i < Math.min(cu.length(), 49); i++) {
                ketQua.put(cu.getJSONObject(i));
            }
            prefs.edit().putString(KEY_DS, ketQua.toString()).apply();
        } catch (JSONException ignored) {}
    }

    public List<MucLichSu> layTatCa() {
        List<MucLichSu> ds = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(prefs.getString(KEY_DS, "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                ds.add(new MucLichSu(
                        o.optString("loai"),
                        o.optString("tieuDe"),
                        o.optString("moTa"),
                        o.optString("thoiGian"),
                        o.optString("phu")
                ));
            }
        } catch (JSONException ignored) {}
        return ds;
    }
}