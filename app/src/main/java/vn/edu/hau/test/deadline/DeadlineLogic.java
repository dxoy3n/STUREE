package vn.edu.hau.test.deadline;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Quy tắc của phần Deadline, không phụ thuộc Android để dễ viết unit test. */
public final class DeadlineLogic {

    public static final int NUOC_HOAN_THANH = 100;
    public static final int NUOC_QUA_HAN = 50;
    /** Nước cho mỗi giờ học không chọn deadline. */
    public static final int NUOC_MOI_GIO_TU_DO = 36;
    public static final long MS_PHUT = 60_000L;

    private DeadlineLogic() {
    }

    /** Sắp tới: gần hạn nhất lên đầu. Quá hạn và Đã hoàn thành: mới nhất lên đầu. */
    public static List<Deadline> loc(List<Deadline> tatCa, Deadline.TrangThai trangThai, long bayGio) {
        List<Deadline> ketQua = new ArrayList<>();
        for (Deadline d : tatCa) {
            if (d.getTrangThai(bayGio) == trangThai) {
                ketQua.add(d);
            }
        }
        Collections.sort(ketQua, (a, b) -> trangThai == Deadline.TrangThai.SAP_TOI
                ? Long.compare(a.getMocHienThi(), b.getMocHienThi())
                : Long.compare(b.getMocHienThi(), a.getMocHienThi()));
        return ketQua;
    }

    /** Đánh dấu các deadline vừa quá hạn và trả về tổng số nước phải trừ (mỗi lần quá hạn trừ một lần). */
    public static int tinhNuocPhaiTru(List<Deadline> tatCa, long bayGio) {
        int tong = 0;
        for (Deadline d : tatCa) {
            if (d.getTrangThai(bayGio) == Deadline.TrangThai.QUA_HAN && !d.daTruNuoc) {
                d.daTruNuoc = true;
                tong += NUOC_QUA_HAN;
            }
        }
        return tong;
    }

    /**
     * Cộng quãng thời gian vừa học vào deadline. Chỉ tính phần học trước hạn.
     * Đủ giờ thì deadline tự hoàn thành. Trả về true nếu vừa hoàn thành.
     */
    public static boolean ghiGioHoc(Deadline d, long batDau, long ketThuc) {
        if (d.hoanThanhLuc > 0 || d.daTruNuoc || d.phutCanHoc <= 0) {
            return false;
        }
        long hopLe = Math.min(ketThuc, d.hanLuc) - batDau;
        if (hopLe <= 0) {
            return false;
        }
        long conThieu = d.getConPhaiHocMs();
        if (hopLe < conThieu) {
            d.daHocMs += hopLe;
            return false;
        }
        d.daHocMs += conThieu;
        d.hoanThanhLuc = batDau + conThieu;
        return true;
    }

    /** Nước khi học tự do, tính theo tỉ lệ thời gian học và làm tròn xuống. */
    public static int nuocHocTuDo(long daHocMs) {
        return (int) (daHocMs * NUOC_MOI_GIO_TU_DO / (60 * MS_PHUT));
    }

    /** Từ giờ đến hạn có còn đủ thời gian để học hết số phút cần học không. */
    public static boolean duThoiGianHoc(Deadline cu, int phutCanHoc, long hanMoi, long bayGio) {
        if (cu != null && cu.phutCanHoc == phutCanHoc && cu.hanLuc == hanMoi) {
            return true;
        }
        long daHocMs = cu == null ? 0 : cu.daHocMs;
        return phutCanHoc * MS_PHUT - daHocMs <= hanMoi - bayGio;
    }

    /** Ví dụ: "45 phút", "2 giờ", "1 giờ 30 phút". */
    public static String dinhDangPhut(long tongPhut) {
        long gio = tongPhut / 60;
        long phut = tongPhut % 60;
        if (gio == 0) {
            return phut + " phút";
        }
        return phut == 0 ? gio + " giờ" : gio + " giờ " + phut + " phút";
    }

    /** Hạn mới phải ở tương lai, trừ khi giữ nguyên hạn cũ hoặc deadline đã hoàn thành. */
    public static boolean hanHopLe(Deadline cu, long hanMoi, long bayGio) {
        if (cu != null && (cu.hoanThanhLuc > 0 || cu.hanLuc == hanMoi)) {
            return true;
        }
        return hanMoi > bayGio;
    }

    /** Dời deadline quá hạn sang tương lai thì nó về Sắp tới; nếu lại quá hạn sẽ bị trừ lần nữa. */
    public static void sua(Deadline d, String ten, long hanMoi, int phutCanHoc, long bayGio) {
        d.ten = ten;
        d.phutCanHoc = phutCanHoc;
        d.hanLuc = hanMoi;
        if (d.getTrangThai(bayGio) == Deadline.TrangThai.SAP_TOI) {
            d.daTruNuoc = false;
        }
    }
}
