# 1. Giới thiệu đề tài

> **Ghi ch? m?c A15 (18/12/2026):** T?i li?u n?y ph?n ?nh m?c A15; s? li?u ???c gi? nguy?n l?m l?ch s?. Tr?ng th?i sau ??t c?i ti?n xem [`../bao-cao-cai-tien-toan-dien.md`](../bao-cao-cai-tien-toan-dien.md) v? slide b?o v? [`../slide-bao-ve-555Rental.pptx`](../slide-bao-ve-555Rental.pptx) / [`.pdf`](../slide-bao-ve-555Rental.pdf).
> Đồ án cuối kỳ **INT4211 – Lập trình trên các thiết bị di động**, đề 12: **Hệ thống quản lý nhà trọ – phòng cho thuê**. Nhóm 555 gồm ba thành viên; báo cáo trình bày phần phân tích dùng chung và ba nhánh triển khai: backend, App Admin (Android) và App Client (Flutter).

## 1.1. Bối cảnh

Các khu nhà trọ quy mô vừa (3–10 khu, 20–80 phòng) phần lớn vẫn quản lý bằng sổ giấy và bảng tính: chủ trọ ghi chỉ số điện nước, tính tiền và nhắc nợ thủ công; người thuê không biết chính xác mình đã dùng bao nhiêu và còn nợ bao nhiêu; lịch xem phòng, hợp đồng và sự cố trao đổi qua Zalo/điện thoại nên không có nơi lưu trữ tập trung. Khi cần đối chiếu, hai bên không có dữ liệu chung để kiểm tra.

Một hệ thống di động gồm **app cho chủ trọ**, **app cho người thuê** và **một backend dùng chung** giải quyết trực tiếp các vấn đề trên: dữ liệu nhập một lần, cả hai phía cùng thấy, mọi thay đổi có lịch sử và trạng thái rõ ràng.

## 1.2. Mục tiêu

| Mục tiêu | Cách thực hiện |
|---|---|
| Số hóa nghiệp vụ quản lý nhà trọ | CSDL PostgreSQL 11 bảng: khu trọ, phòng, biểu giá, hợp đồng, chỉ số, hóa đơn, chi tiết hóa đơn, thanh toán, sự cố, lịch xem, người dùng |
| Chủ trọ/quản lý thao tác trên điện thoại | App **555Rental Admin** (Android, Java + XML + Retrofit) |
| Người thuê tự tra cứu, thanh toán, báo sự cố | App **555Rental Khách** (Flutter) |
| Dùng chung một nguồn dữ liệu | REST API Node.js + Express + JWT, deploy Render, CSDL Supabase |
| Có kiểm thử và minh chứng | 88 ca backend, 36 ca trên app (26 Admin + 10 Client), 21 test Flutter, APK release, ảnh và video demo quay trên emulator |

## 1.3. Kiến trúc tổng thể

```text
+------------------------+      +------------------------+
|  555Rental Admin       |      |  555Rental Khach       |
|  Android (Java + XML)  |      |  Flutter (Dart)        |
|  Retrofit + Gson       |      |  http + shared_prefs   |
+-----------+------------+      +-----------+------------+
            |   HTTPS / JSON + JWT           |
            +---------------+----------------+
                            v
              +----------------------------+
              |  Backend REST API          |
              |  Node.js + Express + pg    |
              |  JWT, bcrypt, multer       |
              +-------------+--------------+
                            | SQL (SSL)
                            v
              +----------------------------+
              |  PostgreSQL (Supabase)     |
              |  + Supabase Storage (anh)  |
              +----------------------------+
```

- **Một backend, hai app**: cùng contract JSON, cùng tài khoản, cùng dữ liệu. Chủ trọ phát hành hóa đơn bên Admin thì vài giây sau người thuê đã thấy trên Client.
- **Xác thực**: đăng nhập trả JWT hạn 7 ngày; app gắn `Authorization: Bearer <token>` vào mọi request cần đăng nhập và xóa phiên khi gặp `401`. Ảnh biên lai và ảnh sự cố gửi dạng `multipart/form-data`, backend đẩy lên Supabase Storage và lưu URL công khai.

## 1.4. Công nghệ sử dụng

| Thành phần | Công nghệ / phiên bản | Vai trò |
|---|---|---|
| App Admin | Android SDK 37, Java, XML, Material 1.12, Retrofit 2 + Gson, MPAndroidChart | Giao diện quản trị, gọi API, vẽ biểu đồ |
| App Client | Flutter 3.35+ (máy build 3.47.3), Dart 3, `http`, `shared_preferences`, `image_picker`, `intl` | Ứng dụng người thuê, phát hành APK |
| Backend | Node.js 20, Express 4, `pg`, `jsonwebtoken`, `bcryptjs`, `multer` | REST API, xác thực, upload ảnh |
| CSDL | PostgreSQL 17 (Supabase, Session pooler) | 11 bảng quan hệ, khóa ngoại, ràng buộc |
| Triển khai | Render Web Service (Free), Supabase Storage | HTTPS công khai, lưu ảnh |
| Kiểm thử | PGlite + Express (88 ca), Postman (18 ca), `flutter_test` (21 test), GitHub Actions | Kiểm thử tự động và thủ công |

## 1.5. Chức năng chính của App Client

App Client cho phép đăng nhập, đăng ký và lưu phiên; tìm phòng trống theo khu vực, khoảng giá, diện tích rồi xem chi tiết phòng, bảng giá điện nước rác gửi xe, tiện ích và liên hệ chủ trọ; đặt hoặc hủy lịch xem phòng (hủy có hộp thoại xác nhận và nút **Hoàn tác**); xem hợp đồng thuê (cảnh báo khi còn **≤ 30 ngày**) và hóa đơn hằng tháng với từng khoản, chỉ số đầu – cuối, sản lượng tiêu thụ, lịch sử thanh toán; gửi xác nhận thanh toán kèm ảnh biên lai (chặn gửi trùng); báo sự cố kèm ảnh và theo dõi tiến trình Đã gửi → Đang xử lý → Hoàn tất; nhận nhắc hạn qua badge trên AppBar; quản lý hồ sơ, đổi địa chỉ API và đăng xuất.

## 1.6. Kết quả đạt được

| Hạng mục | Kết quả |
|---|---|
| Mã nguồn Client | `client-flutter/` – 18 màn hình, 8 model dữ liệu, một tầng API dùng chung |
| Chất lượng mã | `flutter analyze` → **No issues found!** |
| Kiểm thử tự động | `flutter test` → **21/21 pass** |
| APK release | `client-flutter/releases/555Rental-Khach-v1.0.0.apk`, đã ký, cài và chạy trên emulator Android 17 (API 37) |
| Route API khách | `backend/src/routes/khach.js` – 13 endpoint (gồm upload ảnh), trả đúng 400/401/403/404/409 |
| API chạy thật | `https://rental-nhom555-api.onrender.com` – `/health` trả `{"ok":true,"db":"ok"}` |

# 2. Phân tích yêu cầu

## 2.1. Bối cảnh và vấn đề tồn tại

| Hoạt động | Cách làm hiện tại | Vấn đề |
|---|---|---|
| Ghi chỉ số điện, nước | Ghi sổ, chụp ảnh đồng hồ rời rạc | Thất lạc số liệu, không đối chiếu được tháng trước |
| Tính tiền hằng tháng | Bấm máy tính theo biểu giá từng khu | Sai số, mất thời gian khi phát hành cho 45 hợp đồng |
| Theo dõi công nợ | Ghi tay “đã đóng / chưa đóng” | Không biết phòng nào quá hạn 10 ngày |
| Hợp đồng | Bản giấy lưu trong tủ | Người thuê không có bản sao, khó kiểm tra hạn |
| Sự cố | Gọi điện, nhắn tin | Không có trạng thái xử lý, dễ quên |
| Báo cáo | Tự cộng sổ cuối tháng | Không có số liệu thời gian thực |

Ba vấn đề nghiệp vụ cần giải quyết: **một nguồn dữ liệu duy nhất** cho cả ba vai trò; **tính tiền có kiểm soát** từ chênh lệch chỉ số và biểu giá, chặn chỉ số cuối nhỏ hơn đầu, cảnh báo tiêu thụ tăng bất thường; **phát hành hóa đơn hàng loạt** trong một transaction, bỏ qua phòng đã có hóa đơn và báo danh sách phòng thiếu chỉ số.

## 2.2. Phạm vi hệ thống

**Trong phạm vi:** khu trọ, phòng, biểu giá theo khu; hợp đồng thuê; ghi chỉ số tháng; phát hành hóa đơn cả khu; chi tiết hóa đơn, công nợ, lọc nợ quá 10 ngày; xác nhận chuyển khoản kèm biên lai; sự cố kèm ảnh; đặt lịch xem phòng; báo cáo doanh thu, lấp đầy, công nợ, tiêu thụ bất thường; phân quyền hai vai trò quản trị.

**Ngoài phạm vi:** thanh toán qua cổng trực tuyến; hóa đơn điện tử có mã số thuế, chữ ký số; ứng dụng cho nhân viên bảo trì, chấm công; đồng bộ đa chi nhánh; chat trực tiếp.

## 2.3. Tác nhân

| Tác nhân | Mô tả | Quyền chính |
|---|---|---|
| **Chủ trọ** (`CHU_TRO`) | Sở hữu khu trọ, dùng App Admin | Toàn quyền nghiệp vụ và báo cáo |
| **Quản lý** (`QUAN_LY`) | Nhân viên vận hành được cấp tài khoản | Ghi chỉ số, phát hành hóa đơn tháng, xử lý sự cố; không xem doanh thu, không sửa biểu giá, không xác nhận thanh toán, không duyệt lịch xem |
| **Người thuê** (`NGUOI_THUE`) | Đang có hợp đồng, dùng App Client | Xem hợp đồng, hóa đơn, lịch sử thanh toán; gửi biên lai; báo sự cố |
| **Khách xem phòng** | Chưa có hợp đồng | Tìm phòng trống, xem chi tiết, đặt lịch |

## 2.4. Danh sách use case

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
| UC13 | Tìm phòng trống theo bộ lọc | Khách xem phòng | Tìm phòng |
| UC14 | Đặt lịch xem phòng | Khách xem phòng | Chi tiết phòng, Đặt lịch |
| UC15 | Xem hợp đồng của tôi | Người thuê | Hợp đồng |
| UC16 | Xem hóa đơn và lịch sử thanh toán | Người thuê | Hóa đơn, Chi tiết hóa đơn |
| UC17 | Gửi xác nhận chuyển khoản kèm biên lai | Người thuê | Xác nhận thanh toán |
| UC18 | Báo sự cố kèm ảnh | Người thuê | Báo sự cố |
| UC19 | Nhận nhắc hạn đóng tiền / hợp đồng sắp hết | Người thuê | Nhắc hạn |

## 2.5. Sơ đồ use case tổng quát

![Sơ đồ use case tổng quát](hinh/so-do-use-case.png){width=47%}

`QUAN_LY` không có đường liên kết tới UC02–UC05, UC08, UC09, UC11, UC12. Việc ẩn menu chỉ là lớp giao diện; backend vẫn trả `403` nếu gọi trực tiếp API doanh thu, sửa biểu giá hoặc duyệt lịch xem.

## 2.6. Mô tả chi tiết sáu use case trọng yếu

| Thành phần | UC06 – Ghi chỉ số điện nước |
|---|---|
| **Tác nhân** | Chủ trọ, Quản lý khu trọ |
| **Tiền điều kiện** | Đã đăng nhập; phòng có hợp đồng hiệu lực; tháng chưa ghi chỉ số |
| **Luồng chính** | 1. Chọn khu và tháng, app tải lịch sử chỉ số.<br>2. Bấm “Ghi chỉ số”, chọn phòng và nhập tháng, chỉ số điện/nước đầu – cuối.<br>3. App tự lấy chỉ số đầu từ bản ghi tháng lớn nhất nhỏ hơn tháng đang ghi.<br>4. Hiển thị tiêu thụ dự kiến = cuối − đầu ngay khi nhập.<br>5. Bấm Lưu, app gửi `POST /chi-so-dien-nuoc`; backend kiểm tra, ghi nhận; app tải lại danh sách. |
| **Luồng thay thế** | Chỉ số cuối nhỏ hơn đầu → `400` kèm `chi_tiet.truong`, app `setError` đúng ô. Tháng đã có chỉ số → `409`. Tiêu thụ điện cao hơn 50% trung bình 3 tháng → trả `canh_bao`, app hiện hộp thoại đối chiếu. |
| **Hậu điều kiện** | Bản ghi `chi_so_dien_nuoc` được tạo, `ghi_boi` = id người gọi, sẵn sàng cho phát hành hóa đơn. |

| Thành phần | UC07 – Phát hành hóa đơn tháng cho cả khu |
|---|---|
| **Tác nhân** | Chủ trọ, Quản lý |
| **Tiền điều kiện** | Vai trò `CHU_TRO` hoặc `QUAN_LY`; khu có biểu giá; tháng có chỉ số của phần lớn phòng |
| **Luồng chính** | 1. Chọn khu và tháng.<br>2. Bấm “Phát hành hóa đơn”, app khóa nút tránh bấm hai lần.<br>3. Gọi `POST /hoa-don/phat-hanh?thang=YYYY-MM&khuTro=ID`.<br>4. Backend mở transaction, lấy biểu giá, tính tiền phòng + điện + nước + rác + gửi xe cho từng hợp đồng hiệu lực.<br>5. Tạo `hoa_don` và `chi_tiet_hoa_don`, đặt hạn thanh toán.<br>6. Trả số hóa đơn đã tạo, danh sách bỏ qua, phòng thiếu chỉ số, cảnh báo bất thường; app hiển thị trong dialog. |
| **Luồng thay thế** | Phòng đã có hóa đơn → bỏ qua, không lỗi. Phòng chưa có chỉ số → đưa vào `thieu_chi_so`. Lỗi giữa chừng → `ROLLBACK` toàn bộ, trả `500`. |
| **Hậu điều kiện** | Hóa đơn và chi tiết được tạo nguyên tử (all-or-nothing), không có hóa đơn rác. |

| Mã | Use case | Luồng chính (tóm tắt) | Ngoại lệ |
|---|---|---|---|
| UC09 | Xác nhận thanh toán | Mở giao dịch chờ, xem ảnh biên lai, xác nhận; backend cộng `da_thu` và đổi trạng thái hóa đơn trong một transaction | Đã xác nhận → `409`; token hết hạn → `401` |
| UC14 | Đặt lịch xem phòng | Chọn phòng, ngày, giờ và gửi; backend kiểm tra phòng trống, không trùng khung giờ | Quá khứ → `400`; trùng giờ → `409`; phòng đã thuê → `400` |
| UC18 | Báo sự cố kèm ảnh | Chọn loại sự cố, mô tả, chọn ảnh, gửi multipart; ảnh lưu trên Supabase Storage | Sai định dạng hoặc quá 5 MB → `400`; mất mạng → giữ form |
| UC12 | Xem báo cáo, biểu đồ | Gọi song song 4 API báo cáo; vẽ biểu đồ cột doanh thu, biểu đồ tròn lấp đầy, bảng công nợ | `QUAN_LY` gọi doanh thu → `403` |

## 2.7. Yêu cầu phi chức năng

| Nhóm | Yêu cầu | Cách đáp ứng |
|---|---|---|
| Hiệu năng | Danh sách 60 phòng tải dưới 3 giây khi backend đã thức | Phân trang, `limit` hợp lý, RecyclerView tái sử dụng ViewHolder |
| Khả dụng | Render Free ngủ sau 15 phút | Timeout Retrofit 90 giây, thông báo “máy chủ đang khởi động” |
| Bảo mật | Không lưu mật khẩu, token JWT | SharedPreferences chỉ lưu token + hồ sơ; mật khẩu gửi một lần qua HTTPS |
| Bảo mật | Phân quyền thật ở backend | Middleware `xacThuc` + `choPhep`; app chỉ ẩn menu |
| Toàn vẹn | Không tạo hóa đơn trùng, không nhận chỉ số vô lý | `UNIQUE(hop_dong_id, thang)`, `CHECK(dien_cuoi >= dien_dau)` |
| Trải nghiệm | Không mất dữ liệu khi xoay màn hình | `configChanges` giữ nguyên Activity, `onSaveInstanceState` dự phòng |
| Tương thích | Máy Android 7.0 trở lên | `minSdk 24`, `targetSdk 37` |

## 2.8. Ràng buộc nghiệp vụ

1. **Tiền do backend tính**, app chỉ hiển thị: `tong_tien = gia_thue + (dien_cuoi − dien_dau) × gia_dien + (nuoc_cuoi − nuoc_dau) × gia_nuoc + phi_rac + phi_gui_xe`.
2. **Chỉ số cuối không nhỏ hơn chỉ số đầu** – chặn ở cả CSDL (`CHECK`) và API (`400`).
3. **Cảnh báo tăng vọt** khi tiêu thụ điện tháng này vượt 150% trung bình 3 tháng trước.
4. **Nợ quá 10 ngày**: `han_thanh_toan + 10 ngày < hôm nay` và hóa đơn chưa `DA_THU`.
5. **Một hóa đơn / hợp đồng / tháng**; **không xóa phòng đang có hợp đồng** (`409`); **`QUAN_LY` không xem doanh thu, không sửa biểu giá** (`403`).

# 3. Thiết kế cơ sở dữ liệu

## 3.1. Tổng quan

CSDL gồm **11 bảng** quan hệ trên PostgreSQL (Supabase). Định nghĩa nằm trong `backend/schema.sql`, dữ liệu mẫu trong `backend/seed.sql`; cả hai chạy lại được nhiều lần nhờ `DROP TABLE IF EXISTS ... CASCADE` và xóa dữ liệu cũ trước khi sinh lại.

| Nhóm | Bảng |
|---|---|
| Tài khoản | `nguoi_dung` |
| Cơ sở vật chất | `khu_tro`, `phong`, `bieu_gia` |
| Hợp đồng và tiêu thụ | `hop_dong`, `chi_so_dien_nuoc` |
| Hóa đơn và thanh toán | `hoa_don`, `chi_tiet_hoa_don`, `thanh_toan` |
| Dịch vụ | `bao_su_co`, `lich_xem_phong` |

## 3.2. Sơ đồ quan hệ thực thể (ERD)

![Sơ đồ quan hệ thực thể (ERD)](hinh/so-do-erd.png){width=100%}

## 3.3. Mô tả các bảng

| Bảng | Cột chính | Khóa ngoại | Ràng buộc quan trọng |
|---|---|---|---|
| `nguoi_dung` | `id`, `email`, `mat_khau_hash`, `ho_ten`, `sdt`, `cccd`, `vai_tro` | – | `email` UNIQUE, `cccd` UNIQUE, `vai_tro IN (CHU_TRO, QUAN_LY, NGUOI_THUE)` |
| `khu_tro` | `id`, `ten`, `dia_chi`, `phuong_xa`, `chu_tro_id`, `tien_ich` | `chu_tro_id → nguoi_dung.id` | `ON DELETE RESTRICT` |
| `phong` | `id`, `khu_tro_id`, `so_phong`, `dien_tich`, `gia_thue`, `suc_chua`, `trang_thai`, `anh_url` | `khu_tro_id → khu_tro.id` | `UNIQUE(khu_tro_id, so_phong)`, `trang_thai IN (TRONG, DA_THUE, DANG_SUA)`, `dien_tich > 0` |
| `bieu_gia` | `id`, `khu_tro_id`, `gia_dien`, `gia_nuoc`, `phi_rac`, `phi_gui_xe` | `khu_tro_id → khu_tro.id` | `khu_tro_id` UNIQUE (1-1), đơn giá `>= 0`, `ON DELETE CASCADE` |
| `hop_dong` | `id`, `phong_id`, `nguoi_thue_id`, `bat_dau`, `ket_thuc`, `tien_coc`, `so_nguoi`, `trang_thai` | `phong_id → phong.id`, `nguoi_thue_id → nguoi_dung.id` | `ket_thuc > bat_dau`, `trang_thai IN (HIEU_LUC, HET_HAN, DA_HUY)` |
| `chi_so_dien_nuoc` | `id`, `phong_id`, `thang`, `dien_dau`, `dien_cuoi`, `nuoc_dau`, `nuoc_cuoi`, `ghi_boi`, `ghi_luc` | `phong_id → phong.id`, `ghi_boi → nguoi_dung.id` | `UNIQUE(phong_id, thang)`, `dien_cuoi >= dien_dau`, `nuoc_cuoi >= nuoc_dau` |
| `hoa_don` | `id`, `hop_dong_id`, `thang`, `tong_tien`, `da_thu`, `han_thanh_toan`, `trang_thai` | `hop_dong_id → hop_dong.id` | `UNIQUE(hop_dong_id, thang)`, `0 <= da_thu <= tong_tien`, `trang_thai IN (CHUA_THU, MOT_PHAN, DA_THU, QUA_HAN)` |
| `chi_tiet_hoa_don` | `id`, `hoa_don_id`, `ten_khoan`, `so_luong`, `don_gia`, `thanh_tien` | `hoa_don_id → hoa_don.id` | các cột tiền `>= 0`, `ON DELETE CASCADE` |
| `thanh_toan` | `id`, `hoa_don_id`, `so_tien`, `hinh_thuc`, `anh_bien_lai`, `xac_nhan_boi`, `thoi_diem` | `hoa_don_id → hoa_don.id`, `xac_nhan_boi → nguoi_dung.id` | `so_tien > 0`, `hinh_thuc IN (TIEN_MAT, CHUYEN_KHOAN)`, `xac_nhan_boi` NULL = chờ xác nhận |
| `bao_su_co` | `id`, `phong_id`, `nguoi_bao_id`, `loai`, `mo_ta`, `anh_url`, `trang_thai`, `xu_ly_luc` | `phong_id → phong.id`, `nguoi_bao_id → nguoi_dung.id` | `trang_thai IN (MOI, DANG_XU_LY, DA_XU_LY)` |
| `lich_xem_phong` | `id`, `phong_id`, `khach_id`, `thoi_gian`, `trang_thai` | `phong_id → phong.id`, `khach_id → nguoi_dung.id` | `trang_thai IN (CHO_XAC_NHAN, DA_XAC_NHAN, TU_CHOI)`, `ON DELETE CASCADE` |

## 3.4. Chỉ mục

Mỗi khóa ngoại và cột lọc thường dùng đều có index: `idx_khu_tro_chu_tro`; `idx_phong_khu_tro`, `idx_phong_trang_thai`; `idx_hop_dong_phong`, `idx_hop_dong_nguoi_thue`, `idx_hop_dong_trang_thai`; `idx_chi_so_thang`; `idx_hoa_don_thang`, `idx_hoa_don_trang_thai`, `idx_hoa_don_han`; `idx_chi_tiet_hoa_don`; `idx_thanh_toan_hoa_don`; `idx_bao_su_co_phong`, `idx_bao_su_co_trang_thai`; `idx_lich_xem_phong_phong`, `idx_lich_xem_phong_trang_thai`.

## 3.5. Quyết định thiết kế

1. **Tiền lưu `INTEGER` (đồng)**, không dùng `FLOAT`, tránh sai số khi cộng điện, nước, rác, gửi xe.
2. **`thang` lưu `CHAR(7)` dạng `YYYY-MM`** để so sánh chuỗi đúng thứ tự thời gian, có `CHECK` định dạng.
3. **`UNIQUE(phong_id, thang)`** và **`UNIQUE(hop_dong_id, thang)`** là chốt chặn cuối ở CSDL kể cả khi hai request đến đồng thời; backend vẫn kiểm tra trước để trả `409` thân thiện. Các `CHECK` ở tầng CSDL bảo vệ công tơ chạy lùi và chặn `da_thu` vượt `tong_tien`.
4. **`ON DELETE RESTRICT`** ở bảng nghiệp vụ (khu, phòng, hợp đồng, hóa đơn); chỉ `chi_tiet_hoa_don`, `bieu_gia`, `lich_xem_phong` dùng `CASCADE`.
5. **Một bảng `nguoi_dung` cho cả ba vai trò**; **`bieu_gia` tách khỏi `khu_tro`** để giá được chốt tại thời điểm phát hành, hóa đơn cũ không đổi khi sửa giá.

## 3.6. Dữ liệu mẫu

`seed.sql` sinh dữ liệu theo `CURRENT_DATE` nên tháng demo luôn là tháng hiện tại.

| Bảng | Số lượng | Ghi chú |
|---|---:|---|
| `nguoi_dung` | 47 | 1 chủ trọ, 1 quản lý, 45 người thuê; mật khẩu `123456` |
| `khu_tro` | 3 | Bình Thạnh, Thủ Đức, Gò Vấp |
| `phong` | 60 | 20 phòng/khu: 15 đã thuê, 3 trống, 2 đang sửa |
| `bieu_gia` | 3 | Mỗi khu một biểu giá |
| `hop_dong` | 45 | Mỗi phòng đã thuê một hợp đồng hiệu lực |
| `chi_so_dien_nuoc` | 315 | 45 phòng × 7 tháng |
| `hoa_don` | 270 | 45 hợp đồng × 6 tháng |
| `chi_tiet_hoa_don` | 1350 | 5 khoản/hóa đơn |
| `thanh_toan` | 234 | Nhiều trạng thái, có giao dịch chờ xác nhận |
| `bao_su_co` | 10 | Đủ 3 trạng thái |
| `lich_xem_phong` | 9 | Đủ 3 trạng thái |

Dữ liệu cài sẵn để demo: 9 phòng trống cho app Client; 5 phòng có tháng gần nhất tiêu thụ điện gấp 3 lần bình thường; nhiều hóa đơn quá hạn hơn 10 ngày; hóa đơn tháng gần nhất đủ `CHUA_THU`, `MOT_PHAN`, `DA_THU`.

# 4. Thiết kế API

## 4.1. Nguyên tắc

- REST đúng động từ: `GET` đọc, `POST` tạo, `PATCH` sửa một phần, `DELETE` xóa; tên trường `snake_case` thống nhất với CSDL.
- Mọi quyết định nghiệp vụ nằm ở backend; SQL luôn dùng tham số `$1, $2`, không nối chuỗi.
- Xác thực JWT, mật khẩu băm bcrypt, không bao giờ trả `mat_khau_hash`.
- Lỗi trả JSON `{"loi": "..."}`, kèm `chi_tiet` khi cần chỉ rõ trường sai.

## 4.2. Luồng xác thực

```text
POST /auth/dang-nhap
   -> bcrypt.compare(matKhau, mat_khau_hash)
   -> jwt.sign({ id, vaiTro, hoTen, email }, JWT_SECRET, 7d)
   -> App lưu token, gửi header Authorization: Bearer <token>
   -> xacThuc (sai/thiếu -> 401) -> choPhep(...vaiTro) (sai vai trò -> 403)
```

## 4.3. Danh sách endpoint

Ký hiệu quyền: **P** = public, **T** = `NGUOI_THUE`, **Q** = `CHU_TRO` + `QUAN_LY`, **C** = chỉ `CHU_TRO`, **A** = mọi vai trò đã đăng nhập.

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

Chi tiết body, query, response mẫu và mã lỗi của từng endpoint nằm trong `backend/api.md` (mục 18–19 đối chiếu route → file xử lý và màn hình → endpoint). Postman collection có 46 request, tự lưu token sau khi đăng nhập.

## 4.4. Ma trận phân quyền

| Chức năng | Chủ trọ | Quản lý | Người thuê |
|---|:---:|:---:|:---:|
| Xem khu / phòng / hợp đồng | ✓ | ✓ | Chỉ dữ liệu của mình |
| Tạo, sửa, xóa khu và phòng; tạo, hủy hợp đồng | ✓ | ✗ (403) | ✗ (403) |
| Xem biểu giá | ✓ | ✓ | ✗ (403) |
| Sửa biểu giá | ✓ | ✗ (403) | ✗ (403) |
| Ghi chỉ số điện nước | ✓ | ✓ | ✗ (403) |
| Phát hành hóa đơn tháng | ✓ | ✓ | ✗ (403) |
| Xác nhận thanh toán | ✓ | ✗ (403) | ✗ (403) |
| Xem doanh thu | ✓ | ✗ (403) | ✗ (403) |
| Xem công nợ, lấp đầy, bất thường | ✓ | ✓ | ✗ (403) |
| Xác nhận lịch xem | ✓ | ✗ (403) | ✗ (403) |
| Xử lý sự cố | ✓ | ✓ | ✗ (403) |
| Gửi thanh toán, báo sự cố | ✗ | ✗ | ✓ |

## 4.5. Mã trạng thái

| Mã | Tình huống điển hình |
|---|---|
| 200 | Lấy danh sách, cập nhật, xác nhận thành công |
| 201 | Tạo tài khoản, khu, phòng, hợp đồng, chỉ số, hóa đơn, thanh toán, sự cố, lịch |
| 400 | Thiếu trường, sai định dạng, chỉ số cuối < đầu, vượt sức chứa, thiếu ảnh |
| 401 | Không token, token sai/hết hạn, sai mật khẩu |
| 403 | Đã đăng nhập nhưng sai vai trò hoặc không sở hữu dữ liệu |
| 404 | Không tìm thấy tài nguyên hoặc route |
| 409 | Trùng tháng, trùng số phòng, phòng đã thuê, giao dịch đã xác nhận |
| 500 / 502 | Lỗi không lường trước / Supabase Storage lỗi |

# 5. Thiết kế giao diện App Admin và App Client

> **555Rental Admin**: package `com.nhom555.rentaladmin`, Java + XML, `minSdk 24`, `targetSdk 37`, Material Components 1.12.0.
> **555Rental Khách**: Flutter 3.35+, Material 3, 18 màn hình, một tầng `ApiService` dùng chung.

## 5.1. Kiến trúc App Admin

```text
com.nhom555.rentaladmin
├── data/   ApiClient (Retrofit, interceptor token, timeout 90s), ApiService,
│           ApiCallback (2xx/401/4xx/mất mạng), TokenStore, model/ (42 DTO)
├── ui/     login/ main/ tongquan/ khutro/ phong/ hopdong/ chiso/
│           hoadon/ thanhtoan/ suco/ lichxem/ baocao/ common/
└── util/   DinhDang, GiaoDien, TrangThai, Anh
```

Luồng dữ liệu một chiều: `Fragment/Activity` → `ApiService` → `Retrofit/OkHttp` (gắn `Authorization: Bearer`) → Backend → `ApiCallback` → cập nhật View. Trạng thái màn hình do `TrangThaiManHinh` quản lý (đang tải / xong / lỗi / rỗng); ba `Activity` khai báo `configChanges` để xoay màn hình không tạo lại Activity.

## 5.2. Sơ đồ điều hướng App Admin

![Sơ đồ kiến trúc App Admin](hinh/so-do-kien-truc.png){width=52%}

`QUAN_LY` chỉ thấy **Ghi chỉ số**, **Sự cố**, **Địa chỉ API**, **Đăng xuất**; màn mặc định là Ghi chỉ số. `CHU_TRO` thấy đủ 10 mục nghiệp vụ. Nếu `QUAN_LY` cố mở màn bị chặn bằng deep link, `MainActivity` kiểm tra lại id mục và quay về màn mặc định.

## 5.3. Danh sách màn hình App Admin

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

Ngoài ra có 6 layout dialog dùng lại: `dialog_khu_tro` (thêm/sửa khu và biểu giá), `dialog_phong`, `dialog_hop_dong`, `dialog_chi_so`, `dialog_phat_hanh`, `dialog_su_co`. Giao diện dùng bảng màu `brand_700 #1B4A63`, `brand_500 #0E7490`, nền `#F4F7F9`, thẻ trắng bo góc 16dp; `TrangThaiManHinh` bọc `FrameLayout` với bốn lớp đang tải / thành công / rỗng / lỗi kèm nút “Thử lại”.

## 5.4. Ảnh minh chứng giao diện Admin

![Màn hình đăng nhập](hinh/admin-dang-nhap.png){width=24%} ![Màn hình Tổng quan](hinh/admin-tong-quan.png){width=24%} ![Danh sách phòng kèm bộ lọc](hinh/admin-phong.png){width=24%}

![Màn hình ghi chỉ số](hinh/admin-ghi-chi-so.png){width=24%} ![Hóa đơn và nút phát hành](hinh/admin-hoa-don.png){width=24%} ![Báo cáo có biểu đồ](hinh/admin-bao-cao.png){width=24%}

## 5.5. Kiến trúc mã nguồn App Client

```text
client-flutter/lib/
├── main.dart   MaterialApp, điều hướng khi hết phiên
├── core/       api_service (token, timeout 90s, UTF-8, 401),
│               api_exception, dinh_dang
├── models/     nguoi_dung, phong, lich_xem_phong, hop_dong, hoa_don,
│               thanh_toan, su_co, nhac_han, ho_tro
└── ui/         theme, widgets/ (anh_mang, trang_thai), screens/ (18 màn hình)
```

- **Một cửa vào API**: mọi màn hình gọi `ApiService` (các hàm `get`, `post`, `postMultipart`, `delete`); không nơi nào dùng `http` trực tiếp, nên đổi `baseUrl`, thêm header hay xử lý `401` chỉ ở một chỗ.
- **Model tự đọc JSON**: mỗi model có `tuJson(Map)` chịu được dữ liệu “bẩn” của PostgreSQL (`NUMERIC` trả chuỗi, cột nullable, mảng JSON lồng nhau).
- **UI tách khỏi dữ liệu**: `Future` tạo trong `initState` hoặc khi bấm Lọc/Tải lại, không tạo trong `build`; các khối `KhungDangTai`, `ManHinhLoi`, `MucRong` dùng chung cho 18 màn hình.

## 5.6. Sơ đồ điều hướng App Client

```text
main() -> daDangNhap?
  ├─ có token  -> HomeShell (NavigationBar 5 tab + Drawer)
  └─ chưa có   -> LoginScreen -> RegisterScreen -> HomeShell

HomeShell
├─ Tab 0 Trang chủ .... HomeTab -> Contracts / Reminders / InvoiceDetail
├─ Tab 1 Tìm phòng .... RoomsTab -> RoomDetail -> Booking
├─ Tab 2 Hóa đơn ...... InvoicesTab -> InvoiceDetail -> Payment / PaymentHistory
├─ Tab 3 Sự cố ........ IncidentsTab -> IncidentCreate
├─ Tab 4 Tài khoản .... AccountTab -> Contracts / MyBookings / PaymentHistory
│                                   / Reminders / ApiSettings
└─ AppBar ............. badge nhắc hạn -> Reminders
```

`Navigator.push` + `MaterialPageRoute` cho màn chi tiết; trả kết quả bằng `Navigator.pop(true)` để màn trước tải lại. `HomeShell` dùng `IndexedStack` giữ trạng thái 5 tab; khi `ApiService` phát hiện `401`, callback `khiHetPhien` đẩy về `LoginScreen(daHetPhien: true)` và xóa stack.

## 5.7. Danh sách màn hình App Client

| # | Màn hình | Tệp | API sử dụng | Điểm chính |
|---|---|---|---|---|
| 1 | Đăng nhập | `login_screen.dart` | `POST /auth/dang-nhap` | Form + validator, 3 trạng thái, tài khoản demo |
| 2 | Đăng ký | `register_screen.dart` | `POST /auth/dang-ky` | 5 ô validate, kiểm tra nhập lại mật khẩu |
| 3 | Khung chính | `home_shell.dart` | `GET /nhac-han` | 5 tab, Drawer, badge nhắc hạn, FAB báo sự cố |
| 4 | Trang chủ | `home_tab.dart` | `/nhac-han`, `/hop-dong/cua-toi` | Banner nhắc hạn, 4 lối tắt, tóm tắt hợp đồng |
| 5 | Tìm phòng | `rooms_tab.dart` | `GET /phong` | Lọc khu vực/giá/diện tích, `ListView.builder` |
| 6 | Chi tiết phòng | `room_detail_screen.dart` | `GET /phong/:id` | Ảnh lớn, bảng giá, tiện ích, liên hệ |
| 7 | Đặt lịch xem | `booking_screen.dart` | `POST /lich-xem-phong` | DatePicker + TimePicker, chặn quá khứ |
| 8 | Lịch xem của tôi | `my_bookings_screen.dart` | `/lich-xem-phong/cua-toi` | Hủy có hộp thoại, SnackBar **Hoàn tác** |
| 9 | Hợp đồng | `contracts_screen.dart` | `GET /hop-dong/cua-toi` | Tiến trình thời hạn, cảnh báo ≤ 30 ngày |
| 10 | Hóa đơn | `invoices_tab.dart` | `GET /hoa-don/cua-toi` | Tổng nợ, lọc Tất cả/Còn nợ/Đã đủ |
| 11 | Chi tiết hóa đơn | `invoice_detail_screen.dart` | `GET /hoa-don/cua-toi` | Các khoản, chỉ số, lịch sử thanh toán |
| 12 | Xác nhận thanh toán | `payment_screen.dart` | `POST /thanh-toan` | Số tiền, hình thức, ảnh biên lai, chống gửi trùng |
| 13 | Lịch sử thanh toán | `payment_history_screen.dart` | `GET /thanh-toan/cua-toi` | Lọc đã/chờ xác nhận, xem ảnh biên lai |
| 14 | Sự cố | `incidents_tab.dart` | `GET /bao-su-co/cua-toi` | Thống kê, lọc, timeline 3 bước |
| 15 | Báo sự cố | `incident_create_screen.dart` | `/hop-dong/cua-toi`, `POST /bao-su-co` | Chọn phòng, loại sự cố, mô tả, ảnh |
| 16 | Nhắc hạn | `reminders_screen.dart` | `GET /nhac-han` | Việc cần làm, danh sách hóa đơn/hợp đồng |
| 17 | Tài khoản | `account_tab.dart` | `GET /auth/toi` | Hồ sơ, lối tắt, đổi API, đăng xuất |
| 18 | Địa chỉ API | `api_settings_screen.dart` | `GET /health` | Đổi backend, kiểm tra kết nối |

## 5.8. Xử lý lỗi và trải nghiệm người dùng

| Tình huống | Cách xử lý |
|---|---|
| Render Free ngủ đông | Timeout **90 giây**, thông điệp “Máy chủ chưa phản hồi sau 90 giây” |
| Mất mạng / sai URL | Bắt `SocketException`, `http.ClientException` → thông điệp thân thiện + nút Thử lại |
| Token hết hạn (401) | Chỉ coi là hết phiên khi **đang có token**, nhờ vậy sai mật khẩu vẫn hiện đúng thông báo |
| Tiếng Việt lỗi font | Đọc `utf8.decode(res.bodyBytes)` thay vì `res.body` |
| Widget đã đóng / bấm nhiều lần | `if (!mounted) return;` sau mỗi `await`; cờ `_dangGui` khóa nút gửi |
| JSON lạ (NUMERIC dạng chuỗi, null) | Hàm `chuoi()`, `soNguyen()`, `soThuc()` chịu được `int`, `double`, `String`, `null` |

## 5.9. Ảnh minh chứng giao diện Client

![Hợp đồng thuê – cảnh báo còn 15 ngày](../minh-chung/client-09-hop-dong.png){width=30%} ![Báo sự cố kèm ảnh](../minh-chung/client-10b-bao-su-co.png){width=30%} ![Tìm phòng sau khi Admin thêm phòng P999](../minh-chung/client-12-lien-thong.png){width=30%}

# 6. Triển khai

## 6.1. Kiến trúc triển khai

```text
App Android (Retrofit) --+
                         +--> HTTPS --> Render (Node.js/Express)
App Flutter (http) ------+                   |-- pg Pool (SSL) --> Supabase PostgreSQL
                                            +-- HTTPS --------> Supabase Storage (anh)
```

Backend và hai app dùng chung một CSDL Supabase; ảnh biên lai và sự cố lưu trên Supabase Storage, CSDL chỉ lưu URL. Render Free cấp domain HTTPS và tự cấp biến `PORT`.

## 6.2. Chuẩn bị Supabase và Render

1. Tạo project Supabase Free; **SQL Editor** chạy lần lượt `backend/schema.sql` rồi `backend/seed.sql`; kiểm tra `SELECT count(*) FROM phong;` → 60, `hop_dong` → 45, `hoa_don` → 270.
2. **Storage** tạo bucket `anh` và bật Public; **Connect → Connection pooling → Session mode**, cổng `5432`, copy chuỗi kết nối (không dùng Direct connection vì là IPv6).
3. Render → **New → Blueprint** → chọn repo GitHub; Render đọc `backend/render.yaml`, tạo service `rental-nhom555-api`; điền các biến `sync: false` rồi Apply. Cách thủ công dùng Root Directory `backend`, Runtime Node, Build `npm install`, Start `node src/index.js`, Health Check Path `/health`.

## 6.3. Biến môi trường trên Render

| Biến | Giá trị |
|---|---|
| `DATABASE_URL` | Chuỗi Session pooler cổng 5432 |
| `JWT_SECRET` / `JWT_HAN` | Chuỗi ngẫu nhiên ≥ 32 ký tự, không commit / `7d` |
| `PGSSL` / `NODE_ENV` | `true` / `production` |
| `SUPABASE_URL` / `SUPABASE_SERVICE_KEY` | `https://<PROJECT_REF>.supabase.co` / service role key, chỉ đặt trên server |
| `SUPABASE_BUCKET` | `anh` |

## 6.4. Kiểm tra sau triển khai

```bash
curl https://rental-nhom555-api.onrender.com/health
# {"ok":true,"ten":"555Rental API - Nhóm 555","phien_ban":"1.0.0","db":"ok"}
curl -i https://rental-nhom555-api.onrender.com/khu-tro        # 401 vì thiếu token
```

## 6.5. Bảo mật triển khai

`.env` nằm trong `.gitignore`, repo chỉ có `.env.example`; `SUPABASE_SERVICE_KEY` chỉ đặt trên Render, không nhúng vào app; JWT secret riêng cho production; CORS bật và có thể giới hạn origin; đã tắt `x-powered-by`; mọi truy vấn dùng tham số và đã kiểm thử SQL injection.

## 6.6. Trạng thái triển khai

- **CSDL Supabase**: đã chạy `schema.sql` + `seed.sql` trên PostgreSQL 17 (Session pooler, region `ap-southeast-1`); kiểm tra lại 60 phòng, 45 hợp đồng, 315 chỉ số, 270 hóa đơn, 1350 chi tiết, 234 thanh toán, 3 khu, 47 người dùng, 44 hóa đơn quá hạn.
- **Backend trên CSDL thật**: smoke test **18/18 ca đạt** (health, đăng nhập 3 vai trò, 401/403, tìm phòng, hợp đồng, hóa đơn, báo cáo, chặn chỉ số lùi, SQL injection); dữ liệu mẫu không đổi.
- **Render**: service `rental-nhom555-api` đủ biến môi trường, bản deploy mới nhất `live`, `healthCheckPath=/health`. Kiểm tra production: `/health` trả `200` + `"db":"ok"`; `/phong` trả phòng trống thật; đăng nhập đúng `200` + JWT, sai `401`; `/hoa-don` thiếu token `401`; `/bao-cao/doanh-thu` khớp seed; `?dienTichTu=abc` → `400`; `?trangThai=QUA_HAN` → 44 hóa đơn.
- **Upload ảnh production**: `POST /upload/anh` (field `anh`) trả `201` kèm URL công khai trên bucket `anh`.

# 7. Kiểm thử

## 7.1. Cách chạy

Bộ kiểm thử end-to-end nằm trong `backend/test/`, dùng PGlite (PostgreSQL nhúng) + socket server: chạy `schema.sql`, `seed.sql`, khởi động Express trên cổng test rồi gọi API thật bằng `fetch`.

```bash
cd backend && npm install && npm test     # test:sql + test:api
```

GitHub Actions chạy lại toàn bộ bộ test mỗi lần push vào `main` (`.github/workflows/backend-test.yml`). Kết quả lần chạy cuối: **88/88 ca đạt**.

## 7.2. Chín nhóm ca kiểm thử backend

88 ca được gom thành 9 nhóm kịch bản dưới đây; mỗi nhóm chạy nhiều khẳng định (`kiemTra`) trên cùng một luồng nghiệp vụ.

| # | Ca kiểm thử | Dữ liệu vào | Mong đợi → thực tế | Đạt |
|---|---|---|---|---|
| 1 | Đăng nhập sai mật khẩu, gọi API không token | `chutro@555rental.vn` + `sai_mat_khau`; `GET /auth/toi` không header | `401` cả hai, không lộ email → `{"loi":"Email hoặc mật khẩu không đúng"}`, `{"loi":"Thiếu token đăng nhập"}` | ✅ |
| 2 | Phân quyền sai vai trò | Token `NGUOI_THUE` gọi `GET /nguoi-dung`; token `QUAN_LY` gọi `PATCH /bieu-gia/1`, `GET /bao-cao/doanh-thu` | `403` cả ba → `{"loi":"Không có quyền thực hiện chức năng này"}` | ✅ |
| 3 | Không tìm thấy tài nguyên | `GET /khong-ton-tai`; `GET /hoa-don/999999` | `404` → thông báo đường dẫn không tồn tại; hóa đơn `404` | ✅ |
| 4 | Chỉ số cuối nhỏ hơn đầu | `phong_id=2`, `dien_cuoi=10`, đầu thực tế 1659 | `400` + `chi_tiet.truong = dien_cuoi` → đúng `{truong, dien_dau: 1659, dien_cuoi: 10}` | ✅ |
| 5 | Ghi trùng chỉ số một tháng | Ghi lại `phong_id=1`, `thang=2026-11` lần 2 | `409`, không tạo bản ghi mới → `{"loi":"Phòng 101 đã ghi chỉ số tháng 2026-11"}` | ✅ |
| 6 | Phát hành hóa đơn hàng loạt | `POST /hoa-don/phat-hanh?thang=2026-11&khuTro=2` sau khi ghi đủ 15 chỉ số | `201`, 15 hóa đơn × 5 khoản, tổng khớp `tong_tien`, có cảnh báo → đúng, `so_hoa_don_da_tao=15` | ✅ |
| 7 | Phát hành lần 2 không nhân đôi | Gọi lại đúng tháng + khu | `201`, tạo 0, `bo_qua` 15 → đúng, lý do “Đã có hóa đơn tháng này” | ✅ |
| 8 | Rollback khi lỗi giữa transaction | Trigger tạm báo lỗi khi `UPDATE hoa_don`, gọi `PATCH /thanh-toan/:id/xac-nhan` | `500`; `xac_nhan_boi` vẫn NULL → đúng; bỏ trigger xác nhận lại `200`, cộng đúng tiền | ✅ |
| 9 | SQL injection ở tìm phòng | `GET /phong?khuVuc='; DROP TABLE phong; --` | `200`, bảng `phong` còn nguyên → đúng, `information_schema` vẫn có bảng | ✅ |

## 7.3. Minh chứng và kiểm thử trên PostgreSQL thật

- Console khi chạy `npm test` ngày 29/11/2026: `=== KẾT QUẢ: 88/88 đạt, 0 hỏng ===`; workflow `Backend tests` chạy lại 88 ca sau mỗi lần push.
- `/health` trên API production trả `{"ok":true,"db":"ok","phien_ban":"1.0.0"}`; `GET /bao-cao/doanh-thu` và `PATCH /bieu-gia/:id` bằng token `QUAN_LY` trả `403`; `GET /hoa-don` không token trả `401`.
- Ngày 11/11/2026, chạy `schema.sql` + `seed.sql` trên project Supabase rồi trỏ backend vào CSDL thật (SSL, Session pooler): smoke test **18/18 ca đạt** — health, đăng nhập 3 vai trò, 401/403, đếm đúng 3 khu / 9 phòng trống / 45 hợp đồng / ≥ 270 hóa đơn, báo cáo doanh thu, chặn chỉ số lùi, SQL injection.
- Sau khi chạy, `chi_so_dien_nuoc` vẫn 315 dòng – không phát sinh ghi rác.

## 7.4. Tám ca tiêu biểu trong 26 ca kiểm thử App Admin

Bảng đầy đủ 26 ca nằm ở phụ lục mục 9; dưới đây là 8 ca đại diện cho các nhóm nghiệp vụ (đăng nhập, phân quyền, validate, ghi chỉ số, hóa đơn, thanh toán, lỗi mạng, xoay màn hình).

| Mã | Chức năng | Dữ liệu vào | Mong đợi → thực tế | Đạt |
|---|---|---|---|---|
| TC-A01 | Đăng nhập đúng, lưu phiên | `chutro@555rental.vn` / `123456`, mở lại app | Vào Tổng quan, lưu token `CHU_TRO` → `200`, token 243 ký tự; `am force-stop` rồi mở lại vẫn vào thẳng | ✅ |
| TC-A04 | Drawer tài khoản `QUAN_LY` | `quanly@555rental.vn` / `123456` | Chỉ còn Ghi chỉ số, Sự cố, Địa chỉ API, Đăng xuất → đúng 4 mục; doanh thu `403` | ✅ |
| TC-A08 | Validate form thêm phòng | Bỏ trống số phòng, diện tích, sức chứa, giá thuê | Không gọi API, báo đỏ 4 ô → đúng “Nhập số phòng”, “Diện tích phải lớn hơn 0”, “Sức chứa tối thiểu 1 người”, “Giá thuê phải lớn hơn 0” | ✅ |
| TC-A14 | Chặn điện cuối nhỏ hơn đầu | `dien_dau=900`, `dien_cuoi=100` | `400`, viền đỏ ô Điện cuối → đúng `chi_tiet.truong=dien_cuoi`, dialog giữ nguyên | ✅ |
| TC-A16 | Phát hành hóa đơn tháng | `thang=2026-10&khuTro=1` | Tạo cho phòng đủ chỉ số, bỏ qua phòng đã có → `201`, tạo 0, bỏ qua 15 phòng | ✅ |
| TC-A19 | Xác nhận thanh toán, xem biên lai | Giao dịch chờ id 236, 1.658.500 đ | Mở được ảnh biên lai từ Supabase → ảnh PNG tải đủ, SHA-256 trùng file gốc | ✅ |
| TC-A24 | Mất mạng và Thử lại | Chế độ máy bay, kéo xuống tải lại | App không văng, hiện “Không tìm thấy máy chủ…” + nút THỬ LẠI → bật mạng tải lại đủ | ✅ |
| TC-A25 | Xoay ngang giữ dữ liệu | Dialog ghi chỉ số 1919 / 2100 / 180 / 190 | Không cắt cụt, giữ nguyên 4 số → `layout-land` + lưu tạm, điền lại đúng sau khi xoay | ✅ |

## 7.5. Mười ca kiểm thử App Client

| Mã | Chức năng | Dữ liệu vào | Mong đợi → thực tế | Đạt |
|---|---|---|---|---|
| TC-C01 | Đăng nhập đúng, lưu phiên | `nguoithue01@555rental.vn` / `123456` | Vào Trang chủ, lưu token + `NGUOI_THUE` → `200`, token 243 ký tự, lưu `shared_preferences` | ✅ |
| TC-C02 | Đăng nhập sai mật khẩu | `nguoithue01@555rental.vn` / `sai123` | Ở lại màn đăng nhập, không coi là hết phiên → `401`, hiện đúng thông điệp backend | ✅ |
| TC-C03 | Validate đăng nhập/đăng ký | Chuỗi rỗng; `abc`/`123`; `123456` nhập lại `654321` | Báo đúng 4 thông báo, không gọi API → 4 widget test đều pass | ✅ |
| TC-C04 | Tìm phòng và bộ lọc | `khuVuc=Bình Thạnh`; `giaDen=3000000`; `giaTu=-1` | Đúng khu; dưới 3 triệu trả rỗng + màn “Không tìm thấy”; giá âm bị chặn → 3 phòng; `[]` + `MucRong`; `400` | ✅ |
| TC-C05 | Chi tiết phòng và đặt lịch | `phong_id=17`, thời gian tương lai; sau đó `2020-01-01` | Hiện ảnh, giá, tiện ích; tạo `CHO_XAC_NHAN`; quá khứ bị chặn → `200`; `201` id 12; `400` | ✅ |
| TC-C06 | Hủy lịch và Hoàn tác | Lịch id 11 (`CHO_XAC_NHAN`); lịch id 1 (`DA_XAC_NHAN`) | Hủy được, SnackBar 6 giây có Hoàn tác; lịch đã xác nhận không hủy → `200`; tạo lại `201` id 13; trùng giờ `409`; id 1 `404` | ✅ |
| TC-C07 | Hóa đơn và thanh toán biên lai | Hóa đơn id 1 còn nợ `1904800`; ảnh PNG | Chi tiết 5 khoản, điện 1637→1919, nước 174→180; gửi ảnh `201`; gửi lần 2 bị chặn → 282 kWh, 6 m³; `201`; `409` | ✅ |
| TC-C08 | Cảnh báo hợp đồng ≤ 30 ngày | Hợp đồng id 1: `2026-01-01` → `2026-12-31` (còn 15 ngày, 16/12/2026) | ≤ 30 ngày hiện khối cam “còn N ngày”; quá hạn khối đỏ → `so_ngay_con_lai=15`, app hiện thanh cam + “Hợp đồng sắp hết hạn (còn 15 ngày)”; unit test 20 ngày `sapHetHan=true` | ✅ |
| TC-C09 | Báo sự cố kèm ảnh | `phong_id=1` (có hợp đồng); `phong_id=2` (không thuê) | `201`, ảnh lên Supabase, timeline “Đã gửi”; phòng không thuê `403` → đúng, `403` “Bạn không có hợp đồng hiệu lực ở phòng này” | ✅ |
| TC-C10 | Nhắc hạn và lỗi phiên/mạng | Token rỗng; `tokenrac`; không có mạng | Hóa đơn quá hạn 36 ngày (16/12/2026); mất mạng có banner + nút Thử lại, app không văng; token sai về đăng nhập → `-36` ngày; `401`; bắt `SocketException` | ✅ |

## 7.6. Hai mươi mốt test tự động

```powershell
cd client-flutter && flutter test     # 00:00 +21: All tests passed!
```

| Nhóm | Số test | Nội dung |
|---|---:|---|
| `dinh_dang_test.dart` | 8 | Định dạng tiền VND (`3809600 → 3.809.600 đ`), rút gọn triệu/tỷ, ngày `dd/MM/yyyy`, tháng hóa đơn, đọc ngày ISO, nhắc hạn (12 / 0 / −3 ngày), số ngày còn lại, rút gọn văn bản |
| `models_test.dart` | 8 | `Phong`, `HopDong`, `HoaDon`, `ThanhToan`, `SuCo`, `LichXemPhong`, `NhacHan`, `KetQuaDangNhap` – đọc JSON “bẩn”, `sapHetHan`, nhãn trạng thái tiếng Việt |
| `login_screen_test.dart` | 5 | Bỏ trống email/mật khẩu, sai định dạng, điền tài khoản demo, nhập lại mật khẩu không khớp, quay lại màn trước |

## 7.7. Kiểm thử tĩnh

| Hạng mục | Lệnh | Kết quả |
|---|---|---|
| Phân tích mã | `flutter analyze` | **No issues found!** (4–5 giây) |
| Kiểm thử | `flutter test` | **21/21 pass** |
| Cú pháp backend | `node --check src/index.js`, `node --check src/routes/khach.js` | Không lỗi |
| Build release | `flutter build apk --release` | `app-release.apk` 55,3 MB, ký bằng keystore `CN=Nguyen Pham Chi Thanh` |

# 8. Phân công và tiến độ

## 8.1. Phân công và tỷ lệ đóng góp

| Thành viên | MSSV | Phần việc chính | Tỷ lệ |
|---|---|---|---:|
| A – Nguyễn Việt Quang | 231A290134 | Backend Node.js + PostgreSQL, triển khai Render, 88 ca kiểm thử backend (9 nhóm), mục 3–4–6, README | 34% |
| B – Trần Phước Vinh | 231A290104 | App Admin Android (Java + XML), 26 ca kiểm thử, mục 2 và mục 5 (Admin) | 33% |
| C – Nguyễn Phạm Chí Thành | 231A010308 | App Client Flutter + route `khach.js`, 10 ca + 21 test tự động, mục 1 và mục 5 (Client) | 33% |

Ba nhánh tách theo thư mục repo: `backend/` + `database/` (A), `admin-android/` (B), `client-flutter/` + `backend/src/routes/khach.js` (C). Hợp đồng API chốt từ tuần 9 nên ba nhánh phát triển song song, chỉ ghép ở bước kiểm thử tích hợp.

## 8.2. Tiến độ theo tuần

| Tuần | A – Backend | B – App Admin | C – App Client |
|---|---|---|---|
| 8–9 | Tạo repo, chọn stack, Supabase + Render; `schema.sql`, `seed.sql`, Express, JWT + bcrypt, `/health` | Đọc đề, chốt API contract, dựng khung Gradle; `ApiClient`, `ApiService`, đăng nhập | Đọc đề, chốt JSON response, dựng khung Flutter; `ApiService`, 8 model, đăng nhập / đăng ký |
| 10–11 | CRUD khu trọ, phòng, hợp đồng, biểu giá, phân quyền; deploy Render, kiểm 401/403 | Khu trọ, phòng, hợp đồng; nối API thật, sửa lỗi `GET /phong` | Tìm phòng, chi tiết phòng, đặt / hủy lịch; hợp đồng, hóa đơn, chi tiết hóa đơn |
| 12–13 | Ghi chỉ số, chặn cuối < đầu, cảnh báo tăng vọt; phát hành hóa đơn hàng loạt | Ghi chỉ số có prefill, tính tiêu thụ; hóa đơn, lọc nợ > 10 ngày | Xác nhận thanh toán kèm biên lai; sự cố, nhắc hạn, tài khoản |
| 14–15 | Báo cáo, `api.md`, Postman, 88 ca kiểm thử; rà 18 mục, quay video, Q&A; chốt quyền lịch xem (chỉ chủ trọ) và rà soát toàn bộ báo cáo | Sự cố, lịch xem, báo cáo biểu đồ, APK release; rà 18 mục, quay video | `flutter analyze`, 21 test, APK release; rà 18 mục, quay video |

## 8.3. Đóng góp mã nguồn

Thống kê bằng `git shortlog -sne --no-merges origin/main` ngày 18/12/2026 (sau PR #8, `origin/main` `b88f030`, không tính 9 commit merge của các pull request) — **103 commit tác giả** (cộng 9 commit merge = **112 commit**):

| Thành viên | Tài khoản Git | Số commit | Phạm vi |
|---|---|---:|---|
| A – Nguyễn Việt Quang | `Quang`, `nvquangggit-sys` | 40 | `backend/`, `database/`, `docs/` |
| B – Trần Phước Vinh | `Vinh`, `tranphuocvinh205-bit` | 31 | `admin-android/` |
| C – Nguyễn Phạm Chí Thành | `ChiThanh`, `nguyenphamchithanh2005-pixel`, `Nguyen Pham Chi Thanh` | 32 | `client-flutter/`, `khach.js` |

Mỗi thành viên commit theo từng màn hình hoặc từng nhóm endpoint, không gộp một commit lớn, để lịch sử phản ánh đúng tiến độ.

# 9. Tự đánh giá

## 9.1. Kết quả đạt được

- Hệ thống chạy thật trên Internet: API tại `https://rental-nhom555-api.onrender.com`, CSDL PostgreSQL trên Supabase, hai app Android cài từ APK release và đã chạy trên emulator (Pixel 6 API 34 và Small Phone API 37).
- Nghiệp vụ trọn vòng: khu trọ → phòng → hợp đồng → ghi chỉ số → phát hành hóa đơn → thanh toán → báo cáo; phía khách có tìm phòng, đặt lịch, xem hóa đơn, gửi biên lai, báo sự cố.
- 88 ca kiểm thử backend, 36 ca kiểm thử thủ công trên app (26 Admin + 10 Client), 21 test tự động Flutter, CI chạy `flutter analyze` + `flutter test` mỗi lần push; tài liệu đầy đủ (`README.md`, `backend/api.md` 19 mục, kịch bản video, bộ câu hỏi bảo vệ).

## 9.2. Điểm làm tốt và hạn chế

- **Toàn vẹn dữ liệu**: thao tác nhiều bảng nằm trong transaction; `UNIQUE` và `CHECK` chặn dữ liệu sai ở tầng CSDL chứ không chỉ ở giao diện; backend trả một dạng lỗi duy nhất, app hiện đúng thông điệp tiếng Việt kèm nút thử lại.
- **Kiểm thử tự động**: 88 ca backend chạy trên PostgreSQL nhúng nên không phụ thuộc mạng; 21 test Flutter chạy trong CI.
- **Hạn chế**: chưa có thanh toán trực tuyến thật và thông báo đẩy; ảnh minh chứng được chụp trên emulator vì nhóm không có điện thoại thật; chưa phân trang ở danh sách hóa đơn, hợp đồng (tìm phòng đã có `page`/`limit`).

## 9.3. Hướng phát triển

Tích hợp VNPay/MoMo và đối soát tự động; thêm Firebase Cloud Messaging, xuất hóa đơn PDF gửi email; bổ sung phân trang và nhật ký thao tác (audit log).

## 9.4. Tự chấm điểm

Điểm tự chấm dựa trên khối lượng và chất lượng phần việc của từng thành viên.

| Thành viên | Điểm tự chấm |
|:--------------------------------|-----:|
| A – Nguyễn Việt Quang | 9,0 |
| B – Trần Phước Vinh | 8,5 |
| C – Nguyễn Phạm Chí Thành | 8,5 |
