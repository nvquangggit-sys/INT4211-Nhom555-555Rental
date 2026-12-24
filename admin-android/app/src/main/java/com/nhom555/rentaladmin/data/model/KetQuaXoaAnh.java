package com.nhom555.rentaladmin.data.model;

/** Response của DELETE /phong/:id/anh/:anhId. */
public class KetQuaXoaAnh {
    public boolean da_xoa;
    public int id;
    public AnhPhong anh_dai_dien;
    public String anh_url;
}
