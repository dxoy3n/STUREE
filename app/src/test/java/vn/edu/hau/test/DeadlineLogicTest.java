package vn.edu.hau.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import vn.edu.hau.test.deadline.Deadline;
import vn.edu.hau.test.deadline.DeadlineLogic;

public class DeadlineLogicTest {

    private static final long BAY_GIO = 1_000_000;

    private static Deadline tao(long id, long han) {
        return new Deadline(id, "Deadline " + id, han, 1, 0);
    }

    @Test
    public void locDungTabVaSapXep() {
        Deadline xa = tao(1, BAY_GIO + 200), gan = tao(2, BAY_GIO + 100);
        Deadline treLau = tao(3, BAY_GIO - 200), vuaTre = tao(4, BAY_GIO);
        Deadline xong = tao(5, BAY_GIO - 300);
        xong.hoanThanhLuc = BAY_GIO - 400;
        List<Deadline> tatCa = Arrays.asList(xa, gan, treLau, vuaTre, xong);

        assertEquals(Arrays.asList(gan, xa),
                DeadlineLogic.loc(tatCa, Deadline.TrangThai.SAP_TOI, BAY_GIO));
        assertEquals(Arrays.asList(vuaTre, treLau),
                DeadlineLogic.loc(tatCa, Deadline.TrangThai.QUA_HAN, BAY_GIO));
        assertEquals(Arrays.asList(xong),
                DeadlineLogic.loc(tatCa, Deadline.TrangThai.HOAN_THANH, BAY_GIO));
    }

    @Test
    public void quaHanChiTruNuocMotLan() {
        List<Deadline> tatCa = Arrays.asList(tao(1, BAY_GIO - 1), tao(2, BAY_GIO - 2), tao(3, BAY_GIO + 1));
        assertEquals(100, DeadlineLogic.tinhNuocPhaiTru(tatCa, BAY_GIO));
        assertEquals(0, DeadlineLogic.tinhNuocPhaiTru(tatCa, BAY_GIO));
    }

    @Test
    public void doiHanSangTuongLaiRoiLaiQuaHanThiTruTiep() {
        Deadline d = tao(1, BAY_GIO - 1);
        List<Deadline> tatCa = Arrays.asList(d);
        DeadlineLogic.tinhNuocPhaiTru(tatCa, BAY_GIO);

        DeadlineLogic.sua(d, "Tên mới", BAY_GIO + 10, 1, BAY_GIO);
        assertEquals("Tên mới", d.ten);
        assertEquals(Deadline.TrangThai.SAP_TOI, d.getTrangThai(BAY_GIO));
        assertEquals(50, DeadlineLogic.tinhNuocPhaiTru(tatCa, BAY_GIO + 10));
    }

    @Test
    public void suaTenDeadlineQuaHanKhongBiTruThem() {
        Deadline d = tao(1, BAY_GIO - 1);
        List<Deadline> tatCa = Arrays.asList(d);
        DeadlineLogic.tinhNuocPhaiTru(tatCa, BAY_GIO);
        DeadlineLogic.sua(d, "Tên mới", d.hanLuc, 1, BAY_GIO);
        assertEquals(0, DeadlineLogic.tinhNuocPhaiTru(tatCa, BAY_GIO));
    }

    @Test
    public void hocDuGioTruocHanThiTuHoanThanh() {
        Deadline d = tao(1, BAY_GIO + 200_000);
        assertFalse(DeadlineLogic.ghiGioHoc(d, BAY_GIO, BAY_GIO + 40_000));
        assertEquals(20_000, d.getConPhaiHocMs());
        // Phiên sau cộng dồn với phiên trước, xong đúng lúc đủ giờ
        assertTrue(DeadlineLogic.ghiGioHoc(d, BAY_GIO + 100_000, BAY_GIO + 150_000));
        assertEquals(BAY_GIO + 120_000, d.hoanThanhLuc);
        assertEquals(60_000, d.daHocMs);
        // Không cộng thưởng lần hai, qua hạn cũng không bị trừ
        assertFalse(DeadlineLogic.ghiGioHoc(d, BAY_GIO + 150_000, BAY_GIO + 160_000));
        assertEquals(0, DeadlineLogic.tinhNuocPhaiTru(Arrays.asList(d), BAY_GIO + 300_000));
    }

    @Test
    public void chiTinhPhanHocTruocHan() {
        Deadline d = tao(1, BAY_GIO + 30_000);
        assertFalse(DeadlineLogic.ghiGioHoc(d, BAY_GIO, BAY_GIO + 90_000));
        assertEquals(30_000, d.daHocMs);
        assertEquals(50, DeadlineLogic.tinhNuocPhaiTru(Arrays.asList(d), BAY_GIO + 90_000));
        assertFalse(DeadlineLogic.ghiGioHoc(d, BAY_GIO + 90_000, BAY_GIO + 190_000));
        assertEquals(30_000, d.daHocMs);
    }

    @Test
    public void kiemTraDuThoiGianHocTruocHan() {
        assertTrue(DeadlineLogic.duThoiGianHoc(null, 1, BAY_GIO + 60_000, BAY_GIO));
        assertFalse(DeadlineLogic.duThoiGianHoc(null, 1, BAY_GIO + 59_999, BAY_GIO));
        Deadline d = tao(1, BAY_GIO + 10);
        assertTrue(DeadlineLogic.duThoiGianHoc(d, 1, d.hanLuc, BAY_GIO)); // chỉ đổi tên
        assertFalse(DeadlineLogic.duThoiGianHoc(d, 2, d.hanLuc, BAY_GIO));
        d.daHocMs = 50_000;
        assertTrue(DeadlineLogic.duThoiGianHoc(d, 1, BAY_GIO + 10_000, BAY_GIO));
    }

    @Test
    public void nuocHocTuDo() {
        assertEquals(36, DeadlineLogic.nuocHocTuDo(60 * 60_000));
        assertEquals(54, DeadlineLogic.nuocHocTuDo(90 * 60_000));
        assertEquals(0, DeadlineLogic.nuocHocTuDo(60_000)); // 0,6 làm tròn xuống
    }

    @Test
    public void dinhDangPhut() {
        assertEquals("0 phút", DeadlineLogic.dinhDangPhut(0));
        assertEquals("2 giờ", DeadlineLogic.dinhDangPhut(120));
        assertEquals("1 giờ 30 phút", DeadlineLogic.dinhDangPhut(90));
    }

    @Test
    public void kiemTraHan() {
        Deadline quaHan = tao(1, BAY_GIO - 5);
        assertFalse(DeadlineLogic.hanHopLe(null, BAY_GIO, BAY_GIO));
        assertTrue(DeadlineLogic.hanHopLe(null, BAY_GIO + 1, BAY_GIO));
        assertTrue(DeadlineLogic.hanHopLe(quaHan, quaHan.hanLuc, BAY_GIO));
        assertFalse(DeadlineLogic.hanHopLe(quaHan, BAY_GIO - 1, BAY_GIO));
        quaHan.hoanThanhLuc = BAY_GIO - 6;
        assertTrue(DeadlineLogic.hanHopLe(quaHan, BAY_GIO - 1, BAY_GIO));
    }
}
