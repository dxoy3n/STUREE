package vn.edu.hau.test.deadline;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.LayoutRes;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import vn.edu.hau.test.R;

/** Màn Deadline: 3 tab Sắp tới / Quá hạn / Đã hoàn thành và các hộp thoại xem, thêm, sửa, xóa. */
public class DeadlineActivity extends AppCompatActivity {

    private static final long THOI_GIAN_THONG_BAO = 1500;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable lamMoiKhiDenHan = this::lamMoi;
    private final List<Dialog> cacDialog = new ArrayList<>();

    private DeadlineStore store;
    private DeadlineAdapter adapter;
    private Deadline.TrangThai tab = Deadline.TrangThai.SAP_TOI;

    private TextView btnSapToi, btnQuaHan, btnHoanThanh;
    private View btnThem, tvTrong;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deadline);

        store = new DeadlineStore(this);
        adapter = new DeadlineAdapter(this::moDeadline);

        btnSapToi = findViewById(R.id.btn_tab_upcoming);
        btnQuaHan = findViewById(R.id.btn_tab_overdue);
        btnHoanThanh = findViewById(R.id.btn_tab_completed);
        btnThem = findViewById(R.id.btn_add_deadline);
        tvTrong = findViewById(R.id.tv_empty);

        RecyclerView rv = findViewById(R.id.rv_deadlines);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        // Android 15 trở lên vẽ tràn viền: chừa chỗ cho thanh trạng thái và thanh điều hướng
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.activity_deadline), (v, insets) -> {
            Insets thanh = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(thanh.left, thanh.top, thanh.right, 0);
            rv.setPadding(rv.getPaddingLeft(), 0, rv.getPaddingRight(), thanh.bottom);
            return insets;
        });

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        btnThem.setOnClickListener(v -> moHopNhap(null));
        btnSapToi.setOnClickListener(v -> chonTab(Deadline.TrangThai.SAP_TOI));
        btnQuaHan.setOnClickListener(v -> chonTab(Deadline.TrangThai.QUA_HAN));
        btnHoanThanh.setOnClickListener(v -> chonTab(Deadline.TrangThai.HOAN_THANH));
    }

    @Override
    protected void onResume() {
        super.onResume();
        lamMoi();
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(lamMoiKhiDenHan);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        for (Dialog dialog : cacDialog) {
            dialog.dismiss();
        }
        super.onDestroy();
    }

    private void chonTab(Deadline.TrangThai tabMoi) {
        tab = tabMoi;
        lamMoi();
    }

    private void lamMoi() {
        store.capNhatQuaHan();

        long bayGio = System.currentTimeMillis();
        List<Deadline> danhSach = DeadlineLogic.loc(store.layTatCa(), tab, bayGio);
        adapter.hienThi(danhSach, tab);
        tvTrong.setVisibility(danhSach.isEmpty() ? View.VISIBLE : View.GONE);
        btnThem.setVisibility(tab == Deadline.TrangThai.SAP_TOI ? View.VISIBLE : View.GONE);
        btnSapToi.setBackgroundResource(nenTab(Deadline.TrangThai.SAP_TOI));
        btnQuaHan.setBackgroundResource(nenTab(Deadline.TrangThai.QUA_HAN));
        btnHoanThanh.setBackgroundResource(nenTab(Deadline.TrangThai.HOAN_THANH));

        // Hẹn làm mới đúng lúc deadline gần nhất đến hạn, để nó tự chuyển sang tab Quá hạn
        handler.removeCallbacks(lamMoiKhiDenHan);
        List<Deadline> sapToi = DeadlineLogic.loc(store.layTatCa(), Deadline.TrangThai.SAP_TOI, bayGio);
        if (!sapToi.isEmpty()) {
            handler.postDelayed(lamMoiKhiDenHan, sapToi.get(0).hanLuc - bayGio);
        }
    }

    private int nenTab(Deadline.TrangThai cuaTab) {
        return cuaTab == tab ? R.drawable.img_tab_indicator : 0;
    }

    private void moDeadline(Deadline d) {
        if (d.getTrangThai(System.currentTimeMillis()) == Deadline.TrangThai.SAP_TOI) {
            moHopNhap(d);
        } else {
            moChiTiet(d);
        }
    }

    /** Chi tiết của deadline quá hạn hoặc đã hoàn thành. */
    private void moChiTiet(Deadline d) {
        if (dangMoDialog()) {
            return;
        }
        boolean hoanThanh = d.hoanThanhLuc > 0;
        Dialog dialog = taoDialog(hoanThanh
                ? R.layout.dialog_deadline_completed_detail
                : R.layout.dialog_deadline_unfinished_detail);

        ((TextView) dialog.findViewById(R.id.tv_deadline_title)).setText(d.ten);
        ((TextView) dialog.findViewById(R.id.tv_deadline_date))
                .setText(DeadlineAdapter.dinhDang("dd/MM/yyyy", d.hanLuc));
        ((TextView) dialog.findViewById(R.id.tv_deadline_time))
                .setText(DeadlineAdapter.dinhDang("HH:mm", d.hanLuc));

        TextView tvTrangThai = dialog.findViewById(R.id.tv_deadline_status);
        TextView tvNuoc = dialog.findViewById(R.id.tv_water_reward);
        if (hoanThanh) {
            tvTrangThai.setText(getString(R.string.dl_status_completed_format,
                    DeadlineAdapter.dinhDang("HH:mm dd/MM/yyyy", d.hoanThanhLuc)));
            tvNuoc.setText(getString(R.string.dl_reward_format, DeadlineLogic.NUOC_HOAN_THANH));
        } else {
            tvTrangThai.setText(R.string.dl_status_overdue);
            tvNuoc.setText(getString(R.string.dl_penalty_format, DeadlineLogic.NUOC_QUA_HAN));
        }

        dialog.findViewById(R.id.btn_close).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btn_delete_deadline).setOnClickListener(v -> hoiXoa(d, dialog));
        dialog.findViewById(R.id.btn_edit_deadline).setOnClickListener(v -> {
            dialog.dismiss();
            moHopNhap(d);
        });
        hienDialog(dialog);
    }

    /** Hộp thêm mới (cu == null) hoặc hộp xem và sửa deadline có sẵn. */
    private void moHopNhap(Deadline cu) {
        if (dangMoDialog()) {
            return;
        }
        Dialog dialog = taoDialog(cu == null
                ? R.layout.dialog_add_deadline
                : R.layout.dialog_edit_deadline);
        EditText edtTen = dialog.findViewById(R.id.edt_deadline_title);
        TextView tvNgay = dialog.findViewById(R.id.tv_deadline_date);
        TextView tvGio = dialog.findViewById(R.id.tv_deadline_time);

        Calendar han = Calendar.getInstance();
        if (cu != null) {
            han.setTimeInMillis(cu.hanLuc);
            edtTen.setText(cu.ten);
            hienNgay(tvNgay, han);
            hienGio(tvGio, han);
        } else {
            han.set(Calendar.SECOND, 0);
            han.set(Calendar.MILLISECOND, 0);
        }

        tvNgay.setOnClickListener(v -> chonNgay(tvNgay, han, cu));
        tvGio.setOnClickListener(v -> chonGio(tvGio, han));
        dialog.findViewById(R.id.btn_close).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btn_save_deadline).setOnClickListener(v -> {
            String ten = edtTen.getText().toString().trim().replaceAll("\\s+", " ");
            if (ten.isEmpty()) {
                baoLoi(R.string.dl_error_title);
            } else if (tvNgay.length() == 0) {
                baoLoi(R.string.dl_error_date);
            } else if (tvGio.length() == 0) {
                baoLoi(R.string.dl_error_time);
            } else if (!DeadlineLogic.hanHopLe(cu, han.getTimeInMillis(), System.currentTimeMillis())) {
                baoLoi(R.string.dl_error_past);
            } else {
                dialog.dismiss();
                if (cu == null) {
                    store.them(ten, han.getTimeInMillis());
                    hienThongBao(taoDialog(R.layout.dialog_deadline_added));
                } else {
                    store.sua(cu, ten, han.getTimeInMillis());
                    Toast.makeText(this, R.string.dl_saved, Toast.LENGTH_SHORT).show();
                }
                lamMoi();
            }
        });

        if (cu != null) {
            dialog.findViewById(R.id.btn_delete_deadline).setOnClickListener(v -> hoiXoa(cu, dialog));
            View btnXong = dialog.findViewById(R.id.btn_complete_deadline);
            boolean sapToi = cu.getTrangThai(System.currentTimeMillis()) == Deadline.TrangThai.SAP_TOI;
            btnXong.setVisibility(sapToi ? View.VISIBLE : View.GONE);
            btnXong.setOnClickListener(v -> {
                dialog.dismiss();
                if (store.hoanThanh(cu)) {
                    hienNhanNuoc();
                } else {
                    baoLoi(R.string.dl_error_overdue);
                }
                lamMoi();
            });
        }
        hienDialog(dialog);
    }

    private void chonNgay(TextView tvNgay, Calendar han, Deadline cu) {
        DatePickerDialog picker = new DatePickerDialog(this, (v, nam, thang, ngay) -> {
            han.set(nam, thang, ngay);
            hienNgay(tvNgay, han);
        }, han.get(Calendar.YEAR), han.get(Calendar.MONTH), han.get(Calendar.DAY_OF_MONTH));
        if (cu == null || cu.hoanThanhLuc == 0) {
            picker.getDatePicker().setMinDate(System.currentTimeMillis());
        }
        hienPicker(picker);
    }

    private void chonGio(TextView tvGio, Calendar han) {
        hienPicker(new TimePickerDialog(this, (v, gio, phut) -> {
            han.set(Calendar.HOUR_OF_DAY, gio);
            han.set(Calendar.MINUTE, phut);
            hienGio(tvGio, han);
        }, han.get(Calendar.HOUR_OF_DAY), han.get(Calendar.MINUTE), true));
    }

    private void hienNgay(TextView tv, Calendar han) {
        tv.setText(DeadlineAdapter.dinhDang("dd/MM/yyyy", han.getTimeInMillis()));
    }

    private void hienGio(TextView tv, Calendar han) {
        tv.setText(DeadlineAdapter.dinhDang("HH:mm", han.getTimeInMillis()));
    }

    /** Hỏi lại trước khi xóa. Bấm Hủy thì quay về hộp đang mở bên dưới. */
    private void hoiXoa(Deadline d, Dialog hopDangMo) {
        if (dangMoDialog() && cacDialog.get(cacDialog.size() - 1) != hopDangMo) {
            return; // bấm đúp nút Xóa
        }
        Dialog dialog = taoDialog(R.layout.dialog_confirm_delete_deadline);
        dialog.findViewById(R.id.btn_cancel).setOnClickListener(v -> dialog.dismiss());
        dialog.findViewById(R.id.btn_ok).setOnClickListener(v -> {
            dialog.dismiss();
            hopDangMo.dismiss();
            store.xoa(d);
            lamMoi();
            hienThongBao(taoDialog(R.layout.dialog_deadline_deleted));
        });
        theoDoi(dialog);
        dialog.show();
    }

    private void hienNhanNuoc() {
        Dialog dialog = taoDialog(R.layout.dialog_noti);
        ((TextView) dialog.findViewById(R.id.tv_noti))
                .setText(getString(R.string.got_water_format, DeadlineLogic.NUOC_HOAN_THANH));
        hienThongBao(dialog);
        int rong = Math.round(getResources().getDisplayMetrics().widthPixels * 0.9f);
        dialog.getWindow().setLayout(rong, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private Dialog taoDialog(@LayoutRes int layout) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(layout);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        return dialog;
    }

    private void hienDialog(Dialog dialog) {
        theoDoi(dialog);
        dialog.show();
        float density = getResources().getDisplayMetrics().density;
        int rongToiDa = Math.round(355 * density);
        int rongManHinh = getResources().getDisplayMetrics().widthPixels - Math.round(16 * density);
        dialog.getWindow().setLayout(Math.min(rongToiDa, rongManHinh), ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private void hienPicker(Dialog picker) {
        theoDoi(picker);
        picker.show();
    }

    private void hienThongBao(Dialog dialog) {
        theoDoi(dialog);
        dialog.show();
        handler.postDelayed(dialog::dismiss, THOI_GIAN_THONG_BAO);
    }

    /** Ghi nhớ hộp thoại đang mở để không mở chồng và để đóng hết khi thoát màn. */
    private void theoDoi(Dialog dialog) {
        cacDialog.removeIf(d -> !d.isShowing());
        cacDialog.add(dialog);
    }

    private boolean dangMoDialog() {
        cacDialog.removeIf(d -> !d.isShowing());
        return !cacDialog.isEmpty();
    }

    private void baoLoi(@StringRes int thongBao) {
        Toast.makeText(this, thongBao, Toast.LENGTH_SHORT).show();
    }
}
