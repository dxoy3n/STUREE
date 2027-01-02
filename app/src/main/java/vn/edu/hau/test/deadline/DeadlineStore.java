package vn.edu.hau.test.deadline;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import vn.edu.hau.test.DuLieuTaiKhoan;
import vn.edu.hau.test.KhoNuoc;
import vn.edu.hau.test.NhiemVuStore;

/** Lưu danh sách deadline trên máy (SharedPreferences, dạng JSON). */
public class DeadlineStore {

    private static final String PREFS = "deadline";
    private static final String KEY_DANH_SACH = "danh_sach";
    private static final String KEY_ID_KE_TIEP = "id_ke_tiep";

    private final SharedPreferences prefs;
    private final KhoNuoc khoNuoc;
    private final NhiemVuStore nhiemVuStore;
    private final List<Deadline> danhSach;

    public DeadlineStore(Context context) {
        prefs = DuLieuTaiKhoan.prefs(context, PREFS);
        khoNuoc = new KhoNuoc(context);
        nhiemVuStore = new NhiemVuStore(context);
        danhSach = doc();
    }

    public List<Deadline> layTatCa() {
        return danhSach;
    }

    public void them(String ten, long hanLuc, int phutCanHoc) {
        long id = prefs.getLong(KEY_ID_KE_TIEP, 1);
        danhSach.add(new Deadline(id, ten, hanLuc, phutCanHoc, System.currentTimeMillis()));
        prefs.edit().putLong(KEY_ID_KE_TIEP, id + 1).apply();
        luu();
    }

    public void sua(Deadline d, String ten, long hanLuc, int phutCanHoc) {
        DeadlineLogic.sua(d, ten, hanLuc, phutCanHoc, System.currentTimeMillis());
        luu();
    }

    public void xoa(Deadline d) {
        danhSach.remove(d);
        luu();
    }

    /** Trả về null nếu không có deadline này. */
    public Deadline tim(long id) {
        for (Deadline d : danhSach) {
            if (d.id == id) {
                return d;
            }
        }
        return null;
    }

    /** Các deadline có thể chọn khi vào phiên học: còn hạn và đã đặt thời gian cần học. */
    public List<Deadline> layCoTheHoc() {
        List<Deadline> ketQua = new ArrayList<>();
        for (Deadline d : DeadlineLogic.loc(danhSach, Deadline.TrangThai.SAP_TOI, System.currentTimeMillis())) {
            if (d.phutCanHoc > 0) {
                ketQua.add(d);
            }
        }
        return ketQua;
    }

    /** Ghi quãng thời gian vừa học. Đủ giờ thì hoàn thành, cộng nước và trả về true. */
    public boolean ghiGioHoc(Deadline d, long batDau, long ketThuc) {
        boolean vuaXong = DeadlineLogic.ghiGioHoc(d, batDau, ketThuc);
        luu();
        if (vuaXong) {
            khoNuoc.thayDoi(DeadlineLogic.NUOC_HOAN_THANH);
            nhiemVuStore.tangTienDo(NhiemVuStore.NV_XONG_DEADLINE);
        }
        return vuaXong;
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
                        o.getLong("hanLuc"), o.optInt("phutCanHoc", 0), o.getLong("taoLuc"));
                d.daHocMs = o.optLong("daHocMs", 0);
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
                        .put("phutCanHoc", d.phutCanHoc)
                        .put("daHocMs", d.daHocMs)
                        .put("hoanThanhLuc", d.hoanThanhLuc)
                        .put("daTruNuoc", d.daTruNuoc));
            }
        } catch (JSONException e) {
            throw new IllegalStateException("Không lưu được deadline", e);
        }
        prefs.edit().putString(KEY_DANH_SACH, mang.toString()).apply();
    }
}
