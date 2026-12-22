package com.nhom555.rentaladmin.ui.hopdong;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.nhom555.rentaladmin.R;
import com.nhom555.rentaladmin.data.model.HopDong;
import com.nhom555.rentaladmin.util.DinhDang;
import com.nhom555.rentaladmin.util.GiaoDien;
import com.nhom555.rentaladmin.util.TrangThai;

import java.util.ArrayList;
import java.util.List;

/** Adapter hợp đồng thuê, kèm luồng báo chấm dứt và bàn giao phòng. */
public class HopDongAdapter extends RecyclerView.Adapter<HopDongAdapter.VH> {

    public interface ThaoTac {
        void giaHan(HopDong hopDong);

        void ketThuc(HopDong hopDong);

        void baoChamDut(HopDong hopDong);

        void banGiao(HopDong hopDong);

        void chon(HopDong hopDong);
    }

    private final List<HopDong> duLieu = new ArrayList<>();
    private final boolean laChuTro;
    private final ThaoTac thaoTac;

    public HopDongAdapter(boolean laChuTro, ThaoTac thaoTac) {
        this.laChuTro = laChuTro;
        this.thaoTac = thaoTac;
    }

    public void capNhat(List<HopDong> moi) {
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
                .inflate(R.layout.item_hop_dong, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        HopDong hd = duLieu.get(position);
        String khu = hd.ten_khu == null ? "" : " · " + hd.ten_khu;
        h.txtPhong.setText("Phòng " + hd.so_phong + khu);
        h.txtNguoiThue.setText("Người thuê: "
                + (hd.ten_nguoi_thue == null ? "—" : hd.ten_nguoi_thue)
                + (hd.sdt_nguoi_thue == null ? "" : " · " + hd.sdt_nguoi_thue));
        h.txtThoiHan.setText(DinhDang.ngay(hd.bat_dau) + " → " + DinhDang.ngay(hd.ket_thuc));
        String conLai;
        if (hd.so_ngay_con_lai > 0) {
            conLai = "Còn " + hd.so_ngay_con_lai + " ngày";
        } else if (hd.so_ngay_con_lai == 0) {
            conLai = "Hết hạn hôm nay";
        } else {
            conLai = "Đã quá hạn " + Math.abs(hd.so_ngay_con_lai) + " ngày";
        }
        h.txtConLai.setText(conLai + " · Cọc " + DinhDang.tien(hd.tien_coc)
                + " · " + hd.so_nguoi + " người");
        GiaoDien.ganBadge(h.txtTrangThai, TrangThai.hopDong(hd.trang_thai));

        boolean hieuLuc = "HIEU_LUC".equals(hd.trang_thai);
        boolean choChamDut = "CHO_CHAM_DUT".equals(hd.trang_thai);
        boolean daChamDut = "DA_CHAM_DUT".equals(hd.trang_thai);

        // Thông tin báo chấm dứt / bàn giao (nếu có).
        StringBuilder sb = new StringBuilder();
        if (hd.ngay_mong_ket_thuc != null && !hd.ngay_mong_ket_thuc.trim().isEmpty()) {
            sb.append("Mong kết thúc: ").append(DinhDang.ngay(hd.ngay_mong_ket_thuc));
            if (choChamDut) {
                int con = hd.so_ngay_toi_mong_ket_thuc != null
                        ? hd.so_ngay_toi_mong_ket_thuc
                        : DinhDang.soNgayTuHomNay(hd.ngay_mong_ket_thuc);
                if (con > 0) {
                    sb.append(" (còn ").append(con).append(" ngày)");
                } else {
                    sb.append(" (đã đến ngày bàn giao)");
                }
            }
        }
        if (hd.ly_do_cham_dut != null && !hd.ly_do_cham_dut.trim().isEmpty()) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            sb.append("Lý do: ").append(hd.ly_do_cham_dut.trim());
        }
        if (Boolean.TRUE.equals(hd.da_ban_giao)) {
            if (sb.length() > 0) {
                sb.append("\n");
            }
            String luc = hd.ban_giao_luc == null ? "" : " lúc " + DinhDang.ngayGio(hd.ban_giao_luc);
            sb.append("Đã bàn giao phòng").append(luc);
        }
        if (sb.length() == 0) {
            h.txtChamDut.setVisibility(View.GONE);
        } else {
            h.txtChamDut.setVisibility(View.VISIBLE);
            h.txtChamDut.setText(sb.toString());
            int mau = daChamDut ? R.color.danger : R.color.warning;
            h.txtChamDut.setTextColor(h.txtChamDut.getContext().getColor(mau));
        }

        // HIEU_LUC: Gia hạn / Kết thúc / Báo chấm dứt (chỉ CHU_TRO).
        int hienHieuLuc = laChuTro && hieuLuc ? View.VISIBLE : View.GONE;
        h.btnGiaHan.setVisibility(hienHieuLuc);
        h.btnKetThuc.setVisibility(hienHieuLuc);
        h.btnBaoChamDut.setVisibility(hienHieuLuc);
        h.btnGiaHan.setOnClickListener(v -> thaoTac.giaHan(hd));
        h.btnKetThuc.setOnClickListener(v -> thaoTac.ketThuc(hd));
        h.btnBaoChamDut.setOnClickListener(v -> thaoTac.baoChamDut(hd));

        // CHO_CHAM_DUT: Bàn giao phòng chỉ bật khi đã đến ngày mong kết thúc (chỉ CHU_TRO).
        boolean hienBanGiao = laChuTro && choChamDut;
        h.btnBanGiao.setVisibility(hienBanGiao ? View.VISIBLE : View.GONE);
        if (hienBanGiao) {
            // Ưu tiên số ngày backend tính theo CURRENT_DATE (tránh lệch múi giờ quanh nửa đêm);
            // chỉ khi backend không trả (bản cũ) mới tự tính theo ngày máy.
            boolean denNgay;
            if (hd.so_ngay_toi_mong_ket_thuc != null) {
                denNgay = hd.so_ngay_toi_mong_ket_thuc <= 0;
            } else {
                denNgay = hd.ngay_mong_ket_thuc != null
                        && !hd.ngay_mong_ket_thuc.trim().isEmpty()
                        && DinhDang.soNgayTuHomNay(hd.ngay_mong_ket_thuc) <= 0;
            }
            h.btnBanGiao.setEnabled(denNgay);
            h.btnBanGiao.setAlpha(denNgay ? 1f : 0.45f);
            h.btnBanGiao.setOnClickListener(denNgay
                    ? v -> thaoTac.banGiao(hd)
                    : v -> { /* chưa đến ngày: nút bị tắt */ });
        }
        h.itemView.setOnClickListener(v -> thaoTac.chon(hd));
    }

    @Override
    public int getItemCount() {
        return duLieu.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView txtPhong;
        final TextView txtNguoiThue;
        final TextView txtThoiHan;
        final TextView txtConLai;
        final TextView txtChamDut;
        final TextView txtTrangThai;
        final MaterialButton btnGiaHan;
        final MaterialButton btnKetThuc;
        final MaterialButton btnBaoChamDut;
        final MaterialButton btnBanGiao;

        VH(@NonNull View v) {
            super(v);
            txtPhong = v.findViewById(R.id.txt_phong);
            txtNguoiThue = v.findViewById(R.id.txt_nguoi_thue);
            txtThoiHan = v.findViewById(R.id.txt_thoi_han);
            txtConLai = v.findViewById(R.id.txt_con_lai);
            txtChamDut = v.findViewById(R.id.txt_cham_dut);
            txtTrangThai = v.findViewById(R.id.txt_trang_thai);
            btnGiaHan = v.findViewById(R.id.btn_gia_han);
            btnKetThuc = v.findViewById(R.id.btn_ket_thuc);
            btnBaoChamDut = v.findViewById(R.id.btn_bao_cham_dut);
            btnBanGiao = v.findViewById(R.id.btn_ban_giao);
        }
    }
}
