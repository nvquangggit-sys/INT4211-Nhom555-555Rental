# Báo cáo kiểm thử phần cải tiến App Admin (B1–B11)

- **Người thực hiện:** Trần Phước Vinh (B – 231A290104) – phần App Admin Android (`admin-android/`).
- **Nhánh:** `feat/admin-cai-tien` (tách từ `main` sau `48daf70`).
- **Ngày kiểm thử:** 22/12/2026; **rà soát lại, sửa sạn code, build lại release & test bù B2 ngày 23/12/2026**; **rebase lên `origin/main` e0183c1, test lại theo backend mới & bổ sung minh chứng ngày 24/12/2026**; **bổ sung test B3 trên emulator Android 14 (API 34) AVD `Pixel_6_2` ngày 24/12/2026**; **rà soát/sửa sạn đợt 2, build lại APK release cuối & test lại ngày 24/12/2026 (emulator Android 15 API 35, backend local `main` e0183c1)**.
- **Phạm vi:** B1–B11 theo `PhanCong-CaiTien-555Rental.docx` (Lưu trú, Khu trọ, Ảnh phòng, Lịch xem, Thông báo/polling,
  Hợp đồng báo chấm dứt – bàn giao, build release v1.1.0).
- **Báo cáo cũ:** không sửa `docs/bao-cao-muc-7-kiem-thu-admin.md` và **không sửa số liệu A15**; phần này là báo cáo kiểm thử bổ sung.

## 1. Môi trường kiểm thử thực tế

| Thành phần | Thực tế đã dùng |
|---|---|
| App | `com.nhom555.rentaladmin`, `versionName=1.1.0`, `versionCode=2`, `minSdk 24`, `targetSdk 37` |
| APK release | `admin-android/releases/555Rental-Admin-v1.1.0.apk` – **bản hiện tại 6.125.502 bytes, SHA-256 `3D18659C7B8B5005B9BB068F915E47BAAE882D5736D2CBB685B32911D05DBD13`** (build lại lần 3 ngày 24/12/2026 sau rà soát/sửa sạn đợt 2; các bản trước đã được thay thế: build lại 23/12/2026 6.122.450 bytes, SHA-256 `8A239FAB83E3CA7C37BEA2148770FBA13D1F99E847930E09D83E13FAE9EE198E`; build 22/12/2026 6.121.494 bytes, SHA-256 `A33738C4C37BC6FB73CFED441A4AA7D2E87B39F9DCAF9C25DBDA52B1D6F3A465`), ký bằng keystore Admin hiện có (chứng thư SHA-256 `50a8f12dd72f1d3f111bb4749f78ad89109f8b3bfed1e3fb8a257068c4a98f3c`, giống v1.0.0) |
| Thiết bị | **Emulator AVD `Pixel_6` – Android 15 (API 35)** (`ro.build.version.release=15`, `ro.build.version.sdk=35`, `ro.product.model=sdk_gphone64_x86_64`, image `system-images\android-35\google_apis\x86_64`), 1080×2400 @420 dpi – **không phải điện thoại thật** |
| Thiết bị (bổ sung B3 API 34) | **Emulator AVD `Pixel_6_2` – Android 14 (API 34)** (`ro.build.version.release=14`, `ro.build.version.sdk=34`, `ro.product.model=sdk_gphone64_x86_64`, image `system-images\android-34\google_apis\x86_64`, RAM 2048 MB), 1080×2400 @420 dpi – **không phải điện thoại thật**; dùng cho 8 ảnh `api34_b3_01`–`api34_b3_08` + `log-b3-api34_24_12.txt` |
| Backend | **Backend local PGlite chạy trong RAM** (`pglite-backend.js` đặt ngoài repo; dựng schema + seed từ `backend/schema.sql` + `backend/seed.sql`; đợt 24/12 dùng đúng `backend` main **e0183c1**), app trỏ `http://10.0.2.2:3000/`; có endpoint test `POST /__test/sql` chỉ dùng để chèn/đổi fixture SQL. **Không phải backend production Render**; dữ liệu test mất khi tiến trình node dừng. Gọi read-only production lúc `2026-12-23T17:47:24Z` bị **429/Cloudflare**, không lấy được dữ liệu |
| Tài khoản | `chutro@555rental.vn` / `123456` (user id 1, `CHU_TRO`, Nguyễn Văn Chủ); `quanly@555rental.vn` / `123456` (user id 2, `QUAN_LY`, Trần Thị Quản Lý) |

**Vì sao dùng backend local:** mã nguồn backend trong repo nhánh `main` (A phụ trách, PR #16 đã merge `48daf70`; nền ngày 24/12/2026 là
**e0183c1** sau PR #18 client + PR #19 fix client) **đã có** các route cải tiến (lưu trú, thông báo, lịch xem `DA_XEM`, báo chấm dứt/bàn giao
hợp đồng, `khu_vuc`, 3 thao tác ảnh phòng và **`GET /phong/:id` trả `anh_phong`** – mảng ảnh phòng). Tại thời điểm test 22–23/12/2026 bản
Render production chưa deploy/dữ liệu chưa có; ngày 24/12/2026 gọi read-only tới production bị 429/Cloudflare nên không dùng để kiểm thử trực tiếp.
Bộ test dùng **backend local PGlite chạy trong RAM** dựng đúng schema/seed repo (đợt 24/12 dùng `backend` main e0183c1) để có dữ liệu cải tiến,
chèn fixture SQL và không ảnh hưởng dữ liệu thật. `GET /phong/:id/anh` vẫn không có nhưng app dùng `chiTiet.anh_phong` từ `GET /phong/:id`
nên không còn phụ thuộc cache RAM để hiện đủ ảnh sau khi mở lại app.
Bản release mặc định gọi `https://rental-nhom555-api.onrender.com/`; khi test đã đổi địa chỉ API trong app
sang `http://10.0.2.2:3000/` (ảnh `rel_02_dialog_cai_dat_api.png`).

**Đính chính thiết bị:** tài liệu cũ ghi emulator `Pixel 6` là “Android 14 (API 34)” là **sai** so với thực tế AVD
(`15`/`35`). Đã đính chính trong `docs/minh-chung/README.md` và `docs/minh-chung/cai-tien-admin/README.md`; không thay đổi
bất kỳ số liệu/thống kê A15 nào trong các báo cáo cũ. **Bổ sung 24/12/2026:** ngoài AVD `Pixel_6` (API 35) còn có AVD
`Pixel_6_2` chạy **Android 14 (API 34)** (image `system-images\android-34\google_apis\x86_64`); đã cài APK release v1.1.0
và test B3 trên AVD này – cả hai đều là emulator, không phải điện thoại thật.

**Phân biệt bản build:** ảnh `rel_01`–`rel_06`, `rel_08`–`rel_17` (16 ảnh) chụp trên **APK release v1.1.0 build 22/12/2026**
(đã gỡ bản debug, `adb install` mới, `dumpsys package` xác nhận `versionName=1.1.0`, `versionCode=2`, chữ ký v2); ảnh
`rel_18`–`rel_25` (8 ảnh) chụp trên **APK release v1.1.0 build lại 23/12/2026** (cùng versionName/versionCode/chữ ký, đã gỡ
debug và cài lại, `lastUpdateTime=2026-12-23 00:58:49`). Ảnh `b1_*`, `b2_*`, `b3_*`, `b4_*`, `b6_*`, `b7_*`/`f7_10`,
`b8_*`, `b10_*` chụp trên bản **debug cùng mã nguồn** trong quá trình thao tác (một số ảnh `b2_*`, `b3_07`, `b4_14`, `b4_15`,
`b7_11`, `b10_13` chụp lại ngày 23/12 sau khi sửa). **Bổ sung 24/12/2026:** 7 ảnh `b2_06`–`b2_12` và 32 ảnh `rel_26`–`rel_56` chụp trên
APK release v1.1.0 build lại 23/12 (không rebuild ở đợt rebase); 8 ảnh `api34_b3_01`–`api34_b3_08` chụp trên cùng
APK release v1.1.0 cài ở AVD `Pixel_6_2` (Android 14 API 34); **20 ảnh `rs24_*` chụp trên APK release cuối build lại 24/12/2026
(`3D18659C…DBD13`)**. Tổng cộng **174 ảnh PNG**, **17 tệp log** và `release-info.txt` (kèm `README.md`) tại
[`minh-chung/cai-tien-admin/`](minh-chung/cai-tien-admin/README.md); 174 PNG đều hợp lệ 1080×2400 và 0 cặp trùng SHA-256
(ảnh cũ `b4_13` trùng `b4_12` đã xóa cùng `b4_04` trùng `b4_05`).

## 2. Kết quả kiểm thử theo hạng mục B1–B11

Ký hiệu: ✅ = đạt theo phạm vi đã ghi rõ trong cột kết quả thực tế/minh chứng.

| Mã | Hạng mục / thao tác đã thực hiện | Kết quả thực tế | Minh chứng | Đạt |
|---|---|---|---|---|
| **B1** | Mở **Lưu trú** trên app; kiểm tra bộ lọc khu/trạng thái/hình thức, danh sách nhóm hộ gia đình và ở ghép; mở dialog duyệt nhóm, hộp thoại từ chối, dialog chi tiết nhóm, xác nhận ngừng lưu trú; thao tác bằng `CHU_TRO` | Danh sách hiển thị đúng các nhóm; duyệt cả nhóm `GIA_DINH` (id 5 + 6) chuyển `DA_DUYET`, `nguoi_duyet_id=1`; từ chối `O_GHEP` id 4 bắt buộc lý do, lưu `TU_CHOI` với `ly_do_tu_choi='thieu giay to'`; chi tiết nhóm đủ thành viên; ngừng lưu trú id 6 → `DA_ROI`; các bộ lọc hình thức/trạng thái lọc đúng và đã trả về “Tất cả”. Menu **Lưu trú** hiện cho cả `CHU_TRO` và `QUAN_LY` | `b1_01` … `b1_13`; `rel_11_luu_tru_release.png`; `rel_14_quanly_drawer_release.png` | ✅ |
| **B1/B2** | Kiểm tra thông báo phát sinh từ nghiệp vụ duyệt/từ chối lưu trú; kiểm tra phần quyền `QUAN_LY` trên drawer/menu | Backend local ghi nhận thông báo id 9 (user 5) và id 10 (user 4) khi duyệt/từ chối; `QUAN_LY` thấy mục Lưu trú trên drawer 6 mục; bản release `QUAN_LY` mở màn Ghi chỉ số mặc định và có thông báo riêng của user 2 (id 4), không lẫn thông báo user 1 | `rel_12_quanly_ghi_chi_so_release.png`, `rel_13_quanly_thong_bao_rieng_release.png`, `rel_14_quanly_drawer_release.png`, `f7_10_quanly_drawer.png` | ✅ |
| **B2** | `QUAN_LY` duyệt riêng khai báo ở ghép `O_GHEP` id 4 (Trần Bình, phòng 102); kiểm tra DB và thông báo phía `CHU_TRO` | Trước duyệt: `nguoi_luu_tru` id 4 `CHO_DUYET`, `thong_bao` 0 dòng. `QUAN_LY` (user 2) bấm DUYỆT trên thẻ Trần Bình → xác nhận → id 4 `DA_DUYET`, `nguoi_duyet_id=2`, `duyet_luc=2026-12-22T17:48:19.503Z`; sinh `thong_bao` id 1 cho user 4 (Trần Bình) và id 2 cho user 1 (Nguyễn Văn Chủ), `loai=LUU_TRU`, tiêu đề “Đã duyệt khai báo lưu trú”. Đăng nhập lại `CHU_TRO`: Tổng quan badge `1`; màn Thông báo “1 thông báo chưa đọc”, đúng tiêu đề/nội dung | `b2_01` … `b2_05`; `log-b2_duyet_quanly_thong_bao.txt` | ✅ |
| **B3** | Mở Khu trọ: xem danh sách; sửa khu (ô Khu vực), xóa trống Khu vực để thử validate; mở dialog biểu giá riêng; sửa giá điện khu 1; thêm khu trọ có Khu vực + biểu giá mặc định; thử tên 101 ký tự (chụp lại 23/12 sau sửa) | Ô `ed_khu_vuc` hiện “Bình Thạnh”; validate local báo “Nhập khu vực (ví dụ: Quận 7)”; dialog biểu giá tách riêng chỉ còn 4 ô; sửa giá điện khu 1 3800 → 3900 thành công; tạo khu id 4 `Khu 555 Quan 7` với `khu_vuc='Quan 7'`, `phuong_xa='Phuong 1'`, `dia_chi='1 Duong A'`, `tien_ich='Wifi, giu e'`, biểu giá mặc định 3800/18000/30000/100000. Tên 101 ký tự bị backend `400` “Tên khu trọ tối đa 100 ký tự”; sau khi sửa ngày 23/12 app tô đỏ **chỉ ô `o_ten`** (map theo đầu thông điệp 400 vì backend không trả `chi_tiet.truong`), các ô khác bình thường; dialog Biểu giá không lộ ô tiện ích. **Test lại ngày 24/12/2026 trên Android 14 (API 34)** – AVD `Pixel_6_2`, APK release v1.1.0 không rebuild, backend local `main` e0183c1: danh sách 3 khu kèm Khu vực; `ed_khu_vuc='Bình Thạnh'`; xóa trống Khu vực → lỗi local “Nhập khu vực (ví dụ: Quận 7)” (không gọi backend); dialog Biểu giá chỉ 4 ô 3800/18000/30000/100000; sửa giá điện khu 1 3800 → 3900 (`PATCH /bieu-gia/1` 200 lúc `2026-12-23T18:43:10.146Z`); tên 101 ký tự `A` → `POST /khu-tro` 400 lúc `18:44:39.777Z`, **chỉ ô `o_ten` đỏ** + “Tên khu trọ tối đa 100 ký tự”; sửa tên `Khu 555 Quan 7` (khu vực `Quan Test`, tiện ích `Wifi`) → `POST /khu-tro` 201 lúc `18:45:01.141Z`, khu id 4 `0 phòng`, biểu giá mặc định | `b3_01` … `b3_08` (riêng `b3_07` chụp lại 23/12); `rel_09_khu_tro_moi_release.png`, `rel_20_khu_tro_release_23_12.png`; `log-kiem-tra-lai_23_12.txt`; `api34_b3_01`–`api34_b3_08`, `log-b3-api34_24_12.txt` | ✅ |
| **B4** | Mở dialog ảnh phòng trong Phòng (bằng `CHU_TRO`); quan sát ảnh ban đầu; mở Photo Picker nhiều ảnh (`PickMultipleVisualMedia`), chọn 4 ảnh (3 ảnh thường + 1 GIF); theo dõi tải lần lượt; đặt ảnh đại diện; xác nhận xóa ảnh; tải thêm 5 ảnh còn lại đến đủ 8; thử bấm nút khi đã đủ 8; kiểm tra `QUAN_LY` bằng UI drawer và gọi API 3 thao tác ảnh; kiểm tra lại tải 2 ảnh sau sửa `NenAnh` (23/12) | Photo Picker mở đúng, 3/4 ảnh tải thành công, ảnh GIF thứ 4 bị từ chối “Không hỗ trợ ảnh GIF…”. Đặt đại diện id 61 thành công; xóa ảnh id 63 thành công; tải thêm 5 ảnh còn lại (id 64–68) → phòng 1 đủ **8/8 ảnh** (id 1, 61, 62, 64–68), nút “ĐÃ ĐỦ 8 ẢNH” `enabled=false`, bấm không mở picker. Bằng token `CHU_TRO`, tải ảnh thứ 9 bị `400 {"loi":"Mỗi phòng tối đa 8 ảnh"}`. Bằng token `QUAN_LY`, `POST /phong/1/anh`, `PATCH /phong/1/anh/61/dai-dien`, `DELETE /phong/1/anh/61` đều `403 {"loi":"Không có quyền thực hiện chức năng này"}`; drawer `QUAN_LY` chỉ còn 6 mục (không có Phòng/Ảnh). DB ảnh phòng 1 và thư mục `backend/uploads/phong` (14 file) không đổi sau test 403/400. Kiểm tra lại 23/12 trên dữ liệu fresh seed: tải 2 ảnh (JPG+PNG) vào phòng 101 Bình Thạnh thành công id 61, 62 → dialog `3/8 ảnh` | `b4_01`–`b4_03`, `b4_05`–`b4_15`; `log-b4_b5_api_quyen.txt`; `rel_08_dialog_anh_phong_release.png`; `rel_14_quanly_drawer_release.png`; `rel_22_anh_phong_101_release_23_12.png`; `log-kiem-tra-lai_23_12.txt` | ✅ |
| **B5** | Kiểm tra nén ảnh trước khi tải lên: kích thước cạnh dài, định dạng JPEG, chất lượng, bảo đảm ≤ 5 MB, giữ tỷ lệ và xử lý xoay EXIF | Log trong app ghi: ảnh 1 còn 1600×1200 JPEG 82% (38 KB từ 133 KB); ảnh 2 còn 1200×1600 JPEG 82% (34 KB từ 316 KB); ảnh 3 còn 1067×1600 JPEG 82% (37 KB từ 76 KB) – cạnh dài ≤ 1600 px, giữ đúng tỷ lệ; ảnh GIF bị chặn trước khi nén/tải. Tiến độ/tải lần lượt được chứng minh bằng **log trong dialog** (ảnh chụp trạng thái “đang tải” không kịp trên backend local nên ảnh `b4_04` cũ trùng nội dung `b4_05` đã bị xóa). Kiểm tra lại 23/12 sau sửa `NenAnh`: ảnh 1 nén 1067×1600, 37 KB (gốc 76 KB), JPEG 82%, id 61; ảnh 2 nén 1600×1200, 38 KB (gốc 133 KB), JPEG 82%, id 62; “Hoàn tất: 2/2 ảnh tải lên thành công”. Giới hạn ≤ 5 MB được kiểm tra trong `NenAnh` | `b4_03`, `b4_05`, `b4_06`, `b4_11`–`b4_15`; ảnh `rel_08`; `log-kiem-tra-lai_23_12.txt` | ✅ |
| **B6** | Xem danh sách Lịch xem phòng; mở dialog theo các trạng thái `CHO_XAC_NHAN`, `DA_XAC_NHAN`, `DA_XEM`, `TU_CHOI`; đánh dấu `DA_XEM` bằng `QUAN_LY` (id 4) và `CHU_TRO` (id 3); sửa ghi chú; nhập thử 505 ký tự; gọi API hạ `DA_XEM` về `DA_XAC_NHAN` | Dialog đổi radio theo trạng thái: `CHO_XAC_NHAN` chỉ có xác nhận/từ chối; `DA_XEM` hiện “Người đánh dấu: Trần Thị Quản Lý” / “Nguyễn Văn Chủ”, có nút “GHI CHÚ / CẬP NHẬT”; sửa ghi chú thành công, DB id 3 `DA_XEM`, `nguoi_dan_id=1`, `ghi_chu='Khách đã xem phòng 118 và đồng ý thuê.'`; id 4 `DA_XEM`, `nguoi_dan_id=2`. Ô ghi chú `maxLength=500` nên nhập 505 ký tự 'a' bị cắt còn 500 và lưu được – điều kiện validate `> 500` phía app chỉ là phòng thủ, không chạm được qua UI (đã ghi rõ). API `PATCH /lich-xem-phong/3` hạ về `DA_XAC_NHAN` trả `409 {"loi":"Lịch xem đã ở trạng thái DA_XEM, không thể chuyển lại"}`. `QUAN_LY` thấy mục Lịch xem phòng trên drawer bản release | `b6_01`, `b6_02`, `b6_04` … `b6_11`; `log-b6_api_409.txt`; `rel_14_quanly_drawer_release.png` | ✅ |
| **B7** | Kiểm tra màn `ThongBaoActivity`, chuông + badge trên toolbar, đánh dấu đã đọc / đọc tất cả; bấm thông báo theo từng `loai` để kiểm tra điều hướng; đăng xuất để kiểm tra xóa token/hủy thông báo; kiểm tra lại “ĐỌC TẤT CẢ” sau khi sửa đếm chưa đọc theo server (23/12) | Badge khớp số chưa đọc; mở `ThongBaoActivity` thấy loại, tiêu đề, nội dung, thời gian, trạng thái; bấm thông báo mở đúng màn theo `loai`: Lưu trú → `LuuTruFragment`/Lưu trú, Hợp đồng → Hợp đồng, Thanh toán → Thanh toán, Lịch xem → Lịch xem, Sự cố → Sự cố; đánh dấu đã đọc và “ĐỌC TẤT CẢ” làm giảm/hết badge; hộp thoại đăng xuất xác nhận xóa token và hủy notification của app. **Kiểm tra lại 23/12** (sau B2, `chutro` có 1 chưa đọc là id 2): bấm “ĐỌC TẤT CẢ” → snackbar “Đã đánh dấu đọc tất cả (1 thông báo)”, tiêu đề “Tất cả thông báo đã đọc”, thẻ chuyển “Đã đọc”; DB `thong_bao` id 2 `da_doc=true`, `doc_luc=2026-12-22T17:51:19.522Z`; quay lại Tổng quan hết badge | `b7_01` … `b7_09`, `f7_10`, `b8_09_dialog_dang_xuat.png`; `b7_11_kiem_tra_lai_doc_tat_ca_23_12.png`; `log-kiem-tra-lai_23_12.txt` | ✅ |
| **B8** | Kiểm tra tạo kênh `thong_bao_555` mức HIGH, xin quyền `POST_NOTIFICATIONS`, notification trên shade, bấm notification mở `MainActivity` kèm extras; kiểm tra seed ID theo `userId` khi cài mới/đăng nhập lại | Android 15 hiện hộp thoại xin quyền thông báo ngay lần đầu vào app; thông báo mới loại Sự cố làm badge tăng, notification hiện trên shade, bấm vào mở thẳng màn Sự cố, DB `da_doc=true`. Nhiều thông báo: badge = 4, shade nhiều notification, mở rộng xem nội dung. Cài mới/đăng nhập lại: lần poll đầu seed toàn bộ ID hiện có theo `id_da_biet_<userId>`, không bắn lại thông báo tồn đọng, badge vẫn phản ánh đúng số chưa đọc | `b8_01` … `b8_08` (gồm `b8_08_cai_moi_seed_badge2_khong_ban.png`, `b8_08_mo_lai_seed_khong_ban.png`); `rel_03_xin_quyen_thong_bao_release.png` | ✅ |
| **B9** | **Đóng app:** `am force-stop com.nhom555.rentaladmin` (kiểm tra `pidof` rỗng), chèn fixture SQL thông báo id 11 cho user 1 (`SU_CO`, `B9 dong app khong nhan`, `da_doc=false`), chờ 22 giây rồi kiểm tra `dumpsys notification` và DB; mở lại app. **Foreground:** giữ app mở, chèn id 12 (`B9 polling foreground`) lúc 22:54:14.343, đo thời gian notification xuất hiện, bấm notification; kiểm tra tách thông báo 2 tài khoản | **Đóng app:** sau 22 giây `dumpsys notification` có **0** notification của app, tiêu đề không xuất hiện, DB id 11 vẫn `da_doc=false`; mở lại app badge = 3 (id 1, 2, 11) nhưng **không bắn** notification tồn đọng. **Foreground:** notification id 12 xuất hiện trong `dumpsys` sau **12,9 giây** (≤ 20 giây; chu kỳ `Handler.postDelayed` 15 giây, có cờ chống chồng), shade hiện đúng tiêu đề/nội dung; bấm notification mở màn Sự cố, DB id 12 chuyển `da_doc=true` (`doc_luc 2026-12-22T15:54:49.039Z`), badge toolbar còn 3. **Tách tài khoản:** user 1 thấy id 1, 2, 3, 11, 12; `QUAN_LY` (user 2) chỉ thấy id 4 – danh sách/badge riêng, không lẫn | `log-b9_dong_app_force_stop.txt`; `log-b9_polling_foreground.txt`; `rel_13_quanly_thong_bao_rieng_release.png`; `rel_15_mo_lai_sau_dong_badge3_khong_ban.png`; `rel_16_shade_polling_foreground_release.png`; `rel_17_mo_tu_thongbao_polling_suco_release.png` | ✅ |
| **B10** | Mở Hợp đồng; mở dialog “Báo chấm dứt” cho id 45, thử validate lý do trống, kiểm tra DatePicker min hôm nay + 7; gửi báo chấm dứt; thử các mã lỗi API bằng token; dùng fixture SQL `ngay_mong_ket_thuc=CURRENT_DATE` cho id 45 để kiểm tra nút “Bàn giao phòng” bật; xác nhận bàn giao; kiểm tra bộ lọc trạng thái 6 lựa chọn; kiểm tra lại nhánh “đến ngày bàn giao” sau khi sửa ưu tiên `so_ngay_toi_mong_ket_thuc` (23/12) | Dialog gợi ý ngày tối thiểu 29/12/2026, mặc định hôm nay + 30 = 2027-01-21, DatePicker disable các ngày trước 29/12/2026; lý do trống bị chặn local. Sau khi gửi: id 45 `CHO_CHAM_DUT`, `ngay_mong_ket_thuc=2027-01-21`, `ly_do_cham_dut='chuyendibo'`, nút “BÀN GIAO PHÒNG” `enabled=false`. Sau fixture SQL đổi `ngay_mong_ket_thuc=CURRENT_DATE`: thẻ hiện “đã đến ngày bàn giao”, nút bật; xác nhận → id 45 `DA_CHAM_DUT`, `da_ban_giao=true`, phòng 55 `TRONG`; thẻ hiện badge “Đã chấm dứt” + thông tin bàn giao lúc 22:36 22/12/2026; không còn nút thao tác. Bộ lọc trạng thái có 6 lựa chọn (Tất cả / Hiệu lực / Hết hạn / Đã hủy / Chờ chấm dứt / Đã chấm dứt); lọc “Đã chấm dứt” ra id 45, “Chờ chấm dứt” rỗng đúng. API: bàn giao sớm → `409`; bàn giao `HIEU_LUC` id 44 → `409`; báo chấm dứt lần 2 → `409`; ngày < 7 ngày → `400`; lý do rỗng → `400`; DB id 44 vẫn `HIEU_LUC`. Đã trả bộ lọc về “Tất cả”. **Kiểm tra lại 23/12** trên dữ liệu fresh seed: fixture `id 45` `CHO_CHAM_DUT` + `ngay_mong_ket_thuc=CURRENT_DATE` → thẻ “Mong kết thúc: 22/12/2026 (đã đến ngày bàn giao)”, nút `BÀN GIAO PHÒNG` `enabled=true`; đổi `CURRENT_DATE + 10` → “(còn 10 ngày)”, `enabled=false`; đặt lại `CURRENT_DATE` và bấm bàn giao → id 45 `DA_CHAM_DUT`, `da_ban_giao=true`, `ban_giao_luc=2026-12-22T17:54:45.227Z`, `ban_giao_boi=1`, phòng 55 `TRONG`, sinh `thong_bao` id 3 cho user 47 (`HOP_DONG`, “Đã bàn giao phòng”) | `b10_01` … `b10_12`, `b10_13_kiem_tra_lai_den_ngay_23_12.png`; `log-b10_api_chan.txt`; `log-b10_api_loi.txt`; `log-kiem-tra-lai_23_12.txt`; `rel_10_hop_dong_da_cham_dut_release.png`; `rel_23_hop_dong_release_23_12.png` | ✅ |
| **B11** | Tăng `versionCode=2`, `versionName=1.1.0`; build `assembleRelease`; kiểm tra chữ ký bằng `apksigner verify` + `aapt2 dump badging`; sao chép APK vào `releases/`; gỡ bản debug, cài APK release lên emulator; kiểm tra `dumpsys package`; mở app đăng nhập, cấp quyền thông báo, đổi API local, chụp minh chứng và kiểm thử các màn chính trên bản release; build lại lần 2 sau rà soát sạn code (23/12), cài lại và smoke | Lần 1 (22/12): `BUILD SUCCESSFUL`; APK `555Rental-Admin-v1.1.0.apk` 6.121.494 bytes, SHA-256 `A33738C4…A465`; chữ ký v2 hợp lệ, chứng thư `CN=Nhom 555, OU=INT4211, O=VHU, L=TP.HCM, C=VN`, SHA-256 `50a8f1…8f3c` trùng v1.0.0; `aapt2` badging `versionCode=2 versionName=1.1.0`; `dumpsys package` `lastUpdateTime=2026-12-22 22:46:56`; chụp `rel_01`–`rel_06`, `rel_08`–`rel_17` (16 ảnh). **Lần 2 (23/12, sau sửa sạn):** build lại debug + release `BUILD SUCCESSFUL`; APK hiện tại 6.122.450 bytes, SHA-256 `8A239FAB…198E`, cùng `versionCode=2`, `versionName=1.1.0`, cùng chứng thư ký `50a8f1…8f3c` (v2 true); gỡ debug + cài lại release, `dumpsys package` `lastUpdateTime=2026-12-23 00:58:49`, `firstInstallTime=2026-12-23 00:58:49`; smoke trên release: đăng nhập, Tổng quan 60/45/9/6, Khu trọ 3 khu, Phòng lọc `101`, Ảnh phòng 101 `1/8 ảnh`, Hợp đồng, Lưu trú, Thông báo rỗng – không trắng màn hình, `adb logcat -d -b crash` không có `FATAL EXCEPTION`; chụp `rel_18`–`rel_25` (8 ảnh). **Lần 3 (24/12, rà soát sạn đợt 2 + sửa layout, sau test lại rebase/API 34):** build lại release `BUILD SUCCESSFUL in 7s`; các bản trong đợt: trung gian 1 `6.125.110` bytes / `0A1955F1…`, trung gian 2 thêm `txt_loi` `6.125.482` bytes / `3DA0C962…F545906` (không dùng), **bản cuối thêm `AnhPhongDialog.dong()` + `PhongFragment.onDestroyView()`: 6.125.502 bytes, SHA-256 `3D18659C…DBD13`**, cùng `versionCode=2`, `versionName=1.1.0`, chữ ký v2 hợp lệ, chứng thư `50a8f1…8f3c`; cài đè emulator, `dumpsys package` `lastUpdateTime=2026-12-24 02:38:18`; test lại toàn bộ trên APK cuối: B2 upload 2 ảnh (`POST /phong/1/anh -> 201` lúc `19:39:43.201Z`/`.449Z`, id 61, 62) + hủy upload giữa chừng (activity bị hủy khi đổi dark theme, 1 ảnh lọt lưới id 61, 4 ảnh sau bị hủy, không crash), Hóa đơn `txt_loi`, Hợp đồng 400 sức chứa + tạo id 46, Phòng 400 số phòng, Khu trọ 81 ký tự, Lịch xem/Lưu trú/Báo chấm dứt 501 ký tự; chụp **20 ảnh `rs24_*`**, `adb logcat -d -b crash` 0 dòng | `release-info.txt` (ghi cả 3 bản build + 2 bản trung gian); `rel_01`–`rel_06`, `rel_08`–`rel_17` (bản 22/12); `rel_18`–`rel_25` (bản 23/12); `rs24_*` (bản cuối 24/12); `log-kiem-tra-lai_23_12.txt`; `log-kiem-tra-lai-dot2_24_12.txt`; `log-b2_huy_upload_24_12.txt` | ✅ |

## 2b. Test lại ngày 24/12/2026 sau rebase lên `origin/main` e0183c1 (APK release v1.1.0 giữ nguyên không rebuild)

- **B2 – ảnh phòng theo `anh_phong`:** `GET /phong/1` trả `anh_phong`; phòng 101 từ 1 ảnh seed tải thêm 7 ảnh JPEG (id 61–67) → `8/8 ảnh`,
  nút `ĐÃ ĐỦ 8 ẢNH`; force-stop rồi mở lại (cache RAM mất) vẫn hiện đủ `8/8 ảnh` từ server, backend chỉ nhận `GET /phong/1` 200
  (`b2_06`–`b2_12`, `log-b2_8_anh_api_va_sau_khoi_dong_24_12.txt`).
- **B2 – `QUAN_LY` duyệt lưu trú:** `QUAN_LY` duyệt `O_GHEP` id 4 Trần Bình → `DA_DUYET`, `nguoi_duyet_id=2`, `duyet_luc=2026-12-23 18:00:55`;
  sinh `thong_bao` id 3 (user 4) + id 4 (user 1); `CHU_TRO` đăng nhập lại thấy badge 1 + thông báo “Đã duyệt khai báo lưu trú”
  (`rel_49`–`rel_52`). Token `QUAN_LY` gọi 3 thao tác ảnh phòng đều `403`; DB phòng 1 vẫn 1 ảnh, `uploads/phong` 23 → 23 file
  (`log-quanly-403-anh_24_12.txt`).
- **B7 – Khu trọ/Lịch xem/Lưu trú/polling:** Khu trọ hiện “Khu vực: Bình Thạnh”, dialog sửa có `ed_khu_vuc` (`rel_26`, `rel_27`);
  Lê Châu `CHO_XAC_NHAN` → `DA_XAC_NHAN`, Nguyễn An (id 1) → `DA_XEM` + ghi chú + `nguoi_dan_id=1` (`rel_28`–`rel_30`); duyệt Trần Bình
  → `DA_DUYET`, ngừng → `DA_ROI`, từ chối cả nhóm `GIA_DINH` Lê Minh + Phạm Lan kèm lý do → cả 2 `TU_CHOI` (`rel_31`–`rel_35`);
  chèn `thong_bao` id 5 lúc `17:53:48.909Z` → notification sau 8,1 giây, badge 1, “ĐỌC TẤT CẢ” → `PATCH /thong-bao/doc-tat-ca` 200,
  DB `da_doc=true`, badge 0 (`rel_36`–`rel_41`, `log-b7_polling_thong_bao_24_12.txt`).
- **B10 – hợp đồng chấm dứt/bàn giao:** id 45 `HIEU_LUC` → báo chấm dứt (mặc định `2027-01-23`, lý do `Chuyen cong tac tinh khac.`)
  → `CHO_CHAM_DUT`; fixture SQL `ngay_mong_ket_thuc=CURRENT_DATE` → “(đã đến ngày bàn giao)”, nút bật → xác nhận → `DA_CHAM_DUT`,
  `da_ban_giao=true`, `ban_giao_boi=1`, `ban_giao_luc=2026-12-23 17:59:00`, phòng 55 `TRONG`, sinh `thong_bao` id 1, 2 (user 47),
  Tổng quan 60/44/10 (`rel_42`–`rel_46`).
- **B6 – 401 upload cô lập:** backend local bật middleware test `FORCE_401_UPLOAD=1` (cùng `JWT_SECRET`, chỉ `POST /phong/:id/anh` trả 401
  sau 1,5 giây): app hiện `Đang tải ảnh…`, nén `Ảnh 1: 800×600 px, 18 KB (gốc 27 KB), JPEG 82%`, backend ghi `POST /phong/1/anh -> 401`
  (lần 1 1508 ms, lần 2 1514 ms); app không hiện kết quả thành công, xóa phiên và về `LoginActivity` (focus/topResumedActivity=LoginActivity,
  logcat `Displayed ... LoginActivity +238ms`, Toast hết phiên); DB phòng 1 vẫn 1 ảnh id 1 (`rel_53`–`rel_56`, `log-b6_401_upload_24_12.txt`).
- **B3 – test bổ sung trên Android 14 (API 34):** AVD `Pixel_6_2` (`release=14`, `sdk=34`, image `system-images\android-34\google_apis\x86_64`,
  1080×2400 @420 dpi, **không phải điện thoại thật**), cài **APK release v1.1.0** (không rebuild, `versionCode=2`, `versionName=1.1.0`,
  `firstInstallTime=lastUpdateTime=2026-12-24 01:39:37`), backend local `main` e0183c1 khởi động lại fresh seed lúc `2026-12-23T18:38:28.881Z`
  (`FORCE_401_UPLOAD=false`), đổi API trong app sang `http://10.0.2.2:3000/`, đăng nhập `chutro`, cấp quyền thông báo, Tổng quan 60/45/9/6.
  Khu trọ hiện 3 khu seed kèm `Khu vực: Bình Thạnh/Thủ Đức/Gò Vấp` (`api34_b3_01`); dialog Sửa khu 1 có `ed_khu_vuc='Bình Thạnh'` 10/80,
  không lộ khối biểu giá (`api34_b3_02`); xóa trống Khu vực bấm LƯU → lỗi local “Nhập khu vực (ví dụ: Quận 7)”, 0/80, không có request
  PATCH /khu-tro (`api34_b3_03`); dialog Biểu giá chỉ 4 ô 3800/18000/30000/100000 (`api34_b3_04`); sửa giá điện 3800 → 3900 →
  `PATCH /bieu-gia/1 -> 200` lúc `18:43:10.146Z`, snackbar “Đã cập nhật biểu giá”, DB `bieu_gia` id 1 `gia_dien=3900` (`api34_b3_05`);
  dialog Thêm khu trọ có `ed_khu_vuc`, `ed_tien_ich`, giá mặc định (`api34_b3_06`); tên 101 ký tự `A`, địa chỉ `123 Duong Test`,
  phường/xã `Phuong Test`, khu vực `Quan Test`, tiện ích `Wifi` → `POST /khu-tro -> 400` lúc `18:44:39.777Z`, **chỉ ô `o_ten` viền đỏ + lỗi**
  “Tên khu trọ tối đa 100 ký tự”, các ô khác bình thường, không tạo bản ghi (`api34_b3_07`); sửa tên thành `Khu 555 Quan 7` →
  `POST /khu-tro -> 201` lúc `18:45:01.141Z`, `GET /khu-tro -> 200`, danh sách có khu id 4 `0 phòng`, `Khu vực: Quan Test`, `Wifi`,
  biểu giá 3800/18000/30000/100000 (`api34_b3_08`). `adb logcat -d -b crash` không có `FATAL EXCEPTION` (`log-b3-api34_24_12.txt`).
- **B11 – APK:** đầu ngày 24/12 file `admin-android/releases/555Rental-Admin-v1.1.0.apk` giữ nguyên (6.122.450 bytes,
  SHA-256 `8A239FAB83E3CA7C37BEA2148770FBA13D1F99E847930E09D83E13FAE9EE198E`), không rebuild; mở app/đăng nhập các màn không trắng màn hình.
  **Cuối ngày 24/12/2026 (đợt rà soát sạn lần 2):** build lại lần 3, bản hiện tại **6.125.502 bytes, SHA-256
  `3D18659C7B8B5005B9BB068F915E47BAAE882D5736D2CBB685B32911D05DBD13`**, cài đè emulator (`lastUpdateTime=2026-12-24 02:38:18`),
  test lại toàn bộ – xem mục 2c bên dưới.
- **Giới hạn 24/12:** production Render read-only bị `429`/Cloudflare (`log-b2_production_429_24_12.txt`) – không có kết quả trực tiếp trên production,
  không tạo dữ liệu production; **chưa quay video demo B5** (đề nghị nhóm chốt có cần video hay không). Chi tiết: `log-kiem-tra-lai_24_12.txt`,
  `log-b3-api34_24_12.txt`.

## 2c. Rà soát sạn đợt 2, build lại APK release cuối & test lại ngày 24/12/2026 (emulator AVD `Pixel_6` – Android 15 API 35, backend local `main` e0183c1)

- **Sạn code/layout đã sửa (15 file trong `admin-android/app/src/main/` + APK release):**
  - `AnhPhongDialog`: thêm `dong()` gọi `huyTaiLen()` + `dismiss()` an toàn (bắt `IllegalArgumentException` nếu cửa sổ đã bị gỡ); cờ `daDong`, bắt
    `RejectedExecutionException`, callback `khiThayDoi` chỉ cập nhật khi dialog còn hiệu lực (`huyTaiLen` hủy vòng lặp upload).
  - `PhongFragment`: thêm `onDestroyView()` gọi `anhDialog.dong(); anhDialog = null;`; snapshot danh sách khu cho dialog; guard spinner; map lỗi `400`
    đúng trường (`ganLoiPhong`) + fallback inline, clear lỗi trước khi submit.
  - `HopDongFragment`: phân biệt đang tải/đã tải/lỗi với rỗng thật cho danh sách phòng trống & người thuê; snapshot danh sách; guard spinner; map lỗi `400`
    3 trường (`ganLoiHopDong`) + fallback inline; dialog báo chấm dứt map lỗi theo 3 tham số; kiểm tra biên danh sách khi tải hợp đồng.
  - `KhuTroFragment`: `bieuGia` clear lỗi, map lỗi (`ganLoiBieuGia`) + fallback inline; dialog thêm/sửa map lỗi `400` theo trường + fallback inline.
  - `HoaDonFragment`: dialog phát hành clear lỗi + guard spinner; `ganLoiPhatHanh` map lỗi tháng vào `o_thang`, còn lại hiện inline `txt_loi` (thay snackbar
    phía sau dialog); lỗi chọn khu/mất kết nối cũng hiện `txt_loi`.
  - `LichXemFragment`: `ganLoiGhiChu` map `400` vào `o_ghi_chu`, còn lại hiện `txt_loi` (giữ nguyên nhánh `409`).
  - `LuuTruFragment`: `ganLoiLyDo` map `400` vào `o_ly_do`, còn lại hiện `txt_loi` (giữ refresh `409`/`403`).
  - `AnhPhongCache`: cập nhật comment (backend e0183c1 đã trả `anh_phong`; cache chỉ dự phòng theo phiên).
  - Layout: **bỏ `android:maxLength`** ở `dialog_cham_dut.xml`, `dialog_tu_choi_luu_tru.xml`, `dialog_cap_nhat_lich_xem.xml` (vẫn giữ `counterMaxLength=500`)
    và bỏ `android:maxLength="80"` ở `dialog_khu_tro.xml` (`ed_khu_vuc`, vẫn giữ `counterMaxLength=80`); **thêm `TextView id=txt_loi`** (màu `@color/danger`,
    13sp, `visibility=gone`, `marginTop=8dp`) vào `dialog_hop_dong.xml`, `dialog_phong.xml`, `dialog_phat_hanh.xml`, `dialog_khu_tro.xml`.
  - Kết quả: các nhánh validate local >500 ký tự (>80 với Khu vực) nay chạm được qua UI; lỗi `400` không map được trường hiện inline trong dialog.
- **Build lại & cài đặt:** bản cuối `admin-android/releases/555Rental-Admin-v1.1.0.apk` – **6.125.502 bytes, SHA-256
  `3D18659C7B8B5005B9BB068F915E47BAAE882D5736D2CBB685B32911D05DBD13`**, `BUILD SUCCESSFUL in 7s`, `versionCode=2`, `versionName=1.1.0`, chữ ký v2 hợp lệ,
  chứng thư `50a8f1…8f3c`; cài đè emulator, `dumpsys package` `lastUpdateTime=2026-12-24 02:38:18`. Lịch sử build trong đợt: trung gian 1 `6.125.110` bytes /
  `0A1955F1…`; trung gian 2 thêm `txt_loi` `6.125.482` bytes / `3DA0C962…F545906` (đều không dùng làm minh chứng); bản cuối thêm `AnhPhongDialog.dong()` +
  `PhongFragment.onDestroyView()`.
- **B2 – upload bình thường 2 ảnh (backend PID 14212, fresh seed `19:33:25Z`):** dialog `1/8 ảnh`, `THÊM ẢNH (7)` → Photo Picker chọn `ANH 1` + `ANH 2`
  (`Add (2)`) → app nén 800×600 JPEG 82% → `POST /phong/1/anh -> 201` lúc `2026-12-23T19:39:43.201Z` (20ms) & `19:39:43.449Z` (15ms), DB thêm id 61, 62;
  dialog “Đã tải lên 2/2 ảnh.” + “Hoàn tất: 2/2 ảnh tải lên thành công”, nền `3/8 ảnh`, `THÊM ẢNH (5)` (`rs24_b2_dialog_anh_truoc_upload.png`,
  `rs24_b2_photo_picker_mo.png`, `rs24_b2_photo_picker_da_chon_2_anh.png`, `rs24_b2_ket_qua_tai_2_anh.png`). Ảnh chụp “đang tải” sau ~500ms bị loại vì backend
  local đã hoàn tất (không copy vào thư mục minh chứng).
- **B2 – hủy upload giữa chừng (backend PID 25400, wrapper local `UPLOAD_DELAY_MS=2000`):** fresh seed `19:43:22Z`; chọn 5 ảnh `ANH 1`..`ANH 5`, `Add (5)`
  lúc `02:44:09.715`; lúc `02:44:10.466` chạy `adb shell cmd uimode night yes` → Activity bị hủy/tạo lại (`GET /khu-tro` lúc `19:44:10.699Z`,
  `GET /phong?...q=101` lúc `19:44:10.830Z/10.873Z`); wrapper chuyển tiếp 1 POST lúc `19:44:12.034Z` → chỉ ảnh đầu ghi `anh_phong id=61`
  (`la_dai_dien=false`, `thu_tu=2`), **4 ảnh sau bị hủy** (không gửi); sau 6s UI về danh sách Phòng, chờ >10s DB phòng 1 vẫn đúng 2/8 ảnh (id 1 + 61);
  mở lại dialog `2/8 ảnh`, `THÊM ẢNH (6)`, không còn “Đang xử lý” (`rs24_b2_chon_5_anh_truoc_khi_doi_cau_hinh.png`,
  `rs24_b2_sau_khi_doi_ui_mode_huy_upload.png`, `rs24_b2_sau_khi_huy_mo_lai_dialog_2_anh.png`). `adb logcat -d -b crash` 0 dòng; main buffer không
  `FATAL EXCEPTION`/`WindowLeaked`/`RejectedExecutionException`. Ghi rõ: **1 ảnh đầu lọt lưới (id 61)**; độ trễ 2 giây chỉ trong wrapper local, không sửa backend;
  test phụ `always_finish_activities=1` bị loại. Chi tiết `log-b2_huy_upload_24_12.txt`.
- **Hóa đơn – lỗi 400 inline `txt_loi`:** xóa tạm `bieu_gia` khu 1 (`19:46:02.054Z`), PHÁT HÀNH → `POST /hoa-don/phat-hanh?thang=2026-12&khuTro=1 -> 400`
  lúc `19:46:07.689Z`; lỗi hiện đỏ trong dialog tại `txt_loi`: “Khu trọ chưa có biểu giá, không thể phát hành hóa đơn”
  (`rs24_b3_hoadon_phathanh_loi_txt_loi.png`); khôi phục `bieu_gia` khu 1 (3800/18000/30000/100000) lúc `19:46:11.635Z`.
- **Hợp đồng – dialog mới, map lỗi sức chứa, tạo thành công:** dialog đầy đủ trường (`rs24_b10_hopdong_dialog_moi.png`); fixture `suc_chua=1` phòng 16
  (`19:47:46.546Z`), nhập `so_nguoi=2`, TẠO → `POST /hop-dong -> 400` lúc `19:47:52.635Z`, lỗi “Số người ở vượt sức chứa (tối đa 1)” đúng `ed_so_nguoi`
  (`rs24_b10_hopdong_loi_suc_chua.png`); khôi phục `suc_chua=2` (`19:48:02.215Z`), nhập `so_nguoi=1`, TẠO → `POST /hop-dong -> 201` lúc `19:48:08.251Z`,
  `hop_dong id=46` (`phong_id=16`, `nguoi_thue_id=10` Bùi Hùng, `HIEU_LUC`, `so_nguoi=1`, `tien_coc=0`), danh sách hiện thẻ Phòng 116 “Hiệu lực”, phòng 16
  `DA_THUE` (`rs24_b10_hopdong_tao_thanh_cong.png`).
- **Phòng – map lỗi 400 số phòng >10 ký tự:** `so_phong="PHONG101-DAI"`, diện tích 20, sức chứa 2, giá 3000000, Trống → LƯU → `POST /phong -> 400`
  lúc `19:48:45.085Z` (bấm lại `19:48:51.339Z` → 400); lỗi “Số phòng tối đa 10 ký tự” đúng `ed_so_phong` (`rs24_b6_phong_loi_so_phong.png`); không tạo phòng (DB 60).
- **Khu trọ – 81 ký tự (đã bỏ `maxLength`):** nhập đủ trường + `ed_khu_vuc` = `A`×81 → bộ đếm `81/80` (`rs24_b3_khu_vuc_81_truoc_luu.png`); LƯU → lỗi local
  “Khu vực tối đa 80 ký tự” đúng ô `ed_khu_vuc`, không gọi backend (`rs24_b3_khu_vuc_81_loi.png`); DB `khu_tro` vẫn 3.
- **Lịch xem / Lưu trú / Báo chấm dứt – validate 501 ký tự (đã bỏ `maxLength`):** Lịch xem Lê Châu (Phòng 118, Chờ xác nhận), `ed_ghi_chu` = `B`×500+`C` →
  `501/500`, LƯU → “Ghi chú tối đa 500 ký tự” đúng `o_ghi_chu`, không gọi backend (`rs24_b7_lichxem_501_truoc_luu.png`, `rs24_b7_lichxem_501_loi.png`);
  Lưu trú Phạm Lan (Phòng 103, Chờ duyệt), `ed_ly_do` = `D`×500+`E` → `501/500`, TỪ CHỐI → “Lý do tối đa 500 ký tự” đúng `o_ly_do`, không gọi backend
  (`rs24_b1_luutru_501_truoc_luu.png`, `rs24_b1_luutru_501_loi.png`); Báo chấm dứt Phòng 116 (Hiệu lực), `ed_ly_do` = `F`×500+`G` → `501/500`,
  GỬI BÁO CHẤM DỨT → “Lý do tối đa 500 ký tự” đúng `o_ly_do`, không gọi backend (`rs24_b10_chamdut_501_truoc_luu.png`, `rs24_b10_chamdut_501_loi.png`).
- **DB cuối phiên (backend PID 25400, RAM):** `anh_phong` phòng 1 = id 1 (seed, đại diện) + id 61 (2/8); `phong` 60 dòng, id 16 `suc_chua=2`, `DA_THUE`;
  `khu_tro` 3 dòng; `bieu_gia` khu 1 id 1 = 3800/18000/30000/100000; `hop_dong` id 45 `HIEU_LUC` (seed) + id 46 (`phong_id=16`, `nguoi_thue_id=10`,
  `HIEU_LUC`, `so_nguoi=1`, `tien_coc=0`); `lich_xem_phong` 9 dòng; `nguoi_luu_tru` id 4, 5, 6 vẫn `CHO_DUYET` (`log-kiem-tra-lai-dot2_24_12.txt`).
- **Giới hạn:** production Render 429/Cloudflare lúc `2026-12-23T17:47:24Z` (không smoke production trực tiếp); chưa quay video B5; thông báo cục bộ (không FCM);
  backend `400` không trả `chi_tiet.truong` (app map theo `truong` nếu có + đầu thông điệp); `QUAN_LY` không có UI mở Phòng/Ảnh; dùng fixture SQL; test hủy upload
  B2 dùng wrapper local trễ 2 giây và **1 ảnh đầu lọt lưới (id 61)**.

## 3. Kiểm chứng API và dữ liệu sau test (backend local PGlite)

Các log đầy đủ nằm trong [`minh-chung/cai-tien-admin/`](minh-chung/cai-tien-admin/README.md):

| Tệp log | Nội dung chính |
|---|---|
| [`log-b2_duyet_quanly_thong_bao.txt`](minh-chung/cai-tien-admin/log-b2_duyet_quanly_thong_bao.txt) | 23/12: `QUAN_LY` (user 2) duyệt riêng `O_GHEP` id 4 Trần Bình (phòng 102) → `DA_DUYET`, `nguoi_duyet_id=2`, `duyet_luc=2026-12-22T17:48:19.503Z`; sinh `thong_bao` id 1 (user 4) + id 2 (user 1) loại `LUU_TRU`; `CHU_TRO` thấy badge 1, mở Thông báo “1 thông báo chưa đọc” đúng tiêu đề/nội dung |
| [`log-kiem-tra-lai_23_12.txt`](minh-chung/cai-tien-admin/log-kiem-tra-lai_23_12.txt) | 23/12: build lại debug + release v1.1.0 (hash/size mới, chữ ký), cài lại release + smoke `rel_18`–`rel_25`; kiểm tra lại B3 (400 chỉ ô `o_ten` đỏ, dialog biểu giá chỉ 4 ô giá), B4/B5 (2 ảnh id 61, 62), B7 (`ĐỌC TẤT CẢ` id 2 `da_doc=true`), B10 (id 45 `DA_CHAM_DUT`, phòng 55 `TRONG`, `thong_bao` id 3 user 47); ghi rõ 401 upload chưa test cô lập |
| [`log-b4_b5_api_quyen.txt`](minh-chung/cai-tien-admin/log-b4_b5_api_quyen.txt) | Token `QUAN_LY`: `POST /phong/1/anh`, `PATCH /phong/1/anh/61/dai-dien`, `DELETE /phong/1/anh/61` đều `403`; token `CHU_TRO` tải ảnh thứ 9 khi đã đủ 8 ảnh → `400` “Mỗi phòng tối đa 8 ảnh”; sau test DB vẫn 8 ảnh phòng 1 (id 1, 61, 62, 64–68, đại diện id 61), `backend/uploads/phong` vẫn 14 file trước/sau |
| [`log-b6_api_409.txt`](minh-chung/cai-tien-admin/log-b6_api_409.txt) | `PATCH /lich-xem-phong/3` hạ `DA_XEM` → `DA_XAC_NHAN` trả `409` “Lịch xem đã ở trạng thái DA_XEM, không thể chuyển lại” |
| [`log-b10_api_chan.txt`](minh-chung/cai-tien-admin/log-b10_api_chan.txt) | Bàn giao sớm khi chưa đến ngày → `409` “Chưa đến ngày mong kết thúc (2027-01-21), chưa thể bàn giao”; bàn giao hợp đồng `HIEU_LUC` id 44 → `409` “Chỉ hợp đồng đang chờ chấm dứt mới được bàn giao”; báo chấm dứt lần 2 → `409` “Hợp đồng đã được báo chấm dứt trước đó” |
| [`log-b10_api_loi.txt`](minh-chung/cai-tien-admin/log-b10_api_loi.txt) | Trên id 44: ngày mong kết thúc < 7 ngày → `400` “Ngày mong kết thúc phải cách hôm nay ít nhất 7 ngày”; lý do rỗng → `400` “Lý do chấm dứt không được để trống”; bàn giao khi `HIEU_LUC` → `409`; DB id 44 vẫn `HIEU_LUC` |
| [`log-b9_dong_app_force_stop.txt`](minh-chung/cai-tien-admin/log-b9_dong_app_force_stop.txt) | Sau `am force-stop`, `pidof` rỗng; chèn thông báo id 11 cho user 1; chờ 22 giây → `dumpsys notification` 0 notification app, tiêu đề không xuất hiện, DB id 11 vẫn `da_doc=false` (đúng phạm vi polling foreground, không phải push/FCM) |
| [`log-b9_polling_foreground.txt`](minh-chung/cai-tien-admin/log-b9_polling_foreground.txt) | App foreground, chèn thông báo id 12 lúc 22:54:14.343 → notification xuất hiện sau **12,9 giây**; bấm notification mở màn Sự cố, DB id 12 `da_doc=true` lúc 22:54:49.039, badge toolbar còn 3 |
| [`log-b2_8_anh_api_va_sau_khoi_dong_24_12.txt`](minh-chung/cai-tien-admin/log-b2_8_anh_api_va_sau_khoi_dong_24_12.txt) | 24/12: backend local `main` e0183c1, `GET /phong/1` trả `anh_phong` 8 phần tử (id 1 + 61–67); tải thêm 7 ảnh → `8/8 ảnh`; force-stop/mở lại vẫn đủ 8 ảnh từ server, backend chỉ nhận `GET /phong/1` |
| [`log-b2_production_429_24_12.txt`](minh-chung/cai-tien-admin/log-b2_production_429_24_12.txt) | 24/12: smoke read-only production Render lúc `17:47:24Z` – `/health`, `/phong/1`, `/khu-vuc` đều `429`/Cloudflare; không tạo dữ liệu production |
| [`log-b7_polling_thong_bao_24_12.txt`](minh-chung/cai-tien-admin/log-b7_polling_thong_bao_24_12.txt) | 24/12: chèn `thong_bao` id 5 lúc `17:53:48.909Z` → notification sau 8,1 giây, badge 1; “ĐỌC TẤT CẢ” → `PATCH /thong-bao/doc-tat-ca` 200 lúc `17:56:28.200Z`, DB `da_doc=true`, `doc_luc=2026-12-23 17:56:28`, badge 0 |
| [`log-quanly-403-anh_24_12.txt`](minh-chung/cai-tien-admin/log-quanly-403-anh_24_12.txt) | 24/12: token `QUAN_LY` gọi `POST /phong/1/anh`, `PATCH /phong/1/anh/1/dai-dien`, `DELETE /phong/1/anh/1` đều `403`; DB phòng 1 vẫn 1 ảnh id 1; `backend/uploads/phong` 23 → 23 file |
| [`log-b6_401_upload_24_12.txt`](minh-chung/cai-tien-admin/log-b6_401_upload_24_12.txt) | 24/12: test cô lập `FORCE_401_UPLOAD=1` – nén 800×600 18 KB JPEG 82%, `POST /phong/1/anh -> 401` (1508 ms, 1514 ms), app không hiện kết quả upload và về `LoginActivity`; DB phòng 1 vẫn 1 ảnh |
| [`log-kiem-tra-lai_24_12.txt`](minh-chung/cai-tien-admin/log-kiem-tra-lai_24_12.txt) | 24/12: tổng hợp toàn bộ test lại sau rebase (B2 ảnh phòng, B7 Khu trọ/Lịch xem/Lưu trú/polling, B10 hợp đồng, `QUAN_LY`, B6 401; ghi chú ở thời điểm chưa có AVD API 34, chưa quay video B5, production 429) |
| [`log-b3-api34_24_12.txt`](minh-chung/cai-tien-admin/log-b3-api34_24_12.txt) | 24/12: test B3 trên AVD `Pixel_6_2` Android 14 API 34, APK release v1.1.0 không rebuild, backend local `main` e0183c1: `PATCH /bieu-gia/1 -> 200` (3800→3900 lúc `18:43:10.146Z`), `POST /khu-tro -> 400` tên 101 ký tự lúc `18:44:39.777Z` (chỉ `o_ten` đỏ), `POST /khu-tro -> 201` lúc `18:45:01.141Z` (khu id 4 `Khu 555 Quan 7`, `khu_vuc='Quan Test'`); DB sau test (`khu_tro` 4 dòng, `bieu_gia` id 1 `gia_dien=3900`); không `FATAL EXCEPTION` |
| [`release-info.txt`](minh-chung/cai-tien-admin/release-info.txt) | Thông tin emulator (`release=15`, `sdk=35`, 1080×2400 @420 dpi), SHA-256 2 APK, chứng thư `apksigner`, badging `aapt2`, `dumpsys package` bản release đã cài – ghi cả bản 22/12 (`6.121.494`, `A33738C4…`), bản 23/12 (`6.122.450`, `8A239FAB…`, `lastUpdateTime=2026-12-23 00:58:49`) và **bản hiện tại build lại 24/12/2026 (`6.125.502`, `3D18659C…DBD13`, `lastUpdateTime=2026-12-24 02:38:18`, kèm 2 bản trung gian không dùng `6.125.110`/`0A1955F1…`, `6.125.482`/`3DA0C962…`)** |
| [`log-kiem-tra-lai-dot2_24_12.txt`](minh-chung/cai-tien-admin/log-kiem-tra-lai-dot2_24_12.txt) | 24/12 (đợt 2): tổng hợp sạn đã sửa (15 file code/layout), lịch sử 3 lần build 24/12 (cuối `6.125.502` bytes / `3D18659C…DBD13`), test B2 upload 2 ảnh + hủy upload (1 ảnh lọt lưới id 61, 4 ảnh bị hủy), Hóa đơn `txt_loi`, Hợp đồng 400 sức chứa + tạo id 46, Phòng 400 số phòng, Khu trọ 81 ký tự, Lịch xem/Lưu trú/Báo chấm dứt 501 ký tự, DB cuối phiên, giới hạn |
| [`log-b2_huy_upload_24_12.txt`](minh-chung/cai-tien-admin/log-b2_huy_upload_24_12.txt) | 24/12 (APK cuối): B2 upload bình thường 2 ảnh (backend PID 14212: `POST /phong/1/anh -> 201` lúc `19:39:43.201Z`/`.449Z`, id 61, 62, “Đã tải lên 2/2 ảnh.”) và hủy upload 5 ảnh giữa chừng (backend PID 25400, wrapper trễ 2000ms: Add `02:44:09.715`, `cmd uimode night yes` `02:44:10.466`, wrapper chuyển tiếp 1 POST lúc `19:44:12.034Z` ghi id 61, 4 ảnh sau bị hủy, DB 2/8 ảnh, dialog mở lại `2/8 ảnh`/`THÊM ẢNH (6)`, không crash) |

**Trạng thái dữ liệu test (chỉ trong RAM backend local, không phải production):**

- `khu_tro`: thêm id 4 `Khu 555 Quan 7` (`khu_vuc='Quan 7'`, `dia_chi='1 Duong A'`, `phuong_xa='Phuong 1'`,
  `tien_ich='Wifi, giu e'`); `bieu_gia` khu 1 đổi `gia_dien` 3800 → 3900.
- `anh_phong` phòng 1: 8 dòng id `1, 61, 62, 64, 65, 66, 67, 68`, đại diện id 61.
- `nguoi_luu_tru`: id 5 + 6 `DA_DUYET` (`nguoi_duyet_id=1`), sau đó id 6 `DA_ROI`; id 4 `TU_CHOI`,
  `ly_do_tu_choi='thieu giay to'`.
- `lich_xem_phong`: id 3 `DA_XEM`, `nguoi_dan_id=1`, ghi chú `'Khách đã xem phòng 118 và đồng ý thuê.'`;
  id 4 `DA_XEM`, `nguoi_dan_id=2`.
- `hop_dong`: id 45 `DA_CHAM_DUT`, `da_ban_giao=true`, `ngay_mong_ket_thuc=2026-12-22`,
  `ly_do_cham_dut='chuyendibo'`; phòng 55 `TRONG`; id 44 vẫn `HIEU_LUC`.
- `thong_bao`: id 11 (user 1, `SU_CO`, `B9 dong app khong nhan`, chưa đọc – fixture test đóng app);
  id 12 (user 1, `SU_CO`, `B9 polling foreground`, đã đọc lúc `2026-12-22T15:54:49.039Z` – fixture test foreground).
  Các id 5–10 do nghiệp vụ thật (lịch xem, lưu trú, báo chấm dứt/bàn giao) sinh ra trong backend local.

**Phiên rà soát 23/12/2026 (backend local khởi động lại từ fresh seed, không nối dữ liệu với phiên 22/12):**

- B2: `nguoi_luu_tru` id 4 (Trần Bình, `O_GHEP`, phòng 102) `CHO_DUYET` → `DA_DUYET`, `nguoi_duyet_id=2`,
  `duyet_luc=2026-12-22T17:48:19.503Z`; `thong_bao` id 1 (user 4 Trần Bình) + id 2 (user 1 Nguyễn Văn Chủ),
  `loai=LUU_TRU`, `da_doc=false`.
- B7: sau khi `CHU_TRO` bấm “ĐỌC TẤT CẢ”, `thong_bao` id 2 `da_doc=true`, `doc_luc=2026-12-22T17:51:19.522Z`
  (id 1 của user 4 vẫn chưa đọc vì chỉ đăng nhập user 1).
- B10: fixture id 45 `CHO_CHAM_DUT`, `ngay_mong_ket_thuc=CURRENT_DATE` → bàn giao: `DA_CHAM_DUT`, `da_ban_giao=true`,
  `ban_giao_luc=2026-12-22T17:54:45.227Z`, `ban_giao_boi=1`; phòng 55 `TRONG`; `thong_bao` id 3 (user 47 Đỗ Tuấn,
  `HOP_DONG`, “Đã bàn giao phòng”).
- B4/B5: `anh_phong` phòng 1 (Phòng 101 Bình Thạnh) thêm id 61, 62 (`la_dai_dien=false`), tổng 3/8 ảnh.
- B3: thử tạo khu với tên 101 ký tự → backend `400` “Tên khu trọ tối đa 100 ký tự”, không tạo bản ghi mới.
- Sau các thao tác trên, backend local được khởi động lại lần nữa (fresh seed) và cài lại APK release build 23/12 để chụp
  `rel_18`–`rel_25` (`thong_bao` = 0 dòng, `nguoi_luu_tru` id 4 lại `CHO_DUYET`).

**Phiên bổ sung test B3 trên Android 14 (API 34) – AVD `Pixel_6_2`, backend local khởi động lại fresh seed lúc `2026-12-23T18:38:28.881Z` (node PID 30320):**

- `khu_tro`: 4 dòng – id 1–3 seed; **id 4** `Khu 555 Quan 7` (`dia_chi='123 Duong Test'`, `phuong_xa='Phuong Test'`,
  `khu_vuc='Quan Test'`, `tien_ich='Wifi'`), biểu giá mặc định 3800/18000/30000/100000.
- `bieu_gia`: id 1 `gia_dien` đổi 3800 → **3900**; id 4 mặc định 3800/18000/30000/100000.
- Lần `POST /khu-tro -> 400` (tên 101 ký tự) không tạo bản ghi; sửa tên thành `Khu 555 Quan 7` nhận `201` và id 4 liên tiếp.
- `adb logcat -d -b crash` không có `FATAL EXCEPTION`; chi tiết trong `log-b3-api34_24_12.txt`.

## 4. Bug đã phát hiện và sửa trong quá trình kiểm thử

- **`AnhPhongDialog` – đệ quy vô hạn:** trong callback `AnhPhongAdapter.ThaoTac.datDaiDien(AnhPhong)` của anonymous class,
  lời gọi `datDaiDien(anh)` phân giải về chính phương thức của anonymous class thay vì phương thức của dialog, gây
  `StackOverflowError` khi đặt ảnh đại diện. Đã sửa thành `AnhPhongDialog.this.datDaiDien(anh)`.
  Đã quét các file mới không còn đệ quy vô hạn tương tự; kiểm thử lại đặt đại diện thành công (ảnh `b4_07`, `b4_08`).
  Các ảnh lỗi cũ `b4_07_dat_anh_dai_dien.png`, `b4_06b_dialog_cache_phien.png` không dùng và không nằm trong thư mục minh chứng.

**Sạn code phát hiện và sửa khi rà soát lại ngày 23/12/2026** (8 file trong `admin-android/app/src/main/`, đã build lại release v1.1.0):

- **`HopDongAdapter`:** điều kiện “đến ngày bàn giao” ưu tiên `so_ngay_toi_mong_ket_thuc` do backend tính thay vì tự suy từ ngày,
  tránh lệch múi giờ/ngày; đã kiểm chứng lại với fixture `CURRENT_DATE` (bật nút) và `CURRENT_DATE + 10` (tắt nút).
- **`HopDongFragment`:** thêm cờ chống bấm trùng cho `banGiao` và gọi lại `khiMatKetNoi(...)` khi lỗi mạng ở `moHopThoaiTao`/`giaHan`
  để nút không bị bật lại giữa lúc đang gửi.
- **`ThongBaoActivity`:** đếm chưa đọc theo số liệu server (`soChuaDoc`, cờ `daCoDemTuServer`) thay vì chỉ đếm cục bộ, sửa lệch badge
  sau khi “ĐỌC TẤT CẢ”; kiểm chứng lại với id 2 (`da_doc=true`).
- **`AnhPhongDialog`:** xử lý `401` khi upload ảnh (dừng tải, gọi `PhienDangNhap.hetHan()`), tránh tiếp tục gửi ảnh bằng token hết hạn.
  Đã biên dịch và **được test cô lập ngày 24/12/2026** bằng middleware test local `FORCE_401_UPLOAD=1` (`rel_53`–`rel_56`, `log-b6_401_upload_24_12.txt`).
- **`NenAnh`:** đọc `width`/`height` trước khi `recycle()` bitmap để không đọc kích thước sau giải phóng; kiểm chứng lại nén 2 ảnh
  (1067×1600 và 1600×1200, JPEG 82%).
- **`KhuTroFragment` + `dialog_khu_tro.xml`:** thêm `o_tien_ich` cho dialog tạo/sửa khu nhưng ẩn khi mở dialog Biểu giá;
  map lỗi `400` theo `truong`/đầu thông điệp để chỉ tô đỏ đúng ô (tên 101 ký tự chỉ `o_ten`); thêm `khiMatKetNoi`.
- **`PhongFragment`:** thêm `khiMatKetNoi` cho `taoPhong`/`suaPhong` để bật lại nút sau lỗi mạng.
- **Minh chứng:** phát hiện `b4_04_dang_xu_ly_tien_do.png` trùng byte với `b4_05_ket_qua_tai_anh.png` (cùng 318.083 bytes, do backend local
  tải quá nhanh không chụp kịp trạng thái đang tải) → đã xóa khỏi thư mục minh chứng; tiến độ được chứng minh bằng log trong dialog
  (`b4_05`, `b4_06`, `b4_14`, `b4_15`). Ảnh thử chưa lọc `rel_07` không thêm vào thư mục; giữ khoảng trống `rel_07`.

**Sạn code/layout phát hiện và sửa trong đợt rà soát lần 2 ngày 24/12/2026** (15 file trong `admin-android/app/src/main/`, đã build lại APK release v1.1.0 lần 3):

- **`AnhPhongDialog` + `PhongFragment`:** upload ảnh có thể còn chạy nền sau khi dialog/Activity bị hủy (đổi cấu hình, rời màn) → thêm `AnhPhongDialog.dong()`
  (`huyTaiLen()` + `dismiss()` an toàn, bắt `IllegalArgumentException` nếu cửa sổ đã bị hệ thống gỡ), thêm `PhongFragment.onDestroyView()` gọi `anhDialog.dong();
  anhDialog = null;`, cờ `daDong`, bắt `RejectedExecutionException`, callback `khiThayDoi` chỉ cập nhật khi dialog còn hiệu lực; snapshot danh sách khu, guard spinner,
  map lỗi `400` đúng trường + fallback inline. Kiểm chứng: B2 upload 2 ảnh bình thường + hủy upload giữa chừng (`rs24_b2_*`, `log-b2_huy_upload_24_12.txt`).
- **`HopDongFragment`, `KhuTroFragment`, `PhongFragment`, `HoaDonFragment`, `LichXemFragment`, `LuuTruFragment`:** lỗi `400` không map được trường bị đẩy ra
  snackbar phía sau dialog, hoặc không map đúng ô; danh sách rỗng bị nhầm với đang tải/lỗi; spinner/biểu giá không clear lỗi trước khi submit → chuẩn hóa
  `ganLoi*` map `truong`/đầu thông điệp `400` vào đúng `TextInputLayout`, fallback hiển thị inline `TextView id=txt_loi` ngay trong dialog; clear lỗi trước khi
  submit; guard spinner; snapshot danh sách; phân biệt đang tải/đã tải/lỗi với rỗng thật; kiểm tra biên danh sách khi tải hợp đồng; `AnhPhongCache` cập nhật comment.
  Kiểm chứng: Hóa đơn (`rs24_b3_hoadon_phathanh_loi_txt_loi.png`), Hợp đồng (`rs24_b10_hopdong_loi_suc_chua.png`, `rs24_b10_hopdong_tao_thanh_cong.png`),
  Phòng (`rs24_b6_phong_loi_so_phong.png`).
- **Layout (`dialog_cham_dut.xml`, `dialog_tu_choi_luu_tru.xml`, `dialog_cap_nhat_lich_xem.xml`, `dialog_khu_tro.xml` + 4 layout dialog):** `android:maxLength`
  làm các nhánh validate local >500 ký tự (>80 với Khu vực) không bao giờ chạm được qua UI → bỏ `maxLength` (vẫn giữ `counterMaxLength`), thêm `txt_loi` vào
  `dialog_hop_dong.xml`, `dialog_phong.xml`, `dialog_phat_hanh.xml`, `dialog_khu_tro.xml`. Kiểm chứng: Khu trọ 81 ký tự (`rs24_b3_khu_vuc_81_*`), Lịch xem 501
  ký tự (`rs24_b7_lichxem_501_*`), Lưu trú 501 ký tự (`rs24_b1_luutru_501_*`), Báo chấm dứt 501 ký tự (`rs24_b10_chamdut_501_*`).

## 5. Giới hạn, sai lệch và việc cần phối hợp

1. **Thiết bị:** các đợt 22–24/12 dùng emulator AVD `Pixel_6` – Android 15 (API 35); **bổ sung 24/12/2026** emulator AVD `Pixel_6_2` –
   Android 14 (API 34) để test B3 (8 ảnh `api34_b3_*`); không có điện thoại thật. Tài liệu cũ ghi AVD `Pixel_6` là “Android 14 API 34”
   đã được đính chính, không sửa số liệu A15.
2. **Backend:** mã nguồn backend nhánh `main` (A phụ trách, PR #16 đã merge `48daf70`; nền hiện tại **e0183c1**) đã có các route cải tiến
   (lưu trú, thông báo, lịch xem `DA_XEM`, báo chấm dứt/bàn giao, `khu_vuc`, 3 thao tác ảnh phòng, **`GET /phong/:id` trả `anh_phong`**,
   `GET /khu-vuc`, lọc `khuVuc`). Tại thời điểm test 22–23/12/2026 bản Render production chưa deploy/dữ liệu chưa có; ngày 24/12/2026 gọi
   read-only tới production (`/health`, `/phong/1`, `/khu-vuc`) bị **429/Cloudflare** (`log-b2_production_429_24_12.txt`), không lấy được dữ liệu.
   Toàn bộ kiểm thử chạy trên backend local PGlite (schema/seed repo; đợt 24/12 dùng đúng `backend` main e0183c1 + fixture SQL), không phải
   Render production. Dữ liệu test mất khi tiến trình node dừng; cần backend production deploy bản mới kèm dữ liệu tương ứng trước khi
   demo với dữ liệu thật.
3. **Ảnh phòng:** `GET /phong/:id/anh` vẫn không có, nhưng từ backend `main` e0183c1 `GET /phong/:id` trả mảng `anh_phong`; app dùng
   `chiTiet.anh_phong` nên không phải sửa code. Test lại 24/12 (`b2_06`–`b2_12`): tải lên 7 ảnh (id 61–67) → `8/8 ảnh`; force-stop rồi mở lại
   vẫn hiện đủ `8/8 ảnh` từ server, backend chỉ nhận `GET /phong/1` 200, không upload lại. Các ảnh `b4_01`, `rel_08`, `rel_22` là minh chứng
   lịch sử của backend trước e0183c1 (khi đó app dùng cache phiên trong RAM `AnhPhongCache` + fallback `phong.anh_url`, phiên mới chỉ hiện
   **1/8** ảnh đại diện kèm ghi chú).
4. **Phân quyền `QUAN_LY` với Ảnh phòng:** `QUAN_LY` bị ẩn 7 mục menu nên không có màn UI nào để mở `PhongFragment`/`AnhPhongDialog`;
   phần “ẩn với QUAN_LY” được kiểm chứng bằng drawer 6 mục + backend trả `403` cho 3 thao tác ảnh. Nhánh giao diện read-only
   `laChuTro=false` trong code là lớp phòng thủ thứ hai, chỉ kiểm chứng ở mức mã nguồn (không có ảnh UI).
5. **B6:** `maxLength=500` cũ khiến nhánh validate >500 ký tự phía app không chạm được qua UI (đã ghi rõ, ảnh thử validate ghi chú >500 ký tự
   không dùng). **Đợt rà soát 24/12/2026 đã bỏ `android:maxLength`** ở `dialog_cap_nhat_lich_xem.xml`, `dialog_tu_choi_luu_tru.xml`, `dialog_cham_dut.xml`
   (giữ `counterMaxLength=500`) và bỏ `maxLength="80"` ở `dialog_khu_tro.xml`; đã test 501 ký tự (Lịch xem/Lưu trú/Báo chấm dứt) và 81 ký tự (Khu vực)
   → lỗi local hiện đúng ô (`rs24_b7_lichxem_501_*`, `rs24_b1_luutru_501_*`, `rs24_b10_chamdut_501_*`, `rs24_b3_khu_vuc_81_*`).
6. **B3:** backend `400` vẫn không trả `chi_tiet.truong`; sau khi sửa ngày 23/12 app map theo đầu thông điệp 400 nên chỉ đúng ô
   `o_ten` báo đỏ (ảnh `b3_07` chụp lại 23/12; kiểm chứng lại trên Android 14 API 34 ngày 24/12 – `api34_b3_07`), các ô khác bình thường. Đợt 24/12
   map thêm lỗi 400 theo trường cho Phòng/Hợp đồng/Hóa đơn/Khu trọ/Lịch xem/Lưu trú + fallback inline `txt_loi`.
7. **B10:** backend bắt buộc ngày mong kết thúc ≥ hôm nay + 7 ngày nên không thể chờ tới hạn bàn giao bằng thời gian thực;
   đã dùng fixture SQL `ngay_mong_ket_thuc=CURRENT_DATE` cho id 45 để kiểm chứng nhánh “đã đến ngày bàn giao”, backend vẫn
   tự kiểm tra lại ngày khi gọi `POST /hop-dong/:id/ban-giao` (log `log-b10_api_chan.txt`).
8. **B7/B8/B9:** thông báo là **cục bộ** (kênh `thong_bao_555`, không dùng FCM/push); app đóng/force-stop không nhận thông báo.
   Đã dùng fixture SQL chèn id 11, 12 để kiểm chứng phạm vi polling, thời gian ≤ 20 giây và tách tài khoản.
9. **Bản release:** mặc định trỏ Render production; đã đổi địa chỉ API trong app sang `http://10.0.2.2:3000/` để chụp minh chứng
   với backend local. Khi cài release lên emulator đang có bản debug cùng `applicationId` phải `adb uninstall com.nhom555.rentaladmin`
   trước (khác chữ ký), sau đó `adb install` APK v1.1.0. Bản release **hiện tại build lại 24/12/2026 (`3D18659C…DBD13`, 6.125.502 bytes)**
   thay bản 23/12 (`8A239FAB…198E`) và bản 22/12 (`A33738C4…A465`) trong `releases/`; ảnh `rel_01`–`rel_06`, `rel_08`–`rel_17` là minh chứng của bản 22/12,
   `rel_18`–`rel_25` của bản 23/12, `b2_06`–`b2_12`/`rel_26`–`rel_56`/`api34_b3_*` chụp trên bản 23/12 (không rebuild đầu ngày 24/12), `rs24_*` là bản cuối
   `3D18659C…DBD13` (xem `release-info.txt`).
10. **Xử lý 401 khi upload ảnh (đã test cô lập 24/12/2026):** nhánh 401 trong `AnhPhongDialog` (dừng tải ảnh, gọi `PhienDangNhap.hetHan()`)
    đã được kiểm chứng động bằng middleware test local `FORCE_401_UPLOAD=1` (chỉ trả 401 sau 1,5 giây cho `POST /phong/:id/anh`, cùng
    `JWT_SECRET`, các API khác 200): dialog hiện `Đang tải ảnh…` + log nén, backend ghi `POST /phong/1/anh -> 401` (1508 ms, 1514 ms),
    app không hiện kết quả thành công mà xóa phiên và về `LoginActivity`; DB phòng 1 vẫn 1 ảnh (`rel_53`–`rel_56`, `log-b6_401_upload_24_12.txt`).
11. **Phiên bản Android test:** **đã test B3 trên Android 14 (API 34)** bằng AVD `Pixel_6_2` (image
    `system-images\android-34\google_apis\x86_64`, APK release v1.1.0 không rebuild) – kết quả đạt (`api34_b3_01`–`api34_b3_08`,
    `log-b3-api34_24_12.txt`); AVD `Pixel_6` Android 15 (API 35) vẫn là thiết bị của các ảnh đợt trước. Cả hai là emulator, không phải điện thoại thật.
12. **Video demo B5:** **chưa quay video** cho luồng nén/tải ảnh B5; hiện có ảnh + log trong dialog (`b4_14`, `b4_15`, `b2_06`–`b2_12`);
    cần nhóm chốt có bắt buộc video B5 hay không.
13. **Production Render:** không kiểm thử trực tiếp được do 429/Cloudflare lúc `2026-12-23T17:47:24Z`; không tạo/cập nhật dữ liệu production.
    Kết quả 24/12 là trên backend local dựng từ `backend` main e0183c1, không phải bằng chứng production đã deploy.
14. **Rà soát sạn đợt 2 – build lại APK cuối & test lại 24/12/2026:** APK hiện tại `6.125.502` bytes, SHA-256 `3D18659C…DBD13` (build lại lần 3,
    `versionCode=2`, `versionName=1.1.0`, cùng chữ ký); 20 ảnh `rs24_*` + `log-kiem-tra-lai-dot2_24_12.txt` + `log-b2_huy_upload_24_12.txt`. Giới hạn trung thực:
    test hủy upload B2 dùng wrapper local trễ 2 giây cho `POST /phong/:id/anh` (không sửa backend) và **chỉ 1 ảnh đầu lọt lưới (id 61)**, 4 ảnh sau bị hủy;
    ảnh chụp “đang tải” sau ~500ms bị loại (backend local đã hoàn tất, trùng nội dung kết quả); test phụ `always_finish_activities=1` bị loại (Home chỉ
    stop Activity, không destroy); test lại dùng fixture SQL (`bieu_gia` khu 1 xóa tạm/khôi phục, `suc_chua` phòng 16 đổi 1 rồi trả 2); backend 400 không trả
    `chi_tiet.truong`; chưa quay video B5; production 429.

## 6. Tệp và thư mục liên quan

- Minh chứng chi tiết: [`minh-chung/cai-tien-admin/README.md`](minh-chung/cai-tien-admin/README.md) (174 PNG + 17 log + `release-info.txt`, cập nhật 24/12/2026).
- Hướng dẫn build/cài APK (đã cập nhật v1.1.0 + đính chính thiết bị): [`huong-dan-build-apk.md`](huong-dan-build-apk.md).
- README App Admin (đã cập nhật tính năng/giới hạn v1.1.0): [`../admin-android/README.md`](../admin-android/README.md).
- Minh chứng cũ + đính chính thiết bị + mục cải tiến: [`minh-chung/README.md`](minh-chung/README.md).
- Báo cáo 26 ca cũ (giữ nguyên, không sửa số liệu A15): [`bao-cao-muc-7-kiem-thu-admin.md`](bao-cao-muc-7-kiem-thu-admin.md).
