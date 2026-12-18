# Checklist 18 mục tự kiểm trước khi nộp

> In bảng này, cả nhóm tick từng dòng trước buổi bảo vệ. Cột “Ghi chú” ghi người chịu trách nhiệm và bằng chứng.

## Thứ tự thực hiện

1. **Ngay bây giờ (B)** – cài APK lên emulator, chụp ảnh cho mục 7, 10, 11. Không phụ thuộc C. **(đã xong)**
2. **Chờ C chốt app Client** – chụp cảnh liên thông “Admin thêm → Client thấy” cho mục 9 (đã chụp 13/12/2026).
3. **Video Admin (đã xong 14/12/2026) và video Client (đã xong 15/12/2026)** – `admin-demo.mp4` (2:25) quay trên emulator Pixel 6 – Android 14 (API 34), `client-demo.mp4` (5:41) quay trên emulator Small Phone – Android 17 (API 37). Video tổng 5–8 phút chỉ ghép thêm nếu cần.
4. **Trước hạn 1 ngày** – chạy `admin-android\tools\minh-chung.ps1 -KiemTra` để chắc đủ ảnh/video, rồi tick lại toàn bộ bảng.

> Video là việc cuối nhưng **không để sát hạn**: nếu C trễ, B vẫn quay phần B trước hạn 1 ngày và chỉ thu lại câu chuyển (“tiếp theo bạn C…”) sau, thay vì mất cả đoạn.

| # | Hạng mục kiểm tra | Cách kiểm tra | Trạng thái | Ghi chú |
|---|---|---|---|---|
| 1 | `/health` trả 200 từ máy khác | Mở `https://rental-nhom555-api.onrender.com/health` trên điện thoại/trình duyệt khác | ☑ | A – đã kiểm 29/11: `200 {"ok":true,"db":"ok"}` |
| 2 | Không token → 401 | Postman `GET /hoa-don` không header Authorization | ☑ | Đã kiểm tra: `401 {"loi":"Thiếu token đăng nhập"}` |
| 3 | Sai vai trò → 403 | Token `quanly` gọi `GET /bao-cao/doanh-thu` | ☑ | Đã kiểm tra: `403` |
| 4 | Supabase đang Active | Supabase Dashboard → Project status | ☑ | A – project hoạt động, `/health` trả `"db":"ok"` ngày 29/11 |
| 5 | `schema.sql` + `seed.sql` chạy trên CSDL trống | Tạo project Supabase mới → SQL Editor → chạy lần lượt | ☑ | A – `npm run test:sql` chạy sạch trên PostgreSQL nhúng (PGlite), không dùng extension riêng của Supabase |
| 6 | Dữ liệu mẫu đủ số lượng | Đếm: 3 khu, 60 phòng, 45 hợp đồng, 270 hóa đơn | ☑ | A – 3 khu / 60 phòng / 45 HĐ / 270 hóa đơn / 315 chỉ số / 234 thanh toán / 47 người dùng (log `test:sql`) |
| 7 | APK Admin cài máy thật, đăng nhập được | `cd admin-android; .\tools\minh-chung.ps1 -Cai` | ☑ | B – cài và đăng nhập **trên emulator Pixel 6 – API 34** (nhóm không có điện thoại thật, báo cáo ghi đúng thiết bị); ảnh `01-cai-apk.jpg` + `01b-cai-apk-thong-tin.png` (version 1.0.0). APK đã ký lại 17/12/2026 bằng khóa mới; 18/12/2026 gỡ bản cũ, cài lại và đăng nhập `chutro` thành công |
| 8 | APK Client cài máy thật, đăng nhập được | Theo hướng dẫn của C | ☑ | C – cài APK Client lên emulator Android 17 (API 37) và đăng nhập `nguoithue01@555rental.vn` thành công (ảnh `client-01-dang-nhap.png`; xem thêm cảnh liên thông ở mục 9) |
| 9 | Thêm ở Admin → hiện ở Client | Tạo phòng/khu mới ở Admin, mở Client tải lại | ☑ | B + C – thêm phòng `P999` ở Admin (ảnh `15-lien-thong-admin.png`), Client tải lại thấy “Phòng P999 … 3.000.000 đ · Còn trống” (ảnh `client-12-lien-thong.png`); đã xóa P999, số phòng vẫn 60 |
| 10 | Tắt Wi-Fi không văng | Bật chế độ máy bay, mở app, kéo xuống tải lại | ☑ | B – ảnh `13-mat-mang.png`: khối lỗi “Không tìm thấy máy chủ…” + nút THỬ LẠI, bật mạng lại tải được |
| 11 | Xoay màn hình không mất dữ liệu | Nhập form, xoay ngang/dọc | ☑ | B – ảnh `14-xoay-ngang.png`: dialog Ghi chỉ số giữ nguyên 1919 / 2100 / 180 / 190 khi xoay ngang rồi xoay dọc |
| 12 | `flutter analyze` sạch | `cd client-flutter && flutter analyze` | ☑ | C – chạy lại 18/12/2026 trên `origin/main` (`994cf73`, trước PR #8 chỉ sửa tài liệu): “No issues found! (ran in 6.8s)”; `flutter test` 21/21 pass |
| 13 | `.env` không có trong repo (cả lịch sử) | `git log --all --oneline -- .env`; `git grep -i "JWT_SECRET" (git rev-list --all)` | ☑ | A – `git log --all -- .env` rỗng, không có `JWT_SECRET` trong toàn bộ lịch sử. Bổ sung 17/12/2026: B đã purge `admin-android/keystore*` (khóa ký cũ bị commit nhầm) khỏi toàn bộ lịch sử, thêm đúng `.gitignore`, tạo khóa mới và ký lại APK. Bổ sung 18/12/2026: C đã quét toàn bộ object/ref và xác nhận không có `.jks`/`key.properties` của Client trong lịch sử Git; khóa ký Client chỉ nằm ngoài repo (đã `.gitignore`) |
| 14 | README đủ link API, tài khoản thử, cách chạy | Đọc `README.md` | ☑ | Đã bổ sung phần App Admin |
| 15 | Mỗi người ≥ 15 commit tài khoản riêng | `git shortlog -sne --no-merges origin/main` | ☑ | A – đối chiếu sau PR #8 (`origin/main` `b88f030`): Quang 40 (38 + 2 alias), Vinh 31 (30 + 1 alias), Thành 32 (29 + 2 alias `nguyenphamchithanh2005-pixel` + 1 alias `Nguyen Pham Chi Thanh`); tổng 103 commit tác giả không tính 9 commit merge (112 commit nếu tính cả merge). Các alias trùng email đã gộp khi đếm |
| 16 | Báo cáo đủ 9 mục, có ERD + ≥ 25 ca kiểm thử | Đối chiếu `docs/` và báo cáo PDF | ☑ | A – `docs/bao-cao/BaoCao-INT4211-Nhom555.pdf` 33 trang, đủ 9 mục, 3 sơ đồ (use case, ERD, kiến trúc), 12 ảnh; 88 ca backend + 36 ca app (26 Admin + 10 Client) + 21 test; bản đầy đủ 94 trang, 21 ảnh ở `PhuLuc-BaoCao-INT4211-Nhom555.pdf` (regenerate 18/12/2026, đã có `admin-bao-cao-cong-no.png` và cập nhật TC-A18/TC-A23) |
| 17 | Video 5–8 phút, quay thật, có thuyết minh | Xem lại video trước khi nộp | ☑ | C – đã có `docs/minh-chung/client-demo.mp4` (5:41, 1080×1920, 30 fps, thuyết minh TTS tiếng Việt, quay trên emulator Small Phone – Android 17 (API 37)); B – đã có `admin-demo.mp4` (2:25, 14 cảnh, thuyết minh TTS tiếng Việt, quay trên emulator Pixel 6 – Android 14 (API 34)) |
| 18 | Gọi thử API 3 phút trước giờ demo | Mở `/health` + đăng nhập thử | ☑ | B – đã gọi thật ngày 17/12/2026: `/health` 200 (`"db":"ok"`), đăng nhập `chutro`/`quanly` OK, `quanly` gọi `/bao-cao/doanh-thu` → 403, số liệu báo cáo/công nợ khớp. Trước giờ demo, A gọi lại `/health` + đăng nhập thử khoảng 3 phút trước khi bảo vệ để đánh thức Render |

## Ghi chú riêng cho phần App Admin

- [x] Build `assembleDebug` thành công.
- [x] Build `assembleRelease` thành công, APK đã ký. Ký lại 17/12/2026 bằng khóa mới (sau khi thu hồi khóa cũ bị lộ trong lịch sử Git); build lại 18/12/2026 sau khi bỏ 2 dependency lifecycle không dùng – 6.068.453 bytes, SHA-256 `3E6796…E11B`, `apksigner verify` v2 đạt.
- [x] Kiểm tra `401` / `403` / `400` / `404` bằng API thật.
- [x] Có đủ 12 màn hình, 8 RecyclerView, 2 biểu đồ.
- [x] `QUAN_LY` không thấy Tổng quan/doanh thu; chỉ còn Ghi chỉ số, Sự cố, Địa chỉ API, Đăng xuất.
- [x] Lỗi 400 của ghi chỉ số được ánh xạ `chi_tiet.truong` về đúng ô nhập.
- [x] Xoay màn hình không tạo lại Activity (`configChanges`), giữ nguyên form/dialog và bộ lọc.
- [x] Dialog Ghi chỉ số dùng `layout-land/dialog_chi_so.xml` khi xoay ngang, lưu tạm chỉ số rồi mở lại — ảnh `14-xoay-ngang.png`.
- [x] Chụp 17 ảnh minh chứng trên emulator Pixel 6 – Android 14 (API 34) cho báo cáo → `docs/minh-chung/` (danh sách: `docs/minh-chung/README.md`). Ngày 18/12/2026 thay `02-dang-nhap.png` bằng ảnh đăng nhập thật và bổ sung `12b-bao-cao-cong-no.png` cho TC-A23.
- [x] Quay đoạn video phần Admin → `docs/minh-chung/admin-demo.mp4` (2:25, 14 cảnh, TTS tiếng Việt, emulator Pixel 6 – API 34).
- [x] Cài APK trên emulator và tick mục 7, 10, 11 → `.\tools\minh-chung.ps1 -Cai`.

## Ghi chú riêng cho phần App Client

- [x] `flutter analyze` → **No issues found!**
- [x] `flutter test` → **21/21 pass** (định dạng, model, form đăng nhập/đăng ký).
- [x] Build `flutter build apk --release` thành công; `apksigner verify` đạt, chữ ký `CN=Nguyen Pham Chi Thanh`.
- [x] Kiểm tra `400` / `401` / `403` / `404` / `409` bằng `curl` trên API thật (bảng 7.4 trong `docs/bao-cao-muc-7-kiem-thu-client.md`).
- [x] 18 màn hình, 5 tab `NavigationBar` + `Drawer`, `ListView.builder`, `Future` trong `initState`.
- [x] Chống gửi trùng: cờ `_dangGui` ở app + `409` “Hóa đơn đang có giao dịch chờ chủ trọ xác nhận” ở backend.
- [x] Cài APK Client lên emulator Small Phone – Android 17 (API 37), 720×1280, đăng nhập `nguoithue01@555rental.vn` / `123456` (mục 8 – B kiểm tra giúp).
- [x] Chụp đủ 14 ảnh Client (gồm `client-06-hoan-tac.png`, `client-05b-dat-lich.png`, `client-10b-bao-su-co.png`) → `docs/minh-chung/client-*.png`.
- [x] Quay video phần Client → `docs/minh-chung/client-demo.mp4` (5:41, 1080×1920, 30 fps, thuyết minh TTS tiếng Việt).
- [x] Cảnh liên thông “Admin thêm phòng → Client thấy” (mục 9, phối hợp B): `15-lien-thong-admin.png` + `client-12-lien-thong.png`.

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

# 4. Kiểm tra .env trong lịch sử
git log --all --oneline -- .env
git grep -i "JWT_SECRET" (git rev-list --all)
```
