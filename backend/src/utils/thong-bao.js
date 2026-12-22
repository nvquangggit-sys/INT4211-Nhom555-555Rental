const { LoiApi } = require('./loi');

// Các loại thông báo trong ứng dụng (polling, chưa dùng FCM).
const LOAI_THONG_BAO = ['LUU_TRU', 'LICH_XEM', 'THANH_TOAN', 'SU_CO', 'HOP_DONG'];

function chuanHoaTieuDe(tieuDe) {
  const s = String(tieuDe || '').trim();
  if (!s) throw new LoiApi(500, 'Thiếu tiêu đề thông báo');
  return s.slice(0, 150);
}

function chuanHoaNoiDung(noiDung) {
  const s = String(noiDung || '').trim();
  if (!s) throw new LoiApi(500, 'Thiếu nội dung thông báo');
  return s;
}

function dsBoQua(boQua) {
  // Chấp nhận cả id đơn, mảng id và mảng lồng (VD: [id, [id1, id2]]).
  const arr = (Array.isArray(boQua) ? boQua : [boQua]).flat(Infinity);
  return new Set(arr.filter((x) => x !== undefined && x !== null).map(Number));
}

// Người nhận mặc định của một khu: chủ trọ sở hữu khu + mọi tài khoản QUAN_LY.
// Trả về danh sách id không trùng.
async function nguoiNhanTheoKhu(q, khuTroId) {
  const r = await q(
    `SELECT k.chu_tro_id AS id
       FROM khu_tro k
      WHERE k.id = $1
     UNION
     SELECT nd.id
       FROM nguoi_dung nd
      WHERE nd.vai_tro = 'QUAN_LY'`,
    [khuTroId]
  );
  return [...new Set(r.rows.map((x) => Number(x.id)).filter((id) => Number.isInteger(id) && id > 0))];
}

// Tạo thông báo cho nhiều người nhận trong cùng giao dịch.
// q là hàm query (VD: (sql, params) => client.query(sql, params)).
async function taoThongBaoNhieu(q, nguoiNhanIds, { loai, tieuDe, noiDung, doiTuongId = null } = {}) {
  if (!LOAI_THONG_BAO.includes(loai)) {
    throw new LoiApi(500, `Loại thông báo không hợp lệ: ${loai}`);
  }
  const ids = [...new Set((nguoiNhanIds || [])
    .map((x) => Number(x))
    .filter((id) => Number.isInteger(id) && id > 0))];
  if (ids.length === 0) return 0;

  const td = chuanHoaTieuDe(tieuDe);
  const nd = chuanHoaNoiDung(noiDung);
  for (const id of ids) {
    await q(
      `INSERT INTO thong_bao (nguoi_nhan_id, loai, tieu_de, noi_dung, doi_tuong_id)
       VALUES ($1, $2, $3, $4, $5)`,
      [id, loai, td, nd, doiTuongId]
    );
  }
  return ids.length;
}

// Tạo một thông báo cho một người nhận (bỏ qua nếu nằm trong danh sách loại trừ).
async function taoThongBao(q, { nguoiNhanId, boQuaNguoiDungId, boQuaNguoiDungIds, ...conLai } = {}) {
  const boQua = dsBoQua([boQuaNguoiDungId, boQuaNguoiDungIds]);
  if (boQua.has(Number(nguoiNhanId))) return 0;
  return taoThongBaoNhieu(q, [nguoiNhanId], conLai);
}

// Gửi thông báo cho toàn bộ người nhận mặc định của khu (chủ trọ + QUAN_LY),
// có thể loại trừ người vừa thao tác để không tự báo cho chính mình.
async function taoThongBaoKhu(q, khuTroId, { boQuaNguoiDungId, boQuaNguoiDungIds, ...conLai } = {}) {
  const ids = await nguoiNhanTheoKhu(q, khuTroId);
  const boQua = dsBoQua([boQuaNguoiDungId, boQuaNguoiDungIds]);
  return taoThongBaoNhieu(q, ids.filter((id) => !boQua.has(id)), conLai);
}

module.exports = {
  LOAI_THONG_BAO,
  nguoiNhanTheoKhu,
  taoThongBao,
  taoThongBaoNhieu,
  taoThongBaoKhu,
};
