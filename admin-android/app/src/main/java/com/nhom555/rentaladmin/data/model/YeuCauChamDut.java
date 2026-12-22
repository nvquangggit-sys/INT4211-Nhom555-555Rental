package com.nhom555.rentaladmin.data.model;

/** Body của POST /hop-dong/:id/cham-dut. */
public class YeuCauChamDut {
    /** Ngày mong kết thúc dạng YYYY-MM-DD, phải >= hôm nay + 7 ngày. */
    public String ngay_mong_ket_thuc;
    /** Lý do chấm dứt, bắt buộc, tối đa 500 ký tự. */
    public String ly_do;

    public YeuCauChamDut() {
    }

    public YeuCauChamDut(String ngayMongKetThuc, String lyDo) {
        this.ngay_mong_ket_thuc = ngayMongKetThuc;
        this.ly_do = lyDo;
    }
}
