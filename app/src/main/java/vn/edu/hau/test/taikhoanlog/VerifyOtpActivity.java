package vn.edu.hau.test.taikhoanlog;

import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import vn.edu.hau.test.R;

/**
 * Màn nhập OTP. App chưa có server gửi email nên mã được tạo ngay trên máy
 * và hiện ở dòng "Mã demo". Khi có server, chỉ cần thay hàm guiMa().
 */
public class VerifyOtpActivity extends TaiKhoanBaseActivity {

    private static final long CHO_GUI_LAI = 30_000;
    private static final long THOI_GIAN_XAC_THUC = 1000;
    private static final long THOI_GIAN_THONG_BAO = 1200;
    private static final String KEY_MA = "ma";
    private static final String KEY_GUI_LAI_LUC = "gui_lai_luc";

    private final Runnable demNguoc = this::capNhatDemNguoc;

    private EditText[] cacO;
    private String email;
    private String ma;
    private long guiLaiLuc;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        datManHinh(R.layout.activity_verify_otp);

        email = getIntent().getStringExtra(EXTRA_EMAIL);
        ((TextView) findViewById(R.id.tv_otp_email)).setText(
                getString(R.string.tk_otp_gui_toi, TaiKhoanLogic.cheEmail(email)));

        cacO = new EditText[]{findViewById(R.id.edt_otp_1), findViewById(R.id.edt_otp_2),
                findViewById(R.id.edt_otp_3), findViewById(R.id.edt_otp_4)};
        for (int i = 0; i < cacO.length; i++) {
            ganChuyenO(i);
        }

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_verify_otp).setOnClickListener(v -> xacThuc());
        findViewById(R.id.btn_resend_otp).setOnClickListener(v -> {
            xoaCacO();
            guiMa();
            thongBao(R.string.tk_otp_da_gui_lai);
        });

        if (savedInstanceState == null) {
            guiMa();
        } else {
            ma = savedInstanceState.getString(KEY_MA);
            guiLaiLuc = savedInstanceState.getLong(KEY_GUI_LAI_LUC);
            hienMa();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_MA, ma);
        outState.putLong(KEY_GUI_LAI_LUC, guiLaiLuc);
    }

    /** Tạo mã mới (mã cũ hết tác dụng) và đếm lại 30 giây. */
    private void guiMa() {
        ma = TaiKhoanLogic.taoOtp();
        guiLaiLuc = SystemClock.elapsedRealtime() + CHO_GUI_LAI;
        hienMa();
    }

    private void hienMa() {
        ((TextView) findViewById(R.id.tv_demo_otp)).setText(getString(R.string.tk_otp_demo, ma));
        capNhatDemNguoc();
    }

    private void capNhatDemNguoc() {
        handler.removeCallbacks(demNguoc);
        long conLai = guiLaiLuc - SystemClock.elapsedRealtime();
        boolean hetGio = conLai <= 0;
        findViewById(R.id.tv_resend_label).setVisibility(hetGio ? View.GONE : View.VISIBLE);
        findViewById(R.id.tv_countdown).setVisibility(hetGio ? View.GONE : View.VISIBLE);
        findViewById(R.id.btn_resend_otp).setVisibility(hetGio ? View.VISIBLE : View.GONE);
        if (!hetGio) {
            ((TextView) findViewById(R.id.tv_countdown)).setText(
                    getString(R.string.tk_otp_giay, (conLai + 999) / 1000));
            handler.postDelayed(demNguoc, (conLai - 1) % 1000 + 1);
        }
    }

    /** Nhập xong một số thì nhảy sang ô sau; bấm xóa ở ô trống thì lùi về ô trước. */
    private void ganChuyenO(int viTri) {
        cacO[viTri].addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (s.length() == 1 && viTri < cacO.length - 1 && cacO[viTri].hasFocus()) {
                    cacO[viTri + 1].requestFocus();
                }
            }
        });
        cacO[viTri].setOnKeyListener((v, phim, suKien) -> {
            if (phim == KeyEvent.KEYCODE_DEL && suKien.getAction() == KeyEvent.ACTION_DOWN
                    && viTri > 0 && cacO[viTri].length() == 0) {
                cacO[viTri - 1].setText("");
                cacO[viTri - 1].requestFocus();
                return true;
            }
            return false;
        });
    }

    private void xoaCacO() {
        for (EditText o : cacO) {
            o.setText("");
        }
        cacO[0].requestFocus();
    }

    private void xacThuc() {
        StringBuilder maNhap = new StringBuilder();
        for (EditText o : cacO) {
            maNhap.append(o.getText());
        }
        if (maNhap.length() < cacO.length) {
            thongBao(R.string.tk_loi_otp_thieu);
            return;
        }

        hienDialog(R.layout.dialog_verifying);
        handler.postDelayed(() -> {
            if (!maNhap.toString().equals(ma)) {
                dongDialog();
                xoaCacO();
                thongBao(R.string.tk_loi_otp_sai);
                return;
            }
            hienDialog(R.layout.dialog_verify_success);
            handler.postDelayed(() -> {
                startActivity(new Intent(this, ResetPasswordActivity.class)
                        .putExtra(EXTRA_EMAIL, email));
                finish();
            }, THOI_GIAN_THONG_BAO);
        }, THOI_GIAN_XAC_THUC);
    }
}
