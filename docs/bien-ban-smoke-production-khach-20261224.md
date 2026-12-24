# Biên bản kiểm thử smoke production – phần API khách (`backend/src/routes/khach.js`)

> **Hạng mục:** C13 – “Hỗ trợ Quang kiểm thử API production phần `khach.js`, rà lại `backend/api.md` phần route khách”.
> **Người lập:** Nguyễn Phạm Chí Thành (Thành viên C – App Client Flutter).
> **Ngày lập:** 24/12/2026.
> **Phạm vi:** 17 route trong `backend/src/routes/khach.js` (bản `origin/main` commit `e0183c1`, sau khi PR #18/#19 được merge).
> **Production:** `https://rental-nhom555-api.onrender.com` (Render service deploy `dep-dclpud3ncjis73bb7rkg`, commit `e0183c1`, live từ `2026-12-23T10:15:16Z` đến `10:16:06Z`; `/health` báo `ok: true`, `db: "ok"` theo bản trích kết quả của A).

## 1. Kết quả C tự gọi thử production ngày 24/12/2026

| Thời điểm (UTC) | Request | Phản hồi | Ghi chú |
|---|---|---|---|
| `2026-12-24T03:40:29Z` | `GET /health` (UA Chrome, `Accept: application/json`) | `HTTP/1.1 429 Too Many Requests`, `Server: cloudflare`, `Cf-Mitigated: challenge` | Cloudflare trả trang challenge, không có dữ liệu API |
| `2026-12-24T03:43:29Z` | `GET /health` (UA Chrome) | `HTTP/1.1 429 Too Many Requests`, `Server: cloudflare` | Lần thử lại vẫn bị chặn |

C đã **dừng, không tìm cách vượt challenge và không gửi tiếp request nào khác** tới production trong ngày 24/12/2026. Vì vậy C **chưa có kết quả smoke trực tiếp do C tự gọi** trong đợt này; biên bản này ghi nhận trung thực lần thử trên và trích dẫn kết quả smoke do A (Nguyễn Việt Quang) đã chạy ngày 23/12/2026.

## 2. Kết quả smoke production do A chạy ngày 23/12/2026 (chỉ đọc, không tạo dữ liệu)

Nguồn: bản trích tài liệu rà soát nội bộ ngày 24/12/2026 (mục 1.2) – A chạy lúc **`2026-12-23T16:55:46Z`** bằng Node, UA Chrome, giãn cách ~0,9 giây, chỉ dùng request đọc.

| # | Request | Kết quả thực tế | Kết luận |
|---|---|---|---|
| 1 | `GET /health` | `200`, `ok: true`, `db: "ok"` | Đạt |
| 2 | `GET /khu-vuc` | `200`, mảng không trùng: `["Bình Thạnh", "Gò Vấp", "Thủ Đức"]` | Đạt |
| 3 | `GET /phong?khuVuc=Bình Thạnh` | `3` phòng `TRONG` | Đạt |
| 4 | `GET /phong?khuVuc=Gò Vấp` | `4` phòng `TRONG` | Đạt |
| 5 | `GET /phong?khuVuc=Thủ Đức` | `3` phòng `TRONG` | Đạt |
| 6 | `GET /phong?khuVuc=%25` | `0` phòng (không hiểu nhầm `%` là wildcard LIKE) | Đạt |
| 7 | `GET /phong/1` | `200`, có `anh_phong` (1 ảnh, `la_dai_dien: true`, có URL) và vẫn giữ `anh_url` | Đạt |
| 8 | `POST /auth/dang-nhap` (`nguoithue01@555rental.vn`) | `200` | Đạt |
| 9 | `GET /luu-tru/cua-toi` | `0` dòng (production hiện `nguoi_luu_tru = 0`) | Đạt |
| 10 | `GET /hop-dong/cua-toi` | `1` hợp đồng `HIEU_LUC`, ngày dạng `YYYY-MM-DD`, có `so_ngay_toi_mong_ket_thuc` | Đạt |
| 11 | `GET /lich-xem-phong/cua-toi` | `2` lịch | Đạt |
| 12 | `GET /thong-bao` | `0` thông báo | Đạt |
| 13 | `GET /thong-bao/khong-doc` | `{"so_luong": 0, "thong_bao": []}` | Đạt (xem ghi chú dưới) |
| 14 | `GET /hoa-don/cua-toi` | `7` hóa đơn, `han_thanh_toan = 2027-01-10` | Đạt |
| 15 | Đăng nhập `chutro@555rental.vn` → `GET /luu-tru` (route `chu_tro.js`) | `0` dòng | Đạt |
| 16 | `GET /thong-bao` với `chutro` (route `thong_bao.js`) | `0` thông báo | Đạt |

**Ghi chú về mục `GET /thong-bao/khong-doc`:** script smoke cũ tự đánh “HONG” cho mục này vì script đoán sai tên trường `so_chua_doc`; API thực tế trả đúng `{so_luong: 0, thong_bao: []}` theo thiết kế (`backend/api.md` mục 18 và `backend/src/routes/thong_bao.js`), nên **thực chất đạt 16/16 mục** như kết luận của A.

**Hạn chế dữ liệu production tại thời điểm smoke:** `anh_phong = 60` cho `60` phòng (mỗi phòng 1 ảnh, đã backfill từ mốc Q15), `nguoi_luu_tru = 0`, `thong_bao = 0`; chưa có phòng nhiều ảnh trên production. `GET /thong-bao` và `GET /thong-bao/khong-doc` thuộc `src/routes/thong_bao.js` (không nằm trong 17 route `khach.js`) nhưng được kiểm tra thêm vì app Client có dùng.

## 3. Đối chiếu 17 route `backend/src/routes/khach.js` với `backend/api.md`

| # | Route (`khach.js`) | Dòng `khach.js` | Tài liệu trong `backend/api.md` | Smoke production 23/12/2026 | Kiểm chứng khác |
|---|---|---|---|---|---|
| 1 | `GET /khu-vuc` (Public) | 230 | Mục 4 – `### GET /khu-vuc`; bảng mục 20 | Gọi trực tiếp: `200`, 3 khu vực không trùng | Test API backend trên PGlite |
| 2 | `GET /phong` (Public) | 244 | Mục 4 – `### GET /phong` (`khuVuc` lọc khớp đúng `btrim(khu_vuc)`, không wildcard) | Gọi trực tiếp: Bình Thạnh 3, Gò Vấp 4, Thủ Đức 3, `%` → 0 | Test API backend |
| 3 | `GET /phong/:id` (Public) | 296 | Mục 4 – `### GET /phong/:id` (kèm `anh_phong`, giữ `anh_url`) | Gọi trực tiếp: `200`, có `anh_phong` | Test API backend |
| 4 | `POST /lich-xem-phong` (`NGUOI_THUE`) | 318 | Mục 5 – `### POST /lich-xem-phong` | Không gọi (route ghi) | Test API backend |
| 5 | `GET /lich-xem-phong/cua-toi` (`NGUOI_THUE`) | 374 | Mục 5 – `### GET /lich-xem-phong/cua-toi` | Gọi trực tiếp: `2` lịch | Test API backend |
| 6 | `DELETE /lich-xem-phong/:id` (`NGUOI_THUE`) | 388 | Mục 5 – `### DELETE /lich-xem-phong/:id` | Không gọi (route ghi) | Test API backend |
| 7 | `GET /hop-dong/cua-toi` (`NGUOI_THUE`) | 422 | Mục 5 – `### GET /hop-dong/cua-toi` (mặc định `HIEU_LUC`/`CHO_CHAM_DUT`/`DA_CHAM_DUT`) | Gọi trực tiếp: 1 hợp đồng `HIEU_LUC`, ngày `YYYY-MM-DD`, có `so_ngay_toi_mong_ket_thuc` | Test API backend |
| 8 | `GET /luu-tru/cua-toi` (`NGUOI_THUE`) | 454 | Mục 5 – `### GET /luu-tru/cua-toi` | Gọi trực tiếp: `0` dòng | Test API backend |
| 9 | `POST /luu-tru` (`NGUOI_THUE`) | 470 | Mục 5 – `### POST /luu-tru` | Không gọi (route ghi) | Test API backend + widget test form lưu trú |
| 10 | `PUT /luu-tru/:id` (`NGUOI_THUE`) | 519 | Mục 5 – `### PUT /luu-tru/:id` | Không gọi (route ghi) | Test API backend + widget test gửi lại |
| 11 | `GET /hoa-don/cua-toi` (`NGUOI_THUE`) | 625 | Mục 5 – `### GET /hoa-don/cua-toi` | Gọi trực tiếp: `7` hóa đơn, `han_thanh_toan = 2027-01-10` | Test API backend |
| 12 | `GET /thanh-toan/cua-toi` (`NGUOI_THUE`) | 658 | Mục 5 – `### GET /thanh-toan/cua-toi` | Không gọi | Test API backend |
| 13 | `POST /thanh-toan` (`NGUOI_THUE`, multipart) | 676 | Mục 5 – `### POST /thanh-toan` | Không gọi (route ghi) | Test API backend |
| 14 | `POST /bao-su-co` (`NGUOI_THUE`, multipart/JSON) | 763 | Mục 5 – `### POST /bao-su-co` | Không gọi (route ghi) | Test API backend |
| 15 | `GET /bao-su-co/cua-toi` (`NGUOI_THUE`) | 817 | Mục 5 – `### GET /bao-su-co/cua-toi` | Không gọi | Test API backend |
| 16 | `GET /nhac-han` (`NGUOI_THUE`) | 833 | Mục 5 – `### GET /nhac-han` | Không gọi | Test API backend |
| 17 | `POST /upload/anh` (đã đăng nhập) | 873 | Mục 5 – `### POST /upload/anh` | Không gọi (route ghi) | Test API backend |

Ngoài ra, bảng “Đối chiếu route → file xử lý” mục 20 của `backend/api.md` (các dòng 1018–1026) liệt kê đủ 17 route trên theo đúng file `src/routes/khach.js` và vai trò; bảng “App Client (Flutter)” mục 21.2 đã cập nhật màn Khai báo lưu trú (`luu_tru_screen.dart`) và ghi chú bổ sung sau A15. Rà lần cuối ngày 24/12/2026: **không còn route nào trong `khach.js` thiếu tài liệu trong `backend/api.md`**; chỉ chỉnh 1 dòng mục 21.2 cho màn Địa chỉ API (nút “Kiểm tra kết nối” có gọi `GET /health`).

## 4. Hạn chế của biên bản

- Đây là smoke **chỉ đọc**: không gọi các route ghi (`POST`/`PUT`/`DELETE`) trên production để không tạo dữ liệu thật; các route này được kiểm chứng bằng bộ test API backend trên PGlite (A ghi nhận **282/282 ca đạt**) cùng widget test Flutter.
- 17 route `khach.js`: smoke A gọi trực tiếp **7 route đọc** (`GET /khu-vuc`, `GET /phong`, `GET /phong/:id`, `GET /hop-dong/cua-toi`, `GET /luu-tru/cua-toi`, `GET /lich-xem-phong/cua-toi`, `GET /hoa-don/cua-toi`); 3 route đọc còn lại (`GET /thanh-toan/cua-toi`, `GET /bao-su-co/cua-toi`, `GET /nhac-han`) và 7 route ghi không được gọi trực tiếp trên production trong lần smoke này.
- Production chỉ có 1 ảnh/phòng, `nguoi_luu_tru = 0`, `thong_bao = 0` nên không thể kiểm chứng trên production các nhánh nhiều ảnh, lưu trú, thông báo; các nhánh đó được kiểm chứng bằng backend local PGlite + bộ test backend (282/282) + widget test Client (45/45) + ảnh minh chứng `client-13..18c`.
- C chưa tự chạy lại được smoke production ngày 24/12/2026 do Cloudflare trả `429`/challenge (mục 1). Khi production hết chặn, nên chạy lại tối thiểu 7 route đọc ở trên để có kết quả độc lập của C.

## 5. Kết luận

- **C13:** đạt theo tổng hợp: kết quả smoke production chỉ đọc do A chạy ngày **23/12/2026 16:55:46Z** đạt **16/16 mục** (7 route đọc của `khach.js` + các route liên quan `/auth`, `/thong-bao`, `chu_tro.js`), kèm đối chiếu tĩnh 17 route `khach.js` với `backend/api.md`, mã nguồn và bộ test backend 282/282.
- **`backend/api.md`:** đã tài liệu hoá đủ 17 route khách (mục 4, 5, bảng mục 20 và mục 21.2), khớp mã nguồn sau PR #18/#19.
- Biên bản này ghi rõ lần thử lỗi `429` của C ngày 24/12/2026, không tuyên bố C đã tự chạy smoke production thành công.

Người lập biên bản: **Nguyễn Phạm Chí Thành** (C) – 24/12/2026.
