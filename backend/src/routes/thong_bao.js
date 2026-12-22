const router = require('express').Router();
const { truyVan } = require('../db');
const { xacThuc } = require('../middleware/auth');
const { asyncHandler } = require('../utils/async');
const { LoiApi } = require('../utils/loi');
const { soNguyen, chuoi } = require('../utils/kiem-tra');
const { LOAI_THONG_BAO } = require('../utils/thong-bao');

// Mọi API dưới đây chỉ trả dữ liệu của chính tài khoản đang đăng nhập.

// GET /thong-bao?chuaDoc=1&loai=&limit= - mới nhất trước
router.get('/', xacThuc, asyncHandler(async (req, res) => {
  const dk = ['tb.nguoi_nhan_id = $1'];
  const ts = [req.nguoiDung.id];

  const chuaDoc = String(req.query.chuaDoc ?? '').trim().toLowerCase();
  if (chuaDoc === '1' || chuaDoc === 'true') dk.push('tb.da_doc = FALSE');

  if (req.query.loai !== undefined && req.query.loai !== '') {
    const loai = chuoi(req.query.loai, { ten: 'Loại thông báo', max: 30 });
    if (!LOAI_THONG_BAO.includes(loai)) {
      throw new LoiApi(400, `Loại thông báo không hợp lệ (chỉ nhận ${LOAI_THONG_BAO.join(', ')})`);
    }
    ts.push(loai);
    dk.push(`tb.loai = $${ts.length}`);
  }

  let limit = 50;
  if (req.query.limit !== undefined && req.query.limit !== '') {
    limit = soNguyen(req.query.limit, { min: 1, max: 200, ten: 'limit' });
  }
  ts.push(limit);

  const r = await truyVan(
    `SELECT tb.*
       FROM thong_bao tb
      WHERE ${dk.join(' AND ')}
      ORDER BY tb.tao_luc DESC, tb.id DESC
      LIMIT $${ts.length}`,
    ts
  );
  res.json(r.rows);
}));

// GET /thong-bao/khong-doc - số lượng + tối đa 20 thông báo chưa đọc mới nhất
router.get('/khong-doc', xacThuc, asyncHandler(async (req, res) => {
  const dem = await truyVan(
    `SELECT count(*)::int AS n FROM thong_bao
      WHERE nguoi_nhan_id = $1 AND da_doc = FALSE`,
    [req.nguoiDung.id]
  );
  const ds = await truyVan(
    `SELECT * FROM thong_bao
      WHERE nguoi_nhan_id = $1 AND da_doc = FALSE
      ORDER BY tao_luc DESC, id DESC
      LIMIT 20`,
    [req.nguoiDung.id]
  );
  res.json({ so_luong: dem.rows[0].n, thong_bao: ds.rows });
}));

// PATCH /thong-bao/doc-tat-ca - đánh dấu đã đọc toàn bộ chưa đọc của mình
router.patch('/doc-tat-ca', xacThuc, asyncHandler(async (req, res) => {
  const r = await truyVan(
    `UPDATE thong_bao
        SET da_doc = TRUE, doc_luc = COALESCE(doc_luc, now())
      WHERE nguoi_nhan_id = $1 AND da_doc = FALSE`,
    [req.nguoiDung.id]
  );
  res.json({ da_doc: r.rowCount });
}));

// PATCH /thong-bao/:id/doc - đánh dấu đã đọc (idempotent), 404 nếu không phải của mình
router.patch('/:id/doc', xacThuc, asyncHandler(async (req, res) => {
  const id = soNguyen(req.params.id, { min: 1, ten: 'Mã thông báo' });
  const r = await truyVan(
    `UPDATE thong_bao
        SET da_doc = TRUE, doc_luc = COALESCE(doc_luc, now())
      WHERE id = $1 AND nguoi_nhan_id = $2
      RETURNING *`,
    [id, req.nguoiDung.id]
  );
  if (!r.rows[0]) throw new LoiApi(404, 'Không tìm thấy thông báo');
  res.json(r.rows[0]);
}));

module.exports = router;
