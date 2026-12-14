package com.nhom555.rentaladmin.ui.chiso;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputLayout;
import com.nhom555.rentaladmin.R;
import com.nhom555.rentaladmin.data.ApiCallback;
import com.nhom555.rentaladmin.data.ApiClient;
import com.nhom555.rentaladmin.data.model.ChiSoDienNuoc;
import com.nhom555.rentaladmin.data.model.KetQuaGhiChiSo;
import com.nhom555.rentaladmin.data.model.KhuTro;
import com.nhom555.rentaladmin.data.model.Phong;
import com.nhom555.rentaladmin.data.model.YeuCauChiSo;
import com.nhom555.rentaladmin.ui.common.TrangThaiManHinh;
import com.nhom555.rentaladmin.util.DinhDang;
import com.nhom555.rentaladmin.util.GiaoDien;

import java.util.ArrayList;
import java.util.List;

/** Ghi chỉ số điện nước theo tháng và xem lịch sử chỉ số. */
public class ChiSoFragment extends Fragment implements ChiSoAdapter.ThaoTac {

    public static final String TAG = "555Rental-ChiSo";

    private TrangThaiManHinh trangThai;
    private SwipeRefreshLayout keoXuong;
    private Spinner spKhu;
    private EditText edThang;
    private ChiSoAdapter adapter;
    private final List<KhuTro> dsKhu = new ArrayList<>();
    private final List<Phong> dsPhong = new ArrayList<>();
    private boolean dangKhoiTao = true;
    /** Tăng mỗi lần đổi phòng để bỏ qua phản hồi chỉ số tháng trước đã cũ. */
    private int phienChiSoDau;
    private int khuLuu = -1;
    private String thangLuu;
    /** Hộp thoại ghi chỉ số đang mở, giữ lại để chỉnh kích thước khi xoay màn hình. */
    private androidx.appcompat.app.AlertDialog hopThoaiChiSo;
    /** Giá trị đang nhập được giữ lại khi xoay màn hình rồi mở lại hộp thoại. */
    private int khoiPhucPhongId = -1;
    private String khoiPhucThang = "";
    private String khoiPhucDienDau = "";
    private String khoiPhucDienCuoi = "";
    private String khoiPhucNuocDau = "";
    private String khoiPhucNuocCuoi = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_chi_so, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        trangThai = new TrangThaiManHinh(view.findViewById(R.id.trang_thai));
        keoXuong = view.findViewById(R.id.keo_xuong);
        spKhu = view.findViewById(R.id.sp_khu);
        edThang = view.findViewById(R.id.ed_thang);
        edThang.setText(DinhDang.thangNay());
        if (savedInstanceState != null) {
            thangLuu = savedInstanceState.getString("loc_thang");
            khuLuu = savedInstanceState.getInt("loc_khu", -1);
            if (thangLuu != null) {
                edThang.setText(thangLuu);
            }
        }

        RecyclerView ds = view.findViewById(R.id.danh_sach);
        ds.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ChiSoAdapter(this);
        ds.setAdapter(adapter);

        spKhu.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (!dangKhoiTao) {
                    taiChiSo();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        view.findViewById(R.id.btn_xem).setOnClickListener(v -> {
            if (thangHopLe()) {
                taiChiSo();
            } else {
                GiaoDien.snack(requireView(), "Tháng phải có dạng YYYY-MM, ví dụ 2026-11");
            }
        });

        ExtendedFloatingActionButton fab = view.findViewById(R.id.fab_them);
        fab.setOnClickListener(v -> moHopThoai());

        keoXuong.setOnRefreshListener(this::taiChiSo);
        taiKhu();
        taiPhong();
    }

    private boolean thangHopLe() {
        String thang = edThang.getText() == null ? "" : edThang.getText().toString().trim();
        return thang.matches("\\d{4}-(0[1-9]|1[0-2])");
    }

    private ArrayAdapter<String> mau(List<String> giaTri) {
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
                        List<String> ten = new ArrayList<>();
                        ten.add("Tất cả khu");
                        for (KhuTro k : dsKhu) {
                            ten.add(k.ten);
                        }
                        spKhu.setAdapter(mau(ten));
                        if (khuLuu >= 0 && khuLuu < ten.size()) {
                            spKhu.setSelection(khuLuu);
                        }
                        dangKhoiTao = false;
                        taiChiSo();
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        trangThai.loi(thongDiep, ChiSoFragment.this::taiKhu);
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        trangThai.loi(thongDiep, ChiSoFragment.this::taiKhu);
                    }
                });
    }

    private void taiPhong() {
        ApiClient.get(requireContext()).dsPhong(null, "ALL", null, 100)
                .enqueue(new ApiCallback<List<Phong>>(this) {
                    @Override
                    public void khiThanhCong(List<Phong> duLieu) {
                        dsPhong.clear();
                        if (duLieu != null) {
                            dsPhong.addAll(duLieu);
                        }
                    }
                });
    }

    private void taiChiSo() {
        String thang = edThang.getText() == null ? "" : edThang.getText().toString().trim();
        if (!thang.isEmpty() && !thang.matches("\\d{4}-(0[1-9]|1[0-2])")) {
            keoXuong.setRefreshing(false);
            edThang.setError("Tháng phải có dạng YYYY-MM, ví dụ 2026-11");
            return;
        }
        edThang.setError(null);
        if (!keoXuong.isRefreshing()) {
            trangThai.dangTai();
        }
        Integer khuId = spKhu.getSelectedItemPosition() > 0
                ? dsKhu.get(spKhu.getSelectedItemPosition() - 1).id : null;
        ApiClient.get(requireContext()).dsChiSo(khuId, thang.isEmpty() ? null : thang)
                .enqueue(new ApiCallback<List<ChiSoDienNuoc>>(this) {
                    @Override
                    public void khiThanhCong(List<ChiSoDienNuoc> duLieu) {
                        keoXuong.setRefreshing(false);
                        trangThai.xong();
                        adapter.capNhat(duLieu);
                        if (duLieu == null || duLieu.isEmpty()) {
                            trangThai.rong("Chưa ghi chỉ số cho tháng này.");
                        }
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        keoXuong.setRefreshing(false);
                        trangThai.loi(thongDiep, ChiSoFragment.this::taiChiSo);
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        keoXuong.setRefreshing(false);
                        trangThai.loi(thongDiep, ChiSoFragment.this::taiChiSo);
                    }
                });
    }

    private void moHopThoai() {
        if (dsPhong.isEmpty()) {
            GiaoDien.snack(requireView(), "Đang tải danh sách phòng, thử lại sau ít giây.");
            taiPhong();
            return;
        }
        View v = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_chi_so, null);
        Spinner spPhong = v.findViewById(R.id.sp_phong);
        TextInputLayout oThang = v.findViewById(R.id.o_thang);
        TextInputLayout oDienDau = v.findViewById(R.id.o_dien_dau);
        TextInputLayout oDienCuoi = v.findViewById(R.id.o_dien_cuoi);
        TextInputLayout oNuocDau = v.findViewById(R.id.o_nuoc_dau);
        TextInputLayout oNuocCuoi = v.findViewById(R.id.o_nuoc_cuoi);
        EditText edThangDialog = v.findViewById(R.id.ed_thang);
        EditText edDienDau = v.findViewById(R.id.ed_dien_dau);
        EditText edDienCuoi = v.findViewById(R.id.ed_dien_cuoi);
        EditText edNuocDau = v.findViewById(R.id.ed_nuoc_dau);
        EditText edNuocCuoi = v.findViewById(R.id.ed_nuoc_cuoi);
        TextView txtGoiY = v.findViewById(R.id.txt_goi_y);
        TextView txtTieuThu = v.findViewById(R.id.txt_tieu_thu_du_kien);

        List<String> ten = new ArrayList<>();
        for (Phong p : dsPhong) {
            ten.add("Phòng " + p.so_phong + " · " + p.ten_khu);
        }
        spPhong.setAdapter(mau(ten));
        edThangDialog.setText(edThang.getText() == null ? DinhDang.thangNay() : edThang.getText().toString());
        final boolean khoiPhuc = khoiPhucPhongId > 0;

        TextWatcher tinhLai = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                capNhatTieuThu(txtTieuThu, edDienDau, edDienCuoi, edNuocDau, edNuocCuoi);
            }
        };
        edDienDau.addTextChangedListener(tinhLai);
        edDienCuoi.addTextChangedListener(tinhLai);
        edNuocDau.addTextChangedListener(tinhLai);
        edNuocCuoi.addTextChangedListener(tinhLai);

        final int[] phongDaTai = {-1};
        final String[] thangDaTai = {""};
        spPhong.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
                if (position < 0 || position >= dsPhong.size()) {
                    return;
                }
                if (khoiPhuc) {
                    return; // đang khôi phục giá trị sau khi xoay màn hình, không tải lại chỉ số đầu
                }
                String thang = chuoi(edThangDialog);
                if (position == phongDaTai[0] && thang.equals(thangDaTai[0])) {
                    return;
                }
                phongDaTai[0] = position;
                thangDaTai[0] = thang;
                taiChiSoDau(dsPhong.get(position).id, thang, edDienDau, edNuocDau, txtGoiY);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        // Đổi tháng trong hộp thoại thì lấy lại chỉ số đầu kỳ của đúng tháng đó,
        // tránh dùng nhầm chỉ số của tháng cũ đang hiển thị.
        edThangDialog.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (khoiPhuc) {
                    return;
                }
                String thang = s.toString().trim();
                int position = spPhong.getSelectedItemPosition();
                if (!thang.matches("\\d{4}-(0[1-9]|1[0-2])")
                        || position < 0 || position >= dsPhong.size()
                        || (position == phongDaTai[0] && thang.equals(thangDaTai[0]))) {
                    return;
                }
                phongDaTai[0] = position;
                thangDaTai[0] = thang;
                taiChiSoDau(dsPhong.get(position).id, thang, edDienDau, edNuocDau, txtGoiY);
            }
        });
        if (!khoiPhuc && !dsPhong.isEmpty() && phongDaTai[0] < 0) {
            phongDaTai[0] = 0;
            thangDaTai[0] = chuoi(edThangDialog);
            taiChiSoDau(dsPhong.get(0).id, thangDaTai[0], edDienDau, edNuocDau, txtGoiY);
        }
        if (khoiPhuc) {
            // Mở lại hộp thoại sau khi xoay màn hình: chọn đúng phòng/tháng và trả lại các
            // chỉ số người dùng đã nhập để không phải gõ lại.
            for (int i = 0; i < dsPhong.size(); i++) {
                if (dsPhong.get(i).id == khoiPhucPhongId) {
                    spPhong.setSelection(i);
                    break;
                }
            }
            edThangDialog.setText(khoiPhucThang);
            edDienDau.setText(khoiPhucDienDau);
            edDienCuoi.setText(khoiPhucDienCuoi);
            edNuocDau.setText(khoiPhucNuocDau);
            edNuocCuoi.setText(khoiPhucNuocCuoi);
            txtGoiY.setText("Giữ nguyên chỉ số vừa nhập sau khi xoay màn hình.");
            phongDaTai[0] = spPhong.getSelectedItemPosition();
            thangDaTai[0] = khoiPhucThang;
            khoiPhucPhongId = -1;
        }
        capNhatTieuThu(txtTieuThu, edDienDau, edDienCuoi, edNuocDau, edNuocCuoi);

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Ghi chỉ số điện nước")
                .setView(v)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", null)
                .create();
        // Màn hình ngang chỉ cao khoảng 400dp nên hộp thoại bị cắt cụt mất các ô điện/nước.
        // Đo nội dung rồi giới hạn chiều cao cửa sổ để phần thân luôn cuộn được.
        hopThoaiChiSo = dialog;
        dialog.setOnDismissListener(d -> {
            if (hopThoaiChiSo == d) {
                hopThoaiChiSo = null;
            }
        });
        dialog.setOnShowListener(d -> {
            datKichThuocHopThoai(dialog, v);
            dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(x -> {
                    oThang.setError(null);
                    oDienDau.setError(null);
                    oDienCuoi.setError(null);
                    oNuocDau.setError(null);
                    oNuocCuoi.setError(null);

                    String thang = chuoi(edThangDialog);
                    boolean hopLe = true;
                    if (!thang.matches("\\d{4}-(0[1-9]|1[0-2])")) {
                        oThang.setError("Tháng phải có dạng YYYY-MM");
                        hopLe = false;
                    }
                    Integer dienCuoi = soNguyen(edDienCuoi);
                    if (dienCuoi == null || dienCuoi < 0) {
                        oDienCuoi.setError("Chỉ số điện cuối không hợp lệ");
                        hopLe = false;
                    }
                    Integer nuocCuoi = soNguyen(edNuocCuoi);
                    if (nuocCuoi == null || nuocCuoi < 0) {
                        oNuocCuoi.setError("Chỉ số nước cuối không hợp lệ");
                        hopLe = false;
                    }
                    Integer dienDau = soNguyen(edDienDau);
                    if (!chuoi(edDienDau).isEmpty() && (dienDau == null || dienDau < 0)) {
                        oDienDau.setError("Không hợp lệ");
                        hopLe = false;
                    }
                    Integer nuocDau = soNguyen(edNuocDau);
                    if (!chuoi(edNuocDau).isEmpty() && (nuocDau == null || nuocDau < 0)) {
                        oNuocDau.setError("Không hợp lệ");
                        hopLe = false;
                    }
                    if (dienDau != null && dienCuoi != null && dienCuoi < dienDau) {
                        oDienCuoi.setError("Chỉ số cuối phải ≥ chỉ số đầu");
                        hopLe = false;
                    }
                    if (nuocDau != null && nuocCuoi != null && nuocCuoi < nuocDau) {
                        oNuocCuoi.setError("Chỉ số cuối phải ≥ chỉ số đầu");
                        hopLe = false;
                    }
                    if (!hopLe) {
                        return;
                    }

                    YeuCauChiSo body = new YeuCauChiSo();
                    body.phong_id = dsPhong.get(spPhong.getSelectedItemPosition()).id;
                    body.thang = thang;
                    body.dien_cuoi = dienCuoi;
                    body.nuoc_cuoi = nuocCuoi;
                    body.dien_dau = dienDau;
                    body.nuoc_dau = nuocDau;

                    dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                    ApiClient.get(requireContext()).ghiChiSo(body)
                            .enqueue(new ApiCallback<KetQuaGhiChiSo>(this) {
                                @Override
                                public void khiThanhCong(KetQuaGhiChiSo duLieu) {
                                    dialog.dismiss();
                                    if (duLieu != null && duLieu.canh_bao != null) {
                                        new MaterialAlertDialogBuilder(requireContext())
                                                .setTitle("Cảnh báo tiêu thụ bất thường")
                                                .setMessage(duLieu.canh_bao.thong_diep
                                                        + "\n\nTiêu thụ tháng này: " + duLieu.canh_bao.tieu_thu_hien_tai
                                                        + " kWh\nTrung bình 3 tháng: " + DinhDang.so(duLieu.canh_bao.trung_binh_3_thang)
                                                        + " kWh\nTăng: " + DinhDang.so(duLieu.canh_bao.phan_tram_tang) + "%")
                                                .setPositiveButton("Đã hiểu", null)
                                                .show();
                                    } else {
                                        GiaoDien.snackThanhCong(requireView(), "Đã ghi chỉ số");
                                    }
                                    taiChiSo();
                                }

                                @Override
                                public void khiLoi(String thongDiep, int maHttp, String truong) {
                                    dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                                            .setEnabled(true);
                                    TextInputLayout o = oTheoTruong(truong, oThang, oDienDau,
                                            oDienCuoi, oNuocDau, oNuocCuoi);
                                    if (o != null) {
                                        o.setError(thongDiep);
                                    } else {
                                        android.widget.Toast.makeText(requireContext(), thongDiep,
                                                android.widget.Toast.LENGTH_LONG).show();
                                    }
                                }
                            });
                });
        });
        dialog.show();
    }

    /**
     * Giới hạn kích thước hộp thoại theo hướng màn hình hiện tại. Activity giữ nguyên khi
     * xoay (android:configChanges) nên cửa sổ hộp thoại tạo lúc dọc sẽ cao hơn màn hình
     * ngang -> phải đặt lại kích thước mỗi lần xoay, nếu không các ô nhập bị đẩy ra ngoài.
     */
    private void datKichThuocHopThoai(androidx.appcompat.app.AlertDialog dialog, View noiDung) {
        if (dialog == null || dialog.getWindow() == null) {
            return;
        }
        android.util.DisplayMetrics soDo = getResources().getDisplayMetrics();
        int xoay = requireActivity().getWindowManager().getDefaultDisplay().getRotation();
        boolean ngang = xoay == android.view.Surface.ROTATION_90
                || xoay == android.view.Surface.ROTATION_270
                || getResources().getConfiguration().orientation
                == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        int rongManHinh = ngang ? Math.max(soDo.widthPixels, soDo.heightPixels) : soDo.widthPixels;
        int caoManHinh = ngang ? Math.min(soDo.widthPixels, soDo.heightPixels) : soDo.heightPixels;
        int rongHopThoai = (int) (rongManHinh * 0.92f);
        int caoToiDa = (int) (caoManHinh * 0.92f);
        if (ngang) {
            // Màn hình ngang rất thấp: cho hộp thoại rộng hết màn hình, cao theo nội dung
            // (layout-land đã dồn các ô nhập thành 2 hàng nên vừa một màn hình).
            dialog.getWindow().setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT);
            return;
        }
        noiDung.measure(android.view.View.MeasureSpec.makeMeasureSpec(rongHopThoai,
                        android.view.View.MeasureSpec.AT_MOST),
                android.view.View.MeasureSpec.makeMeasureSpec(caoToiDa,
                        android.view.View.MeasureSpec.AT_MOST));
        int caoCuaSo = Math.min(noiDung.getMeasuredHeight() + (int) (240 * soDo.density), caoToiDa);
        dialog.getWindow().setLayout(rongHopThoai, caoCuaSo);
    }

    @Override
    public void onConfigurationChanged(@NonNull android.content.res.Configuration cauHinh) {
        super.onConfigurationChanged(cauHinh);
        final androidx.appcompat.app.AlertDialog dialog = hopThoaiChiSo;
        if (dialog == null || !dialog.isShowing()) {
            return;
        }
        Spinner spPhong = dialog.findViewById(R.id.sp_phong);
        EditText edThangDialog = dialog.findViewById(R.id.ed_thang);
        int viTri = spPhong == null ? -1 : spPhong.getSelectedItemPosition();
        if (viTri < 0 || viTri >= dsPhong.size()) {
            return;
        }
        // Activity không bị tạo lại khi xoay (android:configChanges) nên cửa sổ hộp thoại giữ
        // nguyên kích thước cũ và bị cắt cụt. Lưu lại các giá trị đang nhập, đóng hộp thoại
        // rồi mở lại theo hướng mới với đúng dữ liệu đó (xem moHopThoai()).
        khoiPhucPhongId = dsPhong.get(viTri).id;
        khoiPhucThang = chuoi(edThangDialog);
        khoiPhucDienDau = chuoi(dialog.findViewById(R.id.ed_dien_dau));
        khoiPhucDienCuoi = chuoi(dialog.findViewById(R.id.ed_dien_cuoi));
        khoiPhucNuocDau = chuoi(dialog.findViewById(R.id.ed_nuoc_dau));
        khoiPhucNuocCuoi = chuoi(dialog.findViewById(R.id.ed_nuoc_cuoi));
        if (edThangDialog != null) {
            android.view.inputmethod.InputMethodManager banPhim =
                    (android.view.inputmethod.InputMethodManager)
                            requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
            if (banPhim != null && edThangDialog.getWindowToken() != null) {
                banPhim.hideSoftInputFromWindow(edThangDialog.getWindowToken(), 0);
            }
        }
        hopThoaiChiSo = null;
        dialog.dismiss();
        View goc = getView();
        if (goc != null) {
            goc.postDelayed(() -> {
                if (isAdded()) {
                    moHopThoai();
                }
            }, 250);
        }
    }

    /**
     * Lấy chỉ số cuối của bản ghi gần nhất trước tháng đang ghi để điền sẵn chỉ số đầu kỳ.
     * Người dùng vẫn có thể sửa tay nếu đồng hồ được thay mới.
     */
    private void taiChiSoDau(int phongId, String thang, EditText edDienDau, EditText edNuocDau,
                             TextView txtGoiY) {
        final int phien = ++phienChiSoDau;
        // Xóa chỉ số của phòng trước để không hiển thị nhầm dữ liệu cũ.
        edDienDau.setText("");
        edNuocDau.setText("");
        txtGoiY.setText("Đang lấy chỉ số tháng trước…");
        ApiClient.get(requireContext()).dsChiSoTheoPhong(phongId)
                .enqueue(new ApiCallback<List<ChiSoDienNuoc>>(this) {
                    @Override
                    public void khiThanhCong(List<ChiSoDienNuoc> duLieu) {
                        if (phien != phienChiSoDau) {
                            return; // người dùng đã chọn phòng khác
                        }
                        ChiSoDienNuoc truoc = null;
                        if (duLieu != null) {
                            for (ChiSoDienNuoc c : duLieu) {
                                if (c.thang == null || thang == null
                                        || c.thang.compareTo(thang) >= 0) {
                                    continue;
                                }
                                // Danh sách backend không đảm bảo thứ tự: chọn tháng lớn nhất
                                // nhưng vẫn nhỏ hơn tháng đang ghi.
                                if (truoc == null || c.thang.compareTo(truoc.thang) > 0) {
                                    truoc = c;
                                }
                            }
                        }
                        if (truoc == null) {
                            txtGoiY.setText("Chưa có chỉ số tháng trước. Nhập chỉ số đầu kỳ thủ công nếu cần.");
                            return;
                        }
                        edDienDau.setText(String.valueOf(truoc.dien_cuoi));
                        edNuocDau.setText(String.valueOf(truoc.nuoc_cuoi));
                        txtGoiY.setText("Chỉ số đầu lấy từ " + DinhDang.thang(truoc.thang)
                                + ": điện " + truoc.dien_cuoi + " kWh · nước "
                                + truoc.nuoc_cuoi + " m³");
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        if (phien != phienChiSoDau) {
                            return;
                        }
                        txtGoiY.setText("Không tải được chỉ số tháng trước: " + thongDiep);
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        if (phien != phienChiSoDau) {
                            return;
                        }
                        txtGoiY.setText("Không tải được chỉ số tháng trước. Kiểm tra kết nối mạng.");
                    }
                });
    }

    /** Ánh xạ tên trường lỗi của backend sang ô nhập tương ứng trong hộp thoại. */
    private static TextInputLayout oTheoTruong(String truong, TextInputLayout oThang,
                                               TextInputLayout oDienDau, TextInputLayout oDienCuoi,
                                               TextInputLayout oNuocDau, TextInputLayout oNuocCuoi) {
        if (truong == null) {
            return null;
        }
        switch (truong) {
            case "thang":
                return oThang;
            case "dien_dau":
                return oDienDau;
            case "dien_cuoi":
                return oDienCuoi;
            case "nuoc_dau":
                return oNuocDau;
            case "nuoc_cuoi":
                return oNuocCuoi;
            default:
                return null;
        }
    }

    /** Cập nhật dòng "Tiêu thụ dự kiến" ngay khi người dùng nhập chỉ số cuối. */
    private void capNhatTieuThu(TextView dich, EditText edDienDau, EditText edDienCuoi,
                                EditText edNuocDau, EditText edNuocCuoi) {
        Integer dienDau = soNguyen(edDienDau);
        Integer dienCuoi = soNguyen(edDienCuoi);
        Integer nuocDau = soNguyen(edNuocDau);
        Integer nuocCuoi = soNguyen(edNuocCuoi);

        if (dienCuoi == null && nuocCuoi == null) {
            dich.setText("Tiêu thụ dự kiến: —");
            return;
        }
        StringBuilder sb = new StringBuilder("Tiêu thụ dự kiến: ");
        if (dienDau != null && dienCuoi != null) {
            sb.append(Math.max(0, dienCuoi - dienDau)).append(" kWh điện");
        } else {
            sb.append("— kWh điện");
        }
        sb.append(" · ");
        if (nuocDau != null && nuocCuoi != null) {
            sb.append(Math.max(0, nuocCuoi - nuocDau)).append(" m³ nước");
        } else {
            sb.append("— m³ nước");
        }
        dich.setText(sb.toString());
    }

    private static String chuoi(EditText ed) {
        return ed.getText() == null ? "" : ed.getText().toString().trim();
    }

    private static Integer soNguyen(EditText ed) {
        String s = chuoi(ed);
        if (s.isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public void chon(ChiSoDienNuoc c) {
        String noiDung = "Điện: " + c.dien_dau + " → " + c.dien_cuoi
                + " (" + c.tieu_thu_dien + " kWh)\n"
                + "Nước: " + c.nuoc_dau + " → " + c.nuoc_cuoi
                + " (" + c.tieu_thu_nuoc + " m³)\n"
                + "Người ghi: " + (c.ten_nguoi_ghi == null ? "—" : c.ten_nguoi_ghi) + "\n"
                + "Thời điểm: " + DinhDang.ngayGio(c.ghi_luc);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chỉ số " + DinhDang.thang(c.thang))
                .setMessage(noiDung)
                .setPositiveButton("Đóng", null)
                .show();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (edThang == null) {
            return;
        }
        outState.putString("loc_thang", edThang.getText() == null
                ? "" : edThang.getText().toString().trim());
        outState.putInt("loc_khu", spKhu.getSelectedItemPosition());
    }
}
