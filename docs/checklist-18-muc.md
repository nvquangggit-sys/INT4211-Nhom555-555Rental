# Checklist 18 mục tự kiểm trước khi nộp

> In bảng này, cả nhóm tick từng dòng trước buổi bảo vệ. Cột “Ghi chú” ghi người chịu trách nhiệm và bằng chứng.
>
> **Cập nhật 24/12/2026 (sau đợt cải tiến):** các dòng của bảng giữ mốc A15 (18/12/2026) làm lịch sử, ghi chú đã bổ sung số liệu hiện hành (CSDL 14 bảng, 67 endpoint, 282 ca API + 39 ca migration, Admin/Client v1.1.0, 45 test Flutter); xem thêm mục “Cập nhật đợt cải tiến sau A15” ở cuối và `docs/bao-cao-cai-tien-toan-dien.md`. Việc **chưa làm** vẫn ghi rõ là chưa làm: thử mạng 4G, tập trọn vẹn 2 lượt có bấm giờ, quay video mới cho đợt cải tiến.

## Thứ tự thực hiện

1. **Ngay bây giờ (B)** – cài APK lên emulator, chụp ảnh cho mục 7, 10, 11. Không phụ thuộc C. **(đã xong)**
2. **Chờ C chốt app Client** – chụp cảnh liên thông “Admin thêm → Client thấy” cho mục 9 (đã chụp 13/12/2026).
3. **Video Admin (đã xong 14/12/2026) và video Client (đã xong 15/12/2026)** – `admin-demo.mp4` (2:25) quay trên emulator Pixel 6 – Android 14 (API 34), `client-demo.mp4` (5:41) quay trên emulator Small Phone – Android 17 (API 37) — **đều là bản A15**. Video tổng 5–8 phút chỉ ghép thêm nếu cần; **video mới cho đợt cải tiến chưa quay** (kịch bản bổ sung đã có trong `docs/kich-ban-video-admin.md`, `docs/kich-ban-video-client.md`; minh chứng thay thế là 174 PNG Admin + 17 ảnh Client bổ sung).
4. **Trước hạn 1 ngày** – chạy `admin-android\tools\minh-chung.ps1 -KiemTra` để chắc đủ ảnh/video, rồi tick lại toàn bộ bảng.

> Video là việc cuối nhưng **không để sát hạn**: nếu C trễ, B vẫn quay phần B trước hạn 1 ngày và chỉ thu lại câu chuyển (“tiếp theo bạn C…”) sau, thay vì mất cả đoạn.

| # | Hạng mục kiểm tra | Cách kiểm tra | Trạng thái | Ghi chú |
|---|---|---|---|---|
| 1 | `/health` trả 200 từ máy khác | Mở `https://rental-nhom555-api.onrender.com/health` trên điện thoại/trình duyệt khác | ☑ | A – đã kiểm 29/11 và các lần sau: `200 {"ok":true,"db":"ok"}`; lần xác nhận gần nhất **2026-12-24T09:14:30Z** (deploy `d3fda20` live `2026-12-24T04:38:46Z`). Lưu ý 24/12: gọi dồn dập từ máy này có thể bị Cloudflare trả **429** → chờ vài giây rồi thử lại |
| 2 | Không token → 401 | Postman `GET /hoa-don` không header Authorization | ☑ | Đã kiểm tra: `401 {"loi":"Thiếu token đăng nhập"}` |
| 3 | Sai vai trò → 403 | Token `quanly` gọi `GET /bao-cao/doanh-thu` | ☑ | Đã kiểm tra: `403`; bổ sung cải tiến: `QUAN_LY` gọi `POST/PATCH/DELETE` ảnh phòng cũng `403` (`log-quanly-403-anh_24_12.txt`) |
| 4 | Supabase đang Active | Supabase Dashboard → Project status | ☑ | A – project hoạt động, `/health` trả `"db":"ok"`; CSDL production đã chạy migration `cai-tien.sql` → **14 bảng, 23 khóa ngoại** |
| 5 | `schema.sql` + `seed.sql` chạy trên CSDL trống | Tạo project Supabase mới → SQL Editor → chạy lần lượt | ☑ | A – `npm run test:sql` chạy sạch trên PostgreSQL nhúng (PGlite), không dùng extension riêng của Supabase; `npm run test:migration` **39/39** (chạy lại được, dữ liệu cũ giữ nguyên) |
| 6 | Dữ liệu mẫu đủ số lượng | Đếm: 3 khu, 60 phòng, 45 hợp đồng, 270 hóa đơn | ☑ | A – seed hiện hành (14 bảng): 3 khu đủ 3 khu vực / 60 phòng / 45 HĐ / 315 chỉ số / 270 hóa đơn / 270 chi tiết / **60 ảnh đại diện** / **6 lưu trú mẫu (3 `CHO_DUYET`)** / `thong_bao` trống; production sau migration: 60 ảnh (1 ảnh/phòng), 0 lưu trú, 0 thông báo. *(Mốc A15: 47 người dùng, 234 thanh toán, 1 008 dòng/10 bảng)* |
| 7 | APK Admin cài máy thật, đăng nhập được | `cd admin-android; .\tools\minh-chung.ps1 -Cai` | ☑ | B – nhóm **không có điện thoại thật**, cài và đăng nhập trên emulator (báo cáo ghi đúng thiết bị). APK release hiện hành `com.nhom555.rentaladmin` **v1.1.0** (`versionCode=2`), `minSdk 24`, `targetSdk 37`: **6.125.502 bytes**, SHA-256 `3D18659C…DBD13`, chữ ký v2 cùng khóa v1.0.0; test lại trên **Pixel 6 – Android 15 (API 35)** và **Pixel_6_2 – Android 14 (API 34)** cho nhóm khu trọ/B3. *(Bản A15: v1.0.0 6 068 453 B, ảnh `01-cai-apk.jpg`, `01b-cai-apk-thong-tin.png`)* |
| 8 | APK Client cài máy thật, đăng nhập được | Theo hướng dẫn của C | ☑ | C – nhóm không có điện thoại thật; cài APK Client lên emulator **Small Phone – Android 17 (API 37)**, 720×1280 và đăng nhập `nguoithue01@555rental.vn` thành công (ảnh `client-01-dang-nhap.png`). APK release hiện hành `vn.nhom555.rental_client` **v1.1.0** (`versionCode=2`): **58.291.727 bytes**, SHA-256 `F8B009CA…201650E`, ký v2 cùng chứng chỉ v1.0.0 |
| 9 | Thêm ở Admin → hiện ở Client | Tạo phòng/khu mới ở Admin, mở Client tải lại | ☑ | B + C – thêm phòng `P999` ở Admin (ảnh `15-lien-thong-admin.png`), Client tải lại thấy “Phòng P999 … 3.000.000 đ · Còn trống” (ảnh `client-12-lien-thong.png`); đã xóa P999, số phòng vẫn 60. Bổ sung cải tiến: duyệt lưu trú / đánh dấu lịch xem `DA_XEM` / báo chấm dứt ở Admin → Client tải lại thấy trạng thái mới (`client-15-lich-xem-da-xem.png`, `client-18b-hop-dong-cho-cham-dut.png`) |
| 10 | Tắt Wi-Fi không văng | Bật chế độ máy bay, mở app, kéo xuống tải lại | ☑ | B – ảnh `13-mat-mang.png`: khối lỗi “Không tìm thấy máy chủ…” + nút THỬ LẠI, bật mạng lại tải được |
| 11 | Xoay màn hình không mất dữ liệu | Nhập form, xoay ngang/dọc | ☑ | B – ảnh `14-xoay-ngang.png`: dialog Ghi chỉ số giữ nguyên 1919 / 2100 / 180 / 190 khi xoay ngang rồi xoay dọc |
| 12 | `flutter analyze` sạch | `cd client-flutter && flutter analyze` | ☑ | C – chạy lại 24/12/2026: `flutter analyze --no-fatal-infos` **sạch (No issues found)**; `flutter test` **45/45 pass** (A15 là 21/21); CI `Client tests` ghim **Flutter 3.47.3** trên `main`. *(Ghi chú cũ 18/12: 21/21 trên `origin/main` `994cf73`)* |
| 13 | `.env` không có trong repo (cả lịch sử) | `git log --all --oneline -- .env`; `git grep -i "JWT_SECRET" (git rev-list --all)` | ☑ | A – `git log --all -- .env` rỗng, không có `JWT_SECRET` trong toàn bộ lịch sử. Bổ sung 17/12/2026: B đã purge `admin-android/keystore*` (khóa ký cũ bị commit nhầm) khỏi toàn bộ lịch sử, thêm đúng `.gitignore`, tạo khóa mới và ký lại APK. Bổ sung 18/12/2026: C đã quét toàn bộ object/ref và xác nhận không có `.jks`/`key.properties` của Client trong lịch sử Git; khóa ký Client chỉ nằm ngoài repo (đã `.gitignore`). Bổ sung 24/12: `.env`/khóa ký không có trong repo/không có trong lịch sử Git (đã kiểm lại bằng `git log`/`git grep` toàn bộ ref); **API key Render cũ từng lộ trong log local: chủ repo tự thu hồi/rotate trên Render Dashboard** (không lưu key vào file/repo) |
| 14 | README đủ link API, tài khoản thử, cách chạy | Đọc `README.md` | ☑ | Đã bổ sung phần App Admin + đợt cải tiến: `README.md` cập nhật APK v1.1.0, 174 PNG + 18 tệp log/release-info, 14 bảng, 67 endpoint, slide và báo cáo cải tiến `docs/bao-cao-cai-tien-toan-dien.md` |
| 15 | Mỗi người ≥ 15 commit tài khoản riêng | `git shortlog -sne --no-merges origin/main` | ☑ | A – số hiện hành tại mốc `eaa4231` (24/12/2026, sau PR #26): **156 commit** trên `main` = 129 tác giả + 27 merge; **Quang 55 / Vinh 38 / Thành 36** (đã gộp alias trùng email), đều vượt xa mốc ≥ 15; đợt cải tiến đi qua PR #15–#26. *(Mốc trước `8cf6c6b`: 150 commit = 125 tác giả + 25 merge; Quang 51 / Vinh 38 / Thành 36. Mốc A15 sau PR #8 `b88f030`: Quang 40 / Vinh 31 / Thành 32; 103 tác giả + 9 merge = 112 commit)* |
| 16 | Báo cáo đủ 9 mục, có ERD + ≥ 25 ca kiểm thử | Đối chiếu `docs/` và báo cáo PDF | ☑ | A – `docs/bao-cao/BaoCao-INT4211-Nhom555.pdf` **33 trang** (mốc A15), đủ 9 mục, 3 sơ đồ (use case, ERD, kiến trúc), 12 ảnh; bản đầy đủ **94 trang**, 21 ảnh `PhuLuc-BaoCao-INT4211-Nhom555.pdf`; báo cáo Lab A15 **51 trang**. Đợt cải tiến: báo cáo tổng hợp `docs/bao-cao-cai-tien-toan-dien.md` + slide `docs/slide-bao-ve-555Rental.pptx`/`.pdf` (15 slide) + cập nhật `MoTa_CSDL_De12_Nhom555.docx` (14 bảng, 23 FK); kiểm thử **282 ca API + 39 ca migration + 45 test Flutter** (A15: 88 ca backend, 26 Admin, 10 Client, 21 test) |
| 17 | Video 5–8 phút, quay thật, có thuyết minh | Xem lại video trước khi nộp | ☑ | Video hiện có là **bản A15**: C – `docs/minh-chung/client-demo.mp4` (5:41, 1080×1920, 30 fps, thuyết minh TTS tiếng Việt, emulator Small Phone – Android 17 (API 37)); B – `docs/minh-chung/admin-demo.mp4` (2:25, 14 cảnh, TTS tiếng Việt, emulator Pixel 6 – Android 14 (API 34)). Đợt cải tiến: **chưa quay video mới** — minh chứng là 174 PNG Admin (+ 18 tệp log/release-info) và 17 ảnh Client bổ sung (`client-13..18c`); kịch bản quay bổ sung đã thêm vào `docs/kich-ban-video-admin.md`, `docs/kich-ban-video-client.md` |
| 18 | Gọi thử API 3 phút trước giờ demo | Mở `/health` + đăng nhập thử | ☑ | B – đã gọi thật 17/12: `/health` 200 (`"db":"ok"`), đăng nhập `chutro`/`quanly` OK, `quanly` gọi `/bao-cao/doanh-thu` → 403, số liệu báo cáo/công nợ khớp. Cập nhật 24/12: `/health` 200 lần gần nhất **2026-12-24T09:14:30Z**, production smoke 16/16 mục (chỉ đọc). Gọi dồn dập có thể bị **Cloudflare 429** → trước giờ demo chỉ gọi `/health` + đăng nhập thử khoảng 3 phút trước khi bảo vệ để đánh thức Render |

## Ghi chú riêng cho phần App Admin

- [x] Build `assembleDebug` thành công.
- [x] Build `assembleRelease` thành công, APK đã ký. Ký lại 17/12/2026 bằng khóa mới (sau khi thu hồi khóa cũ bị lộ trong lịch sử Git); build lại 18/12/2026 sau khi bỏ 2 dependency lifecycle không dùng – 6.068.453 bytes, SHA-256 `3E6796…E11B`, `apksigner verify` v2 đạt (bản A15).
- [x] **APK release hiện hành v1.1.0** (`versionCode=2`, `versionName=1.1.0`, `minSdk 24`, `targetSdk 37`) – **6.125.502 bytes**, SHA-256 `3D18659C7B8B5005B9BB068F915E47BAAE882D5736D2CBB685B32911D05DBD13`, chữ ký v2 hợp lệ cùng chứng thư `50a8f1…8f3c` (cùng khóa v1.0.0), `com.nhom555.rentaladmin`.
- [x] Kiểm tra `401` / `403` / `400` / `404` bằng API thật.
- [x] Có đủ **11 Fragment + 4 Activity (15 thành phần màn hình)**, 8 RecyclerView, 2 biểu đồ (A15: 12 màn hình).
- [x] `QUAN_LY` không thấy Tổng quan/doanh thu; drawer còn 6 mục: Lưu trú, Ghi chỉ số, Sự cố, Lịch xem phòng, Địa chỉ API, Đăng xuất — `QUAN_LY` duyệt được lưu trú, cập nhật được lịch xem, nhưng thao tác ảnh phòng nhận 403.
- [x] Lỗi 400 của ghi chỉ số được ánh xạ `chi_tiet.truong` về đúng ô nhập.
- [x] Xoay màn hình không tạo lại Activity (`configChanges`), giữ nguyên form/dialog và bộ lọc.
- [x] Dialog Ghi chỉ số dùng `layout-land/dialog_chi_so.xml` khi xoay ngang, lưu tạm chỉ số rồi mở lại — ảnh `14-xoay-ngang.png`.
- [x] Chụp 17 ảnh minh chứng A15 trên emulator Pixel 6 – Android 14 (API 34) → `docs/minh-chung/` (danh sách: `docs/minh-chung/README.md`). Ngày 18/12/2026 thay `02-dang-nhap.png` bằng ảnh đăng nhập thật và bổ sung `12b-bao-cao-cong-no.png` cho TC-A23.
- [x] Quay đoạn video phần Admin → `docs/minh-chung/admin-demo.mp4` (2:25, 14 cảnh, TTS tiếng Việt, emulator Pixel 6 – API 34) — bản A15, chưa quay video mới.
- [x] Cài APK trên emulator và tick mục 7, 10, 11 → `.\tools\minh-chung.ps1 -Cai`.
- [x] **Đợt cải tiến B1–B11 (v1.1.0):** 174 ảnh PNG + 17 tệp log + `release-info.txt` (= 18 tệp log/release-info) + README trong `docs/minh-chung/cai-tien-admin/` (tổng 193 tệp, 0 ảnh trùng byte); test trên **Pixel 6 – Android 15 (API 35)** + **Pixel_6_2 – Android 14 (API 34)** (8 ảnh `api34_b3_*` + `log-b3-api34_24_12.txt`), backend local PGlite dựng từ schema/seed (có fixture SQL); chi tiết `docs/bao-cao-cai-tien-admin.md`.

## Ghi chú riêng cho phần App Client

- [x] `flutter analyze` → **No issues found!** (`flutter analyze --no-fatal-infos`, chạy lại 24/12/2026).
- [x] `flutter test` → **45/45 pass** (A15: 21/21 pass — định dạng, model, form đăng nhập/đăng ký).
- [x] Build `flutter build apk --release` thành công; `apksigner verify` đạt, chữ ký `CN=Nguyen Pham Chi Thanh`. Bản hiện hành **v1.1.0** (`versionCode=2`): 58.291.727 bytes, SHA-256 `F8B009CA…201650E`, `vn.nhom555.rental_client`, ký v2 cùng chứng chỉ v1.0.0.
- [x] Kiểm tra `400` / `401` / `403` / `404` / `409` bằng `curl` trên API thật (bảng 7.4 trong `docs/bao-cao-muc-7-kiem-thu-client.md`).
- [x] **19 màn hình** (19 tệp màn hình), 5 tab `NavigationBar` + `Drawer`, `ListView.builder`, `Future` trong `initState` (A15: 18 màn hình).
- [x] Chống gửi trùng: cờ `_dangGui` ở app + `409` “Hóa đơn đang có giao dịch chờ chủ trọ xác nhận” ở backend.
- [x] Cài APK Client lên emulator Small Phone – Android 17 (API 37), 720×1280, đăng nhập `nguoithue01@555rental.vn` / `123456` (mục 8 – B kiểm tra giúp).
- [x] Chụp đủ 14 ảnh Client A15 (gồm `client-06-hoan-tac.png`, `client-05b-dat-lich.png`, `client-10b-bao-su-co.png`) → `docs/minh-chung/client-*.png`.
- [x] Quay video phần Client → `docs/minh-chung/client-demo.mp4` (5:41, 1080×1920, 30 fps, thuyết minh TTS tiếng Việt) — bản A15, chưa quay video mới.
- [x] Cảnh liên thông “Admin thêm phòng → Client thấy” (mục 9, phối hợp B): `15-lien-thong-admin.png` + `client-12-lien-thong.png`.
- [x] **Đợt cải tiến C1–C13:** **17 ảnh bổ sung** `client-13..18c` (tổng **31 ảnh `client-*`** gồm 14 A15 + 17 bổ sung): chip khu vực (`client-13`, `13b`), bộ sưu tập ảnh phòng (`14`, `14b`, `14c`, `14d`), lịch xem `DA_XEM` (`15`), khai báo/sửa/gửi lại lưu trú (`16`–`17c`), hợp đồng chấm dứt/bàn giao ẩn `DA_HUY` (`18`, `18b`, `18c`); biên bản smoke production khách (chỉ đọc) `docs/bien-ban-smoke-production-khach-20261224.md` đạt 16/16 mục.

## Cập nhật đợt cải tiến sau A15 (24/12/2026)

| # | Hạng mục | Trạng thái | Bằng chứng |
|---|---|---|---|
| A | CSDL 14 bảng / 23 khóa ngoại (thêm `nguoi_luu_tru`, `anh_phong`, `thong_bao` + cột mới) | ☑ | `backend/migrations/cai-tien.sql` idempotent; `npm run test:sql` đạt; `npm run test:migration` **39/39**; `MoTa_CSDL_De12_Nhom555.docx` đã cập nhật |
| B | Backend 67 endpoint (65 nghiệp vụ + `/health` + `GET /`), kiểm soát quyền ở backend | ☑ | `npm run test:api` **282/282**; Postman 11 folder/90 request JSON hợp lệ, phủ 67/67 endpoint; `backend/api.md` |
| C | App Admin v1.1.0 (B1–B11) | ☑ | `docs/bao-cao-cai-tien-admin.md`; 174 PNG + 18 tệp log/release-info; APK `6.125.502` B / `3D18659C…DBD13` |
| D | App Client v1.1.0 (C1–C13) | ☑ | `flutter analyze --no-fatal-infos` sạch, `flutter test` 45/45; 31 ảnh `client-*`; APK `58.291.727` B / `F8B009CA…201650E` |
| E | CI & production | ☑ | GitHub Actions: `Backend tests` (thêm bước `test:migration`, theo dõi cả thay đổi workflow) + `Client tests` (Flutter 3.47.3); production deploy `d3fda20` live `2026-12-24T04:38:46Z`, `/health` 200 lúc `2026-12-24T09:14:30Z`, smoke khách 16/16 mục |
| F | Tài liệu & slide bảo vệ | ☑ | `docs/bao-cao-cai-tien-toan-dien.md`; `docs/slide-bao-ve-555Rental.pptx` / `.pdf` (15 slide, có speaker notes); `docs/KichBanDemo.md`, Q&A, kịch bản video, `MoTa_CSDL_De12_Nhom555.docx` đã đồng bộ |
| G | Việc **chưa làm** (giữ trung thực) | ☐ | Thử phát mạng **4G** dự phòng; tập trọn vẹn **2 lượt** demo có bấm giờ; **quay video mới** cho đợt cải tiến; thông báo đẩy FCM; cổng thanh toán online; kiểm thử trên điện thoại thật |
| H | Việc chủ tài khoản tự làm | ☐ | **Thu hồi/rotate API key Render cũ trên Render Dashboard** (A7 — không lưu key vào file/repo); kiểm tra production sau đợt Cloudflare 429 trước buổi bảo vệ |

## Lệnh kiểm tra nhanh

```powershell
# 1. Health
curl.exe -i https://rental-nhom555-api.onrender.com/health

# 2. Không token
curl.exe -i https://rental-nhom555-api.onrender.com/hoa-don

# 3. Đăng nhập và gọi API sai vai trò
$body = '{"email":"quanly@555rental.vn","matKhau":"123456"}'
$token = (curl.exe -s -X POST https://rental-nhom555-api.onrender.com/auth/dang-nhap `
  -H "Content-Type: application/json" -d $body | ConvertFrom-Json).token
curl.exe -i https://rental-nhom555-api.onrender.com/bao-cao/doanh-thu `
  -H "Authorization: Bearer $token"

# 4. Backend: SQL + migration + API (282 ca)
cd backend
npm ci
npm run test:sql
npm run test:migration
npm run test:api

# 5. Client: analyze + 45 test
cd ..\client-flutter
flutter analyze --no-fatal-infos
flutter test

# 6. Kiểm tra .env trong lịch sử
git log --all --oneline -- .env
git grep -i "JWT_SECRET" (git rev-list --all)
```
