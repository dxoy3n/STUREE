package com.example.sturee; // đổi thành package của bạn

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class PomodoroSetupActivity extends AppCompatActivity {

    // ===== Key gửi sang màn phiên học =====
    public static final String EXTRA_MODE = "extra_mode";
    public static final String MODE_POMODORO = "pomodoro";
    public static final String MODE_TU_CHON = "tu_chon";
    public static final String EXTRA_TOTAL_MINUTES = "extra_total_minutes";
    public static final String EXTRA_STUDY_MINUTES = "extra_study_minutes";
    public static final String EXTRA_BREAK_MINUTES = "extra_break_minutes";

    // ===== Giới hạn thanh trượt (bước 5 phút) =====
    private static final int STEP = 5;
    private static final int STUDY_MIN = 5;
    private static final int STUDY_MAX = 240;
    private static final int BREAK_MIN = 0;
    private static final int BREAK_MAX = 30;

    // ===== View =====
    private TextView btnPomodoro, btnTuChon;
    private TextView btn30, btn60, btn90, btn120;
    private TextView tvStudyValue, tvBreakValue;
    private SeekBar seekStudy, seekBreak;
    private View layoutPomodoroTime, layoutTuChonTime;
    private TextView btnBatDau;

    // ===== Trạng thái =====
    private boolean isPomodoro = true;
    private int pomodoroMinutes = 30;
    private int studyMinutes = 30;
    private int breakMinutes = 5;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pomodoro_setup);

        bindViews();
        applyWindowInsets();
        setupModeButtons();
        setupPomodoroButtons();
        setupSliders();

        btnBatDau.setOnClickListener(v -> startSession());

        // Mặc định: Pomodoro, 30 phút
        selectMode(true);
        selectPomodoroMinutes(30);
    }

    private void bindViews() {
        btnPomodoro = findViewById(R.id.btnPomodoro);
        btnTuChon = findViewById(R.id.btnTuChon);

        layoutPomodoroTime = findViewById(R.id.layout_pomodoro_time);
        layoutTuChonTime = findViewById(R.id.layout_tuchon_time);

        btn30 = findViewById(R.id.btn30);
        btn60 = findViewById(R.id.btn60);
        btn90 = findViewById(R.id.btn90);
        btn120 = findViewById(R.id.btn120);

        seekStudy = findViewById(R.id.seek_study);
        seekBreak = findViewById(R.id.seek_break);
        tvStudyValue = findViewById(R.id.tv_study_value);
        tvBreakValue = findViewById(R.id.tv_break_value);

        btnBatDau = findViewById(R.id.btnBatDau);
    }

    private void applyWindowInsets() {
        View root = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }

    // ===== CHỌN CHẾ ĐỘ =====
    private void setupModeButtons() {
        btnPomodoro.setOnClickListener(v -> selectMode(true));
        btnTuChon.setOnClickListener(v -> selectMode(false));
    }

    private void selectMode(boolean pomodoro) {
        isPomodoro = pomodoro;

        btnPomodoro.setSelected(pomodoro);
        btnTuChon.setSelected(!pomodoro);

        // Pomodoro: 4 nút. Tự chọn: thanh trượt.
        layoutPomodoroTime.setVisibility(pomodoro ? View.VISIBLE : View.GONE);
        layoutTuChonTime.setVisibility(pomodoro ? View.GONE : View.VISIBLE);
    }

    // ===== 4 NÚT THỜI GIAN CỦA POMODORO =====
    private void setupPomodoroButtons() {
        btn30.setOnClickListener(v -> selectPomodoroMinutes(30));
        btn60.setOnClickListener(v -> selectPomodoroMinutes(60));
        btn90.setOnClickListener(v -> selectPomodoroMinutes(90));
        btn120.setOnClickListener(v -> selectPomodoroMinutes(120));
    }

    private void selectPomodoroMinutes(int minutes) {
        pomodoroMinutes = minutes;

        btn30.setSelected(minutes == 30);
        btn60.setSelected(minutes == 60);
        btn90.setSelected(minutes == 90);
        btn120.setSelected(minutes == 120);
    }

    // ===== 2 THANH TRƯỢT CỦA TỰ CHỌN =====
    private void setupSliders() {
        // Thời gian học: 5 → 240 phút
        seekStudy.setProgress((studyMinutes - STUDY_MIN) / STEP);
        updateStudyText();
        seekStudy.setOnSeekBarChangeListener(progressListener(p -> {
            studyMinutes = STUDY_MIN + p * STEP;
            updateStudyText();
        }));

        // Thời gian nghỉ: 0 → 30 phút
        seekBreak.setProgress((breakMinutes - BREAK_MIN) / STEP);
        updateBreakText();
        seekBreak.setOnSeekBarChangeListener(progressListener(p -> {
            breakMinutes = BREAK_MIN + p * STEP;
            updateBreakText();
        }));
    }

    private void updateStudyText() {
        tvStudyValue.setText(getString(R.string.minutes_format, studyMinutes));
    }

    private void updateBreakText() {
        tvBreakValue.setText(getString(R.string.minutes_format, breakMinutes));
    }

    private interface OnProgressChanged {
        void onChanged(int progress);
    }

    private SeekBar.OnSeekBarChangeListener progressListener(OnProgressChanged callback) {
        return new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                callback.onChanged(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        };
    }

    // ===== BẮT ĐẦU =====
    private void startSession() {
        if (isPomodoro) {
            Intent intent = new Intent(this, PomodoroActivity.class);
            intent.putExtra(EXTRA_MODE, MODE_POMODORO);
            intent.putExtra(EXTRA_TOTAL_MINUTES, pomodoroMinutes);
            startActivity(intent);
        } else {
            Intent intent = new Intent(this, FreeSessionActivity.class);
            intent.putExtra(EXTRA_MODE, MODE_TU_CHON);
            intent.putExtra(EXTRA_STUDY_MINUTES, studyMinutes);
            intent.putExtra(EXTRA_BREAK_MINUTES, breakMinutes);
            startActivity(intent);
        }
    }
}