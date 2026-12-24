package com.nhom555.rentaladmin.ui.lichxem;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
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
import com.nhom555.rentaladmin.data.model.LichXemPhong;
import com.nhom555.rentaladmin.data.model.YeuCauTrangThai;
import com.nhom555.rentaladmin.ui.common.TrangThaiManHinh;
import com.nhom555.rentaladmin.util.DinhDang;
import com.nhom555.rentaladmin.util.GiaoDien;
import com.nhom555.rentaladmin.util.TrangThai;

import java.util.ArrayList;
import java.util.List;

/** Danh sách lịch xem phòng, xác nhận hoặc từ chối lịch hẹn. */
public class LichXemFragment extends Fragment implements LichXemAdapter.ThaoTac {

    public static final String TAG = "555Rental-LichXem";

    private TrangThaiManHinh trangThai;
    private SwipeRefreshLayout keoXuong;
    private Spinner spKhu;
    private Spinner spTrangThai;
    private LichXemAdapter adapter;
    private final List<KhuTro> dsKhu = new ArrayList<>();
    private boolean dangKhoiTao = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_lich_xem, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        trangThai = new TrangThaiManHinh(view.findViewById(R.id.trang_thai));
        keoXuong = view.findViewById(R.id.keo_xuong);
        spKhu = view.findViewById(R.id.sp_khu);
        spTrangThai = view.findViewById(R.id.sp_trang_thai);

        RecyclerView ds = view.findViewById(R.id.danh_sach);
        ds.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new LichXemAdapter(this);
        ds.setAdapter(adapter);

        spTrangThai.setAdapter(mau(TrangThai.dsTrangThaiLich()));
        AdapterView.OnItemSelectedListener chonLoc = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                if (!dangKhoiTao) {
                    taiLich();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spKhu.setOnItemSelectedListener(chonLoc);
        spTrangThai.setOnItemSelectedListener(chonLoc);
        keoXuong.setOnRefreshListener(this::taiLich);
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
                        taiLich();
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        trangThai.loi(thongDiep, LichXemFragment.this::taiKhu);
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        trangThai.loi(thongDiep, LichXemFragment.this::taiKhu);
                    }
                });
    }

    private void taiLich() {
        if (!keoXuong.isRefreshing()) {
            trangThai.dangTai();
        }
        Integer khuId = spKhu.getSelectedItemPosition() > 0
                ? dsKhu.get(spKhu.getSelectedItemPosition() - 1).id : null;
        String ma = TrangThai.maTrangThaiLich(String.valueOf(spTrangThai.getSelectedItem()));
        ApiClient.get(requireContext()).dsLichXem(khuId, ma)
                .enqueue(new ApiCallback<List<LichXemPhong>>(this) {
                    @Override
                    public void khiThanhCong(List<LichXemPhong> duLieu) {
                        keoXuong.setRefreshing(false);
                        trangThai.xong();
                        adapter.capNhat(duLieu);
                        if (duLieu == null || duLieu.isEmpty()) {
                            trangThai.rong("Không có lịch xem phù hợp bộ lọc.");
                        }
                    }

                    @Override
                    public void khiLoi(String thongDiep, int maHttp) {
                        keoXuong.setRefreshing(false);
                        trangThai.loi(thongDiep, LichXemFragment.this::taiLich);
                    }

                    @Override
                    public void khiMatKetNoi(String thongDiep) {
                        keoXuong.setRefreshing(false);
                        trangThai.loi(thongDiep, LichXemFragment.this::taiLich);
                    }
                });
    }

    /**
     * Hộp thoại cập nhật lịch xem: chỉ hiện các trạng thái hợp lệ theo trạng thái hiện tại
     * (backend không cho hạ từ DA_XEM về trạng thái khác) kèm ô ghi chú.
     */
    @Override
    public void capNhat(LichXemPhong lich) {
        String hienTai = lich.trang_thai == null ? "" : lich.trang_thai;
        boolean choXacNhan = "CHO_XAC_NHAN".equals(hienTai);
        boolean daXacNhan = "DA_XAC_NHAN".equals(hienTai);
        boolean daXem = "DA_XEM".equals(hienTai);
        if (!choXacNhan && !daXacNhan && !daXem) {
            // TU_CHOI: không thao tác tiếp.
            return;
        }

        View v = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_cap_nhat_lich_xem, null);
        TextView txtThongTin = v.findViewById(R.id.txt_thong_tin);
        RadioGroup rgTrangThai = v.findViewById(R.id.rg_trang_thai);
        RadioButton rbDaXacNhan = v.findViewById(R.id.rb_da_xac_nhan);
        RadioButton rbDaXem = v.findViewById(R.id.rb_da_xem);
        RadioButton rbTuChoi = v.findViewById(R.id.rb_tu_choi);
        TextInputLayout oGhiChu = v.findViewById(R.id.o_ghi_chu);
        EditText edGhiChu = v.findViewById(R.id.ed_ghi_chu);
        TextView txtLoi = v.findViewById(R.id.txt_loi);

        txtThongTin.setText("Khách: " + (lich.ten_khach == null ? "—" : lich.ten_khach)
                + "\nPhòng " + lich.so_phong
                + (lich.ten_khu == null ? "" : " · " + lich.ten_khu)
                + "\nHẹn xem: " + DinhDang.ngayGio(lich.thoi_gian)
                + "\nTrạng thái hiện tại: " + TrangThai.lichXem(hienTai).nhan);

        // Chỉ bày các lựa chọn hợp lệ với trạng thái hiện tại.
        rbDaXacNhan.setVisibility(choXacNhan ? View.VISIBLE : View.GONE);
        rbDaXem.setVisibility(daXacNhan || daXem ? View.VISIBLE : View.GONE);
        rbTuChoi.setVisibility(choXacNhan || daXacNhan ? View.VISIBLE : View.GONE);

        if (choXacNhan) {
            rbDaXacNhan.setChecked(true);
            rbDaXacNhan.setText("Đã xác nhận lịch hẹn");
            rbDaXem.setText("Khách đã đến xem phòng (Đã xem)");
            rbTuChoi.setText("Từ chối lịch hẹn");
        } else if (daXacNhan) {
            rbDaXem.setChecked(true);
            rbDaXem.setText("Khách đã đến xem phòng (Đã xem)");
            rbTuChoi.setText("Từ chối lịch hẹn");
        } else {
            // DA_XEM: giữ nguyên Đã xem, chỉ cập nhật ghi chú.
            rbDaXem.setChecked(true);
            rbDaXem.setText("Đã xem (giữ nguyên)");
        }
        edGhiChu.setText(lich.ghi_chu == null ? "" : lich.ghi_chu);

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Cập nhật lịch xem")
                .setView(v)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(x -> {
                    oGhiChu.setError(null);
                    txtLoi.setVisibility(View.GONE);

                    int chon = rgTrangThai.getCheckedRadioButtonId();
                    String trangThaiMoi;
                    if (chon == R.id.rb_da_xac_nhan) {
                        trangThaiMoi = "DA_XAC_NHAN";
                    } else if (chon == R.id.rb_da_xem) {
                        trangThaiMoi = "DA_XEM";
                    } else if (chon == R.id.rb_tu_choi) {
                        trangThaiMoi = "TU_CHOI";
                    } else {
                        txtLoi.setText("Chọn trạng thái mới");
                        txtLoi.setVisibility(View.VISIBLE);
                        return;
                    }

                    String ghiChu = edGhiChu.getText() == null
                            ? "" : edGhiChu.getText().toString().trim();
                    if (ghiChu.length() > 500) {
                        oGhiChu.setError("Ghi chú tối đa 500 ký tự");
                        return;
                    }

                    YeuCauTrangThai body = new YeuCauTrangThai(trangThaiMoi);
                    body.ghi_chu = ghiChu.isEmpty() ? null : ghiChu;

                    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
                    ApiClient.get(requireContext()).capNhatLichXem(lich.id, body)
                            .enqueue(new ApiCallback<LichXemPhong>(this) {
                                @Override
                                public void khiThanhCong(LichXemPhong duLieu) {
                                    dialog.dismiss();
                                    GiaoDien.snackThanhCong(requireView(), "Đã cập nhật lịch xem");
                                    taiLich();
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
                                    if (maHttp == 400 && ganLoiGhiChu(truong, thongDiep, oGhiChu)) {
                                        return;
                                    }
                                    txtLoi.setText(thongDiep);
                                    txtLoi.setVisibility(View.VISIBLE);
                                    if (maHttp == 409) {
                                        // Trạng thái đã đổi ở nơi khác: tải lại danh sách phía sau.
                                        taiLich();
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

    /** Lỗi 400 thuộc trường ghi chú thì tô đỏ ô ghi chú; còn lại hiện ở txtLoi. */
    private static boolean ganLoiGhiChu(String truong, String thongDiep, TextInputLayout oGhiChu) {
        String t = truong == null ? "" : truong.trim().toLowerCase(java.util.Locale.ROOT)
                .replace("_", "").replace("-", "").replace(" ", "");
        String msg = thongDiep == null ? "" : thongDiep.trim().toLowerCase(java.util.Locale.ROOT);
        if (t.contains("ghichu") || msg.startsWith("ghi chú") || msg.startsWith("thiếu ghi chú")) {
            oGhiChu.setError(thongDiep);
            return true;
        }
        return false;
    }
}
