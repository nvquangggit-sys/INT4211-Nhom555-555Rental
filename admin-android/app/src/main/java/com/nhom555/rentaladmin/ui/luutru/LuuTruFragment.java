package com.nhom555.rentaladmin.ui.luutru;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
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
import com.google.android.material.textfield.TextInputLayout;
import com.nhom555.rentaladmin.R;
import com.nhom555.rentaladmin.data.ApiCallback;
import com.nhom555.rentaladmin.data.ApiClient;
import com.nhom555.rentaladmin.data.model.KhuTro;
import com.nhom555.rentaladmin.data.model.LuuTru;
import com.nhom555.rentaladmin.data.model.YeuCauDuyetLuuTru;
import com.nhom555.rentaladmin.ui.common.TrangThaiManHinh;
import com.nhom555.rentaladmin.util.DinhDang;
import com.nhom555.rentaladmin.util.GiaoDien;
import com.nhom555.rentaladmin.util.TrangThai;

import java.util.ArrayList;
import java.util.List;

/**
 * Quản lý khai báo lưu trú (CHU_TRO + QUAN_LY):
 * - lọc theo khu, trạng thái, hình thức;
 * - duyệt / từ chối (lý do bắt buộc, hỗ trợ duyệt/từ chối cả nhóm hộ gia đình);
 * - ngừng lưu trú (đã duyệt -> đã rời);
 * - xem chi tiết nhóm khai (cung_nhom).
 */
public class LuuTruFragment extends Fragment implements LuuTruAdapter.ThaoTac {

    public static final String TAG = "555Rental-LuuTru";

    private TrangThaiManHinh trangThai;
    private SwipeRefreshLayout keoXuong;
    private Spinner spKhu;
    private Spinner spTrangThai;
    private Spinner spHinhThuc;
    private LuuTruAdapter adapter;
    private final List<KhuTro> dsKhu = new ArrayList<>();
    private boolean dangKhoiTao = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_luu_tru, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        trangThai = new TrangThaiManHinh(view.findViewById(R.id.trang_thai));
        keoXuong = view.findViewById(R.id.keo_xuong);
        spKhu = view.findViewById(R.id.sp_khu);
        spTrangThai = view.findViewById(R.id.sp_trang_thai);
        spHinhThuc = view.findViewById(R.id.sp_hinh_thuc);

        RecyclerView ds = view.findViewById(R.id.danh_sach);
        ds.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new LuuTruAdapter(this);
        ds.setAdapter(adapter);

        AdapterView.OnItemSelectedListener chonLoc = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (!dangKhoiTao) {
                    taiLuuTru();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spKhu.setOnItemSelectedListener(chonLoc);
        spTrangThai.setOnItemSelectedListener(chonLoc);
        spHinhThuc.setOnItemSelectedListener(chonLoc);

        keoXuong.setOnRefreshListener(this::taiLuuTru);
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
                        spTrangThai.setAdapter(mau(TrangThai.dsTrangThaiLuuTru()));
                        spHinhThuc.setAdapter(mau(TrangThai.dsHinhThucLuuTru()));
                        dangKhoiTao = false;
                        taiLuuTru();
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        trangThai.loi(thongDiep, LuuTruFragment.this::taiKhu);
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        trangThai.loi(thongDiep, LuuTruFragment.this::taiKhu);
                    }
                });
    }

    private void taiLuuTru() {
        if (!keoXuong.isRefreshing()) {
            trangThai.dangTai();
        }
        Integer khuId = spKhu.getSelectedItemPosition() > 0
                ? dsKhu.get(spKhu.getSelectedItemPosition() - 1).id : null;
        String maTrangThai = TrangThai.maTrangThaiLuuTru(String.valueOf(spTrangThai.getSelectedItem()));
        String maHinhThuc = TrangThai.maHinhThucLuuTru(String.valueOf(spHinhThuc.getSelectedItem()));

        ApiClient.get(requireContext()).dsLuuTru(khuId, null, maTrangThai, maHinhThuc, null)
                .enqueue(new ApiCallback<List<LuuTru>>(this) {
                    @Override
                    public void khiThanhCong(List<LuuTru> duLieu) {
                        keoXuong.setRefreshing(false);
                        trangThai.xong();
                        adapter.capNhat(duLieu);
                        if (duLieu == null || duLieu.isEmpty()) {
                            trangThai.rong("Không có khai báo lưu trú phù hợp bộ lọc.");
                        }
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        keoXuong.setRefreshing(false);
                        trangThai.loi(thongDiep, LuuTruFragment.this::taiLuuTru);
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        keoXuong.setRefreshing(false);
                        trangThai.loi(thongDiep, LuuTruFragment.this::taiLuuTru);
                    }
                });
    }

    @Override
    public void duyet(LuuTru luuTru) {
        if (!"CHO_DUYET".equals(luuTru.trang_thai)) {
            return;
        }
        if ("GIA_DINH".equals(luuTru.hinh_thuc)) {
            String[] luaChon = {
                    "Duyệt cả nhóm hộ gia đình (mọi người đang chờ duyệt)",
                    "Chỉ duyệt " + (luuTru.ho_ten == null ? "người này" : luuTru.ho_ten)
            };
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Duyệt khai báo lưu trú")
                    .setSingleChoiceItems(luaChon, 0, null)
                    .setNegativeButton("Hủy", null)
                    .setPositiveButton("Duyệt", (d, w) -> {
                        AlertDialog ad = (AlertDialog) d;
                        int chon = ad.getListView().getCheckedItemPosition();
                        guiDuyet(luuTru, chon != 1);
                    })
                    .show();
        } else {
            GiaoDien.xacNhan(this, "Duyệt khai báo lưu trú",
                    "Duyệt khai báo lưu trú cho " + (luuTru.ho_ten == null ? "người này" : luuTru.ho_ten)
                            + " tại phòng " + luuTru.so_phong + "?",
                    "Duyệt", () -> guiDuyet(luuTru, false));
        }
    }

    private void guiDuyet(LuuTru luuTru, boolean caNhom) {
        ApiClient.get(requireContext())
                .duyetLuuTru(luuTru.id, new YeuCauDuyetLuuTru("DA_DUYET", caNhom, null))
                .enqueue(new ApiCallback<LuuTru>(this) {
                    @Override
                    public void khiThanhCong(LuuTru duLieu) {
                        if (!conSong()) {
                            return;
                        }
                        int so = duLieu != null && duLieu.so_ban_ghi_cap_nhat != null
                                ? duLieu.so_ban_ghi_cap_nhat : 1;
                        GiaoDien.snackThanhCong(requireView(),
                                "Đã duyệt " + so + " khai báo lưu trú"
                                        + (caNhom ? " (cả nhóm)" : ""));
                        taiLuuTru();
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        if (!conSong()) {
                            return;
                        }
                        GiaoDien.snack(requireView(), thongDiep);
                        if (maHttp == 409 || maHttp == 403) {
                            taiLuuTru();
                        }
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        if (conSong()) {
                            GiaoDien.snack(requireView(), thongDiep);
                        }
                    }
                });
    }

    @Override
    public void tuChoi(LuuTru luuTru) {
        if (!"CHO_DUYET".equals(luuTru.trang_thai)) {
            return;
        }
        boolean laGiaDinh = "GIA_DINH".equals(luuTru.hinh_thuc);
        View v = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_tu_choi_luu_tru, null);
        TextView txtThongTin = v.findViewById(R.id.txt_thong_tin);
        TextInputLayout oLyDo = v.findViewById(R.id.o_ly_do);
        EditText edLyDo = v.findViewById(R.id.ed_ly_do);
        CheckBox cbCaNhom = v.findViewById(R.id.cb_ca_nhom);
        TextView txtLoi = v.findViewById(R.id.txt_loi);

        txtThongTin.setText("Người khai: " + (luuTru.ho_ten == null ? "—" : luuTru.ho_ten)
                + "\nCCCD: " + (luuTru.cccd == null || luuTru.cccd.trim().isEmpty() ? "—" : luuTru.cccd)
                + "\nPhòng " + luuTru.so_phong
                + (luuTru.ten_khu == null ? "" : " · " + luuTru.ten_khu)
                + "\nHình thức: " + luuTru.tenHinhThuc()
                + " · Vai trò: " + luuTru.tenVaiTro());
        cbCaNhom.setVisibility(laGiaDinh ? View.VISIBLE : View.GONE);
        cbCaNhom.setText("Từ chối cả nhóm cùng hộ gia đình (mọi người đang chờ duyệt)");
        if (luuTru.ly_do_tu_choi != null && !luuTru.ly_do_tu_choi.trim().isEmpty()) {
            edLyDo.setText(luuTru.ly_do_tu_choi);
        }

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Từ chối khai báo lưu trú")
                .setView(v)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Từ chối", null)
                .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(x -> {
                    oLyDo.setError(null);
                    txtLoi.setVisibility(View.GONE);
                    String lyDo = edLyDo.getText() == null ? "" : edLyDo.getText().toString().trim();
                    if (lyDo.isEmpty()) {
                        oLyDo.setError("Nhập lý do từ chối");
                        return;
                    }
                    if (lyDo.length() > 500) {
                        oLyDo.setError("Lý do tối đa 500 ký tự");
                        return;
                    }
                    boolean caNhom = laGiaDinh && cbCaNhom.isChecked();
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                    ApiClient.get(requireContext())
                            .duyetLuuTru(luuTru.id, new YeuCauDuyetLuuTru("TU_CHOI", caNhom, lyDo))
                            .enqueue(new ApiCallback<LuuTru>(this) {
                                @Override
                                public void khiThanhCong(LuuTru duLieu) {
                                    dialog.dismiss();
                                    int so = duLieu != null && duLieu.so_ban_ghi_cap_nhat != null
                                            ? duLieu.so_ban_ghi_cap_nhat : 1;
                                    GiaoDien.snackThanhCong(requireView(),
                                            "Đã từ chối " + so + " khai báo lưu trú"
                                                    + (caNhom ? " (cả nhóm)" : ""));
                                    taiLuuTru();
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
                                    if (maHttp == 400 && ganLoiLyDo(truong, thongDiep, oLyDo)) {
                                        return;
                                    }
                                    txtLoi.setText(thongDiep);
                                    txtLoi.setVisibility(View.VISIBLE);
                                    if (maHttp == 409 || maHttp == 403) {
                                        taiLuuTru();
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

    @Override
    public void ngung(LuuTru luuTru) {
        if (!"DA_DUYET".equals(luuTru.trang_thai)) {
            return;
        }
        GiaoDien.xacNhan(this, "Ngừng lưu trú",
                "Đánh dấu " + (luuTru.ho_ten == null ? "người này" : luuTru.ho_ten)
                        + " đã rời phòng " + luuTru.so_phong
                        + "? Khai báo chuyển sang trạng thái Đã rời.",
                "Ngừng lưu trú", () ->
                        ApiClient.get(requireContext()).ngungLuuTru(luuTru.id)
                                .enqueue(new ApiCallback<LuuTru>(this) {
                                    @Override
                                    public void khiThanhCong(LuuTru duLieu) {
                                        if (!conSong()) {
                                            return;
                                        }
                                        GiaoDien.snackThanhCong(requireView(),
                                                "Đã cập nhật trạng thái Đã rời");
                                        taiLuuTru();
                                    }

                                    @Override
                                    public void khiLoi(String thongDiep, int maHttp) {
                                        if (!conSong()) {
                                            return;
                                        }
                                        GiaoDien.snack(requireView(), thongDiep);
                                        if (maHttp == 409 || maHttp == 403) {
                                            taiLuuTru();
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
    public void chiTiet(LuuTru luuTru) {
        ApiClient.get(requireContext()).chiTietLuuTru(luuTru.id)
                .enqueue(new ApiCallback<LuuTru>(this) {
                    @Override
                    public void khiThanhCong(LuuTru duLieu) {
                        hienThiChiTiet(duLieu != null ? duLieu : luuTru);
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        if (conSong()) {
                            GiaoDien.snack(requireView(), thongDiep);
                        }
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        if (conSong()) {
                            GiaoDien.snack(requireView(), thongDiep);
                        }
                    }
                });
    }

    private void hienThiChiTiet(LuuTru lt) {
        if (!isAdded() || getContext() == null) {
            return;
        }
        View v = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_chi_tiet_luu_tru, null);
        TextView txtTomTat = v.findViewById(R.id.txt_tom_tat);
        LinearLayout khung = v.findViewById(R.id.khung_thanh_vien);

        List<LuuTru> dsNhom = lt.cung_nhom;
        if (dsNhom == null || dsNhom.isEmpty()) {
            dsNhom = new ArrayList<>();
            dsNhom.add(lt);
        }
        txtTomTat.setText("Nhóm khai: " + (lt.nhom_khai == null ? "—" : lt.nhom_khai)
                + "\nPhòng " + lt.so_phong
                + (lt.ten_khu == null ? "" : " · " + lt.ten_khu)
                + (lt.khu_vuc == null || lt.khu_vuc.trim().isEmpty() ? "" : " · " + lt.khu_vuc)
                + "\nHình thức: " + lt.tenHinhThuc()
                + " · Số thành viên: " + dsNhom.size()
                + "\nTrạng thái: " + TrangThai.luuTru(lt.trang_thai).nhan);

        khung.removeAllViews();
        int pad = GiaoDien.dp(requireContext(), 8);
        for (LuuTru tv : dsNhom) {
            TextView dong = new TextView(requireContext());
            StringBuilder sb = new StringBuilder();
            sb.append("• ").append(tv.ho_ten == null ? "—" : tv.ho_ten)
                    .append(" (").append(tv.tenVaiTro()).append(") — ")
                    .append(TrangThai.luuTru(tv.trang_thai).nhan);
            sb.append("\nCCCD: ").append(tv.cccd == null || tv.cccd.trim().isEmpty() ? "—" : tv.cccd.trim());
            sb.append(" · SĐT: ").append(tv.sdt == null || tv.sdt.trim().isEmpty() ? "—" : tv.sdt.trim());
            if (tv.ngay_sinh != null && !tv.ngay_sinh.trim().isEmpty()) {
                sb.append(" · Sinh: ").append(DinhDang.ngay(tv.ngay_sinh));
            }
            if (tv.quan_he != null && !tv.quan_he.trim().isEmpty()) {
                sb.append("\nQuan hệ: ").append(tv.quan_he.trim());
            }
            if (tv.ly_do_tu_choi != null && !tv.ly_do_tu_choi.trim().isEmpty()) {
                sb.append("\nLý do từ chối: ").append(tv.ly_do_tu_choi.trim());
            }
            if (tv.ten_nguoi_duyet != null && !tv.ten_nguoi_duyet.trim().isEmpty()) {
                sb.append("\nNgười duyệt: ").append(tv.ten_nguoi_duyet.trim());
                if (tv.duyet_luc != null && !tv.duyet_luc.trim().isEmpty()) {
                    sb.append(" · ").append(DinhDang.ngayGio(tv.duyet_luc));
                }
            }
            dong.setText(sb.toString());
            dong.setTextSize(13f);
            dong.setTextColor(requireContext().getColor(R.color.text_primary));
            dong.setPadding(0, pad / 2, 0, pad / 2);
            khung.addView(dong);
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chi tiết khai báo lưu trú")
                .setView(v)
                .setPositiveButton("Đóng", null)
                .show();
    }

    /** Lỗi 400 thuộc lý do từ chối thì tô đỏ ô lý do; còn lại hiện ở txtLoi. */
    private static boolean ganLoiLyDo(String truong, String thongDiep, TextInputLayout oLyDo) {
        String t = truong == null ? "" : truong.trim().toLowerCase(java.util.Locale.ROOT)
                .replace("_", "").replace("-", "").replace(" ", "");
        String msg = thongDiep == null ? "" : thongDiep.trim().toLowerCase(java.util.Locale.ROOT);
        if (t.contains("lydo") || msg.startsWith("lý do") || msg.startsWith("thiếu lý do")) {
            oLyDo.setError(thongDiep);
            return true;
        }
        return false;
    }
}
