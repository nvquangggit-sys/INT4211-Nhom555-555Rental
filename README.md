# 555Rental - Hệ thống quản lý nhà trọ - phòng cho thuê

[![Backend tests](https://github.com/nvquangggit-sys/INT4211-Nhom555-555Rental/actions/workflows/backend-test.yml/badge.svg)](https://github.com/nvquangggit-sys/INT4211-Nhom555-555Rental/actions/workflows/backend-test.yml)

Đồ án cuối kỳ môn **INT4211 - Lập trình trên các thiết bị di động** (VHU), đề 12.

Repo gồm 3 phần dùng chung một cơ sở dữ liệu PostgreSQL:

| Thư mục | Nội dung | Công nghệ |
|---|---|---|
| `backend/` | REST API, CSDL, triển khai | Node.js 20, Express 4, `pg`, PostgreSQL (Supabase), JWT, bcrypt |
| `admin-android/` | App Admin cho chủ trọ / quản lý | Android Studio, Java, XML, Retrofit 2 |
| `client-flutter/` | App Client cho khách / người thuê | Flutter 3.35+, Dart 3, gói `http` |

**Thành viên nhóm 555**

- **Nguyễn Việt Quang – 231A290134** (Thành viên A, nhóm trưởng, thư ký): backend Node.js/Express + CSDL PostgreSQL (Supabase) + triển khai Render — thiết kế `schema.sql`/`seed.sql` (14 bảng sau cải tiến), 65 route nghiệp vụ + `/health` + `GET /` (67 endpoint), xác thực JWT + bcrypt, phân quyền `CHU_TRO`/`QUAN_LY`/`NGUOI_THUE`, nghiệp vụ ghi chỉ số – phát hành hóa đơn – thanh toán – sự cố – lịch xem – báo cáo và đợt cải tiến sau A15 (khu vực, ảnh phòng, lưu trú, thông báo, chấm dứt/bàn giao); viết `backend/api.md`, Postman (11 folder, 90 request), README; 282 ca kiểm thử backend + 39 ca migration (mốc A15: 88 ca/9 nhóm); báo cáo mục 3, 4, 6, 8–9 phần A + báo cáo Lab A15; tích hợp Git (PR, gỡ xung đột thật, branch protection), biên bản sprint, kịch bản demo, checklist 18 mục.
- **Trần Phước Vinh – 231A290104** (Thành viên B): App Admin Android native (Java + XML) — 11 Fragment + 4 Activity (15 thành phần màn hình), 8 danh sách RecyclerView, 2 biểu đồ, Retrofit 2 + Gson, token interceptor, phân quyền `CHU_TRO`/`QUAN_LY`, xử lý 3 trạng thái, xoay màn hình không mất dữ liệu, ký APK release v1.1.0; cải tiến B1–B11 (lưu trú, khu vực, ảnh phòng tối đa 8 ảnh, lịch xem `DA_XEM`, thông báo polling 15 giây, báo chấm dứt/bàn giao hợp đồng); 26 ca kiểm thử App Admin (bản A15) + báo cáo kiểm thử cải tiến B1–B11, 17 ảnh A15 + 174 PNG + 18 tệp log/release-info minh chứng cải tiến, video `admin-demo.mp4` (2:25); báo cáo mục 2, 5, 7 (Admin), 8–9 phần B, `docs/bao-cao-cai-tien-admin.md`, hướng dẫn build APK, kịch bản video, Q&A.
- **Nguyễn Phạm Chí Thành – 231A010308** (Thành viên C): App Client Flutter (Dart) + route API phía khách (`backend/src/routes/khach.js`, 17 endpoint) — 19 tệp màn hình (19 màn), 5 tab `NavigationBar` + `Drawer`, tìm phòng (chip khu vực), bộ sưu tập ảnh phòng, đặt/hủy lịch kèm Hoàn tác + trạng thái `DA_XEM`/ghi chú, khai báo lưu trú, hợp đồng (chấm dứt/bàn giao), hóa đơn, gửi biên lai thanh toán (chống gửi trùng), sự cố + timeline, nhắc hạn, tài khoản; `flutter analyze` sạch, 45 test tự động, 10 ca kiểm thử Client (bản A15), ký APK release v1.1.0; 14 ảnh A15 + 17 ảnh bổ sung (31 ảnh `client-*.png`) + video `client-demo.mp4` (5:41); biên bản smoke production C13; báo cáo mục 1, 5, 7 (Client), 8–9 phần C, README Client, kịch bản video, Q&A.

## Liên kết

- **API production:** https://rental-nhom555-api.onrender.com
- **Health check:** https://rental-nhom555-api.onrender.com/health
- **Trạng thái production:** đã kết nối CSDL Supabase, `/health` trả
  `"db":"ok"`, `GET /phong` và các API có xác thực hoạt động; upload ảnh lưu
  trên Supabase Storage trả URL public; CSDL 14 bảng sau migration `cai-tien.sql`
  (deploy Render mới nhất `live` ở commit `d3fda20`, mã nguồn backend không đổi từ commit `e0183c1` – kiểm tra 24/12/2026)
- **Tài liệu API:** [`backend/api.md`](backend/api.md)
- **Postman collection (11 folder, 90 request, phủ đủ 67 endpoint):** [`backend/postman/555Rental.postman_collection.json`](backend/postman/555Rental.postman_collection.json)
- **APK Admin (release hiện hành):** [`admin-android/releases/555Rental-Admin-v1.1.0.apk`](admin-android/releases/555Rental-Admin-v1.1.0.apk) – 6.125.502 bytes, SHA-256 `3D18659C7B8B5005B9BB068F915E47BAAE882D5736D2CBB685B32911D05DBD13` (bản A15 `555Rental-Admin-v1.0.0.apk` vẫn giữ trong `releases/`)
- **APK Client (release hiện hành):** [`client-flutter/releases/555Rental-Khach-v1.1.0.apk`](client-flutter/releases/555Rental-Khach-v1.1.0.apk) – 58.291.727 bytes, SHA-256 `F8B009CAC37B59ABFBBDCE7B3B549A0AA64F7D2CC2D92635C23D4608F201650E` (bản A15 `555Rental-Khach-v1.0.0.apk` vẫn giữ trong `releases/`)
- **Hướng dẫn App Admin:** [`admin-android/README.md`](admin-android/README.md)
- **Hướng dẫn App Client:** [`client-flutter/README.md`](client-flutter/README.md)
- **Báo cáo phần Backend - CSDL - triển khai:** [`docs/BAO_CAO_THANH_VIEN_A.md`](docs/BAO_CAO_THANH_VIEN_A.md)
- **Báo cáo kiểm thử cải tiến App Admin (B1–B11):** [`docs/bao-cao-cai-tien-admin.md`](docs/bao-cao-cai-tien-admin.md)
- **Biên bản smoke production phần API khách (C13):** [`docs/bien-ban-smoke-production-khach-20261224.md`](docs/bien-ban-smoke-production-khach-20261224.md)
- **Báo cáo phần App Admin:** [`docs/bao-cao-muc-2-phan-tich-yeu-cau.md`](docs/bao-cao-muc-2-phan-tich-yeu-cau.md), [`docs/bao-cao-muc-5-giao-dien-admin.md`](docs/bao-cao-muc-5-giao-dien-admin.md), [`docs/bao-cao-muc-7-kiem-thu-admin.md`](docs/bao-cao-muc-7-kiem-thu-admin.md)
- **Báo cáo phần App Client:** [`docs/bao-cao-muc-1-gioi-thieu.md`](docs/bao-cao-muc-1-gioi-thieu.md), [`docs/bao-cao-muc-5-giao-dien-client.md`](docs/bao-cao-muc-5-giao-dien-client.md), [`docs/bao-cao-muc-7-kiem-thu-client.md`](docs/bao-cao-muc-7-kiem-thu-client.md)
- **Báo cáo tổng hợp (bản nộp chính):** [`docs/bao-cao/BaoCao-INT4211-Nhom555.pdf`](docs/bao-cao/BaoCao-INT4211-Nhom555.pdf) – 33 trang, đủ 9 mục
- **Phụ lục báo cáo (bản đầy đủ):** [`docs/bao-cao/PhuLuc-BaoCao-INT4211-Nhom555.pdf`](docs/bao-cao/PhuLuc-BaoCao-INT4211-Nhom555.pdf) – 94 trang, 16 mục, giữ toàn bộ chi tiết
- **Bảng tự kiểm 18 mục:** [`docs/checklist-18-muc.md`](docs/checklist-18-muc.md)

> Render Free ngủ sau 15 phút không có request. Trước khi demo nên gọi
> `/health` khoảng 3 phút để đánh thức service.

## Chức năng chính

### Người thuê / khách

- Tìm phòng trống theo khu vực, khoảng giá, diện tích, sức chứa.
- Xem chi tiết phòng, đặt lịch xem, theo dõi trạng thái lịch, hủy lịch kèm **Hoàn tác**.
- Xem hợp đồng (cảnh báo còn ≤ 30 ngày), hóa đơn từng tháng (tiền phòng, điện, nước, rác, gửi xe) và chỉ số điện/nước.
- Gửi xác nhận chuyển khoản kèm ảnh biên lai, xem lịch sử thanh toán.
- Báo sự cố kèm ảnh, theo dõi trạng thái xử lý.
- Nhận nhắc hạn hóa đơn và hợp đồng sắp hết hạn.
- Xem nhiều ảnh phòng (bộ sưu tập ảnh, đại diện trước), lọc phòng theo chip khu vực.
- Khai báo lưu trú (hộ gia đình / ở ghép), gửi lại khi bị từ chối; theo dõi lịch xem `DA_XEM` + ghi chú và hợp đồng báo chấm dứt / bàn giao.

### Chủ trọ / quản lý

- CRUD khu trọ (kèm khu vực), phòng (tối đa 8 ảnh/phòng, chọn ảnh đại diện); cấu hình biểu giá điện - nước - rác - gửi xe.
- Tạo / hủy / gia hạn hợp đồng, báo chấm dứt trước ≥ 7 ngày và bàn giao phòng, tự đổi trạng thái phòng.
- Duyệt / từ chối / ngừng khai báo lưu trú; xem lịch sử báo chấm dứt, bàn giao.
- Ghi chỉ số điện nước hằng tháng, tự lấy chỉ số đầu kỳ.
- Phát hành hóa đơn hàng loạt cho cả khu trong một transaction.
- Xác nhận thanh toán, cập nhật công nợ và trạng thái hóa đơn.
- Xác nhận / từ chối / đánh dấu `DA_XEM` lịch xem phòng (kèm ghi chú), xử lý sự cố.
- Chuông + badge thông báo (polling foreground 15 giây, chưa dùng FCM).
- Báo cáo: tổng quan, công nợ, tỷ lệ lấp đầy, doanh thu, tiêu thụ bất thường.

### App Admin (Android - Java + XML)

- Đăng nhập, lưu JWT, tự đăng xuất khi API trả `401`.
- Phân quyền 2 vai trò: `CHU_TRO` thấy toàn bộ; `QUAN_LY` ẩn 7 mục chỉ chủ trọ (Tổng quan, Khu trọ, Phòng, Hợp đồng, Hóa đơn, Thanh toán, Báo cáo), drawer còn 6 mục: Lưu trú, Ghi chỉ số, Sự cố, Lịch xem phòng, Địa chỉ API, Đăng xuất.
- 11 Fragment + 4 Activity (15 thành phần màn hình): Đăng nhập, Khung chính, Tổng quan, Khu trọ, Phòng, Hợp đồng, Lưu trú, Ghi chỉ số, Hóa đơn, Chi tiết hóa đơn, Thanh toán, Sự cố, Lịch xem phòng, Báo cáo, Thông báo.
- 8 danh sách `RecyclerView` + Adapter + ViewHolder.
- Form validate bằng `setError`, dialog xác nhận trước khi xóa, Snackbar phản hồi.
- 3 trạng thái: đang tải / thành công (kể cả rỗng) / lỗi mạng có nút Thử lại.
- Báo cáo có biểu đồ cột doanh thu và biểu đồ tròn tỷ lệ lấp đầy (MPAndroidChart).
- Không mất dữ liệu khi xoay màn hình: `configChanges` giữ nguyên Activity/form/dialog, kèm `onSaveInstanceState` cho bộ lọc khi tiến trình bị thu hồi; APK release đã ký, cài được trên thiết bị Android 7.0+ (nhóm kiểm thử trên emulator Pixel 6 – Android 15 API 35, bổ sung Android 14 API 34 cho B3; xem `docs/huong-dan-build-apk.md`).
- Cải tiến B1–B11: Lưu trú (duyệt/từ chối/ngừng), Khu trọ có `khu_vuc`, ảnh phòng (chọn nhiều, nén ≤ 1600 px, JPEG 80–85%, tối đa 8 ảnh, đặt đại diện/xóa, ẩn với `QUAN_LY`), Lịch xem `DA_XEM` + ghi chú, Hợp đồng báo chấm dứt/bàn giao, Thông báo (chuông + badge, polling foreground 15 giây, cục bộ không FCM).
- Minh chứng: 17 ảnh A15 + video `admin-demo.mp4` (2:25, 14 cảnh, thuyết minh TTS tiếng Việt) và đợt cải tiến có 174 PNG + 18 tệp log/`release-info.txt` (17 tệp log + `release-info.txt`) trong `docs/minh-chung/cai-tien-admin/` (chi tiết `docs/bao-cao-cai-tien-admin.md`); quay/chụp trên emulator Pixel 6 – Android 15 (API 35, bổ sung API 34) – nhóm không có điện thoại thật.

### App Client (Flutter)

- Đăng nhập / đăng ký người thuê, lưu JWT vào `shared_preferences`, tự đưa về đăng nhập khi `401` (chỉ khi đang có token).
- 19 tệp màn hình (19 màn): Đăng nhập, Đăng ký, Khung chính 5 tab + Drawer, Trang chủ, Tìm phòng (chip khu vực), Chi tiết phòng, Đặt lịch, Lịch xem của tôi, Hợp đồng, Khai báo lưu trú (danh sách + form), Hóa đơn, Chi tiết hóa đơn, Thanh toán, Lịch sử thanh toán, Sự cố, Báo sự cố, Nhắc hạn, Tài khoản, Địa chỉ API.
- Tìm phòng: chip khu vực lấy từ `GET /khu-vuc` + lọc khoảng giá / diện tích, `ListView.builder`, đủ 3 trạng thái đang tải – lỗi – rỗng.
- Chi tiết phòng: bộ sưu tập ảnh vuốt ngang `BoSuuTapAnh` (`anh_phong`, ảnh đại diện trước, bộ đếm `1/n`); lịch xem hiển thị `Đã xem` + ghi chú; hợp đồng hiển thị trạng thái chấm dứt/bàn giao.
- Khai báo lưu trú: hộ gia đình (đại diện + thành viên) hoặc ở ghép, sửa & gửi lại khi bị từ chối.
- Ảnh mạng đi qua `AnhMang` (`loadingBuilder` + `errorBuilder` + fallback icon/nền `AppColors.nen`); `Future` tạo trong `initState`, không tạo trong `build`.
- Gửi biên lai và ảnh sự cố dạng `multipart/form-data`; chống gửi trùng 2 lớp (cờ `_dangGui` + backend trả `409`).
- `flutter analyze` sạch, 45 test tự động, APK release v1.1.0 đã ký (xem `docs/huong-dan-build-apk-client.md`).
- Chỉ build Android (không có `web/`, `windows/`) vì `MultipartFile.fromPath` không chạy trên web.
- Minh chứng: 14 ảnh A15 + 17 ảnh bổ sung (31 ảnh `docs/minh-chung/client-*.png`) và video `client-demo.mp4` (5:41, bản A15) quay trên emulator Android 17 (API 37) – nhóm không có điện thoại thật; biên bản smoke production phần khách tại `docs/bien-ban-smoke-production-khach-20261224.md`.

### Phân quyền

| Vai trò | Quyền chính | Bị chặn |
|---|---|---|
| `CHU_TRO` | Toàn quyền | - |
| `QUAN_LY` | API vận hành (khu trọ, phòng, hợp đồng, chỉ số, hóa đơn, lịch xem, lưu trú, sự cố, thông báo, báo cáo vận hành). App Admin chỉ mở Lưu trú, Ghi chỉ số, Sự cố, Lịch xem phòng (+ Địa chỉ API, Đăng xuất) | Sửa biểu giá, xem doanh thu, quản lý ảnh phòng (`POST/PATCH/DELETE` ảnh – 403) |
| `NGUOI_THUE` | Dữ liệu của chính mình, gửi thanh toán / sự cố | Toàn bộ API quản trị (403) |

Phân quyền được kiểm tra ở **backend** bằng middleware `xacThuc` + `choPhep`,
không phụ thuộc vào việc app ẩn hay hiện nút.

## Điểm nhấn kỹ thuật

### 1. Ghi chỉ số điện nước thông minh

`POST /chi-so-dien-nuoc`

- Tự lấy `dien_dau`, `nuoc_dau` từ chỉ số cuối của tháng gần nhất.
- Chặn `dien_cuoi < dien_dau` / `nuoc_cuoi < nuoc_dau` → `400`, chỉ rõ trường sai.
- Chặn ghi trùng `(phong_id, thang)` → `409`.
- Cảnh báo `DIEN_TANG_VOT` khi điện tiêu thụ **> 150% trung bình 3 tháng trước**
  (tức tăng hơn 50%), kèm số liệu so sánh.

### 2. Phát hành hóa đơn hàng loạt

`POST /hoa-don/phat-hanh?thang=YYYY-MM&khuTro=ID`

- Chạy trong **một transaction**: tạo `hoa_don` + 5 dòng `chi_tiet_hoa_don` cho
  từng hợp đồng hiệu lực.
- Bỏ qua hợp đồng đã có hóa đơn tháng đó (không nhân đôi).
- Đưa phòng chưa ghi chỉ số vào `thieu_chi_so` thay vì làm hỏng cả lô.
- Trả về `so_hoa_don_da_tao`, `tong_tien`, `bo_qua`, `thieu_chi_so`,
  `canh_bao_bat_thuong`.
- Lỗi bất kỳ giữa chừng → `ROLLBACK` toàn bộ.

Ví dụ:

```bash
curl -X POST "https://rental-nhom555-api.onrender.com/hoa-don/phat-hanh?thang=2026-11&khuTro=2" \
  -H "Authorization: Bearer <token_chu_tro>"
```

## Cấu trúc repo

```text
INT4211-Nhom555-555Rental/
├── backend/
│   ├── schema.sql                  # 14 bảng, FK, UNIQUE, CHECK, index
│   ├── seed.sql                    # dữ liệu mẫu chạy lại được (14 bảng)
│   ├── migrations/cai-tien.sql     # nâng cấp CSDL sau A15 (idempotent, không xóa dữ liệu)
│   ├── api.md                      # tài liệu toàn bộ endpoint
│   ├── render.yaml                 # Render Blueprint
│   ├── .env.example                # mẫu biến môi trường (không có secret thật)
│   ├── postman/
│   │   └── 555Rental.postman_collection.json
│   ├── test/
│   │   ├── schema-seed.test.js     # chạy schema.sql + seed.sql, kiểm số lượng
│   │   ├── migration.test.js       # migration 2 lần trên schema mới/cũ (39 ca)
│   │   └── api.test.js             # 282 ca end-to-end trên PGlite (mốc A15: 88 ca)
│   └── src/
│       ├── index.js                # Express app, /health, error handler
│       ├── db.js                   # pool pg + hàm transaction
│       ├── middleware/auth.js      # xacThuc (401) + choPhep (403)
│       ├── routes/
│       │   ├── auth.js             # đăng ký, đăng nhập, hồ sơ
│       │   ├── chu_tro.js          # API quản trị + điểm nhấn + lưu trú/ảnh phòng/chấm dứt
│       │   ├── khach.js            # API công khai + người thuê (17 route)
│       │   └── thong_bao.js        # thông báo của tài khoản đang đăng nhập
│       └── utils/                  # lỗi, kiểm tra, quyền, upload ảnh, thông báo
├── admin-android/                  # App Admin (Java + XML)
│   ├── app/src/main/java/com/nhom555/rentaladmin/
│   ├── app/src/main/res/           # layout, drawable, values, menu
│   ├── keystore/                   # khóa ký (không commit, tự tạo theo hướng dẫn)
│   ├── releases/                   # APK release v1.1.0 (hiện hành) + v1.0.0 (A15)
│   └── gradlew.bat
├── client-flutter/                 # App Client (Flutter)
│   ├── lib/
│   │   ├── main.dart               # MaterialApp, locale vi, điều hướng khi hết phiên
│   │   ├── core/                   # ApiService (token, timeout 90s, UTF-8, 401), định dạng
│   │   ├── models/                 # 10 model đọc JSON backend
│   │   └── ui/                     # theme, widget dùng chung, 19 tệp màn hình
│   ├── test/                       # 45 test: định dạng, model, form, bộ sưu tập ảnh, lưu trú
│   ├── android/                    # Gradle, manifest, cấu hình ký release
│   ├── releases/                   # APK release v1.1.0 (hiện hành) + v1.0.0 (A15)
│   └── README.md
├── docs/
│   ├── BAO_CAO_THANH_VIEN_A.md     # mục 3, 4, 6, 7, 8, 9 của báo cáo (A)
│   ├── bao-cao-muc-1-gioi-thieu.md # mục 1 (giới thiệu chung + phần Client)
│   ├── bao-cao-muc-2-phan-tich-yeu-cau.md
│   ├── bao-cao-muc-5-giao-dien-admin.md
│   ├── bao-cao-muc-5-giao-dien-client.md
│   ├── bao-cao-muc-7-kiem-thu-admin.md
│   ├── bao-cao-muc-7-kiem-thu-client.md
│   ├── bao-cao-cai-tien-admin.md   # báo cáo kiểm thử cải tiến Admin B1–B11
│   ├── bien-ban-smoke-production-khach-20261224.md # biên bản smoke production phần khách (C13)
│   ├── bao-cao-muc-8-9-phan-cong-tu-danh-gia.md
│   ├── huong-dan-build-apk.md
│   ├── huong-dan-build-apk-client.md
│   ├── kich-ban-video-admin.md
│   ├── kich-ban-video-client.md
│   ├── cau-hoi-bao-ve-admin.md
│   ├── cau-hoi-bao-ve-client.md
│   ├── minh-chung/README.md
│   ├── minh-chung/cai-tien-admin/README.md # minh chứng cải tiến Admin (174 PNG + log/release-info)
│   └── checklist-18-muc.md
└── README.md
```

## Yêu cầu môi trường

- Node.js 20 trở lên.
- Một project PostgreSQL trên [Supabase](https://supabase.com) (gói Free).
- Tài khoản [Render](https://render.com) (gói Free) nếu muốn deploy.
- (Tuỳ chọn) Postman để import bộ collection.

## Chạy backend ở máy local

### 1. Cài dependency

```bash
cd backend
npm install
```

### 2. Tạo cơ sở dữ liệu

Trên Supabase: **SQL Editor** → dán toàn bộ `backend/schema.sql` → Run →
dán tiếp `backend/seed.sql` → Run.

Hai tệp đều có `DROP TABLE IF EXISTS ... CASCADE` / xóa dữ liệu cũ nên
**chạy lại được nhiều lần**.

> CSDL đang có dữ liệu (nâng cấp sau A15): **không** chạy lại `schema.sql`/`seed.sql`;
> backup trước rồi chạy `backend/migrations/cai-tien.sql` (idempotent, không xóa dữ liệu,
> thêm 3 bảng `nguoi_luu_tru`, `anh_phong`, `thong_bao`, cột `khu_vuc` và các cột chấm dứt/bàn giao,
> backfill `anh_phong`).

Nếu dùng PostgreSQL nội bộ:

```bash
psql "$DATABASE_URL" -f backend/schema.sql
psql "$DATABASE_URL" -f backend/seed.sql
```

### 3. Cấu hình biến môi trường

```bash
cd backend
copy .env.example .env     # Windows
# hoặc: cp .env.example .env
```

Điền tối thiểu:

| Biến | Bắt buộc | Ghi chú |
|---|---|---|
| `DATABASE_URL` | Có | Supabase → Connect → **Connection pooling → Session mode, cổng 5432** |
| `JWT_SECRET` | Có | Chuỗi ngẫu nhiên tối thiểu 32 ký tự |
| `PGSSL` | Có | `true` với Supabase, `false` với PostgreSQL nội bộ |
| `JWT_HAN` | Không | Mặc định `7d` |
| `SUPABASE_URL` | Production | Dùng để upload ảnh |
| `SUPABASE_SERVICE_KEY` | Production | Service role key, chỉ đặt trên server |
| `SUPABASE_BUCKET` | Không | Mặc định `anh` |
| `PUBLIC_BASE_URL` | Local | `http://localhost:3000` khi lưu ảnh trên đĩa |

> Không dùng **Direct connection** của Supabase trên Render vì Render chỉ hỗ trợ
> IPv4, còn Direct connection là IPv6. Dùng chuỗi **Session pooler** cổng `5432`.

### 4. Chạy

```bash
npm start        # production
npm run dev      # tự reload khi sửa code
```

Kiểm tra:

```bash
curl http://localhost:3000/health
```

## Chạy App Admin (Android)

### Yêu cầu

- Android Studio (hỗ trợ AGP 9.x), JDK 17.
- Android SDK 37, `minSdk 24`.
- Thiết bị Android 7.0+ hoặc emulator.

### Các bước

1. Mở Android Studio → **Open** → chọn thư mục `admin-android/` (không mở thư mục gốc repo).
2. Chờ Gradle sync; cài SDK 37 nếu được nhắc.
3. Kiểm tra `admin-android/local.properties` có `sdk.dir=...` (file này không commit).
4. Build debug:
   ```powershell
   cd admin-android
   .\gradlew.bat assembleDebug
   ```
5. Build release có ký:
   ```powershell
   .\gradlew.bat assembleRelease
   ```
   APK: `app/build/outputs/apk/release/app-release.apk`.
6. Cài APK có sẵn:
   ```powershell
   # Chỉ chạy dòng dưới nếu máy đã cài bản ký khóa cũ:
   adb uninstall com.nhom555.rentaladmin
   adb install -r admin-android\releases\555Rental-Admin-v1.1.0.apk
   ```
   Hoặc dùng `admin-android\tools\minh-chung.ps1 -Cai` (tự gỡ bản cũ nếu gặp `INSTALL_FAILED_UPDATE_INCOMPATIBLE`).

Chi tiết keystore, lỗi cài đặt và cách đổi địa chỉ API: [`docs/huong-dan-build-apk.md`](docs/huong-dan-build-apk.md).

> Khóa ký (`admin-android/keystore/`) và `admin-android/keystore.properties` **không nằm trong repo** (đã gitignore). Mỗi người tự tạo khóa riêng theo `docs/huong-dan-build-apk.md`; APK trong `releases/` đã ký bằng khóa mới (sau khi thu hồi khóa cũ bị lộ) nên máy/emulator đã cài bản cũ cần gỡ trước khi cài lại.

## Chạy App Client (Flutter)

### Yêu cầu

- Flutter **3.35+** (máy build 3.47.3) / Dart 3, JDK 17+, Android SDK 37, `minSdk 24`.
- Thiết bị Android 7.0+ hoặc emulator; kiểm tra môi trường bằng `flutter doctor -v`.

### Các bước

1. Cài phụ thuộc:
   ```powershell
   cd client-flutter
   flutter pub get
   ```
2. Kiểm tra chất lượng và chạy:
   ```powershell
   flutter analyze     # Kỳ vọng: No issues found!
   flutter test        # Kỳ vọng: +45: All tests passed!
   flutter run
   ```
3. Build APK release:
   ```powershell
   flutter clean
   flutter pub get
   flutter build apk --release
   Copy-Item build\app\outputs\flutter-apk\app-release.apk `
     releases\555Rental-Khach-v1.1.0.apk -Force
   ```
4. Cài APK có sẵn:
   ```powershell
   adb install -r client-flutter\releases\555Rental-Khach-v1.1.0.apk
   ```

Chi tiết keystore, ký APK và lỗi thường gặp: [`docs/huong-dan-build-apk-client.md`](docs/huong-dan-build-apk-client.md).

> Bản release ký bằng `client-flutter/android/app/555rental-release.jks` + `android/key.properties` (cả hai **không commit**, mật khẩu không lưu trong repo). Nếu thiếu `key.properties`, Gradle tự ký bằng debug key để người khác vẫn build được.

### Đổi địa chỉ API (App Client)

Ở màn đăng nhập (hoặc **Tài khoản → Địa chỉ API**) → nhập URL → **Kiểm tra kết nối** → **Lưu**.
App tự thêm `https://` nếu thiếu và bỏ dấu `/` cuối. Mặc định: `https://rental-nhom555-api.onrender.com`.

- Emulator + backend local: `http://10.0.2.2:3000`
- Máy thật + cáp USB: `adb reverse tcp:3000 tcp:3000` rồi `http://localhost:3000`

## Tài khoản thử

Mật khẩu chung: `123456`

| Vai trò | Email | Dùng cho |
|---|---|---|
| Chủ trọ | `chutro@555rental.vn` | App Admin – toàn quyền |
| Quản lý | `quanly@555rental.vn` | App Admin – Lưu trú, Ghi chỉ số, Sự cố, Lịch xem phòng (ẩn 7 mục chỉ chủ trọ) |
| Người thuê 01 | `nguoithue01@555rental.vn` | App Client |
| Người thuê 02 | `nguoithue02@555rental.vn` | App Client |
| ... | `nguoithue45@555rental.vn` | App Client |

## Dữ liệu mẫu

`seed.sql` sinh dữ liệu theo `CURRENT_DATE`, nên demo luôn có tháng hiện tại:

| Bảng | Số lượng |
|---|---:|
| `nguoi_dung` | 47 (1 chủ trọ, 1 quản lý, 45 người thuê) |
| `khu_tro` | 3 (khu vực: Bình Thạnh, Thủ Đức, Gò Vấp) |
| `phong` | 60 (45 đã thuê, 9 trống, 6 đang sửa) |
| `bieu_gia` | 3 |
| `hop_dong` | 45 |
| `chi_so_dien_nuoc` | 315 (45 phòng × 7 tháng, gồm tháng gốc) |
| `hoa_don` | 270 (45 hợp đồng × 6 tháng) |
| `chi_tiet_hoa_don` | 1350 (5 khoản/hóa đơn) |
| `thanh_toan` | 234 |
| `bao_su_co` | 10 |
| `lich_xem_phong` | 9 |
| `anh_phong` | 60 (1 ảnh đại diện/phòng, khớp `phong.anh_url`) |
| `nguoi_luu_tru` | 6 (3 đã duyệt, 3 chờ duyệt) |
| `thong_bao` | 0 (phát sinh khi thao tác) |

Dữ liệu được thiết kế để demo:

- 9 phòng trống cho app Client tìm và đặt lịch.
- 5 phòng có tháng gần nhất tiêu thụ điện gấp 3 lần bình thường.
- Nhiều hóa đơn quá hạn hơn 10 ngày để demo báo cáo công nợ.
- Đủ trạng thái hóa đơn: `CHUA_THU`, `MOT_PHAN`, `DA_THU`, `QUA_HAN`.

Đếm lại sau khi chạy seed:

```sql
SELECT 'nguoi_dung' AS bang, count(*) FROM nguoi_dung
UNION ALL SELECT 'khu_tro', count(*) FROM khu_tro
UNION ALL SELECT 'phong', count(*) FROM phong
UNION ALL SELECT 'hop_dong', count(*) FROM hop_dong
UNION ALL SELECT 'chi_so_dien_nuoc', count(*) FROM chi_so_dien_nuoc
UNION ALL SELECT 'hoa_don', count(*) FROM hoa_don
UNION ALL SELECT 'chi_tiet_hoa_don', count(*) FROM chi_tiet_hoa_don
UNION ALL SELECT 'thanh_toan', count(*) FROM thanh_toan
UNION ALL SELECT 'bao_su_co', count(*) FROM bao_su_co
UNION ALL SELECT 'lich_xem_phong', count(*) FROM lich_xem_phong
UNION ALL SELECT 'anh_phong', count(*) FROM anh_phong
UNION ALL SELECT 'nguoi_luu_tru', count(*) FROM nguoi_luu_tru
UNION ALL SELECT 'thong_bao', count(*) FROM thong_bao;
```

## Kiểm thử API

Bộ kiểm thử tự động nằm ngay trong repo (`backend/test/`), dùng PGlite
(PostgreSQL nhúng) nên **không cần cài PostgreSQL hay Docker**:

```bash
cd backend
npm install          # lần đầu, cài cả devDependencies
npm test             # chạy test:sql, test:migration rồi test:api
# hoặc chạy riêng
npm run test:sql         # schema.sql + seed.sql, kiểm tra đủ số lượng + dữ liệu cải tiến
npm run test:migration   # migration 2 lần trên schema mới và schema cũ A15 (39 ca)
npm run test:api         # 282 ca end-to-end gọi API thật qua HTTP
```

Kết quả lần chạy cuối: **282/282 ca API đạt**, **39/39 ca migration đạt**, `test:sql` đạt (mốc A15: 88 ca API). Bộ test bao gồm:

- Health check, đăng ký, đăng nhập, sai mật khẩu → 401.
- Không token → 401; sai vai trò → 403 (kể cả `QUAN_LY` xem doanh thu / sửa biểu giá / thao tác ảnh phòng).
- Tìm phòng, lọc khu vực (`GET /khu-vuc`, `khuVuc=` khớp `khu_tro.khu_vuc`, không hiểu nhầm wildcard `%`/`_`), giá, thử SQL injection `'; DROP TABLE phong; --`.
- Tham số sai (`dienTichTu=abc`, `limit` âm) trả 400/được kẹp an toàn thay vì 500.
- Tạo / hủy hợp đồng, kiểm tra phòng về `TRONG`, xóa phòng còn hợp đồng → 409.
- Không kích hoạt lại hợp đồng đã hủy → 409; sửa `ket_thuc` trước `bat_dau` → 400; báo chấm dứt trước ≥ 7 ngày, bàn giao đúng ngày (phòng về `TRONG`), chặn sửa/ thao tác sai trạng thái → 409.
- Ghi chỉ số: tự lấy đầu kỳ, trùng tháng → 409, cuối < đầu → 400, cảnh báo tăng vọt.
- Phát hành hóa đơn hàng loạt: đủ 15 hóa đơn, đủ 5 khoản, tổng chi tiết khớp tổng hóa đơn.
- Phát hành lần 2 không nhân đôi hóa đơn; thiếu `khuTro` → 400 với thông báo rõ.
- Trạng thái `QUA_HAN` được suy ra đúng dù cột `trang_thai` còn giá trị cũ.
- Xác nhận thanh toán cộng đúng tiền, xác nhận lần 2 → 409; ép lỗi giữa transaction → 500 và rollback giữ nguyên dữ liệu.
- Gửi chuyển khoản thiếu ảnh → 400; trùng giao dịch chờ → 409.
- Báo cáo công nợ, lấp đầy, doanh thu, tiêu thụ bất thường, tổng quan.
- Token ký thuật toán khác HS256 → 401; chủ trọ không thấy CCCD/SĐT người thuê khu khác.
- Trường không bắt buộc gửi chuỗi rỗng (`tien_ich`, `anh_url`) lưu `null`, không lỗi 400.
- Ảnh phòng: upload JPG/PNG/WEBP ≤ 5 MB, tối đa 8 ảnh, ảnh đầu tự đại diện, `PATCH` đặt đại diện, `DELETE`, đồng bộ `phong.anh_url`, `GET /phong/:id` trả `anh_phong` đại diện trước.
- Lưu trú: `GIA_DINH` (đại diện + thành viên) / `O_GHEP`, CCCD 9/12 số, chặn trùng CCCD đang ở → 409, sửa/gửi lại, duyệt/từ chối/ngừng.
- Lịch xem: `QUAN_LY` + `CHU_TRO` cùng thao tác, `DA_XEM` + `nguoi_dan_id` + `ghi_chu`; thông báo (`GET /thong-bao`, `khong-doc`, đánh dấu đọc, đọc tất cả) + hook trong transaction.

Chi tiết bộ kiểm thử backend (mốc A15: 88 ca/9 nhóm; hiện tại 282 ca API + 39 ca migration) nằm trong
[`docs/BAO_CAO_THANH_VIEN_A.md`](docs/BAO_CAO_THANH_VIEN_A.md).
GitHub Actions chạy lại `npm test` mỗi lần push vào `main` (workflow
`.github/workflows/backend-test.yml`).

### Kiểm thử App Client

```powershell
cd client-flutter
flutter analyze     # No issues found!
flutter test        # 45/45 pass
```

Chi tiết 10 ca kiểm thử chức năng (bản A15) + bảng 45 test tự động + kiểm thử bổ sung C1–C13:
[`docs/bao-cao-muc-7-kiem-thu-client.md`](docs/bao-cao-muc-7-kiem-thu-client.md).

### Import Postman

1. Mở Postman → **Import** → chọn
   `backend/postman/555Rental.postman_collection.json` (11 folder, 90 request).
2. Chạy lần lượt 3 request đăng nhập trong folder **0. Auth**; token được tự
   lưu vào biến collection.
3. Chạy các request còn lại. Các request “mong đợi 403” dùng để chứng minh
   phân quyền backend.

## Triển khai

### Supabase

1. Tạo project Free.
2. SQL Editor → chạy `schema.sql`, sau đó `seed.sql`.
3. Storage → tạo bucket tên `anh`, để **Public** (hoặc dùng signed URL).
4. Connect → **Connection pooling → Session mode** → copy chuỗi kết nối cổng
   `5432` để đặt vào `DATABASE_URL`.

### Render

Cách nhanh: **New → Blueprint** → chọn repo này → Render đọc `backend/render.yaml`.

Cách thủ công:

1. **New → Web Service** → chọn repo.
2. Root Directory: `backend`.
3. Runtime: Node.
4. Build Command: `npm install`.
5. Start Command: `node src/index.js`.
6. Health Check Path: `/health`.
7. Plan: Free.
8. Environment Variables: `DATABASE_URL`, `JWT_SECRET`, `PGSSL=true`,
   `SUPABASE_URL`, `SUPABASE_SERVICE_KEY`, `SUPABASE_BUCKET=anh`.
9. Deploy, sau đó mở `/health` kiểm tra `"db": "ok"`.

Chi tiết lỗi thường gặp (IPv6, SSL, 502, Render ngủ) xem mục 6 của
[`docs/BAO_CAO_THANH_VIEN_A.md`](docs/BAO_CAO_THANH_VIEN_A.md).

## Tài liệu báo cáo

| Tài liệu | Nội dung |
|---|---|
| [`docs/BAO_CAO_THANH_VIEN_A.md`](docs/BAO_CAO_THANH_VIEN_A.md) | Mục 3, 4, 6, 7, 8, 9 phần Backend – CSDL – triển khai (bản A15) |
| [`docs/bao-cao-muc-1-gioi-thieu.md`](docs/bao-cao-muc-1-gioi-thieu.md) | Mục 1: bối cảnh, mục tiêu, phạm vi, kiến trúc tổng thể, kết quả |
| [`docs/bao-cao-muc-2-phan-tich-yeu-cau.md`](docs/bao-cao-muc-2-phan-tich-yeu-cau.md) | Mục 2: bối cảnh, phạm vi, tác nhân, use case |
| [`docs/bao-cao-muc-5-giao-dien-admin.md`](docs/bao-cao-muc-5-giao-dien-admin.md) | Mục 5: kiến trúc, điều hướng, 12 màn hình Admin (bản A15) |
| [`docs/bao-cao-muc-5-giao-dien-client.md`](docs/bao-cao-muc-5-giao-dien-client.md) | Mục 5: kiến trúc, điều hướng, 19 màn hình App Client + bổ sung sau A15 |
| [`docs/bao-cao-muc-7-kiem-thu-admin.md`](docs/bao-cao-muc-7-kiem-thu-admin.md) | 26 ca kiểm thử App Admin (bản A15) |
| [`docs/bao-cao-cai-tien-admin.md`](docs/bao-cao-cai-tien-admin.md) | Báo cáo kiểm thử cải tiến App Admin B1–B11 (minh chứng 174 PNG + 18 tệp log/release-info: 17 tệp log + `release-info.txt`) |
| [`docs/bao-cao-cai-tien-toan-dien.md`](docs/bao-cao-cai-tien-toan-dien.md) | Báo cáo tổng hợp đợt cải tiến sau A15: CSDL 14 bảng/23 FK, 67 endpoint, Admin v1.1.0, Client v1.1.0, CI/production, lịch sử PR #15–#26, hạn chế |
| [`docs/slide-bao-ve-555Rental.pptx`](docs/slide-bao-ve-555Rental.pptx) / [`docs/slide-bao-ve-555Rental.pdf`](docs/slide-bao-ve-555Rental.pdf) | Slide bảo vệ 15 slide 16:9 tiếng Việt (có speaker notes), bản PDF để chiếu khi không mở PowerPoint |
| [`docs/bao-cao-muc-7-kiem-thu-client.md`](docs/bao-cao-muc-7-kiem-thu-client.md) | 10 ca kiểm thử App Client (A15) + 45 test tự động + kiểm thử bổ sung C1–C13 + mã lỗi API thật |
| [`docs/bien-ban-smoke-production-khach-20261224.md`](docs/bien-ban-smoke-production-khach-20261224.md) | Biên bản smoke production phần API khách (C13) |
| [`docs/bao-cao-muc-8-9-phan-cong-tu-danh-gia.md`](docs/bao-cao-muc-8-9-phan-cong-tu-danh-gia.md) | Mục 8–9 phần App Admin (B) và App Client (C) |
| [`docs/huong-dan-build-apk.md`](docs/huong-dan-build-apk.md) | Build, ký và cài APK Admin |
| [`docs/huong-dan-build-apk-client.md`](docs/huong-dan-build-apk-client.md) | Build, ký và cài APK Client |
| [`docs/kich-ban-video-admin.md`](docs/kich-ban-video-admin.md) | Kịch bản video phần Admin |
| [`docs/kich-ban-video-client.md`](docs/kich-ban-video-client.md) | Kịch bản video phần Client (5–6 phút, 10 cảnh) |
| [`docs/minh-chung/README.md`](docs/minh-chung/README.md) | Danh sách ảnh/video minh chứng và cách chụp (mục 6.4 Client, mục 7 Admin cải tiến) |
| [`docs/minh-chung/cai-tien-admin/README.md`](docs/minh-chung/cai-tien-admin/README.md) | Chi tiết minh chứng cải tiến App Admin B1–B11 |
| [`docs/cau-hoi-bao-ve-admin.md`](docs/cau-hoi-bao-ve-admin.md) | 6 câu hỏi bảo vệ phần Admin |
| [`docs/cau-hoi-bao-ve-client.md`](docs/cau-hoi-bao-ve-client.md) | 10 câu hỏi bảo vệ phần Client |
| [`docs/checklist-18-muc.md`](docs/checklist-18-muc.md) | Checklist 18 mục trước khi nộp |
| [`docs/bao-cao/README.md`](docs/bao-cao/README.md) | Chỉ mục các bản báo cáo đồ án và báo cáo Lab A15 |
| [`docs/bao-cao/BaoCao_LabA15-Nhom555.pdf`](docs/bao-cao/BaoCao_LabA15-Nhom555.pdf) / `.docx` | Báo cáo Lab A15 (51 trang): sprint review, Git, dữ liệu thật, bản release, kịch bản bảo vệ |
| [`admin-android/README.md`](admin-android/README.md) | Cấu trúc, tính năng cải tiến, APK release và giới hạn App Admin |
| [`client-flutter/README.md`](client-flutter/README.md) | Cấu trúc, API sử dụng, 45 test, build APK Client v1.1.0 |
| [`backend/README.md`](backend/README.md) | Cài đặt backend, migration, cấu trúc test, endpoint phía khách |

## Lab A15 — Sprint review & làm việc chung trên Git

Bài lab nhóm A15 (sprint cuối 12/12 – 18/12/2026, họp sprint review lúc 11h00 ngày 18/12/2026) được lưu đầy đủ trong repo:

| Tài liệu / minh chứng | Nội dung |
|---|---|
| [`docs/BienBanSprint.md`](docs/BienBanSprint.md) | Biên bản sprint review theo mẫu bảng 23: cam kết → kết quả, demo, số liệu sprint, việc chưa xong & lý do thật, cam kết sprint tới, rút kinh nghiệm |
| [`docs/KichBanDemo.md`](docs/KichBanDemo.md) | Kịch bản demo bảo vệ 12 phút theo mẫu bảng 30: 9 việc chuẩn bị, dàn bài từng phút, 5 quy tắc demo, 11 câu Q&A, kế hoạch 2 lượt tập (ghi rõ chưa thực hiện tại 18/12/2026) và phương án dự phòng |
| [`docs/PhanCong.md`](docs/PhanCong.md) | Phân công kèm số commit thật từng người: **40 / 31 / 32** commit tác giả (Quang / Vinh / ChiThanh), đều vượt mốc ≥ 15 commit/người; 9 commit merge báo cáo riêng; tổng 103 tác giả + 9 merge = 112 commit |
| [`docs/minh-chung-a15/`](docs/minh-chung-a15/README.md) | 15 tệp minh chứng: `api-data-counts.txt` (1 008 dòng / 10 bảng), `release-install.txt` + 6 ảnh cài bản release trên Pixel 6 và Pixel Tablet, `git-history-graph.png` + `git-history.txt`, `branch-protection.json`, `xung-dot-01/02/03.txt` |
| [`docs/bao-cao/BaoCao_LabA15-Nhom555.pdf`](docs/bao-cao/BaoCao_LabA15-Nhom555.pdf) / `.docx` | Báo cáo Lab A15 (51 trang, 35 bảng, 13 hình): toàn bộ nội dung A15, số liệu thật và 4 phụ lục minh chứng |

Quy trình Git áp dụng cho A15: mỗi thay đổi đi trên nhánh riêng → Pull Request → merge vào `main` (không đẩy thẳng). Commit theo quy ước `feat:`, `fix:`, `refactor:`, `style:`, `docs:`, `test:`, `chore:`, câu lệnh dạng mệnh lệnh, dưới 60 ký tự, không dấu tiếng Việt. Tính đến mốc chốt A15 (hết PR #8), đã merge 8 Pull Request vào `main`:

| PR | Nhánh | Nội dung chính | Merge |
|---|---|---|---|
| #1 | `docs/a15-sprint-review` | Biên bản sprint, bảng phân công, kịch bản demo 12 phút, dữ liệu thật, cài bản release | `2df6e97` |
| #2 | `docs/a15-readme` | Mục Lab A15 trong README.md | `a053e89` |
| #3 | `docs/a15-kich-ban-vinh` | Điểm nhấn phía Admin trong dòng 9–10 `docs/KichBanDemo.md` | `5060d75` |
| #4 | `docs/a15-kich-ban-thanh` | Điểm nhấn phía Client; xung đột Git thật lúc 12:55:35 18/12/2026 ở dòng 9–10 `docs/KichBanDemo.md`, gộp cả hai phía tại merge commit `134b0e9` (hai nhánh cha `ca4f4b6` + `5060d75`) | `8c7a7a2` |
| #5 | `docs/c-bo-mat-khau-keystore-client` | Bỏ mật khẩu demo khóa ký, xác nhận keystore Client ngoài lịch sử (tác giả `Nguyen Pham Chi Thanh`) | `994cf73` |
| #6 | `docs/dong-bo-bao-cao-18-12` | Đồng bộ báo cáo 18/12 (97 commit, 17 ảnh Admin, TC-A18/A23), regenerate PDF/DOCX (tác giả `ChiThanh`) | `0f6521f` |
| #7 | `docs/c-loc-san-tai-lieu-18-12` | Lọc sạn tài liệu Client, sửa comment định dạng, regenerate báo cáo 18/12 (tác giả `ChiThanh`) | `b9b9056` |
| #8 | `docs/a15-minh-chung-bao-cao` | Chốt biên bản/phân công/kịch bản; thêm lịch sử Git, phản hồi branch protection, báo cáo A15 DOCX/PDF; cập nhật README và chỉ mục báo cáo | PR #8 (4 commit `docs:` của Quang) |

- **Bảo vệ nhánh `main`:** bật branch protection — bắt buộc Pull Request + 1 phê duyệt, tự hủy phê duyệt cũ khi có commit mới (`dismiss_stale_reviews`), bắt buộc giải quyết hội thoại, cấm force-push và xóa nhánh. Phản hồi GET thật lưu tại `docs/minh-chung-a15/branch-protection.json`. `enforce_admins: false` là lựa chọn có chủ đích vì nhóm chỉ có một tài khoản GitHub thao tác thật; mọi thay đổi vẫn đi qua PR #1–#8 (PR #5–#7 do tài khoản đồng đội Nguyễn Phạm Chí Thành thực hiện).
- **Lịch sử Git sau PR #8 (mốc chốt A15):** **112 commit** = 103 commit tác giả (Nguyễn Việt Quang 40, Trần Phước Vinh 31, Nguyễn Phạm Chí Thành 32) + 9 commit merge (8 merge PR #1–#8 + 1 merge gỡ xung đột `134b0e9`); tổng gồm merge: 49 / 31 / 32. Ảnh `docs/minh-chung-a15/git-history-graph.png` và `git-history.txt` được chụp lúc 12h58 ngày 18/12/2026 (sau PR #4, trước PR #5–#8: 101 commit, 4 nhánh đã merge) — giữ nguyên mốc thật, không chỉnh sửa lại.
- **Sau mốc chốt A15:** các PR tài liệu #9–#14 (đồng bộ số liệu, sửa `build-d.ps1`, làm rõ mốc snapshot, sửa thông tin thiết bị kiểm thử Pixel 6 thành Android 14 – API 34 và rebuild báo cáo chính 33 trang / phụ lục 94 trang; báo cáo A15 51 trang) chỉ cập nhật tài liệu và báo cáo, không thay đổi mã nguồn.
- **Việc chưa làm tại 18/12/2026:** tập trọn vẹn kịch bản demo 2 lượt có bấm đồng hồ, chốt slide bảo vệ và thử mạng 4G dự phòng; kế hoạch 20–21/12/2026 và người phụ trách được ghi rõ trong `docs/BienBanSprint.md`, `docs/KichBanDemo.md` và mục 6.6 của báo cáo A15. Cập nhật 24/12/2026: slide bảo vệ đã có (`docs/slide-bao-ve-555Rental.pptx` / `.pdf`, 15 slide); tập trọn vẹn 2 lượt có bấm giờ, thử mạng 4G và quay video mới cho đợt cải tiến vẫn chưa thực hiện — hai video hiện tại (`admin-demo.mp4`, `client-demo.mp4`) vẫn là bản A15, đợt cải tiến dùng 174 PNG + 17 ảnh Client bổ sung và kịch bản quay bổ sung trong `docs/kich-ban-video-*.md`.
- **Đợt cải tiến sau A15 (22–24/12/2026, PR #15–#26; tài liệu/CI: #22–#26):** có thay đổi mã nguồn/CSDL — 14 bảng, 65 route nghiệp vụ + `/health` + `GET /` (67 endpoint), 282 ca API + 39 ca migration, Postman 11 folder/90 request, App Client 19 màn/45 test/APK v1.1.0, App Admin 11 Fragment + 4 Activity/APK v1.1.0, deploy production mới nhất `live`; **các số liệu mốc A15 ở trên (48 endpoint, 11 bảng, 1 008 dòng/10 bảng, 88 ca, 21 test, 112 commit...) được giữ nguyên làm mốc lịch sử**, chi tiết đợt cải tiến xem [`docs/bao-cao-cai-tien-toan-dien.md`](docs/bao-cao-cai-tien-toan-dien.md), [`docs/bao-cao-cai-tien-admin.md`](docs/bao-cao-cai-tien-admin.md), `docs/bao-cao-muc-7-kiem-thu-client.md` và `docs/bien-ban-smoke-production-khach-20261224.md`.

## Bảo mật

- Mật khẩu băm bằng `bcrypt` (10 vòng), không bao giờ trả về client.
- JWT ký bằng `JWT_SECRET`, hạn 7 ngày.
- Mọi câu SQL dùng tham số `$1, $2`, không nối chuỗi.
- `.env` nằm trong `.gitignore`; repo chỉ có `.env.example`.
- Ảnh giới hạn 5 MB; ảnh phòng chỉ nhận JPEG/PNG/WEBP và tối đa 8 ảnh/phòng, ảnh biên lai/sự cố nhận JPEG/PNG/WEBP/GIF; production lưu trên
  Supabase Storage, không lưu base64 trong CSDL.
- CORS bật cho app di động; có thể giới hạn origin khi cần.
- Phân quyền kiểm tra ở backend (`xacThuc` + `choPhep`); thao tác ảnh phòng và báo chấm dứt/bàn giao chỉ `CHU_TRO`.

## Hạn chế và hướng phát triển

- Chưa tích hợp VietQR động (số tiền + nội dung chuyển khoản).
- Chưa xuất hợp đồng / hóa đơn ra PDF.
- Chưa có thông báo đẩy hệ điều hành (FCM): App Admin dùng polling foreground 15 giây + chuông/badge cục bộ trên bảng `thong_bao` (đóng/force-stop app thì không nhận); App Client đang dùng màn hình nhắc hạn và badge trên AppBar.
- Video minh chứng `admin-demo.mp4` và `client-demo.mp4` vẫn là bản A15 (chưa quay riêng cho đợt cải tiến; đã có 174 PNG Admin cải tiến và 17 ảnh Client bổ sung).
- Dữ liệu production sau migration có 60 ảnh phòng (1 ảnh/phòng); chưa có phòng nhiều ảnh trên production (đã test nhiều ảnh trên backend local).
- App Client đặt timeout 90 giây vì Render Free ngủ sau 15 phút; lần gọi đầu có thể chậm 30–60 giây.
- Render Free ngủ sau 15 phút, cần đánh thức trước khi demo.
- Supabase Free tạm dừng sau 7 ngày không hoạt động, cần khôi phục trước buổi bảo vệ.

## Đóng góp

| Thành viên | Phần trăm | Phần phụ trách |
|---|---|---|
| Nguyễn Việt Quang | 34% | Node.js/Express + PostgreSQL (Supabase) + Render: `schema.sql`/`seed.sql` (14 bảng), `migrations/cai-tien.sql`, 65 route nghiệp vụ + `/health` + `GET /`, JWT/bcrypt, phân quyền, nghiệp vụ ghi chỉ số – hóa đơn – thanh toán – sự cố – lịch xem – báo cáo + cải tiến sau A15 (khu vực, ảnh phòng, lưu trú, thông báo, chấm dứt/bàn giao); `api.md`, Postman (11 folder, 90 request), README; 282 ca kiểm thử backend + 39 ca migration (mốc A15: 88 ca/9 nhóm); báo cáo mục 3, 4, 6, 8–9 phần A, báo cáo A15; biên bản sprint, kịch bản demo, checklist 18 mục; tích hợp Git |
| Trần Phước Vinh | 33% | App Admin Android (Java + XML): 11 Fragment + 4 Activity, 8 RecyclerView, 2 biểu đồ, Retrofit 2 + Gson, token interceptor, phân quyền `CHU_TRO`/`QUAN_LY`, 3 trạng thái, xoay màn hình, ký APK release v1.1.0; cải tiến B1–B11 (lưu trú, khu vực, ảnh phòng, lịch xem `DA_XEM`, thông báo polling, hợp đồng chấm dứt/bàn giao); 26 ca kiểm thử A15 + báo cáo kiểm thử cải tiến, 17 ảnh A15 + 174 PNG + 18 tệp log/release-info, video 2:25; báo cáo mục 2, 5, 7 (Admin), 8–9 phần B, `docs/bao-cao-cai-tien-admin.md`, README, hướng dẫn build APK, kịch bản video, Q&A |
| Nguyễn Phạm Chí Thành | 33% | App Client Flutter (Dart) + `backend/src/routes/khach.js` (17 endpoint): 19 tệp màn hình, 5 tab `NavigationBar` + `Drawer`, tìm phòng + chip khu vực, bộ sưu tập ảnh phòng, đặt/hủy lịch kèm Hoàn tác + `DA_XEM`/ghi chú, khai báo lưu trú, hợp đồng chấm dứt/bàn giao, hóa đơn, thanh toán kèm biên lai, sự cố + timeline, nhắc hạn, tài khoản; `flutter analyze` sạch, 45 test tự động, 10 ca kiểm thử A15, ký APK release v1.1.0; 14 ảnh A15 + 17 ảnh bổ sung, video 5:41; biên bản smoke production C13; báo cáo mục 1, 5, 7 (Client), 8–9 phần C, README Client, kịch bản video, Q&A |

## Giấy phép

Đồ án học tập, không dùng cho mục đích thương mại.
