# Kịch bản video demo – App Client (555Rental Khách)

> Thời lượng mục tiêu: **5–6 phút**. Quay dọc, 1080×1920, bật tiếng Việt.
> Thiết bị: emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi đã cài `555Rental-Khach-v1.0.0.apk` (nhóm không có điện thoại thật).
> Trước khi quay: gọi `https://rental-nhom555-api.onrender.com/health` để đánh thức Render (đợi tới khi `{"ok":true,"db":"ok"}`), tắt thông báo/Zalo, bật chế độ máy bay **sau** khi quay xong phần chính.

## Chuẩn bị dữ liệu (không quay)

| Mục | Giá trị |
|---|---|
| Tài khoản | `nguoithue01@555rental.vn` / `123456` |
| Phòng để đặt lịch | Phòng **117** – Khu trọ 555 Bình Thạnh – 3.700.000 đ/tháng |
| Hóa đơn để thanh toán | Hóa đơn tháng **10/2026**, còn nợ **1.904.800 đ** |
| Ảnh biên lai | Một ảnh chụp màn hình chuyển khoản bất kỳ trong thư viện (đặt tên `bien-lai.png`) |
| Ảnh sự cố | Một ảnh ổ điện/ống nước trong thư viện |

> Lưu ý: hóa đơn id 1 đang có giao dịch chờ xác nhận. Nếu muốn quay cảnh gửi biên lai thành công, nhờ chủ trọ mở App Admin xác nhận giao dịch cũ trước, hoặc quay cảnh app hiện đúng thông báo `409` “Hóa đơn đang có giao dịch chờ chủ trọ xác nhận” – vẫn chứng minh được chống gửi trùng.

---

## Phân cảnh

### Cảnh 1 – Giới thiệu (0:00 – 0:25)

**Hình ảnh:** Màn hình chờ điện thoại → mở app 555Rental Khách → màn đăng nhập.

**Lời thoại:**

> “Xin chào thầy/cô và các bạn. Em là Nguyễn Phạm Chí Thành, thành viên phụ trách **App Client** của Nhóm 555, đề 12 – Hệ thống quản lý nhà trọ.
> Đây là app **555Rental Khách** viết bằng Flutter, dành cho người thuê. App dùng chung backend Node.js + PostgreSQL với App Admin, nên dữ liệu chủ trọ nhập sẽ hiện ngay bên này.”

**Thao tác:** Chỉ vào logo, dòng “Tài khoản thử”, nút địa chỉ API ở góc phải.

### Cảnh 2 – Đăng nhập và kiểm tra lỗi (0:25 – 0:55)

**Hình ảnh:** Nhập sai mật khẩu trước, sau đó đăng nhập đúng.

**Lời thoại:**

> “Form đăng nhập có kiểm tra định dạng email và mật khẩu từ 6 ký tự. Nếu sai mật khẩu, app hiện đúng thông điệp từ backend và giữ nguyên dữ liệu, không bị đẩy ra ngoài.
> Em bấm vào gợi ý tài khoản thử để điền nhanh, rồi đăng nhập.”

**Thao tác:**
1. Bấm Đăng nhập khi để trống → chỉ 2 dòng đỏ.
2. Nhập email đúng + `sai123` → bấm Đăng nhập → khối đỏ “Email hoặc mật khẩu không đúng.”
3. Bấm khối “Tài khoản thử” → Đăng nhập → vào Trang chủ.

### Cảnh 3 – Trang chủ và nhắc hạn (0:55 – 1:20)

**Hình ảnh:** Trang chủ có banner đỏ/cam.

**Lời thoại:**

> “Trang chủ tổng hợp mọi việc người thuê cần biết: banner nhắc hạn lấy từ API `/nhac-han`, 4 lối tắt, hợp đồng đang thuê và hóa đơn gần nhất.
> Hóa đơn tháng 10 đã quá hạn nên banner chuyển màu đỏ. Chuông trên góc phải cũng hiện badge số việc.”

**Thao tác:** Kéo xuống để refresh; chỉ vào banner, thẻ hợp đồng, thẻ hóa đơn; bấm chuông → mở màn Nhắc hạn rồi quay lại.

### Cảnh 4 – Tìm phòng, lọc, xem chi tiết (1:20 – 2:05)

**Hình ảnh:** Tab Tìm phòng.

**Lời thoại:**

> “Tab Tìm phòng gọi API công khai `GET /phong`, chỉ lấy phòng còn trống. Em có thể lọc theo khu vực, khoảng giá và diện tích.
> Danh sách dùng `ListView.builder`, có đủ ba trạng thái: đang tải, lỗi có nút Thử lại, và rỗng có nút Xóa bộ lọc.”

**Thao tác:**
1. Nhập `Bình Thạnh` → Lọc → có 3 phòng.
2. Mở bộ lọc → nhập giá đến `3000000` → Lọc → màn “Không tìm thấy phòng phù hợp” → bấm Xóa bộ lọc.
3. Chạm phòng **117** → chi tiết: ảnh lớn, giá 3.7 triệu, diện tích 15 m², tiện ích, bảng giá điện 3.800 đ/kWh, nước 18.000 đ/m³, tên và SĐT chủ trọ.

### Cảnh 5 – Đặt lịch xem phòng (2:05 – 2:40)

**Hình ảnh:** Màn Đặt lịch xem phòng.

**Lời thoại:**

> “Bấm Đặt lịch xem phòng, app mở DatePicker và TimePicker tiếng Việt. Em chọn ngày mai lúc 9 giờ.
> App chặn thời gian trong quá khứ, khóa nút khi đang gửi, và trả kết quả về màn trước bằng `Navigator.pop(true)` để danh sách tự tải lại.”

**Thao tác:** Chọn ngày/giờ → Gửi yêu cầu → SnackBar thành công → quay về danh sách.

### Cảnh 6 – Hủy lịch và Hoàn tác (2:40 – 3:10)

**Hình ảnh:** Tài khoản → Lịch xem phòng (hoặc Drawer → Lịch xem phòng).

**Lời thoại:**

> “Lịch vừa đặt hiện ở mục Lịch xem phòng với trạng thái Chờ xác nhận. Em thử hủy: app hỏi lại bằng hộp thoại, gọi `DELETE /lich-xem-phong/:id`.
> Sau khi hủy, SnackBar có nút **Hoàn tác** trong 6 giây. Bấm Hoàn tác, app tạo lại đúng lịch cũ bằng `POST /lich-xem-phong`.”

**Thao tác:** Hủy lịch → xác nhận → SnackBar → bấm Hoàn tác → danh sách có lại lịch.

### Cảnh 7 – Hợp đồng và cảnh báo hết hạn (3:10 – 3:30)

**Hình ảnh:** Màn Hợp đồng thuê của tôi.

**Lời thoại:**

> “Màn hợp đồng hiển thị thời hạn bằng thanh tiến trình. Khi còn từ 30 ngày trở xuống, thanh chuyển màu cam và hiện khối cảnh báo kèm số điện thoại chủ trọ để gia hạn. Quá hạn thì chuyển đỏ.”

**Thao tác:** Chỉ vào thanh tiến trình, ngày bắt đầu/kết thúc, tiền cọc, SĐT chủ trọ.

### Cảnh 8 – Hóa đơn, chi tiết, thanh toán (3:30 – 4:35)

**Hình ảnh:** Tab Hóa đơn → chi tiết → màn thanh toán.

**Lời thoại:**

> “Tab Hóa đơn hiện tổng còn nợ và lọc theo Còn nợ / Đã đủ.
> Mở hóa đơn tháng 10: app hiện từng khoản — tiền phòng, điện, nước, rác, gửi xe; chỉ số điện đầu 1637, cuối 1919, tiêu thụ 282 kWh; nước 174 đến 180, tiêu thụ 6 m³; và lịch sử thanh toán của hóa đơn.
> Bấm Gửi xác nhận thanh toán, em chọn ảnh biên lai từ thư viện. App gửi `multipart/form-data` tới `/thanh-toan`, backend đẩy ảnh lên Supabase Storage rồi trả URL.
> Trong lúc gửi, nút bị khóa để không gửi trùng; backend cũng chặn bằng lỗi 409 nếu hóa đơn còn giao dịch chờ.”

**Thao tác:**
1. Mở tab Hóa đơn → chỉ tổng nợ 1.904.800 đ.
2. Mở hóa đơn → cuộn qua các khoản, chỉ số, lịch sử.
3. Bấm Gửi xác nhận → nhập số tiền (mặc định còn nợ) → chọn ảnh biên lai → gửi.
4. Nếu API trả 409: đọc to thông điệp “Hóa đơn đang có giao dịch chờ chủ trọ xác nhận” và nói “đây là chống gửi trùng”.
5. Mở Lịch sử thanh toán → chỉ giao dịch 100.000 đ đang chờ, chạm ảnh biên lai để xem lớn.

### Cảnh 9 – Báo sự cố và theo dõi (4:35 – 5:10)

**Hình ảnh:** Tab Sự cố → form → timeline.

**Lời thoại:**

> “Tab Sự cố thống kê số báo cáo và hiển thị tiến trình 3 bước: Đã gửi, Đang xử lý, Hoàn tất.
> Form báo sự cố chỉ cho chọn phòng đang có hợp đồng hiệu lực; có thể đính kèm ảnh hiện trạng. Có ảnh thì gửi multipart, không ảnh thì gửi JSON, cùng một endpoint `/bao-su-co`.”

**Thao tác:** Bấm FAB Báo sự cố → chọn phòng 101, loại “Hỏng điện”, mô tả, chọn ảnh → Gửi → dialog thành công → timeline báo cáo mới.

### Cảnh 10 – Xử lý lỗi, tài khoản, kết thúc (5:10 – 5:45)

**Hình ảnh:** Tắt Wi-Fi → màn lỗi mạng; sau đó Tài khoản → Đăng xuất.

**Lời thoại:**

> “App đặt timeout 90 giây vì Render Free ngủ sau 15 phút, và bắt lỗi mất mạng bằng thông báo thân thiện kèm nút Thử lại.
> Mọi request 401 đều xóa phiên và đưa về đăng nhập. Em cũng có màn Tài khoản để xem hồ sơ, đổi địa chỉ API khi demo backend local, và đăng xuất có xác nhận.
> Phần Client gồm 18 màn hình, `flutter analyze` không có cảnh báo, `flutter test` pass 21 test, APK release đã ký và sẵn sàng cài trên máy thật. Cảm ơn thầy/cô và các bạn đã theo dõi.”

**Thao tác:** Tắt Wi-Fi → kéo xuống ở Trang chủ → màn lỗi → bật Wi-Fi → Thử lại. Mở Tài khoản → Đăng xuất → xác nhận.

---

## Checklist sau khi quay

- [x] Video có hình màn hình điện thoại rõ nét, không lộ thông tin cá nhân khác — quay trên emulator Android 17 (API 37), 1080×1920.
- [x] Có tiếng nói, không quá ồn; hoặc chèn phụ đề theo lời thoại — thuyết minh TTS tiếng Việt, không có tạp âm.
- [x] Mỗi cảnh có thao tác thật, không cắt ghép quá nhiều — 10 cảnh, chỉ nối giữa các cảnh theo kịch bản.
- [x] Có ít nhất một cảnh chứng minh **lỗi** (sai mật khẩu, mất mạng, 409) và cách app xử lý — có cả sai mật khẩu (cảnh 2), `409` chống gửi trùng (cảnh 8) và mất mạng có nút “Thử lại” (cảnh 10).
- [x] Xuất file `docs/minh-chung/client-demo.mp4` (hoặc link Drive) và ghi vào README — đã có file 5:41, 1080×1920, 30 fps, 22 MB; ghi trong `docs/minh-chung/README.md` mục 6.

---

## Kịch bản quay bổ sung cho đợt cải tiến (nếu nhóm quay video mới)

> **Trạng thái 24/12/2026:** video hiện tại `docs/minh-chung/client-demo.mp4` (5:41) **vẫn là bản A15**, quay trên emulator Small Phone – Android 17 (API 37) với APK v1.0.0. Đợt cải tiến Client **chưa quay video mới**; minh chứng thay thế là **17 ảnh bổ sung `client-13..18c`** (tổng 31 ảnh `client-*` = 14 A15 + 17 bổ sung) và `flutter test` 45/45, đã ghi trong `docs/bao-cao-muc-7-kiem-thu-client.md`. Nếu nhóm quyết định quay thêm thì dùng kịch bản dưới đây, đặt tên tệp mới (ví dụ `client-cai-tien-demo.mp4`) và không ghi đè bản A15.
>
> Thiết bị: emulator **Small Phone – Android 17 (API 37)**, 720×1280 (hoặc 1080×1920 khi đóng gói), APK release **v1.1.0** (`58.291.727` bytes, SHA-256 `F8B009CA…201650E`). Tài khoản: `nguoithue01@555rental.vn` / `123456`; tài khoản `quanly@555rental.vn` / `123456` nếu muốn quay cảnh duyệt lưu trú/`DA_XEM` ở thiết bị thứ hai (hoặc chiếu ảnh Admin tương ứng). Dữ liệu: backend local PGlite dựng từ schema/seed (có fixture SQL) hoặc production (hiện 60 ảnh = 1 ảnh/phòng, 0 lưu trú, 0 thông báo).

| # | Cảnh (thời lượng gợi ý) | Thao tác thực tế | Minh chứng ảnh sẵn có | Lời thoại gợi ý |
|---|---|---|---|---|
| 1 | Mở đầu (10–15 giây) | Mở app Client v1.1.0, đăng nhập `nguoithue01`, Trang chủ | `client-01-dang-nhap.png`, `docs/minh-chung-a15/a15-release-client-home.png` | “Bản cải tiến App Client v1.1.0 bổ sung chip khu vực, bộ sưu tập ảnh phòng, khai báo lưu trú, lịch xem đã xem và hợp đồng chấm dứt/bàn giao.” |
| 2 | Chip khu vực (20–25 giây) | Tab Tìm phòng → bấm lần lượt chip `Bình Thạnh`, `Thủ Đức`, `Gò Vấp` → danh sách lọc đúng; bỏ chip về “Tất cả” | `client-13-chip-khu-vuc.png`, `client-13b-chip-khu-vuc-binh-thanh.png`, `client-04-tim-phong.png` | “Chip khu vực lấy từ `GET /khu-vuc`; chọn chip nào lọc đúng theo `khuVuc`, ký tự đặc biệt vẫn lọc đúng.” |
| 3 | Bộ sưu tập ảnh phòng (25–30 giây) | Mở chi tiết một phòng có nhiều ảnh → vuốt ảnh 1 → ảnh 2 → xem phòng chỉ có 1 ảnh cũ (`anh_url` fallback) → xem phòng chưa có ảnh (placeholder) | `client-14-bo-suu-tap-anh-phong.png`, `client-14b-bo-suu-tap-anh-phong-trang-2.png`, `client-14c-phong-mot-anh.png`, `client-14d-phong-chua-co-anh.png`, `client-05-chi-tiet-phong.png` | “App ưu tiên mảng `anh_phong` từ `GET /phong/:id`, ảnh đại diện lên trước; phòng cũ chưa có `anh_phong` thì fallback `anh_url`.” |
| 4 | Lịch xem `DA_XEM` (20–25 giây) | Mở Lịch xem phòng → chỉ lịch `DA_XEM` kèm người dẫn + ghi chú (do Admin đánh dấu) → so với lịch đang `CHO_XAC_NHAN` | `client-15-lich-xem-da-xem.png` | “Khách thấy lịch đã được đánh dấu đã xem, kèm người dẫn xem và ghi chú của chủ trọ — đúng dữ liệu Admin vừa cập nhật.” |
| 5 | Khai báo lưu trú (30–35 giây) | Mở Khai báo lưu trú → danh sách → mở form khai báo hộ gia đình → gửi → thấy `CHO_DUYET`; mở mục đã bị từ chối thấy lý do → sửa/gửi lại | `client-16-khai-bao-luu-tru.png`, `client-16b-khai-bao-luu-tru-tu-choi.png`, `client-16c-form-khai-bao-gia-dinh.png`, `client-16d-form-khai-bao-o-ghep.png`, `client-17-form-sua-luu-tru.png`, `client-17b-form-sua-luu-tru-thanh-vien.png`, `client-17c-gui-lai-luu-tru.png` | “Người thuê khai báo hộ gia đình hoặc ở ghép, theo dõi trạng thái chờ duyệt/đã duyệt/từ chối và gửi lại khi bị từ chối.” |
| 6 | Hợp đồng chấm dứt/bàn giao (25–30 giây) | Mở Hợp đồng → thấy hợp đồng hiệu lực, hợp đồng `CHO_CHAM_DUT` (ngày báo, ngày mong kết thúc, số ngày còn lại), hợp đồng `DA_CHAM_DUT` (thông tin bàn giao); xác nhận không thấy hợp đồng `DA_HUY` | `client-18-hop-dong-hieu-luc.png`, `client-18b-hop-dong-cho-cham-dut.png`, `client-18c-hop-dong-da-cham-dut.png`, `client-09-hop-dong.png` | “Hợp đồng hiển thị số ngày còn lại tới mốc kết thúc và trạng thái bàn giao; hợp đồng đã hủy được ẩn mặc định; ngày thống nhất dạng `YYYY-MM-DD`.” |
| 7 | Thanh toán & sự cố (20–25 giây) | Nếu muốn giữ mạch cũ: mở hóa đơn tháng 10/2026 → thanh toán kèm ảnh biên lai (thấy chống gửi trùng), báo sự cố kèm ảnh | `client-07-hoa-don.png`, `client-08-thanh-toan.png`, `client-10b-bao-su-co.png` | “Phần hóa đơn, biên lai và sự cố giữ nguyên từ bản A15; upload ảnh dùng multipart và chống gửi trùng 2 lớp.” |
| 8 | Kết (10–15 giây) | Chiếu `flutter test` 45/45 pass, `flutter analyze` sạch, thông tin APK v1.1.0; nói hạn chế (chưa FCM, chỉ Android) | `docs/bao-cao-muc-7-kiem-thu-client.md`, `client-flutter/releases/555Rental-Khach-v1.1.0.apk` | “Bản v1.1.0 đã ký cùng chứng chỉ; 45 test tự động đều pass; app chỉ build Android vì upload ảnh dùng multipart theo đường dẫn tệp; chưa có thông báo đẩy FCM.” |

> Khi quay: ghi rõ ngày quay, emulator (không phải điện thoại thật), APK v1.1.0 và backend sử dụng (local PGlite hay production) trong phần mô tả video/README; nếu ghép lời thoại TTS thì vẫn ghi là TTS.
