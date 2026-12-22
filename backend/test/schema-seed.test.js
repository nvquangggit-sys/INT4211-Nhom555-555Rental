// Kiểm tra schema.sql + seed.sql chạy sạch trên PostgreSQL nhúng (PGlite)
// và đủ số lượng dữ liệu mẫu tối thiểu theo đề.
// Chạy: npm run test:sql
const fs = require('fs');
const path = require('path');
const { PGlite } = require('@electric-sql/pglite');

const MONG_DOI = {
  phong: 60,
  hop_dong: 45,
  chi_so: 315,
  hoa_don: 270,
  chi_tiet: 1350,
  nguoi_thue: 45,
};

(async () => {
  const root = path.resolve(__dirname, '..');
  const db = new PGlite();
  for (const f of ['schema.sql', 'seed.sql']) {
    const sql = fs.readFileSync(path.join(root, f), 'utf8');
    console.log('=== chay ' + f + ' ===');
    const res = await db.exec(sql);
    if (res && res.length) {
      for (const r of res) {
        if (r.rows && r.rows.length) console.log(JSON.stringify(r.rows));
      }
    }
    console.log('OK ' + f);
  }
  const check = await db.query(`
    SELECT
      (SELECT count(*) FROM phong)::int AS phong,
      (SELECT count(*) FROM hop_dong)::int AS hop_dong,
      (SELECT count(*) FROM chi_so_dien_nuoc)::int AS chi_so,
      (SELECT count(*) FROM hoa_don)::int AS hoa_don,
      (SELECT count(*) FROM chi_tiet_hoa_don)::int AS chi_tiet,
      (SELECT count(*) FROM hoa_don WHERE trang_thai='QUA_HAN')::int AS qua_han,
      (SELECT count(*) FROM hoa_don WHERE trang_thai<>'DA_THU')::int AS con_no,
      (SELECT count(*) FROM nguoi_dung WHERE vai_tro='NGUOI_THUE')::int AS nguoi_thue
  `);
  console.log(check.rows[0]);
  const anomaly = await db.query(`
    WITH x AS (
      SELECT cs.phong_id, cs.thang, (cs.dien_cuoi-cs.dien_dau) AS tt,
        (SELECT avg(dien_cuoi-dien_dau) FROM (
            SELECT dien_cuoi, dien_dau FROM chi_so_dien_nuoc c2
            WHERE c2.phong_id=cs.phong_id AND c2.thang<cs.thang
            ORDER BY c2.thang DESC LIMIT 3
        ) t) AS tb
      FROM chi_so_dien_nuoc cs
    )
    SELECT count(*)::int AS so_phong_bat_thuong FROM x
    WHERE tb > 0 AND tt > tb*1.5
  `);
  console.log(anomaly.rows[0]);
  const sample = await db.query(`
    SELECT hd.id, hd.thang, hd.tong_tien, hd.da_thu, hd.trang_thai, hd.han_thanh_toan,
           (SELECT count(*) FROM chi_tiet_hoa_don ct WHERE ct.hoa_don_id=hd.id)::int AS so_khoan
    FROM hoa_don hd ORDER BY hd.id LIMIT 3
  `);
  console.log(sample.rows);
  const caiTien = await db.query(`
    SELECT
      (SELECT count(*) FROM khu_tro WHERE khu_vuc IS NULL OR btrim(khu_vuc) = '')::int AS khu_thieu_vuc,
      (SELECT count(*) FROM khu_tro WHERE khu_vuc IN ('Bình Thạnh','Thủ Đức','Gò Vấp'))::int AS khu_du_3_vuc,
      (SELECT count(*) FROM anh_phong)::int AS anh_phong,
      (SELECT count(*) FROM anh_phong WHERE la_dai_dien)::int AS anh_dai_dien,
      (SELECT count(*) FROM phong p WHERE p.anh_url IS NOT NULL AND NOT EXISTS
        (SELECT 1 FROM anh_phong a WHERE a.phong_id = p.id AND a.la_dai_dien AND a.url = p.anh_url))::int AS anh_lech,
      (SELECT count(*) FROM nguoi_luu_tru)::int AS luu_tru,
      (SELECT count(*) FROM nguoi_luu_tru WHERE trang_thai = 'CHO_DUYET')::int AS luu_tru_cho,
      (SELECT count(*) FROM thong_bao)::int AS thong_bao
  `);
  console.log(caiTien.rows[0]);
  const ct = caiTien.rows[0];
  const saiCt = [];
  if (ct.khu_thieu_vuc !== 0) saiCt.push('có khu thiếu khu_vuc');
  if (ct.khu_du_3_vuc !== 3) saiCt.push('3 khu mẫu phải có khu_vuc Bình Thạnh/Thủ Đức/Gò Vấp');
  if (ct.anh_phong !== 60 || ct.anh_dai_dien !== 60 || ct.anh_lech !== 0) saiCt.push('60 ảnh phòng đại diện phải khớp phong.anh_url');
  if (ct.luu_tru !== 6 || ct.luu_tru_cho !== 3) saiCt.push('phải có 6 dòng lưu trú mẫu, 3 dòng CHO_DUYET');
  if (ct.thong_bao !== 0) saiCt.push('thong_bao phải trống sau seed');
  if (saiCt.length) {
    console.error('SAI DU LIEU CAI TIEN:', saiCt.join('; '));
    process.exitCode = 1;
  }

  const sai = Object.entries(MONG_DOI).filter(([k, v]) => Number(check.rows[0][k]) !== v);
  if (sai.length) {
    console.error('SAI SO LUONG:', sai.map(([k, v]) => `${k} mong doi ${v}, thuc te ${check.rows[0][k]}`).join('; '));
    process.exitCode = 1;
  } else if (!saiCt.length) {
    console.log('=== KET QUA: schema.sql + seed.sql dat, du so luong ===');
  }
  await db.close();
})().catch((e) => { console.error('LOI:', e); process.exit(1); });
