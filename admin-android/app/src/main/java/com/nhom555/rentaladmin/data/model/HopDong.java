package com.nhom555.rentaladmin.data.model;

/** Hợp đồng thuê phòng. GET /hop-dong trả kèm tên phòng, khu, người thuê. */
public class HopDong {
    public int id;
    public int phong_id;
    public int nguoi_thue_id;
    public String bat_dau;
    public String ket_thuc;
    public int tien_coc;
    public int so_nguoi;
    public String trang_thai;

    // Chấm dứt có báo trước / bàn giao phòng (cải tiến sau A15)
    public String ngay_bao_cham_dut;
    public String ngay_mong_ket_thuc;
    public String ly_do_cham_dut;
    public Integer nguoi_yeu_cau_id;
    public Boolean da_ban_giao;
    public String ban_giao_luc;
    public Integer ban_giao_boi;

    // Trường join
    public String so_phong;
    public int khu_tro_id;
    public int gia_thue;
    public String ten_khu;
    public String ten_nguoi_thue;
    public String sdt_nguoi_thue;
    public int so_ngay_con_lai;
    /** Số ngày từ hôm nay tới ngay_mong_ket_thuc; null nếu chưa báo chấm dứt. */
    public Integer so_ngay_toi_mong_ket_thuc;
}
