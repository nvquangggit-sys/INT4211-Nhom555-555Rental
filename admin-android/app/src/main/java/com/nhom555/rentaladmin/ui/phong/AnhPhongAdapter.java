package com.nhom555.rentaladmin.ui.phong;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.nhom555.rentaladmin.R;
import com.nhom555.rentaladmin.data.model.AnhPhong;
import com.nhom555.rentaladmin.util.Anh;

import java.util.ArrayList;
import java.util.List;

/** Adapter danh sách ảnh phòng: xem lớn, đặt đại diện, xóa (chỉ CHU_TRO với ảnh thật). */
public class AnhPhongAdapter extends RecyclerView.Adapter<AnhPhongAdapter.VH> {

    public interface ThaoTac {
        void xem(AnhPhong anh);

        void datDaiDien(AnhPhong anh);

        void xoa(AnhPhong anh);
    }

    private final List<AnhPhong> duLieu = new ArrayList<>();
    private final boolean laChuTro;
    private final ThaoTac thaoTac;

    public AnhPhongAdapter(boolean laChuTro, ThaoTac thaoTac) {
        this.laChuTro = laChuTro;
        this.thaoTac = thaoTac;
    }

    public void capNhat(List<AnhPhong> moi) {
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
                .inflate(R.layout.item_anh_phong, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        AnhPhong a = duLieu.get(position);
        h.txtThuTu.setText("Ảnh #" + (position + 1));
        h.txtDaiDien.setVisibility(a.la_dai_dien ? View.VISIBLE : View.GONE);
        Anh.tai(h.imgAnh, a.url);

        boolean laAnhDaiDienDuPhong = a.id <= 0 || a.chiLaAnhDaiDien;
        if (laAnhDaiDienDuPhong) {
            h.txtGhiChu.setText("Ảnh đại diện hiện có (máy chủ chưa trả danh sách ảnh đầy đủ)");
        } else {
            h.txtGhiChu.setText("Bấm ảnh để xem lớn");
        }

        boolean thaoTacDuoc = laChuTro && !laAnhDaiDienDuPhong;
        h.btnDaiDien.setVisibility(thaoTacDuoc && !a.la_dai_dien ? View.VISIBLE : View.GONE);
        h.btnXoaAnh.setVisibility(thaoTacDuoc ? View.VISIBLE : View.GONE);

        h.imgAnh.setOnClickListener(v -> thaoTac.xem(a));
        h.itemView.setOnClickListener(v -> thaoTac.xem(a));
        if (thaoTacDuoc) {
            h.btnDaiDien.setOnClickListener(v -> thaoTac.datDaiDien(a));
            h.btnXoaAnh.setOnClickListener(v -> thaoTac.xoa(a));
        } else {
            h.btnDaiDien.setOnClickListener(null);
            h.btnXoaAnh.setOnClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return duLieu.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView imgAnh;
        final TextView txtThuTu;
        final TextView txtDaiDien;
        final TextView txtGhiChu;
        final MaterialButton btnDaiDien;
        final MaterialButton btnXoaAnh;

        VH(@NonNull View v) {
            super(v);
            imgAnh = v.findViewById(R.id.img_anh);
            txtThuTu = v.findViewById(R.id.txt_thu_tu);
            txtDaiDien = v.findViewById(R.id.txt_dai_dien);
            txtGhiChu = v.findViewById(R.id.txt_ghi_chu);
            btnDaiDien = v.findViewById(R.id.btn_dai_dien);
            btnXoaAnh = v.findViewById(R.id.btn_xoa_anh);
        }
    }
}
