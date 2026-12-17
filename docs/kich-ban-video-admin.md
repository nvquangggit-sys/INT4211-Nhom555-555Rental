# Kịch bản video demo – phần App Admin (Thành viên B)

> Video nhóm 5–8 phút. Phần của B dài **2 phút 25 giây**, nằm giữa phần Backend (A) và phần Client (C).
> **Đã quay và ghép xong ngày 14/12/2026**: `docs/minh-chung/admin-demo.mp4` (720×1600, H.264 + AAC, 10,2 MB, 14 cảnh).
> Quay màn hình bằng `adb shell screenrecord` trên **emulator Pixel 6 – Android 15 (API 35)**, thuyết minh bằng **TTS tiếng Việt** (Microsoft An – vi-VN); báo cáo ghi rõ hai điểm này, không nhận là điện thoại thật/giọng người thật.

## 0. Chuẩn bị trước khi quay

| Việc | Cách làm |
|---|---|
| Đánh thức Render | Mở `https://rental-nhom555-api.onrender.com/health` trước 3 phút |
| Tài khoản | `chutro@555rental.vn` / `123456`; `quanly@555rental.vn` / `123456` |
| Dữ liệu | Chọn khu 1, tháng trước; đảm bảo còn phòng chưa ghi chỉ số để demo |
| Cửa sổ | Ẩn thanh thông báo, bật chế độ không làm phiền, cỡ chữ lớn vừa phải |
| Dự phòng | Quay lại cảnh phát hành hóa đơn với tháng đã có hóa đơn (kết quả “đã tạo 0, bỏ qua N”) nếu lỗi mạng |

## 0.1. Trạng thái dữ liệu lúc quay (14/12/2026)

- 3 khu / 60 phòng (45 đã thuê, 9 trống, 6 đang sửa), 5 sự cố MỚI + 4 đang xử lý, 5 giao dịch chờ xác nhận.
- Tháng 12/2026 chưa phát hành hóa đơn (0 đ) → cảnh phát hành tháng 10 cho kết quả “đã tạo 0, bỏ qua 15 phòng”.
- Chỉ số tháng 12/2026 là bản ghi demo: phòng 101 (13/12) và phòng 102, 103 (14/12, lúc quay video).
- Phòng `P999` được thêm ở cảnh 13 rồi xóa ngay sau khi quay; CSDL cuối cùng vẫn 60 phòng.

> Ghi chú lịch sử: bản kịch bản trước dự kiến quay 1:30–4:20 trong video tổng và chưa có cảnh mất mạng/xoay ngang/liên thông. Bản dưới đây là **bảng cảnh thực tế đã quay**.

## 1. Bảng phân cảnh thực tế (14 cảnh, 0:00 – 2:25)

| Thời gian | Cảnh | Thao tác trên màn hình | Lời thuyết minh (tóm tắt) |
|---|---|---|---|
| **0:00 – 0:12** | 1. Đăng nhập Admin | Mở app → nhập `chutro@555rental.vn` / `123456` → Đăng nhập | “Đây là App Admin của nhóm 555, viết bằng Java + XML. Em đăng nhập bằng tài khoản chủ trọ; token lưu vào SharedPreferences, các request sau tự gắn Bearer.” |
| **0:12 – 0:24** | 2. Tổng quan | Lướt nhẹ màn Tổng quan | “Màn tổng quan lấy từ `/bao-cao/tong-quan`: 60 phòng, 45 đã thuê, 9 trống, 6 đang sửa và số sự cố đang mở.” |
| **0:24 – 0:40** | 3. Ghi chỉ số – lỗi 400 | Mở Ghi chỉ số → dialog phòng → nhập điện cuối nhỏ hơn đầu → Lưu | “Nếu chỉ số cuối nhỏ hơn chỉ số đầu, backend trả 400 kèm `chi_tiet.truong`; app báo đỏ đúng ô, không đóng hộp thoại.” |
| **0:40 – 0:50** | 4. Cảnh báo tăng vọt | Nhập chỉ số cao bất thường → Lưu → dialog cảnh báo | “Khi điện tăng hơn 50% so với trung bình 3 tháng, backend trả `canh_bao`; app hiện hộp thoại để chủ trọ đối chiếu lại chỉ số.” |
| **0:50 – 1:00** | 5. Phát hành hóa đơn | Hóa đơn → khu Bình Thạnh, tháng 10 → PHÁT HÀNH → xác nhận | “Phát hành cả khu trong một lần gọi; backend mở transaction, tính tiền phòng/điện/nước/rác/gửi xe, bỏ qua phòng đã có hóa đơn và báo phòng thiếu chỉ số.” |
| **1:00 – 1:10** | 6. Chi tiết hóa đơn | Bấm một hóa đơn → cuộn các khoản và chỉ số | “Mỗi hóa đơn hiển thị từng khoản, chỉ số đầu – cuối và lịch sử thanh toán. App không tự tính tiền; mọi con số do backend trả về.” |
| **1:10 – 1:19** | 7. Thanh toán + biên lai | Thanh toán → chọn giao dịch chờ → XEM BIÊN LAI → đóng | “Khi người thuê gửi biên lai, chủ trọ xem ảnh thật tải từ Supabase rồi mới xác nhận.” |
| **1:19 – 1:27** | 8. Sự cố | Sự cố → mở thẻ “Hỏng điện” → NHẬN XỬ LÝ → đọc hộp thoại | “Sự cố đi theo quy trình Mới → Đang xử lý → Đã xử lý; quản lý khu trọ cũng dùng được màn này.” |
| **1:27 – 1:35** | 9. Báo cáo | Báo cáo → biểu đồ cột, biểu đồ tròn, công nợ | “Báo cáo có biểu đồ cột doanh thu, biểu đồ tròn tỷ lệ lấp đầy, công nợ quá 10 ngày và danh sách phòng tiêu thụ bất thường.” |
| **1:35 – 1:45** | 10. Mất mạng + Thử lại | Bật chế độ máy bay → kéo xuống tải lại → tắt máy bay → THỬ LẠI | “Mất mạng app không văng: hiện khối lỗi có nút THỬ LẠI; có mạng lại thì tải đủ danh sách.” |
| **1:45 – 1:56** | 11. Xoay ngang | Mở dialog Ghi chỉ số → xoay ngang → 4 ô dồn một hàng → xoay dọc → HỦY | “Activity không bị tạo lại; app lưu tạm 4 chỉ số, dùng `layout-land/dialog_chi_so.xml` và điền lại đúng giá trị sau khi xoay.” |
| **1:56 – 2:04** | 12. Phân quyền | Đăng xuất → đăng nhập `quanly` → mở drawer | “Với quản lý, drawer chỉ còn Ghi chỉ số, Sự cố, Địa chỉ API, Đăng xuất; backend vẫn chặn thật, gọi doanh thu trả 403.” |
| **2:04 – 2:16** | 13. Thêm phòng P999 | Phòng → **+** → Bình Thạnh, `P999`, 25 m², 2 người, 3.000.000 đ → Lưu | “Chủ trọ thêm phòng mới; app gọi `POST /phong` và hiện thẻ P999 trạng thái Trống.” |
| **2:16 – 2:25** | 14. Liên thông sang Client | Chuyển sang app Client `nguoithue01` → tải lại Tìm phòng | “Client tải lại thấy ngay Phòng P999 · 3.000.000 đ · Còn trống. Phần Admin đến đây, tiếp theo là phần App Client.” |

## 2. Lời thoại đầy đủ (bản dùng cho TTS)

> “Đây là App Admin của nhóm 555, viết bằng Java và XML, `minSdk 24`. Em đăng nhập bằng tài khoản chủ trọ. Token được lưu vào SharedPreferences; mọi request sau đó được Retrofit gắn thêm `Authorization: Bearer`. Nếu token hết hạn, API trả 401, app tự xóa phiên và quay về màn đăng nhập.
>
> Màn tổng quan lấy số liệu từ `/bao-cao/tong-quan`: hiện có 60 phòng, 45 đã thuê, 9 trống, 6 đang sửa và các sự cố đang mở.
>
> Sang phần ghi chỉ số. Em chọn khu và tháng. App tự lấy chỉ số đầu kỳ từ tháng trước và tính tiêu thụ ngay khi nhập. Nếu chỉ số cuối nhỏ hơn chỉ số đầu, backend trả 400 và app báo đỏ đúng ô. Khi điện tăng hơn 50% so với trung bình 3 tháng, backend trả cảnh báo; sau khi lưu app hiện hộp thoại cảnh báo để chủ trọ đối chiếu lại chỉ số.
>
> Tiếp theo là phát hành hóa đơn. Em chọn khu và tháng rồi bấm Phát hành. Chỉ một lần gọi, backend mở transaction, tính tiền phòng, điện, nước, rác, gửi xe cho từng hợp đồng, bỏ qua phòng đã có hóa đơn và trả về danh sách phòng thiếu chỉ số. Nút bị khóa trong lúc gọi để tránh bấm hai lần.
>
> Mỗi hóa đơn có màn chi tiết: từng khoản, chỉ số đầu – cuối, lịch sử thanh toán. App không tự tính tiền; mọi con số do backend trả về.
>
> Ở màn Thanh toán, em xem ảnh biên lai người thuê gửi rồi bấm xác nhận. Backend cộng số đã thu và cập nhật trạng thái hóa đơn trong transaction.
>
> Màn Sự cố cho phép xem ảnh và chuyển trạng thái Mới → Đang xử lý → Đã xử lý.
>
> Màn Báo cáo có biểu đồ cột doanh thu, biểu đồ tròn tỷ lệ lấp đầy, bảng công nợ quá 10 ngày và danh sách phòng tiêu thụ bất thường.
>
> Em thử tắt mạng: app hiện khối lỗi có nút Thử lại và không bị văng; bật mạng lại thì tải đủ dữ liệu.
>
> Em cũng thử xoay ngang khi đang mở hộp thoại ghi chỉ số: bốn ô dồn thành một hàng, các chỉ số đã nhập vẫn còn nguyên.
>
> Cuối cùng, em đăng nhập bằng tài khoản quản lý. Drawer chỉ còn Ghi chỉ số và Sự cố cùng Địa chỉ API, Đăng xuất. App ẩn menu, còn backend vẫn chặn thật: gọi doanh thu hoặc sửa biểu giá đều trả 403.
>
> Em thêm phòng P999 ở khu Bình Thạnh với giá 3 triệu, rồi mở app Client của người thuê. Tải lại Tìm phòng, Client thấy ngay phòng P999 còn trống. Đó là minh chứng liên thông giữa hai app. Phần Admin đến đây, tiếp theo là phần App Client.”

## 3. Mẹo quay (đã áp dụng)

- Quay bằng `adb shell screenrecord` trên emulator, hình sạch, không thấy tay.
- Cảnh xoay ngang quay native 2400×1080 rồi thu nhỏ vào khung dọc có viền đen, không transpose để thấy đúng `layout-land`.
- Cảnh mất mạng: bật chế độ máy bay, kéo tải lại, tắt máy bay, **chờ DNS phân giải lại** rồi mới bấm THỬ LẠI.
- Thu lời thoại bằng TTS tiếng Việt (Microsoft An – vi-VN), ghép với hình bằng ffmpeg; hai khoảng lặng chủ ý để người xem đọc kết quả (lỗi 400 và kết quả thêm phòng).
- Ảnh chụp màn hình cho báo cáo: `docs/minh-chung/` (danh sách đầy đủ trong `docs/minh-chung/README.md`).

## 4. Câu chuyển sang phần C

> “Sau khi chủ trọ thêm phòng, bạn C sẽ mở App Client để thấy phòng mới, xem hóa đơn, gửi biên lai và báo sự cố. Mời C demo.”
