# 1. Giới thiệu đề tài

> **Ghi ch? m?c A15 (18/12/2026):** T?i li?u n?y ph?n ?nh m?c A15; s? li?u ???c gi? nguy?n l?m l?ch s?. Tr?ng th?i sau ??t c?i ti?n xem [`../bao-cao-cai-tien-toan-dien.md`](../bao-cao-cai-tien-toan-dien.md) v? slide b?o v? [`../slide-bao-ve-555Rental.pptx`](../slide-bao-ve-555Rental.pptx) / [`.pdf`](../slide-bao-ve-555Rental.pdf).
> Đồ án cuối kỳ **INT4211 – Lập trình trên các thiết bị di động**, đề 12: **Hệ thống quản lý nhà trọ – phòng cho thuê**.
> Nhóm 555. Tài liệu này là phần giới thiệu chung; các mục 6 (giao diện Client), 10 (kiểm thử Client) do thành viên **Nguyễn Phạm Chí Thành** thực hiện.

## 1.1. Bối cảnh

Các khu nhà trọ, phòng cho thuê tại Việt Nam phần lớn vẫn quản lý bằng sổ sách hoặc file Excel:

- Chủ trọ ghi chỉ số điện – nước, tính tiền, nhắc nợ thủ công nên dễ nhầm lẫn và mất thời gian.
- Người thuê không biết chính xác tháng này mình dùng bao nhiêu kWh, bao nhiêu m³ nước, đã đóng bao nhiêu, còn nợ bao nhiêu.
- Lịch xem phòng, hợp đồng, sự cố (hỏng điện, rò nước, mất khóa…) thường trao đổi qua Zalo/điện thoại, không có nơi lưu trữ tập trung.
- Khi cần đối chiếu (ví dụ chủ trọ báo thiếu tiền), cả hai bên không có dữ liệu chung để kiểm tra.

Một hệ thống di động gồm **app cho chủ trọ**, **app cho người thuê** và **một backend dùng chung** giải quyết trực tiếp các vấn đề trên: dữ liệu nhập một lần, cả hai phía cùng thấy, có lịch sử và trạng thái rõ ràng.

## 1.2. Mục tiêu

| Mục tiêu | Cách thực hiện |
|---|---|
| Số hóa nghiệp vụ quản lý nhà trọ | CSDL PostgreSQL 11 bảng: khu trọ, phòng, hợp đồng, biểu giá, chỉ số điện nước, hóa đơn, chi tiết hóa đơn, thanh toán, sự cố, lịch xem phòng, người dùng |
| Chủ trọ/quản lý thao tác trên điện thoại | App **555Rental Admin** (Android, Java + XML + Retrofit) |
| Người thuê tự tra cứu, thanh toán, báo sự cố | App **555Rental Khách** (Flutter) – phần của thành viên C |
| Dùng chung một nguồn dữ liệu | Backend REST API Node.js + Express + JWT, deploy Render, CSDL Supabase |
| Có kiểm thử và minh chứng | 36 ca kiểm thử app (26 Admin + 10 Client) + 21 test tự động, APK release đã ký, ảnh và video minh chứng quay trên emulator |

## 1.3. Phạm vi

### Trong phạm vi

- **App Client (Flutter)** dành cho người thuê: tìm phòng trống, đặt/hủy lịch xem, xem hợp đồng, hóa đơn, gửi xác nhận thanh toán kèm ảnh biên lai, báo sự cố kèm ảnh, nhận nhắc hạn, quản lý tài khoản.
- **Route API phía khách** (`backend/src/routes/khach.js`): các endpoint chỉ người thuê dùng, có phân quyền và mã lỗi 400/401/403/404/409.
- Tài liệu: báo cáo mục 1, 6, 10 (phần Client), kịch bản video, câu hỏi bảo vệ, hướng dẫn build APK.

### Ngoài phạm vi

- Thanh toán trực tuyến qua cổng (VNPay, Momo): đồ án chỉ ghi nhận **xác nhận chuyển khoản thủ công** kèm biên lai, chủ trọ kiểm tra và xác nhận bên App Admin.
- Chat trực tiếp giữa chủ trọ và người thuê.
- Ứng dụng iOS: đồ án chỉ phát hành APK Android (không tạo thư mục `ios/`).

## 1.4. Tác nhân và quyền hạn

| Tác nhân | Vai trò trong hệ thống | Quyền chính |
|---|---|---|
| Chủ trọ | `CHU_TRO` | Toàn quyền: khu trọ, phòng, hợp đồng, biểu giá, chỉ số, hóa đơn, xác nhận thanh toán, sự cố, lịch xem, báo cáo |
| Quản lý khu trọ | `QUAN_LY` | Ghi chỉ số điện nước, xử lý sự cố; không sửa biểu giá, không xem báo cáo doanh thu |
| Người thuê | `NGUOI_THUE` | Dùng App Client: tìm phòng, đặt lịch, xem hợp đồng/hóa đơn, gửi biên lai, báo sự cố, xem nhắc hạn |

## 1.5. Kiến trúc tổng thể

```
┌──────────────────────────┐        ┌──────────────────────────┐
│  555Rental Admin         │        │  555Rental Khách         │
│  Android (Java + XML)    │        │  Flutter (Dart)          │
│  Retrofit + Gson         │        │  http + shared_preferences│
└────────────┬─────────────┘        └────────────┬─────────────┘
             │  HTTPS / JSON + JWT               │
             └───────────────┬───────────────────┘
                             ▼
              ┌──────────────────────────────┐
              │  Backend REST API            │
              │  Node.js + Express + pg      │
              │  JWT, bcrypt, multer         │
              │  https://rental-nhom555-     │
              │  api.onrender.com            │
              └──────────────┬───────────────┘
                             │ SQL
                             ▼
              ┌──────────────────────────────┐
              │  PostgreSQL (Supabase)       │
              │  + Supabase Storage (ảnh)    │
              └──────────────────────────────┘
```

- **Một backend, hai app**: cùng contract JSON, cùng tài khoản, cùng dữ liệu. Chủ trọ phát hành hóa đơn bên Admin thì vài giây sau người thuê thấy trên Client.
- **Xác thực**: đăng nhập trả JWT (hạn 7 ngày). App Client lưu token trong `shared_preferences`, gắn `Authorization: Bearer <token>` vào mọi request cần đăng nhập; gặp `401` thì xóa phiên và đưa về màn đăng nhập.
- **Ảnh**: biên lai chuyển khoản và ảnh sự cố được app gửi dạng `multipart/form-data`; backend đẩy lên Supabase Storage và lưu URL public vào CSDL.

## 1.6. Công nghệ sử dụng (phần Client)

| Thành phần | Công nghệ / phiên bản | Vai trò |
|---|---|---|
| Ngôn ngữ / framework | Flutter 3.35+ (máy build: 3.47.3), Dart 3 | Xây dựng UI đa nền tảng, phát hành Android |
| Gọi API | package `http` | GET/POST/PATCH/DELETE + multipart |
| Lưu phiên | `shared_preferences` | Token JWT, họ tên, email, vai trò, địa chỉ API |
| Chọn ảnh | `image_picker` | Chọn ảnh biên lai và ảnh sự cố từ thư viện |
| Định dạng | `intl` + `flutter_localizations` | Định dạng tiền VND, ngày `dd/MM/yyyy`, DatePicker/TimePicker tiếng Việt |
| Kiểm thử | `flutter_test` | 21 test: định dạng, model, widget form |
| Build | Gradle + Android SDK 36, JDK 17 | APK release ký bằng keystore riêng |
| Backend (dùng chung) | Node.js 20, Express 4, `pg`, `jsonwebtoken`, `bcryptjs`, `multer` | REST API, xác thực, upload ảnh |
| CSDL | PostgreSQL (Supabase) | 11 bảng, khóa ngoại, ràng buộc |

## 1.7. Chức năng chính của App Client

1. **Đăng nhập / đăng ký** người thuê, lưu phiên, tự đăng xuất khi token hết hạn.
2. **Tìm phòng trống** theo khu vực, khoảng giá, diện tích; xem chi tiết phòng, bảng giá điện – nước – rác – gửi xe, tiện ích, liên hệ chủ trọ.
3. **Đặt lịch xem phòng** (chọn ngày, giờ); **hủy lịch** kèm hộp thoại xác nhận và nút **Hoàn tác**.
4. **Hợp đồng thuê của tôi**, cảnh báo khi còn **≤ 30 ngày**.
5. **Hóa đơn hằng tháng**: chi tiết từng khoản, chỉ số điện/nước đầu – cuối, số tiêu thụ, lịch sử thanh toán của hóa đơn.
6. **Gửi xác nhận thanh toán**: nhập số tiền, chọn chuyển khoản/tiền mặt, đính kèm ảnh biên lai; chống gửi trùng.
7. **Lịch sử thanh toán** và trạng thái chờ/đã xác nhận.
8. **Báo sự cố** kèm ảnh, theo dõi tiến trình: Đã gửi → Đang xử lý → Hoàn tất.
9. **Nhắc hạn**: hóa đơn đến hạn/quá hạn, hợp đồng sắp hết hạn; badge số việc trên AppBar.
10. **Tài khoản**: hồ sơ, đổi địa chỉ API (để demo backend local), đăng xuất.

## 1.8. Kết quả đạt được

| Hạng mục | Kết quả |
|---|---|
| Mã nguồn Client | `client-flutter/` – 18 màn hình, 8 model dữ liệu, tầng API dùng chung |
| Chất lượng mã | `flutter analyze` → **No issues found!** |
| Kiểm thử tự động | `flutter test` → **21 test pass** |
| APK release | [`client-flutter/releases/555Rental-Khach-v1.0.0.apk`](../../client-flutter/releases/555Rental-Khach-v1.0.0.apk) – đã ký, cài và chạy trên emulator Android 17 (API 37) |
| Route API khách | `backend/src/routes/khach.js` – 13 endpoint (gồm upload ảnh), đủ mã lỗi 400/401/403/404/409 |
| API chạy thật | <https://rental-nhom555-api.onrender.com> (health check `{"ok":true,"db":"ok"}`) |
| Tài khoản demo | `nguoithue01@555rental.vn` / `123456` |
| Tài liệu | Mục 1, 6, 10 (Client), kịch bản video, Q&A, hướng dẫn build |

## 1.9. Bố cục báo cáo phần Client

| Nội dung | Tài liệu |
|---|---|
| Giới thiệu | `docs/bao-cao-muc-1-gioi-thieu.md` |
| Giao diện Client | `docs/bao-cao-muc-5-giao-dien-client.md` |
| Kiểm thử Client | `docs/bao-cao-muc-7-kiem-thu-client.md` |
| Video demo | `docs/kich-ban-video-client.md` |
| Câu hỏi bảo vệ | `docs/cau-hoi-bao-ve-client.md` |
| Build APK | `docs/huong-dan-build-apk-client.md` |
| README Client | `client-flutter/README.md` |
| README Backend | `backend/README.md` |

# 2. Phân tích yêu cầu

> Đề 12: *Hệ thống quản lý nhà trọ – phòng cho thuê*. Nhóm 555.
> Phạm vi tài liệu: phần phân tích dùng chung cho cả 3 thành phần (Backend, App Admin, App Client); các quyết định nghiệp vụ đều đặt ở backend.

## 2.1. Bối cảnh và vấn đề tồn tại

Phần lớn nhà trọ quy mô vừa (3–10 khu, 20–80 phòng) vẫn quản lý bằng sổ giấy và bảng tính:

| Hoạt động | Cách làm hiện tại | Vấn đề |
|---|---|---|
| Ghi chỉ số điện, nước | Ghi vào sổ, chụp ảnh đồng hồ rời rạc | Thất lạc số liệu, không đối chiếu được với tháng trước |
| Tính tiền hàng tháng | Bấm máy tính theo biểu giá từng khu | Sai số, mất thời gian khi phát hành cho 45 hợp đồng |
| Theo dõi công nợ | Ghi tay “đã đóng / chưa đóng” | Không biết phòng nào quá hạn 10 ngày, dễ bỏ sót |
| Hợp đồng | Bản giấy lưu trong tủ | Người thuê không có bản sao, khó kiểm tra ngày hết hạn |
| Sự cố | Gọi điện / nhắn tin | Không có trạng thái xử lý, dễ quên |
| Báo cáo | Tự cộng sổ cuối tháng | Không có số liệu theo thời gian thực |

Ba vấn đề nghiệp vụ cần giải quyết:

1. **Một nguồn dữ liệu duy nhất**: chủ trọ, quản lý và người thuê cùng nhìn một cơ sở dữ liệu, không phải đồng bộ tay.
2. **Tính tiền có kiểm soát**: tiền điện/nước tính từ chênh lệch chỉ số và biểu giá của khu; chặn chỉ số cuối nhỏ hơn chỉ số đầu; cảnh báo khi tiêu thụ tăng bất thường.
3. **Phát hành hóa đơn hàng loạt**: một lần gọi tạo hóa đơn cho toàn bộ hợp đồng đang hiệu lực của một khu, trong một transaction, bỏ qua phòng đã có hóa đơn và báo danh sách phòng thiếu chỉ số.

## 2.2. Phạm vi hệ thống

### Trong phạm vi

- Quản lý khu trọ, phòng, biểu giá điện/nước/phí rác/gửi xe theo từng khu.
- Quản lý hợp đồng thuê: tạo, gia hạn, kết thúc; cập nhật trạng thái phòng tương ứng.
- Ghi chỉ số điện nước theo tháng, chặn dữ liệu sai, cảnh báo tiêu thụ bất thường.
- Phát hành hóa đơn tháng cho cả khu; xem chi tiết từng khoản; theo dõi công nợ và lọc phòng nợ quá 10 ngày.
- Người thuê gửi xác nhận chuyển khoản kèm ảnh biên lai; chủ trọ xác nhận đã thu.
- Báo sự cố kèm ảnh; quản lý đổi trạng thái xử lý.
- Đặt lịch xem phòng; chủ trọ xác nhận hoặc từ chối.
- Báo cáo: doanh thu theo khu/tháng, tỷ lệ lấp đầy, công nợ, tiêu thụ bất thường, tổng quan.
- Phân quyền 2 vai trò quản trị: `CHU_TRO` và `QUAN_LY`.

### Ngoài phạm vi (không làm)

- Thanh toán trực tuyến qua cổng (VNPay, Momo). Hệ thống chỉ ghi nhận xác nhận chuyển khoản thủ công.
- Hóa đơn điện tử có mã số thuế, chữ ký số.
- Ứng dụng cho nhân viên bảo trì, chấm công, quản lý tài sản.
- Đồng bộ đa chi nhánh hoặc nhiều chủ trọ khác nhau trên cùng một tài khoản.
- Chat trực tiếp giữa người thuê và chủ trọ.

## 2.3. Tác nhân

| Tác nhân | Mô tả | Quyền chính |
|---|---|---|
| **Chủ trọ** (`CHU_TRO`) | Người sở hữu khu trọ, dùng App Admin | Toàn quyền: khu trọ, phòng, hợp đồng, biểu giá, chỉ số, hóa đơn, thanh toán, sự cố, lịch xem, báo cáo |
| **Quản lý khu trọ** (`QUAN_LY`) | Nhân viên vận hành được chủ trọ cấp tài khoản | Ghi chỉ số điện nước, phát hành hóa đơn tháng, xử lý sự cố; **không** xem doanh thu, **không** sửa biểu giá, **không** duyệt lịch xem |
| **Người thuê** (`NGUOI_THUE`) | Người đang có hợp đồng, dùng App Client | Xem hợp đồng, hóa đơn, lịch sử thanh toán; gửi biên lai; báo sự cố; nhận nhắc hạn |
| **Khách xem phòng** | Người chưa có hợp đồng, dùng App Client | Tìm phòng trống, xem chi tiết, đặt lịch xem |

## 2.4. Danh sách use case

### App Admin (Android)

| Mã | Use case | Tác nhân | Màn hình |
|---|---|---|---|
| UC01 | Đăng nhập và lưu phiên | Chủ trọ, Quản lý, Người thuê | Đăng nhập |
| UC02 | Xem tổng quan hệ thống | Chủ trọ | Tổng quan |
| UC03 | Quản lý khu trọ và biểu giá | Chủ trọ | Khu trọ |
| UC04 | Quản lý phòng | Chủ trọ | Phòng |
| UC05 | Quản lý hợp đồng | Chủ trọ | Hợp đồng |
| UC06 | Ghi chỉ số điện nước | Chủ trọ, Quản lý | Ghi chỉ số |
| UC07 | Phát hành hóa đơn tháng | Chủ trọ, Quản lý | Hóa đơn |
| UC08 | Theo dõi hóa đơn, công nợ | Chủ trọ | Hóa đơn, Chi tiết hóa đơn |
| UC09 | Xác nhận thanh toán | Chủ trọ | Thanh toán |
| UC10 | Xử lý sự cố | Chủ trọ, Quản lý | Sự cố |
| UC11 | Duyệt lịch xem phòng | Chủ trọ | Lịch xem |
| UC12 | Xem báo cáo và biểu đồ | Chủ trọ | Báo cáo |

### App Client (Flutter)

| Mã | Use case | Tác nhân |
|---|---|---|
| UC13 | Tìm phòng trống theo bộ lọc | Khách xem phòng |
| UC14 | Đặt lịch xem phòng | Khách xem phòng |
| UC15 | Xem hợp đồng của tôi | Người thuê |
| UC16 | Xem hóa đơn và lịch sử thanh toán | Người thuê |
| UC17 | Gửi xác nhận chuyển khoản kèm biên lai | Người thuê |
| UC18 | Báo sự cố kèm ảnh | Người thuê |
| UC19 | Nhận nhắc hạn đóng tiền / hợp đồng sắp hết | Người thuê |

## 2.5. Sơ đồ use case tổng quát


![Sơ đồ use case tổng quát](hinh/so-do-use-case.png){width=47%}


> Ghi chú: `QUAN_LY` không có đường liên kết tới UC02–UC05, UC08, UC09, UC11, UC12. Việc ẩn menu chỉ là lớp giao diện; backend trả `403` nếu gọi trực tiếp API doanh thu, sửa biểu giá hoặc duyệt lịch xem.

## 2.6. Mô tả chi tiết 6 use case trọng yếu

### UC06 – Ghi chỉ số điện nước

| Thành phần | Nội dung |
|---|---|
| **Tác nhân** | Chủ trọ, Quản lý khu trọ |
| **Tiền điều kiện** | Đã đăng nhập; phòng có hợp đồng đang hiệu lực; tháng chưa được ghi chỉ số |
| **Luồng chính** | 1. Người dùng chọn khu và tháng, app tải lịch sử chỉ số của khu.<br>2. Bấm nút “Ghi chỉ số”, app mở hộp thoại chọn phòng và nhập tháng + chỉ số điện/nước đầu – cuối.<br>3. App tự lấy chỉ số đầu kỳ từ bản ghi có tháng lớn nhất nhưng nhỏ hơn tháng đang ghi; đổi phòng hoặc đổi tháng thì lấy lại.<br>4. App hiển thị tiêu thụ dự kiến = cuối − đầu ngay khi nhập.<br>5. Người dùng bấm Lưu; app gửi `POST /chi-so-dien-nuoc`.<br>6. Backend kiểm tra, ghi nhận và trả kết quả; app đóng hộp thoại, tải lại danh sách và hiển thị kết quả. |
| **Luồng thay thế** | 3a. Chỉ số cuối nhỏ hơn chỉ số đầu → backend trả `400` kèm `chi_tiet.truong`; app `setError` đúng ô nhập.<br>3b. Tháng đã có chỉ số → `409`; app hiển thị nguyên văn thông báo của backend.<br>3c. Tiêu thụ điện cao hơn 50% trung bình 3 tháng trước → backend trả `canh_bao`; sau khi lưu app hiện hộp thoại cảnh báo để chủ trọ đối chiếu lại chỉ số. |
| **Hậu điều kiện** | Bản ghi `chi_so_dien_nuoc` được tạo; `ghi_boi` = id người gọi; dữ liệu sẵn sàng cho phát hành hóa đơn. |

### UC07 – Phát hành hóa đơn tháng cho cả khu

| Thành phần | Nội dung |
|---|---|
| **Tác nhân** | Chủ trọ, Quản lý |
| **Tiền điều kiện** | Đã đăng nhập vai trò `CHU_TRO` hoặc `QUAN_LY`; khu có biểu giá; tháng có chỉ số của phần lớn phòng |
| **Luồng chính** | 1. Người dùng chọn khu và tháng.<br>2. Bấm “Phát hành hóa đơn”, app khóa nút để tránh bấm hai lần.<br>3. App gọi `POST /hoa-don/phat-hanh?thang=YYYY-MM&khuTro=ID`.<br>4. Backend mở transaction, lấy biểu giá khu, tính tiền phòng + điện + nước + rác + gửi xe cho từng hợp đồng đang hiệu lực.<br>5. Tạo `hoa_don` và `chi_tiet_hoa_don`; đặt hạn thanh toán.<br>6. Trả về số hóa đơn đã tạo, danh sách bỏ qua, phòng thiếu chỉ số, cảnh báo bất thường.<br>7. App hiển thị kết quả trong dialog. |
| **Luồng thay thế** | 4a. Phòng đã có hóa đơn tháng đó → bỏ qua, không lỗi.<br>4b. Phòng chưa có chỉ số → không tạo, đưa vào `thieu_chi_so`.<br>4c. Lỗi bất kỳ giữa chừng → `ROLLBACK` toàn bộ, trả `500`. |
| **Hậu điều kiện** | Hóa đơn và chi tiết được tạo nguyên tử (all-or-nothing); không có hóa đơn rác. |

### UC09 – Xác nhận thanh toán

| Thành phần | Nội dung |
|---|---|
| **Tác nhân** | Chủ trọ |
| **Tiền điều kiện** | Có giao dịch `thanh_toan` ở trạng thái chờ xác nhận (`xac_nhan_boi IS NULL`) |
| **Luồng chính** | 1. Chủ trọ mở màn Thanh toán, xem danh sách giao dịch chờ.<br>2. Bấm “Xem biên lai” để đối chiếu ảnh người thuê gửi.<br>3. Bấm “Xác nhận đã thu”, dialog xác nhận hiện ra.<br>4. App gọi `PATCH /thanh-toan/:id/xac-nhan`.<br>5. Backend dùng transaction cộng `da_thu`, cập nhật trạng thái hóa đơn (`MOT_PHAN` / `DA_THU`) và ghi người xác nhận.<br>6. App tải lại danh sách và hiển thị Snackbar. |
| **Luồng thay thế** | 3a. Người dùng hủy dialog → không gọi API.<br>4a. Giao dịch đã được xác nhận trước đó → `409`.<br>4b. Token hết hạn → `401`, app tự đăng xuất. |
| **Hậu điều kiện** | Hóa đơn phản ánh đúng số đã thu và còn nợ; lịch sử thanh toán có người xác nhận. |

### UC14 – Đặt lịch xem phòng

| Thành phần | Nội dung |
|---|---|
| **Tác nhân** | Khách xem phòng |
| **Tiền điều kiện** | Phòng đang `TRONG`; thời gian hẹn ở tương lai |
| **Luồng chính** | 1. Khách mở chi tiết phòng.<br>2. Chọn ngày, giờ bằng date/time picker.<br>3. Gửi `POST /lich-xem-phong`.<br>4. Backend kiểm tra phòng còn trống, thời gian hợp lệ, không trùng lịch cùng phòng.<br>5. Tạo lịch trạng thái `CHO_XAC_NHAN`; trả kết quả.<br>6. App quay về màn trước và hiện Snackbar. |
| **Luồng thay thế** | 2a. Chọn thời gian trong quá khứ → `400`.<br>4a. Phòng đã có người đặt cùng khung giờ → `409`.<br>4b. Phòng không còn trống → `400`. |
| **Hậu điều kiện** | Lịch xem xuất hiện trong App Admin để chủ trọ duyệt (UC11). |

### UC18 – Báo sự cố kèm ảnh

| Thành phần | Nội dung |
|---|---|
| **Tác nhân** | Người thuê |
| **Tiền điều kiện** | Đã đăng nhập; có hợp đồng đang hiệu lực |
| **Luồng chính** | 1. Người thuê chọn loại sự cố, nhập mô tả, chọn ảnh.<br>2. App gửi multipart `POST /bao-su-co`.<br>3. Backend lưu ảnh lên Supabase Storage (tối đa 5 MB), lưu URL vào `bao_su_co`.<br>4. Tạo bản ghi trạng thái `MOI`.<br>5. App hiển thị sự cố trong danh sách của tôi. |
| **Luồng thay thế** | 1a. Ảnh sai định dạng hoặc quá 5 MB → `400`.<br>2a. Mất mạng → app giữ form, hiện lỗi và cho thử lại. |
| **Hậu điều kiện** | Sự cố xuất hiện trong App Admin; quản lý có thể nhận xử lý (UC10). |

### UC12 – Xem báo cáo công nợ và biểu đồ

| Thành phần | Nội dung |
|---|---|
| **Tác nhân** | Chủ trọ |
| **Tiền điều kiện** | Đã đăng nhập vai trò `CHU_TRO` |
| **Luồng chính** | 1. Người dùng mở màn Báo cáo.<br>2. App gọi song song 4 API: `/bao-cao/doanh-thu` (6 tháng gần nhất), `/bao-cao/lap-day`, `/bao-cao/cong-no`, `/bao-cao/tieu-thu-bat-thuong` (theo tháng đang chọn).<br>3. Dữ liệu được vẽ: cột doanh thu theo tháng, tròn tỷ lệ lấp đầy, bảng công nợ, danh sách tiêu thụ bất thường.<br>4. Người dùng đổi tháng ở phần tiêu thụ bất thường, app chỉ gọi lại API tương ứng. |
| **Luồng thay thế** | 2a. `QUAN_LY` gọi `/bao-cao/doanh-thu` → `403`.<br>2b. Mất mạng → hiện trạng thái lỗi kèm nút “Thử lại”, giữ dữ liệu cũ nếu đã có. |
| **Hậu điều kiện** | Không thay đổi dữ liệu; chỉ đọc. |

## 2.7. Yêu cầu phi chức năng

| Nhóm | Yêu cầu | Cách đáp ứng |
|---|---|---|
| Hiệu năng | Danh sách 60 phòng tải dưới 3 giây khi backend đã thức | Phân trang, `limit` hợp lý, RecyclerView tái sử dụng ViewHolder |
| Khả dụng | Render Free ngủ sau 15 phút | Timeout Retrofit 90 giây; thông báo “máy chủ đang khởi động” khi timeout |
| Bảo mật | Token JWT, không lưu mật khẩu | SharedPreferences chỉ lưu token + hồ sơ; mật khẩu gửi một lần qua HTTPS |
| Bảo mật | Phân quyền thật ở backend | Middleware `xacThuc` + `choPhep`; app chỉ ẩn menu |
| Toàn vẹn | Không tạo hóa đơn trùng | `UNIQUE(hop_dong_id, thang)` + kiểm tra trước khi insert |
| Toàn vẹn | Không nhận chỉ số vô lý | `CHECK(dien_cuoi >= dien_dau)`, `CHECK(nuoc_cuoi >= nuoc_dau)` |
| Trải nghiệm | Không mất dữ liệu khi xoay | `android:configChanges` giữ nguyên Activity/form/dialog; `onSaveInstanceState` dự phòng khi process death; tải lại theo id |
| Trải nghiệm | 3 trạng thái rõ ràng | `TrangThaiManHinh`: đang tải / xong / lỗi + rỗng |
| Tương thích | Máy Android 7.0 trở lên | `minSdk 24`, `targetSdk 37` |
| Ngôn ngữ | Toàn bộ giao diện tiếng Việt | `strings.xml` + định dạng `vi-VN` |

## 2.8. Ràng buộc nghiệp vụ quan trọng

1. **Tiền do backend tính**, app chỉ hiển thị. Công thức:
   `tong_tien = gia_thue + (dien_cuoi − dien_dau) × gia_dien + (nuoc_cuoi − nuoc_dau) × gia_nuoc + phi_rac + phi_gui_xe`.
2. **Chỉ số cuối không nhỏ hơn chỉ số đầu** — chặn ở cả CSDL (`CHECK`) và API (`400`).
3. **Cảnh báo tăng vọt**: tiêu thụ điện tháng này > 150% trung bình 3 tháng trước.
4. **Nợ quá 10 ngày**: `han_thanh_toan + 10 ngày < hôm nay` và hóa đơn chưa `DA_THU`.
5. **Một hóa đơn / hợp đồng / tháng** — ràng buộc `UNIQUE`.
6. **Không xóa phòng đang có hợp đồng** — backend trả `409`.
7. **`QUAN_LY` không được xem doanh thu, không sửa biểu giá** — backend trả `403`.

## 2.9. Hình minh hoạ và bảng phân quyền

*(Sơ đồ use case đã chèn ở mục 2.5.)*
*(Luồng phát hành hóa đơn mô tả ở UC07; bảng phân quyền ở mục 4.4.)*

# 3. Thiết kế cơ sở dữ liệu

## 3.1. Tổng quan

CSDL gồm **11 bảng** quan hệ, chạy trên PostgreSQL (Supabase). Toàn bộ định nghĩa
nằm trong `backend/schema.sql`; dữ liệu mẫu nằm trong `backend/seed.sql`. Hai tệp
đều chạy lại được nhiều lần: `schema.sql` dùng `DROP TABLE IF EXISTS ... CASCADE`,
`seed.sql` xóa dữ liệu cũ trước khi sinh lại.

Các nhóm bảng:

| Nhóm | Bảng |
|---|---|
| Tài khoản | `nguoi_dung` |
| Cơ sở vật chất | `khu_tro`, `phong`, `bieu_gia` |
| Hợp đồng & tiêu thụ | `hop_dong`, `chi_so_dien_nuoc` |
| Hóa đơn & thanh toán | `hoa_don`, `chi_tiet_hoa_don`, `thanh_toan` |
| Dịch vụ | `bao_su_co`, `lich_xem_phong` |

## 3.2. Sơ đồ quan hệ thực thể (ERD)


![Sơ đồ quan hệ thực thể (ERD)](hinh/so-do-erd.png){width=100%}


## 3.3. Mô tả chi tiết các bảng

| Bảng | Cột chính | Khóa ngoại | Ràng buộc quan trọng |
|---|---|---|---|
| `nguoi_dung` | `id`, `email`, `mat_khau_hash`, `ho_ten`, `sdt`, `cccd`, `vai_tro` | - | `email` UNIQUE, `cccd` UNIQUE, `vai_tro IN (CHU_TRO, QUAN_LY, NGUOI_THUE)` |
| `khu_tro` | `id`, `ten`, `dia_chi`, `phuong_xa`, `chu_tro_id`, `tien_ich` | `chu_tro_id → nguoi_dung.id` | `ON DELETE RESTRICT` |
| `phong` | `id`, `khu_tro_id`, `so_phong`, `dien_tich`, `gia_thue`, `suc_chua`, `trang_thai`, `anh_url` | `khu_tro_id → khu_tro.id` | `UNIQUE(khu_tro_id, so_phong)`, `trang_thai IN (TRONG, DA_THUE, DANG_SUA)`, `dien_tich > 0`, `gia_thue >= 0`, `suc_chua >= 1` |
| `bieu_gia` | `id`, `khu_tro_id`, `gia_dien`, `gia_nuoc`, `phi_rac`, `phi_gui_xe` | `khu_tro_id → khu_tro.id` | `khu_tro_id` UNIQUE (1-1), các đơn giá `>= 0`, `ON DELETE CASCADE` |
| `hop_dong` | `id`, `phong_id`, `nguoi_thue_id`, `bat_dau`, `ket_thuc`, `tien_coc`, `so_nguoi`, `trang_thai` | `phong_id → phong.id`, `nguoi_thue_id → nguoi_dung.id` | `ket_thuc > bat_dau`, `tien_coc >= 0`, `so_nguoi >= 1`, `trang_thai IN (HIEU_LUC, HET_HAN, DA_HUY)` |
| `chi_so_dien_nuoc` | `id`, `phong_id`, `thang`, `dien_dau`, `dien_cuoi`, `nuoc_dau`, `nuoc_cuoi`, `ghi_boi`, `ghi_luc` | `phong_id → phong.id`, `ghi_boi → nguoi_dung.id` | `UNIQUE(phong_id, thang)`, `dien_cuoi >= dien_dau`, `nuoc_cuoi >= nuoc_dau`, `thang ~ '^[0-9]{4}-(0[1-9]`\|`1[0-2])$'` |
| `hoa_don` | `id`, `hop_dong_id`, `thang`, `tong_tien`, `da_thu`, `han_thanh_toan`, `trang_thai` | `hop_dong_id → hop_dong.id` | `UNIQUE(hop_dong_id, thang)`, `tong_tien >= 0`, `0 <= da_thu <= tong_tien`, `trang_thai IN (CHUA_THU, MOT_PHAN, DA_THU, QUA_HAN)` |
| `chi_tiet_hoa_don` | `id`, `hoa_don_id`, `ten_khoan`, `so_luong`, `don_gia`, `thanh_tien` | `hoa_don_id → hoa_don.id` | các cột tiền `>= 0`, `ON DELETE CASCADE` |
| `thanh_toan` | `id`, `hoa_don_id`, `so_tien`, `hinh_thuc`, `anh_bien_lai`, `xac_nhan_boi`, `thoi_diem` | `hoa_don_id → hoa_don.id`, `xac_nhan_boi → nguoi_dung.id` | `so_tien > 0`, `hinh_thuc IN (TIEN_MAT, CHUYEN_KHOAN)`, `xac_nhan_boi` NULL = chờ xác nhận |
| `bao_su_co` | `id`, `phong_id`, `nguoi_bao_id`, `loai`, `mo_ta`, `anh_url`, `trang_thai`, `xu_ly_luc` | `phong_id → phong.id`, `nguoi_bao_id → nguoi_dung.id` | `trang_thai IN (MOI, DANG_XU_LY, DA_XU_LY)` |
| `lich_xem_phong` | `id`, `phong_id`, `khach_id`, `thoi_gian`, `trang_thai` | `phong_id → phong.id`, `khach_id → nguoi_dung.id` | `trang_thai IN (CHO_XAC_NHAN, DA_XAC_NHAN, TU_CHOI)`, `ON DELETE CASCADE` |

## 3.4. Chỉ mục (index)

| Index | Mục đích |
|---|---|
| `idx_khu_tro_chu_tro` | Lọc khu theo chủ trọ |
| `idx_phong_khu_tro`, `idx_phong_trang_thai` | Danh sách phòng theo khu / trạng thái |
| `idx_hop_dong_phong`, `idx_hop_dong_nguoi_thue`, `idx_hop_dong_trang_thai` | Tra hợp đồng hiện hành, hợp đồng của tôi |
| `idx_chi_so_thang` | Báo cáo tiêu thụ theo tháng |
| `idx_hoa_don_thang`, `idx_hoa_don_trang_thai`, `idx_hoa_don_han` | Lọc hóa đơn, công nợ, quá hạn |
| `idx_chi_tiet_hoa_don` | Lấy chi tiết hóa đơn |
| `idx_thanh_toan_hoa_don` | Lịch sử thanh toán |
| `idx_bao_su_co_phong`, `idx_bao_su_co_trang_thai` | Danh sách sự cố |
| `idx_lich_xem_phong_phong`, `idx_lich_xem_phong_trang_thai` | Lịch xem theo phòng / trạng thái |

## 3.5. Quyết định thiết kế và lý do

1. **Tiền lưu `INTEGER` (đồng), không dùng `FLOAT`.** Tránh sai số khi cộng tiền
   điện, nước, rác, gửi xe. Các phép chia (ví dụ `MOT_PHAN`) được xử lý ở backend.
2. **`thang` lưu `CHAR(7)` dạng `YYYY-MM`.** So sánh chuỗi trực tiếp cho đúng thứ
   tự thời gian, dễ hiển thị, có CHECK định dạng.
3. **`UNIQUE(phong_id, thang)` cho chỉ số** và **`UNIQUE(hop_dong_id, thang)` cho
   hóa đơn** là chốt chặn cuối cùng ở CSDL, kể cả khi hai request đến đồng thời.
   Backend vẫn kiểm tra trước để trả `409` thân thiện.
4. **`CHECK(dien_cuoi >= dien_dau)`** bảo vệ công tơ chạy lùi ở tầng CSDL, không
   chỉ dựa vào validate của app.
5. **`0 <= da_thu <= tong_tien`** chặn cộng tiền vượt hóa đơn.
6. **`ON DELETE RESTRICT`** ở các bảng nghiệp vụ (khu, phòng, hợp đồng, hóa đơn)
   để không xóa nhầm dữ liệu đang được tham chiếu. Chỉ `chi_tiet_hoa_don`,
   `bieu_gia`, `lich_xem_phong` dùng `CASCADE` vì là dữ liệu phụ thuộc.
7. **Một bảng `nguoi_dung` cho cả 3 vai trò.** Tránh trùng lặp cột đăng nhập;
   `vai_tro` quyết định quyền. Đăng ký mới mặc định `NGUOI_THUE`.
8. **`bieu_gia` tách riêng khỏi `khu_tro`.** Mỗi khu có một bảng giá; giá được
   chốt tại thời điểm phát hành hóa đơn, hóa đơn cũ không bị đổi khi sửa giá.

## 3.6. Dữ liệu mẫu

`seed.sql` sinh dữ liệu theo `CURRENT_DATE` nên tháng demo luôn là tháng hiện tại.

| Bảng | Số lượng | Ghi chú |
|---|---:|---|
| `nguoi_dung` | 47 | 1 chủ trọ, 1 quản lý, 45 người thuê; mật khẩu `123456` |
| `khu_tro` | 3 | Bình Thạnh, Thủ Đức, Gò Vấp |
| `phong` | 60 | 20 phòng/khu; 15 đã thuê, 3 trống, 2 đang sửa mỗi khu |
| `bieu_gia` | 3 | Mỗi khu một biểu giá |
| `hop_dong` | 45 | Mỗi phòng đã thuê một hợp đồng hiệu lực |
| `chi_so_dien_nuoc` | 315 | 45 phòng × 7 tháng (1 tháng gốc + 6 tháng tính tiền) |
| `hoa_don` | 270 | 45 hợp đồng × 6 tháng |
| `chi_tiet_hoa_don` | 1350 | 5 khoản/hóa đơn |
| `thanh_toan` | 234 | Nhiều trạng thái, có giao dịch chờ xác nhận |
| `bao_su_co` | 10 | Đủ 3 trạng thái |
| `lich_xem_phong` | 9 | Đủ 3 trạng thái |

Các tình huống được cài sẵn để demo:

- 9 phòng trống cho app Client tìm và đặt lịch.
- 5 phòng có tháng gần nhất tiêu thụ điện gấp 3 lần bình thường.
- Nhiều hóa đơn quá hạn hơn 10 ngày, có `QUA_HAN`.
- Hóa đơn tháng gần nhất có đủ `CHUA_THU`, `MOT_PHAN`, `DA_THU`.

# 4. Thiết kế API

## 4.1. Nguyên tắc

- REST, đúng động từ: `GET` đọc, `POST` tạo, `PATCH` sửa một phần, `DELETE` xóa.
- Tên trường `snake_case`, thống nhất với CSDL.
- Mọi quyết định nghiệp vụ nằm ở backend: tính tiền, kiểm tra trạng thái, phân quyền.
- Xác thực bằng JWT; mật khẩu băm bcrypt; không trả `mat_khau_hash`.
- SQL luôn dùng tham số `$1, $2`; không nối chuỗi.
- Lỗi trả JSON `{ "loi": "..." }`, có `chi_tiet` khi cần chỉ rõ trường sai.

## 4.2. Luồng xác thực

```text
POST /auth/dang-nhap
        │
        ▼
  bcrypt.compare(matKhau, mat_khau_hash)
        │ đúng
        ▼
  jwt.sign({ id, vaiTro, hoTen, email }, JWT_SECRET, 7d)
        │
        ▼
  App lưu token, gửi header Authorization: Bearer <token>
        │
        ▼
  xacThuc (sai/thiếu → 401) → choPhep(...vaiTro) (sai vai trò → 403)
```

## 4.3. Danh sách endpoint

Ký hiệu quyền: **P** = public, **T** = `NGUOI_THUE`, **Q** = `CHU_TRO` + `QUAN_LY`,
**C** = chỉ `CHU_TRO`, **A** = mọi vai trò đã đăng nhập.

| # | Method | Đường dẫn | Quyền | File |
|---|---|---|---|---|
| 1 | GET | `/health` | P | `index.js` |
| 2 | GET | `/` | P | `index.js` |
| 3 | POST | `/auth/dang-ky` | P | `auth.js` |
| 4 | POST | `/auth/dang-nhap` | P | `auth.js` |
| 5 | GET | `/auth/toi` | A | `auth.js` |
| 6 | GET | `/phong` | P | `khach.js` |
| 7 | GET | `/phong/:id` | P | `khach.js` |
| 8 | POST | `/lich-xem-phong` | T | `khach.js` |
| 9 | GET | `/lich-xem-phong/cua-toi` | T | `khach.js` |
| 10 | DELETE | `/lich-xem-phong/:id` | T | `khach.js` |
| 11 | GET | `/hop-dong/cua-toi` | T | `khach.js` |
| 12 | GET | `/hoa-don/cua-toi` | T | `khach.js` |
| 13 | GET | `/thanh-toan/cua-toi` | T | `khach.js` |
| 14 | POST | `/thanh-toan` | T | `khach.js` |
| 15 | POST | `/bao-su-co` | T | `khach.js` |
| 16 | GET | `/bao-su-co/cua-toi` | T | `khach.js` |
| 17 | GET | `/nhac-han` | T | `khach.js` |
| 18 | POST | `/upload/anh` | A | `khach.js` |
| 19 | GET | `/khu-tro` | Q | `chu_tro.js` |
| 20 | GET | `/khu-tro/:id` | Q | `chu_tro.js` |
| 21 | POST | `/khu-tro` | C | `chu_tro.js` |
| 22 | PATCH | `/khu-tro/:id` | C | `chu_tro.js` |
| 23 | DELETE | `/khu-tro/:id` | C | `chu_tro.js` |
| 24 | POST | `/phong` | C | `chu_tro.js` |
| 25 | PATCH | `/phong/:id` | C | `chu_tro.js` |
| 26 | DELETE | `/phong/:id` | C | `chu_tro.js` |
| 27 | GET | `/hop-dong` | Q | `chu_tro.js` |
| 28 | GET | `/hop-dong/:id` | Q | `chu_tro.js` |
| 29 | POST | `/hop-dong` | C | `chu_tro.js` |
| 30 | PATCH | `/hop-dong/:id` | C | `chu_tro.js` |
| 31 | GET | `/bieu-gia` | Q | `chu_tro.js` |
| 32 | GET | `/bieu-gia/:khuTroId` | Q | `chu_tro.js` |
| 33 | PATCH | `/bieu-gia/:khuTroId` | C | `chu_tro.js` |
| 34 | GET | `/chi-so-dien-nuoc` | Q | `chu_tro.js` |
| 35 | POST | `/chi-so-dien-nuoc` | Q | `chu_tro.js` |
| 36 | GET | `/hoa-don` | Q | `chu_tro.js` |
| 37 | POST | `/hoa-don/phat-hanh` | Q | `chu_tro.js` |
| 38 | GET | `/hoa-don/:id` | A | `chu_tro.js` |
| 39 | GET | `/thanh-toan` | Q | `chu_tro.js` |
| 40 | PATCH | `/thanh-toan/:id/xac-nhan` | C | `chu_tro.js` |
| 41 | GET | `/lich-xem-phong` | C | `chu_tro.js` |
| 42 | PATCH | `/lich-xem-phong/:id` | C | `chu_tro.js` |
| 43 | GET | `/nguoi-dung` | Q | `chu_tro.js` |
| 44 | GET | `/bao-su-co` | Q | `chu_tro.js` |
| 45 | PATCH | `/bao-su-co/:id` | Q | `chu_tro.js` |
| 46 | GET | `/bao-cao/tong-quan` | Q | `chu_tro.js` |
| 47 | GET | `/bao-cao/cong-no` | Q | `chu_tro.js` |
| 48 | GET | `/bao-cao/lap-day` | Q | `chu_tro.js` |
| 49 | GET | `/bao-cao/doanh-thu` | C | `chu_tro.js` |
| 50 | GET | `/bao-cao/tieu-thu-bat-thuong` | Q | `chu_tro.js` |

Chi tiết body, query, response mẫu và mã lỗi của từng endpoint nằm trong
`backend/api.md`. Postman collection có 46 request, tự lưu token sau khi đăng nhập.

## 4.4. Ma trận phân quyền

| Chức năng | Chủ trọ | Quản lý | Người thuê |
|---|:---:|:---:|:---:|
| Xem khu / phòng / hợp đồng | ✓ | ✓ | Chỉ dữ liệu của mình |
| Tạo / sửa / xóa khu, phòng | ✓ | ✗ (403) | ✗ (403) |
| Tạo / hủy hợp đồng | ✓ | ✗ (403) | ✗ (403) |
| Xem biểu giá | ✓ | ✓ | ✗ (403) |
| Sửa biểu giá | ✓ | ✗ (403) | ✗ (403) |
| Ghi chỉ số điện nước | ✓ | ✓ | ✗ (403) |
| Phát hành hóa đơn | ✓ | ✓ | ✗ (403) |
| Xác nhận thanh toán | ✓ | ✗ (403) | ✗ (403) |
| Xem doanh thu | ✓ | ✗ (403) | ✗ (403) |
| Xem công nợ / lấp đầy / bất thường | ✓ | ✓ | ✗ (403) |
| Xác nhận lịch xem | ✓ | ✗ (403) | ✗ (403) |
| Xử lý sự cố | ✓ | ✓ | ✗ (403) |
| Gửi thanh toán / báo sự cố | ✗ | ✗ | ✓ |

## 4.5. Mã trạng thái và cách dùng

| Mã | Tình huống điển hình |
|---|---|
| 200 | Lấy danh sách, cập nhật, xác nhận thành công |
| 201 | Tạo tài khoản, khu, phòng, hợp đồng, chỉ số, hóa đơn, thanh toán, sự cố, lịch |
| 400 | Thiếu trường, sai định dạng, chỉ số cuối < đầu, vượt sức chứa, thiếu ảnh |
| 401 | Không token, token sai/hết hạn, sai mật khẩu |
| 403 | Đã đăng nhập nhưng sai vai trò hoặc không sở hữu dữ liệu |
| 404 | Không tìm thấy tài nguyên hoặc route |
| 409 | Trùng tháng, trùng số phòng, phòng đã thuê, giao dịch đã xác nhận |
| 500 | Lỗi không lường trước |
| 502 | Supabase Storage lỗi |

## 4.6. Ví dụ hai endpoint điểm nhấn

**Ghi chỉ số:**

```http
POST /chi-so-dien-nuoc
Authorization: Bearer <token>
Content-Type: application/json

{ "phong_id": 1, "thang": "2026-11", "dien_cuoi": 5000, "nuoc_cuoi": 200 }
```

```json
{
  "chi_so": {
    "phong_id": 1,
    "thang": "2026-11",
    "dien_dau": 4670,
    "dien_cuoi": 5000,
    "nuoc_dau": 191,
    "nuoc_cuoi": 200,
    "tieu_thu_dien": 330,
    "tieu_thu_nuoc": 9
  },
  "canh_bao": {
    "loai": "DIEN_TANG_VOT",
    "tieu_thu_hien_tai": 330,
    "trung_binh_3_thang": 150,
    "phan_tram_tang": 120
  }
}
```

**Phát hành hóa đơn hàng loạt:**

```http
POST /hoa-don/phat-hanh?thang=2026-11&khuTro=2
Authorization: Bearer <token>
```

```json
{
  "thang": "2026-11",
  "khu_tro_id": 2,
  "so_hoa_don_da_tao": 15,
  "tong_tien": 61200000,
  "da_tao": [{ "hoa_don_id": 271, "phong_id": 21, "so_phong": "101",
               "tong_tien": 4080000 }],
  "bo_qua": [{ "phong_id": 22, "so_phong": "102", "ly_do": "Đã có hóa đơn tháng này" }],
  "thieu_chi_so": [{ "phong_id": 23, "so_phong": "103" }],
  "canh_bao_bat_thuong": [{ "phong_id": 24, "so_phong": "104", "tieu_thu_dien": 330 }]
}
```

## 4.7. Màn hình app gọi endpoint nào

| App | Màn hình | Endpoint |
|---|---|---|
| Admin | Đăng nhập | `POST /auth/dang-nhap` |
| Admin | Khu trọ | `GET/POST/PATCH/DELETE /khu-tro` |
| Admin | Phòng | `GET /phong?khuTro=`, `POST/PATCH/DELETE /phong` |
| Admin | Hợp đồng | `GET/POST/PATCH /hop-dong`, `GET /nguoi-dung?vaiTro=NGUOI_THUE` |
| Admin | Ghi chỉ số | `GET/POST /chi-so-dien-nuoc` |
| Admin | Hóa đơn | `GET /hoa-don`, `POST /hoa-don/phat-hanh`, `GET /hoa-don/:id` |
| Admin | Thanh toán | `GET /thanh-toan`, `PATCH /thanh-toan/:id/xac-nhan` |
| Admin | Lịch xem | `GET/PATCH /lich-xem-phong` |
| Admin | Sự cố | `GET/PATCH /bao-su-co` |
| Admin | Báo cáo | `GET /bao-cao/*` |
| Client | Tìm phòng | `GET /phong`, `GET /phong/:id` |
| Client | Đặt lịch | `POST /lich-xem-phong`, `GET/DELETE /lich-xem-phong/cua-toi` |
| Client | Hợp đồng | `GET /hop-dong/cua-toi` |
| Client | Hóa đơn | `GET /hoa-don/cua-toi` |
| Client | Thanh toán | `GET/POST /thanh-toan`, `GET /thanh-toan/cua-toi` |
| Client | Sự cố | `POST/GET /bao-su-co` |
| Client | Nhắc hạn | `GET /nhac-han` |

# 5. Thiết kế giao diện App Admin (Android)

> App: **555Rental Admin** – package `com.nhom555.rentaladmin` – Java + XML – `minSdk 24`, `targetSdk 37`.
> Toàn bộ giao diện tiếng Việt, dùng Material Components 1.12.0, một `MainActivity` chứa các `Fragment` và hai `Activity` riêng cho đăng nhập và chi tiết hóa đơn.

## 5.1. Kiến trúc tổng thể

```
com.nhom555.rentaladmin
├── data/                 # Tầng dữ liệu
│   ├── ApiClient.java    # Retrofit + OkHttp + interceptor token + timeout 90s
│   ├── ApiService.java   # Khai báo toàn bộ endpoint
│   ├── ApiCallback.java  # Callback dùng chung: 2xx / 401 / 4xx / mất mạng
│   ├── TokenStore.java   # SharedPreferences: token, vai trò, base URL
│   └── model/            # 42 lớp DTO ánh xạ snake_case của backend
├── ui/
│   ├── login/            # LoginActivity
│   ├── main/             # MainActivity + Drawer
│   ├── tongquan/         # Dashboard
│   ├── khutro/  phong/  hopdong/
│   ├── chiso/  hoadon/  thanhtoan/
│   ├── suco/  lichxem/  baocao/
│   └── common/           # PhienDangNhap, TrangThaiManHinh
└── util/                 # DinhDang, GiaoDien, TrangThai, Anh
```

**Luồng dữ liệu một chiều:**

`Fragment/Activity` → `ApiService` → `Retrofit/OkHttp` (gắn `Authorization: Bearer`) → Backend → `ApiCallback` → cập nhật View.

Không có ViewModel phức tạp; trạng thái màn hình được quản lý bằng `TrangThaiManHinh` (đang tải / xong / lỗi / rỗng). Ba `Activity` khai báo `android:configChanges="orientation|screenSize|screenLayout|keyboardHidden"` để xoay màn hình không tạo lại Activity (giữ nguyên form và hộp thoại đang mở); các bộ lọc của Hóa đơn / Ghi chỉ số vẫn được lưu thêm trong `onSaveInstanceState` để an toàn khi tiến trình bị hệ thống thu hồi.

## 5.2. Sơ đồ điều hướng


![Sơ đồ kiến trúc App Admin](hinh/so-do-kien-truc.png){width=100%}


- `QUAN_LY` chỉ thấy **Ghi chỉ số**, **Sự cố**, **Địa chỉ API**, **Đăng xuất**. Màn mặc định là Ghi chỉ số.
- `CHU_TRO` thấy đủ 10 mục nghiệp vụ.
- Nếu `QUAN_LY` cố mở màn bị chặn bằng mã (deep link / khôi phục trạng thái), `MainActivity` kiểm tra lại id mục và quay về màn mặc định.

## 5.3. Danh sách màn hình

| # | Màn hình | Loại | File chính | Chức năng |
|---|---|---|---|---|
| 1 | Đăng nhập | Activity | `LoginActivity` | Xác thực, lưu token, đổi địa chỉ API |
| 2 | Tổng quan | Fragment | `TongQuanFragment` | Thẻ số liệu, lối tắt nghiệp vụ |
| 3 | Khu trọ | Fragment + RecyclerView | `KhuTroFragment` | CRUD khu trọ, sửa biểu giá |
| 4 | Phòng | Fragment + RecyclerView | `PhongFragment` | CRUD phòng, lọc theo khu/trạng thái/tìm kiếm |
| 5 | Hợp đồng | Fragment + RecyclerView | `HopDongFragment` | Tạo, gia hạn, kết thúc hợp đồng |
| 6 | Ghi chỉ số | Fragment + RecyclerView | `ChiSoFragment` | Nhập chỉ số cuối, tính tiêu thụ, cảnh báo |
| 7 | Hóa đơn | Fragment + RecyclerView | `HoaDonFragment` | Lọc hóa đơn, phát hành tháng, lọc nợ > 10 ngày |
| 8 | Chi tiết hóa đơn | Activity | `HoaDonChiTietActivity` | Các khoản, chỉ số, lịch sử thanh toán, ảnh biên lai |
| 9 | Thanh toán | Fragment + RecyclerView | `ThanhToanFragment` | Duyệt giao dịch, xem biên lai, xác nhận đã thu |
| 10 | Sự cố | Fragment + RecyclerView | `SuCoFragment` | Xem chi tiết, đổi trạng thái xử lý |
| 11 | Lịch xem phòng | Fragment + RecyclerView | `LichXemFragment` | Xác nhận / từ chối lịch hẹn |
| 12 | Báo cáo | Fragment + MPAndroidChart | `BaoCaoFragment` | Biểu đồ cột, biểu đồ tròn, công nợ, bất thường |

Ngoài ra có 6 layout dialog dùng lại cho nhiều mục đích: `dialog_khu_tro` (thêm/sửa khu và sửa biểu giá), `dialog_phong`, `dialog_hop_dong` (tạo hợp đồng; gia hạn dùng EditText tạo bằng code), `dialog_chi_so`, `dialog_phat_hanh`, `dialog_su_co`; cùng các dialog tạo bằng code: đổi địa chỉ API, xác nhận xóa/kết thúc/xác nhận thanh toán và dialog xem ảnh.

## 5.4. Chi tiết từng màn hình

### 5.4.1. Đăng nhập – `activity_login.xml`

| Thành phần | Mô tả |
|---|---|
| Logo + tên app | “555Rental Admin”, phụ đề “Quản lý nhà trọ · Nhóm 555” |
| `TextInputLayout` email | Bàn phím email, `setError` khi sai định dạng |
| `TextInputLayout` mật khẩu | `inputType=textPassword`, nút hiện/ẩn mật khẩu |
| Nút Đăng nhập | Bị vô hiệu hóa + alpha 0.6 khi đang gọi API |
| `ProgressBar` | Hiện trong lúc chờ |
| `txt_loi` | Khung đỏ hiển thị lỗi 401 / 500 / mất mạng |
| Hai chip tài khoản demo | Điền nhanh `chutro@555rental.vn` hoặc `quanly@555rental.vn`, mật khẩu `123456` |
| Nút “Địa chỉ API” | Mở dialog sửa `BASE_URL`, lưu vào SharedPreferences, gọi `ApiClient.datLai()` |

**Kiểm tra hợp lệ:** email rỗng → “Vui lòng nhập email”; sai định dạng → “Email không đúng định dạng”; mật khẩu rỗng → “Vui lòng nhập mật khẩu”; dưới 6 ký tự → “Mật khẩu phải có ít nhất 6 ký tự”.

**Xử lý lỗi:** `401` → “Email hoặc mật khẩu không đúng.”; `SocketTimeoutException` → “Máy chủ đang khởi động (Render ngủ 15 phút)…”; `UnknownHostException` → “Không tìm thấy máy chủ…”.

**Lưu trạng thái:** email được lưu trong `onSaveInstanceState`, xoay màn hình không mất.

### 5.4.2. Tổng quan – `fragment_tong_quan.xml`

- Lời chào theo giờ + tên người dùng + mô tả vai trò.
- 6 thẻ số liệu: tổng phòng, đã thuê, trống, đang sửa, sự cố mới, đang xử lý.
- Thẻ tiền: phải thu, đã thu, còn nợ (chỉ `CHU_TRO`).
- 3 nút lối tắt: Ghi chỉ số, Hóa đơn, Sự cố (nút Hóa đơn bị ẩn với `QUAN_LY`).
- Dùng `SwipeRefreshLayout` để tải lại.

### 5.4.3. Khu trọ – `fragment_khu_tro.xml`

- `RecyclerView` thẻ khu trọ: tên, địa chỉ, phường/xã, tiện ích, biểu giá hiện tại, số phòng.
- Nút “Thêm khu trọ” ở góc dưới.
- Mỗi thẻ có menu: Sửa, Sửa biểu giá, Xóa.
- **Xóa** luôn qua `MaterialAlertDialogBuilder`: “Bạn có chắc muốn xóa khu …? Chỉ xóa được khu chưa có phòng.” Nếu backend trả `409` (còn phòng/hợp đồng), hiển thị nguyên văn thông báo backend.
- **Form:** tên bắt buộc; địa chỉ bắt buộc; phường/xã bắt buộc; giá điện/nước/rác/gửi xe phải là số không âm. Lỗi hiển thị đúng `TextInputLayout`.

### 5.4.4. Phòng – `fragment_phong.xml`

- Bộ lọc: khu trọ, trạng thái (`Tất cả`, `Trống`, `Đã thuê`, `Đang sửa`), ô tìm theo số phòng.
- `RecyclerView` thẻ phòng: số phòng, khu, diện tích, giá thuê, sức chứa, badge trạng thái màu (xanh = trống, đỏ = đã thuê, vàng = đang sửa).
- Nút thêm/sửa/xóa; xóa có dialog xác nhận, backend chặn xóa phòng đang có hợp đồng (`409`).
- **Form:** số phòng bắt buộc; diện tích > 0; giá thuê > 0; sức chứa ≥ 1.
- Lưu ý kỹ thuật: khi chọn “Tất cả”, app gửi `trangThai=ALL` vì backend mặc định `TRONG` nếu thiếu tham số.

### 5.4.5. Hợp đồng – `fragment_hop_dong.xml`

- Lọc theo khu, trạng thái, tìm theo tên/số phòng.
- Thẻ hợp đồng: phòng, người thuê, ngày bắt đầu – kết thúc, tiền cọc, số người, badge trạng thái.
- Tạo hợp đồng: chọn phòng trống, chọn người thuê (`NGUOI_THUE`), chọn ngày, nhập kỳ hạn, tiền cọc, số người.
- **Kiểm tra:** ngày bắt đầu/kết thúc bắt buộc; kết thúc phải sau bắt đầu; tiền cọc ≥ 0; số người ≥ 1 và không vượt sức chứa (backend kiểm tra lần cuối).
- Gia hạn: nhập ngày kết thúc mới. Kết thúc: dialog xác nhận, backend đổi trạng thái phòng về `TRONG`.

### 5.4.6. Ghi chỉ số điện nước – `fragment_chi_so.xml`

Đây là màn hình nghiệp vụ chính của `QUAN_LY`.

- Chọn khu + tháng (mặc định tháng hiện tại, sửa được theo dạng `YYYY-MM`); nút “Xem” và kéo xuống để tải lại.
- `RecyclerView` lịch sử chỉ số: mỗi dòng hiển thị số phòng, kỳ, điện/nước đầu → cuối, tiêu thụ và người ghi; bấm một dòng mở dialog chi tiết.
- Nút nổi “Ghi chỉ số” mở `dialog_chi_so`: chọn phòng, nhập tháng và chỉ số điện/nước đầu – cuối. Dòng “Tiêu thụ dự kiến” cập nhật ngay khi gõ.
- **Prefill chỉ số đầu:** app gọi `GET /chi-so-dien-nuoc?phong=ID`, chọn bản ghi có tháng lớn nhất nhưng nhỏ hơn tháng đang ghi (không phụ thuộc thứ tự trả về của backend). Nếu phòng chưa có chỉ số trước, hai ô đầu kỳ được xóa trống và hiện gợi ý nhập tay. Đổi phòng hoặc đổi tháng trong hộp thoại đều tự lấy lại chỉ số đầu kỳ tương ứng, không giữ số của tháng cũ.
- **Kiểm tra phía app:** tháng đúng `YYYY-MM`; chỉ số cuối là số ≥ 0; nếu nhập chỉ số đầu thì cuối phải ≥ đầu. Lỗi hiện đúng `TextInputLayout`.
- **Lỗi 400:** backend trả kèm `chi_tiet.truong` (`thang`, `dien_dau`, `dien_cuoi`, `nuoc_dau`, `nuoc_cuoi`); `ApiCallback` chuyển tên trường xuống màn hình và app gọi `setError` đúng ô, không báo lỗi chung chung.
- **Cảnh báo tăng vọt:** nếu response có `canh_bao`, sau khi lưu app hiện hộp thoại “Cảnh báo tiêu thụ bất thường” kèm mức tiêu thụ tháng này, trung bình 3 tháng và % tăng; người dùng bấm “Đã hiểu” để đóng.
- **409:** tháng đã ghi chỉ số cho phòng đó → backend trả `409`, app hiển thị nguyên văn thông báo và không ghi đè.
- Trong lúc gửi, nút “Lưu” của dialog bị vô hiệu hóa để tránh bấm lặp.

### 5.4.7. Hóa đơn – `fragment_hoa_don.xml`

- Bộ lọc: khu, tháng (`YYYY-MM`), trạng thái (`Tất cả`, `Chưa thu`, `Một phần`, `Đã thu`, `Quá hạn`).
- Chip “Nợ quá 10 ngày” gọi `GET /hoa-don?quaHan=10`.
- `RecyclerView` thẻ hóa đơn: phòng, khu, tháng, tổng tiền, đã thu, còn nợ, hạn, badge trạng thái.
- Nút “Phát hành hóa đơn tháng” mở `dialog_phat_hanh`: chọn khu + tháng, xác nhận.
- Khi phát hành: khóa nút gửi để tránh bấm lặp; kết quả trong dialog gồm “Đã tạo N hóa đơn”, “Bỏ qua M”, “Thiếu chỉ số: phòng …”, “Cảnh báo bất thường”.
- Kiểm tra tháng bằng regex `^\d{4}-(0[1-9]|1[0-2])$` trước khi gọi API (áp dụng cho cả nút “Xem”, kéo xuống tải lại và checkbox nợ quá hạn), báo lỗi ngay trên ô.
- Bấm một hóa đơn → `HoaDonChiTietActivity`.

### 5.4.8. Chi tiết hóa đơn – `activity_hoa_don_chi_tiet.xml`

- Thẻ thông tin: phòng, khu, tháng, người thuê + SĐT, hạn thanh toán, badge trạng thái.
- Thẻ tiền: tổng, đã thu, còn nợ (màu đỏ).
- Danh sách khoản: tên khoản, số lượng, thành tiền.
- Chỉ số điện/nước đầu → cuối và chênh lệch.
- Lịch sử thanh toán: thời điểm, số tiền, hình thức, trạng thái; nếu có `anh_bien_lai` hiện thumbnail 44dp, bấm vào mở dialog ảnh lớn (Glide).
- Trạng thái tải/lỗi dùng `TrangThaiManHinh`; lỗi có nút “Thử lại”.

### 5.4.9. Thanh toán – `fragment_thanh_toan.xml`

- Lọc theo khu; nút “Tải lại” và kéo xuống để làm mới danh sách.
- Thẻ giao dịch: phòng, người thuê, số tiền, hình thức + thời điểm, thông tin hóa đơn, badge “Chờ xác nhận” / “Đã xác nhận”.
- Nút “Xem biên lai” (nếu có ảnh) mở dialog ảnh.
- Nút “Xác nhận đã thu” chỉ hiện với `CHU_TRO` và giao dịch chưa xác nhận; có dialog xác nhận trước khi gọi `PATCH /thanh-toan/:id/xac-nhan`.
- Sau khi xác nhận: Snackbar xanh + tải lại danh sách.

### 5.4.10. Sự cố – `fragment_su_co.xml`

- Lọc theo khu, trạng thái (`Mới`, `Đang xử lý`, `Đã xử lý`).
- Thẻ sự cố: loại, phòng + khu, mô tả rút gọn, người báo + SĐT, badge trạng thái, thời điểm xử lý.
- Bấm thẻ mở `dialog_su_co`: mô tả đầy đủ, người báo, trạng thái, ảnh đính kèm (bấm xem lớn).
- Nút hành động theo quy trình: `MỚI → ĐANG_XỬ_LY → DA_XU_LY`; mỗi bước có dialog xác nhận.
- `QUAN_LY` dùng được toàn bộ màn này.

### 5.4.11. Lịch xem phòng – `fragment_lich_xem.xml`

- Lọc theo khu, trạng thái.
- Thẻ lịch: phòng, khách, SĐT, thời gian hẹn, trạng thái.
- Nút “Xác nhận” / “Từ chối” gọi `PATCH /lich-xem-phong/:id`; từ chối bắt buộc xác nhận.

### 5.4.12. Báo cáo – `fragment_bao_cao.xml`

| Khối | Nội dung | Nguồn API |
|---|---|---|
| Doanh thu (chỉ `CHU_TRO`) | Thẻ tổng phải thu / đã thu / còn nợ / số hóa đơn + **biểu đồ cột nhóm** 6 tháng gần nhất | `GET /bao-cao/doanh-thu` |
| Lấp đầy | **Biểu đồ tròn** đã thuê / trống / đang sửa + thanh tiến trình từng khu | `GET /bao-cao/lap-day` |
| Công nợ | Tổng còn nợ, nợ quá 10 ngày, số hóa đơn nợ, top 5 hóa đơn quá hạn lâu nhất | `GET /bao-cao/cong-no` |
| Tiêu thụ bất thường | Danh sách phòng có mức tăng > 50%, chọn tháng | `GET /bao-cao/tieu-thu-bat-thuong` |

- Biểu đồ cột: 2 bộ dữ liệu “Phải thu” (xanh đậm) và “Đã thu” (xanh lá), trục tung định dạng “triệu đồng”.
- Biểu đồ tròn: lỗ giữa ghi “45/60 phòng đã thuê”; màu xanh lá = đã thuê, xanh dương = trống, vàng = đang sửa.
- `QUAN_LY` không thấy khối doanh thu; các khối còn lại vẫn xem được để phục vụ vận hành.
- Chọn tháng tiêu thụ bằng dialog 12 tháng gần nhất; tháng được lưu khi xoay màn hình.

## 5.5. Phân quyền giao diện

| Mục menu | `CHU_TRO` | `QUAN_LY` |
|---|---|---|
| Tổng quan | ✅ | ❌ |
| Khu trọ | ✅ | ❌ |
| Phòng | ✅ | ❌ |
| Hợp đồng | ✅ | ❌ |
| Ghi chỉ số điện nước | ✅ | ✅ (màn mặc định) |
| Hóa đơn | ✅ | ❌ |
| Thanh toán | ✅ | ❌ |
| Sự cố | ✅ | ✅ |
| Lịch xem phòng | ✅ | ❌ |
| Báo cáo | ✅ | ❌ (backend cũng chặn doanh thu) |

**Nguyên tắc:** ẩn menu chỉ là trải nghiệm. Quyền thật do backend kiểm tra bằng JWT + `choPhep('CHU_TRO')`. App hiển thị nguyên văn thông báo `403` của backend nếu vượt quyền.

## 5.6. Ngôn ngữ thiết kế

| Yếu tố | Quy định |
|---|---|
| Màu chính | `brand_700 #1B4A63`, `brand_500 #0E7490` |
| Màu trạng thái | Thành công `#15803D`, cảnh báo `#B45309`, nguy hiểm `#B91C1C` |
| Nền | `#F4F7F9`, thẻ trắng bo góc 16dp |
| Chữ | Tiêu đề 18–20sp đậm, nội dung 13–14sp, phụ 11–12sp |
| Khoảng cách | Bội số 4dp; padding thẻ 16dp; cách thẻ 12dp |
| Badge | Bo tròn hoàn toàn, nền nhạt + chữ đậm cùng hệ màu |
| Nút hành động | MaterialButton bo góc 12dp, chữ 12–14sp |
| Trạng thái rỗng | Icon + câu giải thích + nút “Thử lại” (nếu lỗi) |

## 5.7. Ba trạng thái màn hình

`TrangThaiManHinh` bọc một `FrameLayout` có 4 lớp:

1. **Đang tải:** `ProgressBar` + “Đang tải dữ liệu…”.
2. **Thành công:** ẩn lớp trạng thái, hiện nội dung.
3. **Rỗng:** icon + thông điệp theo màn hình (ví dụ “Không có sự cố phù hợp bộ lọc.”).
4. **Lỗi mạng / lỗi API:** icon cảnh báo + thông điệp thân thiện + nút “Thử lại” gọi lại đúng hàm tải.

Danh sách còn có `SwipeRefreshLayout` để kéo xuống tải lại mà không cần rời màn hình.

## 5.8. Không mất dữ liệu khi xoay màn hình

Ba `Activity` (`LoginActivity`, `MainActivity`, `HoaDonChiTietActivity`) khai báo
`android:configChanges="orientation|screenSize|screenLayout|keyboardHidden"`, nên khi xoay
màn hình Android **không hủy và tạo lại Activity**: toàn bộ View, hộp thoại đang mở và
nội dung đang nhập được giữ nguyên. Bên cạnh đó, các bộ lọc quan trọng vẫn được lưu vào
`onSaveInstanceState` để khôi phục khi tiến trình bị hệ thống thu hồi (process death).

| Màn hình | Cơ chế |
|---|---|
| Đăng nhập | `configChanges` giữ nguyên form; `onSaveInstanceState` lưu email dự phòng |
| MainActivity | `configChanges` giữ nguyên Fragment và dialog; `onSaveInstanceState` lưu `dang_chon` |
| Báo cáo | `configChanges` giữ nguyên tháng đang chọn và biểu đồ đã vẽ |
| Hóa đơn | `configChanges` giữ bộ lọc; `onSaveInstanceState` lưu khu/tháng/trạng thái/checkbox nợ quá hạn |
| Ghi chỉ số | `configChanges` giữ khu/tháng và dialog nhập dở; `onSaveInstanceState` lưu khu/tháng |
| Các form thêm/sửa | Hộp thoại không bị đóng khi xoay nên dữ liệu đang nhập còn nguyên |
| Toàn app | `ApiCallback.conSong()` chặn cập nhật View sau khi Fragment/Activity đã hủy |

## 5.9. Ánh xạ màn hình → API

| Màn hình | Endpoint chính |
|---|---|
| Đăng nhập | `POST /auth/dang-nhap` (token lưu `SharedPreferences`; mọi API sau đó tự gắn Bearer; `GET /auth/toi` được khai báo sẵn trong `ApiService` cho nhu cầu kiểm tra phiên nhưng luồng đăng nhập không gọi để tránh chậm khởi động Render) |
| Tổng quan | `GET /bao-cao/tong-quan` |
| Khu trọ | `GET/POST/PATCH/DELETE /khu-tro`, `GET/PATCH /bieu-gia/{id}` |
| Phòng | `GET/POST/PATCH/DELETE /phong` |
| Hợp đồng | `GET/POST/PATCH /hop-dong`, `GET /phong?trangThai=TRONG`, `GET /nguoi-dung?vaiTro=NGUOI_THUE` |
| Ghi chỉ số | `GET /chi-so-dien-nuoc`, `GET /chi-so-dien-nuoc?phong=`, `POST /chi-so-dien-nuoc` |
| Hóa đơn | `GET /hoa-don`, `POST /hoa-don/phat-hanh` |
| Chi tiết hóa đơn | `GET /hoa-don/{id}` |
| Thanh toán | `GET /thanh-toan`, `PATCH /thanh-toan/{id}/xac-nhan` |
| Sự cố | `GET /bao-su-co`, `PATCH /bao-su-co/{id}` |
| Lịch xem | `GET /lich-xem-phong`, `PATCH /lich-xem-phong/{id}` |
| Báo cáo | `GET /bao-cao/doanh-thu`, `/cong-no`, `/lap-day`, `/tieu-thu-bat-thuong` |

## 5.10. Ảnh minh chứng tương ứng


![Màn hình đăng nhập](hinh/admin-dang-nhap.png){width=26%}


![Drawer điều hướng](hinh/admin-drawer.png){width=26%}


![Màn hình Tổng quan](hinh/admin-tong-quan.png){width=26%}


![Danh sách khu trọ](hinh/admin-khu-tro.png){width=26%}


![Danh sách phòng kèm bộ lọc trạng thái](hinh/admin-phong.png){width=26%}


![Màn hình ghi chỉ số](hinh/admin-ghi-chi-so.png){width=26%}


![Dialog ghi chỉ số có chỉ số đầu kỳ](hinh/admin-dialog-ghi-chi-so.png){width=26%}


![Màn hình hóa đơn và nút phát hành](hinh/admin-hoa-don.png){width=26%}


![Màn hình thanh toán](hinh/admin-thanh-toan.png){width=26%}


![Danh sách sự cố](hinh/admin-su-co.png){width=26%}


![Báo cáo có biểu đồ cột và biểu đồ tròn](hinh/admin-bao-cao.png){width=26%}


![Báo cáo công nợ 216.141.000 đ / 74 hóa đơn](hinh/admin-bao-cao-cong-no.png){width=26%}


![Drawer của tài khoản QUAN_LY](hinh/admin-drawer-quanly.png){width=26%}


# 6. Thiết kế giao diện App Client (Flutter)

> App **555Rental Khách** – dành cho người thuê (`NGUOI_THUE`).
> Mã nguồn: `client-flutter/`. APK: `client-flutter/releases/555Rental-Khach-v1.0.0.apk`.
> Backend dùng chung: `https://rental-nhom555-api.onrender.com`.

## 6.1. Kiến trúc mã nguồn

```
client-flutter/lib/
├── main.dart                     # Khởi động, MaterialApp, điều hướng khi hết phiên
├── core/
│   ├── api_service.dart          # Tầng gọi API duy nhất (token, timeout 90s, UTF-8, 401)
│   ├── api_exception.dart        # ApiException + PhienHetHanException
│   └── dinh_dang.dart            # Định dạng tiền, ngày, tháng, nhắc hạn
├── models/
│   ├── nguoi_dung.dart           # Người dùng + KetQuaDangNhap
│   ├── phong.dart                # Phòng + tiện ích + tổng số kết quả
│   ├── lich_xem_phong.dart       # Lịch xem phòng
│   ├── hop_dong.dart             # Hợp đồng + số ngày còn lại
│   ├── hoa_don.dart              # Hóa đơn + chi tiết khoản + thanh toán + chỉ số
│   ├── thanh_toan.dart           # Giao dịch thanh toán
│   ├── su_co.dart                # Báo cáo sự cố + loại sự cố
│   ├── nhac_han.dart             # Nhắc hạn hóa đơn/hợp đồng
│   └── ho_tro.dart               # Hàm đọc JSON an toàn dùng chung cho model
└── ui/
    ├── theme.dart                # Màu, theme Material 3
    ├── widgets/
    │   ├── anh_mang.dart         # Ảnh mạng có loading/error builder
    │   └── trang_thai.dart       # Nhãn trạng thái + khối trạng thái dùng chung (KhungDangTai, ManHinhLoi, MucRong…)
    └── screens/                  # 18 màn hình
```

**Nguyên tắc thiết kế**

- **Một cửa vào API**: mọi màn hình gọi `ApiService.instance.get/post/patch/delete/postMultipart`. Không nơi nào tự dùng `http` trực tiếp → dễ đổi `baseUrl`, dễ thêm header, dễ xử lý 401 một chỗ.
- **Model tự đọc JSON**: mỗi model có `tuJson(Map)` chịu được dữ liệu “bẩn” của PostgreSQL: `NUMERIC` trả về chuỗi (`"15.0"`), cột nullable, mảng JSON lồng nhau.
- **UI tách khỏi dữ liệu**: màn hình chỉ lo hiển thị; `Future` được tạo trong `initState` hoặc khi người dùng bấm Lọc/Tải lại, không tạo trong `build`.
- **Tái sử dụng khối trạng thái**: `KhungDangTai`, `ManHinhLoi`, `MucRong`, `DongThongTin`, `TheSoLieu`, `NhanTrangThai` dùng chung để 18 màn hình có cùng ngôn ngữ hình ảnh.

## 6.2. Sơ đồ điều hướng

```
main()
 └─ daDangNhap? ── có token ──► HomeShell (NavigationBar 5 tab + Drawer)
                └─ chưa có ──► LoginScreen ──► RegisterScreen
                                   │
                                   └─(đăng nhập OK)──► HomeShell

HomeShell
 ├─ Tab 0 Trang chủ ....... HomeTab ──► ContractsScreen / RemindersScreen / InvoiceDetailScreen
 ├─ Tab 1 Tìm phòng ....... RoomsTab ──► RoomDetailScreen ──► BookingScreen
 ├─ Tab 2 Hóa đơn ......... InvoicesTab ──► InvoiceDetailScreen ──► PaymentScreen
 │                                     └─► PaymentHistoryScreen
 ├─ Tab 3 Sự cố ........... IncidentsTab ──► IncidentCreateScreen
 ├─ Tab 4 Tài khoản ....... AccountTab ──► ContractsScreen / MyBookingsScreen /
 │                                          PaymentHistoryScreen / RemindersScreen /
 │                                          ApiSettingsScreen
 ├─ Drawer ................ lối tắt tới các màn trên + Đăng xuất
 └─ AppBar ................ badge nhắc hạn ──► RemindersScreen
```

Kỹ thuật điều hướng:

- `Navigator.push` + `MaterialPageRoute` cho màn chi tiết.
- **Trả kết quả bằng `Navigator.pop(true)`**: `BookingScreen` → `RoomDetailScreen` → `RoomsTab` để tải lại danh sách phòng; `PaymentScreen` → `InvoiceDetailScreen` để làm mới hóa đơn; `IncidentCreateScreen` → `IncidentsTab` để tải lại danh sách sự cố.
- `HomeShell` dùng `IndexedStack` giữ nguyên trạng thái 5 tab khi chuyển qua lại.
- `main.dart` giữ `GlobalKey<NavigatorState>`; khi `ApiService` phát hiện 401, callback `khiHetPhien` đẩy về `LoginScreen(daHetPhien: true)` và xóa toàn bộ stack.

## 6.3. Danh sách màn hình

| # | Màn hình | Tệp | API sử dụng | Điểm chính |
|---|---|---|---|---|
| 1 | Đăng nhập | `login_screen.dart` | `POST /auth/dang-nhap` | Form + validator, 3 trạng thái, điền tài khoản demo, mở cài đặt API |
| 2 | Đăng ký | `register_screen.dart` | `POST /auth/dang-ky` | 5 ô validate, kiểm tra nhập lại mật khẩu, trả email về màn đăng nhập |
| 3 | Khung chính | `home_shell.dart` | `GET /nhac-han` | NavigationBar 5 tab, Drawer, badge nhắc hạn, FAB báo sự cố |
| 4 | Trang chủ | `home_tab.dart` | `/nhac-han`, `/hop-dong/cua-toi`, `/hoa-don/cua-toi` | Banner nhắc hạn, 4 lối tắt, tóm tắt hợp đồng + hóa đơn gần nhất |
| 5 | Tìm phòng | `rooms_tab.dart` | `GET /phong` | Lọc khu vực/giá/diện tích, `ListView.builder`, 3 trạng thái |
| 6 | Chi tiết phòng | `room_detail_screen.dart` | `GET /phong/:id` | Ảnh lớn, thông tin, bảng giá, tiện ích, liên hệ chủ trọ |
| 7 | Đặt lịch xem | `booking_screen.dart` | `POST /lich-xem-phong` | DatePicker + TimePicker, chặn quá khứ, chống bấm hai lần |
| 8 | Lịch xem của tôi | `my_bookings_screen.dart` | `GET /lich-xem-phong/cua-toi`, `DELETE /lich-xem-phong/:id`, `POST /lich-xem-phong` | Hủy có hộp thoại, SnackBar **Hoàn tác** |
| 9 | Hợp đồng | `contracts_screen.dart` | `GET /hop-dong/cua-toi` | Tiến trình thời hạn, cảnh báo ≤ 30 ngày, cảnh báo quá hạn |
| 10 | Hóa đơn | `invoices_tab.dart` | `GET /hoa-don/cua-toi` | Tổng nợ, lọc Tất cả/Còn nợ/Đã đủ, mở lịch sử thanh toán |
| 11 | Chi tiết hóa đơn | `invoice_detail_screen.dart` | `GET /hoa-don/cua-toi` (lọc theo id) | Các khoản, chỉ số điện/nước, lịch sử thanh toán, banner hạn |
| 12 | Xác nhận thanh toán | `payment_screen.dart` | `POST /thanh-toan` (multipart) | Số tiền, hình thức, `image_picker`, chống double submit |
| 13 | Lịch sử thanh toán | `payment_history_screen.dart` | `GET /thanh-toan/cua-toi` | Lọc đã/chờ xác nhận, xem ảnh biên lai |
| 14 | Sự cố | `incidents_tab.dart` | `GET /bao-su-co/cua-toi` | Thống kê, lọc, timeline 3 bước |
| 15 | Báo sự cố | `incident_create_screen.dart` | `/hop-dong/cua-toi`, `POST /bao-su-co` | Chọn phòng đang thuê, loại sự cố, mô tả, ảnh |
| 16 | Nhắc hạn | `reminders_screen.dart` | `GET /nhac-han` | Tổng quan việc cần làm, danh sách hóa đơn/hợp đồng |
| 17 | Tài khoản | `account_tab.dart` | `GET /auth/toi` | Hồ sơ, menu lối tắt, đổi API, đăng xuất |
| 18 | Địa chỉ API | `api_settings_screen.dart` | `GET /health` | Đổi backend, kiểm tra kết nối |

## 6.4. Chi tiết từng nhóm giao diện

### 6.4.1. Đăng nhập (`login_screen.dart`)

- Logo + tên app, tiêu đề “Chào mừng trở lại!”.
- `Form` gồm email và mật khẩu. Validator:
  - Email rỗng → “Vui lòng nhập email”; sai định dạng → “Email không đúng định dạng”.
  - Mật khẩu rỗng → “Vui lòng nhập mật khẩu”; `< 6` ký tự → “Mật khẩu phải có ít nhất 6 ký tự”.
- Nút hiện/ẩn mật khẩu, `textInputAction` chuyển ô và submit bằng bàn phím.
- Trạng thái gửi: nút đổi thành vòng xoay, khóa cả nút đăng ký và nút cài đặt API.
- Lỗi backend (sai mật khẩu, mất mạng, timeout) hiện trong khối đỏ ngay trên nút, giữ nguyên dữ liệu đã nhập.
- Khối “Tài khoản thử: `nguoithue01@555rental.vn / 123456`” – chạm để điền nhanh, phục vụ chấm bài.
- Góc phải trên: nút **Địa chỉ API** để đổi backend khi demo local.
- Khi bị đẩy về do hết phiên: hiện banner “Phiên đăng nhập đã hết hạn”.

### 6.4.2. Đăng ký (`register_screen.dart`)

- 5 ô: họ tên, email, số điện thoại, mật khẩu, nhập lại mật khẩu.
- Validate: họ tên ≥ 2 ký tự; email đúng định dạng; SĐT bắt đầu bằng 0 và đủ 10–11 số (app kiểm tra chặt hơn backend – backend chỉ giới hạn độ dài chuỗi); mật khẩu ≥ 6; nhập lại phải khớp.
- Gọi `POST /auth/dang-ky`; thành công hiện SnackBar và `Navigator.pop(email)` về màn đăng nhập, tự điền email vừa tạo.
- Lỗi 409 (email đã tồn tại) hiện đúng thông điệp backend.

### 6.4.3. Khung chính (`home_shell.dart`)

- `NavigationBar` 5 tab: Trang chủ, Tìm phòng, Hóa đơn, Sự cố, Tài khoản.
- `Drawer` nền gradient mang màu thương hiệu, hiện avatar chữ cái đầu, họ tên, email; các mục: 5 tab + Hợp đồng, Lịch xem phòng, Lịch sử thanh toán, Nhắc hạn, Địa chỉ API, Đăng xuất.
- AppBar có chuông nhắc hạn: nếu `/nhac-han` trả việc cần làm thì hiện `Badge.count` màu cam.
- FAB “Báo sự cố” chỉ hiện ở tab Sự cố.
- `IndexedStack` giữ trạng thái từng tab; đăng xuất có `AlertDialog` xác nhận.

### 6.4.4. Trang chủ (`home_tab.dart`)

- Lời chào theo giờ trong ngày + tên người dùng.
- **Banner nhắc hạn** (dữ liệu `GET /nhac-han`):
  - Không có việc → banner xanh “Mọi thứ đang ổn!”.
  - Có việc → banner cam; nếu có hóa đơn quá hạn → banner đỏ kèm icon cảnh báo, hiện số việc, hóa đơn gần nhất và hợp đồng sắp hết hạn.
  - Chạm banner hoặc “Xem nhắc hạn” → `RemindersScreen`; “Xem hóa đơn” → tab Hóa đơn.
- 4 thẻ lối tắt: Tìm phòng, Hợp đồng, Hóa đơn, Sự cố.
- Thẻ hợp đồng đầu tiên: ảnh phòng, giá thuê, tiền cọc, hạn hợp đồng, cảnh báo cam nếu ≤ 30 ngày.
- Thẻ hóa đơn gần nhất: tổng tiền, hạn thanh toán, số còn nợ; chạm để mở chi tiết.
- Kéo xuống để tải lại cả 3 nguồn dữ liệu.

### 6.4.5. Tìm phòng (`rooms_tab.dart`)

- Ô tìm “Khu vực, tên đường…” + nút **Lọc**; nút mở rộng bộ lọc giá từ/đến, diện tích từ.
- Chip nhanh “Dưới 3 triệu”, “3–5 triệu”, “Xóa lọc”.
- Chỉ lấy phòng `TRONG` (`trangThai=TRONG`) và `limit=60`.
- `ListView.builder` (không dùng `ListView` thường) để cuộn mượt; dòng đầu hiển thị “x phòng trống phù hợp” lấy từ `tong_so` backend trả kèm.
- 3 trạng thái rõ ràng:
  1. **Đang tải**: `KhungDangTai` với vòng xoay và thông điệp.
  2. **Lỗi**: `ManHinhLoi` + nút “Thử lại” (giữ nguyên bộ lọc).
  3. **Thành công**: danh sách; nếu rỗng hiện `MucRong` + nút “Xóa bộ lọc”.
- `Future` chỉ tạo trong `initState` và khi bấm Lọc / kéo xuống, không tạo trong `build`.
- Chạm thẻ phòng → chi tiết; đặt lịch xong quay lại tự tải lại danh sách.

### 6.4.6. Chi tiết phòng (`room_detail_screen.dart`)

- Tải mới `GET /phong/:id` để có thêm tên/SĐT chủ trọ (danh sách không có).
- Ảnh lớn 220 px dùng `AnhMang` – `loadingBuilder` hiện vòng xoay tiến trình, `errorBuilder` hiện khung “Không tải được ảnh”.
- Tên phòng, khu, địa chỉ, phường/xã, nhãn trạng thái, giá thuê/tháng.
- Card thông tin: diện tích, sức chứa, khu trọ, chủ trọ, điện thoại.
- Card chi phí: giá điện/kWh, nước/m³, phí rác, phí gửi xe + ghi chú cách tính theo chỉ số.
- Chip tiện ích (wifi, camera, giữ xe…).
- Thanh dưới cùng: giá/tháng + nút **Đặt lịch xem phòng**; phòng đã thuê thì nút bị vô hiệu và đổi chữ “Phòng đã được thuê”.

### 6.4.7. Đặt lịch xem phòng (`booking_screen.dart`)

- Tóm tắt phòng đang đặt.
- Chọn ngày bằng `showDatePicker` (từ hôm nay đến +60 ngày, tiếng Việt) và giờ bằng `showTimePicker` (định dạng 24h).
- Kiểm tra thời gian phải sau hiện tại ít nhất 30 phút; báo lỗi tại chỗ nếu không.
- Gửi `POST /lich-xem-phong` với `thoi_gian` ISO UTC; khi đang gửi khóa nút (không gửi trùng).
- Thành công: SnackBar + `Navigator.pop(true)`; lỗi 400/404/409 hiện nguyên văn thông điệp backend (ví dụ “Phòng này không còn trống để xem”, “Khung giờ này đã có người đặt lịch xem”).

### 6.4.8. Lịch xem phòng của tôi (`my_bookings_screen.dart`)

- Danh sách lịch đã đặt, sắp xếp mới nhất trước; mỗi thẻ có ảnh phòng, tên phòng/khu, thời gian, địa chỉ, nhãn trạng thái.
- Chỉ lịch `CHO_XAC_NHAN` và còn ở tương lai mới hiện nút **Hủy lịch**.
- Hủy theo 2 bước: `AlertDialog` “Hủy lịch xem phòng?” → gọi `DELETE /lich-xem-phong/:id`.
- Sau khi hủy: tải lại danh sách + `SnackBar` 6 giây có nút **Hoàn tác**; bấm Hoàn tác sẽ `POST /lich-xem-phong` tạo lại đúng phòng, đúng thời gian.
- Lỗi 404 hiện SnackBar đỏ với thông điệp backend (ví dụ lịch đã được chủ trọ xác nhận hoặc không còn chờ xác nhận).

### 6.4.9. Hợp đồng thuê (`contracts_screen.dart`)

- Mỗi hợp đồng: ảnh phòng, phòng/khu, địa chỉ, nhãn trạng thái.
- Khối thời hạn: ngày bắt đầu → ngày kết thúc, thanh tiến trình `LinearProgressIndicator` theo thời gian đã thuê.
- Màu thanh: xanh khi còn nhiều, **cam khi ≤ 30 ngày**, đỏ khi đã hết hạn.
- Dòng chữ “còn N ngày / đến hạn hôm nay / đã quá hạn N ngày”.
- Giá thuê, tiền cọc, số người, diện tích, tên + SĐT chủ trọ.
- **Cảnh báo ≤ 30 ngày**: khối cam “Hợp đồng sắp hết hạn… liên hệ chủ trọ … trước ngày …”.
- Quá hạn: khối đỏ hướng dẫn gia hạn/trả phòng.

### 6.4.10. Hóa đơn (`invoices_tab.dart`)

- Đầu trang: **Tổng còn nợ** (đỏ nếu > 0, xanh nếu = 0), số hóa đơn, nút tải lại, lối vào Lịch sử thanh toán.
- Chip lọc: Tất cả / Còn nợ / Đã đủ.
- Thẻ hóa đơn: tháng, phòng, khu, tổng tiền, đã thu, còn nợ, hạn thanh toán; quá hạn hiện “Quá hạn N ngày” màu đỏ.
- 3 trạng thái tải/lỗi/rỗng; kéo xuống để làm mới; mở chi tiết rồi quay lại tự tải lại.

### 6.4.11. Chi tiết hóa đơn (`invoice_detail_screen.dart`)

- Tiêu đề tháng + phòng + hạn thanh toán + nhãn trạng thái.
- **Banner nhắc hạn** theo số ngày còn lại: xanh dương khi còn nhiều, cam khi ≤ 5 ngày, đỏ khi quá hạn.
- Card tổng tiền – đã thu – còn nợ.
- **Chi tiết các khoản**: tên khoản, số lượng × đơn giá, thành tiền; tổng cộng.
- **Chỉ số điện nước**: chỉ số đầu, chỉ số cuối, số tiêu thụ (tính từ model).
- **Lịch sử thanh toán của hóa đơn**: số tiền, hình thức, thời điểm, trạng thái chờ/đã xác nhận, ảnh biên lai (chạm mở dialog lớn).
- Nút “Gửi xác nhận thanh toán <số còn nợ>” hoặc khối xanh “Hóa đơn đã thanh toán đủ”.

> Backend không có endpoint xem 1 hóa đơn cho người thuê, nên màn này gọi `GET /hoa-don/cua-toi` rồi lọc theo `id`. Cách này bảo đảm luôn có dữ liệu mới nhất sau khi chủ trọ xác nhận thanh toán.

### 6.4.12. Xác nhận thanh toán (`payment_screen.dart`)

- Tóm tắt hóa đơn: tổng tiền, đã thu, còn nợ.
- Ô số tiền (chỉ nhập số), chip “Trả toàn bộ” / “Một nửa”; validate: > 0 và không vượt quá số còn nợ (khớp backend).
- `SegmentedButton` chọn **Chuyển khoản** / **Tiền mặt**.
- Khối gợi ý nội dung chuyển khoản: `P<số phòng> T<tháng> <số tiền>`.
- **Ảnh biên lai**:
  - Chọn từ thư viện bằng `image_picker` (`maxWidth 1800`, quality 80).
  - Xem trước ảnh, nút bỏ ảnh, nút chọn ảnh khác; `errorBuilder` nếu file hỏng.
  - Chuyển khoản bắt buộc ảnh; tiền mặt không bắt buộc.
- Gửi `multipart/form-data` tới `POST /thanh-toan` với `hoa_don_id`, `so_tien`, `hinh_thuc`, file `anh`.
- **Chống gửi trùng**: cờ `_dangGui` khóa toàn bộ ô nhập/nút; nút đổi thành “Đang gửi biên lai…”.
- Thành công: dialog xác nhận (hiện `thong_diep` backend) → `Navigator.pop(true)` để chi tiết hóa đơn tải lại.
- Lỗi 400/404/409/500 hiện khối đỏ, giữ dữ liệu để người dùng sửa.

### 6.4.13. Lịch sử thanh toán (`payment_history_screen.dart`)

- Danh sách giao dịch mới nhất trước; chip lọc Tất cả / Đã xác nhận / Chờ (kèm số lượng).
- Mỗi giao dịch: số tiền, hóa đơn tháng + phòng, hình thức, thời điểm, nhãn “Đã xác nhận”/“Chờ xác nhận”, người xác nhận.
- Ảnh biên lai thu nhỏ, chạm mở dialog xem lớn.

### 6.4.14. Sự cố (`incidents_tab.dart`)

- 3 ô thống kê: Tổng báo cáo, Đang xử lý, Đã xử lý.
- Chip lọc: Tất cả / Chờ xử lý / Đã xử lý.
- Mỗi báo cáo: loại sự cố, phòng/khu, mô tả, ảnh hiện trạng (chạm xem lớn), nhãn trạng thái.
- **Timeline 3 bước**: Đã gửi → Đang xử lý → Hoàn tất; bước đã đạt tô màu, bước chưa tô xám; có “Cập nhật lần cuối”.
- Trạng thái `TU_CHOI` hiện ghi chú đỏ.
- FAB “Báo sự cố” ở `HomeShell`; gửi xong tự tải lại tab.

### 6.4.15. Báo sự cố (`incident_create_screen.dart`)

- Tải `GET /hop-dong/cua-toi`, chỉ giữ hợp đồng `HIEU_LUC` để chọn phòng đang thuê (không cho báo sự cố phòng người khác).
- Dropdown phòng, dropdown loại sự cố (Hỏng điện, Dột / thấm nước, Nước yếu / mất nước, Hỏng khóa / cửa, Vệ sinh chung, Khác), mô tả ≥ 10 ký tự, tối đa 500.
- Ảnh hiện trạng không bắt buộc; chọn/xem trước/xóa ảnh.
- Có ảnh → gửi multipart; không ảnh → gửi JSON. Cùng endpoint `POST /bao-su-co`.
- Thành công: dialog “Đã gửi báo cáo sự cố” → `pop(true)`.
- Không có hợp đồng hiệu lực → màn rỗng hướng dẫn liên hệ chủ trọ.

### 6.4.16. Nhắc hạn (`reminders_screen.dart`)

- Gọi `GET /nhac-han` trả `{hoa_don: [...], hop_dong: [...]}` với `so_ngay_con_lai` (âm = quá hạn).
- Khối tổng quan: số việc cần xử lý, tổng còn nợ, màu đỏ nếu có hóa đơn quá hạn.
- Danh sách hóa đơn cần thanh toán: chạm mở chi tiết hóa đơn.
- Danh sách hợp đồng sắp hết hạn: chạm mở màn hợp đồng.
- Không có việc → màn rỗng “Không có việc nào sắp đến hạn”.

### 6.4.17. Tài khoản (`account_tab.dart`)

- Thẻ hồ sơ: avatar chữ cái đầu, họ tên, email, nhãn vai trò, SĐT, CCCD; nút đồng bộ lại từ `GET /auth/toi`.
- Nếu mất mạng: hiện ghi chú “Đang dùng hồ sơ lưu trên máy” + nút Thử lại (không chặn các mục khác).
- Nhóm “Thuê phòng của tôi”: Hợp đồng, Lịch xem phòng, Lịch sử thanh toán, Nhắc hạn.
- Nhóm “Cài đặt”: Địa chỉ API, Thông tin ứng dụng (AboutDialog có phiên bản + API hiện tại).
- Nút Đăng xuất (đỏ) + hộp thoại xác nhận.

### 6.4.18. Địa chỉ API (`api_settings_screen.dart`)

- Hiện URL hiện tại, ô nhập URL mới; tự thêm `https://` nếu thiếu và bỏ `/` cuối.
- Nút **Kiểm tra kết nối** gọi `GET /health`, hiện kết quả (dịch vụ, phiên bản, trạng thái DB).
- Nút Lưu → lưu `shared_preferences`, áp dụng ngay cho request sau; có nút khôi phục mặc định.
- Dùng khi demo backend local (`http://10.0.2.2:3000` với emulator hoặc `adb reverse` với máy thật).

## 6.5. Thành phần giao diện dùng chung

| Thành phần | Tệp | Mô tả |
|---|---|---|
| `AnhMang` | `ui/widgets/anh_mang.dart` | `Image.network` có `loadingBuilder` (khung xám + vòng xoay) và `errorBuilder` (icon + “Không tải được ảnh”); hỗ trợ bo góc, kích thước |
| `NhanTrangThai` | `ui/widgets/trang_thai.dart` | Map mã trạng thái → màu + nhãn tiếng Việt: `TRONG`, `DA_THUE`, `HIEU_LUC`, `CHO_XAC_NHAN`, `DA_XAC_NHAN`, `MOI`, `DANG_XU_LY`, `DA_XU_LY`, `MOT_PHAN`, `DA_THU`, `QUA_HAN`… |
| `KhungDangTai` | `ui/widgets/trang_thai.dart` | Trạng thái đang tải thống nhất |
| `ManHinhLoi` | `ui/widgets/trang_thai.dart` | Icon wifi-off, thông điệp, nút “Thử lại” |
| `MucRong` | `ui/widgets/trang_thai.dart` | Trạng thái rỗng có icon, tiêu đề, mô tả, nút hành động tùy chọn |
| `DongThongTin` | `ui/widgets/trang_thai.dart` | Dòng nhãn – giá trị kèm icon |
| `TheSoLieu` | `ui/widgets/trang_thai.dart` | Thẻ lối tắt màu |
| Theme | `ui/theme.dart` | Material 3, màu thương hiệu `#0F766E`, nền `#F5F7F7`, chữ `#1F2A2A`, bo góc 16, input dày 48 |

## 6.6. Xử lý lỗi và trải nghiệm người dùng

| Tình huống | Cách xử lý |
|---|---|
| Render Free ngủ đông | Timeout **90 giây**; thông điệp “Máy chủ chưa phản hồi sau 90 giây (Render có thể đang ngủ đông)” |
| Mất mạng / sai URL | Bắt `SocketException`, `http.ClientException` → thông điệp thân thiện + nút Thử lại |
| Token hết hạn (401) | Chỉ coi là hết phiên khi **đang có token**; xóa phiên, đưa về đăng nhập kèm banner. Nhờ vậy đăng nhập sai mật khẩu vẫn hiện đúng “Email hoặc mật khẩu không đúng” thay vì nhảy màn hình |
| Tiếng Việt lỗi font | Mọi response đọc bằng `utf8.decode(res.bodyBytes)` thay vì `res.body` |
| Gọi API khi widget đã đóng | Mọi `setState`/`Navigator` sau `await` đều có `if (!mounted) return;` |
| Bấm gửi nhiều lần | Cờ `_dangGui` khóa nút ở đăng nhập, đặt lịch, thanh toán, báo sự cố |
| Danh sách dài | `ListView.builder` + `RefreshIndicator` |
| Ảnh lỗi/không tải được | `errorBuilder` ở mọi nơi hiển thị ảnh |
| JSON lạ (NUMERIC dạng chuỗi, null) | Hàm `chuoi()`, `soNguyen()`, `soThuc()` trong model chịu được cả `int`, `double`, `String`, `null` |
| Xoay màn hình | Flutter tự rebuild; dữ liệu nằm trong `Future` của State nên không mất |

## 6.7. Ánh xạ yêu cầu C1–C4 → giao diện

| Yêu cầu | Minh chứng trong mã nguồn |
|---|---|
| **C1** Flutter 3.35+, `http` + `shared_preferences` | `pubspec.yaml`; `core/api_service.dart`; `main.dart` |
| **C1** ApiService: UTF-8, timeout 90s, mounted, 401 → login | `api_service.dart` dòng `utf8.decode(bodyBytes)`, `thoiGianCho = 90s`, `khiHetPhien`; toàn bộ screen có kiểm tra `mounted` |
| **C1** Form + validator đăng nhập/đăng ký | `login_screen.dart`, `register_screen.dart`; test `login_screen_test.dart` |
| **C1** Scaffold + NavigationBar/Drawer | `home_shell.dart` |
| **C2** Route khách + mã lỗi | `backend/src/routes/khach.js` |
| **C3** Tìm phòng: lọc, ListView.builder, Future trong initState, 3 trạng thái | `rooms_tab.dart` |
| **C3** Chi tiết phòng: ảnh loading/error, đặt lịch, `Navigator.pop(result)` | `room_detail_screen.dart`, `booking_screen.dart`, `anh_mang.dart` |
| **C3** Lịch xem: hủy + dialog + SnackBar Hoàn tác | `my_bookings_screen.dart` |
| **C3** Hợp đồng: cảnh báo ≤ 30 ngày | `contracts_screen.dart` |
| **C4** Hóa đơn: danh sách/chi tiết, khoản, chỉ số | `invoices_tab.dart`, `invoice_detail_screen.dart` |
| **C4** Lịch sử thanh toán | `payment_history_screen.dart` |
| **C4** Xác nhận chuyển khoản + ảnh, không gửi trùng | `payment_screen.dart` |
| **C4** Báo sự cố + theo dõi trạng thái | `incident_create_screen.dart`, `incidents_tab.dart` |
| **C4** Banner nhắc hạn từ `/nhac-han` | `home_tab.dart`, `reminders_screen.dart`, `home_shell.dart` |
| **C4** ≥ 6 màn hình, `flutter analyze` sạch, APK release | 18 màn hình; log analyze; `releases/555Rental-Khach-v1.0.0.apk` |
| **C4** 10 ca kiểm thử + 21 test tự động | `test/` (21 test) + `docs/bao-cao-muc-7-kiem-thu-client.md` |


## 6.8. Ảnh minh chứng giao diện Client

![Đặt lịch xem phòng](../minh-chung/client-05b-dat-lich.png){width=28%} ![Tìm phòng sau khi Admin thêm phòng P999](../minh-chung/client-12-lien-thong.png){width=28%}

![Hợp đồng thuê – cảnh báo còn 15 ngày](../minh-chung/client-09-hop-dong.png){width=28%} ![Báo sự cố kèm ảnh](../minh-chung/client-10b-bao-su-co.png){width=28%}

![Đăng nhập sai mật khẩu](../minh-chung/client-02-sai-mat-khau.png){width=28%}

# 7. Triển khai

## 7.1. Kiến trúc triển khai

```text
App Android (Retrofit) ─┐
                        ├── HTTPS ──> Render Web Service (Node.js/Express)
App Flutter (http) ─────┘                    │
                                             ├── pg Pool (SSL) ──> Supabase PostgreSQL
                                             └── HTTPS ──> Supabase Storage (ảnh)
```

- Backend và hai app dùng chung một CSDL Supabase.
- Ảnh biên lai / sự cố lưu trên Supabase Storage, CSDL chỉ lưu URL.
- Render Free cấp domain HTTPS, tự cấp `PORT`.

## 7.2. Chuẩn bị Supabase

1. Tạo project Free, ghi lại `PROJECT_REF`, mật khẩu CSDL.
2. **SQL Editor** → dán `backend/schema.sql` → Run.
3. Dán tiếp `backend/seed.sql` → Run.
4. Kiểm tra nhanh:

```sql
SELECT count(*) FROM phong;      -- 60
SELECT count(*) FROM hop_dong;   -- 45
SELECT count(*) FROM hoa_don;    -- 270
```

5. **Storage** → tạo bucket `anh`, bật Public (hoặc dùng signed URL).
6. **Connect** → **Connection pooling** → **Session mode**, cổng `5432` → copy
   chuỗi kết nối. Không dùng Direct connection vì là IPv6.

## 7.3. Biến môi trường trên Render

| Biến | Giá trị |
|---|---|
| `DATABASE_URL` | Chuỗi Session pooler cổng 5432 |
| `JWT_SECRET` | Chuỗi ngẫu nhiên ≥ 32 ký tự, không commit |
| `JWT_HAN` | `7d` |
| `PGSSL` | `true` |
| `SUPABASE_URL` | `https://<PROJECT_REF>.supabase.co` |
| `SUPABASE_SERVICE_KEY` | Service role key (chỉ đặt trên server) |
| `SUPABASE_BUCKET` | `anh` |
| `NODE_ENV` | `production` |

## 7.4. Tạo Render Web Service

**Cách 1 - Blueprint (khuyến nghị):**

1. Render → **New → Blueprint**.
2. Chọn repo GitHub.
3. Render đọc `backend/render.yaml`, tạo service `rental-nhom555-api`.
4. Điền các biến `sync: false`, bấm **Apply**.

**Cách 2 - Thủ công:**

| Trường | Giá trị |
|---|---|
| Root Directory | `backend` |
| Runtime | Node |
| Build Command | `npm install` |
| Start Command | `node src/index.js` |
| Health Check Path | `/health` |
| Plan | Free |

## 7.5. Kiểm tra sau triển khai

```bash
curl https://rental-nhom555-api.onrender.com/health
```

Kỳ vọng:

```json
{ "ok": true, "ten": "555Rental API - Nhóm 555", "phien_ban": "1.0.0", "db": "ok" }
```

Kiểm tra thêm:

```bash
curl -i https://rental-nhom555-api.onrender.com/khu-tro
# 401 vì thiếu token

curl -X POST https://rental-nhom555-api.onrender.com/auth/dang-nhap \
  -H "Content-Type: application/json" \
  -d '{"email":"chutro@555rental.vn","matKhau":"123456"}'
# 200 + token
```

## 7.6. Lỗi thường gặp và cách xử lý

| Lỗi | Nguyên nhân | Cách sửa |
|---|---|---|
| `ENETUNREACH` / `ETIMEDOUT` | Dùng Direct connection IPv6 | Đổi sang Session pooler cổng 5432 |
| `self signed certificate` | Chưa bật SSL đúng | Đặt `PGSSL=true`; code dùng `rejectUnauthorized: false` |
| `password authentication failed` | Sai mật khẩu / sai user pooler | Copy lại nguyên chuỗi kết nối |
| `relation "..." does not exist` | Chưa chạy `schema.sql` | Chạy schema rồi seed trên đúng project |
| `/health` 200 nhưng `db` lỗi | Sai `DATABASE_URL` hoặc Supabase pause | Kiểm tra chuỗi, khôi phục project |
| Render 502 | Service chưa khởi động xong / crash | Xem Logs, kiểm tra `JWT_SECRET`, `DATABASE_URL` |
| Ảnh lỗi 500 `Chưa cấu hình SUPABASE...` | Thiếu biến Storage | Thêm `SUPABASE_URL`, `SUPABASE_SERVICE_KEY` |
| Render ngủ | Gói Free ngủ sau 15 phút | Gọi `/health` trước demo 3 phút |
| Supabase pause | Free pause sau 7 ngày không hoạt động | Vào dashboard khôi phục trước bảo vệ |

## 7.7. Bảo mật triển khai

- `.env` nằm trong `.gitignore`, repo chỉ có `.env.example`.
- `SUPABASE_SERVICE_KEY` chỉ đặt trên Render, không nhúng vào app.
- JWT secret riêng cho production, không dùng chuỗi mẫu.
- CORS bật; có thể giới hạn origin nếu chỉ phục vụ app.
- `helmet` không bắt buộc nhưng có thể thêm; hiện tại đã tắt `x-powered-by`.
- Mọi truy vấn dùng tham số, đã kiểm thử SQL injection.

## 7.8. Trạng thái triển khai

- **CSDL Supabase:** đã tạo project, chạy `schema.sql` + `seed.sql` thành công
  trên PostgreSQL 17 (Session pooler, region `ap-southeast-1`). Kiểm tra lại:
  60 phòng, 45 hợp đồng, 315 chỉ số, 270 hóa đơn, 1350 chi tiết, 234 thanh toán,
  3 khu trọ, 47 người dùng, 44 hóa đơn quá hạn.
- **Backend trên CSDL thật:** đã chạy smoke test 18/18 ca đạt ngay trên Supabase
  (health, đăng nhập 3 vai trò, 401/403, tìm phòng, hợp đồng, hóa đơn, báo cáo,
  chặn chỉ số lùi, SQL injection) — dữ liệu mẫu không bị thay đổi.
- **Render:** đã đặt biến môi trường cho service `rental-nhom555-api` bằng
  Render API rồi deploy lại. Bản mới nhất (`dep-dbqjhg3rjlhs73fveeug`, commit
  `68ffe36`) trạng thái `live`; đã bật `healthCheckPath=/health`.
- **Kiểm tra production sau deploy:**
  - `GET /health` → `200` `{"ok":true,"ten":"555Rental API - Nhóm 555",
    "phien_ban":"1.0.0",...,"db":"ok"}`.
  - `GET /phong` → `200` (danh sách phòng trống từ CSDL thật).
  - Đăng nhập `chutro@555rental.vn` → `200` + JWT; sai mật khẩu → `401`.
  - `GET /hoa-don?thang=2026-10` có token → `200`; thiếu token → `401`
    (`{"loi":"Thiếu token đăng nhập"}`).
  - `GET /bao-cao/doanh-thu` có token → `200`, số liệu khớp seed
    (3 khu trọ, phải thu/đã thu/còn nợ).
  - `GET /phong?dienTichTu=abc` → `400`; `GET /phong?limit=-5` → `200` và
    kẹp còn 1 phòng (không còn lỗi `500`).
  - `GET /hoa-don?trangThai=QUA_HAN` → `200`, 44 hóa đơn quá hạn.
  - `GET /nguoi-dung?vaiTro=NGUOI_THUE` bằng token chủ trọ → `200`, 45 người
    thuê (chủ trọ sở hữu cả 3 khu nên vẫn thấy đủ, không lộ dữ liệu khu khác).
  - `POST /hoa-don/phat-hanh?thang=2026-11` thiếu `khuTro` → `400` với thông
    báo "Thiếu tham số khuTro...".
- **Biến đã đặt trên Render** (giá trị thật chỉ nằm trong Environment, không
  commit): `NODE_ENV=production`, `PGSSL=true`, `JWT_HAN=7d`,
  `DATABASE_URL` (Session pooler cổng `5432`), `JWT_SECRET` (64 ký tự),
  `SUPABASE_BUCKET=anh`, `SUPABASE_URL`, `SUPABASE_SERVICE_KEY`.
- **Upload ảnh production:** `POST /upload/anh` (multipart field `anh`) trả
  `201` kèm URL public trên Supabase Storage (bucket `anh`), đã kiểm tra thực tế.
- Trước khi nộp: chạy checklist mục 14.4 và ghi ảnh chụp `/health` từ máy khác.

# 8. Kiểm thử backend

## 8.1. Cách chạy

Bộ kiểm thử end-to-end nằm trong repo tại `backend/test/`, dùng PGlite
(PostgreSQL nhúng) + socket server, chạy `schema.sql`, `seed.sql`, khởi động
Express trên cổng test rồi gọi API thật bằng `fetch`.

```bash
cd backend
npm install
npm test           # test:sql + test:api
```

GitHub Actions chạy lại toàn bộ bộ test mỗi lần push vào `main`
(`.github/workflows/backend-test.yml`). Kết quả lần chạy cuối: **88/88 ca đạt**.

## 8.2. Chín nhóm ca kiểm thử backend

88 ca được gom thành 9 nhóm kịch bản dưới đây; mỗi nhóm chạy nhiều khẳng định (`kiemTra`) trên cùng một luồng nghiệp vụ.

| # | Ca kiểm thử | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Đạt |
|---|---|---|---|---|---|
| 1 | Đăng nhập sai mật khẩu và gọi API không token | `chutro@555rental.vn` + `sai_mat_khau`; `GET /auth/toi` không header | `401` cho cả hai, không lộ email tồn tại | `401` + `{"loi":"Email hoặc mật khẩu không đúng"}`; `401` + `{"loi":"Thiếu token đăng nhập"}` | ✅ |
| 2 | Phân quyền sai vai trò | Token `NGUOI_THUE` gọi `GET /nguoi-dung`; token `QUAN_LY` gọi `PATCH /bieu-gia/1` và `GET /bao-cao/doanh-thu` | Tất cả `403`, kể cả khi app không ẩn nút | `403` + `{"loi":"Không có quyền thực hiện chức năng này"}` ở cả 3 request | ✅ |
| 3 | Không tìm thấy tài nguyên | `GET /khong-ton-tai`; `GET /hoa-don/999999` | `404` | `404` + `{"loi":"Không tìm thấy đường dẫn GET /khong-ton-tai"}`; hóa đơn `404` | ✅ |
| 4 | Chỉ số cuối nhỏ hơn chỉ số đầu | `phong_id=2`, `dien_cuoi=10`, chỉ số đầu thực tế lớn hơn | `400`, `chi_tiet.truong = "dien_cuoi"` | `400` + `chi_tiet {truong: "dien_cuoi", dien_dau: 1659, dien_cuoi: 10}` | ✅ |
| 5 | Ghi trùng chỉ số một tháng | Ghi lại `phong_id=1`, `thang=2026-11` lần 2 | `409`, không tạo bản ghi mới | `409` + `{"loi":"Phòng 101 đã ghi chỉ số tháng 2026-11"}` | ✅ |
| 6 | Phát hành hóa đơn hàng loạt | `POST /hoa-don/phat-hanh?thang=2026-11&khuTro=2` sau khi ghi đủ 15 chỉ số | `201`, tạo 15 hóa đơn, mỗi hóa đơn 5 khoản, tổng chi tiết = `tong_tien`, có cảnh báo bất thường | `201`, `so_hoa_don_da_tao=15`; 15 hóa đơn × 5 chi tiết; tổng khớp; `canh_bao_bat_thuong` có phần tử | ✅ |
| 7 | Phát hành lần 2 không nhân đôi | Gọi lại đúng tháng + khu | `201`, `so_hoa_don_da_tao=0`, `bo_qua` 15 | `201`, tạo 0, bỏ qua 15 với lý do “Đã có hóa đơn tháng này” | ✅ |
| 8 | Rollback khi lỗi giữa transaction | Tạo trigger tạm báo lỗi khi `UPDATE hoa_don`, gọi `PATCH /thanh-toan/:id/xac-nhan` | `500`; `thanh_toan.xac_nhan_boi` vẫn NULL | `500`; giao dịch vẫn NULL; sau khi bỏ trigger xác nhận lại `200` và cộng đúng tiền | ✅ |
| 9 | SQL injection ở tìm phòng | `GET /phong?khuVuc='; DROP TABLE phong; --` | `200`, bảng `phong` còn nguyên | `200`; `SELECT count(*) FROM information_schema.tables WHERE table_name='phong'` = 1 | ✅ |

## 8.3. Các nhóm kiểm thử khác đã chạy

- Đăng ký mới `201`, trùng email `409`, email quá 120 ký tự `400`.
- Token ký HS512 (khác thuật toán của hệ thống) bị từ chối `401`.
- Tham số tìm phòng sai (`dienTichTu=abc`) trả `400`; `limit` âm được kẹp về 1
  thay vì gây lỗi `500`.
- Tạo hợp đồng `201`, trùng phòng `409`, vượt sức chứa `400`, hủy hợp đồng
  trả phòng về `TRONG`; kích hoạt lại hợp đồng đã hủy `409`; sửa `ket_thuc`
  trước `bat_dau` `400`.
- Xóa phòng còn hợp đồng `409`; xóa khu còn phòng `409`.
- Phát hành hóa đơn bằng token người thuê `403`; thiếu `khuTro` `400` với
  thông báo rõ.
- Hóa đơn quá hạn được suy ra `QUA_HAN` khi đọc, kể cả khi cột `trang_thai`
  trong CSDL còn là `CHUA_THU` (không cần job cập nhật định kỳ).
- Xác nhận thanh toán lần 2 `409`; chuyển khoản thiếu ảnh `400`; gửi trùng
  giao dịch chờ `409`.
- Báo cáo công nợ, lấp đầy, doanh thu, tiêu thụ bất thường, tổng quan trả đúng
  cấu trúc; `QUAN_LY` không thấy doanh thu.
- Bảo vệ dữ liệu cá nhân: chủ trọ không thấy CCCD/SĐT của người thuê khu
  người khác; quản lý vẫn thấy toàn hệ thống.
- Trường không bắt buộc gửi chuỗi rỗng (`tien_ich`, `anh_url`) được lưu
  `null` thay vì báo lỗi `400`.

## 8.4. Minh chứng

- Kết quả console: `=== KẾT QUẢ: 88/88 đạt, 0 hỏng ===`.
- Kết quả GitHub Actions (workflow `Backend tests`) là minh chứng dạng văn bản,
  không cần chụp tay; có thể đối chiếu lại bằng `/health` và bộ Postman collection
  trong `backend/`.

## 8.5. Kiểm thử trên PostgreSQL thật (Supabase)

Ngày 11/11/2026, chạy `schema.sql` + `seed.sql` trên project Supabase của nhóm
rồi khởi động backend trỏ vào CSDL thật (SSL, Session pooler). Smoke test
**18/18 ca đạt**:

- `/health` trả `200` + `"db": "ok"`.
- Đăng nhập đủ 3 vai trò bằng tài khoản seed; thiếu token `401`, sai vai trò `403`.
- Đếm đúng dữ liệu: 3 khu, 9 phòng trống, 45 hợp đồng, ≥ 270 hóa đơn.
- Báo cáo doanh thu đúng cấu trúc; `QUAN_LY` bị `403`.
- `/hop-dong/cua-toi`, `/nhac-han` trả đúng cho người thuê.
- Chặn chỉ số cuối < đầu `400`; SQL injection ở tìm phòng không ảnh hưởng bảng.
- Sau khi chạy, số dòng `chi_so_dien_nuoc` vẫn là 315 → không phát sinh ghi rác.

# 9. Kiểm thử App Admin (26 ca)

> Thời điểm kiểm thử: **13–14/12/2026** (26 ca chạy ngày 13/12; ngày 14/12 quay video và kiểm lại API). Ngày **18/12/2026** cài lại APK ký khóa mới, kiểm tra đăng nhập và đối chiếu lại số liệu API.
> Môi trường: API Render `https://rental-nhom555-api.onrender.com/`, APK release `555Rental-Admin-v1.0.0.apk` (ký lại 17/12/2026 bằng khóa mới sau khi thu hồi khóa cũ bị lộ, build lại 18/12/2026 sau khi bỏ 2 dependency lifecycle không dùng; mã nguồn không đổi), `minSdk 24`.
> Thiết bị kiểm thử: **emulator Pixel 6 – Android 14 (API 34), 1080×2400, 420 dpi** (không phải điện thoại thật). Ảnh minh chứng nằm trong `docs/minh-chung/`.
> Các mã `400/401/403/404/409` được gọi thật bằng `curl.exe` trên API Render; các ca giao diện được thao tác trực tiếp trên app và chụp màn hình.

## 9.1. Bảng 26 ca kiểm thử

| Mã | Chức năng | Các bước thực hiện | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Đạt |
|---|---|---|---|---|---|---|
| **TC-A01** | Đăng nhập đúng, lưu phiên | 1. Mở app<br>2. Nhập email/mật khẩu chủ trọ<br>3. Bấm Đăng nhập<br>4. Thoát app rồi mở lại | `chutro@555rental.vn` / `123456` | Vào Tổng quan; token + vai trò `CHU_TRO` được lưu; mở lại app không phải đăng nhập | `POST /auth/dang-nhap` → `200`, `vai_tro = CHU_TRO`, token 243 ký tự; app chuyển sang `MainActivity`. Sau `am force-stop` rồi mở lại vẫn vào thẳng Tổng quan. Ảnh `02-dang-nhap.png` | ✅ |
| **TC-A02** | Đăng nhập sai mật khẩu | 1. Nhập đúng email<br>2. Nhập sai mật khẩu<br>3. Bấm Đăng nhập | `chutro@555rental.vn` / `sai123` | Không vào được app; hiện “Email hoặc mật khẩu không đúng.”; form giữ nguyên | API → `401` `{"loi":"Email hoặc mật khẩu không đúng"}`; app hiện dòng đỏ `txt_loi` đúng câu trên, ở lại màn đăng nhập | ✅ |
| **TC-A03** | Drawer của chủ trọ | 1. Đăng nhập `chutro`<br>2. Mở drawer<br>3. Đếm các mục | Tài khoản `CHU_TRO` | Drawer có 10 mục: Tổng quan, Khu trọ, Phòng, Hợp đồng, Ghi chỉ số, Hóa đơn, Thanh toán, Sự cố, Lịch xem, Báo cáo + nhóm Tài khoản | Drawer hiện đủ 10 mục nghiệp vụ, kèm Địa chỉ API và Đăng xuất; header ghi “Chủ trọ · toàn quyền”, email `chutro@555rental.vn` | ✅ |
| **TC-A04** | Phân quyền `QUAN_LY` | 1. Đăng xuất<br>2. Đăng nhập `quanly@555rental.vn`<br>3. Quan sát drawer<br>4. Gọi báo cáo doanh thu bằng token này | `quanly@555rental.vn` / `123456` | Drawer chỉ còn Ghi chỉ số, Sự cố, Địa chỉ API, Đăng xuất; API doanh thu trả `403` | Drawer đúng 4 mục, header ghi “Quản lý khu trọ” (ảnh `04-drawer-quan-ly.png`); `GET /bao-cao/doanh-thu` → `403` “Không có quyền thực hiện chức năng này” | ✅ |
| **TC-A05** | Tổng quan số liệu | 1. Đăng nhập `chutro`<br>2. Quan sát 6 thẻ số liệu | Dữ liệu thật 13/12/2026 | Tổng phòng 60, đã thuê 45, trống 9, đang sửa 6; sự cố mới 5, đang xử lý 4 | Hiện đúng 60 / 45 / 9 / 6 và 5 / 4; “Hóa đơn tháng này” = 0 đ vì tháng 12/2026 chưa phát hành. Ảnh `03-tong-quan.png` chụp ngày 13/12. Đối chiếu lại API ngày 17/12/2026: phòng vẫn 60 / 45 / 9 / 6, sự cố mới tăng lên 8 và đang xử lý 4 (do các lần kiểm thử/gửi sự cố sau ngày 13/12) | ✅ |
| **TC-A06** | Danh sách khu trọ + biểu giá | 1. Mở Khu trọ<br>2. Quan sát 3 thẻ khu | Dữ liệu thật | 3 khu × 20 phòng; mỗi khu hiện địa chỉ, tiện ích, tình trạng “Trống 3 · Đã thuê 15”, biểu giá riêng | Đúng 3 khu: Bình Thạnh (3.800đ/kWh – 18.000đ/m³), Thủ Đức (3.500 – 16.000), Gò Vấp (4.000 – 20.000); tổng 60 phòng, 45 đã thuê | ✅ |
| **TC-A07** | Thêm phòng mới | 1. Mở Phòng → nút **+**<br>2. Chọn khu Bình Thạnh, nhập số phòng `P999`, diện tích `25`, sức chứa `2`, giá `3000000`<br>3. Bấm Lưu | `so_phong=P999`, `dien_tich=25`, `suc_chua=2`, `gia_thue=3000000`, trạng thái Trống | Tạo thành công, thẻ P999 xuất hiện đầu danh sách với trạng thái “Trống” | `POST /phong` → `201`; danh sách hiện “Phòng P999 · Khu trọ 555 Bình Thạnh · 25 m² · 2 người · 3.000.000 đ/tháng · Trống”. Ảnh `15-lien-thong-admin.png` | ✅ |
| **TC-A08** | Validate form thêm phòng | 1. Mở Phòng → **+**<br>2. Bỏ trống số phòng, diện tích, sức chứa, giá thuê<br>3. Bấm Lưu | Chuỗi rỗng ở cả 4 ô | Không gọi API; báo đỏ đúng 4 ô | App `setError` 4 ô: “Nhập số phòng”, “Diện tích phải lớn hơn 0”, “Sức chứa tối thiểu 1 người”, “Giá thuê phải lớn hơn 0”; dialog giữ nguyên | ✅ |
| **TC-A09** | Xóa phòng | 1. Bấm XÓA trên thẻ P999<br>2. Đọc hộp thoại<br>3. Bấm XÓA xác nhận | Phòng P999 (chưa có hợp đồng/chỉ số) | Hỏi xác nhận, nêu điều kiện chỉ xóa phòng chưa có hợp đồng và chỉ số; xóa xong thẻ biến mất | Hộp thoại: “Xóa phòng P999? Chỉ xóa được phòng chưa có hợp đồng và chỉ số.”; xác nhận → `DELETE /phong/{id}` `200`, danh sách còn 60 phòng | ✅ |
| **TC-A10** | Trạng thái rỗng của Ghi chỉ số | 1. Mở Ghi chỉ số<br>2. Nhập tháng `2026-12`<br>3. Bấm tìm | `thang=2026-12` (chưa có chỉ số) | Hiện khối rỗng có icon và câu “Chưa ghi chỉ số cho tháng này.”, không lỗi trắng màn hình | Tại thời điểm kiểm thử, `GET /chi-so-dien-nuoc?thang=2026-12` → `[]`; app hiện `khoi_rong` + `txt_rong` đúng câu trên, nền và nút “GHI CHỈ SỐ” vẫn hiển thị (sau đó TC-A12 và lúc quay video đã ghi thêm chỉ số nên gọi lại hiện tại sẽ thấy 3 bản ghi – xem Ghi chú kiểm thử) | ✅ |
| **TC-A11** | Prefill chỉ số đầu kỳ | 1. Mở hộp thoại Ghi chỉ số<br>2. Chọn phòng 101 · Bình Thạnh<br>3. Quan sát ô đầu kỳ và dòng gợi ý | Phòng 101, tháng `2026-12` | Điện đầu = 1919, nước đầu = 180 (lấy từ chỉ số cuối tháng 10); có dòng “Tiêu thụ dự kiến” | API `GET /chi-so-dien-nuoc?phong=1` trả bản ghi gần nhất 2026-10 (1919/180); app điền sẵn 1919 và 180, gợi ý “Chỉ số đầu lấy từ Tháng 10/2026…”. Ảnh `05-ghi-chi-so.png` chụp lúc đã nhập điện cuối `2100`, nước cuối `190` (trạng thái dùng lại cho TC-A25): ô đầu kỳ vẫn 1919 / 180, dòng “Tiêu thụ dự kiến” hiện 181 kWh – 10 m³ | ✅ |
| **TC-A12** | Ghi chỉ số thành công | 1. Nhập điện cuối `2500`, nước cuối `190`<br>2. Bấm Lưu | `phong=101`, `thang=2026-12`, `dien_cuoi=2500`, `nuoc_cuoi=190` | Lưu thành công, danh sách tháng 12 có bản ghi, tiêu thụ 581 kWh – 10 m³ | `POST /chi-so-dien-nuoc` → `201`; thẻ hiện “Điện: 1919 → 2500, Nước: 180 → 190, Tiêu thụ 581 kWh · 10 m³, Ghi bởi Nguyễn Văn Chủ”; dòng “Tiêu thụ dự kiến” trước khi lưu cũng hiện **581 kWh – 10 m³**; ảnh `07-canh-bao-tang-vot.png` chụp **sau khi lưu** (hộp thoại cảnh báo nổi trên danh sách, thẻ phía sau hiện 1919 → 2500). Con số **181 kWh** chỉ xuất hiện ở TC-A25 khi nhập `2100` | ✅ |
| **TC-A13** | Cảnh báo tiêu thụ bất thường | 1. Lưu chỉ số điện tăng mạnh (581 kWh so với trung bình 164)<br>2. Quan sát hộp thoại | `phong=101`, `thang=2026-12`, `dien_cuoi=2500` | Sau khi lưu hiện hộp thoại “Cảnh báo tiêu thụ bất thường” kèm số liệu | Hộp thoại hiện “Điện tháng 2026-12 tăng 254% so với trung bình 3 tháng trước; Tiêu thụ tháng này: 581 kWh; Trung bình 3 tháng: 164 kWh; Tăng: 254,3%”. Ảnh `07-canh-bao-tang-vot.png` | ✅ |
| **TC-A14** | Chặn điện cuối nhỏ hơn đầu | 1. Mở Ghi chỉ số<br>2. Chọn phòng, tháng `2026-11`<br>3. Nhập điện đầu `900`, cuối `100`<br>4. Bấm Lưu | `dien_dau=900`, `dien_cuoi=100` | Backend trả `400`; ô Điện cuối viền đỏ, đúng thông báo, không ghi dữ liệu | API → `400` `{"loi":"Chỉ số cuối phải ≥ chỉ số đầu","chi_tiet":{"truong":"dien_cuoi",...}}`; app `setError` đúng ô “Chỉ số cuối phải ≥ chỉ số đầu”, dialog không đóng. Ảnh `06-loi-400-dien-cuoi.png` | ✅ |
| **TC-A15** | Danh sách hóa đơn + lọc | 1. Mở Hóa đơn<br>2. Chọn khu Bình Thạnh, tháng `2026-10`<br>3. Bấm xem | `khuTro=1`, `thang=2026-10` | Danh sách 15 hóa đơn của khu, có trạng thái và số còn nợ | `GET /hoa-don?khuTro=1&thang=2026-10` trả 15 hóa đơn; app hiện đúng danh sách, mỗi thẻ có badge trạng thái (Quá hạn / Chưa thu / Một phần) | ✅ |
| **TC-A16** | Phát hành hóa đơn hàng loạt | 1. Mở Hóa đơn<br>2. Bấm PHÁT HÀNH, trong hộp thoại chọn khu Bình Thạnh và tháng `2026-10`<br>3. Bấm Phát hành | `thang=2026-10`, `khuTro=1` | Tạo cho phòng đủ điều kiện, bỏ qua phòng đã có hóa đơn hoặc thiếu chỉ số; hiện hộp thoại kết quả | Hộp thoại “Kết quả phát hành Tháng 10/2026: Đã tạo 0 hóa đơn – Tổng tiền 0 đ – Bỏ qua 15 phòng” (15 hợp đồng hiệu lực của khu Bình Thạnh). Ảnh `08-phat-hanh-hoa-don.png`: bộ lọc phía sau đang để “Tất cả khu” vì hộp thoại phủ lên; khu chọn nằm trong hộp thoại | ✅ |
| **TC-A17** | Chặn tháng sai định dạng | 1. Gọi phát hành với `thang=2026-13` (curl) | `thang=2026-13` | Bị chặn `400`, không tạo hóa đơn | `POST /hoa-don/phat-hanh` → `400` “Thiếu hoặc sai tham số thang (YYYY-MM)”; app cũng kiểm tra `\d{4}-(0[1-9]`\|`1[0-2])` trước khi gọi | ✅ |
| **TC-A18** | Chi tiết hóa đơn | 1. Chạm hóa đơn Phòng 101 · Khu trọ 555 Thủ Đức, tháng 10/2026<br>2. Quan sát các khoản, chỉ số và lịch sử thanh toán | Hóa đơn id 91 (phòng 101, khu Thủ Đức, tháng `2026-10`) | Hiện tiền phòng, điện, nước, rác, gửi xe; chỉ số đầu–cuối; lịch sử thanh toán | Màn chi tiết hiện 5 khoản: Tiền phòng 2.650.000 + Tiền điện 392.000 (SL 112) + Tiền nước 160.000 (SL 10) + Phí rác 25.000 + Phí gửi xe 90.000 = **3.317.000 đ**; chỉ số điện 2443 → 2555 (112 kWh), nước 234 → 244 (10 m³); lịch sử thanh toán 1.658.500 đ lúc 17:00 ngày 08/11/2026 (Chuyển khoản · Đã xác nhận); đã thu 1.658.500 đ, còn nợ 1.658.500 đ, trạng thái Quá hạn. Số liệu khớp `GET /hoa-don/91` ngày 17/12/2026. Ảnh `09-chi-tiet-hoa-don.png` | ✅ |
| **TC-A19** | Thanh toán + xem biên lai | 1. Mở Thanh toán<br>2. Chọn giao dịch chờ<br>3. Bấm XEM BIÊN LAI | Giao dịch id 236 (hóa đơn 91, 1.658.500 đ, có `anh_bien_lai`) | Danh sách có giao dịch chờ; bấm xem mở dialog ảnh biên lai tải từ Supabase | Danh sách 5 giao dịch “Chờ xác nhận”; dialog “Biên lai thanh toán” hiển thị đúng ảnh PNG đã tải lên (SHA-256 trùng file gốc). Ảnh `10-thanh-toan-bien-lai.png` | ✅ |
| **TC-A20** | Xác nhận giao dịch không tồn tại | 1. Gọi `PATCH /thanh-toan/999999/xac-nhan` bằng token chủ trọ | id `999999` | `404`, không thay đổi dữ liệu | API → `404` “Không tìm thấy giao dịch thanh toán”; app hiện Toast lỗi và giữ nguyên danh sách | ✅ |
| **TC-A21** | Sự cố: nhận xử lý | 1. Mở Sự cố<br>2. Bấm NHẬN XỬ LÝ trên thẻ “Hỏng điện”<br>3. Đọc hộp thoại (không xác nhận) | Sự cố phòng 101, trạng thái Mới | Hỏi xác nhận trước khi đổi trạng thái Mới → Đang xử lý | Hộp thoại “Cập nhật sự cố – Nhận xử lý sự cố này?” với HỦY / ĐỒNG Ý; danh sách có 5 sự cố Mới và 4 Đang xử lý. Ảnh `11-su-co.png` | ✅ |
| **TC-A22** | Báo cáo doanh thu | 1. Mở Báo cáo<br>2. Đọc 4 thẻ doanh thu (app tự lấy kỳ 6 tháng gần nhất)<br>3. Quan sát biểu đồ cột | `tuThang=2026-07&denThang=2026-12` (kỳ 6 tháng gần nhất; hiện có dữ liệu 07–10) | Phải thu 672.161.600 đ; đã thu 494.408.000 đ; còn nợ 177.753.600 đ; 180 hóa đơn; lấp đầy 45/60; biểu đồ cột T07–T10 | App hiện đúng 4 con số và “Tỷ lệ lấp đầy 45/60”; biểu đồ cột nhóm 4 tháng T07–T10 và biểu đồ tròn cơ cấu lấp đầy. Lưu ý: 4 thẻ doanh thu lấy **cả kỳ 6 tháng**, không lọc riêng tháng 10; nút chọn tháng chỉ đổi khối “tiêu thụ bất thường”. Ảnh `12-bao-cao.png` | ✅ |
| **TC-A23** | Công nợ + cảnh báo bất thường | 1. Cuộn xuống khối Công nợ (toàn bộ, không lọc tháng)<br>2. Bấm chọn tháng `2026-10` ở khối tiêu thụ bất thường | Công nợ gọi `/bao-cao/cong-no` không tham số; bất thường dùng `thang=2026-10` | Tổng còn nợ 216.141.000 đ (74 hóa đơn); danh sách 5 phòng tiêu thụ bất thường | App hiện “Tổng còn nợ: 216.141.000 đ”, “Quá hạn trên 10 ngày: 216.141.000 đ”, “74 hóa đơn còn nợ”; 5 phòng: 110 (+218,8%), 108 (+218,0%), 106 (+217,3%), 115 (+216,9%), 101 (+159,5%). Ảnh `12-bao-cao.png` (doanh thu + biểu đồ) và `12b-bao-cao-cong-no.png` (khối Công nợ 216.141.000 đ / 74 hóa đơn / 5 phòng quá hạn; khối Tiêu thụ bất thường đang chọn Tháng 11/2026 báo “Không phát hiện bất thường” – đúng vì `/bao-cao/tieu-thu-bat-thuong?thang=2026-11` trả `[]`). Đối chiếu API ngày 17/12/2026: `/bao-cao/cong-no` tổng 216.141.000 đ / 74 hóa đơn (25 + 27 + 22), danh sách 2026-10 đúng 5 phòng trên | ✅ |
| **TC-A24** | Mất mạng + Thử lại | 1. Bật chế độ máy bay<br>2. Kéo xuống tải lại<br>3. Tắt chế độ máy bay, bấm THỬ LẠI | Không có mạng | Hiện trạng thái lỗi có nút Thử lại, app không văng; có mạng tải lại bình thường | `ApiCallback` bắt `UnknownHostException` → hiện icon cảnh báo, câu “Không tìm thấy máy chủ. Kiểm tra địa chỉ API trong phần Cài đặt.” và nút THỬ LẠI; bật mạng lại bấm THỬ LẠI → danh sách tải đủ. Ảnh `13-mat-mang.png` | ✅ |
| **TC-A25** | Xoay ngang giữ nguyên dữ liệu dialog | 1. Mở dialog Ghi chỉ số, chọn phòng 101, nhập 2100/190<br>2. Xoay ngang<br>3. Xoay dọc lại | `dien_cuoi=2100`, `nuoc_cuoi=190` | Hộp thoại không bị cắt cụt; các giá trị đã nhập còn nguyên | Bản ngang dùng `layout-land/dialog_chi_so.xml` dồn 4 ô vào một hàng; app lưu tạm giá trị, mở lại hộp thoại theo hướng mới và điền lại 1919 / 2100 / 180 / 190, dòng gợi ý “Giữ nguyên chỉ số vừa nhập sau khi xoay màn hình”. Ảnh `14-xoay-ngang.png` | ✅ |
| **TC-A26** | Đăng xuất | 1. Mở drawer<br>2. Bấm Đăng xuất<br>3. Xác nhận | — | Hỏi xác nhận, xóa token, quay về màn đăng nhập | Hộp thoại “Đăng xuất – Bạn có chắc muốn đăng xuất khỏi 555Rental Admin?”; xác nhận → về `LoginActivity`, form trống, API token bị xóa | ✅ |

## 9.2. Ảnh minh chứng

| Ca | Ảnh đã chụp |
|---|---|
| TC-A01, TC-A05 | `02-dang-nhap.png`, `03-tong-quan.png` |
| TC-A03 | Không có ảnh riêng; drawer chủ trọ đã kiểm tra trực tiếp trên app (video chỉ mở drawer `quanly` ở cảnh 12) |
| TC-A04 | `04-drawer-quan-ly.png` |
| TC-A07 | `15-lien-thong-admin.png` |
| TC-A11 | `05-ghi-chi-so.png` |
| TC-A12 | `07-canh-bao-tang-vot.png` (thẻ phía sau hiện 1919 → 2500, 581 kWh) |
| TC-A13 | `07-canh-bao-tang-vot.png` |
| TC-A14 | `06-loi-400-dien-cuoi.png` |
| TC-A16 | `08-phat-hanh-hoa-don.png` |
| TC-A18 | `09-chi-tiet-hoa-don.png` |
| TC-A19 | `10-thanh-toan-bien-lai.png` |
| TC-A21 | `11-su-co.png` |
| TC-A22 | `12-bao-cao.png` |
| TC-A23 | `12-bao-cao.png`, `12b-bao-cao-cong-no.png` (chụp bổ sung 18/12/2026) |
| TC-A24 | `13-mat-mang.png` |
| TC-A25 | `14-xoay-ngang.png` |

## 9.3. Ghi chú kiểm thử

- Dữ liệu thật tại thời điểm kiểm thử: 3 khu / 60 phòng (45 đã thuê, 9 trống, 6 đang sửa), 45 hợp đồng, 270 hóa đơn (2026-05 → 2026-10), 12 sự cố (5 mới, 4 đang xử lý, 3 đã xử lý), 5 giao dịch chờ xác nhận.
- Để minh hoạ luồng “xem biên lai”, nhóm tạo **một giao dịch demo** id 236 cho hóa đơn 91 với ảnh biên lai tự vẽ có ghi “ẢNH DEMO – ĐỒ ÁN INT4211 NHÓM 555”; giao dịch này **chưa được xác nhận** nên không làm thay đổi số liệu doanh thu trong báo cáo.
- Chỉ số tháng `2026-12` là các bản ghi demo: phòng 101 (1919→2500, 180→190) ghi ngày 13/12 phục vụ TC-A12/TC-A13; phòng 102 (1760→2100, 188→198) và 103 (1850→2300, 188→198) ghi ngày 14/12 khi quay video. Các tháng 2026-08/09/10 vẫn giữ nguyên 45 bản ghi mỗi tháng.
- TC-A10 ghi `[]` đúng thời điểm 13/12; hiện gọi lại `GET /chi-so-dien-nuoc?thang=2026-12` thấy 3 bản ghi demo nêu trên, không phải lỗi.
- Số liệu TC-A22/TC-A23 đã kiểm lại ngày 14/12/2026 khớp API: `/bao-cao/doanh-thu?tuThang=2026-07&denThang=2026-12` trả `tong` 672.161.600 / 494.408.000 / 177.753.600 / 180 hóa đơn; `/bao-cao/cong-no` (không tham số) trả 216.141.000 đ / 74 hóa đơn. Tham số `thang` của `/bao-cao/doanh-thu` chỉ lọc `theo_thang`, không lọc `tong`/`theo_khu`, nên app dùng `tuThang`/`denThang` cho kỳ báo cáo 6 tháng.
- Phòng `P999` được thêm rồi xóa ngay trong cùng buổi để chứng minh liên thông Admin → Client, nên số phòng cuối cùng vẫn là 60.
- Toàn bộ thao tác giao diện chạy trên **emulator Pixel 6 – Android 14 (API 34)**; không có điện thoại thật trong nhóm. Các mã lỗi API được kiểm tra độc lập bằng `curl.exe`.
- **Thay khóa ký APK (17/12/2026):** khóa ký cũ từng bị commit nhầm vào lịch sử Git nên đã bị thu hồi: purge toàn bộ lịch sử, thêm đúng `.gitignore` (`admin-android/keystore/`, `admin-android/keystore.properties`), tạo khóa mới (mật khẩu ngẫu nhiên chỉ lưu ngoài repo trong `keystore.properties`), rồi build lại và ký lại APK. Ngày 18/12/2026 build lại lần nữa sau khi bỏ 2 dependency `lifecycle-viewmodel`/`lifecycle-livedata` không dùng (mã nguồn không đổi), gỡ bản cũ và cài lại trên emulator, đăng nhập `chutro` thành công, không còn trắng màn hình. Máy/emulator nào đã cài bản ký khóa cũ phải `adb uninstall com.nhom555.rentaladmin` trước khi cài bản mới.
- **Chụp bổ sung 18/12/2026:** thay `02-dang-nhap.png` (ảnh cũ là màn hình chờ của launcher) bằng ảnh đăng nhập thật đã nhập `chutro@555rental.vn`; bổ sung `12b-bao-cao-cong-no.png` cho TC-A23. Ảnh `05-ghi-chi-so.png` giữ trạng thái đã nhập 2100/190 như mô tả TC-A11/TC-A25; ảnh `09-chi-tiet-hoa-don.png` là hóa đơn id 91 Thủ Đức khớp TC-A18.
- **Đối chiếu API ngày 17/12/2026:** `/health` → `200` (`"db":"ok"`); đăng nhập `chutro` → token 243 ký tự; `/bao-cao/tong-quan` → phòng 60/45/9/6, sự cố mới 8, đang xử lý 4; `/bao-cao/doanh-thu?tuThang=2026-07&denThang=2026-12` → 672.161.600 / 494.408.000 / 177.753.600 / 180; `/bao-cao/cong-no` → 216.141.000 đ / 74 hóa đơn (25 + 27 + 22); `/bao-cao/tieu-thu-bat-thuong?thang=2026-10` → đúng 5 phòng 110, 108, 106, 115, 101; token `quanly` gọi `/bao-cao/doanh-thu` → `403`. Sự cố mới tăng từ 5 (13/12) lên 8 (17/12) do dữ liệu phát sinh trong các lần kiểm thử sau; ảnh `03-tong-quan.png` vẫn là ảnh chụp ngày 13/12.

# 10. Kiểm thử App Client (10 ca + 21 test tự động)

> Thời điểm kiểm thử: **17–18/11/2026** cho bảng API và 21 test tự động; ảnh và video minh chứng được chụp/quay lại trên bản build ngày **14–16/12/2026**.
> Môi trường: API Render `https://rental-nhom555-api.onrender.com`, app Flutter build release `555Rental-Khach-v1.0.0.apk`, Flutter 3.47.3 / Dart 3.13.3.
> Thiết bị: **emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi**; nhóm không có điện thoại thật nên báo cáo ghi đúng là emulator.
> Các kết quả API dưới đây được gọi thật bằng `curl.exe`; các ca giao diện được đối chiếu với mã nguồn, `flutter test` và ảnh trong `docs/minh-chung/` (tên ảnh ghi ngay trong cột “Kết quả thực tế”).

## 10.1. Bảng 10 ca kiểm thử chức năng

| Mã | Chức năng | Các bước thực hiện | Dữ liệu vào | Kết quả mong đợi | Kết quả thực tế | Đạt |
|---|---|---|---|---|---|---|
| **TC-C01** | Đăng nhập đúng, lưu phiên | 1. Mở app<br>2. Nhập email/mật khẩu người thuê<br>3. Bấm Đăng nhập<br>4. Thoát app rồi mở lại | `nguoithue01@555rental.vn` / `123456` | Vào Trang chủ; token + vai trò `NGUOI_THUE` được lưu; mở lại app không phải đăng nhập | `POST /auth/dang-nhap` → `200`, token dài 243 ký tự, `vai_tro = NGUOI_THUE`, `id = 3`; app lưu token vào `shared_preferences` và chuyển `HomeShell` (ảnh `client-01-dang-nhap.png`) | ✅ |
| **TC-C02** | Đăng nhập sai mật khẩu | 1. Nhập đúng email<br>2. Nhập `sai123`<br>3. Bấm Đăng nhập | `nguoithue01@555rental.vn` / `sai123` | Ở lại màn đăng nhập, hiện “Email hoặc mật khẩu không đúng.”, không bị coi là hết phiên | API → `401` `{"loi":"Email hoặc mật khẩu không đúng"}`. `ApiService` chỉ ném `PhienHetHanException` khi **đang có token**, nên app hiện đúng thông điệp backend và giữ form (ảnh `client-02-sai-mat-khau.png`) | ✅ |
| **TC-C03** | Validate form đăng nhập/đăng ký | 1. Bỏ trống email + mật khẩu → bấm Đăng nhập<br>2. Nhập `abc` / `123`<br>3. Mở Đăng ký, nhập mật khẩu `123456`, nhập lại `654321` → bấm Tạo tài khoản | Chuỗi rỗng; `abc`; `123`; `123456` / `654321` | Không gọi API; báo đúng “Vui lòng nhập email”, “Email không đúng định dạng”, “Mật khẩu phải có ít nhất 6 ký tự”, “Mật khẩu nhập lại không khớp” | 4 widget test trong `test/login_screen_test.dart` đều pass; validator chặn trước khi gọi API (ảnh `client-03-validate.png`) | ✅ |
| **TC-C04** | Tìm phòng + bộ lọc | 1. Mở tab Tìm phòng<br>2. Nhập `Bình Thạnh`, bấm Lọc<br>3. Mở bộ lọc, nhập giá đến `3000000`<br>4. Bấm Xóa lọc | `khuVuc=Bình Thạnh&trangThai=TRONG&limit=3`; `giaDen=3000000`; `giaTu=-1` | Có kết quả đúng khu; lọc dưới 3 triệu trả rỗng và hiện màn “Không tìm thấy phòng phù hợp”; giá âm bị chặn | `khuVuc=Bình Thạnh` → 3 phòng, `tong_so=3`; `giaDen=3000000` → `[]` → `MucRong` + nút “Xóa bộ lọc”; `giaTu=-1` (gọi API trực tiếp) → `400` “Giá từ phải lớn hơn hoặc bằng 0”. App gửi `limit=60`; backend mặc định 50 khi không truyền, tối đa 100 (ảnh `client-04-tim-phong.png`) | ✅ |
| **TC-C05** | Chi tiết phòng + đặt lịch | 1. Chạm phòng 117<br>2. Chọn ngày mai, giờ 09:00<br>3. Gửi yêu cầu<br>4. Thử đặt với thời gian `2020-01-01` | `phong_id=17`, `thoi_gian` tương lai; sau đó thời gian quá khứ | Chi tiết hiện ảnh, giá, tiện ích, chủ trọ; đặt thành công tạo lịch `CHO_XAC_NHAN` và quay lại danh sách; thời gian quá khứ bị chặn | `GET /phong/17` → `200` kèm `ten_chu_tro`, `sdt_chu_tro`; `GET /phong/99999` → `404` “Không tìm thấy phòng”; `POST /lich-xem-phong` → `201` (id 12 tại thời điểm kiểm thử); thời gian quá khứ → `400` “Thời gian xem phòng phải ở tương lai” (ảnh `client-05-chi-tiet-phong.png`, `client-05b-dat-lich.png`) | ✅ |
| **TC-C06** | Hủy lịch + Hoàn tác | 1. Mở Lịch xem phòng<br>2. Bấm Hủy lịch → Hủy lịch trong hộp thoại<br>3. Bấm Hoàn tác trên SnackBar<br>4. Thử hủy lịch đã xác nhận | Lịch id 11 (`CHO_XAC_NHAN`); lịch id 1 (`DA_XAC_NHAN`) | Hủy thành công, danh sách tải lại, SnackBar 6 giây có Hoàn tác; hoàn tác tạo lại lịch; lịch đã xác nhận không hủy được | `DELETE /lich-xem-phong/11` → `200` `{"da_huy":true,...}`; `POST /lich-xem-phong` cùng phòng/thời gian → `201` id 13 (đúng luồng Hoàn tác); gửi trùng khung giờ → `409` “Khung giờ này đã có người đặt lịch xem”; `DELETE /lich-xem-phong/1` và id `99999` → `404` “Không tìm thấy lịch xem đang chờ xác nhận của bạn” (ảnh `client-06-hoan-tac.png`) | ✅ |
| **TC-C07** | Hóa đơn + thanh toán biên lai | 1. Mở tab Hóa đơn<br>2. Mở hóa đơn tháng 10<br>3. Bấm Gửi xác nhận thanh toán<br>4. Chọn ảnh biên lai, gửi<br>5. Gửi lại lần 2 | Hóa đơn id 1, còn nợ `1904800`; ảnh PNG | Chi tiết hiện 5 khoản, chỉ số điện 1637→1919, nước 174→180, lịch sử thanh toán; gửi ảnh `201` và lưu URL Supabase; gửi lần 2 bị chặn | `GET /hoa-don/cua-toi` → `200`, `chi_tiet` 5 dòng, tiêu thụ điện `282 kWh`, nước `6 m³`; `POST /thanh-toan` (multipart, ảnh) trước đó → `201`, `anh_bien_lai` là URL `.../bien-lai/...`; gửi thêm khi còn giao dịch chờ → `409` “Hóa đơn đang có giao dịch chờ chủ trọ xác nhận”; app còn khóa nút bằng cờ `_dangGui` (ảnh `client-07-hoa-don.png`, `client-08-thanh-toan.png`) | ✅ |
| **TC-C08** | Cảnh báo hợp đồng ≤ 30 ngày | 1. Mở Hợp đồng thuê<br>2. Quan sát thanh tiến trình và khối cảnh báo<br>3. Kiểm tra trên dữ liệu thật (hợp đồng id 1) | Hợp đồng id 1: `2026-01-01` → `2026-12-31` | Hợp đồng còn ≤ 30 ngày hiện khối cam + “còn N ngày”; còn trên 30 ngày thì không cảnh báo; quá hạn hiện khối đỏ | API trả `so_ngay_con_lai=15` (kiểm tra 16/12/2026, ảnh `client-09-hop-dong.png`) → app hiện thanh tiến trình màu cam, dòng “còn 15 ngày” và khối cảnh báo “Hợp đồng sắp hết hạn (còn 15 ngày)…”. Unit test `HopDong` với `so_ngay_con_lai=20` cho `sapHetHan=true`; `contracts_screen.dart` dùng ngưỡng `0..30` | ✅ |
| **TC-C09** | Báo sự cố kèm ảnh + theo dõi | 1. Tab Sự cố → Báo sự cố<br>2. Chọn phòng 101, loại “Hỏng điện”, mô tả, chọn ảnh<br>3. Gửi<br>4. Thử báo sự cố cho phòng 102 | `phong_id=1` (có hợp đồng hiệu lực); `phong_id=2` (không thuê) | Gửi thành công `201`, ảnh lên Supabase, tab hiện timeline “Đã gửi”; phòng không thuê bị `403` | `POST /bao-su-co` multipart → `201`, `anh_url = .../su-co/...`; JSON không ảnh → `201` id 11; `phong_id=2` → `403` “Bạn không có hợp đồng hiệu lực ở phòng này”; form chỉ cho chọn phòng từ `GET /hop-dong/cua-toi` (ảnh `client-10-su-co.png`, `client-10b-bao-su-co.png`) | ✅ |
| **TC-C10** | Nhắc hạn + xử lý lỗi phiên/mạng | 1. Mở chuông nhắc hạn<br>2. Tắt Wi-Fi, kéo xuống tải lại<br>3. Bật Wi-Fi, bấm Thử lại<br>4. Gọi API bằng token rỗng/token rác | Token rỗng; `tokenrac`; không có mạng | Nhắc hạn hiện hóa đơn quá hạn (34 ngày khi chụp ảnh 14/12, 36 ngày khi kiểm tra 16/12); mất mạng hiện banner + nút Thử lại, app không văng; token sai bị đẩy về đăng nhập | `GET /nhac-han` → `200` `so_ngay_con_lai=-36` (16/12/2026), 1 hóa đơn; `GET /hoa-don/cua-toi` không token → `401` “Thiếu token đăng nhập”; token rác → `401` “Token không hợp lệ hoặc đã hết hạn”; `api_service.dart` bắt `SocketException`/`TimeoutException` và hiển thị thông điệp thân thiện (ảnh `client-11-mat-mang.png`) | ✅ |

## 10.2. Bảng 21 test tự động (`flutter test`)

Chạy:

```powershell
cd client-flutter
flutter test
# 00:00 +21: All tests passed!
```

| # | Tệp | Tên test | Nội dung kiểm tra | Kết quả |
|---|---|---|---|---|
| 1 | `dinh_dang_test.dart` | định dạng tiền VND | `3809600 → 3.809.600 đ`, `null → 0 đ` | ✅ |
| 2 | `dinh_dang_test.dart` | rút gọn triệu/tỷ | `2500000 → 2.5 triệu`, `1.2 tỷ`, `45 nghìn` | ✅ |
| 3 | `dinh_dang_test.dart` | ngày dd/MM/yyyy | `DateTime(2026,10,10) → 10/10/2026` | ✅ |
| 4 | `dinh_dang_test.dart` | tháng hóa đơn | `"2026-10" → Tháng 10/2026` | ✅ |
| 5 | `dinh_dang_test.dart` | đọc ngày ISO | Chuỗi ISO hợp lệ → `DateTime`; chuỗi sai/null → `null` | ✅ |
| 6 | `dinh_dang_test.dart` | nhắc hạn | `12 → còn 12 ngày`, `0 → đến hạn hôm nay`, `-3 → đã quá hạn 3 ngày` | ✅ |
| 7 | `dinh_dang_test.dart` | số ngày còn lại | Bỏ phần giờ, tính đúng theo ngày | ✅ |
| 8 | `dinh_dang_test.dart` | rút gọn văn bản | Cắt 100 ký tự + “…”, xóa khoảng trắng thừa | ✅ |
| 9 | `models_test.dart` | `Phong.tuJson` | `dien_tich "30.0"` → `30.0`; tiện ích tách theo dấu phẩy; `tong_so` | ✅ |
| 10 | `models_test.dart` | `HopDong.tuJson` | Ngày ISO, `sapHetHan` với 20 ngày | ✅ |
| 11 | `models_test.dart` | `HoaDon.tuJson` | 2 khoản, thanh toán đã xác nhận, tiêu thụ điện 282/nước 6, `MOT_PHAN` | ✅ |
| 12 | `models_test.dart` | `ThanhToan.tuJson` | `xac_nhan_boi=null` → chờ xác nhận; ảnh biên lai | ✅ |
| 13 | `models_test.dart` | `SuCo.tuJson` | `DANG_XU_LY → Đang xử lý`; `anh_url=null` | ✅ |
| 14 | `models_test.dart` | `LichXemPhong.tuJson` | `CHO_XAC_NHAN → dangCho=true`; thời gian ISO | ✅ |
| 15 | `models_test.dart` | `NhacHan.tuJson` | Đếm 2 việc; hóa đơn `so_ngay_con_lai=-7 → quaHan=true` | ✅ |
| 16 | `models_test.dart` | `KetQuaDangNhap.tuJson` | Token + `nguoiDung` camelCase; `NGUOI_THUE → Người thuê` | ✅ |
| 17 | `login_screen_test.dart` | bỏ trống email/mật khẩu | 2 thông báo lỗi | ✅ |
| 18 | `login_screen_test.dart` | sai định dạng email, mật khẩu ngắn | 2 thông báo lỗi | ✅ |
| 19 | `login_screen_test.dart` | điền tài khoản demo | Email + `123456` được điền | ✅ |
| 20 | `login_screen_test.dart` | nhập lại mật khẩu không khớp | “Mật khẩu nhập lại không khớp” | ✅ |
| 21 | `login_screen_test.dart` | quay lại từ màn đăng ký | `Navigator.pop` trả về màn trước | ✅ |

## 10.3. Kiểm thử tĩnh

| Hạng mục | Lệnh | Kết quả |
|---|---|---|
| Phân tích mã | `flutter analyze` | **No issues found!** (ran in 7.3s, chạy lại 16/12/2026) |
| Kiểm thử | `flutter test` | **21/21 pass** |
| Cú pháp backend | `node --check src/index.js`, `node --check src/routes/khach.js` | Không lỗi |
| Build release | `flutter build apk --release` | `app-release.apk` 55.3 MB, ký bằng keystore `CN=Nguyen Pham Chi Thanh` |

## 10.4. Các mã lỗi đã kiểm tra trên API thật

| Mã | Tình huống | Body thực tế |
|---|---|---|
| `400` | Đặt lịch quá khứ | `{"loi":"Thời gian xem phòng phải ở tương lai"}` |
| `400` | Giá lọc âm | `{"loi":"Giá từ phải lớn hơn hoặc bằng 0"}` |
| `400` | Đăng ký thiếu họ tên | `{"loi":"Thiếu Họ tên"}` |
| `401` | Không gửi token | `{"loi":"Thiếu token đăng nhập"}` |
| `401` | Token rác/hết hạn | `{"loi":"Token không hợp lệ hoặc đã hết hạn"}` |
| `401` | Sai mật khẩu | `{"loi":"Email hoặc mật khẩu không đúng"}` |
| `403` | Báo sự cố phòng không thuê | `{"loi":"Bạn không có hợp đồng hiệu lực ở phòng này"}` |
| `404` | Phòng không tồn tại | `{"loi":"Không tìm thấy phòng"}` |
| `404` | Hủy lịch không phải của mình/đã xác nhận | `{"loi":"Không tìm thấy lịch xem đang chờ xác nhận của bạn"}` |
| `409` | Đăng ký email trùng | `{"loi":"Email (hoặc CCCD) đã tồn tại"}` |
| `409` | Hóa đơn còn giao dịch chờ | `{"loi":"Hóa đơn đang có giao dịch chờ chủ trọ xác nhận"}` |
| `409` | Đặt lịch trùng khung giờ | `{"loi":"Khung giờ này đã có người đặt lịch xem"}` |
| `409` | Đặt lịch phòng đã thuê | `{"loi":"Phòng này không còn trống để xem"}` |

## 10.5. Ảnh minh chứng (đã có trong `docs/minh-chung/`)

| Ca | Ảnh cần chụp | Tệp |
|---|---|---|
| TC-C01 | Trang chủ sau đăng nhập + mở lại app vẫn ở Trang chủ | `client-01-dang-nhap.png` |
| TC-C02 | Màn đăng nhập có dòng lỗi đỏ “Email hoặc mật khẩu không đúng.” | `client-02-sai-mat-khau.png` |
| TC-C03 | Form đăng nhập/đăng ký có 2 ô báo đỏ | `client-03-validate.png` |
| TC-C04 | Danh sách phòng sau lọc Bình Thạnh + màn rỗng khi lọc dưới 3 triệu | `client-04-tim-phong.png` |
| TC-C05 | Chi tiết phòng 117 + màn đặt lịch có DatePicker/TimePicker | `client-05-chi-tiet-phong.png`, `client-05b-dat-lich.png` |
| TC-C06 | SnackBar “Đã hủy lịch…” có nút Hoàn tác + danh sách sau khi hoàn tác | `client-06-hoan-tac.png` |
| TC-C07 | Chi tiết hóa đơn (các khoản, chỉ số) + màn thanh toán có ảnh biên lai | `client-07-hoa-don.png`, `client-08-thanh-toan.png` |
| TC-C08 | Màn hợp đồng có khối cảnh báo cam (dữ liệu thật còn 15 ngày) | `client-09-hop-dong.png` |
| TC-C09 | Form báo sự cố có ảnh + timeline trạng thái | `client-10-su-co.png`, `client-10b-bao-su-co.png` |
| TC-C10 | Banner nhắc hạn quá hạn + banner mất mạng có nút Thử lại | `client-11-mat-mang.png` |

Ảnh chụp trên **emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi**; các ảnh ghép hai lần chụp rộng 1456×1280; ba ảnh phụ `client-05b`, `client-10b`, `client-12` có kích thước 1080×2400. Danh mục đầy đủ ở `docs/minh-chung/README.md` mục 6.

Ngoài ảnh, `docs/minh-chung/client-demo.mp4` (5:41, 1080×1920, 30 fps, thuyết minh tiếng Việt) đi hết luồng: đăng nhập → tìm phòng → đặt rồi hủy lịch → hóa đơn → thanh toán (gặp `409` chống gửi trùng) → báo sự cố → mất mạng có nút “Thử lại”.

## 10.6. Ghi chú

- Dữ liệu kiểm tra ngày **16/12/2026**: hóa đơn tháng `2026-10` hạn `2026-11-10` nên đã quá hạn 36 ngày; hợp đồng id 1 hết hạn `2026-12-31` nên còn 15 ngày — đã vào ngưỡng cảnh báo ≤ 30 ngày. Ảnh `client-09` chụp 16/12 ghi “còn 15 ngày”, ảnh `client-11` chụp 14/12 ghi 17 ngày và 34 ngày; các con số tăng/giảm theo ngày chạy nên báo cáo đọc đúng số app hiển thị tại thời điểm chụp.
- Cảnh báo hợp đồng được kiểm tra bằng dữ liệu thật (hợp đồng id 1 đang còn dưới 30 ngày), không phải dữ liệu sửa tay; unit test `sapHetHan` với `so_ngay_con_lai=20` vẫn giữ trong `test/models_test.dart`.
- Hóa đơn id 1 đang có một giao dịch chờ xác nhận (100.000 đ) do lần kiểm thử trước; vì vậy API trả `409` khi gửi thêm. Đây là hành vi đúng (chống gửi trùng) và được giữ nguyên trong video để minh hoạ nhánh lỗi.
- Lịch xem id 11 đã được hủy và tạo lại thành id 13 khi kiểm thử Hoàn tác ngày 18/11. Dữ liệu ngày 16/12/2026 còn lịch id 21 (phòng 117, `16/12/2026 09:00`, chờ xác nhận) và lịch id 1 (phòng 116, đã xác nhận).
- Toàn bộ ảnh và video được chụp/quay trên **emulator**, không có điện thoại thật; APK release cài bằng `adb install -r` theo `docs/huong-dan-build-apk-client.md`.

# 11. Phân công và tiến độ (phần thành viên A)

## 11.1. Phân công

| Thành viên | Phần việc | Tỷ lệ |
|---|---|---:|
| A - Nguyễn Việt Quang | Backend + CSDL + deploy + README + 88 ca kiểm thử backend (9 nhóm) + mục 3, 4, 7 báo cáo | 34% |
| B - Trần Phước Vinh | App Admin Android + 26 ca kiểm thử + mục 2, 5 (Admin) | 33% |
| C - Nguyễn Phạm Chí Thành | App Client Flutter + route `khach.js` + 10 ca kiểm thử + 21 test tự động + mục 1, 6 (Client) | 33% |

## 11.2. Tiến độ phần A

| Tuần | Việc đã làm | Kết quả |
|---|---|---|
| 8 | Tạo repo, thư mục backend, chọn stack, tạo Supabase/Render | Khung repo |
| 9 | `schema.sql`, `seed.sql`, Express, JWT + bcrypt, `/health` | CSDL 11 bảng, API chạy local |
| 10 | CRUD khu trọ, phòng, hợp đồng, biểu giá, phân quyền | API quản trị cơ bản |
| 11 | Deploy Render, kiểm tra 401/403 | Link API + `/health` |
| 12 | Ghi chỉ số, chặn cuối < đầu, cảnh báo tăng vọt | Điểm nhấn 1 |
| 13 | Phát hành hóa đơn hàng loạt, xác nhận thanh toán | Điểm nhấn 2 |
| 14 | Báo cáo, `api.md`, Postman, kiểm thử 88 ca | Tài liệu + kết quả test |
| 15 | Rà soát, README, checklist bảo vệ | Sẵn sàng nộp |

## 11.3. Đóng góp GitHub

- Mỗi thành viên dùng tài khoản GitHub riêng, commit theo đúng việc đã làm.
- Các commit backend nên có tiền tố rõ ràng, ví dụ:
  - `backend: them schema 11 bang va seed du lieu mau`
  - `backend: them API ghi chi so dien nuoc va canh bao tang vot`
  - `backend: phat hanh hoa don hang loat trong mot transaction`
  - `backend: them api.md va Postman collection`
- Số commit của tài khoản A: **40** (`Quang` 38 + `nvquangggit-sys` 2; không tính commit merge), tập trung ở `backend/`, `database/`, `docs/`; các commit gần đây chốt quyền lịch xem (chỉ chủ trọ) và đồng bộ báo cáo với minh chứng thực tế trên emulator (tính đến 18/12/2026 sau PR #8; trước A15 là 29 commit).

# 12. Phân công và tiến độ (phần Thành viên B và C)

> Thành viên B: **Trần Phước Vinh – 231A290104**
> Vai trò: App Admin (Android, Java + XML), nhánh `admin-android/`.
> Tỷ lệ đóng góp theo bảng phân công nhóm: **33%**.

## 12.1. Phạm vi công việc được giao

| Nhóm việc | Nội dung | Sản phẩm |
|---|---|---|
| Nền tảng Android | Project Java + XML, `minSdk 24`, package/tên app/TAG log chứa `555` | `admin-android/` |
| Gọi API | Retrofit 2 + Gson, interceptor token, timeout 90 giây, `BASE_URL` https có `/` cuối | `ApiClient`, `ApiService` |
| Xác thực | Đăng nhập, lưu token, tự đăng xuất khi `401` | `LoginActivity`, `TokenStore`, `PhienDangNhap` |
| Phân quyền | `CHU_TRO` toàn quyền; `QUAN_LY` chỉ ghi chỉ số + sự cố | `MainActivity`, kiểm tra ở backend |
| Màn hình | ≥ 6 màn: đăng nhập, khu trọ, phòng, hợp đồng, chỉ số, hóa đơn, thanh toán, sự cố, báo cáo | 12 màn + 6 layout dialog dùng lại |
| Chất lượng | Form validate, dialog xác nhận xóa, 3 trạng thái, xoay màn hình, APK release | Toàn bộ app |
| Báo cáo | Mục 2, 5, 9, 12, 15, README, kịch bản video, Q&A, hướng dẫn build APK | `docs/` |

## 12.2. Tiến độ theo tuần

| Tuần | Mốc | Việc đã làm | Minh chứng |
|---|---|---|---|
| 8 | Đăng ký đề tài, tạo repo | Đọc đề 12, thống nhất API contract với A, tạo khung `admin-android/` | Commit khung project |
| 9 | Chốt phân tích, API đăng nhập | Dựng Gradle, Manifest, theme, màu, icon; viết `ApiClient` + `ApiService`; màn đăng nhập | Commit “Khoi tao project Android…” |
| 10 | Khu trọ, phòng, hợp đồng | RecyclerView + Adapter cho 3 màn; form thêm/sửa/xóa; validate; dialog xác nhận | Các commit `ui/khutro`, `ui/phong`, `ui/hopdong` |
| 11 | Mốc chạy API thật | Kết nối backend Render; sửa lỗi `GET /phong` mặc định `TRONG`; kiểm tra 401/403 | Ảnh chụp app + Postman |
| 12 | Ghi chỉ số, hợp đồng | Màn ghi chỉ số, prefill chỉ số đầu từ tháng trước, tính tiêu thụ trực tiếp | Commit `ui/chiso` |
| 13 | Hóa đơn, thanh toán | Danh sách hóa đơn, lọc nợ > 10 ngày, phát hành tháng, chi tiết hóa đơn, xác nhận thanh toán, ảnh biên lai | Commit `ui/hoadon`, `ui/thanhtoan` |
| 14 | Sự cố, báo cáo, APK | Sự cố + đổi trạng thái, lịch xem, báo cáo cột + tròn, 3 trạng thái, xoay màn hình, ký APK release | Commit `ui/suco`, `ui/baocao`, `releases/` |
| 15 | Bảo vệ | Rà 18 mục tự kiểm, quay video phần Admin, chuẩn bị Q&A | Video + APK |

## 12.3. Bảng công việc chi tiết

| STT | Công việc | Kết quả | Trạng thái |
|---|---|---|---|
| 1 | Khởi tạo project, Gradle, Manifest, theme | Build debug thành công | ✅ |
| 2 | `ApiClient` + `ApiService` + `ApiCallback` | 30+ endpoint, token interceptor, timeout 90s | ✅ |
| 3 | `TokenStore` + tự đăng xuất 401 | Lưu token/vai trò/base URL; `PhienDangNhap.hetHan()` | ✅ |
| 4 | Màn đăng nhập | Validate email/mật khẩu, 3 trạng thái, đổi API | ✅ |
| 5 | Drawer + phân quyền | 10 mục; `QUAN_LY` chỉ 2 mục nghiệp vụ | ✅ |
| 6 | Tổng quan | 6 thẻ số liệu + 3 lối tắt | ✅ |
| 7 | Khu trọ | CRUD + biểu giá + xác nhận xóa | ✅ |
| 8 | Phòng | CRUD + lọc khu/trạng thái/tìm kiếm | ✅ |
| 9 | Hợp đồng | Tạo/gia hạn/kết thúc + validate ngày | ✅ |
| 10 | Ghi chỉ số | Prefill, tính tiêu thụ, báo lỗi đúng ô, cảnh báo tăng vọt | ✅ |
| 11 | Hóa đơn | Lọc, nợ > 10 ngày, phát hành tháng, chi tiết | ✅ |
| 12 | Thanh toán | Duyệt giao dịch, ảnh biên lai, xác nhận | ✅ |
| 13 | Sự cố | Danh sách, chi tiết + ảnh, đổi trạng thái | ✅ |
| 14 | Lịch xem | Xác nhận / từ chối | ✅ |
| 15 | Báo cáo | Biểu đồ cột doanh thu + biểu đồ tròn lấp đầy + công nợ + bất thường | ✅ |
| 16 | 3 trạng thái + rỗng + thử lại | `TrangThaiManHinh` dùng cho mọi màn danh sách | ✅ |
| 17 | Xoay màn hình | `configChanges` giữ nguyên Activity/form/dialog; `onSaveInstanceState` lưu bộ lọc, email, mục menu | ✅ |
| 18 | APK release | Ký keystore, `app-release.apk` 6.1 MB | ✅ |
| 19 | Tài liệu báo cáo | Mục 2, 5, 9, 12, 15 + README + Q&A | ✅ |
| 20 | Ảnh chụp màn hình minh chứng | Đã chụp 17 ảnh Admin trên emulator Pixel 6 – API 34 (bổ sung `12b-bao-cao-cong-no.png` và thay `02-dang-nhap.png` ngày 18/12/2026) và quay video `admin-demo.mp4` (2:25, 14 cảnh) | ✅ |

## 12.4. Commit cá nhân

- Tài khoản Git: `Vinh` – `tranphuocvinh205@gmail.com`.
- Toàn bộ mã nguồn Admin nằm trong `admin-android/`; lịch sử commit chia theo từng màn hình/nghiệp vụ, không gộp một commit.
- Mục tiêu: **≥ 15 commit có ý nghĩa**, rải từ tuần 9 đến tuần 15.
- Cách lấy ảnh biểu đồ đóng góp: GitHub → repo → **Insights → Contributors** → chụp biểu đồ; hoặc `git shortlog -sne --all` để đối chiếu số commit.

- Số commit của tài khoản B: **31** (`Vinh` 30 + `tranphuocvinh205-bit` 1; không tính commit merge), chia theo từng màn hình và nghiệp vụ (tính đến 18/12/2026, gồm commit thay khóa ký Admin, ký lại APK và rà soát cuối).

## 12.5. Khó khăn và cách xử lý

| Khó khăn | Nguyên nhân | Cách xử lý |
|---|---|---|
| Backend Render ngủ 15 phút | Gói Free | Timeout 90 giây; thông báo “máy chủ đang khởi động”; nút Thử lại |
| `GET /phong` chỉ trả phòng trống | Backend mặc định `trangThai=TRONG` | App luôn gửi `trangThai=ALL` khi chọn “Tất cả” |
| `GET /hoa-don/{id}` trả `chi_so: null` | Lỗi join của backend | App hiển thị “Chưa có chỉ số của tháng này”, không văng |
| Ảnh biên lai có URL tương đối | Môi trường local không có `PUBLIC_BASE_URL` | `Anh.duongDan()` ghép `BASE_URL` nếu URL bắt đầu bằng `/` |
| Xoay màn hình mất bộ lọc | Activity/Fragment bị tạo lại | `android:configChanges` để không tạo lại Activity; kèm `onSaveInstanceState` cho bộ lọc khi tiến trình bị thu hồi |
| Token hết hạn giữa chừng | JWT 7 ngày | `ApiCallback` bắt `401` → xóa phiên → về Login |
| Không có điện thoại thật | Nhóm chỉ có laptop | Dùng **emulator Pixel 6 – Android 14 (API 34), 1080×2400 @420dpi** để cài APK, chạy 26 ca và chụp ảnh; báo cáo ghi rõ là emulator |

## 12.6. Việc còn lại trước khi nộp

- ~~Chụp đủ ảnh màn hình theo danh sách trong mục 5.10 và mục 9~~ → **đã xong**: 17 ảnh trong `docs/minh-chung/` (chụp trên emulator Pixel 6 – API 34; bổ sung 18/12/2026: thay `02-dang-nhap.png` bằng ảnh đăng nhập thật và thêm `12b-bao-cao-cong-no.png`).
- ~~Cài APK release, kiểm tra lại các ca~~ → **đã cài và chạy trên emulator**, đối chiếu 26 ca trong bảng 9.1.
- ~~Quay đoạn video phần Admin theo `docs/kich-ban-video-admin.md`~~ → **đã xong 14/12/2026**: `docs/minh-chung/admin-demo.mp4` (2:25, 14 cảnh, thuyết minh TTS tiếng Việt, quay trên emulator Pixel 6 – API 34, có cảnh liên thông Admin thêm `P999` → Client thấy).
- Đối chiếu 18 mục tự kiểm trong `docs/checklist-18-muc.md` (phần B đã xong mục 7, 9, 10, 11).

# 13. Phân công và tiến độ (phần Thành viên C)

> Thành viên C: **Nguyễn Phạm Chí Thành – 231A010308**
> Vai trò: App Client (Flutter, `client-flutter/`) + route API phía khách (`backend/src/routes/khach.js`).
> Tỷ lệ đóng góp theo bảng phân công nhóm: **33%**.

## 13.1. Phạm vi công việc được giao

| Nhóm việc (theo đề) | Nội dung | Sản phẩm |
|---|---|---|
| **C1** Nền tảng Flutter | Flutter 3.35+/Dart 3, `http` + `shared_preferences`, ApiService UTF-8 + timeout 90 giây + kiểm tra `mounted` + `401` → đăng nhập | `lib/core/`, `lib/main.dart` |
| **C1** Form & khung | Form + validator đăng nhập/đăng ký; `Scaffold` + `NavigationBar` + `Drawer` | `login_screen.dart`, `register_screen.dart`, `home_shell.dart` |
| **C2** Route API khách | 13 endpoint: phòng, lịch xem, hợp đồng, hóa đơn, thanh toán (multipart), sự cố, nhắc hạn; mã lỗi 400/401/403/404/409 | `backend/src/routes/khach.js` |
| **C3** Tìm phòng & đặt lịch | Lọc khu vực/giá/diện tích, `ListView.builder`, `Future` trong `initState`, 3 trạng thái; chi tiết phòng có loading/error ảnh; đặt lịch DatePicker/TimePicker; hủy lịch + dialog + SnackBar **Hoàn tác**; hợp đồng cảnh báo ≤ 30 ngày | 8 màn hình C3 |
| **C4** Hóa đơn & sự cố | Hóa đơn + chi tiết khoản + chỉ số điện nước; lịch sử thanh toán; xác nhận chuyển khoản kèm ảnh biên lai (chống gửi trùng); báo sự cố + timeline; banner nhắc hạn từ `/nhac-han` | 7 màn hình C4 |
| Chất lượng | `flutter analyze` sạch, 21 test tự động, APK release đã ký | `test/`, `releases/` |
| Báo cáo | Mục 1, 6 (Client), 10 ca kiểm thử Client, mục 13, 16, README Client, kịch bản video, 10 câu Q&A, hướng dẫn build APK | `docs/`, `client-flutter/README.md` |

## 13.2. Tiến độ theo tuần

| Tuần | Mốc | Việc đã làm | Minh chứng |
|---|---|---|---|
| 8 | Nhận đề, chốt contract API | Đọc đề 12, thống nhất JSON response với A (đăng nhập, phòng, hóa đơn), tạo khung `client-flutter/` | Commit khung project Flutter |
| 9 | C1 – tầng API | `ApiService` (token, UTF-8, timeout 90s, 401), 8 model đọc JSON chịu được `NUMERIC` dạng chuỗi | `lib/core/`, `lib/models/` |
| 10 | C1 – đăng nhập/đăng ký | Form + validator, lưu phiên `shared_preferences`, màn đổi địa chỉ API | `login_screen.dart`, `register_screen.dart` |
| 11 | C3 – tìm phòng | Lọc khu vực/giá/diện tích, `ListView.builder`, 3 trạng thái, chi tiết phòng có bảng giá | `rooms_tab.dart`, `room_detail_screen.dart` |
| 12 | C3 – đặt/hủy lịch | DatePicker + TimePicker, chống bấm hai lần; hủy lịch + SnackBar Hoàn tác | `booking_screen.dart`, `my_bookings_screen.dart` |
| 13 | C4 – hóa đơn, thanh toán | Danh sách + chi tiết hóa đơn, chỉ số điện/nước, gửi biên lai multipart | `invoices_tab.dart`, `payment_screen.dart` |
| 14 | C4 – sự cố, nhắc hạn | Báo sự cố kèm ảnh, timeline 3 bước, banner nhắc hạn + badge AppBar | `incidents_tab.dart`, `reminders_screen.dart` |
| 15 | Chất lượng & phát hành | `flutter analyze` sạch, 21 test, build + ký APK release, kiểm thử API thật bằng `curl` | `releases/555Rental-Khach-v1.0.0.apk` |
| 15 | Báo cáo & bảo vệ | Mục 1, 6, 10 (Client), mục 13, 16, kịch bản video, Q&A, hướng dẫn build | `docs/*client*` |
| 16 | Dự phòng | Chụp 14 ảnh minh chứng + quay video `client-demo.mp4` (5:41) trên emulator Small Phone – API 37, rà 18 mục | ✅ |

## 13.3. Bảng công việc chi tiết

| STT | Công việc | Kết quả | Trạng thái |
|---|---|---|---|
| 1 | `ApiService` dùng chung | GET/POST/DELETE/multipart, token, timeout 90s, `utf8.decode(bodyBytes)`, 401 → login | ✅ |
| 2 | 8 model + tiện ích đọc JSON | Chịu được `NUMERIC` dạng chuỗi, `null`, mảng lồng | ✅ |
| 3 | Theme + widget dùng chung | `AnhMang` (loading/error), `NhanTrangThai`, `KhungDangTai`, `ManHinhLoi`, `MucRong` | ✅ |
| 4 | Đăng nhập | Validator email/mật khẩu, 3 trạng thái, điền tài khoản demo, banner hết phiên | ✅ |
| 5 | Đăng ký | 5 ô validate, kiểm tra nhập lại mật khẩu, trả email về màn đăng nhập | ✅ |
| 6 | HomeShell | 5 tab `NavigationBar` + `Drawer`, `IndexedStack`, badge nhắc hạn, FAB sự cố | ✅ |
| 7 | Trang chủ + nhắc hạn | Banner theo `/nhac-han`, 4 lối tắt, tóm tắt hợp đồng/hóa đơn | ✅ |
| 8 | Tìm phòng | Lọc khu vực/giá/diện tích, `ListView.builder`, đủ 3 trạng thái | ✅ |
| 9 | Chi tiết phòng | Ảnh loading/error builder, bảng giá điện–nước–rác–xe, liên hệ chủ trọ | ✅ |
| 10 | Đặt lịch | DatePicker/TimePicker tiếng Việt, chặn thời gian quá khứ, `Navigator.pop(true)` | ✅ |
| 11 | Lịch xem của tôi | Hủy có dialog, SnackBar **Hoàn tác** gọi lại API tạo lịch | ✅ |
| 12 | Hợp đồng | Thanh tiến trình, cảnh báo cam ≤ 30 ngày, đỏ khi quá hạn | ✅ |
| 13 | Hóa đơn | Tổng nợ, lọc Còn nợ/Đã đủ, chi tiết khoản + chỉ số điện/nước | ✅ |
| 14 | Thanh toán | `image_picker`, multipart, chống gửi trùng 2 lớp (client + 409) | ✅ |
| 15 | Lịch sử thanh toán | Lọc đã/chờ xác nhận, xem ảnh biên lai | ✅ |
| 16 | Sự cố | Báo sự cố JSON/multipart, timeline 3 bước, thống kê | ✅ |
| 17 | Tài khoản + đổi API | Hồ sơ từ `/auth/toi`, kiểm tra `/health`, khôi phục mặc định | ✅ |
| 18 | Kiểm thử | 21 test (định dạng, model, widget form) + 10 ca thủ công trên API thật | ✅ |
| 19 | APK release | Ký keystore riêng, `apksigner verify` đạt, 55.3 MB | ✅ |
| 20 | Tài liệu | Mục 1, 6, 10 (Client), mục 13, 16, video, Q&A, build APK, README | ✅ |
| 21 | Ảnh chụp màn hình minh chứng | Đã chụp 14 ảnh Client trên emulator Small Phone – Android 17 (API 37) và quay video `client-demo.mp4` (5:41) | ✅ |

## 13.4. Commit cá nhân

- Tài khoản Git: `ChiThanh` – `nguyenphamchithanh2005@gmail.com`.
- 32 commit có ý nghĩa (29 `ChiThanh` + 2 `nguyenphamchithanh2005-pixel` + 1 `Nguyen Pham Chi Thanh`, không tính commit merge; cộng thêm các commit rà soát, sửa tài liệu, minh chứng), chia theo từng lớp: tầng API → model → theme → từng màn hình → cấu hình Android → test → APK → tài liệu → README.
- Kiểm tra: `git log --oneline --author=ChiThanh` hoặc GitHub → **Insights → Contributors**.

- Số commit của tài khoản C: **32** (`ChiThanh` 29 + `nguyenphamchithanh2005-pixel` 2 + `Nguyen Pham Chi Thanh` 1; không tính commit merge), rải đều từ tầng API đến APK và tài liệu (tính đến 18/12/2026 sau PR #8).

## 13.5. Khó khăn và cách xử lý

| Khó khăn | Nguyên nhân | Cách xử lý |
|---|---|---|
| Render Free ngủ 15 phút | Gói Free | Timeout 90 giây + thông điệp “máy chủ có thể đang ngủ đông” + nút Thử lại |
| Tiếng Việt bị lỗi font | `http` đoán charset từ header, server không ghi `charset=utf-8` | Đọc `utf8.decode(res.bodyBytes)` ở mọi response |
| Đăng nhập sai bị đẩy về màn đăng nhập | Xử lý `401` quá tay | Chỉ coi `401` là hết phiên khi **đang có token** |
| Bấm gửi biên lai hai lần | Mạng chậm, người dùng bấm lại | Cờ `_dangGui` khóa nút + backend trả `409` khi có giao dịch chờ |
| Gradle lỗi `Could not close incremental caches` | Windows/antivirus khóa cache Kotlin | `kotlin.incremental=false` + `flutter clean` trước khi build release |
| Ảnh Supabase không hiện | URL chết hoặc mất mạng | `errorBuilder` ở mọi `Image.network`, không để app văng |
| Dữ liệu seed không có hợp đồng ≤ 30 ngày | Ngày seed tính theo `CURRENT_DATE` | Unit test `HopDong` với `so_ngay_con_lai=20`; ghi chú trong mục 10 |
| Không có điện thoại thật | Nhóm chỉ có laptop | Dùng **emulator Small Phone – Android 17 (API 37), 720×1280 @320dpi** để cài APK, chạy 10 ca và quay video; báo cáo ghi rõ là emulator |

## 13.6. Việc còn lại trước khi nộp

- Chụp ảnh 10 ca theo bảng 10.1 → `docs/minh-chung/client-*.png` (danh sách chi tiết ở mục 6 của `docs/minh-chung/README.md`).
- Quay video Client theo `docs/kich-ban-video-client.md` → `docs/minh-chung/client-demo.mp4` (quay **trước** phần Admin để B quay cảnh liên thông Admin → Client).
- Đối chiếu 18 mục tự kiểm: xem `docs/checklist-18-muc.md`.
- Nhờ chủ trọ xác nhận giao dịch 100.000 đ còn chờ trên hóa đơn id 1 để quay lại cảnh gửi biên lai thành công.

# 14. Tự đánh giá

## 14.1. Điểm đã làm tốt

- CSDL đúng yêu cầu: 11 bảng, khóa ngoại, NOT NULL, UNIQUE, CHECK, index; chạy
  lại được nhiều lần.
- Seed đủ và vượt mức tối thiểu: 3 khu, 60 phòng, 45 hợp đồng, 7 tháng chỉ số,
  270 hóa đơn, 1350 chi tiết, 234 thanh toán.
- Phân quyền ở backend thực chất: `NGUOI_THUE` bị 403 ở toàn bộ API quản trị;
  `QUAN_LY` bị 403 ở sửa biểu giá và xem doanh thu.
- Hai điểm nhấn kỹ thuật chạy đúng: chặn chỉ số lùi, cảnh báo tăng vọt, phát
  hành hóa đơn hàng loạt trong transaction, chống phát hành trùng.
- Bảo mật cơ bản tốt: bcrypt, JWT, SQL tham số, không trả mật khẩu, `.env`
  không commit.
- Kiểm thử thực tế 88 ca trên PGlite, 18 ca smoke trên PostgreSQL thật
  (Supabase), có cả rollback và SQL injection; mã test nằm trong repo và chạy
  tự động trên GitHub Actions.
- Tài liệu API đầy đủ, có Postman collection 46 request.

## 14.2. Điểm cần cải thiện

- Bộ test chạy trên PGlite; chưa chạy trên PostgreSQL thật (Supabase) trong CI.
- Chưa tích hợp VietQR động, chưa xuất PDF hợp đồng/hóa đơn.
- Chưa có thông báo đẩy; app Client mới dùng màn hình nhắc hạn.
- Render Free ngủ, Supabase Free pause; cần thao tác thủ công trước demo.
- Chưa có rate limiting / helmet; nếu triển khai thực tế cần bổ sung.
- Mật khẩu seed dùng chung `123456`, chỉ phù hợp đồ án.

## 14.3. Hướng phát triển

1. Sinh mã VietQR kèm số tiền và nội dung chuyển khoản; đối soát tự động.
2. Xuất hợp đồng / hóa đơn PDF, gửi email.
3. Thông báo đẩy khi hóa đơn đến hạn, sự cố được xử lý, lịch xem được xác nhận.
4. Tách vai trò chi tiết hơn (kế toán, nhân viên kỹ thuật).
5. Thêm audit log cho thao tác xóa/sửa tiền.
6. Chạy bộ test hiện có trên PostgreSQL thật (Supabase) trong CI.

## 14.4. Checklist trước khi nộp

- [ ] `/health` trả `200` và `"db": "ok"` từ máy khác.
- [ ] Không token → `401`; token sai vai trò → `403`.
- [ ] `schema.sql` + `seed.sql` chạy trên CSDL trống, đủ số lượng.
- [ ] Đăng nhập được cả 3 vai trò bằng tài khoản trong README.
- [ ] Phát hành hóa đơn cả khu tạo đúng số lượng, không nhân đôi khi bấm lại.
- [ ] Ghi chỉ số cuối < đầu bị chặn; trùng tháng bị chặn; có cảnh báo tăng vọt.
- [ ] Xác nhận thanh toán cộng đúng tiền; xác nhận lần 2 bị chặn.
- [ ] `QUAN_LY` không xem được doanh thu, không sửa được biểu giá.
- [ ] `.env` không có trong repo và lịch sử commit.
- [ ] README có link API, tài khoản thử, hướng dẫn chạy.
- [ ] Báo cáo đủ 9 mục, có 88 ca backend + 36 ca app (26 Admin + 10 Client) + 21 test tự động và ảnh minh chứng.
- [ ] Video demo 5–8 phút (Client 5:41 + Admin 2:25), quay trên emulator.
- [ ] Gọi `/health` trước buổi bảo vệ 3 phút.

# 15. Tự đánh giá (phần Thành viên B)

## 15.1. Kết quả đạt được

| Tiêu chí App Admin | Kết quả | Minh chứng |
|---|---|---|
| Đăng nhập + lưu token + tự đăng xuất khi 401 | Đạt | `LoginActivity`, `TokenStore`, `ApiCallback`, `PhienDangNhap` |
| Phân quyền ≥ 2 vai trò | Đạt | `CHU_TRO` / `QUAN_LY`; backend trả `403` |
| ≥ 2 RecyclerView + Adapter + ViewHolder | Đạt (8 danh sách) | Khu trọ, phòng, hợp đồng, chỉ số, hóa đơn, thanh toán, sự cố, lịch xem |
| Fragment hoặc nhiều Activity | Đạt | 1 `MainActivity` + 10 Fragment + 2 Activity (đăng nhập, chi tiết hóa đơn) |
| Form validate đầy đủ | Đạt | `setError` ở đăng nhập, khu trọ, phòng, hợp đồng, chỉ số, hóa đơn |
| Dialog xác nhận trước khi xóa | Đạt | Xóa khu trọ, phòng; kết thúc hợp đồng; xác nhận thanh toán |
| ≥ 1 màn báo cáo có biểu đồ | Đạt | Biểu đồ cột doanh thu + biểu đồ tròn lấp đầy |
| 3 trạng thái tải / thành công / lỗi mạng | Đạt | `TrangThaiManHinh` + `SwipeRefreshLayout` |
| Không mất dữ liệu khi xoay | Đạt | `configChanges` ở 3 Activity + `onSaveInstanceState` ở login, main, hóa đơn, chỉ số |
| Tên app + TAG log chứa mã nhóm | Đạt | `555Rental Admin`; `555Rental-*` |
| ≥ 6 màn hình | Đạt (12) | Mục 5.3 |
| APK release cài và chạy được | Đã cài và chạy trên emulator Pixel 6 – Android 14 (API 34), đăng nhập được; ảnh trong `docs/minh-chung/` | `admin-android/releases/555Rental-Admin-v1.0.0.apk`; `apksigner verify` đạt, chữ ký v2 |

## 15.2. Điểm làm tốt

1. **Bám sát nghiệp vụ**: app không tự tính tiền, mọi con số lấy từ backend; chặn chỉ số sai và cảnh báo tăng vọt được xử lý ở cả API lẫn giao diện.
2. **Phân quyền hai lớp**: ẩn menu ở app + chặn thật ở backend; đã kiểm tra `403` bằng Postman.
3. **Trải nghiệm lỗi rõ ràng**: 3 trạng thái, thông báo tiếng Việt theo từng mã lỗi, nút Thử lại, không văng khi mất mạng.
4. **Mã nguồn có cấu trúc**: tách `data`, `ui`, `util`; DTO đặt tên theo đúng `snake_case` của backend nên Gson ánh xạ trực tiếp, ít lỗi.
5. **Tài liệu đầy đủ**: README, hướng dẫn build APK, kịch bản video, bộ câu hỏi bảo vệ.

## 15.3. Hạn chế

1. **Ảnh minh chứng chụp trên emulator**: nhóm không có điện thoại thật nên ảnh và video được chụp/quay trên **emulator Pixel 6 – Android 14 (API 34)**, 1080×2400 @420dpi; báo cáo ghi rõ thiết bị là emulator.
2. **Chưa kiểm thử tự động**: chưa viết unit test/Espresso; kiểm thử hiện là thủ công + Postman.
3. **Chưa có chế độ offline thật**: khi mất mạng chỉ hiện lỗi và cho thử lại, chưa cache dữ liệu để xem lại.
4. **Một số trường hợp backend chưa trả đủ dữ liệu** (ví dụ `chi_so` trong chi tiết hóa đơn bị `null`), app chỉ hiển thị thông báo thay thế.
5. **Chưa hỗ trợ đa ngôn ngữ**: toàn bộ chuỗi tiếng Việt, chưa tách hết sang `strings.xml`.

## 15.4. Hướng phát triển

| Hướng | Lợi ích | Độ khó |
|---|---|---|
| Thêm mã VietQR đúng số tiền và nội dung chuyển khoản | Giảm thao tác đối chiếu cho chủ trọ | Trung bình |
| Xuất hợp đồng / hóa đơn ra PDF và chia sẻ | Người thuê lưu trữ, in được | Trung bình |
| Cache bằng Room + WorkManager | Xem dữ liệu khi mất mạng, đồng bộ lại sau | Cao |
| Thông báo đẩy khi có biên lai / sự cố mới | Phản hồi nhanh hơn | Trung bình |
| Unit test + Espresso cho luồng đăng nhập và ghi chỉ số | Giảm hồi quy khi sửa | Trung bình |
| Tách toàn bộ chuỗi sang `strings.xml`, thêm tiếng Anh | Mở rộng đối tượng dùng | Thấp |

## 15.5. Tự chấm

| Nội dung | Điểm tự chấm (thang 10) | Lý do |
|---|---|---|
| Hoàn thành chức năng App Admin | 9.0 | Đủ 12 màn, đúng nghiệp vụ, có phân quyền và báo cáo |
| Chất lượng mã nguồn | 8.5 | Cấu trúc rõ, xử lý lỗi tốt; chưa có test tự động |
| Báo cáo và tài liệu | 9.0 | Đủ mục được giao, 26 ca kiểm thử, 17 ảnh + video 2:25 trong `docs/minh-chung/` |
| Kỹ năng bảo vệ | 8.5 | Hiểu luồng, đã chuẩn bị 6 câu hỏi và câu trả lời |
| **Trung bình** | **8.8** | |

# 16. Tự đánh giá (phần Thành viên C)

## 16.1. Kết quả đạt được

| Tiêu chí App Client | Kết quả | Minh chứng |
|---|---|---|
| Flutter 3.35+, `http` + `shared_preferences` | Đạt | `pubspec.yaml`, `lib/core/api_service.dart` |
| ApiService: UTF-8, timeout 90s, `mounted`, `401` → login | Đạt | `api_service.dart`, `main.dart` (`GlobalKey<NavigatorState>`) |
| Form + validator đăng nhập/đăng ký | Đạt | `login_screen.dart`, `register_screen.dart`, 5 widget test |
| `Scaffold` + `NavigationBar`/`Drawer` | Đạt | `home_shell.dart` (5 tab + Drawer) |
| Route khách + mã lỗi 400/401/403/404/409 | Đạt | `backend/src/routes/khach.js`; bảng mã lỗi thật ở mục 10.4 |
| Tìm phòng: lọc, `ListView.builder`, `Future` trong `initState`, 3 trạng thái | Đạt | `rooms_tab.dart` |
| Chi tiết phòng: ảnh loading/error, đặt lịch, `Navigator.pop(result)` | Đạt | `room_detail_screen.dart`, `booking_screen.dart`, `anh_mang.dart` |
| Hủy lịch + dialog + SnackBar Hoàn tác | Đạt | `my_bookings_screen.dart` |
| Hợp đồng cảnh báo ≤ 30 ngày | Đạt | `contracts_screen.dart`, unit test `HopDong` |
| Hóa đơn: khoản, chỉ số, lịch sử thanh toán | Đạt | `invoice_detail_screen.dart`, `payment_history_screen.dart` |
| Thanh toán kèm ảnh, không gửi trùng | Đạt | `payment_screen.dart` + `409` từ backend |
| Báo sự cố + theo dõi trạng thái | Đạt | `incident_create_screen.dart`, `incidents_tab.dart` |
| Banner nhắc hạn từ `/nhac-han` | Đạt | `home_tab.dart`, `reminders_screen.dart` |
| ≥ 6 màn hình | Đạt (18) | Mục 6.3 |
| `flutter analyze` sạch | Đạt | “No issues found!” |
| APK release đã ký | Đạt | `client-flutter/releases/555Rental-Khach-v1.0.0.apk`; `apksigner verify` đạt |
| ≥ 8 ca kiểm thử | Đạt (10 thủ công + 21 tự động) | `docs/bao-cao-muc-7-kiem-thu-client.md` |

## 16.2. Điểm làm tốt

1. **Một cửa vào API**: toàn bộ app đi qua `ApiService`, nên xử lý token, timeout, UTF-8 và `401` chỉ viết một lần.
2. **Chịu được dữ liệu thật**: PostgreSQL trả `NUMERIC` dạng chuỗi và nhiều cột `null`; model chuẩn hóa hết nên giao diện không văng.
3. **Trải nghiệm lỗi rõ ràng**: 3 trạng thái ở mọi danh sách, nút Thử lại, thông điệp backend hiển thị nguyên văn.
4. **Chống gửi trùng hai lớp**: khóa nút ở client + ràng buộc giao dịch chờ ở backend (`409`).
5. **Kiểm thử thật**: 21 test tự động + gọi `curl` xác minh từng mã lỗi 400/401/403/404/409 trên API production.
6. **Tài liệu đầy đủ**: mục 1, 6, 10, 13, 16, kịch bản video 10 cảnh, 10 câu Q&A, hướng dẫn build/ký APK.

## 16.3. Hạn chế

1. **Ảnh minh chứng chụp trên emulator**: nhóm không có điện thoại thật nên 14 ảnh và video được chụp/quay trên **emulator Small Phone – Android 17 (API 37)**, 720×1280 @320dpi; báo cáo ghi rõ thiết bị là emulator.
2. **Chưa có state management chuyên dụng**: dùng `FutureBuilder` + `setState`, phù hợp phạm vi nhưng khó mở rộng nếu thêm chat/thông báo realtime.
3. **Chưa cache offline**: mất mạng chỉ hiện lỗi và cho thử lại, chưa xem lại dữ liệu cũ.
4. **Chưa có thông báo đẩy**: nhắc hạn chỉ hiện khi mở app.
5. **Token lưu trong `shared_preferences`** (không mã hóa) – đủ cho đồ án, production nên dùng `flutter_secure_storage`.
6. **Ảnh phụ thuộc Supabase Storage**: nếu bucket lỗi/URL chết thì chỉ hiện khung “Không tải được ảnh”.

## 16.4. Hướng phát triển

| Hướng | Lợi ích | Độ khó |
|---|---|---|
| VietQR động đúng số tiền + nội dung chuyển khoản | Giảm thao tác đối chiếu | Trung bình |
| Thông báo đẩy (FCM) khi có hóa đơn / biên lai được xác nhận | Người thuê phản hồi nhanh hơn | Trung bình |
| Cache bằng `sqflite`/`drift` + đồng bộ khi có mạng | Xem được hợp đồng, hóa đơn offline | Cao |
| `flutter_secure_storage` cho JWT | An toàn hơn trên máy bị root | Thấp |
| Riverpod + repository pattern | Tách UI/dữ liệu, dễ test hơn | Trung bình |
| Xuất hóa đơn PDF và chia sẻ | Người thuê lưu trữ, in được | Trung bình |
| Đa ngôn ngữ với `intl`/ARB | Mở rộng đối tượng dùng | Thấp |

## 16.5. Tự chấm

| Nội dung | Điểm tự chấm (thang 10) | Lý do |
|---|---|---|
| Hoàn thành chức năng App Client (C1–C4) | 9.0 | Đủ 18 màn, đúng luồng nghiệp vụ, đủ mã lỗi |
| Chất lượng mã nguồn | 8.5 | Tách lớp rõ, `analyze` sạch, có 21 test; chưa tách repository |
| Báo cáo và tài liệu | 8.5 | Đủ mục được giao; đã có 14 ảnh (11 bắt buộc + 3 phụ) và video 5:41 trong `docs/minh-chung/` |
| Kỹ năng bảo vệ | 8.5 | Hiểu luồng, đã chuẩn bị 10 câu hỏi và câu trả lời |
| **Trung bình** | **8.6** | |
