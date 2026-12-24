# BIÊN BẢN SPRINT REVIEW — ĐỒ ÁN INT4211

> **Ghi chú mốc A15 (18/12/2026):** Tài liệu này phản ánh mốc A15; số liệu được giữ nguyên làm lịch sử. Trạng thái sau đợt cải tiến xem [`bao-cao-cai-tien-toan-dien.md`](bao-cao-cai-tien-toan-dien.md) và slide bảo vệ [`slide-bao-ve-555Rental.pptx`](slide-bao-ve-555Rental.pptx) / [`.pdf`](slide-bao-ve-555Rental.pdf).
**Nhóm:** Nhóm 555 — INT4211  **Mã đề:** 12  **Tên hệ thống:** 555Rental — Hệ thống quản lý nhà trọ – phòng cho thuê

**Sprint số:** 15 (sprint cuối)  **Từ ngày:** 12/12/2026  **Đến ngày:** 18/12/2026

**Thời gian họp:** 11h00 ngày 18/12/2026  **Hình thức:** online

**Có mặt:** Nguyễn Việt Quang (231A290134), Trần Phước Vinh (231A290104), Nguyễn Phạm Chí Thành (231A010308)  **Vắng:** Không

---

## 1. Cam kết đầu sprint và kết quả

| # | Việc đã cam kết | Người làm | Trạng thái | Bằng chứng (commit / PR / ảnh màn hình) |
|---|---|---|---|---|
| 1 | Backend REST API chạy công khai (Express + PostgreSQL Supabase, JWT, bcrypt, 48 endpoint) | Nguyễn Việt Quang | Xong | `backend/src/routes/{auth,chu_tro,khach}.js`; `/health` trả `"ok":true,"db":"ok"` lúc 12h43 ngày 18/12/2026; commit `b14b035`, `4567d60`, `4142763`, `cc86ddb`, `9c6e7cf` |
| 2 | App Admin Android: 12 màn hình, gọi API thật, APK release đã ký | Trần Phước Vinh | Xong | commit `86e06d3`, `49fc274`, `98d85bb`; `admin-android/releases/555Rental-Admin-v1.0.0.apk` (6 068 453 B, SHA-256 `3E679685…E0E11B`, ký lại bằng khóa mới ngày 18/12/2026); gỡ bản khóa cũ, cài bản mới và đăng nhập được trên emulator ngày 18/12/2026 (`docs/minh-chung-a15/release-install.txt`) |
| 3 | App Client Flutter: 18 màn hình, 21 test, APK release | Nguyễn Phạm Chí Thành | Xong | commit `0e41cad` … `b907d85` (`ba27031`, `b907d85` hoàn thiện C1–C6); `client-flutter/releases/555Rental-Khach-v1.0.0.apk` (58 012 863 B, SHA-256 `C7BCA9DA…C5079`); đăng nhập được trên emulator ngày 18/12/2026 |
| 4 | Dữ liệu thật ≥ 20 bản ghi có dấu tiếng Việt | Nguyễn Việt Quang | Xong | Đếm qua API thật ngày 18/12/2026 (12h43): **1 008 dòng** trên 10 bảng (48 người dùng, 3 khu trọ, 60 phòng, 3 biểu giá, 45 hợp đồng, 318 chỉ số, 270 hóa đơn, 236 thanh toán, 15 sự cố, 10 lịch xem); `docs/minh-chung-a15/api-data-counts.txt` |
| 5 | Làm việc chung trên Git: nhánh theo tính năng, Pull Request, gỡ xung đột thật, bảo vệ nhánh `main` | Nguyễn Việt Quang (tích hợp) | Xong | 8 PR đã merge vào `main`: #1 `docs/a15-sprint-review`, #2 `docs/a15-readme`, #3 `docs/a15-kich-ban-vinh`, #4 `docs/a15-kich-ban-thanh`, #5 `docs/c-bo-mat-khau-keystore-client`, #6 `docs/dong-bo-bao-cao-18-12`, #7 `docs/c-loc-san-tai-lieu-18-12`, #8 `docs/a15-minh-chung-bao-cao`. Xung đột thật ở dòng 9–10 của `docs/KichBanDemo.md` (nhánh Vinh merge trước ở PR #3, nhánh Thành `git pull --no-rebase origin main` sinh xung đột), đã gộp cả hai phía ở commit merge `134b0e9` và merge qua PR #4 (`8c7a7a2`); minh chứng `docs/minh-chung-a15/xung-dot-01-dau-xung-dot.txt`, `xung-dot-02-da-go.txt`, `xung-dot-03-lich-su-sau-khi-go.txt`. Branch protection cho `main` đã bật: `docs/minh-chung-a15/branch-protection.json`. Lịch sử Git có nhánh merge: `git-history-graph.png`, `git-history.txt` (chụp 12h58 sau PR #4, trước PR #5–#8); lịch sử đầy đủ sau PR #8: 112 commit, 8 PR đã merge. Báo cáo A15: `docs/bao-cao/BaoCao_LabA15-Nhom555.pdf` / `.docx` |

> Quy ước: "Xong" chỉ được ghi khi mã đã **merge vào nhánh `main`** và chạy được
> trên máy của ít nhất một thành viên khác. Chạy được trên máy người viết không tính.

## 2. Demo đã trình bày

| Thứ tự | Tính năng | Chạy trên | Ai bấm | Kết quả |
|---|---|---|---|---|
| 1 | Đăng nhập chủ trọ → Tổng quan 60 phòng / 45 đã thuê / 9 trống / 6 đang sửa; 8 sự cố mới / 4 đang xử lý | App Admin (Android) | Nguyễn Việt Quang | Đạt — ảnh `docs/minh-chung-a15/a15-release-admin-dashboard.png` |
| 2 | Đăng nhập người thuê → Trang chủ "Nguyễn An", 2 việc cần xử lý, hóa đơn 10/2026 quá hạn 38 ngày còn nợ 1 904 800 đ, hợp đồng phòng 101 còn 13 ngày | App Client (Flutter) | Nguyễn Phạm Chí Thành | Đạt — ảnh `docs/minh-chung-a15/a15-release-client-home.png` |
| 3 | Liên thông Admin → Client: tạo phòng P999 trên App Admin, mở App Client tải lại thấy đúng phòng vừa tạo | App Admin + App Client | Trần Phước Vinh | Đạt — `docs/minh-chung/admin-demo.mp4` cảnh 13–14; `docs/minh-chung/client-12-lien-thong.png` |

**Backend đang chạy tại:** `https://rental-nhom555-api.onrender.com`
**Lần gọi API thành công gần nhất lúc:** 12h43 ngày 18/12/2026 (`GET /health` → `{"ok":true,"db":"ok"}`; đăng nhập `chutro@555rental.vn` và 10 endpoint quản trị trả 200).

## 3. Số liệu sprint

| Chỉ số | Giá trị |
|---|---|
| Số commit của cả nhóm trong sprint (12/12 – 18/12/2026, trên `main`) | **36 commit**: 27 commit tác giả (13 commit có sẵn trong sprint + 14 commit A15 tác giả thuộc PR #1–#4 và #5–#8) + 9 commit merge (8 commit merge PR của GitHub + 1 merge gỡ xung đột `134b0e9`) |
| Số commit của từng người (toàn repo, chuẩn hoá theo email, không tính merge) | Nguyễn Việt Quang: **40** (29 trước A15 + 11 A15)  /  Trần Phước Vinh: **31**  /  Nguyễn Phạm Chí Thành: **32** (29 trước A15 + 3 trong PR #5–#7) — tổng 103. Nếu tính cả 9 commit merge (đều do tài khoản Quang / `nvquangggit-sys` tạo): Quang 49 / Vinh 31 / ChiThanh 32 — tổng 112 |
| Số Pull Request đã merge | **8 PR A15**: #1 `docs/a15-sprint-review`, #2 `docs/a15-readme`, #3 `docs/a15-kich-ban-vinh`, #4 `docs/a15-kich-ban-thanh` (gỡ xung đột thật ở `134b0e9`), #5 `docs/c-bo-mat-khau-keystore-client`, #6 `docs/dong-bo-bao-cao-18-12`, #7 `docs/c-loc-san-tai-lieu-18-12` (3 PR #5–#7 phía App Client), #8 `docs/a15-minh-chung-bao-cao` (báo cáo A15) |
| Số issue đang mở | 0 |
| Số màn hình đã xong / tổng số dự kiến | 30 / 30 (12 màn App Admin + 18 màn App Client) |
| Số endpoint API đã xong / tổng số dự kiến | 48 / 48 route nghiệp vụ (chưa kể `/health`) |

> Ghi chú: số liệu commit lấy từ `git log --no-merges` và `git shortlog -sne --no-merges --all` ngày 18/12/2026 sau khi merge PR #8 (103 commit tác giả + 9 commit merge = 112 commit trên `origin/main`). Trước A15 (commit `98d85bb`): 89 commit tác giả — Quang 29, Vinh 31, ChiThanh 29. PR #1–#4 và #8 do tài khoản Quang thực hiện (11 commit); PR #5–#7 do tài khoản Nguyễn Phạm Chí Thành thực hiện ngày 18/12/2026 (3 commit). Các tài khoản từng dùng tên khác nhau nhưng cùng email đã được gộp: `Quang` + `nvquangggit-sys`; `Vinh` + `tranphuocvinh205-bit`; `ChiThanh` + `nguyenphamchithanh2005-pixel` + `Nguyen Pham Chi Thanh`. Bảng phân công chi tiết ở `docs/PhanCong.md`; minh chứng lịch sử ở `docs/minh-chung-a15/git-history.txt` và `git-history-graph.png` (chụp 12h58 sau PR #4, trước PR #5–#8).

## 4. Việc chưa xong và lý do

| Việc | Lý do thật (không viết "không đủ thời gian") | Hướng xử lý | Hạn mới |
|---|---|---|---|
| Video tổng hợp 5–8 phút ghép chung Admin + Client | Nhóm chưa có công cụ dựng video dùng chung; đã có 2 video riêng `admin-demo.mp4` (2:25) và `client-demo.mp4` (5:41) quay bằng adb/ffmpeg, thuyết minh TTS | Nộp 2 video riêng kèm báo cáo; nếu còn thời gian thì ghép bằng ffmpeg trước khi nộp | 20/12/2026 |
| Tập trọn vẹn kịch bản demo 12 phút 2 lần, bấm đồng hồ | Buổi họp review 18/12 mới chốt kịch bản; lịch tập thống nhất 20–21/12/2026 | Tập theo 2 lượt đã ghi trong `docs/KichBanDemo.md`; ghi lại thời lượng bấm giờ thật và sửa các đoạn vượt | 21/12/2026 |
| Slide bảo vệ 12 phút | Chưa chốt nội dung slide tại thời điểm họp review; nhóm đang hoàn thiện | Chốt slide theo dàn bài 12 phút trong `docs/KichBanDemo.md` | 20/12/2026 |
| Kiểm thử trên điện thoại Android thật | Nhóm chỉ có laptop, không có thiết bị Android thật | Ghi rõ dùng emulator Pixel 6 – Android 14 (API 34); nhờ bạn cùng lớp cài thử nếu có | Trước bảo vệ |
| Kiểm thử mạng 4G dự phòng khi demo | Nhóm chưa có SIM 4G trên máy demo | Thử phát 4G từ điện thoại thành viên trước giờ bảo vệ | 20/12/2026 |
| App Client trên web/desktop | `MultipartFile.fromPath` không chạy trên web; đề chỉ yêu cầu Android | Giữ phạm vi Android, ghi vào hạn chế và hướng phát triển | Không nằm trong phạm vi nộp |

## 5. Vướng mắc cần giảng viên hoặc nhóm khác hỗ trợ

1. Nhờ giảng viên xác nhận dữ liệu mẫu nạp bằng `backend/seed.sql` (1 008 dòng, có dấu tiếng Việt) có được tính là "dữ liệu thật ≥ 20 bản ghi" hay bắt buộc nhập tay trên Supabase.
2. Nhờ hướng dẫn phương án dự phòng khi Render Free ngủ 15 phút và mạng phòng học chậm trong lúc bảo vệ (nhóm có được dùng bản chạy local không).

## 6. Cam kết cho sprint tới

| # | Việc | Người làm | Hạn | Tiêu chí coi là xong |
|---|---|---|---|---|
| 1 | Tập trọn vẹn kịch bản demo 12 phút 2 lần, bấm đồng hồ | Cả nhóm | 20/12/2026 | Tổng thời lượng ≤ 12:00; đi đủ mạch Admin tạo bản ghi → Client thấy → nghiệp vụ chính; mỗi thành viên nói ít nhất 1 lượt |
| 2 | Kiểm tra lại bài chuẩn bị trước khi vào phòng | Nguyễn Việt Quang | 21/12/2026 | Gọi `/health` trước 5 phút; API trả `db:ok`; đăng nhập sẵn cả 2 tài khoản |
| 3 | Cài/kiểm tra lại bản release lên 2 máy demo | Trần Phước Vinh, Nguyễn Phạm Chí Thành | 20/12/2026 | `dumpsys package` hiện `versionName=1.0.0`, `versionCode=1`; mở được màn đăng nhập khi không bật Android Studio (bản 18/12 đã cài và đăng nhập thật; kiểm tra lại trước giờ bảo vệ) |
| 4 | Rà 18 mục checklist, kiểm tra ảnh chụp dự phòng | Cả nhóm | 21/12/2026 | `docs/checklist-18-muc.md` tick đủ 18/18; có ảnh dự phòng cho mọi bước demo |
| 5 | Chốt slide và nộp tài liệu | Nguyễn Việt Quang | 21/12/2026 | Slide mở sẵn cùng repo, Supabase, báo cáo PDF; có link dự phòng |

## 7. Rút kinh nghiệm (mỗi người một câu)

| Thành viên | Việc nên tiếp tục làm | Việc nên dừng lại |
|---|---|---|
| Nguyễn Việt Quang | Dùng nhánh + Pull Request cho mọi thay đổi; kiểm tra dữ liệu thật bằng API trước buổi họp | Gom nhiều thay đổi vào một commit và đẩy thẳng lên `main` |
| Trần Phước Vinh | Giữ bộ khóa demo + APK release trong repo để cài lại trên máy khác | Cài đè nhiều bản APK khác khóa lên cùng một máy demo |
| Nguyễn Phạm Chí Thành | Chụp ảnh minh chứng ngay khi màn hình chạy được | Sửa nhiều màn hình trong một commit lớn khó rà soát |

---

**Thư ký:** Nguyễn Việt Quang  **Nhóm trưởng ký:** Nguyễn Việt Quang

*Nộp kèm báo cáo đồ án. Mỗi sprint một biên bản, đặt trong thư mục `docs/` của repo.*
