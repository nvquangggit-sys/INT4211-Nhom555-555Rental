# Minh chứng phần cải tiến App Admin (B1–B11) – Trần Phước Vinh

Ngày kiểm thử: **22/12/2026**; **rà soát lại, sửa sạn code, build lại release & test bù B2: 23/12/2026**; **rebase lên `origin/main` e0183c1, test lại theo backend mới & bổ sung minh chứng: 24/12/2026**; **bổ sung test B3 trên emulator Android 14 (API 34) AVD `Pixel_6_2`: 24/12/2026**; **rà soát/sửa sạn đợt 2, build lại APK release cuối & test lại: 24/12/2026** – nhánh `feat/admin-cai-tien`.
Người thực hiện: **Trần Phước Vinh (B – 231A290104)** – phần App Admin Android (`admin-android/`).
Phạm vi: B1–B11 theo `PhanCong-CaiTien-555Rental.docx` (cải tiến Lưu trú, Khu trọ, Ảnh phòng, Lịch xem, Thông báo/polling, Hợp đồng chấm dứt–bàn giao, build release v1.1.0).

**Tổng số minh chứng trong thư mục này (cập nhật 24/12/2026):** **174 ảnh PNG**, **17 tệp log** và `release-info.txt`.
Trong đó 16 ảnh `rel_01`–`rel_06`, `rel_08`–`rel_17` chụp trên bản release build 22/12/2026; 8 ảnh `rel_18`–`rel_25` chụp trên bản
release build lại 23/12/2026; 5 ảnh `b2_*` cũ và các ảnh chụp lại `b3_07`, `b4_14`, `b4_15`, `b7_11`, `b10_13` thuộc lần rà soát 23/12/2026;
**7 ảnh `b2_06`–`b2_12` và 32 ảnh `rel_26`–`rel_56` là minh chứng bổ sung ngày 24/12/2026** (trong đó `b2_06`–`b2_12` và `rel_53`–`rel_56` chụp trên
APK release v1.1.0 build lại 23/12/2026, các ảnh còn lại chụp trên bản cài đặt cùng release đang còn dữ liệu phiên trước — xem ghi chú từng mục);
**8 ảnh `api34_b3_01`–`api34_b3_08` bổ sung ngày 24/12/2026** chụp trên **AVD `Pixel_6_2` – Android 14 (API 34)** bằng APK release v1.1.0 (không rebuild);
**20 ảnh `rs24_*` và 2 log `log-kiem-tra-lai-dot2_24_12.txt`, `log-b2_huy_upload_24_12.txt` bổ sung cùng ngày 24/12/2026** chụp trên
**APK release v1.1.0 cuối cùng (6.125.502 bytes, SHA-256 `3D18659C…DBD13`, build lại 24/12/2026 sau rà soát/sửa sạn đợt 2)** – xem mục “Rà soát sạn đợt 2” bên dưới.
Ảnh `b4_04` cũ (trùng nội dung `b4_05`) và ảnh `b4_13` cũ (trùng byte `b4_12`) đã bị xóa khỏi thư mục; kiểm tra lại **174 PNG** đều hợp lệ 1080×2400 và **0 cặp trùng SHA-256**.
Toàn bộ ảnh cũ `rel_01`–`rel_25` và `b1_*`…`b10_*` vẫn giữ nguyên làm minh chứng lịch sử các phiên 22–23/12.

> **Ghi chú trung thực về thiết bị:** toàn bộ ảnh được chụp trên **emulator**, không phải điện thoại thật.
> - Các ảnh ngày 22–24/12 (trừ `api34_b3_*`) chụp trên AVD `Pixel_6`: `ro.product.model=sdk_gphone64_x86_64`, `ro.build.version.release=15`, `ro.build.version.sdk=35`,
>   image `system-images\android-35\google_apis\x86_64` (**Android 15 – API 35**), độ phân giải 1080×2400 @420 dpi.
>   Tài liệu cũ ghi emulator này là “Android 14 – API 34” là **sai**; đã đính chính trong `docs/minh-chung/README.md`
>   và không sửa bất kỳ số liệu A15 nào trong báo cáo cũ.
> - Riêng 8 ảnh `api34_b3_01`–`api34_b3_08` (bổ sung 24/12/2026) chụp trên AVD `Pixel_6_2`: `ro.build.version.release=14`,
>   `ro.build.version.sdk=34`, `ro.product.model=sdk_gphone64_x86_64`, image `system-images\android-34\google_apis\x86_64`
>   (**Android 14 – API 34**), 1080×2400 @420 dpi – vẫn là emulator, không phải điện thoại thật.

## 1. Môi trường kiểm thử

| Thành phần | Thực tế đã dùng |
|---|---|
| App | `com.nhom555.rentaladmin`, versionName **1.1.0**, versionCode **2**; build release ký cùng keystore Admin (`SHA-256` chứng thư `50:A8:F1:2D:...:8F:3C`, giống v1.0.0) |
| APK release | `admin-android/releases/555Rental-Admin-v1.1.0.apk` – **bản hiện tại (build lại 24/12/2026 sau rà soát/sửa sạn đợt 2): 6.125.502 bytes, SHA-256 `3D18659C7B8B5005B9BB068F915E47BAAE882D5736D2CBB685B32911D05DBD13`**. Các bản trước đã được thay thế: build lại 23/12/2026 (6.122.450 bytes, SHA-256 `8A239FAB83E3CA7C37BEA2148770FBA13D1F99E847930E09D83E13FAE9EE198E`) và build 22/12/2026 (6.121.494 bytes, SHA-256 `A33738C4C37BC6FB73CFED441A4AA7D2E87B39F9DCAF9C25DBDA52B1D6F3A465`). Cả ba bản cùng `versionCode 2`, `versionName 1.1.0`, cùng chữ ký – đối chiếu trong `release-info.txt` |
| Debug | Dùng cho phần lớn thao tác UI B1/B2/B3/B4/B6/B7/B8/B10 (cùng mã nguồn, `applicationId` giống bản release nên phải gỡ trước khi cài release). Build ngày 23/12/2026 sau khi sửa sạn code; các ảnh `b2_06`–`b2_12` và `rel_26`–`rel_56` ngày 24/12 chụp trên bản cài đặt release v1.1.0; **20 ảnh `rs24_*` chụp trên APK release cuối build lại 24/12/2026 (`3D18659C…DBD13`)** |
| Thiết bị | **Emulator AVD `Pixel_6`** – Android 15 API 35 (`ro.product.model=sdk_gphone64_x86_64`, `ro.build.version.release=15`, `sdk=35`, image `system-images\android-35\google_apis\x86_64`), 1080×2400 @420 dpi – **không phải điện thoại thật** |
| Thiết bị (bổ sung B3 API 34) | **Emulator AVD `Pixel_6_2`** – Android 14 API 34 (`ro.product.model=sdk_gphone64_x86_64`, `ro.build.version.release=14`, `sdk=34`, image `system-images\android-34\google_apis\x86_64`, `hw.ramSize=2048 MB`), 1080×2400 @420 dpi – **không phải điện thoại thật**; dùng cho 8 ảnh `api34_b3_01`–`api34_b3_08` và `log-b3-api34_24_12.txt` |
| Backend | **Backend local PGlite chạy trong RAM** (`pglite-backend.js` đặt ngoài repo, dựng schema + seed từ đúng `backend/schema.sql` + `backend/seed.sql` của backend `main` **e0183c1** từ 24/12/2026), địa chỉ `http://10.0.2.2:3000/`, có endpoint test `POST /__test/sql`. Dữ liệu test **mất khi tiến trình node dừng** và **không phải backend production Render** |
| Production Render | Gọi read-only (`/health`, `/phong/1`, `/khu-vuc`) lúc `2026-12-23T17:47:24Z` bị **429/Cloudflare**, không lấy được dữ liệu; **không tạo dữ liệu production** (`log-b2_production_429_24_12.txt`) |
| Tài khoản | `chutro@555rental.vn` / `123456` (user id 1, `CHU_TRO`, “Nguyễn Văn Chủ”); `quanly@555rental.vn` / `123456` (user id 2, `QUAN_LY`, “Trần Thị Quản Lý”) |

**Vì sao dùng backend local:** mã nguồn backend trong repo nhánh `main` (A phụ trách, PR #16 đã merge `48daf70`; ngày 24/12/2026
nền `e0183c1` đã gồm PR #18 client + PR #19 fix client) **đã có** các route cải tiến (lưu trú, thông báo, lịch xem `DA_XEM`,
báo chấm dứt/bàn giao, `khu_vuc`, 3 thao tác ảnh phòng và **`GET /phong/:id` trả `anh_phong`** – mảng ảnh phòng). Tại thời điểm
test 22–23/12/2026 bản Render production chưa deploy/dữ liệu chưa có; ngày 24/12/2026 gọi read-only tới production bị 429/Cloudflare.
Vì vậy toàn bộ kiểm thử chạy với backend local dựng từ đúng schema/seed của repo và dữ liệu chèn thêm qua `/__test/sql`
(lần test lại 24/12 dùng backend `main` e0183c1). `GET /phong/:id/anh` vẫn không có nhưng app dùng `chiTiet.anh_phong` từ
`GET /phong/:id` nên không còn phụ thuộc cache RAM để hiển thị đủ ảnh sau khi mở lại app.
Bản release mặc định trỏ `https://rental-nhom555-api.onrender.com/`; khi kiểm thử release đã đổi trong app
sang `http://10.0.2.2:3000/` (ảnh `rel_02_dialog_cai_dat_api.png`).

Ảnh `rel_01`–`rel_06`, `rel_08`–`rel_17` (16 ảnh) là **bản release v1.1.0 build 22/12/2026** cài trên emulator (đã gỡ bản debug trước
khi cài, `dumpsys package` xác nhận `versionName=1.1.0`, `versionCode=2`, chữ ký v2); ảnh `rel_18`–`rel_25` (8 ảnh) là **bản release
build lại 23/12/2026** sau khi sửa sạn code (gỡ debug, cài lại, `lastUpdateTime=2026-12-23 00:58:49`). Ảnh `b1_*`, `b2_*` (cũ), `b3_*`,
`b4_*`, `b6_*`, `b7_*`, `f7_10`, `b8_*`, `b10_*` là bản debug cùng mã nguồn, chụp trong quá trình thao tác kiểm thử.
**Bổ sung 24/12/2026 (sau rebase lên `origin/main` e0183c1):** 7 ảnh `b2_06`–`b2_12` và 32 ảnh `rel_26`–`rel_56` chụp trên
**APK release v1.1.0 (6.122.450 bytes, SHA-256 `8A239FAB…198E`, không rebuild ở đợt test lại sau rebase; sau đó cùng ngày được thay bằng
bản build lại cuối `3D18659C…DBD13`)** cài trên emulator, app trỏ backend local `main` e0183c1. Chi tiết ở mục
“Test lại 24/12/2026 sau rebase” bên dưới.

**Test lại 24/12/2026 sau rebase lên `origin/main` e0183c1 (APK release v1.1.0 giữ nguyên không rebuild; backend local dựng từ `backend` main e0183c1):**

| Ảnh / log mới | Nội dung đã kiểm chứng |
|---|---|
| `b2_06_dialog_1_anh_tu_anh_phong_server.png` | Mở Ảnh phòng 101 khi phòng mới có 1 ảnh đại diện seed: dialog `1/8 ảnh`, nút `THÊM ẢNH (7)` (lấy từ `GET /phong/1` → `anh_phong`) |
| `b2_07_dang_tai_7_anh.png`, `b2_08_ket_qua_tai_7_anh.png` | Chọn 7 ảnh JPEG test qua Photo Picker → log nén từng ảnh, backend nhận 7 lần `POST /phong/1/anh` 201; kết quả “Đã tải lên 7/7 ảnh.” |
| `b2_09_dialog_du_8_anh_truoc_khoi_dong_lai.png` | Dialog hiện đủ `8/8 ảnh`, nút chuyển “ĐÃ ĐỦ 8 ẢNH” (disabled) |
| `b2_10_sau_khoi_dong_lai_dialog_8_anh_tu_server.png`, `b2_11_cuon_xuong_anh_4_den_8_tu_server.png`, `b2_12_cuon_cuoi_anh_6_7_8_tu_server.png` | **Force-stop app rồi mở lại** (PID đổi, cache RAM mất): mở lại Ảnh phòng 101 vẫn hiện đủ `8/8 ảnh` từ `GET /phong/1` (`anh_phong` 8 phần tử: id 1 + 61–67), backend chỉ nhận `GET /phong/1` 200, không upload lại |
| `log-b2_8_anh_api_va_sau_khoi_dong_24_12.txt` | Log đầy đủ test lại B2 24/12 (DB `anh_phong` phòng 1, `GET /phong/1` 8 ảnh, force-stop/mở lại, backend chỉ GET) |
| `log-b2_production_429_24_12.txt` | Smoke read-only production Render lúc `2026-12-23T17:47:24Z`: `/health`, `/phong/1`, `/khu-vuc` đều 429/Cloudflare; không tạo dữ liệu production |
| `rel_26_khu_tro_sau_rebase_24_12.png`, `rel_27_dialog_sua_khu_tro_khu_vuc_sau_rebase.png` | Khu trọ sau rebase: 3 khu seed, hiện “Khu vực: Bình Thạnh”; dialog Sửa có ô `ed_khu_vuc` = “Bình Thạnh” |
| `rel_28_lich_xem_sau_rebase.png`, `rel_29_dialog_lich_xem_da_xem_ghi_chu_sau_rebase.png`, `rel_30_lich_xem_da_xem_ghi_chu_sau_rebase.png` | Lịch xem: đổi Lê Châu `CHO_XAC_NHAN` → `DA_XAC_NHAN`; Nguyễn An (id 1, phòng 16) → `DA_XEM`, ghi chú `Khach da xem phong 116, dong gia.`, `nguoi_dan_id=1` |
| `rel_31_luu_tru_sau_rebase.png`, `rel_32_duyet_o_ghep_sau_rebase.png`, `rel_33_sau_ngung_luu_tru_sau_rebase.png` | Lưu trú: duyệt `O_GHEP` Trần Bình (id 4) → `DA_DUYET`; ngừng lưu trú → `DA_ROI` |
| `rel_34_tu_choi_ca_nhom_gia_dinh_sau_rebase.png`, `rel_35_sau_tu_choi_ca_nhom_gia_dinh_sau_rebase.png` | Từ chối cả nhóm `GIA_DINH` Lê Minh (id 5) + Phạm Lan (id 6) kèm lý do `Anh CCCD bi mo, vui long gui lai ro hon.` → cả 2 `TU_CHOI` |
| `rel_36_tong_quan_truoc_polling_sau_rebase.png`, `rel_37_shade_thong_bao_polling_sau_rebase.png`, `rel_38_tong_quan_badge_sau_polling_sau_rebase.png` | Polling foreground: chèn thông báo id 5 (`B7 polling sau rebase 24/12`) lúc `17:53:48.909Z`, notification xuất hiện sau 8,1 giây, badge toolbar = 1 |
| `rel_39_danh_sach_thong_bao_sau_rebase.png`, `rel_40_sau_doc_tat_ca_sau_rebase.png`, `rel_41_tong_quan_badge_0_sau_doc_tat_ca.png` | Danh sách Thông báo “1 thông báo chưa đọc”; bấm “ĐỌC TẤT CẢ” → `PATCH /thong-bao/doc-tat-ca` 200 (`17:56:28.200Z`), DB id 5 `da_doc=true`, `doc_luc=2026-12-23 17:56:28`, UI “Tất cả thông báo đã đọc”, quay lại Tổng quan hết badge |
| `rel_42_hop_dong_fresh_seed_sau_rebase.png`, `rel_43_dialog_bao_cham_dut_sau_rebase.png`, `rel_43b_sau_bao_cham_dut_sau_rebase.png` | Hợp đồng id 45 (Phòng 115 · 555 Gò Vấp, Đỗ Tuấn) `HIEU_LUC`; dialog “Báo chấm dứt” (gợi ý tối thiểu 31/12/2026, mặc định `2027-01-23`); nhập lý do `Chuyen cong tac tinh khac.` → `CHO_CHAM_DUT` |
| `rel_44_hop_dong_den_ngay_ban_giao_sau_rebase.png`, `rel_45_xac_nhan_ban_giao_sau_rebase.png`, `rel_46_sau_ban_giao_da_cham_dut_sau_rebase.png` | Fixture SQL `ngay_mong_ket_thuc=CURRENT_DATE` (DB `2026-12-23`) → UI “(đã đến ngày bàn giao)”, nút bật → xác nhận bàn giao → `DA_CHAM_DUT`, `da_ban_giao=true`, `ban_giao_boi=1`, `ban_giao_luc=2026-12-23 17:59:00`, phòng 55 `TRONG`, sinh `thong_bao` id 1, 2 (user 47); Tổng quan 60/44/10 |
| `rel_47_quanly_man_mac_dinh_sau_rebase.png`, `rel_48_quanly_drawer_6_muc_sau_rebase.png` | `QUAN_LY` đăng nhập vào màn Ghi chỉ số; drawer đúng 6 mục (Lưu trú, Ghi chỉ số điện nước, Sự cố, Lịch xem phòng, Địa chỉ API, Đăng xuất), **không có** mục Phòng |
| `rel_49_quanly_luu_tru_sau_rebase.png`, `rel_50_quanly_duyet_tran_binh_sau_rebase.png` | `QUAN_LY` duyệt `O_GHEP` id 4 Trần Bình → `DA_DUYET`, `nguoi_duyet_id=2`, `duyet_luc=2026-12-23 18:00:55`, sinh `thong_bao` id 3 (user 4) + id 4 (user 1) |
| `rel_51_chutro_tong_quan_badge_sau_quanly_duyet.png`, `rel_52_chutro_thong_bao_quanly_duyet_sau_rebase.png` | Đăng nhập lại `CHU_TRO`: badge 1; màn Thông báo “1 thông báo chưa đọc”, “Đã duyệt khai báo lưu trú / Khai báo lưu trú cho Trần Bình tại phòng 102 (Khu trọ 555 Bình Thạnh) đã được duyệt.” |
| `log-quanly-403-anh_24_12.txt` | Token `QUAN_LY` gọi `POST /phong/1/anh`, `PATCH /phong/1/anh/1/dai-dien`, `DELETE /phong/1/anh/1` đều `403 {"loi":"Không có quyền thực hiện chức năng này"}`; DB phòng 1 vẫn 1 ảnh id 1; `backend/uploads/phong` 23 → 23 file |
| `rel_53_phong_101_truoc_upload_401.png`, `rel_54_dialog_anh_truoc_upload_401.png`, `rel_55_dang_tai_anh_bi_401.png`, `rel_56_man_dang_nhap_sau_401.png`, `log-b6_401_upload_24_12.txt` | **401 upload cô lập:** backend local bật middleware test `FORCE_401_UPLOAD=1` (cùng `JWT_SECRET`, chỉ `POST /phong/:id/anh` trả 401 sau 1,5 giây). Dialog hiện `Đang tải ảnh…`, log nén `Ảnh 1: nén 800×600 px, 18 KB (gốc 27 KB), JPEG 82%`; backend `POST /phong/1/anh -> 401` (1508 ms, lần 2 1514 ms); app không hiện kết quả thành công, xóa phiên và về `LoginActivity`; DB phòng 1 vẫn 1 ảnh id 1 |
| `log-b7_polling_thong_bao_24_12.txt`, `log-kiem-tra-lai_24_12.txt` | Log chi tiết polling/đọc tất cả B7 và log tổng hợp toàn bộ đợt test lại 24/12 (kèm giới hạn ở thời điểm đó: chưa có AVD API 34, chưa quay video B5, production 429; sau đó đã bổ sung test B3 API 34) |
| `api34_b3_01_danh_sach_khu_tro.png`, `api34_b3_02_dialog_sua_khu_tro_khu_vuc.png` | **Bổ sung 24/12/2026 – B3 trên AVD `Pixel_6_2` Android 14 API 34 (APK release v1.1.0 giữ nguyên):** danh sách 3 khu trọ seed kèm Khu vực Bình Thạnh/Thủ Đức/Gò Vấp, tiện ích, biểu giá; dialog Sửa khu 1 có `ed_khu_vuc='Bình Thạnh'`, bộ đếm 10/80, không lộ khối biểu giá |
| `api34_b3_03_validate_khu_vuc_trong.png` | Xóa trống `ed_khu_vuc` (0/80) bấm LƯU → lỗi local “Nhập khu vực (ví dụ: Quận 7)”, không gửi request backend |
| `api34_b3_04_dialog_bieu_gia_an_khu_vuc.png` | Dialog `Biểu giá · Khu trọ 555 Bình Thạnh` chỉ có 4 ô giá 3800/18000/30000/100000, không có khu vực/tên/địa chỉ/tiện ích |
| `api34_b3_05_cap_nhat_bieu_gia_3900.png` | Sửa giá điện khu 1 3800 → 3900, lưu thành công (`PATCH /bieu-gia/1 -> 200` lúc `2026-12-23T18:43:10.146Z`), snackbar “Đã cập nhật biểu giá”, UI `Điện 3900 đ/kWh…`; DB `bieu_gia` id 1 `gia_dien=3900` |
| `api34_b3_06_dialog_them_khu_tro_khu_vuc_bieu_gia.png` | Dialog Thêm khu trọ có `ed_khu_vuc`, `ed_tien_ich`, biểu giá mặc định 3800/18000/30000/100000 |
| `api34_b3_07_backend_400_ten_qua_dai.png` | Nhập tên 101 ký tự `A`, địa chỉ `123 Duong Test`, phường/xã `Phuong Test`, khu vực `Quan Test`, tiện ích `Wifi`, giá mặc định → `POST /khu-tro -> 400` lúc `2026-12-23T18:44:39.777Z`; UI **chỉ ô `o_ten` viền đỏ + lỗi “Tên khu trọ tối đa 100 ký tự”**, các ô khác bình thường; không tạo bản ghi |
| `api34_b3_08_tao_khu_thanh_cong.png` | Sửa tên thành `Khu 555 Quan 7` → `POST /khu-tro -> 201` lúc `2026-12-23T18:45:01.141Z`, `GET /khu-tro -> 200`; danh sách có khu id 4 `Khu 555 Quan 7`, `0 phòng`, `Khu vực: Quan Test`, `Wifi`, giá 3800/18000/30000/100000 |
| `log-b3-api34_24_12.txt` | Log đầy đủ test B3 trên AVD `Pixel_6_2` Android 14 API 34: thông tin thiết bị/APK release, các bước và request backend, DB trước/sau, xác nhận không `FATAL EXCEPTION` |

**Rà soát sạn đợt 2, sửa code/layout, build lại APK release cuối & test lại ngày 24/12/2026 (emulator AVD `Pixel_6` Android 15 API 35, backend local PGlite dựng từ `backend` main e0183c1):**

- **Sạn đã sửa (15 file trong `admin-android/app/src/main` + APK release build lại):**
  - `AnhPhongDialog`: thêm `dong()` gọi `huyTaiLen()` + `dismiss()` an toàn (bắt `IllegalArgumentException` nếu cửa sổ đã bị gỡ); cờ `daDong`, bắt `RejectedExecutionException`, callback `khiThayDoi` chỉ cập nhật khi dialog còn hiệu lực.
  - `PhongFragment`: thêm `onDestroyView()` gọi `anhDialog.dong(); anhDialog = null;`; snapshot danh sách khu cho dialog; guard spinner; map lỗi `400` vào đúng trường (`ganLoiPhong`) + fallback inline, clear lỗi trước khi submit.
  - `HopDongFragment`: phân biệt đang tải/đã tải/lỗi với rỗng thật cho danh sách phòng trống & người thuê; snapshot danh sách; guard spinner; map lỗi `400` 3 trường (`ganLoiHopDong`) + fallback inline; dialog báo chấm dứt map lỗi theo 3 tham số; kiểm tra biên danh sách khi tải hợp đồng.
  - `KhuTroFragment`: `bieuGia` clear lỗi, map lỗi (`ganLoiBieuGia`) + fallback inline; dialog thêm/sửa map lỗi `400` theo trường + fallback inline.
  - `HoaDonFragment`: dialog phát hành clear lỗi + guard spinner; `ganLoiPhatHanh` map lỗi tháng vào `o_thang`, còn lại hiển thị inline `txt_loi` (thay snackbar phía sau dialog); lỗi chọn khu/mất kết nối cũng hiện `txt_loi`.
  - `LichXemFragment`: `ganLoiGhiChu` map `400` vào `o_ghi_chu`, còn lại hiện `txt_loi`; giữ nguyên nhánh `409`.
  - `LuuTruFragment`: `ganLoiLyDo` map `400` vào `o_ly_do`, còn lại hiện `txt_loi`; giữ refresh `409`/`403`.
  - `AnhPhongCache`: cập nhật comment (backend e0183c1 đã trả `anh_phong`; cache chỉ dự phòng theo phiên).
  - Layout: **bỏ `android:maxLength`** ở `dialog_cham_dut.xml`, `dialog_tu_choi_luu_tru.xml`, `dialog_cap_nhat_lich_xem.xml` (ô lý do/ghi chú, vẫn giữ `counterMaxLength=500`) và bỏ `android:maxLength="80"` ở `dialog_khu_tro.xml` (`ed_khu_vuc`, vẫn giữ `counterMaxLength=80`); **thêm `TextView id=txt_loi`** (màu `@color/danger`, 13sp, `visibility=gone`, `marginTop=8dp`) vào `dialog_hop_dong.xml`, `dialog_phong.xml`, `dialog_phat_hanh.xml`, `dialog_khu_tro.xml` để hiện lỗi fallback ngay trong dialog.
  - Kết quả: các nhánh validate local >500 ký tự (>80 với Khu vực) nay chạm được qua UI; lỗi `400` không map được trường hiện inline trong dialog.
- **Build lại:** 3 bản trong đợt (cùng keystore Admin): trung gian 1 `6.125.110` bytes / `0A1955F1…` (không dùng), trung gian 2 thêm `txt_loi` `6.125.482` bytes / `3DA0C962…F545906` (không dùng), **bản cuối thêm `AnhPhongDialog.dong()` + `PhongFragment.onDestroyView()`: `6.125.502` bytes, SHA-256 `3D18659C7B8B5005B9BB068F915E47BAAE882D5736D2CBB685B32911D05DBD13`**, `BUILD SUCCESSFUL in 7s`, cài đè lên emulator (`lastUpdateTime=2026-12-24 02:38:18`), chữ ký v2 hợp lệ, chứng thư `50a8f1…8f3c` trùng v1.0.0, `aapt2` badging `versionCode=2 versionName=1.1.0`.

| Ảnh / log mới (APK cuối `3D18659C…DBD13`) | Nội dung đã kiểm chứng |
|---|---|
| `rs24_b2_dialog_anh_truoc_upload.png`, `rs24_b2_photo_picker_mo.png`, `rs24_b2_photo_picker_da_chon_2_anh.png`, `rs24_b2_ket_qua_tai_2_anh.png` | **B2 upload bình thường 2 ảnh** (backend PID 14212): dialog `1/8 ảnh`, `THÊM ẢNH (7)` → Photo Picker chọn `ANH 1` + `ANH 2` (`Add (2)`) → `POST /phong/1/anh -> 201` lúc `19:39:43.201Z` (20ms) & `19:39:43.449Z` (15ms), id 61, 62; dialog “Đã tải lên 2/2 ảnh.” + “Hoàn tất: 2/2 ảnh tải lên thành công”, nền `3/8 ảnh`, `THÊM ẢNH (5)` |
| `rs24_b2_chon_5_anh_truoc_khi_doi_cau_hinh.png`, `rs24_b2_sau_khi_doi_ui_mode_huy_upload.png`, `rs24_b2_sau_khi_huy_mo_lai_dialog_2_anh.png` | **B2 hủy upload giữa chừng** (backend PID 25400, wrapper local `UPLOAD_DELAY_MS=2000`): chọn 5 ảnh `Add (5)` lúc `02:44:09.715`; đổi dark theme (`cmd uimode night yes`) lúc `02:44:10.466` → Activity bị hủy/tạo lại (`GET /khu-tro` `19:44:10.699Z`, `GET /phong?...q=101` `19:44:10.830Z/10.873Z`), wrapper chuyển tiếp 1 POST lúc `19:44:12.034Z` → chỉ ảnh đầu ghi `anh_phong id=61` (`la_dai_dien=false`, `thu_tu=2`), **4 ảnh sau bị hủy** (không gửi); sau 6s về danh sách Phòng, chờ >10s DB phòng 1 vẫn đúng 2/8 ảnh (id 1 + 61); mở lại dialog `2/8 ảnh`, `THÊM ẢNH (6)`, không còn “Đang xử lý”; `adb logcat -d -b crash` 0 dòng, main buffer không `FATAL`/`WindowLeaked`/`RejectedExecutionException` |
| `rs24_b3_hoadon_phathanh_loi_txt_loi.png` | **Hóa đơn lỗi 400 inline `txt_loi`:** xóa tạm `bieu_gia` khu 1 (`19:46:02.054Z`), PHÁT HÀNH → `POST /hoa-don/phat-hanh?thang=2026-12&khuTro=1 -> 400` lúc `19:46:07.689Z`; lỗi hiện đỏ ngay trong dialog tại `txt_loi`: “Khu trọ chưa có biểu giá, không thể phát hành hóa đơn”; khôi phục `bieu_gia` khu 1 (3800/18000/30000/100000) lúc `19:46:11.635Z` |
| `rs24_b10_hopdong_dialog_moi.png`, `rs24_b10_hopdong_loi_suc_chua.png`, `rs24_b10_hopdong_tao_thanh_cong.png` | **Hợp đồng:** dialog tạo đầy đủ trường; fixture `suc_chua=1` phòng 16 (`19:47:46.546Z`), nhập `so_nguoi=2`, TẠO → `POST /hop-dong -> 400` lúc `19:47:52.635Z`, lỗi “Số người ở vượt sức chứa (tối đa 1)” đúng `ed_so_nguoi`; khôi phục `suc_chua=2` (`19:48:02.215Z`), nhập `so_nguoi=1`, TẠO → `POST /hop-dong -> 201` lúc `19:48:08.251Z`, `hop_dong id=46` (`phong_id=16`, `nguoi_thue_id=10` Bùi Hùng, `HIEU_LUC`, `so_nguoi=1`, `tien_coc=0`), danh sách hiện thẻ Phòng 116 “Hiệu lực”, phòng 16 `DA_THUE` |
| `rs24_b6_phong_loi_so_phong.png` | **Phòng lỗi 400:** `so_phong="PHONG101-DAI"`, diện tích 20, sức chứa 2, giá 3000000, Trống → LƯU → `POST /phong -> 400` lúc `19:48:45.085Z` (bấm lại `19:48:51.339Z` → 400); lỗi “Số phòng tối đa 10 ký tự” đúng `ed_so_phong`; không tạo phòng (DB vẫn 60) |
| `rs24_b3_khu_vuc_81_truoc_luu.png`, `rs24_b3_khu_vuc_81_loi.png` | **Khu trọ 81 ký tự (đã bỏ `maxLength`)**: nhập đủ trường + `ed_khu_vuc` = `A`×81 → bộ đếm `81/80`; LƯU → lỗi local “Khu vực tối đa 80 ký tự” đúng ô `ed_khu_vuc`, **không gọi backend**; DB `khu_tro` vẫn 3 |
| `rs24_b7_lichxem_501_truoc_luu.png`, `rs24_b7_lichxem_501_loi.png` | **Lịch xem 501 ký tự:** lịch Lê Châu (Phòng 118, Chờ xác nhận), `ed_ghi_chu` = `B`×500+`C` → `501/500`; LƯU → lỗi local “Ghi chú tối đa 500 ký tự” đúng `o_ghi_chu`, không gọi backend; DB `lich_xem_phong` vẫn 9 dòng |
| `rs24_b1_luutru_501_truoc_luu.png`, `rs24_b1_luutru_501_loi.png` | **Lưu trú 501 ký tự:** thẻ Phạm Lan (Phòng 103, Chờ duyệt), `ed_ly_do` = `D`×500+`E` → `501/500`; TỪ CHỐI → lỗi local “Lý do tối đa 500 ký tự” đúng `o_ly_do`, không gọi backend; DB id 4, 5, 6 vẫn `CHO_DUYET` |
| `rs24_b10_chamdut_501_truoc_luu.png`, `rs24_b10_chamdut_501_loi.png` | **Báo chấm dứt 501 ký tự:** thẻ Phòng 116 (Hiệu lực), `ed_ly_do` = `F`×500+`G` → `501/500`; GỬI BÁO CHẤM DỨT → lỗi local “Lý do tối đa 500 ký tự” đúng `o_ly_do`, không gọi backend; `hop_dong` không đổi (chỉ còn id 46 đã tạo) |
| `log-kiem-tra-lai-dot2_24_12.txt`, `log-b2_huy_upload_24_12.txt` | Log tổng hợp đợt rà soát/sửa sạn đợt 2 + build lại APK cuối + test lại (9 mục, DB cuối phiên, giới hạn); log chi tiết B2 upload 2 ảnh + hủy 5 ảnh giữa chừng (timeline, backend excerpt, ghi rõ **1 ảnh đầu lọt lưới id 61**, 4 ảnh sau bị hủy, test phụ `always_finish_activities` bị loại) |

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
`f7_10_quanly_drawer.png`). Test giao diện duyệt/từ chối B1 ngày 22/12 thực hiện bằng `CHU_TRO`; với `QUAN_LY`, quyền gọi
API lưu trú và drawer 6 mục đã được kiểm tra khi đăng nhập `quanly` trên bản release. Thông báo sinh ra khi duyệt/từ chối
lưu trú trong phiên 22/12 nằm trong DB test (`thong_bao` id 9 cho user 5, id 10 cho user 4).
Bổ sung ngày 23/12: test **`QUAN_LY` duyệt riêng khai báo ở ghép `O_GHEP`** và kiểm tra thông báo phía `CHU_TRO` (mục B2 dưới đây).

### B2 – `QUAN_LY` duyệt riêng `O_GHEP` + thông báo cho `CHU_TRO` (test bù 23/12/2026) – ảnh `b2_01` … `b2_05`, log `log-b2_duyet_quanly_thong_bao.txt`

| Ảnh / log | Nội dung đã kiểm chứng |
|---|---|
| `b2_01_quanly_luu_tru.png` | `QUAN_LY` (user 2, “Trần Thị Quản Lý”) mở mục Lưu trú: thấy Trần Bình (ở ghép, phòng 102, Khu trọ 555 Bình Thạnh) đang “Chờ duyệt” với nút CHI TIẾT NHÓM / TỪ CHỐI / DUYỆT |
| `b2_02_dialog_duyet_o_ghep.png` | Bấm DUYỆT trên thẻ Trần Bình → hộp thoại “Duyệt khai báo lưu trú” / “Duyệt khai báo lưu trú cho Trần Bình tại phòng 102?” (HỦY / DUYỆT) |
| `b2_03_sau_duyet_o_ghep.png` | Sau xác nhận: thẻ Trần Bình badge “Đã duyệt”, dòng “Người duyệt: Trần Thị Quản Lý · 00:48 23/12/2026”; DB `nguoi_luu_tru` id 4 `DA_DUYET`, `nguoi_duyet_id=2`, `duyet_luc=2026-12-22T17:48:19.503Z` |
| `b2_04_chutro_badge_thong_bao.png` | Đăng nhập lại `CHU_TRO` (user 1): màn Tổng quan chuông thông báo có badge “1” |
| `b2_05_chutro_ds_thong_bao_b2.png` | Màn Thông báo của `CHU_TRO`: “1 thông báo chưa đọc”, thẻ loại “Lưu trú”, thời gian “00:48 23/12/2026”, tiêu đề “Đã duyệt khai báo lưu trú”, nội dung “Khai báo lưu trú cho Trần Bình tại phòng 102 (Khu trọ 555 Bình Thạnh) đã được duyệt.”, trạng thái “Chưa đọc · bấm để xem” |
| `log-b2_duyet_quanly_thong_bao.txt` | Log đầy đủ: trước duyệt `nguoi_luu_tru` id 4 `CHO_DUYET` (hình thức `O_GHEP`), `thong_bao` 0 dòng; sau duyệt sinh `thong_bao` id 1 cho user 4 (Trần Bình) và id 2 cho user 1 (Nguyễn Văn Chủ), `loai=LUU_TRU`, `doi_tuong_id=4`, `da_doc=false` |

Ghi chú B2: test trên **bản debug build 23/12/2026** với backend local PGlite khởi động lại từ fresh seed. Riêng bước `CHU_TRO`
bấm “ĐỌC TẤT CẢ” cho thông báo id 2 được ghi trong `log-kiem-tra-lai_23_12.txt` và ảnh `b7_11_kiem_tra_lai_doc_tat_ca_23_12.png`.
**Test lại 24/12 sau rebase** trên APK release v1.1.0 với backend local `main` e0183c1: mục B2 phía trên (thông báo duyệt lưu trú) được
kiểm chứng lại ở `rel_49`–`rel_52`; bổ sung kiểm chứng ảnh phòng theo `anh_phong` của `GET /phong/:id` ở `b2_06`–`b2_12` và
`log-b2_8_anh_api_va_sau_khoi_dong_24_12.txt` (xem bảng “Test lại 24/12/2026” đầu mục 2).

### B3 – Ô Khu vực trong Khu trọ – ảnh `b3_01` … `b3_08` (riêng `b3_07` chụp lại 23/12/2026), `rel_09`, `rel_20`, `api34_b3_01`–`api34_b3_08` (test Android 14 API 34 bổ sung 24/12/2026)

| Ảnh | Nội dung |
|---|---|
| `b3_01_danh_sach_khu_tro.png` | Danh sách 3 khu trọ, badge khu vực + biểu giá từng khu |
| `b3_02_dialog_sua_khu_tro_khu_vuc.png` | Dialog Sửa có ô `ed_khu_vuc` = “Bình Thạnh”, bộ đếm 10/80; khối biểu giá ẩn khi sửa |
| `b3_03_validate_khu_vuc_trong.png` | Xóa trống khu vực bấm LƯU → lỗi local “Nhập khu vực (ví dụ: Quận 7)” |
| `b3_04_dialog_bieu_gia_an_khu_vuc.png` | Dialog Biểu giá chỉ còn 4 ô điện/nước/rác/xe (không có khu vực/tên/địa chỉ) |
| `b3_05_cap_nhat_bieu_gia.png` | Sửa giá điện khu 1 từ 3800 → 3900, lưu thành công (`bieu_gia.gia_dien=3900`) |
| `b3_06_dialog_them_khu_tro_khu_vuc_bieu_gia.png` | Dialog Thêm khu trọ có ô Khu vực + khối biểu giá mặc định 3800/18000/30000/100000 |
| `b3_07_backend_400_ten_qua_dai.png` | **Chụp lại 23/12 sau khi sửa:** nhập tên 101 ký tự → backend trả `400` “Tên khu trọ tối đa 100 ký tự”; app map lỗi theo đầu thông điệp 400 nên **chỉ ô `o_ten` viền đỏ + dòng lỗi**, các ô còn lại bình thường (backend vẫn không trả `chi_tiet.truong`) |
| `b3_08_tao_khu_thanh_cong.png` | Sửa tên thành “Khu 555 Quan 7” → tạo khu id 4: `khu_vuc='Quan 7'`, `phuong_xa='Phuong 1'`, địa chỉ `1 Duong A`, tiện ích `Wifi, giu e`, biểu giá mặc định; thấy khu mới cuối danh sách |
| `rel_09_khu_tro_moi_release.png` | Trên bản release 22/12: danh sách có “Khu 555 Quan 7” (0 phòng, Khu vực: Quan 7, biểu giá mặc định) |
| `rel_20_khu_tro_release_23_12.png` | Trên bản release build 23/12 (fresh seed): danh sách 3 khu trọ seed – Bình Thạnh, Thủ Đức, Gò Vấp – kèm khu vực, tiện ích, tình trạng phòng, biểu giá |

Ghi chú B3 (23/12): đã sửa `KhuTroFragment` + `dialog_khu_tro.xml` thêm ô `o_tien_ich` (ẩn khi mở dialog Biểu giá) và map lỗi 400
theo `truong`/đầu thông điệp; backend vẫn không trả `chi_tiet.truong`, ghi nhận trung thực giới hạn này. Chi tiết trong `log-kiem-tra-lai_23_12.txt`.

**Bổ sung 24/12/2026 – test B3 trên Android 14 (API 34), AVD `Pixel_6_2`, APK release v1.1.0 không rebuild, backend local `main` e0183c1:**
`api34_b3_01` danh sách 3 khu seed kèm Khu vực/tiện ích/biểu giá; `api34_b3_02` dialog Sửa khu 1 có `ed_khu_vuc='Bình Thạnh'`
(10/80, không lộ khối biểu giá); `api34_b3_03` xóa trống Khu vực bấm LƯU → lỗi local “Nhập khu vực (ví dụ: Quận 7)” (0/80, không gọi backend);
`api34_b3_04` dialog Biểu giá chỉ 4 ô giá 3800/18000/30000/100000; `api34_b3_05` sửa giá điện khu 1 3800 → 3900
(`PATCH /bieu-gia/1 -> 200` lúc `18:43:10.146Z`, snackbar “Đã cập nhật biểu giá”); `api34_b3_06` dialog Thêm khu trọ có `ed_khu_vuc`,
`ed_tien_ich`, giá mặc định; `api34_b3_07` tên 101 ký tự `A` → `POST /khu-tro -> 400` lúc `18:44:39.777Z`, chỉ ô `o_ten` đỏ + lỗi
“Tên khu trọ tối đa 100 ký tự”, không tạo bản ghi; `api34_b3_08` sửa tên `Khu 555 Quan 7` → `POST /khu-tro -> 201` lúc `18:45:01.141Z`,
`GET /khu-tro -> 200`, danh sách có khu id 4 `0 phòng`, `Khu vực: Quan Test`, `Wifi`, giá 3800/18000/30000/100000. Chi tiết trong `log-b3-api34_24_12.txt`.

### B4/B5 – Quản lý ảnh phòng + nén ảnh – ảnh `b4_01`–`b4_03`, `b4_05`–`b4_15`, log `log-b4_b5_api_quyen.txt`

| Ảnh / log | Nội dung |
|---|---|
| `b4_01_dialog_anh_ban_dau.png` | Dialog ảnh phòng 101 ban đầu chỉ có ảnh đại diện seed (fallback do backend chưa trả danh sách ảnh) |
| `b4_02_photo_picker.png`, `b4_03_photo_picker_da_chon_4_anh.png` | Photo Picker hệ thống (`PickMultipleVisualMedia`) chọn 4 ảnh, có 1 ảnh GIF |
| `b4_05_ket_qua_tai_anh.png`, `b4_06_dialog_sau_tai_log.png` | Kết quả: 3/4 ảnh thành công, ảnh 4 (GIF) bị từ chối “Không hỗ trợ ảnh GIF…”. Log nén trong app: ảnh 1 nén còn 1600×1200 JPEG 82% (38 KB từ 133 KB); ảnh 2 còn 1200×1600 JPEG 82% (34 KB từ 316 KB); ảnh 3 còn 1067×1600 JPEG 82% (37 KB từ 76 KB) |
| `b4_14_kiem_tra_lai_tai_2_anh_23_12.png`, `b4_15_kiem_tra_lai_ket_qua_23_12.png` | **Chụp lại 23/12 sau khi sửa `NenAnh`** (dữ liệu fresh seed, phòng 101 Bình Thạnh id 1): chọn 2 ảnh (JPG + PNG) → log nén ảnh 1: 1067×1600 px, 37 KB (gốc 76 KB), JPEG 82%, tải lên id 61 (ảnh phụ, tổng 2/8); ảnh 2: 1600×1200 px, 38 KB (gốc 133 KB), JPEG 82%, tải lên id 62 (tổng 3/8); “Hoàn tất: 2/2 ảnh tải lên thành công”, hộp thoại “Đã tải lên 2/2 ảnh.”; sau đó dialog hiện `3/8 ảnh`, nút `THÊM ẢNH (5)` |
| `b4_07_toast_dat_dai_dien.png`, `b4_08_sau_dat_dai_dien.png` | Đặt ảnh id 61 làm đại diện thành công, ảnh đại diện chuyển sang id 61 |
| `b4_09_dialog_xac_nhan_xoa.png`, `b4_10_sau_xoa_anh.png` | Xác nhận xóa ảnh, ảnh bị xóa khỏi danh sách và DB |
| `b4_11_ket_qua_tai_5_anh_con_lai.png` | Tải thêm 5 ảnh còn lại (id 64–68) thành công, phòng đủ 8 ảnh |
| `b4_12_du_8_anh_nut_khoa.png` | Đủ 8/8 ảnh: nút đổi thành “ĐÃ ĐỦ 8 ẢNH” và `enabled=false`; bấm không mở Photo Picker (ảnh cũ `b4_13_bam_nut_khi_du_8_khong_mo_picker.png` trùng byte `b4_12` đã bị xóa khỏi thư mục ngày 24/12) |
| `rel_08_dialog_anh_phong_release.png` | Bản release build 22/12 (tiến trình mới, cache RAM trống) mở dialog ảnh phòng 101: hiện 1/8 ảnh đại diện từ `phong.anh_url` + dòng ghi chú hạn chế backend |
| `rel_22_anh_phong_101_release_23_12.png` | Bản release build 23/12 (fresh seed) mở dialog ảnh phòng 101 Bình Thạnh: `1/8 ảnh`, nút `THÊM ẢNH (7)`, ghi chú “Máy chủ chưa trả danh sách ảnh đầy đủ (chỉ có ảnh đại diện)…” (cùng hạn chế backend chưa có `GET /phong/:id/anh`) |
| `log-b4_b5_api_quyen.txt` | Gọi API thật bằng token: `QUAN_LY` gọi `POST /phong/1/anh`, `PATCH /phong/1/anh/61/dai-dien`, `DELETE /phong/1/anh/61` đều bị `403 {"loi":"Không có quyền thực hiện chức năng này"}`; `CHU_TRO` tải ảnh thứ 9 khi phòng đã đủ 8 bị `400 {"loi":"Mỗi phòng tối đa 8 ảnh"}`. Sau test DB vẫn đúng 8 dòng ảnh phòng 1 (id 1, 61, 62, 64–68), id 61 đại diện; thư mục `backend/uploads/phong` vẫn 14 file trước/sau |
| `log-kiem-tra-lai_23_12.txt` | Log kiểm tra lại 23/12: nén + tải 2 ảnh (id 61, 62) vào phòng 1, kết quả `3/8 ảnh`; ghi rõ ảnh chụp “đang tải” không kịp do backend local quá nhanh |

Ghi chú trung thực B4/B5:
- **Ảnh `b4_04_dang_xu_ly_tien_do.png` cũ đã bị xóa khỏi thư mục** (và không còn trong danh sách): kiểm tra byte thấy trùng hoàn toàn
  với `b4_05_ket_qua_tai_anh.png` (cùng 318.083 bytes, cùng nội dung), tức ảnh chụp đã ở trạng thái hoàn tất vì backend local tải quá nhanh.
  Không dùng ảnh đó làm minh chứng “đang tải”; trạng thái tải lần lượt/tiến độ từng ảnh được chứng minh bằng **log trong dialog**
  (`b4_05`, `b4_06`, `b4_14`, `b4_15`).
- Backend 22/12 chỉ có 3 thao tác ảnh (`POST /phong/:id/anh`, `PATCH /phong/:id/anh/:anhId/dai-dien`, `DELETE /phong/:id/anh/:anhId`),
  **không có** `GET /phong/:id/anh` và `GET /phong/:id` khi đó không trả danh sách ảnh. App khi đó dùng cache phiên trong RAM
  (`AnhPhongCache`, key `userId:phongId`, xóa khi đăng xuất, mất khi tiến trình chết) + fallback ảnh đại diện `phong.anh_url`,
  nên ở phiên mới (`rel_08`, `rel_22`) chỉ hiện 1 ảnh đại diện kèm ghi chú. **Đã được backend `main` e0183c1 khắc phục (24/12/2026):**
  `GET /phong/:id` trả mảng `anh_phong`; app dùng `chiTiet.anh_phong` nên không phải sửa code. Test lại `b2_06`–`b2_12`:
  tải lên 7 ảnh (id 61–67) thành `8/8 ảnh`, force-stop rồi mở lại vẫn hiện đủ 8 ảnh từ server, backend chỉ nhận `GET /phong/1` 200
  (`log-b2_8_anh_api_va_sau_khoi_dong_24_12.txt`). Ảnh `rel_08`, `rel_22` là minh chứng lịch sử của backend trước đó.
- Giao diện Phòng/Ảnh bị ẩn với `QUAN_LY` (7 mục menu bị ẩn, `nav_phong` không còn trên drawer `QUAN_LY`). Do đó
  phần “ẩn với QUAN_LY” được kiểm chứng bằng: (1) ảnh drawer `QUAN_LY` chỉ còn 6 mục (`rel_14_quanly_drawer_release.png`,
  `f7_10_quanly_drawer.png`), (2) backend trả `403` cho cả 3 thao tác ảnh bằng token `QUAN_LY` (log trên),
  (3) nhánh giao diện read-only `laChuTro=false` trong code là lớp phòng thủ thứ hai, **không có màn hình UI nào để chụp**
  cho `QUAN_LY` vì không mở được `PhongFragment`/`AnhPhongDialog` từ menu.
- Trong quá trình test đã phát hiện và sửa **lỗi đệ quy vô hạn** trong `AnhPhongDialog`: callback `datDaiDien(AnhPhong)` gọi
  nhầm `this.datDaiDien(anh)` (chính nó) thay vì `AnhPhongDialog.this.datDaiDien(anh)` gây `StackOverflowError`. Đã sửa và
  kiểm thử lại thành công (các ảnh `b4_07`, `b4_08`). Các ảnh lỗi cũ `b4_07_dat_anh_dai_dien.png`, `b4_06b_dialog_cache_phien.png`
  không dùng và không nằm trong thư mục này.
- Ngày 23/12/2026 đã sửa thêm `NenAnh` (đọc `width`/`height` trước `recycle()`) và `AnhPhongDialog` (xử lý `401` khi upload);
  kiểm chứng động phần nén + tải 2 ảnh ở `b4_14`, `b4_15`. Nhánh `401` upload đã được **test cô lập ngày 24/12/2026**
  (`FORCE_401_UPLOAD=1`, ảnh `rel_53`–`rel_56`, `log-b6_401_upload_24_12.txt`); ảnh `b4_04` cũ trùng `b4_05` và `b4_13` cũ trùng
  `b4_12` đều đã xóa khỏi thư mục.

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
Ảnh thử validate ghi chú >500 ký tự (không dùng) không nằm trong thư mục này. Test “QUAN_LY đánh dấu Đã xem” được thực
hiện ở thời điểm debug có menu Lịch xem; trên bản release `QUAN_LY` vẫn thấy mục **Lịch xem phòng** trong drawer (`rel_14`).
**Test lại 24/12 sau rebase** (`rel_28`–`rel_30`): Lê Châu `CHO_XAC_NHAN` → `DA_XAC_NHAN`; Nguyễn An (id 1, phòng 16) → `DA_XEM`,
ghi chú `Khach da xem phong 116, dong gia.`, `nguoi_dan_id=1` (chi tiết `log-kiem-tra-lai_24_12.txt`).

### B7/B8/B9 – Thông báo, chuông + badge, polling foreground, quyền thông báo

Ảnh debug `b7_*`, `f7_10`, `b8_*`:

| Ảnh / log | Nội dung |
|---|---|
| `b7_01_danh_sach_thong_bao.png` | Màn `ThongBaoActivity`: danh sách thông báo có loại (Sự cố, Lịch xem, Thanh toán, Lưu trú, Hợp đồng), nội dung, thời gian, trạng thái chưa/đã đọc |
| `b7_02_bam_thongbao_luutru.png` | Bấm thông báo loại Lưu trú mở đúng màn Lưu trú, đánh dấu đã đọc |
| `b7_03_hopdong.png`, `b7_04_thanhtoan.png`, `b7_05_lichxem.png` | Bấm thông báo mở đúng màn Hợp đồng / Thanh toán / Lịch xem phòng |
| `b7_06_badge_truoc_doc_tat_ca.png`, `b7_07_truoc_doc_tat_ca.png` | Trước khi đọc tất cả: badge 2, 2 thông báo chưa đọc |
| `b7_08_sau_doc_tat_ca.png` | Sau “ĐỌC TẤT CẢ”: hết badge, các thông báo chuyển Đã đọc |
| `b7_11_kiem_tra_lai_doc_tat_ca_23_12.png` | **Kiểm tra lại 23/12 sau khi sửa đếm chưa đọc theo server:** sau B2, `CHU_TRO` có 1 chưa đọc (id 2); bấm “ĐỌC TẤT CẢ” → snackbar “Đã đánh dấu đọc tất cả (1 thông báo)”, tiêu đề “Tất cả thông báo đã đọc”, thẻ chuyển “Đã đọc”; DB `thong_bao` id 2 `da_doc=true`, `doc_luc=2026-12-22T17:51:19.522Z`; quay lại Tổng quan hết badge (`log-kiem-tra-lai_23_12.txt`) |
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
**Test lại 24/12 sau rebase** (backend local `main` e0183c1): Lưu trú duyệt `O_GHEP` id 4 → `DA_DUYET`, ngừng → `DA_ROI`, từ chối
cả nhóm `GIA_DINH` id 5 + 6 kèm lý do → cả 2 `TU_CHOI` (`rel_31`–`rel_35`); polling foreground chèn `thong_bao` id 5 lúc
`17:53:48.909Z` → notification sau 8,1 giây, badge 1, mở danh sách “1 thông báo chưa đọc”, bấm “ĐỌC TẤT CẢ” → `PATCH /thong-bao/doc-tat-ca`
200, DB id 5 `da_doc=true` (`doc_luc=2026-12-23 17:56:28`), badge 0 (`rel_36`–`rel_41`, `log-b7_polling_thong_bao_24_12.txt`);
`QUAN_LY` duyệt id 4 sinh thông báo cho Trần Bình + `CHU_TRO`, đăng nhập lại `CHU_TRO` thấy badge 1 và thông báo đúng
(`rel_49`–`rel_52`, `log-kiem-tra-lai_24_12.txt`).

### B10 – Hợp đồng: báo chấm dứt & bàn giao phòng – ảnh `b10_01` … `b10_13`, log `log-b10_api_chan.txt`, `log-b10_api_loi.txt`, `log-kiem-tra-lai_23_12.txt`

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
| `b10_13_kiem_tra_lai_den_ngay_23_12.png` | **Kiểm tra lại 23/12 sau khi sửa `HopDongAdapter` ưu tiên `so_ngay_toi_mong_ket_thuc`** (fresh seed + fixture `id 45` `CHO_CHAM_DUT`, `ngay_mong_ket_thuc=CURRENT_DATE`): thẻ hiện “Mong kết thúc: 22/12/2026 (đã đến ngày bàn giao)”, nút “BÀN GIAO PHÒNG” `enabled=true`. Đổi fixture `CURRENT_DATE + 10` → “(còn 10 ngày)”, nút `enabled=false`; đặt lại `CURRENT_DATE` và bấm bàn giao → id 45 `DA_CHAM_DUT`, `da_ban_giao=true`, `ban_giao_luc=2026-12-22T17:54:45.227Z`, `ban_giao_boi=1`; phòng 55 `TRONG`; `thong_bao` id 3 cho user 47 (`HOP_DONG`, “Đã bàn giao phòng”) |

Ghi chú B10: `ngày mong kết thúc` bắt buộc cách hôm nay tối thiểu 7 ngày (backend kiểm tra), nên trong cùng buổi test
không thể chờ tới ngày bàn giao bằng thời gian thực; đã dùng fixture SQL cập nhật `hop_dong.ngay_mong_ket_thuc = CURRENT_DATE`
cho id 45 để kiểm chứng nhánh “đã đến ngày bàn giao” (cả 22/12 và chụp lại 23/12). Backend vẫn tự kiểm tra lại ngày khi gọi
`POST /hop-dong/:id/ban-giao` (log `log-b10_api_chan.txt`). Đã trả bộ lọc về “Tất cả” sau khi chụp. Trên bản release 22/12,
hợp đồng id 45 hiện đúng badge “Đã chấm dứt” + thông tin bàn giao (`rel_10_hop_dong_da_cham_dut_release.png`); bản release
build 23/12 trên dữ liệu fresh seed hiển thị hợp đồng Phòng 115 “Hiệu lực” (`rel_23_hop_dong_release_23_12.png`).
**Test lại 24/12 sau rebase** (fresh seed): id 45 `HIEU_LUC` → báo chấm dứt với lý do `Chuyen cong tac tinh khac.`, mặc định
hạn `2027-01-23` → `CHO_CHAM_DUT` (`rel_42`, `rel_43`, `rel_43b`); fixture `ngay_mong_ket_thuc=CURRENT_DATE` (DB `2026-12-23`) →
UI “(đã đến ngày bàn giao)”, nút bật → xác nhận bàn giao → `DA_CHAM_DUT`, `da_ban_giao=true`, `ban_giao_boi=1`,
`ban_giao_luc=2026-12-23 17:59:00`, phòng 55 `TRONG`, sinh `thong_bao` id 1, 2 cho user 47 (`rel_44`–`rel_46`).

### B11 – Build release v1.1.0, cài emulator, chụp bản release – `rel_01`–`rel_06`, `rel_08`–`rel_17` (bản build 22/12/2026) + `rel_18`–`rel_25` (bản build lại 23/12/2026), `release-info.txt`

| Ảnh / tệp | Nội dung |
|---|---|
| `release-info.txt` | Thông tin thiết bị (`ro.build.version.release=15`, `sdk=35`, 1080×2400 @420 dpi), hash SHA-256 2 APK (`v1.0.0`, `v1.1.0`), chứng thư `apksigner` của v1.1.0 trùng v1.0.0 (`CN=Nhom 555...`, SHA-256 `50a8f1...8f3c`), `aapt2` badging `versionCode=2 versionName=1.1.0`, `dumpsys package` trên emulator sau khi cài release – **ghi lịch sử các bản: 22/12/2026 (6.121.494 bytes, `A33738C4…A465`, `lastUpdateTime=2026-12-22 22:46:56`), 23/12/2026 (6.122.450 bytes, `8A239FAB…198E`, `lastUpdateTime=2026-12-23 00:58:49`, `firstInstallTime=2026-12-23 00:58:49`) và bản hiện tại build lại 24/12/2026 sau rà soát đợt 2 (6.125.502 bytes, `3D18659C…DBD13`, `lastUpdateTime=2026-12-24 02:38:18`, kèm 2 bản trung gian không dùng `6.125.110`/`0A1955F1…`, `6.125.482`/`3DA0C962…`)** |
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
| `rel_18_dang_nhap_release_23_12.png` | Bản release build lại 23/12, cài mới (gỡ debug): màn đăng nhập 555Rental Admin hiện đủ form, API `http://10.0.2.2:3000/` – không trắng màn hình |
| `rel_19_tong_quan_release_23_12.png` | Đăng nhập `chutro` trên bản release 23/12 (fresh seed, đã cấp quyền thông báo): Tổng quan 60 phòng / 45 đã thuê / 9 trống / 6 đang sửa; 3 sự cố mới / 4 đang xử lý |
| `rel_20_khu_tro_release_23_12.png` | Khu trọ trên bản release 23/12: 3 khu trọ seed (Bình Thạnh, Thủ Đức, Gò Vấp) kèm khu vực, tiện ích, tình trạng phòng, biểu giá |
| `rel_21_phong_loc_101_release_23_12.png` | Phòng trên bản release 23/12: nhập `101` vào ô tìm và bấm Enter → lọc đúng Phòng 101 (Khu trọ 555 Bình Thạnh) và Phòng 101 (Khu trọ 555 Thủ Đức) |
| `rel_22_anh_phong_101_release_23_12.png` | Ảnh phòng 101 trên bản release 23/12: `1/8 ảnh`, nút `THÊM ẢNH (7)`, ghi chú backend chưa trả danh sách ảnh đầy đủ (chỉ có ảnh đại diện) |
| `rel_23_hop_dong_release_23_12.png` | Hợp đồng trên bản release 23/12 (fresh seed): Phòng 115 · Khu trọ 555 Gò Vấp, Đỗ Tuấn, “Hiệu lực”, còn 40 ngày, cọc 3.600.000 đ (id 45 đã về fresh seed nên không còn trạng thái “Đã chấm dứt” của phiên 22/12) |
| `rel_24_luu_tru_release_23_12.png` | Lưu trú trên bản release 23/12 (fresh seed): Phạm Lan, Lê Minh (hộ gia đình), Trần Bình (ở ghép) đang chờ duyệt |
| `rel_25_thong_bao_release_23_12.png` | Thông báo trên bản release 23/12 (fresh seed, chưa phát sinh thông báo): “Tất cả thông báo đã đọc” / “Chưa có thông báo nào.” |
| `log-kiem-tra-lai_23_12.txt` | Log build lại debug + release 23/12 (`BUILD SUCCESSFUL`, hash/size/chữ ký mới), cài lại release + bảng smoke `rel_18`–`rel_25` (`adb logcat -d -b crash` không có `FATAL EXCEPTION`), kiểm tra lại B3/B4/B5/B7/B10, ghi chú 401 upload chưa test cô lập |

Ghi chú B11: tài liệu cũ ghi “emulator Pixel 6 – Android 14 API 34” là sai so với thực tế AVD (`ro.build.version.release=15`,
`sdk=35`); đã ghi đúng ở mục đầu và đính chính tài liệu, **không sửa số liệu A15**. Khi cài release lên emulator đã có bản debug
cùng `applicationId`, phải `adb uninstall com.nhom555.rentaladmin` trước rồi `adb install` APK v1.1.0.
Ngày 23/12/2026 sau khi rà soát và sửa sạn code, APK release được **build lại** (cùng `versionCode=2`, `versionName=1.1.0`, cùng
keystore ký) và thay thế file trong `releases/`; bản 22/12 không còn trong `releases/` nhưng hash/size cũ vẫn được ghi lại trong
`release-info.txt` và báo cáo để đối chiếu. Ảnh `rel_01`–`rel_06`, `rel_08`–`rel_17` vẫn là minh chứng của bản 22/12 (hợp lệ vì
không thay đổi nghiệp vụ hiển thị); ảnh `rel_18`–`rel_25` là bản 23/12. Khoảng trống `rel_07` không có ảnh (ảnh thử tìm `101`
chưa lọc không dùng). Tệp `rel_10_hop_dong_da_cham_dut_release.png` và `rel_23_hop_dong_release_23_12.png` khác dữ liệu nhau vì
`rel_10` chụp trên dữ liệu phiên 22/12 còn `rel_23` chụp trên fresh seed sau khi khởi động lại backend local.
**24/12/2026:** đầu ngày APK release `555Rental-Admin-v1.1.0.apk` (6.122.450 bytes, SHA-256 `8A239FAB…198E`) **giữ nguyên không rebuild**; sau khi
rebase lên `origin/main` e0183c1 đã cài lại/còn nguyên bản release trên emulator và test lại 7 ảnh `b2_06`–`b2_12` + 32 ảnh `rel_26`–`rel_56`
(đều mở app không trắng màn hình). **Bổ sung cùng ngày:** cài APK release v1.1.0 lên AVD `Pixel_6_2` (Android 14 API 34) và test B3 đạt –
8 ảnh `api34_b3_01`–`api34_b3_08` + `log-b3-api34_24_12.txt` (không trắng màn hình, không `FATAL EXCEPTION`).
**Cuối ngày 24/12/2026 (đợt rà soát sạn lần 2):** sửa 15 file code/layout trong `admin-android/app/src/main` (xem mục “Rà soát sạn đợt 2” ở trên), **build lại
APK release v1.1.0 lần 3** – bản hiện tại `6.125.502` bytes, SHA-256 `3D18659C…DBD13` (thay bản 23/12 `8A239FAB…198E`; bản 22/12 `A33738C4…A465` vẫn ghi trong
`release-info.txt`) – cài đè lên emulator và test lại toàn bộ trên đúng APK cuối: 20 ảnh `rs24_*` + `log-kiem-tra-lai-dot2_24_12.txt`,
`log-b2_huy_upload_24_12.txt` (B2 upload 2 ảnh + hủy upload 1 ảnh lọt lưới/4 ảnh bị hủy, Hóa đơn `txt_loi`, Hợp đồng 400 sức chứa + tạo id 46, Phòng 400 số phòng,
Khu trọ 81 ký tự, Lịch xem/Lưu trú/Báo chấm dứt 501 ký tự). Ảnh `rel_01`–`rel_17` là bản 22/12; `rel_18`–`rel_25` là bản 23/12; `b2_06`–`b2_12`, `rel_26`–`rel_56`,
`api34_b3_*` chụp trên bản 23/12 (không rebuild đầu ngày 24/12); `rs24_*` là bản cuối `3D18659C…DBD13`.
Giới hạn còn lại: chưa quay video B5, production Render 429 (không smoke production trực tiếp), `QUAN_LY` không có UI mở Phòng/Ảnh, thông báo cục bộ (không FCM),
backend `400` không trả `chi_tiet.truong` (app map theo `truong` nếu có + đầu thông điệp), B2 hủy upload dùng wrapper local trễ 2 giây (không sửa backend) và
**1 ảnh đầu lọt lưới (id 61)**, 4 ảnh sau bị hủy; một số test dùng fixture SQL.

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

**Phiên rà soát 23/12/2026 (backend local khởi động lại từ fresh seed, tách biệt dữ liệu với phiên 22/12):**

- B2: `nguoi_luu_tru` id 4 (Trần Bình, `O_GHEP`, phòng 102) `CHO_DUYET` → `DA_DUYET`, `nguoi_duyet_id=2`,
  `duyet_luc=2026-12-22T17:48:19.503Z`; `thong_bao` id 1 (user 4 Trần Bình) + id 2 (user 1 Nguyễn Văn Chủ), `loai=LUU_TRU`, `da_doc=false`.
- B7: sau khi `CHU_TRO` bấm “ĐỌC TẤT CẢ”, `thong_bao` id 2 `da_doc=true`, `doc_luc=2026-12-22T17:51:19.522Z` (id 1 của user 4 vẫn chưa đọc).
- B10: fixture id 45 `CHO_CHAM_DUT`, `ngay_mong_ket_thuc=CURRENT_DATE` → bàn giao: `DA_CHAM_DUT`, `da_ban_giao=true`,
  `ban_giao_luc=2026-12-22T17:54:45.227Z`, `ban_giao_boi=1`; phòng 55 `TRONG`; `thong_bao` id 3 (user 47 Đỗ Tuấn, `HOP_DONG`, “Đã bàn giao phòng”).
- B4/B5 (sau sửa `NenAnh`): `anh_phong` phòng 1 (Phòng 101 Bình Thạnh) thêm id 61, 62 (`la_dai_dien=false`), tổng 3/8 ảnh.
- B3: thử tạo khu với tên 101 ký tự → backend `400` “Tên khu trọ tối đa 100 ký tự”, không tạo bản ghi mới (chỉ ô `o_ten` báo đỏ).
- Sau các thao tác trên, backend local được khởi động lại lần nữa (fresh seed) và cài lại APK release build 23/12 để chụp `rel_18`–`rel_25`
  (`thong_bao` = 0 dòng, `nguoi_luu_tru` id 4 lại `CHO_DUYET`). Chi tiết trong `log-b2_duyet_quanly_thong_bao.txt` và `log-kiem-tra-lai_23_12.txt`.

**Phiên test lại 24/12/2026 sau rebase lên `origin/main` e0183c1 (backend local PGlite dựng từ `backend` main e0183c1, không nối dữ liệu các phiên trước):**

- **B2 – ảnh phòng qua `anh_phong`:** phòng 1 (Phòng 101) từ 1 ảnh seed (id 1) tải thêm 7 ảnh JPEG test (id 61–67); `GET /phong/1`
  trả `anh_phong` 8 phần tử (id 1 đại diện + id 61–67 phụ). Force-stop app rồi mở lại vẫn hiện `8/8 ảnh` từ `GET /phong/1`
  (không upload lại). Dữ liệu này là của tiến trình backend thứ nhất; backend đã được khởi động lại nhiều lần sau đó nên
  không còn trong DB của tiến trình cuối.
- **B7 – Khu trọ:** 3 khu seed hiển thị “Khu vực: Bình Thạnh/Thủ Đức/Gò Vấp”; dialog Sửa khu 1 có `ed_khu_vuc='Bình Thạnh'` (không lưu thay đổi).
- **B7 – Lịch xem:** Lê Châu chuyển `CHO_XAC_NHAN` → `DA_XAC_NHAN`; Nguyễn An (id 1, phòng 16) chuyển `DA_XEM`, `nguoi_dan_id=1`,
  `ghi_chu='Khach da xem phong 116, dong gia.'`.
- **B7 – Lưu trú:** Trần Bình (id 4, `O_GHEP`, phòng 102) `DA_DUYET` → `DA_ROI`; Lê Minh (id 5) + Phạm Lan (id 6) nhóm `GIA_DINH`
  (phòng 103) bị từ chối cả nhóm, `ly_do_tu_choi='Anh CCCD bi mo, vui long gui lai ro hon.'`, cả 2 `TU_CHOI`.
- **B7 – Polling/thông báo:** chèn `thong_bao` id 5 (user 1, `SU_CO`, “B7 polling sau rebase 24/12”) lúc `2026-12-23T17:53:48.909Z`;
  app foreground phát notification sau 8,1 giây; badge 1; “ĐỌC TẤT CẢ” → `PATCH /thong-bao/doc-tat-ca` 200 lúc `17:56:28.200Z`,
  DB `da_doc=true`, `doc_luc=2026-12-23 17:56:28`, badge 0.
- **B7/B10 – Hợp đồng (sau khi khởi động lại backend fresh seed lúc `17:57:22Z`):** id 45 `HIEU_LUC` → báo chấm dứt với ngày mặc định
  `2027-01-23`, lý do `Chuyen cong tac tinh khac.` → `CHO_CHAM_DUT`; fixture SQL `ngay_mong_ket_thuc=CURRENT_DATE` (DB `2026-12-23`) →
  “(đã đến ngày bàn giao)”, bật nút bàn giao → `DA_CHAM_DUT`, `da_ban_giao=true`, `ban_giao_boi=1`, `ban_giao_luc=2026-12-23 17:59:00`,
  phòng 55 `TRONG`, sinh `thong_bao` id 1, 2 cho user 47; Tổng quan 60/44/10.
- **B2 – `QUAN_LY`:** user 2 duyệt `O_GHEP` id 4 Trần Bình → `DA_DUYET`, `nguoi_duyet_id=2`, `duyet_luc=2026-12-23 18:00:55`,
  sinh `thong_bao` id 3 (user 4) + id 4 (user 1, `CHU_TRO`); `CHU_TRO` đăng nhập lại thấy badge 1 + thông báo “Đã duyệt khai báo lưu trú”.
  Token `QUAN_LY` gọi `POST /phong/1/anh`, `PATCH /phong/1/anh/1/dai-dien`, `DELETE /phong/1/anh/1` đều `403`, DB phòng 1 vẫn 1 ảnh.
- **B6 – 401 upload cô lập (sau khi khởi động lại backend lúc `18:02:47Z` với `FORCE_401_UPLOAD=1`):** middleware test chỉ trả 401
  sau 1,5 giây cho `POST /phong/:id/anh` (cùng `JWT_SECRET`, các API khác 200). App hiện `Đang tải ảnh…` + log nén
  `Ảnh 1: nén 800×600 px, 18 KB (gốc 27 KB), JPEG 82%`; backend `POST /phong/1/anh -> 401` (lần 1 1508 ms lúc `18:03:41Z`, lần 2
  1514 ms lúc `18:04:54Z`); app không hiện kết quả upload, chuyển ngay về `LoginActivity` (focus/topResumedActivity=LoginActivity,
  logcat `Displayed ... LoginActivity +238ms`, `Toast already killed. pkg=com.nhom555.rentaladmin`), token bị xóa; DB phòng 1 vẫn 1 ảnh
  id 1. Không chụp kịp Toast/dòng log 401 trong dialog vì activity bị finish ngay — đã ghi rõ trong `log-b6_401_upload_24_12.txt`.
- **B3 – test bổ sung trên Android 14 (API 34), AVD `Pixel_6_2`, APK release v1.1.0 không rebuild (backend local khởi động lại fresh seed lúc
  `2026-12-23T18:38:28.881Z`, PID 30320):** cài APK release lên AVD API 34 (`versionName=1.1.0`, `versionCode=2`,
  `lastUpdateTime=2026-12-24 01:39:37`), đổi API trong app sang `http://10.0.2.2:3000/`, đăng nhập `chutro`, cấp quyền thông báo,
  Tổng quan 60/45/9/6. Khu trọ hiện 3 khu seed kèm Khu vực (`api34_b3_01`); dialog Sửa khu 1 có `ed_khu_vuc='Bình Thạnh'` (10/80,
  không lộ khối biểu giá – `api34_b3_02`); xóa trống Khu vực bấm LƯU → lỗi local “Nhập khu vực (ví dụ: Quận 7)”, 0/80, không gọi
  backend (`api34_b3_03`); dialog Biểu giá chỉ 4 ô 3800/18000/30000/100000 (`api34_b3_04`); sửa giá điện 3800 → 3900 →
  `PATCH /bieu-gia/1 -> 200` lúc `18:43:10.146Z`, snackbar “Đã cập nhật biểu giá” (`api34_b3_05`); dialog Thêm khu trọ có
  `ed_khu_vuc`, `ed_tien_ich`, giá mặc định (`api34_b3_06`); tên 101 ký tự `A` → `POST /khu-tro -> 400` lúc `18:44:39.777Z`,
  chỉ ô `o_ten` đỏ + lỗi “Tên khu trọ tối đa 100 ký tự”, không tạo bản ghi (`api34_b3_07`); sửa tên `Khu 555 Quan 7` →
  `POST /khu-tro -> 201` lúc `18:45:01.141Z`, `GET /khu-tro -> 200`, khu id 4 `0 phòng`, `Khu vực: Quan Test`, `Wifi`, giá mặc định
  (`api34_b3_08`). `adb logcat -d -b crash` không có `FATAL EXCEPTION`; chi tiết `log-b3-api34_24_12.txt`.
- Chi tiết đầy đủ: `log-kiem-tra-lai_24_12.txt`, `log-b2_8_anh_api_va_sau_khoi_dong_24_12.txt`, `log-b7_polling_thong_bao_24_12.txt`,
  `log-quanly-403-anh_24_12.txt`, `log-b6_401_upload_24_12.txt`, `log-b2_production_429_24_12.txt`, `log-b3-api34_24_12.txt`.

**Phiên bổ sung test B3 trên Android 14 (API 34) – AVD `Pixel_6_2`, backend local khởi động lại fresh seed lúc `2026-12-23T18:38:28.881Z`:**

- `khu_tro`: 4 dòng – id 1–3 seed; **id 4** `Khu 555 Quan 7`, `dia_chi='123 Duong Test'`, `phuong_xa='Phuong Test'`,
  `khu_vuc='Quan Test'`, `tien_ich='Wifi'`, biểu giá mặc định 3800/18000/30000/100000.
- `bieu_gia`: id 1 `gia_dien` đổi 3800 → **3900** (các mức khác giữ nguyên); id 4 mặc định 3800/18000/30000/100000.
- Không có bản ghi khu nào được tạo ở lần `POST /khu-tro -> 400` (tên 101 ký tự); lần sửa tên thành `Khu 555 Quan 7` nhận `201` và id 4.
- `adb logcat -d -b crash` không có `FATAL EXCEPTION`. Dữ liệu chỉ nằm trong RAM backend local, không phải production; chi tiết `log-b3-api34_24_12.txt`.

## 4. Tóm tắt sai lệch / giới hạn đã ghi nhận trung thực

1. **Thiết bị:** emulator AVD `Pixel_6` chạy **Android 15 API 35** (các ảnh 22–24/12 trừ `api34_b3_*`; tài liệu cũ ghi “Android 14 API 34” là sai)
   và AVD `Pixel_6_2` chạy **Android 14 API 34** (8 ảnh `api34_b3_01`–`api34_b3_08` bổ sung 24/12/2026); không có điện thoại thật.
2. **Backend:** mã nguồn backend nhánh `main` (A phụ trách, PR #16 đã merge `48daf70`; nền hiện tại **e0183c1**) đã có các route
   cải tiến (lưu trú, thông báo, lịch xem `DA_XEM`, báo chấm dứt/bàn giao, `khu_vuc`, 3 thao tác ảnh phòng, **`GET /phong/:id` trả `anh_phong`**,
   `GET /khu-vuc`, lọc `khuVuc`). Tại thời điểm test 22–23/12/2026 bản Render production chưa deploy/dữ liệu chưa có; ngày 24/12/2026 gọi
   read-only tới production (`/health`, `/phong/1`, `/khu-vuc`) bị **429/Cloudflare** (`log-b2_production_429_24_12.txt`), không lấy được dữ liệu.
   Toàn bộ kiểm thử chạy trên backend local PGlite dựng đúng schema/seed repo (đợt 24/12 dùng `backend` main e0183c1) + fixture SQL;
   không phải Render production. Dữ liệu test mất khi tiến trình node dừng.
3. **Ảnh phòng:** `GET /phong/:id/anh` vẫn không có, nhưng từ backend `main` e0183c1 `GET /phong/:id` trả mảng `anh_phong`; app dùng
   `chiTiet.anh_phong` nên không cần sửa code. Test lại 24/12 (`b2_06`–`b2_12`): phòng 101 có `8/8 ảnh`, force-stop rồi mở lại vẫn đủ 8 ảnh
   từ server, không upload lại. Các ảnh `b4_01`, `rel_08`, `rel_22` là minh chứng lịch sử của backend trước e0183c1 (khi đó app dùng cache RAM
   theo phiên + fallback `anh_url`, phiên mới chỉ hiện 1 ảnh đại diện).
4. **Quyền `QUAN_LY`:** menu ẩn 7 mục (không có UI mở Phòng/Ảnh); kiểm chứng bằng drawer 6 mục + backend `403` cho 3 thao tác ảnh;
   nhánh read-only `laChuTro=false` chỉ được kiểm chứng ở mức mã nguồn.
5. **Bug đã sửa:** đệ quy vô hạn `AnhPhongDialog.datDaiDien` gây `StackOverflowError` → đã sửa và test lại thành công. Ngày 23/12/2026
   rà soát và sửa thêm 8 file: `HopDongAdapter` (ưu tiên `so_ngay_toi_mong_ket_thuc`), `HopDongFragment` (guard `banGiao` + `khiMatKetNoi`),
   `ThongBaoActivity` (đếm chưa đọc theo server), `AnhPhongDialog` (xử lý 401 upload), `NenAnh` (đọc kích thước trước `recycle()`),
   `KhuTroFragment` + `dialog_khu_tro.xml` (ô `o_tien_ich`, map lỗi 400 đúng ô, `khiMatKetNoi`), `PhongFragment` (`khiMatKetNoi`).
6. **B6:** `maxLength=500` khiến nhánh validate >500 ký tự phía app không chạm được qua UI; đã ghi rõ, ảnh thử validate ghi chú >500 ký tự
   (không dùng) không nằm trong thư mục này.
7. **B3:** backend `400` không trả `chi_tiet.truong`; sau khi sửa 23/12 app map theo đầu thông điệp 400 nên chỉ ô `o_ten` báo đỏ
   (ảnh `b3_07` chụp lại 23/12), các ô khác bình thường; đây là hạn chế hiển thị đã ghi nhận.
8. **B10:** test “đến ngày bàn giao” cần fixture SQL `ngay_mong_ket_thuc=CURRENT_DATE` vì backend bắt buộc ngày ≥ hôm nay + 7.
9. **B7/B8/B9:** thông báo là cục bộ (không FCM); đóng app/force-stop không nhận; dùng fixture SQL chèn thông báo id 11, 12 để đo
   thời gian polling và kiểm chứng tách tài khoản.
10. **Bản release** mặc định trỏ Render production; đã đổi địa chỉ API trong app sang `http://10.0.2.2:3000/` để chụp minh chứng với dữ liệu test.
11. **Bản release 24/12/2026 (bản hiện tại, build lại lần 3 sau rà soát/sửa sạn đợt 2):** `555Rental-Admin-v1.1.0.apk` – `6.125.502` bytes,
    SHA-256 `3D18659C7B8B5005B9BB068F915E47BAAE882D5736D2CBB685B32911D05DBD13` (`versionCode=2`, `versionName=1.1.0`, cùng keystore Admin). Các bản
    trước đã được thay thế trong `releases/` và vẫn ghi trong `release-info.txt`: bản 23/12 (`8A239FAB…198E`, 6.122.450 bytes) và bản 22/12
    (`A33738C4…A465`, 6.121.494 bytes). `rel_01`–`rel_06`, `rel_08`–`rel_17` là minh chứng bản 22/12; `rel_18`–`rel_25` là bản 23/12; `b2_06`–`b2_12`,
    `rel_26`–`rel_56`, `api34_b3_*` chụp trên bản 23/12 (không rebuild đầu ngày 24/12); **`rs24_*` (20 ảnh) chụp trên bản cuối `3D18659C…DBD13`**.
    Trong đợt build 24/12 có 2 bản trung gian không dùng làm minh chứng: `6.125.110` bytes / `0A1955F1…` và `6.125.482` bytes / `3DA0C962…F545906`.
12. **Xử lý 401 khi upload ảnh (đã test cô lập 24/12/2026):** nhánh 401 trong `AnhPhongDialog` (dừng tải, gọi `PhienDangNhap.hetHan()`)
    đã được kiểm chứng động bằng middleware test local `FORCE_401_UPLOAD=1` chỉ trả 401 sau 1,5 giây cho `POST /phong/:id/anh`
    (cùng `JWT_SECRET`, các API khác vẫn 200): dialog hiện `Đang tải ảnh…` + log nén, backend nhận `POST /phong/1/anh -> 401`
    (1508 ms và 1514 ms ở 2 lần thử), app không hiện kết quả thành công mà xóa phiên và về `LoginActivity`; DB phòng 1 vẫn 1 ảnh
    (`rel_53`–`rel_56`, `log-b6_401_upload_24_12.txt`).
13. **Minh chứng đã xóa/không dùng:** `b4_04_dang_xu_ly_tien_do.png` cũ (trùng byte `b4_05`) và `b4_13_bam_nut_khi_du_8_khong_mo_picker.png` cũ
    (trùng byte `b4_12`) đã xóa khỏi thư mục; ảnh thử tìm `101` chưa lọc không dùng (giữ khoảng trống `rel_07`);
    `b4_07_dat_anh_dai_dien.png` (ảnh lỗi cũ), `b4_06b_dialog_cache_phien.png` và ảnh thử validate ghi chú >500 ký tự không nằm trong thư mục này.
14. **Phiên bản Android test:** **đã test B3 trên Android 14 (API 34)** – AVD `Pixel_6_2` dùng image `system-images\android-34\google_apis\x86_64`,
    APK release v1.1.0 không rebuild, đạt (8 ảnh `api34_b3_01`–`api34_b3_08`, `log-b3-api34_24_12.txt`); AVD `Pixel_6` Android 15 API 35 vẫn là
    thiết bị của các ảnh đợt trước. Cả hai đều là emulator, không phải điện thoại thật.
15. **Video demo B5:** **chưa quay video** cho luồng nén/tải ảnh B5; hiện có ảnh + log trong dialog làm minh chứng (`b4_14`, `b4_15`,
    `b2_06`–`b2_12`); cần nhóm chốt có bắt buộc video B5 hay không.
16. **Production Render:** không kiểm thử trực tiếp được do 429/Cloudflare lúc `2026-12-23T17:47:24Z` (`log-b2_production_429_24_12.txt`);
    không tạo/cập nhật dữ liệu production. Kết quả 24/12 là trên backend local dựng từ `backend` main e0183c1, không phải bằng chứng production đã deploy.
17. **Rà soát sạn đợt 2 & build lại APK cuối (24/12/2026):** sửa 15 file code/layout: `AnhPhongDialog.dong()` + `PhongFragment.onDestroyView()`
    (hủy upload khi Activity/Fragment bị hủy), `HopDongFragment`/`KhuTroFragment`/`PhongFragment`/`HoaDonFragment`/`LichXemFragment`/`LuuTruFragment`
    map lỗi `400` đúng trường + fallback inline `txt_loi`, clear lỗi + guard spinner, snapshot danh sách; bỏ `android:maxLength` ở 4 layout để
    nhánh validate local >500 (>80 với Khu vực) chạm được qua UI; thêm `txt_loi` vào 4 layout dialog. Test lại trên APK cuối `3D18659C…DBD13`:
    20 ảnh `rs24_*` + `log-kiem-tra-lai-dot2_24_12.txt` + `log-b2_huy_upload_24_12.txt`. Ghi rõ: test hủy upload B2 dùng wrapper local trễ 2 giây
    (không sửa backend), **1 ảnh đầu lọt lưới (id 61)** và 4 ảnh sau bị hủy; ảnh chụp “đang tải” 500ms bị loại vì backend local đã hoàn tất;
    test phụ `always_finish_activities=1` bị loại; không `FATAL EXCEPTION`/`WindowLeaked`/`RejectedExecutionException` (crash buffer 0 dòng).

## 5. Danh sách tệp log (17 tệp)

| Tệp log | Thuộc phần | Nội dung ngắn |
|---|---|---|
| `log-b2_duyet_quanly_thong_bao.txt` | B2 (23/12) | `QUAN_LY` duyệt riêng `O_GHEP` id 4, DB trước/sau, `thong_bao` id 1 + 2, `CHU_TRO` thấy badge 1 và nội dung thông báo |
| `log-kiem-tra-lai_23_12.txt` | B3/B4/B5/B7/B10/B11 (23/12) | Build lại debug + release, hash/size/chữ ký, cài lại release + smoke `rel_18`–`rel_25`, kiểm tra lại sau sửa, ghi chú 401 upload chưa test cô lập (ở thời điểm 23/12) |
| `log-b4_b5_api_quyen.txt` | B4/B5 | Token `QUAN_LY` gọi 3 thao tác ảnh → `403`; `CHU_TRO` tải ảnh thứ 9 → `400`; DB/thư mục upload không đổi |
| `log-b6_api_409.txt` | B6 | `PATCH /lich-xem-phong/3` hạ `DA_XEM` → `DA_XAC_NHAN` trả `409` |
| `log-b10_api_chan.txt` | B10 | Bàn giao sớm `409`, bàn giao hợp đồng `HIEU_LUC` `409`, báo chấm dứt lần 2 `409` |
| `log-b10_api_loi.txt` | B10 | Ngày < 7 ngày `400`, lý do rỗng `400`, bàn giao khi `HIEU_LUC` `409`; DB id 44 vẫn `HIEU_LUC` |
| `log-b9_dong_app_force_stop.txt` | B9 | Force-stop: `pidof` rỗng, chờ 22 giây không có notification, DB id 11 vẫn `da_doc=false` |
| `log-b9_polling_foreground.txt` | B9 | Foreground: thông báo id 12 xuất hiện sau 12,9 giây, bấm mở màn Sự cố, DB `da_doc=true` |
| `log-b2_8_anh_api_va_sau_khoi_dong_24_12.txt` | B2 (24/12) | Backend local `main` e0183c1: `GET /phong/1` trả `anh_phong` 8 phần tử (id 1 + 61–67); tải 7 ảnh → `8/8 ảnh`; force-stop/mở lại vẫn đủ 8 ảnh từ server, backend chỉ nhận `GET /phong/1` |
| `log-b2_production_429_24_12.txt` | B2 (24/12) | Smoke read-only production Render lúc `17:47:24Z`: `/health`, `/phong/1`, `/khu-vuc` đều `429`/Cloudflare; không tạo dữ liệu production |
| `log-b7_polling_thong_bao_24_12.txt` | B7 (24/12) | Chèn `thong_bao` id 5 lúc `17:53:48.909Z` → notification sau 8,1 giây, badge 1; “ĐỌC TẤT CẢ” → `PATCH /thong-bao/doc-tat-ca` 200, DB `da_doc=true`, badge 0 |
| `log-quanly-403-anh_24_12.txt` | B2/B4 (24/12) | Token `QUAN_LY` gọi `POST/PATCH/DELETE` ảnh phòng 1 đều `403`; DB phòng 1 vẫn 1 ảnh; `backend/uploads/phong` 23 → 23 file |
| `log-b6_401_upload_24_12.txt` | B6 (24/12) | Test cô lập `FORCE_401_UPLOAD=1`: nén 800×600 18 KB JPEG 82%, `POST /phong/1/anh -> 401` (1508 ms, 1514 ms), app về `LoginActivity`; DB phòng 1 vẫn 1 ảnh |
| `log-kiem-tra-lai_24_12.txt` | Tổng hợp 24/12 | Toàn bộ đợt test lại sau rebase: B2 ảnh phòng, B7 Khu trọ/Lịch xem/Lưu trú/polling/Hợp đồng/chấm dứt–bàn giao, `QUAN_LY` drawer/duyệt/403 ảnh, B6 401 upload; giới hạn ở thời điểm đó (chưa có AVD API 34, chưa quay video B5, production 429) |
| `log-b3-api34_24_12.txt` | B3 (24/12, API 34) | AVD `Pixel_6_2` Android 14 API 34, APK release v1.1.0 không rebuild, backend local `main` e0183c1: 8 ảnh `api34_b3_01`–`api34_b3_08`, validate local Khu vực trống, dialog Biểu giá 4 ô, `PATCH /bieu-gia/1 -> 200` (3800→3900), `POST /khu-tro -> 400` tên 101 ký tự (chỉ ô `o_ten` đỏ), `POST /khu-tro -> 201` tạo khu id 4 `Khu 555 Quan 7`, DB sau test, không `FATAL EXCEPTION` |
| `log-kiem-tra-lai-dot2_24_12.txt` | Rà soát sạn đợt 2 (24/12) | 15 file code/layout đã sửa, lịch sử 3 lần build 24/12 (cuối `6.125.502` bytes / `3D18659C…DBD13`), test B2 upload 2 ảnh + hủy upload (1 ảnh lọt lưới id 61, 4 ảnh bị hủy), Hóa đơn `txt_loi`, Hợp đồng 400 sức chứa + tạo id 46, Phòng 400 số phòng, Khu trọ 81 ký tự, Lịch xem/Lưu trú/Báo chấm dứt 501 ký tự, DB cuối phiên, giới hạn |
| `log-b2_huy_upload_24_12.txt` | B2 (24/12, APK cuối) | Chi tiết upload bình thường 2 ảnh (backend PID 14212: `POST /phong/1/anh -> 201` lúc `19:39:43.201Z`/`19:39:43.449Z`, id 61, 62, “Đã tải lên 2/2 ảnh.”) và hủy upload 5 ảnh giữa chừng (backend PID 25400, wrapper trễ 2000ms: Add `02:44:09.715`, `cmd uimode night yes` `02:44:10.466`, Activity tạo lại, wrapper chuyển tiếp 1 POST lúc `19:44:12.034Z` ghi id 61, 4 ảnh sau bị hủy, DB 2/8 ảnh, dialog mở lại `2/8 ảnh`/`THÊM ẢNH (6)`, không crash) |
