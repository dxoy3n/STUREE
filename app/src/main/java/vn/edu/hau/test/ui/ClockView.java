package vn.edu.hau.test.ui;

import android.content.Context;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.res.ResourcesCompat;

import java.util.Locale;

import vn.edu.hau.test.R;

/**
 * Đồng hồ đếm ngược: MM:SS, hoặc HH:MM:SS khi tổng phiên từ 60 phút trở lên.
 */
public class ClockView extends LinearLayout {

    private final FlipDigitView oGio, oPhut, oGiay;
    private final TextView dauHai1, dauHai2;
    private final float density;
    private boolean coGio = false;

    public ClockView(Context context) {
        this(context, null);
    }

    public ClockView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER);

        oGio = new FlipDigitView(context);
        oPhut = new FlipDigitView(context);
        oGiay = new FlipDigitView(context);
        dauHai1 = taoDauHaiCham(context);
        dauHai2 = taoDauHaiCham(context);

        addView(oGio);
        addView(dauHai1);
        addView(oPhut);
        addView(dauHai2);
        addView(oGiay);

        apDungKichThuoc();
    }

    /** Gọi một lần khi bắt đầu phiên, trước khi hiển thị thời gian. */
    public void setCoGio(boolean co) {
        if (co == coGio) return;
        coGio = co;
        apDungKichThuoc();
    }

    /** Hiển thị thời gian còn lại (ms). Các chữ số đổi sẽ tự lật. */
    public void hienThoiGian(long millis) {
        long tongGiay = Math.max(0, millis) / 1000;
        long gio = tongGiay / 3600;
        long phut = (tongGiay % 3600) / 60;
        long giay = tongGiay % 60;

        if (coGio) {
            oGio.datGiaTri(String.format(Locale.US, "%02d", gio));
        }
        oPhut.datGiaTri(String.format(Locale.US, "%02d", phut));
        oGiay.datGiaTri(String.format(Locale.US, "%02d", giay));
    }

    private TextView taoDauHaiCham(Context context) {
        TextView tv = new TextView(context);
        tv.setText(":");
        tv.setTypeface(ResourcesCompat.getFont(context, R.font.quicksand_bold));
        tv.setTextColor(0xFF3A2416);
        tv.setGravity(Gravity.CENTER);
        tv.setIncludeFontPadding(false);
        return tv;
    }

    private void apDungKichThuoc() {
        int hienGio = coGio ? VISIBLE : GONE;
        oGio.setVisibility(hienGio);
        dauHai1.setVisibility(hienGio);

        // Có giờ thì thu nhỏ ô để vừa màn hình. Chỉ MM:SS thì giữ kích thước cũ.
        int rong = coGio ? 88 : 150;
        int cao = coGio ? 150 : 180;
        float coChu = coGio ? 60f : 88f;
        float coDau = coGio ? 36f : 48f;

        FlipDigitView[] cacO = {oGio, oPhut, oGiay};
        for (FlipDigitView o : cacO) {
            o.setLayoutParams(new LayoutParams(dp(rong), dp(cao)));
            o.datCoChu(coChu);
        }

        dauHai1.setLayoutParams(lpDauHaiCham());
        dauHai2.setLayoutParams(lpDauHaiCham());
        dauHai1.setTextSize(TypedValue.COMPLEX_UNIT_SP, coDau);
        dauHai2.setTextSize(TypedValue.COMPLEX_UNIT_SP, coDau);
    }

    private LayoutParams lpDauHaiCham() {
        LayoutParams lp = new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        int leCach = dp(4);
        lp.setMargins(leCach, 0, leCach, 0);
        return lp;
    }

    private int dp(int value) {
        return Math.round(value * density);
    }
}