package vn.edu.hau.test.taikhoanlog;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;

import vn.edu.hau.test.R;

/** Màn Quên mật khẩu: nhập email đã đăng ký để nhận mã OTP. */
public class ForgotPasswordActivity extends TaiKhoanBaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        datManHinh(R.layout.activity_forgot_password);

        if (savedInstanceState == null) {
            ((EditText) findViewById(R.id.edt_email))
                    .setText(getIntent().getStringExtra(EXTRA_EMAIL));
        }
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_continue).setOnClickListener(v -> tiepTuc());
        findViewById(R.id.btn_go_register).setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
            finish();
        });
    }

    private void tiepTuc() {
        if (!kiemTraEmail(R.id.edt_email)) {
            return;
        }
        TaiKhoan taiKhoan = TaiKhoanDatabase.lay(this).timTheoEmail(layChu(R.id.edt_email));
        if (taiKhoan == null) {
            baoLoi(R.id.edt_email, R.string.tk_loi_email_chua_dang_ky);
            return;
        }
        startActivity(new Intent(this, VerifyOtpActivity.class)
                .putExtra(EXTRA_EMAIL, taiKhoan.email));
    }
}
