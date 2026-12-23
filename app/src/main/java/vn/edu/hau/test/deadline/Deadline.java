package vn.edu.hau.test.deadline;

/** Một deadline. Các mốc thời gian là mili giây tính từ 1970. */
public class Deadline {

    public enum TrangThai { SAP_TOI, QUA_HAN, HOAN_THANH }

    public final long id;
    public final long taoLuc;
    public String ten;
    public long hanLuc;
    /** 0 = chưa hoàn thành. */
    public long hoanThanhLuc;
    /** Đã trừ nước cho lần quá hạn hiện tại chưa. */
    public boolean daTruNuoc;

    public Deadline(long id, String ten, long hanLuc, long taoLuc) {
        this.id = id;
        this.ten = ten;
        this.hanLuc = hanLuc;
        this.taoLuc = taoLuc;
    }

    public TrangThai getTrangThai(long bayGio) {
        if (hoanThanhLuc > 0) {
            return TrangThai.HOAN_THANH;
        }
        return hanLuc <= bayGio ? TrangThai.QUA_HAN : TrangThai.SAP_TOI;
    }

    /** Mốc dùng để sắp xếp và nhóm theo ngày trong danh sách. */
    public long getMocHienThi() {
        return hoanThanhLuc > 0 ? hoanThanhLuc : hanLuc;
    }
}
