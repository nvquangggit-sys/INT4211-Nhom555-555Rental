# 8. Phân công và tiến độ

## 8.1. Phân công và tỷ lệ đóng góp

| Thành viên | MSSV | Phần việc chính | Tỷ lệ |
|---|---|---|---:|
| A – Nguyễn Việt Quang | 231A290134 | Backend Node.js + PostgreSQL, triển khai Render, 88 ca kiểm thử backend (9 nhóm), mục 3–4–6, README | 34% |
| B – Trần Phước Vinh | 231A290104 | App Admin Android (Java + XML), 26 ca kiểm thử, mục 2 và mục 5 (Admin) | 33% |
| C – Nguyễn Phạm Chí Thành | 231A010308 | App Client Flutter + route API phía khách `khach.js`, 10 ca + 21 test tự động, mục 1 và mục 5 (Client) | 33% |

Ba nhánh công việc tách theo thư mục repo: `backend/` + `database/` (A), `admin-android/` (B), `client-flutter/` + `backend/src/routes/khach.js` (C). Hợp đồng API được chốt từ tuần 9 nên ba nhánh phát triển song song, chỉ ghép ở bước kiểm thử tích hợp.

## 8.2. Tiến độ theo tuần

| Tuần | A – Backend | B – App Admin | C – App Client |
|---|---|---|---|
| 8 | Tạo repo, chọn stack, tạo project Supabase và Render | Đọc đề, thống nhất API contract, dựng khung Gradle | Đọc đề, chốt JSON response, dựng khung Flutter |
| 9 | `schema.sql`, `seed.sql`, Express, JWT + bcrypt, `/health` | `ApiClient` + `ApiService`, màn hình đăng nhập | `ApiService`, 8 model, đăng nhập / đăng ký |
| 10 | CRUD khu trọ, phòng, hợp đồng, biểu giá, phân quyền | Khu trọ, phòng, hợp đồng (RecyclerView + form) | Tìm phòng, chi tiết phòng, đặt / huỷ lịch xem |
| 11 | Deploy Render, kiểm tra 401/403 | Nối API thật, sửa lỗi `GET /phong`, kiểm 401/403 | Hợp đồng, hoá đơn, chi tiết hoá đơn |
| 12 | Ghi chỉ số, chặn cuối < đầu, cảnh báo tăng vọt | Ghi chỉ số có prefill, tính tiêu thụ | Xác nhận thanh toán kèm ảnh biên lai |
| 13 | Phát hành hoá đơn hàng loạt, xác nhận thanh toán | Hoá đơn, lọc nợ > 10 ngày, xác nhận thanh toán | Sự cố, nhắc hạn, tài khoản |
| 14 | Báo cáo, `api.md`, Postman, 88 ca kiểm thử | Sự cố, lịch xem, báo cáo biểu đồ, APK release | `flutter analyze`, 21 test, APK release |
| 15 | Rà 18 mục tự kiểm, quay video, chuẩn bị Q&A | Rà 18 mục, quay video Admin | Rà 18 mục, quay video Client |

## 8.3. Đóng góp mã nguồn

Thống kê bằng `git shortlog -sne --no-merges origin/main` ngày 18/12/2026 (sau PR #8, không tính 9 commit merge của các pull request) — **103 commit tác giả** (cộng 9 commit merge = **112 commit**):

| Thành viên | Tài khoản Git | Số commit | Phạm vi |
|---|---|---:|---|
| A – Nguyễn Việt Quang | `Quang`, `nvquangggit-sys` | 40 | `backend/`, `database/`, `docs/` |
| B – Trần Phước Vinh | `Vinh`, `tranphuocvinh205-bit` | 31 | `admin-android/` |
| C – Nguyễn Phạm Chí Thành | `ChiThanh`, `nguyenphamchithanh2005-pixel`, `Nguyen Pham Chi Thanh` | 32 | `client-flutter/`, `khach.js` |

Mỗi thành viên commit theo từng màn hình hoặc từng nhóm endpoint, không gộp một commit lớn, để lịch sử phản ánh đúng tiến độ.

## 8.4. Việc còn lại trước khi nộp

- Đã chụp ảnh minh chứng trên emulator cho hai bộ ca kiểm thử: 17 ảnh Admin + 14 ảnh Client trong `docs/minh-chung/` (bổ sung `12b-bao-cao-cong-no.png` và thay `02-dang-nhap.png` bằng ảnh đăng nhập thật ngày 18/12/2026).
- Đã quay 2 video demo: `admin-demo.mp4` (2:25) và `client-demo.mp4` (5:41), đều có thuyết minh tiếng Việt.
- Đã thay khóa ký Admin sau sự cố lộ khóa cũ (purge lịch sử Git, tạo khóa mới), ký lại APK ngày 17/12/2026 và build lại ngày 18/12/2026 sau khi bỏ 2 dependency `lifecycle-viewmodel`/`lifecycle-livedata` không dùng (6.068.453 bytes).
- Đã rà lại bảng tự kiểm 18 mục và bảng phân công ngày 17–18/12/2026 (mục 18 – gọi thử API ngay trước giờ demo).

# 9. Tự đánh giá

## 9.1. Kết quả đạt được

- Hệ thống chạy thật trên Internet: API tại `https://rental-nhom555-api.onrender.com`, CSDL PostgreSQL trên Supabase, hai app Android cài được từ APK release.
- Nghiệp vụ trọn vòng: khu trọ → phòng → hợp đồng → ghi chỉ số → phát hành hoá đơn → thanh toán → báo cáo; phía khách có tìm phòng, đặt lịch, xem hoá đơn, gửi biên lai, báo sự cố.
- 88 ca kiểm thử backend, 36 ca kiểm thử thủ công trên app (26 Admin + 10 Client), 21 test tự động Flutter; CI chạy `flutter analyze` + `flutter test` mỗi lần push.
- Tài liệu đầy đủ: `README.md`, `backend/api.md` (19 mục), hướng dẫn build APK, kịch bản video, bộ câu hỏi bảo vệ.
- Phân quyền hai vai trò được kiểm ở cả UI lẫn backend: `QUAN_LY` bị `403` ở `PATCH /bieu-gia/:id` và `GET /bao-cao/doanh-thu`.

## 9.2. Điểm làm tốt

- **Tính toàn vẹn dữ liệu**: các thao tác nhiều bảng đều nằm trong transaction; ràng buộc `UNIQUE` và `CHECK` chặn dữ liệu sai ở tầng CSDL chứ không chỉ ở giao diện.
- **Kiểm thử tự động**: 88 ca backend chạy trên PostgreSQL nhúng (PGlite) nên không phụ thuộc mạng; 21 test Flutter chạy trong CI.
- **Xử lý lỗi nhất quán**: backend trả một dạng lỗi duy nhất, app hiển thị đúng thông điệp tiếng Việt và có nút thử lại.
- **Tài liệu đối chiếu**: mỗi route đều truy được về file xử lý, mỗi màn hình đều truy được về endpoint.

## 9.3. Hạn chế

- Chưa có thanh toán trực tuyến thật; xác nhận chuyển khoản vẫn do chủ trọ duyệt tay.
- Chưa có thông báo đẩy (push notification); nhắc hạn chỉ hiển thị khi mở app.
- Ảnh và video minh chứng quay trên emulator (nhóm không có điện thoại thật), chưa thử trên nhiều dòng máy và phiên bản Android khác nhau.
- Báo cáo gộp của nhóm dài hơn quy định nên phải tách thành bản chính và phụ lục.
- Chưa có phân trang ở các danh sách lớn; dữ liệu mẫu 60 phòng vẫn tải một lần.

## 9.4. Hướng phát triển

- Tích hợp cổng thanh toán (VNPay/MoMo) và đối soát tự động.
- Thêm Firebase Cloud Messaging để nhắc hạn và thông báo hoá đơn mới.
- Xuất hoá đơn PDF và gửi email cho người thuê.
- Bổ sung phân trang, tìm kiếm nâng cao và nhật ký thao tác (audit log).

## 9.5. Tự chấm điểm

| Thành viên | Điểm tự chấm | Căn cứ |
|---|---:|---|
| A – Nguyễn Việt Quang | 9,0 | Backend, CSDL, triển khai và kiểm thử hoàn chỉnh; tài liệu API đầy đủ |
| B – Trần Phước Vinh | 8,8 | Đủ 12 màn hình, 26 ca kiểm thử, 17 ảnh + video 2:25 (emulator Pixel 6 – API 34) |
| C – Nguyễn Phạm Chí Thành | 8,6 | Đủ 18 màn hình, 21 test, 10 ca thủ công, route khách, 14 ảnh và video 5:41 (emulator Small Phone – API 37) |
