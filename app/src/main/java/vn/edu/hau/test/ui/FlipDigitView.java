package vn.edu.hau.test.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.core.content.res.ResourcesCompat;

import vn.edu.hau.test.R;

/**
 * Một ô hiển thị 2 chữ số. Khi giá trị đổi, ô sẽ "lật" (gập đôi) như bảng đồng hồ lật.
 */
public class FlipDigitView extends FrameLayout {

    private static final long NUA_CU_LAT_MS = 180L; // thời gian mỗi nửa cú lật

    private final TextView tvSo;
    private String giaTriHienTai = "";
    private ObjectAnimator dangChay;

    public FlipDigitView(Context context) {
        this(context, null);
    }

    public FlipDigitView(Context context, AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;

        GradientDrawable nen = new GradientDrawable();
        nen.setColor(0xFFFFFBF2);
        nen.setCornerRadius(16 * density);
        setBackground(nen);
        setElevation(4 * density);

        tvSo = new TextView(context);
        tvSo.setTypeface(ResourcesCompat.getFont(context, R.font.quicksand_bold));
        tvSo.setTextColor(0xFF3A2416);
        tvSo.setGravity(Gravity.CENTER);
        tvSo.setIncludeFontPadding(false);
        addView(tvSo, new LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER));

        // Vạch ngang giữa ô, giống bảng lật
        View vach = new View(context);
        vach.setBackgroundColor(0x1A000000);
        addView(vach, new LayoutParams(
                LayoutParams.MATCH_PARENT, Math.round(2 * density), Gravity.CENTER));
    }

    public void datCoChu(float sp) {
        tvSo.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
    }

    /** Đặt giá trị mới. Nếu khác giá trị cũ thì chạy hiệu ứng lật. */
    public void datGiaTri(String giaTri) {
        if (giaTri.equals(giaTriHienTai)) return;
        huyCuLat();

        // Lần đầu hiển thị: không cần lật
        if (giaTriHienTai.isEmpty()) {
            tvSo.setText(giaTri);
            giaTriHienTai = giaTri;
            return;
        }

        // Nửa 1: gập ô cũ xuống 90 độ, đến khi ô "biến mất" thì đổi số
        dangChay = ObjectAnimator.ofFloat(this, View.ROTATION_X, 0f, 90f);
        dangChay.setDuration(NUA_CU_LAT_MS);
        dangChay.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                tvSo.setText(giaTri);
                giaTriHienTai = giaTri;

                // Nửa 2: mở ô mới từ -90 về 0 độ
                dangChay = ObjectAnimator.ofFloat(FlipDigitView.this, View.ROTATION_X, -90f, 0f);
                dangChay.setDuration(NUA_CU_LAT_MS);
                dangChay.start();
            }
        });
        dangChay.start();
    }

    private void huyCuLat() {
        if (dangChay != null) {
            dangChay.cancel();
            dangChay = null;
        }
        setRotationX(0f);
    }
}