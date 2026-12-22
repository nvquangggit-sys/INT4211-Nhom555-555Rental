package com.nhom555.rentaladmin.ui.lichxem;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.nhom555.rentaladmin.R;
import com.nhom555.rentaladmin.data.model.LichXemPhong;
import com.nhom555.rentaladmin.util.DinhDang;
import com.nhom555.rentaladmin.util.GiaoDien;
import com.nhom555.rentaladmin.util.TrangThai;

import java.util.ArrayList;
import java.util.List;

/** Adapter lịch xem phòng: hiển thị trạng thái, người đánh dấu đã xem và ghi chú. */
public class LichXemAdapter extends RecyclerView.Adapter<LichXemAdapter.VH> {

    public interface ThaoTac {
        /** Mở hộp thoại cập nhật trạng thái + ghi chú cho lịch xem. */
        void capNhat(LichXemPhong lich);
    }

    private final List<LichXemPhong> duLieu = new ArrayList<>();
    private final ThaoTac thaoTac;

    public LichXemAdapter(ThaoTac thaoTac) {
        this.thaoTac = thaoTac;
    }

    public void capNhat(List<LichXemPhong> moi) {
        duLieu.clear();
        if (moi != null) {
            duLieu.addAll(moi);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_lich_xem, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        LichXemPhong lx = duLieu.get(position);
        h.txtKhach.setText(lx.ten_khach == null ? "Khách" : lx.ten_khach);
        h.txtLienHe.setText((lx.sdt_khach == null ? "—" : lx.sdt_khach)
                + (lx.email_khach == null ? "" : " · " + lx.email_khach));
        h.txtPhong.setText("Phòng " + lx.so_phong
                + (lx.ten_khu == null ? "" : " · " + lx.ten_khu));
        h.txtThoiGian.setText("Hẹn xem: " + DinhDang.ngayGio(lx.thoi_gian));
        GiaoDien.ganBadge(h.txtTrangThai, TrangThai.lichXem(lx.trang_thai));

        String nguoiDan = lx.ten_nguoi_dan == null ? "" : lx.ten_nguoi_dan.trim();
        if (nguoiDan.isEmpty() && "DA_XEM".equals(lx.trang_thai)) {
            nguoiDan = "Đã đánh dấu đã xem";
        }
        if (nguoiDan.isEmpty()) {
            h.txtNguoiDan.setVisibility(View.GONE);
        } else {
            h.txtNguoiDan.setVisibility(View.VISIBLE);
            h.txtNguoiDan.setText("Người đánh dấu: " + nguoiDan);
        }

        String ghiChu = lx.ghi_chu == null ? "" : lx.ghi_chu.trim();
        if (ghiChu.isEmpty()) {
            h.txtGhiChu.setVisibility(View.GONE);
        } else {
            h.txtGhiChu.setVisibility(View.VISIBLE);
            h.txtGhiChu.setText("Ghi chú: " + ghiChu);
        }

        // Từ chối là trạng thái cuối, không thao tác tiếp.
        boolean thaoTacDuoc = !"TU_CHOI".equals(lx.trang_thai);
        h.btnCapNhat.setVisibility(thaoTacDuoc ? View.VISIBLE : View.GONE);
        if (thaoTacDuoc) {
            if ("CHO_XAC_NHAN".equals(lx.trang_thai)) {
                h.btnCapNhat.setText("Xử lý lịch");
            } else if ("DA_XEM".equals(lx.trang_thai)) {
                h.btnCapNhat.setText("Ghi chú / cập nhật");
            } else {
                h.btnCapNhat.setText("Cập nhật");
            }
            h.btnCapNhat.setOnClickListener(v -> thaoTac.capNhat(lx));
        }
        h.itemView.setOnClickListener(v -> {
            if (thaoTacDuoc) {
                thaoTac.capNhat(lx);
            }
        });
    }

    @Override
    public int getItemCount() {
        return duLieu.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView txtKhach;
        final TextView txtLienHe;
        final TextView txtPhong;
        final TextView txtThoiGian;
        final TextView txtNguoiDan;
        final TextView txtGhiChu;
        final TextView txtTrangThai;
        final MaterialButton btnCapNhat;

        VH(@NonNull View v) {
            super(v);
            txtKhach = v.findViewById(R.id.txt_khach);
            txtLienHe = v.findViewById(R.id.txt_lien_he);
            txtPhong = v.findViewById(R.id.txt_phong);
            txtThoiGian = v.findViewById(R.id.txt_thoi_gian);
            txtNguoiDan = v.findViewById(R.id.txt_nguoi_dan);
            txtGhiChu = v.findViewById(R.id.txt_ghi_chu);
            txtTrangThai = v.findViewById(R.id.txt_trang_thai);
            btnCapNhat = v.findViewById(R.id.btn_cap_nhat);
        }
    }
}
