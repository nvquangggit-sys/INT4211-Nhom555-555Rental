package com.nhom555.rentaladmin.data.model;

import java.util.List;

/**
 * Khai báo lưu trú (bảng nguoi_luu_tru) kèm thông tin join từ phòng, khu trọ, người thuê.
 * GET /luu-tru/:id trả thêm cung_nhom; PATCH duyệt trả thêm so_ban_ghi_cap_nhat, ca_nhom.
 */
public class LuuTru {
    public int id;
    public int nguoi_thue_id;
    public int phong_id;
    public String nhom_khai;
    public String hinh_thuc;
    public String vai_tro;
    public String ho_ten;
    public String cccd;
    public String ngay_sinh;
    public String sdt;
    public String quan_he;
    public String trang_thai;
    public String ly_do_tu_choi;
    public Integer nguoi_duyet_id;
    public String duyet_luc;
    public String tao_luc;
    public String cap_nhat_luc;

    // Trường join
    public String so_phong;
    public int khu_tro_id;
    public String ten_khu;
    public String khu_vuc;
    public int chu_tro_id;
    public String ten_nguoi_thue;
    public String email_nguoi_thue;
    public String sdt_nguoi_thue;
    public String ten_nguoi_duyet;

    // Chỉ có ở GET /luu-tru/:id
    public List<LuuTru> cung_nhom;

    // Chỉ có ở PATCH /luu-tru/:id/duyet
    public Integer so_ban_ghi_cap_nhat;
    public Boolean ca_nhom;

    public String tenHinhThuc() {
        if ("GIA_DINH".equals(hinh_thuc)) {
            return "Hộ gia đình";
        }
        if ("O_GHEP".equals(hinh_thuc)) {
            return "Ở ghép";
        }
        return hinh_thuc == null ? "—" : hinh_thuc;
    }

    public String tenVaiTro() {
        if ("DAI_DIEN".equals(vai_tro)) {
            return "Đại diện";
        }
        if ("THANH_VIEN".equals(vai_tro)) {
            return "Thành viên";
        }
        if ("BAN_THAN".equals(vai_tro)) {
            return "Bản thân";
        }
        return vai_tro == null ? "—" : vai_tro;
    }
}
