package vn.edu.hau.test;

import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.EditText;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

public class ChangePasswordActivity extends AppCompatActivity {

    private EditText edtHienTai, edtMoi, edtXacNhan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        edtHienTai = findViewById(R.id.edt_current_password);
        edtMoi = findViewById(R.id.edt_new_password);
        edtXacNhan = findViewById(R.id.edt_confirm_password);

        findViewById(R.id.btn_back1).setOnClickListener(v -> finish());

        gaiAnMatKhau(R.id.btn_toggle_current_password, edtHienTai);
        gaiAnMatKhau(R.id.btn_toggle_new_password, edtMoi);
        gaiAnMatKhau(R.id.btn_toggle_confirm_password, edtXacNhan);

        findViewById(R.id.btn_update_password).setOnClickListener(v -> capNhatMatKhau());
    }

    // Bấm icon mắt để hiện/ẩn mật khẩu
    private void gaiAnMatKhau(int idNut, EditText edt) {
        ImageButton btn = findViewById(idNut);
        btn.setOnClickListener(v -> {
            boolean dangAn = edt.getTransformationMethod() instanceof PasswordTransformationMethod;
            edt.setTransformationMethod(dangAn
                    ? HideReturnsTransformationMethod.getInstance()
                    : PasswordTransformationMethod.getInstance());
            edt.setSelection(edt.getText().length());
        });
    }

    private void capNhatMatKhau() {
        String hienTai = edtHienTai.getText().toString();
        String moi = edtMoi.getText().toString();
        String xacNhan = edtXacNhan.getText().toString();

        if (hienTai.isEmpty()) {
            edtHienTai.setError(getString(R.string.tk_loi_mat_khau_trong));
            return;
        }
        if (moi.isEmpty()) {
            edtMoi.setError(getString(R.string.tk_loi_mat_khau_trong));
            return;
        }
        if (moi.length() < 6) {
            edtMoi.setError(getString(R.string.tk_loi_mat_khau_ngan));
            return;
        }
        if (!moi.equals(xacNhan)) {
            edtXacNhan.setError(getString(R.string.tk_loi_khong_khop));
            return;
        }

        // TODO: kiểm tra mật khẩu hiện tại và lưu mật khẩu mới vào nơi bạn đang lưu tài khoản
        // (class TaiKhoan / PhienDangNhap). Mình chưa có code đó nên chưa làm được phần này.

        DialogUtil.hienThanhCong(this, R.string.st_password_updated, 2000, this::finish);
    }
}