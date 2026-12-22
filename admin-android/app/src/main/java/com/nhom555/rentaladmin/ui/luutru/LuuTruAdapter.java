package com.nhom555.rentaladmin.ui.luutru;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.nhom555.rentaladmin.R;
import com.nhom555.rentaladmin.data.model.LuuTru;
import com.nhom555.rentaladmin.util.DinhDang;
import com.nhom555.rentaladmin.util.GiaoDien;
import com.nhom555.rentaladmin.util.TrangThai;

import java.util.ArrayList;
import java.util.List;

/** Adapter khai báo lưu trú: duyệt / từ chối / ngừng lưu trú và xem chi tiết nhóm. */
public class LuuTruAdapter extends RecyclerView.Adapter<LuuTruAdapter.VH> {

    public interface ThaoTac {
        void duyet(LuuTru luuTru);

        void tuChoi(LuuTru luuTru);

        void ngung(LuuTru luuTru);

        void chiTiet(LuuTru luuTru);
    }

    private final List<LuuTru> duLieu = new ArrayList<>();
    private final ThaoTac thaoTac;

    public LuuTruAdapter(ThaoTac thaoTac) {
        this.thaoTac = thaoTac;
    }

    public void capNhat(List<LuuTru> moi) {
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
                .inflate(R.layout.item_luu_tru, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        LuuTru lt = duLieu.get(position);
        h.txtHoTen.setText(lt.ho_ten == null || lt.ho_ten.trim().isEmpty()
                ? "Người lưu trú" : lt.ho_ten);
        GiaoDien.ganBadge(h.txtTrangThai, TrangThai.luuTru(lt.trang_thai));

        String vaiTro = lt.tenVaiTro() + " · " + lt.tenHinhThuc();
        if (lt.quan_he != null && !lt.quan_he.trim().isEmpty()) {
            vaiTro += " · Quan hệ: " + lt.quan_he.trim();
        }
        h.txtVaiTro.setText(vaiTro);

        StringBuilder giayTo = new StringBuilder();
        giayTo.append("CCCD: ").append(rong(lt.cccd) ? "—" : lt.cccd.trim());
        giayTo.append(" · SĐT: ").append(rong(lt.sdt) ? "—" : lt.sdt.trim());
        if (!rong(lt.ngay_sinh)) {
            giayTo.append(" · Sinh: ").append(DinhDang.ngay(lt.ngay_sinh));
        }
        h.txtGiayTo.setText(giayTo.toString());

        StringBuilder phong = new StringBuilder("Phòng ")
                .append(lt.so_phong == null ? "—" : lt.so_phong);
        if (!rong(lt.ten_khu)) {
            phong.append(" · ").append(lt.ten_khu.trim());
        }
        if (!rong(lt.khu_vuc)) {
            phong.append(" · ").append(lt.khu_vuc.trim());
        }
        h.txtPhong.setText(phong.toString());

        StringBuilder nguoiKhai = new StringBuilder("Người khai: ")
                .append(rong(lt.ten_nguoi_thue) ? "—" : lt.ten_nguoi_thue.trim());
        if (!rong(lt.email_nguoi_thue)) {
            nguoiKhai.append(" · ").append(lt.email_nguoi_thue.trim());
        }
        if (!rong(lt.sdt_nguoi_thue)) {
            nguoiKhai.append(" · ").append(lt.sdt_nguoi_thue.trim());
        }
        h.txtNguoiKhai.setText(nguoiKhai.toString());

        if (rong(lt.ly_do_tu_choi)) {
            h.txtLyDo.setVisibility(View.GONE);
        } else {
            h.txtLyDo.setVisibility(View.VISIBLE);
            h.txtLyDo.setText("Lý do từ chối: " + lt.ly_do_tu_choi.trim());
        }

        StringBuilder nguoiDuyet = new StringBuilder();
        if (!rong(lt.ten_nguoi_duyet)) {
            nguoiDuyet.append("Người duyệt: ").append(lt.ten_nguoi_duyet.trim());
        }
        if (!rong(lt.duyet_luc)) {
            if (nguoiDuyet.length() > 0) {
                nguoiDuyet.append(" · ");
            }
            nguoiDuyet.append(DinhDang.ngayGio(lt.duyet_luc));
        }
        if (nguoiDuyet.length() == 0) {
            h.txtNguoiDuyet.setVisibility(View.GONE);
        } else {
            h.txtNguoiDuyet.setVisibility(View.VISIBLE);
            h.txtNguoiDuyet.setText(nguoiDuyet.toString());
        }

        boolean laGiaDinh = "GIA_DINH".equals(lt.hinh_thuc);
        h.btnChiTiet.setVisibility(laGiaDinh ? View.VISIBLE : View.GONE);
        h.btnChiTiet.setOnClickListener(v -> thaoTac.chiTiet(lt));

        boolean choDuyet = "CHO_DUYET".equals(lt.trang_thai);
        boolean daDuyet = "DA_DUYET".equals(lt.trang_thai);
        h.btnDuyet.setVisibility(choDuyet ? View.VISIBLE : View.GONE);
        h.btnTuChoi.setVisibility(choDuyet ? View.VISIBLE : View.GONE);
        h.btnNgung.setVisibility(daDuyet ? View.VISIBLE : View.GONE);
        if (choDuyet) {
            h.btnDuyet.setOnClickListener(v -> thaoTac.duyet(lt));
            h.btnTuChoi.setOnClickListener(v -> thaoTac.tuChoi(lt));
        }
        if (daDuyet) {
            h.btnNgung.setOnClickListener(v -> thaoTac.ngung(lt));
        }
        h.itemView.setOnClickListener(v -> thaoTac.chiTiet(lt));
    }

    private static boolean rong(String s) {
        return s == null || s.trim().isEmpty();
    }

    @Override
    public int getItemCount() {
        return duLieu.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView txtHoTen;
        final TextView txtTrangThai;
        final TextView txtVaiTro;
        final TextView txtGiayTo;
        final TextView txtPhong;
        final TextView txtNguoiKhai;
        final TextView txtLyDo;
        final TextView txtNguoiDuyet;
        final MaterialButton btnChiTiet;
        final MaterialButton btnDuyet;
        final MaterialButton btnTuChoi;
        final MaterialButton btnNgung;

        VH(@NonNull View v) {
            super(v);
            txtHoTen = v.findViewById(R.id.txt_ho_ten);
            txtTrangThai = v.findViewById(R.id.txt_trang_thai);
            txtVaiTro = v.findViewById(R.id.txt_vai_tro);
            txtGiayTo = v.findViewById(R.id.txt_giay_to);
            txtPhong = v.findViewById(R.id.txt_phong);
            txtNguoiKhai = v.findViewById(R.id.txt_nguoi_khai);
            txtLyDo = v.findViewById(R.id.txt_ly_do);
            txtNguoiDuyet = v.findViewById(R.id.txt_nguoi_duyet);
            btnChiTiet = v.findViewById(R.id.btn_chi_tiet);
            btnDuyet = v.findViewById(R.id.btn_duyet);
            btnTuChoi = v.findViewById(R.id.btn_tu_choi);
            btnNgung = v.findViewById(R.id.btn_ngung);
        }
    }
}
