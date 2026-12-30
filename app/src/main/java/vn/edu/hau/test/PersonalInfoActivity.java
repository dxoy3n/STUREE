package vn.edu.hau.test;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.Locale;

public class PersonalInfoActivity extends AppCompatActivity {

    private EditText edtTen, edtNgaySinh, edtSdt, edtEmail;
    private RadioGroup rgGioiTinh;
    private RadioButton rbNu, rbNam, rbKhac;

    private String ngaySinhIso = ""; // yyyy-MM-dd, "" nếu chưa chọn

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_personal_info);

        edtTen = findViewById(R.id.edt_username);
        edtNgaySinh = findViewById(R.id.edt_birth_date);
        edtSdt = findViewById(R.id.edt_phone);
        edtEmail = findViewById(R.id.edt_email);
        rgGioiTinh = findViewById(R.id.rg_gender);
        rbNu = findViewById(R.id.rb_female);
        rbNam = findViewById(R.id.rb_male);
        rbKhac = findViewById(R.id.rb_other);

        hienThongTin();

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_edit_profile).setOnClickListener(v -> luu());

        // Chạm vào ô ngày sinh hoặc icon lịch đều mở bảng chọn ngày
        View.OnClickListener moLich = v -> moChonNgaySinh();
        edtNgaySinh.setOnClickListener(moLich);
        findViewById(R.id.btn_date_picker).setOnClickListener(moLich);
    }

    private void hienThongTin() {
        edtTen.setText(HoSo.layTen(this));
        edtEmail.setText(HoSo.layEmail(this));
        edtSdt.setText(HoSo.laySdt(this));

        ngaySinhIso = HoSo.layNgaySinh(this);
        hienNgaySinh();

        switch (HoSo.layGioiTinh(this)) {
            case HoSo.GIOI_TINH_NU:   rbNu.setChecked(true); break;
            case HoSo.GIOI_TINH_NAM:  rbNam.setChecked(true); break;
            case HoSo.GIOI_TINH_KHAC: rbKhac.setChecked(true); break;
            default:                  rgGioiTinh.clearCheck();
        }
    }

    private void hienNgaySinh() {
        if (ngaySinhIso.isEmpty()) {
            edtNgaySinh.setText("");
            return;
        }
        String[] p = ngaySinhIso.split("-"); // yyyy-MM-dd
        edtNgaySinh.setText(String.format(Locale.US, "%s/%s/%s", p[2], p[1], p[0]));
    }

    private void moChonNgaySinh() {
        Calendar cal = Calendar.getInstance();
        int nam = cal.get(Calendar.YEAR);
        int thang = cal.get(Calendar.MONTH);
        int ngay = cal.get(Calendar.DAY_OF_MONTH);

        if (!ngaySinhIso.isEmpty()) {
            String[] p = ngaySinhIso.split("-");
            nam = Integer.parseInt(p[0]);
            thang = Integer.parseInt(p[1]) - 1; // Calendar đếm tháng từ 0
            ngay = Integer.parseInt(p[2]);
        }

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, y, m, d) -> {
                    ngaySinhIso = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
                    hienNgaySinh();
                },
                nam, thang, ngay);
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis()); // không chọn ngày tương lai
        dialog.show();
    }

    private void luu() {
        String ten = edtTen.getText().toString().trim();
        String sdt = edtSdt.getText().toString().trim();

        if (ten.isEmpty()) {
            edtTen.setError(getString(R.string.st_name_empty));
            return;
        }
        if (!sdt.isEmpty() && !sdt.matches("\\d{9,11}")) {
            edtSdt.setError(getString(R.string.pi_phone_invalid));
            return;
        }

        HoSo.luu(this, ten, sdt, ngaySinhIso, layGioiTinhDangChon());
        DialogUtil.hienThanhCong(this, R.string.st_saved, 1500, this::finish);
    }

    private String layGioiTinhDangChon() {
        int id = rgGioiTinh.getCheckedRadioButtonId();
        if (id == R.id.rb_female) return HoSo.GIOI_TINH_NU;
        if (id == R.id.rb_male) return HoSo.GIOI_TINH_NAM;
        if (id == R.id.rb_other) return HoSo.GIOI_TINH_KHAC;
        return "";
    }
}