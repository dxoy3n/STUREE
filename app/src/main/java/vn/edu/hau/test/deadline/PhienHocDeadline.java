package vn.edu.hau.test.deadline;

import android.app.Activity;
import android.app.Dialog;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import vn.edu.hau.test.DialogUtil;
import vn.edu.hau.test.R;

/**
 * Nối một phiên học (Pomodoro hoặc Tự chọn) với deadline đã chọn: cộng dồn giờ học,
 * cộng nước khi đủ giờ, trừ nước khi quá hạn và hiện popup báo kết quả.
 */
public class PhienHocDeadline {

    /** Mã deadline gửi kèm khi mở màn thiết lập hoặc màn phiên học. */
    public static final String EXTRA_DEADLINE_ID = "extra_deadline_id";
    public static final long KHONG_CHON = 0;

    /** Gom giờ học rồi mới lưu, để không ghi xuống máy mỗi giây. */
    private static final long CHU_KY_LUU_MS = 10_000L;

    private final Activity activity;
    /** null khi học tự do hoặc khi deadline đã xong / đã quá hạn. */
    private Deadline deadline;
    private DeadlineStore store;
    private long chuaLuuMs = 0;
    private long mocCuoi;
    /** Tổng thời gian đã học trong phiên này, kể cả khi học tự do. */
    private long tongHocMs = 0;
    /** Lần gọi them() gần nhất vừa làm deadline hoàn thành. */
    private boolean vuaXongDeadline = false;
    private Dialog popup;

    public PhienHocDeadline(Activity activity) {
        this.activity = activity;

        long id = activity.getIntent().getLongExtra(EXTRA_DEADLINE_ID, KHONG_CHON);
        if (id != KHONG_CHON) {
            store = new DeadlineStore(activity);
            deadline = store.tim(id);
        }
    }

    /** Vừa học thêm soMs, tính đến thời điểm ketThuc. Không gọi khi đang nghỉ. */
    public void them(long soMs, long ketThuc) {
        tongHocMs += Math.max(0, soMs);
        vuaXongDeadline = false;
        if (deadline == null) {
            return;
        }
        chuaLuuMs += Math.max(0, soMs);
        mocCuoi = ketThuc;
        if (chuaLuuMs >= CHU_KY_LUU_MS
                || chuaLuuMs >= deadline.getConPhaiHocMs()
                || ketThuc >= deadline.hanLuc) {
            luu();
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
            vuaXongDeadline = true;
            hienPopup(R.drawable.img_mascot_happy, R.string.summary_deadline_done, deadline.ten,
                    activity.getString(R.string.dl_reward_format, DeadlineLogic.NUOC_HOAN_THANH));
            deadline = null;
        } else if (deadline.getTrangThai(System.currentTimeMillis()) == Deadline.TrangThai.QUA_HAN) {
            store.capNhatQuaHan();
            hienPopup(R.drawable.img_mascot_sad, R.string.summary_deadline_overdue, deadline.ten,
                    activity.getString(R.string.dl_penalty_format, DeadlineLogic.NUOC_QUA_HAN));
            deadline = null;
        }
    }

    /** Học xong đoạn học cuối của phiên. Deadline vừa hoàn thành cùng lúc thì popup đó là đủ. */
    public void hocXongPhien() {
        if (vuaXongDeadline) {
            return;
        }
        String thoiGian = DeadlineLogic.dinhDangPhut(tongHocMs / DeadlineLogic.MS_PHUT)
                .replace("giờ", "tiếng");
        Runnable hien = () -> hienPopup(R.drawable.img_mascot_happy, R.string.summary_studied,
                activity.getString(R.string.summary_time_format, thoiGian), null);
        if (popup != null && popup.isShowing()) {
            popup.setOnDismissListener(d -> hien.run()); // đợi đóng popup deadline đang mở
        } else {
            hien.run();
        }
    }

    /** Bấm Đặt lại: phần đã học vẫn tính cho deadline, nhưng phiên tính lại từ đầu. */
    public void datLai() {
        luu();
        tongHocMs = 0;
    }

    /** Gọi khi đóng màn hình. */
    public void dong() {
        luu();
        if (popup != null) {
            popup.setOnDismissListener(null);
            popup.dismiss();
        }
    }

    /** nuoc == null thì ẩn dòng nước. Popup ở lại đến khi người dùng chạm vào. */
    private void hienPopup(@DrawableRes int mascot, @StringRes int tieuDe, String noiDung, String nuoc) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            Toast.makeText(activity, activity.getString(tieuDe) + ": " + noiDung, Toast.LENGTH_LONG).show();
            return;
        }
        popup = DialogUtil.tao(activity, R.layout.dialog_study_summary);
        ((ImageView) popup.findViewById(R.id.img_summary_mascot)).setImageResource(mascot);
        ((TextView) popup.findViewById(R.id.tv_summary_title)).setText(tieuDe);
        ((TextView) popup.findViewById(R.id.tv_summary_content)).setText(noiDung);
        ((TextView) popup.findViewById(R.id.tv_summary_water)).setText(nuoc);
        popup.findViewById(R.id.layout_summary_water).setVisibility(nuoc == null ? View.GONE : View.VISIBLE);
        Dialog dangMo = popup;
        dangMo.findViewById(R.id.dialog_study_summary).setOnClickListener(v -> dangMo.dismiss());
        dangMo.show();
    }
}
