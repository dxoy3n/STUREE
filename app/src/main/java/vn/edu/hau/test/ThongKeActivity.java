package vn.edu.hau.test;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;

public class ThongKeActivity extends AppCompatActivity {

    private boolean dangXemThang = false;
    private ThongKeStore store;

    private TextView tvTongGio, tvChuoi, tvFilter, tvKhoangNgay, tvLoaiBieuDo, tvLauNhat, tvTrungBinh;
    private LinearLayout layoutBars, layoutLabels;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Dùng chung layout tuần (có sẵn layout_bars & layout_labels)
        setContentView(R.layout.activity_thongke_tuan);

        store = new ThongKeStore(this);

        tvTongGio = findViewById(R.id.tv_tong_gio);
        tvChuoi = findViewById(R.id.tv_chuoi);
        tvFilter = findViewById(R.id.tv_filter_tuan);
        tvKhoangNgay = findViewById(R.id.tv_khoang_ngay);
        tvLoaiBieuDo = findViewById(R.id.tv_loai_bieudo);
        tvLauNhat = findViewById(R.id.tv_lau_nhat);
        tvTrungBinh = findViewById(R.id.tv_trung_binh);
        layoutBars = findViewById(R.id.layout_bars);
        layoutLabels = findViewById(R.id.layout_labels);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Bấm vào nút lọc để chuyển đổi qua lại Tuần <-> Tháng
        tvFilter.setOnClickListener(v -> {
            dangXemThang = !dangXemThang;
            capNhatGiaoDien();
        });
        findViewById(R.id.nav_lichsu).setOnClickListener(v -> {
            startActivity(new Intent(this, LichSuActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        capNhatGiaoDien();
    }

    private void capNhatGiaoDien() {
        // 1. Tổng giờ học
        tvTongGio.setText(ThongKeStore.dinhDang(store.layTongMs()));

        // 2. Chuỗi điểm danh (đồng bộ từ MainActivity)
        SharedPreferences dd = getSharedPreferences("diemdanh", MODE_PRIVATE);
        int streak = 0;
        for (int i = 0; i < 7; i++) {
            if (dd.getBoolean("da_diem_danh_" + i, false)) streak++;
        }
        tvChuoi.setText(streak + " Ngày");

        // 3. Dữ liệu cột theo chế độ Tuần / Tháng
        long[] data = dangXemThang ? store.lay12ThangTrongNam() : store.lay7NgayTrongTuan();
        String[] labels = dangXemThang
                ? new String[]{"1","2","3","4","5","6","7","8","9","10","11","12"}
                : new String[]{"T2","T3","T4","T5","T6","T7","CN"};

        tvFilter.setText(dangXemThang ? "Tháng    ›" : "Tuần    ›");
        tvLoaiBieuDo.setText(dangXemThang ? "Tháng" : "Tuần");

        // 4. Tính Max & Trung bình
        long max = 0, sum = 0;
        int soCotCoDuLieu = 0;
        for (long val : data) {
            if (val > max) max = val;
            sum += val;
            if (val > 0) soCotCoDuLieu++;
        }
        long avg = soCotCoDuLieu > 0 ? sum / soCotCoDuLieu : 0;

        tvLauNhat.setText("Thời gian học lâu nhất: " + ThongKeStore.dinhDang(max));
        tvTrungBinh.setText("Thời gian học trung bình: " + ThongKeStore.dinhDang(avg));

        // 5. Vẽ lại các cột động (max cao 90dp)
        layoutBars.removeAllViews();
        layoutLabels.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        int barWidth = (int) ((dangXemThang ? 7 : 12) * density);
        int maxBarHeight = (int) (90 * density);

        for (int i = 0; i < data.length; i++) {
            FrameLayout cell = new FrameLayout(this);
            cell.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));

            View bar = new View(this);
            int h = max > 0 ? (int) ((data[i] * maxBarHeight) / max) : 0;
            if (h > 0 && h < (int)(6 * density)) h = (int)(6 * density); // tối thiểu 6dp nếu có học
            FrameLayout.LayoutParams barLp = new FrameLayout.LayoutParams(barWidth, Math.max(h, 0));
            barLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
            bar.setLayoutParams(barLp);
            bar.setBackgroundResource(R.drawable.bg_chart_bar);
            cell.addView(bar);
            layoutBars.addView(cell);

            TextView tvLbl = new TextView(this);
            tvLbl.setLayoutParams(new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            tvLbl.setGravity(Gravity.CENTER);
            tvLbl.setText(labels[i]);
            tvLbl.setTextSize(dangXemThang ? 10 : 8);
            tvLbl.setTextColor(0xFF777777);
            layoutLabels.addView(tvLbl);
        }
    }
}
