# Phân công nhóm 555 và số commit thực tế trên Git

> **Ghi ch? m?c A15 (18/12/2026):** T?i li?u n?y ph?n ?nh m?c A15; s? li?u ???c gi? nguy?n l?m l?ch s?. Tr?ng th?i sau ??t c?i ti?n xem [`bao-cao-cai-tien-toan-dien.md`](bao-cao-cai-tien-toan-dien.md) v? slide b?o v? [`slide-bao-ve-555Rental.pptx`](slide-bao-ve-555Rental.pptx) / [`.pdf`](slide-bao-ve-555Rental.pdf).
> Chốt số liệu ngày **18/12/2026** từ lịch sử Git thật của repo
> `nvquangggit-sys/INT4211-Nhom555-555Rental` (nhánh `main`, sau khi merge đủ PR #1–#8;
> trước A15 là commit `98d85bb` với 89 commit tác giả).
> Mục tiêu tối thiểu của môn: **≥ 15 commit có ý nghĩa cho mỗi thành viên**.
> Cách đếm: **commit tác giả (không tính commit merge)** — `git log --no-merges` /
> `git shortlog -sne --no-merges origin/main`. Commit merge được báo cáo riêng ở cột cuối.

## 1. Bảng phân công và đóng góp

| Thành viên | MSSV | Vai trò | Phạm vi phụ trách | Commit trước A15 | Commit A15 (PR #1–#4, #8) | Commit A15 khác (PR #5–#7) | Tổng commit tác giả | Commit merge | Tổng nếu tính cả merge |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| Nguyễn Việt Quang | 231A290134 | Thành viên A — nhóm trưởng, thư ký; backend + CSDL + triển khai; tích hợp A15 | `backend/`, `README.md`, `docs/`, quy trình Git | 29 | 11 | 0 | **40** | 9 | **49** |
| Trần Phước Vinh | 231A290104 | Thành viên B — App Admin (Android native, Java + XML) | `admin-android/`, báo cáo mục 2 / 5 / 7 Admin | 31 | 0 | 0 | **31** | 0 | **31** |
| Nguyễn Phạm Chí Thành | 231A010308 | Thành viên C — App Client (Flutter, Dart) + route API phía khách | `client-flutter/`, `backend/src/routes/khach.js`, báo cáo mục 1 / 5 / 7 Client | 29 | 0 | 3 | **32** | 0 | **32** |
| **Tổng** | | | | **89** | **11** | **3** | **103** | **9** | **112** |

### 1.1. Phân công chi tiết theo vai trò

| Thành viên | Vai trò chính | Công việc cụ thể | Sản phẩm / minh chứng |
|---|---|---|---|
| Nguyễn Việt Quang (A) | Nhóm trưởng, thư ký, tích hợp Git; backend + CSDL + triển khai | Thiết kế CSDL PostgreSQL (`schema.sql`, `seed.sql`; ràng buộc `UNIQUE`/`CHECK`, transaction); xây dựng backend Node.js/Express: 48 route nghiệp vụ + `/health`, xác thực JWT + bcrypt, phân quyền `CHU_TRO`/`QUAN_LY`/`NGUOI_THUE`, chuẩn hoá lỗi 400/401/403/404/409; nghiệp vụ ghi chỉ số điện nước (chặn chỉ số nghịch, cảnh báo tăng vọt > 150%), phát hành hóa đơn hàng loạt, thanh toán, sự cố, lịch xem phòng (chỉ chủ trọ), báo cáo doanh thu/công nợ; triển khai Render (`rental-nhom555-api.onrender.com`) + Supabase; viết `backend/api.md` (19 mục), Postman collection, README; 88 ca kiểm thử backend (9 nhóm) + 18 ca smoke trên PostgreSQL thật; theo dõi PR, gỡ xung đột thật `134b0e9`, bật branch protection cho `main` | `backend/`, `README.md`, `backend/api.md`; báo cáo mục 3, 4, 6, 8–9 phần A; báo cáo Lab A15 (`docs/bao-cao/BaoCao_LabA15-Nhom555.*`); `docs/BienBanSprint.md`, `docs/KichBanDemo.md`, `docs/checklist-18-muc.md`; `docs/minh-chung-a15/` |
| Trần Phước Vinh (B) | App Admin (Android native, Java + XML) | 12 màn hình (đăng nhập, tổng quan, khu trọ, phòng, hợp đồng, ghi chỉ số, hóa đơn, chi tiết hóa đơn, thanh toán, sự cố, lịch xem phòng, báo cáo) trên 10 Fragment + 2 Activity, 8 danh sách RecyclerView, 2 biểu đồ (cột doanh thu, tròn lấp đầy); Retrofit 2 + Gson, interceptor token, timeout 90 giây, tự đăng xuất khi 401; phân quyền `CHU_TRO`/`QUAN_LY`; dialog ghi chỉ số có prefill chỉ số đầu, báo lỗi 400 đúng ô nhập, cảnh báo tăng vọt; xoay màn hình không mất dữ liệu (`configChanges`, `onSaveInstanceState`, `layout-land` cho dialog ghi chỉ số); build và ký APK release (6.068.453 bytes, chữ ký v2), xử lý sự cố lộ khóa ký (purge lịch sử, thu hồi khóa cũ, tạo khóa mới, ký lại); 26 ca kiểm thử App Admin | `admin-android/`, `admin-android/releases/555Rental-Admin-v1.0.0.apk`; 17 ảnh `docs/minh-chung/` + `admin-demo.mp4` (2:25, 14 cảnh, TTS tiếng Việt); báo cáo mục 2, 5, 7 (Admin), 8–9 phần B; `docs/bao-cao-muc-8-9-phan-cong-tu-danh-gia.md`, hướng dẫn build APK, kịch bản video, Q&A |
| Nguyễn Phạm Chí Thành (C) | App Client (Flutter, Dart) + route API phía khách | 18 màn hình (đăng nhập, đăng ký, khung 5 tab + Drawer, trang chủ, tìm phòng, chi tiết phòng, đặt lịch, lịch xem của tôi, hợp đồng, hóa đơn, chi tiết hóa đơn, thanh toán, lịch sử thanh toán, sự cố, báo sự cố, nhắc hạn, tài khoản, địa chỉ API); `ApiService` UTF-8, timeout 90 giây, `401` → đăng nhập, 8 model; tìm phòng lọc khu vực/giá/diện tích (`ListView.builder`, 3 trạng thái); đặt/hủy lịch xem kèm Hoàn tác; hợp đồng cảnh báo ≤ 30 ngày; gửi xác nhận thanh toán kèm ảnh biên lai (cờ `_dangGui` + backend 409); sự cố + timeline; nhắc hạn; viết `backend/src/routes/khach.js` (13 endpoint: phòng, lịch xem, hợp đồng, hóa đơn, thanh toán multipart, sự cố, nhắc hạn; mã lỗi 400/401/403/404/409); `flutter analyze` sạch, 21 test tự động, 10 ca kiểm thử Client; build và ký APK release (55,3 MB) | `client-flutter/`, `backend/src/routes/khach.js`, `client-flutter/releases/555Rental-Khach-v1.0.0.apk`; 14 ảnh `docs/minh-chung/client-*` + `client-demo.mp4` (5:41, 1080×1920, 30 fps, TTS tiếng Việt); báo cáo mục 1, 5, 7 (Client), 8–9 phần C; `client-flutter/README.md`, hướng dẫn build APK Client, kịch bản video, Q&A |

- Cả ba thành viên đều vượt mốc **≥ 15 commit** từ trước A15 (29 / 31 / 29 commit);
  sau A15 là **40 / 31 / 32** commit tác giả.
- 11 commit tác giả của A15 (PR #1–#4, #8) và 3 commit trong PR #5–#7 (phía App Client,
  lúc 14:25–16:10 ngày 18/12/2026) nâng tổng commit tác giả sau A15 lên **103**.
- Danh sách 8 Pull Request đã merge vào `main`:

| PR | Nhánh | Commit tác giả | Commit merge | Nội dung chính |
|---|---|---|---|---|
| #1 | `docs/a15-sprint-review` | 3 (`19f32d7`, `624aa75`, `d6b7b88`) | `2df6e97` | Biên bản sprint, phân công, kịch bản demo, minh chứng API + cài release |
| #2 | `docs/a15-readme` | 1 (`6a22fca`) | `a053e89` | Mục Lab A15 trong `README.md` |
| #3 | `docs/a15-kich-ban-vinh` | 1 (`7c0ee4a`) | `5060d75` | Điểm nhấn kỹ thuật phía App Admin ở dòng 9–10 `docs/KichBanDemo.md` |
| #4 | `docs/a15-kich-ban-thanh` | 2 (`ca4f4b6`, `9f1ff37`) | `134b0e9` (gỡ xung đột, 2 nhánh cha) + `8c7a7a2` (merge PR #4) | Điểm nhấn phía App Client; xung đột thật và gộp cả hai phía; minh chứng `xung-dot-*.txt` |
| #5 | `docs/c-bo-mat-khau-keystore-client` | 1 (`43af462`, tác giả `Nguyen Pham Chi Thanh`) | `994cf73` | Bỏ mật khẩu demo khóa ký, xác nhận keystore Client ngoài lịch sử |
| #6 | `docs/dong-bo-bao-cao-18-12` | 1 (`b50cae3`, tác giả `ChiThanh`) | `0f6521f` | Đồng bộ báo cáo 18/12 (97 commit, 17 ảnh Admin, TC-A18/A23), regenerate PDF/DOCX |
| #7 | `docs/c-loc-san-tai-lieu-18-12` | 1 (`b1f57b6`, tác giả `ChiThanh`) | `b9b9056` | Lọc sạn tài liệu Client, sửa comment định dạng, regenerate báo cáo 18/12 |
| #8 | `docs/a15-minh-chung-bao-cao` | 4 (`docs:`) | merge PR #8 | Chốt biên bản/phân công/kịch bản; minh chứng lịch sử Git + bảo vệ nhánh; báo cáo A15; README + chỉ mục báo cáo |

- Tổng commit merge là **9**: 8 commit merge của GitHub cho PR #1–#8 và 1 commit merge
  `134b0e9` gỡ xung đột trên nhánh `docs/a15-kich-ban-thanh` (2 nhánh cha
  `ca4f4b6` + `5060d75`).
- 11 commit A15 của Quang (PR #1–#4, #8) do tài khoản `Quang <nvquang.ggit@gmail.com>`
  thực hiện trên máy nhóm (không mạo danh tài khoản đồng đội); nội dung PR #3 và PR #4
  lấy ý kiến hai phía App Admin và App Client. 3 commit ngày 14:25–16:10 (PR #5–#7) do
  tài khoản của Nguyễn Phạm Chí Thành thực hiện (`ChiThanh` / `Nguyen Pham Chi Thanh`).
- Tài khoản Git dùng chung email được gộp khi đếm:

| Tên trong `git shortlog` | Email | Quy về |
|---|---|---|
| `Quang` (38) + `nvquangggit-sys` (2) | `nvquang.ggit@gmail.com` | Nguyễn Việt Quang — 40 (không tính merge) |
| `Vinh` (30) + `tranphuocvinh205-bit` (1) | `tranphuocvinh205@gmail.com` | Trần Phước Vinh — 31 |
| `ChiThanh` (29) + `nguyenphamchithanh2005-pixel` (2) + `Nguyen Pham Chi Thanh` (1) | `nguyenphamchithanh2005@gmail.com` | Nguyễn Phạm Chí Thành — 32 |

## 2. Lệnh kiểm chứng (chạy trong thư mục repo)

```bash
# Đếm theo tên + email (bỏ commit merge để quy công tác giả)
git shortlog -sne --no-merges --all

# Đếm theo email (gộp các alias tên khác nhau)
git log --no-merges --pretty="%ae" origin/main | sort | uniq -c | sort -rn

# Tổng commit tác giả / tổng commit (kể cả merge) / danh sách merge
git rev-list --no-merges --count origin/main
git rev-list --count origin/main
git log --merges --oneline --decorate

# Xem lịch sử có nhánh merge
git log --oneline --graph --all --decorate -40
```

Kết quả `git log --no-merges --pretty="%an <%ae>" origin/main | sort | uniq -c | sort -rn`
sau A15 (103 commit tác giả):

```text
    38  Quang <nvquang.ggit@gmail.com>
    30  Vinh <tranphuocvinh205@gmail.com>
    29  ChiThanh <nguyenphamchithanh2005@gmail.com>
     2  nguyenphamchithanh2005-pixel <nguyenphamchithanh2005@gmail.com>
     2  nvquangggit-sys <nvquang.ggit@gmail.com>
     1  Nguyen Pham Chi Thanh <nguyenphamchithanh2005@gmail.com>
     1  tranphuocvinh205-bit <tranphuocvinh205@gmail.com>
```

Sau khi PR #8 được merge: `git rev-list --no-merges --count origin/main` → **103**,
`git rev-list --count origin/main` → **112** (103 commit tác giả + 9 commit merge).
Lịch sử đầy đủ lúc chốt A15 ở `docs/minh-chung-a15/git-history.txt` và ảnh
`docs/minh-chung-a15/git-history-graph.png` (chụp lúc 12h58 ngày 18/12/2026, sau PR #4,
trước các PR #5–#8: khi đó 101 commit, 4 nhánh đã merge — giữ nguyên mốc thật).

## 3. Phân công công việc A15

| Việc A15 | Người thực hiện | Sản phẩm / minh chứng |
|---|---|---|
| Soạn biên bản sprint review | Nguyễn Việt Quang (thư ký) | `docs/BienBanSprint.md` |
| Điền kịch bản demo 12 phút | Cả nhóm thống nhất; Nguyễn Việt Quang ghi lại | `docs/KichBanDemo.md` |
| Bật branch protection cho `main` | Nguyễn Việt Quang (nhóm trưởng) | `docs/minh-chung-a15/branch-protection.json` |
| Tạo nhánh, Pull Request, xử lý xung đột thật | Nguyễn Việt Quang thao tác; nội dung Admin: Vinh/Quang, Client: Thành | PR #1–#8; `docs/minh-chung-a15/xung-dot-*.txt`; `git-history-graph.png`, `git-history.txt` |
| Kiểm tra dữ liệu thật ≥ 20 bản ghi | Nguyễn Việt Quang | `docs/minh-chung-a15/api-data-counts.txt` (1 008 dòng / 10 bảng) |
| Cài bản release lên máy demo | Trần Phước Vinh (Admin), Nguyễn Phạm Chí Thành (Client); Quang kiểm tra bằng adb | `docs/minh-chung-a15/release-install.txt` + 6 ảnh `a15-release-*.png`, `a15-device2-*.png` |
| Viết báo cáo Lab A15 (DOCX + PDF) | Nguyễn Việt Quang | `docs/bao-cao/BaoCao_LabA15-Nhom555.docx`, `.pdf` |
| Cập nhật README và chỉ mục báo cáo | Nguyễn Việt Quang | `README.md`, `docs/bao-cao/README.md` |
| PR #5–#7: bảo mật khóa ký Client, đồng bộ báo cáo 18/12, lọc sạn tài liệu Client | Nguyễn Phạm Chí Thành | 3 commit `43af462`, `b50cae3`, `b1f57b6` |
| Tập demo và bấm giờ 2 lượt | Cả nhóm | Kế hoạch 20–21/12/2026 (chưa thực hiện tại 18/12; ghi trong `docs/BienBanSprint.md` mục 4 & 6, `docs/KichBanDemo.md`) |
| Chốt slide bảo vệ | Cả nhóm | Kế hoạch trước 20/12/2026 (chưa xong tại 18/12) |

## 4. Việc còn lại trước khi nộp

- [x] Mỗi thành viên ≥ 15 commit (thực tế sau A15: 40 / 31 / 32 commit tác giả; trước A15: 29 / 31 / 29)
- [x] Có bảng phân công kèm số commit từng người (tệp này)
- [x] Bật branch protection cho `main` (`docs/minh-chung-a15/branch-protection.json`)
- [x] Có xung đột thật được gỡ và minh chứng lịch sử Git có ≥ 2 nhánh đã merge (`xung-dot-*.txt`, `git-history-graph.png`)
- [x] Có báo cáo Lab A15 bản DOCX + PDF (`docs/bao-cao/BaoCao_LabA15-Nhom555.*`)
- [x] Rà đủ 18 mục trong `docs/checklist-18-muc.md`
- [ ] Tập trọn vẹn kịch bản demo 12 phút 2 lần, bấm đồng hồ (kế hoạch 20–21/12/2026)
- [ ] Chốt slide bảo vệ theo dàn bài 12 phút (trước 20/12/2026)
- [ ] Thử phát 4G dự phòng trước buổi bảo vệ
