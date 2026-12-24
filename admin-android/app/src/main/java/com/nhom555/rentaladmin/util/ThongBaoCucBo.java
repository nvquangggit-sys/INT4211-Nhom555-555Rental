package com.nhom555.rentaladmin.util;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.text.TextUtils;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.nhom555.rentaladmin.R;
import com.nhom555.rentaladmin.data.model.ThongBao;
import com.nhom555.rentaladmin.ui.main.MainActivity;

/**
 * Thông báo cục bộ (Notification của hệ thống) khi app đang mở ở foreground:
 * - kênh "thong_bao_555" mức HIGH (Android 8+);
 * - bấm thông báo mở MainActivity kèm EXTRA_MO_MAN + EXTRA_THONG_BAO_ID để
 *   đánh dấu đã đọc và điều hướng theo loại thông báo;
 * - tôn trọng quyền POST_NOTIFICATIONS (Android 13+): chưa cấp quyền thì bỏ qua,
 *   badge trên toolbar vẫn cập nhật bình thường.
 */
public final class ThongBaoCucBo {

    public static final String KENH_ID = "thong_bao_555";
    public static final String KENH_TEN = "Thông báo 555Rental";

    private ThongBaoCucBo() {
    }

    /** Tạo kênh thông báo HIGH trên Android 8+ (gọi nhiều lần vẫn an toàn). */
    public static void taoKenh(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }
        try {
            NotificationManager nm = context.getApplicationContext()
                    .getSystemService(NotificationManager.class);
            if (nm == null || nm.getNotificationChannel(KENH_ID) != null) {
                return;
            }
            NotificationChannel kenh = new NotificationChannel(KENH_ID, KENH_TEN,
                    NotificationManager.IMPORTANCE_HIGH);
            kenh.setDescription("Thông báo lịch xem, lưu trú, sự cố, thanh toán và hợp đồng");
            kenh.enableVibration(true);
            kenh.setShowBadge(true);
            nm.createNotificationChannel(kenh);
        } catch (RuntimeException ignored) {
            // Không tạo được kênh: bỏ qua, app vẫn hoạt động bình thường.
        }
    }

    /** Đã được phép hiển thị thông báo chưa (Android 13+ cần POST_NOTIFICATIONS). */
    public static boolean daCoQuyen(Context context) {
        Context app = context.getApplicationContext();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return NotificationManagerCompat.from(app).areNotificationsEnabled();
    }

    /** Bắn một thông báo cục bộ cho thông báo chưa đọc mới. */
    @SuppressLint("MissingPermission")
    public static void ban(Context context, ThongBao tb) {
        if (tb == null || tb.id <= 0) {
            return;
        }
        Context app = context.getApplicationContext();
        taoKenh(app);
        if (!daCoQuyen(app)) {
            return;
        }

        Intent intent = new Intent(app, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra(MainActivity.EXTRA_MO_MAN, true);
        intent.putExtra(MainActivity.EXTRA_THONG_BAO_ID, tb.id);
        intent.putExtra(MainActivity.EXTRA_LOAI_THONG_BAO, tb.loai);
        intent.putExtra(MainActivity.EXTRA_MAN_HINH,
                TrangThai.manHinhTheoLoaiThongBao(tb.loai));

        PendingIntent pi = PendingIntent.getActivity(app, tb.id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String tieuDe = TextUtils.isEmpty(tb.tieu_de) ? "Thông báo mới" : tb.tieu_de.trim();
        String noiDung = tb.noi_dung == null ? "" : tb.noi_dung.trim();

        NotificationCompat.Builder b = new NotificationCompat.Builder(app, KENH_ID)
                .setSmallIcon(R.drawable.ic_thong_bao)
                .setColor(ContextCompat.getColor(app, R.color.brand_700))
                .setContentTitle(tieuDe)
                .setContentText(noiDung)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(noiDung))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .setWhen(System.currentTimeMillis())
                .setShowWhen(true);
        try {
            NotificationManagerCompat.from(app).notify(tb.id, b.build());
        } catch (RuntimeException ignored) {
            // Thiếu quyền hoặc ROM chặn: không làm văng app.
        }
    }

    /** Hủy thông báo cục bộ của một thông báo (khi đã đọc). */
    public static void huy(Context context, int id) {
        if (id <= 0) {
            return;
        }
        try {
            NotificationManagerCompat.from(context.getApplicationContext()).cancel(id);
        } catch (RuntimeException ignored) {
            // bỏ qua
        }
    }

    /** Hủy toàn bộ thông báo cục bộ (đọc tất cả / đăng xuất). */
    public static void huyTatCa(Context context) {
        try {
            NotificationManagerCompat.from(context.getApplicationContext()).cancelAll();
        } catch (RuntimeException ignored) {
            // bỏ qua
        }
    }
}
