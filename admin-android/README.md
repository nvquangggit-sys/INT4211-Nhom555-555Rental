# App Admin (Android, Java + XML)

Ứng dụng **555Rental Admin** dành cho chủ trọ và quản lý khu trọ.

- Package: `com.nhom555.rentaladmin` – `minSdk 24`, `targetSdk 37`, Java 17.
- 12 màn hình (10 Fragment + 2 Activity riêng), 8 danh sách `RecyclerView`, 2 biểu đồ MPAndroidChart.
- Gọi API Render qua Retrofit; token lưu `SharedPreferences`, tự đăng xuất khi `401`.
- APK đã build sẵn: `releases/555Rental-Admin-v1.0.0.apk` (ký bằng khóa riêng của nhóm).

## Build

```powershell
cd admin-android
.\gradlew.bat assembleDebug      # bản debug, không cần keystore
.\gradlew.bat assembleRelease    # bản release, cần keystore.properties
```

Keystore và `keystore.properties` **không nằm trong repo** (đã gitignore). Xem
[`../docs/huong-dan-build-apk.md`](../docs/huong-dan-build-apk.md) để tạo khóa mới, cài APK
và đổi địa chỉ API.

## Minh chứng

Ảnh và video demo nằm trong [`../docs/minh-chung/`](../docs/minh-chung/README.md).
Danh sách 26 ca kiểm thử: [`../docs/bao-cao-muc-7-kiem-thu-admin.md`](../docs/bao-cao-muc-7-kiem-thu-admin.md).
