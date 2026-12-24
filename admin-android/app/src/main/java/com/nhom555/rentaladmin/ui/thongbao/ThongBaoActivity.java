package com.nhom555.rentaladmin.ui.thongbao;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.nhom555.rentaladmin.R;
import com.nhom555.rentaladmin.data.ApiCallback;
import com.nhom555.rentaladmin.data.ApiClient;
import com.nhom555.rentaladmin.data.TokenStore;
import com.nhom555.rentaladmin.data.model.KetQuaDocTatCa;
import com.nhom555.rentaladmin.data.model.KetQuaThongBaoChuaDoc;
import com.nhom555.rentaladmin.data.model.ThongBao;
import com.nhom555.rentaladmin.ui.common.TrangThaiManHinh;
import com.nhom555.rentaladmin.ui.main.MainActivity;
import com.nhom555.rentaladmin.util.GiaoDien;
import com.nhom555.rentaladmin.util.ThongBaoCucBo;
import com.nhom555.rentaladmin.util.TrangThai;

import java.util.List;

/**
 * Màn danh sách thông báo của tài khoản đang đăng nhập:
 * - xem tất cả thông báo, phân biệt đã đọc / chưa đọc;
 * - bấm một thông báo: đánh dấu đã đọc (nếu chưa đọc) rồi mở MainActivity đúng màn hình theo loại;
 * - nút "Đọc tất cả": PATCH /thong-bao/doc-tat-ca, cập nhật danh sách và hủy thông báo hệ thống.
 */
public class ThongBaoActivity extends AppCompatActivity implements ThongBaoAdapter.ThaoTac {

    public static final String TAG = "555Rental-ThongBao";

    private TrangThaiManHinh trangThai;
    private SwipeRefreshLayout keoXuong;
    private ThongBaoAdapter adapter;
    private TextView txtTomTat;
    private MaterialButton btnDocTatCa;
    private boolean dangDanhDau;
    private boolean dangDocTatCa;
    private int soChuaDoc;
    private boolean daCoDemTuServer;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!TokenStore.daDangNhap(this)) {
            finish();
            return;
        }
        setContentView(R.layout.activity_thong_bao);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        GiaoDien.neThanhCongCu(toolbar, findViewById(R.id.khung_noi_dung));

        trangThai = new TrangThaiManHinh(findViewById(R.id.trang_thai));
        keoXuong = findViewById(R.id.keo_xuong);
        txtTomTat = findViewById(R.id.txt_tom_tat);
        btnDocTatCa = findViewById(R.id.btn_doc_tat_ca);

        RecyclerView ds = findViewById(R.id.danh_sach);
        ds.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ThongBaoAdapter(this);
        ds.setAdapter(adapter);

        btnDocTatCa.setOnClickListener(v -> danhDauTatCa());
        keoXuong.setOnRefreshListener(() -> {
            taiDanhSach();
            taiDemChuaDoc();
        });
        taiDanhSach();
        taiDemChuaDoc();
    }

    private void taiDanhSach() {
        if (!keoXuong.isRefreshing()) {
            trangThai.dangTai();
        }
        ApiClient.get(this).dsThongBao(null, null, 100)
                .enqueue(new ApiCallback<List<ThongBao>>(this) {
                    @Override
                    public void khiThanhCong(List<ThongBao> duLieu) {
                        keoXuong.setRefreshing(false);
                        trangThai.xong();
                        adapter.capNhat(duLieu);
                        if (!daCoDemTuServer) {
                            capNhatTomTat(adapter.demChuaDoc());
                        }
                        if (duLieu == null || duLieu.isEmpty()) {
                            trangThai.rong("Chưa có thông báo nào.");
                        }
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        keoXuong.setRefreshing(false);
                        trangThai.loi(thongDiep, ThongBaoActivity.this::taiDanhSach);
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        keoXuong.setRefreshing(false);
                        trangThai.loi(thongDiep, ThongBaoActivity.this::taiDanhSach);
                    }
                });
    }

    /** Lấy tổng số chưa đọc chính xác từ backend để hiển thị cùng badge trên toolbar. */
    private void taiDemChuaDoc() {
        ApiClient.get(this).thongBaoChuaDoc()
                .enqueue(new ApiCallback<KetQuaThongBaoChuaDoc>(this) {
                    @Override
                    public void khiThanhCong(KetQuaThongBaoChuaDoc kq) {
                        if (kq != null) {
                            daCoDemTuServer = true;
                            capNhatTomTat(kq.so_luong);
                        }
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        // Giữ số liệu tạm tính từ danh sách, không làm phiền người dùng.
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        // Giữ số liệu tạm tính từ danh sách.
                    }
                });
    }

    private void capNhatTomTat(int soChuaDoc) {
        int anToan = Math.max(0, soChuaDoc);
        this.soChuaDoc = anToan;
        if (anToan == 0) {
            txtTomTat.setText("Tất cả thông báo đã đọc");
        } else {
            txtTomTat.setText(anToan + " thông báo chưa đọc");
        }
        boolean coTheDoc = anToan > 0;
        btnDocTatCa.setEnabled(coTheDoc && !dangDocTatCa);
        btnDocTatCa.setAlpha(coTheDoc && !dangDocTatCa ? 1f : 0.45f);
    }

    private void danhDauTatCa() {
        if (dangDocTatCa) {
            return;
        }
        int truoc = soChuaDoc;
        if (truoc == 0) {
            Toast.makeText(this, "Không còn thông báo chưa đọc.", Toast.LENGTH_SHORT).show();
            return;
        }
        dangDocTatCa = true;
        btnDocTatCa.setEnabled(false);
        btnDocTatCa.setAlpha(0.45f);
        ApiClient.get(this).danhDauTatCaDaDoc()
                .enqueue(new ApiCallback<KetQuaDocTatCa>(this) {
                    @Override
                    public void khiThanhCong(KetQuaDocTatCa kq) {
                        dangDocTatCa = false;
                        daCoDemTuServer = true;
                        adapter.danhDauTatCaDaDoc();
                        ThongBaoCucBo.huyTatCa(ThongBaoActivity.this);
                        int so = kq != null && kq.da_doc > 0 ? kq.da_doc : truoc;
                        capNhatTomTat(0);
                        Toast.makeText(ThongBaoActivity.this,
                                "Đã đánh dấu đọc tất cả (" + so + " thông báo)",
                                Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        dangDocTatCa = false;
                        capNhatTomTat(soChuaDoc);
                        Toast.makeText(ThongBaoActivity.this, thongDiep, Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        dangDocTatCa = false;
                        capNhatTomTat(soChuaDoc);
                        Toast.makeText(ThongBaoActivity.this, thongDiep, Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    public void bam(ThongBao tb) {
        if (tb == null) {
            return;
        }
        if (tb.da_doc) {
            moManHinh(tb);
            return;
        }
        if (dangDanhDau) {
            return;
        }
        dangDanhDau = true;
        ApiClient.get(this).danhDauDaDoc(tb.id)
                .enqueue(new ApiCallback<ThongBao>(this) {
                    @Override
                    public void khiThanhCong(ThongBao duLieu) {
                        dangDanhDau = false;
                        tb.da_doc = true;
                        if (duLieu != null && duLieu.doc_luc != null) {
                            tb.doc_luc = duLieu.doc_luc;
                        }
                        ThongBaoCucBo.huy(ThongBaoActivity.this, tb.id);
                        adapter.notifyDataSetChanged();
                        daCoDemTuServer = false;
                        capNhatTomTat(adapter.demChuaDoc());
                        taiDemChuaDoc();
                        moManHinh(tb);
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        dangDanhDau = false;
                        if (!conSong()) {
                            return;
                        }
                        Toast.makeText(ThongBaoActivity.this,
                                "Chưa đánh dấu được đã đọc: " + thongDiep, Toast.LENGTH_LONG).show();
                        moManHinh(tb);
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        dangDanhDau = false;
                        if (!conSong()) {
                            return;
                        }
                        Toast.makeText(ThongBaoActivity.this,
                                "Chưa đánh dấu được đã đọc: " + thongDiep, Toast.LENGTH_LONG).show();
                        moManHinh(tb);
                    }
                });
    }

    private void moManHinh(ThongBao tb) {
        int manHinh = TrangThai.manHinhTheoLoaiThongBao(tb.loai);
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra(MainActivity.EXTRA_MO_MAN, true);
        intent.putExtra(MainActivity.EXTRA_THONG_BAO_ID, tb.id);
        intent.putExtra(MainActivity.EXTRA_MAN_HINH, manHinh);
        intent.putExtra(MainActivity.EXTRA_LOAI_THONG_BAO, tb.loai);
        startActivity(intent);
        finish();
    }

    private boolean conSong() {
        return !isFinishing() && !isDestroyed();
    }
}
