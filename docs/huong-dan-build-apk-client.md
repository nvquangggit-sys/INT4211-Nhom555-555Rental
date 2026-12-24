# Hướng dẫn build và cài APK App Client

> Áp dụng cho `client-flutter/` – **555Rental Khách**.
> APK đã build sẵn: `client-flutter/releases/555Rental-Khach-v1.1.0.apk` (bản hiện hành `1.1.0+2`).
> Bản A15 `555Rental-Khach-v1.0.0.apk` vẫn giữ nguyên trong `releases/` làm mốc lịch sử.
> (cùng bản build mới nhất: `client-flutter/build/app/outputs/flutter-apk/app-release.apk`).

## 1. Yêu cầu môi trường

| Thành phần | Phiên bản đã dùng / ghi chú |
|---|---|
| Flutter | 3.35 trở lên; máy build dùng **3.47.3** |
| Dart | 3.13.3 (đi kèm Flutter) |
| JDK | 17 trở lên (máy build dùng JBR 25 của Android Studio) |
| Android SDK | `compileSdk 36`, `targetSdk 36`, `minSdk 24` |
| Gradle | Wrapper đi kèm project Flutter |
| Thiết bị | Android 7.0+ (API 24), bật “Cài đặt ứng dụng không rõ nguồn gốc” |

Kiểm tra:

```powershell
flutter --version
flutter doctor -v
```

## 2. Lấy mã nguồn và cài phụ thuộc

```powershell
git clone https://github.com/nvquangggit-sys/INT4211-Nhom555-555Rental.git
cd INT4211-Nhom555-555Rental\client-flutter
flutter pub get
```

Nếu máy chưa có `local.properties` (đường dẫn SDK), tạo file `client-flutter/android/local.properties`:

```properties
sdk.dir=C:\\Users\\<tên-máy>\\AppData\\Local\\Android\\Sdk
```

File này **không commit**.

## 3. Chạy thử và kiểm tra chất lượng

```powershell
flutter analyze           # Kỳ vọng: No issues found!
flutter test              # Kỳ vọng: +45: All tests passed!
flutter run               # Chạy debug trên máy thật/emulator
```

## 4. Build APK release

```powershell
flutter clean
flutter pub get
flutter build apk --release
```

Kết quả:

```
client-flutter/build/app/outputs/flutter-apk/app-release.apk
```

Sao chép thành tên phát hành:

```powershell
Copy-Item build\app\outputs\flutter-apk\app-release.apk `
  releases\555Rental-Khach-v1.1.0.apk -Force
```

> - Bản hiện hành **`1.1.0+2`** (build ngày 24/12/2026 từ `main` sau PR #18/#19): `555Rental-Khach-v1.1.0.apk`, **58.291.727 bytes**, SHA-256 `F8B009CAC37B59ABFBBDCE7B3B549A0AA64F7D2CC2D92635C23D4608F201650E`, `versionName=1.1.0`, `versionCode=2`; đã cài thử bằng `adb install -r` và mở được `MainActivity` trên emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi.
> - Bản A15 **`1.0.0+1`** (16/12/2026) vẫn giữ tại `releases/555Rental-Khach-v1.0.0.apk`: 58.012.863 bytes, SHA-256 `C7BCA9DA5C354EF5A28AD497A785617AE93AA6AFBA4423FD7F062DB3258C5079`; **không ghi đè**.
> - Cả hai bản dùng cùng chứng chỉ ký (`CN=Nguyen Pham Chi Thanh, OU=INT4211 Nhom 555, O=555Rental, L=TP.HCM, C=VN`).

> Nếu Gradle báo lỗi `Could not close incremental caches in ... kotlin\compileReleaseKotlin`:
> project đã đặt `kotlin.incremental=false` trong `client-flutter/android/gradle.properties` để tránh khóa file trên Windows/antivirus. Nếu vẫn lỗi, chạy `flutter clean` rồi build lại; có thể tạm tắt antivirus khi build.

## 5. Ký APK release

Project đã cấu hình sẵn trong `client-flutter/android/app/build.gradle.kts`:

- Keystore: `client-flutter/android/app/555rental-release.jks` (**không commit**; đã gitignore ở `.gitignore` gốc và `client-flutter/android/.gitignore`)
- Cấu hình: `client-flutter/android/key.properties` (**không commit**)
- Alias: `555rental`
- Mật khẩu: **không lưu trong repo** – tự đặt và ghi vào `client-flutter/android/key.properties` (cũng **không commit**; tạo theo mẫu bên dưới).

> Khóa ký và mật khẩu của Client **không nằm trong lịch sử Git** (đã kiểm tra toàn bộ commit/branch trên `origin`: không có tệp `.jks`, `key.properties` hay blob JKS nào). Mỗi người tự tạo khóa riêng theo hướng dẫn dưới đây; khi triển khai thật, dùng biến môi trường hoặc `~/.gradle/gradle.properties`.

`gradle.properties`/`build.gradle.kts` đọc `key.properties`; nếu file không tồn tại, bản release tự ký bằng debug key để người khác vẫn build được.

### Tạo keystore mới (nếu cần)

```powershell
cd client-flutter\android
$pw = Read-Host "Nhập mật khẩu keystore mới" -AsSecureString
$pwPlain = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($pw))
& "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkeypair -v `
  -keystore app\555rental-release.jks -keyalg RSA -keysize 2048 -validity 10000 `
  -alias 555rental -storepass $pwPlain -keypass $pwPlain `
  -dname "CN=Nguyen Pham Chi Thanh, OU=INT4211 Nhom 555, O=555Rental, L=TP.HCM, C=VN"
```

Tạo `android/key.properties` (không commit):

```properties
storeFile=555rental-release.jks
storePassword=<mật khẩu vừa nhập>
keyAlias=555rental
keyPassword=<mật khẩu vừa nhập>
```

> Nếu tạo khóa mới khác khóa đã ký APK trong `releases/`, máy đã cài bản cũ phải gỡ trước khi cài bản mới (`adb uninstall vn.nhom555.rental_client`) — xem mục 6.

### Kiểm tra chữ ký

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\36.0.0\apksigner.bat" verify --print-certs `
  releases\555Rental-Khach-v1.1.0.apk
```

Kết quả mong đợi:

```
Signer #1 certificate DN: CN=Nguyen Pham Chi Thanh, OU=INT4211 Nhom 555,
                          O=555Rental, L=TP.HCM, C=VN
```

## 6. Cài lên máy Android

> Nhóm không có điện thoại thật: toàn bộ ảnh/video minh chứng được chụp trên **emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi** bằng `adb install -r` (lệnh dưới đây dùng được cho cả emulator và máy thật).

### Cách 1: ADB

1. Điện thoại: **Cài đặt → Giới thiệu → nhấn 7 lần Số bản dựng** để mở Tùy chọn nhà phát triển.
2. Bật **Gỡ lỗi USB**, cắm cáp, chọn **Truyền tệp**, cho phép gỡ lỗi.
3. Chạy:

```powershell
adb devices
adb install -r client-flutter\releases\555Rental-Khach-v1.1.0.apk
```

### Cách 2: chép file

1. Copy APK vào điện thoại (USB, Google Drive, Zalo…).
2. Mở bằng trình quản lý tệp.
3. Cho phép “Cài đặt ứng dụng không rõ nguồn gốc”.
4. Bấm **Cài đặt**.

> Bản release ký bằng keystore riêng. Nếu máy đã cài bản khác chữ ký (ví dụ bản debug), gỡ trước:
> ```powershell
> adb uninstall vn.nhom555.rental_client
> ```

## 7. Cấu hình địa chỉ API sau khi cài

App mặc định gọi:

```
https://rental-nhom555-api.onrender.com
```

Đổi backend:

1. Ở màn đăng nhập (hoặc Tài khoản → Địa chỉ API), bấm biểu tượng **bánh răng / Địa chỉ API**.
2. Nhập URL, ví dụ:
   - Render: `https://rental-nhom555-api.onrender.com`
   - Emulator với backend local: `http://10.0.2.2:3000`
   - Máy thật với `adb reverse tcp:3000 tcp:3000`: `http://localhost:3000`
3. Bấm **Kiểm tra kết nối** (gọi `/health`), rồi **Lưu**.
4. App tự thêm `https://` nếu thiếu và bỏ dấu `/` cuối.

Lưu ý:

- Render Free ngủ sau 15 phút; lần gọi đầu có thể 30–60 giây. App đặt timeout **90 giây**.
- `AndroidManifest.xml` bật `usesCleartextTraffic="true"` và có quyền `INTERNET` để bản release gọi được cả `http://` khi demo local. Khi triển khai thật nên tắt cleartext và chỉ dùng HTTPS.

## 8. Lỗi thường gặp

| Lỗi | Nguyên nhân | Cách sửa |
|---|---|---|
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Khác chữ ký với bản đã cài | `adb uninstall vn.nhom555.rental_client` rồi cài lại |
| `INSTALL_FAILED_OLDER_SDK` | Máy chạy Android < 7.0 | Dùng máy API 24+ |
| `App not installed` | Chưa bật cài từ nguồn ngoài | Bật “Cài đặt ứng dụng không rõ nguồn gốc” |
| `Could not close incremental caches ... kotlin` | Windows/antivirus khóa cache Kotlin | Giữ `kotlin.incremental=false`, `flutter clean`, build lại |
| `Execution failed for task ':app:validateSigningRelease'` | Thiếu `key.properties`/`.jks` | Tạo lại theo mục 5, hoặc xóa `key.properties` để dùng debug key |
| Trắng màn hình / “Không kết nối được máy chủ” | Render đang ngủ, sai URL, mất mạng | Chờ 30–60 giây, bấm Thử lại, kiểm tra Địa chỉ API |
| `401` ngay khi mở app | Token cũ/hết hạn | Đăng xuất rồi đăng nhập lại |
| Ảnh không hiện | Link Supabase chết hoặc mất mạng | Kiểm tra Supabase Storage; app có `errorBuilder` nên không văng |
| Google Play Protect cảnh báo | APK ký tự phát hành, ngoài Store | Chọn “Vẫn cài đặt” (chỉ dùng cho đồ án) |

## 9. Kiểm tra nhanh sau khi cài

1. Gọi `/health` trước 3 phút để đánh thức Render.
2. Đăng nhập `nguoithue01@555rental.vn` / `123456` → thấy Trang chủ có banner nhắc hạn.
3. Tab **Tìm phòng** → thử các chip khu vực **Tất cả / Bình Thạnh / Gò Vấp / Thủ Đức** (lấy từ `GET /khu-vuc`) → chọn **Bình Thạnh** → mở phòng 117. Bộ sưu tập ảnh hiện ảnh đại diện; bộ đếm `1/n` chỉ hiện khi phòng có từ 2 ảnh (production hiện có 1 ảnh/phòng).
4. Đặt lịch xem phòng → vào **Lịch xem phòng** → hủy → bấm **Hoàn tác**. Nếu chủ trọ đã xác nhận/đánh dấu `DA_XEM`, thẻ lịch hiện nhãn **Đã xem** và ghi chú của chủ trọ (khi có).
5. Tab **Hóa đơn** → mở hóa đơn tháng 10 → xem các khoản, chỉ số điện/nước.
6. Tab **Sự cố** → Báo sự cố → chọn ảnh → gửi → xem timeline.
7. **Tài khoản → Khai báo lưu trú**: xem danh sách nhóm khai báo (production hiện `nguoi_luu_tru = 0` nên danh sách rỗng); mở form **Khai báo lưu trú mới**, thử hình thức **Gia đình** (đại diện + thành viên) hoặc **Ở ghép** (1 người); form chỉ cho chọn phòng thuộc hợp đồng còn hiệu lực (`HIEU_LUC`/`CHO_CHAM_DUT`). Thử validate bắt buộc/CCCD 9–12 số/ngày sinh trước khi gửi.
8. **Tài khoản → Hợp đồng thuê**: xem thời hạn và cảnh báo ≤ 30 ngày; nếu chủ trọ đã báo chấm dứt/bàn giao, thẻ hiện **Sắp kết thúc** (ngày mong kết thúc, lý do) hoặc **Đã kết thúc** (thời điểm bàn giao, lý do).
9. **Tài khoản → Thông tin ứng dụng**: đối chiếu phiên bản hiển thị **1.1.0 (build 2)** và API hiện tại. Tắt Wi-Fi → kéo xuống tải lại → thấy màn lỗi có nút Thử lại, app không văng.
10. Tài khoản → Đăng xuất → quay về màn đăng nhập.
