package vn.edu.hau.test.taikhoanlog;

import android.content.Intent;
import android.os.Bundle;
import android.widget.CheckBox;
import android.widget.EditText;

import vn.edu.hau.test.R;

/** Màn Đăng nhập. */
public class LoginActivity extends TaiKhoanBaseActivity {

    private CheckBox chkLuu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        datManHinh(R.layout.activity_login);
        chkLuu = findViewById(R.id.chk_remember);

        ganNutMat(R.id.btn_toggle_password, R.id.edt_password);
        ganNutMangXaHoi();
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_login).setOnClickListener(v -> dangNhap());
        findViewById(R.id.btn_forgot_password).setOnClickListener(v ->
                startActivity(new Intent(this, ForgotPasswordActivity.class)
                        .putExtra(EXTRA_EMAIL, layChu(R.id.edt_email).trim())));
        findViewById(R.id.btn_go_register).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    /** Vừa đổi mật khẩu xong thì quay về đây: điền sẵn email, chỉ cần nhập mật khẩu mới. */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        String email = intent.getStringExtra(EXTRA_EMAIL);
        if (email != null) {
            ((EditText) findViewById(R.id.edt_email)).setText(email);
            EditText edtMatKhau = findViewById(R.id.edt_password);
            edtMatKhau.setText("");
            edtMatKhau.requestFocus();
            chkLuu.setChecked(intent.getBooleanExtra(EXTRA_LUU, false));
        }
    }

    private void dangNhap() {
        if (!kiemTraEmail(R.id.edt_email)) {
            return;
        }
        String matKhau = layChu(R.id.edt_password);
        if (matKhau.isEmpty()) {
            baoLoi(R.id.edt_password, R.string.tk_loi_mat_khau_trong);
            return;
        }
        TaiKhoan taiKhoan = TaiKhoanDatabase.lay(this)
                .dangNhap(layChu(R.id.edt_email), matKhau);
        if (taiKhoan == null) {
            thongBao(R.string.tk_loi_dang_nhap);
            return;
        }
        vaoTrangChu(taiKhoan, chkLuu.isChecked());
    }
}
