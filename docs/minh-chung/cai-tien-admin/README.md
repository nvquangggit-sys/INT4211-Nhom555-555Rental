# Minh chứng phần cải tiến App Admin (B1–B11) – Trần Phước Vinh

Ngày kiểm thử: **22/12/2026** – nhánh `feat/admin-cai-tien`.
Người thực hiện: **Trần Phước Vinh (B – 231A290104)** – phần App Admin Android (`admin-android/`).
Phạm vi: B1–B11 theo `PhanCong-CaiTien-555Rental.docx` (cải tiến Lưu trú, Khu trọ, Ảnh phòng, Lịch xem, Thông báo/polling, Hợp đồng chấm dứt–bàn giao, build release v1.1.0).

> **Ghi chú trung thực về thiết bị:** toàn bộ ảnh được chụp trên **emulator AVD `Pixel_6`**, không phải điện thoại thật.
> `ro.product.model=sdk_gphone64_x86_64`, `ro.build.version.release=15`, `ro.build.version.sdk=35`,
> image `system-images\android-35\google_apis\x86_64` (**Android 15 – API 35**), độ phân giải 1080×2400 @420 dpi.
> Tài liệu cũ ghi emulator này là “Android 14 – API 34” là **sai**; đã đính chính trong `docs/minh-chung/README.md`
> và không sửa bất kỳ số liệu A15 nào trong báo cáo cũ.

## 1. Môi trường kiểm thử

| Thành phần | Thực tế đã dùng |
|---|---|
| App | `com.nhom555.rentaladmin`, versionName **1.1.0**, versionCode **2**; build release ký cùng keystore Admin (`SHA-256` chứng thư `50:A8:F1:2D:...:8F:3C`, giống v1.0.0) |
| APK release | `admin-android/releases/555Rental-Admin-v1.1.0.apk`, 6.121.494 bytes, SHA-256 `A33738C4C37BC6FB73CFED441A4AA7D2E87B39F9DCAF9C25DBDA52B1D6F3A465` – đối chiếu trong `release-info.txt` |
| Debug | Dùng cho phần lớn thao tác UI B1/B3/B4/B6/B7/B8/B10 (cùng mã nguồn, `applicationId` giống bản release nên phải gỡ trước khi cài release) |
| Thiết bị | Emulator Pixel 6 – Android 15 API 35, 1080×2400, 420 dpi |
| Backend | **Backend local PGlite chạy trong RAM** (`pglite-backend.js` đặt ngoài repo, dựng schema + seed từ `backend/schema.sql` + `backend/seed.sql`), địa chỉ `http://10.0.2.2:3000/`, có endpoint test `POST /__test/sql`. Dữ liệu test **mất khi tiến trình node dừng** và **không phải backend production Render** |
| Tài khoản | `chutro@555rental.vn` / `123456` (user id 1, `CHU_TRO`, “Nguyễn Văn Chủ”); `quanly@555rental.vn` / `123456` (user id 2, `QUAN_LY`, “Trần Thị Quản Lý”) |

**Vì sao dùng backend local:** backend production/Render chưa có dữ liệu và API cho các phần cải tiến (chưa có
endpoint lưu trú cho admin, thông báo đang trống, chưa có API trả danh sách ảnh phòng). Vì vậy toàn bộ kiểm thử
B1–B10 chạy với backend local dựng từ đúng schema/seed của repo và dữ liệu chèn thêm qua `/__test/sql`.
Bản release mặc định trỏ `https://rental-nhom555-api.onrender.com/`; khi kiểm thử release đã đổi trong app
sang `http://10.0.2.2:3000/` (ảnh `rel_02_dialog_cai_dat_api.png`).

Ảnh `rel_01`–`rel_17` là **bản release v1.1.0 thật** cài trên emulator (đã gỡ bản debug trước khi cài, `dumpsys package`
xác nhận `versionName=1.1.0`, `versionCode=2`, chữ ký v2). Ảnh `b1_*`, `b3_*`, `b4_*`, `b6_*`, `b7_*`, `b8_*`, `b10_*`
là bản debug cùng mã nguồn, chụp trong quá trình thao tác kiểm thử.

## 2. Bảng minh chứng theo hạng mục

### B1 – Khai báo lưu trú (code + test 2 vai trò) – ảnh `b1_01` … `b1_13`

| Ảnh | Nội dung đã kiểm chứng |
|---|---|
| `b1_01_danh_sach_luu_tru.png` | Danh sách Lưu trú có 3 bộ lọc (khu / trạng thái / hình thức); thấy Phạm Lan + Lê Minh (hộ gia đình phòng 103), Trần Bình (ở ghép phòng 102), nhóm đã duyệt |
| `b1_02_dialog_duyet_nhom_gia_dinh.png` | Dialog duyệt khai báo lưu trú: chọn “Duyệt cả nhóm hộ gia đình (mọi người đang chờ duyệt)” hoặc “Chỉ duyệt Phạm Lan” |
| `b1_03_duyet_ca_nhom_thanh_cong.png` | Sau khi duyệt cả nhóm: DB id 5 (Lê Minh) + id 6 (Phạm Lan) cùng `DA_DUYET`, `nguoi_duyet_id=1` |
| `b1_04_dialog_tu_choi_o_ghep.png` | Dialog từ chối Trần Bình (ở ghép): không có checkbox duyệt cả nhóm, bắt buộc nhập lý do |
| `b1_05_validate_ly_do_trong.png` | Bỏ trống lý do bấm TỪ CHỐI → ô lý do viền đỏ, báo “Nhập lý do từ chối” |
| `b1_06_sau_tu_choi_o_ghep.png` | Nhập lý do `thieu giay to` → Trần Bình id 4 chuyển `TU_CHOI`, DB lưu `ly_do_tu_choi='thieu giay to'`, `nguoi_duyet_id=1` |
| `b1_07_chi_tiet_nhom_gia_dinh.png` | Dialog “Chi tiết khai báo lưu trú” nhóm `seed-gia-dinh-002`: đủ 2 thành viên, trạng thái, người duyệt |
| `b1_08_xac_nhan_ngung_luu_tru.png` | Hộp thoại xác nhận “Ngừng lưu trú” cho Phạm Lan (chuyển Đã rời) |
| `b1_09_sau_ngung_luu_tru_da_roi.png` | Sau xác nhận: Phạm Lan id 6 `DA_ROI`, hiện badge “Đã rời” |
| `b1_10_bo_loc_hinh_thuc.png` | Dropdown lọc hình thức: Tất cả / Hộ gia đình / Ở ghép |
| `b1_11_loc_ho_gia_dinh.png` | Lọc “Hộ gia đình” chỉ còn các thành viên nhóm gia đình |
| `b1_12_loc_tu_choi_ly_do.png` | Lọc trạng thái “Từ chối”: Trần Bình hiện “Lý do từ chối: thieu giay to” + người duyệt |
| `b1_13_loc_da_roi.png` | Lọc trạng thái “Đã rời”: Phạm Lan hiện badge “Đã rời” |

Ghi chú B1/B2: tài khoản `QUAN_LY` cũng thấy mục **Lưu trú** trên drawer (`rel_14_quanly_drawer_release.png`,
`f7_10_quanly_drawer.png`). Test giao diện duyệt/từ chối thực hiện bằng `CHU_TRO`; với `QUAN_LY`, quyền gọi
API lưu trú đã được kiểm tra khi đăng nhập `quanly` trên bản release (màn Ghi chỉ số + drawer + thông báo riêng).
Thông báo sinh ra khi duyệt/từ chối lưu trú nằm trong DB test (`thong_bao` id 9 cho user 5, id 10 cho user 4).

### B3 – Ô Khu vực trong Khu trọ – ảnh `b3_01` … `b3_08`

| Ảnh | Nội dung |
|---|---|
| `b3_01_danh_sach_khu_tro.png` | Danh sách 3 khu trọ, badge khu vực + biểu giá từng khu |
| `b3_02_dialog_sua_khu_tro_khu_vuc.png` | Dialog Sửa có ô `ed_khu_vuc` = “Bình Thạnh”, bộ đếm 10/80; khối biểu giá ẩn khi sửa |
| `b3_03_validate_khu_vuc_trong.png` | Xóa trống khu vực bấm LƯU → lỗi local “Nhập khu vực (ví dụ: Quận 7)” |
| `b3_04_dialog_bieu_gia_an_khu_vuc.png` | Dialog Biểu giá chỉ còn 4 ô điện/nước/rác/xe (không có khu vực/tên/địa chỉ) |
| `b3_05_cap_nhat_bieu_gia.png` | Sửa giá điện khu 1 từ 3800 → 3900, lưu thành công (`bieu_gia.gia_dien=3900`) |
| `b3_06_dialog_them_khu_tro_khu_vuc_bieu_gia.png` | Dialog Thêm khu trọ có ô Khu vực + khối biểu giá mặc định 3800/18000/30000/100000 |
| `b3_07_backend_400_ten_qua_dai.png` | Nhập tên 101 ký tự → backend trả `400` “Tên khu trọ tối đa 100 ký tự”; app hiện lỗi ở cả `o_ten` và `o_khu_vuc` vì backend không trả `chi_tiet.truong` (ghi nhận trung thực hạn chế này) |
| `b3_08_tao_khu_thanh_cong.png` | Sửa tên thành “Khu 555 Quan 7” → tạo khu id 4: `khu_vuc='Quan 7'`, `phuong_xa='Phuong 1'`, địa chỉ `1 Duong A`, tiện ích `Wifi, giu e`, biểu giá mặc định; thấy khu mới cuối danh sách |
| `rel_09_khu_tro_moi_release.png` | Trên bản release: danh sách có “Khu 555 Quan 7” (0 phòng, Khu vực: Quan 7, biểu giá mặc định) |

### B4/B5 – Quản lý ảnh phòng + nén ảnh – ảnh `b4_01` … `b4_13`, log `log-b4_b5_api_quyen.txt`

| Ảnh / log | Nội dung |
|---|---|
| `b4_01_dialog_anh_ban_dau.png` | Dialog ảnh phòng 101 ban đầu chỉ có ảnh đại diện seed (fallback do backend chưa trả danh sách ảnh) |
| `b4_02_photo_picker.png`, `b4_03_photo_picker_da_chon_4_anh.png` | Photo Picker hệ thống (`PickMultipleVisualMedia`) chọn 4 ảnh, có 1 ảnh GIF |
| `b4_04_dang_xu_ly_tien_do.png` | Đang tải lần lượt có tiến độ từng ảnh |
| `b4_05_ket_qua_tai_anh.png`, `b4_06_dialog_sau_tai_log.png` | Kết quả: 3/4 ảnh thành công, ảnh 4 (GIF) bị từ chối “Không hỗ trợ ảnh GIF…”. Log nén trong app: ảnh 1 nén còn 1600×1200 JPEG 82% (38 KB từ 133 KB); ảnh 2 còn 1200×1600 JPEG 82% (34 KB từ 316 KB); ảnh 3 còn 1067×1600 JPEG 82% (37 KB từ 76 KB) |
| `b4_07_toast_dat_dai_dien.png`, `b4_08_sau_dat_dai_dien.png` | Đặt ảnh id 61 làm đại diện thành công, ảnh đại diện chuyển sang id 61 |
| `b4_09_dialog_xac_nhan_xoa.png`, `b4_10_sau_xoa_anh.png` | Xác nhận xóa ảnh, ảnh bị xóa khỏi danh sách và DB |
| `b4_11_ket_qua_tai_5_anh_con_lai.png` | Tải thêm 5 ảnh còn lại (id 64–68) thành công, phòng đủ 8 ảnh |
| `b4_12_du_8_anh_nut_khoa.png`, `b4_13_bam_nut_khi_du_8_khong_mo_picker.png` | Đủ 8/8 ảnh: nút đổi thành “ĐÃ ĐỦ 8 ẢNH” và `enabled=false`; bấm không mở Photo Picker |
| `rel_08_dialog_anh_phong_release.png` | Bản release (tiến trình mới, cache RAM trống) mở dialog ảnh phòng 101: hiện 1/8 ảnh đại diện từ `phong.anh_url` + dòng ghi chú hạn chế backend |
| `log-b4_b5_api_quyen.txt` | Gọi API thật bằng token: `QUAN_LY` gọi `POST /phong/1/anh`, `PATCH /phong/1/anh/61/dai-dien`, `DELETE /phong/1/anh/61` đều bị `403 {"loi":"Không có quyền thực hiện chức năng này"}`; `CHU_TRO` tải ảnh thứ 9 khi phòng đã đủ 8 bị `400 {"loi":"Mỗi phòng tối đa 8 ảnh"}`. Sau test DB vẫn đúng 8 dòng ảnh phòng 1 (id 1, 61, 62, 64–68), id 61 đại diện; thư mục `backend/uploads/phong` vẫn 14 file trước/sau |

Ghi chú trung thực B4/B5:
- Backend hiện **không có** `GET /phong/:id/anh` và `GET /phong/:id` không trả danh sách ảnh. App dùng cache phiên trong RAM
  (`AnhPhongCache`, key `userId:phongId`, xóa khi đăng xuất, mất khi tiến trình chết) + fallback ảnh đại diện `phong.anh_url`.
  Vì vậy trong cùng phiên debug sau khi tải lên, dialog hiện đủ 8 ảnh; ở phiên mới (release `rel_08`) chỉ hiện 1 ảnh đại diện
  kèm ghi chú. Đây là **phụ thuộc backend cần phối hợp bổ sung API danh sách ảnh** nếu muốn hiển thị đủ 8 ảnh sau khi mở lại app.
- Giao diện Phòng/Ảnh bị ẩn với `QUAN_LY` (7 mục menu bị ẩn, `nav_phong` không còn trên drawer `QUAN_LY`). Do đó
  phần “ẩn với QUAN_LY” được kiểm chứng bằng: (1) ảnh drawer `QUAN_LY` chỉ còn 6 mục (`rel_14_quanly_drawer_release.png`,
  `f7_10_quanly_drawer.png`), (2) backend trả `403` cho cả 3 thao tác ảnh bằng token `QUAN_LY` (log trên),
  (3) nhánh giao diện read-only `laChuTro=false` trong code là lớp phòng thủ thứ hai, **không có màn hình UI nào để chụp**
  cho `QUAN_LY` vì không mở được `PhongFragment`/`AnhPhongDialog` từ menu.
- Trong quá trình test đã phát hiện và sửa **lỗi đệ quy vô hạn** trong `AnhPhongDialog`: callback `datDaiDien(AnhPhong)` gọi
  nhầm `this.datDaiDien(anh)` (chính nó) thay vì `AnhPhongDialog.this.datDaiDien(anh)` gây `StackOverflowError`. Đã sửa và
  kiểm thử lại thành công (các ảnh `b4_07`, `b4_08`). Các ảnh lỗi cũ `b4_07_dat_anh_dai_dien.png`, `b4_06b_dialog_cache_phien.png`
  không dùng và không nằm trong thư mục này.

### B6 – Lịch xem phòng – ảnh `b6_01` … `b6_11`, log `log-b6_api_409.txt`

| Ảnh / log | Nội dung |
|---|---|
| `b6_01_danh_sach_lich_xem.png` | Danh sách lịch xem phòng (CHU_TRO), bộ lọc khu + trạng thái, hiển thị khách, liên hệ, phòng, giờ hẹn, ghi chú |
| `b6_02_dialog_cho_xac_nhan.png` | Dialog cập nhật lịch `CHO_XAC_NHAN`: chỉ có radio “Đã xác nhận lịch hẹn” + “Từ chối lịch hẹn” (chưa có “Đã xem”), ô ghi chú có bộ đếm /500 |
| `b6_04_sau_xac_nhan_va_cap_nhat_ghi_chu.png` | Sau khi xác nhận + cập nhật ghi chú: DB id 3 `DA_XAC_NHAN`, ghi chú mới; danh sách hiện đúng |
| `b6_05_da_xem_nguoi_dan_quanly.png` | `QUAN_LY` đánh dấu lịch Phạm Dũng id 4 `DA_XEM`: thẻ hiện badge “Đã xem”, “Người đánh dấu: Trần Thị Quản Lý”, ghi chú, nút “GHI CHÚ / CẬP NHẬT”; thẻ `TU_CHOI` không có nút cập nhật |
| `b6_06_dialog_da_xem_chi_giu_nguyen.png` | Dialog lịch `DA_XEM`: chỉ có radio “Đã xem (giữ nguyên)” + ô ghi chú |
| `b6_07_dialog_da_xac_nhan_radio.png` | Dialog lịch `DA_XAC_NHAN`: có “Khách đã đến xem phòng (Đã xem)” + “Từ chối lịch hẹn” |
| `b6_08_toast_da_cap_nhat_da_xem.png` | Toast cập nhật thành công sau khi chọn “Đã xem” và LƯU |
| `b6_09_sau_da_xem_nguoi_dan.png` | Lê Châu id 3 chuyển `DA_XEM`: badge “Đã xem”, “Người đánh dấu: Nguyễn Văn Chủ”, nút “GHI CHÚ / CẬP NHẬT” |
| `b6_10_sua_ghi_chu_da_xem_thanh_cong.png`, `b6_11_sau_cap_nhat_ghi_chu_va_da_xem.png` | Sửa ghi chú trên lịch `DA_XEM` thành công (nhập thử ASCII bị dừng giữa chừng do lỗi gõ lệnh, sau đó cập nhật lại đủ câu tiếng Việt trong DB và ảnh `b6_11`) |
| `log-b6_api_409.txt` | `PATCH /lich-xem-phong/3` hạ `DA_XEM` → `DA_XAC_NHAN` bằng token `CHU_TRO` trả `409 {"loi":"Lịch xem đã ở trạng thái DA_XEM, không thể chuyển lại"}` |

Ghi chú trung thực B6: ô ghi chú dùng `maxLength=500` nên đã thử nhập 505 ký tự 'a' → EditText chỉ nhận đúng 500 ký tự và lưu
thành công; điều kiện kiểm tra `ghiChu.length() > 500` trong code là phòng thủ, **không thể chạm qua UI** do `maxLength`.
Ảnh thử `b6_03_validate_ghi_chu_500.png` không dùng và không nằm trong thư mục này. Test “QUAN_LY đánh dấu Đã xem” được thực
hiện ở thời điểm debug có menu Lịch xem; trên bản release `QUAN_LY` vẫn thấy mục **Lịch xem phòng** trong drawer (`rel_14`).

### B7/B8/B9 – Thông báo, chuông + badge, polling foreground, quyền thông báo

Ảnh debug `b7_*`, `f7_10`, `b8_*`:

| Ảnh / log | Nội dung |
|---|---|
| `b7_01_danh_sach_thong_bao.png` | Màn `ThongBaoActivity`: danh sách thông báo có loại (Sự cố, Lịch xem, Thanh toán, Lưu trú, Hợp đồng), nội dung, thời gian, trạng thái chưa/đã đọc |
| `b7_02_bam_thongbao_luutru.png` | Bấm thông báo loại Lưu trú mở đúng màn Lưu trú, đánh dấu đã đọc |
| `b7_03_hopdong.png`, `b7_04_thanhtoan.png`, `b7_05_lichxem.png` | Bấm thông báo mở đúng màn Hợp đồng / Thanh toán / Lịch xem phòng |
| `b7_06_badge_truoc_doc_tat_ca.png`, `b7_07_truoc_doc_tat_ca.png` | Trước khi đọc tất cả: badge 2, 2 thông báo chưa đọc |
| `b7_08_sau_doc_tat_ca.png` | Sau “ĐỌC TẤT CẢ”: hết badge, các thông báo chuyển Đã đọc |
| `f7_10_quanly_drawer.png`, `b7_09_quanly_trang_chu_chi_so.png` | `QUAN_LY` mặc định vào màn Ghi chỉ số; drawer chỉ còn 6 mục: Lưu trú, Ghi chỉ số, Sự cố, Lịch xem phòng, Địa chỉ API, Đăng xuất |
| `b8_01_badge_suco.png`, `b8_02_shade_suco.png`, `b8_03_mo_tu_thongbao_suco.png` | Có thông báo mới loại Sự cố: badge tăng, notification trên shade, bấm notification mở thẳng màn Sự cố, DB `da_doc=true` |
| `b8_04_badge_4_thongbao.png`, `b8_05_shade_nhieu_thongbao.png`, `b8_06_shade_mo_rong.png` | Nhiều thông báo: badge = 4, shade có nhiều notification, mở rộng xem nội dung |
| `b8_07_xin_quyen_thong_bao.png` | Android 13+ xin quyền `POST_NOTIFICATIONS` qua hệ thống |
| `b8_08_cai_moi_seed_badge2_khong_ban.png`, `b8_08_mo_lai_seed_khong_ban.png` | Cài mới/đăng nhập lại: seed ID theo `userId` (`id_da_biet_<userId>`) không bắn lại thông báo tồn đọng; badge phản ánh đúng 2 chưa đọc |
| `b8_09_dialog_dang_xuat.png` | Hộp thoại xác nhận đăng xuất (khi xác nhận sẽ xóa token + hủy notification của app) |

Ảnh và log bản release cho B9 (kiểm thử bổ sung trên APK v1.1.0 cài mới):

| Ảnh / log | Nội dung |
|---|---|
| `rel_12_quanly_ghi_chi_so_release.png` | `QUAN_LY` đăng nhập bản release: mặc định màn Ghi chỉ số, badge thông báo = 1 (chỉ thông báo của user 2) |
| `rel_13_quanly_thong_bao_rieng_release.png` | Danh sách thông báo của `QUAN_LY`: chỉ có 1 thông báo riêng “Hồ sơ lưu trú của Quản lý” (loại Lưu trú), **không lẫn** thông báo của `chutro` (user 1) |
| `rel_14_quanly_drawer_release.png` | Drawer `QUAN_LY` trên bản release: đúng 6 mục, gồm Lưu trú và Lịch xem phòng |
| `rel_15_mo_lai_sau_dong_badge3_khong_ban.png` | Sau khi force-stop → chèn thêm thông báo id 11 cho user 1 khi app đóng → mở lại app: badge 3 (id 1, 2, 11) nhưng **không bắn** notification tồn đọng cho id 11 |
| `log-b9_dong_app_force_stop.txt` | Chứng minh phạm vi polling: sau `am force-stop`, `pidof` rỗng; chèn thông báo id 11 (`B9 dong app khong nhan`); chờ 22 giây (> 15 giây) → `dumpsys notification` **0** notification của app, tiêu đề không xuất hiện, DB vẫn `da_doc=false`. Ghi rõ đây là đúng phạm vi foreground polling, không phải push/FCM |
| `rel_16_shade_polling_foreground_release.png`, `log-b9_polling_foreground.txt` | Khi app đang mở foreground, chèn thông báo id 12 cho user 1 (`B9 polling foreground`) lúc 22:54:14.343 → notification xuất hiện trong `dumpsys` sau **12,9 giây** (≤ 20 giây, chu kỳ 15 giây), shade hiện đúng tiêu đề/nội dung |
| `rel_17_mo_tu_thongbao_polling_suco_release.png` | Bấm notification trên shade mở đúng màn Sự cố, DB id 12 chuyển `da_doc=true` (`doc_luc` 22:54:49), badge toolbar giảm còn 3 (user 1 còn 3 chưa đọc: id 1, 2, 11) |

Ghi chú B7/B8/B9: thông báo là **cục bộ** (`ThongBaoCucBo`, kênh `thong_bao_555`, mức HIGH) do app tự tạo khi polling thấy
thông báo chưa đọc mới; không dùng FCM/push nên khi app bị đóng/force-stop sẽ không nhận (đúng thiết kế và đã kiểm chứng ở
`log-b9_dong_app_force_stop.txt`). Hai tài khoản tách dữ liệu theo JWT (`nguoi_nhan_id`) và seed ID theo `userId`; đã đối chiếu
DB `thong_bao`: user 1 có id 1,2,3,11,12; user 2 chỉ có id 4. Ảnh `b7_09_quanly_trang_chu_chi_so.png` chụp ở thời điểm test
trước đó có badge 2 của user 2 (dữ liệu thông báo sinh thêm trong quá trình test lịch xem/lưu trú); khi cài lại bản release
tại thời điểm chụp `rel_12`/`rel_13`, `QUAN_LY` chỉ còn badge 1 đúng với dữ liệu còn lại.

### B10 – Hợp đồng: báo chấm dứt & bàn giao phòng – ảnh `b10_01` … `b10_12`, log `log-b10_api_chan.txt`, `log-b10_api_loi.txt`

| Ảnh / log | Nội dung |
|---|---|
| `b10_01_danh_sach_hop_dong.png` | Danh sách hợp đồng có tìm kiếm, bộ lọc khu + trạng thái, thẻ hiện thời hạn, còn lại, cọc, nút Gia hạn/Kết thúc/Báo chấm dứt |
| `b10_02_dialog_bao_cham_dut.png` | Dialog “Báo chấm dứt hợp đồng” hợp đồng id 45 (Phòng 115 · Khu trọ 555 Gò Vấp, Đỗ Tuấn): gợi ý ngày tối thiểu 29/12/2026, mặc định hôm nay +30 = 2027-01-21, ô lý do bắt buộc (đếm /500) |
| `b10_03_validate_ly_do_trong.png` | Bỏ trống lý do bấm GỬI BÁO CHẤM DỨT → lỗi local, không gọi API |
| `b10_04_datepicker_min_7_ngay.png`, `b10_05_datepicker_min_29_12_2026.png` | DatePicker giới hạn `minDate = hôm nay + 7 ngày`: các ngày trước 29/12/2026 bị disable |
| `b10_06_sau_bao_cham_dut_cho_ban_giao.png` | Sau khi gửi: DB id 45 `CHO_CHAM_DUT`, `ngay_mong_ket_thuc=2027-01-21`, `ly_do_cham_dut='chuyendibo'`; thẻ hiện badge “Chờ chấm dứt”, “Mong kết thúc: 21/01/2027 (còn 30 ngày)”, nút “BÀN GIAO PHÒNG” `enabled=false`; ẩn Gia hạn/Kết thúc/Báo chấm dứt |
| `b10_07_den_ngay_ban_giao_nut_bat.png` | (Test fixture SQL đưa `ngay_mong_ket_thuc` về `CURRENT_DATE` 22/12/2026 để chạm tới hạn bàn giao) Thẻ hiện “Mong kết thúc: 22/12/2026 (đã đến ngày bàn giao)”, nút BÀN GIAO PHÒNG bật (`enabled=true`) |
| `b10_08_xac_nhan_ban_giao.png` | Hộp thoại xác nhận “Bàn giao phòng 115 và kết thúc hợp đồng? Phòng sẽ trở về Trống nếu không còn hợp đồng khác.” |
| `b10_09_sau_ban_giao_da_cham_dut.png` | Sau xác nhận: DB id 45 `DA_CHAM_DUT`, `da_ban_giao=true`, phòng 55 (Phòng 115) `TRONG`; thẻ hiện badge “Đã chấm dứt”, “Đã bàn giao phòng lúc 22:36 22/12/2026”, lý do; không còn nút thao tác |
| `b10_10_bo_loc_trang_thai_hop_dong.png` | Dropdown trạng thái: Tất cả / Hiệu lực / Hết hạn / Đã hủy / Chờ chấm dứt / Đã chấm dứt |
| `b10_11_loc_da_cham_dut.png` | Lọc “Đã chấm dứt” hiện đúng hợp đồng id 45 |
| `b10_12_loc_cho_cham_dut_rong.png` | Lọc “Chờ chấm dứt” rỗng: hiện khối rỗng “Không có hợp đồng phù hợp bộ lọc.” |
| `log-b10_api_chan.txt` | Gọi API thật: bàn giao sớm khi chưa đến ngày → `409` “Chưa đến ngày mong kết thúc (2027-01-21), chưa thể bàn giao”; bàn giao hợp đồng đang `HIEU_LUC` (id 44) → `409` “Chỉ hợp đồng đang chờ chấm dứt mới được bàn giao”; báo chấm dứt lần 2 → `409` “Hợp đồng đã được báo chấm dứt trước đó” |
| `log-b10_api_loi.txt` | Gọi API thật trên id 44: ngày mong kết thúc dưới 7 ngày → `400` “Ngày mong kết thúc phải cách hôm nay ít nhất 7 ngày”; lý do rỗng → `400` “Lý do chấm dứt không được để trống”; bàn giao khi `HIEU_LUC` → `409`; DB id 44 vẫn `HIEU_LUC` |

Ghi chú B10: `ngày mong kết thúc` bắt buộc cách hôm nay tối thiểu 7 ngày (backend kiểm tra), nên trong cùng buổi test
không thể chờ tới ngày bàn giao bằng thời gian thực; đã dùng fixture SQL cập nhật `hop_dong.ngay_mong_ket_thuc = CURRENT_DATE`
cho id 45 để kiểm chứng nhánh “đã đến ngày bàn giao”. Backend vẫn tự kiểm tra lại ngày khi gọi `POST /hop-dong/:id/ban-giao`
(log `log-b10_api_chan.txt`). Đã trả bộ lọc về “Tất cả” sau khi chụp. Trên bản release, hợp đồng id 45 hiện đúng
badge “Đã chấm dứt” + thông tin bàn giao (`rel_10_hop_dong_da_cham_dut_release.png`).

### B11 – Build release v1.1.0, cài emulator, chụp bản release – ảnh `rel_01` … `rel_17`, `release-info.txt`

| Ảnh / tệp | Nội dung |
|---|---|
| `release-info.txt` | Thông tin thiết bị (`ro.build.version.release=15`, `sdk=35`, 1080×2400 @420 dpi), hash SHA-256 2 APK, chứng thư `apksigner` của v1.1.0 trùng v1.0.0 (`CN=Nhom 555...`, SHA-256 `50a8f1...8f3c`), `aapt2` badging `versionCode=2 versionName=1.1.0`, `dumpsys package` trên emulator sau khi cài release |
| `rel_01_dang_nhap_release.png` | Bản release cài mới lần đầu: màn đăng nhập 555Rental Admin (không trắng màn hình), API mặc định Render |
| `rel_02_dialog_cai_dat_api.png` | Dialog đổi địa chỉ API trong app sang `http://10.0.2.2:3000/` (trỏ backend local để test dữ liệu) |
| `rel_03_xin_quyen_thong_bao_release.png` | Xin quyền thông báo `POST_NOTIFICATIONS` ngay lần đầu vào app trên Android 15 |
| `rel_04_trang_chu_release_chutro.png` | Sau khi đăng nhập `chutro` + cho phép quyền: màn Tổng quan (60 phòng / 44 đã thuê / 10 trống / 6 đang sửa; 3 sự cố mới / 4 đang xử lý), badge thông báo = 2; không trắng màn hình |
| `rel_05_thong_bao_release.png` | Màn danh sách thông báo của `chutro` (2 chưa đọc: Lịch xem, Sự cố; Thanh toán đã đọc) |
| `rel_06_phong_release.png` | Danh sách Phòng trên bản release: Phòng 115 đã “Trống” sau bàn giao |
| `rel_08_dialog_anh_phong_release.png` | Dialog ảnh phòng 101 ở tiến trình mới: fallback 1/8 ảnh đại diện + ghi chú backend (xem ghi chú B4/B5) |
| `rel_09_khu_tro_moi_release.png` | Danh sách Khu trọ có khu mới “Khu 555 Quan 7” (Khu vực: Quan 7, biểu giá mặc định) |
| `rel_10_hop_dong_da_cham_dut_release.png` | Danh sách Hợp đồng: Phòng 115 “Đã chấm dứt”, nêu ngày mong kết thúc, lý do, đã bàn giao lúc 22:36 22/12/2026 |
| `rel_11_luu_tru_release.png` | Danh sách Lưu trú: Lê Minh đã duyệt bởi Nguyễn Văn Chủ; Nguyễn Bình đã duyệt bởi Trần Thị Quản Lý |
| `rel_12` … `rel_17` | Đã mô tả ở mục B7/B8/B9 (QUAN_LY badge 1 + thông báo riêng, drawer 6 mục, đóng app không nhận, polling foreground 12,9 giây, bấm notification mở đúng màn Sự cố + giảm badge) |

Ghi chú B11: tài liệu cũ ghi “emulator Pixel 6 – Android 14 API 34” là sai so với thực tế AVD (`ro.build.version.release=15`,
`sdk=35`); đã ghi đúng ở mục đầu và đính chính tài liệu, **không sửa số liệu A15**. Khi cài release lên emulator đã có bản debug
cùng `applicationId`, phải `adb uninstall com.nhom555.rentaladmin` trước rồi `adb install` APK v1.1.0.

## 3. Trạng thái dữ liệu sau kiểm thử (backend local PGlite trong RAM, không phải production)

- `khu_tro`: id 1 `Bình Thạnh`; id 2 `Thủ Đức`; id 3 `Gò Vấp`; **id 4 mới** `Khu 555 Quan 7` (`khu_vuc='Quan 7'`, `dia_chi='1 Duong A'`,
  `phuong_xa='Phuong 1'`, `tien_ich='Wifi, giu e'`), `bieu_gia` mặc định 3800/18000/30000/100000. `bieu_gia` khu 1 `gia_dien` đổi từ
  3800 → **3900** (các mức khác giữ nguyên).
- `anh_phong` phòng 1 (Phòng 101 · Khu trọ 555 Bình Thạnh): 8 dòng id **1, 61, 62, 64, 65, 66, 67, 68**; ảnh đại diện **id 61**;
  `phong.anh_url` trỏ file upload id 61. File ảnh upload nằm ở `backend/uploads/phong/` (gitignored, 14 file, không đổi sau khi
  kiểm tra 403/400).
- `nguoi_luu_tru`: id 5 Lê Minh + id 6 Phạm Lan (nhóm `seed-gia-dinh-002`, phòng 103) `DA_DUYET` bởi user 1, sau đó id 6 `DA_ROI`;
  id 4 Trần Bình (ở ghép phòng 102) `TU_CHOI`, `ly_do_tu_choi='thieu giay to'`, `nguoi_duyet_id=1`; id 1–3 (nhóm `seed-gia-dinh-001`,
  phòng 101) vẫn `DA_DUYET`.
- `lich_xem_phong`: id 3 Lê Châu `DA_XEM`, `nguoi_dan_id=1`, `ghi_chu='Khách đã xem phòng 118 và đồng ý thuê.'` (từng lưu thử 500 ký tự 'a'
  rồi cập nhật lại); id 4 Phạm Dũng `DA_XEM`, `nguoi_dan_id=2`; còn lại id 1, 7 `DA_XAC_NHAN`; id 2, 5, 8 `TU_CHOI`; id 6, 9 `CHO_XAC_NHAN`.
- `hop_dong`: id 45 (phòng 55 = Phòng 115 · Khu trọ 555 Gò Vấp) `DA_CHAM_DUT`, `da_ban_giao=true`, `ngay_mong_ket_thuc=2026-12-22`,
  `ly_do_cham_dut='chuyendibo'`; phòng 55 `TRONG`; id 44 vẫn `HIEU_LUC`; các hợp đồng khác `HIEU_LUC`.
- `thong_bao`: id 1 (user 1, `LICH_XEM`, chưa đọc), id 2 (user 1, `SU_CO`, chưa đọc), id 3 (user 1, `THANH_TOAN`, đã đọc),
  id 4 (user 2, `LUU_TRU`, chưa đọc), id 5, 6, 9 (user 5, `LICH_XEM`/`LUU_TRU`, chưa đọc), id 7, 8 (user 47, `HOP_DONG`, chưa đọc),
  id 10 (user 4, `LUU_TRU`, chưa đọc), **id 11** (user 1, `SU_CO`, tiêu đề `B9 dong app khong nhan`, chưa đọc – fixture test đóng app),
  **id 12** (user 1, `SU_CO`, tiêu đề `B9 polling foreground`, **đã đọc** lúc `2026-12-22T15:54:49.039Z`; fixture test polling foreground).
  Thông báo id 5–10 do các luồng nghiệp vụ thật (xác nhận/đã xem lịch, báo chấm dứt/bàn giao, duyệt/từ chối lưu trú) sinh ra trong backend local.

## 4. Tóm tắt sai lệch / giới hạn đã ghi nhận trung thực

1. **Thiết bị:** emulator Pixel 6 chạy **Android 15 API 35**, không phải “Android 14 API 34” như tài liệu cũ; không có điện thoại thật.
2. **Backend:** B1–B10 chạy trên backend local PGlite (schema/seed repo + fixture SQL), không phải Render production; dữ liệu test
   mất khi tiến trình node dừng.
3. **Ảnh phòng:** backend chưa có API danh sách ảnh → cache RAM theo phiên + fallback `anh_url`; ảnh ở phiên mới chỉ hiện 1/8.
4. **Quyền `QUAN_LY`:** menu ẩn 7 mục (không có UI mở Phòng/Ảnh); kiểm chứng bằng drawer 6 mục + backend `403` cho 3 thao tác ảnh;
   nhánh read-only `laChuTro=false` chỉ được kiểm chứng ở mức mã nguồn.
5. **Bug đã sửa:** đệ quy vô hạn `AnhPhongDialog.datDaiDien` gây `StackOverflowError` → đã sửa và test lại thành công.
6. **B6:** `maxLength=500` khiến nhánh validate >500 ký tự phía app không chạm được qua UI; đã ghi rõ, không dùng ảnh `b6_03`.
7. **B3:** backend `400` không trả `chi_tiet.truong` nên app tô lỗi cả `o_ten` và `o_khu_vuc` (ảnh `b3_07`); đây là hạn chế hiển thị đã ghi nhận.
8. **B10:** test “đến ngày bàn giao” cần fixture SQL `ngay_mong_ket_thuc=CURRENT_DATE` vì backend bắt buộc ngày ≥ hôm nay + 7.
9. **B7/B8/B9:** thông báo là cục bộ (không FCM); đóng app/force-stop không nhận; dùng fixture SQL chèn thông báo id 11, 12 để đo
   thời gian polling và kiểm chứng tách tài khoản.
10. **Bản release** mặc định trỏ Render production; đã đổi địa chỉ API trong app sang `http://10.0.2.2:3000/` để chụp minh chứng với dữ liệu test.
