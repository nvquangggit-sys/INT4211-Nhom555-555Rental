package com.nhom555.rentaladmin.data.model;

/**
 * Một ảnh của phòng (bảng anh_phong).
 * POST /phong/:id/anh trả kèm anh_url và so_anh; PATCH đại diện trả anh_url.
 */
public class AnhPhong {
    public int id;
    public int phong_id;
    public String url;
    public boolean la_dai_dien;
    public Integer thu_tu;
    public String tao_luc;

    /** Ảnh đại diện hiện tại của phòng sau thao tác. */
    public String anh_url;
    /** Tổng số ảnh của phòng sau khi thêm (chỉ có ở POST). */
    public Integer so_anh;

    /** Đánh dấu mục dự phòng dựng từ phong.anh_url khi backend chưa trả danh sách ảnh. */
    public transient boolean chiLaAnhDaiDien;
}
