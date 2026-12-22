// Kiểm thử migration migrations/cai-tien.sql trên PostgreSQL nhúng (PGlite):
//   1) Schema + seed MỚI (schema.sql + seed.sql) -> chạy migration 2 lần:
//      không đổi dữ liệu, không nhân bản ảnh, cột/constraint/index đầy đủ.
//   2) Schema + seed CŨ (bản chụp A15 trong test/fixtures/) -> chạy migration
//      2 lần: giữ nguyên số dòng 11 bảng cũ, điền khu_vuc, backfill anh_phong,
//      nới trạng thái hợp đồng/lịch xem, tạo 3 bảng mới.
// Chạy: npm run test:migration
const fs = require('fs');
const path = require('path');
const { PGlite } = require('@electric-sql/pglite');

const ROOT = path.resolve(__dirname, '..');
const doc = (p) => fs.readFileSync(path.join(ROOT, p), 'utf8');

const BANG_CU = [
  'nguoi_dung', 'khu_tro', 'phong', 'bieu_gia', 'hop_dong', 'chi_so_dien_nuoc',
  'hoa_don', 'chi_tiet_hoa_don', 'thanh_toan', 'bao_su_co', 'lich_xem_phong',
];
const BANG_MOI = ['nguoi_luu_tru', 'anh_phong', 'thong_bao'];
const MONG_DOI_MOI = { nguoi_luu_tru: 6, anh_phong: 60, thong_bao: 0 };

let dem = 0;
let hong = 0;
function kiemTra(ten, dieuKien, chiTiet) {
  dem++;
  if (dieuKien) {
    console.log(`  ĐẠT  ${ten}`);
  } else {
    hong++;
    console.log(`  HỎNG ${ten}${chiTiet !== undefined ? ' -> ' + chiTiet : ''}`);
  }
}

async function demBang(db, dsBang) {
  const cot = dsBang.map((t) => `(SELECT count(*)::int FROM ${t}) AS ${t}`).join(', ');
  const r = await db.query(`SELECT ${cot}`);
  return r.rows[0];
}

async function demAnhDaiDienKhop(db) {
  const r = await db.query(`
    SELECT count(*)::int AS n
      FROM phong p
      LEFT JOIN anh_phong a
             ON a.phong_id = p.id AND a.la_dai_dien AND a.url = p.anh_url
     WHERE p.anh_url IS NOT NULL AND btrim(p.anh_url) <> '' AND a.id IS NULL
  `);
  return r.rows[0].n;
}

async function kiemTraCauTrucMoi(db) {
  const cot = await db.query(`
    SELECT table_name, column_name, data_type, character_maximum_length, is_nullable
      FROM information_schema.columns
     WHERE (table_name = 'khu_tro' AND column_name = 'khu_vuc')
        OR (table_name = 'hop_dong' AND column_name IN
            ('trang_thai', 'ngay_bao_cham_dut', 'ngay_mong_ket_thuc', 'ly_do_cham_dut',
             'nguoi_yeu_cau_id', 'da_ban_giao', 'ban_giao_luc', 'ban_giao_boi'))
        OR (table_name = 'lich_xem_phong' AND column_name IN ('nguoi_dan_id', 'ghi_chu'))
     ORDER BY table_name, column_name
  `);
  const theo = (bang, c) => cot.rows.find((x) => x.table_name === bang && x.column_name === c);
  kiemTra('khu_tro.khu_vuc VARCHAR(80) NOT NULL',
    theo('khu_tro', 'khu_vuc')?.character_maximum_length === 80 && theo('khu_tro', 'khu_vuc')?.is_nullable === 'NO',
    JSON.stringify(theo('khu_tro', 'khu_vuc')));
  kiemTra('hop_dong.trang_thai nới lên VARCHAR(12)',
    theo('hop_dong', 'trang_thai')?.character_maximum_length === 12,
    JSON.stringify(theo('hop_dong', 'trang_thai')));
  const cotHd = ['ngay_bao_cham_dut', 'ngay_mong_ket_thuc', 'ly_do_cham_dut',
    'nguoi_yeu_cau_id', 'da_ban_giao', 'ban_giao_luc', 'ban_giao_boi'];
  kiemTra('hop_dong có đủ 7 cột chấm dứt/bàn giao', cotHd.every((c) => !!theo('hop_dong', c)),
    JSON.stringify(cotHd.filter((c) => !theo('hop_dong', c))));
  const cotLx = await db.query(`
    SELECT column_name FROM information_schema.columns
     WHERE table_name = 'lich_xem_phong' AND column_name IN ('nguoi_dan_id', 'ghi_chu')
  `);
  kiemTra('lich_xem_phong có nguoi_dan_id + ghi_chu', cotLx.rows.length === 2, JSON.stringify(cotLx.rows));

  const rl = await db.query(`
    SELECT table_name FROM information_schema.tables
     WHERE table_schema = 'public' AND table_name IN ('nguoi_luu_tru', 'anh_phong', 'thong_bao')
  `);
  kiemTra('Có đủ 3 bảng mới', rl.rows.length === 3, JSON.stringify(rl.rows));
  const cs = await db.query(`
    SELECT conname FROM pg_constraint
     WHERE conname IN ('hop_dong_trang_thai_ck', 'lich_xem_phong_trang_thai_ck', 'nguoi_luu_tru_cccd_ck')
     ORDER BY conname
  `);
  kiemTra('Có đủ CHECK trạng thái + CCCD', cs.rows.length === 3, JSON.stringify(cs.rows));
  const idx = await db.query(`
    SELECT indexname FROM pg_indexes
     WHERE indexname IN ('uq_nguoi_luu_tru_cccd_dang_o', 'uq_anh_phong_dai_dien', 'idx_khu_tro_khu_vuc')
     ORDER BY indexname
  `);
  kiemTra('Có đủ index khu_vuc + unique CCCD đang ở + unique ảnh đại diện', idx.rows.length === 3,
    JSON.stringify(idx.rows));
}

async function kiemTraRangBuocMoi(db) {
  // CHECK trạng thái hợp đồng mới
  let okTrangThaiHd = true;
  let loiTrangThaiHd = '';
  try {
    await db.query(`INSERT INTO hop_dong (phong_id, nguoi_thue_id, bat_dau, ket_thuc, tien_coc, so_nguoi, trang_thai)
      SELECT phong_id, nguoi_thue_id, bat_dau, ket_thuc, tien_coc, so_nguoi, 'CHO_CHAM_DUT'
        FROM hop_dong LIMIT 1`);
  } catch (e) { okTrangThaiHd = false; loiTrangThaiHd = e.message; }
  kiemTra('hop_dong chấp nhận trạng thái CHO_CHAM_DUT', okTrangThaiHd, loiTrangThaiHd);

  let okLx = true;
  let loiLx = '';
  try {
    await db.query(`INSERT INTO lich_xem_phong (phong_id, khach_id, thoi_gian, trang_thai)
      SELECT phong_id, khach_id, thoi_gian, 'DA_XEM' FROM lich_xem_phong LIMIT 1`);
  } catch (e) { okLx = false; loiLx = e.message; }
  kiemTra('lich_xem_phong chấp nhận trạng thái DA_XEM', okLx, loiLx);

  let maCccd = '';
  try {
    await db.query(`INSERT INTO nguoi_luu_tru (nguoi_thue_id, phong_id, nhom_khai, hinh_thuc, vai_tro, ho_ten, cccd)
      SELECT id, (SELECT id FROM phong LIMIT 1), 'mig-cccd-8', 'O_GHEP', 'BAN_THAN', 'CCCD Tám Số', '12345678'
        FROM nguoi_dung WHERE vai_tro = 'NGUOI_THUE' LIMIT 1`);
  } catch (e) { maCccd = e.code || e.message; }
  kiemTra('nguoi_luu_tru từ chối CCCD 8 số', maCccd === '23514', maCccd);

  const nd = (await db.query(`SELECT id FROM nguoi_dung WHERE vai_tro = 'NGUOI_THUE' ORDER BY id LIMIT 1`)).rows[0].id;
  const ph = (await db.query('SELECT id FROM phong ORDER BY id LIMIT 1')).rows[0].id;
  let maTrung = '';
  await db.query(`INSERT INTO nguoi_luu_tru (nguoi_thue_id, phong_id, nhom_khai, hinh_thuc, vai_tro, ho_ten, cccd)
    VALUES ($1, $2, 'mig-trung-1', 'O_GHEP', 'BAN_THAN', 'Người Một', '079090000901')`, [nd, ph]);
  try {
    await db.query(`INSERT INTO nguoi_luu_tru (nguoi_thue_id, phong_id, nhom_khai, hinh_thuc, vai_tro, ho_ten, cccd)
      VALUES ($1, $2, 'mig-trung-2', 'O_GHEP', 'BAN_THAN', 'Người Hai', '079090000901')`, [nd, ph]);
  } catch (e) { maTrung = e.code || e.message; }
  kiemTra('Partial unique index chặn trùng CCCD đang ở', maTrung === '23505', maTrung);

  let loiDaiDienTrung = '';
  const anh = (await db.query('SELECT id FROM anh_phong LIMIT 1')).rows[0].id;
  const phAnh = (await db.query('SELECT phong_id FROM anh_phong WHERE id = $1', [anh])).rows[0].phong_id;
  try {
    await db.query(`INSERT INTO anh_phong (phong_id, url, la_dai_dien, thu_tu)
      SELECT $1, url, TRUE, 2 FROM anh_phong WHERE id = $2`, [phAnh, anh]);
  } catch (e) { loiDaiDienTrung = e.code || e.message; }
  kiemTra('Unique index chỉ cho 1 ảnh đại diện / phòng', loiDaiDienTrung === '23505', loiDaiDienTrung);
}

async function kiemTraMigration(schemaPath, seedPath, { coBangMoi }) {
  const db = new PGlite();
  try {
    await db.exec(doc(schemaPath));
    await db.exec(doc(seedPath));
    const truoc = await demBang(db, BANG_CU);
    console.log('    Số dòng 11 bảng cũ trước migration:', JSON.stringify(truoc));

    // Cột khu_vuc (nếu schema cũ chưa có) phải được migration điền đủ
    const migration = doc('migrations/cai-tien.sql');
    await db.exec(migration);
    const sau1 = await demBang(db, BANG_CU);
    const moc = await db.query(`SELECT id, ten, khu_vuc FROM khu_tro ORDER BY id LIMIT 3`);
    const khuMong = { 1: 'Bình Thạnh', 2: 'Thủ Đức', 3: 'Gò Vấp' };
    kiemTra('khu_vuc 3 khu mẫu: Bình Thạnh, Thủ Đức, Gò Vấp',
      moc.rows.length === 3 && moc.rows.every((k) => khuMong[k.id] === k.khu_vuc),
      JSON.stringify(moc.rows));
    const rong = await db.query(`
      SELECT count(*)::int AS n FROM khu_tro WHERE khu_vuc IS NULL OR btrim(khu_vuc) = ''
    `);
    kiemTra('Không còn khu nào khu_vuc rỗng', rong.rows[0].n === 0, JSON.stringify(rong.rows[0]));

    const anh = await db.query(`
      SELECT count(*) FILTER (WHERE la_dai_dien)::int AS dai_dien,
             count(*)::int AS tong
        FROM anh_phong
    `);
    kiemTra('Backfill anh_phong: mỗi phòng có anh_url có đúng 1 ảnh đại diện',
      await demAnhDaiDienKhop(db) === 0 && anh.rows[0].dai_dien >= 1,
      JSON.stringify(anh.rows[0]));
    const anhTrung = await db.query(`
      SELECT count(*)::int AS n FROM (
        SELECT phong_id FROM anh_phong GROUP BY phong_id HAVING count(*) > 1
      ) x
    `);
    kiemTra('Backfill không nhân bản ảnh theo phòng', anhTrung.rows[0].n === 0, JSON.stringify(anhTrung.rows[0]));

    // Chạy lại lần 2: idempotent
    await db.exec(migration);
    const sau2 = await demBang(db, BANG_CU);
    const anh2 = await db.query(`SELECT count(*)::int AS n FROM anh_phong`);
    kiemTra('Migration chạy lần 2 không lỗi và không đổi số dòng 11 bảng cũ',
      JSON.stringify(sau1) === JSON.stringify(sau2), JSON.stringify({ sau1, sau2 }));
    kiemTra('Migration giữ nguyên dữ liệu cũ (11 bảng)',
      JSON.stringify(truoc) === JSON.stringify(sau2), JSON.stringify({ truoc, sau: sau2 }));
    kiemTra('Migration lần 2 không thêm ảnh phòng',
      anh2.rows[0].n === anh.rows[0].tong, JSON.stringify({ lan1: anh.rows[0].tong, lan2: anh2.rows[0].n }));

    await kiemTraCauTrucMoi(db);
    if (coBangMoi) {
      const rm = await demBang(db, BANG_MOI);
      kiemTra('Dữ liệu mẫu 3 bảng mới còn nguyên sau migration',
        JSON.stringify(rm) === JSON.stringify(MONG_DOI_MOI), JSON.stringify(rm));
    }
    await kiemTraRangBuocMoi(db);
  } finally {
    await db.close();
  }
}

(async () => {
  console.log('=== 1. Schema + seed mới, chạy migration 2 lần ===');
  await kiemTraMigration('schema.sql', 'seed.sql', { coBangMoi: true });
  console.log('=== 2. Schema + seed cũ A15, chạy migration 2 lần ===');
  await kiemTraMigration('test/fixtures/schema-a15.sql', 'test/fixtures/seed-a15.sql', { coBangMoi: false });

  console.log(`\n=== KET QUA MIGRATION: ${dem - hong}/${dem} dat, ${hong} hong ===`);
  if (hong > 0) process.exit(1);
})().catch((e) => {
  console.error('LOI migration test:', e);
  process.exit(1);
});
