package vn.edu.hau.test;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import vn.edu.hau.test.taikhoanlog.LoginActivity;
import vn.edu.hau.test.taikhoanlog.PhienDangNhap;

public class SettingsActivity extends AppCompatActivity {

    private TextView tvTenHienThi, tvNgonNguHienTai;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        tvTenHienThi = findViewById(R.id.tv_profile_name);
        tvNgonNguHienTai = findViewById(R.id.tv_language_value);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Thẻ profile và dòng "Tài khoản" đều mở trang tài khoản
        findViewById(R.id.card_profile).setOnClickListener(v ->
                startActivity(new Intent(this, PersonalInfoActivity.class)));
        findViewById(R.id.btn_account_security).setOnClickListener(v ->
                startActivity(new Intent(this, AccountSecurityActivity.class)));

        // Thông báo: tắt -> không phát chuông
        Switch swThongBao = findViewById(R.id.sw_notification);
        swThongBao.setChecked(Setting.thongBaoBat(this));
        swThongBao.setOnCheckedChangeListener((b, bat) -> Setting.datThongBao(this, bat));
        findViewById(R.id.row_notification).setOnClickListener(v -> swThongBao.toggle());

        // Âm thanh: tắt -> tắt nhạc nền (khi bạn thêm nhạc thì kiểm tra CaiDat.amThanhBat)
        Switch swAmThanh = findViewById(R.id.sw_sound);
        swAmThanh.setChecked(Setting.amThanhBat(this));
        swAmThanh.setOnCheckedChangeListener((b, bat) -> Setting.datAmThanh(this, bat));
        findViewById(R.id.row_sound).setOnClickListener(v -> swAmThanh.toggle());

        findViewById(R.id.btn_language).setOnClickListener(v -> hienChonNgonNgu());
        findViewById(R.id.btn_support).setOnClickListener(v -> hienFormHoTro());
        // Mục "Dữ liệu" để trống theo yêu cầu
        findViewById(R.id.btn_logout).setOnClickListener(v -> hienXacNhanDangXuat());
    }

    @Override
    protected void onResume() {
        super.onResume();
        tvTenHienThi.setText(HoSo.layTen(this));
        boolean tiengAnh = getResources().getConfiguration().getLocales().get(0).getLanguage().equals("en");
        tvNgonNguHienTai.setText(tiengAnh ? getString(R.string.st_lang_en) : getString(R.string.st_lang_vi));
    }

    // ===== NGÔN NGỮ =====
    private void hienChonNgonNgu() {
        String[] tenNgonNgu = {getString(R.string.st_lang_vi), getString(R.string.st_lang_en)};
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.st_choose_language)
                .setItems(tenNgonNgu, (d, viTri) -> {
                    String maNgonNgu = (viTri == 0) ? "vi" : "en";
                    // AppCompat tự tạo lại màn hình với ngôn ngữ mới
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(maNgonNgu));
                })
                .setNegativeButton(R.string.st_cancel, null)
                .show();
    }

    // ===== HỖ TRỢ =====
    private void hienFormHoTro() {
        Dialog dialog = DialogUtil.tao(this, R.layout.dialog_support);
        EditText edtNoiDung = dialog.findViewById(R.id.edt_support);

        dialog.findViewById(R.id.btn_cancel_support).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btn_send_support).setOnClickListener(v -> {
            if (edtNoiDung.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, R.string.st_support_empty, Toast.LENGTH_SHORT).show();
                return;
            }
            // TODO: gửi nội dung lên server/email khi có backend
            dialog.dismiss();
            DialogUtil.hienThanhCong(this, R.string.st_thanks, 2000, null);
        });
        dialog.show();
    }

    // ===== ĐĂNG XUẤT =====
    private void hienXacNhanDangXuat() {
        Dialog dialog = DialogUtil.tao(this, R.layout.dialog_logout);
        ((TextView) dialog.findViewById(R.id.tv_dialog_message)).setText(R.string.st_logout_confirm);
        ((TextView) dialog.findViewById(R.id.btn_cancel)).setText(R.string.st_cancel);
        ((TextView) dialog.findViewById(R.id.btn_confirm_logout)).setText(R.string.st_logout);

        dialog.findViewById(R.id.btn_cancel).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btn_confirm_logout).setOnClickListener(v -> {
            dialog.dismiss();
            PhienDangNhap.dangXuat(this);
            HoSo.xoa(this);
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
        dialog.show();
    }
}