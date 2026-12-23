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
        return new Deadline(id, "Deadline " + id, han, 0);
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

        DeadlineLogic.sua(d, "Tên mới", BAY_GIO + 10, BAY_GIO);
        assertEquals("Tên mới", d.ten);
        assertEquals(Deadline.TrangThai.SAP_TOI, d.getTrangThai(BAY_GIO));
        assertEquals(50, DeadlineLogic.tinhNuocPhaiTru(tatCa, BAY_GIO + 10));
    }

    @Test
    public void suaTenDeadlineQuaHanKhongBiTruThem() {
        Deadline d = tao(1, BAY_GIO - 1);
        List<Deadline> tatCa = Arrays.asList(d);
        DeadlineLogic.tinhNuocPhaiTru(tatCa, BAY_GIO);
        DeadlineLogic.sua(d, "Tên mới", d.hanLuc, BAY_GIO);
        assertEquals(0, DeadlineLogic.tinhNuocPhaiTru(tatCa, BAY_GIO));
    }

    @Test
    public void chiHoanThanhDuocKhiChuaQuaHanVaMotLan() {
        Deadline d = tao(1, BAY_GIO + 1);
        assertTrue(DeadlineLogic.hoanThanh(d, BAY_GIO));
        assertFalse(DeadlineLogic.hoanThanh(d, BAY_GIO));
        assertFalse(DeadlineLogic.hoanThanh(tao(2, BAY_GIO), BAY_GIO));
        // Đã hoàn thành thì qua hạn cũng không bị trừ
        assertEquals(0, DeadlineLogic.tinhNuocPhaiTru(Arrays.asList(d), BAY_GIO + 100));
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
