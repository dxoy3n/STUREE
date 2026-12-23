package vn.edu.hau.test.deadline;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import vn.edu.hau.test.KhoNuoc;

/** Lưu danh sách deadline trên máy (SharedPreferences, dạng JSON). */
public class DeadlineStore {

    private static final String PREFS = "deadline";
    private static final String KEY_DANH_SACH = "danh_sach";
    private static final String KEY_ID_KE_TIEP = "id_ke_tiep";

    private final SharedPreferences prefs;
    private final KhoNuoc khoNuoc;
    private final List<Deadline> danhSach;

    public DeadlineStore(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        khoNuoc = new KhoNuoc(context);
        danhSach = doc();
    }

    public List<Deadline> layTatCa() {
        return danhSach;
    }

    public void them(String ten, long hanLuc) {
        long id = prefs.getLong(KEY_ID_KE_TIEP, 1);
        danhSach.add(new Deadline(id, ten, hanLuc, System.currentTimeMillis()));
        prefs.edit().putLong(KEY_ID_KE_TIEP, id + 1).apply();
        luu();
    }

    public void sua(Deadline d, String ten, long hanLuc) {
        DeadlineLogic.sua(d, ten, hanLuc, System.currentTimeMillis());
        luu();
    }

    public void xoa(Deadline d) {
        danhSach.remove(d);
        luu();
    }

    /** Hoàn thành và cộng nước. Trả về false nếu deadline vừa quá hạn. */
    public boolean hoanThanh(Deadline d) {
        if (!DeadlineLogic.hoanThanh(d, System.currentTimeMillis())) {
            return false;
        }
        luu();
        khoNuoc.thayDoi(DeadlineLogic.NUOC_HOAN_THANH);
        return true;
    }

    /** Trừ nước cho các deadline vừa quá hạn. */
    public void capNhatQuaHan() {
        int nuocPhaiTru = DeadlineLogic.tinhNuocPhaiTru(danhSach, System.currentTimeMillis());
        if (nuocPhaiTru > 0) {
            luu();
            khoNuoc.thayDoi(-nuocPhaiTru);
        }
    }

    private List<Deadline> doc() {
        List<Deadline> ketQua = new ArrayList<>();
        try {
            JSONArray mang = new JSONArray(prefs.getString(KEY_DANH_SACH, "[]"));
            for (int i = 0; i < mang.length(); i++) {
                JSONObject o = mang.getJSONObject(i);
                Deadline d = new Deadline(o.getLong("id"), o.getString("ten"),
                        o.getLong("hanLuc"), o.getLong("taoLuc"));
                d.hoanThanhLuc = o.getLong("hoanThanhLuc");
                d.daTruNuoc = o.getBoolean("daTruNuoc");
                ketQua.add(d);
            }
        } catch (JSONException e) {
            throw new IllegalStateException("Dữ liệu deadline bị hỏng", e);
        }
        return ketQua;
    }

    private void luu() {
        JSONArray mang = new JSONArray();
        try {
            for (Deadline d : danhSach) {
                mang.put(new JSONObject()
                        .put("id", d.id)
                        .put("ten", d.ten)
                        .put("hanLuc", d.hanLuc)
                        .put("taoLuc", d.taoLuc)
                        .put("hoanThanhLuc", d.hoanThanhLuc)
                        .put("daTruNuoc", d.daTruNuoc));
            }
        } catch (JSONException e) {
            throw new IllegalStateException("Không lưu được deadline", e);
        }
        prefs.edit().putString(KEY_DANH_SACH, mang.toString()).apply();
    }
}
