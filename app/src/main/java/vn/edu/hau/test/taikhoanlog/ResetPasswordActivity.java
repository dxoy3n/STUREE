package vn.edu.hau.test.taikhoanlog;

import android.os.Bundle;
import android.widget.CheckBox;

import vn.edu.hau.test.R;

/** Màn Tạo mật khẩu mới, chỉ mở được sau khi nhập đúng OTP. */
public class ResetPasswordActivity extends TaiKhoanBaseActivity {

    private static final long THOI_GIAN_THONG_BAO = 1500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        datManHinh(R.layout.activity_reset_password);

        ganNutMat(R.id.btn_toggle_new_password, R.id.edt_new_password);
        ganNutMat(R.id.btn_toggle_confirm_password, R.id.edt_confirm_password);
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_continue).setOnClickListener(v -> luuMatKhau());
    }

    private void luuMatKhau() {
        if (!kiemTraMatKhauMoi(R.id.edt_new_password)) {
            return;
        }
        String matKhau = layChu(R.id.edt_new_password);
        if (!matKhau.equals(layChu(R.id.edt_confirm_password))) {
            baoLoi(R.id.edt_confirm_password, R.string.tk_loi_khong_khop);
            return;
        }

        String email = getIntent().getStringExtra(EXTRA_EMAIL);
        TaiKhoanDatabase.lay(this).doiMatKhau(email, matKhau);

        hienDialog(R.layout.dialog_reset_success);
        CheckBox chkLuu = findViewById(R.id.chk_remember);
        handler.postDelayed(() -> startActivity(intentVeDangNhap()
                .putExtra(EXTRA_EMAIL, email)
                .putExtra(EXTRA_LUU, chkLuu.isChecked())), THOI_GIAN_THONG_BAO);
    }
}
