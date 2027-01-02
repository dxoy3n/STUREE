package vn.edu.hau.test;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

import vn.edu.hau.test.deadline.DeadlineActivity;
import vn.edu.hau.test.deadline.DeadlineStore;
import vn.edu.hau.test.taikhoanlog.LoginActivity;
import vn.edu.hau.test.taikhoanlog.PhienDangNhap;
import vn.edu.hau.test.taikhoanlog.TaiKhoan;

public class MainActivity extends AppCompatActivity {


    private static final String PREFS = "diemdanh";
    private static final String KEY_TUAN_LUU = "tuan_hien_tai";
    private static final int NUOC_DIEM_DANH = 10;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Bản cũ lưu dữ liệu chung cho cả máy: chuyển sang tài khoản một lần duy nhất
        DuLieuTaiKhoan.chuyenDuLieuCu(this);

        // Chưa đăng nhập thì chuyển sang màn Đăng nhập
        TaiKhoan taiKhoan = PhienDangNhap.layTaiKhoan(this);
        if (taiKhoan == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        prefs = DuLieuTaiKhoan.prefs(this, PREFS);
        kiemTraResetTuanMoi();

        taoCacNgay();

        // Lời chào dùng tên hiển thị (đã đổi trong Tài khoản nếu có)
        capNhatLoiChao();

        findViewById(R.id.btn_diemdanh).setOnClickListener(v -> diemDanh());

        findViewById(R.id.btn_settings).setOnClickListener(v ->
                startActivity(new Intent(this, SettingsActivity.class)));

        findViewById(R.id.btn_vuoncay).setOnClickListener(v ->
                startActivity(new Intent(this, VuonCayActivity.class)));

        findViewById(R.id.btn_hoctap).setOnClickListener(v ->
                startActivity(new Intent(this, PomodoroSetupActivity.class)));

        findViewById(R.id.btn_deadline).setOnClickListener(v ->
                startActivity(new Intent(this, DeadlineActivity.class)));

        findViewById(R.id.btn_thongke).setOnClickListener(v ->
                startActivity(new Intent(this, ThongKeActivity.class)));

        // ===== Mở trang cá nhân =====
        // Avatar góc trên bên trái
        findViewById(R.id.img_avt).setOnClickListener(v -> moTrangCaNhan());
        // Tab "Trang cá nhân" ở dưới cùng
        findViewById(R.id.btn_profile).setOnClickListener(v -> moTrangCaNhan());
    }

    private void moTrangCaNhan() {
        startActivity(new Intent(this, ProfileActivity.class));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Kiểm tra lại nếu mở app qua đêm / sang tuần mới
        kiemTraResetTuanMoi();
        taoCacNgay();
        capNhatLoiChao();

        // Trừ nước các deadline vừa quá hạn, kể cả khi chưa mở màn Deadline
        new DeadlineStore(this).capNhatQuaHan();
    }

    private void capNhatLoiChao() {
        TextView tvHelloUser = findViewById(R.id.tv_hellouser);
        tvHelloUser.setText(getString(R.string.hello_format, HoSo.layTen(this)));
    }

    // Sang tuần mới (tính từ Thứ 2) thì tự động xóa dấu tích cũ
    private void kiemTraResetTuanMoi() {
        String tuanNay = layMaTuanHienTai();
        String tuanCu = prefs.getString(KEY_TUAN_LUU, "");
        if (!tuanNay.equals(tuanCu)) {
            prefs.edit().clear().putString(KEY_TUAN_LUU, tuanNay).apply();
        }
    }

    private void diemDanh() {
        kiemTraResetTuanMoi();
        int chiSoHomNay = layChiSoThuHomNay();
        String keyHomNay = "da_diem_danh_" + chiSoHomNay;

        if (prefs.getBoolean(keyHomNay, false)) {
            Toast.makeText(this, R.string.dd_da_diem_danh, Toast.LENGTH_SHORT).show();
            return;
        }

        prefs.edit().putBoolean(keyHomNay, true).apply();
        new KhoNuoc(this).thayDoi(NUOC_DIEM_DANH);

        taoCacNgay();
        hienDialogNhanNuoc(NUOC_DIEM_DANH);
    }

    // Lấy mã tuần theo chuẩn Việt Nam (bắt đầu từ Thứ 2)
    private String layMaTuanHienTai() {
        Calendar cal = Calendar.getInstance();
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        cal.setMinimalDaysInFirstWeek(4);
        int nam = cal.getWeekYear();
        int tuan = cal.get(Calendar.WEEK_OF_YEAR);
        return nam + "-W" + tuan;
    }

    // Đổi ngày thực tế sang chỉ số mảng THU: T2=0, T3=1, ..., T7=5, CN=6
    private int layChiSoThuHomNay() {
        int day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        return (day == Calendar.SUNDAY) ? 6 : (day - Calendar.MONDAY);
    }

    // Vẽ lại hàng 7 ô ngày: ô nào đã điểm danh trong tuần này thì hiện dấu tích
    private void taoCacNgay() {
        LinearLayout container = findViewById(R.id.layout_ngay);
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        String[] thu = getResources().getStringArray(R.array.day_short);
        for (int i = 0; i < thu.length; i++) {
            View item = inflater.inflate(R.layout.item_ngay, container, false);
            ((TextView) item.findViewById(R.id.tv_thu)).setText(thu[i]);

            boolean daDiemDanh = prefs.getBoolean("da_diem_danh_" + i, false);
            item.findViewById(R.id.ic_tick).setVisibility(daDiemDanh ? View.VISIBLE : View.GONE);

            container.addView(item);
        }
    }

    private void hienDialogNhanNuoc(int soGiot) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_noti);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        ((TextView) dialog.findViewById(R.id.tv_noti))
                .setText(getString(R.string.got_water_format, soGiot));
        dialog.show();

        int rong = (int) (getResources().getDisplayMetrics().widthPixels * 0.8);
        dialog.getWindow().setLayout(rong, ViewGroup.LayoutParams.WRAP_CONTENT);

        new Handler(Looper.getMainLooper()).postDelayed(dialog::dismiss, 2000);
    }
}