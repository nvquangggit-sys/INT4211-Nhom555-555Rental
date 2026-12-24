package com.nhom555.rentaladmin.util;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;

/**
 * Nén ảnh phía client trước khi tải lên backend:
 * - chỉ nhận JPEG, PNG, WebP, HEIC/HEIF (từ chối GIF và định dạng lạ);
 * - xử lý xoay theo EXIF;
 * - cạnh dài tối đa 1600 px, giữ nguyên tỉ lệ;
 * - xuất JPEG chất lượng ~82% (80–85%);
 * - nếu vẫn vượt 5 MB thì giảm chất lượng / thu nhỏ tiếp tới khi đạt.
 */
public final class NenAnh {

    public static final int CANH_DAI_TOI_DA = 1600;
    public static final int CHAT_LUONG_JPEG = 82;
    public static final long KICH_THUOC_TOI_DA = 5L * 1024 * 1024;

    private NenAnh() {
    }

    /** Kết quả nén để hiển thị tiến độ/log từng ảnh. */
    public static final class KetQua {
        public final byte[] duLieu;
        public final int rong;
        public final int cao;
        public final long kichThuocGoc;
        public final int chatLuong;

        KetQua(byte[] duLieu, int rong, int cao, long kichThuocGoc, int chatLuong) {
            this.duLieu = duLieu;
            this.rong = rong;
            this.cao = cao;
            this.kichThuocGoc = kichThuocGoc;
            this.chatLuong = chatLuong;
        }
    }

    /** Lỗi ảnh không hợp lệ/không đọc được (thông điệp thân thiện để hiện trên giao diện). */
    public static final class LoiAnh extends Exception {
        public LoiAnh(String thongDiep) {
            super(thongDiep);
        }
    }

    public static KetQua nen(Context context, Uri uri) throws IOException, LoiAnh {
        Context app = context.getApplicationContext();
        String mime = null;
        try {
            mime = app.getContentResolver().getType(uri);
        } catch (RuntimeException ignored) {
            // một số picker không cung cấp MIME, sẽ kiểm tra bằng header
        }
        if (mime != null) {
            String m = mime.toLowerCase(Locale.ROOT);
            if (m.contains("gif")) {
                throw new LoiAnh("Không hỗ trợ ảnh GIF. Chỉ nhận JPEG, PNG, WebP hoặc HEIC.");
            }
            if (m.startsWith("image/")
                    && !(m.equals("image/jpeg") || m.equals("image/jpg") || m.equals("image/png")
                    || m.equals("image/webp") || m.equals("image/heic") || m.equals("image/heif"))) {
                throw new LoiAnh("Định dạng ảnh không được hỗ trợ (" + m + ").");
            }
        }

        byte[] header = new byte[16];
        int docDuoc = 0;
        try (InputStream in = app.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new LoiAnh("Không mở được ảnh đã chọn.");
            }
            int r;
            while (docDuoc < header.length
                    && (r = in.read(header, docDuoc, header.length - docDuoc)) > 0) {
                docDuoc += r;
            }
        }
        if (laGif(header, docDuoc)) {
            throw new LoiAnh("Không hỗ trợ ảnh GIF. Chỉ nhận JPEG, PNG, WebP hoặc HEIC.");
        }

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = app.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new LoiAnh("Không mở được ảnh đã chọn.");
            }
            BitmapFactory.decodeStream(in, null, bounds);
        } catch (RuntimeException e) {
            throw new LoiAnh("Không đọc được ảnh đã chọn.");
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw new LoiAnh("Tệp đã chọn không phải ảnh hợp lệ.");
        }

        long kichThuocGoc = demByte(app, uri);
        int maxGoc = Math.max(bounds.outWidth, bounds.outHeight);
        int sample = 1;
        // Giải mã ở mức tối đa ~2 lần cạnh đích để tiết kiệm RAM rồi thu nhỏ mượt bằng Matrix.
        while (maxGoc / (sample * 2) >= CANH_DAI_TOI_DA * 2) {
            sample *= 2;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap goc;
        try (InputStream in = app.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new LoiAnh("Không mở được ảnh đã chọn.");
            }
            goc = BitmapFactory.decodeStream(in, null, opts);
        } catch (OutOfMemoryError e) {
            throw new LoiAnh("Ảnh quá lớn để xử lý.");
        } catch (RuntimeException e) {
            throw new LoiAnh("Không giải mã được ảnh đã chọn.");
        }
        if (goc == null) {
            throw new LoiAnh("Không giải mã được ảnh đã chọn.");
        }

        // Xoay/lật theo EXIF.
        int orientation = ExifInterface.ORIENTATION_NORMAL;
        try (InputStream in = app.getContentResolver().openInputStream(uri)) {
            if (in != null) {
                ExifInterface exif = new ExifInterface(in);
                orientation = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL);
            }
        } catch (IOException | RuntimeException ignored) {
            // Không đọc được EXIF: giữ nguyên hướng ảnh.
        }

        Bitmap chinhHuong = apDungExif(goc, orientation);
        if (chinhHuong != goc) {
            goc.recycle();
        }

        // Thu nhỏ để cạnh dài <= 1600 px, giữ tỉ lệ.
        int w = chinhHuong.getWidth();
        int h = chinhHuong.getHeight();
        int max = Math.max(w, h);
        Bitmap hienTai = chinhHuong;
        if (max > CANH_DAI_TOI_DA) {
            float tiLe = (float) CANH_DAI_TOI_DA / (float) max;
            int wMoi = Math.max(1, Math.round(w * tiLe));
            int hMoi = Math.max(1, Math.round(h * tiLe));
            Bitmap thuNho = Bitmap.createScaledBitmap(chinhHuong, wMoi, hMoi, true);
            if (thuNho != chinhHuong) {
                chinhHuong.recycle();
            }
            hienTai = thuNho;
        }

        int chatLuong = CHAT_LUONG_JPEG;
        byte[] ketQua;
        int rongCuoi;
        int caoCuoi;
        try {
            ketQua = nenJpeg(hienTai, chatLuong);
            while (ketQua.length > KICH_THUOC_TOI_DA) {
                if (chatLuong > 70) {
                    chatLuong -= 7;
                    ketQua = nenJpeg(hienTai, chatLuong);
                } else {
                    int wNho = Math.round(hienTai.getWidth() * 0.8f);
                    int hNho = Math.round(hienTai.getHeight() * 0.8f);
                    if (wNho < 320 || hNho < 320) {
                        throw new LoiAnh("Không thể nén ảnh xuống dưới 5 MB.");
                    }
                    Bitmap nhoHon = Bitmap.createScaledBitmap(hienTai, wNho, hNho, true);
                    if (nhoHon != hienTai) {
                        hienTai.recycle();
                    }
                    hienTai = nhoHon;
                    chatLuong = 80;
                    ketQua = nenJpeg(hienTai, chatLuong);
                }
            }
            rongCuoi = hienTai.getWidth();
            caoCuoi = hienTai.getHeight();
        } catch (OutOfMemoryError e) {
            throw new LoiAnh("Ảnh quá lớn để nén.");
        } finally {
            if (hienTai != null && !hienTai.isRecycled()) {
                hienTai.recycle();
            }
        }

        return new KetQua(ketQua, rongCuoi, caoCuoi, kichThuocGoc, chatLuong);
    }

    private static byte[] nenJpeg(Bitmap bitmap, int chatLuong) {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, chatLuong, bos);
        return bos.toByteArray();
    }

    private static Bitmap apDungExif(Bitmap goc, int orientation) {
        Matrix m = new Matrix();
        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                m.postRotate(90);
                break;
            case ExifInterface.ORIENTATION_ROTATE_180:
                m.postRotate(180);
                break;
            case ExifInterface.ORIENTATION_ROTATE_270:
                m.postRotate(270);
                break;
            case ExifInterface.ORIENTATION_FLIP_HORIZONTAL:
                m.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_FLIP_VERTICAL:
                m.postScale(1, -1);
                break;
            case ExifInterface.ORIENTATION_TRANSPOSE:
                m.postRotate(90);
                m.postScale(-1, 1);
                break;
            case ExifInterface.ORIENTATION_TRANSVERSE:
                m.postRotate(270);
                m.postScale(-1, 1);
                break;
            default:
                return goc;
        }
        Bitmap xoay = Bitmap.createBitmap(goc, 0, 0, goc.getWidth(), goc.getHeight(), m, true);
        return xoay == null ? goc : xoay;
    }

    private static boolean laGif(byte[] header, int len) {
        return len >= 6 && header[0] == 'G' && header[1] == 'I' && header[2] == 'F'
                && header[3] == '8' && (header[4] == '7' || header[4] == '9') && header[5] == 'a';
    }

    private static long demByte(Context app, Uri uri) {
        long tong = 0;
        try (InputStream in = app.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                return 0;
            }
            byte[] dem = new byte[16 * 1024];
            int r;
            while ((r = in.read(dem)) > 0) {
                tong += r;
            }
        } catch (IOException | RuntimeException ignored) {
            return 0;
        }
        return tong;
    }
}
