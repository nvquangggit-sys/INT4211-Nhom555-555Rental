# Minh chứng Lab A15 — Sprint review & làm việc chung trên Git

Thư mục này chứa bằng chứng thật cho bài A15 của **Nhóm 555 — INT4211 — Đề 12**
(555Rental — Hệ thống quản lý nhà trọ – phòng cho thuê), chốt ngày **18/12/2026**.

| Tệp | Nội dung | Cách kiểm chứng |
|---|---|---|
| `api-data-counts.txt` | Đếm dữ liệu thật qua API production: **1 008 dòng** / 10 bảng (48 người dùng, 3 khu trọ, 60 phòng, 3 biểu giá, 45 hợp đồng, 318 chỉ số, 270 hóa đơn, 236 thanh toán, 15 sự cố, 10 lịch xem), dữ liệu có dấu tiếng Việt | Gọi lại `/health`, `/auth/dang-nhap`, các endpoint quản trị |
| `release-install.txt` | Cài 2 APK release lên 2 emulator thật bằng adb: Pixel 6 (Admin) + Pixel Tablet (Client); `dumpsys package` hiện `versionName=1.0.0`, `versionCode=1`, chữ ký v2; SHA-256 2 APK (Admin ký lại bằng khóa mới ngày 18/12/2026, phải gỡ bản khóa cũ trước khi cài) | `adb -s <id> shell dumpsys package <pkg>` |
| `a15-release-admin-login.png` | Màn đăng nhập app Admin bản release trên Pixel 6 | Ảnh chụp 18/12/2026 |
| `a15-release-admin-dashboard.png` | App Admin sau khi đăng nhập `chutro@555rental.vn`: Tổng quan 60 phòng / 45 đã thuê / 9 trống / 6 đang sửa; 8 sự cố mới / 4 đang xử lý | Ảnh chụp 18/12/2026 |
| `a15-release-client-login.png` | Màn đăng nhập app Client bản release trên Pixel 6 | Ảnh chụp 18/12/2026 |
| `a15-release-client-home.png` | App Client sau khi đăng nhập `nguoithue01@555rental.vn`: Trang chủ "Nguyễn An", 2 việc cần xử lý, hóa đơn 10/2026 quá hạn 38 ngày còn nợ 1 904 800 đ | Ảnh chụp 18/12/2026 |
| `a15-device2-client-login.png` | Màn đăng nhập app Client bản release trên emulator Pixel Tablet (máy thứ 2) | Ảnh chụp 18/12/2026 |
| `a15-device2-client-home.png` | App Client trên Pixel Tablet sau khi đăng nhập, thấy cùng dữ liệu thật từ backend | Ảnh chụp 18/12/2026 |
| `git-history.txt` | Kết quả thật của `git log --oneline --graph --all --decorate -30`, tổng commit `origin/main`, danh sách commit merge và `git shortlog -sne --no-merges --all` (chụp 18/12/2026 sau PR #4: 101 commit) | Chạy lại các lệnh ghi trong tệp |
| `git-history-graph.png` | Ảnh chụp lịch sử Git (render từ output terminal thật, không sửa nội dung) có **4 nhánh đã merge** qua PR #1–#4 và nhánh xung đột `134b0e9`; yêu cầu A15 là ≥ 2 nhánh đã merge | Mở ảnh; đối chiếu `git log --oneline --graph --all --decorate` |
| `branch-protection.json` | Phản hồi GET thật từ GitHub API cho `branches/main/protection`: bắt buộc PR + 1 phê duyệt, `dismiss_stale_reviews: true`, `required_conversation_resolution.enabled: true`, `allow_force_pushes.enabled: false`, `allow_deletions.enabled: false`, `enforce_admins.enabled: false` | `gh api repos/nvquangggit-sys/INT4211-Nhom555-555Rental/branches/main/protection` |
| `xung-dot-01-dau-xung-dot.txt` | Minh chứng **đầu xung đột thật** lúc 12:55:35 ngày 18/12/2026: `git pull --no-rebase origin main` trên nhánh `docs/a15-kich-ban-thanh` → `CONFLICT (content)` ở `docs/KichBanDemo.md`, kèm nguyên văn 5 dòng marker `<<<<<<<` / `=======` / `>>>>>>>` và `git status UU` | Đối chiếu PR #3, PR #4 và `git log` |
| `xung-dot-02-da-go.txt` | Minh chứng **đã gỡ xung đột** lúc 12:56:47: gộp cả hai phía Admin + Client ở dòng 9–10, `git diff --check` rỗng, không còn marker | Đọc tệp; kiểm tra dòng 9–10 trong `docs/KichBanDemo.md` |
| `xung-dot-03-lich-su-sau-khi-go.txt` | Minh chứng **sau khi commit merge** `134b0e9`: 2 nhánh cha `ca4f4b6` + `5060d75`, lịch sử graph sau khi gỡ, dòng 9–10 đã gộp đủ hai phía | `git show --stat 134b0e9`, `git rev-list --parents -n 1 134b0e9` |

## Tài liệu A15

- `../BienBanSprint.md` — biên bản sprint review (mẫu bảng 23, số liệu thật 18/12/2026)
- `../KichBanDemo.md` — kịch bản demo 12 phút đã điền đầy đủ (mẫu bảng 30)
- `../PhanCong.md` — bảng phân công kèm số commit thật từng người (sau A15: 40 / 31 / 32 commit tác giả = 103, cộng 9 commit merge = 112 commit trên `origin/main`)
- `../bao-cao/BaoCao_LabA15-Nhom555.docx` / `.pdf` — báo cáo Lab A15 của Nhóm 555
- `../bao-cao/README.md` — chỉ mục các báo cáo trong `docs/bao-cao/`

## Ghi chú trung thực

- Thiết bị demo là **emulator** (Pixel 6 và Pixel Tablet, Android 14 – API 34) chạy trên laptop;
  nhóm không có điện thoại thật.
- App Admin trong repo đã được ký lại bằng **khóa mới** ngày 18/12/2026 sau khi khóa cũ bị lộ;
  emulator đang cài bản cũ phải `adb uninstall com.nhom555.rentaladmin` rồi cài lại.
  Ảnh `a15-release-admin-*.png` được chụp lại từ bản APK mới này.
- Ảnh chụp bằng `adb shell screencap` ngày 18/12/2026; không chỉnh sửa nội dung ảnh.
- `git-history-graph.png` và `git-history.txt` được chụp lúc **12h58 ngày 18/12/2026, sau khi
  merge PR #4 và trước các PR #5–#8** (giữ nguyên mốc thật, không chỉnh sửa lại). Vì vậy ảnh
  hiển thị 101 commit và 4 nhánh đã merge; trạng thái cuối trên `origin/main` sau PR #8 (và sau
  3 commit của đồng đội trong PR #5–#7) là **112 commit** (103 commit tác giả + 9 commit merge)
  và **8 PR đã merge** (#1–#8).
- Branch protection đang bật cho `main`; `enforce_admins: false` được đặt có chủ đích để
  nhóm trưởng (tài khoản admin duy nhất thao tác thật) merge được PR cuối bằng quyền admin.
- Số liệu lấy từ API production và lịch sử Git thật, không nhập tay theo trí nhớ.
- Các việc chưa làm tại 18/12/2026 (tập demo 2 lượt, chốt slide, thử 4G) được ghi rõ là
  **chưa xong** trong `docs/BienBanSprint.md`, `docs/KichBanDemo.md` và `docs/PhanCong.md`.
