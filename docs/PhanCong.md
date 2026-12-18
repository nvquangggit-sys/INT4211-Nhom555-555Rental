# Phân công nhóm 555 và số commit thực tế trên Git

> Chốt số liệu ngày **18/12/2026** từ lịch sử Git thật của repo
> `nvquangggit-sys/INT4211-Nhom555-555Rental` (nhánh `main`, sau khi merge đủ PR #1–#8;
> trước A15 là commit `98d85bb` với 89 commit tác giả).
> Mục tiêu tối thiểu của môn: **≥ 15 commit có ý nghĩa cho mỗi thành viên**.
> Cách đếm: **commit tác giả (không tính commit merge)** — `git log --no-merges` /
> `git shortlog -sne --no-merges origin/main`. Commit merge được báo cáo riêng ở cột cuối.

## 1. Bảng phân công và đóng góp

| Thành viên | MSSV | Vai trò | Phạm vi phụ trách | Commit trước A15 | Commit A15 (PR #1–#4, #8) | Commit A15 khác (PR #5–#7) | Tổng commit tác giả | Commit merge | Tổng nếu tính cả merge |
|---|---|---|---:|---:|---:|---:|---:|---:|---:|
| Nguyễn Việt Quang | 231A290134 | Thành viên A — Backend + CSDL + triển khai; tích hợp A15 | `backend/`, `docs/`, `README.md`, quy trình Git | 29 | 11 | 0 | **40** | 9 | **49** |
| Trần Phước Vinh | 231A290104 | Thành viên B — App Admin (Android, Java + XML) | `admin-android/`, báo cáo mục 2 / 5 / 7 Admin | 31 | 0 | 0 | **31** | 0 | **31** |
| Nguyễn Phạm Chí Thành | 231A010308 | Thành viên C — App Client (Flutter, Dart) | `client-flutter/`, báo cáo mục 1 / 5 / 7 Client | 29 | 0 | 3 | **32** | 0 | **32** |
| **Tổng** | | | | **89** | **11** | **3** | **103** | **9** | **112** |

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
| #7 | `docs/c-loc-san-tai-lieu-18-12` | 1 (`b1f57b6`, tác giả `ChiThanh`) | `b9b9056` | Lọc sàn tài liệu Client, sửa comment định dạng, regenerate báo cáo 18/12 |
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
| PR #5–#7: bảo mật khóa ký Client, đồng bộ báo cáo 18/12, lọc sàn tài liệu Client | Nguyễn Phạm Chí Thành | 3 commit `43af462`, `b50cae3`, `b1f57b6` |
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
