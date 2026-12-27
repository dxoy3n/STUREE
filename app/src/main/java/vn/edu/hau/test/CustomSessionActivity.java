package vn.edu.hau.test;

import android.content.Intent;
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

public class CustomSessionActivity extends AppCompatActivity {

    // Khóa để truyền số phút từ màn hình khác
    public static final String EXTRA_MINUTES = "extra_minutes";
    private static final long DEFAULT_MINUTES = 25;

    private TextView tvMinutes, tvSeconds, tvEndsAt, tvQuote;
    private LinearProgressIndicator progressFocus;
    private MaterialButton btnPause, btnThoat;
    private MaterialCardView btnReset;

    private CountDownTimer timer;
    private long totalMillis;
    private long remainingMillis;
    private boolean isRunning = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_custom_session);

        bindViews();

        long minutes = getIntent().getLongExtra(EXTRA_MINUTES, DEFAULT_MINUTES);
        if (minutes <= 0) minutes = DEFAULT_MINUTES;
        totalMillis = minutes * 60_000L;
        remainingMillis = totalMillis;

        setupQuote();
        setupListeners();
        refreshUi();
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

    private void startTimer() {
        if (isRunning || remainingMillis <= 0) return;
        isRunning = true;
        btnPause.setText(R.string.pomodoro_pause);

        timer = new CountDownTimer(remainingMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                remainingMillis = millisUntilFinished;
                refreshUi();
            }

            @Override
            public void onFinish() {
                remainingMillis = 0;
                isRunning = false;
                refreshUi();
                // Phần xử lý khi hết giờ sẽ làm ở bước sau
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
        refreshUi();
    }

    private void refreshUi() {
        updateTimeText(remainingMillis);
        updateProgress();
        updateEndsAt(remainingMillis);
    }

    private void updateTimeText(long millis) {
        long totalSeconds = millis / 1000;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;
        tvMinutes.setText(String.format(Locale.US, "%02d", minutes));
        tvSeconds.setText(String.format(Locale.US, "%02d", seconds));
    }

    // Tiến trình 0 -> 100 theo thời gian đã trôi trong phiên
    private void updateProgress() {
        long elapsed = totalMillis - remainingMillis;
        int percent = (int) (elapsed * 100 / totalMillis);
        progressFocus.setProgress(Math.max(0, Math.min(100, percent)));
    }

    private void updateEndsAt(long remaining) {
        long endTime = System.currentTimeMillis() + remaining;
        String time = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(endTime));
        tvEndsAt.setText(getString(R.string.pomodoro_ends_at, time));
    }

    @Override
    protected void onDestroy() {
        if (timer != null) timer.cancel();
        super.onDestroy();
    }
}