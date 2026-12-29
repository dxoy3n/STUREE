package vn.edu.hau.test;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import vn.edu.hau.test.deadline.PhienHocDeadline;
import vn.edu.hau.test.ui.ClockView;

public class PomodoroActivity extends AppCompatActivity {

    // ===== Cấu hình chu kỳ =====
    public static final int SO_PHIEN_MOI_CHU_KY = 4;
    public static final int PHUT_NGHI_NGAN = 5;
    public static final int PHUT_NGHI_DAI = 20;
    private static final int PHUT_HOC_MAC_DINH = 25;

    // Để test nhanh: đổi thành 1_000L (1 "phút" = 1 giây)
    private static final long MS_PHUT = 60_000L;

    /** Tổng thời lượng (phút) của 1 chu kỳ, gồm 4 phiên học, 3 lần nghỉ ngắn và 1 lần nghỉ dài. */
    public static int tongPhutChuKy(int phutMoiPhien) {
        return SO_PHIEN_MOI_CHU_KY * phutMoiPhien
                + (SO_PHIEN_MOI_CHU_KY - 1) * PHUT_NGHI_NGAN
                + PHUT_NGHI_DAI;
    }

    /** Một đoạn trong chu kỳ: phiên học hoặc nghỉ. */
    private static class DoanPhien {
        final boolean laNghi;
        final boolean laNghiDai;
        final long thoiLuongMs;
        final int phienThu; // phiên học thứ mấy trong chu kỳ (1..4)

        DoanPhien(boolean laNghi, boolean laNghiDai, long thoiLuongMs, int phienThu) {
            this.laNghi = laNghi;
            this.laNghiDai = laNghiDai;
            this.thoiLuongMs = thoiLuongMs;
            this.phienThu = phienThu;
        }
    }

    // ===== View =====
    private ClockView clock;
    private TextView tvLabel, tvEndsAt, tvQuote;
    private LinearProgressIndicator progressFocus;
    private LinearLayout layoutDots;
    private final List<TextView> dots = new ArrayList<>();
    private MaterialButton btnPause, btnThoat;
    private MaterialCardView btnReset;

    // ===== Trạng thái =====
    private List<DoanPhien> cacDoan;
    private long tongMs;          // tổng thời lượng cả chu kỳ (kể cả nghỉ)
    private long daTroiMs = 0;    // thời gian đã qua của các đoạn trước
    private int chiSoDoan = 0;    // đoạn hiện tại
    private long phaseMs;         // độ dài đoạn hiện tại
    private long remainingMs;     // còn lại của đoạn hiện tại
    private boolean isRunning = false;
    private boolean sessionDone = false;
    private CountDownTimer timer;
    private PhienHocDeadline phienHocDeadline;
    private long mocKetThucMs;    // thời điểm kết thúc của đoạn hiện tại

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pomodoro);

        bindViews();
        applyWindowInsets();
        setupQuote();
        setupListeners();
        phienHocDeadline = new PhienHocDeadline(this);
        // Giữ màn hình sáng để đồng hồ không bị hệ thống tạm ngưng giữa phiên
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        int phutHoc = getIntent().getIntExtra(
                PomodoroSetupActivity.EXTRA_PHIEN_MINUTES, PHUT_HOC_MAC_DINH);

        cacDoan = taoKeHoach(phutHoc);
        tongMs = 0;
        for (DoanPhien d : cacDoan) tongMs += d.thoiLuongMs;

        // Định dạng cố định theo thời lượng 1 phiên: từ 60 phút trở lên thì hiện giờ
        clock.setCoGio(phutHoc >= 60);
        taoDots();

        batDauDoan(0);
        startTimer();
    }

    private void bindViews() {
        clock = findViewById(R.id.clockView);
        tvLabel = findViewById(R.id.tvLabel);
        tvEndsAt = findViewById(R.id.tvEndsAt);
        tvQuote = findViewById(R.id.tvQuote);
        progressFocus = findViewById(R.id.progressFocus);
        layoutDots = findViewById(R.id.layoutDots);
        btnPause = findViewById(R.id.btnPause);
        btnReset = findViewById(R.id.btnReset);
        btnThoat = findViewById(R.id.btnThoat);
    }

    // Đẩy nội dung ra khỏi thanh trạng thái và thanh điều hướng (edge-to-edge)
    private void applyWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    private void setupQuote() {
        String[] quotes = getResources().getStringArray(R.array.pomodoro_quotes);
        tvQuote.setText(quotes[new Random().nextInt(quotes.length)]);
    }

    private void setupListeners() {
        btnPause.setOnClickListener(v -> {
            if (sessionDone) {
                finish();
                return;
            }
            if (isRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });

        btnReset.setOnClickListener(v -> resetSession());
        btnThoat.setOnClickListener(v -> finish());
    }

    // ===== Kế hoạch chu kỳ =====

    private List<DoanPhien> taoKeHoach(int phutHoc) {
        List<DoanPhien> ds = new ArrayList<>();
        for (int i = 1; i <= SO_PHIEN_MOI_CHU_KY; i++) {
            ds.add(new DoanPhien(false, false, phutHoc * MS_PHUT, i));

            boolean laPhienCuoi = (i == SO_PHIEN_MOI_CHU_KY);
            long thoiLuongNghi = (laPhienCuoi ? PHUT_NGHI_DAI : PHUT_NGHI_NGAN) * MS_PHUT;
            ds.add(new DoanPhien(true, laPhienCuoi, thoiLuongNghi, i));
        }
        return ds;
    }

    private void taoDots() {
        layoutDots.removeAllViews();
        dots.clear();
        int khoangCach = dp(6);

        for (int i = 0; i < SO_PHIEN_MOI_CHU_KY; i++) {
            TextView dot = new TextView(this);
            dot.setText("●");
            dot.setTextSize(14);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i > 0) lp.setMarginStart(khoangCach);
            dot.setLayoutParams(lp);
            layoutDots.addView(dot);
            dots.add(dot);
        }
    }

    // ===== Quản lý đoạn =====

    private void batDauDoan(int viTri) {
        chiSoDoan = viTri;
        phaseMs = cacDoan.get(viTri).thoiLuongMs;
        remainingMs = phaseMs;
        mocKetThucMs = System.currentTimeMillis() + remainingMs;
        capNhatGiaoDien();
    }

    private void startTimer() {
        if (isRunning || sessionDone || remainingMs <= 0) return;
        isRunning = true;
        mocKetThucMs = System.currentTimeMillis() + remainingMs;
        btnPause.setText(R.string.pomodoro_pause);

        timer = new CountDownTimer(remainingMs, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                ghiGioHoc(remainingMs - millisUntilFinished, System.currentTimeMillis());
                remainingMs = millisUntilFinished;
                capNhatGiaoDien();
            }

            @Override
            public void onFinish() {
                // Máy ngủ thì onFinish đến trễ, nên giờ học chỉ tính đến mốc kết thúc
                ghiGioHoc(remainingMs, Math.min(System.currentTimeMillis(), mocKetThucMs));
                phienHocDeadline.luu();
                remainingMs = 0;
                isRunning = false;
                capNhatGiaoDien();
                onDoanKetThuc();
            }
        }.start();
    }

    // Chỉ thời gian học được tính cho deadline & hồ sơ cá nhân, thời gian nghỉ thì không
    private void ghiGioHoc(long soMs, long ketThuc) {
        if (!cacDoan.get(chiSoDoan).laNghi) {
            phienHocDeadline.them(soMs, ketThuc);

            if (soMs > 0) {
                SharedPreferences tk = getSharedPreferences("thong_ke", MODE_PRIVATE);
                long tongCu = tk.getLong("tong_ms_hoc", 0);
                tk.edit().putLong("tong_ms_hoc", tongCu + soMs).apply();
            }
        }
    }

    private void pauseTimer() {
        if (timer != null) timer.cancel();
        phienHocDeadline.luu();
        isRunning = false;
        btnPause.setText(R.string.pomodoro_resume);
    }

    private void resetSession() {
        if (timer != null) timer.cancel();
        phienHocDeadline.datLai();
        isRunning = false;
        sessionDone = false;
        daTroiMs = 0;
        batDauDoan(0);
        btnPause.setText(R.string.pomodoro_resume);
    }

    // Hết một đoạn: còn đoạn sau thì chạy tiếp, hết thì kết thúc chu kỳ
    private void onDoanKetThuc() {
        daTroiMs += phaseMs;
        DoanPhien d = cacDoan.get(chiSoDoan);
        if (!d.laNghi) {
            // Cộng tiến độ nhiệm vụ ngay khi học xong 1 phiên
            new NhiemVuStore(this).tangTienDo(NhiemVuStore.NV_PHIEN_HOC);
            new LichSuStore(this).them("pomodoro", "Hoàn thành phiên Pomodoro", "Phiên học #" + d.phienThu, "");
            if (d.phienThu == SO_PHIEN_MOI_CHU_KY) phienHocDeadline.hocXongPhien();
        }
        if (chiSoDoan + 1 >= cacDoan.size()) {
            onSessionDone();
            return;
        }
        batDauDoan(chiSoDoan + 1);
        startTimer();
    }

    private void onSessionDone() {
        sessionDone = true;
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        remainingMs = 0;
        tvLabel.setText(R.string.session_done);
        btnPause.setText(R.string.btn_done);
        clock.hienThoiGian(0);
        progressFocus.setProgress(100);
    }

    // ===== Cập nhật giao diện =====

    private void capNhatGiaoDien() {
        DoanPhien d = cacDoan.get(chiSoDoan);
        int labelRes = d.laNghiDai ? R.string.label_long_break
                : (d.laNghi ? R.string.label_break : R.string.label_study);
        tvLabel.setText(labelRes);

        clock.hienThoiGian(remainingMs);

        int phanTram = (int) ((phaseMs - remainingMs) * 100 / phaseMs);
        progressFocus.setProgress(Math.max(0, Math.min(100, phanTram)));

        capNhatDots();
        capNhatKetThuc();
    }

    // Thời điểm kết thúc của đoạn hiện tại: phiên học thì báo "Phiên học...", nghỉ thì báo "Nghỉ..."
    private void capNhatKetThuc() {
        String gio = new SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(new Date(mocKetThucMs));
        DoanPhien d = cacDoan.get(chiSoDoan);
        int resId = d.laNghi
                ? R.string.break_ends_format
                : R.string.pomodoro_session_ends_format;
        tvEndsAt.setText(getString(resId, gio));
    }

    // Chấm đỏ = phiên học hiện tại (1..4), các chấm còn lại màu nhạt
    private void capNhatDots() {
        int phienHienTai = cacDoan.get(chiSoDoan).phienThu - 1;
        for (int i = 0; i < dots.size(); i++) {
            dots.get(i).setTextColor(getColor(i == phienHienTai
                    ? R.color.dot_active
                    : R.color.pomodoro_dot_inactive));
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onPause() {
        phienHocDeadline.luu();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        phienHocDeadline.dong();
        super.onDestroy();
    }
}