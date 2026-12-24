# Báo cáo đồ án INT4211 – Nhóm 555

> **Mốc A15 (18/12/2026):** số trang và số liệu của các báo cáo dưới đây giữ nguyên làm mốc lịch sử. Trạng thái sau đợt cải tiến (CSDL 14 bảng/23 FK, 67 endpoint, Admin/Client v1.1.0, 282 + 39 ca backend, 45 test Flutter) xem [`../bao-cao-cai-tien-toan-dien.md`](../bao-cao-cai-tien-toan-dien.md) và slide bảo vệ [`../slide-bao-ve-555Rental.pptx`](../slide-bao-ve-555Rental.pptx) / [`.pdf`](../slide-bao-ve-555Rental.pdf).

Thư mục này chứa báo cáo cuối kỳ của nhóm (hai bản xuất từ cùng một bộ nguồn markdown) và báo cáo thực hành Lab A15.

## Hai bản báo cáo

| Tệp | Số trang | Dùng để |
|---|---:|---|
| `BaoCao-INT4211-Nhom555.pdf` / `.docx` | 33 | **Bản nộp chính**, đúng quy định 20–35 trang, đủ 9 mục |
| `PhuLuc-BaoCao-INT4211-Nhom555.pdf` / `.docx` | 94 | Bản đầy đủ 16 mục, giữ toàn bộ chi tiết màn hình, bảng kiểm thử và minh chứng |

Cả hai bản dùng chung một chuẩn trình bày: Times New Roman 13 pt, giãn dòng 1,5, lề trái 3 cm – phải 2 cm – trên/dưới 2,5 cm, bảng 10 pt, khối mã Consolas 9,5 pt canh trái.

Bản chính lược bớt các mục chi tiết (mô tả từng màn hình, từng nhóm test, nhật ký commit) và tăng mật độ trình bày để nằm trong giới hạn trang; bản phụ lục giữ nguyên nội dung gốc để tra cứu khi bảo vệ.

## Báo cáo Lab A15

| Tệp | Số trang | Dùng để |
|---|---:|---|
| `BaoCao_LabA15-Nhom555.pdf` / `.docx` | 51 | Báo cáo thực hành Lab A15: sprint review theo mẫu bảng 23, quy trình Git và 8 Pull Request (#1–#8), xung đột Git thật, branch protection, tiến độ tuần 13, dữ liệu thật 1 008 dòng, cài bản release, kịch bản bảo vệ 12 phút |

Báo cáo Lab A15 dùng cùng chuẩn trình bày với hai bản đồ án (A4, Times New Roman 13 pt, giãn dòng 1,5, lề 3 / 2 / 2,5 / 2,5 cm, bảng 10 pt, khối mã Consolas 9,5 pt) và gồm: bìa, mục lục 2 trang, 9 mục nội dung, tài liệu tham khảo, 4 phụ lục A–D, 35 bảng và 13 hình. Nguồn số liệu là lịch sử Git thật của repo (sau PR #8: 112 commit = 103 commit tác giả + 9 commit merge), thư mục [`docs/minh-chung-a15/`](../minh-chung-a15/README.md) và API production ngày 18/12/2026; các việc chưa làm tại 18/12/2026 (tập demo 2 lượt, chốt slide, thử 4G) được ghi rõ là chưa xong kèm kế hoạch 20–21/12/2026.

Tệp DOCX được dựng bằng python-docx (bìa, mục lục tự động cập nhật, bảng, khối mã, ảnh); mục lục và số trang được cập nhật bằng Microsoft Word 16 qua COM rồi xuất PDF (A4) — kiểm tra lại bằng PyMuPDF: 51 trang, 13 hình, 35 bảng đánh số, khớp số trang mục lục.

## Cấu trúc

```text
docs/bao-cao/
├── BaoCao-INT4211-Nhom555.docx / .pdf      # bản chính 33 trang
├── PhuLuc-BaoCao-INT4211-Nhom555.docx/.pdf # bản đầy đủ 94 trang
├── BaoCao_LabA15-Nhom555.docx / .pdf       # báo cáo thực hành Lab A15, 51 trang
├── BAO_CAO_CHINH.md                       # nguồn bản chính (viết tay, ~7.762 từ)
├── BAO_CAO_TONG_HOP.md                    # nguồn bản đầy đủ (16 mục, ~23.420 từ)
├── nguon-8-9-rut-gon.md                   # bản nháp mục 8–9, giữ để tham khảo
├── hinh/                                  # 16 ảnh: 13 ảnh demo Admin + 3 sơ đồ (ảnh Client ở ../minh-chung/)
└── cong-cu/                               # build-a (làm mới ảnh) + build-d (dựng docx/pdf)
```

## Chín mục của bản chính

1. Giới thiệu đề tài
2. Phân tích yêu cầu
3. Thiết kế cơ sở dữ liệu (có ERD)
4. Thiết kế API
5. Thiết kế giao diện App Admin và App Client
6. Triển khai
7. Kiểm thử
8. Phân công và tiến độ
9. Tự đánh giá

Bản phụ lục giữ 16 mục: 4 mục chung (1–4), giao diện Admin (5), giao diện Client (6), triển khai (7), kiểm thử backend/Admin/Client (8–10), phân công A/B/C (11–13), tự đánh giá A/B/C (14–16).

## Dựng lại báo cáo

Yêu cầu: Pandoc 3.x và Microsoft Word (dùng COM để style và xuất PDF).

```powershell
# (tuỳ chọn) làm mới ảnh minh chứng trong hinh/ từ thư mục ảnh demo
powershell -ExecutionPolicy Bypass -File .\cong-cu\build-a.ps1 -DemoDir D:\anh-demo

# Bản chính: BAO_CAO_CHINH.md -> BaoCao-INT4211-Nhom555.docx/.pdf
powershell -ExecutionPolicy Bypass -File .\cong-cu\build-d.ps1

# Bản phụ lục: BAO_CAO_TONG_HOP.md -> PhuLuc-BaoCao-INT4211-Nhom555.docx/.pdf
powershell -ExecutionPolicy Bypass -File .\cong-cu\build-d.ps1 `
  -Md .\BAO_CAO_TONG_HOP.md `
  -Docx .\PhuLuc-BaoCao-INT4211-Nhom555.docx `
  -Pdf .\PhuLuc-BaoCao-INT4211-Nhom555.pdf
```

Hai tệp markdown là **nguồn viết tay**: sửa nội dung trực tiếp trong `BAO_CAO_CHINH.md` hoặc `BAO_CAO_TONG_HOP.md` rồi chạy lại `build-d.ps1`. `build-a.ps1` chỉ chép ảnh, không sinh lại markdown.

`build-d.ps1` nhận các tham số `-Md -Docx -Pdf -FontSize -TableFont -TopCm -BottomCm -LeftCm -RightCm -LineSpacing -TocDepth`; mặc định đã đúng chuẩn ở trên. Script tự: đặt lề và khổ A4, style Times New Roman 13/1,5, tiêu đề 16–14–13 pt, bảng 10 pt có viền và chia cột theo nội dung (giữ bảng ≤ 20 dòng trên một trang, chèn điểm ngắt sau `_` `.` `/` `@` trong ô dài để không bẻ đôi tên tệp), khối mã Consolas 9,5 pt canh trái và không tách khỏi trang, đổi `<br>` trong ô bảng thành ngắt dòng mềm, ngắt trang trước mỗi mục lớn, đổi tiêu đề mục lục thành “MỤC LỤC”, thêm header/footer, cập nhật mục lục, xuất PDF và giữ ảnh gốc độ phân giải cao trong DOCX (tránh việc Word/WPS hạ độ phân giải media khi lưu).

Lưu ý khi chạy:

- Script chứa tiếng Việt nên phải lưu **UTF-8 có BOM**; PowerShell 5.1 sẽ đọc sai nếu thiếu BOM.
- Trước mỗi lần build nên đóng Word và xoá tệp khoá `~$*.docx`, nếu không Word COM sẽ báo `RPC_E_CALL_REJECTED`.
- Ảnh sơ đồ dùng `{width=...}` trong markdown; ERD render theo chiều ngang (`direction LR`) để vừa một trang A4.

## Kiểm tra nhanh sau khi build

```powershell
# số trang, số bảng, số ảnh
$w = New-Object -ComObject Word.Application
$d = $w.Documents.Open("$PWD\BaoCao-INT4211-Nhom555.docx", $false, $true)
"$($d.ComputeStatistics(2)) trang / $($d.Tables.Count) bảng / $($d.InlineShapes.Count) ảnh"
$d.Close($false); $w.Quit()
```
