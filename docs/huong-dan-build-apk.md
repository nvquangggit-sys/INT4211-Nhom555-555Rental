# Hướng dẫn build và cài APK App Admin

> Áp dụng cho `admin-android/` – **555Rental Admin**.
> APK đã build sẵn: `admin-android/releases/555Rental-Admin-v1.1.0.apk` (bản hiện tại, `versionName 1.1.0`, `versionCode 2`).
> Bản cũ `admin-android/releases/555Rental-Admin-v1.0.0.apk` vẫn được giữ trong `releases/` để đối chiếu.

## 1. Yêu cầu môi trường

| Thành phần | Phiên bản / ghi chú |
|---|---|
| Android Studio | Narwhal trở lên (hỗ trợ AGP 9.x) |
| JDK | 17 (dùng JBR có sẵn trong Android Studio) |
| Android SDK | `compileSdk 37`, `targetSdk 37`, `minSdk 24` |
| Gradle | 9.6.0 (đã có wrapper) |
| Thiết bị | Android 7.0+ (API 24), bật “Nguồn không xác định” |

## 2. Mở project

1. Mở Android Studio → **Open**.
2. Chọn thư mục `INT4211-Nhom555-555Rental/admin-android` (không mở thư mục gốc repo).
3. Chờ Gradle sync. Nếu Android Studio hỏi SDK 37, bấm **Install missing SDK package**.
4. Kiểm tra `admin-android/local.properties` có dòng:
   ```properties
   sdk.dir=C:\\Users\\<tên-máy>\\AppData\\Local\\Android\\Sdk
   ```
   File này không commit lên Git.

## 3. Build bản debug

```powershell
cd admin-android
.\gradlew.bat assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## 4. Build bản release có ký

Project đã cấu hình sẵn:

- Keystore: `admin-android/keystore/555rental-release.jks` (file **không commit** – bị `.gitignore`; clone mới cần tạo lại bằng lệnh ở dưới).
- Alias: `nhom555`
- Mật khẩu: **không lưu trong repo** – đặt trong `admin-android/keystore.properties` (cũng **không commit**; tạo theo mẫu bên dưới). Khóa cũ từng lộ đã bị thu hồi và thay bằng khóa mới.
- Cấu hình đọc từ `admin-android/keystore.properties`; nếu thiếu file này, Gradle báo lỗi `storePassword`/`keyPassword` chứ không dùng mật khẩu mặc định.

```powershell
cd admin-android
.\gradlew.bat clean assembleRelease
```

APK: `app/build/outputs/apk/release/app-release.apk`. Bản v1.1.0 hiện tại đã **build lại lần 3 ngày 24/12/2026** sau khi rà soát/sửa sạn đợt 2
(15 file code/layout), kích thước **6.125.502 bytes**, SHA-256 `3D18659C7B8B5005B9BB068F915E47BAAE882D5736D2CBB685B32911D05DBD13`
(`aapt2` badging: `versionCode=2 versionName=1.1.0`), đã sao chép thành `admin-android/releases/555Rental-Admin-v1.1.0.apk`.
Các bản trước đều cùng version/chữ ký và đã được thay thế (vẫn ghi lại trong `docs/minh-chung/cai-tien-admin/release-info.txt` để đối chiếu):
bản 23/12/2026 (6.122.450 bytes, SHA-256 `8A239FAB83E3CA7C37BEA2148770FBA13D1F99E847930E09D83E13FAE9EE198E`) và bản build lần đầu 22/12/2026
(6.121.494 bytes, SHA-256 `A33738C4C37BC6FB73CFED441A4AA7D2E87B39F9DCAF9C25DBDA52B1D6F3A465`). Trong đợt build 24/12 có 2 bản trung gian
không dùng làm minh chứng: `6.125.110` bytes / `0A1955F1…` và `6.125.482` bytes / `3DA0C962…F545906`.

> Khóa ký và mật khẩu **không nằm trong repo**. Mỗi người tự tạo khóa và điền mật khẩu riêng vào `keystore.properties` (đã gitignore); khi triển khai thật, dùng biến môi trường hoặc `~/.gradle/gradle.properties`.
>
> **Lưu ý khi cài đè:** các APK trong `releases/` (v1.0.0 và v1.1.0) được ký bằng cùng khóa hiện tại nên có thể nâng cấp
> bằng `adb install -r` (v1.0.0 → v1.1.0). Nếu máy/emulator đang cài bản **debug** (cùng `applicationId` nhưng khác chữ ký)
> hoặc bản ký khóa cũ đã thu hồi thì phải gỡ trước rồi cài lại:
> ```powershell
> adb uninstall com.nhom555.rentaladmin
> adb install admin-android\releases\555Rental-Admin-v1.1.0.apk
> ```
>
> **Đính chính thiết bị minh chứng:** AVD `Pixel_6` dùng ở các đợt test 22–24/12/2026 thực tế chạy **Android 15 (API 35)**,
> image `system-images\android-35\google_apis\x86_64` (`ro.build.version.release=15`, `ro.build.version.sdk=35`,
> `ro.product.model=sdk_gphone64_x86_64`), không phải “Android 14 API 34” như tài liệu cũ ghi. Không có điện thoại thật
> trong nhóm. **Bổ sung 24/12/2026:** đã dùng thêm AVD `Pixel_6_2` chạy **Android 14 (API 34)** (image
> `system-images\android-34\google_apis\x86_64`, `release=14`, `sdk=34`, 1080×2400 @420 dpi) cài APK release v1.1.0 và test B3 đạt
> (8 ảnh `api34_b3_*`, `docs/minh-chung/cai-tien-admin/log-b3-api34_24_12.txt`). Cả hai đều là emulator, không phải điện thoại thật.

### Nếu muốn dùng keystore khác

Sửa `admin-android/keystore.properties`:

```properties
storeFile=keystore/ten-khoa-cua-ban.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Hoặc tạo keystore mới. Các lệnh dưới đây chạy từ **thư mục gốc repo** (nếu đang ở `admin-android` thì `cd ..` trước); sau khi clone, thư mục `admin-android/keystore/` chưa tồn tại và bị gitignore nên phải tạo trước:

```powershell
New-Item -ItemType Directory -Force -Path admin-android\keystore | Out-Null
$pw = Read-Host "Nhập mật khẩu keystore mới" -AsSecureString
$pwPlain = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($pw))
keytool -genkeypair -v `
  -keystore admin-android/keystore/555rental-release.jks `
  -alias nhom555 -keyalg RSA -keysize 2048 -validity 10000 `
  -storepass $pwPlain -keypass $pwPlain `
  -dname "CN=Nhom 555, OU=INT4211, O=VHU, L=TP.HCM, C=VN"
```

Sau đó ghi `admin-android/keystore.properties` (không commit):

```properties
storeFile=keystore/555rental-release.jks
storePassword=<mật khẩu vừa nhập>
keyAlias=nhom555
keyPassword=<mật khẩu vừa nhập>
```

> Không dùng lại mật khẩu cũ; khóa/mật khẩu cũ đã bị thu hồi và xóa khỏi lịch sử Git, không còn giá trị sử dụng.

## 5. Kiểm tra chữ ký APK

```powershell
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"
& "$env:ANDROID_HOME\build-tools\36.0.0\apksigner.bat" verify --print-certs `
  app\build\outputs\apk\release\app-release.apk
```

Kết quả mong đợi có dòng:

```
Signer #1 certificate DN: CN=Nhom 555, OU=INT4211, ...
```

Chứng chỉ hiện tại (khóa mới sau khi thay khóa) có SHA-256 `50a8f12dd72f1d3f111bb4749f78ad89109f8b3bfed1e3fb8a257068c4a98f3c` (dạng có dấu hai chấm: `50:A8:F1:2D:D7:2F:1D:3F:11:1B:B4:74:9F:78:AD:89:10:9F:8B:3B:FE:D1:E3:FB:8A:25:70:68:C4:A9:8F:3C`), hiệu lực đến 04/05/2054. Cả hai APK trong `releases/` đều ký bằng chứng thư này.

| APK trong `admin-android/releases/` | Kích thước | SHA-256 | Ghi chú |
|---|---|---|---|
| `555Rental-Admin-v1.1.0.apk` | 6.125.502 bytes | `3D18659C7B8B5005B9BB068F915E47BAAE882D5736D2CBB685B32911D05DBD13` | Bản hiện tại, `versionCode 2`, `versionName 1.1.0` (build lại lần 3 ngày 24/12/2026 sau rà soát/sửa sạn đợt 2; thay bản 23/12 `6.122.450` bytes, `8A239FAB…198E` và bản 22/12 `6.121.494` bytes, `A33738C4…A465`) |
| `555Rental-Admin-v1.0.0.apk` | 6.068.453 bytes | `3E679685988D1D464FBE55DFF9777119DABE53A6EED3C6FBED3C827EB1E0E11B` | Bản cũ (build lại 18/12/2026), vẫn giữ để đối chiếu |

Chi tiết kiểm chứng chữ ký, badging và cài đặt trên emulator nằm trong
[`docs/minh-chung/cai-tien-admin/release-info.txt`](minh-chung/cai-tien-admin/release-info.txt).

## 6. Cài lên máy thật

### Cách 1: dùng ADB

1. Trên điện thoại: **Cài đặt → Giới thiệu → Nhấn 7 lần vào Số bản dựng** để mở Tùy chọn nhà phát triển.
2. Bật **Gỡ lỗi USB**.
3. Cắm cáp, chọn **Truyền tệp**, cho phép gỡ lỗi.
4. Chạy:

```powershell
adb devices
# Chỉ chạy dòng dưới nếu máy đang cài bản khác chữ ký (debug, hoặc bản ký khóa cũ đã thu hồi):
adb uninstall com.nhom555.rentaladmin
# Cài bản hiện tại (đang cài v1.0.0 cùng khóa thì có thể dùng adb install -r):
adb install -r admin-android\releases\555Rental-Admin-v1.1.0.apk
```

Hoặc dùng script có sẵn (cài APK `releases/555Rental-Admin-v1.1.0.apk` + mở app + chụp ảnh + quay video; khi gặp `INSTALL_FAILED_UPDATE_INCOMPATIBLE` script tự gỡ bản cũ rồi cài lại):

```powershell
cd admin-android
.\tools\minh-chung.ps1 -Cai
.\tools\minh-chung.ps1 -Chup 01-cai-apk
```

Ảnh/video lưu vào `docs/minh-chung/` – xem danh sách cần chụp trong
[`docs/minh-chung/README.md`](minh-chung/README.md).

### Cách 2: chép file

1. Copy `555Rental-Admin-v1.1.0.apk` vào điện thoại (USB, Google Drive, Zalo…).
2. Mở file bằng trình quản lý tệp.
3. Cho phép “Cài đặt ứng dụng không rõ nguồn gốc”.
4. Bấm **Cài đặt**.

## 7. Cấu hình API sau khi cài

App mặc định gọi:

```
https://rental-nhom555-api.onrender.com/
```

Nếu đổi backend:

1. Ở màn đăng nhập, bấm **Địa chỉ API**.
2. Nhập URL **có dấu `/` ở cuối**, ví dụ `https://api-cua-ban.example/`. App tự thêm `https://` và `/` nếu thiếu.
3. Bấm **Lưu**.

Lưu ý:

- Backend Render Free ngủ sau 15 phút. Lần gọi đầu có thể chờ 30–60 giây; app đã đặt timeout 90 giây.
- App chặn cleartext (`http://`) với mọi tên miền, chỉ mở cho `10.0.2.2`, `localhost`, `127.0.0.1` để tiện debug. Muốn dùng backend local trên điện thoại thật, chạy `adb reverse tcp:3000 tcp:3000` rồi nhập `http://localhost:3000/`; hoặc dùng HTTPS (ví dụ qua tunnel/ngrok). Không dùng trực tiếp `http://192.168.x.x:3000/` vì sẽ bị chặn.
- Riêng trên **emulator**, backend local chạy trên cùng máy tính có thể nhập thẳng `http://10.0.2.2:3000/` (đây là cách đã dùng để kiểm thử phần cải tiến B1–B11 với backend local PGlite; ảnh `rel_02_dialog_cai_dat_api.png`). Mã nguồn backend nhánh `main` (PR #16 đã merge `48daf70`, nền ngày 24/12/2026 là **e0183c1**) đã có các route cải tiến (lưu trú, thông báo, lịch xem `DA_XEM`, báo chấm dứt/bàn giao, `khu_vuc`, 3 thao tác ảnh phòng, **`GET /phong/:id` trả `anh_phong`**). Lần test lại 24/12/2026 dùng backend local dựng từ đúng `backend` main e0183c1; gọi read-only production lúc `2026-12-23T17:47:24Z` bị 429/Cloudflare nên không có kết quả trực tiếp trên production – xem [`docs/bao-cao-cai-tien-admin.md`](bao-cao-cai-tien-admin.md).

## 8. Lỗi thường gặp

| Lỗi | Nguyên nhân | Cách sửa |
|---|---|---|
| `INSTALL_FAILED_UPDATE_INCOMPATIBLE` | Đã cài bản khác chữ ký | Gỡ app cũ: `adb uninstall com.nhom555.rentaladmin` rồi cài lại |
| `INSTALL_FAILED_OLDER_SDK` | Máy chạy Android < 7.0 | Dùng máy API 24+ hoặc emulator |
| `App not installed` | Chưa bật cài từ nguồn ngoài | Bật “Cài đặt ứng dụng không rõ nguồn gốc” |
| Màn hình trắng / không có dữ liệu | Render đang ngủ hoặc sai API | Chờ 30–60 giây, bấm Thử lại, kiểm tra Địa chỉ API |
| `CLEARTEXT communication not permitted` | Dùng `http://` với tên miền/IP không được mở | Dùng `https://`, hoặc `adb reverse tcp:3000 tcp:3000` rồi dùng `http://localhost:3000/` |
| `401` ngay sau khi mở app | Token cũ/hết hạn | Đăng xuất rồi đăng nhập lại |
| Gradle báo thiếu SDK 37 | Chưa cài platform | SDK Manager → Android 37 → Apply |

## 9. Kiểm tra nhanh sau khi cài (v1.1.0)

1. Đăng nhập `chutro@555rental.vn` / `123456` → thấy Tổng quan (60 phòng).
2. Mở **Ghi chỉ số** → chọn khu, tháng → thấy chỉ số đầu và ô nhập.
3. Mở **Hóa đơn** → bấm **Phát hành hóa đơn** với tháng đã có → dialog báo “Đã tạo 0, bỏ qua N”.
4. Mở **Báo cáo** → thấy biểu đồ cột và biểu đồ tròn.
5. Mở **Lưu trú** → thấy danh sách khai báo tạm trú, bộ lọc khu/trạng thái/hình thức, nút duyệt/từ chối.
6. Mở **Khu trọ** → dialog thêm/sửa có ô **Khu vực**; mục **Ảnh** trong Phòng chỉ có với `CHU_TRO`.
7. Trên toolbar có **chuông + badge**; bấm vào mở danh sách Thông báo (Android 13+ sẽ hỏi quyền thông báo lần đầu).
8. Mở **Hợp đồng** → thử **Báo chấm dứt** (cần lý do, ngày ≥ hôm nay + 7) và nút **Bàn giao phòng** (chỉ bật khi đến ngày).
9. Đăng xuất, đăng nhập `quanly@555rental.vn` / `123456` → drawer còn **6 mục**: Lưu trú, Ghi chỉ số, Sự cố,
   Lịch xem phòng, Địa chỉ API, Đăng xuất.
10. Tắt Wi-Fi → kéo xuống tải lại → thấy trạng thái lỗi và nút Thử lại, app không văng.

> Lưu ý: các tính năng Lưu trú, Ảnh phòng, Lịch xem (`DA_XEM`), Thông báo/polling, Báo chấm dứt/Bàn giao và thông báo
> riêng cần backend có API/dữ liệu tương ứng. Mã nguồn backend nhánh `main` (nền **e0183c1**) đã có các route cải tiến, gồm
> `GET /phong/:id` trả `anh_phong` (không cần `GET /phong/:id/anh`); đợt test lại 24/12/2026 chạy trên backend local PGlite dựng từ
> đúng `backend` main e0183c1, còn production Render gọi read-only bị 429/Cloudflare nên không kiểm thử trực tiếp được. Muốn thử đầy đủ hãy
> trỏ app tới backend local (mục 7) và xem hướng dẫn/giới hạn trong [`docs/bao-cao-cai-tien-admin.md`](bao-cao-cai-tien-admin.md)
> (đã test trên emulator Android 15 API 35 và Android 14 API 34 – `api34_b3_*`, `log-b3-api34_24_12.txt`; chưa quay video B5).
