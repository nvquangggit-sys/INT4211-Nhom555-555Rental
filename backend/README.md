# Backend - 555Rental API

Backend REST cho hệ thống quản lý nhà trọ (INT4211 - đề 12 - nhóm 555).

- Node.js 20 + Express 4 + `pg` (SQL thuần, tham số `$1, $2`)
- PostgreSQL trên Supabase (14 bảng)
- JWT + bcrypt
- Supabase Storage cho ảnh
- Deploy Render Free

## Chạy nhanh

```bash
npm install
copy .env.example .env
# điền DATABASE_URL, JWT_SECRET, PGSSL...
npm run dev
```

- **Cài mới từ đầu**: chạy `schema.sql` rồi `seed.sql` trên Supabase SQL Editor trước khi khởi động.
- **CSDL đang có dữ liệu (nâng cấp sau A15)**: backup trước, sau đó chạy `migrations/cai-tien.sql`
  (idempotent, không xóa dữ liệu; tự thêm cột/bảng mới, điền `khu_vuc` và backfill `anh_phong`).
  Không cần chạy lại `schema.sql`/`seed.sql` vì 2 tệp này DROP/TRUNCATE dữ liệu.

## Tài liệu

- Toàn bộ endpoint, quyền, body, mã lỗi: [`api.md`](api.md)
- Postman (11 folder, 90 request, phủ đủ 67 endpoint): [`postman/555Rental.postman_collection.json`](postman/555Rental.postman_collection.json)
- Hướng dẫn chạy / deploy đầy đủ: [`../README.md`](../README.md)
- Báo cáo phần A: [`../docs/BAO_CAO_THANH_VIEN_A.md`](../docs/BAO_CAO_THANH_VIEN_A.md)

## Cấu trúc

```text
src/
├── index.js              # Express app, CORS, /health, 404, error handler
├── db.js                 # pool pg + truyVan + trongGiaoDich
├── middleware/auth.js    # xacThuc (401) + choPhep (403)
├── routes/auth.js        # đăng ký / đăng nhập / hồ sơ
├── routes/chu_tro.js     # API quản trị + 2 điểm nhấn kỹ thuật + lưu trú/ảnh phòng/chấm dứt
├── routes/khach.js       # API công khai + người thuê
├── routes/thong_bao.js   # thông báo của chính tài khoản đang đăng nhập
└── utils/                # lỗi, kiểm tra dữ liệu, quyền, upload ảnh, thông báo

migrations/
└── cai-tien.sql          # nâng cấp CSDL sau A15 (idempotent, không xóa dữ liệu)

test/
├── schema-seed.test.js   # chạy schema.sql + seed.sql, kiểm tra đủ số lượng + dữ liệu cải tiến
├── migration.test.js     # migration 2 lần trên schema mới và schema cũ A15 (fixtures/)
├── fixtures/             # bản chụp schema-a15.sql + seed-a15.sql để test migration
└── api.test.js           # 282 ca end-to-end qua HTTP (mốc A15: 88 ca)
```

## Biến môi trường

Xem [`.env.example`](.env.example). Tối thiểu cần `DATABASE_URL`, `JWT_SECRET`;
production cần thêm `SUPABASE_URL`, `SUPABASE_SERVICE_KEY` (và `SUPABASE_BUCKET` nếu khác `anh`)
để upload ảnh phòng / biên lai / sự cố lên Supabase Storage. Thiếu các biến này, local sẽ lưu ảnh vào
`uploads/` (đã gitignore), còn production trả lỗi `500` khi upload.

## Script

| Lệnh | Mô tả |
|---|---|
| `npm start` | Chạy production |
| `npm run dev` | Chạy kèm watch |
| `npm run check` | Kiểm tra cú pháp `src/index.js` |
| `npm test` | Chạy `test:sql`, `test:migration` và `test:api` |
| `npm run test:sql` | Chạy `schema.sql` + `seed.sql` trên PGlite, kiểm tra số lượng + dữ liệu cải tiến |
| `npm run test:migration` | Chạy `migrations/cai-tien.sql` 2 lần trên schema mới và schema cũ A15, kiểm tra idempotent + không mất dữ liệu |
| `npm run test:api` | 282 ca kiểm thử API end-to-end trên PGlite |

Bộ test dùng PGlite (PostgreSQL nhúng) và `@electric-sql/pglite-socket`, không
cần cài PostgreSQL hay Docker. Mã nguồn test nằm trong [`test/`](test).

## Cải tiến sau A15 (đã merge vào `main` qua PR #15–#16; backend bổ sung bởi PR #18/#19/#20/#21)

| Hạng mục | Nội dung | Vị trí |
|---|---|---|
| CSDL | 3 bảng mới `nguoi_luu_tru`, `anh_phong`, `thong_bao`; `khu_tro.khu_vuc`; `hop_dong` thêm cột chấm dứt/bàn giao + trạng thái `CHO_CHAM_DUT`, `DA_CHAM_DUT`; `lich_xem_phong` thêm `DA_XEM`, `nguoi_dan_id`, `ghi_chu` | `schema.sql`, `seed.sql`, `migrations/cai-tien.sql` |
| Khu vực | `POST/PATCH /khu-tro` nhận `khu_vuc` (bắt buộc, ≤ 80 ký tự); seed điền Bình Thạnh / Thủ Đức / Gò Vấp | `routes/chu_tro.js` |
| Ảnh phòng | `POST /phong/:id/anh`, `PATCH /phong/:id/anh/:anhId/dai-dien`, `DELETE /phong/:id/anh/:anhId`; chỉ `CHU_TRO`, JPG/PNG/WEBP ≤ 5 MB, tối đa 8 ảnh, ảnh đầu tự đại diện, đồng bộ `phong.anh_url`; `PATCH /phong/:id` gửi `anh_url` cũng đồng bộ ảnh đại diện | `routes/chu_tro.js`, `utils/upload.js` |
| Lịch xem | `QUAN_LY` + `CHU_TRO` cùng thao tác; `DA_XEM` từ `DA_XAC_NHAN`; lưu `nguoi_dan_id`, `ghi_chu`; trả `ten_nguoi_dan` | `routes/chu_tro.js` |
| Lưu trú | `GET /luu-tru`, `GET /luu-tru/:id`, `PATCH /luu-tru/:id/duyet` (duyệt/từ chối cả nhóm hoặc từng người), `PATCH /luu-tru/:id/ngung`; CCCD 9/12 số, chặn trùng khi đang ở | `routes/chu_tro.js` |
| Thông báo | `GET /thong-bao`, `GET /thong-bao/khong-doc`, `PATCH /thong-bao/:id/doc`, `PATCH /thong-bao/doc-tat-ca`; helper `utils/thong-bao.js` + hook trong cùng transaction (duyệt lưu trú, lịch xem, xác nhận thanh toán, sự cố, báo chấm dứt/bàn giao) | `routes/thong_bao.js`, `utils/thong-bao.js`, `routes/chu_tro.js` |
| Chấm dứt | `POST /hop-dong/:id/cham-dut` (báo trước ≥ 7 ngày, chỉ `CHU_TRO`), `POST /hop-dong/:id/ban-giao` (đúng ngày mới chuyển `DA_CHAM_DUT` + phòng về `TRONG`); chặn sửa hợp đồng khi đang chờ/đã chấm dứt | `routes/chu_tro.js` |

Phần client (`khach.js` – 17 route, `client-flutter` – 19 màn, 45 test, APK v1.1.0) và app Admin
(`admin-android` – 11 Fragment + 4 Activity, APK v1.1.0) của đợt cải tiến do Thành và Vinh phụ trách
đã được merge vào `main` (PR #17, #18, #20, #21). Báo cáo liên quan:
[`../docs/bao-cao-cai-tien-admin.md`](../docs/bao-cao-cai-tien-admin.md),
[`../docs/bien-ban-smoke-production-khach-20261224.md`](../docs/bien-ban-smoke-production-khach-20261224.md).

## Điểm nhấn

1. `POST /chi-so-dien-nuoc`: tự lấy chỉ số đầu kỳ, chặn cuối < đầu (400),
   chặn trùng tháng (409), cảnh báo điện tăng > 50% so với trung bình 3 tháng.
2. `POST /hoa-don/phat-hanh?thang=YYYY-MM&khuTro=ID`: phát hành hóa đơn cả khu
   trong một transaction, bỏ qua hóa đơn đã có, báo phòng thiếu chỉ số và cảnh
   báo bất thường.
