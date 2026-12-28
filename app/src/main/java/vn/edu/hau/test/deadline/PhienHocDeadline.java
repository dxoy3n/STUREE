package vn.edu.hau.test.deadline;

import android.app.Activity;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import vn.edu.hau.test.R;

/**
 * Nối một phiên học (Pomodoro hoặc Tự chọn) với deadline đã chọn: cộng dồn giờ học,
 * hiện tiến độ, cộng nước khi đủ giờ và trừ nước khi quá hạn.
 */
public class PhienHocDeadline {

    /** Mã deadline gửi kèm khi mở màn thiết lập hoặc màn phiên học. */
    public static final String EXTRA_DEADLINE_ID = "extra_deadline_id";
    public static final long KHONG_CHON = 0;

    /** Gom giờ học rồi mới lưu, để không ghi xuống máy mỗi giây. */
    private static final long CHU_KY_LUU_MS = 10_000L;

    private final Activity activity;
    private final TextView tvDeadline;
    /** null khi học tự do hoặc khi deadline đã xong / đã quá hạn. */
    private Deadline deadline;
    private DeadlineStore store;
    private long chuaLuuMs = 0;
    private long mocCuoi;

    public PhienHocDeadline(Activity activity, TextView tvDeadline) {
        this.activity = activity;
        this.tvDeadline = tvDeadline;

        long id = activity.getIntent().getLongExtra(EXTRA_DEADLINE_ID, KHONG_CHON);
        if (id != KHONG_CHON) {
            store = new DeadlineStore(activity);
            deadline = store.tim(id);
        }
        tvDeadline.setVisibility(deadline == null ? View.GONE : View.VISIBLE);
        hienTienDo();
    }

    /** Vừa học thêm soMs, tính đến thời điểm ketThuc. Không gọi khi đang nghỉ. */
    public void them(long soMs, long ketThuc) {
        if (deadline == null) {
            return;
        }
        chuaLuuMs += Math.max(0, soMs);
        mocCuoi = ketThuc;
        if (chuaLuuMs >= CHU_KY_LUU_MS
                || chuaLuuMs >= deadline.getConPhaiHocMs()
                || ketThuc >= deadline.hanLuc) {
            luu();
        } else {
            hienTienDo();
        }
    }

    /** Lưu phần giờ học còn đang gom. Gọi khi tạm dừng, hết đoạn học hoặc rời màn hình. */
    public void luu() {
        if (deadline == null || chuaLuuMs == 0) {
            return;
        }
        boolean vuaXong = store.ghiGioHoc(deadline, mocCuoi - chuaLuuMs, mocCuoi);
        chuaLuuMs = 0;

        if (vuaXong) {
            ketThuc(activity.getString(R.string.dl_study_done_format,
                    deadline.ten, DeadlineLogic.NUOC_HOAN_THANH));
        } else if (deadline.getTrangThai(System.currentTimeMillis()) == Deadline.TrangThai.QUA_HAN) {
            store.capNhatQuaHan();
            ketThuc(activity.getString(R.string.dl_study_overdue_format,
                    deadline.ten, DeadlineLogic.NUOC_QUA_HAN));
        } else {
            hienTienDo();
        }
    }

    private void ketThuc(String thongBao) {
        deadline = null;
        tvDeadline.setText(thongBao);
        Toast.makeText(activity, thongBao, Toast.LENGTH_LONG).show();
    }

    private void hienTienDo() {
        if (deadline != null) {
            tvDeadline.setText(activity.getString(R.string.dl_study_progress_format, deadline.ten,
                    DeadlineLogic.dinhDangPhut((deadline.daHocMs + chuaLuuMs) / DeadlineLogic.MS_PHUT),
                    DeadlineLogic.dinhDangPhut(deadline.phutCanHoc)));
        }
    }
}
