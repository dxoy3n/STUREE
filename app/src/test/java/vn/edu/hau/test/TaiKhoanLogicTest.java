package vn.edu.hau.test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import vn.edu.hau.test.taikhoanlog.TaiKhoanLogic;

public class TaiKhoanLogicTest {

    @Test
    public void emailHopLe() {
        assertTrue(TaiKhoanLogic.emailHopLe("namyejun@gmail.com"));
        assertTrue(TaiKhoanLogic.emailHopLe("a.b+c@sv.hau.edu.vn"));
        assertFalse(TaiKhoanLogic.emailHopLe("namyejun"));
        assertFalse(TaiKhoanLogic.emailHopLe("nam@gmail"));
        assertFalse(TaiKhoanLogic.emailHopLe("nam yejun@gmail.com"));
    }

    @Test
    public void chuanHoaEmail() {
        assertEquals("an@gmail.com", TaiKhoanLogic.chuanHoaEmail("  An@Gmail.com "));
    }

    @Test
    public void cheEmail() {
        assertEquals("nam*****@gmail.com", TaiKhoanLogic.cheEmail("namyejun@gmail.com"));
        assertEquals("a*****@gmail.com", TaiKhoanLogic.cheEmail("an@gmail.com"));
        assertEquals("*****@gmail.com", TaiKhoanLogic.cheEmail("a@gmail.com"));
    }

    @Test
    public void otpLuonCo4So() {
        for (int i = 0; i < 1000; i++) {
            assertTrue(TaiKhoanLogic.taoOtp().matches("[0-9]{4}"));
        }
    }

    @Test
    public void matKhau() {
        String muoi = TaiKhoanLogic.taoMuoi();
        String maBam = TaiKhoanLogic.bamMatKhau("matkhau1", muoi);
        assertTrue(TaiKhoanLogic.dungMatKhau("matkhau1", muoi, maBam));
        assertFalse(TaiKhoanLogic.dungMatKhau("matkhau2", muoi, maBam));
        assertNotEquals(maBam, TaiKhoanLogic.bamMatKhau("matkhau1", TaiKhoanLogic.taoMuoi()));
    }
}
