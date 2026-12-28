package vn.edu.hau.test;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.List;

import vn.edu.hau.test.deadline.Deadline;
import vn.edu.hau.test.deadline.DeadlineLogic;
import vn.edu.hau.test.deadline.DeadlineStore;
import vn.edu.hau.test.deadline.PhienHocDeadline;

public class PomodoroSetupActivity extends AppCompatActivity {

    // ===== Key gửi sang màn phiên học =====
    public static final String EXTRA_MODE = "extra_mode";
    public static final String MODE_POMODORO = "pomodoro";
    public static final String MODE_TU_CHON = "tu_chon";
    public static final String EXTRA_PHIEN_MINUTES = "extra_phien_minutes";
    public static final String EXTRA_STUDY_MINUTES = "extra_study_minutes";
    public static final String EXTRA_BREAK_MINUTES = "extra_break_minutes";

    private static final int PHIEN_MAC_DINH = 25;

    // ===== Giới hạn thanh trượt Tự chọn (bước 5 phút) =====
    private static final int STEP = 5;
    private static final int STUDY_MIN = 5;
    private static final int STUDY_MAX = 240;
    private static final int BREAK_MIN = 0;

    // ===== View =====
    private TextView btnPomodoro, btnTuChon;
    private TextView btnPhien25, btnPhien45, btnPhien60, btnPhien90;
    private TextView tvChuKyTong;
    private TextView tvStudyValue, tvBreakValue;
    private TextView tvTitleTime;
    private SeekBar seekStudy, seekBreak;
    private View layoutPomodoroTime, layoutTuChonTime;
    private TextView btnBatDau;
    private TextView tvChonDeadline;

    // ===== Trạng thái =====
    private boolean isPomodoro = true;
    private int phienPhut = PHIEN_MAC_DINH;
    private int studyMinutes = 30;
    private int breakMinutes = 5;
    private long deadlineId = PhienHocDeadline.KHONG_CHON;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_pomodoro_setup);

        bindViews();
        applyWindowInsets();
        setupModeButtons();
        setupPhienButtons();
        setupSliders();

        btnBatDau.setOnClickListener(v -> startSession());

        // Mặc định: Pomodoro, phiên 25 phút
        selectMode(true);
        selectPhien(PHIEN_MAC_DINH);

        // Mở từ nút "Học ngay" của một deadline thì chọn sẵn deadline đó
        tvChonDeadline.setOnClickListener(v -> moDanhSachDeadline());
        Deadline d = new DeadlineStore(this).tim(getIntent().getLongExtra(
                PhienHocDeadline.EXTRA_DEADLINE_ID, PhienHocDeadline.KHONG_CHON));
        if (d != null) chonDeadline(d);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Vừa học xong quay lại: cập nhật số giờ còn thiếu, bỏ chọn nếu deadline đã xong hoặc quá hạn
        hienDeadlineDaChon();
    }

    // ===== CHỌN DEADLINE ĐỂ HỌC =====
    private void moDanhSachDeadline() {
        List<Deadline> ds = new DeadlineStore(this).layCoTheHoc();
        String[] ten = new String[ds.size() + 1];
        ten[0] = getString(R.string.setup_no_deadline);
        int dangChon = 0;
        for (int i = 0; i < ds.size(); i++) {
            ten[i + 1] = moTa(ds.get(i));
            if (ds.get(i).id == deadlineId) dangChon = i + 1;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.setup_deadline_label)
                .setSingleChoiceItems(ten, dangChon, (dialog, viTri) -> {
                    dialog.dismiss();
                    if (viTri == 0) {
                        deadlineId = PhienHocDeadline.KHONG_CHON;
                        hienDeadlineDaChon();
                    } else {
                        chonDeadline(ds.get(viTri - 1));
                    }
                })
                .show();
    }

    // Đặt sẵn chế độ Tự chọn với đúng số phút deadline còn thiếu (làm tròn lên theo bước 5 phút)
    private void chonDeadline(Deadline d) {
        deadlineId = d.id;
        int buoc = (phutConThieu(d) + STEP - 1) / STEP;
        int phut = Math.max(STUDY_MIN, Math.min(STUDY_MAX, buoc * STEP));
        seekStudy.setProgress((phut - STUDY_MIN) / STEP);
        selectMode(false);
        hienDeadlineDaChon();
    }

    private void hienDeadlineDaChon() {
        for (Deadline d : new DeadlineStore(this).layCoTheHoc()) {
            if (d.id == deadlineId) {
                tvChonDeadline.setText(moTa(d));
                return;
            }
        }
        deadlineId = PhienHocDeadline.KHONG_CHON;
        tvChonDeadline.setText(R.string.setup_no_deadline);
    }

    private String moTa(Deadline d) {
        return getString(R.string.setup_deadline_format, d.ten,
                DeadlineLogic.dinhDangPhut(phutConThieu(d)));
    }

    private static int phutConThieu(Deadline d) {
        return (int) ((d.getConPhaiHocMs() + DeadlineLogic.MS_PHUT - 1) / DeadlineLogic.MS_PHUT);
    }

    private void bindViews() {
        btnPomodoro = findViewById(R.id.btnPomodoro);
        btnTuChon = findViewById(R.id.btnTuChon);

        layoutPomodoroTime = findViewById(R.id.layout_pomodoro_time);
        layoutTuChonTime = findViewById(R.id.layout_tuchon_time);

        btnPhien25 = findViewById(R.id.btnPhien25);
        btnPhien45 = findViewById(R.id.btnPhien45);
        btnPhien60 = findViewById(R.id.btnPhien60);
        btnPhien90 = findViewById(R.id.btnPhien90);
        tvChuKyTong = findViewById(R.id.tv_chuky_tong);

        seekStudy = findViewById(R.id.seek_study);
        seekBreak = findViewById(R.id.seek_break);
        tvStudyValue = findViewById(R.id.tv_study_value);
        tvBreakValue = findViewById(R.id.tv_break_value);
        tvTitleTime = findViewById(R.id.tv_title_time);
        btnBatDau = findViewById(R.id.btnBatDau);
        tvChonDeadline = findViewById(R.id.tv_chon_deadline);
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

        layoutPomodoroTime.setVisibility(pomodoro ? View.VISIBLE : View.GONE);
        layoutTuChonTime.setVisibility(pomodoro ? View.GONE : View.VISIBLE);
        tvTitleTime.setText(pomodoro ? R.string.title_time : R.string.title_tuchon_time);
    }

    // ===== 4 NÚT THỜI GIAN 1 PHIÊN HỌC (POMODORO) =====
    private void setupPhienButtons() {
        btnPhien25.setOnClickListener(v -> selectPhien(25));
        btnPhien45.setOnClickListener(v -> selectPhien(45));
        btnPhien60.setOnClickListener(v -> selectPhien(60));
        btnPhien90.setOnClickListener(v -> selectPhien(90));
    }

    private void selectPhien(int phut) {
        phienPhut = phut;

        btnPhien25.setSelected(phut == 25);
        btnPhien45.setSelected(phut == 45);
        btnPhien60.setSelected(phut == 60);
        btnPhien90.setSelected(phut == 90);

        int tong = PomodoroActivity.tongPhutChuKy(phut);
        String thoiLuong = tong >= 60
                ? getString(R.string.duration_hm_format, tong / 60, tong % 60)
                : getString(R.string.minutes_format, tong);
        tvChuKyTong.setText(getString(R.string.cycle_total_format, thoiLuong));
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
        Intent intent;
        if (isPomodoro) {
            intent = new Intent(this, PomodoroActivity.class);
            intent.putExtra(EXTRA_MODE, MODE_POMODORO);
            intent.putExtra(EXTRA_PHIEN_MINUTES, phienPhut);
        } else {
            intent = new Intent(this, CustomSessionActivity.class);
            intent.putExtra(EXTRA_MODE, MODE_TU_CHON);
            intent.putExtra(EXTRA_STUDY_MINUTES, studyMinutes);
            intent.putExtra(EXTRA_BREAK_MINUTES, breakMinutes);
        }
        intent.putExtra(PhienHocDeadline.EXTRA_DEADLINE_ID, deadlineId);
        startActivity(intent);
    }
}