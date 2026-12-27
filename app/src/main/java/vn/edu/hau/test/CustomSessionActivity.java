package vn.edu.hau.test;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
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

public class CustomSessionActivity extends AppCompatActivity {

    public static final String EXTRA_STUDY_MINUTES = PomodoroSetupActivity.EXTRA_STUDY_MINUTES;
    public static final String EXTRA_BREAK_MINUTES = PomodoroSetupActivity.EXTRA_BREAK_MINUTES;
    private static final int DEFAULT_STUDY_MINUTES = 30;

    // ===== View =====
    private TextView tvLabel, tvMinutes, tvSeconds, tvEndsAt, tvQuote;
    private LinearProgressIndicator progressFocus;
    private View layoutDots;
    private MaterialButton btnPause, btnThoat;
    private MaterialCardView btnReset;

    // ===== Trạng thái =====
    private long studyMs;
    private long breakMs;
    private long totalSessionMs;
    private long elapsedMs = 0;
    private long phaseMs;
    private long remainingMs;
    private boolean isBreak = false;
    private boolean isRunning = false;
    private boolean sessionDone = false;
    private CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_session);

        bindViews();
        applyWindowInsets();

        // Chế độ tự chọn không dùng chấm chu kỳ
        layoutDots.setVisibility(View.GONE);

        int studyMin = getIntent().getIntExtra(EXTRA_STUDY_MINUTES, DEFAULT_STUDY_MINUTES);
        int breakMin = getIntent().getIntExtra(EXTRA_BREAK_MINUTES, 0);
        studyMs = Math.max(1, studyMin) * 60_000L;
        breakMs = Math.max(0, breakMin) * 60_000L;
        totalSessionMs = studyMs + breakMs;

        setupQuote();
        setupListeners();

        startPhase(false);
        startTimer();
    }

    private void bindViews() {
        tvLabel = findViewById(R.id.tvLabel);
        tvMinutes = findViewById(R.id.tvMinutes);
        tvSeconds = findViewById(R.id.tvSeconds);
        tvEndsAt = findViewById(R.id.tvEndsAt);
        tvQuote = findViewById(R.id.tvQuote);
        layoutDots = findViewById(R.id.layoutDots);
        progressFocus = findViewById(R.id.progressFocus);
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

    private void startPhase(boolean breakPhase) {
        isBreak = breakPhase;
        phaseMs = breakPhase ? breakMs : studyMs;
        remainingMs = phaseMs;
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

    private void resetSession() {
        if (timer != null) timer.cancel();
        isRunning = false;
        sessionDone = false;
        elapsedMs = 0;
        startPhase(false);
        btnPause.setText(R.string.pomodoro_resume);
    }

    // Học xong → nghỉ (nếu có thời gian nghỉ) → kết thúc
    private void onPhaseFinished() {
        elapsedMs += phaseMs;
        if (!isBreak && breakMs > 0) {
            startPhase(true);
            startTimer();
        } else {
            onSessionDone();
        }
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

    private void updateProgress() {
        if (phaseMs <= 0) return;
        int percent = (int) ((phaseMs - remainingMs) * 100 / phaseMs);
        progressFocus.setProgress(Math.max(0, Math.min(100, percent)));
    }

    private void updateEndsAt() {
        long conLaiCaPhien = (totalSessionMs - elapsedMs) - (phaseMs - remainingMs);
        long endTime = System.currentTimeMillis() + Math.max(0, conLaiCaPhien);
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(endTime));
        tvEndsAt.setText(getString(R.string.end_at_format, time));
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        super.onDestroy();
    }
}