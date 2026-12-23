package vn.edu.hau.test.deadline;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Quy tắc của phần Deadline, không phụ thuộc Android để dễ viết unit test. */
public final class DeadlineLogic {

    public static final int NUOC_HOAN_THANH = 1050;
    public static final int NUOC_QUA_HAN = 50;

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

    /** Chỉ hoàn thành được khi chưa quá hạn. */
    public static boolean hoanThanh(Deadline d, long bayGio) {
        if (d.getTrangThai(bayGio) != Deadline.TrangThai.SAP_TOI) {
            return false;
        }
        d.hoanThanhLuc = bayGio;
        return true;
    }

    /** Hạn mới phải ở tương lai, trừ khi giữ nguyên hạn cũ hoặc deadline đã hoàn thành. */
    public static boolean hanHopLe(Deadline cu, long hanMoi, long bayGio) {
        if (cu != null && (cu.hoanThanhLuc > 0 || cu.hanLuc == hanMoi)) {
            return true;
        }
        return hanMoi > bayGio;
    }

    /** Dời deadline quá hạn sang tương lai thì nó về Sắp tới; nếu lại quá hạn sẽ bị trừ lần nữa. */
    public static void sua(Deadline d, String ten, long hanMoi, long bayGio) {
        d.ten = ten;
        d.hanLuc = hanMoi;
        if (d.getTrangThai(bayGio) == Deadline.TrangThai.SAP_TOI) {
            d.daTruNuoc = false;
        }
    }
}
