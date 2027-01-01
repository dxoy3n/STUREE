package vn.edu.hau.test;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileName, tvLevel, tvStreak, tvStudyTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvProfileName = findViewById(R.id.tv_profile_name);
        tvLevel = findViewById(R.id.tv_level);
        tvStreak = findViewById(R.id.tv_streak);
        tvStudyTime = findViewById(R.id.tv_study_time);

        // Mũi tên quay lại góc trên bên trái
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Tab "Trang chủ" ở dưới: quay về MainActivity
        findViewById(R.id.btn_home).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        capNhatThongTin();
    }

    private void capNhatThongTin() {
        // 1. Tên hiển thị (đồng bộ trực tiếp với HoSo / SettingsActivity)
        tvProfileName.setText(HoSo.layTen(this));

        // 2. Cấp cây (đồng bộ trực tiếp từ VuonCayActivity)
        int cap = getSharedPreferences("sturee_cay", MODE_PRIVATE).getInt("cap_da_mo", 1);
        tvLevel.setText(getString(R.string.level_format, cap));

        // 3. Chuỗi điểm danh (đếm số ngày đã điểm danh trong tuần từ MainActivity)
        SharedPreferences ddPrefs = getSharedPreferences("diemdanh", MODE_PRIVATE);
        int soNgay = 0;
        for (int i = 0; i < 7; i++) {
            if (ddPrefs.getBoolean("da_diem_danh_" + i, false)) {
                soNgay++;
            }
        }
        tvStreak.setText(getString(R.string.streak_format, soNgay));

        // 4. Tổng thời gian học (đồng bộ trực tiếp từ PomodoroActivity)
        long tongMs = getSharedPreferences("thong_ke", MODE_PRIVATE).getLong("tong_ms_hoc", 0);
        long tongGiay = tongMs / 1000;
        long gio = tongGiay / 3600;
        long phut = (tongGiay % 3600) / 60;
        long giay = tongGiay % 60;
        tvStudyTime.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", gio, phut, giay));
    }
}