package vn.edu.hau.test;

import android.animation.ValueAnimator;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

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

        btnBack.setOnClickListener(v -> finish());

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
}