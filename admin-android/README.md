# App Admin (Android, Java + XML)

Ứng dụng **555Rental Admin** dành cho chủ trọ và quản lý khu trọ.

- Package: `com.nhom555.rentaladmin` – `minSdk 24`, `targetSdk 37`, `compileSdk 37`, Java 17.
- Gồm **11 Fragment + 4 Activity** (`LoginActivity`, `MainActivity`, `HoaDonChiTietActivity`, `ThongBaoActivity`),
  39 layout XML, các màn danh sách dùng `RecyclerView`, 2 biểu đồ MPAndroidChart.
- Gọi API backend qua Retrofit; token lưu `SharedPreferences`, tự đăng xuất khi `401`.
- APK đã build sẵn:
  - `releases/555Rental-Admin-v1.1.0.apk` – **bản hiện tại** (`versionName 1.1.0`, `versionCode 2`),
    6.122.450 bytes, SHA-256 `8A239FAB83E3CA7C37BEA2148770FBA13D1F99E847930E09D83E13FAE9EE198E`,
    ký bằng keystore Admin hiện có (chứng thư SHA-256 `50a8f12dd72f1d3f111bb4749f78ad89109f8b3bfed1e3fb8a257068c4a98f3c`, giống v1.0.0).
    Bản này **build lại ngày 23/12/2026** sau khi rà soát/sửa sạn code, thay bản build 22/12/2026
    (6.121.494 bytes, SHA-256 `A33738C4C37BC6FB73CFED441A4AA7D2E87B39F9DCAF9C25DBDA52B1D6F3A465`; xem `docs/minh-chung/cai-tien-admin/release-info.txt`).
  - `releases/555Rental-Admin-v1.0.0.apk` – bản cũ (6.068.453 bytes), vẫn giữ trong repo.

## Cập nhật v1.1.0 – phần cải tiến B1–B11 (22/12/2026, rà soát lại 23/12/2026)

- **Lưu trú (B1/B2):** thêm màn `LuuTruFragment` + model `LuuTru`, `YeuCauDuyetLuuTru`; danh sách có lọc theo khu,
  trạng thái và hình thức (Hộ gia đình / Ở ghép). Duyệt cả nhóm `GIA_DINH` hoặc duyệt riêng từng người `O_GHEP`;
  từ chối bắt buộc nhập lý do; xem chi tiết nhóm; ngừng lưu trú. Mở mục **Lưu trú** trên drawer cho cả `CHU_TRO` và `QUAN_LY`.
- **Khu trọ (B3):** form thêm/sửa có ô **Khu vực** (`ed_khu_vuc`), hiển thị khu vực trên thẻ khu trọ; gửi `khu_vuc`
  khi tạo/sửa; tách dialog biểu giá riêng (4 ô điện/nước/rác/xe).
- **Ảnh phòng (B4/B5):** dialog quản lý ảnh trong `PhongFragment` (`AnhPhongDialog`, `AnhPhongAdapter`, `AnhPhongCache`,
  `NenAnh`) – hiển thị ảnh, chọn nhiều ảnh bằng `PickMultipleVisualMedia`, nén cạnh dài ≤ 1600 px, JPEG 80–85%,
  xử lý xoay EXIF, bảo đảm ≤ 5 MB, tải lên lần lượt có tiến độ; đặt ảnh đại diện, xóa ảnh; chặn tối đa 8 ảnh
  (nút khóa “ĐÃ ĐỦ 8 ẢNH”); báo lỗi theo từng ảnh (400/403). Chỉ hiện với `CHU_TRO`, ẩn với `QUAN_LY`.
- **Lịch xem phòng (B6):** cập nhật trạng thái `DA_XEM`, hiển thị người đánh dấu (`ten_nguoi_dan`) và ghi chú;
  dialog dùng `RadioGroup` theo trạng thái hiện tại, hỗ trợ sửa ghi chú; `QUAN_LY` được mở `nav_lich_xem`.
- **Thông báo (B7/B8/B9):** chuông + badge chưa đọc trên toolbar, màn `ThongBaoActivity`, đánh dấu đọc/đọc tất cả,
  bấm thông báo điều hướng theo `loai` (Sự cố, Lưu trú, Hợp đồng, Thanh toán, Lịch xem…).
  Polling foreground mỗi 15 giây bằng `Handler.postDelayed` trong `onStart`/`onStop`, có cờ chống gọi chồng;
  kênh `thong_bao_555` mức `HIGH`, xin quyền `POST_NOTIFICATIONS` (Android 13+), seed ID theo `userId`
  (`id_da_biet_<userId>`) để không bắn lại thông báo cũ; `PendingIntent` mở `MainActivity` kèm extras.
  Thông báo là **cục bộ** (không dùng FCM): app force-stop/đóng sẽ không nhận cho tới khi mở lại.
- **Hợp đồng (B10):** “Báo chấm dứt” (`CHO_CHAM_DUT`/`DA_CHAM_DUT`) với ngày mong kết thúc tối thiểu hôm nay + 7 ngày,
  lý do bắt buộc, DatePicker giới hạn `minDate`; “Bàn giao phòng” khi đã đến ngày (ưu tiên `so_ngay_toi_mong_ket_thuc <= 0` do backend tính),
  `POST /hop-dong/:id/ban-giao` body `{}`; xử lý lỗi 400/409/403; bộ lọc trạng thái hợp đồng có 6 lựa chọn.
- **Phân quyền `QUAN_LY`:** ẩn 7 mục chỉ `CHU_TRO` (`Tổng quan`, `Khu trọ`, `Phòng`, `Hợp đồng`, `Hóa đơn`,
  `Thanh toán`, `Báo cáo`); drawer còn 6 mục: **Lưu trú, Ghi chỉ số, Sự cố, Lịch xem phòng, Địa chỉ API, Đăng xuất**.
  Đây chỉ là lớp bảo vệ giao diện, backend vẫn chặn quyền thật bằng `403`.
- **Release (B11):** tăng `versionCode 2` / `versionName 1.1.0`, build `assembleRelease`, ký bằng keystore hiện có,
  cài và kiểm thử thật trên emulator Pixel 6 (Android 15 API 35). Build lại lần 2 ngày 23/12/2026 sau rà soát (cùng version/signature).
- **Rà soát 23/12/2026 (sạn đã sửa):** `HopDongAdapter` ưu tiên `so_ngay_toi_mong_ket_thuc` khi xét “đến ngày bàn giao”;
  `HopDongFragment` chống bấm trùng `banGiao` và gọi lại `khiMatKetNoi` cho `moHopThoaiTao`/`giaHan`; `PhongFragment` thêm `khiMatKetNoi`
  cho `taoPhong`/`suaPhong`; `ThongBaoActivity` đếm chưa đọc theo server (`soChuaDoc`) sau “ĐỌC TẤT CẢ”; `AnhPhongDialog` xử lý `401`
  khi upload (dừng tải, gọi `PhienDangNhap.hetHan()`); `NenAnh` đọc `width`/`height` trước `recycle()`; `KhuTroFragment` + `dialog_khu_tro.xml`
  thêm `o_tien_ich` (ẩn khi mở dialog Biểu giá), map lỗi `400` theo `truong`/đầu thông điệp để chỉ đúng ô lỗi, thêm `khiMatKetNoi`.
  Đã build lại, cài lại release và smoke các màn chính (ghi trong `docs/minh-chung/cai-tien-admin/log-kiem-tra-lai_23_12.txt`).

### Giới hạn / phụ thuộc backend đã ghi nhận

- Backend hiện **chưa có** API trả danh sách ảnh phòng (`GET /phong/:id/anh`); `GET /phong/:id` chỉ trả ảnh đại diện.
  App dùng cache phiên trong RAM (`AnhPhongCache`, mất khi tiến trình dừng/đăng xuất) + fallback `anh_url`; vì vậy ở
  phiên mới dialog ảnh chỉ hiển thị 1/8 ảnh đại diện kèm ghi chú. Cần phối hợp backend bổ sung API nếu muốn đủ 8 ảnh
  sau khi mở lại app.
- Backend `400` khi tạo khu trọ không trả `chi_tiet.truong`; app map lỗi theo `truong`/đầu thông điệp nên chỉ đúng ô lỗi
  (tên 101 ký tự chỉ `o_ten` đỏ); đây là hạn chế hiển thị đã ghi nhận.
- Mã nguồn backend nhánh `main` (A phụ trách, PR #16 đã merge `48daf70`) đã có các route cải tiến (lưu trú, thông báo, lịch xem `DA_XEM`,
  báo chấm dứt/bàn giao, `khu_vuc`, 3 thao tác ảnh phòng); tại thời điểm test (22/12/2026) bản Render production chưa deploy/dữ liệu chưa có
  nên kiểm thử chạy trên **backend local PGlite dựng từ `backend/schema.sql` + `backend/seed.sql`** (không phải Render production),
  có dùng fixture SQL chèn thông báo / đổi `ngay_mong_ket_thuc=CURRENT_DATE`. Riêng `GET /phong/:id/anh` backend chưa có.
- Nhánh xử lý `401` riêng trong `AnhPhongDialog` khi upload đã bổ sung và biên dịch nhưng chưa có minh chứng động cô lập
  (polling nền cũng đăng xuất ngay khi token hết hạn).

## Build

```powershell
cd admin-android
.\gradlew.bat assembleDebug      # bản debug, không cần keystore
.\gradlew.bat assembleRelease    # bản release, cần keystore.properties
```

Keystore và `keystore.properties` **không nằm trong repo** (đã gitignore). Xem
[`../docs/huong-dan-build-apk.md`](../docs/huong-dan-build-apk.md) để tạo khóa mới, cài APK
và đổi địa chỉ API.

## Minh chứng và báo cáo

- Báo cáo kiểm thử phần cải tiến B1–B11 (22/12/2026, cập nhật rà soát 23/12/2026):
  [`../docs/bao-cao-cai-tien-admin.md`](../docs/bao-cao-cai-tien-admin.md)
- Minh chứng chi tiết (108 PNG + 8 log + `release-info.txt`):
  [`../docs/minh-chung/cai-tien-admin/README.md`](../docs/minh-chung/cai-tien-admin/README.md)
- Ảnh/video demo cũ và ghi chú đính chính thiết bị emulator:
  [`../docs/minh-chung/README.md`](../docs/minh-chung/README.md)
- Danh sách 26 ca kiểm thử nền (13–14/12/2026, không thay đổi):
  [`../docs/bao-cao-muc-7-kiem-thu-admin.md`](../docs/bao-cao-muc-7-kiem-thu-admin.md)
