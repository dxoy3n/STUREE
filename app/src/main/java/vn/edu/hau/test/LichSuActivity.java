package vn.edu.hau.test;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;

import java.util.List;

public class LichSuActivity extends AppCompatActivity {

    private TextView tvTongGio, tvChuoi;
    private LinearLayout layoutLichSu;
    private Typeface fontBold, fontRegular;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lichsuhoctap);

        fontBold = ResourcesCompat.getFont(this, R.font.quicksand_bold);
        fontRegular = ResourcesCompat.getFont(this, R.font.quicksand_regular);

        tvTongGio = findViewById(R.id.tv_tong_gio);
        tvChuoi = findViewById(R.id.tv_chuoi);
        layoutLichSu = findViewById(R.id.layout_lichsu);

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Chuyển sang màn Biểu đồ học tập
        findViewById(R.id.nav_thongke).setOnClickListener(v -> {
            startActivity(new Intent(this, ThongKeActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        capNhatGiaoDien();
    }

    private void capNhatGiaoDien() {
        // 1. Tổng giờ học & chuỗi điểm danh
        tvTongGio.setText(ThongKeStore.dinhDang(new ThongKeStore(this).layTongMs()));

        SharedPreferences dd = getSharedPreferences("diemdanh", MODE_PRIVATE);
        int streak = 0;
        for (int i = 0; i < 7; i++) {
            if (dd.getBoolean("da_diem_danh_" + i, false)) streak++;
        }
        tvChuoi.setText(streak + " Ngày");

        // 2. Vẽ danh sách hoạt động thật
        layoutLichSu.removeAllViews();
        List<LichSuStore.MucLichSu> ds = new LichSuStore(this).layTatCa();
        float d = getResources().getDisplayMetrics().density;

        if (ds.isEmpty()) {
            TextView tvTrong = new TextView(this);
            tvTrong.setText("Chưa có hoạt động nào. Hãy học 1 phiên Pomodoro hoặc tưới cây nhé!");
            tvTrong.setTypeface(fontRegular);
            tvTrong.setTextSize(13);
            tvTrong.setTextColor(0xFF777777);
            tvTrong.setGravity(Gravity.CENTER);
            int pad = (int) (20 * d);
            tvTrong.setPadding(pad, pad, pad, pad);
            layoutLichSu.addView(tvTrong);
            return;
        }

        for (int i = 0; i < ds.size(); i++) {
            LichSuStore.MucLichSu muc = ds.get(i);
            layoutLichSu.addView(taoDong(muc, d));

            if (i < ds.size() - 1) {
                View line = new View(this);
                line.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, (int) (1 * d)));
                line.setBackgroundColor(0xFFE8E2C8);
                layoutLichSu.addView(line);
            }
        }
    }

    private View taoDong(LichSuStore.MucLichSu muc, float d) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padV = (int) (10 * d);
        row.setPadding(0, padV, 0, padV);

        ImageView icon = new ImageView(this);
        int size = (int) (28 * d);
        icon.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        icon.setImageResource("cay".equals(muc.loai) ? R.drawable.ic_leaf : R.drawable.ic_earphones);
        row.addView(icon);

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lpCol = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lpCol.setMarginStart((int) (10 * d));
        textCol.setLayoutParams(lpCol);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(muc.tieuDe);
        tvTitle.setTypeface(fontBold);
        tvTitle.setTextSize(14);
        tvTitle.setTextColor(0xFF354A37);
        textCol.addView(tvTitle);

        TextView tvDesc = new TextView(this);
        tvDesc.setText(muc.moTa);
        tvDesc.setTypeface(fontRegular);
        tvDesc.setTextSize(12);
        tvDesc.setTextColor(0xFF777777);
        textCol.addView(tvDesc);

        TextView tvTime = new TextView(this);
        tvTime.setText("◷  " + muc.thoiGian);
        tvTime.setTypeface(fontRegular);
        tvTime.setTextSize(11);
        tvTime.setTextColor(0xFF999999);
        LinearLayout.LayoutParams lpTime = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpTime.topMargin = (int) (4 * d);
        tvTime.setLayoutParams(lpTime);
        textCol.addView(tvTime);

        row.addView(textCol);

        if (!muc.phu.isEmpty()) {
            TextView tvPhu = new TextView(this);
            tvPhu.setText(muc.phu);
            tvPhu.setTypeface(fontBold);
            tvPhu.setTextSize(12);
            tvPhu.setTextColor(0xFF75B94E);
            row.addView(tvPhu);
        }

        return row;
    }
}