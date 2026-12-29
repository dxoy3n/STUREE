package vn.edu.hau.test;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.widget.TextView;

public final class DialogUtil {

    private DialogUtil() { }

    public static Dialog tao(Context context, int layoutId) {
        Dialog dialog = new Dialog(context);
        dialog.setContentView(layoutId);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            int rong = (int) (context.getResources().getDisplayMetrics().widthPixels * 0.9);
            dialog.getWindow().setLayout(rong, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        return dialog;
    }

    /** Hiện dialog thành công (mascot + dòng chữ), tự đóng sau thoiGianMs rồi chạy khiDong. */
    public static void hienThanhCong(Context context, int thongDiepRes, long thoiGianMs, Runnable khiDong) {
        Dialog dialog = tao(context, R.layout.dialog_success);
        ((TextView) dialog.findViewById(R.id.tv_dialog_message)).setText(thongDiepRes);
        dialog.setOnDismissListener(d -> {
            if (khiDong != null) khiDong.run();
        });
        dialog.show();
        new Handler(Looper.getMainLooper()).postDelayed(dialog::dismiss, thoiGianMs);
    }
}