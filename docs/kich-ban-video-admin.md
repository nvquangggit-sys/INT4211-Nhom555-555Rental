# Kịch bản video demo – phần App Admin (Thành viên B)

> Video nhóm 5–8 phút. Phần của B dài **2 phút 25 giây**, nằm giữa phần Backend (A) và phần Client (C).
> **Đã quay và ghép xong ngày 14/12/2026**: `docs/minh-chung/admin-demo.mp4` (720×1600, H.264 + AAC, 10,2 MB, 14 cảnh).
> Quay màn hình bằng `adb shell screenrecord` trên **emulator Pixel 6 – Android 14 (API 34)**, thuyết minh bằng **TTS tiếng Việt** (Microsoft An – vi-VN); báo cáo ghi rõ hai điểm này, không nhận là điện thoại thật/giọng người thật.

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

---

## Kịch bản quay bổ sung cho đợt cải tiến (nếu nhóm quay video mới)

> **Trạng thái 24/12/2026:** hai video hiện có (`admin-demo.mp4` 2:25 và `client-demo.mp4` 5:41) **vẫn là bản A15**. Đợt cải tiến **chưa quay video mới**; minh chứng thay thế là **174 ảnh PNG + 17 tệp log + `release-info.txt`** trong `docs/minh-chung/cai-tien-admin/` (chi tiết `docs/bao-cao-cai-tien-admin.md`) và 17 ảnh Client bổ sung `client-13..18c`. Nếu nhóm quyết định quay thêm thì dùng kịch bản dưới đây, đặt tên tệp mới (ví dụ `admin-cai-tien-demo.mp4`) và không ghi đè bản A15.
>
> Thiết bị: emulator **Pixel 6 – Android 15 (API 35)** (và **Pixel_6_2 – Android 14 API 34** cho cảnh khu trọ); APK release **v1.1.0** (`6.125.502` bytes, SHA-256 `3D18659C…DBD13`). Tài khoản: `chutro@555rental.vn` / `123456`, `quanly@555rental.vn` / `123456`. Dữ liệu: backend local PGlite dựng từ schema/seed (có fixture SQL) khi cần, vì production sau migration còn 60 ảnh (1 ảnh/phòng), 0 lưu trú, 0 thông báo.

| # | Cảnh (thời lượng gợi ý) | Thao tác thực tế | Minh chứng ảnh/log sẵn có | Lời thoại gợi ý |
|---|---|---|---|---|
| 1 | Mở đầu (10–15 giây) | Mở app Admin v1.1.0, đăng nhập `chutro`, màn Tổng quan | `docs/minh-chung/cai-tien-admin/rel_*.png` | “Bản cải tiến v1.1.0 của App Admin bổ sung lưu trú, khu vực, nhiều ảnh phòng, lịch xem, thông báo và chấm dứt hợp đồng.” |
| 2 | Lưu trú (30–40 giây) | Mở Lưu trú → duyệt nhóm `GIA_DINH` (`DA_DUYET`) → mở từ chối nhóm `O_GHEP`, để trống lý do thấy lỗi bắt buộc → nhập lý do → `TU_CHOI` → ngừng lưu trú → `DA_ROI` | `b1_02_dialog_duyet_nhom_gia_dinh.png`, `b1_03_duyet_ca_nhom_thanh_cong.png`, `b1_04_dialog_tu_choi_o_ghep.png`, `b1_05_validate_ly_do_trong.png`, `b1_08_xac_nhan_ngung_luu_tru.png`, `b1_09_sau_ngung_luu_tru_da_roi.png` | “Duyệt hoặc từ chối cả nhóm hay từng người; từ chối bắt buộc lý do; ngừng lưu trú thì CCCD được giải phóng.” |
| 3 | Quyền `QUAN_LY` (15–20 giây) | Đăng nhập `quanly` → drawer 6 mục → duyệt một khai báo ở ghép → thấy thông báo sinh ra; gọi ảnh phòng trả 403 (nếu chiếu log) | `b2_*`, `rel_14_quanly_drawer_release.png`, `log-b2_duyet_quanly_thong_bao.txt`, `log-quanly-403-anh_24_12.txt` | “Quản lý duyệt được lưu trú và xem lịch xem, nhưng ảnh phòng và doanh thu vẫn bị backend chặn 403.” |
| 4 | Khu vực (20–25 giây) | Mở Khu trọ → thấy nhãn Khu vực → sửa, xóa trống ô Khu vực thấy lỗi validate → nhập lại → đổi giá điện biểu giá (3800 → 3900) → thêm khu mới có Khu vực | `api34_b3_01_danh_sach_khu_tro.png`, `api34_b3_02_dialog_sua_khu_tro_khu_vuc.png`, `api34_b3_03_validate_khu_vuc_trong.png`, `api34_b3_05_cap_nhat_bieu_gia_3900.png`, `b3_07_*`, `log-b3-api34_24_12.txt` | “Khu vực bắt buộc và được validate ở cả app lẫn backend; biểu giá tách riêng khỏi thông tin khu trọ.” |
| 5 | Ảnh phòng (30–35 giây) | Mở Phòng 101 → bộ sưu tập đang có ảnh → thêm ảnh → chọn 1 ảnh làm đại diện → xóa ảnh → thử ảnh GIF bị từ chối → tải đến 8/8, nút “ĐÃ ĐỦ 8 ẢNH” bị khóa | `b4_01`–`b4_03`, `b4_05`–`b4_15`, `rel_08_dialog_anh_phong_release.png`, `log-b2_8_anh_api_va_sau_khoi_dong_24_12.txt`, `log-b2_huy_upload_24_12.txt` | “Tối đa 8 ảnh mỗi phòng, ảnh được nén trước khi tải, từ chối GIF; chọn ảnh đại diện đồng bộ với anh_url.” |
| 6 | Lịch xem (20–25 giây) | Mở Lịch xem phòng → lịch `DA_XAC_NHAN` → chuyển `DA_XEM`, nhập người dẫn + ghi chú → thử hạ `DA_XEM` về `DA_XAC_NHAN` thấy 409 | `b6_01`–`b6_11`, `log-b6_api_409.txt` | “Đánh dấu đã xem chỉ từ trạng thái đã xác nhận; lưu người dẫn và ghi chú tối đa 500 ký tự.” |
| 7 | Thông báo (25–30 giây) | Mở `ThongBaoActivity`, chỉ chuông + badge, đánh dấu đã đọc từng cái và “ĐỌC TẤT CẢ”; chứng minh đóng app không nhận (chỉ polling foreground 15 giây) | `b7_*`, `b8_*`, `b9_*`, `log-b9_polling_foreground.txt`, `log-b9_dong_app_force_stop.txt` | “Thông báo trong ứng dụng dùng polling foreground 15 giây, chưa phải FCM: đóng app thì không nhận — đây là hạn chế đã ghi rõ.” |
| 8 | Chấm dứt & bàn giao (30–35 giây) | Mở Hợp đồng `HIEU_LUC` → Báo chấm dứt: thử ngày < hôm nay + 7 bị chặn → chọn ngày hợp lệ → `CHO_CHAM_DUT`; với hợp đồng đến ngày bàn giao → bấm Bàn giao → `DA_CHAM_DUT`, phòng về `TRONG` | `b10_01`–`b10_13`, `rel_10_hop_dong_da_cham_dut_release.png`, `log-b10_api_chan.txt`, `log-b10_api_loi.txt` | “Báo chấm dứt trước ít nhất 7 ngày; đến ngày thì bàn giao, phòng tự về trống nếu không còn hợp đồng hiệu lực.” |
| 9 | Build & kết (15–20 giây) | Chiếu `apksigner verify` / `dumpsys package` bản v1.1.0 (versionCode 2, chữ ký v2), tổng kết hạn chế | `release-info.txt`, `log-kiem-tra-lai-dot2_24_12.txt` | “Bản release v1.1.0 đã ký cùng khóa; đợt này kiểm thử trên Android 15 và Android 14 API 34, backend local PGlite và production.” |

> Khi quay: giữ nguyên quy ước không nhận là điện thoại thật (đây là emulator), ghi rõ ngày quay và backend sử dụng (local PGlite hay production) trong phần mô tả video/README; nếu ghép lời thoại TTS thì vẫn ghi là TTS.
