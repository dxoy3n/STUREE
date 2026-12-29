package vn.edu.hau.test;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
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
import java.util.Date;
import java.util.Locale;
import java.util.Random;

import vn.edu.hau.test.deadline.PhienHocDeadline;
import vn.edu.hau.test.ui.ClockView;

public class CustomSessionActivity extends AppCompatActivity {

    public static final String EXTRA_STUDY_MINUTES = PomodoroSetupActivity.EXTRA_STUDY_MINUTES;
    public static final String EXTRA_BREAK_MINUTES = PomodoroSetupActivity.EXTRA_BREAK_MINUTES;
    private static final int DEFAULT_STUDY_MINUTES = 30;

    // Để test nhanh: đổi thành 1_000L (1 "phút" = 1 giây)
    private static final long MS_PHUT = 60_000L;

    // ===== View (dùng chung layout activity_pomodoro) =====
    private ClockView clock;
    private TextView tvLabel, tvEndsAt, tvQuote;
    private LinearProgressIndicator progressFocus;
    private LinearLayout layoutDots;
    private MaterialButton btnPause, btnThoat;
    private MaterialCardView btnReset;

    // ===== Trạng thái =====
    private long studyMs;
    private long breakMs;
    private long phaseMs;        // độ dài đoạn hiện tại
    private long remainingMs;    // còn lại của đoạn hiện tại
    private long mocKetThucMs;   // thời điểm kết thúc của đoạn hiện tại
    private boolean isBreak = false;
    private boolean isRunning = false;
    private boolean sessionDone = false;
    private CountDownTimer timer;
    private PhienHocDeadline phienHocDeadline;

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

        // Tự chọn không dùng chấm chu kỳ
        layoutDots.setVisibility(View.GONE);

        int studyMin = getIntent().getIntExtra(EXTRA_STUDY_MINUTES, DEFAULT_STUDY_MINUTES);
        int breakMin = getIntent().getIntExtra(EXTRA_BREAK_MINUTES, 0);
        studyMs = Math.max(1, studyMin) * MS_PHUT;
        breakMs = Math.max(0, breakMin) * MS_PHUT;

        // Định dạng cố định theo thời lượng phiên học: từ 60 phút trở lên thì hiện giờ
        clock.setCoGio(studyMin >= 60);

        batDauDoan(false);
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

    // ===== Quản lý đoạn học / nghỉ =====

    private void batDauDoan(boolean nghi) {
        isBreak = nghi;
        phaseMs = nghi ? breakMs : studyMs;
        remainingMs = phaseMs;
        mocKetThucMs = System.currentTimeMillis() + remainingMs;
        capNhatGiaoDien();
    }

    private void startTimer() {
        if (isRunning || sessionDone || remainingMs <= 0) return;
        isRunning = true;
        // Tính lại mốc kết thúc khi bấm tiếp tục, để tạm dừng không làm sai giờ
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

    // Chỉ thời gian học được tính cho deadline & thống kê, thời gian nghỉ thì không
    private void ghiGioHoc(long soMs, long ketThuc) {
        if (!isBreak) {
            phienHocDeadline.them(soMs, ketThuc);
            if (soMs > 0) {
                new ThongKeStore(this).congGioHoc(soMs);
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
        batDauDoan(false);
        btnPause.setText(R.string.pomodoro_resume);
    }

    // Học xong → nghỉ (nếu có thời gian nghỉ) → kết thúc
    private void onDoanKetThuc() {
        if (!isBreak) {
            phienHocDeadline.hocXongPhien();
            int soPhut = (int) (studyMs / MS_PHUT);
            new LichSuStore(this).them("pomodoro", "Hoàn thành phiên học tự chọn", "Tập trung " + soPhut + " phút", "");
            new NhiemVuStore(this).tangTienDo(NhiemVuStore.NV_PHIEN_HOC);
        }
        if (!isBreak && breakMs > 0) {
            batDauDoan(true);
            startTimer();
        } else {
            onSessionDone();
        }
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
        tvLabel.setText(isBreak ? R.string.label_break : R.string.label_study);
        clock.hienThoiGian(remainingMs);

        int phanTram = (int) ((phaseMs - remainingMs) * 100 / phaseMs);
        progressFocus.setProgress(Math.max(0, Math.min(100, phanTram)));

        capNhatKetThuc();
    }

    // Giống Pomodoro: hiện giờ kết thúc của đoạn hiện tại
    private void capNhatKetThuc() {
        String gio = new SimpleDateFormat("HH:mm", Locale.getDefault())
                .format(new Date(mocKetThucMs));
        int resId = isBreak
                ? R.string.break_ends_format
                : R.string.pomodoro_session_ends_format;
        tvEndsAt.setText(getString(resId, gio));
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