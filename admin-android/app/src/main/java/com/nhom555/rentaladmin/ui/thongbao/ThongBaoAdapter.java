package com.nhom555.rentaladmin.ui.thongbao;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.nhom555.rentaladmin.R;
import com.nhom555.rentaladmin.data.model.ThongBao;
import com.nhom555.rentaladmin.util.DinhDang;
import com.nhom555.rentaladmin.util.GiaoDien;
import com.nhom555.rentaladmin.util.TrangThai;

import java.util.ArrayList;
import java.util.List;

/** Adapter danh sách thông báo: phân biệt chưa đọc / đã đọc, bấm để đọc & điều hướng. */
public class ThongBaoAdapter extends RecyclerView.Adapter<ThongBaoAdapter.VH> {

    public interface ThaoTac {
        void bam(ThongBao thongBao);
    }

    private final List<ThongBao> duLieu = new ArrayList<>();
    private final ThaoTac thaoTac;

    public ThongBaoAdapter(ThaoTac thaoTac) {
        this.thaoTac = thaoTac;
    }

    public void capNhat(List<ThongBao> moi) {
        duLieu.clear();
        if (moi != null) {
            duLieu.addAll(moi);
        }
        notifyDataSetChanged();
    }

    public List<ThongBao> layDuLieu() {
        return duLieu;
    }

    public int demChuaDoc() {
        int dem = 0;
        for (ThongBao tb : duLieu) {
            if (tb != null && !tb.da_doc) {
                dem++;
            }
        }
        return dem;
    }

    /** Đánh dấu toàn bộ đã đọc trên dữ liệu đang hiển thị (sau khi API thành công). */
    public void danhDauTatCaDaDoc() {
        for (ThongBao tb : duLieu) {
            if (tb != null) {
                tb.da_doc = true;
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_thong_bao, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ThongBao tb = duLieu.get(position);
        GiaoDien.ganBadge(h.txtLoai, TrangThai.thongBao(tb.loai));
        h.txtThoiGian.setText(DinhDang.ngayGio(tb.tao_luc));
        h.txtTieuDe.setText(tb.tieu_de == null || tb.tieu_de.trim().isEmpty()
                ? "Thông báo" : tb.tieu_de.trim());
        String noiDung = tb.noi_dung == null ? "" : tb.noi_dung.trim();
        if (noiDung.isEmpty()) {
            h.txtNoiDung.setVisibility(View.GONE);
        } else {
            h.txtNoiDung.setVisibility(View.VISIBLE);
            h.txtNoiDung.setText(noiDung);
        }

        boolean chuaDoc = !tb.da_doc;
        h.cham.setVisibility(chuaDoc ? View.VISIBLE : View.GONE);
        h.txtTrangThaiDoc.setText(chuaDoc ? "Chưa đọc · bấm để xem" : "Đã đọc");
        h.txtTrangThaiDoc.setTextColor(ContextCompat.getColor(h.itemView.getContext(),
                chuaDoc ? R.color.danger : R.color.text_secondary));
        h.txtTieuDe.setTextColor(ContextCompat.getColor(h.itemView.getContext(),
                chuaDoc ? R.color.text_primary : R.color.text_secondary));
        h.card.setStrokeColor(ContextCompat.getColor(h.itemView.getContext(),
                chuaDoc ? R.color.brand_500 : R.color.divider));
        h.card.setStrokeWidth(GiaoDien.dp(h.itemView.getContext(), chuaDoc ? 2 : 1));
        h.card.setAlpha(chuaDoc ? 1f : 0.78f);
        h.card.setOnClickListener(v -> thaoTac.bam(tb));
    }

    @Override
    public int getItemCount() {
        return duLieu.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final View cham;
        final TextView txtLoai;
        final TextView txtThoiGian;
        final TextView txtTieuDe;
        final TextView txtNoiDung;
        final TextView txtTrangThaiDoc;

        VH(@NonNull View v) {
            super(v);
            card = v.findViewById(R.id.the_thong_bao);
            cham = v.findViewById(R.id.cham_chua_doc);
            txtLoai = v.findViewById(R.id.txt_loai);
            txtThoiGian = v.findViewById(R.id.txt_thoi_gian);
            txtTieuDe = v.findViewById(R.id.txt_tieu_de);
            txtNoiDung = v.findViewById(R.id.txt_noi_dung);
            txtTrangThaiDoc = v.findViewById(R.id.txt_trang_thai_doc);
        }
    }
}
