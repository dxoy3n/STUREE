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

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import vn.edu.hau.test.deadline.DeadlineActivity;
import vn.edu.hau.test.deadline.DeadlineStore;
import vn.edu.hau.test.taikhoanlog.LoginActivity;
import vn.edu.hau.test.taikhoanlog.PhienDangNhap;
import vn.edu.hau.test.taikhoanlog.TaiKhoan;

public class MainActivity extends AppCompatActivity {

    private static final String[] THU = {"T2", "T3", "T4", "T5", "T6", "T7", "CN"};

    private static final String PREFS = "diemdanh";
    private static final String KEY_SO_NGAY = "so_ngay_da_nhan";
    private static final String KEY_NGAY_CUOI = "ngay_diem_danh_cuoi";

    private static final int NUOC_DIEM_DANH = 10;

    private SharedPreferences prefs;
    private int soNgayDaNhan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Chưa đăng nhập thì chuyển sang màn Đăng nhập
        TaiKhoan taiKhoan = PhienDangNhap.layTaiKhoan(this);
        if (taiKhoan == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        soNgayDaNhan = prefs.getInt(KEY_SO_NGAY, 0);

        TextView tvHelloUser = findViewById(R.id.tv_hellouser);
        tvHelloUser.setText(getString(R.string.hello_format, taiKhoan.tenDangNhap));

        taoCacNgay();

        findViewById(R.id.btn_diemdanh).setOnClickListener(v -> diemDanh());

        findViewById(R.id.btn_vuoncay).setOnClickListener(v ->
                startActivity(new Intent(this, VuonCayActivity.class)));

        findViewById(R.id.btn_hoctap).setOnClickListener(v ->
                startActivity(new Intent(this, PomodoroSetupActivity.class)));

        findViewById(R.id.btn_deadline).setOnClickListener(v ->
                startActivity(new Intent(this, DeadlineActivity.class)));

        // findViewById(R.id.btn_thongke).setOnClickListener(...);

        // findViewById(R.id.btn_settings).setOnClickListener(...);

        // findViewById(R.id.btn_profile).setOnClickListener(...);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Trừ nước các deadline vừa quá hạn, kể cả khi chưa mở màn Deadline
        new DeadlineStore(this).capNhatQuaHan();
    }

    private void diemDanh() {
        String homNay = layNgayHienTai();

        if (homNay.equals(prefs.getString(KEY_NGAY_CUOI, ""))) {
            Toast.makeText(this, "Hôm nay bạn đã điểm danh rồi", Toast.LENGTH_SHORT).show();
            return;
        }
        if (soNgayDaNhan >= THU.length) {
            Toast.makeText(this, "Bạn đã nhận đủ quà tuần này", Toast.LENGTH_SHORT).show();
            return;
        }

        soNgayDaNhan++;
        prefs.edit()
                .putInt(KEY_SO_NGAY, soNgayDaNhan)
                .putString(KEY_NGAY_CUOI, homNay)
                .apply();

        new KhoNuoc(this).thayDoi(NUOC_DIEM_DANH);

        taoCacNgay();
        hienDialogNhanNuoc(NUOC_DIEM_DANH);
    }

    private String layNgayHienTai() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
    }

    // Vẽ lại hàng 7 ô ngày: ô nào đã nhận thì hiện dấu tích
    private void taoCacNgay() {
        LinearLayout container = findViewById(R.id.layout_ngay);
        container.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (int i = 0; i < THU.length; i++) {
            View item = inflater.inflate(R.layout.item_ngay, container, false);
            ((TextView) item.findViewById(R.id.tv_thu)).setText(THU[i]);

            if (i < soNgayDaNhan) {
                item.findViewById(R.id.ic_tick).setVisibility(View.VISIBLE);
            }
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