# 555Rental Khách – App Client (Flutter)

App dành cho **người thuê** trong hệ thống quản lý nhà trọ – đồ án cuối kỳ **INT4211**, đề 12, **Nhóm 555**.

- Backend dùng chung: `https://rental-nhom555-api.onrender.com`
- APK release hiện hành (v1.1.0): [`releases/555Rental-Khach-v1.1.0.apk`](releases/555Rental-Khach-v1.1.0.apk) — 58.291.727 bytes, SHA-256 `F8B009CAC37B59ABFBBDCE7B3B549A0AA64F7D2CC2D92635C23D4608F201650E`, `versionName 1.1.0` / `versionCode 2`, ký cùng keystore với bản trước.
- Bản A15 giữ nguyên làm mốc lịch sử: [`releases/555Rental-Khach-v1.0.0.apk`](releases/555Rental-Khach-v1.0.0.apk) (58.012.863 bytes, SHA-256 `C7BCA9DA5C354EF5A28AD497A785617AE93AA6AFBA4423FD7F062DB3258C5079`, không ghi đè).
- Báo cáo giao diện: [`../docs/bao-cao-muc-5-giao-dien-client.md`](../docs/bao-cao-muc-5-giao-dien-client.md)
- Hướng dẫn build: [`../docs/huong-dan-build-apk-client.md`](../docs/huong-dan-build-apk-client.md)
- Danh sách ảnh/video minh chứng: [`../docs/minh-chung/README.md`](../docs/minh-chung/README.md) (mục 6)
- Biên bản smoke production phần khách (C13): [`../docs/bien-ban-smoke-production-khach-20261224.md`](../docs/bien-ban-smoke-production-khach-20261224.md)
- Nền tảng: **chỉ Android** – không có thư mục `ios/`, `web/`, `windows/` (chỉ phát hành APK; `http.MultipartFile.fromPath` gửi ảnh biên lai/sự cố không chạy trên web).

## Tính năng

| Nhóm | Chức năng |
|---|---|
| Tài khoản | Đăng nhập, đăng ký, lưu phiên JWT, tự đăng xuất khi 401, đổi địa chỉ API, đăng xuất |
| Tìm phòng | **Chip khu vực** (lấy từ `GET /khu-vuc`, có nút Thử lại khi lỗi) + lọc theo khoảng giá / diện tích, danh sách phòng trống, ảnh đại diện, chi tiết phòng, bảng giá điện nước, tiện ích, liên hệ chủ trọ |
| Chi tiết phòng | **Bộ sưu tập ảnh** vuốt ngang `BoSuuTapAnh` (`anh_phong`, ảnh đại diện trước, bộ đếm `1/n`; 1 ảnh ẩn bộ đếm; không ảnh hiện “Chưa có ảnh”) |
| Đặt lịch | Chọn ngày + giờ, đặt lịch xem phòng, hủy lịch có xác nhận và **Hoàn tác**, hiển thị trạng thái `Đã xem` và ghi chú từ chủ trọ |
| Hợp đồng | Thời hạn, tiền cọc, thanh tiến trình, cảnh báo **≤ 30 ngày** hoặc quá hạn; trạng thái **Sắp kết thúc / Đã kết thúc** kèm ngày mong kết thúc, lý do và tình trạng bàn giao |
| Khai báo lưu trú | Danh sách nhóm khai báo theo phòng, khai mới hộ gia đình (đại diện + thành viên) hoặc ở ghép (bản thân), sửa & **gửi lại** khi bị từ chối |
| Hóa đơn | Danh sách + tổng nợ, chi tiết từng khoản, chỉ số điện/nước, lịch sử thanh toán |
| Thanh toán | Gửi xác nhận chuyển khoản kèm **ảnh biên lai**, chống gửi trùng, lịch sử giao dịch |
| Sự cố | Báo sự cố kèm ảnh, theo dõi timeline: Đã gửi → Đang xử lý → Hoàn tất |
| Nhắc hạn | Hóa đơn đến hạn/quá hạn, hợp đồng sắp hết hạn, badge trên AppBar |

## Công nghệ

| Thư viện | Dùng cho |
|---|---|
| `http` | Gọi REST API, multipart upload |
| `shared_preferences` | Lưu token, hồ sơ, địa chỉ API |
| `image_picker` | Chọn ảnh biên lai / ảnh sự cố |
| `intl`, `flutter_localizations` | Định dạng tiền VND, ngày tháng, DatePicker/TimePicker tiếng Việt |

Yêu cầu: Flutter **3.35+** (máy build 3.47.3), Dart 3, Android SDK 36, `minSdk 24`.

## Chạy

```powershell
flutter pub get
flutter analyze     # No issues found!
flutter test        # 45/45 pass
flutter run
```

Mặc định app gọi backend Render. Muốn đổi: màn đăng nhập → **Địa chỉ API** → nhập URL → **Kiểm tra kết nối** → **Lưu**.

- Emulator + backend local: `http://10.0.2.2:3000`
- Máy thật + cáp USB: `adb reverse tcp:3000 tcp:3000` rồi `http://localhost:3000`

## Tài khoản demo

| Vai trò | Email | Mật khẩu |
|---|---|---|
| Người thuê | `nguoithue01@555rental.vn` | `123456` |
| Người thuê khác | `nguoithue02@555rental.vn` … `nguoithue45@555rental.vn` | `123456` |

> App Client chỉ cho vai trò `NGUOI_THUE` sử dụng các API `/…/cua-toi`. Tài khoản chủ trọ/quản lý dùng App Admin.

## Cấu trúc

```
lib/
├── main.dart                 # MaterialApp, locale vi, điều hướng khi hết phiên
├── core/
│   ├── api_service.dart      # GET/POST/PUT/PATCH/DELETE/multipart, token, timeout 90s, UTF-8, 401
│   ├── api_exception.dart
│   └── dinh_dang.dart        # tiền, ngày, tháng, nhắc hạn
├── models/                   # 10 model đọc JSON backend + tiện ích chuyển kiểu (có luu_tru.dart)
└── ui/
    ├── theme.dart            # theme Material 3 + màu trạng thái (DA_DUYET, CHO_DUYET, CHO_CHAM_DUT, DA_XEM, DA_CHAM_DUT, DA_ROI…)
    ├── widgets/              # AnhMang (loading/error), BoSuuTapAnh (PageView + chấm trang), NhanTrangThai, KhungDangTai/ManHinhLoi/MucRong/DongThongTin/TheSoLieu
    └── screens/              # 19 tệp màn hình (có luu_tru_screen.dart: LuuTruScreen + FormKhaiBaoLuuTru)
```

## API sử dụng

| Màn hình | Endpoint |
|---|---|
| Đăng nhập / đăng ký | `POST /auth/dang-nhap`, `POST /auth/dang-ky`, `GET /auth/toi` |
| Tìm phòng | `GET /khu-vuc`, `GET /phong?khuVuc=…`, `GET /phong/:id` (kèm `anh_phong`) |
| Đặt / hủy lịch | `POST /lich-xem-phong`, `GET /lich-xem-phong/cua-toi`, `DELETE /lich-xem-phong/:id` |
| Hợp đồng | `GET /hop-dong/cua-toi` (mặc định `HIEU_LUC`/`CHO_CHAM_DUT`/`DA_CHAM_DUT`; `?tatCa=1` lấy tất cả) |
| Khai báo lưu trú | `GET /luu-tru/cua-toi`, `POST /luu-tru`, `PUT /luu-tru/:id` |
| Hóa đơn | `GET /hoa-don/cua-toi` |
| Thanh toán | `POST /thanh-toan` (multipart, field ảnh `anh`), `GET /thanh-toan/cua-toi` |
| Sự cố | `POST /bao-su-co` (JSON hoặc multipart), `GET /bao-su-co/cua-toi` |
| Nhắc hạn | `GET /nhac-han` |
| Kiểm tra backend | `GET /health` |

Chi tiết request/response từng endpoint: [`../backend/api.md`](../backend/api.md) (mục 4, 5, 20, 21.2).

## Kiểm thử

```powershell
flutter test
```

| Tệp | Số test | Nội dung |
|---|---|---|
| `test/dinh_dang_test.dart` | 8 | Tiền VND, triệu/tỷ, ngày, tháng, nhắc hạn, rút gọn |
| `test/models_test.dart` | 12 | Đọc JSON thật: NUMERIC dạng chuỗi, null, mảng lồng, nhãn trạng thái; `anh_phong` + thứ tự ảnh; ngày cột DATE `YYYY-MM-DD` lẫn ISO, `conHieuLuc`; chấm dứt/bàn giao hợp đồng; `DA_XEM`/ghi chú; màu trạng thái mới |
| `test/login_screen_test.dart` | 5 | Validator đăng nhập/đăng ký, điền tài khoản demo, `Navigator.pop` |
| `test/luu_tru_test.dart` | 7 | `laCccdHopLe` (9/12 số), `laNgaySinhHopLe`, `NguoiLuuTru` (vai trò/trạng thái), chuẩn hoá `ngay_sinh` ISO → `YYYY-MM-DD`, `LuuTru.tuDanhSach` (gom nhóm, đại diện đầu, điều kiện được sửa) |
| `test/form_luu_tru_test.dart` | 13 | Form khai báo lưu trú: validate bắt buộc/CCCD/ngày sinh/trùng CCCD, payload `GIA_DINH` + `O_GHEP`, sửa & gửi lại `PUT /luu-tru/:id`, lỗi API + SnackBar, mất kết nối, chưa có hợp đồng, chỉ hợp đồng `HIEU_LUC`/`CHO_CHAM_DUT` mới chọn được phòng; `BoSuuTapAnh` (vuốt `1/3→3/3`, 1 ảnh ẩn bộ đếm, rỗng) |
| **Tổng** | **45** | `flutter test` đạt 45/45 |

Chi tiết 10 ca kiểm thử chức năng: [`../docs/bao-cao-muc-7-kiem-thu-client.md`](../docs/bao-cao-muc-7-kiem-thu-client.md).

Toàn bộ ảnh/video minh chứng được chụp trên **emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi**; nhóm không có điện thoại thật nên báo cáo ghi đúng thiết bị này.

## Build APK release

```powershell
flutter clean
flutter pub get
flutter build apk --release
Copy-Item build\app\outputs\flutter-apk\app-release.apk `
  releases\555Rental-Khach-v1.1.0.apk -Force
```

- `applicationId`: `vn.nhom555.rental_client`
- `versionName`: `1.1.0` (`versionCode 2`; `pubspec.yaml` đặt `version: 1.1.0+2`)
- APK v1.1.0 đã cài thử bằng `adb install -r` và mở `MainActivity` thành công trên **emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi**; `dumpsys package vn.nhom555.rental_client` hiện `versionName=1.1.0`, `versionCode=2`. Bản này build từ `main` sau PR #18/#19, gồm các tính năng cải tiến C1–C11.
- Ký bằng `android/app/555rental-release.jks` + `android/key.properties` (cả hai **không commit**, mật khẩu không lưu trong repo). Nếu thiếu, Gradle tự dùng debug key. Chứng chỉ ký của bản v1.1.0 trùng với v1.0.0 (`CN=Nguyen Pham Chi Thanh, OU=INT4211 Nhom 555, O=555Rental, L=TP.HCM, C=VN`).
- Chi tiết keystore, lỗi thường gặp: [`../docs/huong-dan-build-apk-client.md`](../docs/huong-dan-build-apk-client.md).

## Ghi chú kỹ thuật

- **Timeout 90 giây** vì Render Free ngủ sau 15 phút.
- **`utf8.decode(bodyBytes)`** để tiếng Việt không lỗi font.
- **401 chỉ coi là hết phiên khi có token** → đăng nhập sai vẫn hiện đúng lỗi backend.
- Mọi `setState`/`Navigator` sau `await` đều kiểm tra `mounted`.
- Cờ `_dangGui` chống bấm gửi hai lần; server cũng chặn giao dịch chờ trùng (`409`).
- `IndexedStack` giữ trạng thái 5 tab; `ListView.builder` cho danh sách dài.
- Ảnh mạng đi qua widget `AnhMang` (bọc duy nhất `Image.network`): `loadingBuilder` hiện vòng xoay, `errorBuilder`/URL rỗng hiện khung nền `AppColors.nen` + icon `Icons.image_not_supported_outlined` (kèm `thongDiepRong`, mặc định “Chưa có ảnh”), không làm văng app.
- `BoSuuTapAnh` nhận `dsAnh` đã sắp xếp (đại diện → `thu_tu` → `id`, fallback `anh_url`): `PageView` + chấm trang, bộ đếm `1/n` khi có từ 2 ảnh, `AnhMang` khi rỗng/1 ảnh.
- Form khai báo lưu trú kiểm tra phía app (bắt buộc họ tên, CCCD 9/12 số, ngày sinh `YYYY-MM-DD` có thật, CCCD không trùng trong cùng khai báo) trước khi gọi API; lỗi `ApiException` từ backend hiện trong khung `loi_gui_luu_tru` + SnackBar và cho gửi lại; mọi quyết định nghiệp vụ (hợp đồng hiệu lực, trùng CCCD, khóa nhóm) vẫn do backend kiểm tra.
- Màn Khai báo lưu trú mở từ Drawer và tab Tài khoản; khi mở form lấy hợp đồng từ `GET /hop-dong/cua-toi` nhưng **chỉ dùng hợp đồng còn hiệu lực** (`HopDong.conHieuLuc`: `HIEU_LUC` hoặc `CHO_CHAM_DUT`) để chọn phòng — hợp đồng `DA_CHAM_DUT`/`HET_HAN`/`DA_HUY` không hiện (tránh gửi xong mới bị `403`); danh sách rỗng thì hiện `chua_co_hop_dong` và không cho gửi.
- Ngày dạng cột DATE (`bat_dau`, `ket_thuc`, `ngay_mong_ket_thuc`, `ngay_bao_cham_dut`, `han_thanh_toan`) backend trả chuỗi `YYYY-MM-DD`; `DateTime.tryParse` của Dart hiểu đúng ngày này theo giờ địa phương. Các cột TIMESTAMPTZ (`ban_giao_luc`, `thoi_diem`, `thoi_gian`, `tao_luc`…) vẫn là ISO 8601 và được quy đổi giờ máy khi hiển thị.
- `NguoiLuuTru.tuJson` chuẩn hoá `ngay_sinh` về `YYYY-MM-DD` (backend trả sẵn; nếu gặp ISO timestamp từ bản backend cũ như `1998-03-11T17:00:00.000Z` thì quy theo UTC+7 thành `1998-03-12`) để ô ngày sinh trong form sửa hợp lệ và gửi lại được ngay.
