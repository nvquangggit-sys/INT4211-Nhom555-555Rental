package com.nhom555.rentaladmin.util;

import android.content.Context;

import com.nhom555.rentaladmin.data.TokenStore;
import com.nhom555.rentaladmin.data.model.AnhPhong;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Cache tạm danh sách ảnh phòng trong phiên làm việc, khóa theo userId + phòng.
 *
 * Từ backend main e0183c1, GET /phong/:id đã trả kèm anh_phong (tối đa 8 ảnh)
 * nên nguồn dữ liệu chính là phản hồi backend. Cache này chỉ là dự phòng và giữ
 * các ảnh vừa thao tác trong phiên (tải lên/xóa/đặt đại diện) để hiển thị ngay
 * mà không phải chờ tải lại chi tiết phòng; khi đăng xuất sẽ xóa sạch
 * (TokenStore.dangXuat gọi xoaTatCa).
 */
public final class AnhPhongCache {

    /** Bản sao dữ liệu trả ra để tránh bị sửa trực tiếp từ bên ngoài. */
    public static final class BanSao {
        public final List<AnhPhong> anh;
        public final int soAnh;

        BanSao(List<AnhPhong> anh, int soAnh) {
            this.anh = anh;
            this.soAnh = soAnh;
        }
    }

    private static final Map<String, BanSao> KHO = new HashMap<>();

    private AnhPhongCache() {
    }

    private static String khoa(Context context, int phongId) {
        return TokenStore.id(context) + ":" + phongId;
    }

    public static synchronized void luu(Context context, int phongId,
                                        List<AnhPhong> ds, int soAnh) {
        List<AnhPhong> sao = new ArrayList<>();
        if (ds != null) {
            for (AnhPhong a : ds) {
                if (a != null) {
                    sao.add(saoChep(a));
                }
            }
        }
        KHO.put(khoa(context, phongId), new BanSao(sao, Math.max(0, soAnh)));
    }

    public static synchronized BanSao lay(Context context, int phongId) {
        BanSao b = KHO.get(khoa(context, phongId));
        if (b == null) {
            return null;
        }
        List<AnhPhong> sao = new ArrayList<>();
        for (AnhPhong a : b.anh) {
            sao.add(saoChep(a));
        }
        return new BanSao(sao, b.soAnh);
    }

    public static synchronized void xoaTatCa() {
        KHO.clear();
    }

    public static synchronized void xoaPhong(Context context, int phongId) {
        KHO.remove(khoa(context, phongId));
    }

    public static AnhPhong saoChep(AnhPhong a) {
        AnhPhong b = new AnhPhong();
        b.id = a.id;
        b.phong_id = a.phong_id;
        b.url = a.url;
        b.la_dai_dien = a.la_dai_dien;
        b.thu_tu = a.thu_tu;
        b.tao_luc = a.tao_luc;
        b.anh_url = a.anh_url;
        b.so_anh = a.so_anh;
        b.chiLaAnhDaiDien = a.chiLaAnhDaiDien;
        return b;
    }
}
