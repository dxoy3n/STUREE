package vn.edu.hau.test;

import android.animation.ValueAnimator;
import android.app.Dialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import java.util.Calendar;

import vn.edu.hau.test.deadline.DeadlineStore;

public class VuonCayActivity extends AppCompatActivity {

    private static final int SO_CAP = 5;

    // Lượng nước cần để đạt 100% ở từng cấp (cấp 1 -> cấp 5)
    private final int[] NUOC_CAN_MOI_CAP = {100, 200, 450, 800, 1000};

    // Ảnh cây tương ứng từng cấp
    private final int[] ANH_CAY = {
            R.drawable.img_cay_lv1,
            R.drawable.img_cay_lv2,
            R.drawable.img_cay_lv3,
            R.drawable.img_cay_lv4,
            R.drawable.img_cay_lv5
    };

    private ImageView imgThanhNho;
    private TextView tvTienDoCay,btnTuoiCay;
    private ImageButton btnBack;

    private float phanTramHienTai = 0f;
    private int capDangXem = 1;                  // Cấp đang xem (1..5)
    private int capDaMoKhoa = 1;                 // Cấp cao nhất đã mở khóa (1..5)
    private int[] nuocDaTuoi = new int[SO_CAP];  // Số nước đã tưới cho từng cấp

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vuoncay);

        imgThanhNho = findViewById(R.id.img_thanhnho);
        tvTienDoCay = findViewById(R.id.tv_tiendocay);
        btnBack = findViewById(R.id.btn_back);
        btnTuoiCay = findViewById(R.id.btn_tuoicay);

        // Đọc tiến độ 5 cấp đã lưu
        SharedPreferences cayPrefs = getSharedPreferences("sturee_cay", MODE_PRIVATE);
        capDaMoKhoa = cayPrefs.getInt("cap_da_mo", 1);
        for (int i = 0; i < SO_CAP; i++) {
            nuocDaTuoi[i] = cayPrefs.getInt("nuoc_cap_" + (i + 1), 0);
        }

        btnBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        veNhiemVu();
        btnTuoiCay.setOnClickListener(v -> hienDialogNhapNuoc());

        ImageButton btnLeft = findViewById(R.id.btn_left);
        ImageButton btnRight = findViewById(R.id.btn_right);

        btnLeft.setOnClickListener(v -> {
            if (capDangXem > 1) {
                capDangXem--;
                capNhatGiaoDienCap();
            }
        });

        btnRight.setOnClickListener(v -> {
            if (capDangXem < SO_CAP) {
                capDangXem++;
                capNhatGiaoDienCap();
            }
        });

        capNhatGiaoDienCap();

        findViewById(R.id.btn_diemdanh).setOnClickListener(v -> diemDanh());
        findViewById(R.id.btn_nhiemvu).setOnClickListener(v -> hienPanel(R.id.panel_nhiemvu));
        findViewById(R.id.btn_tientrinh).setOnClickListener(v -> {
            capNhatBangTienTrinh();
            hienPanel(R.id.panel_tientrinh);
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (findViewById(R.id.panel_nhiemvu).getVisibility() == View.VISIBLE
                        || findViewById(R.id.panel_tientrinh).getVisibility() == View.VISIBLE) {
                    hienPanel(R.id.panel_cay);
                } else {
                    finish();
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Trừ nước các deadline vừa quá hạn trước khi hiện số nước
        new DeadlineStore(this).capNhatQuaHan();
        ((TextView) findViewById(R.id.tv_soluongnuoc))
                .setText(String.valueOf(new KhoNuoc(this).lay()));
    }

    private void capNhatTienDo(int phanTram, boolean coHieuUng) {
        tvTienDoCay.setText(getString(R.string.progress_format, phanTram));

        float dich = phanTram / 100f;
        if (!coHieuUng) {
            datChieuRong(dich);
            return;
        }
        ValueAnimator animator = ValueAnimator.ofFloat(phanTramHienTai, dich);
        animator.setDuration(400);
        animator.addUpdateListener(a -> datChieuRong((float) a.getAnimatedValue()));
        animator.start();
    }

    // Đổi % chiều rộng của phần xanh (tương đương layout_constraintWidth_percent)
    private void datChieuRong(float phanTram) {
        phanTramHienTai = phanTram;
        ConstraintLayout.LayoutParams lp =
                (ConstraintLayout.LayoutParams) imgThanhNho.getLayoutParams();
        lp.matchConstraintPercentWidth = phanTram;
        imgThanhNho.setLayoutParams(lp);
    }

    private void hienPanel(int panelId) {
        findViewById(R.id.panel_cay).setVisibility(panelId == R.id.panel_cay ? View.VISIBLE : View.GONE);
        findViewById(R.id.panel_nhiemvu).setVisibility(panelId == R.id.panel_nhiemvu ? View.VISIBLE : View.GONE);
        findViewById(R.id.panel_tientrinh).setVisibility(panelId == R.id.panel_tientrinh ? View.VISIBLE : View.GONE);
    }

    private void veNhiemVu() {
        String[] ten = getResources().getStringArray(R.array.garden_tasks);
        int[] thuong = {50, 2, 70, 50};

        NhiemVuStore store = new NhiemVuStore(this);
        LinearLayout ds = findViewById(R.id.lv_nhiemvu);
        ds.removeAllViews();

        for (int i = 0; i < ten.length; i++) {
            final int index = i;
            boolean daNhan = store.daNhanThuong(index);
            int tienDo = Math.min(store.layTienDo(NhiemVuStore.KEYS[index]), NhiemVuStore.MUC_TIEU[index]);

            View dong = getLayoutInflater().inflate(R.layout.item_nhiemvu, ds, false);
            // Hiện kèm tiến độ (0/2), (0/1) để biết đã làm hay chưa
            ((TextView) dong.findViewById(R.id.tv_tennhiemvu))
                    .setText(ten[i] + " (" + tienDo + "/" + NhiemVuStore.MUC_TIEU[index] + ")");
            ((TextView) dong.findViewById(R.id.tv_thuong))
                    .setText(getString(R.string.reward_format, thuong[i]));

            ImageView imgDone = dong.findViewById(R.id.img_done);
            imgDone.setImageResource(daNhan ? R.drawable.img_done : R.drawable.img_undone);

            dong.setOnClickListener(v -> {
                if (store.daNhanThuong(index)) {
                    Toast.makeText(this, R.string.claimed, Toast.LENGTH_SHORT).show();
                    return;
                }
                if (!store.daHoanThanh(index)) {
                    Toast.makeText(this, R.string.task_not_done, Toast.LENGTH_SHORT).show();
                    return;
                }

                store.danhDauDaNhan(index);
                imgDone.setImageResource(R.drawable.img_done);

                KhoNuoc kho = new KhoNuoc(this);
                kho.thayDoi(thuong[index]);
                ((TextView) findViewById(R.id.tv_soluongnuoc)).setText(String.valueOf(kho.lay()));

                Toast.makeText(this, getString(R.string.claim_success, thuong[index]), Toast.LENGTH_SHORT).show();
            });

            ds.addView(dong);
        }
    }

    private void hienDialogNhapNuoc() {
        int idxHienTai = capDangXem - 1;
        if (nuocDaTuoi[idxHienTai] >= NUOC_CAN_MOI_CAP[idxHienTai]) {
            Toast.makeText(this, getString(R.string.level_full, capDangXem), Toast.LENGTH_SHORT).show();
            return;
        }
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_nhapsl);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        EditText etSoNuoc = dialog.findViewById(R.id.et_so_nuoc);
        TextView btnCancel = dialog.findViewById(R.id.btn_cancel);
        TextView btnConfirm = dialog.findViewById(R.id.btn_confirm_water);

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            String nhap = etSoNuoc.getText().toString().trim();

            if (nhap.isEmpty()) {
                Toast.makeText(this, R.string.enter_water, Toast.LENGTH_SHORT).show();
                return;
            }

            int soMuonDung;
            try {
                soMuonDung = Integer.parseInt(nhap);
            } catch (NumberFormatException e) {
                Toast.makeText(this, R.string.invalid_number, Toast.LENGTH_SHORT).show();
                return;
            }

            if (soMuonDung <= 0) {
                Toast.makeText(this, R.string.must_positive, Toast.LENGTH_SHORT).show();
                return;
            }

            KhoNuoc kho = new KhoNuoc(this);
            int nuocHienCo = kho.lay();

            // Kiểm tra không đủ nước
            if (soMuonDung > nuocHienCo) {
                Toast.makeText(this, R.string.not_enough_water, Toast.LENGTH_SHORT).show();

                return; // Không trừ nước, không đóng dialog
            }

            // Đủ nước -> Trừ nước và lưu lại
            kho.thayDoi(-soMuonDung);
            new NhiemVuStore(this).tangTienDo(NhiemVuStore.NV_TUOI_CAY);
            new LichSuStore(this).them("cay", getString(R.string.history_title),
                    getString(R.string.history_detail, capDangXem),
                    getString(R.string.history_water, soMuonDung));
            veNhiemVu();
            getSharedPreferences("sturee_nhiemvu", MODE_PRIVATE)
                    .edit()
                    .putBoolean("xong_tuoi_cay", true)
                    .apply();
            veNhiemVu();
            ((TextView) findViewById(R.id.tv_soluongnuoc)).setText(String.valueOf(kho.lay()));

            // Cộng nước vào cấp đang xem (không vượt mức tối đa của cấp)
            int idx = capDangXem - 1;
            int nuocCan = NUOC_CAN_MOI_CAP[idx];
            nuocDaTuoi[idx] = Math.min(nuocCan, nuocDaTuoi[idx] + soMuonDung);
            int phanTramMoi = (nuocDaTuoi[idx] * 100) / nuocCan;

            SharedPreferences.Editor editor = getSharedPreferences("sturee_cay", MODE_PRIVATE).edit();
            editor.putInt("nuoc_cap_" + capDangXem, nuocDaTuoi[idx]);

            // Đạt 100% -> tự động mở khóa cấp tiếp theo
            if (phanTramMoi >= 100 && capDangXem == capDaMoKhoa && capDaMoKhoa < SO_CAP) {
                capDaMoKhoa++;
                editor.putInt("cap_da_mo", capDaMoKhoa);
                hienDialogNoti(getString(R.string.level_unlocked, capDaMoKhoa), false);
            } else {
                Toast.makeText(this, getString(R.string.watered, soMuonDung), Toast.LENGTH_SHORT).show();
            }
            editor.apply();

            capNhatTienDo(phanTramMoi, true);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void capNhatGiaoDienCap() {
        TextView tvCapDo = findViewById(R.id.tv_capdocay);
        ImageView imgCay = findViewById(R.id.img_cay_lv1);
        ImageView imgDat = findViewById(R.id.img_dat);
        ImageButton btnLeft = findViewById(R.id.btn_left);
        ImageButton btnRight = findViewById(R.id.btn_right);
        View thanhTienTrinh = findViewById(R.id.img_thanhtientrinh);

        float density = getResources().getDisplayMetrics().density;
        ConstraintLayout.LayoutParams lpCay = (ConstraintLayout.LayoutParams) imgCay.getLayoutParams();

        tvCapDo.setText(getString(R.string.level_format, capDangXem));
        btnLeft.setVisibility(capDangXem == 1 ? View.GONE : View.VISIBLE);
        btnRight.setVisibility(capDangXem == SO_CAP ? View.GONE : View.VISIBLE);

        if (capDangXem > capDaMoKhoa) {
            // Cấp CHƯA mở khóa -> phóng to dấu hỏi chấm & căn giữa đảo
            int capTruoc = capDangXem - 1;
            int idxTruoc = capTruoc - 1;
            int phanTramTruoc = Math.min(100, (nuocDaTuoi[idxTruoc] * 100) / NUOC_CAN_MOI_CAP[idxTruoc]);
            int conThieu = 100 - phanTramTruoc;

            imgCay.setImageResource(R.drawable.img_chuamokhoa);
            lpCay.width = (int) (190 * density);
            lpCay.height = (int) (210 * density);
            lpCay.bottomMargin = (int) (-95 * density);
            lpCay.horizontalBias = 0.5f;
            imgCay.setLayoutParams(lpCay);

            // Dùng INVISIBLE để giữ nguyên khung neo của mô đất, dấu ? không bị bay lên
            imgDat.setVisibility(View.INVISIBLE);
            thanhTienTrinh.setVisibility(View.INVISIBLE);

            tvTienDoCay.setGravity(Gravity.CENTER);
            if (capTruoc > capDaMoKhoa) {
                tvTienDoCay.setText(getString(R.string.need_previous, capTruoc));
            } else {
                tvTienDoCay.setText(getString(R.string.unlock_remain, conThieu, capDangXem));
            }

            btnTuoiCay.setAlpha(0.5f);
            btnTuoiCay.setEnabled(false);
        } else {
            // Cấp ĐÃ mở khóa -> trả lại kích thước/vị trí gốc cho cây
            int idx = capDangXem - 1;
            int phanTram = Math.min(100, (nuocDaTuoi[idx] * 100) / NUOC_CAN_MOI_CAP[idx]);

            imgCay.setImageResource(ANH_CAY[idx]);
            lpCay.width = (int) (133 * density);
            lpCay.height = (int) (154 * density);
            lpCay.bottomMargin = (int) (-50 * density);
            lpCay.horizontalBias = 0.402f;
            imgCay.setLayoutParams(lpCay);

            imgDat.setVisibility(View.VISIBLE);
            thanhTienTrinh.setVisibility(View.VISIBLE);

            tvTienDoCay.setGravity(Gravity.CENTER);
            capNhatTienDo(phanTram, false);

            boolean daHoanThanhCap = phanTram >= 100;
            btnTuoiCay.setAlpha(daHoanThanhCap ? 0.5f : 1f);
            btnTuoiCay.setEnabled(!daHoanThanhCap);
        }
    }

    private void capNhatBangTienTrinh() {
        int[] ids = {
                R.id.img_tt_cap1,
                R.id.img_tt_cap2,
                R.id.img_tt_cap3,
                R.id.img_tt_cap4,
                R.id.img_tt_cap5
        };

        for (int i = 0; i < ids.length; i++) {
            final int cap = i + 1;
            ImageView img = findViewById(ids[i]);
            boolean daMo = cap <= capDaMoKhoa;
            img.setImageResource(daMo ? ANH_CAY[i] : R.drawable.img_chuamokhoa);

            // Bấm vào ô cấp độ -> nhảy thẳng về màn Vườn cây ở đúng cấp đó
            img.setOnClickListener(v -> {
                capDangXem = cap;
                capNhatGiaoDienCap();
                hienPanel(R.id.panel_cay);
            });
        }
    }

    private void hienDialogNoti(String noiDung, boolean laNhanNuoc) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_noti);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int rong = (int) (getResources().getDisplayMetrics().widthPixels * 0.8);
            dialog.getWindow().setLayout(rong, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView tvNoti = dialog.findViewById(R.id.tv_noti);
        tvNoti.setText(noiDung);
        tvNoti.setGravity(Gravity.CENTER);

        // Nếu trong dialog_noti.xml có icon giọt nước thì chỉ hiện khi nhận nước, ẩn khi lên cấp
        View imgNuoc = dialog.findViewById(R.id.img_water);
        if (imgNuoc != null) {
            imgNuoc.setVisibility(laNhanNuoc ? View.VISIBLE : View.GONE);
        }

        dialog.show();
        new Handler(Looper.getMainLooper()).postDelayed(dialog::dismiss, 2000);
    }

    private void diemDanh() {
        SharedPreferences prefs = getSharedPreferences("diemdanh", MODE_PRIVATE);

        // Kiểm tra reset tuần mới (giống hệt MainActivity)
        Calendar cal = Calendar.getInstance();
        cal.setFirstDayOfWeek(Calendar.MONDAY);
        cal.setMinimalDaysInFirstWeek(4);
        String tuanNay = cal.getWeekYear() + "-W" + cal.get(Calendar.WEEK_OF_YEAR);
        String tuanCu = prefs.getString("tuan_hien_tai", "");
        if (!tuanNay.equals(tuanCu)) {
            prefs.edit().clear().putString("tuan_hien_tai", tuanNay).apply();
        }

        int day = cal.get(Calendar.DAY_OF_WEEK);
        int chiSoHomNay = (day == Calendar.SUNDAY) ? 6 : (day - Calendar.MONDAY);
        String keyHomNay = "da_diem_danh_" + chiSoHomNay;

        if (prefs.getBoolean(keyHomNay, false)) {
            Toast.makeText(this, R.string.dd_da_diem_danh, Toast.LENGTH_SHORT).show();
            return;
        }

        int nuocThuong = 10;
        prefs.edit().putBoolean(keyHomNay, true).apply();

        KhoNuoc kho = new KhoNuoc(this);
        kho.thayDoi(nuocThuong);
        ((TextView) findViewById(R.id.tv_soluongnuoc)).setText(String.valueOf(kho.lay()));

        hienDialogNoti(getString(R.string.got_water_format, nuocThuong), true);
    }
}