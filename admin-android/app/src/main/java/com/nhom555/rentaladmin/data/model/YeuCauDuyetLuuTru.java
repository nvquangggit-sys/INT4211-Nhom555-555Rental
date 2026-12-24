package com.nhom555.rentaladmin.data.model;

/** Body của PATCH /luu-tru/:id/duyet. */
public class YeuCauDuyetLuuTru {
    /** DA_DUYET hoặc TU_CHOI. */
    public String trang_thai;
    /** true: áp dụng cho cả nhóm cùng nhom_khai + phòng (hộ gia đình). */
    public Boolean ca_nhom;
    /** Bắt buộc khi TU_CHOI, tối đa 500 ký tự. */
    public String ly_do;

    public YeuCauDuyetLuuTru() {
    }

    public YeuCauDuyetLuuTru(String trangThai, Boolean caNhom, String lyDo) {
        this.trang_thai = trangThai;
        this.ca_nhom = caNhom;
        this.ly_do = lyDo;
    }
}
