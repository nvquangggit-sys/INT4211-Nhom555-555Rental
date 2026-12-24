# API - Hệ thống quản lý nhà trọ (Nhóm 555 - INT4211 - Đề 12)

Tài liệu này mô tả toàn bộ REST API của backend. Có thể import file
`postman/555Rental.postman_collection.json` để gọi thử ngay.

## 1. Quy ước chung

| Nội dung | Quy ước |
|---|---|
| Base URL local | `http://localhost:3000` |
| Base URL production | `https://rental-nhom555-api.onrender.com` |
| Định dạng dữ liệu | JSON, UTF-8 |
| Tên trường | `snake_case` (một số API nhận thêm alias `camelCase` để app dễ dùng) |
| Xác thực | Header `Authorization: Bearer <token>` |
| Token | JWT, hạn mặc định 7 ngày, payload gồm `id`, `vaiTro`, `hoTen`, `email` |
| Tiền | Số nguyên, đơn vị đồng |
| Tháng | Chuỗi `YYYY-MM` |
| Ngày | `YYYY-MM-DD` (riêng `thoi_gian` xem phòng dùng ISO 8601) |
| Ảnh | Gửi `multipart/form-data` (field `anh`, `anh_bien_lai`) hoặc URL trong JSON. Ảnh phòng: chỉ JPG/PNG/WEBP ≤ 5 MB, tối đa 8 ảnh/phòng (GIF bị từ chối `400`) |
| Thông báo | Admin/người thuê tự polling `GET /thong-bao/khong-doc` (chưa dùng FCM) |

### Vai trò

- `CHU_TRO`: chủ trọ, toàn quyền.
- `QUAN_LY`: quản lý khu trọ, **không** được xem doanh thu và **không** được sửa biểu giá.
- `NGUOI_THUE`: người thuê, chỉ xem dữ liệu của mình.

Phân quyền được kiểm tra ở backend bằng middleware `xacThuc` + `choPhep`; ẩn nút trên app không đủ.

### Mã trạng thái

| Mã | Ý nghĩa |
|---|---|
| 200 | Lấy / cập nhật thành công |
| 201 | Tạo mới thành công |
| 400 | Dữ liệu sai, thiếu trường, sai định dạng |
| 401 | Thiếu / sai / hết hạn token, sai mật khẩu |
| 403 | Đã đăng nhập nhưng không đủ quyền |
| 404 | Không tìm thấy tài nguyên / đường dẫn |
| 409 | Xung đột dữ liệu (trùng tháng, phòng đã thuê, giao dịch đã xác nhận...) |
| 500 | Lỗi máy chủ |
| 502 | Lỗi dịch vụ ngoài (Supabase Storage) |

### Định dạng lỗi

```json
{
  "loi": "Chỉ số điện cuối (120) không được nhỏ hơn chỉ số đầu (150)",
  "chi_tiet": {
    "truong": "dien_cuoi",
    "dien_dau": 150,
    "dien_cuoi": 120
  }
}
```

`chi_tiet` chỉ xuất hiện ở một số lỗi nghiệp vụ cần chỉ rõ trường sai.

### Tài khoản seed

Mật khẩu chung: `123456`

| Vai trò | Email |
|---|---|
| Chủ trọ | `chutro@555rental.vn` |
| Quản lý | `quanly@555rental.vn` |
| Người thuê | `nguoithue01@555rental.vn` ... `nguoithue45@555rental.vn` |

---

## 2. Kiểm tra hệ thống

### `GET /health` - Public

Render dùng endpoint này để health check.

```json
{
  "ok": true,
  "ten": "555Rental API - Nhóm 555",
  "phien_ban": "1.0.0",
  "thoi_gian": "2026-11-11T08:00:00.000Z",
  "db": "ok"
}
```

Nếu CSDL lỗi, API vẫn trả `200` nhưng `db` là `"khong ket noi duoc"` để Render không restart liên tục.

### `GET /` - Public

Trả thông tin giới thiệu API và đường dẫn tài liệu.

---

## 3. Xác thực - `/auth`

### `POST /auth/dang-ky` - Public

Tạo tài khoản `NGUOI_THUE`.

Body:

```json
{
  "email": "nguoimoi@example.com",
  "matKhau": "123456",
  "hoTen": "Nguyễn Văn Mới",
  "sdt": "0909123456",
  "cccd": "079012345678"
}
```

- `201`: `{ "nguoiDung": { ... }, "token": "..." }`
- `400`: email sai hoặc dài quá 120 ký tự, mật khẩu dưới 6 ký tự, thiếu họ tên.
- `409`: email hoặc CCCD đã tồn tại.

### `POST /auth/dang-nhap` - Public

```json
{ "email": "chutro@555rental.vn", "matKhau": "123456" }
```

- `200`:

```json
{
  "token": "eyJhbGciOi...",
  "nguoiDung": {
    "id": 1,
    "email": "chutro@555rental.vn",
    "ho_ten": "Nguyễn Văn Chủ",
    "sdt": "0901000001",
    "cccd": null,
    "vai_tro": "CHU_TRO"
  }
}
```

- `400`: thiếu email/mật khẩu.
- `401`: sai email hoặc mật khẩu (thông báo giống nhau để không lộ email tồn tại).

### `GET /auth/toi` - Đã đăng nhập

Trả hồ sơ của người dùng trong token, dùng khi app mở lại. Không bao giờ trả `mat_khau_hash`.

- `200`, `401`, `404`.

---

## 4. Tìm phòng - Public

### `GET /phong`

Tìm phòng cho thuê. Mặc định chỉ trả phòng `TRONG`.

Query:

| Tham số | Kiểu | Mô tả |
|---|---|---|
| `khuVuc` | string | Lọc khớp đúng `btrim(khu_tro.khu_vuc)` (không phân biệt hoa thường; bỏ khoảng trắng đầu/cuối; `%`/`_` là ký tự thường, không phải wildcard) |
| `giaTu`, `giaDen` | int | Khoảng giá thuê |
| `dienTichTu`, `dienTichDen` | number | Khoảng diện tích |
| `sucChua` | int | Sức chứa tối thiểu |
| `khuTro` | int | Lọc theo mã khu |
| `q` | string | Tìm theo số phòng |
| `trangThai` | `TRONG` / `DA_THUE` / `DANG_SUA` / `ALL` | Mặc định `TRONG` |
| `page` | int | Mặc định 1 |
| `limit` | int | Mặc định 50, tối đa 100 |

Response: mảng phòng kèm `ten_khu`, `dia_chi`, `phuong_xa`, `tien_ich`, đơn giá điện/nước/phí. Mỗi dòng có `tong_so` (tổng số bản ghi khớp điều kiện) và header `X-Tong-So`.

- `200`, `400` nếu tham số sai.

### `GET /khu-vuc` - Public

Danh sách khu vực (không trùng) để app làm chip lọc cho `GET /phong?khuVuc=`.
Lấy `DISTINCT btrim(khu_vuc)` từ `khu_tro` (bỏ chuỗi rỗng), sắp theo `khu_vuc`.

`200`: mảng chuỗi, ví dụ `["Bình Thạnh", "Gò Vấp", "Thủ Đức"]`.

### `GET /phong/:id`

Chi tiết một phòng, kèm tên/số điện thoại chủ trọ và mảng `anh_phong`:
`[{ "id", "phong_id", "url", "la_dai_dien", "thu_tu", "tao_luc" }]`, xếp ảnh đại diện
(`la_dai_dien = true`) trước rồi theo `thu_tu`, `id`; phòng chưa có ảnh trả `[]`.
Trường `anh_url` vẫn được giữ và luôn đồng bộ với ảnh đại diện (khi chủ trọ thêm/đổi/xóa ảnh).
`200`, `404`.

---

## 5. API cho người thuê

### `POST /lich-xem-phong` - `NGUOI_THUE`

```json
{
  "phong_id": 36,
  "thoi_gian": "2026-11-15T09:00:00.000Z"
}
```

- `201`: bản ghi lịch với `trang_thai = "CHO_XAC_NHAN"`, kèm `so_phong`.
- `400`: thời gian sai hoặc ở quá khứ.
- `404`: không có phòng.
- `409`: phòng không còn trống / trùng khung giờ.
- Khóa dòng phòng (`FOR UPDATE OF p`) trong transaction; tạo thông báo `LICH_XEM` tiêu đề **"Lịch xem phòng mới"** cho chủ trọ khu + mọi `QUAN_LY` (trừ người đặt).

### `GET /lich-xem-phong/cua-toi` - `NGUOI_THUE`

Danh sách lịch xem của chính mình, kèm thông tin phòng, `nguoi_dan_id` (người dẫn khách đi xem) và `ghi_chu` (lý do từ chối / dặn dò của chủ trọ). Trạng thái: `CHO_XAC_NHAN`, `DA_XAC_NHAN`, `DA_XEM`, `TU_CHOI`, `DA_HUY`. `200`.

### `DELETE /lich-xem-phong/:id` - `NGUOI_THUE`

Chỉ hủy được lịch của mình đang `CHO_XAC_NHAN`.

- `200`: `{ "da_huy": true, "lich": { ... } }`
- `404`: không tìm thấy lịch phù hợp.
- Khóa dòng lịch (`FOR UPDATE OF lx`) trong transaction; tạo thông báo `LICH_XEM` tiêu đề **"Khách đã hủy lịch xem phòng"** cho chủ trọ khu + mọi `QUAN_LY` (trừ người hủy).

### `GET /hop-dong/cua-toi` - `NGUOI_THUE`

Hợp đồng của chính mình. Mặc định gồm `HIEU_LUC`, `CHO_CHAM_DUT`, `DA_CHAM_DUT`; thêm `?tatCa=1` để lấy cả hợp đồng khác (`HET_HAN`, `DA_HUY`). `200`.

- Kèm `so_ngay_con_lai` (tới `ket_thuc`) và `so_ngay_toi_mong_ket_thuc` (tới `ngay_mong_ket_thuc`, `null` nếu chưa báo chấm dứt).
- Kèm thông tin chấm dứt/bàn giao: `ngay_mong_ket_thuc`, `ly_do_cham_dut`, `ngay_bao_cham_dut`, `da_ban_giao`, `ban_giao_luc`.
- Cột DATE (`bat_dau`, `ket_thuc`, `ngay_mong_ket_thuc`, `ngay_bao_cham_dut`) trả chuỗi `YYYY-MM-DD` (hoặc `null`); riêng `ban_giao_luc` là TIMESTAMPTZ nên trả ISO 8601 (vd `2026-12-15T03:00:00.000Z`).
- Thứ tự: `HIEU_LUC` → `CHO_CHAM_DUT` → `DA_CHAM_DUT` → trạng thái khác; sau đó `bat_dau` giảm dần.

### `GET /hoa-don/cua-toi` - `NGUOI_THUE`

Hóa đơn của mình, mỗi hóa đơn có `chi_tiet`, `thanh_toan`, `con_no`, chỉ số điện nước của tháng. Lọc thêm `?thang=YYYY-MM`.

- `han_thanh_toan` trả chuỗi `YYYY-MM-DD`; `thanh_toan[].thoi_diem` là TIMESTAMPTZ nên vẫn dạng ISO 8601.
- `200`, `400` nếu tháng sai.

### `GET /thanh-toan/cua-toi` - `NGUOI_THUE`

Lịch sử giao dịch thanh toán của mình, kèm tên người xác nhận. `200`.

### `POST /thanh-toan` - `NGUOI_THUE`

Gửi xác nhận thanh toán. Hỗ trợ JSON hoặc `multipart/form-data`.

JSON:

```json
{
  "hoa_don_id": 12,
  "so_tien": 100000,
  "hinh_thuc": "CHUYEN_KHOAN",
  "anh_bien_lai": "https://.../bien-lai.jpg"
}
```

Multipart: các field giống trên, thêm file ở field `anh_bien_lai` (hoặc `anh`).

Quy tắc:

- Bỏ `so_tien` thì mặc định trả toàn bộ còn nợ.
- `CHUYEN_KHOAN` bắt buộc có ảnh biên lai.
- Mỗi hóa đơn chỉ có tối đa một giao dịch đang chờ xác nhận.
- Không cho trả vượt số còn nợ.

- `201`: `{ "thanh_toan": {...}, "hoa_don": {...}, "thong_diep": "..." }`
- `400`: thiếu ảnh, số tiền sai, hình thức sai.
- `403`: hóa đơn của người khác.
- `404`: không có hóa đơn.
- `409`: đã trả đủ / đang có giao dịch chờ.
- Transaction khóa dòng hóa đơn (`FOR UPDATE OF hd`) và kiểm tra lại quyền sở hữu + số còn nợ; tạo thông báo `THANH_TOAN` tiêu đề **"Xác nhận thanh toán mới"** cho chủ trọ khu + mọi `QUAN_LY` (trừ người gửi).

### `POST /bao-su-co` - `NGUOI_THUE`

```json
{
  "phong_id": 1,
  "loai": "Hỏng điện",
  "mo_ta": "Ổ điện bị chập",
  "anh_url": "https://.../su-co.jpg"
}
```

Chỉ được báo cho phòng mình đang có hợp đồng `HIEU_LUC`.

- `201`: sự cố `MOI`.
- `400`: thiếu/sai dữ liệu.
- `403`: không có hợp đồng hiệu lực ở phòng đó.
- Transaction kiểm tra lại hợp đồng `HIEU_LUC`; tạo thông báo `SU_CO` tiêu đề **"Sự cố mới cần xử lý"** cho chủ trọ khu + mọi `QUAN_LY` (trừ người báo; mô tả tối đa 200 ký tự trong nội dung).

### `GET /bao-su-co/cua-toi` - `NGUOI_THUE`

Danh sách sự cố do mình báo. `200`.

### `GET /nhac-han` - `NGUOI_THUE`

Trả hai mảng:

- `hoa_don`: hóa đơn còn nợ, đến hạn trong 7 ngày tới hoặc đã quá hạn; `han_thanh_toan` dạng `YYYY-MM-DD`.
- `hop_dong`: hợp đồng còn hiệu lực, hết hạn trong 30 ngày tới; `ket_thuc` dạng `YYYY-MM-DD`.

### `GET /luu-tru/cua-toi` - `NGUOI_THUE`

Danh sách mọi dòng `nguoi_luu_tru` của chính mình (mọi phòng, mọi trạng thái), kèm `so_phong`, `khu_tro_id`, `ten_khu`, `khu_vuc`, `ten_nguoi_duyet`. Sắp `tao_luc DESC, id`. `200`.

`ngay_sinh` trả dạng chuỗi `YYYY-MM-DD` (hoặc `null`) để app điền lại form sửa; `POST`/`PUT` cũng trả `ban_ghi` theo định dạng này.

App gom nhóm theo `nhom_khai` + `phong_id`: `GIA_DINH` gồm đại diện (`DAI_DIEN`) + thành viên (`THANH_VIEN`), `O_GHEP` là 1 dòng (`BAN_THAN`). Trạng thái dòng: `CHO_DUYET`, `DA_DUYET`, `TU_CHOI`, `DA_ROI`.

### `POST /luu-tru` - `NGUOI_THUE`

Gửi khai báo lưu trú mới. `GIA_DINH`:

```json
{
  "phong_id": 5,
  "hinh_thuc": "GIA_DINH",
  "dai_dien": {
    "ho_ten": "Nguyễn Văn A",
    "cccd": "079090000201",
    "ngay_sinh": "1990-05-10",
    "sdt": "0901234567"
  },
  "thanh_vien": [
    { "ho_ten": "Trần Thị B", "cccd": "079090000202", "quan_he": "Vợ" }
  ]
}
```

`O_GHEP` (1 người, không kèm `thanh_vien`):

```json
{
  "phong_id": 5,
  "hinh_thuc": "O_GHEP",
  "ho_ten": "Lê Văn B",
  "cccd": "079090000204"
}
```

Quy tắc:

- Nhận alias camelCase (`phongId`, `hinhThuc`, `daiDien`, `thanhVien`, `banThan`, `hoTen`, `ngaySinh`, `quanHe`). Với `O_GHEP` có thể gửi người khai trong `ban_than`/`dai_dien` hoặc trực tiếp ở gốc; với `GIA_DINH` có thể gửi đại diện trực tiếp ở gốc.
- `ho_ten` bắt buộc (≤ 100 ký tự); `cccd` bắt buộc đúng **9 hoặc 12 chữ số**, không trùng trong cùng khai báo; `ngay_sinh` tùy chọn `YYYY-MM-DD` hợp lệ; `sdt` ≤ 15; `quan_he` ≤ 30 (đại diện mặc định `"Bản thân"`).
- Người khai phải có hợp đồng `HIEU_LUC` hoặc `CHO_CHAM_DUT` tại `phong_id` (khóa dòng phòng): không có → `403`, phòng không tồn tại → `404`.
- `O_GHEP`: `thanh_vien` gửi kèm phải rỗng/không gửi, nếu khác rỗng → `400`. `GIA_DINH`: `thanh_vien` có thể rỗng (chỉ đại diện).
- Backend sinh `nhom_khai`: `gd-<12 hex>` cho `GIA_DINH`, `og-<12 hex>` cho `O_GHEP`; mọi dòng tạo với `trang_thai = CHO_DUYET`, vai trò `DAI_DIEN` / `THANH_VIEN` / `BAN_THAN`.
- Trùng CCCD với dòng đang `CHO_DUYET`/`DA_DUYET` → `409` (kiểm tra trước và bắt `23505` của partial unique).
- Transaction + 1 thông báo `LUU_TRU` tiêu đề **"Khai báo lưu trú mới"** (`doi_tuong_id` = dòng đại diện/bản thân) cho chủ trọ khu + mọi `QUAN_LY` (trừ người khai).
- `201`: `{ "nhom_khai", "hinh_thuc", "phong_id", "so_phong", "ten_khu", "so_ban_ghi", "ban_ghi": [...] }`.
- `400`, `403`, `404`, `409`.

### `PUT /luu-tru/:id` - `NGUOI_THUE`

Sửa rồi gửi lại cả nhóm khai đang `CHO_DUYET` hoặc `TU_CHOI`. `:id` là id một dòng trong nhóm (app dùng dòng đại diện/bản thân). Body giống `POST /luu-tru`; `phong_id` có thể bỏ trống để giữ phòng hiện tại.

- Chỉ chủ khai báo; không phải → `404`.
- Khóa dòng `:id` và toàn bộ dòng cùng `nhom_khai` + `phong_id`; nếu có bất kỳ dòng nào không ở `CHO_DUYET`/`TU_CHOI` (ví dụ `DA_DUYET`, `DA_ROI`) → `409`.
- Giữ nguyên id của dòng neo; các dòng tiếp theo cập nhật theo thứ tự, thiếu thì thêm mới, thừa thì xóa. Đổi `hinh_thuc` sang loại khác thì sinh `nhom_khai` mới đúng tiền tố (`gd-`/`og-`).
- Mọi dòng trở lại `CHO_DUYET`, xóa `ly_do_tu_choi`, `nguoi_duyet_id`, `duyet_luc`.
- Kiểm tra lại hợp đồng tại phòng và trùng CCCD (bỏ qua chính các dòng trong nhóm cũ); trùng → `409`.
- Transaction + 1 thông báo `LUU_TRU` tiêu đề **"Khai báo lưu trú được gửi lại"** (`doi_tuong_id` = `:id`) cho chủ trọ khu + mọi `QUAN_LY` (trừ người gửi).
- `200`: cùng dạng response với `POST /luu-tru`.
- `400`, `403`, `404`, `409`.

### `GET /hoa-don/:id` - Đã đăng nhập

Chi tiết hóa đơn kèm `chi_tiet`, `chi_so`, `thanh_toan`.

- Chủ trọ chỉ xem hóa đơn thuộc khu của mình.
- Người thuê chỉ xem hóa đơn của mình.
- `403` nếu sai chủ, `404` nếu không tồn tại.

### `POST /upload/anh` - Đã đăng nhập

Upload một ảnh dùng chung (tối đa 5 MB; JPEG/PNG/WEBP/GIF), field `anh`.

- `201`: `{ "url": "...", "nguon": "supabase" | "local" }`
- `400`: thiếu tệp / sai định dạng / quá dung lượng.

---

## 6. Quản lý khu trọ - `/khu-tro`

### `GET /khu-tro` - `CHU_TRO`, `QUAN_LY`

Chủ trọ chỉ thấy khu của mình; quản lý thấy tất cả. Mỗi khu kèm biểu giá và số phòng (`so_phong`, `so_phong_trong`, `so_phong_da_thue`). `200`.

### `GET /khu-tro/:id` - `CHU_TRO`, `QUAN_LY`

Chi tiết khu + biểu giá. `200`, `403`, `404`.

### `POST /khu-tro` - `CHU_TRO`

Tạo khu và biểu giá mặc định trong **một transaction**.

```json
{
  "ten": "Khu trọ 555 Quận 7",
  "dia_chi": "10 Nguyễn Thị Thập",
  "phuong_xa": "Tân Phú, Quận 7, TP.HCM",
  "khu_vuc": "Quận 7",
  "tien_ich": "Wifi, giữ xe",
  "bieu_gia": {
    "gia_dien": 3800,
    "gia_nuoc": 18000,
    "phi_rac": 30000,
    "phi_gui_xe": 100000
  }
}
```

`khu_vuc` là trường **bắt buộc** (chuỗi, tối đa 80 ký tự) - dùng cho bộ lọc khu vực; thiếu hoặc rỗng trả `400`.
`201`: khu kèm `bieu_gia`. `400` nếu thiếu/sai trường.

### `PATCH /khu-tro/:id` - `CHU_TRO`

Sửa một hoặc nhiều trường: `ten`, `dia_chi`, `phuong_xa`, `khu_vuc` (≤ 80 ký tự, không được rỗng nếu gửi), `tien_ich`. `200`, `400`, `403`, `404`.

### `DELETE /khu-tro/:id` - `CHU_TRO`

Chỉ xóa khu chưa có phòng. `200`, `409`, `403`, `404`.

---

## 7. Quản lý phòng - `/phong`

> Danh sách và chi tiết phòng công khai nằm ở mục 4.

### `POST /phong` - `CHU_TRO`

```json
{
  "khu_tro_id": 1,
  "so_phong": "121",
  "dien_tich": 25,
  "gia_thue": 3200000,
  "suc_chua": 3,
  "trang_thai": "TRONG",
  "anh_url": "https://..."
}
```

- `201`, `400`, `403`, `404` (khu không tồn tại), `409` (trùng số phòng trong khu).

### `PATCH /phong/:id` - `CHU_TRO`

Sửa một hoặc nhiều trường: `so_phong`, `dien_tich`, `gia_thue`, `suc_chua`, `trang_thai`, `anh_url`. `200`, `400`, `403`, `404`, `409`.

Khi gửi `anh_url` (khác rỗng), backend đồng bộ ảnh đại diện trong `anh_phong`:
nếu URL đã có trong ảnh của phòng thì chọn ảnh đó làm đại diện; nếu chưa có thì thêm ảnh đại diện mới
(bị `400` nếu phòng đã đủ 8 ảnh). Gửi `anh_url: ""` để bỏ ảnh đại diện (`phong.anh_url = null`, các ảnh cũ vẫn giữ).
Không gửi `anh_url` thì giữ nguyên `phong.anh_url`.

### `DELETE /phong/:id` - `CHU_TRO`

Chỉ xóa phòng chưa có hợp đồng và chưa có chỉ số điện nước.

- `200`: `{ "da_xoa": true, "id": 123 }`
- `409`: còn dữ liệu liên quan.

### Ảnh phòng - chỉ `CHU_TRO` sở hữu phòng

Bảng `anh_phong` lưu danh sách ảnh của phòng (tối đa **8 ảnh/phòng**). Ảnh đầu tiên tự động là ảnh đại diện; `phong.anh_url` luôn được đồng bộ theo ảnh đại diện. `QUAN_LY` và `NGUOI_THUE` gọi đều bị `403`; chủ trọ khác sở hữu phòng cũng bị `403`.

#### `POST /phong/:id/anh` - `CHU_TRO`

`multipart/form-data`, field `anh` (1 ảnh/lần). Chỉ nhận `image/jpeg`, `image/png`, `image/webp`, dung lượng ≤ 5 MB; **GIF bị từ chối**.

- `201`: `{ id, phong_id, url, la_dai_dien, thu_tu, tao_luc, anh_url, so_anh }`.
  - Ảnh đầu tiên: `la_dai_dien = true`, `thu_tu = 1`, `phong.anh_url = url`.
  - Ảnh tiếp theo: `la_dai_dien = false`, `thu_tu` tăng dần.
- `400`: thiếu tệp, sai định dạng (kể cả GIF), quá 5 MB, hoặc phòng đã đủ 8 ảnh.
- `403`: không phải `CHU_TRO` sở hữu phòng. `404`: không tìm thấy phòng.

#### `PATCH /phong/:id/anh/:anhId/dai-dien` - `CHU_TRO`

Đặt ảnh `:anhId` làm ảnh đại diện duy nhất, đồng bộ `phong.anh_url`. `200`: ảnh kèm `anh_url`. `403`, `404` (ảnh không thuộc phòng).

#### `DELETE /phong/:id/anh/:anhId` - `CHU_TRO`

Xóa ảnh. Nếu xóa ảnh đại diện, backend tự chọn ảnh kế tiếp theo thứ tự `(thu_tu, id)` làm đại diện; hết ảnh thì `phong.anh_url = NULL`.

- `200`: `{ "da_xoa": true, "id": ..., "anh_dai_dien": {...} | null, "anh_url": "..." | null }`
- `403`, `404`.

> Ảnh cũ tạo trước cải tiến được backfill 1 ảnh đại diện/phòng từ `phong.anh_url` khi chạy migration.

---

## 8. Hợp đồng - `/hop-dong`

### `GET /hop-dong` - `CHU_TRO`, `QUAN_LY`

Query: `khuTro`, `trangThai` (`HIEU_LUC` / `HET_HAN` / `DA_HUY` / `CHO_CHAM_DUT` / `DA_CHAM_DUT`), `q` (số phòng hoặc tên người thuê).

`200`: mảng hợp đồng kèm `so_phong`, `ten_khu`, `ten_nguoi_thue`, `so_ngay_con_lai`, `so_ngay_toi_mong_ket_thuc` (tính từ `ngay_mong_ket_thuc`, `null` nếu chưa báo chấm dứt).

### `GET /hop-dong/:id` - `CHU_TRO`, `QUAN_LY`

Chi tiết hợp đồng. `200`, `403`, `404`.

### `POST /hop-dong` - `CHU_TRO`

Tạo hợp đồng + đổi phòng sang `DA_THUE` trong **một transaction**.

```json
{
  "phong_id": 36,
  "nguoi_thue_id": 3,
  "bat_dau": "2026-11-01",
  "ket_thuc": "2027-11-01",
  "tien_coc": 3000000,
  "so_nguoi": 2
}
```

- `201`: hợp đồng `HIEU_LUC`.
- `400`: ngày sai, số người vượt sức chứa, tài khoản không phải người thuê.
- `409`: phòng không trống / đã có hợp đồng hiệu lực.

### `PATCH /hop-dong/:id` - `CHU_TRO`

Kết thúc hoặc hủy hợp đồng:

```json
{ "trang_thai": "DA_HUY" }
```

hoặc gia hạn:

```json
{ "ket_thuc": "2027-12-31" }
```

Khi hợp đồng không còn `HIEU_LUC` / `CHO_CHAM_DUT`, phòng được trả về `TRONG` nếu không còn hợp đồng hiệu lực khác. Ngược lại, hợp đồng `HIEU_LUC` giữ phòng ở `DA_THUE`.

Không được sửa hợp đồng đang `CHO_CHAM_DUT` hoặc `DA_CHAM_DUT` (phải bàn giao để đóng hợp đồng).

- `200`: hợp đồng sau khi cập nhật.
- `400`: `ket_thuc` không phải ngày hợp lệ hoặc không sau `bat_dau`.
- `403`: không quản lý hợp đồng.
- `404`: không tìm thấy hợp đồng.
- `409`: cố kích hoạt lại hợp đồng đã `HET_HAN` / `DA_HUY` (phải tạo hợp đồng mới), hoặc hợp đồng đang `CHO_CHAM_DUT` / `DA_CHAM_DUT`.

### Luồng chấm dứt có báo trước

```text
HIEU_LUC --(POST /cham-dut, ngày mong KT >= hôm nay + 7)--> CHO_CHAM_DUT
CHO_CHAM_DUT --(POST /ban-giao, đến ngày mong KT)--> DA_CHAM_DUT
```

- Báo chấm dứt **không** đưa phòng về `TRONG`: phòng giữ nguyên `DA_THUE` cho tới khi bàn giao.
- Chỉ `POST /hop-dong/:id/ban-giao` mới kết thúc hợp đồng và trả phòng về `TRONG` (nếu phòng không còn hợp đồng `HIEU_LUC` / `CHO_CHAM_DUT` khác).

#### `POST /hop-dong/:id/cham-dut` - **chỉ `CHU_TRO` sở hữu khu**

```json
{
  "ngay_mong_ket_thuc": "2027-01-15",
  "ly_do": "Chủ trọ cần lấy lại phòng"
}
```

- `ngay_mong_ket_thuc` (bắt buộc, `YYYY-MM-DD`) phải **≥ hôm nay + 7 ngày** (thiếu 1 ngày bị `400`).
- `ly_do` (bắt buộc, ≤ 500 ký tự; nhận alias `lyDo` / `ly_do_cham_dut`).
- Chỉ hợp đồng `HIEU_LUC`; ghi `ngay_bao_cham_dut = CURRENT_DATE`, `ngay_mong_ket_thuc`, `ly_do_cham_dut`, `nguoi_yeu_cau_id`; chuyển `trang_thai = CHO_CHAM_DUT`.
- Gửi thông báo `HOP_DONG` cho người thuê (trong cùng transaction).
- `200`: hợp đồng sau cập nhật (kèm `so_ngay_toi_mong_ket_thuc`).
- `400`: thiếu/sai ngày, thiếu lý do, ngày chưa đủ 7 ngày.
- `403`: không phải chủ trọ sở hữu khu (kể cả `QUAN_LY`). `404`. `409`: hợp đồng không `HIEU_LUC` hoặc đã báo chấm dứt trước đó.

#### `POST /hop-dong/:id/ban-giao` - **chỉ `CHU_TRO` sở hữu khu**

Body rỗng `{}`.

- Chỉ hợp đồng `CHO_CHAM_DUT` và `CURRENT_DATE >= ngay_mong_ket_thuc`; bàn giao sớm bị `409`.
- Ghi `trang_thai = DA_CHAM_DUT`, `da_ban_giao = TRUE`, `ban_giao_luc = now()`, `ban_giao_boi = người thao tác`.
- Đưa phòng về `TRONG` nếu không còn hợp đồng `HIEU_LUC` / `CHO_CHAM_DUT` khác.
- Gửi thông báo `HOP_DONG` cho người thuê (trong cùng transaction).
- `200`: hợp đồng sau bàn giao. `403`, `404`, `409` (sai trạng thái, chưa đến ngày, hoặc đã bàn giao).

---

## 9. Biểu giá - `/bieu-gia`

### `GET /bieu-gia` - `CHU_TRO`, `QUAN_LY`

Danh sách biểu giá theo khu. `200`.

### `GET /bieu-gia/:khuTroId` - `CHU_TRO`, `QUAN_LY`

Biểu giá của một khu. `200`, `404`.

### `PATCH /bieu-gia/:khuTroId` - **chỉ `CHU_TRO`**

```json
{ "gia_dien": 3900, "gia_nuoc": 19000, "phi_rac": 30000, "phi_gui_xe": 100000 }
```

- `200`: biểu giá mới.
- `403`: `QUAN_LY` gọi (đây là test phân quyền bắt buộc).

---

## 10. Chỉ số điện nước - `/chi-so-dien-nuoc`

### `GET /chi-so-dien-nuoc` - `CHU_TRO`, `QUAN_LY`

Query: `khuTro`, `phong`, `thang`. Trả kèm `tieu_thu_dien`, `tieu_thu_nuoc`. `200`.

### `POST /chi-so-dien-nuoc` - `CHU_TRO`, `QUAN_LY`

**Điểm nhấn 1** - ghi chỉ số thông minh.

```json
{
  "phong_id": 1,
  "thang": "2026-11",
  "dien_cuoi": 5000,
  "nuoc_cuoi": 200
}
```

Quy tắc:

1. `dien_dau` / `nuoc_dau` tự động lấy từ chỉ số cuối của tháng gần nhất trước đó. Nếu chưa có lịch sử mới dùng giá trị gửi lên (mặc định 0).
2. `dien_cuoi < dien_dau` hoặc `nuoc_cuoi < nuoc_dau` → `400`, kèm `chi_tiet.truong`.
3. Ghi trùng `(phong_id, thang)` → `409`.
4. Nếu điện tiêu thụ tháng này **> 150% trung bình tối đa 3 tháng trước**, trả thêm `canh_bao`.

Response `201`:

```json
{
  "chi_so": {
    "id": 316,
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
    "thong_diep": "Điện tháng 2026-11 tăng 120% so với trung bình 3 tháng trước",
    "tieu_thu_hien_tai": 330,
    "trung_binh_3_thang": 150,
    "phan_tram_tang": 120
  }
}
```

`canh_bao` là `null` nếu bình thường. Đây chỉ là cảnh báo, **không chặn** ghi chỉ số.

---

## 11. Hóa đơn - `/hoa-don`

### `GET /hoa-don` - `CHU_TRO`, `QUAN_LY`

Query: `khuTro`, `thang`, `trangThai` (`CHUA_THU` / `MOT_PHAN` / `DA_THU` / `QUA_HAN`), `quaHan` (số ngày).

`trang_thai` trong response được **suy ra từ dữ liệu** (`tong_tien`, `da_thu`, `han_thanh_toan`) chứ không chỉ đọc cột lưu sẵn: hóa đơn chưa thu đủ và quá hạn hơn 10 ngày luôn hiển thị `QUA_HAN`, kể cả khi cột `trang_thai` trong CSDL còn là `CHUA_THU`. Nhờ vậy bộ lọc `trangThai` luôn chính xác mà không cần job cập nhật định kỳ.

`200`: mảng hóa đơn kèm `so_phong`, `ten_khu`, `ten_nguoi_thue`, `con_no`, `so_ngay_qua_han`.

### `POST /hoa-don/phat-hanh` - `CHU_TRO`, `QUAN_LY`

**Điểm nhấn 2** - phát hành hóa đơn hàng loạt cho một khu trong **một transaction**.

Query bắt buộc:

- `thang=YYYY-MM`
- `khuTro=<id>`

Thiếu `khuTro` trả `400` với thông báo rõ ràng (không phải lỗi kiểu dữ liệu chung chung).

Ví dụ:

```
POST /hoa-don/phat-hanh?thang=2026-11&khuTro=2
```

Xử lý:

1. Lấy mọi hợp đồng `HIEU_LUC` đang hiệu lực trong tháng của khu.
2. Bỏ qua hợp đồng đã có hóa đơn tháng đó (chống nhân đôi).
3. Bỏ qua phòng chưa ghi chỉ số điện nước tháng đó.
4. Tính: tiền phòng + điện + nước + rác + gửi xe.
5. Ghi `hoa_don` + 5 dòng `chi_tiet_hoa_don` trong cùng transaction.
6. So sánh điện với trung bình 3 tháng trước, trả danh sách cảnh báo.

Response `201`:

```json
{
  "thang": "2026-11",
  "khu_tro_id": 2,
  "so_hoa_don_da_tao": 15,
  "tong_tien": 61200000,
  "da_tao": [
    {
      "hoa_don_id": 271,
      "phong_id": 21,
      "so_phong": "101",
      "tong_tien": 4080000,
      "han_thanh_toan": "2026-12-10"
    }
  ],
  "bo_qua": [
    {
      "phong_id": 22,
      "so_phong": "102",
      "ly_do": "Đã có hóa đơn tháng này"
    }
  ],
  "thieu_chi_so": [
    { "phong_id": 23, "so_phong": "103" }
  ],
  "canh_bao_bat_thuong": [
    {
      "phong_id": 24,
      "so_phong": "104",
      "tieu_thu_dien": 330,
      "trung_binh_3_thang": 150,
      "phan_tram_tang": 120
    }
  ]
}
```

- `400`: thiếu/sai `thang`, `khuTro`, hoặc khu chưa có biểu giá.
- `403`: người thuê gọi.

### `GET /hoa-don/:id` - Đã đăng nhập

Xem mục 5.

---

## 12. Thanh toán (admin) - `/thanh-toan`

### `GET /thanh-toan` - `CHU_TRO`, `QUAN_LY`

Query: `hoaDon`, `khuTro`. Giao dịch chờ xác nhận được xếp trước. `200`.

### `PATCH /thanh-toan/:id/xac-nhan` - `CHU_TRO`

**Transaction**: khóa giao dịch + hóa đơn, kiểm tra chưa xác nhận, cộng tiền vào `hoa_don.da_thu`, cập nhật trạng thái `DA_THU` / `MOT_PHAN`; tạo thông báo `THANH_TOAN` cho người thuê của hóa đơn.

- `200`: `{ "thanh_toan": {...}, "hoa_don": {...} }`
- `400`: số tiền vượt công nợ.
- `403`: không phải chủ khu.
- `404`: không có giao dịch.
- `409`: giao dịch đã được xác nhận trước đó.

---

## 13. Lịch xem phòng (admin) - `/lich-xem-phong`

### `GET /lich-xem-phong` - `CHU_TRO`, `QUAN_LY`

`CHU_TRO` chỉ thấy lịch khu mình sở hữu; `QUAN_LY` thấy toàn bộ. Query: `khuTro`, `trangThai` (`CHO_XAC_NHAN` / `DA_XAC_NHAN` / `TU_CHOI` / `DA_XEM`).

`200`: mảng lịch xem kèm `so_phong`, `ten_khu`, `ten_khach`, `sdt_khach`, `email_khach`, `ten_nguoi_dan` (người đánh dấu đã xem, `null` nếu chưa có), `ghi_chu`.

### `PATCH /lich-xem-phong/:id` - `CHU_TRO`, `QUAN_LY`

```json
{
  "trang_thai": "DA_XEM",
  "ghi_chu": "Khách đã đến xem phòng"
}
```

- Nhận `DA_XAC_NHAN`, `TU_CHOI`, `DA_XEM`.
- `DA_XEM` chỉ hợp lệ từ `DA_XAC_NHAN` (hoặc giữ nguyên `DA_XEM`); lưu `nguoi_dan_id = người thao tác`. Từ trạng thái khác (ví dụ `CHO_XAC_NHAN`, `TU_CHOI`) trả `409`.
- Không hạ được từ `DA_XEM` về trạng thái khác (`409`).
- `ghi_chu` tùy chọn, tối đa 500 ký tự.
- `CHU_TRO` chỉ sửa được lịch khu mình (`403` nếu khác).
- Khi trạng thái đổi, backend gửi thông báo `LICH_XEM` cho khách đặt lịch (`DA_XAC_NHAN`, `TU_CHOI`, `DA_XEM`).
- `200`: lịch xem sau cập nhật kèm `ten_nguoi_dan`. `400`, `403`, `404`, `409`.

> Luồng đặt/hủy lịch của người thuê vẫn nằm ở `khach.js` (các route `/lich-xem-phong`, `/lich-xem-phong/cua-toi`, `DELETE /lich-xem-phong/:id`).

---

## 14. Người dùng - `/nguoi-dung`

### `GET /nguoi-dung` - `CHU_TRO`, `QUAN_LY`

Query: `vaiTro`, `q` (tên/email/số điện thoại). Tối đa 200 bản ghi.

`200`: chỉ trả `id, email, ho_ten, sdt, cccd, vai_tro` - **không trả mật khẩu**.

Phạm vi dữ liệu:

- `QUAN_LY`: thấy toàn bộ tài khoản (nhân viên vận hành).
- `CHU_TRO`: chỉ thấy chính mình và người thuê **có hợp đồng ở khu mình quản lý**, hoặc người thuê **chưa có hợp đồng nào** (để còn tạo hợp đồng mới). Không thấy CCCD/SĐT của người thuê khu khác.

---

## 15. Sự cố (admin) - `/bao-su-co`

### `GET /bao-su-co` - `CHU_TRO`, `QUAN_LY`

Query: `khuTro`, `trangThai` (`MOI` / `DANG_XU_LY` / `DA_XU_LY`). `200`.

### `PATCH /bao-su-co/:id` - `CHU_TRO`, `QUAN_LY`

```json
{ "trang_thai": "DA_XU_LY" }
```

Khi chuyển sang `DA_XU_LY`, backend tự ghi `xu_ly_luc = now()`. Nếu trạng thái thay đổi, backend gửi thông báo `SU_CO` cho người báo sự cố (trong cùng transaction). `200`, `400`, `403`, `404`.

---

## 16. Báo cáo - `/bao-cao`

### `GET /bao-cao/tong-quan` - `CHU_TRO`, `QUAN_LY`

Trả `phong` (tổng/đã thuê/trống/sửa) và `su_co` (mới/đang xử lý).

Chỉ `CHU_TRO` nhận thêm `hoa_don_thang_nay` (phải thu, đã thu, còn nợ). `QUAN_LY` không thấy số liệu doanh thu.

### `GET /bao-cao/cong-no` - `CHU_TRO`, `QUAN_LY`

Query: `khuTro`, `thang`.

Trả:

- `tong_hop`: theo khu, gồm `so_hoa_don`, `tong_con_no`, `no_qua_10_ngay`.
- `chi_tiet`: từng hóa đơn còn nợ, kèm số ngày quá hạn.
- `so_hoa_don_no`, `tong_con_no`.

### `GET /bao-cao/lap-day` - `CHU_TRO`, `QUAN_LY`

Query: `khuTro`. Mỗi khu: tổng phòng, trống, đã thuê, đang sửa, `ty_le_lap_day` (%). `200`.

### `GET /bao-cao/doanh-thu` - **chỉ `CHU_TRO`**

Query: `khuTro`, `tuThang`, `denThang`.

Trả `theo_khu`, `theo_thang`, `tong` (`phai_thu`, `da_thu`, `con_no`, `so_hoa_don`).

`403` nếu `QUAN_LY` gọi.

### `GET /bao-cao/tieu-thu-bat-thuong` - `CHU_TRO`, `QUAN_LY`

Query: `thang` (mặc định tháng trước), `khuTro`.

Trả các phòng có điện tiêu thụ **> 150% trung bình 3 tháng trước**, kèm `tb_3_thang`, `phan_tram_tang`. `200`.

---

## 17. Khai báo lưu trú (admin) - `/luu-tru`

Dữ liệu bảng `nguoi_luu_tru` do người thuê khai qua các API phía khách (`GET /luu-tru/cua-toi`, `POST /luu-tru`, `PUT /luu-tru/:id` trong mục 5, file `src/routes/khach.js` do Thành phụ trách); phần dưới đây là các API phía admin để duyệt / từ chối / ngừng lưu trú (`src/routes/chu_tro.js`).

Quy ước nghiệp vụ:

- `hinh_thuc`: `GIA_DINH` (một đại diện khai cho cả phòng) hoặc `O_GHEP` (mỗi người tự khai riêng, chọn phòng đang ở).
- `vai_tro`: `DAI_DIEN` / `THANH_VIEN` / `BAN_THAN`.
- `nhom_khai`: mã nhóm do client sinh ra; các bản ghi cùng `nhom_khai` + `phong_id` thuộc cùng một nhóm khai.
- `cccd`: 9 hoặc 12 chữ số (CSDL CHECK); chặn trùng CCCD khi đang `CHO_DUYET` / `DA_DUYET`; CCCD được giải phóng khi `TU_CHOI` hoặc `DA_ROI`. Chưa gửi cổng dịch vụ công.
- `trang_thai`: `CHO_DUYET` → `DA_DUYET` / `TU_CHOI`; `DA_DUYET` → `DA_ROI`.

### `GET /luu-tru` - `CHU_TRO`, `QUAN_LY`

`CHU_TRO` chỉ thấy khai báo thuộc khu mình sở hữu; `QUAN_LY` thấy toàn bộ.

Query: `khuTro`, `phong`, `trangThai` (`CHO_DUYET` / `DA_DUYET` / `TU_CHOI` / `DA_ROI`), `hinhThuc` (`GIA_DINH` / `O_GHEP`), `nhomKhai`.

`200`: mảng kèm `so_phong`, `khu_tro_id`, `ten_khu`, `khu_vuc`, `ten_nguoi_thue`, `email_nguoi_thue`, `sdt_nguoi_thue`, `ten_nguoi_duyet`. Thứ tự: `CHO_DUYET` trước, rồi `DA_DUYET`, `TU_CHOI`, `DA_ROI`.

### `GET /luu-tru/:id` - `CHU_TRO`, `QUAN_LY`

Chi tiết một khai báo, kèm `cung_nhom` (mọi bản ghi cùng `nhom_khai` và `phong_id`). `200`, `403` (chủ trọ khác khu), `404`.

### `PATCH /luu-tru/:id/duyet` - `CHU_TRO`, `QUAN_LY`

```json
{
  "trang_thai": "DA_DUYET",
  "ca_nhom": true
}
```

hoặc từ chối:

```json
{
  "trang_thai": "TU_CHOI",
  "ly_do": "CCCD không khớp hộ khẩu"
}
```

- `trang_thai`: `DA_DUYET` hoặc `TU_CHOI`; chỉ áp dụng cho bản ghi đang `CHO_DUYET`.
- `ca_nhom: true`: duyệt/từ chối cả nhóm `nhom_khai` cùng phòng đang `CHO_DUYET` (dùng cho hộ gia đình); bỏ qua/`false`: chỉ bản ghi `:id` (ví dụ ở ghép mỗi người duyệt riêng). Gia đình không gửi `ca_nhom` sẽ chỉ duyệt đúng 1 người.
- `ly_do` (alias `lyDo` / `ly_do_tu_choi`): **bắt buộc** khi `TU_CHOI`, ≤ 500 ký tự.
- Lưu `nguoi_duyet_id`, `duyet_luc`, `cap_nhat_luc`.
- Gửi thông báo `LUU_TRU` cho (các) người khai; nếu người duyệt là `QUAN_LY` thì gửi thêm `CHU_TRO` sở hữu khu (không tự báo cho chính mình, không trùng người nhận).
- `200`: bản ghi sau cập nhật kèm `so_ban_ghi_cap_nhat`, `ca_nhom`. `400`, `403`, `404`, `409` (không còn `CHO_DUYET`).

### `PATCH /luu-tru/:id/ngung` - `CHU_TRO`, `QUAN_LY`

Đánh dấu `DA_ROI` (chỉ từ `DA_DUYET`) để giải phóng CCCD. `200`: bản ghi sau cập nhật. `403`, `404`, `409`.

---

## 18. Thông báo - `/thong-bao`

Mọi API yêu cầu đăng nhập và **chỉ trả dữ liệu của chính tài khoản đang đăng nhập** (kể cả `CHU_TRO`, `QUAN_LY`, `NGUOI_THUE`). Cơ chế hiện tại là polling (chưa dùng FCM).

Các loại thông báo (`loai`): `LUU_TRU`, `LICH_XEM`, `THANH_TOAN`, `SU_CO`, `HOP_DONG`.

| Thao tác | Người nhận thông báo |
|---|---|
| Người thuê đặt / hủy lịch xem (`POST /lich-xem-phong`, `DELETE /lich-xem-phong/:id`) | Chủ trọ sở hữu khu + mọi `QUAN_LY` (trừ người thao tác): "Lịch xem phòng mới" / "Khách đã hủy lịch xem phòng" |
| Người thuê gửi xác nhận thanh toán (`POST /thanh-toan`) | Chủ trọ sở hữu khu + mọi `QUAN_LY` (trừ người thao tác): "Xác nhận thanh toán mới" |
| Người thuê báo sự cố (`POST /bao-su-co`) | Chủ trọ sở hữu khu + mọi `QUAN_LY` (trừ người thao tác): "Sự cố mới cần xử lý" |
| Người thuê khai / gửi lại lưu trú (`POST /luu-tru`, `PUT /luu-tru/:id`) | Chủ trọ sở hữu khu + mọi `QUAN_LY` (trừ người thao tác): "Khai báo lưu trú mới" / "Khai báo lưu trú được gửi lại" |
| Duyệt / từ chối lưu trú | Người khai; nếu người duyệt là `QUAN_LY` thì thêm `CHU_TRO` sở hữu khu |
| Xác nhận / từ chối / đánh dấu đã xem lịch xem | Khách đặt lịch (`khach_id`) |
| Xác nhận thanh toán | Người thuê của hóa đơn |
| Cập nhật trạng thái sự cố | Người báo sự cố |
| Báo chấm dứt hợp đồng / bàn giao phòng | Người thuê của hợp đồng |

Thông báo được tạo trong **cùng transaction** với thao tác nghiệp vụ (hàm `taoThongBaoKhu` trong `src/utils/thong-bao.js`; nội dung có giờ Việt Nam `DD/MM/YYYY HH:mm`, UTC+7).

### `GET /thong-bao` - Đã đăng nhập

Query: `chuaDoc=1` (chỉ chưa đọc), `loai` (một trong 5 loại trên), `limit` (1–200, mặc định 50).

`200`: mảng thông báo của mình, mới nhất trước. `400` nếu `loai`/`limit` không hợp lệ.

### `GET /thong-bao/khong-doc` - Đã đăng nhập

```json
{
  "so_luong": 3,
  "thong_bao": [ { "id": 10, "loai": "LICH_XEM", "tieu_de": "...", "noi_dung": "...", "doi_tuong_id": 5, "da_doc": false, "doc_luc": null, "tao_luc": "..." } ]
}
```

`so_luong` là tổng số chưa đọc (dùng cho badge/chuông); `thong_bao` tối đa 20 thông báo chưa đọc mới nhất.

### `PATCH /thong-bao/:id/doc` - Đã đăng nhập

Đánh dấu một thông báo đã đọc; `doc_luc` đặt lần đầu, gọi lại vẫn giữ nguyên (idempotent).

`200`: thông báo sau cập nhật. `404`: không tồn tại hoặc không phải thông báo của mình.

### `PATCH /thong-bao/doc-tat-ca` - Đã đăng nhập

Đánh dấu đã đọc toàn bộ thông báo chưa đọc của chính mình. `200`: `{ "da_doc": <số bản ghi vừa cập nhật> }`.

---

## 19. Quy tắc nghiệp vụ quan trọng (dùng khi bảo vệ)

1. **Transaction**:
   - Tạo khu + biểu giá.
   - Tạo hợp đồng + đổi trạng thái phòng.
   - Ghi chỉ số (kiểm tra trùng + đầu kỳ + insert).
   - Phát hành hóa đơn hàng loạt.
   - Xác nhận thanh toán + cộng tiền + đổi trạng thái hóa đơn + thông báo.
   - Thêm/xóa/đặt ảnh đại diện phòng (khóa dòng phòng, giới hạn 8 ảnh).
   - Duyệt/từ chối/ngừng lưu trú + thông báo; người thuê tạo/sửa khai báo lưu trú (khóa phòng + dòng nhóm, sinh `nhom_khai`, chặn trùng CCCD) + thông báo.
   - Cập nhật lịch xem + thông báo; khách đặt/hủy lịch xem (khóa dòng phòng / dòng lịch) + thông báo.
   - Xác nhận thanh toán + thông báo; người thuê gửi xác nhận thanh toán (khóa dòng hóa đơn) + thông báo.
   - Cập nhật sự cố + thông báo; người thuê báo sự cố (khóa phòng) + thông báo.
   - Báo chấm dứt / bàn giao hợp đồng + thông báo.
2. **Chống trùng ở tầng CSDL**:
   - `UNIQUE(phong_id, thang)` cho chỉ số.
   - `UNIQUE(hop_dong_id, thang)` cho hóa đơn.
   - `UNIQUE(khu_tro_id, so_phong)` cho phòng.
   - Partial unique `nguoi_luu_tru(cccd) WHERE trang_thai IN ('CHO_DUYET','DA_DUYET')`: chặn trùng CCCD đang khai báo/đang ở, giải phóng khi `TU_CHOI` / `DA_ROI`.
   - Partial unique `anh_phong(phong_id) WHERE la_dai_dien`: mỗi phòng tối đa 1 ảnh đại diện.
3. **CHECK**:
   - `dien_cuoi >= dien_dau`, `nuoc_cuoi >= nuoc_dau`.
   - `da_thu <= tong_tien`.
   - `ket_thuc > bat_dau`.
   - `nguoi_luu_tru.cccd` khớp `^[0-9]{9}$` hoặc `^[0-9]{12}$`.
   - Trạng thái hợp đồng: `HIEU_LUC`, `HET_HAN`, `DA_HUY`, `CHO_CHAM_DUT`, `DA_CHAM_DUT`; lịch xem thêm `DA_XEM`.
4. **Phân quyền backend**:
   - `QUAN_LY` bị `403` ở `/bieu-gia` (PATCH) và `/bao-cao/doanh-thu`.
   - Ảnh phòng và chấm dứt/bàn giao hợp đồng: **chỉ `CHU_TRO`** sở hữu (`QUAN_LY`, `NGUOI_THUE` bị `403`).
   - Lưu trú, lịch xem: `CHU_TRO` giới hạn khu mình sở hữu, `QUAN_LY` toàn bộ, `NGUOI_THUE` bị `403`.
   - Thông báo: chỉ trả dữ liệu của chính tài khoản đang đăng nhập.
5. **Bảo mật**: mọi truy vấn dùng tham số `$1, $2`; mật khẩu bcrypt; không trả `mat_khau_hash`.
6. **Ảnh**: production dùng Supabase Storage, local fallback chỉ để phát triển. Ảnh phòng chỉ JPG/PNG/WEBP ≤ 5 MB (GIF `400`), tối đa 8 ảnh/phòng.
7. **Chấm dứt hợp đồng**: báo trước ≥ 7 ngày (`HIEU_LUC` → `CHO_CHAM_DUT`); phòng giữ `DA_THUE` đến khi bàn giao; `POST /hop-dong/:id/ban-giao` đúng ngày mới chuyển `DA_CHAM_DUT` và trả phòng về `TRONG`.
8. **Thông báo**: ghi trong cùng transaction với nghiệp vụ; người nhận mặc định theo khu = chủ trọ sở hữu khu + mọi `QUAN_LY` (`utils/thong-bao.js`); app polling, chưa dùng FCM.

---

## 20. Đối chiếu route → file xử lý

Toàn bộ route được khai báo trong 4 router (`src/routes/*.js`) và 2 route hệ thống trong `src/index.js`:

```js
app.use('/', require('./routes/khach'));
app.use('/', require('./routes/chu_tro'));
app.use('/thong-bao', require('./routes/thong_bao'));
app.use('/auth', require('./routes/auth'));
```

`khach.js` và `chu_tro.js` cùng mount tại `/`, Express khớp theo **thứ tự khai báo** nên `khach.js` được nạp trước. Vì vậy khi hai file cùng định nghĩa một đường dẫn (ví dụ `GET /phong/:id`), handler trong `khach.js` sẽ thắng.

| Nhóm route | File xử lý | Vai trò được phép | Ghi chú |
|---|---|---|---|
| `GET /health`, `GET /` | `src/index.js` | Public | Health check và thông tin phiên bản |
| `POST /auth/dang-ky`, `POST /auth/dang-nhap`, `GET /auth/toi` | `src/routes/auth.js` | Public / đã đăng nhập | Cấp và kiểm tra JWT |
| `GET /phong`, `GET /phong/:id`, `GET /khu-vuc` | `src/routes/khach.js` | Public | Tìm phòng (`khuVuc` lọc khớp đúng `btrim(khu_tro.khu_vuc)`, không phân biệt hoa thường, không hiểu wildcard), chi tiết kèm `anh_phong`, danh sách khu vực cho chip lọc |
| `POST /lich-xem-phong`, `GET /lich-xem-phong/cua-toi`, `DELETE /lich-xem-phong/:id` | `src/routes/khach.js` | `NGUOI_THUE` | Đặt / xem / huỷ lịch xem; khóa dòng phòng/lịch + thông báo khu |
| `GET /hop-dong/cua-toi` | `src/routes/khach.js` | `NGUOI_THUE` | Hợp đồng của chính mình; mặc định `HIEU_LUC`/`CHO_CHAM_DUT`/`DA_CHAM_DUT` (`tatCa=1` lấy hết), kèm thông tin chấm dứt/bàn giao |
| `GET /luu-tru/cua-toi`, `POST /luu-tru`, `PUT /luu-tru/:id` | `src/routes/khach.js` | `NGUOI_THUE` | Người thuê xem / khai mới / sửa & gửi lại lưu trú; khóa phòng + dòng nhóm, thông báo khu |
| `GET /hoa-don/cua-toi` | `src/routes/khach.js` | `NGUOI_THUE` | Hóa đơn của chính mình |
| `GET /thanh-toan/cua-toi`, `POST /thanh-toan` | `src/routes/khach.js` | `NGUOI_THUE` | Gửi xác nhận chuyển khoản kèm biên lai; khóa dòng hóa đơn + thông báo khu |
| `POST /bao-su-co`, `GET /bao-su-co/cua-toi` | `src/routes/khach.js` | `NGUOI_THUE` | Báo và theo dõi sự cố; khóa phòng + thông báo khu |
| `GET /nhac-han` | `src/routes/khach.js` | `NGUOI_THUE` | Nhắc hạn hóa đơn và hợp đồng |
| `POST /upload/anh` | `src/routes/khach.js` | Đã đăng nhập | Upload ảnh biên lai / ảnh sự cố |
| `GET /khu-tro`, `GET /khu-tro/:id` | `src/routes/chu_tro.js` | `CHU_TRO`, `QUAN_LY` | Trả kèm `khu_vuc` |
| `POST /khu-tro`, `PATCH /khu-tro/:id`, `DELETE /khu-tro/:id` | `src/routes/chu_tro.js` | `CHU_TRO` | Tạo kèm biểu giá trong transaction; `khu_vuc` bắt buộc; chỉ xóa khu chưa có phòng |
| `POST /phong`, `PATCH /phong/:id`, `DELETE /phong/:id` | `src/routes/chu_tro.js` | `CHU_TRO` | Chỉ xóa phòng chưa có hợp đồng và chưa có chỉ số điện nước |
| `POST /phong/:id/anh`, `PATCH /phong/:id/anh/:anhId/dai-dien`, `DELETE /phong/:id/anh/:anhId` | `src/routes/chu_tro.js` | **chỉ `CHU_TRO`** | Ảnh phòng: JPG/PNG/WEBP ≤ 5 MB, tối đa 8 ảnh, đồng bộ `phong.anh_url` |
| `GET /hop-dong`, `GET /hop-dong/:id` | `src/routes/chu_tro.js` | `CHU_TRO`, `QUAN_LY` | Lọc thêm `CHO_CHAM_DUT`, `DA_CHAM_DUT` |
| `POST /hop-dong`, `PATCH /hop-dong/:id` | `src/routes/chu_tro.js` | `CHU_TRO` | Đổi trạng thái phòng trong transaction; chặn sửa khi đang chờ/đã chấm dứt |
| `POST /hop-dong/:id/cham-dut`, `POST /hop-dong/:id/ban-giao` | `src/routes/chu_tro.js` | **chỉ `CHU_TRO`** | Chấm dứt báo trước ≥ 7 ngày và bàn giao phòng |
| `GET /luu-tru`, `GET /luu-tru/:id`, `PATCH /luu-tru/:id/duyet`, `PATCH /luu-tru/:id/ngung` | `src/routes/chu_tro.js` | `CHU_TRO`, `QUAN_LY` | `CHU_TRO` chỉ khu mình; duyệt/từ chối + thông báo |
| `GET /bieu-gia`, `GET /bieu-gia/:khuTroId` | `src/routes/chu_tro.js` | `CHU_TRO`, `QUAN_LY` | |
| `PATCH /bieu-gia/:khuTroId` | `src/routes/chu_tro.js` | **chỉ `CHU_TRO`** | Quản lý bị `403` |
| `GET /chi-so-dien-nuoc`, `POST /chi-so-dien-nuoc` | `src/routes/chu_tro.js` | `CHU_TRO`, `QUAN_LY` | Đầu kỳ lấy từ tháng trước |
| `GET /hoa-don`, `POST /hoa-don/phat-hanh` | `src/routes/chu_tro.js` | `CHU_TRO`, `QUAN_LY` | Phát hành hàng loạt theo khu |
| `GET /hoa-don/:id` | `src/routes/chu_tro.js` | Đã đăng nhập | Người thuê chỉ xem được hóa đơn của mình |
| `GET /thanh-toan` | `src/routes/chu_tro.js` | `CHU_TRO`, `QUAN_LY` | |
| `PATCH /thanh-toan/:id/xac-nhan` | `src/routes/chu_tro.js` | `CHU_TRO` | Cộng tiền + đổi trạng thái + thông báo trong transaction |
| `GET /lich-xem-phong`, `PATCH /lich-xem-phong/:id` | `src/routes/chu_tro.js` | `CHU_TRO`, `QUAN_LY` | `DA_XEM`, `ghi_chu`, `nguoi_dan_id`, thông báo cho khách |
| `GET /nguoi-dung` | `src/routes/chu_tro.js` | `CHU_TRO`, `QUAN_LY` | Không trả `mat_khau_hash` |
| `GET /bao-su-co`, `PATCH /bao-su-co/:id` | `src/routes/chu_tro.js` | `CHU_TRO`, `QUAN_LY` | Cập nhật trạng thái + thông báo cho người báo |
| `GET /bao-cao/tong-quan`, `/cong-no`, `/lap-day`, `/tieu-thu-bat-thuong` | `src/routes/chu_tro.js` | `CHU_TRO`, `QUAN_LY` | |
| `GET /bao-cao/doanh-thu` | `src/routes/chu_tro.js` | **chỉ `CHU_TRO`** | Quản lý bị `403` |
| `GET /thong-bao`, `GET /thong-bao/khong-doc`, `PATCH /thong-bao/:id/doc`, `PATCH /thong-bao/doc-tat-ca` | `src/routes/thong_bao.js` | Đã đăng nhập | Chỉ dữ liệu của chính tài khoản đang đăng nhập |

Mọi handler đều bọc `asyncHandler`; lỗi được chuẩn hoá về một dạng duy nhất ở `src/utils/loi.js` và middleware `xuLyLoi` (`src/index.js`). Phân quyền dùng `xacThuc` + `choPhep(...)` trong `src/middleware/auth.js` và `src/utils/quyen.js`. Hook thông báo dùng `src/utils/thong-bao.js` (`taoThongBao`, `taoThongBaoNhieu`, `taoThongBaoKhu`, `nguoiNhanTheoKhu`).

---

## 21. Đối chiếu màn hình → endpoint

### 21.1. App Admin (Android – Java + XML)

| # | Màn hình | Lớp giao diện | Endpoint |
|---|---|---|---|
| 1 | Đăng nhập | `LoginActivity` / `activity_login.xml` | `POST /auth/dang-nhap` |
| 2 | Khung chính + drawer | `MainActivity` / `activity_main.xml` | `GET /auth/toi` |
| 3 | Tổng quan | `TongQuanFragment` / `fragment_tong_quan.xml` | `GET /bao-cao/tong-quan` |
| 4 | Khu trọ | `KhuTroFragment` / `fragment_khu_tro.xml` | `GET/POST/PATCH/DELETE /khu-tro`, `GET/PATCH /bieu-gia/:khuTroId` |
| 5 | Phòng | `PhongFragment` / `fragment_phong.xml` | `GET /phong`, `POST/PATCH/DELETE /phong` |
| 6 | Hợp đồng | `HopDongFragment` / `fragment_hop_dong.xml` | `GET/POST/PATCH /hop-dong` |
| 7 | Ghi chỉ số | `ChiSoFragment` / `fragment_chi_so.xml` | `GET/POST /chi-so-dien-nuoc` |
| 8 | Hóa đơn | `HoaDonFragment` / `fragment_hoa_don.xml` | `GET /hoa-don`, `POST /hoa-don/phat-hanh` |
| 9 | Chi tiết hóa đơn | `HoaDonChiTietActivity` / `activity_hoa_don_chi_tiet.xml` | `GET /hoa-don/:id` |
| 10 | Thanh toán | `ThanhToanFragment` / `fragment_thanh_toan.xml` | `GET /thanh-toan`, `PATCH /thanh-toan/:id/xac-nhan` |
| 11 | Sự cố | `SuCoFragment` / `fragment_su_co.xml` | `GET /bao-su-co`, `PATCH /bao-su-co/:id` |
| 12 | Lịch xem phòng | `LichXemFragment` / `fragment_lich_xem.xml` | `GET /lich-xem-phong`, `PATCH /lich-xem-phong/:id` |
| 13 | Báo cáo | `BaoCaoFragment` / `fragment_bao_cao.xml` | `GET /bao-cao/{cong-no,lap-day,doanh-thu,tieu-thu-bat-thuong}` |

Bổ sung sau A15 (backend đã có, giao diện Android do Vinh phụ trách): khu vực `khu_vuc` trong màn hình Khu trọ; ảnh phòng `POST /phong/:id/anh`, `PATCH /phong/:id/anh/:anhId/dai-dien`, `DELETE /phong/:id/anh/:anhId`; chấm dứt/bàn giao `POST /hop-dong/:id/cham-dut`, `POST /hop-dong/:id/ban-giao`; lịch xem `DA_XEM` + `ghi_chu`; màn hình Lưu trú dùng `GET /luu-tru`, `GET /luu-tru/:id`, `PATCH /luu-tru/:id/duyet`, `PATCH /luu-tru/:id/ngung`; chuông/badge dùng `GET /thong-bao/khong-doc`, `GET /thong-bao`, `PATCH /thong-bao/:id/doc`, `PATCH /thong-bao/doc-tat-ca`.

### 21.2. App Client (Flutter)

| # | Màn hình | File giao diện | Endpoint |
|---|---|---|---|
| 1 | Đăng nhập | `ui/screens/login_screen.dart` | `POST /auth/dang-nhap` |
| 2 | Đăng ký | `ui/screens/register_screen.dart` | `POST /auth/dang-ky` |
| 3 | Khung chính (5 tab + drawer) | `ui/screens/home_shell.dart` | `GET /auth/toi` |
| 4 | Trang chủ | `ui/screens/home_tab.dart` | `GET /nhac-han` |
| 5 | Tìm phòng | `ui/screens/rooms_tab.dart` | `GET /khu-vuc`, `GET /phong` |
| 6 | Chi tiết phòng | `ui/screens/room_detail_screen.dart` | `GET /phong/:id` (bộ sưu tập `anh_phong`) |
| 7 | Đặt lịch xem phòng | `ui/screens/booking_screen.dart` | `POST /lich-xem-phong` |
| 8 | Lịch xem của tôi | `ui/screens/my_bookings_screen.dart` | `GET /lich-xem-phong/cua-toi`, `DELETE /lich-xem-phong/:id` |
| 9 | Hợp đồng thuê | `ui/screens/contracts_screen.dart` | `GET /hop-dong/cua-toi` |
| 9b | Khai báo lưu trú | `ui/screens/luu_tru_screen.dart` | `GET /luu-tru/cua-toi`, `GET /hop-dong/cua-toi`, `POST /luu-tru`, `PUT /luu-tru/:id` |
| 10 | Hóa đơn | `ui/screens/invoices_tab.dart` | `GET /hoa-don/cua-toi` |
| 11 | Chi tiết hóa đơn | `ui/screens/invoice_detail_screen.dart` | `GET /hoa-don/cua-toi` |
| 12 | Xác nhận thanh toán | `ui/screens/payment_screen.dart` | `POST /upload/anh`, `POST /thanh-toan` |
| 13 | Lịch sử thanh toán | `ui/screens/payment_history_screen.dart` | `GET /thanh-toan/cua-toi` |
| 14 | Sự cố | `ui/screens/incidents_tab.dart` | `GET /bao-su-co/cua-toi` |
| 15 | Báo sự cố | `ui/screens/incident_create_screen.dart` | `GET /hop-dong/cua-toi`, `POST /upload/anh`, `POST /bao-su-co` |
| 16 | Nhắc hạn | `ui/screens/reminders_screen.dart` | `GET /nhac-han` |
| 17 | Tài khoản | `ui/screens/account_tab.dart` | `GET /auth/toi` |
| 18 | Địa chỉ API | `ui/screens/api_settings_screen.dart` | `GET /health` (nút Kiểm tra kết nối); địa chỉ lưu trong `SharedPreferences` |

Lớp gọi API dùng chung: `admin-android/app/src/main/java/.../ApiService.java` (OkHttp) và `client-flutter/lib/core/api_service.dart` (package `http`). Cả hai đều gắn `Authorization: Bearer <token>` và tự đăng xuất khi gặp `401`.

Bổ sung sau A15 (giao diện Client do Thành phụ trách, nhánh `feat/client-cai-tien`): chip khu vực dùng `GET /khu-vuc` + `GET /phong?khuVuc=`; bộ sưu tập ảnh phòng dùng `anh_phong` của `GET /phong/:id` (fallback `anh_url`); khai báo lưu trú `GET /luu-tru/cua-toi`, `POST /luu-tru`, `PUT /luu-tru/:id` (model `models/luu_tru.dart`, màn `luu_tru_screen.dart`); hợp đồng `GET /hop-dong/cua-toi` hiển thị `CHO_CHAM_DUT`/`DA_CHAM_DUT`, lý do, ngày mong kết thúc và bàn giao; lịch xem `DA_XEM` + `ghi_chu`. Màn hình thông báo/chuông chưa có trong app Client (polling `/thong-bao/khong-doc` là API sẵn của backend).
