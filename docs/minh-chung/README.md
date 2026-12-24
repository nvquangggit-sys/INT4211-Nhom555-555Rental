# Minh chứng chạy thật – App Admin và App Client

Thư mục này để chứa **ảnh chụp màn hình** và **video demo** của cả hai app.
Với App Admin, **17 ảnh** và `admin-demo.mp4` (2:25) đã xong (thay `02-dang-nhap.png` bằng ảnh đăng nhập thật và bổ sung `12b-bao-cao-cong-no.png` ngày 18/12/2026).
Với App Client, **31 ảnh** `client-*.png` (14 ảnh mốc A15 + 17 ảnh bổ sung đợt cải tiến `client-13..18c`) và `client-demo.mp4` (5:41, bản A15) là minh chứng cho 10 ca kiểm thử và phần cải tiến trong `docs/bao-cao-muc-7-kiem-thu-client.md`; checklist mục 17 đã tick. Video riêng cho đợt cải tiến (C4) đang **chờ nhóm chốt**.
Hai video demo (Admin 2:25 và Client 5:41) là minh chứng chính; nếu nhóm ghép thêm video tổng 5–8 phút thì đặt riêng, không thay hai file này.

> **Cập nhật 22/12/2026, bổ sung rà soát 23/12/2026, rebase & test lại 24/12/2026 – phần cải tiến App Admin (B1–B11, Trần Phước Vinh):** bộ minh chứng gồm **174 ảnh PNG**, 17 tệp log kiểm thử API/polling và `release-info.txt`, đặt trong
> [`cai-tien-admin/`](cai-tien-admin/README.md) (chi tiết từng ảnh/log) và báo cáo kiểm thử [`../bao-cao-cai-tien-admin.md`](../bao-cao-cai-tien-admin.md). Ngày 24/12/2026 bổ sung 8 ảnh `api34_b3_*` và `log-b3-api34_24_12.txt` khi test B3 trên emulator Android 14 (API 34) AVD `Pixel_6_2`; cuối ngày 24/12 rà soát/sửa sạn đợt 2, build lại APK release cuối và test lại: 20 ảnh `rs24_*` + `log-kiem-tra-lai-dot2_24_12.txt`, `log-b2_huy_upload_24_12.txt`.
> Bộ này kiểm chứng trên **APK release v1.1.0** (`admin-android/releases/555Rental-Admin-v1.1.0.apk`, `versionCode 2`, bản hiện tại build lại 24/12/2026: 6.125.502 bytes, SHA-256 `3D18659C…DBD13`; các đợt trước dùng bản build lại 23/12/2026: 6.122.450 bytes, SHA-256 `8A239FAB…198E`) và trước đó là bản debug cùng mã nguồn, với **backend local PGlite** dựng từ schema/seed repo (lần test lại 24/12 dùng đúng `backend` main **e0183c1** – có `GET /phong/:id` trả `anh_phong`; không phải Render production, production read-only bị 429/Cloudflare), có dùng fixture SQL. Các số liệu/minh chứng cũ của A15 và báo cáo 26 ca không bị thay đổi.

> **Đính chính thiết bị (22/12/2026):** ảnh Admin được chụp trên **emulator AVD `Pixel_6`**, thực tế chạy **Android 15 (API 35)**: `ro.product.model=sdk_gphone64_x86_64`, `ro.build.version.release=15`, `ro.build.version.sdk=35`, image `system-images\android-35\google_apis\x86_64`, 1080×2400 @420dpi – **không phải điện thoại thật**. Các tài liệu cũ ghi “emulator Pixel 6 – Android 14 (API 34)” là **sai**; đính chính tại đây và trong `cai-tien-admin/README.md`, **không sửa số liệu A15** trong báo cáo cũ. **Bổ sung 24/12/2026:** 8 ảnh `api34_b3_01`–`api34_b3_08` được chụp trên emulator AVD `Pixel_6_2` chạy **Android 14 (API 34)** (image `system-images\android-34\google_apis\x86_64`, `release=14`, `sdk=34`, 1080×2400 @420 dpi) – vẫn là emulator, không phải điện thoại thật.
> Ảnh hiện có vẫn hiện thanh trạng thái của emulator (giờ, pin, Wi-Fi), không chứa thông tin cá nhân.
> Cách chụp nhanh: dùng `admin-android/tools/minh-chung.ps1 -Chup <tên>` hoặc `adb shell screencap -p /sdcard/...` rồi `adb pull` (không dùng `>` của PowerShell cho file PNG).

## 1. Ảnh cần chụp (bắt buộc)

| Tên file | Chụp gì | Dùng cho |
|---|---|---|
| `01-cai-apk.jpg` | Màn đăng nhập của app, thấy rõ tên **555Rental Admin** | Checklist mục 7 |
| `01b-cai-apk-thong-tin.png` | Màn `Cài đặt → Ứng dụng → 555Rental Admin`, cuối trang hiện `version 1.0.0` | Checklist mục 7 |
| `02-dang-nhap.png` | Màn đăng nhập, đã nhập `chutro@555rental.vn` (chụp lại 18/12/2026) | Mục 5.4.1 |
| `03-tong-quan.png` | Tổng quan có 60 phòng / 45 đã thuê / 9 trống / 6 đang sửa | Mục 5.4.2, TC-A05 |
| `04-drawer-quan-ly.png` | Drawer của `quanly@555rental.vn`: chỉ còn Ghi chỉ số, Sự cố, Địa chỉ API, Đăng xuất | TC-A04 |
| `05-ghi-chi-so.png` | Dialog ghi chỉ số đã prefill đầu kỳ 1919/180 + dòng “Tiêu thụ dự kiến” (ô cuối đang nhập 2100/190) | Mục 5.4.6, TC-A11 |
| `06-loi-400-dien-cuoi.png` | Nhập điện đầu `900`, cuối `100` → ô **Điện cuối** viền đỏ, đúng thông báo backend | TC-A14 |
| `07-canh-bao-tang-vot.png` | Dialog cảnh báo sau khi lưu chỉ số tăng > 50% (581 kWh, +254,3%) | Mục 5.4.6, TC-A13 |
| `08-phat-hanh-hoa-don.png` | Dialog kết quả phát hành: đã tạo / bỏ qua / phòng thiếu chỉ số | Mục 5.4.7, TC-A16 |
| `09-chi-tiet-hoa-don.png` | Chi tiết hóa đơn: các khoản, chỉ số đầu – cuối, lịch sử thanh toán | Mục 5.4.8, TC-A18 |
| `10-thanh-toan-bien-lai.png` | Màn thanh toán + dialog xem ảnh biên lai | Mục 5.4.9, TC-A19 |
| `11-su-co.png` | Thẻ sự cố và dialog đổi trạng thái Mới → Đang xử lý | Mục 5.4.10, TC-A21 |
| `12-bao-cao.png` | Báo cáo: 4 thẻ doanh thu + **biểu đồ cột** + **biểu đồ tròn** lấp đầy | Mục 5.4.12, TC-A22 |
| `12b-bao-cao-cong-no.png` | Khối Công nợ (216.141.000 đ / 74 hóa đơn / 5 phòng quá hạn) + khối Tiêu thụ bất thường (Tháng 11/2026: không phát hiện) | Mục 5.4.12, TC-A23 |
| `13-mat-mang.png` | Bật chế độ máy bay, kéo xuống tải lại → trạng thái lỗi có nút “Thử lại” | TC-A24, checklist mục 10 |
| `14-xoay-ngang.png` | Đang mở dialog ghi chỉ số, xoay ngang → nội dung vẫn còn nguyên | TC-A25, checklist mục 11 |
| `15-lien-thong-admin.png` | Admin vừa thêm phòng `P999` (Bình Thạnh, 25 m², 3.000.000 đ) | Mục 5.4.4, TC-A07 |

Đủ 17 ảnh Admin (tối thiểu cho mục 7: `01`, `03`, `04`, `12`, `14`). Mục 17 đã có `admin-demo.mp4` (2:25) cùng `client-demo.mp4` (5:41); video tổng 5–8 phút chỉ ghép thêm nếu nhóm cần.

## 2. Video

| Tên file | Nội dung | Thời lượng |
|---|---|---|
| `admin-demo.mp4` | Toàn bộ phần B theo `docs/kich-ban-video-admin.md`, có tiếng thuyết minh | **2:25** (145 giây) |

Video đã quay và ghép xong ngày **14/12/2026**, đặt tại `docs/minh-chung/admin-demo.mp4`
(720×1600, H.264 + AAC, 10,2 MB). Gồm 14 cảnh, đúng thứ tự kịch bản:

| Cảnh | Nội dung | Mốc |
|---|---|---|
| 1–2 | Đăng nhập `chutro` → Tổng quan | 0:00 – 0:24 |
| 3–4 | Ghi chỉ số: lỗi 400 đúng ô → dialog cảnh báo tăng vọt | 0:24 – 0:50 |
| 5 | Phát hành hóa đơn tháng 10 (đã tạo 0, bỏ qua 15 phòng) | 0:50 – 1:00 |
| 6–7 | Chi tiết hóa đơn → Thanh toán → xem biên lai | 1:00 – 1:19 |
| 8–9 | Sự cố → Báo cáo (biểu đồ cột + tròn + công nợ) | 1:19 – 1:35 |
| 10 | Mất mạng: khối lỗi “Không tìm thấy máy chủ” → bật mạng → THỬ LẠI | 1:35 – 1:45 |
| 11 | Xoay ngang dialog Ghi chỉ số (4 ô một hàng) → xoay dọc → HỦY | 1:45 – 1:56 |
| 12 | Đăng nhập `quanly` → drawer chỉ còn 2 mục nghiệp vụ | 1:56 – 2:04 |
| 13 | Thêm phòng `P999` (Bình Thạnh, 25 m², 3.000.000 đ) | 2:04 – 2:16 |
| 14 | Client `nguoithue01` tải lại thấy `P999` | 2:16 – 2:25 |

Ghi chú trung thực khi báo cáo:

- Hình quay bằng `adb shell screenrecord` trên **emulator Pixel 6 – Android 15 (API 35)**;
  không dùng điện thoại thật. (Đính chính 22/12/2026: tài liệu cũ ghi “Android 14 (API 34)” là sai; AVD `Pixel_6`
  thực tế `ro.build.version.release=15`, `sdk=35` – xem ghi chú đầu thư mục, không sửa số liệu A15.)
- Tiếng thuyết minh là **giọng đọc TTS tiếng Việt** (Microsoft An – vi-VN) ghép với hình,
  không phải giọng người thật.
- Cảnh xoay ngang quay ở độ phân giải ngang 2400×1080 rồi thu nhỏ vào khung dọc (viền đen
  trên/dưới) để thấy đúng `layout-land`, không bóp méo hình.
- Dữ liệu trong video là dữ liệu thật của backend Render tại thời điểm quay; phòng `P999`
  được xóa ngay sau khi quay nên CSDL vẫn đủ 60 phòng.

Trước khi quay đã đánh thức Render và đăng nhập sẵn. Hai file video demo giữ nguyên tên
`admin-demo.mp4` và `client-demo.mp4`; nếu nhóm ghép thêm video tổng 5–8 phút thì đặt tên riêng,
không thay hai file này.

## 3. Cách chụp nhanh bằng cáp USB

```powershell
# Cài APK + mở app
cd admin-android
.\tools\minh-chung.ps1 -Cai

# Chụp từng ảnh: bấm phím Enter sau khi đã mở đúng màn hình
.\tools\minh-chung.ps1 -Chup 03-tong-quan

# Quay video: Enter để bắt đầu, thao tác theo kịch bản, Enter để dừng
.\tools\minh-chung.ps1 -Quay

# Xem còn thiếu ảnh nào
.\tools\minh-chung.ps1 -KiemTra
```

Không có cáp thì dùng điện thoại: bật “Nguồn không xác định”, copy
`admin-android/releases/555Rental-Admin-v1.1.0.apk` (hoặc bản cũ `...-v1.0.0.apk`) sang máy, cài, rồi chụp bằng
nút nguồn + giảm âm lượng. Video quay bằng ứng dụng ghi màn hình có micro.

## 4. Trạng thái và việc còn lại

1. Ảnh Admin đã đủ 17 file trong thư mục này; khi gộp báo cáo thì chèn đúng mục 5 tương ứng (bảng trên).
2. Bản PDF/DOCX đã regenerate ngày 18/12/2026: phụ lục có `admin-bao-cao-cong-no.png` (từ `12b-bao-cao-cong-no.png`), cập nhật ảnh đăng nhập mới và theo các sửa đổi TC-A18/TC-A23 trong `docs/bao-cao-muc-7-kiem-thu-admin.md`.
3. Checklist `docs/checklist-18-muc.md`: B đã tick mục 7, 9, 10, 11, 17; mục 18 ghi lần gọi thử API 17/12/2026 và nhắc A gọi lại `/health` 3 phút trước giờ demo.
4. `docs/bao-cao-muc-8-9-phan-cong-tu-danh-gia.md`: đã cập nhật 17 ảnh Admin, 31 commit của tài khoản `Vinh` (sau commit rà soát) và ghi nhận việc thay khóa ký/ký lại APK.
5. Video: để kèm file `admin-demo.mp4` (và `client-demo.mp4`); nếu báo cáo cần khung hình minh chứng video thì trích 3–4 khung đại diện từ hai file này.
6. **Cập nhật 22/12/2026, rà soát 23/12/2026, rebase & test lại 24/12/2026:** bổ sung bộ minh chứng cải tiến Admin B1–B11 tại [`cai-tien-admin/`](cai-tien-admin/README.md) (**174 PNG + 17 log + `release-info.txt`** sau lần cập nhật cuối ngày 24/12/2026; trước đợt rà soát sạn lần 2 là 154 PNG + 15 log) và báo cáo [`../bao-cao-cai-tien-admin.md`](../bao-cao-cai-tien-admin.md); đính chính thiết bị AVD `Pixel_6` là Android 15 (API 35), không sửa số liệu A15. Ngày 23/12 đã sửa sạn code, build lại release v1.1.0 (hash mới), test bù B2 (`QUAN_LY` duyệt riêng `O_GHEP` + thông báo), chụp lại `b3_07`, `b4_14`, `b4_15`, `b7_11`, `b10_13` và thêm `rel_18`–`rel_25`. Ngày 24/12 rebase lên `origin/main` e0183c1, test lại trên backend local main e0183c1 (B2 ảnh phòng theo `anh_phong`, B7 Khu trọ/Lịch xem/Lưu trú/polling, B10 hợp đồng chấm dứt–bàn giao, `QUAN_LY`, B6 401 upload cô lập), bổ sung 7 ảnh `b2_06`–`b2_12`, 32 ảnh `rel_26`–`rel_56` và 6 log; xóa ảnh trùng `b4_13`. Ngày 24/12/2026 bổ sung test B3 trên **emulator Android 14 (API 34) AVD `Pixel_6_2`** với APK release v1.1.0 không rebuild: 8 ảnh `api34_b3_01`–`api34_b3_08` + `log-b3-api34_24_12.txt` (Khu vực, validate trống, biểu giá 4 ô, giá điện 3900, 400 tên 101 ký tự chỉ ô `o_ten` đỏ, tạo khu id 4 `Khu 555 Quan 7`). Cuối ngày 24/12/2026: rà soát/sửa sạn đợt 2 (15 file code/layout: `AnhPhongDialog.dong()`/`PhongFragment.onDestroyView()`, map lỗi 400 + `txt_loi` inline, bỏ `maxLength`, thêm `txt_loi` vào 4 dialog), build lại APK release lần 3 (`6.125.502` bytes, SHA-256 `3D18659C…DBD13`), test lại trên emulator AVD `Pixel_6` Android 15 API 35 + backend local `main` e0183c1: 20 ảnh `rs24_*` + `log-kiem-tra-lai-dot2_24_12.txt` + `log-b2_huy_upload_24_12.txt` (B2 upload 2 ảnh + hủy upload giữa chừng 1 ảnh lọt lưới id 61/4 ảnh bị hủy, Hóa đơn/Hợp đồng/Phòng/Khu trọ/Lịch xem/Lưu trú/Báo chấm dứt).

## 5. Lưu ý khi công khai repo

Ảnh/video có thể chứa email, số điện thoại, IMEI. Nếu repo public, che các thông tin
này trước khi commit, hoặc thêm `docs/minh-chung/*.jpg`, `*.png`, `*.mp4` vào
`.gitignore` và chỉ nộp kèm file nén riêng.

---

## 6. Ảnh và video App Client (Thành viên C)

Thiết bị: emulator **Small Phone – Android 17 (API 37), 720×1280, 320 dpi** (nhóm không có điện thoại thật). Bộ 14 ảnh A15 và `client-demo.mp4` được chụp/quay trên bản `client-flutter/releases/555Rental-Khach-v1.0.0.apk`; 17 ảnh bổ sung `client-13..18c` và APK hiện hành `555Rental-Khach-v1.1.0.apk` ghi ở mục 6.4.
Đăng nhập `nguoithue01@555rental.vn` / `123456`. Gọi `/health` trước khi quay để đánh thức Render.

> **Trạng thái:** đã có 14 ảnh `client-*.png` (đủ 11 ảnh bắt buộc `client-01..11-*.png`,
> gồm cả `client-06-hoan-tac.png`, cùng các ảnh phụ `05b`, `10b`, `12`) và video
> `client-demo.mp4` (5:41, 1080×1920, 30 fps, có thuyết minh tiếng Việt).
>
> **Nền tảng:** Client chỉ build Android (không có thư mục `web/`, `windows/`) vì
> `http.MultipartFile.fromPath` không chạy trên web.

### 6.1. Ảnh cần chụp (theo bảng 7.5)

| Tên file | Chụp gì | Dùng cho |
|---|---|---|
| `client-01-dang-nhap.png` | Trang chủ sau khi đăng nhập, và ảnh phụ mở lại app vẫn ở Trang chủ | TC-C01 |
| `client-02-sai-mat-khau.png` | Màn đăng nhập có dòng đỏ “Email hoặc mật khẩu không đúng.” | TC-C02 |
| `client-03-validate.png` | Form đăng nhập/đăng ký có 2 ô báo đỏ | TC-C03 |
| `client-04-tim-phong.png` | Danh sách phòng sau lọc `Bình Thạnh` + màn rỗng khi lọc dưới 3 triệu | TC-C04 |
| `client-05-chi-tiet-phong.png` | Chi tiết phòng 117; ảnh phụ `client-05b-dat-lich.png` là màn đặt lịch có DatePicker/TimePicker | TC-C05 |
| `client-05b-dat-lich.png` | Màn đặt lịch đã chọn ngày/giờ | TC-C05 |
| `client-06-hoan-tac.png` | SnackBar “Đã hủy lịch…” có nút **Hoàn tác** + danh sách sau khi hoàn tác | TC-C06 |
| `client-07-hoa-don.png` | Chi tiết hóa đơn tháng 10: 5 khoản + chỉ số điện/nước | TC-C07 |
| `client-08-thanh-toan.png` | Màn xác nhận thanh toán đã chọn ảnh biên lai (hoặc dialog `409` chống gửi trùng) | TC-C07 |
| `client-09-hop-dong.png` | Màn hợp đồng có khối cảnh báo cam (dữ liệu thật: hợp đồng id 1 còn 15 ngày) | TC-C08 |
| `client-10-su-co.png` | Form báo sự cố + timeline trạng thái | TC-C09 |
| `client-10b-bao-su-co.png` | Ảnh phụ: màn gửi báo cáo sự cố thành công | TC-C09 |
| `client-11-mat-mang.png` | Banner nhắc hạn quá hạn + màn lỗi mạng có nút **Thử lại** | TC-C10 |
| `client-12-lien-thong.png` | Sau khi Admin thêm `P999`: tab Tìm phòng của client có “Phòng P999 · Khu trọ 555… – 3.000.000 đ – Còn trống” | Checklist mục 9 (liên thông Admin → Client) |

Tối thiểu để chứng minh phần C: `client-01`, `client-04`, `client-06`, `client-07`, `client-10`.

### 6.2. Video

| Tên file | Nội dung | Thời lượng |
|---|---|---|
| `client-demo.mp4` | Toàn bộ phần C theo `docs/kich-ban-video-client.md`, có tiếng thuyết minh | 5:41 (1080×1920, 30 fps, H.264 + AAC, 22 MB) |

Video quay và ghép xong ngày **15/12/2026**, gồm 10 cảnh đúng thứ tự kịch bản:

| Cảnh | Nội dung | Mốc |
|---|---|---|
| 1–2 | Giới thiệu → đăng nhập `nguoithue01` (sai mật khẩu rồi đúng) | 0:00 – 0:55 |
| 3 | Trang chủ, banner nhắc hạn, thẻ lối tắt | 0:55 – 1:20 |
| 4 | Tìm phòng, lọc Bình Thạnh, mở chi tiết phòng 117 | 1:20 – 2:05 |
| 5 | Đặt lịch xem phòng (DatePicker/TimePicker) | 2:05 – 2:40 |
| 6 | Hủy lịch + **Hoàn tác** trên SnackBar | 2:40 – 3:10 |
| 7 | Hợp đồng và cảnh báo sắp hết hạn | 3:10 – 3:30 |
| 8 | Hóa đơn → thanh toán kèm biên lai, gặp `409` chống gửi trùng | 3:30 – 4:35 |
| 9 | Báo sự cố kèm ảnh và theo dõi timeline | 4:35 – 5:10 |
| 10 | Mất mạng có nút “Thử lại” → tài khoản → đăng xuất | 5:10 – 5:41 |

> Ghi chú trung thực: hình quay bằng **ffmpeg gdigrab** cửa sổ emulator trên Windows (30 fps, khung gốc 594×1054)
> rồi phóng lên khung dọc 1080×1920 và ghép với lời thoại; thiết bị là **emulator Small Phone – Android 17 (API 37),
> 720×1280**, không dùng điện thoại thật; tiếng thuyết minh là **giọng đọc TTS tiếng Việt**, không phải giọng người thật.
> Cảnh liên thông Admin → Client không nằm trong video này; minh chứng là `client-12-lien-thong.png` và cảnh 14 của `admin-demo.mp4`.

### 6.3. Cách chụp nhanh bằng ADB

```powershell
# Cài APK Client (bản A15 dùng cho ảnh `client-01..12`; đổi sang `555Rental-Khach-v1.1.0.apk` cho bản hiện hành)
adb install -r client-flutter\releases\555Rental-Khach-v1.1.0.apk

# Chụp màn hình đang mở (ghi ra /sdcard rồi kéo về — đừng dùng ">" của PowerShell vì làm hỏng file PNG)
adb shell screencap -p /sdcard/shot.png
adb pull /sdcard/shot.png docs\minh-chung\client-04-tim-phong.png

# Video: ffmpeg gdigrab cửa sổ emulator (30 fps) rồi ghép với lời thoại TTS,
# hoặc dùng scrcpy nếu đã cài.
```

Sau khi có ảnh: chèn vào báo cáo mục 5/7, tick `docs/checklist-18-muc.md` mục 8, 12, 17
(video Client đã có `client-demo.mp4`; phần Admin đã có `admin-demo.mp4`),
và cập nhật `docs/bao-cao-muc-8-9-phan-cong-tu-danh-gia.md` (mục 8.C.6).

### 6.4. Minh chứng bổ sung cho phần cải tiến sau A15 (nhánh `feat/client-cai-tien`)

Bổ sung **17 ảnh** `client-13..18c-*.png` (giữ nguyên 14 ảnh cũ ở mục 6.1–6.2; tổng cộng 31 ảnh `client-*.png`).

**Cập nhật 24/12/2026 (C1–C4):**

- **APK hiện hành:** `client-flutter/releases/555Rental-Khach-v1.1.0.apk` — **58.291.727 bytes**, SHA-256 `F8B009CAC37B59ABFBBDCE7B3B549A0AA64F7D2CC2D92635C23D4608F201650E`, `versionName 1.1.0` / `versionCode 2`, build từ `main` sau PR #18/#19, ký v2 cùng chứng chỉ với bản A15; đã `adb install -r` và mở `MainActivity` thành công trên **emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi**. File A15 `555Rental-Khach-v1.0.0.apk` (58.012.863 bytes, SHA-256 `C7BCA9DA5C354EF5A28AD497A785617AE93AA6AFBA4423FD7F062DB3258C5079`) vẫn giữ nguyên, không ghi đè.
- 17 ảnh `client-13..18c` chụp ngày **23/12/2026** trên APK build từ nhánh `feat/client-cai-tien` + backend local PGlite (chi tiết dưới đây); APK v1.1.0 build từ `main` sau merge có cùng mã nguồn giao diện nên **giữ nguyên 17 ảnh, không chụp lại** (tổng 31 ảnh Client, 47 PNG toàn bộ `docs/minh-chung/`).
- **C3 – biên bản smoke production:** production `24/12/2026` trả Cloudflare `429 Too Many Requests`/challenge với C (`GET /health` lúc `03:40:29Z` và `03:43:29Z`); biên bản ghi rõ lần thử này, trích smoke chỉ đọc do A chạy `23/12/2026 16:55:46Z` đạt **16/16 mục** (7 route đọc `khach.js` + các route liên quan) và đối chiếu đủ **17 route** `backend/src/routes/khach.js` với `backend/api.md`: [`../bien-ban-smoke-production-khach-20261224.md`](../bien-ban-smoke-production-khach-20261224.md).
- **C4 – video:** `client-demo.mp4` (5:41) **vẫn là bản A15**, chưa quay cảnh các tính năng cải tiến; 17 ảnh mới đã có, **chờ nhóm chốt** có yêu cầu quay video mới hay không (nếu quay sẽ đặt tên riêng, không ghi đè file A15).

**Thiết bị và môi trường (trung thực):**

- Chụp bằng **emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi** (không phải điện thoại thật).
- APK cài là bản release build từ nhánh `feat/client-cai-tien` (chưa thay file `client-flutter/releases/555Rental-Khach-v1.0.0.apk` giữ nguyên theo mốc A15).
- Backend chạy **local (PGlite, `http://127.0.0.1:3100`, `adb reverse tcp:3100 tcp:3100`)** vì backend Render trả `429 Too Many Requests`/Cloudflare challenge khi kiểm thử; đăng nhập `nguoithue01@555rental.vn` / `123456`.
- Dữ liệu chuẩn bị trên DB local: thêm 2 ảnh vào phòng 116 (id 16) để có bộ sưu tập 3 ảnh; tạo lịch xem phòng 116 rồi chủ trọ chuyển `DA_XAC_NHAN` → `DA_XEM` kèm ghi chú; chủ trọ từ chối nhóm `GIA_DINH` (lý do “Ảnh CCCD bị mờ, vui lòng gửi lại rõ hơn”); gọi API chủ trọ `POST /hop-dong/1/cham-dut` (ngày mong kết thúc `2027-01-10`) rồi `POST /hop-dong/1/ban-giao` sau khi đưa `ngay_mong_ket_thuc` về ngày hiện tại trên DB local.
- Với ảnh phòng rỗng (`client-14d`): tạm gỡ ảnh của phòng 118 trên DB local để thấy trạng thái “Chưa có ảnh”, sau đó đã khôi phục lại dữ liệu.

| Tên file | Nội dung chụp | Phục vụ |
|---|---|---|
| `client-13-chip-khu-vuc.png` | Tab Tìm phòng: chip khu vực (Tất cả, Bình Thạnh, Gò Vấp, …), chọn **Tất cả** → “9 phòng trống phù hợp” | C-BS01 |
| `client-13b-chip-khu-vuc-binh-thanh.png` | Chọn chip **Bình Thạnh** → lọc lại còn “3 phòng trống phù hợp” (API `GET /phong?khuVuc=`) | C-BS01 |
| `client-14-bo-suu-tap-anh-phong.png` | Chi tiết Phòng 116: bộ sưu tập ảnh `1/3` + chấm chỉ báo trang | C-BS02 |
| `client-14b-bo-suu-tap-anh-phong-trang-2.png` | Vuốt ngang sang ảnh thứ hai `2/3`, chấm trang đổi theo | C-BS02 |
| `client-14c-phong-mot-anh.png` | Chi tiết Phòng 117 chỉ có 1 ảnh: hiện ảnh, không hiện bộ đếm/chấm trang | C-BS03 |
| `client-14d-phong-chua-co-anh.png` | Chi tiết Phòng 118 không có ảnh: khung “Chưa có ảnh” (fallback) | C-BS03 |
| `client-15-lich-xem-da-xem.png` | Lịch xem phòng: nhãn **Đã xem** + ghi chú từ chủ trọ cho phòng 116 | C-BS04 |
| `client-16-khai-bao-luu-tru.png` | Danh sách Khai báo lưu trú 3 nhóm: Ở ghép (Chờ duyệt), Gia đình (Bị từ chối), Gia đình (Đã duyệt) | C-BS05 |
| `client-16b-khai-bao-luu-tru-tu-choi.png` | Cuộn xuống: lý do từ chối + nút **Sửa & gửi lại**; nhóm Gia đình **Đã duyệt** kèm người duyệt | C-BS05 |
| `client-16c-form-khai-bao-gia-dinh.png` | Form Khai báo lưu trú mới, hình thức **Gia đình** (đại diện + thành viên) | C-BS06 |
| `client-16d-form-khai-bao-o-ghep.png` | Form Khai báo lưu trú mới, hình thức **Ở ghép** (1 người bản thân) | C-BS06 |
| `client-17-form-sua-luu-tru.png` | Mở **Sửa & gửi lại** nhóm bị từ chối: thông báo lý do + form prefill đại diện, ngày sinh hiển thị đúng `1998-03-12` (không còn ISO timestamp) | C-BS07 + sửa lỗi `ngay_sinh` |
| `client-17b-form-sua-luu-tru-thanh-vien.png` | Form sửa: thành viên Trần Hà prefill đúng ngày sinh `1999-07-20` | C-BS07 |
| `client-17c-gui-lai-luu-tru.png` | Bấm **Gửi lại khai báo** thành công (SnackBar “Đã gửi lại khai báo lưu trú.”), nhóm chuyển về **Chờ duyệt** | C-BS07 |
| `client-18-hop-dong-hieu-luc.png` | Hợp đồng phòng 101 trạng thái **Đang hiệu lực** | C-BS08 |
| `client-18b-hop-dong-cho-cham-dut.png` | Hợp đồng sau khi chủ trọ báo chấm dứt: nhãn **Sắp kết thúc**, khối cam “còn 18 ngày”, ngày dự kiến kết thúc `10/01/2027` + lý do | C-BS08 |
| `client-18c-hop-dong-da-cham-dut.png` | Hợp đồng sau khi bàn giao: nhãn **Đã kết thúc**, khối “Hợp đồng đã kết thúc”, thời điểm bàn giao + lý do | C-BS08 |

> Lưu ý: ảnh `client-17*` chụp lại trên APK đã sửa lỗi `ngay_sinh` (backend trả `YYYY-MM-DD`, client phòng thủ chuẩn hoá ISO theo UTC+7); ảnh cũ `client-09-hop-dong.png` vẫn giữ nguyên làm minh chứng mốc A15.
>
> Rà soát sau merge (nhánh `fix/client-loc-san`): chỉ sửa lọc `khuVuc` khớp đúng (escape `%`/`_`), chuẩn hoá các cột DATE còn lại về `YYYY-MM-DD` và ẩn hợp đồng không còn hiệu lực khỏi form khai báo lưu trú; không đổi giao diện nên vẫn dùng 17 ảnh trên (không chụp lại, tổng vẫn 31 ảnh `client-*.png`).
---

## 7. Minh chứng phần cải tiến App Admin B1–B11 (22/12/2026; rà soát, sửa sạn & test bù 23/12/2026; rebase lên `origin/main` e0183c1 & test lại 24/12/2026)

Thư mục [`cai-tien-admin/`](cai-tien-admin/README.md) chứa bộ minh chứng thật cho phần việc của **Trần Phước Vinh (B – 231A290104)**
trên nhánh `feat/admin-cai-tien`: **174 ảnh PNG** (`b1_*`, `b2_*`, `b3_*`, `b4_*`, `b6_*`, `b7_*`/`f7_10`, `b8_*`, `b10_*`, `rel_*`, `api34_b3_*`, `rs24_*`),
**17 tệp log** (`log-b2_duyet_quanly_thong_bao.txt`, `log-kiem-tra-lai_23_12.txt`, `log-kiem-tra-lai_24_12.txt`, `log-b4_b5_api_quyen.txt`,
`log-b6_api_409.txt`, `log-b10_api_chan.txt`, `log-b10_api_loi.txt`, `log-b9_dong_app_force_stop.txt`, `log-b9_polling_foreground.txt`,
`log-b2_8_anh_api_va_sau_khoi_dong_24_12.txt`, `log-b2_production_429_24_12.txt`, `log-b7_polling_thong_bao_24_12.txt`,
`log-b6_401_upload_24_12.txt`, `log-quanly-403-anh_24_12.txt`, `log-b3-api34_24_12.txt`, `log-kiem-tra-lai-dot2_24_12.txt`, `log-b2_huy_upload_24_12.txt`) và `release-info.txt`.
Ảnh cũ `b4_13_bam_nut_khi_du_8_khong_mo_picker.png` (trùng byte `b4_12`) đã được xóa khỏi thư mục ngày 24/12; kiểm tra lại **174 PNG** đều hợp lệ
1080×2400 và **0 cặp trùng SHA-256**. Bổ sung ngày 24/12: 7 ảnh `b2_06`–`b2_12` (test lại 8 ảnh phòng theo `anh_phong` của backend main e0183c1,
chụp trên app release v1.1.0 sau force-stop) và 32 ảnh `rel_26`–`rel_56` (test lại sau rebase: Khu trọ, Lịch xem, Lưu trú, polling/đọc tất cả,
Hợp đồng báo chấm dứt–bàn giao, `QUAN_LY` drawer/duyệt/thông báo/403 ảnh, 401 upload); **8 ảnh `api34_b3_01`–`api34_b3_08`** test B3 trên
AVD `Pixel_6_2` Android 14 API 34 (APK release v1.1.0 không rebuild): danh sách/sửa khu có Khu vực, validate trống, dialog biểu giá 4 ô,
cập nhật giá điện 3900, dialog thêm khu, backend 400 tên 101 ký tự chỉ ô `o_ten` đỏ, tạo khu id 4 `Khu 555 Quan 7`; **và 20 ảnh `rs24_*`** test lại trên
APK release cuối build lại 24/12/2026 (`6.125.502` bytes, SHA-256 `3D18659C…DBD13`): B2 upload 2 ảnh + hủy upload (1 ảnh lọt lưới id 61, 4 ảnh bị hủy,
không crash), Hóa đơn lỗi 400 inline `txt_loi`, Hợp đồng 400 sức chứa + tạo id 46, Phòng 400 số phòng, Khu trọ 81 ký tự, Lịch xem/Lưu trú/Báo chấm dứt 501 ký tự.

- **Thiết bị:** emulator AVD `Pixel_6` – **Android 15 (API 35)**, 1080×2400 @420 dpi (`ro.build.version.release=15`, `sdk=35`,
  image `system-images\android-35\google_apis\x86_64`), không phải điện thoại thật; **bổ sung 24/12/2026** AVD `Pixel_6_2` – **Android 14 (API 34)**
  (`ro.build.version.release=14`, `sdk=34`, image `system-images\android-34\google_apis\x86_64`, 1080×2400 @420 dpi) cho 8 ảnh `api34_b3_*` + `log-b3-api34_24_12.txt` – vẫn là emulator.
- **APK release:** `admin-android/releases/555Rental-Admin-v1.1.0.apk`, `versionName=1.1.0`, `versionCode=2`, **bản hiện tại build lại lần 3 ngày 24/12/2026**:
  6.125.502 bytes, SHA-256 `3D18659C7B8B5005B9BB068F915E47BAAE882D5736D2CBB685B32911D05DBD13` (bản 23/12/2026: 6.122.450 bytes,
  SHA-256 `8A239FAB83E3CA7C37BEA2148770FBA13D1F99E847930E09D83E13FAE9EE198E`; bản 22/12/2026: 6.121.494 bytes,
  SHA-256 `A33738C4C37BC6FB73CFED441A4AA7D2E87B39F9DCAF9C25DBDA52B1D6F3A465` – đều đã được thay thế, cùng `versionCode`/chữ ký, ghi lại trong `release-info.txt`),
  ký cùng khóa với v1.0.0. Ảnh `rel_01`–`rel_06`, `rel_08`–`rel_17` (16 ảnh) chụp trên bản release 22/12; `rel_18`–`rel_25` (8 ảnh) chụp trên bản release
  build lại 23/12 sau khi gỡ debug và cài mới; `rs24_*` (20 ảnh) chụp trên bản cuối `3D18659C…DBD13` build lại 24/12/2026; ảnh `b*` chụp trên bản debug cùng mã nguồn.
- **Backend:** ban đầu test trên backend local PGlite (schema/seed repo) đúng thời điểm 22–23/12 khi production chưa deploy; **cập nhật 24/12/2026:**
  đã rebase nhánh lên `origin/main` **e0183c1** (gồm PR #18 client, PR #19 fix client) và test lại trên **backend local PGlite dựng từ đúng `backend` main e0183c1**
  (`pglite-backend.js`, script ngoài repo), app trỏ `http://10.0.2.2:3000/`; **KHÔNG phải Render production**. Backend main hiện **đã có**
  `GET /phong/:id` trả `anh_phong` (mảng ảnh phòng), `GET /khu-vuc`, `GET /phong` lọc `khuVuc`; app dùng `chiTiet.anh_phong`, không cần sửa code.
  `GET /phong/:id/anh` vẫn không có nhưng app không còn phụ thuộc cache RAM để hiện đủ 8 ảnh sau khi mở lại. Production Render gọi read-only lúc
  `2026-12-23T17:47:24Z` bị **429/Cloudflare** nên không có kết quả production trực tiếp trong đợt này (`log-b2_production_429_24_12.txt`),
  không tạo dữ liệu production. Có dùng fixture SQL (chèn thông báo id 11, 12 cho B9; đổi `hop_dong.ngay_mong_ket_thuc=CURRENT_DATE` cho B10;
  chèn thông báo id 5 cho polling B7 ngày 24/12) và đã ghi rõ trong log/README. Dữ liệu backend local mất khi tiến trình node dừng.
- **Kết quả chính (22–23/12):** B1 duyệt cả nhóm/duyệt riêng/từ chối có lý do/ngừng lưu trú; B2 (test bù 23/12) `QUAN_LY` duyệt riêng `O_GHEP` id 4 → `DA_DUYET`,
  `nguoi_duyet_id=2`, sinh `thong_bao` cho Trần Bình + `CHU_TRO` (badge 1, nội dung đúng); B3 ô Khu vực + tạo khu mới, lỗi 400 tên 101 ký tự sau sửa chỉ đúng ô `o_ten` đỏ;
  B4/B5 Photo Picker, nén JPEG ≤1600px/80–85%/≤5MB, tải lần lượt, tối đa 8 ảnh, đặt đại diện/xóa, chặn `QUAN_LY` (403 + drawer 6 mục), retest 23/12 sau sửa `NenAnh`
  (2 ảnh id 61, 62 → `3/8 ảnh`); B6 `DA_XEM` + người đánh dấu + ghi chú + 409; B7/B8 chuông/badge, `ThongBaoActivity`, đánh dấu đọc, “ĐỌC TẤT CẢ” (retest 23/12 id 2 `da_doc=true`),
  điều hướng theo `loai`, quyền `POST_NOTIFICATIONS`; B9 force-stop không nhận và polling foreground hiện notification sau 12,9 giây (≤20 giây), tách thông báo 2 tài khoản;
  B10 báo chấm dứt/bàn giao phòng + các mã 400/409, retest 23/12 fixture `CURRENT_DATE` → nút bật, bàn giao id 45 → `DA_CHAM_DUT`, phòng 55 `TRONG`, `thong_bao` id 3;
  B11 release v1.1.0 build lại 23/12 cài và smoke các màn chính không trắng màn hình, không `FATAL EXCEPTION`.
- **Test lại sau rebase 24/12/2026 (APK release v1.1.0 giữ nguyên, backend local main e0183c1):**
  - **B2 – ảnh phòng từ `GET /phong/:id.anh_phong`:** phòng 101 từ 1 ảnh seed tải thêm 7 ảnh JPEG (id 61–67) → `8/8 ảnh`, nút `ĐÃ ĐỦ 8 ẢNH`; force-stop rồi mở lại (PID đổi, cache RAM mất) dialog vẫn hiện đủ `8/8 ảnh` từ server, backend chỉ nhận `GET /phong/1` 200, không upload lại (`b2_06`–`b2_12`, `log-b2_8_anh_api_va_sau_khoi_dong_24_12.txt`). Production read-only bị 429/Cloudflare (`log-b2_production_429_24_12.txt`).
  - **B7 – các luồng UI sau rebase:** Khu trọ hiện `Khu vực: Bình Thạnh`, dialog sửa có ô `ed_khu_vuc` (`rel_26`, `rel_27`); Lịch xem đổi Lê Châu → `DA_XAC_NHAN`, cập nhật Nguyễn An → `DA_XEM` + ghi chú + `nguoi_dan_id=1` (`rel_28`–`rel_30`); Lưu trú duyệt `O_GHEP` → `DA_DUYET`, ngừng → `DA_ROI`, từ chối cả nhóm `GIA_DINH` kèm lý do → cả 2 `TU_CHOI` (`rel_31`–`rel_35`); polling foreground phát notification sau 8,1 giây, badge 1, danh sách “1 thông báo chưa đọc”, bấm “ĐỌC TẤT CẢ” → `PATCH /thong-bao/doc-tat-ca` 200, DB `da_doc=true`, badge 0 (`rel_36`–`rel_41`, `log-b7_polling_thong_bao_24_12.txt`); Hợp đồng id 45 báo chấm dứt (`CHO_CHAM_DUT`, hạn 23/01/2027) → fixture `CURRENT_DATE` → nút `BÀN GIAO PHÒNG` bật → xác nhận bàn giao → `DA_CHAM_DUT`, `da_ban_giao=true`, phòng 115 `TRONG`, sinh thông báo cho user 47 (`rel_42`–`rel_46`); `QUAN_LY` đăng nhập vào Ghi chỉ số, drawer đúng 6 mục không có Phòng, duyệt `O_GHEP` id 4 → `DA_DUYET` (`nguoi_duyet_id=2`), sinh thông báo cho Trần Bình + `CHU_TRO`, đăng nhập lại `CHU_TRO` thấy badge 1 + thông báo đúng (`rel_47`–`rel_52`); token `QUAN_LY` gọi `POST/PATCH/DELETE` ảnh phòng đều 403 (`log-quanly-403-anh_24_12.txt`).
  - **B6 – 401 upload ảnh (đã test cô lập):** dựng middleware local `FORCE_401_UPLOAD=1` chỉ trả 401 sau 1,5 giây cho `POST /phong/:id/anh` (cùng `JWT_SECRET`, các API khác 200): dialog hiện `Đang tải ảnh…`, nén `Ảnh 1: 800×600, 18 KB (gốc 27 KB), JPEG 82%`, backend log `POST /phong/1/anh -> 401` (1508/1514 ms), app không hiện kết quả thành công mà về `LoginActivity` (rel_53–rel_56, `log-b6_401_upload_24_12.txt`), DB phòng 1 vẫn 1 ảnh; đã kiểm thử 2 lần.
  - **B3 – test bổ sung trên Android 14 API 34 (AVD `Pixel_6_2`, APK release v1.1.0 không rebuild, backend local `main` e0183c1 khởi động lại fresh seed lúc `2026-12-23T18:38:28.881Z`):** cài APK release (`versionCode=2`, `versionName=1.1.0`, `lastUpdateTime=2026-12-24 01:39:37`), đổi API trong app sang `http://10.0.2.2:3000/`, đăng nhập `chutro`, cấp quyền thông báo, Tổng quan 60/45/9/6; danh sách 3 khu seed kèm Khu vực (`api34_b3_01`); dialog Sửa khu 1 có `ed_khu_vuc='Bình Thạnh'`, 10/80, không lộ khối biểu giá (`api34_b3_02`); xóa trống Khu vực → lỗi local “Nhập khu vực (ví dụ: Quận 7)”, 0/80, không gọi backend (`api34_b3_03`); dialog Biểu giá chỉ 4 ô 3800/18000/30000/100000 (`api34_b3_04`); sửa giá điện 3800 → 3900 → `PATCH /bieu-gia/1 -> 200` lúc `18:43:10.146Z`, snackbar “Đã cập nhật biểu giá”, DB `gia_dien=3900` (`api34_b3_05`); dialog Thêm khu trọ có `ed_khu_vuc`, `ed_tien_ich`, giá mặc định (`api34_b3_06`); tên 101 ký tự `A` → `POST /khu-tro -> 400` lúc `18:44:39.777Z`, **chỉ ô `o_ten` đỏ** + lỗi “Tên khu trọ tối đa 100 ký tự”, không tạo bản ghi (`api34_b3_07`); sửa tên `Khu 555 Quan 7` → `POST /khu-tro -> 201` lúc `18:45:01.141Z`, `GET /khu-tro -> 200`, khu id 4 `0 phòng`, `Khu vực: Quan Test`, `Wifi`, giá mặc định (`api34_b3_08`); không `FATAL EXCEPTION` (`log-b3-api34_24_12.txt`).
  - **Tổng hợp đầy đủ:** `log-kiem-tra-lai_24_12.txt`, `log-b3-api34_24_12.txt`.
- **Bug/sạn đã sửa:** `AnhPhongDialog` bị đệ quy vô hạn ở callback `datDaiDien(AnhPhong)` gây `StackOverflowError` (đã sửa thành `AnhPhongDialog.this.datDaiDien(anh)`
  và kiểm thử lại thành công). Ngày 23/12/2026 rà soát và sửa thêm 8 file: `HopDongAdapter` (ưu tiên `so_ngay_toi_mong_ket_thuc`), `HopDongFragment` (guard `banGiao` + `khiMatKetNoi`),
  `ThongBaoActivity` (đếm chưa đọc theo server), `AnhPhongDialog` (xử lý `401` khi upload), `NenAnh` (đọc kích thước trước `recycle()`),
  `KhuTroFragment` + `dialog_khu_tro.xml` (ô `o_tien_ich`, map lỗi 400 đúng ô, `khiMatKetNoi`), `PhongFragment` (`khiMatKetNoi`).
  **Đợt rà soát sạn lần 2 ngày 24/12/2026** sửa thêm 15 file code/layout và build lại APK release lần 3 (`3D18659C…DBD13`): `AnhPhongDialog.dong()` +
  `PhongFragment.onDestroyView()` (hủy upload khi Activity/Fragment bị hủy, bắt `RejectedExecutionException`, callback chỉ cập nhật khi dialog còn hiệu lực);
  `HopDongFragment`/`KhuTroFragment`/`PhongFragment`/`HoaDonFragment`/`LichXemFragment`/`LuuTruFragment` map lỗi 400 đúng trường + fallback inline `txt_loi`,
  clear lỗi + guard spinner + snapshot danh sách; bỏ `android:maxLength` ở `dialog_cham_dut.xml`, `dialog_tu_choi_luu_tru.xml`, `dialog_cap_nhat_lich_xem.xml`
  (vẫn giữ `counterMaxLength=500`) và `dialog_khu_tro.xml` (`ed_khu_vuc`, giữ `counterMaxLength=80`); thêm `TextView id=txt_loi` vào `dialog_hop_dong.xml`,
  `dialog_phong.xml`, `dialog_phat_hanh.xml`, `dialog_khu_tro.xml`; `AnhPhongCache` cập nhật comment. Test lại trên APK cuối: `rs24_*` (20 ảnh),
  `log-kiem-tra-lai-dot2_24_12.txt`, `log-b2_huy_upload_24_12.txt`.
- **Giới hạn đã ghi trung thực (còn lại sau 24/12):** production Render bị 429/Cloudflare khi gọi read-only nên không có smoke production trực tiếp; thông báo là cục bộ
  (không FCM) nên đóng app không nhận; `QUAN_LY` không có màn UI mở Phòng/Ảnh nên phần ẩn quyền kiểm chứng bằng drawer 6 mục + backend 403;
  **video demo B5 chưa quay** (hiện có ảnh minh chứng, cần nhóm chốt có yêu cầu video không); backend 400 không trả `chi_tiet.truong` (app map theo đầu thông điệp 400 – đã kiểm chứng lại trên Android 14 API 34, chỉ ô `o_ten` đỏ, và đợt 24/12 map thêm theo trường cho nhiều màn);
  `GET /phong/:id/anh` không có (không cần vì `GET /phong/:id` đã trả `anh_phong`); ảnh `b4_04` cũ trùng `b4_05` và `b4_13` trùng `b4_12` đã xóa khỏi thư mục;
  test hủy upload B2 đợt 24/12 dùng wrapper local trễ 2 giây (không sửa backend) và **1 ảnh đầu lọt lưới (id 61)**, 4 ảnh sau bị hủy; ảnh chụp “đang tải” ~500ms
  và test phụ `always_finish_activities=1` bị loại (không dùng minh chứng); có dùng fixture SQL (`bieu_gia` khu 1, `suc_chua` phòng 16);
  chi tiết trong [`cai-tien-admin/README.md`](cai-tien-admin/README.md) và [`../bao-cao-cai-tien-admin.md`](../bao-cao-cai-tien-admin.md).

## 8. Liên kết thêm (đợt cải tiến toàn diện, 24/12/2026)

- Báo cáo tổng hợp đợt cải tiến: [`../bao-cao-cai-tien-toan-dien.md`](../bao-cao-cai-tien-toan-dien.md).
- Slide bảo vệ 15 slide: [`../slide-bao-ve-555Rental.pptx`](../slide-bao-ve-555Rental.pptx) / [`../slide-bao-ve-555Rental.pdf`](../slide-bao-ve-555Rental.pdf).
- Kịch bản demo và việc còn lại: [`../KichBanDemo.md`](../KichBanDemo.md), [`../checklist-18-muc.md`](../checklist-18-muc.md).
- Kịch bản quay bổ sung cho đợt cải tiến (nếu nhóm quay video mới): [`../kich-ban-video-admin.md`](../kich-ban-video-admin.md), [`../kich-ban-video-client.md`](../kich-ban-video-client.md). Hai video hiện có (`admin-demo.mp4`, `client-demo.mp4`) vẫn là bản A15.
- Lưu ý trung thực: thử mạng 4G, tập trọn vẹn 2 lượt demo có bấm giờ và quay video mới cho đợt cải tiến **chưa thực hiện** tính đến 24/12/2026; API key Render cũ do chủ tài khoản tự thu hồi/rotate trên Dashboard.
