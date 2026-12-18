# Minh chứng Lab A15 — Sprint review & làm việc chung trên Git

Thư mục này chứa bằng chứng thật cho bài A15 của **Nhóm 555 — INT4211 — Đề 12**
(555Rental — Hệ thống quản lý nhà trọ – phòng cho thuê), chốt ngày **18/12/2026**.

| Tệp | Nội dung | Cách kiểm chứng |
|---|---|---|
| `api-data-counts.txt` | Đếm dữ liệu thật qua API production: **1 008 dòng** / 10 bảng (48 người dùng, 60 phòng, 45 hợp đồng, 318 chỉ số, 270 hóa đơn, 236 thanh toán, 15 sự cố, 10 lịch xem), dữ liệu có dấu tiếng Việt | Gọi lại `/health`, `/auth/dang-nhap`, các endpoint quản trị |
| `release-install.txt` | Cài 2 APK release lên 2 emulator thật bằng adb: Pixel 6 (Admin) + Pixel Tablet (Client); `dumpsys package` hiện `versionName=1.0.0`, `versionCode=1`, chữ ký v2; SHA-256 2 APK (Admin ký lại bằng khóa mới ngày 18/12/2026, phải gỡ bản khóa cũ trước khi cài) | `adb -s <id> shell dumpsys package <pkg>` |
| `a15-release-admin-login.png` | Màn đăng nhập app Admin bản release trên Pixel 6 | Ảnh chụp 18/12/2026 |
| `a15-release-admin-dashboard.png` | App Admin sau khi đăng nhập `chutro@555rental.vn`: Tổng quan 60 phòng / 45 đã thuê / 9 trống / 6 đang sửa; 8 sự cố mới / 4 đang xử lý | Ảnh chụp 18/12/2026 |
| `a15-release-client-login.png` | Màn đăng nhập app Client bản release trên Pixel 6 | Ảnh chụp 18/12/2026 |
| `a15-release-client-home.png` | App Client sau khi đăng nhập `nguoithue01@555rental.vn`: Trang chủ "Nguyễn An", 2 việc cần xử lý, hóa đơn 10/2026 quá hạn 38 ngày còn nợ 1 904 800 đ | Ảnh chụp 18/12/2026 |
| `a15-device2-client-login.png` | Màn đăng nhập app Client bản release trên emulator Pixel Tablet (máy thứ 2) | Ảnh chụp 18/12/2026 |
| `a15-device2-client-home.png` | App Client trên Pixel Tablet sau khi đăng nhập, thấy cùng dữ liệu thật từ backend | Ảnh chụp 18/12/2026 |

## Tài liệu A15

- `../BienBanSprint.md` — biên bản sprint review (mẫu bảng 23, số liệu thật)
- `../KichBanDemo.md` — kịch bản demo 12 phút đã điền đầy đủ (mẫu bảng 30)
- `../PhanCong.md` — bảng phân công kèm số commit thật từng người
- `../bao-cao/` — báo cáo A15 (DOCX + PDF) sẽ bổ sung ở PR cuối của A15

## Ghi chú trung thực

- Thiết bị demo là **emulator** (Pixel 6 và Pixel Tablet, Android 14 – API 34) chạy trên laptop;
  nhóm không có điện thoại thật.
- App Admin trong repo đã được ký lại bằng **khóa mới** ngày 18/12/2026 sau khi khóa cũ bị lộ;
  emulator đang cài bản cũ phải `adb uninstall com.nhom555.rentaladmin` rồi cài lại.
  Ảnh `a15-release-admin-*.png` được chụp lại từ bản APK mới này.
- Ảnh chụp bằng `adb shell screencap` ngày 18/12/2026; không chỉnh sửa nội dung ảnh.
- Số liệu lấy từ API production và lịch sử Git thật, không nhập tay theo trí nhớ.
