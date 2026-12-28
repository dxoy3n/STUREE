package vn.edu.hau.test.deadline;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import vn.edu.hau.test.R;

/** Danh sách deadline, xen kẽ dòng tiêu đề ngày (item_date_header) và thẻ (item_deadline). */
public class DeadlineAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface KhiBamDeadline {
        void bam(Deadline d);
    }

    private static final int LOAI_NGAY = 0;
    private static final int LOAI_DEADLINE = 1;

    /** Mỗi phần tử là String (ngày) hoặc Deadline. */
    private final List<Object> cacDong = new ArrayList<>();
    private final KhiBamDeadline khiBam;
    private Deadline.TrangThai trangThai = Deadline.TrangThai.SAP_TOI;

    public DeadlineAdapter(KhiBamDeadline khiBam) {
        this.khiBam = khiBam;
    }

    static String dinhDang(String mau, long thoiDiem) {
        return new SimpleDateFormat(mau, Locale.ROOT).format(new Date(thoiDiem));
    }

    static String tienDo(Context context, Deadline d) {
        return context.getString(R.string.dl_study_studied_format,
                DeadlineLogic.dinhDangPhut(d.daHocMs / DeadlineLogic.MS_PHUT),
                DeadlineLogic.dinhDangPhut(d.phutCanHoc));
    }

    public void hienThi(List<Deadline> danhSach, Deadline.TrangThai trangThai) {
        this.trangThai = trangThai;
        cacDong.clear();
        String ngayTruoc = null;
        for (Deadline d : danhSach) {
            String ngay = dinhDang("dd/MM/yyyy", d.getMocHienThi());
            if (!ngay.equals(ngayTruoc)) {
                cacDong.add(ngay);
                ngayTruoc = ngay;
            }
            cacDong.add(d);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return cacDong.size();
    }

    @Override
    public int getItemViewType(int position) {
        return cacDong.get(position) instanceof String ? LOAI_NGAY : LOAI_DEADLINE;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == LOAI_NGAY) {
            return new RecyclerView.ViewHolder(
                    inflater.inflate(R.layout.item_date_header, parent, false)) {
            };
        }
        return new DeadlineHolder(inflater.inflate(R.layout.item_deadline, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Object dong = cacDong.get(position);
        if (dong instanceof String) {
            ((TextView) holder.itemView).setText((String) dong);
        } else {
            ((DeadlineHolder) holder).gan((Deadline) dong);
        }
    }

    private class DeadlineHolder extends RecyclerView.ViewHolder {
        private final MaterialCardView card;
        private final TextView tvTitle, tvDue, tvReward, tvExtra, tvStudy;
        private final View ivDrop, ivCheck;

        DeadlineHolder(View v) {
            super(v);
            card = (MaterialCardView) v;
            tvTitle = v.findViewById(R.id.tvTitle);
            tvDue = v.findViewById(R.id.tvDue);
            tvReward = v.findViewById(R.id.tvReward);
            tvExtra = v.findViewById(R.id.tvExtra);
            tvStudy = v.findViewById(R.id.tvStudy);
            ivDrop = v.findViewById(R.id.ivDrop);
            ivCheck = v.findViewById(R.id.ivCheck);
        }

        void gan(Deadline d) {
            Context context = card.getContext();
            boolean quaHan = trangThai == Deadline.TrangThai.QUA_HAN;
            boolean hoanThanh = trangThai == Deadline.TrangThai.HOAN_THANH;

            tvTitle.setText(d.ten);
            tvDue.setText(context.getString(R.string.dl_item_due_format, dinhDang("HH'h'mm", d.hanLuc)));
            tvDue.setVisibility(hoanThanh ? View.GONE : View.VISIBLE);

            tvStudy.setText(d.phutCanHoc > 0
                    ? tienDo(context, d) : context.getString(R.string.dl_study_unset));
            tvStudy.setVisibility(hoanThanh && d.phutCanHoc == 0 ? View.GONE : View.VISIBLE);

            tvReward.setText(context.getString(R.string.dl_penalty_format, DeadlineLogic.NUOC_QUA_HAN));
            tvReward.setVisibility(quaHan ? View.VISIBLE : View.GONE);
            ivDrop.setVisibility(quaHan ? View.VISIBLE : View.GONE);

            tvExtra.setText(hoanThanh
                    ? context.getString(R.string.dl_item_completed_format,
                            dinhDang("HH:mm dd/MM/yyyy", d.hoanThanhLuc))
                    : context.getString(R.string.dl_item_created_format,
                            dinhDang("HH:mm dd/MM/yyyy", d.taoLuc)));
            tvExtra.setVisibility(quaHan ? View.GONE : View.VISIBLE);
            ivCheck.setVisibility(hoanThanh ? View.VISIBLE : View.GONE);

            card.setCardBackgroundColor(ContextCompat.getColor(context,
                    hoanThanh ? R.color.dl_green_light : R.color.white));
            card.setStrokeWidth(hoanThanh ? 0
                    : Math.round(2 * context.getResources().getDisplayMetrics().density));
            card.setOnClickListener(v -> khiBam.bam(d));
        }
    }
}
