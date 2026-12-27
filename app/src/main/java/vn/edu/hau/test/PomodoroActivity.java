package vn.edu.hau.test;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;
import android.widget.Toast;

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

public class PomodoroActivity extends AppCompatActivity {

    // ===== Cấu hình chu kỳ (ms) =====
    private static final long FOCUS_MS = 25 * 60_000L;   // Để test nhanh: 10_000L
    private static final long BREAK_MS = 5 * 60_000L;    // Để test nhanh: 3_000L
    private static final int TOTAL_DOTS = 4;
    private static final int DEFAULT_TOTAL_MINUTES = 30;

    // ===== View =====
    private TextView tvLabel, tvMinutes, tvSeconds, tvEndsAt, tvQuote;
    private LinearProgressIndicator progressFocus;
    private TextView[] dots;
    private MaterialButton btnPause, btnThoat;
    private MaterialCardView btnReset;

    // ===== Trạng thái =====
    private long totalSessionMs;   // tổng thời gian phiên
    private long elapsedMs = 0;    // đã trôi của các đoạn trước
    private long phaseMs;          // độ dài đoạn hiện tại
    private long remainingMs;      // còn lại của đoạn hiện tại
    private boolean isBreak = false;
    private boolean isRunning = false;
    private boolean sessionDone = false;
    private int focusCount = 0;
    private int currentDot = 0;
    private CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pomodoro);

        bindViews();
        applyWindowInsets();
        setupQuote();
        setupListeners();

        int minutes = getIntent().getIntExtra(
                PomodoroSetupActivity.EXTRA_TOTAL_MINUTES, DEFAULT_TOTAL_MINUTES);
        totalSessionMs = minutes * 60_000L;

        startPhase(false);
        startTimer();
    }

    private void bindViews() {
        tvLabel = findViewById(R.id.tvLabel);
        tvMinutes = findViewById(R.id.tvMinutes);
        tvSeconds = findViewById(R.id.tvSeconds);
        tvEndsAt = findViewById(R.id.tvEndsAt);
        tvQuote = findViewById(R.id.tvQuote);
        progressFocus = findViewById(R.id.progressFocus);
        btnPause = findViewById(R.id.btnPause);
        btnReset = findViewById(R.id.btnReset);
        btnThoat = findViewById(R.id.btnThoat);

        dots = new TextView[]{
                findViewById(R.id.dot1),
                findViewById(R.id.dot2),
                findViewById(R.id.dot3),
                findViewById(R.id.dot4)
        };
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

    // ===== Quản lý đoạn học / nghỉ =====

    // Bắt đầu một đoạn: học (tối đa 25 phút) hoặc nghỉ (5 phút), không vượt quá tổng phiên
    private void startPhase(boolean breakPhase) {
        isBreak = breakPhase;
        long conLaiPhien = totalSessionMs - elapsedMs;
        phaseMs = Math.min(breakPhase ? BREAK_MS : FOCUS_MS, conLaiPhien);
        remainingMs = phaseMs;

        if (!breakPhase) {
            currentDot = focusCount % TOTAL_DOTS;
            focusCount++;
        }
        updateDots();
        refreshUi();
    }

    private void startTimer() {
        if (isRunning || sessionDone || remainingMs <= 0) return;
        isRunning = true;
        btnPause.setText(R.string.pomodoro_pause);

        timer = new CountDownTimer(remainingMs, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMs = millisUntilFinished;
                refreshUi();
            }

            @Override
            public void onFinish() {
                remainingMs = 0;
                isRunning = false;
                refreshUi();
                onPhaseFinished();
            }
        }.start();
    }

    private void pauseTimer() {
        if (timer != null) timer.cancel();
        isRunning = false;
        btnPause.setText(R.string.pomodoro_resume);
    }

    // Đặt lại từ đầu, ở trạng thái tạm dừng
    private void resetSession() {
        if (timer != null) timer.cancel();
        isRunning = false;
        sessionDone = false;
        elapsedMs = 0;
        focusCount = 0;
        startPhase(false);
        btnPause.setText(R.string.pomodoro_resume);
    }

    // Hết một đoạn: nếu đủ tổng thời gian thì kết thúc, không thì chuyển học ↔ nghỉ
    private void onPhaseFinished() {
        elapsedMs += phaseMs;
        if (elapsedMs >= totalSessionMs) {
            onSessionDone();
            return;
        }
        startPhase(!isBreak);
        startTimer();
    }

    private void onSessionDone() {
        sessionDone = true;
        tvLabel.setText(R.string.session_done);
        btnPause.setText(R.string.btn_done);
        Toast.makeText(this, R.string.session_done_toast, Toast.LENGTH_SHORT).show();
    }

    // ===== Cập nhật giao diện =====

    private void refreshUi() {
        tvLabel.setText(isBreak ? R.string.label_break : R.string.label_study);
        updateTimeText(remainingMs);
        updateProgress();
        updateEndsAt();
    }

    private void updateTimeText(long millis) {
        long totalSeconds = millis / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        tvMinutes.setText(String.format(Locale.US, "%02d", minutes));
        tvSeconds.setText(String.format(Locale.US, "%02d", seconds));
    }

    // Tiến trình của đoạn hiện tại: 0 → 100
    private void updateProgress() {
        if (phaseMs <= 0) return;
        int percent = (int) ((phaseMs - remainingMs) * 100 / phaseMs);
        progressFocus.setProgress(Math.max(0, Math.min(100, percent)));
    }

    // "Kết thúc lúc" là thời điểm kết thúc của cả phiên
    private void updateEndsAt() {
        long conLaiCaPhien = (totalSessionMs - elapsedMs) - (phaseMs - remainingMs);
        long endTime = System.currentTimeMillis() + Math.max(0, conLaiCaPhien);
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(endTime));
        tvEndsAt.setText(getString(R.string.end_at_format, time));
    }

    // Chấm đang chạy màu đỏ, các chấm còn lại màu xanh nhạt
    private void updateDots() {
        for (int i = 0; i < dots.length; i++) {
            dots[i].setTextColor(getColor(i == currentDot
                    ? R.color.dot_active
                    : R.color.dot_inactive));
        }
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        super.onDestroy();
    }
}