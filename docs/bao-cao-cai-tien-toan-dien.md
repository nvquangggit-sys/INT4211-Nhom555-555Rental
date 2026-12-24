# Báo cáo tổng hợp đợt cải tiến sau A15 (22–24/12/2026)

> **Phạm vi:** 6 hạng mục cải tiến sau mốc bảo vệ Lab A15 (18/12/2026): (1) khai báo lưu trú; (2) khu vực; (3) ảnh phòng nhiều ảnh; (4) lịch xem phòng cho `QUAN_LY`, trạng thái `DA_XEM`; (5) thông báo polling 15 giây (không FCM); (6) chấm dứt hợp đồng báo trước 7 ngày + bàn giao.
> **Số liệu mốc A15** (48 endpoint, 11 bảng, 1 008 dòng/10 bảng, 88 ca backend, 21 test Flutter, 33/94/51 trang, 112 commit) **giữ nguyên làm mốc lịch sử** trong các báo cáo cũ; báo cáo này tổng hợp trạng thái hiện hành sau đợt cải tiến (tính đến PR #26).
> **Ngày chốt số liệu:** 24/12/2026 (sau PR #26; số commit/PR là mốc snapshot tại `eaa4231`, số mới hơn chạy `git shortlog` sẽ tăng do commit tài liệu).

## 1. Tóm tắt kết quả

| Hạng mục | Mốc A15 | Hiện tại (24/12/2026) | Bằng chứng |
|---|---|---|---|
| CSDL | 11 bảng | **14 bảng** (+`nguoi_luu_tru`, `anh_phong`, `thong_bao`; thêm cột `khu_vuc`, cột chấm dứt/bàn giao, cột lịch xem, trạng thái mới) | `backend/schema.sql`, `backend/migrations/cai-tien.sql` |
| Endpoint | 48 | **67 endpoint** (65 nghiệp vụ + `/health` + `GET /`) | `backend/api.md`, `backend/src/index.js` |
| Test backend | 88 ca | **282 ca API** + **39 ca migration** + `test:sql` | `backend/test/`, CI `Backend tests` |
| Postman | 46 request | **11 folder / 90 request**, phủ đủ **67/67 endpoint** | `backend/postman/555Rental.postman_collection.json` |
| App Admin | v1.0.0, 12 màn, 26 ca | **v1.1.0+2**, 11 Fragment + 4 Activity (15 thành phần), B1–B11, **174 PNG + 18 tệp log/release-info** | `admin-android/`, `docs/bao-cao-cai-tien-admin.md` |
| App Client | v1.0.0, 18 màn, 21 test | **v1.1.0+2**, **19 màn**, **45 test**, 17 ảnh bổ sung (31 ảnh `client-*.png`) | `client-flutter/`, `docs/bao-cao-muc-5-giao-dien-client.md`, `docs/bao-cao-muc-7-kiem-thu-client.md` |
| Production | deploy `48daf70` | deploy **`d3fda20`** (`dep-dcma35c0916s73bptb9g`, live `2026-12-24T04:38:46Z`), backend code = `e0183c1` | API production, biên bản Q15 |
| CI | 1 workflow backend | **2 workflow**: `Backend tests` (thêm `test:migration`), `Client tests` (ghim Flutter 3.47.3) | `.github/workflows/` |
| Minh chứng | 47 PNG + 2 video A15 | **221 PNG** (47 gốc + 174 Admin cải tiến), **0 cặp trùng byte** + 2 video A15 | `docs/minh-chung/` |

## 2. Cơ sở dữ liệu và migration

- **14 bảng:** `nguoi_dung`, `khu_tro`, `phong`, `bieu_gia`, `hop_dong`, `chi_so_dien_nuoc`, `hoa_don`, `chi_tiet_hoa_don`, `thanh_toan`, `bao_su_co`, `lich_xem_phong`, `nguoi_luu_tru`, `anh_phong`, `thong_bao`; **23 khóa ngoại**.
- **Bảng mới:**
  - `nguoi_luu_tru`: khai báo lưu trú theo nhóm (`nhom_khai`), hình thức `GIA_DINH`/`O_GHEP`, vai trò `DAI_DIEN`/`THANH_VIEN`/`BAN_THAN`, trạng thái `CHO_DUYET`/`DA_DUYET`/`TU_CHOI`/`DA_ROI`; CHECK CCCD 9 hoặc 12 số; partial unique index `uq_nguoi_luu_tru_cccd_dang_o` chặn trùng CCCD khi đang khai báo/đang ở (CCCD được giải phóng khi `TU_CHOI`/`DA_ROI`).
  - `anh_phong`: tối đa 8 ảnh/phòng (backend kiểm), `la_dai_dien`, `thu_tu`; partial unique index `uq_anh_phong_dai_dien` bảo đảm tối đa 1 ảnh đại diện/phòng; `phong.anh_url` đồng bộ theo ảnh đại diện.
  - `thong_bao`: thông báo trong ứng dụng (`nguoi_nhan_id`, `loai`, `tieu_de`, `noi_dung`, `doi_tuong_id`, `da_doc`, `doc_luc`, `tao_luc`), index theo người nhận và đối tượng.
- **Cột bổ sung:**
  - `khu_tro.khu_vuc VARCHAR(80) NOT NULL` + index; điền cho 3 khu hiện có: Bình Thạnh, Thủ Đức, Gò Vấp.
  - `hop_dong`: `ngay_bao_cham_dut`, `ngay_mong_ket_thuc`, `ly_do_cham_dut`, `nguoi_yeu_cau_id`, `da_ban_giao`, `ban_giao_luc`, `ban_giao_boi`; `trang_thai` nới `VARCHAR(12)` với CHECK thêm `CHO_CHAM_DUT`, `DA_CHAM_DUT`.
  - `lich_xem_phong`: `nguoi_dan_id`, `ghi_chu VARCHAR(500)`; CHECK thêm trạng thái `DA_XEM`.
- **Migration `backend/migrations/cai-tien.sql`:** không xóa bảng/cột/dữ liệu cũ, chạy lại nhiều lần được (idempotent), backfill 60 ảnh đại diện từ `phong.anh_url`; có backup trước khi chạy trên production.
- **Kiểm thử:** `test:sql` xác nhận seed 14 bảng (60 phòng, 45 hợp đồng, 315 chỉ số, 270 hóa đơn, 1 350 chi tiết, 45 người thuê; 3 khu đủ 3 khu vực; 60 ảnh đại diện khớp `phong.anh_url`; 6 dòng lưu trú mẫu, 3 `CHO_DUYET`; `thong_bao` trống sau seed); **`test:migration` 39/39 đạt**.

## 3. Backend API

- **67 endpoint** = 65 route nghiệp vụ + `GET /health` + `GET /` (route hệ thống), gồm **17 endpoint phía khách** trong `backend/src/routes/khach.js`.
- **Nhóm mới/chỉnh sửa chính:**
  - Khu vực & tìm phòng: `GET /khu-vuc`; `GET /phong` lọc `khuVuc` khớp đúng khu vực (không hiểu nhầm wildcard `%`/`_`); `GET /phong/:id` trả thêm mảng `anh_phong` (ảnh đại diện kèm URL); `POST/PATCH /khu-tro` nhận `khu_vuc` bắt buộc ≤ 80 ký tự.
  - Ảnh phòng (chỉ `CHU_TRO` sở hữu phòng): `POST /phong/:id/anh` (multipart 1 ảnh/lần, JPG/PNG/WEBP ≤ 5 MB, từ chối GIF, tối đa 8 ảnh/phòng, ảnh đầu tự động làm đại diện), `PATCH /phong/:id/anh/:anhId/dai-dien`, `DELETE /phong/:id/anh/:anhId` (xóa ảnh đại diện thì tự chọn ảnh kế tiếp; hết ảnh thì `anh_url` rỗng); `QUAN_LY`/`NGUOI_THUE` nhận 403.
  - Lưu trú: phía khách `GET /luu-tru/cua-toi`, `POST /luu-tru`, `PUT /luu-tru/:id`; phía quản trị `GET /luu-tru`, `GET /luu-tru/:id`, `PATCH /luu-tru/:id/duyet` (duyệt/từ chối cả nhóm hoặc từng người, từ chối bắt buộc lý do), `PATCH /luu-tru/:id/ngung` (`DA_ROI` giải phóng CCCD). `CHU_TRO` chỉ khu mình, `QUAN_LY` toàn bộ.
  - Lịch xem: `GET /lich-xem-phong`, `PATCH /lich-xem-phong/:id` mở cho `CHU_TRO` + `QUAN_LY`; nhận `DA_XEM` (chỉ từ `DA_XAC_NHAN`), lưu `nguoi_dan_id`, `ghi_chu` ≤ 500 ký tự; `GET` trả kèm `ten_nguoi_dan`.
  - Thông báo: `GET /thong-bao`, `GET /thong-bao/khong-doc`, `PATCH /thong-bao/:id/doc`, `PATCH /thong-bao/doc-tat-ca` (chỉ thông báo của chính tài khoản); hook tự tạo thông báo khi duyệt/từ chối lưu trú, xác nhận/từ chối/đã xem lịch xem, xác nhận thanh toán, cập nhật sự cố, báo chấm dứt, bàn giao.
  - Chấm dứt hợp đồng: `POST /hop-dong/:id/cham-dut` (chỉ `CHU_TRO` sở hữu khu, hợp đồng `HIEU_LUC`, ngày mong kết thúc ≥ hôm nay + 7 ngày, ghi `ngay_bao_cham_dut`/`ngay_mong_ket_thuc`/`ly_do_cham_dut`/`nguoi_yeu_cau_id`, chuyển `CHO_CHAM_DUT`); `POST /hop-dong/:id/ban-giao` (chỉ hợp đồng `CHO_CHAM_DUT` và đã đến ngày, chuyển `DA_CHAM_DUT`, ghi `da_ban_giao`/`ban_giao_luc`/`ban_giao_boi`, đưa phòng về `TRONG` nếu không còn hợp đồng hiệu lực); chặn sửa hợp đồng ở `CHO_CHAM_DUT`/`DA_CHAM_DUT`.
  - Phía khách: `GET /hop-dong/cua-toi` ẩn hợp đồng `DA_HUY` (mặc định) và trả `so_ngay_toi_mong_ket_thuc`, trường chấm dứt/bàn giao; `GET /hoa-don/cua-toi` trả ngày dạng `YYYY-MM-DD`.
- **Kiểm thử:** **282/282 ca API** end-to-end qua HTTP trên PGlite (mốc A15: 88 ca) + **39/39 ca migration**.
- **Postman:** 11 folder, **90 request**, phủ đủ **67/67 endpoint** (đã bổ sung `GET /`, `DELETE /khu-tro/:id`, `PATCH/DELETE /phong/:id`, `GET /hop-dong/:id`, `GET /bieu-gia/:khuTroId` ở PR #23).

## 4. App Admin – Trần Phước Vinh (B)

- **Phiên bản:** `com.nhom555.rentaladmin` **v1.1.0** (`versionCode=2`), `minSdk 24`, `targetSdk 37`; 11 Fragment + 4 Activity (15 thành phần màn hình), 8 RecyclerView, 2 biểu đồ.
- **Chức năng B1–B11:** quản lý lưu trú (duyệt/từ chối/ngừng), khu vực khi thêm/sửa khu trọ, bộ sưu tập ảnh phòng tối đa 8 ảnh (chọn ảnh đại diện, xóa, tải ảnh bằng `GET /phong/:id.anh_phong`, không còn phụ thuộc cache RAM), lịch xem cho `QUAN_LY` + `DA_XEM` + ghi chú, chuông/badge thông báo polling foreground 15 giây, hợp đồng báo chấm dứt/bàn giao, build/ký release v1.1.0.
- **APK release hiện hành:** `admin-android/releases/555Rental-Admin-v1.1.0.apk` – **6.125.502 bytes**, SHA-256 `3D18659C7B8B5005B9BB068F915E47BAAE882D5736D2CBB685B32911D05DBD13`, chữ ký v2 hợp lệ, chứng thư SHA-256 `50a8f12d…a98f3c` (cùng khóa với v1.0.0); bản A15 `555Rental-Admin-v1.0.0.apk` vẫn giữ trong `releases/`.
- **Kiểm thử:** báo cáo chi tiết tại `docs/bao-cao-cai-tien-admin.md`; test trên emulator Pixel 6 – Android 15 (API 35) và bổ sung Android 14 (API 34, AVD `Pixel_6_2`), backend local PGlite dựng từ `schema.sql` + `seed.sql` (nhánh dữ liệu mới không có trên production); 18 ca A15 giữ nguyên (`docs/bao-cao-muc-7-kiem-thu-admin.md`).
- **Minh chứng:** `docs/minh-chung/cai-tien-admin/` – **174 PNG + 18 tệp log/release-info + README** (193 tệp), 0 ảnh trùng byte.

## 5. App Client – Nguyễn Phạm Chí Thành (C)

- **Phiên bản:** `vn.nhom555.rental_client` **v1.1.0** (`versionCode=2`), `minSdk 24`, `targetSdk 36`; **19 tệp màn hình (19 màn)**, 5 tab `NavigationBar` + `Drawer`.
- **Chức năng C1–C11:** chip lọc khu vực; bộ sưu tập ảnh phòng (ưu tiên `anh_phong`, fallback `anh_url`); đặt/hủy lịch xem kèm Hoàn tác; trạng thái `DA_XEM` + hiển thị ghi chú/người dẫn xem; khai báo lưu trú (danh sách + form, duyệt nhóm); hợp đồng chấm dứt/bàn giao, ẩn hợp đồng `DA_HUY`; ngày hiển thị `YYYY-MM-DD`; hóa đơn/thanh toán kèm biên lai chống gửi trùng.
- **APK release hiện hành:** `client-flutter/releases/555Rental-Khach-v1.1.0.apk` – **58.291.727 bytes**, SHA-256 `F8B009CAC37B59ABFBBDCE7B3B549A0AA64F7D2CC2D92635C23D4608F201650E`, ký v2 cùng chứng chỉ v1.0.0; bản A15 `555Rental-Khach-v1.0.0.apk` vẫn giữ trong `releases/`.
- **Kiểm thử:** `flutter analyze --no-fatal-infos` sạch (`No issues found!`), `flutter test` **45/45 pass** (mốc A15: 21 test); đã cài `adb install -r` và mở `MainActivity` trên emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi.
- **Minh chứng:** 14 ảnh A15 + 17 ảnh bổ sung (`client-13..18c`) = **31 ảnh `client-*.png`**; **Biên bản smoke production phần khách C13** tại `docs/bien-ban-smoke-production-khach-20261224.md` (smoke chỉ đọc 16/16 mục đạt, ghi rõ giới hạn dữ liệu production).

## 6. Triển khai production và CI/CD

- **Production API:** `https://rental-nhom555-api.onrender.com` (Render Free, service `srv-dbmlvmui0phs73c8gjs0`), CSDL PostgreSQL trên Supabase.
- **Deploy mới nhất ghi nhận:** `dep-dcma35c0916s73bptb9g`, commit `d3fda20`, trạng thái `live` từ `2026-12-24T04:38:46Z`; các commit sau (`64fdd18`, `8cf6c6b`, `e50b5a5`, `eaa4231`) chỉ sửa tài liệu/`MoTa_CSDL`/slide/Postman/`api.md`/README/workflow. Mã backend trên `main` không đổi so với `e0183c1` (diff `backend/src`, `schema.sql`, `seed.sql`, `migrations/` rỗng) nên production đang chạy đúng mã backend hiện hành.
- **Dữ liệu production sau migration:** 14 bảng; `anh_phong = 60` (1 ảnh đại diện/phòng, khớp `phong.anh_url`), `nguoi_luu_tru = 0`, `thong_bao = 0`. Các nhánh nhiều ảnh/lưu trú/thông báo được kiểm chứng trên backend local PGlite + test tự động.
- **Smoke production:** 16/16 mục đạt (chỉ đọc) lúc `2026-12-23T16:55:46Z` (chi tiết trong biên bản Q15 và `docs/bien-ban-smoke-production-khach-20261224.md`); `/health` 200 `db:"ok"` lần xác nhận gần nhất `2026-12-24T09:14:30Z`. Lưu ý Cloudflare có thể trả 429 khi gọi dồn dập từ một IP — cần thử lại/đổi mạng và đánh thức Render trước demo.
- **CI (GitHub Actions):**
  - `Backend tests` (`.github/workflows/backend-test.yml`): `npm ci` → `test:sql` → **`test:migration`** → `test:api`; chạy khi push `main`/PR đổi `backend/**` hoặc chính workflow.
  - `Client tests` (`.github/workflows/client-test.yml`): ghim Flutter **3.47.3**, `flutter analyze --no-fatal-infos`, `flutter test` (45 test); chạy khi push `main`/PR đổi `client-flutter/**` hoặc chính workflow.
  - Kết quả gần nhất trên `main`: `Backend tests` (`51541238148`, sau PR #25) và `Client tests` (`51526718495`, sau PR #24) đều `success`; PR #26 chỉ sửa tài liệu nên không kích hoạt workflow (path filter).
  - Branch protection `main`: bắt buộc PR + 1 phê duyệt, `dismiss_stale_reviews`, bắt buộc giải quyết hội thoại, cấm force-push và xóa nhánh.

## 7. Lịch sử Git đợt cải tiến

- Các PR đã merge sau mốc A15: PR #15–#16 (backend Q0–Q15, deploy `48daf70`), PR #17 (Admin B1–B11, `954256d`), PR #18 (Client C1–C11, `73863a1`), PR #19 (lọc sạn Client, `e0183c1`), PR #20 (APK Client v1.1.0 + tài liệu, `ee800db`), PR #21 (lọc sạn Client đợt 2, `3e21f0b`), PR #22 (đồng bộ README sau cải tiến, `d3fda20`), PR #23 (phủ đủ endpoint Postman + làm rõ `api.md`, `64fdd18`), PR #24 (ghim Flutter cho CI Client tests, `8cf6c6b`), PR #25 (đồng bộ báo cáo/kịch bản/checklist/Q&A + slide + cập nhật `MoTa_CSDL` + bổ sung `test:migration` vào CI), PR #26 (docs-only: bố cục lại `MoTa_CSDL_De12_Nhom555.docx` bỏ trang trống, chuẩn hóa bảng mô tả; đồng bộ mốc `/health` `2026-12-24T09:14:30Z` trong kịch bản/checklist/báo cáo và dải PR trong README; `eaa4231`; không đổi mã backend/CSDL).
- Số commit trên `main` tại `eaa4231` (sau PR #26): **156 commit** (129 commit tác giả + 27 commit merge); theo tác giả không tính merge: Quang 55 (gộp 2 alias), Vinh 38 (gộp 1 alias), Thành 36 (gộp 3 alias). Các mốc trước: `8cf6c6b` (trước PR #25) 150 commit (125 tác giả + 25 merge; Quang 51 / Vinh 38 / Thành 36); mốc A15 112 commit (103 tác giả + 9 merge). Luôn ghi kèm mốc commit khi trích số vì commit tài liệu về sau sẽ làm số tăng thêm.

## 8. Hạn chế còn lại và việc cần làm trước bảo vệ

**Hạn chế của sản phẩm (ghi trung thực trong báo cáo/bảo vệ):**
- Chưa có thông báo đẩy hệ điều hành (FCM): App Admin dùng polling foreground 15 giây + chuông/badge cục bộ (đóng/force-stop app thì không nhận); App Client dùng màn hình nhắc hạn + badge trên AppBar, chưa có màn hình thông báo riêng.
- Chưa tích hợp VietQR động/cổng thanh toán online; chưa xuất hợp đồng/hóa đơn PDF.
- Dữ liệu production sau migration chỉ có 60 ảnh (1 ảnh/phòng), chưa có bản ghi lưu trú/thông báo thật; nhánh nhiều ảnh/lưu trú/thông báo được kiểm thử trên backend local PGlite + test tự động.
- Video minh chứng `admin-demo.mp4` (2:25) và `client-demo.mp4` (5:41) vẫn là bản A15; đợt cải tiến đã có 174 PNG Admin + 17 ảnh Client bổ sung và kịch bản quay bổ sung trong `docs/kich-ban-video-admin.md`, `docs/kich-ban-video-client.md` (nếu nhóm cần video mới thì B/C quay theo kịch bản này).
- Một số giới hạn kiểm thử đã ghi rõ trong báo cáo Admin: phần đăng nhập/upload test trên backend local PGlite (có chèn fixture SQL); `QUAN_LY` chứng minh quyền chỉ đọc ảnh phòng bằng code + gọi API 403 (không có UI mở dialog vì menu bị ẩn); validate `ghi_chu > 500` phía app không chạm được qua UI do `maxLength=500`; backend 400 chưa trả `chi_tiet.truong` nên app map lỗi theo đầu thông điệp.
- Nhóm chỉ có emulator (Pixel 6 – API 35, Pixel 6_2 – API 34, Pixel Tablet – API 34, Small Phone – API 37), không có điện thoại thật.
- Render Free ngủ sau 15 phút, Supabase Free tạm dừng sau 7 ngày không hoạt động; Cloudflare có thể trả 429 khi gọi dồn dập.

**Việc vận hành/bảo mật còn lại (không nằm trong mã nguồn):**
- **Render API key cũ** từng xuất hiện trong log OpenCode local cần được thu hồi/rotate trên Render Dashboard → Account Settings → API Keys (không lưu key vào file/log/repo). Đây là việc của tài khoản chủ repo.
- Trước buổi bảo vệ: tập trọn vẹn kịch bản demo 2 lượt có bấm đồng hồ; thử phát 4G dự phòng; đánh thức Render + kiểm tra `/health` trước 3–5 phút; mở sẵn slide `docs/slide-bao-ve-555Rental.pptx` (hoặc `.pdf`), repo, Supabase và báo cáo.

## 9. Đối chiếu tài liệu

| Tài liệu | Trạng thái |
|---|---|
| `README.md`, `backend/README.md`, `backend/api.md`, `client-flutter/README.md`, `admin-android/README.md`, `docs/huong-dan-build-apk*.md` | Đã cập nhật số liệu hiện hành (14 bảng, 67 endpoint, 282 ca, 90 request, v1.1.0) |
| `docs/bao-cao-cai-tien-admin.md`, `docs/bao-cao-muc-5-giao-dien-client.md`, `docs/bao-cao-muc-7-kiem-thu-client.md`, `docs/bien-ban-smoke-production-khach-20261224.md` | Báo cáo chi tiết đợt cải tiến theo từng phần |
| `docs/bao-cao/*` (bản chính 33 trang, phụ lục 94 trang, báo cáo A15 51 trang, `BAO_CAO_CHINH.md`, `BAO_CAO_TONG_HOP.md`) | **Đóng băng mốc A15** (có ghi chú đầu tài liệu dẫn sang báo cáo này) |
| `MoTa_CSDL_De12_Nhom555.docx` | Đã cập nhật 14 bảng / 23 khóa ngoại + mục bổ sung sau cải tiến |
| `docs/BAO_CAO_THANH_VIEN_A.md`, `docs/bao-cao-muc-1-gioi-thieu.md`, `muc-2`, `muc-5-giao-dien-admin.md`, `muc-7-kiem-thu-admin.md`, `muc-8-9-phan-cong-tu-danh-gia.md`, `docs/BienBanSprint.md`, `docs/PhanCong.md` | Tài liệu mốc A15 (có ghi chú đầu tài liệu dẫn sang báo cáo này) |
| `docs/KichBanDemo.md`, `docs/checklist-18-muc.md`, `docs/cau-hoi-bao-ve-admin.md`, `docs/cau-hoi-bao-ve-client.md`, `docs/kich-ban-video-admin.md`, `docs/kich-ban-video-client.md` | Đã cập nhật cho đợt cải tiến |
| `docs/slide-bao-ve-555Rental.pptx` / `.pdf` | Slide bảo vệ 12 phút (mới) |
