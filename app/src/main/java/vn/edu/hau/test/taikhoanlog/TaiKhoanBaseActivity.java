package vn.edu.hau.test.taikhoanlog;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.IdRes;
import androidx.annotation.LayoutRes;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import vn.edu.hau.test.MainActivity;
import vn.edu.hau.test.R;

/** Phần dùng chung của các màn đăng nhập, đăng ký, quên mật khẩu, OTP, tạo mật khẩu mới. */
public abstract class TaiKhoanBaseActivity extends AppCompatActivity {

    protected static final String EXTRA_EMAIL = "email";
    protected static final String EXTRA_LUU = "luu_mat_khau";

    protected final Handler handler = new Handler(Looper.getMainLooper());
    private Dialog dialogDangMo;

    /** Đặt layout, chừa chỗ cho thanh trạng thái, thanh điều hướng và bàn phím. */
    protected void datManHinh(@LayoutRes int layout) {
        setContentView(layout);
        View goc = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(goc, (v, insets) -> {
            Insets vien = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(vien.left, vien.top, vien.right, vien.bottom);
            return insets;
        });
        // Nền các màn này luôn trắng nên biểu tượng trên thanh trạng thái phải luôn tối màu
        WindowCompat.getInsetsController(getWindow(), goc).setAppearanceLightStatusBars(true);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        dongDialog();
        super.onDestroy();
    }

    protected String layChu(@IdRes int id) {
        return ((EditText) findViewById(id)).getText().toString();
    }

    /** Hiện lỗi ngay tại ô nhập và đưa con trỏ về ô đó. */
    protected void baoLoi(@IdRes int idO, @StringRes int loi) {
        EditText o = findViewById(idO);
        o.setError(getString(loi));
        o.requestFocus();
    }

    protected void thongBao(@StringRes int noiDung) {
        Toast.makeText(this, noiDung, Toast.LENGTH_SHORT).show();
    }

    /** Kiểm tra ô email. Trả về false và báo lỗi nếu bỏ trống hoặc sai dạng. */
    protected boolean kiemTraEmail(@IdRes int idO) {
        String email = layChu(idO).trim();
        if (email.isEmpty()) {
            baoLoi(idO, R.string.tk_loi_email_trong);
        } else if (!TaiKhoanLogic.emailHopLe(email)) {
            baoLoi(idO, R.string.tk_loi_email_sai);
        } else {
            return true;
        }
        return false;
    }

    /** Kiểm tra mật khẩu mới (khi đăng ký hoặc đặt lại). */
    protected boolean kiemTraMatKhauMoi(@IdRes int idO) {
        String matKhau = layChu(idO);
        if (matKhau.isEmpty()) {
            baoLoi(idO, R.string.tk_loi_mat_khau_trong);
        } else if (matKhau.length() < TaiKhoanLogic.MAT_KHAU_TOI_THIEU) {
            baoLoi(idO, R.string.tk_loi_mat_khau_ngan);
        } else {
            return true;
        }
        return false;
    }

    /** Bấm icon mắt để hiện hoặc ẩn mật khẩu. */
    protected void ganNutMat(@IdRes int idNut, @IdRes int idO) {
        ImageButton nut = findViewById(idNut);
        EditText o = findViewById(idO);
        nut.setOnClickListener(v -> {
            boolean dangAn = o.getTransformationMethod() != null;
            int conTro = o.getSelectionEnd();
            o.setTransformationMethod(
                    dangAn ? null : PasswordTransformationMethod.getInstance());
            o.setSelection(conTro);
            nut.setImageResource(dangAn
                    ? R.drawable.btn_toggle_password_on
                    : R.drawable.btn_toggle_password_off);
        });
    }

    /** Facebook, Google, Apple cần đăng ký ứng dụng với từng hãng nên tạm thời chỉ báo. */
    protected void ganNutMangXaHoi() {
        View.OnClickListener dangPhatTrien = v -> thongBao(R.string.tk_dang_phat_trien);
        findViewById(R.id.btn_facebook).setOnClickListener(dangPhatTrien);
        findViewById(R.id.btn_google).setOnClickListener(dangPhatTrien);
        findViewById(R.id.btn_apple).setOnClickListener(dangPhatTrien);
    }

    /** Vào Trang chủ và đóng hết các màn tài khoản, để nút Back không quay lại đây. */
    protected void vaoTrangChu(TaiKhoan taiKhoan, boolean luu) {
        PhienDangNhap.dangNhap(this, taiKhoan, luu);
        startActivity(new Intent(this, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }

    /** Quay về màn Đăng nhập đang có sẵn bên dưới và đóng các màn nằm trên nó. */
    protected Intent intentVeDangNhap() {
        return new Intent(this, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
    }

    /** Hiện hộp thoại không tắt được bằng tay; màn hình tự đóng nó. */
    protected void hienDialog(@LayoutRes int layout) {
        dongDialog();
        dialogDangMo = new Dialog(this);
        dialogDangMo.setContentView(layout);
        dialogDangMo.setCancelable(false);
        dialogDangMo.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialogDangMo.show();
        int rong = (int) (getResources().getDisplayMetrics().widthPixels * 0.8);
        dialogDangMo.getWindow().setLayout(rong, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    protected void dongDialog() {
        if (dialogDangMo != null) {
            dialogDangMo.dismiss();
            dialogDangMo = null;
        }
    }
}
