# Mục 7 – Kiểm thử App Admin (26 ca)

> Thời điểm kiểm thử: **13/12/2026**.
> Môi trường: API Render `https://rental-nhom555-api.onrender.com/`, APK release `555Rental-Admin-v1.0.0.apk`, `minSdk 24`.
> Thiết bị kiểm thử: **emulator Pixel 6 – Android 15 (API 35), 1080×2400, 420 dpi** (không phải điện thoại thật). Ảnh minh chứng nằm trong `docs/minh-chung/`.
> Các mã `400/401/403/404/409` được gọi thật bằng `curl.exe` trên API Render; các ca giao diện được thao tác trực tiếp trên app và chụp màn hình.

## Bảng 26 ca kiểm thử

| Mã | Chức năng | Các bước thực hiện | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Đạt |
|---|---|---|---|---|---|---|
| **TC-A01** | Đăng nhập đúng, lưu phiên | 1. Mở app<br>2. Nhập email/mật khẩu chủ trọ<br>3. Bấm Đăng nhập<br>4. Thoát app rồi mở lại | `chutro@555rental.vn` / `123456` | Vào Tổng quan; token + vai trò `CHU_TRO` được lưu; mở lại app không phải đăng nhập | `POST /auth/dang-nhap` → `200`, `vai_tro = CHU_TRO`, token 243 ký tự; app chuyển sang `MainActivity`. Sau `am force-stop` rồi mở lại vẫn vào thẳng Tổng quan. Ảnh `02-dang-nhap.png` | ✅ |
| **TC-A02** | Đăng nhập sai mật khẩu | 1. Nhập đúng email<br>2. Nhập sai mật khẩu<br>3. Bấm Đăng nhập | `chutro@555rental.vn` / `sai123` | Không vào được app; hiện “Email hoặc mật khẩu không đúng.”; form giữ nguyên | API → `401` `{"loi":"Email hoặc mật khẩu không đúng"}`; app hiện dòng đỏ `txt_loi` đúng câu trên, ở lại màn đăng nhập | ✅ |
| **TC-A03** | Drawer của chủ trọ | 1. Đăng nhập `chutro`<br>2. Mở drawer<br>3. Đếm các mục | Tài khoản `CHU_TRO` | Drawer có 10 mục: Tổng quan, Khu trọ, Phòng, Hợp đồng, Ghi chỉ số, Hóa đơn, Thanh toán, Sự cố, Lịch xem, Báo cáo + nhóm Tài khoản | Drawer hiện đủ 10 mục nghiệp vụ, kèm Địa chỉ API và Đăng xuất; header ghi “Chủ trọ · toàn quyền”, email `chutro@555rental.vn` | ✅ |
| **TC-A04** | Phân quyền `QUAN_LY` | 1. Đăng xuất<br>2. Đăng nhập `quanly@555rental.vn`<br>3. Quan sát drawer<br>4. Gọi báo cáo doanh thu bằng token này | `quanly@555rental.vn` / `123456` | Drawer chỉ còn Ghi chỉ số, Sự cố, Địa chỉ API, Đăng xuất; API doanh thu trả `403` | Drawer đúng 4 mục, header ghi “Quản lý khu trọ” (ảnh `04-drawer-quan-ly.png`); `GET /bao-cao/doanh-thu` → `403` “Không có quyền thực hiện chức năng này” | ✅ |
| **TC-A05** | Tổng quan số liệu | 1. Đăng nhập `chutro`<br>2. Quan sát 6 thẻ số liệu | Dữ liệu thật 13/12/2026 | Tổng phòng 60, đã thuê 45, trống 9, đang sửa 6; sự cố mới 5, đang xử lý 4 | Hiện đúng 60 / 45 / 9 / 6 và 5 / 4; “Hóa đơn tháng này” = 0 đ vì tháng 12/2026 chưa phát hành. Ảnh `03-tong-quan.png` | ✅ |
| **TC-A06** | Danh sách khu trọ + biểu giá | 1. Mở Khu trọ<br>2. Quan sát 3 thẻ khu | Dữ liệu thật | 3 khu × 20 phòng; mỗi khu hiện địa chỉ, tiện ích, tình trạng “Trống 3 · Đã thuê 15”, biểu giá riêng | Đúng 3 khu: Bình Thạnh (3.800đ/kWh – 18.000đ/m³), Thủ Đức (3.500 – 16.000), Gò Vấp (4.000 – 20.000); tổng 60 phòng, 45 đã thuê | ✅ |
| **TC-A07** | Thêm phòng mới | 1. Mở Phòng → nút **+**<br>2. Chọn khu Bình Thạnh, nhập số phòng `P999`, diện tích `25`, sức chứa `2`, giá `3000000`<br>3. Bấm Lưu | `so_phong=P999`, `dien_tich=25`, `suc_chua=2`, `gia_thue=3000000`, trạng thái Trống | Tạo thành công, thẻ P999 xuất hiện đầu danh sách với trạng thái “Trống” | `POST /phong` → `201`; danh sách hiện “Phòng P999 · Khu trọ 555 Bình Thạnh · 25 m² · 2 người · 3.000.000 đ/tháng · Trống”. Ảnh `15-lien-thong-admin.png` | ✅ |
| **TC-A08** | Validate form thêm phòng | 1. Mở Phòng → **+**<br>2. Bỏ trống số phòng, diện tích, sức chứa, giá thuê<br>3. Bấm Lưu | Chuỗi rỗng ở cả 4 ô | Không gọi API; báo đỏ đúng 4 ô | App `setError` 4 ô: “Nhập số phòng”, “Diện tích phải lớn hơn 0”, “Sức chứa tối thiểu 1 người”, “Giá thuê phải lớn hơn 0”; dialog giữ nguyên | ✅ |
| **TC-A09** | Xóa phòng | 1. Bấm XÓA trên thẻ P999<br>2. Đọc hộp thoại<br>3. Bấm XÓA xác nhận | Phòng P999 (chưa có hợp đồng/chỉ số) | Hỏi xác nhận, nêu điều kiện chỉ xóa phòng chưa có hợp đồng và chỉ số; xóa xong thẻ biến mất | Hộp thoại: “Xóa phòng P999? Chỉ xóa được phòng chưa có hợp đồng và chỉ số.”; xác nhận → `DELETE /phong/{id}` `200`, danh sách còn 60 phòng | ✅ |
| **TC-A10** | Trạng thái rỗng của Ghi chỉ số | 1. Mở Ghi chỉ số<br>2. Nhập tháng `2026-12`<br>3. Bấm tìm | `thang=2026-12` (chưa có chỉ số) | Hiện khối rỗng có icon và câu “Chưa ghi chỉ số cho tháng này.”, không lỗi trắng màn hình | `GET /chi-so-dien-nuoc?thang=2026-12` → `[]`; app hiện `khoi_rong` + `txt_rong` đúng câu trên, nền và nút “GHI CHỈ SỐ” vẫn hiển thị | ✅ |
| **TC-A11** | Prefill chỉ số đầu kỳ | 1. Mở hộp thoại Ghi chỉ số<br>2. Chọn phòng 101 · Bình Thạnh<br>3. Quan sát ô đầu kỳ và dòng gợi ý | Phòng 101, tháng `2026-12` | Điện đầu = 1919, nước đầu = 180 (lấy từ chỉ số cuối tháng 10); có dòng “Tiêu thụ dự kiến” | API `GET /chi-so-dien-nuoc?phong=1` trả bản ghi gần nhất 2026-10 (1919/180); app điền sẵn 1919 và 180, gợi ý “Chỉ số đầu lấy từ Tháng 10/2026…”. Ảnh `05-ghi-chi-so.png` | ✅ |
| **TC-A12** | Ghi chỉ số thành công | 1. Nhập điện cuối `2500`, nước cuối `190`<br>2. Bấm Lưu | `phong=101`, `thang=2026-12`, `dien_cuoi=2500`, `nuoc_cuoi=190` | Lưu thành công, danh sách tháng 12 có bản ghi, tiêu thụ 581 kWh – 10 m³ | `POST /chi-so-dien-nuoc` → `201`; thẻ hiện “Điện: 1919 → 2500, Nước: 180 → 190, Tiêu thụ 581 kWh · 10 m³, Ghi bởi Nguyễn Văn Chủ”. Tiêu thụ dự kiến trước khi lưu đúng 181 kWh – 10 m³ | ✅ |
| **TC-A13** | Cảnh báo tiêu thụ bất thường | 1. Lưu chỉ số điện tăng mạnh (581 kWh so với trung bình 164)<br>2. Quan sát hộp thoại | `phong=101`, `thang=2026-12`, `dien_cuoi=2500` | Sau khi lưu hiện hộp thoại “Cảnh báo tiêu thụ bất thường” kèm số liệu | Hộp thoại hiện “Điện tháng 2026-12 tăng 254% so với trung bình 3 tháng trước; Tiêu thụ tháng này: 581 kWh; Trung bình 3 tháng: 164 kWh; Tăng: 254,3%”. Ảnh `07-canh-bao-tang-vot.png` | ✅ |
| **TC-A14** | Chặn điện cuối nhỏ hơn đầu | 1. Mở Ghi chỉ số<br>2. Chọn phòng, tháng `2026-11`<br>3. Nhập điện đầu `900`, cuối `100`<br>4. Bấm Lưu | `dien_dau=900`, `dien_cuoi=100` | Backend trả `400`; ô Điện cuối viền đỏ, đúng thông báo, không ghi dữ liệu | API → `400` `{"loi":"Chỉ số cuối phải ≥ chỉ số đầu","chi_tiet":{"truong":"dien_cuoi",...}}`; app `setError` đúng ô “Chỉ số cuối phải ≥ chỉ số đầu”, dialog không đóng. Ảnh `06-loi-400-dien-cuoi.png` | ✅ |
| **TC-A15** | Danh sách hóa đơn + lọc | 1. Mở Hóa đơn<br>2. Chọn khu Bình Thạnh, tháng `2026-10`<br>3. Bấm xem | `khuTro=1`, `thang=2026-10` | Danh sách 15 hóa đơn của khu, có trạng thái và số còn nợ | `GET /hoa-don?khuTro=1&thang=2026-10` trả 15 hóa đơn; app hiện đúng danh sách, mỗi thẻ có badge trạng thái (Quá hạn / Chưa thu / Một phần) | ✅ |
| **TC-A16** | Phát hành hóa đơn hàng loạt | 1. Mở Hóa đơn<br>2. Chọn khu Bình Thạnh, tháng `2026-10`<br>3. Bấm PHÁT HÀNH → xác nhận | `thang=2026-10`, `khuTro=1` | Tạo cho phòng đủ điều kiện, bỏ qua phòng đã có hóa đơn hoặc thiếu chỉ số; hiện hộp thoại kết quả | Hộp thoại “Kết quả phát hành Tháng 10/2026: Đã tạo 0 hóa đơn – Tổng tiền 0 đ – Bỏ qua 15 phòng”. Ảnh `08-phat-hanh-hoa-don.png` | ✅ |
| **TC-A17** | Chặn tháng sai định dạng | 1. Gọi phát hành với `thang=2026-13` (curl) | `thang=2026-13` | Bị chặn `400`, không tạo hóa đơn | `POST /hoa-don/phat-hanh` → `400` “Thiếu hoặc sai tham số thang (YYYY-MM)”; app cũng kiểm tra `\\d{4}-(0[1-9]|1[0-2])` trước khi gọi | ✅ |
| **TC-A18** | Chi tiết hóa đơn | 1. Chạm một hóa đơn trong danh sách<br>2. Quan sát các khoản và chỉ số | Hóa đơn phòng 101 tháng 10/2026 | Hiện tiền phòng, điện, nước, rác, gửi xe; chỉ số đầu–cuối; lịch sử thanh toán | Màn chi tiết hiện 5 khoản (2.500.000 + 1.071.600 + 108.000 + 30.000 + 100.000), chỉ số điện 1637→1919, nước 174→180 và lịch sử thanh toán. Ảnh `09-chi-tiet-hoa-don.png` | ✅ |
| **TC-A19** | Thanh toán + xem biên lai | 1. Mở Thanh toán<br>2. Chọn giao dịch chờ<br>3. Bấm XEM BIÊN LAI | Giao dịch id 236 (hóa đơn 91, 1.658.500 đ, có `anh_bien_lai`) | Danh sách có giao dịch chờ; bấm xem mở dialog ảnh biên lai tải từ Supabase | Danh sách 5 giao dịch “Chờ xác nhận”; dialog “Biên lai thanh toán” hiển thị đúng ảnh PNG đã tải lên (SHA-256 trùng file gốc). Ảnh `10-thanh-toan-bien-lai.png` | ✅ |
| **TC-A20** | Xác nhận giao dịch không tồn tại | 1. Gọi `PATCH /thanh-toan/999999/xac-nhan` bằng token chủ trọ | id `999999` | `404`, không thay đổi dữ liệu | API → `404` “Không tìm thấy giao dịch thanh toán”; app hiện Toast lỗi và giữ nguyên danh sách | ✅ |
| **TC-A21** | Sự cố: nhận xử lý | 1. Mở Sự cố<br>2. Bấm NHẬN XỬ LÝ trên thẻ “Hỏng điện”<br>3. Đọc hộp thoại (không xác nhận) | Sự cố phòng 101, trạng thái Mới | Hỏi xác nhận trước khi đổi trạng thái Mới → Đang xử lý | Hộp thoại “Cập nhật sự cố – Nhận xử lý sự cố này?” với HỦY / ĐỒNG Ý; danh sách có 5 sự cố Mới và 4 Đang xử lý. Ảnh `11-su-co.png` | ✅ |
| **TC-A22** | Báo cáo doanh thu tháng | 1. Mở Báo cáo<br>2. Chọn tháng `2026-10`<br>3. Đọc các chỉ số | `thang=2026-10` | Phải thu 672.161.600 đ; đã thu 494.408.000 đ; còn nợ 177.753.600 đ; 180 hóa đơn; lấp đầy 45/60 | App hiện đúng 4 con số và “Tỷ lệ lấp đầy 45/60”; biểu đồ cột theo khu và biểu đồ tròn cơ cấu doanh thu. Ảnh `12-bao-cao.png` | ✅ |
| **TC-A23** | Công nợ + cảnh báo bất thường | 1. Cuộn xuống khối Công nợ<br>2. Chọn tháng `2026-10` ở khối bất thường | `thang=2026-10` | Tổng còn nợ 216.141.000 đ (74 hóa đơn); danh sách 5 phòng tiêu thụ bất thường | App hiện “Tổng còn nợ: 216.141.000 đ”, “Quá hạn trên 10 ngày: 216.141.000 đ”, “74 hóa đơn còn nợ”; 5 phòng: 110 (+218,8%), 108 (+218,0%), 106 (+217,3%), 115 (+216,9%), 101 (+159,5%) | ✅ |
| **TC-A24** | Mất mạng + Thử lại | 1. Bật chế độ máy bay<br>2. Kéo xuống tải lại<br>3. Tắt chế độ máy bay, bấm THỬ LẠI | Không có mạng | Hiện trạng thái lỗi có nút Thử lại, app không văng; có mạng tải lại bình thường | `ApiCallback` bắt `UnknownHostException` → hiện icon cảnh báo, câu “Không tìm thấy máy chủ. Kiểm tra địa chỉ API trong phần Cài đặt.” và nút THỬ LẠI; bật mạng lại bấm THỬ LẠI → danh sách tải đủ. Ảnh `13-mat-mang.png` | ✅ |
| **TC-A25** | Xoay ngang giữ nguyên dữ liệu dialog | 1. Mở dialog Ghi chỉ số, chọn phòng 101, nhập 2100/190<br>2. Xoay ngang<br>3. Xoay dọc lại | `dien_cuoi=2100`, `nuoc_cuoi=190` | Hộp thoại không bị cắt cụt; các giá trị đã nhập còn nguyên | Bản ngang dùng `layout-land/dialog_chi_so.xml` dồn 4 ô vào một hàng; app lưu tạm giá trị, mở lại hộp thoại theo hướng mới và điền lại 1919 / 2100 / 180 / 190, dòng gợi ý “Giữ nguyên chỉ số vừa nhập sau khi xoay màn hình”. Ảnh `14-xoay-ngang.png` | ✅ |
| **TC-A26** | Đăng xuất | 1. Mở drawer<br>2. Bấm Đăng xuất<br>3. Xác nhận | — | Hỏi xác nhận, xóa token, quay về màn đăng nhập | Hộp thoại “Đăng xuất – Bạn có chắc muốn đăng xuất khỏi 555Rental Admin?”; xác nhận → về `LoginActivity`, form trống, API token bị xóa | ✅ |

## Cách chụp ảnh minh chứng

| Ca | Ảnh đã chụp |
|---|---|
| TC-A01, TC-A05 | `02-dang-nhap.png`, `03-tong-quan.png` |
| TC-A03 | `03-tong-quan.png` (drawer chủ trọ) |
| TC-A04 | `04-drawer-quan-ly.png` |
| TC-A07 | `15-lien-thong-admin.png` |
| TC-A11 | `05-ghi-chi-so.png` |
| TC-A12 | `14-xoay-ngang.png` (giá trị sau khi nhập) |
| TC-A13 | `07-canh-bao-tang-vot.png` |
| TC-A14 | `06-loi-400-dien-cuoi.png` |
| TC-A16 | `08-phat-hanh-hoa-don.png` |
| TC-A18 | `09-chi-tiet-hoa-don.png` |
| TC-A19 | `10-thanh-toan-bien-lai.png` |
| TC-A21 | `11-su-co.png` |
| TC-A22, TC-A23 | `12-bao-cao.png` |
| TC-A24 | `13-mat-mang.png` |
| TC-A25 | `14-xoay-ngang.png` |

## Ghi chú kiểm thử

- Dữ liệu thật tại thời điểm kiểm thử: 3 khu / 60 phòng (45 đã thuê, 9 trống, 6 đang sửa), 45 hợp đồng, 270 hóa đơn (2026-05 → 2026-10), 12 sự cố (5 mới, 4 đang xử lý, 3 đã xử lý), 5 giao dịch chờ xác nhận.
- Để minh hoạ luồng “xem biên lai”, nhóm tạo **một giao dịch demo** id 236 cho hóa đơn 91 với ảnh biên lai tự vẽ có ghi “ẢNH DEMO – ĐỒ ÁN INT4211 NHÓM 555”; giao dịch này **chưa được xác nhận** nên không làm thay đổi số liệu doanh thu trong báo cáo.
- Chỉ số ghi thêm cho phòng 101 tháng `2026-12` (1919→2500, 180→190) là bản ghi demo phục vụ ảnh cảnh báo; các tháng 2026-08/09/10 vẫn giữ nguyên 45 bản ghi mỗi tháng.
- Phòng `P999` được thêm rồi xóa ngay trong cùng buổi để chứng minh liên thông Admin → Client, nên số phòng cuối cùng vẫn là 60.
- Toàn bộ thao tác giao diện chạy trên **emulator Pixel 6 – Android 15 (API 35)**; không có điện thoại thật trong nhóm. Các mã lỗi API được kiểm tra độc lập bằng `curl.exe`.
