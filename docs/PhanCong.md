# Phân công nhóm 555 và số commit thực tế trên Git

> Chốt số liệu ngày **18/12/2026** từ lịch sử Git thật của repo
> `nvquangggit-sys/INT4211-Nhom555-555Rental` (nhánh `main`, `origin/main` tại `994cf73`
> sau khi merge PR #5; snapshot trước commit cập nhật tài liệu này).
> Mục tiêu tối thiểu của môn: **≥ 15 commit có ý nghĩa cho mỗi thành viên**.
> Cách đếm: **commit tác giả (không tính commit merge của GitHub)** — `git log --no-merges`.
> Tổng hiện tại: **97 commit** không tính 6 commit merge (103 nếu tính cả merge).

## 1. Bảng phân công và đóng góp

| Thành viên | MSSV | Vai trò | Phạm vi phụ trách | Tổng commit (không tính merge) | Ghi chú |
|---|---|---|---|---:|---|
| Nguyễn Việt Quang | 231A290134 | Thành viên A — Backend + CSDL + triển khai; tích hợp A15 | `backend/`, `docs/`, `README.md`, quy trình Git | 36 | `Quang` 34 + `nvquangggit-sys` 2 |
| Trần Phước Vinh | 231A290104 | Thành viên B — App Admin (Android, Java + XML) | `admin-android/`, báo cáo mục 2 / 5 / 7 Admin | 31 | `Vinh` 30 + `tranphuocvinh205-bit` 1 |
| Nguyễn Phạm Chí Thành | 231A010308 | Thành viên C — App Client (Flutter, Dart) | `client-flutter/`, báo cáo mục 1 / 5 / 7 Client | 30 | `ChiThanh` 27 + `nguyenphamchithanh2005-pixel` 2 + `Nguyen Pham Chi Thanh` 1 |
| **Tổng** | | | | **97** | 103 nếu tính cả 6 commit merge của các pull request |

- Cả ba thành viên đều vượt mốc **≥ 15 commit** (36 / 31 / 30 commit).
- Các commit A15 và các PR sau (README, xung đột, bảo vệ nhánh, báo cáo, bảo mật khóa ký, phân công) đều đi qua nhánh + Pull Request; số liệu trên là snapshot ngày 18/12/2026 trước commit cập nhật tài liệu này.
- Tài khoản Git dùng chung email được gộp khi đếm:

| Tên trong `git shortlog` | Email | Quy về |
|---|---|---|
| `Quang` (34) + `nvquangggit-sys` (2) | `nvquang.ggit@gmail.com` | Nguyễn Việt Quang — 36 |
| `Vinh` (30) + `tranphuocvinh205-bit` (1) | `tranphuocvinh205@gmail.com` | Trần Phước Vinh — 31 |
| `ChiThanh` (27) + `nguyenphamchithanh2005-pixel` (2) + `Nguyen Pham Chi Thanh` (1) | `nguyenphamchithanh2005@gmail.com` | Nguyễn Phạm Chí Thành — 30 |

## 2. Lệnh kiểm chứng (chạy trong thư mục repo)

```bash
# Đếm theo tên + email (bỏ commit merge để quy công tác giả)
git shortlog -sne --no-merges --all

# Đếm theo email (gộp các alias tên khác nhau)
git log --no-merges --pretty="%ae" origin/main | sort | uniq -c | sort -rn

# Xem lịch sử có nhánh merge
git log --oneline --graph --all --decorate -40
```

Kết quả `git log --no-merges --pretty="%an <%ae>" origin/main | sort | uniq -c` ngày 18/12/2026 (`994cf73`):

```text
    34  Quang <nvquang.ggit@gmail.com>
    30  Vinh <tranphuocvinh205@gmail.com>
    27  ChiThanh <nguyenphamchithanh2005@gmail.com>
     2  nguyenphamchithanh2005-pixel <nguyenphamchithanh2005@gmail.com>
     2  nvquangggit-sys <nvquang.ggit@gmail.com>
     1  Nguyen Pham Chi Thanh <nguyenphamchithanh2005@gmail.com>
     1  tranphuocvinh205-bit <tranphuocvinh205@gmail.com>
```

## 3. Phân công công việc A15

| Việc A15 | Người thực hiện | Sản phẩm / minh chứng |
|---|---|---|
| Soạn biên bản sprint review | Nguyễn Việt Quang (thư ký) | `docs/BienBanSprint.md` |
| Điền kịch bản demo 12 phút | Cả nhóm thống nhất; Nguyễn Việt Quang ghi lại | `docs/KichBanDemo.md` |
| Bật branch protection cho `main` | Nguyễn Việt Quang (nhóm trưởng) | `docs/minh-chung-a15/branch-protection.json` |
| Tạo nhánh, Pull Request, xử lý xung đột | Nguyễn Việt Quang (tích hợp) | `docs/minh-chung-a15/git-history-graph.png`, `xung-dot-*.txt` |
| Kiểm tra dữ liệu thật ≥ 20 bản ghi | Nguyễn Việt Quang | `docs/minh-chung-a15/api-data-counts.txt` (1 008 dòng) |
| Cài bản release lên máy demo | Trần Phước Vinh (Admin), Nguyễn Phạm Chí Thành (Client); Quang kiểm tra bằng adb | `docs/minh-chung-a15/release-install.txt` + ảnh `a15-release-*.png` |
| Tập demo và bấm giờ 2 lần | Cả nhóm | Kế hoạch 20/12/2026 (ghi trong `docs/BienBanSprint.md` mục 6) |

## 4. Việc còn lại trước khi nộp

- [x] Mỗi thành viên ≥ 15 commit (thực tế 36 / 31 / 30; tổng 97 commit không tính merge, snapshot 18/12/2026)
- [x] Có bảng phân công kèm số commit từng người (tệp này)
- [ ] Tập trọn vẹn kịch bản demo 12 phút 2 lần, bấm đồng hồ
- [x] Rà đủ 18 mục trong `docs/checklist-18-muc.md`
