# Mục 7 – Kiểm thử App Client (10 ca + 45 test tự động)

> Thời điểm kiểm thử: **17–18/11/2026** cho bảng 10 ca và bộ 21 test tự động đầu tiên (mốc A15); ảnh và video minh chứng A15 được chụp/quay lại trên bản build ngày **14–16/12/2026**; đợt kiểm thử bổ sung sau cải tiến diễn ra ngày **23–24/12/2026** (45 test tự động, APK release v1.1.0, đối chiếu mã nguồn C1–C13, xem mục 7.7).
> Môi trường: API Render `https://rental-nhom555-api.onrender.com`; app Flutter build release `555Rental-Khach-v1.1.0.apk` (bản hiện hành 24/12/2026) và `555Rental-Khach-v1.0.0.apk` (bản A15, giữ nguyên để đối chiếu ảnh/video cũ); Flutter 3.47.3 / Dart 3.13.3.
> Thiết bị: **emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi**; nhóm không có điện thoại thật nên báo cáo ghi đúng là emulator.
> Các kết quả API ở mục 7.1/7.4 được gọi thật bằng `curl.exe`/Node trong đợt 17–18/11 và 14–16/12/2026 (bản A15). Ngày 24/12/2026 production trả Cloudflare `429`/challenge nên C không gọi lại được (chi tiết ở mục 7.6 và [`bien-ban-smoke-production-khach-20261224.md`](bien-ban-smoke-production-khach-20261224.md)). Các ca giao diện được đối chiếu với mã nguồn, `flutter test` (45/45) và ảnh trong `docs/minh-chung/` (tên ảnh ghi ngay trong cột “Kết quả thực tế”).

## 7.1. Bảng 10 ca kiểm thử chức năng (giữ nguyên kết quả đợt 17–18/11 và 14–16/12/2026 – mốc A15)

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

> Các tính năng cải tiến sau mốc A15 (chip khu vực, bộ sưu tập ảnh nhiều ảnh, lịch `DA_XEM` + ghi chú, khai báo lưu trú, hợp đồng chấm dứt/bàn giao, ngày DATE `YYYY-MM-DD`) được kiểm thử bổ sung trong mục 7.7 và minh chứng bằng 17 ảnh `client-13..18c-*.png` ở mục 7.5.

## 7.2. Bảng 45 test tự động (`flutter test`)

Chạy ngày **24/12/2026** trên `client-flutter` (Flutter 3.47.3 / Dart 3.13.3):

```powershell
cd client-flutter
flutter test
# 00:0x +45: All tests passed!
```

Phân bố theo tệp: `dinh_dang_test.dart` 8, `models_test.dart` 12, `login_screen_test.dart` 5, `luu_tru_test.dart` 7, `form_luu_tru_test.dart` 13 (tổng **45**).

| # | Tệp | Tên test | Nội dung kiểm tra | Kết quả |
|---|---|---|---|---|
| 1 | `dinh_dang_test.dart` | định dạng tiền VND có dấu chấm phân cách nghìn | `3809600 → 3.809.600 đ`, `null → 0 đ` | ✅ |
| 2 | `dinh_dang_test.dart` | rút gọn triệu/tỷ cho thẻ tóm tắt | `2500000 → 2.5 triệu`, `1.2 tỷ`, `45 nghìn` | ✅ |
| 3 | `dinh_dang_test.dart` | ngày dạng dd/MM/yyyy | `DateTime(2026,10,10) → 10/10/2026` | ✅ |
| 4 | `dinh_dang_test.dart` | tháng hóa đơn từ chuỗi YYYY-MM | `"2026-10" → Tháng 10/2026` | ✅ |
| 5 | `dinh_dang_test.dart` | đọc ngày ISO an toàn | Chuỗi ISO hợp lệ → `DateTime`; chuỗi sai/null → `null` | ✅ |
| 6 | `dinh_dang_test.dart` | còn ngày, đến hạn hôm nay, quá hạn | `12 → còn 12 ngày`, `0 → đến hạn hôm nay`, `-3 → đã quá hạn 3 ngày` | ✅ |
| 7 | `dinh_dang_test.dart` | tính số ngày còn lại theo ngày (bỏ phần giờ) | Bỏ phần giờ, tính đúng số ngày còn lại giữa 2 mốc | ✅ |
| 8 | `dinh_dang_test.dart` | rút gọn văn bản dài | Cắt 100 ký tự + “…”, xóa khoảng trắng thừa | ✅ |
| 9 | `models_test.dart` | Phong đọc đúng số dạng chuỗi và tiện ích | `dien_tich "30.0"` → `30.0`; tiện ích tách theo dấu phẩy; `tong_so` | ✅ |
| 10 | `models_test.dart` | HopDong đọc ngày ISO và tính sắp hết hạn | Ngày ISO, `sapHetHan` với `so_ngay_con_lai=20` | ✅ |
| 11 | `models_test.dart` | HoaDon đọc chi tiết, thanh toán và tính tiêu thụ điện nước | 2 khoản, thanh toán đã xác nhận, điện 282/nước 6, `MOT_PHAN` | ✅ |
| 12 | `models_test.dart` | ThanhToan đọc trạng thái chờ xác nhận | `xac_nhan_boi=null` → chờ xác nhận; ảnh biên lai | ✅ |
| 13 | `models_test.dart` | SuCo đọc trạng thái và nhãn tiếng Việt | `DANG_XU_LY → Đang xử lý`; `anh_url=null` | ✅ |
| 14 | `models_test.dart` | LichXemPhong đọc thời gian và cờ chờ xác nhận | `CHO_XAC_NHAN → dangCho=true`; thời gian ISO | ✅ |
| 15 | `models_test.dart` | NhacHan đọc hai danh sách và đếm việc cần làm | Đếm 2 việc; hóa đơn `so_ngay_con_lai=-7 → quaHan=true` | ✅ |
| 16 | `models_test.dart` | NguoiDung và KetQuaDangNhap đọc đúng khóa camelCase | Token + `nguoiDung` camelCase; `NGUOI_THUE → Người thuê` | ✅ |
| 17 | `models_test.dart` | Phong đọc anh_phong, xếp ảnh đại diện trước và fallback anh_url | `anh_phong` ưu tiên `la_dai_dien` trước rồi `thu_tu`/`id`; rỗng → fallback `anh_url` | ✅ |
| 18 | `models_test.dart` | HopDong đọc trạng thái chấm dứt, ngày mong kết thúc và bàn giao | `CHO_CHAM_DUT`/`DA_CHAM_DUT`, `ngay_mong_ket_thuc`, `ly_do_cham_dut`, `da_ban_giao`/`ban_giao_luc`, `conHieuLuc`; ngày DATE `YYYY-MM-DD` lẫn ISO | ✅ |
| 19 | `models_test.dart` | LichXemPhong đọc DA_XEM, người dẫn và ghi chú | `DA_XEM`, `nguoi_dan_id`, `ghi_chu` từ chủ trọ | ✅ |
| 20 | `models_test.dart` | mauTrangThai tô màu đúng các trạng thái cải tiến | `DA_XEM`, `CHO_DUYET`, `DA_DUYET`, `TU_CHOI`, `CHO_CHAM_DUT`, `DA_CHAM_DUT`, `DA_ROI` | ✅ |
| 21 | `login_screen_test.dart` | LoginScreen báo lỗi khi bỏ trống email và mật khẩu | 2 thông báo “Vui lòng nhập email”, “Vui lòng nhập mật khẩu” | ✅ |
| 22 | `login_screen_test.dart` | LoginScreen báo lỗi định dạng email và mật khẩu ngắn | “Email không đúng định dạng”, “Mật khẩu phải có ít nhất 6 ký tự” | ✅ |
| 23 | `login_screen_test.dart` | Nút tài khoản thử điền sẵn email và mật khẩu demo | Điền `nguoithue01@555rental.vn` / `123456` | ✅ |
| 24 | `login_screen_test.dart` | RegisterScreen báo lỗi khi nhập lại mật khẩu không khớp | “Mật khẩu nhập lại không khớp” | ✅ |
| 25 | `login_screen_test.dart` | RegisterScreen trả về màn trước bằng nút quay lại | `Navigator.pop` về màn trước | ✅ |
| 26 | `luu_tru_test.dart` | laCccdHopLe chỉ nhận đúng 9 hoặc 12 chữ số | 9/12 số hợp lệ; 8/10/11/13 số hoặc có chữ cái → `false` | ✅ |
| 27 | `luu_tru_test.dart` | laNgaySinhHopLe chấp nhận rỗng và ngày YYYY-MM-DD có thật | Rỗng hợp lệ; ngày `YYYY-MM-DD` có thật; ngày ảo/sai định dạng → `false` | ✅ |
| 28 | `luu_tru_test.dart` | đọc JSON thật từ GET /luu-tru/cua-toi | Parse `nhom_khai`, danh sách người ở, trạng thái nhóm | ✅ |
| 29 | `luu_tru_test.dart` | nhãn vai trò và trạng thái tiếng Việt | Nhãn `DAI_DIEN`/`THANH_VIEN`, `CHO_DUYET`/`DA_DUYET`/`TU_CHOI`/`DA_ROI` | ✅ |
| 30 | `luu_tru_test.dart` | chuẩn hoá ngày sinh: YYYY-MM-DD giữ nguyên, ISO timestamp quy về ngày giờ Việt Nam | `1998-03-12` giữ nguyên; `1998-03-11T17:00:00.000Z` → `1998-03-12` | ✅ |
| 31 | `luu_tru_test.dart` | gom nhóm theo nhóm_khai + phòng, đưa đại diện lên đầu | `LuuTru.tuDanhSach` gom nhóm theo `nhom_khai` + phòng, đại diện đứng đầu | ✅ |
| 32 | `luu_tru_test.dart` | không cho sửa khi có dòng đã duyệt/đã rời | Chỉ nhóm `CHO_DUYET`/`TU_CHOI` được sửa & gửi lại | ✅ |
| 33 | `form_luu_tru_test.dart` | Form báo lỗi bắt buộc và CCCD/ngày sinh sai, không gọi API | Bỏ trống họ tên/CCCD sai/ngày sinh sai → lỗi tại ô, không gửi request | ✅ |
| 34 | `form_luu_tru_test.dart` | Form chặn CCCD trùng trong khai báo gia đình | 2 người cùng CCCD → báo lỗi, không gọi API | ✅ |
| 35 | `form_luu_tru_test.dart` | Form gửi POST /luu-tru cho gia đình gồm đại diện và 2 thành viên | Payload `GIA_DINH` gồm đại diện + 2 thành viên, gọi đúng `POST /luu-tru` | ✅ |
| 36 | `form_luu_tru_test.dart` | Form gửi POST /luu-tru cho ở ghép không kèm thành viên | Payload `O_GHEP` chỉ 1 người (bản thân), không kèm thành viên | ✅ |
| 37 | `form_luu_tru_test.dart` | Form sửa nhóm bị từ chối rồi gửi lại bằng PUT /luu-tru/:id | Prefill dữ liệu nhóm bị từ chối, gọi `PUT /luu-tru/:id` | ✅ |
| 38 | `form_luu_tru_test.dart` | Form hiện lỗi API trong khung lỗi và SnackBar, cho gửi lại | `ApiException` → khung `loi_gui_luu_tru` + SnackBar, giữ dữ liệu để gửi lại | ✅ |
| 39 | `form_luu_tru_test.dart` | Form báo lỗi mất kết nối khi gửi thất bại không phải ApiException | Lỗi mạng → thông điệp thân thiện, không văng app | ✅ |
| 40 | `form_luu_tru_test.dart` | Form báo cần hợp đồng khi chưa có hợp đồng thuê | Danh sách hợp đồng rỗng → `chua_co_hop_dong`, không cho gửi | ✅ |
| 41 | `form_luu_tru_test.dart` | Form chỉ cho chọn phòng có hợp đồng còn hiệu lực | Chỉ `HIEU_LUC`/`CHO_CHAM_DUT` xuất hiện trong dropdown chọn phòng | ✅ |
| 42 | `form_luu_tru_test.dart` | Form chỉ có hợp đồng đã kết thúc/hết hạn thì báo chưa có hợp đồng | `DA_CHAM_DUT`/`HET_HAN` không hiện phòng, hiện `chua_co_hop_dong`, không gửi | ✅ |
| 43 | `form_luu_tru_test.dart` | vuốt ngang đổi ảnh và cập nhật bộ đếm 1/n | `BoSuuTapAnh`: vuốt `1/3 → 2/3 → 3/3`, chấm trang và bộ đếm đổi theo | ✅ |
| 44 | `form_luu_tru_test.dart` | một ảnh thì không hiện bộ đếm | 1 ảnh: ẩn bộ đếm/chấm trang, vẫn hiện ảnh | ✅ |
| 45 | `form_luu_tru_test.dart` | không có ảnh thì hiện thông điệp rỗng | Danh sách rỗng → hiện “Chưa có ảnh” | ✅ |

## 7.3. Kiểm thử tĩnh và build

| Hạng mục | Lệnh | Kết quả (chạy lại 24/12/2026) |
|---|---|---|
| Phân tích mã | `flutter analyze` | **No issues found!** (ran in 7.2s) |
| Kiểm thử | `flutter test` | **45/45 pass** (All tests passed!) |
| Cú pháp backend | `node --check src/index.js`, `node --check src/routes/khach.js` | Không lỗi |
| Build release | `flutter build apk --release` | Thành công: `build/app/outputs/flutter-apk/app-release.apk` **58.291.727 bytes** → copy thành `client-flutter/releases/555Rental-Khach-v1.1.0.apk` |
| Thông tin APK v1.1.0 | `aapt2 dump badging` | `package: name='vn.nhom555.rental_client' versionCode='2' versionName='1.1.0'`; `minSdkVersion 24`; `targetSdkVersion 36`; SHA-256 `F8B009CAC37B59ABFBBDCE7B3B549A0AA64F7D2CC2D92635C23D4608F201650E` |
| Chữ ký APK | `apksigner verify --verbose --print-certs` (JBR Android Studio) | **Verifies**; v1 `false`, **v2 `true`**, v3 `false`; chứng chỉ `CN=Nguyen Pham Chi Thanh, OU=INT4211 Nhom 555, O=555Rental, L=TP.HCM, C=VN`, SHA-256 `405868194f5cae75744b41e5de3d5838a52bc97c8874c5ade1eb3eb51cc470cb` (trùng bản v1.0.0) |
| Cài thử APK | `adb install -r releases/555Rental-Khach-v1.1.0.apk` | `Success`; `dumpsys package vn.nhom555.rental_client` → `versionCode=2`, `versionName=1.1.0`, `lastUpdateTime=2026-12-24 10:39:28`; mở `MainActivity` → `topResumedActivity=vn.nhom555.rental_client/.MainActivity` trên **emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi** |
| Bản A15 giữ nguyên | `Get-FileHash` / `aapt2` | `555Rental-Khach-v1.0.0.apk`: 58.012.863 bytes, SHA-256 `C7BCA9DA5C354EF5A28AD497A785617AE93AA6AFBA4423FD7F062DB3258C5079`, `versionCode='1' versionName='1.0.0'`; **không ghi đè** |
| Backend (tham chiếu) | `npm test` (A ghi nhận 23/12/2026) | **282/282 đạt** (API end-to-end trên PGlite), `test:sql` đạt, migration 39/39 |

## 7.4. Các mã lỗi đã kiểm tra trên API thật (đợt 17–18/11–16/12/2026, bản A15)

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

## 7.5. Ảnh minh chứng (đã có trong `docs/minh-chung/`)

### 7.5.1. 14 ảnh bản A15 (chụp 14–16/12/2026 trên APK `555Rental-Khach-v1.0.0.apk`)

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

Ảnh A15 chụp trên **emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi**; các ảnh ghép hai lần chụp rộng 1456×1280; ba ảnh phụ `client-05b`, `client-10b`, `client-12` (liên thông Admin → Client) có kích thước 1080×2400. Danh mục đầy đủ ở `docs/minh-chung/README.md` mục 6.

### 7.5.2. 17 ảnh bổ sung đợt cải tiến (chụp 23/12/2026)

Thiết bị: **emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi** (không phải điện thoại thật). Backend: **local PGlite (`http://127.0.0.1:3100`, `adb reverse tcp:3100 tcp:3100`)** vì production trả Cloudflare `429`/challenge; APK build từ nhánh `feat/client-cai-tien` (chưa đổi file A15). Tổng ảnh Client hiện có: **31 ảnh** `client-*.png` (14 + 17). Chi tiết kịch bản chụp ở `docs/minh-chung/README.md` mục 6.4.

| Nhóm | Tệp | Nội dung | Phục vụ |
|---|---|---|---|
| Chip khu vực | `client-13-chip-khu-vuc.png` | Tab Tìm phòng: chip khu vực (Tất cả, Bình Thạnh, Gò Vấp…), chọn **Tất cả** → “9 phòng trống phù hợp” | C-BS01 |
| Chip khu vực | `client-13b-chip-khu-vuc-binh-thanh.png` | Chọn chip **Bình Thạnh** → lọc lại còn “3 phòng trống phù hợp” | C-BS01 |
| Bộ sưu tập ảnh | `client-14-bo-suu-tap-anh-phong.png` | Chi tiết Phòng 116: bộ sưu tập ảnh `1/3` + chấm chỉ báo trang | C-BS02 |
| Bộ sưu tập ảnh | `client-14b-bo-suu-tap-anh-phong-trang-2.png` | Vuốt ngang sang ảnh thứ hai `2/3`, chấm trang đổi theo | C-BS02 |
| Bộ sưu tập ảnh | `client-14c-phong-mot-anh.png` | Phòng 117 chỉ có 1 ảnh: hiện ảnh, không hiện bộ đếm/chấm trang | C-BS03 |
| Bộ sưu tập ảnh | `client-14d-phong-chua-co-anh.png` | Phòng 118 không có ảnh: khung “Chưa có ảnh” | C-BS03 |
| Lịch xem `DA_XEM` | `client-15-lich-xem-da-xem.png` | Lịch xem phòng: nhãn **Đã xem** + ghi chú từ chủ trọ cho phòng 116 | C-BS04 |
| Khai báo lưu trú | `client-16-khai-bao-luu-tru.png` | Danh sách Khai báo lưu trú 3 nhóm: Ở ghép (Chờ duyệt), Gia đình (Bị từ chối), Gia đình (Đã duyệt) | C-BS05 |
| Khai báo lưu trú | `client-16b-khai-bao-luu-tru-tu-choi.png` | Lý do từ chối + nút **Sửa & gửi lại**; nhóm Gia đình **Đã duyệt** kèm người duyệt | C-BS05 |
| Khai báo lưu trú | `client-16c-form-khai-bao-gia-dinh.png` | Form Khai báo lưu trú mới, hình thức **Gia đình** (đại diện + thành viên) | C-BS06 |
| Khai báo lưu trú | `client-16d-form-khai-bao-o-ghep.png` | Form Khai báo lưu trú mới, hình thức **Ở ghép** (1 người bản thân) | C-BS06 |
| Khai báo lưu trú | `client-17-form-sua-luu-tru.png` | Mở **Sửa & gửi lại** nhóm bị từ chối: lý do + form prefill đại diện, ngày sinh hiển thị đúng `1998-03-12` | C-BS07 |
| Khai báo lưu trú | `client-17b-form-sua-luu-tru-thanh-vien.png` | Form sửa: thành viên Trần Hà prefill đúng ngày sinh `1999-07-20` | C-BS07 |
| Khai báo lưu trú | `client-17c-gui-lai-luu-tru.png` | Bấm **Gửi lại khai báo** thành công (SnackBar “Đã gửi lại khai báo lưu trú.”), nhóm về **Chờ duyệt** | C-BS07 |
| Hợp đồng chấm dứt | `client-18-hop-dong-hieu-luc.png` | Hợp đồng phòng 101 trạng thái **Đang hiệu lực** | C-BS08 |
| Hợp đồng chấm dứt | `client-18b-hop-dong-cho-cham-dut.png` | Chủ trọ báo chấm dứt: nhãn **Sắp kết thúc**, khối cam “còn 18 ngày”, ngày dự kiến kết thúc `10/01/2027` + lý do | C-BS08 |
| Hợp đồng chấm dứt | `client-18c-hop-dong-da-cham-dut.png` | Sau bàn giao: nhãn **Đã kết thúc**, khối “Hợp đồng đã kết thúc”, thời điểm bàn giao + lý do | C-BS08 |

**Video:** `docs/minh-chung/client-demo.mp4` (5:41, 1080×1920, 30 fps, thuyết minh tiếng Việt) hiện **vẫn là bản A15** (quay 15/12/2026): đăng nhập → tìm phòng → đặt rồi hủy lịch → hóa đơn → thanh toán (gặp `409` chống gửi trùng) → báo sự cố → mất mạng có nút “Thử lại”. **Chưa có video mới cho các tính năng cải tiến (C4): đã có 17 ảnh bổ sung; chờ nhóm chốt có cần quay video mới hay không** (nếu cần, C quay bổ sung trên emulator API 37 và đặt tên riêng, không ghi đè `client-demo.mp4` của A15).

## 7.6. Ghi chú

- Dữ liệu kiểm tra ngày **16/12/2026**: hóa đơn tháng `2026-10` hạn `2026-11-10` nên đã quá hạn 36 ngày; hợp đồng id 1 hết hạn `2026-12-31` nên còn 15 ngày — đã vào ngưỡng cảnh báo ≤ 30 ngày. Ảnh `client-09` chụp 16/12 ghi “còn 15 ngày”, ảnh `client-11` chụp 14/12 ghi 17 ngày và 34 ngày; các con số tăng/giảm theo ngày chạy nên báo cáo đọc đúng số app hiển thị tại thời điểm chụp.
- Cảnh báo hợp đồng được kiểm tra bằng dữ liệu thật (hợp đồng id 1 đang còn dưới 30 ngày), không phải dữ liệu sửa tay; unit test `sapHetHan` với `so_ngay_con_lai=20` vẫn giữ trong `test/models_test.dart`.
- Hóa đơn id 1 đang có một giao dịch chờ xác nhận (100.000 đ) do lần kiểm thử trước; vì vậy API trả `409` khi gửi thêm. Đây là hành vi đúng (chống gửi trùng) và được giữ nguyên trong video để minh hoạ nhánh lỗi.
- Lịch xem id 11 đã được hủy và tạo lại thành id 13 khi kiểm thử Hoàn tác ngày 18/11. Dữ liệu ngày 16/12/2026 còn lịch id 21 (phòng 117, `16/12/2026 09:00`, chờ xác nhận) và lịch id 1 (phòng 116, đã xác nhận).
- Toàn bộ ảnh và video được chụp/quay trên **emulator Small Phone – Android 17 (API 37), 720×1280, 320 dpi**, không có điện thoại thật; APK release cài bằng `adb install -r` theo `docs/huong-dan-build-apk-client.md`.
- **Bổ sung ngày 24/12/2026:** production `https://rental-nhom555-api.onrender.com` trả Cloudflare `429 Too Many Requests` (lần đầu có `Cf-Mitigated: challenge`) cho `GET /health` lúc `03:40:29Z` và `03:43:29Z`; C dừng, không vượt challenge. Smoke production phần khách (C13) dựa trên kết quả **A chạy ngày 23/12/2026 16:55:46Z** (chỉ đọc, Node, UA Chrome, giãn cách ~0,9 s): đạt **16/16 mục** (7 route đọc của `khach.js` cùng `/auth/dang-nhap`, `/thong-bao`, `/thong-bao/khong-doc`, `chutro` → `/luu-tru`, `/thong-bao`); mục `/thong-bao/khong-doc` bị script cũ gắn nhãn “HONG” do đoán sai trường `so_chua_doc`, thực tế API trả đúng `{so_luong: 0, thong_bao: []}`. Chi tiết, bảng đối chiếu 17 route với `backend/api.md` và hạn chế: [`bien-ban-smoke-production-khach-20261224.md`](bien-ban-smoke-production-khach-20261224.md).
- **Bổ sung ngày 24/12/2026:** `flutter analyze` sạch, `flutter test` **45/45**, build release **v1.1.0+2** (`555Rental-Khach-v1.1.0.apk`, 58.291.727 bytes, SHA-256 `F8B009CAC37B59ABFBBDCE7B3B549A0AA64F7D2CC2D92635C23D4608F201650E`), ký v2 bằng đúng chứng chỉ bản v1.0.0, đã `adb install -r` và mở `MainActivity` thành công trên emulator API 37. Bản A15 `555Rental-Khach-v1.0.0.apk` giữ nguyên (58.012.863 bytes, SHA-256 `C7BCA9DA5C354EF5A28AD497A785617AE93AA6AFBA4423FD7F062DB3258C5079`). 17 ảnh `client-13..18c` chụp ngày 23/12/2026 trên backend local PGlite; production hiện có 60 ảnh/60 phòng (1 ảnh/phòng), `nguoi_luu_tru = 0`, `thong_bao = 0` nên các nhánh nhiều ảnh/lưu trú/thông báo được kiểm chứng bằng backend local + test, không phải dữ liệu production.

## 7.7. Kiểm thử bổ sung sau cải tiến (C1–C13, đợt 23–24/12/2026)

| Mã | Hạng mục | Cách kiểm chứng thực tế | Minh chứng | Kết quả |
|---|---|---|---|---|
| **C-BS01** | Chip khu vực + lọc `khuVuc` khớp đúng | `GET /khu-vuc` → 3 khu vực; chọn **Tất cả** → 9 phòng; chọn **Bình Thạnh** → 3 phòng (`GET /phong?khuVuc=…`, backend escape `%`/`_`, `btrim(khu_vuc)`); smoke production A 23/12: Bình Thạnh 3, Gò Vấp 4, Thủ Đức 3, `%` → 0 | `client-13`, `client-13b`; test API backend 282/282 | ✅ |
| **C-BS02** | Bộ sưu tập ảnh phòng nhiều ảnh | `BoSuuTapAnh` (`PageView` + chấm trang + bộ đếm `1/n`) trên phòng 116 có 3 ảnh (DB local): vuốt `1/3 → 2/3 → 3/3`; ảnh đại diện đứng đầu; fallback `anh_url` | `client-14`, `client-14b`; test #43, #17 | ✅ |
| **C-BS03** | Phòng 1 ảnh / không có ảnh | 1 ảnh: ẩn bộ đếm/chấm trang; rỗng: khung “Chưa có ảnh” (phòng 118 tạm gỡ ảnh trên DB local rồi khôi phục) | `client-14c`, `client-14d`; test #44, #45 | ✅ |
| **C-BS04** | Lịch xem `DA_XEM` + ghi chú chủ trọ | Chủ trọ chuyển lịch phòng 116 sang `DA_XEM` kèm `ghi_chu`; thẻ lịch hiện nhãn **Đã xem** + “Ghi chú từ chủ trọ” | `client-15`; test #19 | ✅ |
| **C-BS05** | Khai báo lưu trú – danh sách nhóm & trạng thái | `GET /luu-tru/cua-toi` (DB local: 3 nhóm `O_GHEP`/`GIA_DINH`): gom nhóm theo `nhom_khai` + phòng, đại diện đầu, nhãn `CHO_DUYET`/`DA_DUYET`/`TU_CHOI`/`DA_ROI`, lý do từ chối, người duyệt | `client-16`, `client-16b`; test #28, #29, #31 | ✅ |
| **C-BS06** | Form khai báo mới – Gia đình / Ở ghép | Form lấy `GET /hop-dong/cua-toi`, chỉ chọn phòng thuộc hợp đồng còn hiệu lực; validate bắt buộc, CCCD 9/12 số, ngày sinh thật, chặn CCCD trùng trước khi gọi `POST /luu-tru` | `client-16c`, `client-16d`; test #33–#36, #40–#42 | ✅ |
| **C-BS07** | Sửa & gửi lại nhóm bị từ chối | Mở form sửa từ nhóm `TU_CHOI`: hiện lý do, prefill đại diện/thành viên, ngày sinh hiển thị `YYYY-MM-DD` (`1998-03-12`, `1999-07-20`); `PUT /luu-tru/:id` thành công → SnackBar “Đã gửi lại khai báo lưu trú.”, nhóm về **Chờ duyệt** | `client-17`, `client-17b`, `client-17c`; test #30, #32, #37–#39 | ✅ |
| **C-BS08** | Hợp đồng chấm dứt / bàn giao | Chủ trọ gọi `POST /hop-dong/1/cham-dut` rồi `POST /hop-dong/1/ban-giao` (DB local): hợp đồng `HIEU_LUC` → `CHO_CHAM_DUT` (nhãn **Sắp kết thúc**, khối cam “còn 18 ngày”, ngày dự kiến `10/01/2027`, lý do) → `DA_CHAM_DUT` (**Đã kết thúc**, thời điểm bàn giao, lý do); `conHieuLuc` chỉ gồm `HIEU_LUC`/`CHO_CHAM_DUT` | `client-18`, `client-18b`, `client-18c`; test #18 | ✅ |
| **C-BS09** | Ngày cột DATE trả `YYYY-MM-DD` | Backend chuẩn hoá `bat_dau`, `ket_thuc`, `ngay_mong_ket_thuc`, `ngay_bao_cham_dut`, `han_thanh_toan`; client đọc đúng ngày và phòng thủ ISO cũ cho `ngay_sinh` (UTC+7); smoke production A: `/hop-dong/cua-toi` ngày `YYYY-MM-DD`, `/hoa-don/cua-toi` `han_thanh_toan = 2027-01-10` | test #30, #18; test API backend 282/282 | ✅ |
| **C-BS10** | APK release v1.1.0+2 | `flutter build apk --release` từ `main` sau PR #18/#19; copy thành `555Rental-Khach-v1.1.0.apk` (58.291.727 bytes, SHA-256 `F8B009CAC37B59ABFBBDCE7B3B549A0AA64F7D2CC2D92635C23D4608F201650E`, `versionCode 2`, `versionName 1.1.0`); `apksigner` **Verifies** v2 cùng chứng chỉ v1.0.0; `adb install -r` → `Success`, mở `MainActivity` trên emulator API 37 | Mục 7.3; `docs/huong-dan-build-apk-client.md` | ✅ |
| **C-BS11** | 45 test tự động + phân tích tĩnh | `flutter analyze` → **No issues found!**; `flutter test` → **45/45 pass**; `node --check` 2 file backend không lỗi | Mục 7.2, 7.3 | ✅ |
| **C-BS12** | Smoke production phần khách (C13) | C tự gọi 24/12/2026 gặp Cloudflare `429`/challenge → dừng; trích smoke A 23/12/2026 16:55:46Z đạt 16/16 mục; đối chiếu 17 route `khach.js` khớp `backend/api.md` (mục 4, 5, 20, 21.2) | [`bien-ban-smoke-production-khach-20261224.md`](bien-ban-smoke-production-khach-20261224.md) | ✅ (theo smoke A + đối chiếu tĩnh; C chưa tự chạy lại được) |
| **C-BS13** | Video minh chứng bản cải tiến (C4) | `docs/minh-chung/client-demo.mp4` vẫn là bản A15 (5:41); đã có 17 ảnh bổ sung; **chờ nhóm chốt** có yêu cầu quay video mới hay không | Mục 7.5.2; `docs/minh-chung/README.md` mục 6.4 | ⏳ Chờ nhóm chốt |
