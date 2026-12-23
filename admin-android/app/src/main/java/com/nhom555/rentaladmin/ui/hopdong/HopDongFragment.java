package com.nhom555.rentaladmin.ui.hopdong;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import com.nhom555.rentaladmin.R;
import com.nhom555.rentaladmin.data.ApiCallback;
import com.nhom555.rentaladmin.data.ApiClient;
import com.nhom555.rentaladmin.data.TokenStore;
import com.nhom555.rentaladmin.data.model.HopDong;
import com.nhom555.rentaladmin.data.model.KhuTro;
import com.nhom555.rentaladmin.data.model.NguoiDung;
import com.nhom555.rentaladmin.data.model.Phong;
import com.nhom555.rentaladmin.data.model.YeuCauChamDut;
import com.nhom555.rentaladmin.data.model.YeuCauHopDong;
import com.nhom555.rentaladmin.data.model.YeuCauRong;
import com.nhom555.rentaladmin.data.model.YeuCauTrangThai;
import com.nhom555.rentaladmin.ui.common.TrangThaiManHinh;
import com.nhom555.rentaladmin.util.DinhDang;
import com.nhom555.rentaladmin.util.GiaoDien;
import com.nhom555.rentaladmin.util.TrangThai;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/** Danh sách hợp đồng: tạo mới, gia hạn, kết thúc, báo chấm dứt và bàn giao phòng. */
public class HopDongFragment extends Fragment implements HopDongAdapter.ThaoTac {

    public static final String TAG = "555Rental-HopDong";

    private TrangThaiManHinh trangThai;
    private SwipeRefreshLayout keoXuong;
    private Spinner spKhu;
    private Spinner spTrangThai;
    private EditText edTim;
    private HopDongAdapter adapter;
    private final List<KhuTro> dsKhu = new ArrayList<>();
    private final List<Phong> dsPhongTrong = new ArrayList<>();
    private final List<NguoiDung> dsNguoiThue = new ArrayList<>();
    private boolean dangTaiPhongTrong;
    private boolean dangTaiNguoiThue;
    private boolean daTaiPhongTrong;
    private boolean daTaiNguoiThue;
    @Nullable
    private String loiPhongTrong;
    @Nullable
    private String loiNguoiThue;
    private boolean laChuTro;
    private boolean dangKhoiTao = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_hop_dong, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        laChuTro = TokenStore.laChuTro(requireContext());
        trangThai = new TrangThaiManHinh(view.findViewById(R.id.trang_thai));
        keoXuong = view.findViewById(R.id.keo_xuong);
        spKhu = view.findViewById(R.id.sp_khu);
        spTrangThai = view.findViewById(R.id.sp_trang_thai);
        edTim = view.findViewById(R.id.ed_tim);

        RecyclerView ds = view.findViewById(R.id.danh_sach);
        ds.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new HopDongAdapter(laChuTro, this);
        ds.setAdapter(adapter);

        spTrangThai.setAdapter(mau(TrangThai.dsTrangThaiHopDong()));
        AdapterView.OnItemSelectedListener chonLoc = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (!dangKhoiTao) {
                    taiHopDong();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spKhu.setOnItemSelectedListener(chonLoc);
        spTrangThai.setOnItemSelectedListener(chonLoc);
        view.findViewById(R.id.btn_tim).setOnClickListener(v -> taiHopDong());
        edTim.setOnEditorActionListener((v, actionId, event) -> {
            taiHopDong();
            return true;
        });

        FloatingActionButton fab = view.findViewById(R.id.fab_them);
        fab.setVisibility(laChuTro ? View.VISIBLE : View.GONE);
        fab.setOnClickListener(v -> moHopThoaiTao());

        keoXuong.setOnRefreshListener(() -> {
            taiHopDong();
            taiDuLieuPhu();
        });
        taiKhu();
    }

    private ArrayAdapter<String> mau(String[] giaTri) {
        ArrayAdapter<String> a = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, giaTri);
        a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return a;
    }

    private void taiKhu() {
        trangThai.dangTai();
        ApiClient.get(requireContext()).dsKhuTro()
                .enqueue(new ApiCallback<List<KhuTro>>(this) {
                    @Override
                    public void khiThanhCong(List<KhuTro> duLieu) {
                        dsKhu.clear();
                        if (duLieu != null) {
                            dsKhu.addAll(duLieu);
                        }
                        String[] ten = new String[dsKhu.size() + 1];
                        ten[0] = "Tất cả khu";
                        for (int i = 0; i < dsKhu.size(); i++) {
                            ten[i + 1] = dsKhu.get(i).ten;
                        }
                        spKhu.setAdapter(mau(ten));
                        dangKhoiTao = false;
                        taiHopDong();
                        taiDuLieuPhu();
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        trangThai.loi(thongDiep, HopDongFragment.this::taiKhu);
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        trangThai.loi(thongDiep, HopDongFragment.this::taiKhu);
                    }
                });
    }

    private void taiDuLieuPhu() {
        dangTaiPhongTrong = true;
        loiPhongTrong = null;
        ApiClient.get(requireContext()).dsPhong(null, "TRONG", null, 100)
                .enqueue(new ApiCallback<List<Phong>>(this) {
                    @Override
                    public void khiThanhCong(List<Phong> duLieu) {
                        dangTaiPhongTrong = false;
                        daTaiPhongTrong = true;
                        loiPhongTrong = null;
                        dsPhongTrong.clear();
                        if (duLieu != null) {
                            dsPhongTrong.addAll(duLieu);
                        }
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        dangTaiPhongTrong = false;
                        loiPhongTrong = thongDiep;
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        dangTaiPhongTrong = false;
                        loiPhongTrong = thongDiep;
                    }
                });
        dangTaiNguoiThue = true;
        loiNguoiThue = null;
        ApiClient.get(requireContext()).dsNguoiDung("NGUOI_THUE", null)
                .enqueue(new ApiCallback<List<NguoiDung>>(this) {
                    @Override
                    public void khiThanhCong(List<NguoiDung> duLieu) {
                        dangTaiNguoiThue = false;
                        daTaiNguoiThue = true;
                        loiNguoiThue = null;
                        dsNguoiThue.clear();
                        if (duLieu != null) {
                            dsNguoiThue.addAll(duLieu);
                        }
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        dangTaiNguoiThue = false;
                        loiNguoiThue = thongDiep;
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        dangTaiNguoiThue = false;
                        loiNguoiThue = thongDiep;
                    }
                });
    }

    private void taiHopDong() {
        if (!keoXuong.isRefreshing()) {
            trangThai.dangTai();
        }
        int vtKhu = spKhu.getSelectedItemPosition();
        Integer khuId = vtKhu > 0 && vtKhu <= dsKhu.size()
                ? dsKhu.get(vtKhu - 1).id : null;
        String trangThaiChon = String.valueOf(spTrangThai.getSelectedItem());
        String ma = TrangThai.maTrangThaiHopDong(trangThaiChon);
        String q = edTim.getText() == null ? "" : edTim.getText().toString().trim();

        ApiClient.get(requireContext()).dsHopDong(khuId, ma, q.isEmpty() ? null : q)
                .enqueue(new ApiCallback<List<HopDong>>(this) {
                    @Override
                    public void khiThanhCong(List<HopDong> duLieu) {
                        keoXuong.setRefreshing(false);
                        trangThai.xong();
                        adapter.capNhat(duLieu);
                        if (duLieu == null || duLieu.isEmpty()) {
                            trangThai.rong("Không có hợp đồng phù hợp bộ lọc.");
                        }
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        keoXuong.setRefreshing(false);
                        trangThai.loi(thongDiep, HopDongFragment.this::taiHopDong);
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        keoXuong.setRefreshing(false);
                        trangThai.loi(thongDiep, HopDongFragment.this::taiHopDong);
                    }
                });
    }

    private void moHopThoaiTao() {
        if (dangTaiPhongTrong || dangTaiNguoiThue) {
            GiaoDien.snack(requireView(),
                    "Đang tải danh sách phòng trống / người thuê, vui lòng thử lại sau ít giây.");
            return;
        }
        if (loiPhongTrong != null || loiNguoiThue != null) {
            String chiTiet = loiPhongTrong != null ? loiPhongTrong : loiNguoiThue;
            GiaoDien.snack(requireView(),
                    "Không tải được danh sách phòng trống / người thuê: " + chiTiet);
            taiDuLieuPhu();
            return;
        }
        if (!daTaiPhongTrong || !daTaiNguoiThue) {
            GiaoDien.snack(requireView(),
                    "Đang tải danh sách phòng trống / người thuê, vui lòng thử lại sau ít giây.");
            taiDuLieuPhu();
            return;
        }
        if (dsPhongTrong.isEmpty()) {
            GiaoDien.snack(requireView(),
                    "Chưa có phòng trống để tạo hợp đồng. Hãy thêm phòng hoặc kết thúc/bàn giao hợp đồng cũ.");
            return;
        }
        if (dsNguoiThue.isEmpty()) {
            GiaoDien.snack(requireView(), "Chưa có tài khoản người thuê để tạo hợp đồng.");
            return;
        }
        final List<Phong> dsPhong = new ArrayList<>(dsPhongTrong);
        final List<NguoiDung> dsNguoi = new ArrayList<>(dsNguoiThue);
        View v = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_hop_dong, null);
        Spinner spPhong = v.findViewById(R.id.sp_phong);
        Spinner spNguoiThue = v.findViewById(R.id.sp_nguoi_thue);
        TextInputLayout oBatDau = v.findViewById(R.id.o_bat_dau);
        TextInputLayout oKetThuc = v.findViewById(R.id.o_ket_thuc);
        TextInputLayout oTienCoc = v.findViewById(R.id.o_tien_coc);
        TextInputLayout oSoNguoi = v.findViewById(R.id.o_so_nguoi);
        EditText edBatDau = v.findViewById(R.id.ed_bat_dau);
        EditText edKetThuc = v.findViewById(R.id.ed_ket_thuc);
        EditText edTienCoc = v.findViewById(R.id.ed_tien_coc);
        EditText edSoNguoi = v.findViewById(R.id.ed_so_nguoi);
        TextView txtLoi = v.findViewById(R.id.txt_loi);

        String[] tenPhong = new String[dsPhong.size()];
        for (int i = 0; i < dsPhong.size(); i++) {
            Phong p = dsPhong.get(i);
            tenPhong[i] = "Phòng " + p.so_phong + " · " + p.ten_khu
                    + " · " + DinhDang.tien(p.gia_thue);
        }
        spPhong.setAdapter(mau(tenPhong));
        String[] tenNguoi = new String[dsNguoi.size()];
        for (int i = 0; i < dsNguoi.size(); i++) {
            NguoiDung n = dsNguoi.get(i);
            tenNguoi[i] = n.ho_ten + " · " + n.email;
        }
        spNguoiThue.setAdapter(mau(tenNguoi));

        Calendar homNay = Calendar.getInstance();
        edBatDau.setText(ngay(homNay));
        homNay.add(Calendar.YEAR, 1);
        edKetThuc.setText(ngay(homNay));
        edTienCoc.setText("0");
        edSoNguoi.setText("1");

        edBatDau.setOnClickListener(x -> chonNgay(edBatDau, null));
        edKetThuc.setOnClickListener(x -> chonNgay(edKetThuc, null));

        spPhong.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
                if (position < 0 || position >= dsPhong.size()) {
                    return;
                }
                Phong p = dsPhong.get(position);
                TextViewGoiY(v, "Sức chứa tối đa " + p.suc_chua
                        + " người · Giá thuê " + DinhDang.tien(p.gia_thue));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Tạo hợp đồng thuê")
                .setView(v)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Tạo", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(x -> {
                    oBatDau.setError(null);
                    oKetThuc.setError(null);
                    oTienCoc.setError(null);
                    oSoNguoi.setError(null);
                    txtLoi.setVisibility(View.GONE);
                    String batDau = chuoi(edBatDau);
                    String ketThuc = chuoi(edKetThuc);
                    boolean hopLe = true;
                    if (!batDau.matches("\\d{4}-\\d{2}-\\d{2}")) {
                        oBatDau.setError("Chọn ngày bắt đầu");
                        hopLe = false;
                    }
                    if (!ketThuc.matches("\\d{4}-\\d{2}-\\d{2}")) {
                        oKetThuc.setError("Chọn ngày kết thúc");
                        hopLe = false;
                    } else if (ketThuc.compareTo(batDau) <= 0) {
                        oKetThuc.setError("Ngày kết thúc phải sau ngày bắt đầu");
                        hopLe = false;
                    }
                    Integer tienCoc = soNguyen(edTienCoc);
                    if (tienCoc == null || tienCoc < 0) {
                        oTienCoc.setError("Tiền cọc không hợp lệ");
                        hopLe = false;
                    }
                    Integer soNguoi = soNguyen(edSoNguoi);
                    if (soNguoi == null || soNguoi < 1) {
                        oSoNguoi.setError("Số người tối thiểu 1");
                        hopLe = false;
                    } else {
                        int vt = spPhong.getSelectedItemPosition();
                        if (vt >= 0 && vt < dsPhong.size()
                                && soNguoi > dsPhong.get(vt).suc_chua) {
                            oSoNguoi.setError("Vượt sức chứa tối đa "
                                    + dsPhong.get(vt).suc_chua + " người");
                            hopLe = false;
                        }
                    }
                    if (!hopLe) {
                        return;
                    }
                    int vtPhong = spPhong.getSelectedItemPosition();
                    if (vtPhong < 0 || vtPhong >= dsPhong.size()) {
                        txtLoi.setText("Vui lòng chọn phòng trống.");
                        txtLoi.setVisibility(View.VISIBLE);
                        return;
                    }
                    int vtNguoi = spNguoiThue.getSelectedItemPosition();
                    if (vtNguoi < 0 || vtNguoi >= dsNguoi.size()) {
                        txtLoi.setText("Vui lòng chọn người thuê.");
                        txtLoi.setVisibility(View.VISIBLE);
                        return;
                    }

                    YeuCauHopDong body = new YeuCauHopDong();
                    body.phong_id = dsPhong.get(vtPhong).id;
                    body.nguoi_thue_id = dsNguoi.get(vtNguoi).id;
                    body.bat_dau = batDau;
                    body.ket_thuc = ketThuc;
                    body.tien_coc = tienCoc;
                    body.so_nguoi = soNguoi;

                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                    ApiClient.get(requireContext()).taoHopDong(body)
                            .enqueue(new ApiCallback<HopDong>(this) {
                                @Override
                                public void khiThanhCong(HopDong duLieu) {
                                    dialog.dismiss();
                                    GiaoDien.snackThanhCong(requireView(), "Đã tạo hợp đồng");
                                    taiHopDong();
                                    taiDuLieuPhu();
                                }

                                @Override
                                public void khiLoi(String thongDiep, int maHttp) {
                                    khiLoi(thongDiep, maHttp, null);
                                }

                                @Override
                                public void khiLoi(String thongDiep, int maHttp, String truong) {
                                    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                                            .setEnabled(true);
                                    if (!ganLoiHopDong(truong, thongDiep,
                                            oBatDau, oKetThuc, oTienCoc, oSoNguoi)) {
                                        txtLoi.setText(thongDiep);
                                        txtLoi.setVisibility(View.VISIBLE);
                                    }
                                }

                                @Override
                                public void khiMatKetNoi(String thongDiep) {
                                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                                    super.khiMatKetNoi(thongDiep);
                                }
                            });
                }));
        dialog.show();
    }

    /**
     * Tô đỏ đúng ô của hộp thoại tạo hợp đồng theo trường backend báo hoặc đầu thông điệp 400.
     * Trả về true nếu đã gắn lỗi vào một ô.
     */
    private static boolean ganLoiHopDong(String truong, String thongDiep,
                                         TextInputLayout oBatDau, TextInputLayout oKetThuc,
                                         TextInputLayout oTienCoc, TextInputLayout oSoNguoi) {
        String t = truong == null ? "" : truong.trim().toLowerCase(Locale.ROOT)
                .replace("_", "").replace("-", "").replace(" ", "");
        if (t.contains("batdau")) {
            oBatDau.setError(thongDiep);
            return true;
        }
        if (t.contains("ketthuc")) {
            oKetThuc.setError(thongDiep);
            return true;
        }
        if (t.contains("tiencoc")) {
            oTienCoc.setError(thongDiep);
            return true;
        }
        if (t.contains("songuoi")) {
            oSoNguoi.setError(thongDiep);
            return true;
        }
        String msg = thongDiep == null ? "" : thongDiep.trim().toLowerCase(Locale.ROOT);
        if (msg.startsWith("ngày bắt đầu") || msg.startsWith("thiếu ngày bắt đầu")) {
            oBatDau.setError(thongDiep);
            return true;
        }
        if (msg.startsWith("ngày kết thúc") || msg.startsWith("thiếu ngày kết thúc")) {
            oKetThuc.setError(thongDiep);
            return true;
        }
        if (msg.startsWith("tiền cọc") || msg.startsWith("thiếu tiền cọc")) {
            oTienCoc.setError(thongDiep);
            return true;
        }
        if (msg.startsWith("số người")) {
            oSoNguoi.setError(thongDiep);
            return true;
        }
        return false;
    }

    private void TextViewGoiY(View root, String noiDung) {
        TextView tv = root.findViewById(R.id.txt_goi_y);
        tv.setText(noiDung);
    }

    private void chonNgay(EditText ed, @Nullable Calendar min) {
        Calendar c = Calendar.getInstance();
        String hienTai = chuoi(ed);
        if (hienTai.matches("\\d{4}-\\d{2}-\\d{2}")) {
            try {
                String[] phan = hienTai.split("-");
                c.set(Integer.parseInt(phan[0]), Integer.parseInt(phan[1]) - 1,
                        Integer.parseInt(phan[2]));
            } catch (RuntimeException ignored) {
                // dùng ngày hôm nay
            }
        }
        if (min != null && c.before(min)) {
            c.setTimeInMillis(min.getTimeInMillis());
        }
        DatePickerDialog dialog = new DatePickerDialog(requireContext(), (view, nam, thang, ngay) -> {
            Calendar chon = Calendar.getInstance();
            chon.set(nam, thang, ngay);
            ed.setText(ngay(chon));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        if (min != null) {
            dialog.getDatePicker().setMinDate(min.getTimeInMillis());
        }
        dialog.show();
    }

    private static String ngay(Calendar c) {
        return String.format(Locale.US, "%04d-%02d-%02d",
                c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
    }

    /** Bỏ giờ/phút/giây để so sánh ngày theo múi giờ máy. */
    private static Calendar dauNgay(Calendar nguon) {
        Calendar c = Calendar.getInstance();
        c.set(nguon.get(Calendar.YEAR), nguon.get(Calendar.MONTH), nguon.get(Calendar.DAY_OF_MONTH),
                0, 0, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }

    private static String chuoi(EditText ed) {
        return ed.getText() == null ? "" : ed.getText().toString().trim();
    }

    private static Integer soNguyen(EditText ed) {
        try {
            return Integer.parseInt(chuoi(ed));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public void giaHan(HopDong hopDong) {
        EditText ed = new EditText(requireContext());
        ed.setText(hopDong.ket_thuc);
        ed.setSingleLine(true);
        ed.setFocusable(false);
        ed.setOnClickListener(v -> chonNgay(ed, null));
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        ed.setPadding(pad, pad / 2, pad, pad / 2);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Gia hạn hợp đồng")
                .setMessage("Chọn ngày kết thúc mới cho phòng " + hopDong.so_phong + ".")
                .setView(ed)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    String moi = chuoi(ed);
                    if (!moi.matches("\\d{4}-\\d{2}-\\d{2}")) {
                        GiaoDien.snack(requireView(), "Ngày không hợp lệ (YYYY-MM-DD)");
                        return;
                    }
                    String batDau = hopDong.bat_dau == null ? ""
                            : hopDong.bat_dau.substring(0, Math.min(10, hopDong.bat_dau.length()));
                    if (!batDau.isEmpty() && moi.compareTo(batDau) <= 0) {
                        GiaoDien.snack(requireView(),
                                "Ngày kết thúc mới phải sau ngày bắt đầu "
                                        + DinhDang.ngay(hopDong.bat_dau));
                        return;
                    }
                    YeuCauTrangThai body = new YeuCauTrangThai();
                    body.ket_thuc = moi;
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                    ApiClient.get(requireContext()).suaHopDong(hopDong.id, body)
                            .enqueue(new ApiCallback<HopDong>(this) {
                                @Override
                                public void khiThanhCong(HopDong duLieu) {
                                    dialog.dismiss();
                                    GiaoDien.snackThanhCong(requireView(), "Đã gia hạn hợp đồng");
                                    taiHopDong();
                                }

                                @Override
                                public void khiLoi(String thongDiep, int maHttp) {
                                    dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                                            .setEnabled(true);
                                    GiaoDien.snack(requireView(), thongDiep);
                                }

                                @Override
                                public void khiMatKetNoi(String thongDiep) {
                                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                                    GiaoDien.snack(requireView(), thongDiep);
                                }
                            });
                }));
        dialog.show();
    }

    @Override
    public void ketThuc(HopDong hopDong) {
        GiaoDien.xacNhan(this, "Kết thúc hợp đồng",
                "Kết thúc hợp đồng phòng " + hopDong.so_phong + "? Phòng sẽ trở về trạng thái Trống.",
                "Kết thúc", () -> ApiClient.get(requireContext())
                        .suaHopDong(hopDong.id, new YeuCauTrangThai("DA_HUY"))
                        .enqueue(new ApiCallback<HopDong>(this) {
                            @Override
                            public void khiThanhCong(HopDong duLieu) {
                                GiaoDien.snackThanhCong(requireView(), "Đã kết thúc hợp đồng");
                                taiHopDong();
                                taiDuLieuPhu();
                            }
                        }));
    }

    /** Hộp thoại báo chấm dứt hợp đồng có báo trước (tối thiểu hôm nay + 7 ngày). */
    @Override
    public void baoChamDut(HopDong hopDong) {
        Calendar min = dauNgay(Calendar.getInstance());
        min.add(Calendar.DAY_OF_MONTH, 7);
        Calendar goiY = dauNgay(Calendar.getInstance());
        goiY.add(Calendar.DAY_OF_MONTH, 30);

        View v = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_cham_dut, null);
        TextView txtGoiY = v.findViewById(R.id.txt_goi_y);
        TextInputLayout oNgay = v.findViewById(R.id.o_ngay_mong_ket_thuc);
        TextInputLayout oLyDo = v.findViewById(R.id.o_ly_do);
        EditText edNgay = v.findViewById(R.id.ed_ngay_mong_ket_thuc);
        EditText edLyDo = v.findViewById(R.id.ed_ly_do);
        TextView txtLoi = v.findViewById(R.id.txt_loi);

        txtGoiY.setText("Phòng " + hopDong.so_phong
                + (hopDong.ten_khu == null ? "" : " · " + hopDong.ten_khu)
                + "\nNgày mong kết thúc phải từ " + DinhDang.ngay(ngay(min))
                + " trở đi (báo trước tối thiểu 7 ngày). Hợp đồng chuyển sang Chờ chấm dứt,"
                + " phòng chỉ trả về Trống sau khi bàn giao.");
        edNgay.setText(ngay(goiY));
        edNgay.setOnClickListener(x -> chonNgay(edNgay, min));

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Báo chấm dứt hợp đồng")
                .setView(v)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Gửi báo chấm dứt", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(x -> {
                    oNgay.setError(null);
                    oLyDo.setError(null);
                    txtLoi.setVisibility(View.GONE);

                    String ngayMong = chuoi(edNgay);
                    String lyDo = chuoi(edLyDo);
                    boolean hopLe = true;
                    if (!ngayMong.matches("\\d{4}-\\d{2}-\\d{2}")) {
                        oNgay.setError("Chọn ngày mong kết thúc (YYYY-MM-DD)");
                        hopLe = false;
                    } else {
                        int con = DinhDang.soNgayTuHomNay(ngayMong);
                        if (con < 7) {
                            oNgay.setError("Ngày mong kết thúc phải cách hôm nay ít nhất 7 ngày");
                            hopLe = false;
                        }
                    }
                    if (lyDo.isEmpty()) {
                        oLyDo.setError("Nhập lý do chấm dứt");
                        hopLe = false;
                    } else if (lyDo.length() > 500) {
                        oLyDo.setError("Lý do tối đa 500 ký tự");
                        hopLe = false;
                    }
                    if (!hopLe) {
                        return;
                    }

                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                    ApiClient.get(requireContext())
                            .baoChamDut(hopDong.id, new YeuCauChamDut(ngayMong, lyDo))
                            .enqueue(new ApiCallback<HopDong>(this) {
                                @Override
                                public void khiThanhCong(HopDong duLieu) {
                                    dialog.dismiss();
                                    GiaoDien.snackThanhCong(requireView(),
                                            "Đã báo chấm dứt hợp đồng. Bàn giao phòng từ "
                                                    + DinhDang.ngay(ngayMong));
                                    taiHopDong();
                                }

                                @Override
                                public void khiLoi(String thongDiep, int maHttp) {
                                    khiLoi(thongDiep, maHttp, null);
                                }

                                @Override
                                public void khiLoi(String thongDiep, int maHttp, String truong) {
                                    if (!conSong()) {
                                        return;
                                    }
                                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                                    if (maHttp == 400) {
                                        // Backend báo lỗi theo trường (ngày hoặc lý do).
                                        String t = truong == null ? "" : truong.trim()
                                                .toLowerCase(Locale.ROOT)
                                                .replace("_", "").replace("-", "").replace(" ", "");
                                        String msg = thongDiep == null ? ""
                                                : thongDiep.trim().toLowerCase(Locale.ROOT);
                                        if (t.contains("ngay") || msg.startsWith("ngày")) {
                                            oNgay.setError(thongDiep);
                                        } else if (t.contains("lydo") || msg.startsWith("lý do")
                                                || msg.startsWith("thiếu lý do")) {
                                            oLyDo.setError(thongDiep);
                                        }
                                    }
                                    txtLoi.setText(thongDiep);
                                    txtLoi.setVisibility(View.VISIBLE);
                                    if (maHttp == 409 || maHttp == 403) {
                                        // Trạng thái/quyền đã thay đổi: làm mới danh sách phía sau.
                                        taiHopDong();
                                    }
                                }

                                @Override
                                public void khiMatKetNoi(String thongDiep) {
                                    if (!conSong()) {
                                        return;
                                    }
                                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(true);
                                    txtLoi.setText(thongDiep);
                                    txtLoi.setVisibility(View.VISIBLE);
                                }
                            });
                }));
        dialog.show();
    }

    /** Bàn giao phòng: chỉ gọi khi đã đến ngày mong kết thúc (nút đã bị tắt trước đó). */
    @Override
    public void banGiao(HopDong hopDong) {
        if (laChuTro && "CHO_CHAM_DUT".equals(hopDong.trang_thai)) {
            // Dùng số ngày backend tính theo CURRENT_DATE nếu có; tránh lệch ngày máy quanh nửa đêm.
            boolean chuaDenNgay;
            if (hopDong.so_ngay_toi_mong_ket_thuc != null) {
                chuaDenNgay = hopDong.so_ngay_toi_mong_ket_thuc > 0;
            } else {
                chuaDenNgay = hopDong.ngay_mong_ket_thuc != null
                        && DinhDang.soNgayTuHomNay(hopDong.ngay_mong_ket_thuc) > 0;
            }
            if (chuaDenNgay) {
                GiaoDien.snack(requireView(), "Chưa đến ngày mong kết thúc "
                        + DinhDang.ngay(hopDong.ngay_mong_ket_thuc) + ", chưa thể bàn giao.");
                return;
            }
        }
        GiaoDien.xacNhan(this, "Bàn giao phòng",
                "Xác nhận bàn giao phòng " + hopDong.so_phong
                        + " và kết thúc hợp đồng? Phòng sẽ trở về Trống nếu không còn hợp đồng khác.",
                "Bàn giao", () -> ApiClient.get(requireContext())
                        .banGiaoPhong(hopDong.id, new YeuCauRong())
                        .enqueue(new ApiCallback<HopDong>(this) {
                            @Override
                            public void khiThanhCong(HopDong duLieu) {
                                GiaoDien.snackThanhCong(requireView(),
                                        "Đã bàn giao phòng " + hopDong.so_phong);
                                taiHopDong();
                                taiDuLieuPhu();
                            }

                            @Override
                            public void khiLoi(String thongDiep, int maHttp) {
                                if (!conSong()) {
                                    return;
                                }
                                GiaoDien.snack(requireView(), thongDiep);
                                if (maHttp == 400 || maHttp == 403 || maHttp == 409) {
                                    taiHopDong();
                                    taiDuLieuPhu();
                                }
                            }

                            @Override
                            public void khiMatKetNoi(String thongDiep) {
                                if (conSong()) {
                                    GiaoDien.snack(requireView(), thongDiep);
                                }
                            }
                        }));
    }

    @Override
    public void chon(HopDong hopDong) {
        StringBuilder sb = new StringBuilder();
        sb.append("Khu: ").append(hopDong.ten_khu == null ? "—" : hopDong.ten_khu).append("\n")
                .append("Người thuê: ").append(hopDong.ten_nguoi_thue == null ? "—" : hopDong.ten_nguoi_thue).append("\n")
                .append("SĐT: ").append(hopDong.sdt_nguoi_thue == null ? "—" : hopDong.sdt_nguoi_thue).append("\n")
                .append("Thời hạn: ").append(DinhDang.ngay(hopDong.bat_dau))
                .append(" → ").append(DinhDang.ngay(hopDong.ket_thuc)).append("\n")
                .append("Tiền cọc: ").append(DinhDang.tien(hopDong.tien_coc)).append("\n")
                .append("Số người: ").append(hopDong.so_nguoi).append("\n")
                .append("Trạng thái: ").append(TrangThai.hopDong(hopDong.trang_thai).nhan);
        if (hopDong.ngay_mong_ket_thuc != null && !hopDong.ngay_mong_ket_thuc.trim().isEmpty()) {
            sb.append("\nNgày mong kết thúc: ").append(DinhDang.ngay(hopDong.ngay_mong_ket_thuc));
            if (hopDong.so_ngay_toi_mong_ket_thuc != null) {
                int con = hopDong.so_ngay_toi_mong_ket_thuc;
                sb.append(con > 0 ? " (còn " + con + " ngày)" : " (đã đến ngày bàn giao)");
            }
        }
        if (hopDong.ngay_bao_cham_dut != null && !hopDong.ngay_bao_cham_dut.trim().isEmpty()) {
            sb.append("\nNgày báo chấm dứt: ").append(DinhDang.ngayGio(hopDong.ngay_bao_cham_dut));
        }
        if (hopDong.ly_do_cham_dut != null && !hopDong.ly_do_cham_dut.trim().isEmpty()) {
            sb.append("\nLý do chấm dứt: ").append(hopDong.ly_do_cham_dut.trim());
        }
        if (Boolean.TRUE.equals(hopDong.da_ban_giao)) {
            sb.append("\nĐã bàn giao phòng");
            if (hopDong.ban_giao_luc != null) {
                sb.append(" lúc ").append(DinhDang.ngayGio(hopDong.ban_giao_luc));
            }
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Hợp đồng #" + hopDong.id)
                .setMessage(sb.toString())
                .setPositiveButton("Đóng", null)
                .show();
    }
}
