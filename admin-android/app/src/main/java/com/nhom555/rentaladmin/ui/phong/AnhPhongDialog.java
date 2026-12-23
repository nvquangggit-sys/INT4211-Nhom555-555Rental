package com.nhom555.rentaladmin.ui.phong;

import android.app.Activity;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.nhom555.rentaladmin.R;
import com.nhom555.rentaladmin.data.ApiCallback;
import com.nhom555.rentaladmin.data.ApiClient;
import com.nhom555.rentaladmin.data.model.AnhPhong;
import com.nhom555.rentaladmin.data.model.KetQuaXoaAnh;
import com.nhom555.rentaladmin.data.model.Phong;
import com.nhom555.rentaladmin.ui.common.PhienDangNhap;
import com.nhom555.rentaladmin.util.Anh;
import com.nhom555.rentaladmin.util.AnhPhongCache;
import com.nhom555.rentaladmin.util.NenAnh;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Response;

/**
 * Hộp thoại quản lý ảnh phòng (chỉ CHU_TRO thao tác):
 * - hiển thị ảnh hiện có (từ anh_phong nếu backend trả, hoặc cache phiên / anh_url dự phòng);
 * - chọn nhiều ảnh qua Photo Picker (do PhongFragment khởi chạy);
 * - nén từng ảnh rồi tải lên lần lượt, hiển thị tiến độ và lỗi từng ảnh;
 * - đặt ảnh đại diện, xóa ảnh, chặn khi đủ 8 ảnh, xử lý lỗi 400/403.
 */
public class AnhPhongDialog {

    /** PhongFragment cung cấp cách mở Photo Picker nhiều ảnh. */
    public interface Host {
        void moAlbum(int soConLai);
    }

    public static final int TOI_DA_ANH = 8;

    private final Activity activity;
    private final Phong phong;
    private final boolean laChuTro;
    private final Host host;
    private final Runnable khiThayDoi;
    private final List<AnhPhong> ds = new ArrayList<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private int soAnh;
    private boolean dangTai;
    private boolean coThayDoi;
    private volatile boolean daDong;
    private volatile Call<AnhPhong> callDangChay;
    private AlertDialog dialog;
    private AnhPhongAdapter adapter;
    private TextView txtDemAnh;
    private TextView txtGhiChu;
    private TextView txtTienDo;
    private TextView txtLog;
    private ProgressBar progressAnh;
    private View khoiTienDo;
    private MaterialButton btnThemAnh;

    public AnhPhongDialog(Activity activity, Phong chiTiet,
                          @Nullable AnhPhongCache.BanSao cache,
                          boolean laChuTro, Host host, Runnable khiThayDoi) {
        this.activity = activity;
        this.phong = chiTiet;
        this.laChuTro = laChuTro;
        this.host = host;
        this.khiThayDoi = khiThayDoi;

        if (chiTiet.anh_phong != null) {
            // Backend đã trả danh sách đầy đủ: ưu tiên dùng.
            for (AnhPhong a : chiTiet.anh_phong) {
                if (a != null) {
                    ds.add(AnhPhongCache.saoChep(a));
                }
            }
            soAnh = ds.size();
            AnhPhongCache.luu(activity, chiTiet.id, ds, soAnh);
        } else if (cache != null) {
            ds.addAll(cache.anh);
            soAnh = cache.soAnh;
        } else {
            soAnh = 0;
            if (!TextUtils.isEmpty(chiTiet.anh_url)) {
                AnhPhong a = new AnhPhong();
                a.id = 0;
                a.phong_id = chiTiet.id;
                a.url = chiTiet.anh_url;
                a.la_dai_dien = true;
                a.chiLaAnhDaiDien = true;
                ds.add(a);
                soAnh = 1;
            }
            AnhPhongCache.luu(activity, chiTiet.id, ds, soAnh);
        }
        if (soAnh < ds.size()) {
            soAnh = ds.size();
        }
        if (soAnh > TOI_DA_ANH) {
            soAnh = TOI_DA_ANH;
        }
    }

    public boolean dangHienThi() {
        return dialog != null && dialog.isShowing();
    }

    /** Đóng hộp thoại và hủy vòng lặp tải ảnh (gọi khi Fragment/Activity bị hủy). */
    public void dong() {
        huyTaiLen();
        if (dialog != null && dialog.isShowing()) {
            try {
                dialog.dismiss();
            } catch (IllegalArgumentException ignored) {
                // Cửa sổ đã bị hệ thống gỡ khi Activity bị hủy.
            }
        }
    }

    public void show() {
        if (executor.isShutdown()) {
            return;
        }
        daDong = false;
        View v = LayoutInflater.from(activity).inflate(R.layout.dialog_anh_phong, null);
        RecyclerView rv = v.findViewById(R.id.rv_anh);
        txtDemAnh = v.findViewById(R.id.txt_dem_anh);
        txtGhiChu = v.findViewById(R.id.txt_ghi_chu_backend);
        txtTienDo = v.findViewById(R.id.txt_tien_do);
        txtLog = v.findViewById(R.id.txt_log_anh);
        progressAnh = v.findViewById(R.id.progress_anh);
        khoiTienDo = v.findViewById(R.id.khoi_tien_do);
        btnThemAnh = v.findViewById(R.id.btn_them_anh);

        rv.setLayoutManager(new LinearLayoutManager(activity));
        adapter = new AnhPhongAdapter(laChuTro, new AnhPhongAdapter.ThaoTac() {
            @Override
            public void xem(AnhPhong anh) {
                if (anh != null && !TextUtils.isEmpty(anh.url)) {
                    Anh.xem(activity, anh.url, "Ảnh phòng " + phong.so_phong);
                }
            }

            @Override
            public void datDaiDien(AnhPhong anh) {
                AnhPhongDialog.this.datDaiDien(anh);
            }

            @Override
            public void xoa(AnhPhong anh) {
                xoaAnh(anh);
            }
        });
        rv.setAdapter(adapter);

        btnThemAnh.setVisibility(laChuTro ? View.VISIBLE : View.GONE);
        btnThemAnh.setOnClickListener(x -> batDauChonAnh());

        dialog = new MaterialAlertDialogBuilder(activity)
                .setTitle("Ảnh phòng " + phong.so_phong
                        + (phong.ten_khu == null ? "" : " · " + phong.ten_khu))
                .setView(v)
                .setNegativeButton("Đóng", null)
                .create();
        dialog.setOnDismissListener(d -> huyTaiLen());
        dialog.show();
        refreshUi();
    }

    /** Hủy vòng lặp tải ảnh còn lại khi hộp thoại đóng hoặc Activity bị hủy. */
    private void huyTaiLen() {
        daDong = true;
        Call<AnhPhong> call = callDangChay;
        if (call != null) {
            call.cancel();
        }
        executor.shutdownNow();
        main.removeCallbacksAndMessages(null);
    }

    private void refreshUi() {
        if (daDong || dialog == null || !dialog.isShowing()) {
            return;
        }
        adapter.capNhat(ds);
        txtDemAnh.setText(soAnh + "/" + TOI_DA_ANH + " ảnh");
        int conLai = Math.max(0, TOI_DA_ANH - soAnh);
        btnThemAnh.setVisibility(laChuTro ? View.VISIBLE : View.GONE);
        if (laChuTro) {
            btnThemAnh.setEnabled(!dangTai && conLai > 0);
            btnThemAnh.setAlpha(!dangTai && conLai > 0 ? 1f : 0.45f);
            if (conLai == 0) {
                btnThemAnh.setText("Đã đủ 8 ảnh");
            } else if (dangTai) {
                btnThemAnh.setText("Đang tải ảnh…");
            } else {
                btnThemAnh.setText("Thêm ảnh (" + conLai + ")");
            }
        }

        boolean coAnhDuPhong = false;
        for (AnhPhong a : ds) {
            if (a.chiLaAnhDaiDien || a.id <= 0) {
                coAnhDuPhong = true;
                break;
            }
        }
        if (!laChuTro) {
            txtGhiChu.setText("Chỉ chủ trọ được thêm/xóa/đặt ảnh đại diện. Bạn đang xem ở chế độ chỉ đọc.");
        } else if (coAnhDuPhong) {
            txtGhiChu.setText("Máy chủ chưa trả danh sách ảnh đầy đủ (chỉ có ảnh đại diện). "
                    + "Ảnh tải lên trong phiên này sẽ hiển thị đầy đủ; ảnh đại diện cũ chỉ xem được.");
        } else if (ds.isEmpty()) {
            txtGhiChu.setText("Phòng chưa có ảnh. Bấm Thêm ảnh để chọn tối đa 8 ảnh (tự nén trước khi tải lên).");
        } else {
            txtGhiChu.setText("Ảnh được nén tự động trước khi tải lên (tối đa 8 ảnh/phòng).");
        }
    }

    private void batDauChonAnh() {
        if (dangTai || !laChuTro) {
            return;
        }
        int conLai = TOI_DA_ANH - soAnh;
        if (conLai <= 0) {
            Toast.makeText(activity, "Phòng đã đủ 8 ảnh, không thể thêm.", Toast.LENGTH_SHORT).show();
            return;
        }
        host.moAlbum(conLai);
    }

    /** Gọi từ PhongFragment sau khi người dùng chọn ảnh bằng Photo Picker. */
    public void nhanAnhDaChon(List<Uri> uris) {
        if (dangTai || !laChuTro || daDong || executor.isShutdown() || !conSong()) {
            return;
        }
        if (uris == null || uris.isEmpty()) {
            return;
        }
        int conLai = TOI_DA_ANH - soAnh;
        if (conLai <= 0) {
            Toast.makeText(activity, "Phòng đã đủ 8 ảnh, không thể thêm.", Toast.LENGTH_LONG).show();
            return;
        }
        final List<Uri> seXuLy = new ArrayList<>(uris.subList(0, Math.min(conLai, uris.size())));
        final int boQua = uris.size() - seXuLy.size();

        dangTai = true;
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        Button neg = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
        if (neg != null) {
            neg.setEnabled(false);
        }
        khoiTienDo.setVisibility(View.VISIBLE);
        progressAnh.setProgress(0);
        txtTienDo.setText("Chuẩn bị tải " + seXuLy.size() + " ảnh…");
        txtLog.setText("");
        themLog("Bắt đầu xử lý " + seXuLy.size() + " ảnh (còn " + conLai + " chỗ trống).");
        if (boQua > 0) {
            themLog("Chỉ nhận tối đa " + TOI_DA_ANH + " ảnh/phòng: bỏ qua " + boQua + " ảnh thừa.");
        }
        refreshUi();

        final int tong = seXuLy.size();
        final int phongId = phong.id;
        try {
            executor.execute(() -> {
                int thanhCong = 0;
                boolean hetPhien = false;
                List<String> dsLoi = new ArrayList<>();
                for (int i = 0; i < tong; i++) {
                    if (daDong) {
                        break;
                    }
                    final int stt = i + 1;
                    final Uri uri = seXuLy.get(i);
                    final int phanTram = (int) (i * 100f / tong);
                    main.post(() -> {
                        if (!daDong && conSong()) {
                            txtTienDo.setText("Đang xử lý ảnh " + stt + "/" + tong + "…");
                            progressAnh.setProgress(phanTram);
                        }
                    });
                    try {
                        NenAnh.KetQua kq = NenAnh.nen(activity, uri);
                        if (daDong) {
                            break;
                        }
                        if (kq.duLieu.length > NenAnh.KICH_THUOC_TOI_DA) {
                            throw new NenAnh.LoiAnh("Ảnh sau khi nén vẫn vượt 5 MB.");
                        }
                        final String moTaNen = "Ảnh " + stt + ": nén " + kq.rong + "x" + kq.cao
                                + " px, " + kb(kq.duLieu.length) + " (gốc " + kb(kq.kichThuocGoc)
                                + "), JPEG " + kq.chatLuong + "%";
                        main.post(() -> themLog(moTaNen));

                        RequestBody body = RequestBody.create(
                                MediaType.parse("image/jpeg"), kq.duLieu);
                        String ten = "anh_" + stt + "_" + System.currentTimeMillis() + ".jpg";
                        MultipartBody.Part part = MultipartBody.Part.createFormData("anh", ten, body);
                        Call<AnhPhong> call = ApiClient.get(activity).themAnhPhong(phongId, part);
                        Response<AnhPhong> resp;
                        callDangChay = call;
                        try {
                            resp = call.execute();
                        } finally {
                            callDangChay = null;
                        }
                        if (resp.isSuccessful()) {
                            AnhPhong moi = resp.body();
                            if (moi == null) {
                                dsLoi.add("Ảnh " + stt + ": máy chủ không trả dữ liệu ảnh.");
                                main.post(() -> themLog("Ảnh " + stt + ": lỗi - máy chủ không trả dữ liệu ảnh."));
                            } else {
                                thanhCong++;
                                if (daDong) {
                                    break;
                                }
                                final String dong = "Ảnh " + stt + ": tải lên thành công (id=" + moi.id
                                        + ", " + (moi.la_dai_dien ? "đại diện" : "ảnh phụ")
                                        + ", tổng " + (moi.so_anh != null ? moi.so_anh : "?") + "/8)";
                                final AnhPhong banSao = AnhPhongCache.saoChep(moi);
                                main.post(() -> {
                                    themLog(dong);
                                    themAnhThanhCong(banSao);
                                });
                            }
                        } else {
                            int ma = resp.code();
                            String thongDiep = ApiCallback.docThongDiepLoi(resp);
                            dsLoi.add("Ảnh " + stt + " (" + ma + "): " + thongDiep);
                            final String dong = "Ảnh " + stt + ": LỖI " + ma + " - " + thongDiep;
                            main.post(() -> themLog(dong));
                            if (ma == 401) {
                                main.post(() -> themLog("Phiên đăng nhập hết hạn, dừng tải ảnh."));
                                hetPhien = true;
                                break;
                            }
                            if (ma == 403) {
                                main.post(() -> themLog("Lỗi 403: tài khoản không có quyền thêm ảnh, dừng tải."));
                                break;
                            }
                        }
                    } catch (NenAnh.LoiAnh e) {
                        if (daDong) {
                            break;
                        }
                        String msg = e.getMessage() == null ? "Ảnh không hợp lệ." : e.getMessage();
                        dsLoi.add("Ảnh " + stt + ": " + msg);
                        main.post(() -> themLog("Ảnh " + stt + ": " + msg));
                    } catch (IOException e) {
                        if (daDong) {
                            break;
                        }
                        String msg = "Không kết nối được máy chủ.";
                        dsLoi.add("Ảnh " + stt + ": " + msg);
                        main.post(() -> themLog("Ảnh " + stt + ": " + msg));
                    } catch (RuntimeException e) {
                        if (daDong) {
                            break;
                        }
                        String msg = "Không xử lý được ảnh (" + e.getClass().getSimpleName() + ").";
                        dsLoi.add("Ảnh " + stt + ": " + msg);
                        main.post(() -> themLog("Ảnh " + stt + ": " + msg));
                    }
                    if (daDong) {
                        break;
                    }
                    final int xong = (int) ((i + 1) * 100f / tong);
                    main.post(() -> {
                        if (!daDong && conSong()) {
                            progressAnh.setProgress(xong);
                        }
                    });
                }
                final int tc = thanhCong;
                final boolean hetPhienCuoi = hetPhien;
                final List<String> loi = new ArrayList<>(dsLoi);
                main.post(() -> {
                    if (daDong) {
                        dangTai = false;
                        if (tc > 0) {
                            khiThayDoi.run();
                        }
                        return;
                    }
                    if (hetPhienCuoi) {
                        ketThucTaiHetPhien();
                    } else {
                        ketThucTai(tc, tong, loi);
                    }
                });
            });
        } catch (RejectedExecutionException e) {
            dangTai = false;
        }
    }

    private void themAnhThanhCong(AnhPhong moi) {
        if (daDong || !conSong()) {
            return;
        }
        if (moi.la_dai_dien) {
            for (AnhPhong a : ds) {
                a.la_dai_dien = false;
            }
            // Ảnh đại diện dự phòng cũ đã bị thay thế bởi ảnh thật.
            for (int i = ds.size() - 1; i >= 0; i--) {
                if (ds.get(i).id <= 0) {
                    ds.remove(i);
                }
            }
        }
        if (moi.so_anh != null) {
            soAnh = Math.max(Math.max(0, moi.so_anh), ds.size() + 0);
            // ds.size() chưa gồm ảnh mới ở dòng dưới, nên cộng thêm 1 nếu so_anh nhỏ bất thường.
            if (soAnh < ds.size() + 1) {
                soAnh = ds.size() + 1;
            }
        } else {
            soAnh = Math.max(soAnh + 1, ds.size() + 1);
        }
        if (soAnh > TOI_DA_ANH) {
            soAnh = TOI_DA_ANH;
        }
        ds.add(moi);
        AnhPhongCache.luu(activity, phong.id, ds, soAnh);
        coThayDoi = true;
        refreshUi();
    }

    /** Dừng tải ảnh giữa chừng khi backend trả 401: đưa về đăng nhập, không hiện hộp thoại kết quả. */
    private void ketThucTaiHetPhien() {
        dangTai = false;
        if (daDong) {
            return;
        }
        if (dialog != null && dialog.isShowing()) {
            dialog.setCancelable(true);
            dialog.setCanceledOnTouchOutside(true);
            Button neg = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            if (neg != null) {
                neg.setEnabled(true);
            }
        }
        if (conSong()) {
            PhienDangNhap.hetHan(activity, activity);
        }
    }

    private void ketThucTai(int thanhCong, int tong, List<String> dsLoi) {
        dangTai = false;
        if (!conSong()) {
            coThayDoi = false;
            return;
        }
        if (dialog != null && dialog.isShowing()) {
            dialog.setCancelable(true);
            dialog.setCanceledOnTouchOutside(true);
            Button neg = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            if (neg != null) {
                neg.setEnabled(true);
            }
            txtTienDo.setText("Hoàn tất: " + thanhCong + "/" + tong + " ảnh tải lên thành công");
            progressAnh.setProgress(100);
        }
        refreshUi();
        if (coThayDoi) {
            coThayDoi = false;
            khiThayDoi.run();
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Đã tải lên ").append(thanhCong).append("/").append(tong).append(" ảnh.");
        if (!dsLoi.isEmpty()) {
            sb.append("\n\nChi tiết lỗi:\n");
            for (String l : dsLoi) {
                sb.append("• ").append(l).append("\n");
            }
        }
        new MaterialAlertDialogBuilder(activity)
                .setTitle("Kết quả tải ảnh")
                .setMessage(sb.toString().trim())
                .setPositiveButton("Đóng", null)
                .show();
    }

    private void datDaiDien(AnhPhong anh) {
        if (dangTai || !laChuTro || anh == null || anh.id <= 0) {
            return;
        }
        ApiClient.get(activity).datAnhDaiDien(phong.id, anh.id)
                .enqueue(new ApiCallback<AnhPhong>(activity) {
                    @Override
                    public void khiThanhCong(AnhPhong duLieu) {
                        if (!conSong()) {
                            return;
                        }
                        for (AnhPhong a : ds) {
                            a.la_dai_dien = a.id == anh.id;
                        }
                        AnhPhongCache.luu(activity, phong.id, ds, soAnh);
                        refreshUi();
                        Toast.makeText(activity, "Đã đặt ảnh đại diện", Toast.LENGTH_SHORT).show();
                        coThayDoi = false;
                        khiThayDoi.run();
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        baoLoi("Đặt ảnh đại diện thất bại (" + maHttp + "): " + thongDiep);
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        baoLoi(thongDiep);
                    }
                });
    }

    private void xoaAnh(AnhPhong anh) {
        if (dangTai || !laChuTro || anh == null || anh.id <= 0) {
            return;
        }
        new MaterialAlertDialogBuilder(activity)
                .setTitle("Xóa ảnh")
                .setMessage("Xóa ảnh này khỏi phòng " + phong.so_phong + "?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (d, w) ->
                        ApiClient.get(activity).xoaAnhPhong(phong.id, anh.id)
                                .enqueue(new ApiCallback<KetQuaXoaAnh>(activity) {
                                    @Override
                                    public void khiThanhCong(KetQuaXoaAnh kq) {
                                        if (!conSong()) {
                                            return;
                                        }
                                        for (int i = ds.size() - 1; i >= 0; i--) {
                                            if (ds.get(i).id == anh.id) {
                                                ds.remove(i);
                                            }
                                        }
                                        if (soAnh > 0) {
                                            soAnh--;
                                        }
                                        if (soAnh < ds.size()) {
                                            soAnh = ds.size();
                                        }
                                        boolean coDaiDienMoi = kq != null && kq.anh_dai_dien != null
                                                && kq.anh_dai_dien.id > 0;
                                        boolean timThay = false;
                                        for (AnhPhong a : ds) {
                                            a.la_dai_dien = coDaiDienMoi
                                                    && a.id == kq.anh_dai_dien.id;
                                            if (a.la_dai_dien) {
                                                timThay = true;
                                            }
                                        }
                                        if (coDaiDienMoi && !timThay) {
                                            AnhPhong moi = AnhPhongCache.saoChep(kq.anh_dai_dien);
                                            moi.la_dai_dien = true;
                                            ds.add(0, moi);
                                            if (soAnh < ds.size()) {
                                                soAnh = ds.size();
                                            }
                                        }
                                        // Cập nhật lại URL ảnh đại diện cho các ảnh nếu backend trả.
                                        if (kq != null && kq.anh_url != null) {
                                            for (AnhPhong a : ds) {
                                                a.anh_url = kq.anh_url;
                                            }
                                        }
                                        AnhPhongCache.luu(activity, phong.id, ds, soAnh);
                                        refreshUi();
                                        Toast.makeText(activity, "Đã xóa ảnh", Toast.LENGTH_SHORT).show();
                                        coThayDoi = false;
                                        khiThayDoi.run();
                                    }

                                    @Override
                                    public void khiLoi(String thongDiep, int maHttp) {
                                        baoLoi("Xóa ảnh thất bại (" + maHttp + "): " + thongDiep);
                                    }

                                    @Override
                                    public void khiMatKetNoi(String thongDiep) {
                                        baoLoi(thongDiep);
                                    }
                                }))
                .show();
    }

    private void baoLoi(String thongDiep) {
        if (daDong || !conSong() || thongDiep == null) {
            return;
        }
        Toast.makeText(activity, thongDiep, Toast.LENGTH_LONG).show();
        themLog("Lỗi: " + thongDiep);
    }

    private void themLog(String dong) {
        if (daDong || !conSong() || txtLog == null) {
            return;
        }
        CharSequence cu = txtLog.getText();
        if (cu != null && cu.length() > 0) {
            txtLog.append("\n" + dong);
        } else {
            txtLog.setText(dong);
        }
    }

    private boolean conSong() {
        return activity != null && !activity.isFinishing() && !activity.isDestroyed();
    }

    private static String kb(long byteCount) {
        if (byteCount <= 0) {
            return "? KB";
        }
        return String.format(Locale.US, "%.0f KB", byteCount / 1024.0);
    }
}
