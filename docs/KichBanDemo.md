# KỊCH BẢN DEMO — BẢO VỆ ĐỒ ÁN INT4211 (12 phút)

**Nhóm:** Nhóm 555 — INT4211  **Đề số:** 12  **Tên hệ thống:** 555Rental — Hệ thống quản lý nhà trọ – phòng cho thuê

> **Cập nhật 24/12/2026 (sau đợt cải tiến):** kịch bản giữ khung 12 phút và ghi rõ các số liệu mốc A15 (18/12/2026) làm lịch sử; số liệu hiện hành và thao tác cải tiến (B1–B11, C1–C13) được bổ sung trong từng mục. Tổng hợp đợt cải tiến xem `docs/bao-cao-cai-tien-toan-dien.md` và slide bảo vệ `docs/slide-bao-ve-555Rental.pptx` / `.pdf`.
>
> Viết kịch bản này ra giấy và **tập ít nhất hai lần** trước buổi bảo vệ.
> Nhóm nào demo vấp gần như luôn là nhóm chưa từng chạy thử trọn vẹn một lượt.
>
> **Thành viên & vai trò (số liệu hiện hành 24/12/2026):**
> - Nguyễn Việt Quang — 231A290134 — nhóm trưởng, thư ký; backend Node.js/Express + CSDL PostgreSQL (Supabase) + triển khai Render (67 endpoint = 65 nghiệp vụ + `/health` + `GET /`, JWT/bcrypt, 282 ca kiểm thử API + 39 ca migration, Postman 11 folder/90 request), tích hợp Git, báo cáo (mốc A15: 48 route + `/health`, 88 ca, 11 bảng)
> - Trần Phước Vinh — 231A290104 — App Admin (Android native, Java + XML): 11 Fragment + 4 Activity (15 thành phần màn hình), 8 RecyclerView, 2 biểu đồ, Retrofit 2 + Gson, 26 ca kiểm thử (A15) + cải tiến B1–B11, APK release v1.1.0, 17 ảnh A15 + 174 PNG + 18 tệp log/`release-info.txt` minh chứng cải tiến, video `admin-demo.mp4` (2:25, bản A15)
> - Nguyễn Phạm Chí Thành — 231A010308 — App Client (Flutter, Dart) + route API phía khách (`khach.js`, 17 endpoint): 19 màn hình, 45 test tự động, 10 ca kiểm thử (A15) + kiểm thử bổ sung C1–C13, APK release v1.1.0, 31 ảnh `client-*` (14 ảnh A15 + 17 ảnh bổ sung) + video bản A15 (mốc A15: 18 màn, 21 test, 13 endpoint)
>
> **Tài khoản demo:** `chutro@555rental.vn` / `123456` (Chủ trọ) — `quanly@555rental.vn` / `123456` (Quản lý — thử duyệt lưu trú, cập nhật lịch xem, và kiểm tra 403 khi thao tác ảnh phòng) — `nguoithue01@555rental.vn` / `123456` (Người thuê)

## Chuẩn bị trước khi vào phòng

| # | Việc | Ai lo | Xong? |
|---|---|---|---|
| 1 | Backend đã **thức** (Render ngủ sau 15 phút — gọi thử một API trước giờ bảo vệ 5 phút) | Nguyễn Việt Quang | ☑ Đã kiểm `/health` 200 (`"db":"ok"`) lần gần nhất `2026-12-24T09:14:30Z`; trước giờ bảo vệ gọi lại trước 5 phút. Lưu ý: gọi dồn dập có thể bị Cloudflare trả 429 → chờ vài giây rồi thử lại |
| 2 | Supabase chưa bị tạm dừng (đăng nhập dashboard kiểm tra, project ngủ sau 7 ngày không dùng) | Nguyễn Việt Quang | ☑ `/health` báo `"db":"ok"`, 14 bảng sau migration `cai-tien.sql`; đăng nhập thử `chutro`/`quanly`/`nguoithue01` trước giờ bảo vệ |
| 3 | Dữ liệu mẫu đã nạp: ít nhất 20 bản ghi, có tiếng Việt có dấu | Nguyễn Việt Quang | ☑ Seed hiện hành (14 bảng): 47 người dùng, 3 khu trọ đủ 3 khu vực, 60 phòng, 3 biểu giá, 45 hợp đồng, 315 chỉ số, 270 hóa đơn, 270 chi tiết, 60 ảnh đại diện, 6 lưu trú mẫu (3 `CHO_DUYET`), `thong_bao` trống sau seed. Production sau migration: 60 ảnh (1 ảnh/phòng), 0 lưu trú, 0 thông báo. *(Mốc A15: 1 008 dòng trên 10 bảng — `docs/minh-chung-a15/api-data-counts.txt`)* |
| 4 | Hai máy sẵn sàng: một chạy app Admin (Android), một chạy app Client (Flutter) | Trần Phước Vinh (Admin), Nguyễn Phạm Chí Thành (Client) | ☑ Emulator hiện hành: **Pixel 6** – Android 15 (API 35) và **Pixel_6_2** – Android 14 (API 34, dùng cho B3) chạy Admin; **Small Phone** – Android 17 (API 37), 720×1280 chạy Client; đã đăng nhập thử. *(A15: Pixel 6 – API 34 và Pixel Tablet – API 34)* |
| 5 | Cả hai app cài bản **release**, không phải bản chạy từ Android Studio | Trần Phước Vinh, Nguyễn Phạm Chí Thành | ☑ `dumpsys package`: `versionName=1.1.0`, `versionCode=2`, chữ ký v2; APK Admin `com.nhom555.rentaladmin` **6.125.502 B**, SHA-256 `3D18659C…DBD13`; APK Client `vn.nhom555.rental_client` **58.291.727 B**, SHA-256 `F8B009CA…201650E` (xem `README.md`, `docs/huong-dan-build-apk*.md`) |
| 6 | Tài khoản đăng nhập đã gõ sẵn hoặc lưu sẵn — không gõ mật khẩu 20 ký tự trước lớp | Cả nhóm | ☑ App Admin có nút điền nhanh `Chủ trọ · chutro@555rental.vn` (và `Quản lý · quanly@555rental.vn`); App Client có nút `Điền` tài khoản thử `nguoithue01@555rental.vn`; đã bấm thử thành công cả hai app |
| 7 | Mạng dự phòng: phát 4G từ điện thoại, đã thử kết nối trước | Cả nhóm | ☐ **Chưa thử 4G** (máy demo là emulator trên laptop); sẽ thử phát 4G từ điện thoại thành viên trước buổi bảo vệ |
| 8 | Slide mở sẵn, repo GitHub mở sẵn một tab, Supabase mở sẵn một tab | Nguyễn Việt Quang | ☑ Slide đã có: `docs/slide-bao-ve-555Rental.pptx` (15 slide 16:9, có speaker notes) và bản `.pdf`; repo GitHub, báo cáo `docs/bao-cao/BaoCao-INT4211-Nhom555.pdf`, báo cáo A15 `docs/bao-cao/BaoCao_LabA15-Nhom555.pdf`, báo cáo cải tiến `docs/bao-cao-cai-tien-toan-dien.md` đã sẵn sàng |
| 9 | Tắt thông báo trên máy chiếu (Do Not Disturb) | Người trình bày | ☐ Bật Do Not Disturb / tắt thông báo Windows ngay trước khi vào phòng |

> Ghi chú trung thực (cập nhật 24/12/2026): các mục đánh dấu ☐ — **thử mạng 4G**, **tập trọn vẹn 2 lượt có bấm giờ**, **quay video mới cho đợt cải tiến** — vẫn là việc **chưa thực hiện**; nhóm phải làm xong trước buổi bảo vệ, không ghi sẵn là đã xong. Hai video hiện có vẫn là bản A15; đợt cải tiến dùng 174 PNG + 17 ảnh Client bổ sung và kịch bản quay bổ sung trong `docs/kich-ban-video-admin.md`, `docs/kich-ban-video-client.md`.

## Dàn bài 12 phút

| Phút | Nội dung | Người nói | Màn hình chiếu |
|---|---|---|---|
| 0–1 | Bài toán và ai là người dùng. Một câu thôi: "Hệ thống giải quyết việc quản lý nhà trọ – hợp đồng – điện nước – hóa đơn – sự cố cho chủ trọ và người thuê, thay sổ giấy và Excel." | Nguyễn Việt Quang | Slide 1–2 |
| 1–2 | Kiến trúc: 2 app + backend + CSDL. Một hình: App Admin (Android/Java) + App Client (Flutter) → REST API Node.js/Express trên Render (67 endpoint, 14 bảng, 23 khóa ngoại) → PostgreSQL (Supabase); JWT + bcrypt; CI GitHub Actions. | Nguyễn Việt Quang | Slide 3–4 |
| 2–6 | **Demo app Admin**: đăng nhập `chutro@555rental.vn` → Tổng quan (60 phòng / 45 đã thuê / 9 trống / 6 đang sửa) → tạo phòng mới `P999` (Khu trọ 555 Bình Thạnh, 25 m², 3.000.000 đ). Nếu còn giờ: sửa khu trọ có **khu vực**; phòng có **bộ sưu tập ảnh** (tối đa 8 ảnh, chọn ảnh đại diện); **duyệt / từ chối lưu trú** (theo nhóm hoặc từng người, từ chối bắt buộc lý do; thử với `quanly`); lịch xem **`DA_XEM`** + người dẫn/ghi chú; **chuông thông báo** (polling 15 giây); hợp đồng **báo chấm dứt trước ≥ 7 ngày** (`CHO_CHAM_DUT`) và **bàn giao** (`DA_CHAM_DUT`, phòng về `TRONG`). | Trần Phước Vinh | Máy 1 — emulator Pixel 6 (API 35) / Pixel_6_2 (API 34) |
| 6–9 | **Demo app Client**: đăng nhập `nguoithue01@555rental.vn` → Trang chủ (2 việc cần xử lý, hóa đơn 10/2026 quá hạn 38 ngày còn nợ 1 904 800 đ) → Tìm phòng (**chip khu vực**) → thấy đúng phòng `P999` vừa tạo → chi tiết (**bộ sưu tập ảnh**, ưu tiên `anh_phong`, fallback `anh_url`) → đặt lịch xem → Hóa đơn → chi tiết → màn thanh toán kèm ảnh biên lai. Nếu còn giờ: lịch xem **`DA_XEM` + ghi chú**, **khai báo lưu trú** (gia đình / ở ghép, gửi lại khi bị từ chối), hợp đồng **chấm dứt/bàn giao** (ẩn `DA_HUY`, hiển thị `so_ngay_toi_mong_ket_thuc`). | Nguyễn Phạm Chí Thành | Máy 2 — emulator Small Phone (Android 17, API 37) |
| 9–10 | Điểm nhấn kỹ thuật: **Admin** — ghi chỉ số điện nước thông minh (tự lấy chỉ số đầu kỳ, chặn chỉ số nghịch bằng 400 đúng ô nhập, cảnh báo tăng vọt > 150% TB 3 tháng) và phát hành hóa đơn hàng loạt trong một transaction (`thieu_chi_so`); **CSDL/backend** — migration `cai-tien.sql` idempotent, 2 partial unique index (CCCD đang lưu trú, 1 ảnh đại diện/phòng), transaction duyệt lưu trú và chấm dứt 7 ngày + bàn giao; **Client** — hủy lịch kèm Hoàn tác, thanh toán chặn gửi trùng 2 lớp (`_dangGui` + 409). | Nguyễn Việt Quang (Admin/backend), Nguyễn Phạm Chí Thành (Client) | Slide 9–10; mã nguồn `ChiSoFragment`, `HoaDonFragment`, `backend/src/routes/chu_tro.js`, `backend/migrations/cai-tien.sql`, `client-flutter/lib/ui/screens/booking_screen.dart`, `payment_screen.dart`; ảnh `docs/minh-chung/06-loi-400-dien-cuoi.png`, `07-canh-bao-tang-vot.png`, `08-phat-hanh-hoa-don.png`, `client-05b-dat-lich.png`, `client-06-hoan-tac.png`, `client-08-thanh-toan.png` |
| 10–11 | Phân công và số commit từng người: chiếu `git shortlog -sne --no-merges origin/main` — hiện hành **156 commit** trên `main` tại `eaa4231` = 129 commit tác giả + 27 merge; **Quang 55 / Vinh 38 / Thành 36**; đợt cải tiến đi qua PR #15–#26. *(Mốc `8cf6c6b`: 150 commit = 125 tác giả + 25 merge; Quang 51 / Vinh 38 / Thành 36. Mốc A15: 112 commit = 103 tác giả + 9 merge; Quang 40 / Vinh 31 / Thành 32; PR #1–#8)* | Nguyễn Việt Quang | Slide 12 / terminal `git shortlog -sne --no-merges origin/main` |
| 11–12 | Hạn chế còn lại và hướng phát triển — nói thật: chưa có **FCM** (Admin chỉ polling foreground 15 giây + chuông/badge; Client nhắc hạn + badge); chỉ Android, demo trên emulator (không có điện thoại thật), chưa thử 4G, chưa tập trọn 2 lượt; Render Free ngủ 15 phút, Cloudflare có thể trả 429 khi gọi dồn dập; dữ liệu production sau migration còn mỏng (60 ảnh = 1 ảnh/phòng, 0 lưu trú, 0 thông báo); chưa tích hợp cổng thanh toán online (xác nhận biên lai thủ công), chưa xuất PDF; **video minh chứng vẫn là bản A15** (đợt cải tiến có 174 PNG + 17 ảnh Client bổ sung). Hướng phát triển: FCM, VNPay/MoMo/VietQR, xuất hóa đơn/hợp đồng PDF, bản web quản lý. | Nguyễn Phạm Chí Thành | Slide 13–14 |

## Quy tắc demo

1. **Đi một mạch từ Admin sang Client.** Tạo dữ liệu ở app Admin rồi mở app Client
   cho thấy nó hiện ra — đó là bằng chứng duy nhất rằng hai app thật sự dùng chung
   một backend. Chiếu hai app rời nhau không chứng minh được gì.
   - Mạch của nhóm: Admin thêm phòng `P999` → Client Tìm phòng thấy `P999` → Client đặt lịch xem `P999`.
   - Mạch cải tiến (nếu còn giờ): Admin duyệt/từ chối lưu trú hoặc đánh dấu lịch xem `DA_XEM` → Client tải lại thấy trạng thái + ghi chú tương ứng; Admin báo chấm dứt/bàn giao hợp đồng → Client thấy trạng thái mới và số ngày còn lại.
2. **Không demo tính năng chưa chắc chắn.** Thà trình bày 5 tính năng chạy mượt
   còn hơn 10 tính năng trong đó có 2 cái crash.
   - 5 tính năng chốt: Admin Tổng quan → Admin thêm phòng → Client Tìm phòng/chi tiết → Client đặt lịch xem → Hóa đơn/thanh toán.
   - Thao tác cải tiến ưu tiên khi còn giờ: duyệt lưu trú, ảnh phòng, `DA_XEM`, báo chấm dứt/bàn giao (đều đã có ảnh/log minh chứng trong `docs/minh-chung/cai-tien-admin/` và `client-13..18c`).
3. **Có sẵn ảnh chụp màn hình dự phòng** cho mọi bước. Mạng hỏng thì chuyển sang
   ảnh và nói tiếp, không đứng im sửa mã.
   - Dự phòng A15: `docs/minh-chung/03-tong-quan.png`, `15-lien-thong-admin.png`, `client-12-lien-thong.png`, `client-05-chi-tiet-phong.png`, `client-05b-dat-lich.png`, `client-07-hoa-don.png`, `client-08-thanh-toan.png`; video `admin-demo.mp4` (2:25) và `client-demo.mp4` (5:41) — bản A15.
   - Dự phòng cải tiến: `docs/minh-chung/cai-tien-admin/b1_02_dialog_duyet_nhom_gia_dinh.png`, `b1_06_sau_tu_choi_o_ghep.png`, `b4_*` (ảnh phòng), `b6_*` (lịch xem `DA_XEM`), `b7_*`–`b9_*` (thông báo/polling), `b10_06_sau_bao_cham_dut_cho_ban_giao.png`, `b10_08_xac_nhan_ban_giao.png`; Client `client-13-chip-khu-vuc.png`, `client-14-bo-suu-tap-anh-phong.png`, `client-15-lich-xem-da-xem.png`, `client-16-khai-bao-luu-tru.png`, `client-18b-hop-dong-cho-cham-dut.png`; slide `docs/slide-bao-ve-555Rental.pdf`.
4. **Đừng đọc mã trên máy chiếu.** Chỉ mở mã khi hội đồng hỏi, và biết trước
   tệp nào nằm ở đâu.
   - Mã nguồn chính: `backend/src/routes/chu_tro.js`, `backend/src/routes/khach.js`, `backend/src/middleware/auth.js`, `backend/migrations/cai-tien.sql`, `backend/seed.sql`, `admin-android/app/src/main/java/com/nhom555/rentaladmin/`, `client-flutter/lib/`.
5. **Mỗi thành viên nói ít nhất một lượt** — hội đồng chấm điểm cá nhân.
   - Quang: phút 0–2, 9–11; Vinh: phút 2–6; Thành: phút 6–9, 11–12.

## Chi tiết thao tác từng phút

### Phút 0–2 — Mở đầu & kiến trúc (Nguyễn Việt Quang)

- Câu mở đầu (một câu): "555Rental giúp chủ trọ quản lý khu trọ, phòng, hợp đồng, chỉ số điện nước, hóa đơn và sự cố; người thuê tìm phòng, đặt lịch xem, xem hóa đơn và gửi thanh toán — tất cả trên cùng một backend."
- Chỉ vào hình kiến trúc: 2 app → REST API (67 endpoint = 65 nghiệp vụ + `/health` + `GET /`; trong đó 17 endpoint phía khách ở `khach.js`) → PostgreSQL Supabase (14 bảng, 23 khóa ngoại); JWT + bcrypt; backend deploy Render; CI GitHub Actions (`Backend tests`, `Client tests`).
- Nói rõ: "Backend production đang chạy tại `https://rental-nhom555-api.onrender.com`, `/health` báo `db: ok` (kiểm gần nhất 24/12/2026); CSDL đã chạy migration `cai-tien.sql` lên 14 bảng mà không xóa dữ liệu cũ."

### Phút 2–6 — Demo App Admin (Trần Phước Vinh, máy Pixel 6)

1. Mở app **555Rental Admin** (bản release v1.1.0, đã cài sẵn) — màn đăng nhập.
2. Bấm nút điền nhanh **"Chủ trọ · chutro@555rental.vn"** → bấm **ĐĂNG NHẬP**.
3. Màn **Tổng quan**: đọc to 60 phòng / 45 đã thuê / 9 trống / 6 đang sửa; 8 sự cố mới / 4 đang xử lý.
4. Mở menu → **Phòng** → chọn **Thêm phòng**: Khu trọ 555 Bình Thạnh, số phòng `P999`, diện tích `25`, giá thuê `3000000`, sức chứa `3` → **Lưu**.
5. Quay lại danh sách phòng, lọc/tìm `P999` → thấy phòng vừa tạo xuất hiện.
6. Nói: "Phòng `P999` vừa được ghi vào bảng `phong` trên Supabase qua API; lát nữa máy Client sẽ thấy đúng phòng này."
7. (Nếu còn thời gian) mở **Tổng quan** để thấy số phòng tăng lên 61.
8. **(Cải tiến) Khu vực:** mở **Khu trọ** → sửa/tạo khu trọ thấy trường **Khu vực** bắt buộc (`Bình Thạnh`, `Thủ Đức`, `Gò Vấp`); để trống → báo lỗi tại ô nhập; lưu thành công → Client lọc chip khu vực thấy đúng.
9. **(Cải tiến) Ảnh phòng:** mở chi tiết một phòng có nhiều ảnh → thấy bộ sưu tập tối đa **8 ảnh** (≤ 5 MB, JPG/PNG/WEBP, từ chối GIF), chọn **ảnh đại diện**, xóa ảnh; ảnh tải qua `GET /phong/:id` (mảng `anh_phong`), không có route `GET /phong/:id/anh`. Với vai trò `quanly`: chỉ xem ảnh, thêm/sửa/xóa nhận **403**.
10. **(Cải tiến) Lưu trú:** mở **Lưu trú** → có nhóm `CHO_DUYET` → **Duyệt cả nhóm** hoặc duyệt từng người; thử **Từ chối** khi để trống lý do → báo lỗi bắt buộc; nhập lý do → trạng thái `TU_CHOI`, CCCD được giải phóng; **Ngừng lưu trú** → `DA_ROI`.
11. **(Cải tiến) Lịch xem:** mở **Lịch xem phòng** → đánh dấu `DA_XEM` cho lịch đã `DA_XAC_NHAN` (không cho từ `CHO_XAC_NHAN`); nhập **người dẫn** (`nguoi_dan_id`) và **ghi chú** ≤ 500 ký tự. Đăng nhập `quanly@555rental.vn` để thấy `QUAN_LY` cũng cập nhật được lịch xem.
12. **(Cải tiến) Thông báo:** để ý **chuông + badge** trên thanh tiêu đề; chờ ≤ 15 giây (polling foreground) hoặc mở màn Thông báo → đánh dấu đã đọc từng thông báo / tất cả. Nói rõ: **chưa dùng FCM**, đóng app thì không nhận.
13. **(Cải tiến) Hợp đồng:** mở hợp đồng `HIEU_LUC` → **Báo chấm dứt**: nhập lý do, ngày mong kết thúc phải **≥ hôm nay + 7 ngày** (datepicker chặn ngày nhỏ hơn) → `CHO_CHAM_DUT`; đến ngày → nút **Bàn giao** bật → xác nhận → `DA_CHAM_DUT`, phòng về `TRONG` nếu không còn hợp đồng hiệu lực. (Có thể chỉ chiếu ảnh `b10_*` nếu hết giờ.)

**Ảnh dự phòng:** `docs/minh-chung-a15/a15-release-admin-dashboard.png` (Tổng quan thật 18/12/2026), `docs/minh-chung/15-lien-thong-admin.png` (Admin vừa thêm P999 trong video), `docs/minh-chung/admin-demo.mp4` cảnh 13; cải tiến: `docs/minh-chung/cai-tien-admin/` (174 PNG + 18 tệp log/release-info — xem `docs/minh-chung/cai-tien-admin/README.md`).

### Phút 6–9 — Demo App Client (Nguyễn Phạm Chí Thành, máy Small Phone)

1. Mở app **555Rental Khách** (bản release v1.1.0 trên emulator Small Phone – Android 17 API 37) — màn đăng nhập.
2. Bấm **Điền** tài khoản thử `nguoithue01@555rental.vn` → bấm **Đăng nhập**.
3. **Trang chủ**: "Chào buổi trưa, Nguyễn An" — chỉ banner "Bạn có 2 việc cần xử lý": Hóa đơn Tháng 10/2026 quá hạn 38 ngày còn nợ 1 904 800 đ; Hợp đồng phòng 101 còn 13 ngày.
4. Tab **Tìm phòng** → mở → thấy **Phòng P999** vừa tạo ở máy Admin (liên thông Admin → Client).
5. Mở chi tiết phòng P999 → bấm **Đặt lịch xem phòng** → chọn ngày/giờ → gửi → quay lại **Lịch xem phòng** thấy lịch vừa tạo.
6. Tab **Hóa đơn** → mở hóa đơn tháng 10/2026 → thấy 5 khoản (tiền phòng, điện, nước, rác, gửi xe) + chỉ số điện/nước → mở **Thanh toán** → chọn ảnh biên lai → gửi (nếu mạng chập: chuyển sang ảnh dự phòng).
7. **(Cải tiến) Chip khu vực:** ở Tìm phòng, bấm chip khu vực (Bình Thạnh / Thủ Đức / Gò Vấp) → danh sách lọc đúng theo `khuVuc` từ `GET /khu-vuc` (dữ liệu có tên chứa `%`/`_` vẫn lọc đúng, không hiểu nhầm wildcard).
8. **(Cải tiến) Bộ sưu tập ảnh:** chi tiết phòng ưu tiên mảng `anh_phong` từ `GET /phong/:id`; phòng cũ chưa có `anh_phong` thì fallback `anh_url`; vuốt xem ảnh 2, 3…; phòng chưa có ảnh hiện placeholder.
9. **(Cải tiến) Lịch xem & lưu trú:** mở Lịch xem → lịch vừa được Admin đánh dấu hiện **`DA_XEM`** kèm người dẫn và ghi chú; mở **Khai báo lưu trú** → danh sách + form khai báo (hộ gia đình / ở ghép), theo dõi `CHO_DUYET → DA_DUYET / TU_CHOI`, gửi lại khi bị từ chối.
10. **(Cải tiến) Hợp đồng:** mở Hợp đồng → thấy ngày báo chấm dứt, ngày mong kết thúc, **số ngày còn lại** (`so_ngay_toi_mong_ket_thuc`), trạng thái bàn giao; hợp đồng `DA_HUY` bị ẩn mặc định; ngày hiển thị thống nhất `YYYY-MM-DD`.

**Ảnh dự phòng:** `docs/minh-chung-a15/a15-device2-client-home.png`, `docs/minh-chung-a15/a15-release-client-home.png`, `docs/minh-chung/client-12-lien-thong.png`, `docs/minh-chung/client-04-tim-phong.png`, `docs/minh-chung/client-05-chi-tiet-phong.png`, `docs/minh-chung/client-05b-dat-lich.png`, `docs/minh-chung/client-07-hoa-don.png`, `docs/minh-chung/client-08-thanh-toan.png`; cải tiến: `client-13-chip-khu-vuc.png`, `client-13b-chip-khu-vuc-binh-thanh.png`, `client-14-bo-suu-tap-anh-phong.png`, `client-14b-bo-suu-tap-anh-phong-trang-2.png`, `client-15-lich-xem-da-xem.png`, `client-16-khai-bao-luu-tru.png`, `client-16b-khai-bao-luu-tru-tu-choi.png`, `client-17b-form-sua-luu-tru-thanh-vien.png`, `client-18-hop-dong-hieu-luc.png`, `client-18b-hop-dong-cho-cham-dut.png`, `client-18c-hop-dong-da-cham-dut.png`; video `client-demo.mp4` (5:41, bản A15).

### Phút 9–10 — Điểm nhấn kỹ thuật (Nguyễn Việt Quang)

- Mở `backend/src/routes/chu_tro.js` đoạn ghi chỉ số / phát hành hóa đơn:
  - `POST /chi-so-dien-nuoc`: tự lấy chỉ số đầu kỳ từ tháng gần nhất; `dien_cuoi < dien_dau` → 400 đúng ô; trùng `(phong_id, thang)` → 409; tiêu thụ **> 150% trung bình 3 tháng trước** (tăng > 50%) → cảnh báo `DIEN_TANG_VOT`.
  - `POST /hoa-don/phat-hanh`: chạy trong **một transaction**; tạo `hoa_don` + 5 dòng `chi_tiet_hoa_don`; bỏ qua hợp đồng đã có hóa đơn tháng đó; phòng thiếu chỉ số đưa vào `thieu_chi_so` thay vì làm hỏng cả lô; lỗi giữa chừng → `ROLLBACK`.
- Chiếu ảnh `docs/minh-chung/07-canh-bao-tang-vot.png` (cảnh báo thật 581 kWh, +254,3%).
- Nhấn mạnh phân quyền kiểm tra ở **backend** bằng `xacThuc` + `choPhep` (không chỉ ẩn nút ở app): `QUAN_LY` không được sửa biểu giá / xem doanh thu (403), không được sửa ảnh phòng (403), nhưng được duyệt lưu trú và cập nhật lịch xem theo khu được phân công; `NGUOI_THUE` không gọi được API quản trị (403).
- **(Cải tiến) CSDL:** mở `backend/migrations/cai-tien.sql`:
  - Idempotent (`IF NOT EXISTS`, `ADD COLUMN IF NOT EXISTS`), không xóa bảng/cột/dữ liệu cũ; backfill `khu_vuc` cho 3 khu và 60 ảnh đại diện từ `phong.anh_url`; 39 ca `test:migration` chạy trước/sau migration khẳng định dữ liệu cũ giữ nguyên.
  - **Partial unique index**: `uq_nguoi_luu_tru_cccd_dang_o` trên `nguoi_luu_tru(cccd) WHERE trang_thai IN ('CHO_DUYET','DA_DUYET')` — một CCCD chỉ được khai báo/đang ở một nơi, `TU_CHOI`/`DA_ROI` giải phóng CCCD; `uq_anh_phong_dai_dien` trên `anh_phong(phong_id) WHERE la_dai_dien` — mỗi phòng tối đa một ảnh đại diện.
  - **Transaction** duyệt/từ chối lưu trú (cả nhóm hoặc từng người, từ chối bắt buộc lý do) và chấm dứt → bàn giao: chỉ `CHU_TRO` sở hữu khu, hợp đồng `HIEU_LUC`, ngày mong kết thúc ≥ hôm nay + 7 ngày → `CHO_CHAM_DUT`; bàn giao khi đến ngày → `DA_CHAM_DUT`, phòng về `TRONG` nếu không còn hợp đồng hiệu lực; thông báo sinh cùng transaction.
  - **Thông báo**: bảng `thong_bao` + endpoint `GET /thong-bao`, `/khong-doc`, `PATCH /:id/doc`, `/doc-tat-ca`; App Admin polling foreground 15 giây (chưa FCM).

### Phút 10–11 — Phân công & số commit (Nguyễn Việt Quang)

- Chạy hoặc chiếu kết quả `git shortlog -sne --no-merges origin/main` (số hiện hành tại `eaa4231`, 24/12/2026, sau PR #26):
  - Nguyễn Việt Quang — **55** commit tác giả
  - Trần Phước Vinh — **38** commit tác giả
  - Nguyễn Phạm Chí Thành — **36** commit tác giả
  - Tổng **156 commit** trên `main` = **129 commit tác giả + 27 commit merge**; ba người đều vượt xa mốc ≥ 15 commit; mỗi người phụ trách một phần (`backend/`, `admin-android/`, `client-flutter/`).
  - *(Mốc trước đó `8cf6c6b`: 150 commit = 125 tác giả + 25 merge; Quang 51 / Vinh 38 / Thành 36.)*
- Nói: đợt cải tiến sau A15 đi qua **PR #15–#26** (backend, Admin, Client, lọc sạn, Postman 90 request, ghim Flutter 3.47.3, đồng bộ tài liệu/CI #22–#24, PR #25 chốt tài liệu – slide – MoTa CSDL – CI, PR #26 docs-only sửa bố cục MoTa CSDL + đồng bộ mốc `/health`); vẫn giữ branch protection (bắt buộc PR + 1 phê duyệt, chặn force-push/xóa nhánh — `docs/minh-chung-a15/branch-protection.json`) và quy trình nhánh riêng → PR → CI xanh → merge.
- *(Mốc A15 — lịch sử): 112 commit = 103 tác giả + 9 merge; Quang 40 / Vinh 31 / Thành 32; PR #1–#8; đã xử lý một xung đột thật ở `docs/KichBanDemo.md` (PR #3/#4 — `xung-dot-*.txt`).*

### Phút 11–12 — Hạn chế & hướng phát triển (Nguyễn Phạm Chí Thành)

- Hạn chế thật (ghi trung thực trong báo cáo, checklist và kịch bản):
  - **Chưa có thông báo đẩy FCM**: App Admin chỉ polling foreground 15 giây + chuông/badge (đóng app không nhận); App Client chỉ nhắc hạn + badge trên AppBar, chưa có màn thông báo riêng.
  - **Video minh chứng vẫn là bản A15**: `admin-demo.mp4` (2:25) và `client-demo.mp4` (5:41); đợt cải tiến đã có 174 PNG + 17 ảnh Client bổ sung và kịch bản quay bổ sung, chưa quay video mới.
  - **Dữ liệu production sau migration còn mỏng**: 60 ảnh (1 ảnh/phòng), 0 lưu trú, 0 thông báo; các nhánh nhiều ảnh / lưu trú / thông báo được kiểm chứng trên backend local PGlite + test tự động.
  - Nhóm không có điện thoại thật → chỉ kiểm thử trên emulator (Pixel 6 API 35, Pixel_6_2 API 34; Small Phone API 37); **chưa thử mạng 4G** và **chưa tập trọn vẹn 2 lượt demo có bấm giờ**.
  - Render Free ngủ sau 15 phút → lần gọi đầu có thể mất ~1 phút; app có timeout 90 giây và nút Thử lại; Cloudflare có thể trả **429** khi gọi dồn dập → chờ vài giây rồi thử lại.
  - Thanh toán chưa tích hợp cổng online: người thuê gửi ảnh biên lai, chủ trọ xác nhận thủ công; chưa xuất hóa đơn/hợp đồng PDF; App Client chỉ build Android.
- Hướng phát triển: FCM thay polling, tích hợp VNPay/MoMo/VietQR, xuất hóa đơn/hợp đồng PDF, bản web cho quản lý, bổ sung dữ liệu production (nhiều ảnh, lưu trú, thông báo) và kiểm thử trên điện thoại thật + mạng 4G.

## Câu hỏi hội đồng hay hỏi — chuẩn bị trước câu trả lời

| Câu hỏi | Trả lời (ngắn, có bằng chứng) | Mở ra cho hội đồng xem |
|---|---|---|
| Mật khẩu lưu thế nào? | Băm bằng **bcrypt** (10 vòng) ở backend; CSDL chỉ chứa chuỗi băm `$2b$10$…`, không lưu mật khẩu thô. | Mở bảng `nguoi_dung` trên Supabase (cột `mat_khau_hash`) hoặc `backend/seed.sql` + `backend/src/routes/auth.js` (`bcrypt.compare`). |
| Nếu người dùng gõ dấu nháy đơn vào ô tìm kiếm? | Truy vấn dùng **tham số hoá** (`$1`, mảng `ts`), không nối chuỗi → dấu nháy chỉ là dữ liệu. | Mở `backend/src/routes/khach.js` đoạn `GET /phong` (các dòng `ILIKE $…`, `p.so_phong ILIKE ?`); gõ thử `' OR 1=1 --` trong ô tìm kiếm. |
| Ai được gọi API xóa? | Kiểm tra vai trò ở **backend**: middleware `xacThuc` + `choPhep('CHU_TRO')` trên route `DELETE`; `QUAN_LY`/`NGUOI_THUE` nhận **403**. Ẩn nút ở app chỉ là lớp giao diện. | Mở `backend/src/middleware/auth.js` và `backend/src/routes/chu_tro.js` dòng `router.delete('/khu-tro/:id', xacThuc, choPhep('CHU_TRO'), …)`; gọi thử bằng token `quanly`. |
| Dữ liệu tiếng Việt có dấu hiển thị thế nào? | Toàn bộ dùng UTF-8 từ PostgreSQL → JSON → app; dữ liệu thật có dấu "Khu trọ 555 Bình Thạnh", "Nguyễn Văn Chủ", "Hóa đơn tháng 10/2026". | Mở danh sách khu trọ / hóa đơn trên app hoặc gọi `GET /khu-tro`; xem `docs/minh-chung-a15/api-data-counts.txt`. |
| Người nào làm phần nào? | Quang: backend Node.js/Express + CSDL PostgreSQL + triển khai Render + **67 endpoint, 282 ca API + 39 ca migration**, Postman 90 request, báo cáo; Vinh: App Admin Android (**11 Fragment + 4 Activity**, 26 ca A15 + B1–B11, 174 PNG, APK v1.1.0); Thành: App Client Flutter + `khach.js` (17 endpoint, **19 màn**, 45 test, 10 ca A15 + C1–C13, APK v1.1.0). | Chạy `git shortlog -sne --no-merges --all` hoặc mở GitHub → Insights → Contributors; `docs/PhanCong.md` (mục 1.1 phân công chi tiết; số commit tại `eaa4231` là 55/38/36; mốc `8cf6c6b` là 51/38/36; A15 là 40/31/32). |
| Ba người sửa chung một tệp thì xử lý xung đột ra sao? | **Đã xảy ra thật ở A15**: nhánh `docs/a15-kich-ban-vinh` và `docs/a15-kich-ban-thanh` cùng sửa dòng 9–10 "Điểm nhấn kỹ thuật" của `docs/KichBanDemo.md`. PR #3 (phía Admin) merge trước `5060d75`; nhánh Thành chạy `git pull --no-rebase origin main` lúc 12:55:35 ngày 18/12/2026 → Git báo `CONFLICT (content)` đúng dòng 40–44; nhóm **gộp cả hai ý** (không chọn một bên), kiểm tra `git diff --check` rỗng, commit merge `134b0e9` có 2 nhánh cha (`ca4f4b6` + `5060d75`), rồi merge PR #4 `8c7a7a2`. | `docs/minh-chung-a15/xung-dot-01-dau-xung-dot.txt`, `xung-dot-02-da-go.txt`, `xung-dot-03-lich-su-sau-khi-go.txt`, `git-history-graph.png`; PR #3 và #4 trên GitHub. |
| Nhóm có ai push thẳng vào `main` được không? | Đã bật **branch protection** cho `main`: bắt buộc Pull Request + 1 phê duyệt, bắt buộc giải quyết hội thoại, cấm force-push và xóa nhánh. `enforce_admins: false` để nhóm trưởng vẫn merge được PR cuối bằng quyền admin khi nhóm chỉ có một tài khoản GitHub thao tác thật; mọi thay đổi A15 đi qua PR #1–#8 và đợt cải tiến đi qua PR #15–#26 (CI `Backend tests` + `Client tests` chạy trên PR; PR #26 docs-only không kích hoạt CI do path filter). | `docs/minh-chung-a15/branch-protection.json` (phản hồi GET thật từ GitHub API), `git-history.txt`. |
| App mất mạng thì sao? | Hiện trạng thái lỗi có nút **Thử lại**, không văng app; dữ liệu đã tải vẫn giữ. | Bật chế độ máy bay trên emulator rồi kéo tải lại; ảnh `docs/minh-chung/13-mat-mang.png` (Admin), `docs/minh-chung/client-11-mat-mang.png` (Client). |
| Render ngủ 15 phút thì sao? | Gọi `/health` trước 5 phút để đánh thức; app đặt timeout 90 giây và báo "máy chủ đang khởi động" + nút Thử lại. | Mở `backend/src/index.js` + `ApiClient` (timeout 90s) hoặc `docs/minh-chung/13-mat-mang.png`. |
| Dữ liệu mẫu bao nhiêu bản ghi? Có phải dữ liệu thật? | Hiện hành: **14 bảng**; seed 47 người dùng, 3 khu trọ đủ 3 khu vực, 60 phòng, 3 biểu giá, 45 hợp đồng, 315 chỉ số, 270 hóa đơn, 60 ảnh đại diện, 6 lưu trú mẫu (3 `CHO_DUYET`); production sau migration: 60 ảnh (1 ảnh/phòng), 0 lưu trú, 0 thông báo. *(Mốc A15: 1 008 dòng trên 10 bảng — 318 chỉ số, 236 thanh toán, 15 sự cố, 10 lịch xem.)* | `docs/minh-chung-a15/api-data-counts.txt`, `backend/seed.sql`, `GET /bao-cao/tong-quan`. |
| Vì sao gọi là "liên thông" Admin → Client? | Vì bản ghi tạo ở app Admin được ghi qua API vào cùng PostgreSQL, app Client đọc lại qua API và thấy ngay — không có bước copy dữ liệu nào. | Làm live: Admin thêm `P999` → Client Tìm phòng thấy `P999`; hoặc `docs/minh-chung/client-12-lien-thong.png`, `admin-demo.mp4` cảnh 13–14; cải tiến: duyệt lưu trú / `DA_XEM` / báo chấm dứt ở Admin → Client tải lại thấy. |
| Lưu trú được duyệt thế nào? Trùng CCCD xử lý ra sao? | Duyệt/từ chối **cả nhóm hoặc từng người** trong một transaction; từ chối **bắt buộc lý do**; ngừng lưu trú → `DA_ROI`. Partial unique index `uq_nguoi_luu_tru_cccd_dang_o` trên `(cccd) WHERE trang_thai IN ('CHO_DUYET','DA_DUYET')` chặn một CCCD khai báo/đang ở hai nơi; khi `TU_CHOI`/`DA_ROI` thì CCCD được giải phóng. `QUAN_LY` cũng duyệt được trong khu được phân công. | `backend/migrations/cai-tien.sql`, `backend/src/routes/chu_tro.js` (route `/luu-tru`), ảnh `docs/minh-chung/cai-tien-admin/b1_02_dialog_duyet_nhom_gia_dinh.png`, `b1_06_sau_tu_choi_o_ghep.png`, log `log-b2_duyet_quanly_thong_bao.txt`, `log-kiem-tra-lai_24_12.txt`; `client-16-khai-bao-luu-tru.png`. |
| Ảnh phòng tối đa bao nhiêu, lưu thế nào? | Tối đa **8 ảnh/phòng**, ≤ 5 MB, JPG/PNG/WEBP (từ chối GIF), lưu URL Supabase Storage (không base64); mỗi phòng tối đa **1 ảnh đại diện** (partial unique index `uq_anh_phong_dai_dien`), đồng bộ `phong.anh_url`. Client đọc từ `GET /phong/:id` (mảng `anh_phong`, fallback `anh_url`) — **không có** route `GET /phong/:id/anh`. Chỉ `CHU_TRO` sở hữu phòng được thêm/sửa/xóa; `QUAN_LY` nhận **403**. | `backend/src/routes/chu_tro.js`, bảng `anh_phong` (6 cột), ảnh `docs/minh-chung/cai-tien-admin/b4_*`, `client-14-bo-suu-tap-anh-phong.png`. |
| Thông báo có phải push không? | **Chưa** — App Admin polling foreground mỗi **15 giây** + chuông/badge, đánh dấu đã đọc từng thông báo hoặc tất cả; đóng app thì không nhận. Bảng `thong_bao` + `GET /thong-bao`, `/khong-doc`, `PATCH /:id/doc`, `/doc-tat-ca`. App Client dùng nhắc hạn + badge, chưa có màn thông báo riêng. FCM là hướng phát triển. | `backend/src/routes/chu_tro.js` (route `/thong-bao`), ảnh `docs/minh-chung/cai-tien-admin/b7_*`, `b8_*`, `b9_*`, log `log-b9_polling_foreground.txt`, `log-b9_dong_app_force_stop.txt`; ghi rõ trong `docs/bao-cao-cai-tien-toan-dien.md` mục hạn chế. |
| Lịch xem `DA_XEM` khác gì xác nhận? | `DA_XEM` chỉ chuyển từ `DA_XAC_NHAN` (không từ `CHO_XAC_NHAN`/`TU_CHOI`); lưu `nguoi_dan_id` (người dẫn khách) và `ghi_chu` ≤ 500 ký tự; `CHU_TRO` và `QUAN_LY` đều xem/cập nhật được. | `backend/migrations/cai-tien.sql`, `backend/src/routes/chu_tro.js`, ảnh `client-15-lich-xem-da-xem.png`, `docs/minh-chung/cai-tien-admin/b6_*`, log `log-b6_api_409.txt`. |
| Chấm dứt hợp đồng có kiểm tra gì? | Chỉ `CHU_TRO` sở hữu khu, hợp đồng đang `HIEU_LUC`, ngày mong kết thúc **≥ hôm nay + 7 ngày** → `CHO_CHAM_DUT` (lưu ngày báo, lý do, người yêu cầu); đến ngày → bàn giao (`da_ban_giao`, `ban_giao_luc`, `ban_giao_boi`) → `DA_CHAM_DUT`; phòng về `TRONG` nếu không còn hợp đồng hiệu lực; chặn sửa hợp đồng đã chấm dứt; Client ẩn `DA_HUY` mặc định. | `backend/src/routes/chu_tro.js`, `backend/src/routes/khach.js` (`so_ngay_toi_mong_ket_thuc`), ảnh `docs/minh-chung/cai-tien-admin/b10_*`, `client-18b-hop-dong-cho-cham-dut.png`, `client-18c-hop-dong-da-cham-dut.png`. |
| Gọi API production bị 429 thì sao? | Cloudflare chặn tần suất khi gọi dồn dập (nhóm gặp khi rà soát 24/12/2026) → chờ vài giây, gọi lại hoặc đổi mạng; trước bảo vệ chỉ gọi `/health` một lần để đánh thức Render. | `docs/bao-cao-cai-tien-toan-dien.md` (mục production/vận hành), `docs/bien-ban-smoke-production-khach-20261224.md`. |

## Chấm thử trong nhóm trước buổi bảo vệ

Cho một thành viên **không viết phần đó** đóng vai hội đồng và chấm theo thang
điểm trong đề bài. Phần nào dưới 70% thì sửa trước, đừng để hội đồng phát hiện.

| Lượt tập | Thời gian (dự kiến) | Người đóng vai hội đồng | Phần bị chấm | Ghi chú |
|---|---|---|---|---|
| Lần 1 | 20/12/2026, 20h00 | Nguyễn Việt Quang chấm phần Client; Trần Phước Vinh chấm phần Backend; Nguyễn Phạm Chí Thành chấm phần Admin | Cả 12 phút, bấm đồng hồ | ☐ **Chưa thực hiện** (tính đến 24/12/2026) — cần chạy trước bảo vệ; ghi lại phút bị vượt, sửa phần dưới 70% |
| Lần 2 | 21/12/2026, 20h00 | Đổi vai trò người chấm | Cả 12 phút + câu Q&A mới | ☐ **Chưa thực hiện** (tính đến 24/12/2026) — mục tiêu ≤ 12:00, không vấp thao tác nào; chốt phương án dự phòng, thử 4G |

> Hai lượt tập trên là kế hoạch bắt buộc trước buổi bảo vệ nhưng **chưa được thực hiện**
> tính đến 24/12/2026 (kế hoạch cũ 20–21/12 đã trôi qua); sau mỗi lượt ghi kết quả thật
> (thời lượng bấm giờ, lỗi gặp, cách sửa) vào bảng trên và cập nhật trạng thái ☐ → ☑.

## Phụ lục: Danh sách minh chứng dùng trong buổi demo

| Bước demo | Ảnh / video dự phòng |
|---|---|
| Admin đăng nhập | `docs/minh-chung-a15/a15-release-admin-login.png` |
| Admin Tổng quan (60/45/9/6) | `docs/minh-chung-a15/a15-release-admin-dashboard.png`, `docs/minh-chung/03-tong-quan.png` |
| Admin thêm phòng P999 | `docs/minh-chung/15-lien-thong-admin.png`; `admin-demo.mp4` cảnh 13 (2:04–2:16) |
| Admin cải tiến: khu vực / ảnh phòng / lưu trú / lịch xem / thông báo / chấm dứt–bàn giao | `docs/minh-chung/cai-tien-admin/` — 174 PNG + 18 tệp log/`release-info.txt` (ví dụ `api34_b3_03_validate_khu_vuc_trong.png` (khu trọ), `b1_02_dialog_duyet_nhom_gia_dinh.png`, `b1_06_sau_tu_choi_o_ghep.png` (lưu trú), `b4_*` (ảnh phòng), `b6_*` (lịch xem), `b7_*`–`b9_*` (thông báo), `b10_06_sau_bao_cham_dut_cho_ban_giao.png`, `b10_08_xac_nhan_ban_giao.png` (hợp đồng)); chi tiết `docs/minh-chung/cai-tien-admin/README.md` |
| Client đăng nhập + Trang chủ | `docs/minh-chung-a15/a15-device2-client-login.png`, `docs/minh-chung-a15/a15-device2-client-home.png`, `docs/minh-chung-a15/a15-release-client-home.png` |
| Client thấy P999 | `docs/minh-chung/client-12-lien-thong.png`; `admin-demo.mp4` cảnh 14 (2:16–2:25) |
| Client tìm phòng / chi tiết / đặt lịch | `docs/minh-chung/client-04-tim-phong.png`, `client-05-chi-tiet-phong.png`, `client-05b-dat-lich.png`, `client-06-hoan-tac.png` |
| Client hóa đơn / thanh toán | `docs/minh-chung/client-07-hoa-don.png`, `client-08-thanh-toan.png`, `client-11-mat-mang.png` |
| Client cải tiến: chip khu vực / bộ sưu tập ảnh / lịch xem `DA_XEM` / khai báo lưu trú / hợp đồng chấm dứt–bàn giao | `client-13-chip-khu-vuc.png`, `client-13b-chip-khu-vuc-binh-thanh.png`, `client-14-bo-suu-tap-anh-phong.png`, `client-14b-bo-suu-tap-anh-phong-trang-2.png`, `client-14c-phong-mot-anh.png`, `client-14d-phong-chua-co-anh.png`, `client-15-lich-xem-da-xem.png`, `client-16-khai-bao-luu-tru.png`, `client-16b-khai-bao-luu-tru-tu-choi.png`, `client-16c-form-khai-bao-gia-dinh.png`, `client-16d-form-khai-bao-o-ghep.png`, `client-17-form-sua-luu-tru.png`, `client-17b-form-sua-luu-tru-thanh-vien.png`, `client-17c-gui-lai-luu-tru.png`, `client-18-hop-dong-hieu-luc.png`, `client-18b-hop-dong-cho-cham-dut.png`, `client-18c-hop-dong-da-cham-dut.png` |
| Điểm nhấn ghi chỉ số / cảnh báo | `docs/minh-chung/06-loi-400-dien-cuoi.png`, `07-canh-bao-tang-vot.png`, `08-phat-hanh-hoa-don.png`; `admin-demo.mp4` cảnh 3–5 (0:24–1:00) |
| Mất mạng | `docs/minh-chung/13-mat-mang.png`, `docs/minh-chung/client-11-mat-mang.png` |
| Video toàn phần (bản A15) | `docs/minh-chung/admin-demo.mp4` (2:25), `docs/minh-chung/client-demo.mp4` (5:41) — kịch bản quay bổ sung cho đợt cải tiến: `docs/kich-ban-video-admin.md`, `docs/kich-ban-video-client.md` |
| Lịch sử Git có nhánh merge | `docs/minh-chung-a15/git-history-graph.png`, `docs/minh-chung-a15/git-history.txt` |
| Xung đột thật đã gỡ | `docs/minh-chung-a15/xung-dot-01-dau-xung-dot.txt`, `xung-dot-02-da-go.txt`, `xung-dot-03-lich-su-sau-khi-go.txt` |
| Bảo vệ nhánh `main` | `docs/minh-chung-a15/branch-protection.json` |
| Báo cáo Lab A15 | `docs/bao-cao/BaoCao_LabA15-Nhom555.pdf` / `.docx` |
| Báo cáo tổng hợp đợt cải tiến | `docs/bao-cao-cai-tien-toan-dien.md` |
| Slide bảo vệ | `docs/slide-bao-ve-555Rental.pptx` / `.pdf` (15 slide, có speaker notes) |
