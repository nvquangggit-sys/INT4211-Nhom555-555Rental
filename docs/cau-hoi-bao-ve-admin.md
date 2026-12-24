# 6 câu giảng viên có thể hỏi – App Admin (Thành viên B)

> Mỗi câu gồm: câu hỏi, câu trả lời mẫu (nói 30–60 giây), và ý chính cần nhớ.
> Khi bảo vệ, giảng viên có thể chỉ vào đúng đoạn mã trong repo; nên mở sẵn các file được nhắc.

## Câu 1. Vì sao app không tự tính tiền? Tiền được tính ở đâu?

**Trả lời mẫu:**

“Mọi quyết định nghiệp vụ nằm ở backend, app chỉ hiển thị và gửi yêu cầu. Tiền được tính trong `POST /hoa-don/phat-hanh`: backend lấy biểu giá của khu, lấy chỉ số đầu – cuối, tính `(dien_cuoi − dien_dau) × gia_dien`, nước tương tự, rồi cộng tiền phòng, rác, gửi xe. App nhận `tong_tien`, `chi_tiet`, `con_no` từ JSON và hiển thị. Nếu app tự tính, hai app Admin và Client có thể ra hai con số khác nhau, và sửa biểu giá sẽ phải sửa ở nhiều nơi. Đặt ở backend còn để chặn chỉ số sai và đảm bảo transaction khi phát hành hàng loạt.”

**Ý chính:** một nguồn sự thật duy nhất; tránh lệch số giữa 2 app; backend kiểm tra quyền và dữ liệu.

**Có thể bị hỏi tiếp:** “Nếu mạng lỗi giữa chừng thì sao?” → Backend dùng transaction, lỗi thì `ROLLBACK`, không có hóa đơn rác. App chỉ hiện lỗi và cho thử lại.

---

## Câu 2. Token được lưu và gắn vào request như thế nào? Tự đăng xuất khi 401 ra sao?

**Trả lời mẫu:**

“Sau khi đăng nhập thành công, `TokenStore` lưu token, id, họ tên, email và vai trò vào SharedPreferences. Không lưu mật khẩu. Trong `ApiClient`, em thêm một interceptor OkHttp: mỗi request đọc token từ `TokenStore`, nếu có thì thêm header `Authorization: Bearer <token>`. Ở tầng callback, `ApiCallback.onResponse` kiểm tra nếu `response.code() == 401` thì gọi `PhienDangNhap.hetHan()`: xóa toàn bộ SharedPreferences, hiện Toast ‘Phiên đăng nhập đã hết hạn’ và mở `LoginActivity` với cờ `CLEAR_TASK`. Nhờ vậy mọi màn hình đều tự đăng xuất, không phải viết lại ở từng màn.”

**Ý chính:** `TokenStore` (SharedPreferences) → interceptor gắn Bearer → `ApiCallback` bắt 401 → `PhienDangNhap` xóa phiên + về Login.

**Có thể bị hỏi tiếp:** “Vì sao không lưu token trong biến static?” → Mất khi tiến trình bị hệ thống thu hồi; SharedPreferences bền hơn. Token vẫn có thể bị đọc nếu máy root; với đồ án dùng SharedPreferences là đủ, production nên dùng EncryptedSharedPreferences.

---

## Câu 3. Phân quyền đã làm ở đâu? Chỉ ẩn menu có đủ không?

**Trả lời mẫu:**

“Không, ẩn menu chỉ là lớp giao diện. Quyền thật do backend kiểm tra: middleware `xacThuc` xác thực JWT, `choPhep('CHU_TRO')` chặn theo vai trò. Ví dụ tài khoản `QUAN_LY` gọi `GET /bao-cao/doanh-thu` hoặc `PATCH /bieu-gia/:id` đều nhận `403`. Ở app, `MainActivity.apDungPhanQuyen()` ẩn 7 mục (Tổng quan + 6 mục chỉ dành cho chủ trọ), và `chonMuc()` chặn nếu người dùng cố mở lại mục đó. Em đã kiểm tra bằng `curl.exe`/Postman: không token → 401, sai vai trò → 403.”

**Ý chính:** 2 lớp: UI ẩn + backend chặn; backend là nguồn quyết định.

**Có thể bị hỏi tiếp:** “Nếu sửa APK để hiện menu thì sao?” → Vẫn không xem được dữ liệu vì API trả 403; dữ liệu nhạy cảm không nằm trong APK.

---

## Câu 4. Vì sao timeout 90 giây? Render ngủ thì app xử lý thế nào?

**Trả lời mẫu:**

“Backend deploy trên Render gói Free, ngủ sau 15 phút không có request. Lần gọi đầu phải chờ Render khởi động, có thể 30–60 giây, nên em đặt connect/read/write timeout 90 giây trong `ApiClient`. Nếu quá thời gian, Retrofit ném `SocketTimeoutException`; `ApiCallback.onFailure` bắt riêng và hiện ‘Máy chủ đang khởi động (Render ngủ 15 phút). Vui lòng thử lại sau ít giây.’ Nếu sai địa chỉ hoặc mất mạng hoàn toàn thì bắt `UnknownHostException` và báo kiểm tra Wi-Fi/Địa chỉ API. App không bị văng vì mọi callback đều kiểm tra `conSong()` trước khi chạm View.”

**Ý chính:** 90 giây vì Render cold start; phân biệt timeout / unknown host / lỗi khác; không văng.

**Có thể bị hỏi tiếp:** “Vì sao BASE_URL phải có dấu `/` cuối?” → Retrofit ném `IllegalArgumentException: baseUrl must end in /`. App xử lý ngay trong `TokenStore.luuBaseUrl`: tự thêm `https://` nếu thiếu scheme và tự thêm `/` cuối, nên người dùng nhập tắt vẫn dùng được.

---

## Câu 5. Làm sao không mất dữ liệu khi xoay màn hình?

**Trả lời mẫu:**

“Ba Activity của app khai báo `android:configChanges="orientation|screenSize|screenLayout|keyboardHidden"`, nên khi xoay màn hình Android không hủy và tạo lại Activity: toàn bộ View, hộp thoại đang mở và nội dung đang nhập được giữ nguyên. Bên cạnh đó em vẫn lưu các bộ lọc quan trọng như email đăng nhập, mục menu đang chọn, khu/tháng/trạng thái của Hóa đơn và Ghi chỉ số vào `onSaveInstanceState`, để nếu tiến trình bị hệ thống thu hồi thì mở lại vẫn khôi phục đúng. Danh sách thì luôn tải lại từ API theo id/bộ lọc, không giữ đối tượng cũ. Cuối cùng, `ApiCallback.conSong()` kiểm tra Fragment còn gắn và Activity chưa finish trước khi cập nhật View, tránh `NullPointerException` khi callback về sau khi màn hình đã bị hủy.”

**Ý chính:** `configChanges` giữ nguyên Activity/form/dialog; `onSaveInstanceState` dự phòng khi process death; tải lại theo id + kiểm tra vòng đời.

**Có thể bị hỏi tiếp:** “Sao không dùng ViewModel?” → Với dữ liệu nhỏ, `onSaveInstanceState` đủ và ít mã hơn; nếu cần giữ danh sách lớn hoặc gọi API dài, ViewModel + LiveData sẽ tốt hơn, em ghi ở phần hướng phát triển.

---

## Câu 6. RecyclerView + Adapter + ViewHolder hoạt động thế nào? Vì sao dùng `notifyDataSetChanged()`?

**Trả lời mẫu:**

“`RecyclerView` chỉ tạo số View vừa đủ màn hình. `Adapter` biết tổng số item và tạo `ViewHolder` trong `onCreateViewHolder`; `onBindViewHolder` gán dữ liệu vào View đã tái sử dụng. `ViewHolder` giữ tham chiếu các View con để không gọi `findViewById` mỗi lần cuộn. Khi có dữ liệu mới, em xóa list cũ, thêm list mới và gọi `notifyDataSetChanged()`. Với danh sách nhỏ vài chục dòng như đồ án, cách này đơn giản và đủ nhanh. Nếu danh sách lớn hoặc cập nhật từng phần, em sẽ dùng `DiffUtil` hoặc `ListAdapter` để chỉ vẽ lại item thay đổi.”

**Ý chính:** tái sử dụng View + `ViewHolder` giữ findViewById; `notifyDataSetChanged` vẽ lại toàn bộ; `DiffUtil` là hướng tối ưu.

**Có thể bị hỏi tiếp:** “Vì sao phải có `ViewHolder`?” → Tránh `findViewById` lặp lại, giảm giật khi cuộn.

---

## Câu hỏi dự phòng (nếu giảng viên hỏi thêm)

### “Vì sao `GET /phong` lúc đầu chỉ trả 9 phòng?”

“Backend mặc định `trangThai=TRONG` nếu thiếu tham số. Màn Phòng có bộ lọc ‘Tất cả’, em phải gửi `trangThai=ALL` thì backend mới trả đủ 60 phòng. Đây là lỗi em phát hiện khi kiểm thử và đã sửa trong `PhongFragment`.”

### “Ảnh biên lai lưu ở đâu? App tải ảnh thế nào?”

“Backend lưu ảnh trên Supabase Storage và trả URL trong `anh_bien_lai`. App dùng Glide tải URL, có xử lý URL tương đối `/uploads/...` bằng cách ghép `BASE_URL`. Ảnh thumbnail 44dp, bấm vào mở dialog ảnh lớn.”

### “Nếu hai người cùng phát hành hóa đơn một tháng thì sao?”

“Ràng buộc `UNIQUE(hop_dong_id, thang)` ở CSDL và kiểm tra trước khi insert. Người thứ hai nhận danh sách `bo_qua` với lý do ‘Đã có hóa đơn tháng này’, không tạo trùng. Toàn bộ nằm trong transaction.”

### “Vì sao dùng `findViewById` mà không dùng ViewBinding?”

“Project dùng Java + XML thuần theo yêu cầu môn học; `findViewById` dễ đối chiếu khi bảo vệ và không cần bật buildFeatures. ViewBinding sẽ an toàn kiểu hơn, em ghi ở hướng phát triển.”

---

## Câu hỏi bổ sung cho đợt cải tiến (sau A15 – v1.1.0, B1–B11)

### “Khai báo lưu trú được duyệt thế nào? Ai duyệt được? Trùng CCCD xử lý ra sao?”

“Chủ trọ hoặc quản lý mở màn **Lưu trú**, thấy các nhóm đang `CHO_DUYET`. Có thể duyệt/từ chối **cả nhóm** hoặc **từng người**; từ chối bắt buộc nhập lý do (app chặn local, backend cũng trả 400 nếu thiếu). Duyệt chạy trong một transaction: cập nhật `trang_thai`, `nguoi_duyet_id`, `duyet_luc` và sinh `thong_bao` cho người thuê + chủ trọ. Ở CSDL có partial unique index `uq_nguoi_luu_tru_cccd_dang_o` trên `nguoi_luu_tru(cccd) WHERE trang_thai IN ('CHO_DUYET','DA_DUYET')`: một CCCD chỉ được khai báo/đang ở một nơi; khi bị `TU_CHOI` hoặc `DA_ROI` (ngừng lưu trú) thì chỉ số này giải phóng CCCD. `QUAN_LY` cũng duyệt được trong khu được phân công.”

**Ý chính:** duyệt nhóm/từng người + transaction + thông báo; partial unique index chặn trùng CCCD khi đang khai báo/đang ở, `TU_CHOI`/`DA_ROI` giải phóng.

**Có thể bị hỏi tiếp:** “Vì sao dùng partial unique index thay vì UNIQUE thường?” → Vì lịch sử lưu trú được giữ lại: một người từng ở (`DA_ROI`) hoặc từng bị từ chối (`TU_CHOI`) có thể khai báo lại; UNIQUE thường sẽ chặn vĩnh viễn.

### “Ảnh phòng tối đa bao nhiêu? Chọn ảnh đại diện, xóa ảnh thế nào? `QUAN_LY` có sửa được không?”

“Mỗi phòng tối đa **8 ảnh** (kiểm ở backend, ảnh thứ 9 trả 400 ‘Mỗi phòng tối đa 8 ảnh’); mỗi ảnh ≤ 5 MB, chỉ nhận JPG/PNG/WEBP, từ chối GIF. App nén ảnh trước khi tải: cạnh dài ≤ 1600 px, JPEG ~82%, giữ tỷ lệ, xử lý xoay EXIF, bảo đảm ≤ 5 MB. Ảnh lưu trên Supabase Storage dạng URL, bảng `anh_phong` có `la_dai_dien` và `thu_tu`; partial unique index `uq_anh_phong_dai_dien` bảo đảm mỗi phòng tối đa 1 ảnh đại diện, đồng bộ với `phong.anh_url`. Chọn ảnh đại diện bằng `PATCH /phong/:id/anh/:anhId/dai-dien`, xóa bằng `DELETE /phong/:id/anh/:anhId`. Chỉ `CHU_TRO` sở hữu phòng được thêm/sửa/xóa; `QUAN_LY` gọi 3 thao tác ảnh đều nhận **403**.”

**Ý chính:** tối đa 8 ảnh/phòng, ≤ 5 MB, JPG/PNG/WEBP (từ chối GIF); 1 ảnh đại diện/phòng; `QUAN_LY` → 403.

**Có thể bị hỏi tiếp:** “Ảnh tải về bằng API nào?” → `GET /phong/:id` trả kèm mảng `anh_phong` (không có route `GET /phong/:id/anh`); app hiển thị theo `anh_phong`, nếu rỗng thì fallback `phong.anh_url`.

### “Trường khu vực (`khu_vuc`) thêm để làm gì? Validate thế nào?”

“Mỗi khu trọ có thêm cột `khu_vuc VARCHAR(80) NOT NULL` (Bình Thạnh, Thủ Đức, Gò Vấp…) để Client lọc phòng theo chip khu vực bằng `GET /phong?khuVuc=...`; backend lọc đúng theo khu vực (xử lý ký tự đặc biệt). Khi thêm/sửa khu trọ, ô Khu vực bắt buộc: app validate local báo ‘Nhập khu vực (ví dụ: Quận 7)’; backend cũng từ chối nếu thiếu/quá dài. Migration `cai-tien.sql` đã backfill `khu_vuc` cho 3 khu hiện có.”

**Ý chính:** `khu_vuc VARCHAR(80) NOT NULL`, validate 2 lớp, dùng cho chip lọc ở Client, đã backfill dữ liệu cũ.

### “Lịch xem `DA_XEM` khác gì xác nhận? Người dẫn và ghi chú lưu ở đâu?”

“Lịch xem có thêm trạng thái `DA_XEM` (chỉ chuyển từ `DA_XAC_NHAN`; gọi hạ `DA_XEM` về `DA_XAC_NHAN` sẽ nhận 409) cùng cột `nguoi_dan_id` (người dẫn khách xem) và `ghi_chu` ≤ 500 ký tự. Chủ trọ và quản lý đều đánh dấu/xem được; ô ghi chú giới hạn `maxLength=500` ở app và backend cũng chặn quá 500 ký tự.”

**Ý chính:** `DA_XEM` chỉ từ `DA_XAC_NHAN`; `nguoi_dan_id`, `ghi_chu ≤ 500`; `CHU_TRO` + `QUAN_LY`.

### “Thông báo có phải push không? Polling 15 giây hoạt động ra sao?”

“Chưa dùng FCM. App có chuông + badge trên thanh tiêu đề và màn `ThongBaoActivity`; khi app đang mở (foreground), `Handler.postDelayed` polling `GET /thong-bao` mỗi **15 giây**, có cờ chống chồng request. Có thông báo mới thì tăng badge, hiện notification trên shade (kênh `thong_bao_555`, xin quyền `POST_NOTIFICATIONS` trên Android 13+), bấm vào mở đúng màn theo `loai`; đánh dấu đã đọc từng thông báo hoặc ‘ĐỌC TẤT CẢ’. Khi đóng app (`force-stop`) thì không nhận — nhóm đã kiểm chứng và ghi trung thực; FCM là hướng phát triển.”

**Ý chính:** polling foreground 15 giây + chuông/badge, không FCM, đóng app không nhận; đọc từng cái/tất cả.

### “Báo chấm dứt hợp đồng và bàn giao hoạt động thế nào?”

“Chỉ `CHU_TRO` sở hữu khu được báo chấm dứt hợp đồng đang `HIEU_LUC`; nhập lý do và ngày mong kết thúc phải **≥ hôm nay + 7 ngày** (datepicker chặn ngày nhỏ hơn, backend trả 400 nếu vi phạm) → `CHO_CHAM_DUT`, lưu `ngay_bao_cham_dut`, `ngay_mong_ket_thuc`, `ly_do_cham_dut`, `nguoi_yeu_cau_id`. Đến ngày mong kết thúc, nút **Bàn giao phòng** bật → xác nhận → `DA_CHAM_DUT`, ghi `da_ban_giao`, `ban_giao_luc`, `ban_giao_boi`; nếu phòng không còn hợp đồng hiệu lực nào thì phòng về `TRONG`. Báo chấm dứt lần 2 hoặc bàn giao sớm nhận 409; hợp đồng đã chấm dứt không sửa được nữa.”

**Ý chính:** `HIEU_LUC` → `CHO_CHAM_DUT` (≥ 7 ngày) → `DA_CHAM_DUT` + bàn giao; phòng về `TRONG` khi không còn HĐ hiệu lực; 400/409 đúng chỗ.

### “Vì sao không có `GET /phong/:id/anh`? Ảnh phòng tải về bằng cách nào?”

“Backend trả `anh_phong` ngay trong `GET /phong/:id` (kèm `anh_url` để tương thích dữ liệu cũ), nên không cần route riêng `GET /phong/:id/anh`; app Admin và Client đều đọc từ `GET /phong/:id`. Nhờ vậy chỉ một request đã có đủ thông tin phòng + bộ sưu tập ảnh, giảm vòng gọi và tránh lệch trạng thái.”

**Ý chính:** `anh_phong` nằm trong `GET /phong/:id` (và fallback `anh_url`), không có route `/phong/:id/anh`.

### “Sau cải tiến, `QUAN_LY` làm được gì và bị chặn ở đâu?”

“`QUAN_LY` vẫn bị ẩn các mục chỉ chủ trọ (Tổng quan, Khu trọ, Phòng, Hợp đồng, Hóa đơn, Thanh toán, Báo cáo); drawer còn 6 mục gồm Lưu trú, Ghi chỉ số, Sự cố, Lịch xem phòng, Địa chỉ API, Đăng xuất. Quản lý duyệt/từ chối được lưu trú trong khu được phân công, xem và cập nhật được lịch xem (`DA_XEM`, ghi chú); các thao tác ảnh phòng và doanh thu/sửa biểu giá vẫn nhận **403** từ backend (không chỉ ẩn nút).”

**Ý chính:** `QUAN_LY` duyệt lưu trú + lịch xem; ảnh phòng/doanh thu/biểu giá → 403 ở backend.
