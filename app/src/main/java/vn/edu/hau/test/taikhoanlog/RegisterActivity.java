package vn.edu.hau.test.taikhoanlog;

import android.os.Bundle;
import android.widget.CheckBox;

import vn.edu.hau.test.R;

/** Màn Đăng ký. Đăng ký xong thì vào thẳng Trang chủ. */
public class RegisterActivity extends TaiKhoanBaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        datManHinh(R.layout.activity_register);

        ganNutMat(R.id.btn_toggle_password, R.id.edt_password);
        ganNutMangXaHoi();
        findViewById(R.id.btn_register).setOnClickListener(v -> dangKy());
        findViewById(R.id.btn_go_login).setOnClickListener(v ->
                startActivity(intentVeDangNhap()));
    }

    private void dangKy() {
        String ten = layChu(R.id.edt_username).trim().replaceAll("\\s+", " ");
        if (ten.isEmpty()) {
            baoLoi(R.id.edt_username, R.string.tk_loi_ten_trong);
            return;
        }
        if (!kiemTraEmail(R.id.edt_email) || !kiemTraMatKhauMoi(R.id.edt_password)) {
            return;
        }

        String email = layChu(R.id.edt_email);
        TaiKhoanDatabase db = TaiKhoanDatabase.lay(this);
        if (db.tenDaDung(ten)) {
            baoLoi(R.id.edt_username, R.string.tk_loi_ten_da_dung);
            return;
        }
        if (db.timTheoEmail(email) != null) {
            baoLoi(R.id.edt_email, R.string.tk_loi_email_da_dung);
            return;
        }

        TaiKhoan taiKhoan = db.dangKy(ten, email, layChu(R.id.edt_password));
        thongBao(R.string.tk_dang_ky_xong);
        CheckBox chkLuu = findViewById(R.id.chk_remember);
        vaoTrangChu(taiKhoan, chkLuu.isChecked());
    }
}
