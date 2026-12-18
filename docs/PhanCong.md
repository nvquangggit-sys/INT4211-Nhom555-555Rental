# Phân công nhóm 555 và số commit thực tế trên Git

> Chốt số liệu ngày **18/12/2026** từ lịch sử Git thật của repo
> `nvquangggit-sys/INT4211-Nhom555-555Rental` (nhánh `main`, sau khi nhóm trưởng
> App Admin ký lại APK bằng khóa mới và force-push `main` → `98d85bb`, 89 commit).
> Mục tiêu tối thiểu của môn: **≥ 15 commit có ý nghĩa cho mỗi thành viên**.
> Cách đếm: **commit tác giả (không tính commit merge của GitHub)** — `git log --no-merges`.
> Trước A15, lịch sử `main` không có merge commit nên tổng bằng 89.

## 1. Bảng phân công và đóng góp

| Thành viên | MSSV | Vai trò | Phạm vi phụ trách | Commit trước A15 | Commit A15 (PR #1) | Tổng commit |
|---|---|---|---|---|---|---|
| Nguyễn Việt Quang | 231A290134 | Thành viên A — Backend + CSDL + triển khai; tích hợp A15 | `backend/`, `docs/`, `README.md`, quy trình Git | 29 | 3 | 32 |
| Trần Phước Vinh | 231A290104 | Thành viên B — App Admin (Android, Java + XML) | `admin-android/`, báo cáo mục 2 / 5 / 7 Admin | 31 | 0 | 31 |
| Nguyễn Phạm Chí Thành | 231A010308 | Thành viên C — App Client (Flutter, Dart) | `client-flutter/`, báo cáo mục 1 / 5 / 7 Client | 29 | 0 | 29 |
| **Tổng** | | | | **89** | **3** | **92** |

- Cả ba thành viên đều đã vượt mốc **≥ 15 commit** từ trước A15 (29 / 31 / 29 commit).
- Các commit A15 (biên bản sprint, kịch bản demo, minh chứng Git, README, báo cáo) do
  Nguyễn Việt Quang (nhóm trưởng/thư ký, tài khoản Git `Quang <nvquang.ggit@gmail.com>`)
  thực hiện và merge qua Pull Request; bảng này cập nhật tiếp khi các PR sau của A15 được merge.
- Tài khoản Git dùng chung email được gộp khi đếm:

| Tên trong `git shortlog` | Email | Quy về |
|---|---|---|
| `Quang` (27) + `nvquangggit-sys` (2) | `nvquang.ggit@gmail.com` | Nguyễn Việt Quang — 29 |
| `Vinh` (30) + `tranphuocvinh205-bit` (1) | `tranphuocvinh205@gmail.com` | Trần Phước Vinh — 31 |
| `ChiThanh` (27) + `nguyenphamchithanh2005-pixel` (2) | `nguyenphamchithanh2005@gmail.com` | Nguyễn Phạm Chí Thành — 29 |

## 2. Lệnh kiểm chứng (chạy trong thư mục repo)

```bash
# Đếm theo tên + email (bỏ commit merge để quy công tác giả)
git shortlog -sne --no-merges --all

# Đếm theo email (gộp các alias tên khác nhau)
git log --no-merges --pretty="%ae" origin/main | sort | uniq -c | sort -rn

# Xem lịch sử có nhánh merge
git log --oneline --graph --all --decorate -40
```

Kết quả `git log --no-merges --pretty="%an <%ae>" origin/main | sort | uniq -c` trước A15:

```text
    30  Vinh <tranphuocvinh205@gmail.com>
    27  ChiThanh <nguyenphamchithanh2005@gmail.com>
    27  Quang <nvquang.ggit@gmail.com>
     2  nguyenphamchithanh2005-pixel <nguyenphamchithanh2005@gmail.com>
     2  nvquangggit-sys <nvquang.ggit@gmail.com>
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

- [x] Mỗi thành viên ≥ 15 commit (thực tế 29 / 31 / 29 trước A15)
- [x] Có bảng phân công kèm số commit từng người (tệp này)
- [ ] Tập trọn vẹn kịch bản demo 12 phút 2 lần, bấm đồng hồ
- [ ] Rà đủ 18 mục trong `docs/checklist-18-muc.md`
