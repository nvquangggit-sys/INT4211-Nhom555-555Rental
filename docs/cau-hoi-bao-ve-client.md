# Câu hỏi bảo vệ – App Client (Flutter)

> 10 câu hỏi thường gặp cho phần của thành viên C. Câu trả lời bám sát mã nguồn `client-flutter/` và `backend/src/routes/khach.js`.

---

## Câu 1. Vì sao chọn Flutter cho App Client? So với App Admin (Java + XML) có gì khác?

**Trả lời:**

- Flutter dùng một mã nguồn Dart cho Android/iOS, UI khai báo theo widget nên viết nhanh, đồng bộ giao diện; phù hợp phần Client nhiều màn hình hiển thị dữ liệu.
- App Admin cần truy cập phần cứng, dùng RecyclerView/Adapter truyền thống và Retrofit; nhóm muốn thử cả hai hướng công nghệ để so sánh.
- Điểm chung: cả hai app gọi **cùng một REST API**, dùng JWT, nên không phụ thuộc nền tảng. Nếu đổi app Admin sang Flutter cũng không phải sửa backend.

---

## Câu 2. App quản lý trạng thái thế nào? Vì sao không dùng Provider/Bloc?

**Trả lời:**

- Phạm vi Client chủ yếu là **đọc dữ liệu và gửi form**, ít trạng thái chia sẻ giữa các màn hình, nên dùng `StatefulWidget` + `FutureBuilder` là đủ và dễ đọc.
- Mỗi màn hình giữ `Future` trong `State`, tạo trong `initState` hoặc khi bấm Lọc/Tải lại. `FutureBuilder` tự hiển thị 3 trạng thái: waiting / error / data.
- Trạng thái toàn cục duy nhất là **phiên đăng nhập**, đặt trong singleton `ApiService` (token, họ tên, email, vai trò) và lưu bằng `shared_preferences`.
- `HomeShell` dùng `IndexedStack` để giữ trạng thái 5 tab khi chuyển qua lại, tránh gọi lại API.
- Nếu mở rộng (chat, thông báo realtime), có thể thêm Provider/Riverpod; hiện tại không cần để tránh phức tạp.

---

## Câu 3. Token được lưu và bảo vệ như thế nào? Xử lý 401 ra sao?

**Trả lời:**

- Sau đăng nhập, app lưu `token`, `id`, `hoTen`, `email`, `vaiTro` vào `shared_preferences`. **Không lưu mật khẩu.**
- Mỗi request cần đăng nhập có header `Authorization: Bearer <token>` do `ApiService._headers()` gắn tự động.
- `ApiService._xuLy()`: nếu status `401` **và đang có token** thì ném `PhienHetHanException`; `_goi()` bắt exception này, gọi `dangXuat()` (xóa token) và `khiHetPhien` → `main.dart` dùng `GlobalKey<NavigatorState>` đẩy về `LoginScreen(daHetPhien: true)`, xóa stack cũ.
- Điều kiện “đang có token” rất quan trọng: khi người dùng đăng nhập sai, backend trả 401 nhưng không có token → app hiện thông điệp “Email hoặc mật khẩu không đúng” thay vì nhảy màn hình.
- Hạn token 7 ngày (`JWT_HAN`, mặc định `7d`), hết hạn thì quy trình trên tự đưa về đăng nhập. Nhiều request cùng nhận `401` chỉ đẩy về đăng nhập một lần vì `_goi()` kiểm tra token còn hay đã bị xóa.

---

## Câu 4. Vì sao timeout 90 giây? Làm sao app không bị “treo” khi mạng chậm?

**Trả lời:**

- Backend deploy trên **Render Free**, gói này ngủ sau 15 phút không có request. Lần gọi đầu phải chờ Render khởi động, có thể 30–60 giây. Đặt timeout 90 giây để không báo lỗi oan.
- Mọi hàm `get/post/patch/delete/postMultipart` đều `.timeout(ApiService.thoiGianCho)`.
- `_goi()` bắt riêng `TimeoutException`, `SocketException`, `http.ClientException` và đổi thành `ApiException` với thông điệp tiếng Việt thân thiện.
- UI luôn có trạng thái đang tải (vòng xoay + khóa nút) và trạng thái lỗi có nút **Thử lại**, nên người dùng biết app đang chờ chứ không tưởng bị treo.

---

## Câu 5. Vì sao phải `utf8.decode(res.bodyBytes)` thay vì `res.body`?

**Trả lời:**

- package `http` suy ra charset từ header `Content-Type`. Nếu server không ghi `charset=utf-8`, `res.body` có thể giải mã theo Latin-1 → tiếng Việt thành “Nguy?n V?n Ch?”.
- `res.bodyBytes` là byte gốc; `utf8.decode(...)` luôn cho đúng UTF-8. Đây là lỗi rất hay gặp khi làm app tiếng Việt.
- Tương tự, khi gửi JSON, app đặt `Content-Type: application/json; charset=utf-8` và dùng `jsonEncode` (Dart luôn xuất UTF-8).

---

## Câu 6. Gửi ảnh biên lai/ảnh sự cố như thế nào? Làm sao chống gửi trùng?

**Trả lời:**

- Dùng `image_picker` chọn ảnh từ thư viện, giới hạn `maxWidth` và `imageQuality` để giảm dung lượng.
- `ApiService.postMultipart()` tạo `http.MultipartRequest`, thêm các field text (`hoa_don_id`, `so_tien`, `hinh_thuc`) và file ở field `anh` bằng `MultipartFile.fromPath`.
- Backend dùng `multer` memoryStorage, giới hạn 5 MB, chỉ nhận `image/*`; sau đó đẩy lên **Supabase Storage** (thư mục `bien-lai/` hoặc `su-co/`) và lưu URL public vào PostgreSQL.
- Chống gửi trùng 2 lớp:
  1. **Client**: cờ `_dangGui` khóa nút và toàn bộ input khi request đang chạy.
  2. **Server**: mỗi hóa đơn chỉ nhận một giao dịch `xac_nhan_boi IS NULL`; gửi thêm trả `409` “Hóa đơn đang có giao dịch chờ chủ trọ xác nhận”.
- Sau khi gửi, hóa đơn **không** cộng `da_thu` ngay; chủ trọ kiểm tra biên lai rồi xác nhận bên App Admin. Đây là lý do trạng thái có “Chờ xác nhận” và “Đã xác nhận”.

---

## Câu 7. Cảnh báo hợp đồng sắp hết hạn tính thế nào? Vì sao dùng `so_ngay_con_lai` từ backend?

**Trả lời:**

- Backend tính `(h.ket_thuc - CURRENT_DATE)::int AS so_ngay_con_lai` để tránh lệch múi giờ và tránh mỗi client tính một kiểu.
- Client dùng giá trị này; nếu thiếu (0) thì fallback `DinhDang.soNgayConLai(ketThuc)` – tính theo ngày, bỏ phần giờ.
- Quy ước: `> 30` bình thường; `0..30` sắp hết hạn → thanh tiến trình và khối cảnh báo màu cam kèm SĐT chủ trọ; `< 0` đã hết hạn → màu đỏ.
- API `/nhac-han` cũng lọc hợp đồng `HIEU_LUC` có `ket_thuc <= CURRENT_DATE + 30` nên app không phải tải tất cả rồi tự lọc.

---

## Câu 8. Thiết kế API phía khách thế nào? Vì sao dùng 400/401/403/404/409?

**Trả lời:**

- Các route nằm trong `backend/src/routes/khach.js`, đều có tiền tố nghiệp vụ và hậu tố `/cua-toi` cho dữ liệu cá nhân: `/lich-xem-phong/cua-toi`, `/hop-dong/cua-toi`, `/hoa-don/cua-toi`, `/thanh-toan/cua-toi`, `/bao-su-co/cua-toi`, `/nhac-han`.
- Phân quyền: middleware `xacThuc` kiểm tra JWT, `choPhep('NGUOI_THUE')` chặn vai trò khác. Chủ trọ gọi endpoint khách → `403`.
- Mã lỗi:
  - `400` dữ liệu sai (thiếu `phong_id`, thời gian quá khứ, số tiền ≤ 0, tham số lọc âm).
  - `401` thiếu/sai/hết hạn token.
  - `403` đúng người đăng nhập nhưng không có quyền (báo sự cố phòng không thuê).
  - `404` không tìm thấy tài nguyên hoặc không thuộc về người dùng (tránh lộ dữ liệu người khác).
  - `409` xung đột trạng thái: phòng đã thuê, hóa đơn còn giao dịch chờ.
- Body lỗi thống nhất `{"loi": "..."}` để app hiển thị trực tiếp; body thành công trả đúng thực thể vừa tạo (201) hoặc danh sách (200).
- Các endpoint `/phong` và `/phong/:id` để **công khai** vì khách chưa đăng nhập vẫn cần tìm phòng; các endpoint còn lại đều yêu cầu token.

---

## Câu 9 (dự phòng). Nếu bị hỏi “phần nào em tự làm, phần nào dùng công cụ/AI hỗ trợ?”

**Trả lời:**

- Em phụ trách toàn bộ `client-flutter/`, `backend/src/routes/khach.js`, các tài liệu mục 1/5/7 phần Client, kịch bản video, Q&A và APK.
- Em dùng AI như trợ lý soạn khung và rà lỗi chính tả, nhưng đã **đọc, chạy thật và sửa** từng phần: `flutter analyze`, `flutter test`, gọi API bằng `curl`, build APK và kiểm tra chữ ký bằng `apksigner`.
- Các quyết định thiết kế (timeout 90 giây, 401 chỉ khi có token, chống gửi trùng 2 lớp, `IndexedStack`, `AnhMang` có errorBuilder) đều xuất phát từ lỗi thực tế gặp khi chạy demo, không phải copy nguyên mẫu.

---

## Câu 10 (dự phòng). Nếu Render ngủ hoặc Supabase lỗi thì demo thế nào?

**Trả lời:**

1. Trước giờ bảo vệ 3–5 phút, gọi `https://rental-nhom555-api.onrender.com/health` bằng trình duyệt để đánh thức; đợi tới `{"ok":true,"db":"ok"}`.
2. Trong app, màn **Địa chỉ API** cho phép đổi sang backend local:
   - Emulator: `http://10.0.2.2:3000`
   - Máy thật + cáp USB: `adb reverse tcp:3000 tcp:3000` rồi `http://localhost:3000`
3. Nếu mất mạng, app hiện trạng thái lỗi + nút Thử lại; đây là hành vi đã được kiểm thử (TC-C10), có thể dùng làm minh chứng thay vì cố che lỗi.

---

## Câu hỏi bổ sung cho đợt cải tiến (sau A15 – v1.1.0, C1–C13)

### “Chip khu vực lọc phòng thế nào? Dữ liệu có ký tự đặc biệt thì sao?”

- App gọi `GET /khu-vuc` để lấy danh sách khu vực (Bình Thạnh, Thủ Đức, Gò Vấp…), hiển thị thành chip ở màn Tìm phòng; chọn chip nào thì gọi `GET /phong?khuVuc=<giá trị>` (kèm các tham số lọc cũ).
- Backend dùng tham số hoá và lọc đúng theo `khu_vuc`, **không hiểu nhầm `%`/`_`** là wildcard của `LIKE`; bỏ chip (“Tất cả”) thì không gửi `khuVuc`.
- Dữ liệu chọn chip được giữ khi xoay màn hình/về lại tab nhờ trạng thái trong `State`.

### “Bộ sưu tập ảnh phòng hiển thị thế nào? Vì sao có `anh_url` dự phòng?”

- `GET /phong/:id` trả mảng `anh_phong` (nhiều ảnh, có `la_dai_dien`, `thu_tu`) và `anh_url` (ảnh đại diện cũ) — **không có** route `GET /phong/:id/anh`.
- App ưu tiên dựng bộ sưu tập từ `anh_phong` (đưa ảnh đại diện lên trước), vuốt xem từng ảnh kèm chỉ số trang; nếu `anh_phong` rỗng hoặc null thì fallback `anh_url` để dữ liệu cũ vẫn hiển thị; phòng chưa có ảnh nào hiện placeholder.
- Ảnh lỗi tải thì hiện ô giữ chỗ và vẫn xem được các ảnh còn lại.

### “Khai báo lưu trú ở App Client gồm những gì? Gửi lại khi bị từ chối ra sao?”

- Màn Khai báo lưu trú gọi các route `/luu-tru/cua-toi`: xem danh sách nhóm đã khai báo + form khai báo (hình thức `GIA_DINH` / `O_GHEP`, vai trò `DAI_DIEN` / `THANH_VIEN` / `BAN_THAN`, họ tên, CCCD 9 hoặc 12 số, ngày sinh, SĐT, quan hệ).
- Trạng thái theo dõi được: `CHO_DUYET → DA_DUYET / TU_CHOI`; khi `TU_CHOI` app hiện lý do từ chối và cho phép sửa/gửi lại (`PUT`), còn khi đang ở/đã duyệt thì có thể cập nhật thành viên.
- CCCD trùng với người đang khai báo/đang ở bị backend chặn (partial unique index `uq_nguoi_luu_tru_cccd_dang_o`); app hiển thị thông báo lỗi trả về.

### “Lịch xem `DA_XEM` và ghi chú hiển thị thế nào trên Client?”

- Màn Lịch xem phòng hiển thị trạng thái mới `DA_XEM` (đã xem), người dẫn khách (`nguoi_dan_id`) và ghi chú của chủ trọ/quản lý (`ghi_chu`).
- Client không tự đổi trạng thái `DA_XEM`; chỉ Admin (`CHU_TRO`/`QUAN_LY`) cập nhật, Client tải lại thì thấy (liên thông Admin → Client).
- Lịch `DA_HUY`/`TU_CHOI` vẫn hiển thị đúng trạng thái và lý do.

### “Hợp đồng chấm dứt/bàn giao hiển thị gì? Vì sao ẩn `DA_HUY`?”

- Mỗi hợp đồng hiển thị trạng thái, ngày báo chấm dứt, ngày mong kết thúc, lý do (nếu có), thông tin bàn giao và **số ngày còn lại** tính từ `so_ngay_toi_mong_ket_thuc` do backend trả về.
- Mặc định app **ẩn hợp đồng `DA_HUY`** để danh sách gọn; dữ liệu vẫn còn trong CSDL và có thể xem khi cần.
- Ngày thống nhất hiển thị dạng **`YYYY-MM-DD`** giữa hóa đơn và hợp đồng để tránh nhầm ngày/tháng.

### “App Client upload ảnh ở những đâu? Vì sao dùng multipart?”

- Gửi biên lai thanh toán và báo sự cố có ảnh dùng `MultipartFile` (`POST` multipart): trường `anh` là tệp, các trường còn lại là text; khi báo sự cố không có ảnh thì gửi JSON thường.
- Ảnh được lưu URL trên Supabase Storage (không base64); backend giới hạn loại/kích thước và trả lỗi rõ ràng để app hiển thị.
- Gửi biên lai chống trùng 2 lớp: cờ `_dangGui` ở app + backend trả `409` nếu hóa đơn đang có giao dịch chờ xác nhận. Chức năng chọn biên lai không chạy trên web vì `MultipartFile.fromPath` chỉ có trên Android/iOS — đây là lý do app chỉ build Android.

### “Đợt cải tiến Client có thêm thông báo đẩy chưa?”

- Chưa — Client vẫn dùng **nhắc hạn** (banner việc cần xử lý) và **badge** trên AppBar; chưa có màn thông báo riêng và chưa dùng FCM. Phía Admin có polling foreground 15 giây + chuông/badge. Thông báo đẩy FCM là hướng phát triển đã ghi trong báo cáo.

### “Vì sao `flutter test` tăng từ 21 lên 45?"

- Bổ sung test cho các phần cải tiến: model/định dạng ngày `YYYY-MM-DD`, logic form khai báo lưu trú, xử lý ảnh/`anh_phong` + fallback `anh_url`, trạng thái lịch xem `DA_XEM`, ẩn `DA_HUY`, số ngày tới mốc kết thúc hợp đồng, cùng các test cũ (định dạng, model, form đăng nhập/đăng ký).
- Chạy `flutter analyze --no-fatal-infos` sạch và `flutter test` **45/45 pass**; CI `Client tests` ghim Flutter 3.47.3 chạy tự động trên `main`.
