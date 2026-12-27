package vn.edu.hau.test;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class PomodoroActivity extends AppCompatActivity {

    // ====== Cấu hình phiên học (phút) ======
    private static final long FOCUS_MINUTES = 25;
    private static final long BREAK_MINUTES = 5;
    private static final int TOTAL_DOTS = 4;

    // ====== View ======
    private TextView tvMinutes, tvSeconds, tvEndsAt, tvQuote;
    private LinearProgressIndicator progressFocus;
    private TextView[] dots;
    private MaterialButton btnPause, btnThoat;
    private MaterialCardView btnReset;

    // ====== Trạng thái ======
    private CountDownTimer timer;
    private long remainingMillis;
    private long totalMillis;
    private boolean isRunning = false;
    private int currentCycle = 0;
    private boolean isBreak = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pomodoro);

        bindViews();
        setupQuote();
        setupListeners();

        totalMillis = FOCUS_MINUTES * 60_000L;
        remainingMillis = totalMillis;
        updateTimeText(remainingMillis);
        updateProgress(remainingMillis);
        updateDots();
        updateEndsAt(remainingMillis);

        startTimer();
    }

    private void bindViews() {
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

    private void setupQuote() {
        String[] quotes = getResources().getStringArray(R.array.pomodoro_quotes);
        tvQuote.setText(quotes[new Random().nextInt(quotes.length)]);
    }

    private void setupListeners() {
        btnPause.setOnClickListener(v -> {
            if (isRunning) {
                pauseTimer();
            } else {
                startTimer();
            }
        });

        btnReset.setOnClickListener(v -> resetTimer());

        btnThoat.setOnClickListener(v -> finish());
    }

    // ====== Đếm giờ ======
    private void startTimer() {
        if (isRunning) return;
        isRunning = true;
        btnPause.setText(R.string.pomodoro_pause);

        timer = new CountDownTimer(remainingMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMillis = millisUntilFinished;
                updateTimeText(remainingMillis);
                updateProgress(remainingMillis);
                updateEndsAt(remainingMillis);
            }

            @Override
            public void onFinish() {
                remainingMillis = 0;
                isRunning = false;
                updateTimeText(0);
                updateProgress(0);
                onSessionFinished();
            }
        }.start();
    }

    private void pauseTimer() {
        if (timer != null) timer.cancel();
        isRunning = false;
        btnPause.setText(R.string.pomodoro_resume);
    }

    private void resetTimer() {
        if (timer != null) timer.cancel();
        isRunning = false;
        remainingMillis = totalMillis;
        btnPause.setText(R.string.pomodoro_pause);
        updateTimeText(remainingMillis);
        updateProgress(remainingMillis);
        updateEndsAt(remainingMillis);
    }

    // Khi hết giờ: chuyển giữa học và nghỉ, cập nhật chấm, rồi chạy tiếp
    private void onSessionFinished() {
        if (!isBreak) {
            currentCycle++;
            if (currentCycle >= TOTAL_DOTS) currentCycle = 0;
            isBreak = true;
            totalMillis = BREAK_MINUTES * 60_000L;
        } else {
            isBreak = false;
            totalMillis = FOCUS_MINUTES * 60_000L;
        }
        remainingMillis = totalMillis;
        updateDots();
        updateTimeText(remainingMillis);
        updateProgress(remainingMillis);
        updateEndsAt(remainingMillis);
        startTimer();
    }

    // ====== Cập nhật giao diện ======
    private void updateTimeText(long millis) {
        long totalSeconds = millis / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        tvMinutes.setText(String.format(Locale.US, "%02d", minutes));
        tvSeconds.setText(String.format(Locale.US, "%02d", seconds));
    }

    // Tiến trình của phiên hiện tại: 0 -> 100, tính theo thời gian đã trôi
    private void updateProgress(long remaining) {
        if (totalMillis <= 0) return;
        long elapsed = totalMillis - remaining;
        int percent = (int) (elapsed * 100 / totalMillis);
        progressFocus.setProgress(Math.max(0, Math.min(100, percent)));
    }

    // Chấm chu kỳ: chấm đang chạy đỏ, các chấm còn lại xanh nhạt
    private void updateDots() {
        for (int i = 0; i < dots.length; i++) {
            int color = (i == currentCycle)
                    ? getColor(R.color.dot_active)
                    : getColor(R.color.dot_inactive);
            dots[i].setTextColor(color);
        }
    }

    private void updateEndsAt(long remainingMillis) {
        long endTime = System.currentTimeMillis() + remainingMillis;
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(endTime));
        tvEndsAt.setText(getString(R.string.pomodoro_ends_at, time));
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        super.onDestroy();
    }
}