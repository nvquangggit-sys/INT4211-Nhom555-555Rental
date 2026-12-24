package com.nhom555.rentaladmin.ui.main;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;
import com.nhom555.rentaladmin.R;
import com.nhom555.rentaladmin.data.ApiClient;
import com.nhom555.rentaladmin.data.TokenStore;
import com.nhom555.rentaladmin.data.model.KetQuaThongBaoChuaDoc;
import com.nhom555.rentaladmin.data.model.ThongBao;
import com.nhom555.rentaladmin.ui.baocao.BaoCaoFragment;
import com.nhom555.rentaladmin.ui.chiso.ChiSoFragment;
import com.nhom555.rentaladmin.ui.common.PhienDangNhap;
import com.nhom555.rentaladmin.ui.hoadon.HoaDonFragment;
import com.nhom555.rentaladmin.ui.hopdong.HopDongFragment;
import com.nhom555.rentaladmin.ui.khutro.KhuTroFragment;
import com.nhom555.rentaladmin.ui.lichxem.LichXemFragment;
import com.nhom555.rentaladmin.ui.luutru.LuuTruFragment;
import com.nhom555.rentaladmin.ui.phong.PhongFragment;
import com.nhom555.rentaladmin.ui.suco.SuCoFragment;
import com.nhom555.rentaladmin.ui.thanhtoan.ThanhToanFragment;
import com.nhom555.rentaladmin.ui.thongbao.ThongBaoActivity;
import com.nhom555.rentaladmin.ui.tongquan.TongQuanFragment;
import com.nhom555.rentaladmin.util.DinhDang;
import com.nhom555.rentaladmin.util.GiaoDien;
import com.nhom555.rentaladmin.util.ThongBaoCucBo;
import com.nhom555.rentaladmin.util.TrangThai;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Activity chính: thanh điều hướng bên trái + vùng chứa các màn hình chức năng. */
public class MainActivity extends AppCompatActivity {

    public static final String TAG = "555Rental-Main";

    /** Intent mở MainActivity để điều hướng tới màn hình ứng với thông báo. */
    public static final String EXTRA_MO_MAN = "extra_mo_man";
    public static final String EXTRA_THONG_BAO_ID = "extra_thong_bao_id";
    public static final String EXTRA_MAN_HINH = "extra_man_hinh";
    public static final String EXTRA_LOAI_THONG_BAO = "extra_loai_thong_bao";

    /** Chu kỳ polling thông báo khi app đang foreground. */
    private static final long CHU_KY_HOI_MS = 15_000L;
    private static final String PREFS_POLLING = "thong_bao_polling";
    private static final String KHOA_ID_DA_BIET = "id_da_biet_";
    private static final String KHOA_DA_XIN_QUYEN = "da_xin_quyen";

    private DrawerLayout drawer;
    private MaterialToolbar toolbar;
    private NavigationView dieuHuong;
    private int dangChon = R.id.nav_tong_quan;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable henHoi = this::hoiThongBao;
    private boolean dangHoatDong;
    private boolean dangHoiThongBao;
    private boolean canHoiLai;
    /** Đã seed tập ID thông báo hiện có cho phiên này (tránh bắn notification cũ khi mở app). */
    private boolean daSeedPhienNay;

    /** Android 13+: xin quyền POST_NOTIFICATIONS (chỉ xin một lần). */
    private final ActivityResultLauncher<String> xinQuyenThongBao =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), duocCap -> {
                if (!Boolean.TRUE.equals(duocCap) && !isFinishing() && !isDestroyed()) {
                    Toast.makeText(this,
                            "Chưa bật quyền thông báo: badge trên chuông vẫn hoạt động, "
                                    + "bạn có thể bật lại trong Cài đặt hệ thống.",
                            Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!TokenStore.daDangNhap(this)) {
            PhienDangNhap.dangXuat(this);
            return;
        }
        setContentView(R.layout.activity_main);

        drawer = findViewById(R.id.drawer);
        toolbar = findViewById(R.id.toolbar);
        dieuHuong = findViewById(R.id.dieu_huong);
        // Chừa chỗ cho chuông + badge ở góc phải toolbar để tiêu đề không đè lên.
        toolbar.setTitleMarginEnd(GiaoDien.dp(this, 52));
        GiaoDien.neThanhCongCu(toolbar, findViewById(R.id.khung_noi_dung));
        neHeaderDrawer();

        toolbar.setNavigationOnClickListener(v -> drawer.openDrawer(GravityCompat.START));
        dieuHuong.setNavigationItemSelectedListener(this::chonMuc);
        khoiTaoThongBao();
        apDungPhanQuyen();
        ganThongTinNguoiDung();
        xuLyNutQuayLai();

        if (savedInstanceState == null) {
            chonManHinh(manHinhMacDinh());
        } else {
            dangChon = savedInstanceState.getInt("dang_chon", manHinhMacDinh());
            if (!duocPhep(dangChon)) {
                dangChon = manHinhMacDinh();
            }
            dieuHuong.setCheckedItem(dangChon);
            toolbar.setTitle(tieuDeCua(dangChon));
        }
        // Mở từ thông báo (app vừa được khởi tạo) hoặc từ các màn hình khác.
        xuLyIntentMoMan(getIntent());
    }

    /** Gắn chuông thông báo, tạo kênh thông báo và xin quyền POST_NOTIFICATIONS (Android 13+). */
    private void khoiTaoThongBao() {
        View btnChuong = findViewById(R.id.btn_thong_bao);
        if (btnChuong != null) {
            btnChuong.setOnClickListener(v ->
                    startActivity(new Intent(this, ThongBaoActivity.class)));
        }
        ThongBaoCucBo.taoKenh(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            SharedPreferences prefs = getSharedPreferences(PREFS_POLLING, MODE_PRIVATE);
            boolean daXin = prefs.getBoolean(KHOA_DA_XIN_QUYEN, false);
            if (!daXin && !ThongBaoCucBo.daCoQuyen(this)) {
                prefs.edit().putBoolean(KHOA_DA_XIN_QUYEN, true).apply();
                xinQuyenThongBao.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    /**
     * Ẩn các mục menu không thuộc quyền của QUAN_LY.
     * QUAN_LY được ghi chỉ số, xử lý sự cố, xem lịch xem phòng và duyệt lưu trú;
     * không xem doanh thu, không sửa giá thuê/biểu giá. Đây chỉ là lớp bảo vệ giao diện;
     * backend vẫn là nơi chặn quyền thật (403).
     */
    private void apDungPhanQuyen() {
        if (TokenStore.laChuTro(this)) {
            return;
        }
        int[] cacMucChiChuTro = {
                R.id.nav_tong_quan, R.id.nav_khu_tro, R.id.nav_phong,
                R.id.nav_hop_dong, R.id.nav_hoa_don, R.id.nav_thanh_toan,
                R.id.nav_bao_cao
        };
        android.view.Menu menu = dieuHuong.getMenu();
        for (int id : cacMucChiChuTro) {
            android.view.MenuItem item = menu.findItem(id);
            if (item != null) {
                item.setVisible(false);
            }
        }
    }

    /** QUAN_LY mặc định mở màn hình ghi chỉ số. */
    private int manHinhMacDinh() {
        return TokenStore.laChuTro(this) ? R.id.nav_tong_quan : R.id.nav_chi_so;
    }

    private void neHeaderDrawer() {
        View header = dieuHuong.getHeaderView(0);
        if (header == null) {
            return;
        }
        final int padTopGoc = header.getPaddingTop();
        ViewCompat.setOnApplyWindowInsetsListener(header, (v, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            v.setPadding(v.getPaddingLeft(), padTopGoc + top,
                    v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
        ViewCompat.requestApplyInsets(header);
    }

    private void ganThongTinNguoiDung() {
        View header = dieuHuong.getHeaderView(0);
        TextView txtAvatar = header.findViewById(R.id.txt_avatar);
        TextView txtTen = header.findViewById(R.id.txt_ten);
        TextView txtVaiTro = header.findViewById(R.id.txt_vai_tro);
        TextView txtEmail = header.findViewById(R.id.txt_email);

        String ten = TokenStore.hoTen(this);
        txtTen.setText(ten);
        txtEmail.setText(TokenStore.email(this));
        txtAvatar.setText(DinhDang.tenNgan(ten));
        txtVaiTro.setText(TokenStore.laChuTro(this) ? "Chủ trọ · toàn quyền" : "Quản lý khu trọ");
    }

    private boolean chonMuc(android.view.MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_dang_xuat) {
            drawer.closeDrawer(GravityCompat.START);
            xacNhanDangXuat();
            return true;
        }
        if (id == R.id.nav_doi_api) {
            drawer.closeDrawer(GravityCompat.START);
            moDoiApi();
            return true;
        }
        chonManHinh(id);
        return true;
    }

    private void chonManHinh(int id) {
        if (!duocPhep(id)) {
            id = manHinhMacDinh();
        }
        Fragment fragment;
        if (id == R.id.nav_khu_tro) {
            fragment = new KhuTroFragment();
        } else if (id == R.id.nav_phong) {
            fragment = new PhongFragment();
        } else if (id == R.id.nav_luu_tru) {
            fragment = new LuuTruFragment();
        } else if (id == R.id.nav_hop_dong) {
            fragment = new HopDongFragment();
        } else if (id == R.id.nav_chi_so) {
            fragment = new ChiSoFragment();
        } else if (id == R.id.nav_hoa_don) {
            fragment = new HoaDonFragment();
        } else if (id == R.id.nav_thanh_toan) {
            fragment = new ThanhToanFragment();
        } else if (id == R.id.nav_su_co) {
            fragment = new SuCoFragment();
        } else if (id == R.id.nav_lich_xem) {
            fragment = new LichXemFragment();
        } else if (id == R.id.nav_bao_cao) {
            fragment = new BaoCaoFragment();
        } else {
            id = R.id.nav_tong_quan;
            fragment = new TongQuanFragment();
        }

        dangChon = id;
        toolbar.setTitle(tieuDeCua(id));
        getSupportFragmentManager().beginTransaction()
                .setReorderingAllowed(true)
                .replace(R.id.khung_noi_dung, fragment)
                .commit();
        dieuHuong.setCheckedItem(id);
        drawer.closeDrawer(GravityCompat.START);
    }

    /** Cho phép QUAN_LY điều hướng tới ghi chỉ số / sự cố / lịch xem phòng / lưu trú. */
    private boolean duocPhep(int id) {
        if (TokenStore.laChuTro(this)) {
            return true;
        }
        return id == R.id.nav_chi_so || id == R.id.nav_su_co
                || id == R.id.nav_lich_xem || id == R.id.nav_luu_tru;
    }

    /** Cho phép các fragment chuyển màn hình qua thanh điều hướng. */
    public void moManHinh(int id) {
        chonManHinh(id);
    }

    private String tieuDeCua(int id) {
        if (id == R.id.nav_khu_tro) {
            return "Khu trọ";
        }
        if (id == R.id.nav_phong) {
            return "Phòng cho thuê";
        }
        if (id == R.id.nav_luu_tru) {
            return "Lưu trú";
        }
        if (id == R.id.nav_hop_dong) {
            return "Hợp đồng thuê";
        }
        if (id == R.id.nav_chi_so) {
            return "Ghi chỉ số điện nước";
        }
        if (id == R.id.nav_hoa_don) {
            return "Hóa đơn";
        }
        if (id == R.id.nav_thanh_toan) {
            return "Thanh toán";
        }
        if (id == R.id.nav_su_co) {
            return "Sự cố";
        }
        if (id == R.id.nav_lich_xem) {
            return "Lịch xem phòng";
        }
        if (id == R.id.nav_bao_cao) {
            return "Báo cáo";
        }
        return "Tổng quan";
    }

    // ------------------------------------------------------------------
    // B7/B8: chuông + badge + polling thông báo khi foreground
    // ------------------------------------------------------------------

    @Override
    protected void onStart() {
        super.onStart();
        if (!TokenStore.daDangNhap(this)) {
            return;
        }
        dangHoatDong = true;
        batDauHoiThongBao();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (dangHoatDong && TokenStore.daDangNhap(this)) {
            // Quay lại từ màn Thông báo: cập nhật badge ngay.
            hoiThongBao();
        }
    }

    @Override
    protected void onStop() {
        dangHoatDong = false;
        handler.removeCallbacks(henHoi);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(henHoi);
        super.onDestroy();
    }

    private void batDauHoiThongBao() {
        handler.removeCallbacks(henHoi);
        hoiThongBao();
    }

    /** Polling GET /thong-bao/khong-doc mỗi 15 giây khi app đang foreground. */
    private void hoiThongBao() {
        if (!dangHoatDong || !TokenStore.daDangNhap(this)) {
            return;
        }
        if (dangHoiThongBao) {
            canHoiLai = true;
            return;
        }
        dangHoiThongBao = true;
        canHoiLai = false;
        ApiClient.get(this).thongBaoChuaDoc().enqueue(new Callback<KetQuaThongBaoChuaDoc>() {
            @Override
            public void onResponse(@NonNull Call<KetQuaThongBaoChuaDoc> call,
                                   @NonNull Response<KetQuaThongBaoChuaDoc> response) {
                try {
                    if (response.isSuccessful()) {
                        if (dangHoatDong && !isFinishing() && !isDestroyed()) {
                            KetQuaThongBaoChuaDoc kq = response.body();
                            if (kq != null) {
                                capNhatBadge(kq.so_luong);
                                xuLyThongBaoMoi(kq);
                            }
                        }
                    } else if (response.code() == 401 && !isFinishing() && !isDestroyed()) {
                        PhienDangNhap.hetHan(MainActivity.this, getApplicationContext());
                    }
                    // Các lỗi khác (mạng, 5xx): im lặng, lần poll sau thử lại.
                } finally {
                    ketThucHoi();
                }
            }

            @Override
            public void onFailure(@NonNull Call<KetQuaThongBaoChuaDoc> call,
                                  @NonNull Throwable t) {
                ketThucHoi();
            }
        });
    }

    private void ketThucHoi() {
        dangHoiThongBao = false;
        handler.removeCallbacks(henHoi);
        if (!dangHoatDong || isFinishing() || isDestroyed()) {
            return;
        }
        if (canHoiLai) {
            canHoiLai = false;
            handler.post(henHoi);
        } else {
            handler.postDelayed(henHoi, CHU_KY_HOI_MS);
        }
    }

    private void capNhatBadge(int soLuong) {
        TextView badge = findViewById(R.id.txt_badge_thong_bao);
        if (badge == null) {
            return;
        }
        if (soLuong <= 0) {
            badge.setVisibility(View.GONE);
        } else {
            badge.setVisibility(View.VISIBLE);
            badge.setText(soLuong > 99 ? "99+" : String.valueOf(soLuong));
        }
    }

    /**
     * So sánh danh sách chưa đọc với tập ID đã biết của tài khoản:
     * - lần poll đầu tiên của phiên (hoặc lần đầu với tài khoản): chỉ lưu (seed) toàn bộ
     *   ID hiện có vào SharedPreferences theo userId, không bắn notification cho thông báo cũ;
     * - các lần sau: ID mới chưa biết và chưa đọc mới bắn thông báo cục bộ.
     */
    private void xuLyThongBaoMoi(KetQuaThongBaoChuaDoc kq) {
        int userId = TokenStore.id(this);
        if (userId <= 0) {
            return;
        }
        SharedPreferences prefs = getSharedPreferences(PREFS_POLLING, MODE_PRIVATE);
        String khoa = KHOA_ID_DA_BIET + userId;
        Set<String> daBiet = prefs.getStringSet(khoa, null);
        Set<String> hienCo = new HashSet<>();
        List<ThongBao> ds = kq.thong_bao;
        if (ds != null) {
            for (ThongBao tb : ds) {
                if (tb != null && tb.id > 0) {
                    hienCo.add(String.valueOf(tb.id));
                }
            }
        }
        if (!daSeedPhienNay || daBiet == null) {
            daSeedPhienNay = true;
            Set<String> hop = daBiet == null ? new HashSet<>() : new HashSet<>(daBiet);
            hop.addAll(hienCo);
            prefs.edit().putStringSet(khoa, hop).apply();
            return;
        }
        Set<String> chuaBiet = new HashSet<>();
        if (ds != null) {
            for (ThongBao tb : ds) {
                if (tb == null || tb.id <= 0) {
                    continue;
                }
                String id = String.valueOf(tb.id);
                if (daBiet.contains(id)) {
                    continue;
                }
                chuaBiet.add(id);
                if (!tb.da_doc) {
                    ThongBaoCucBo.ban(this, tb);
                }
            }
        }
        if (!chuaBiet.isEmpty()) {
            Set<String> hop = new HashSet<>(daBiet);
            hop.addAll(hienCo);
            prefs.edit().putStringSet(khoa, hop).apply();
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (TokenStore.daDangNhap(this)) {
            xuLyIntentMoMan(intent);
        }
    }

    /**
     * Điều hướng khi mở từ thông báo (notification hoặc màn Thông báo):
     * đánh dấu đã đọc theo EXTRA_THONG_BAO_ID rồi mở màn hình theo EXTRA_MAN_HINH /
     * EXTRA_LOAI_THONG_BAO. Các extra được xóa sau khi xử lý để không lặp lại.
     */
    private void xuLyIntentMoMan(Intent intent) {
        if (intent == null) {
            return;
        }
        boolean moMan = intent.getBooleanExtra(EXTRA_MO_MAN, false);
        int tbId = intent.getIntExtra(EXTRA_THONG_BAO_ID, 0);
        int manHinh = intent.getIntExtra(EXTRA_MAN_HINH, 0);
        String loai = intent.getStringExtra(EXTRA_LOAI_THONG_BAO);
        intent.removeExtra(EXTRA_MO_MAN);
        intent.removeExtra(EXTRA_THONG_BAO_ID);
        intent.removeExtra(EXTRA_MAN_HINH);
        intent.removeExtra(EXTRA_LOAI_THONG_BAO);

        if (tbId > 0) {
            danhDauDaDoc(tbId);
        }
        if (manHinh == 0 && !TextUtils.isEmpty(loai)) {
            manHinh = TrangThai.manHinhTheoLoaiThongBao(loai);
        }
        if (manHinh != 0 && (moMan || !TextUtils.isEmpty(loai))) {
            chonManHinh(manHinh);
        }
    }

    /** Đánh dấu một thông báo đã đọc (im lặng nếu lỗi) và cập nhật lại badge. */
    private void danhDauDaDoc(int id) {
        ThongBaoCucBo.huy(this, id);
        ApiClient.get(this).danhDauDaDoc(id).enqueue(new Callback<ThongBao>() {
            @Override
            public void onResponse(@NonNull Call<ThongBao> call,
                                   @NonNull Response<ThongBao> response) {
                if (response.code() == 401 && !isFinishing() && !isDestroyed()) {
                    PhienDangNhap.hetHan(MainActivity.this, getApplicationContext());
                    return;
                }
                if (dangHoatDong && !isFinishing() && !isDestroyed()) {
                    hoiThongBao();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ThongBao> call, @NonNull Throwable t) {
                if (dangHoatDong && !isFinishing() && !isDestroyed()) {
                    hoiThongBao();
                }
            }
        });
    }

    private void xacNhanDangXuat() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất khỏi 555Rental Admin?")
                .setNegativeButton("Ở lại", null)
                .setPositiveButton("Đăng xuất", (d, w) -> PhienDangNhap.dangXuat(this))
                .show();
    }

    private void moDoiApi() {
        EditText ed = new EditText(this);
        ed.setText(TokenStore.layBaseUrl(this));
        ed.setSingleLine(true);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        ed.setPadding(pad, pad / 2, pad, pad / 2);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Địa chỉ API")
                .setMessage("Đổi địa chỉ backend (phải kết thúc bằng dấu /).")
                .setView(ed)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (d, w) -> {
                    TokenStore.luuBaseUrl(this, ed.getText().toString());
                    ApiClient.datLai();
                    Toast.makeText(this, "Đã lưu địa chỉ API", Toast.LENGTH_SHORT).show();
                    chonManHinh(dangChon);
                })
                .show();
    }

    /**
     * Xử lý nút quay lại bằng OnBackPressedDispatcher (API hiện đại, tương thích
     * predictive back của targetSdk 37): đóng drawer trước, sau đó quay về màn hình
     * mặc định của vai trò, cuối cùng mới thoát app.
     */
    private void xuLyNutQuayLai() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                    return;
                }
                if (dangChon != manHinhMacDinh()) {
                    chonManHinh(manHinhMacDinh());
                    return;
                }
                setEnabled(false);
                getOnBackPressedDispatcher().onBackPressed();
                setEnabled(true);
            }
        });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("dang_chon", dangChon);
    }
}
