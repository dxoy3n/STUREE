package vn.edu.hau.test;

import android.animation.ValueAnimator;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.view.View;
import android.widget.LinearLayout;
import androidx.activity.OnBackPressedCallback;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import vn.edu.hau.test.deadline.DeadlineStore;

public class VuonCayActivity extends AppCompatActivity {

    private ImageView imgThanhNho;
    private TextView tvTienDoCay;
    private ImageButton btnBack, btnTuoiCay;

    private int tienDo = 70;
    private float phanTramHienTai = 0.7f; // khớp với 0.7 trong XML

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vuoncay);

        imgThanhNho = findViewById(R.id.img_thanhnho);
        tvTienDoCay = findViewById(R.id.tv_tiendocay);
        btnBack = findViewById(R.id.btn_back);
        btnTuoiCay = findViewById(R.id.btn_tuoicay);

        capNhatTienDo(tienDo, false);

        btnBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        findViewById(R.id.btn_nhiemvu).setOnClickListener(v -> hienNhiemVu(true));

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (findViewById(R.id.panel_nhiemvu).getVisibility() == View.VISIBLE) {
                    hienNhiemVu(false); // đang ở nhiệm vụ thì về màn cây
                } else {
                    finish();
                }
            }
        });

        veNhiemVu();

        btnTuoiCay.setOnClickListener(v -> {
            if (tienDo < 100) {
                tienDo = Math.min(100, tienDo + 10);
                capNhatTienDo(tienDo, true);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Trừ nước các deadline vừa quá hạn trước khi hiện số nước
        new DeadlineStore(this).capNhatQuaHan();
        ((TextView) findViewById(R.id.tv_soluongnuoc))
                .setText(String.valueOf(new KhoNuoc(this).lay()));
    }

    private void capNhatTienDo(int phanTram, boolean coHieuUng) {
        tvTienDoCay.setText(getString(R.string.progress_format, phanTram));

        float dich = phanTram / 100f;
        if (!coHieuUng) {
            datChieuRong(dich);
            return;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(phanTramHienTai, dich);
        animator.setDuration(400);
        animator.addUpdateListener(a -> datChieuRong((float) a.getAnimatedValue()));
        animator.start();
    }

    // Đổi % chiều rộng của phần xanh (tương đương layout_constraintWidth_percent)
    private void datChieuRong(float phanTram) {
        phanTramHienTai = phanTram;
        ConstraintLayout.LayoutParams lp =
                (ConstraintLayout.LayoutParams) imgThanhNho.getLayoutParams();
        lp.matchConstraintPercentWidth = phanTram;
        imgThanhNho.setLayoutParams(lp);
    }
    private void hienNhiemVu(boolean hien) {
        findViewById(R.id.panel_nhiemvu).setVisibility(hien ? View.VISIBLE : View.GONE);
        findViewById(R.id.panel_cay).setVisibility(hien ? View.GONE : View.VISIBLE);
    }

    private void veNhiemVu() {
        String[] ten = getResources().getStringArray(R.array.garden_tasks);
        int[] thuong = {50, 2, 70, 50};
        boolean[] xong = {true, false, true, true}; // dữ liệu mẫu

        LinearLayout ds = findViewById(R.id.lv_nhiemvu);
        ds.removeAllViews();
        for (int i = 0; i < ten.length; i++) {
            View dong = getLayoutInflater().inflate(R.layout.item_nhiemvu, ds, false);
            ((TextView) dong.findViewById(R.id.tv_tennhiemvu)).setText(ten[i]);
            ((TextView) dong.findViewById(R.id.tv_thuong))
                    .setText(getString(R.string.reward_format, thuong[i]));
            ((ImageView) dong.findViewById(R.id.img_done))
                    .setImageResource(xong[i] ? R.drawable.img_done : R.drawable.img_undone);
            ds.addView(dong);
        }
    }
}