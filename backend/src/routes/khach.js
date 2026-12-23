const crypto = require('crypto');
const router = require('express').Router();
const { truyVan, trongGiaoDich } = require('../db');
const { xacThuc, choPhep } = require('../middleware/auth');
const { asyncHandler } = require('../utils/async');
const { LoiApi } = require('../utils/loi');
const { upload, luuAnh } = require('../utils/upload');
const { taoThongBaoKhu } = require('../utils/thong-bao');
const { laThang, laNgay, soNguyen, soThuc, chuoi, chuoiTuyChon } = require('../utils/kiem-tra');

// File này là phần route phía khách (thành viên C phụ trách theo phân công).
// Thành viên A dựng sẵn để cả nhóm có API thật chạy song song.

// Trạng thái hiệu lực của hóa đơn, suy ra từ dữ liệu nên không bị "đóng băng"
// ở giá trị cũ trong cột trang_thai:
// - đã thu đủ -> DA_THU
// - quá hạn hơn 10 ngày mà chưa thu đủ -> QUA_HAN
// - đã thu một phần -> MOT_PHAN
// - còn lại -> CHUA_THU
const TRANG_THAI_HOA_DON = `CASE
  WHEN hd.tong_tien <= hd.da_thu THEN 'DA_THU'
  WHEN hd.trang_thai = 'QUA_HAN' OR hd.han_thanh_toan < CURRENT_DATE - 10 THEN 'QUA_HAN'
  WHEN hd.da_thu > 0 THEN 'MOT_PHAN'
  ELSE 'CHUA_THU'
END`;

function chon(o, ...ten) {
  for (const k of ten) if (o && o[k] !== undefined && o[k] !== null) return o[k];
  return undefined;
}

function maTrangThai(v, ten, ds) {
  const s = chuoi(v, { ten, max: 20 });
  if (!ds.includes(s)) throw new LoiApi(400, `${ten} không hợp lệ (chỉ nhận ${ds.join(', ')})`);
  return s;
}

// Thời điểm theo giờ Việt Nam (UTC+7), dạng "DD/MM/YYYY HH:mm" dùng trong nội dung thông báo.
function gioVietNam(thoiDiem) {
  const d = thoiDiem instanceof Date ? thoiDiem : new Date(thoiDiem);
  if (Number.isNaN(d.getTime())) return '';
  const vn = new Date(d.getTime() + 7 * 60 * 60 * 1000);
  const p = (x) => String(x).padStart(2, '0');
  return `${p(vn.getUTCDate())}/${p(vn.getUTCMonth() + 1)}/${vn.getUTCFullYear()} ${p(vn.getUTCHours())}:${p(vn.getUTCMinutes())}`;
}

// node-postgres trả cột DATE thành đối tượng Date (bị JSON.stringify thành ISO
// timestamp lệch múi giờ, ví dụ "1998-03-11T17:00:00.000Z" cho ngày 12/03/1998).
// API thống nhất trả ngày sinh dạng chuỗi YYYY-MM-DD để app điền lại form sửa.
function ngayDangChuoi(giaTri) {
  if (giaTri === null || giaTri === undefined) return null;
  if (typeof giaTri === 'string') {
    const s = giaTri.trim();
    if (/^\d{4}-\d{2}-\d{2}$/.test(s)) return s;
    const d = new Date(s);
    if (Number.isNaN(d.getTime())) return s;
    giaTri = d;
  }
  if (!(giaTri instanceof Date)) return String(giaTri);
  const p = (x) => String(x).padStart(2, '0');
  return `${String(giaTri.getFullYear()).padStart(4, '0')}-${p(giaTri.getMonth() + 1)}-${p(giaTri.getDate())}`;
}

function chuanHoaNgaySinh(row) {
  if (!row) return row;
  return { ...row, ngay_sinh: ngayDangChuoi(row.ngay_sinh) };
}

// Chuẩn hoá các cột DATE của bản ghi (vd bat_dau, ket_thuc, han_thanh_toan) về
// chuỗi YYYY-MM-DD; cột TIMESTAMPTZ (ban_giao_luc, thoi_diem...) giữ nguyên ISO.
function chuanHoaCacNgay(row, dsCot) {
  if (!row) return row;
  const kq = { ...row };
  for (const cot of dsCot) {
    if (cot in kq) kq[cot] = ngayDangChuoi(kq[cot]);
  }
  return kq;
}

// Thoát ký tự đại diện của LIKE/ILIKE để lọc theo giá trị đúng (không hiểu % _ là wildcard).
function thoatMauLike(s) {
  return String(s).replace(/[\\%_]/g, '\\$&');
}

const CCCD_HOP_LE = /^(?:[0-9]{9}|[0-9]{12})$/;

// Đọc 1 người trong khai báo lưu trú (đại diện / thành viên / bản thân).
function docNguoiKhai(raw, { ten = 'Người khai', quanHeMacDinh = null } = {}) {
  if (!raw || typeof raw !== 'object' || Array.isArray(raw)) {
    throw new LoiApi(400, `${ten}: thiếu thông tin`);
  }
  const hoTen = chuoi(chon(raw, 'ho_ten', 'hoTen'), { ten: `${ten}: họ tên`, max: 100 });
  const cccd = chuoi(chon(raw, 'cccd'), { ten: `${ten}: CCCD`, max: 12 });
  if (!CCCD_HOP_LE.test(cccd)) {
    throw new LoiApi(400, `${ten}: CCCD phải gồm 9 hoặc 12 chữ số`);
  }
  const ngaySinh = chuoiTuyChon(chon(raw, 'ngay_sinh', 'ngaySinh'), { ten: `${ten}: ngày sinh`, max: 10 });
  if (ngaySinh !== null && !laNgay(ngaySinh)) {
    throw new LoiApi(400, `${ten}: ngày sinh không hợp lệ (YYYY-MM-DD)`);
  }
  const sdt = chuoiTuyChon(chon(raw, 'sdt'), { ten: `${ten}: số điện thoại`, max: 15 });
  const quanHe = chuoiTuyChon(chon(raw, 'quan_he', 'quanHe'), { ten: `${ten}: quan hệ`, max: 30 })
    || quanHeMacDinh;
  return { ho_ten: hoTen, cccd, ngay_sinh: ngaySinh, sdt, quan_he: quanHe };
}

// Mã nhóm khai báo do backend sinh: GIA_DINH -> gd-<12 hex>, O_GHEP -> og-<12 hex>.
function sinhNhomKhai(hinhThuc) {
  const tienTo = hinhThuc === 'GIA_DINH' ? 'gd' : 'og';
  return `${tienTo}-${crypto.randomBytes(6).toString('hex')}`;
}

// Đọc + kiểm tra payload khai báo lưu trú (dùng chung cho POST và PUT).
function docKhaiBaoLuuTru(b, phongIdMacDinh = null) {
  const phongIdRaw = chon(b, 'phong_id', 'phongId');
  const phongId = phongIdRaw === undefined || phongIdRaw === null
    ? phongIdMacDinh
    : soNguyen(phongIdRaw, { min: 1, ten: 'Mã phòng' });
  if (!phongId) throw new LoiApi(400, 'Thiếu mã phòng');

  const hinhThuc = maTrangThai(
    chuoi(chon(b, 'hinh_thuc', 'hinhThuc'), { ten: 'Hình thức lưu trú', max: 10 }).toUpperCase(),
    'Hình thức lưu trú',
    ['GIA_DINH', 'O_GHEP']
  );
  const thanhVienRaw = chon(b, 'thanh_vien', 'thanhVien');

  let dsNguoi;
  if (hinhThuc === 'O_GHEP') {
    if (thanhVienRaw !== undefined && thanhVienRaw !== null) {
      if (!Array.isArray(thanhVienRaw)) throw new LoiApi(400, 'Danh sách thành viên không hợp lệ');
      if (thanhVienRaw.length > 0) {
        throw new LoiApi(400, 'Khai báo ở ghép chỉ gồm 1 người (bản thân), không kèm thành viên');
      }
    }
    const banThan = chon(b, 'ban_than', 'banThan', 'dai_dien', 'daiDien') || b;
    dsNguoi = [{ ...docNguoiKhai(banThan, { ten: 'Người khai' }), vai_tro: 'BAN_THAN' }];
  } else {
    const daiDienRaw = chon(b, 'dai_dien', 'daiDien') || b;
    const daiDien = docNguoiKhai(daiDienRaw, { ten: 'Đại diện', quanHeMacDinh: 'Bản thân' });
    const dsThanhVien = thanhVienRaw === undefined || thanhVienRaw === null ? [] : thanhVienRaw;
    if (!Array.isArray(dsThanhVien)) throw new LoiApi(400, 'Danh sách thành viên không hợp lệ');
    const thanhVien = dsThanhVien.map((tv, i) => ({
      ...docNguoiKhai(tv, { ten: `Thành viên ${i + 1}` }),
      vai_tro: 'THANH_VIEN',
    }));
    dsNguoi = [{ ...daiDien, vai_tro: 'DAI_DIEN' }, ...thanhVien];
  }

  const daGap = new Set();
  for (const nguoi of dsNguoi) {
    if (daGap.has(nguoi.cccd)) {
      throw new LoiApi(400, `Số CCCD ${nguoi.cccd} bị trùng trong cùng khai báo`);
    }
    daGap.add(nguoi.cccd);
  }
  return { phongId, hinhThuc, dsNguoi };
}

// Khóa phòng và kiểm tra người thuê có hợp đồng còn hiệu lực tại phòng.
async function layPhongVaHopDong(q, phongId, nguoiThueId) {
  const rp = await q(
    `SELECT p.id, p.so_phong, p.khu_tro_id, p.trang_thai, k.ten AS ten_khu, k.chu_tro_id
       FROM phong p
       JOIN khu_tro k ON k.id = p.khu_tro_id
      WHERE p.id = $1
      FOR UPDATE OF p`,
    [phongId]
  );
  const phong = rp.rows[0];
  if (!phong) throw new LoiApi(404, 'Không tìm thấy phòng');
  const hd = await q(
    `SELECT id FROM hop_dong
      WHERE phong_id = $1 AND nguoi_thue_id = $2
        AND trang_thai IN ('HIEU_LUC', 'CHO_CHAM_DUT')
      LIMIT 1`,
    [phongId, nguoiThueId]
  );
  if (!hd.rows[0]) throw new LoiApi(403, 'Bạn không có hợp đồng còn hiệu lực tại phòng này');
  return phong;
}

async function kiemTraTrungCccd(q, dsNguoi, boQuaIds = []) {
  const dsCccd = dsNguoi.map((x) => x.cccd);
  const boQua = boQuaIds.map(Number).filter((x) => Number.isInteger(x) && x > 0);
  const r = await q(
    `SELECT cccd FROM nguoi_luu_tru
      WHERE cccd = ANY($1::text[])
        AND trang_thai IN ('CHO_DUYET', 'DA_DUYET')
        AND NOT (id = ANY($2::int[]))`,
    [dsCccd, boQua]
  );
  if (r.rows[0]) {
    throw new LoiApi(409, `Số CCCD ${r.rows[0].cccd} đã có người đang khai báo hoặc đang lưu trú`);
  }
}

async function chenMotNguoiLuuTru(q, { nguoiThueId, phongId, nhomKhai, hinhThuc, nguoi }) {
  const r = await q(
    `INSERT INTO nguoi_luu_tru
       (nguoi_thue_id, phong_id, nhom_khai, hinh_thuc, vai_tro,
        ho_ten, cccd, ngay_sinh, sdt, quan_he, trang_thai)
     VALUES ($1, $2, $3, $4, $5, $6, $7, $8::date, $9, $10, 'CHO_DUYET')
     RETURNING *`,
    [nguoiThueId, phongId, nhomKhai, hinhThuc, nguoi.vai_tro,
      nguoi.ho_ten, nguoi.cccd, nguoi.ngay_sinh, nguoi.sdt, nguoi.quan_he]
  );
  return chuanHoaNgaySinh(r.rows[0]);
}

function layFile(req) {
  if (req.file) return req.file;
  if (!req.files) return null;
  for (const k of ['anh_bien_lai', 'anhBienLai', 'anh']) {
    if (req.files[k] && req.files[k][0]) return req.files[k][0];
  }
  return null;
}

const upAnh = upload.fields([
  { name: 'anh_bien_lai', maxCount: 1 },
  { name: 'anhBienLai', maxCount: 1 },
  { name: 'anh', maxCount: 1 },
]);

// ---------------------------------------------------------------------
// KHU VỰC (công khai) - danh sách khu_vuc không trùng để app làm chip lọc
// GET /khu-vuc
// ---------------------------------------------------------------------
router.get('/khu-vuc', asyncHandler(async (req, res) => {
  const r = await truyVan(
    `SELECT DISTINCT btrim(khu_vuc) AS khu_vuc
       FROM khu_tro
      WHERE btrim(khu_vuc) <> ''
      ORDER BY khu_vuc`
  );
  res.json(r.rows.map((x) => x.khu_vuc));
}));

// ---------------------------------------------------------------------
// TÌM PHÒNG (công khai, không cần đăng nhập)
// GET /phong?khuVuc=&giaTu=&giaDen=&dienTichTu=&trangThai=TRONG&khuTro=&page=&limit=
// ---------------------------------------------------------------------
router.get('/phong', asyncHandler(async (req, res) => {
  const dk = [];
  const ts = [];
  const them = (dieuKien, giaTri) => { ts.push(giaTri); dk.push(dieuKien.replace('?', `$${ts.length}`)); };

  if (req.query.khuVuc !== undefined) {
    const khuVuc = String(req.query.khuVuc).trim();
    if (khuVuc !== '') {
      // Khớp đúng giá trị khu_vuc (sau khi bỏ khoảng trắng đầu/cuối), không phân biệt hoa thường.
      ts.push(thoatMauLike(khuVuc));
      dk.push(`btrim(k.khu_vuc) ILIKE $${ts.length} ESCAPE '\\'`);
    }
  }
  if (req.query.giaTu) them('p.gia_thue >= ?', soNguyen(req.query.giaTu, { min: 0, ten: 'Giá từ' }));
  if (req.query.giaDen) them('p.gia_thue <= ?', soNguyen(req.query.giaDen, { min: 0, ten: 'Giá đến' }));
  if (req.query.dienTichTu) them('p.dien_tich >= ?', soThuc(req.query.dienTichTu, { min: 0, ten: 'Diện tích từ' }));
  if (req.query.dienTichDen) them('p.dien_tich <= ?', soThuc(req.query.dienTichDen, { min: 0, ten: 'Diện tích đến' }));
  if (req.query.sucChua) them('p.suc_chua >= ?', soNguyen(req.query.sucChua, { min: 1, ten: 'Sức chứa' }));
  if (req.query.khuTro) them('p.khu_tro_id = ?', soNguyen(req.query.khuTro, { min: 1, ten: 'Mã khu trọ' }));
  if (req.query.q) them('p.so_phong ILIKE ?', `%${String(req.query.q).trim()}%`);

  const trangThai = req.query.trangThai === undefined ? 'TRONG' : String(req.query.trangThai).toUpperCase();
  if (trangThai !== 'ALL') {
    if (!['TRONG', 'DA_THUE', 'DANG_SUA'].includes(trangThai)) {
      throw new LoiApi(400, 'trangThai không hợp lệ (TRONG, DA_THUE, DANG_SUA, ALL)');
    }
    them('p.trang_thai = ?', trangThai);
  }

  // Chặn limit âm/0 gây lỗi LIMIT của PostgreSQL; tối đa 100 để bảo vệ máy chủ.
  const limit = Math.min(Math.max(Number(req.query.limit) || 50, 1), 100);
  const page = Math.max(Math.floor(Number(req.query.page) || 1), 1);
  const offset = (page - 1) * limit;
  ts.push(limit, offset);

  const r = await truyVan(
    `SELECT p.*, k.ten AS ten_khu, k.dia_chi, k.phuong_xa, k.tien_ich,
            bg.gia_dien, bg.gia_nuoc, bg.phi_rac, bg.phi_gui_xe,
            count(*) OVER ()::int AS tong_so
       FROM phong p
       JOIN khu_tro k ON k.id = p.khu_tro_id
       LEFT JOIN bieu_gia bg ON bg.khu_tro_id = k.id
      ${dk.length ? 'WHERE ' + dk.join(' AND ') : ''}
      ORDER BY (p.trang_thai = 'TRONG') DESC, p.gia_thue, p.id
      LIMIT $${ts.length - 1} OFFSET $${ts.length}`,
    ts
  );
  if (r.rows[0]) res.set('X-Tong-So', String(r.rows[0].tong_so));
  res.json(r.rows);
}));

// GET /phong/:id - chi tiết phòng cho khách
router.get('/phong/:id', asyncHandler(async (req, res) => {
  const id = soNguyen(req.params.id, { min: 1, ten: 'Mã phòng' });
  const r = await truyVan(
    `SELECT p.*, k.ten AS ten_khu, k.dia_chi, k.phuong_xa, k.tien_ich,
            bg.gia_dien, bg.gia_nuoc, bg.phi_rac, bg.phi_gui_xe,
            ct.ho_ten AS ten_chu_tro, ct.sdt AS sdt_chu_tro,
            COALESCE((SELECT json_agg(a ORDER BY a.la_dai_dien DESC, a.thu_tu, a.id)
                        FROM anh_phong a WHERE a.phong_id = p.id), '[]'::json) AS anh_phong
       FROM phong p
       JOIN khu_tro k ON k.id = p.khu_tro_id
       LEFT JOIN bieu_gia bg ON bg.khu_tro_id = k.id
       LEFT JOIN nguoi_dung ct ON ct.id = k.chu_tro_id
      WHERE p.id = $1`,
    [id]
  );
  if (!r.rows[0]) throw new LoiApi(404, 'Không tìm thấy phòng');
  res.json(r.rows[0]);
}));

// ---------------------------------------------------------------------
// LỊCH XEM PHÒNG
// ---------------------------------------------------------------------
router.post('/lich-xem-phong', xacThuc, choPhep('NGUOI_THUE'), asyncHandler(async (req, res) => {
  const b = req.body || {};
  const phongId = soNguyen(chon(b, 'phong_id', 'phongId'), { min: 1, ten: 'Mã phòng' });
  const thoiGian = chon(b, 'thoi_gian', 'thoiGian');
  const ngay = new Date(thoiGian);
  if (!thoiGian || Number.isNaN(ngay.getTime())) {
    throw new LoiApi(400, 'Thời gian xem phòng không hợp lệ');
  }
  if (ngay.getTime() <= Date.now()) {
    throw new LoiApi(400, 'Thời gian xem phòng phải ở tương lai');
  }

  const ketQua = await trongGiaoDich(async (c) => {
    const q = (sql, p) => c.query(sql, p);
    // Khóa dòng phòng để hai khách không đặt trùng khung giờ cùng lúc.
    const p = await q(
      `SELECT p.*, k.ten AS ten_khu, p.khu_tro_id
         FROM phong p
         JOIN khu_tro k ON k.id = p.khu_tro_id
        WHERE p.id = $1
        FOR UPDATE OF p`,
      [phongId]
    );
    const phong = p.rows[0];
    if (!phong) throw new LoiApi(404, 'Không tìm thấy phòng');
    if (phong.trang_thai !== 'TRONG') throw new LoiApi(409, 'Phòng này không còn trống để xem');

    const trung = await q(
      `SELECT id FROM lich_xem_phong
        WHERE phong_id = $1 AND thoi_gian = $2 AND trang_thai <> 'TU_CHOI'`,
      [phongId, ngay.toISOString()]
    );
    if (trung.rows[0]) throw new LoiApi(409, 'Khung giờ này đã có người đặt lịch xem');

    const r = await q(
      `INSERT INTO lich_xem_phong (phong_id, khach_id, thoi_gian, trang_thai)
       VALUES ($1, $2, $3, 'CHO_XAC_NHAN') RETURNING *`,
      [phongId, req.nguoiDung.id, ngay.toISOString()]
    );
    const lich = r.rows[0];

    // Hook thông báo: báo chủ trọ khu + mọi QUAN_LY khi khách đặt lịch mới.
    const khach = await q('SELECT ho_ten FROM nguoi_dung WHERE id = $1', [req.nguoiDung.id]);
    const tenKhach = khach.rows[0] ? khach.rows[0].ho_ten : 'Khách';
    await taoThongBaoKhu(q, phong.khu_tro_id, {
      loai: 'LICH_XEM',
      tieuDe: 'Lịch xem phòng mới',
      noiDung: `${tenKhach} đã đặt lịch xem phòng ${phong.so_phong} (${phong.ten_khu}) vào ${gioVietNam(ngay)}.`,
      doiTuongId: lich.id,
      boQuaNguoiDungId: req.nguoiDung.id,
    });
    return { ...lich, so_phong: phong.so_phong };
  });
  res.status(201).json(ketQua);
}));

router.get('/lich-xem-phong/cua-toi', xacThuc, choPhep('NGUOI_THUE'), asyncHandler(async (req, res) => {
  const r = await truyVan(
    `SELECT lx.*, p.so_phong, p.gia_thue, p.anh_url, k.ten AS ten_khu, k.dia_chi
       FROM lich_xem_phong lx
       JOIN phong p ON p.id = lx.phong_id
       JOIN khu_tro k ON k.id = p.khu_tro_id
      WHERE lx.khach_id = $1
      ORDER BY lx.thoi_gian DESC`,
    [req.nguoiDung.id]
  );
  res.json(r.rows);
}));

// DELETE /lich-xem-phong/:id - khách tự hủy lịch còn chờ xác nhận
router.delete('/lich-xem-phong/:id', xacThuc, choPhep('NGUOI_THUE'), asyncHandler(async (req, res) => {
  const id = soNguyen(req.params.id, { min: 1, ten: 'Mã lịch xem' });
  const ketQua = await trongGiaoDich(async (c) => {
    const q = (sql, p) => c.query(sql, p);
    const cur = await q(
      `SELECT lx.*, p.so_phong, p.khu_tro_id, k.ten AS ten_khu
         FROM lich_xem_phong lx
         JOIN phong p ON p.id = lx.phong_id
         JOIN khu_tro k ON k.id = p.khu_tro_id
        WHERE lx.id = $1 AND lx.khach_id = $2 AND lx.trang_thai = 'CHO_XAC_NHAN'
        FOR UPDATE OF lx`,
      [id, req.nguoiDung.id]
    );
    const lich = cur.rows[0];
    if (!lich) throw new LoiApi(404, 'Không tìm thấy lịch xem đang chờ xác nhận của bạn');
    const xoa = await q('DELETE FROM lich_xem_phong WHERE id = $1 RETURNING *', [id]);

    // Hook thông báo: báo chủ trọ khu + mọi QUAN_LY khi khách hủy lịch.
    await taoThongBaoKhu(q, lich.khu_tro_id, {
      loai: 'LICH_XEM',
      tieuDe: 'Khách đã hủy lịch xem phòng',
      noiDung: `Khách đã hủy lịch xem phòng ${lich.so_phong} (${lich.ten_khu}) dự kiến lúc ${gioVietNam(lich.thoi_gian)}.`,
      doiTuongId: id,
      boQuaNguoiDungId: req.nguoiDung.id,
    });
    return { da_huy: true, lich: xoa.rows[0] };
  });
  res.json(ketQua);
}));

// ---------------------------------------------------------------------
// HỢP ĐỒNG CỦA TÔI
// Mặc định gồm HIEU_LUC, CHO_CHAM_DUT, DA_CHAM_DUT; tatCa=1 trả tất cả.
// ---------------------------------------------------------------------
router.get('/hop-dong/cua-toi', xacThuc, choPhep('NGUOI_THUE'), asyncHandler(async (req, res) => {
  const dk = ['h.nguoi_thue_id = $1'];
  if (!['1', 'true'].includes(String(req.query.tatCa || '').toLowerCase())) {
    dk.push(`h.trang_thai IN ('HIEU_LUC', 'CHO_CHAM_DUT', 'DA_CHAM_DUT')`);
  }
  const r = await truyVan(
    `SELECT h.*, p.so_phong, p.dien_tich, p.gia_thue, p.anh_url,
            k.ten AS ten_khu, k.dia_chi, k.phuong_xa,
            ct.ho_ten AS ten_chu_tro, ct.sdt AS sdt_chu_tro,
            (h.ket_thuc - CURRENT_DATE)::int AS so_ngay_con_lai,
            (h.ngay_mong_ket_thuc - CURRENT_DATE)::int AS so_ngay_toi_mong_ket_thuc
       FROM hop_dong h
       JOIN phong p ON p.id = h.phong_id
       JOIN khu_tro k ON k.id = p.khu_tro_id
       JOIN nguoi_dung ct ON ct.id = k.chu_tro_id
      WHERE ${dk.join(' AND ')}
      ORDER BY CASE h.trang_thai
                 WHEN 'HIEU_LUC' THEN 0
                 WHEN 'CHO_CHAM_DUT' THEN 1
                 WHEN 'DA_CHAM_DUT' THEN 2
                 ELSE 3
               END, h.bat_dau DESC, h.id DESC`,
    [req.nguoiDung.id]
  );
  res.json(r.rows.map((x) => chuanHoaCacNgay(x, [
    'bat_dau', 'ket_thuc', 'ngay_mong_ket_thuc', 'ngay_bao_cham_dut',
  ])));
}));

// ---------------------------------------------------------------------
// KHAI BÁO LƯU TRÚ CỦA TÔI (người thuê tự khai / sửa / gửi lại)
// ---------------------------------------------------------------------
router.get('/luu-tru/cua-toi', xacThuc, choPhep('NGUOI_THUE'), asyncHandler(async (req, res) => {
  const r = await truyVan(
    `SELECT lt.*, p.so_phong, p.khu_tro_id, k.ten AS ten_khu, k.khu_vuc,
            nd.ho_ten AS ten_nguoi_duyet
       FROM nguoi_luu_tru lt
       JOIN phong p ON p.id = lt.phong_id
       JOIN khu_tro k ON k.id = p.khu_tro_id
       LEFT JOIN nguoi_dung nd ON nd.id = lt.nguoi_duyet_id
      WHERE lt.nguoi_thue_id = $1
      ORDER BY lt.tao_luc DESC, lt.id`,
    [req.nguoiDung.id]
  );
  res.json(r.rows.map(chuanHoaNgaySinh));
}));

// POST /luu-tru - gửi khai báo lưu trú mới (GIA_DINH: đại diện + thành viên; O_GHEP: 1 người)
router.post('/luu-tru', xacThuc, choPhep('NGUOI_THUE'), asyncHandler(async (req, res) => {
  const { phongId, hinhThuc, dsNguoi } = docKhaiBaoLuuTru(req.body || {});
  const ketQua = await trongGiaoDich(async (c) => {
    const q = (sql, p) => c.query(sql, p);
    const phong = await layPhongVaHopDong(q, phongId, req.nguoiDung.id);
    await kiemTraTrungCccd(q, dsNguoi);

    const nhomKhai = sinhNhomKhai(hinhThuc);
    const banGhi = [];
    try {
      for (const nguoi of dsNguoi) {
        banGhi.push(await chenMotNguoiLuuTru(q, {
          nguoiThueId: req.nguoiDung.id, phongId, nhomKhai, hinhThuc, nguoi,
        }));
      }
    } catch (e) {
      if (e && e.code === '23505') {
        throw new LoiApi(409, 'Số CCCD đã có người đang khai báo hoặc đang lưu trú');
      }
      throw e;
    }

    // 1 thông báo cho cả nhóm khai (doi_tuong_id = dòng đại diện).
    const daiDien = banGhi[0];
    const noiDung = hinhThuc === 'GIA_DINH'
      ? `${daiDien.ho_ten} đã khai báo lưu trú gia đình cho ${banGhi.length} người tại phòng ${phong.so_phong} (${phong.ten_khu}).`
      : `${daiDien.ho_ten} đã khai báo lưu trú ở ghép tại phòng ${phong.so_phong} (${phong.ten_khu}).`;
    await taoThongBaoKhu(q, phong.khu_tro_id, {
      loai: 'LUU_TRU',
      tieuDe: 'Khai báo lưu trú mới',
      noiDung,
      doiTuongId: daiDien.id,
      boQuaNguoiDungId: req.nguoiDung.id,
    });

    return {
      nhom_khai: nhomKhai,
      hinh_thuc: hinhThuc,
      phong_id: phongId,
      so_phong: phong.so_phong,
      ten_khu: phong.ten_khu,
      so_ban_ghi: banGhi.length,
      ban_ghi: banGhi,
    };
  });
  res.status(201).json(ketQua);
}));

// PUT /luu-tru/:id - sửa và gửi lại cả nhóm khai (chỉ khi mọi dòng còn CHO_DUYET/TU_CHOI)
router.put('/luu-tru/:id', xacThuc, choPhep('NGUOI_THUE'), asyncHandler(async (req, res) => {
  const id = soNguyen(req.params.id, { min: 1, ten: 'Mã khai báo lưu trú' });
  const ketQua = await trongGiaoDich(async (c) => {
    const q = (sql, p) => c.query(sql, p);
    const rAnchor = await q(
      `SELECT lt.*, p.khu_tro_id
         FROM nguoi_luu_tru lt
         JOIN phong p ON p.id = lt.phong_id
        WHERE lt.id = $1
        FOR UPDATE OF lt`,
      [id]
    );
    const anchor = rAnchor.rows[0];
    if (!anchor || anchor.nguoi_thue_id !== req.nguoiDung.id) {
      throw new LoiApi(404, 'Không tìm thấy khai báo lưu trú của bạn');
    }

    // Nhóm khai = cùng nhom_khai + phòng; khóa toàn bộ dòng trong nhóm.
    const nhomCu = await q(
      `SELECT * FROM nguoi_luu_tru
        WHERE nhom_khai = $1 AND phong_id = $2
        ORDER BY id
        FOR UPDATE`,
      [anchor.nhom_khai, anchor.phong_id]
    );
    const dsCu = nhomCu.rows;
    if (dsCu.some((x) => !['CHO_DUYET', 'TU_CHOI'].includes(x.trang_thai))) {
      throw new LoiApi(409, 'Khai báo đã được duyệt hoặc đã ngừng lưu trú, không thể sửa');
    }
    // Dòng được gọi (anchor) luôn giữ nguyên id.
    const dongCu = [dsCu.find((x) => x.id === id), ...dsCu.filter((x) => x.id !== id)].filter(Boolean);
    const idsCu = dongCu.map((x) => x.id);

    const { phongId, hinhThuc, dsNguoi } = docKhaiBaoLuuTru(req.body || {}, anchor.phong_id);
    const phong = await layPhongVaHopDong(q, phongId, req.nguoiDung.id);
    await kiemTraTrungCccd(q, dsNguoi, idsCu);

    // Giữ nhom_khai cũ nếu không đổi hình thức; đổi hình thức thì sinh mã mới đúng tiền tố.
    const nhomMoi = hinhThuc === anchor.hinh_thuc ? anchor.nhom_khai : sinhNhomKhai(hinhThuc);

    try {
      // Tạm đưa dòng cũ ra khỏi partial unique index (trang_thai CHO_DUYET/DA_DUYET)
      // để đổi chéo CCCD giữa các thành viên trong nhóm không bị vướng tạm thời.
      await q(`UPDATE nguoi_luu_tru SET trang_thai = 'DA_ROI' WHERE id = ANY($1::int[])`, [idsCu]);

      const banGhi = [];
      for (let i = 0; i < dsNguoi.length; i++) {
        const nguoi = dsNguoi[i];
        const cu = dongCu[i];
        if (cu) {
          const u = await q(
            `UPDATE nguoi_luu_tru SET
               nguoi_thue_id = $1, phong_id = $2, nhom_khai = $3, hinh_thuc = $4, vai_tro = $5,
               ho_ten = $6, cccd = $7, ngay_sinh = $8::date, sdt = $9, quan_he = $10,
               trang_thai = 'CHO_DUYET', ly_do_tu_choi = NULL,
               nguoi_duyet_id = NULL, duyet_luc = NULL, cap_nhat_luc = now()
             WHERE id = $11 RETURNING *`,
            [req.nguoiDung.id, phongId, nhomMoi, hinhThuc, nguoi.vai_tro,
              nguoi.ho_ten, nguoi.cccd, nguoi.ngay_sinh, nguoi.sdt, nguoi.quan_he, cu.id]
          );
          banGhi.push(chuanHoaNgaySinh(u.rows[0]));
        } else {
          banGhi.push(await chenMotNguoiLuuTru(q, {
            nguoiThueId: req.nguoiDung.id, phongId, nhomKhai: nhomMoi, hinhThuc, nguoi,
          }));
        }
      }
      if (dongCu.length > dsNguoi.length) {
        const idsXoa = dongCu.slice(dsNguoi.length).map((x) => x.id);
        await q(`DELETE FROM nguoi_luu_tru WHERE id = ANY($1::int[])`, [idsXoa]);
      }

      const daiDien = banGhi[0];
      const noiDung = hinhThuc === 'GIA_DINH'
        ? `${daiDien.ho_ten} đã gửi lại khai báo lưu trú gia đình cho ${banGhi.length} người tại phòng ${phong.so_phong} (${phong.ten_khu}).`
        : `${daiDien.ho_ten} đã gửi lại khai báo lưu trú ở ghép tại phòng ${phong.so_phong} (${phong.ten_khu}).`;
      await taoThongBaoKhu(q, phong.khu_tro_id, {
        loai: 'LUU_TRU',
        tieuDe: 'Khai báo lưu trú được gửi lại',
        noiDung,
        doiTuongId: id,
        boQuaNguoiDungId: req.nguoiDung.id,
      });

      return {
        nhom_khai: nhomMoi,
        hinh_thuc: hinhThuc,
        phong_id: phongId,
        so_phong: phong.so_phong,
        ten_khu: phong.ten_khu,
        so_ban_ghi: banGhi.length,
        ban_ghi: banGhi,
      };
    } catch (e) {
      if (e && e.code === '23505') {
        throw new LoiApi(409, 'Số CCCD đã có người đang khai báo hoặc đang lưu trú');
      }
      throw e;
    }
  });
  res.json(ketQua);
}));

// ---------------------------------------------------------------------
// HÓA ĐƠN CỦA TÔI (kèm chi tiết + chỉ số đầu - cuối kỳ)
// ---------------------------------------------------------------------
router.get('/hoa-don/cua-toi', xacThuc, choPhep('NGUOI_THUE'), asyncHandler(async (req, res) => {
  const dk = ['h.nguoi_thue_id = $1'];
  const ts = [req.nguoiDung.id];
  if (req.query.thang) {
    if (!laThang(req.query.thang)) throw new LoiApi(400, 'Tháng không hợp lệ (YYYY-MM)');
    ts.push(req.query.thang); dk.push(`hd.thang = $${ts.length}::char(7)`);
  }

  const r = await truyVan(
    `SELECT hd.*, ${TRANG_THAI_HOA_DON} AS trang_thai,
            p.id AS phong_id, p.so_phong, k.ten AS ten_khu,
            (hd.tong_tien - hd.da_thu)::int AS con_no,
            (CURRENT_DATE - hd.han_thanh_toan)::int AS so_ngay_qua_han,
            cs.dien_dau, cs.dien_cuoi, cs.nuoc_dau, cs.nuoc_cuoi,
            COALESCE((SELECT json_agg(ct ORDER BY ct.id)
                        FROM chi_tiet_hoa_don ct WHERE ct.hoa_don_id = hd.id), '[]'::json) AS chi_tiet,
            COALESCE((SELECT json_agg(tt ORDER BY tt.thoi_diem DESC)
                        FROM thanh_toan tt WHERE tt.hoa_don_id = hd.id), '[]'::json) AS thanh_toan
       FROM hoa_don hd
       JOIN hop_dong h ON h.id = hd.hop_dong_id
       JOIN phong p ON p.id = h.phong_id
       JOIN khu_tro k ON k.id = p.khu_tro_id
       LEFT JOIN chi_so_dien_nuoc cs ON cs.phong_id = p.id AND cs.thang = hd.thang
      WHERE ${dk.join(' AND ')}
      ORDER BY hd.thang DESC`,
    ts
  );
  res.json(r.rows.map((x) => chuanHoaCacNgay(x, ['han_thanh_toan'])));
}));

// ---------------------------------------------------------------------
// LỊCH SỬ THANH TOÁN + GỬI XÁC NHẬN CHUYỂN KHOẢN
// ---------------------------------------------------------------------
router.get('/thanh-toan/cua-toi', xacThuc, choPhep('NGUOI_THUE'), asyncHandler(async (req, res) => {
  const r = await truyVan(
    `SELECT tt.*, hd.thang, hd.tong_tien, hd.da_thu, p.so_phong, k.ten AS ten_khu,
            nd.ho_ten AS ten_nguoi_xac_nhan
       FROM thanh_toan tt
       JOIN hoa_don hd ON hd.id = tt.hoa_don_id
       JOIN hop_dong h ON h.id = hd.hop_dong_id
       JOIN phong p ON p.id = h.phong_id
       JOIN khu_tro k ON k.id = p.khu_tro_id
       LEFT JOIN nguoi_dung nd ON nd.id = tt.xac_nhan_boi
      WHERE h.nguoi_thue_id = $1
      ORDER BY tt.thoi_diem DESC`,
    [req.nguoiDung.id]
  );
  res.json(r.rows);
}));

// POST /thanh-toan - nhận JSON hoặc multipart (ảnh biên lai)
router.post('/thanh-toan', xacThuc, choPhep('NGUOI_THUE'), upAnh, asyncHandler(async (req, res) => {
  const b = req.body || {};
  const hoaDonId = soNguyen(chon(b, 'hoa_don_id', 'hoaDonId'), { min: 1, ten: 'Mã hóa đơn' });
  const hinhThuc = String(chon(b, 'hinh_thuc', 'hinhThuc') || 'CHUYEN_KHOAN').toUpperCase();
  if (!['TIEN_MAT', 'CHUYEN_KHOAN'].includes(hinhThuc)) {
    throw new LoiApi(400, 'Hình thức thanh toán không hợp lệ');
  }
  const soTienNhap = chon(b, 'so_tien', 'soTien');
  const soTienTruyenVao = soTienNhap === undefined || soTienNhap === null
    ? null
    : soNguyen(soTienNhap, { min: 1, ten: 'Số tiền' });

  // Kiểm tra sơ bộ để trả lỗi sớm trước khi tải ảnh; giao dịch bên dưới khóa dòng và kiểm tra lại.
  const qs = await truyVan(
    `SELECT hd.id, h.nguoi_thue_id
       FROM hoa_don hd
       JOIN hop_dong h ON h.id = hd.hop_dong_id
      WHERE hd.id = $1`,
    [hoaDonId]
  );
  if (!qs.rows[0]) throw new LoiApi(404, 'Không tìm thấy hóa đơn');
  if (qs.rows[0].nguoi_thue_id !== req.nguoiDung.id) throw new LoiApi(403, 'Đây không phải hóa đơn của bạn');

  let anhUrl = chon(b, 'anh_bien_lai', 'anhBienLai') || null;
  const file = layFile(req);
  if (file) anhUrl = (await luuAnh(file, 'bien-lai')).url;
  if (hinhThuc === 'CHUYEN_KHOAN' && !anhUrl) {
    throw new LoiApi(400, 'Chuyển khoản phải kèm ảnh biên lai');
  }

  const ketQua = await trongGiaoDich(async (c) => {
    const q = (sql, p) => c.query(sql, p);
    const r = await q(
      `SELECT hd.*, h.nguoi_thue_id, p.so_phong, p.khu_tro_id, k.ten AS ten_khu
         FROM hoa_don hd
         JOIN hop_dong h ON h.id = hd.hop_dong_id
         JOIN phong p ON p.id = h.phong_id
         JOIN khu_tro k ON k.id = p.khu_tro_id
        WHERE hd.id = $1
        FOR UPDATE OF hd`,
      [hoaDonId]
    );
    const hoaDon = r.rows[0];
    if (!hoaDon) throw new LoiApi(404, 'Không tìm thấy hóa đơn');
    if (hoaDon.nguoi_thue_id !== req.nguoiDung.id) throw new LoiApi(403, 'Đây không phải hóa đơn của bạn');

    const conNo = hoaDon.tong_tien - hoaDon.da_thu;
    if (conNo <= 0) throw new LoiApi(409, 'Hóa đơn đã được thanh toán đủ');

    const choXacNhan = await q(
      `SELECT id FROM thanh_toan WHERE hoa_don_id = $1 AND xac_nhan_boi IS NULL`,
      [hoaDonId]
    );
    if (choXacNhan.rows[0]) {
      throw new LoiApi(409, 'Hóa đơn đang có giao dịch chờ chủ trọ xác nhận');
    }

    const soTien = soTienTruyenVao === null ? conNo : soTienTruyenVao;
    if (soTien > conNo) throw new LoiApi(400, `Số tiền vượt quá còn nợ (${conNo} đồng)`);

    const tt = await q(
      `INSERT INTO thanh_toan (hoa_don_id, so_tien, hinh_thuc, anh_bien_lai, xac_nhan_boi)
       VALUES ($1, $2, $3, $4, NULL) RETURNING *`,
      [hoaDonId, soTien, hinhThuc, anhUrl]
    );

    // Hook thông báo: báo chủ trọ khu + mọi QUAN_LY khi khách gửi xác nhận thanh toán.
    await taoThongBaoKhu(q, hoaDon.khu_tro_id, {
      loai: 'THANH_TOAN',
      tieuDe: 'Xác nhận thanh toán mới',
      noiDung: `Khách đã gửi xác nhận thanh toán ${soTien} đồng cho hóa đơn tháng ${String(hoaDon.thang).trim()} (phòng ${hoaDon.so_phong} – ${hoaDon.ten_khu}).`,
      doiTuongId: hoaDon.id,
      boQuaNguoiDungId: req.nguoiDung.id,
    });

    return {
      thanh_toan: tt.rows[0],
      hoa_don: { id: hoaDon.id, thang: hoaDon.thang, tong_tien: hoaDon.tong_tien, da_thu: hoaDon.da_thu, con_no: conNo },
      thong_diep: 'Đã gửi xác nhận, chờ chủ trọ kiểm tra biên lai',
    };
  });
  res.status(201).json(ketQua);
}));

// ---------------------------------------------------------------------
// BÁO SỰ CỐ
// ---------------------------------------------------------------------
router.post('/bao-su-co', xacThuc, choPhep('NGUOI_THUE'), upAnh, asyncHandler(async (req, res) => {
  const b = req.body || {};
  const phongId = soNguyen(chon(b, 'phong_id', 'phongId'), { min: 1, ten: 'Mã phòng' });
  const loai = chuoi(chon(b, 'loai'), { ten: 'Loại sự cố', max: 30 });
  const moTa = chuoi(chon(b, 'mo_ta', 'moTa'), { ten: 'Mô tả sự cố', max: 2000 });

  // Kiểm tra sơ bộ trước khi tải ảnh; trong giao dịch kiểm tra lại hợp đồng hiệu lực.
  const q = await truyVan(
    `SELECT h.id, p.khu_tro_id, p.so_phong, k.ten AS ten_khu
       FROM hop_dong h
       JOIN phong p ON p.id = h.phong_id
       JOIN khu_tro k ON k.id = p.khu_tro_id
      WHERE h.phong_id = $1 AND h.nguoi_thue_id = $2 AND h.trang_thai = 'HIEU_LUC'
      LIMIT 1`,
    [phongId, req.nguoiDung.id]
  );
  if (!q.rows[0]) throw new LoiApi(403, 'Bạn không có hợp đồng hiệu lực ở phòng này');
  const thongTinPhong = q.rows[0];

  let anhUrl = chon(b, 'anh_url', 'anhUrl') || null;
  const file = layFile(req);
  if (file) anhUrl = (await luuAnh(file, 'su-co')).url;

  const ketQua = await trongGiaoDich(async (c) => {
    const qc = (sql, p) => c.query(sql, p);
    const hd = await qc(
      `SELECT h.id FROM hop_dong h
        WHERE h.phong_id = $1 AND h.nguoi_thue_id = $2 AND h.trang_thai = 'HIEU_LUC'
        LIMIT 1`,
      [phongId, req.nguoiDung.id]
    );
    if (!hd.rows[0]) throw new LoiApi(403, 'Bạn không có hợp đồng hiệu lực ở phòng này');

    const r = await qc(
      `INSERT INTO bao_su_co (phong_id, nguoi_bao_id, loai, mo_ta, anh_url, trang_thai)
       VALUES ($1, $2, $3, $4, $5, 'MOI') RETURNING *`,
      [phongId, req.nguoiDung.id, loai, moTa, anhUrl]
    );
    const suCo = r.rows[0];

    // Hook thông báo: báo chủ trọ khu + mọi QUAN_LY khi có sự cố mới.
    const moTaNgan = moTa.length > 200 ? `${moTa.slice(0, 200)}…` : moTa;
    await taoThongBaoKhu(qc, thongTinPhong.khu_tro_id, {
      loai: 'SU_CO',
      tieuDe: 'Sự cố mới cần xử lý',
      noiDung: `Sự cố "${loai}" tại phòng ${thongTinPhong.so_phong} (${thongTinPhong.ten_khu}): ${moTaNgan}`,
      doiTuongId: suCo.id,
      boQuaNguoiDungId: req.nguoiDung.id,
    });
    return suCo;
  });
  res.status(201).json(ketQua);
}));

router.get('/bao-su-co/cua-toi', xacThuc, choPhep('NGUOI_THUE'), asyncHandler(async (req, res) => {
  const r = await truyVan(
    `SELECT bs.*, p.so_phong, k.ten AS ten_khu
       FROM bao_su_co bs
       JOIN phong p ON p.id = bs.phong_id
       JOIN khu_tro k ON k.id = p.khu_tro_id
      WHERE bs.nguoi_bao_id = $1
      ORDER BY bs.id DESC`,
    [req.nguoiDung.id]
  );
  res.json(r.rows);
}));

// ---------------------------------------------------------------------
// NHẮC HẠN: hóa đơn sắp đến hạn / quá hạn + hợp đồng sắp hết hạn
// ---------------------------------------------------------------------
router.get('/nhac-han', xacThuc, choPhep('NGUOI_THUE'), asyncHandler(async (req, res) => {
  const hoaDon = await truyVan(
    `SELECT hd.id, hd.thang, hd.tong_tien, hd.da_thu, hd.han_thanh_toan,
            ${TRANG_THAI_HOA_DON} AS trang_thai,
            (hd.tong_tien - hd.da_thu)::int AS con_no,
            (hd.han_thanh_toan - CURRENT_DATE)::int AS so_ngay_con_lai,
            p.so_phong, k.ten AS ten_khu
       FROM hoa_don hd
       JOIN hop_dong h ON h.id = hd.hop_dong_id
       JOIN phong p ON p.id = h.phong_id
       JOIN khu_tro k ON k.id = p.khu_tro_id
      WHERE h.nguoi_thue_id = $1
        AND hd.tong_tien > hd.da_thu
        AND hd.han_thanh_toan <= CURRENT_DATE + 7
      ORDER BY hd.han_thanh_toan`,
    [req.nguoiDung.id]
  );

  const hopDong = await truyVan(
    `SELECT h.id, h.phong_id, h.ket_thuc, p.so_phong, k.ten AS ten_khu,
            (h.ket_thuc - CURRENT_DATE)::int AS so_ngay_con_lai
       FROM hop_dong h
       JOIN phong p ON p.id = h.phong_id
       JOIN khu_tro k ON k.id = p.khu_tro_id
      WHERE h.nguoi_thue_id = $1
        AND h.trang_thai = 'HIEU_LUC'
        AND h.ket_thuc <= CURRENT_DATE + 30
      ORDER BY h.ket_thuc`,
    [req.nguoiDung.id]
  );

  res.json({
    hoa_don: hoaDon.rows.map((x) => chuanHoaCacNgay(x, ['han_thanh_toan'])),
    hop_dong: hopDong.rows.map((x) => chuanHoaCacNgay(x, ['ket_thuc'])),
  });
}));

// ---------------------------------------------------------------------
// UPLOAD ẢNH DÙNG CHUNG (biên lai, sự cố, ảnh phòng)
// ---------------------------------------------------------------------
router.post('/upload/anh', xacThuc, upAnh, asyncHandler(async (req, res) => {
  const file = layFile(req);
  if (!file) throw new LoiApi(400, 'Thiếu tệp ảnh (field: anh)');
  const kq = await luuAnh(file, 'khac');
  res.status(201).json(kq);
}));

module.exports = router;
