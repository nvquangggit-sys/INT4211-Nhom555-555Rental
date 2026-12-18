# KỊCH BẢN DEMO — BẢO VỆ ĐỒ ÁN INT4211 (12 phút)

**Nhóm:** Nhóm 555 — INT4211  **Đề số:** 12  **Tên hệ thống:** 555Rental — Hệ thống quản lý nhà trọ – phòng cho thuê

> Viết kịch bản này ra giấy và **tập ít nhất hai lần** trước buổi bảo vệ.
> Nhóm nào demo vấp gần như luôn là nhóm chưa từng chạy thử trọn vẹn một lượt.
>
> **Thành viên & vai trò:**
> - Nguyễn Việt Quang — 231A290134 — nhóm trưởng, thư ký; backend Node.js/Express + CSDL PostgreSQL (Supabase) + triển khai Render (48 route + `/health`, JWT/bcrypt, 88 ca kiểm thử backend), tích hợp Git
> - Trần Phước Vinh — 231A290104 — App Admin (Android native, Java + XML): 12 màn hình, 8 RecyclerView, 2 biểu đồ, Retrofit 2 + Gson, 26 ca kiểm thử, APK release, 17 ảnh + video phần Admin
> - Nguyễn Phạm Chí Thành — 231A010308 — App Client (Flutter, Dart) + route API phía khách (`khach.js`, 13 endpoint): 18 màn hình, 21 test tự động, 10 ca kiểm thử, APK release, 14 ảnh + video phần Client
>
> **Tài khoản demo:** `chutro@555rental.vn` / `123456` (Chủ trọ) — `nguoithue01@555rental.vn` / `123456` (Người thuê)

## Chuẩn bị trước khi vào phòng

| # | Việc | Ai lo | Xong? |
|---|---|---|---|
| 1 | Backend đã **thức** (Render ngủ sau 15 phút — gọi thử một API trước giờ bảo vệ 5 phút) | Nguyễn Việt Quang | ☑ Đã gọi `/health` lúc 12h43 ngày 18/12/2026 (`"ok":true,"db":"ok"`); trước giờ bảo vệ gọi lại trước 5 phút |
| 2 | Supabase chưa bị tạm dừng (đăng nhập dashboard kiểm tra, project ngủ sau 7 ngày không dùng) | Nguyễn Việt Quang | ☑ `/health` báo `"db":"ok"`, đăng nhập `chutro` + đọc 10 endpoint quản trị trả 200 ngày 18/12/2026 |
| 3 | Dữ liệu mẫu đã nạp: ít nhất 20 bản ghi, có tiếng Việt có dấu | Nguyễn Việt Quang | ☑ **1 008 dòng** trên 10 bảng (48 người dùng, 3 khu trọ, 60 phòng, 3 biểu giá, 45 hợp đồng, 318 chỉ số, 270 hóa đơn, 236 thanh toán, 15 sự cố, 10 lịch xem); xem `docs/minh-chung-a15/api-data-counts.txt` |
| 4 | Hai máy sẵn sàng: một chạy app Admin (Android), một chạy app Client (Flutter) | Trần Phước Vinh (Admin), Nguyễn Phạm Chí Thành (Client) | ☑ Emulator **Pixel 6** (Android 14, API 34, 1080×2400) chạy Admin; emulator **Pixel Tablet** (Android 14, API 34, 2560×1600) chạy Client; đã đăng nhập thử ngày 18/12/2026 |
| 5 | Cả hai app cài bản **release**, không phải bản chạy từ Android Studio | Trần Phước Vinh, Nguyễn Phạm Chí Thành | ☑ `dumpsys package`: `versionName=1.0.0`, `versionCode=1`, chữ ký v2; APK Admin 6 068 453 B (ký lại bằng khóa mới), APK Client 58 012 863 B; xem `docs/minh-chung-a15/release-install.txt` |
| 6 | Tài khoản đăng nhập đã gõ sẵn hoặc lưu sẵn — không gõ mật khẩu 20 ký tự trước lớp | Cả nhóm | ☑ App Admin có nút điền nhanh `Chủ trọ · chutro@555rental.vn`; App Client có nút `Điền` tài khoản thử `nguoithue01@555rental.vn`; đã bấm thử thành công cả hai app |
| 7 | Mạng dự phòng: phát 4G từ điện thoại, đã thử kết nối trước | Cả nhóm | ☐ Chưa thử 4G (máy demo là emulator trên laptop); sẽ thử phát 4G từ điện thoại thành viên trước buổi bảo vệ |
| 8 | Slide mở sẵn, repo GitHub mở sẵn một tab, Supabase mở sẵn một tab | Nguyễn Việt Quang | ☐ Repo GitHub, báo cáo đồ án `docs/bao-cao/BaoCao-INT4211-Nhom555.pdf` và báo cáo A15 `docs/bao-cao/BaoCao_LabA15-Nhom555.pdf` đã sẵn sàng; slide đang hoàn thiện, chốt trước 20/12/2026 |
| 9 | Tắt thông báo trên máy chiếu (Do Not Disturb) | Người trình bày | ☐ Bật Do Not Disturb / tắt thông báo Windows ngay trước khi vào phòng |

> Ghi chú trung thực: các mục đánh dấu ☐ là việc **chưa thực hiện** tại thời điểm chốt kịch bản
> (18/12/2026); nhóm phải làm xong trước buổi bảo vệ, không ghi sẵn là đã xong.

## Dàn bài 12 phút

| Phút | Nội dung | Người nói | Màn hình chiếu |
|---|---|---|---|
| 0–1 | Bài toán và ai là người dùng. Một câu thôi: "Hệ thống giải quyết việc quản lý nhà trọ – hợp đồng – điện nước – hóa đơn – sự cố cho chủ trọ và người thuê, thay sổ giấy và Excel." | Nguyễn Việt Quang | Slide 1–2 |
| 1–2 | Kiến trúc: 2 app + backend + CSDL. Chỉ một hình: App Admin (Android/Java) + App Client (Flutter) → REST API Node.js/Express trên Render → PostgreSQL (Supabase); xác thực JWT, mật khẩu bcrypt. | Nguyễn Việt Quang | Slide kiến trúc |
| 2–6 | **Demo app Admin**: đăng nhập `chutro@555rental.vn` → Tổng quan (60 phòng / 45 đã thuê / 9 trống / 6 đang sửa) → tạo một phòng mới `P999` (Khu trọ 555 Bình Thạnh, 25 m², 3.000.000 đ) → thấy `P999` xuất hiện trong danh sách phòng. | Trần Phước Vinh | Máy 1 — emulator Pixel 6 |
| 6–9 | **Demo app Client**: đăng nhập `nguoithue01@555rental.vn` → Trang chủ (2 việc cần xử lý, hóa đơn 10/2026 quá hạn 38 ngày còn nợ 1 904 800 đ) → Tìm phòng → thấy đúng phòng `P999` vừa tạo → mở chi tiết → đặt lịch xem phòng; sau đó mở Hóa đơn → chi tiết → màn thanh toán kèm ảnh biên lai. | Nguyễn Phạm Chí Thành | Máy 2 — emulator Pixel Tablet |
| 9–10 | Điểm nhấn kỹ thuật (gộp cả hai phía): **App Admin** — ghi chỉ số điện nước thông minh (tự lấy chỉ số đầu kỳ từ tháng gần nhất, chặn chỉ số nghịch bằng lỗi 400 đúng ô nhập, cảnh báo tăng vọt khi tiêu thụ > 150% trung bình 3 tháng trước) và phát hành hóa đơn hàng loạt trong một transaction (bỏ qua hợp đồng đã có hóa đơn tháng đó, đưa phòng thiếu chỉ số vào `thieu_chi_so` thay vì làm hỏng cả lô); **App Client** — đặt lịch xem phòng theo quy trình trạng thái, hủy lịch của tôi kèm Hoàn tác (SnackBar), hóa đơn hiển thị đủ 5 khoản + chỉ số, thanh toán kèm ảnh biên lai và chặn gửi trùng bằng cả cờ `_dangGui` ở app lẫn lỗi 409 ở backend | Nguyễn Việt Quang (Admin), Nguyễn Phạm Chí Thành (Client) | Mã nguồn `ChiSoFragment`, `HoaDonFragment`, `backend/src/routes/chu_tro.js`, `client-flutter/lib/ui/screens/booking_screen.dart`, `my_bookings_screen.dart`, `payment_screen.dart`; ảnh `docs/minh-chung/06-loi-400-dien-cuoi.png`, `07-canh-bao-tang-vot.png`, `08-phat-hanh-hoa-don.png`, `client-05b-dat-lich.png`, `client-06-hoan-tac.png`, `client-08-thanh-toan.png` |
| 10–11 | Phân công và số commit từng người: chiếu `git shortlog -sne --no-merges origin/main` và bảng chuẩn hoá sau A15: **Quang 40 / Vinh 31 / ChiThanh 32** (103 commit tác giả + 9 commit merge = 112; trước A15 là 29 / 31 / 29) | Nguyễn Việt Quang | Slide / terminal `git shortlog -sne --no-merges origin/main` |
| 11–12 | Hạn chế còn lại và hướng phát triển — nói thật: chỉ Android (Client không build web vì upload ảnh dùng `MultipartFile.fromPath`), demo trên emulator do nhóm không có điện thoại thật, Render Free ngủ 15 phút, chưa tích hợp cổng thanh toán tự động (xác nhận biên lai thủ công). Hướng phát triển: VNPay/MoMo, thông báo push, xuất hóa đơn PDF. | Nguyễn Phạm Chí Thành | Slide cuối |

## Quy tắc demo

1. **Đi một mạch từ Admin sang Client.** Tạo dữ liệu ở app Admin rồi mở app Client
   cho thấy nó hiện ra — đó là bằng chứng duy nhất rằng hai app thật sự dùng chung
   một backend. Chiếu hai app rời nhau không chứng minh được gì.
   - Mạch của nhóm: Admin thêm phòng `P999` → Client Tìm phòng thấy `P999` → Client đặt lịch xem `P999`.
2. **Không demo tính năng chưa chắc chắn.** Thà trình bày 5 tính năng chạy mượt
   còn hơn 10 tính năng trong đó có 2 cái crash.
   - 5 tính năng chốt: Admin Tổng quan → Admin thêm phòng → Client Tìm phòng/chi tiết → Client đặt lịch xem → Hóa đơn/thanh toán.
3. **Có sẵn ảnh chụp màn hình dự phòng** cho mọi bước. Mạng hỏng thì chuyển sang
   ảnh và nói tiếp, không đứng im sửa mã.
   - Dự phòng: `docs/minh-chung/03-tong-quan.png`, `15-lien-thong-admin.png`, `client-12-lien-thong.png`, `client-05-chi-tiet-phong.png`, `client-05b-dat-lich.png`, `client-07-hoa-don.png`, `client-08-thanh-toan.png`; video `admin-demo.mp4` (2:25) và `client-demo.mp4` (5:41).
4. **Đừng đọc mã trên máy chiếu.** Chỉ mở mã khi hội đồng hỏi, và biết trước
   tệp nào nằm ở đâu.
   - Mã nguồn chính: `backend/src/routes/chu_tro.js`, `backend/src/middleware/auth.js`, `backend/seed.sql`, `admin-android/app/src/main/java/com/nhom555/rentaladmin/`, `client-flutter/lib/`.
5. **Mỗi thành viên nói ít nhất một lượt** — hội đồng chấm điểm cá nhân.
   - Quang: phút 0–2, 9–11; Vinh: phút 2–6; Thành: phút 6–9, 11–12.

## Chi tiết thao tác từng phút

### Phút 0–2 — Mở đầu & kiến trúc (Nguyễn Việt Quang)

- Câu mở đầu (một câu): "555Rental giúp chủ trọ quản lý khu trọ, phòng, hợp đồng, chỉ số điện nước, hóa đơn và sự cố; người thuê tìm phòng, đặt lịch xem, xem hóa đơn và gửi thanh toán — tất cả trên cùng một backend."
- Chỉ vào hình kiến trúc: 2 app → REST API `/health`, `/auth/*`, 48 route nghiệp vụ → PostgreSQL Supabase; JWT + bcrypt; backend deploy Render.
- Nói rõ: "Backend production đang chạy tại `https://rental-nhom555-api.onrender.com`, `/health` báo `db: ok`."

### Phút 2–6 — Demo App Admin (Trần Phước Vinh, máy Pixel 6)

1. Mở app **555Rental Admin** (bản release, đã cài sẵn) — màn đăng nhập.
2. Bấm nút điền nhanh **"Chủ trọ · chutro@555rental.vn"** → bấm **ĐĂNG NHẬP**.
3. Màn **Tổng quan**: đọc to 60 phòng / 45 đã thuê / 9 trống / 6 đang sửa; 8 sự cố mới / 4 đang xử lý.
4. Mở menu → **Phòng** → chọn **Thêm phòng**: Khu trọ 555 Bình Thạnh, số phòng `P999`, diện tích `25`, giá thuê `3000000`, sức chứa `3` → **Lưu**.
5. Quay lại danh sách phòng, lọc/tìm `P999` → thấy phòng vừa tạo xuất hiện.
6. Nói: "Phòng `P999` vừa được ghi vào bảng `phong` trên Supabase qua API; lát nữa máy Client sẽ thấy đúng phòng này."
7. (Nếu còn thời gian) mở **Tổng quan** để thấy số phòng tăng lên 61.

**Ảnh dự phòng:** `docs/minh-chung-a15/a15-release-admin-dashboard.png` (Tổng quan thật 18/12/2026), `docs/minh-chung/15-lien-thong-admin.png` (Admin vừa thêm P999 trong video), `docs/minh-chung/admin-demo.mp4` cảnh 13.

### Phút 6–9 — Demo App Client (Nguyễn Phạm Chí Thành, máy Pixel Tablet)

1. Mở app **555Rental Khách** (bản release trên Pixel Tablet) — màn đăng nhập.
2. Bấm **Điền** tài khoản thử `nguoithue01@555rental.vn` → bấm **Đăng nhập**.
3. **Trang chủ**: "Chào buổi trưa, Nguyễn An" — chỉ banner "Bạn có 2 việc cần xử lý": Hóa đơn Tháng 10/2026 quá hạn 38 ngày còn nợ 1 904 800 đ; Hợp đồng phòng 101 còn 13 ngày.
4. Tab **Tìm phòng** → mở → thấy **Phòng P999** vừa tạo ở máy Admin (liên thông Admin → Client).
5. Mở chi tiết phòng P999 → bấm **Đặt lịch xem phòng** → chọn ngày/giờ → gửi → quay lại **Lịch xem phòng** thấy lịch vừa tạo.
6. Tab **Hóa đơn** → mở hóa đơn tháng 10/2026 → thấy 5 khoản (tiền phòng, điện, nước, rác, gửi xe) + chỉ số điện/nước → mở **Thanh toán** → chọn ảnh biên lai → gửi (nếu mạng chập: chuyển sang ảnh dự phòng).

**Ảnh dự phòng:** `docs/minh-chung-a15/a15-device2-client-home.png`, `docs/minh-chung-a15/a15-release-client-home.png`, `docs/minh-chung/client-12-lien-thong.png`, `docs/minh-chung/client-04-tim-phong.png`, `docs/minh-chung/client-05-chi-tiet-phong.png`, `docs/minh-chung/client-05b-dat-lich.png`, `docs/minh-chung/client-07-hoa-don.png`, `docs/minh-chung/client-08-thanh-toan.png`; video `client-demo.mp4` (5:41).

### Phút 9–10 — Điểm nhấn kỹ thuật (Nguyễn Việt Quang)

- Mở `backend/src/routes/chu_tro.js` đoạn ghi chỉ số / phát hành hóa đơn:
  - `POST /chi-so-dien-nuoc`: tự lấy chỉ số đầu kỳ từ tháng gần nhất; `dien_cuoi < dien_dau` → 400 đúng ô; trùng `(phong_id, thang)` → 409; tiêu thụ **> 150% trung bình 3 tháng trước** (tăng > 50%) → cảnh báo `DIEN_TANG_VOT`.
  - `POST /hoa-don/phat-hanh`: chạy trong **một transaction**; tạo `hoa_don` + 5 dòng `chi_tiet_hoa_don`; bỏ qua hợp đồng đã có hóa đơn tháng đó; phòng thiếu chỉ số đưa vào `thieu_chi_so` thay vì làm hỏng cả lô; lỗi giữa chừng → `ROLLBACK`.
- Chiếu ảnh `docs/minh-chung/07-canh-bao-tang-vot.png` (cảnh báo thật 581 kWh, +254,3%).
- Nhấn mạnh: phân quyền kiểm tra ở **backend** bằng `xacThuc` + `choPhep` (không chỉ ẩn nút ở app): `QUAN_LY` không được sửa biểu giá / xem doanh thu (403), `NGUOI_THUE` không gọi được API quản trị (403).

### Phút 10–11 — Phân công & số commit (Nguyễn Việt Quang)

- Chạy hoặc chiếu kết quả `git shortlog -sne --no-merges origin/main` + bảng chuẩn hoá trong `docs/PhanCong.md` (số sau A15, sau PR #8):
  - Nguyễn Việt Quang — **40** commit tác giả (29 trước A15 + 11 A15 thuộc PR #1–#4 và #8; 49 nếu tính cả 9 commit merge)
  - Trần Phước Vinh — **31** commit
  - Nguyễn Phạm Chí Thành — **32** commit (29 trước A15 + 3 commit thuộc PR #5–#7)
- Nói: tổng 103 commit tác giả + 9 commit merge = 112 commit trên `origin/main`; mỗi người đều vượt mốc ≥ 15 commit; ba người phụ trách ba phần (`backend/`, `admin-android/`, `client-flutter/`); các thay đổi A15 đi qua 8 nhánh + Pull Request (#1–#8; PR #5–#7 phía App Client, PR #8 chốt báo cáo A15), đã bật branch protection cho `main` (yêu cầu PR + 1 phê duyệt, chặn force-push/xóa nhánh — `docs/minh-chung-a15/branch-protection.json`), và đã gỡ một xung đột thật ở `docs/KichBanDemo.md` (PR #3/#4 — `xung-dot-*.txt`).

### Phút 11–12 — Hạn chế & hướng phát triển (Nguyễn Phạm Chí Thành)

- Hạn chế thật:
  - App Client chỉ build Android (không có web/desktop vì `http.MultipartFile.fromPath` không chạy trên web).
  - Nhóm không có điện thoại thật → kiểm thử trên emulator Pixel 6 & Pixel Tablet (Android 14, API 34); báo cáo ghi rõ, không nhận là máy thật.
  - Render Free ngủ sau 15 phút → lần gọi đầu có thể mất ~1 phút; app có timeout 90 giây và nút Thử lại.
  - Thanh toán chưa tích hợp cổng online: người thuê gửi ảnh biên lai, chủ trọ xác nhận thủ công.
- Hướng phát triển: tích hợp VNPay/MoMo, thông báo push khi có hóa đơn/sự cố, xuất hóa đơn PDF, bản web cho quản lý.

## Câu hỏi hội đồng hay hỏi — chuẩn bị trước câu trả lời

| Câu hỏi | Trả lời (ngắn, có bằng chứng) | Mở ra cho hội đồng xem |
|---|---|---|
| Mật khẩu lưu thế nào? | Băm bằng **bcrypt** (10 vòng) ở backend; CSDL chỉ chứa chuỗi băm `$2b$10$…`, không lưu mật khẩu thô. | Mở bảng `nguoi_dung` trên Supabase (cột `mat_khau_hash`) hoặc `backend/seed.sql` + `backend/src/routes/auth.js` (`bcrypt.compare`). |
| Nếu người dùng gõ dấu nháy đơn vào ô tìm kiếm? | Truy vấn dùng **tham số hoá** (`$1`, mảng `ts`), không nối chuỗi → dấu nháy chỉ là dữ liệu. | Mở `backend/src/routes/khach.js` đoạn `GET /phong` (các dòng `ILIKE $…`, `p.so_phong ILIKE ?`); gõ thử `' OR 1=1 --` trong ô tìm kiếm. |
| Ai được gọi API xóa? | Kiểm tra vai trò ở **backend**: middleware `xacThuc` + `choPhep('CHU_TRO')` trên route `DELETE`; `QUAN_LY`/`NGUOI_THUE` nhận **403**. Ẩn nút ở app chỉ là lớp giao diện. | Mở `backend/src/middleware/auth.js` và `backend/src/routes/chu_tro.js` dòng `router.delete('/khu-tro/:id', xacThuc, choPhep('CHU_TRO'), …)`; gọi thử bằng token `quanly`. |
| Dữ liệu tiếng Việt có dấu hiển thị thế nào? | Toàn bộ dùng UTF-8 từ PostgreSQL → JSON → app; dữ liệu thật có dấu "Khu trọ 555 Bình Thạnh", "Nguyễn Văn Chủ", "Hóa đơn tháng 10/2026". | Mở danh sách khu trọ / hóa đơn trên app hoặc gọi `GET /khu-tro`; xem `docs/minh-chung-a15/api-data-counts.txt`. |
| Người nào làm phần nào? | Quang: backend Node.js/Express + CSDL PostgreSQL + triển khai Render + 88 ca kiểm thử + báo cáo A15; Vinh: App Admin Android (12 màn hình, 26 ca kiểm thử, APK release); Thành: App Client Flutter + `khach.js` (18 màn hình, 21 test tự động, 10 ca kiểm thử, APK release). | Chạy `git shortlog -sne --no-merges --all` hoặc mở GitHub → Insights → Contributors; `docs/PhanCong.md` (mục 1.1 phân công chi tiết). |
| Ba người sửa chung một tệp thì xử lý xung đột ra sao? | **Đã xảy ra thật ở A15**: nhánh `docs/a15-kich-ban-vinh` và `docs/a15-kich-ban-thanh` cùng sửa dòng 9–10 "Điểm nhấn kỹ thuật" của `docs/KichBanDemo.md`. PR #3 (phía Admin) merge trước `5060d75`; nhánh Thành chạy `git pull --no-rebase origin main` lúc 12:55:35 ngày 18/12/2026 → Git báo `CONFLICT (content)` đúng dòng 40–44; nhóm **gộp cả hai ý** (không chọn một bên), kiểm tra `git diff --check` rỗng, commit merge `134b0e9` có 2 nhánh cha (`ca4f4b6` + `5060d75`), rồi merge PR #4 `8c7a7a2`. | `docs/minh-chung-a15/xung-dot-01-dau-xung-dot.txt`, `xung-dot-02-da-go.txt`, `xung-dot-03-lich-su-sau-khi-go.txt`, `git-history-graph.png`; PR #3 và #4 trên GitHub. |
| Nhóm có ai push thẳng vào `main` được không? | Đã bật **branch protection** cho `main`: bắt buộc Pull Request + 1 phê duyệt, bắt buộc giải quyết hội thoại, cấm force-push và xóa nhánh. `enforce_admins: false` để nhóm trưởng vẫn merge được PR cuối bằng quyền admin khi nhóm chỉ có một tài khoản GitHub thao tác thật; mọi thay đổi A15 đều đi qua PR #1–#8 (PR #5–#7 do tài khoản đồng đội Nguyễn Phạm Chí Thành thực hiện). | `docs/minh-chung-a15/branch-protection.json` (phản hồi GET thật từ GitHub API), `git-history.txt`. |
| App mất mạng thì sao? | Hiện trạng thái lỗi có nút **Thử lại**, không văng app; dữ liệu đã tải vẫn giữ. | Bật chế độ máy bay trên emulator rồi kéo tải lại; ảnh `docs/minh-chung/13-mat-mang.png` (Admin), `docs/minh-chung/client-11-mat-mang.png` (Client). |
| Render ngủ 15 phút thì sao? | Gọi `/health` trước 5 phút để đánh thức; app đặt timeout 90 giây và báo "máy chủ đang khởi động" + nút Thử lại. | Mở `backend/src/index.js` + `ApiClient` (timeout 90s) hoặc `docs/minh-chung/13-mat-mang.png`. |
| Dữ liệu mẫu bao nhiêu bản ghi? Có phải dữ liệu thật? | 1 008 dòng trong 10 bảng trên Supabase production (48 người dùng, 3 khu trọ, 60 phòng, 3 biểu giá, 45 hợp đồng, 318 chỉ số, 270 hóa đơn, 236 thanh toán, 15 sự cố, 10 lịch xem); có dấu tiếng Việt đầy đủ. | `docs/minh-chung-a15/api-data-counts.txt` và `GET /bao-cao/tong-quan`. |
| Vì sao gọi là "liên thông" Admin → Client? | Vì bản ghi tạo ở app Admin được ghi qua API vào cùng PostgreSQL, app Client đọc lại qua API và thấy ngay — không có bước copy dữ liệu nào. | Làm live: Admin thêm `P999` → Client Tìm phòng thấy `P999`; hoặc `docs/minh-chung/client-12-lien-thong.png`, `admin-demo.mp4` cảnh 13–14. |

## Chấm thử trong nhóm trước buổi bảo vệ

Cho một thành viên **không viết phần đó** đóng vai hội đồng và chấm theo thang
điểm trong đề bài. Phần nào dưới 70% thì sửa trước, đừng để hội đồng phát hiện.

| Lượt tập | Thời gian (dự kiến) | Người đóng vai hội đồng | Phần bị chấm | Ghi chú |
|---|---|---|---|---|
| Lần 1 | 20/12/2026, 20h00 | Nguyễn Việt Quang chấm phần Client; Trần Phước Vinh chấm phần Backend; Nguyễn Phạm Chí Thành chấm phần Admin | Cả 12 phút, bấm đồng hồ | Ghi lại phút bị vượt; sửa phần dưới 70% |
| Lần 2 | 21/12/2026, 20h00 | Đổi vai trò người chấm | Cả 12 phút + 7 câu Q&A | Mục tiêu ≤ 12:00, không vấp thao tác nào; chốt phương án dự phòng |

> Hai lượt tập trên là kế hoạch bắt buộc trước buổi bảo vệ; sau mỗi lượt ghi kết quả thật
> (thời lượng bấm giờ, lỗi gặp, cách sửa) vào bảng trên.

## Phụ lục: Danh sách minh chứng dùng trong buổi demo

| Bước demo | Ảnh / video dự phòng |
|---|---|
| Admin đăng nhập | `docs/minh-chung-a15/a15-release-admin-login.png` |
| Admin Tổng quan (60/45/9/6) | `docs/minh-chung-a15/a15-release-admin-dashboard.png`, `docs/minh-chung/03-tong-quan.png` |
| Admin thêm phòng P999 | `docs/minh-chung/15-lien-thong-admin.png`; `admin-demo.mp4` cảnh 13 (2:04–2:16) |
| Client đăng nhập + Trang chủ | `docs/minh-chung-a15/a15-device2-client-login.png`, `docs/minh-chung-a15/a15-device2-client-home.png`, `docs/minh-chung-a15/a15-release-client-home.png` |
| Client thấy P999 | `docs/minh-chung/client-12-lien-thong.png`; `admin-demo.mp4` cảnh 14 (2:16–2:25) |
| Client tìm phòng / chi tiết / đặt lịch | `docs/minh-chung/client-04-tim-phong.png`, `client-05-chi-tiet-phong.png`, `client-05b-dat-lich.png`, `client-06-hoan-tac.png` |
| Client hóa đơn / thanh toán | `docs/minh-chung/client-07-hoa-don.png`, `client-08-thanh-toan.png`, `client-11-mat-mang.png` |
| Điểm nhấn ghi chỉ số / cảnh báo | `docs/minh-chung/06-loi-400-dien-cuoi.png`, `07-canh-bao-tang-vot.png`, `08-phat-hanh-hoa-don.png`; `admin-demo.mp4` cảnh 3–5 (0:24–1:00) |
| Mất mạng | `docs/minh-chung/13-mat-mang.png`, `docs/minh-chung/client-11-mat-mang.png` |
| Video toàn phần | `docs/minh-chung/admin-demo.mp4` (2:25), `docs/minh-chung/client-demo.mp4` (5:41) |
| Lịch sử Git có nhánh merge | `docs/minh-chung-a15/git-history-graph.png`, `docs/minh-chung-a15/git-history.txt` |
| Xung đột thật đã gỡ | `docs/minh-chung-a15/xung-dot-01-dau-xung-dot.txt`, `xung-dot-02-da-go.txt`, `xung-dot-03-lich-su-sau-khi-go.txt` |
| Bảo vệ nhánh `main` | `docs/minh-chung-a15/branch-protection.json` |
| Báo cáo Lab A15 | `docs/bao-cao/BaoCao_LabA15-Nhom555.pdf` / `.docx` |
