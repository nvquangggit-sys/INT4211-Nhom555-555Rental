// Kiểm thử end-to-end backend trên PostgreSQL nhúng (PGlite).
// Chạy: npm run test:api  (cần devDependencies @electric-sql/pglite*)
// Script tự chạy schema.sql + seed.sql, mở socket PostgreSQL, khởi động Express
// trên cổng test rồi gọi API thật bằng fetch.
const fs = require('fs');
const path = require('path');
const { PGlite } = require('@electric-sql/pglite');
const { PGLiteSocketServer } = require('@electric-sql/pglite-socket');

const ROOT = path.resolve(__dirname, '..');
const PORT_DB = Number(process.env.TEST_PG_PORT || 55432);
const PORT_API = Number(process.env.TEST_API_PORT || 3100);

let dem = 0, dat = 0, hong = 0;
const ketQua = [];
function ok(ten) { dem++; dat++; ketQua.push(`  ĐẠT  ${ten}`); }
function loi(ten, chiTiet) { dem++; hong++; ketQua.push(`  HỎNG ${ten}${chiTiet ? ' -> ' + chiTiet : ''}`); }

async function goi(method, duongDan, { token, body, headers } = {}) {
  const h = { ...(headers || {}) };
  if (token) h.Authorization = `Bearer ${token}`;
  let payload = body;
  if (body && !(body instanceof FormData)) {
    h['Content-Type'] = 'application/json';
    payload = JSON.stringify(body);
  }
  const res = await fetch(`http://127.0.0.1:${PORT_API}${duongDan}`, { method, headers: h, body: payload });
  const text = await res.text();
  let json = null;
  try { json = text ? JSON.parse(text) : null; } catch (_) { json = text; }
  return { status: res.status, body: json, headers: res.headers };
}

function kiemTra(ten, dieuKien, chiTiet) {
  if (dieuKien) ok(ten);
  else loi(ten, typeof chiTiet === 'function' ? chiTiet() : chiTiet);
}

(async () => {
  const db = new PGlite();
  await db.exec(fs.readFileSync(path.join(ROOT, 'schema.sql'), 'utf8'));
  await db.exec(fs.readFileSync(path.join(ROOT, 'seed.sql'), 'utf8'));

  const server = new PGLiteSocketServer({ db, port: PORT_DB, host: '127.0.0.1', maxConnections: 5 });
  await server.start();

  process.env.DATABASE_URL = `postgresql://postgres:postgres@127.0.0.1:${PORT_DB}/postgres`;
  process.env.PGSSL = 'false';
  process.env.JWT_SECRET = 'chuoi_bi_mat_test_nhom_555_toi_thieu_32_ky_tu';
  process.env.NODE_ENV = 'test';
  process.env.PGPOOL_MAX = '1';
  process.env.PUBLIC_BASE_URL = `http://127.0.0.1:${PORT_API}`;

  const app = require(path.join(ROOT, 'src', 'index.js'));
  const httpServer = await new Promise((resolve) => {
    const s = app.listen(PORT_API, () => resolve(s));
  });

  const { Client } = require('pg');
  const client = new Client({ connectionString: process.env.DATABASE_URL, ssl: false });
  await client.connect();

  try {
    console.log('=== BẮT ĐẦU KIỂM THỬ API ===');

    // 1. Health
    let r = await goi('GET', '/health');
    kiemTra('GET /health trả 200 và db ok', r.status === 200 && r.body.db === 'ok', () => JSON.stringify(r.body));

    // 2. Đăng nhập
    r = await goi('POST', '/auth/dang-nhap', { body: { email: 'chutro@555rental.vn', matKhau: '123456' } });
    kiemTra('Đăng nhập chủ trọ trả 200 + token', r.status === 200 && r.body.token && r.body.nguoiDung.vai_tro === 'CHU_TRO', () => JSON.stringify(r.body));
    const admin = r.body.token;
    const adminId = r.body.nguoiDung.id;

    r = await goi('POST', '/auth/dang-nhap', { body: { email: 'quanly@555rental.vn', matKhau: '123456' } });
    kiemTra('Đăng nhập quản lý trả 200', r.status === 200 && r.body.token, () => JSON.stringify(r.body));
    const quanLy = r.body.token;
    const quanLyId = r.body.nguoiDung.id;
    const quanLyTen = r.body.nguoiDung.ho_ten;

    r = await goi('POST', '/auth/dang-nhap', { body: { email: 'nguoithue01@555rental.vn', matKhau: '123456' } });
    kiemTra('Đăng nhập người thuê 01 trả 200', r.status === 200 && r.body.token, () => JSON.stringify(r.body));
    const tenant = r.body.token;
    const tenantId = r.body.nguoiDung.id;

    r = await goi('POST', '/auth/dang-nhap', { body: { email: 'chutro@555rental.vn', matKhau: 'sai_mat_khau' } });
    kiemTra('Sai mật khẩu trả 401', r.status === 401, () => JSON.stringify(r.body));

    r = await goi('GET', '/auth/toi');
    kiemTra('GET /auth/toi không token trả 401', r.status === 401, () => JSON.stringify(r.body));

    r = await goi('GET', '/auth/toi', { token: admin });
    kiemTra('GET /auth/toi có token trả đúng hồ sơ', r.status === 200 && r.body.email === 'chutro@555rental.vn', () => JSON.stringify(r.body));

    // Token ký bằng thuật toán khác HS256 phải bị từ chối (chống alg confusion)
    const jwtLib = require('jsonwebtoken');
    const tokenHS512 = jwtLib.sign({ id: adminId, vaiTro: 'CHU_TRO' }, process.env.JWT_SECRET, { algorithm: 'HS512' });
    r = await goi('GET', '/auth/toi', { token: tokenHS512 });
    kiemTra('Token ký HS512 bị từ chối 401', r.status === 401, () => JSON.stringify(r.body));

    // 3. Phân quyền
    r = await goi('GET', '/khu-tro', { token: tenant });
    kiemTra('Người thuê gọi /khu-tro trả 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('GET', '/nguoi-dung?vaiTro=NGUOI_THUE', { token: tenant });
    kiemTra('Người thuê gọi /nguoi-dung trả 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('GET', '/nguoi-dung?vaiTro=NGUOI_THUE', { token: admin });
    kiemTra('Chủ trọ lấy 45 người thuê, không lộ mật khẩu', r.status === 200 && r.body.length === 45 && !('mat_khau_hash' in (r.body[0] || {})), () => JSON.stringify(r.body && r.body[0]));

    r = await goi('GET', '/khu-tro', { token: admin });
    kiemTra('Chủ trọ thấy 3 khu trọ', r.status === 200 && r.body.length === 3, () => JSON.stringify(r.body));

    r = await goi('GET', '/khu-tro', { token: quanLy });
    kiemTra('Quản lý xem được khu trọ', r.status === 200 && r.body.length === 3, () => JSON.stringify(r.body));

    // 4. Tìm phòng công khai
    r = await goi('GET', '/phong?trangThai=TRONG');
    kiemTra('GET /phong?trangThai=TRONG trả 9 phòng', r.status === 200 && r.body.length === 9, () => JSON.stringify(r.body && r.body.length));

    r = await goi('GET', '/phong?khuVuc=Th%E1%BB%A7%20%C4%90%E1%BB%A9c');
    kiemTra('Lọc theo khu vực Thủ Đức trả 3 phòng trống', r.status === 200 && r.body.length === 3, () => JSON.stringify(r.body));

    r = await goi('GET', '/phong?giaTu=2500000&giaDen=3000000&trangThai=ALL');
    kiemTra('Lọc khoảng giá trả danh sách', r.status === 200 && Array.isArray(r.body), () => JSON.stringify(r.body));

    r = await goi('GET', "/phong?khuVuc=%27%3B%20DROP%20TABLE%20phong%3B%20--");
    const conBang = await client.query("SELECT count(*)::int AS n FROM information_schema.tables WHERE table_name='phong'");
    kiemTra('Thử SQL injection không làm mất bảng phong', r.status === 200 && conBang.rows[0].n === 1, () => JSON.stringify(r.body));

    r = await goi('GET', '/phong?dienTichTu=abc');
    kiemTra('Lọc diện tích không phải số trả 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('GET', '/phong?dienTichTu=25&dienTichDen=20&trangThai=ALL');
    kiemTra('Lọc khoảng diện tích hợp lệ trả 200', r.status === 200 && Array.isArray(r.body), () => JSON.stringify(r.body));

    r = await goi('GET', '/phong?limit=-5');
    kiemTra('limit âm được kẹp về 1, không trả 500', r.status === 200 && Array.isArray(r.body) && r.body.length === 1, () => JSON.stringify(r.body && r.body.length));

    r = await goi('GET', '/phong/16');
    kiemTra('GET /phong/:id công khai trả chi tiết phòng', r.status === 200 && r.body.so_phong === '116', () => JSON.stringify(r.body));

    // 5. Hợp đồng + phòng
    r = await goi('GET', '/hop-dong', { token: admin });
    kiemTra('GET /hop-dong trả 45 hợp đồng', r.status === 200 && r.body.length === 45, () => JSON.stringify(r.body && r.body.length));

    r = await goi('POST', '/hop-dong', {
      token: admin,
      body: { phong_id: 16, nguoi_thue_id: tenantId, bat_dau: '2026-11-01', ket_thuc: '2027-11-01', tien_coc: 3000000, so_nguoi: 2 },
    });
    kiemTra('POST /hop-dong tạo hợp đồng cho phòng trống trả 201', r.status === 201 && r.body.trang_thai === 'HIEU_LUC' && r.body.ten_khu, () => JSON.stringify(r.body));
    const hopDongMoi = r.body.id;

    r = await goi('POST', '/hop-dong', {
      token: admin,
      body: { phong_id: 16, nguoi_thue_id: tenantId, bat_dau: '2026-11-01', ket_thuc: '2027-11-01', tien_coc: 3000000, so_nguoi: 2 },
    });
    kiemTra('Tạo hợp đồng trùng phòng đã thuê trả 409', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('POST', '/hop-dong', {
      token: admin,
      body: { phong_id: 17, nguoi_thue_id: tenantId, bat_dau: '2026-11-01', ket_thuc: '2027-11-01', tien_coc: 3000000, so_nguoi: 99 },
    });
    kiemTra('Số người vượt sức chứa trả 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('DELETE', '/phong/16', { token: admin });
    kiemTra('Xóa phòng đang có hợp đồng trả 409', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/hop-dong/${hopDongMoi}`, { token: admin, body: { trang_thai: 'DA_HUY' } });
    kiemTra('Hủy hợp đồng trả 200', r.status === 200 && r.body.trang_thai === 'DA_HUY', () => JSON.stringify(r.body));

    const p16 = await client.query('SELECT trang_thai FROM phong WHERE id=16');
    kiemTra('Hủy hợp đồng trả phòng về TRONG', p16.rows[0].trang_thai === 'TRONG', () => p16.rows[0].trang_thai);

    r = await goi('PATCH', `/hop-dong/${hopDongMoi}`, { token: admin, body: { trang_thai: 'HIEU_LUC' } });
    kiemTra('Không kích hoạt lại hợp đồng đã hủy (409)', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/hop-dong/${hopDongMoi}`, { token: admin, body: { ket_thuc: '2026-10-01' } });
    kiemTra('Sửa ngày kết thúc trước ngày bắt đầu trả 400', r.status === 400, () => JSON.stringify(r.body));

    const p16Sau = await client.query('SELECT trang_thai FROM phong WHERE id=16');
    kiemTra('Thao tác hợp đồng lỗi không đổi trạng thái phòng', p16Sau.rows[0].trang_thai === 'TRONG', () => p16Sau.rows[0].trang_thai);

    r = await goi('DELETE', '/khu-tro/1', { token: admin });
    kiemTra('Xóa khu còn phòng trả 409', r.status === 409, () => JSON.stringify(r.body));

    // 6. Biểu giá
    r = await goi('PATCH', '/bieu-gia/1', { token: quanLy, body: { gia_dien: 4000 } });
    kiemTra('Quản lý sửa biểu giá trả 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('PATCH', '/bieu-gia/1', { token: admin, body: { gia_dien: 3900 } });
    kiemTra('Chủ trọ sửa biểu giá trả 200', r.status === 200 && r.body.gia_dien === 3900, () => JSON.stringify(r.body));

    // 7. Chỉ số điện nước
    const phong1 = await client.query(
      `SELECT * FROM chi_so_dien_nuoc WHERE phong_id=1 ORDER BY thang DESC LIMIT 1`);
    const truoc1 = phong1.rows[0];
    const thangNay = (await client.query(`SELECT to_char(CURRENT_DATE,'YYYY-MM') AS t`)).rows[0].t;

    r = await goi('POST', '/chi-so-dien-nuoc', {
      token: admin,
      body: { phong_id: 1, thang: thangNay, dien_cuoi: truoc1.dien_cuoi + 330, nuoc_cuoi: truoc1.nuoc_cuoi + 9 },
    });
    kiemTra('Ghi chỉ số tháng hiện tại trả 201', r.status === 201, () => JSON.stringify(r.body));
    kiemTra('Chỉ số tự lấy đầu kỳ từ tháng trước', r.body && r.body.chi_so && r.body.chi_so.dien_dau === truoc1.dien_cuoi, () => JSON.stringify(r.body && r.body.chi_so));
    kiemTra('Có cảnh báo điện tăng vọt', r.body && r.body.canh_bao && r.body.canh_bao.loai === 'DIEN_TANG_VOT', () => JSON.stringify(r.body && r.body.canh_bao));

    r = await goi('POST', '/chi-so-dien-nuoc', {
      token: admin,
      body: { phong_id: 1, thang: thangNay, dien_cuoi: truoc1.dien_cuoi + 400, nuoc_cuoi: truoc1.nuoc_cuoi + 9 },
    });
    kiemTra('Ghi trùng tháng trả 409', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('POST', '/chi-so-dien-nuoc', {
      token: admin,
      body: { phong_id: 2, thang: thangNay, dien_cuoi: 10, nuoc_cuoi: 10 },
    });
    kiemTra('Chỉ số cuối < đầu trả 400 đúng trường', r.status === 400 && r.body.chi_tiet && r.body.chi_tiet.truong === 'dien_cuoi', () => JSON.stringify(r.body));

    // 8. Phát hành hóa đơn hàng loạt
    // Thêm chỉ số tháng hiện tại cho 15 phòng khu 2 bằng SQL để test bulk
    await client.query(
      `INSERT INTO chi_so_dien_nuoc (phong_id, thang, dien_dau, dien_cuoi, nuoc_dau, nuoc_cuoi, ghi_boi)
       SELECT cs.phong_id, $1::char(7), cs.dien_cuoi, cs.dien_cuoi + 100 + (cs.phong_id % 30), cs.nuoc_cuoi, cs.nuoc_cuoi + 6, 1
         FROM chi_so_dien_nuoc cs
         JOIN phong p ON p.id = cs.phong_id
        WHERE p.khu_tro_id = 2
          AND cs.thang = to_char(CURRENT_DATE - interval '1 month', 'YYYY-MM')`,
      [thangNay]
    );

    r = await goi('POST', `/hoa-don/phat-hanh?thang=${thangNay}`, { token: admin });
    kiemTra('Phát hành thiếu khuTro trả 400 với thông báo rõ', r.status === 400 && /khuTro/.test(r.body.loi || ''), () => JSON.stringify(r.body));

    r = await goi('POST', `/hoa-don/phat-hanh?thang=${thangNay}&khuTro=2`, { token: admin });
    kiemTra('Phát hành hóa đơn khu 2 tạo 15 hóa đơn', r.status === 201 && r.body.so_hoa_don_da_tao === 15, () => JSON.stringify(r.body && { tao: r.body.so_hoa_don_da_tao, thieu: r.body.thieu_chi_so, bo: r.body.bo_qua }));
    kiemTra('Phát hành có cảnh báo bất thường', r.body && Array.isArray(r.body.canh_bao_bat_thuong), () => JSON.stringify(r.body && r.body.canh_bao_bat_thuong));
    const hoaDonMoi = r.body.da_tao && r.body.da_tao[0];

    r = await goi('POST', `/hoa-don/phat-hanh?thang=${thangNay}&khuTro=2`, { token: admin });
    kiemTra('Phát hành lần 2 bỏ qua 15 hóa đơn cũ (không nhân đôi)', r.status === 201 && r.body.so_hoa_don_da_tao === 0 && r.body.bo_qua.length === 15, () => JSON.stringify({ tao: r.body.so_hoa_don_da_tao, bo: r.body.bo_qua.length }));

    r = await goi('POST', `/hoa-don/phat-hanh?thang=${thangNay}&khuTro=1`, { token: tenant });
    kiemTra('Người thuê phát hành hóa đơn trả 403', r.status === 403, () => JSON.stringify(r.body));

    // Kiểm tra hóa đơn mới có đủ 5 khoản và tổng đúng
    const ct = await client.query('SELECT * FROM chi_tiet_hoa_don WHERE hoa_don_id=$1 ORDER BY id', [hoaDonMoi.hoa_don_id]);
    const tongCt = ct.rows.reduce((s, x) => s + Number(x.thanh_tien), 0);
    kiemTra('Hóa đơn mới có đủ 5 khoản', ct.rows.length === 5, () => JSON.stringify(ct.rows));
    kiemTra('Tổng chi tiết bằng tong_tien hóa đơn', tongCt === hoaDonMoi.tong_tien, () => `${tongCt} vs ${hoaDonMoi.tong_tien}`);

    r = await goi('GET', `/hoa-don/${hoaDonMoi.hoa_don_id}`, { token: admin });
    kiemTra('GET chi tiết hóa đơn có chi_tiet + chi_so', r.status === 200 && r.body.chi_tiet.length === 5 && r.body.chi_so, () => JSON.stringify(r.body && Object.keys(r.body)));

    // 9. Hóa đơn + công nợ
    r = await goi('GET', '/hoa-don', { token: admin });
    kiemTra('GET /hoa-don trả 270+ hóa đơn', r.status === 200 && r.body.length >= 270, () => JSON.stringify(r.body && r.body.length));

    r = await goi('GET', '/hoa-don?quaHan=10', { token: admin });
    kiemTra('Lọc phòng nợ quá 10 ngày trả >= 8 hóa đơn', r.status === 200 && r.body.length >= 8, () => JSON.stringify(r.body && r.body.length));

    r = await goi('GET', '/hoa-don', { token: tenant });
    kiemTra('Người thuê gọi danh sách hóa đơn admin trả 403', r.status === 403, () => JSON.stringify(r.body));

    // 10. Thanh toán
    const pending = await client.query('SELECT * FROM thanh_toan WHERE xac_nhan_boi IS NULL ORDER BY id LIMIT 1');
    const tt = pending.rows[0];

    // Test rollback: ép trigger lỗi khi cập nhật hóa đơn, xác nhận phải hoàn nguyên
    await client.query(
      `CREATE OR REPLACE FUNCTION chan_cap_nhat_hoa_don() RETURNS trigger AS $$
       BEGIN RAISE EXCEPTION 'loi test rollback'; END; $$ LANGUAGE plpgsql`
    );
    await client.query(
      'CREATE TRIGGER test_rollback BEFORE UPDATE ON hoa_don FOR EACH ROW EXECUTE FUNCTION chan_cap_nhat_hoa_don()'
    );
    // Lỗi này là chủ đích của ca kiểm thử, tạm ẩn log lỗi của server cho sạch kết quả.
    const gocConsoleError = console.error;
    console.error = () => {};
    r = await goi('PATCH', `/thanh-toan/${tt.id}/xac-nhan`, { token: admin });
    console.error = gocConsoleError;
    kiemTra('Lỗi giữa transaction xác nhận thanh toán trả 500', r.status === 500, () => JSON.stringify(r.body));
    const ttSauRollback = await client.query('SELECT xac_nhan_boi FROM thanh_toan WHERE id=$1', [tt.id]);
    kiemTra('Rollback giữ nguyên giao dịch chưa xác nhận', ttSauRollback.rows[0].xac_nhan_boi === null, () => JSON.stringify(ttSauRollback.rows[0]));
    await client.query('DROP TRIGGER test_rollback ON hoa_don');

    r = await goi('PATCH', `/thanh-toan/${tt.id}/xac-nhan`, { token: admin });
    kiemTra('Xác nhận thanh toán trả 200', r.status === 200 && r.body.thanh_toan.xac_nhan_boi === adminId, () => JSON.stringify(r.body));
    const hdSau = await client.query('SELECT da_thu, tong_tien, trang_thai FROM hoa_don WHERE id=$1', [tt.hoa_don_id]);
    kiemTra('Xác nhận cộng đúng tiền vào hóa đơn', hdSau.rows[0].da_thu >= tt.so_tien, () => JSON.stringify(hdSau.rows[0]));

    r = await goi('PATCH', `/thanh-toan/${tt.id}/xac-nhan`, { token: admin });
    kiemTra('Xác nhận lần 2 trả 409', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('GET', '/hoa-don/cua-toi', { token: tenant });
    kiemTra('Người thuê xem hóa đơn của mình', r.status === 200 && r.body.length >= 1 && Array.isArray(r.body[0].chi_tiet), () => JSON.stringify(r.body && r.body.length));
    kiemTra('GET /hoa-don/cua-toi trả han_thanh_toan dạng YYYY-MM-DD',
      r.status === 200 && r.body.length >= 1 && r.body.every((x) => /^\d{4}-\d{2}-\d{2}$/.test(x.han_thanh_toan)),
      () => JSON.stringify(r.body && r.body.map((x) => x.han_thanh_toan)));
    const hoaDonCuaToi = r.body.find((x) => x.tong_tien > x.da_thu && !x.thanh_toan.some((y) => y.xac_nhan_boi === null));
    kiemTra('Có hóa đơn còn nợ để test thanh toán', !!hoaDonCuaToi, () => JSON.stringify(r.body && r.body.map((x) => ({ id: x.id, con: x.tong_tien - x.da_thu }))));

    r = await goi('POST', '/thanh-toan', {
      token: tenant,
      body: { hoa_don_id: hoaDonCuaToi.id, so_tien: 100000, hinh_thuc: 'CHUYEN_KHOAN' },
    });
    kiemTra('Chuyển khoản thiếu ảnh biên lai trả 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('POST', '/thanh-toan', {
      token: tenant,
      body: { hoa_don_id: hoaDonCuaToi.id, so_tien: 100000, hinh_thuc: 'CHUYEN_KHOAN', anh_bien_lai: 'https://picsum.photos/seed/test/600/800' },
    });
    kiemTra('Người thuê gửi xác nhận chuyển khoản trả 201', r.status === 201 && r.body.thanh_toan.xac_nhan_boi === null, () => JSON.stringify(r.body));

    r = await goi('POST', '/thanh-toan', {
      token: tenant,
      body: { hoa_don_id: hoaDonCuaToi.id, so_tien: 100000, hinh_thuc: 'CHUYEN_KHOAN', anh_bien_lai: 'https://picsum.photos/seed/test/600/800' },
    });
    kiemTra('Gửi trùng giao dịch chờ xác nhận trả 409', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('GET', '/thanh-toan/cua-toi', { token: tenant });
    kiemTra('Người thuê xem lịch sử thanh toán', r.status === 200 && r.body.length >= 1, () => JSON.stringify(r.body && r.body.length));

    // 11. Sự cố
    r = await goi('POST', '/bao-su-co', {
      token: tenant,
      body: { phong_id: 1, loai: 'Hỏng điện', mo_ta: 'Ổ điện bị chập', anh_url: 'https://picsum.photos/seed/suco-test/800/600' },
    });
    kiemTra('Người thuê báo sự cố trả 201', r.status === 201 && r.body.trang_thai === 'MOI', () => JSON.stringify(r.body));
    const suCoId = r.body.id;

    r = await goi('PATCH', `/bao-su-co/${suCoId}`, { token: quanLy, body: { trang_thai: 'DA_XU_LY' } });
    kiemTra('Quản lý xử lý sự cố trả 200 + xu_ly_luc', r.status === 200 && r.body.xu_ly_luc, () => JSON.stringify(r.body));

    r = await goi('POST', '/bao-su-co', {
      token: tenant,
      body: { phong_id: 21, loai: 'Khác', mo_ta: 'Test phòng không thuê' },
    });
    kiemTra('Báo sự cố phòng không có hợp đồng trả 403', r.status === 403, () => JSON.stringify(r.body));

    // 12. Lịch xem phòng
    const thoiGian = new Date(Date.now() + 3 * 86400000).toISOString();
    r = await goi('POST', '/lich-xem-phong', { token: tenant, body: { phong_id: 17, thoi_gian: thoiGian } });
    kiemTra('Đặt lịch xem phòng trống trả 201', r.status === 201 && r.body.trang_thai === 'CHO_XAC_NHAN', () => JSON.stringify(r.body));
    const lichId = r.body.id;

    r = await goi('POST', '/lich-xem-phong', { token: tenant, body: { phong_id: 17, thoi_gian: thoiGian } });
    kiemTra('Đặt trùng giờ cùng phòng trả 409', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('POST', '/lich-xem-phong', { token: tenant, body: { phong_id: 17, thoi_gian: '2020-01-01T09:00:00.000Z' } });
    kiemTra('Đặt lịch quá khứ trả 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/lich-xem-phong/${lichId}`, { token: admin, body: { trang_thai: 'DA_XAC_NHAN' } });
    kiemTra('Chủ trọ xác nhận lịch xem trả 200', r.status === 200 && r.body.trang_thai === 'DA_XAC_NHAN', () => JSON.stringify(r.body));

    r = await goi('GET', '/lich-xem-phong?trangThai=CHO_XAC_NHAN', { token: admin });
    const rLichQl = await goi('GET', '/lich-xem-phong', { token: quanLy });
    kiemTra('Lọc lịch chờ xác nhận trả danh sách; quản lý xem được toàn bộ lịch',
      r.status === 200 && Array.isArray(r.body) && rLichQl.status === 200 && Array.isArray(rLichQl.body),
      () => JSON.stringify({ chuTro: r.status, quanLy: rLichQl.status }));

    // 13. Hợp đồng / nhắc hạn client
    r = await goi('GET', '/hop-dong/cua-toi', { token: tenant });
    kiemTra('Người thuê xem hợp đồng của tôi', r.status === 200 && r.body.length === 1 && r.body[0].so_ngay_con_lai !== undefined, () => JSON.stringify(r.body));
    kiemTra('GET /hop-dong/cua-toi trả cột DATE dạng YYYY-MM-DD',
      r.status === 200 && r.body.length === 1
      && /^\d{4}-\d{2}-\d{2}$/.test(r.body[0].bat_dau) && /^\d{4}-\d{2}-\d{2}$/.test(r.body[0].ket_thuc)
      && (r.body[0].ngay_mong_ket_thuc === null || /^\d{4}-\d{2}-\d{2}$/.test(r.body[0].ngay_mong_ket_thuc))
      && (r.body[0].ngay_bao_cham_dut === null || /^\d{4}-\d{2}-\d{2}$/.test(r.body[0].ngay_bao_cham_dut))
      && (r.body[0].ban_giao_luc === null || /^\d{4}-\d{2}-\d{2}T/.test(r.body[0].ban_giao_luc)),
      () => JSON.stringify({ bat_dau: r.body && r.body[0] && r.body[0].bat_dau, ket_thuc: r.body && r.body[0] && r.body[0].ket_thuc, ban_giao_luc: r.body && r.body[0] && r.body[0].ban_giao_luc }));

    r = await goi('GET', '/nhac-han', { token: tenant });
    kiemTra('Nhắc hạn trả hóa đơn + hợp đồng', r.status === 200 && Array.isArray(r.body.hoa_don) && Array.isArray(r.body.hop_dong), () => JSON.stringify(r.body));
    kiemTra('GET /nhac-han trả han_thanh_toan và ket_thuc dạng YYYY-MM-DD',
      r.status === 200
      && r.body.hoa_don.every((x) => /^\d{4}-\d{2}-\d{2}$/.test(x.han_thanh_toan))
      && r.body.hop_dong.every((x) => /^\d{4}-\d{2}-\d{2}$/.test(x.ket_thuc)),
      () => JSON.stringify({ hoa_don: r.body && r.body.hoa_don && r.body.hoa_don.map((x) => x.han_thanh_toan), hop_dong: r.body && r.body.hop_dong && r.body.hop_dong.map((x) => x.ket_thuc) }));

    // 14. Báo cáo
    r = await goi('GET', '/bao-cao/cong-no', { token: admin });
    kiemTra('Báo cáo công nợ trả tổng hợp + chi tiết', r.status === 200 && r.body.tong_hop.length === 3 && r.body.chi_tiet.length >= 8, () => JSON.stringify({ t: r.body.tong_hop, c: r.body.chi_tiet && r.body.chi_tiet.length }));

    r = await goi('GET', '/bao-cao/lap-day', { token: admin });
    kiemTra('Báo cáo lấp đầy trả 3 khu', r.status === 200 && r.body.length === 3 && r.body[0].ty_le_lap_day !== undefined, () => JSON.stringify(r.body));

    r = await goi('GET', '/bao-cao/doanh-thu', { token: admin });
    kiemTra('Báo cáo doanh thu chủ trọ trả theo khu + tháng', r.status === 200 && r.body.theo_khu.length === 3 && r.body.theo_thang.length >= 6, () => JSON.stringify(r.body && r.body.tong));

    r = await goi('GET', '/bao-cao/doanh-thu', { token: quanLy });
    kiemTra('Quản lý xem doanh thu trả 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('GET', '/bao-cao/tieu-thu-bat-thuong', { token: admin });
    kiemTra('Báo cáo tiêu thụ bất thường trả >= 5 phòng', r.status === 200 && r.body.length >= 5, () => JSON.stringify(r.body && r.body.length));

    r = await goi('GET', '/bao-cao/tong-quan', { token: admin });
    kiemTra('Tổng quan chủ trọ có doanh thu tháng', r.status === 200 && r.body.phong && r.body.hoa_don_thang_nay, () => JSON.stringify(r.body));

    r = await goi('GET', '/bao-cao/tong-quan', { token: quanLy });
    kiemTra('Tổng quan quản lý KHÔNG có doanh thu', r.status === 200 && !r.body.hoa_don_thang_nay, () => JSON.stringify(r.body));

    // 14b. Trạng thái hóa đơn được suy ra từ dữ liệu, không "đóng băng" theo cột cũ
    const quaHan = await client.query(
      `SELECT id FROM hoa_don
        WHERE tong_tien > da_thu AND han_thanh_toan < CURRENT_DATE - 10
        ORDER BY id LIMIT 1`
    );
    const hoaDonQuaHanId = quaHan.rows[0].id;
    await client.query(`UPDATE hoa_don SET trang_thai = 'CHUA_THU' WHERE id = $1`, [hoaDonQuaHanId]);

    r = await goi('GET', '/hoa-don?trangThai=QUA_HAN', { token: admin });
    kiemTra('Hóa đơn quá hạn vẫn được nhận diện dù cột trang_thai là CHUA_THU',
      r.status === 200 && r.body.some((x) => x.id === hoaDonQuaHanId), () => JSON.stringify(r.body && r.body.length));

    r = await goi('GET', `/hoa-don/${hoaDonQuaHanId}`, { token: admin });
    kiemTra('Chi tiết hóa đơn quá hạn trả trang_thai QUA_HAN', r.status === 200 && r.body.trang_thai === 'QUA_HAN', () => JSON.stringify(r.body && r.body.trang_thai));

    // 15. 404
    r = await goi('GET', '/khong-ton-tai');
    kiemTra('Đường dẫn lạ trả 404', r.status === 404, () => JSON.stringify(r.body));

    // 16. Đăng ký
    r = await goi('POST', '/auth/dang-ky', { body: { email: 'moi555@test.vn', matKhau: '123456', hoTen: 'Người Mới' } });
    kiemTra('Đăng ký tài khoản mới trả 201 + token', r.status === 201 && r.body.token, () => JSON.stringify(r.body));

    r = await goi('POST', '/auth/dang-ky', { body: { email: 'moi555@test.vn', matKhau: '123456', hoTen: 'Người Mới' } });
    kiemTra('Đăng ký trùng email trả 409', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('POST', '/auth/dang-ky', { body: { email: 'a'.repeat(115) + '@test.vn', matKhau: '123456', hoTen: 'Email Dài' } });
    kiemTra('Đăng ký email quá 120 ký tự trả 400', r.status === 400, () => JSON.stringify(r.body));

    // 17. Trường không bắt buộc gửi chuỗi rỗng thì lưu null, không lỗi 400
    r = await goi('POST', '/khu-tro', {
      token: admin,
      body: { ten: 'Khu Kiểm Thử Rỗng', dia_chi: '1 Đường Kiểm Thử', phuong_xa: 'Phường Kiểm Thử', khu_vuc: 'Kiểm Thử', tien_ich: '' },
    });
    kiemTra('Tạo khu với tiện ích rỗng trả 201 và lưu null', r.status === 201 && r.body.tien_ich === null && r.body.khu_vuc === 'Kiểm Thử', () => JSON.stringify(r.body));
    const khuRongId = r.body.id;

    r = await goi('POST', '/khu-tro', {
      token: admin,
      body: { ten: 'Khu Thiếu Khu Vực', dia_chi: '2 Đường Kiểm Thử', phuong_xa: 'Phường Kiểm Thử' },
    });
    kiemTra('Tạo khu thiếu khu_vuc trả 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/khu-tro/${khuRongId}`, {
      token: admin,
      body: { khu_vuc: 'Bình Thạnh' },
    });
    kiemTra('PATCH /khu-tro cập nhật khu_vuc trả 200', r.status === 200 && r.body.khu_vuc === 'Bình Thạnh', () => JSON.stringify(r.body));

    r = await goi('POST', '/phong', {
      token: admin,
      body: { khu_tro_id: khuRongId, so_phong: '999', dien_tich: 20, gia_thue: 2000000, suc_chua: 2, anh_url: '' },
    });
    kiemTra('Tạo phòng với ảnh rỗng trả 201 và lưu null', r.status === 201 && r.body.anh_url === null, () => JSON.stringify(r.body));

    // 18. Chủ trọ không được thấy dữ liệu cá nhân của người thuê khu khác
    const chuKhac = await client.query(
      `INSERT INTO nguoi_dung (email, mat_khau_hash, ho_ten, vai_tro)
       VALUES ('chusoi555@test.vn', 'x', 'Chủ Sở Hữu Khác', 'CHU_TRO') RETURNING id`
    );
    const khuKhac = await client.query(
      `INSERT INTO khu_tro (ten, dia_chi, phuong_xa, khu_vuc, chu_tro_id)
       VALUES ('Khu Người Khác', '2 Đường Khác', 'Phường Khác', 'Khác', $1) RETURNING id`,
      [chuKhac.rows[0].id]
    );
    const phongKhac = await client.query(
      `INSERT INTO phong (khu_tro_id, so_phong, dien_tich, gia_thue, suc_chua, trang_thai)
       VALUES ($1, '888', 20, 2000000, 2, 'DA_THUE') RETURNING id`,
      [khuKhac.rows[0].id]
    );
    const nguoiThueKhac = await client.query(
      `INSERT INTO nguoi_dung (email, mat_khau_hash, ho_ten, sdt, cccd, vai_tro)
       VALUES ('nguoithuela555@test.vn', 'x', 'Người Thuê Lạ', '0900000000', '099999999999', 'NGUOI_THUE') RETURNING id`
    );
    await client.query(
      `INSERT INTO hop_dong (phong_id, nguoi_thue_id, bat_dau, ket_thuc, tien_coc, so_nguoi, trang_thai)
       VALUES ($1, $2, CURRENT_DATE, CURRENT_DATE + 365, 0, 1, 'HIEU_LUC')`,
      [phongKhac.rows[0].id, nguoiThueKhac.rows[0].id]
    );

    r = await goi('GET', '/nguoi-dung?vaiTro=NGUOI_THUE&q=nguoithuela555', { token: admin });
    kiemTra('Chủ trọ không thấy người thuê của khu người khác', r.status === 200 && r.body.length === 0, () => JSON.stringify(r.body));

    r = await goi('GET', '/nguoi-dung?vaiTro=NGUOI_THUE&q=nguoithuela555', { token: quanLy });
    kiemTra('Quản lý vẫn thấy người thuê toàn hệ thống', r.status === 200 && r.body.length === 1, () => JSON.stringify(r.body));

    // ================================================================
    // 19. CẢI TIẾN: lưu trú, ảnh phòng, lịch xem, thông báo, chấm dứt
    // ================================================================
    const HASH_SEED = '$2b$10$BnIfmPFBq4KNLBZSjVcxXeou1Col.oV/ksQlMZRyprca613OhQYWy';
    await client.query('UPDATE nguoi_dung SET mat_khau_hash = $1 WHERE id = $2', [HASH_SEED, chuKhac.rows[0].id]);

    r = await goi('POST', '/auth/dang-nhap', { body: { email: 'chusoi555@test.vn', matKhau: '123456' } });
    kiemTra('Đăng nhập chủ trọ khu B (dữ liệu test) trả 200', r.status === 200 && r.body.token, () => JSON.stringify(r.body));
    const chuB = r.body.token;
    const chuBId = r.body.nguoiDung.id;
    const phongBId = phongKhac.rows[0].id;

    r = await goi('POST', '/auth/dang-nhap', { body: { email: 'nguoithue02@555rental.vn', matKhau: '123456' } });
    kiemTra('Đăng nhập người thuê 02 trả 200', r.status === 200 && r.body.token, () => JSON.stringify(r.body));
    const tenant2 = r.body.token;
    const tenant2Id = r.body.nguoiDung.id;

    // 19.0 Hook thông báo của các thao tác đã chạy ở các mục trước
    const hdCuaTt = await client.query(
      `SELECT h.nguoi_thue_id FROM hoa_don hd JOIN hop_dong h ON h.id = hd.hop_dong_id WHERE hd.id = $1`,
      [tt.hoa_don_id]
    );
    const tbThanhToan = await client.query(
      `SELECT * FROM thong_bao WHERE loai = 'THANH_TOAN' AND doi_tuong_id = $1 AND nguoi_nhan_id = $2`,
      [tt.hoa_don_id, hdCuaTt.rows[0].nguoi_thue_id]
    );
    kiemTra('Hook xác nhận thanh toán báo đúng người thuê hóa đơn',
      tbThanhToan.rows.length === 1 && tbThanhToan.rows[0].nguoi_nhan_id === hdCuaTt.rows[0].nguoi_thue_id,
      () => JSON.stringify(tbThanhToan.rows));

    const tbSuCo = await client.query(
      `SELECT * FROM thong_bao WHERE loai = 'SU_CO' AND doi_tuong_id = $1 AND nguoi_nhan_id = $2`,
      [suCoId, tenantId]
    );
    kiemTra('Hook cập nhật sự cố báo người báo sự cố',
      tbSuCo.rows.length === 1 && tbSuCo.rows[0].nguoi_nhan_id === tenantId,
      () => JSON.stringify(tbSuCo.rows));

    const tbLich = await client.query(
      `SELECT * FROM thong_bao WHERE loai = 'LICH_XEM' AND doi_tuong_id = $1 AND nguoi_nhan_id = $2`,
      [lichId, tenantId]
    );
    kiemTra('Hook xác nhận lịch xem báo khách đặt lịch',
      tbLich.rows.length === 1 && tbLich.rows[0].nguoi_nhan_id === tenantId && /xác nhận/.test(tbLich.rows[0].tieu_de),
      () => JSON.stringify(tbLich.rows));

    // 19.1 Ảnh phòng
    r = await goi('POST', '/phong', {
      token: admin,
      body: { khu_tro_id: 1, so_phong: 'A01', dien_tich: 25, gia_thue: 3200000, suc_chua: 2 },
    });
    kiemTra('Tạo phòng A01 để test ảnh trả 201', r.status === 201 && r.body.anh_url === null, () => JSON.stringify(r.body));
    const phongAnhId = r.body.id;

    const anhJpeg = Buffer.from([0xFF, 0xD8, 0xFF, 0xE0, 0x00, 0x10, 0x4A, 0x46, 0x49, 0x46, 0x00, 0x01, 0xFF, 0xD9]);
    const fdAnh = (buf, type, ten) => {
      const f = new FormData();
      f.append('anh', new Blob([buf], { type }), ten);
      return f;
    };

    r = await goi('POST', `/phong/${phongAnhId}/anh`, { token: quanLy, body: fdAnh(anhJpeg, 'image/jpeg', 'a.jpg') });
    kiemTra('Quản lý thêm ảnh phòng bị 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('POST', `/phong/${phongAnhId}/anh`, { token: tenant, body: fdAnh(anhJpeg, 'image/jpeg', 'a.jpg') });
    kiemTra('Người thuê thêm ảnh phòng bị 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('POST', `/phong/${phongAnhId}/anh`, { token: chuB, body: fdAnh(anhJpeg, 'image/jpeg', 'a.jpg') });
    kiemTra('Chủ trọ khác thêm ảnh phòng không sở hữu bị 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('POST', `/phong/${phongAnhId}/anh`, { token: admin, body: fdAnh(Buffer.from('GIF89a-test'), 'image/gif', 'a.gif') });
    kiemTra('Ảnh phòng định dạng GIF bị từ chối 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('POST', `/phong/${phongAnhId}/anh`, {
      token: admin,
      body: fdAnh(Buffer.alloc(5 * 1024 * 1024 + 10, 0x41), 'image/jpeg', 'to.jpg'),
    });
    kiemTra('Ảnh phòng quá 5 MB bị từ chối 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('POST', `/phong/${phongAnhId}/anh`, { token: admin, body: fdAnh(anhJpeg, 'image/jpeg', 'a1.jpg') });
    kiemTra('Ảnh đầu tiên tự là đại diện, thu_tu=1',
      r.status === 201 && r.body.la_dai_dien === true && r.body.thu_tu === 1 && /\/uploads\/phong\//.test(r.body.url || ''),
      () => JSON.stringify(r.body));
    const anh1 = r.body;

    r = await goi('GET', `/phong/${phongAnhId}`);
    kiemTra('phong.anh_url khớp ảnh đại diện đầu tiên',
      r.status === 200 && r.body.anh_url === anh1.url,
      () => JSON.stringify({ phong: r.body.anh_url, anh: anh1.url }));

    r = await goi('POST', `/phong/${phongAnhId}/anh`, { token: admin, body: fdAnh(anhJpeg, 'image/png', 'a2.png') });
    kiemTra('Ảnh thứ 2 không tự là đại diện',
      r.status === 201 && r.body.la_dai_dien === false && r.body.thu_tu === 2,
      () => JSON.stringify(r.body));
    const anh2 = r.body;

    const dsAnh = [anh1, anh2];
    let loiAnh = null;
    for (let i = 3; i <= 8; i++) {
      const rx = await goi('POST', `/phong/${phongAnhId}/anh`, {
        token: admin,
        body: fdAnh(anhJpeg, 'image/webp', `a${i}.webp`),
      });
      if (rx.status !== 201) loiAnh = `lần ${i}: ${rx.status} ${JSON.stringify(rx.body)}`;
      else dsAnh.push(rx.body);
    }
    kiemTra('Thêm đủ 8 ảnh cho phòng thành công', dsAnh.length === 8 && !loiAnh, () => loiAnh || dsAnh.length);

    r = await goi('POST', `/phong/${phongAnhId}/anh`, { token: admin, body: fdAnh(anhJpeg, 'image/jpeg', 'a9.jpg') });
    kiemTra('Ảnh thứ 9 bị từ chối 400', r.status === 400 && /8 ảnh/.test(r.body.loi || ''), () => JSON.stringify(r.body));
    const demAnh = await client.query('SELECT count(*)::int AS n FROM anh_phong WHERE phong_id = $1', [phongAnhId]);
    kiemTra('CSDL vẫn chỉ có 8 ảnh sau khi bị từ chối', demAnh.rows[0].n === 8, () => JSON.stringify(demAnh.rows[0]));

    r = await goi('PATCH', `/phong/${phongAnhId}/anh/${anh2.id}/dai-dien`, { token: quanLy, body: {} });
    kiemTra('Quản lý đặt ảnh đại diện bị 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/phong/${phongAnhId}/anh/${anh2.id}/dai-dien`, { token: admin, body: {} });
    kiemTra('Đặt ảnh thứ 2 làm đại diện trả 200',
      r.status === 200 && r.body.la_dai_dien === true && r.body.anh_url === anh2.url,
      () => JSON.stringify(r.body));
    const phongSauDoi = await client.query('SELECT anh_url FROM phong WHERE id = $1', [phongAnhId]);
    kiemTra('phong.anh_url đồng bộ theo ảnh đại diện mới', phongSauDoi.rows[0].anh_url === anh2.url, () => JSON.stringify(phongSauDoi.rows[0]));
    const soDaiDien = await client.query(
      'SELECT count(*)::int AS n FROM anh_phong WHERE phong_id = $1 AND la_dai_dien', [phongAnhId]
    );
    kiemTra('Mỗi phòng chỉ có 1 ảnh đại diện', soDaiDien.rows[0].n === 1, () => JSON.stringify(soDaiDien.rows[0]));

    const anhPhongKhac = (await client.query('SELECT id FROM anh_phong WHERE phong_id = 16 LIMIT 1')).rows[0];
    r = await goi('PATCH', `/phong/${phongAnhId}/anh/${anhPhongKhac.id}/dai-dien`, { token: admin, body: {} });
    kiemTra('Đặt đại diện cho ảnh thuộc phòng khác trả 404', r.status === 404, () => JSON.stringify(r.body));

    r = await goi('DELETE', `/phong/${phongAnhId}/anh/${anh2.id}`, { token: quanLy });
    kiemTra('Quản lý xóa ảnh phòng bị 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('DELETE', `/phong/${phongAnhId}/anh/${anh2.id}`, { token: admin });
    kiemTra('Xóa ảnh đại diện tự chọn ảnh kế tiếp',
      r.status === 200 && r.body.da_xoa === true && r.body.anh_dai_dien
      && r.body.anh_dai_dien.id === anh1.id && r.body.anh_url === anh1.url,
      () => JSON.stringify(r.body));
    const phongSauXoa = await client.query('SELECT anh_url FROM phong WHERE id = $1', [phongAnhId]);
    kiemTra('phong.anh_url cập nhật sau khi xóa ảnh đại diện',
      phongSauXoa.rows[0].anh_url === anh1.url, () => JSON.stringify(phongSauXoa.rows[0]));

    let xoaHetOk = true;
    let xoaCuoi = null;
    for (const a of dsAnh.filter((x) => x.id !== anh2.id)) {
      const rx = await goi('DELETE', `/phong/${phongAnhId}/anh/${a.id}`, { token: admin });
      if (rx.status !== 200) xoaHetOk = false;
      xoaCuoi = rx;
    }
    kiemTra('Xóa hết ảnh phòng trả 200 và anh_url rỗng',
      xoaHetOk && xoaCuoi && xoaCuoi.body.anh_dai_dien === null && xoaCuoi.body.anh_url === null,
      () => JSON.stringify(xoaCuoi && xoaCuoi.body));
    const phongHetAnh = await client.query('SELECT anh_url FROM phong WHERE id = $1', [phongAnhId]);
    kiemTra('phong.anh_url là NULL khi hết ảnh', phongHetAnh.rows[0].anh_url === null, () => JSON.stringify(phongHetAnh.rows[0]));

    const urlPatch = 'https://picsum.photos/seed/phong-patch-anh/800/600';
    r = await goi('PATCH', `/phong/${phongAnhId}`, { token: admin, body: { anh_url: urlPatch } });
    const anhSauPatch = (await client.query(
      'SELECT url, la_dai_dien FROM anh_phong WHERE phong_id = $1', [phongAnhId]
    )).rows;
    kiemTra('PATCH /phong kèm anh_url mới tự tạo ảnh đại diện khớp',
      r.status === 200 && r.body.anh_url === urlPatch && anhSauPatch.length === 1
      && anhSauPatch[0].la_dai_dien === true && anhSauPatch[0].url === urlPatch,
      () => JSON.stringify({ status: r.status, body: r.body, anhSauPatch }));

    r = await goi('PATCH', `/phong/${phongAnhId}`, { token: admin, body: { anh_url: urlPatch } });
    const demAnhPatch = await client.query('SELECT count(*)::int AS n FROM anh_phong WHERE phong_id = $1', [phongAnhId]);
    kiemTra('PATCH /phong với anh_url đã có không nhân bản ảnh',
      r.status === 200 && demAnhPatch.rows[0].n === 1, () => JSON.stringify({ status: r.status, n: demAnhPatch.rows[0].n }));

    r = await goi('PATCH', `/phong/${phongAnhId}`, { token: admin, body: { anh_url: '' } });
    const anhSauXoaPatch = (await client.query(
      'SELECT count(*) FILTER (WHERE la_dai_dien)::int AS dai_dien, count(*)::int AS tong FROM anh_phong WHERE phong_id = $1',
      [phongAnhId]
    )).rows[0];
    kiemTra('PATCH /phong với anh_url rỗng bỏ ảnh đại diện, giữ ảnh cũ',
      r.status === 200 && r.body.anh_url === null && anhSauXoaPatch.dai_dien === 0 && anhSauXoaPatch.tong === 1,
      () => JSON.stringify({ status: r.status, body: r.body, anhSauXoaPatch }));

    r = await goi('PATCH', `/phong/${phongAnhId}`, { token: admin, body: { anh_url: urlPatch } });
    const anhDatLai = (await client.query(
      'SELECT count(*) FILTER (WHERE la_dai_dien)::int AS dai_dien, count(*)::int AS tong FROM anh_phong WHERE phong_id = $1',
      [phongAnhId]
    )).rows[0];
    kiemTra('PATCH /phong đặt lại URL cũ chọn lại ảnh đại diện có sẵn',
      r.status === 200 && r.body.anh_url === urlPatch && anhDatLai.dai_dien === 1 && anhDatLai.tong === 1,
      () => JSON.stringify({ status: r.status, body: r.body, anhDatLai }));

    // 19.2 Lịch xem: quyền QUAN_LY, DA_XEM, ghi_chu, ten_nguoi_dan
    r = await goi('GET', '/lich-xem-phong', { token: chuB });
    kiemTra('Chủ trọ khu B không thấy lịch khu A', r.status === 200 && r.body.length === 0, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/lich-xem-phong/${lichId}`, { token: chuB, body: { trang_thai: 'TU_CHOI' } });
    kiemTra('Chủ trọ khu B sửa lịch khu A bị 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/lich-xem-phong/${lichId}`, { token: tenant, body: { trang_thai: 'DA_XEM' } });
    kiemTra('Người thuê sửa lịch xem bị 403', r.status === 403, () => JSON.stringify(r.body));

    const thoiGian2 = new Date(Date.now() + 4 * 86400000).toISOString();
    r = await goi('POST', '/lich-xem-phong', { token: tenant, body: { phong_id: 17, thoi_gian: thoiGian2 } });
    kiemTra('Đặt thêm lịch xem để test DA_XEM trả 201', r.status === 201, () => JSON.stringify(r.body));
    const lich2Id = r.body.id;

    r = await goi('PATCH', `/lich-xem-phong/${lich2Id}`, { token: quanLy, body: { trang_thai: 'DA_XEM' } });
    kiemTra('Chưa xác nhận không được đánh dấu DA_XEM (409)', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/lich-xem-phong/${lich2Id}`, { token: quanLy, body: { trang_thai: 'DA_XAC_NHAN', ghi_chu: 'Quản lý xác nhận' } });
    kiemTra('Quản lý xác nhận lịch xem trả 200 kèm ghi_chu',
      r.status === 200 && r.body.trang_thai === 'DA_XAC_NHAN' && r.body.ghi_chu === 'Quản lý xác nhận',
      () => JSON.stringify(r.body));

    r = await goi('PATCH', `/lich-xem-phong/${lich2Id}`, { token: quanLy, body: { trang_thai: 'DA_XEM', ghi_chu: 'x'.repeat(501) } });
    kiemTra('Ghi chú lịch xem quá 500 ký tự trả 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/lich-xem-phong/${lich2Id}`, { token: quanLy, body: { trang_thai: 'DA_XEM', ghi_chu: 'Khách đã đến xem phòng' } });
    kiemTra('Quản lý đánh dấu DA_XEM lưu nguoi_dan_id + ten_nguoi_dan',
      r.status === 200 && r.body.trang_thai === 'DA_XEM' && r.body.nguoi_dan_id === quanLyId
      && r.body.ten_nguoi_dan === quanLyTen && r.body.ghi_chu === 'Khách đã đến xem phòng',
      () => JSON.stringify(r.body));

    const tbLich2 = await client.query(
      `SELECT tieu_de FROM thong_bao WHERE loai = 'LICH_XEM' AND doi_tuong_id = $1 AND nguoi_nhan_id = $2 ORDER BY id`,
      [lich2Id, tenantId]
    );
    kiemTra('Hook lịch xem tạo thông báo xác nhận + đã xem cho khách',
      tbLich2.rows.length === 2 && /xác nhận/.test(tbLich2.rows[0].tieu_de) && tbLich2.rows[1].tieu_de === 'Đã xem phòng',
      () => JSON.stringify(tbLich2.rows));

    r = await goi('PATCH', `/lich-xem-phong/${lich2Id}`, { token: admin, body: { trang_thai: 'TU_CHOI' } });
    kiemTra('Không hạ được lịch DA_XEM về trạng thái khác (409)', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('GET', '/lich-xem-phong?trangThai=DA_XEM', { token: admin });
    kiemTra('Lọc lịch DA_XEM trả kèm ten_nguoi_dan',
      r.status === 200 && r.body.some((x) => x.id === lich2Id && x.ten_nguoi_dan === quanLyTen),
      () => JSON.stringify(r.body && r.body.map((x) => ({ id: x.id, tt: x.trang_thai, ten: x.ten_nguoi_dan }))));

    // 19.3 Lưu trú: ràng buộc CCCD + duyệt/từ chối + hook thông báo
    let loiCccd8 = null;
    try {
      await client.query(
        `INSERT INTO nguoi_luu_tru (nguoi_thue_id, phong_id, nhom_khai, hinh_thuc, vai_tro, ho_ten, cccd)
         VALUES (3, 16, 'test-cccd-8', 'O_GHEP', 'BAN_THAN', 'CCCD Tám Số', '12345678')`
      );
    } catch (e) { loiCccd8 = e; }
    kiemTra('CCCD 8 số bị CSDL từ chối (CHECK 9/12 số)',
      !!loiCccd8 && loiCccd8.code === '23514', () => loiCccd8 && `${loiCccd8.code} ${loiCccd8.message}`);

    let loiTrungCccd = null;
    try {
      await client.query(
        `INSERT INTO nguoi_luu_tru (nguoi_thue_id, phong_id, nhom_khai, hinh_thuc, vai_tro, ho_ten, cccd)
         VALUES (4, 17, 'test-trung-cccd', 'O_GHEP', 'BAN_THAN', 'Trùng CCCD', '079090000004')`
      );
    } catch (e) { loiTrungCccd = e; }
    kiemTra('CCCD trùng người đang khai báo/đang ở bị chặn (unique)',
      !!loiTrungCccd && loiTrungCccd.code === '23505', () => loiTrungCccd && `${loiTrungCccd.code} ${loiTrungCccd.message}`);

    const gd1 = await client.query(
      `INSERT INTO nguoi_luu_tru (nguoi_thue_id, phong_id, nhom_khai, hinh_thuc, vai_tro, ho_ten, cccd, quan_he)
       VALUES (3, 16, 'test-gia-dinh-001', 'GIA_DINH', 'DAI_DIEN', 'Nguyễn Gia Chủ', '079090000101', 'Bản thân') RETURNING id`
    );
    const gd2 = await client.query(
      `INSERT INTO nguoi_luu_tru (nguoi_thue_id, phong_id, nhom_khai, hinh_thuc, vai_tro, ho_ten, cccd, quan_he)
       VALUES (3, 16, 'test-gia-dinh-001', 'GIA_DINH', 'THANH_VIEN', 'Nguyễn Gia Con', '079090000102', 'Con') RETURNING id`
    );
    const gd1Id = gd1.rows[0].id;
    const gd2Id = gd2.rows[0].id;

    r = await goi('GET', '/luu-tru', { token: tenant });
    kiemTra('Người thuê gọi /luu-tru trả 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('GET', '/luu-tru', { token: admin });
    kiemTra('Chủ trọ xem danh sách lưu trú khu mình, không thấy khu B',
      r.status === 200 && Array.isArray(r.body) && r.body.some((x) => x.id === gd1Id)
      && !r.body.some((x) => x.phong_id === phongBId),
      () => JSON.stringify({ len: r.body && r.body.length }));

    r = await goi('GET', '/luu-tru?trangThai=DA_DUYET&hinhThuc=GIA_DINH', { token: admin });
    kiemTra('Lọc /luu-tru theo trạng thái + hình thức',
      r.status === 200 && r.body.length >= 3 && r.body.every((x) => x.trang_thai === 'DA_DUYET' && x.hinh_thuc === 'GIA_DINH'),
      () => JSON.stringify(r.body && r.body.map((x) => x.id)));

    r = await goi('GET', '/luu-tru?nhomKhai=seed-gia-dinh-001', { token: admin });
    kiemTra('Lọc /luu-tru theo nhomKhai trả 3 người', r.status === 200 && r.body.length === 3, () => JSON.stringify(r.body && r.body.length));

    r = await goi('GET', '/luu-tru', { token: quanLy });
    kiemTra('Quản lý xem được lưu trú toàn bộ', r.status === 200 && Array.isArray(r.body) && r.body.length >= 6, () => JSON.stringify(r.body && r.body.length));

    r = await goi('GET', `/luu-tru/${gd1Id}`, { token: admin });
    kiemTra('Chi tiết khai báo lưu trú kèm cung_nhom',
      r.status === 200 && r.body.cung_nhom && r.body.cung_nhom.length === 2 && r.body.ten_khu,
      () => JSON.stringify(r.body));

    r = await goi('GET', `/luu-tru/${gd1Id}`, { token: chuB });
    kiemTra('Chủ trọ khu B xem khai báo khu A bị 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('GET', '/luu-tru', { token: chuB });
    kiemTra('Chủ trọ khu B chỉ thấy lưu trú khu B (chưa có)', r.status === 200 && r.body.length === 0, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/luu-tru/${gd1Id}/duyet`, { token: tenant, body: { trang_thai: 'DA_DUYET' } });
    kiemTra('Người thuê duyệt lưu trú bị 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/luu-tru/${gd1Id}/duyet`, { token: quanLy, body: { trang_thai: 'TU_CHOI' } });
    kiemTra('Từ chối lưu trú thiếu lý do trả 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/luu-tru/${gd1Id}/duyet`, { token: quanLy, body: { trang_thai: 'DA_DUYET', ca_nhom: true } });
    kiemTra('Quản lý duyệt cả nhóm gia đình trả 200',
      r.status === 200 && r.body.trang_thai === 'DA_DUYET' && r.body.so_ban_ghi_cap_nhat === 2
      && r.body.nguoi_duyet_id === quanLyId && r.body.duyet_luc && r.body.ca_nhom === true,
      () => JSON.stringify(r.body));
    const gdSau = await client.query(
      'SELECT id, trang_thai, nguoi_duyet_id FROM nguoi_luu_tru WHERE id IN ($1, $2) ORDER BY id', [gd1Id, gd2Id]
    );
    kiemTra('Cả 2 thành viên nhóm đều DA_DUYET và lưu người duyệt',
      gdSau.rows.every((x) => x.trang_thai === 'DA_DUYET' && x.nguoi_duyet_id === quanLyId),
      () => JSON.stringify(gdSau.rows));

    r = await goi('PATCH', `/luu-tru/${gd1Id}/duyet`, { token: admin, body: { trang_thai: 'DA_DUYET' } });
    kiemTra('Duyệt lại khai báo đã duyệt trả 409', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao?loai=LUU_TRU', { token: tenant });
    kiemTra('Người khai nhận thông báo duyệt lưu trú',
      r.status === 200 && r.body.some((x) => x.doi_tuong_id === gd1Id && /Đã duyệt/.test(x.tieu_de)),
      () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao/khong-doc', { token: tenant });
    kiemTra('Người khai có thông báo lưu trú chưa đọc',
      r.status === 200 && r.body.thong_bao.some((x) => x.loai === 'LUU_TRU' && x.doi_tuong_id === gd1Id && x.da_doc === false),
      () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao?loai=LUU_TRU', { token: admin });
    kiemTra('Quản lý duyệt thì chủ trọ sở hữu khu nhận thông báo',
      r.status === 200 && r.body.some((x) => x.doi_tuong_id === gd1Id && /Đã duyệt/.test(x.tieu_de)),
      () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao?loai=LUU_TRU', { token: quanLy });
    kiemTra('Quản lý (người duyệt) không tự nhận thông báo lưu trú', r.status === 200 && r.body.length === 0, () => JSON.stringify(r.body));

    // Ở ghép: 2 tài khoản cùng phòng, mỗi người tự khai 1 bản ghi riêng
    const og1 = await client.query(
      `INSERT INTO nguoi_luu_tru (nguoi_thue_id, phong_id, nhom_khai, hinh_thuc, vai_tro, ho_ten, cccd)
       VALUES ($1, 18, 'test-o-ghep-a', 'O_GHEP', 'BAN_THAN', 'Người Ở Ghép A', '079090000111') RETURNING id`,
      [tenantId]
    );
    const og2 = await client.query(
      `INSERT INTO nguoi_luu_tru (nguoi_thue_id, phong_id, nhom_khai, hinh_thuc, vai_tro, ho_ten, cccd)
       VALUES ($1, 18, 'test-o-ghep-b', 'O_GHEP', 'BAN_THAN', 'Người Ở Ghép B', '079090000112') RETURNING id`,
      [tenant2Id]
    );
    r = await goi('PATCH', `/luu-tru/${og1.rows[0].id}/duyet`, { token: admin, body: { trang_thai: 'DA_DUYET' } });
    kiemTra('Chủ trọ duyệt riêng 1 người ở ghép trả 200 (không duyệt nhóm)',
      r.status === 200 && r.body.trang_thai === 'DA_DUYET' && r.body.so_ban_ghi_cap_nhat === 1 && r.body.nguoi_duyet_id === adminId,
      () => JSON.stringify(r.body));
    const og2Sau = await client.query('SELECT trang_thai FROM nguoi_luu_tru WHERE id = $1', [og2.rows[0].id]);
    kiemTra('Người ở ghép khác vẫn chờ duyệt', og2Sau.rows[0].trang_thai === 'CHO_DUYET', () => JSON.stringify(og2Sau.rows[0]));

    r = await goi('PATCH', `/luu-tru/${og2.rows[0].id}/duyet`, { token: admin, body: { trang_thai: 'DA_DUYET' } });
    kiemTra('Chủ trọ duyệt người ở ghép thứ 2 trả 200', r.status === 200 && r.body.trang_thai === 'DA_DUYET', () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao?loai=LUU_TRU', { token: tenant2 });
    kiemTra('Người thuê 02 nhận thông báo duyệt khai báo của mình',
      r.status === 200 && r.body.some((x) => x.doi_tuong_id === og2.rows[0].id), () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao?loai=LUU_TRU', { token: admin });
    kiemTra('Chủ trọ tự duyệt thì không tự gửi thông báo cho mình',
      r.status === 200 && !r.body.some((x) => x.doi_tuong_id === og1.rows[0].id || x.doi_tuong_id === og2.rows[0].id),
      () => JSON.stringify(r.body));

    r = await goi('PATCH', `/luu-tru/${og1.rows[0].id}/ngung`, { token: tenant, body: {} });
    kiemTra('Người thuê đánh dấu ngừng lưu trú bị 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/luu-tru/${og2.rows[0].id}/ngung`, { token: admin, body: {} });
    kiemTra('Ngừng lưu trú (DA_DUYET -> DA_ROI) trả 200', r.status === 200 && r.body.trang_thai === 'DA_ROI', () => JSON.stringify(r.body));

    r = await goi('PATCH', `/luu-tru/${og2.rows[0].id}/ngung`, { token: admin, body: {} });
    kiemTra('Ngừng lưu trú lần 2 trả 409', r.status === 409, () => JSON.stringify(r.body));

    let loiTaiSuDung = null;
    let idTaiSuDung = null;
    try {
      const q = await client.query(
        `INSERT INTO nguoi_luu_tru (nguoi_thue_id, phong_id, nhom_khai, hinh_thuc, vai_tro, ho_ten, cccd)
         VALUES (4, 18, 'test-tai-su-dung', 'O_GHEP', 'BAN_THAN', 'Tái Dùng CCCD', '079090000112') RETURNING id`
      );
      idTaiSuDung = q.rows[0].id;
    } catch (e) { loiTaiSuDung = e; }
    kiemTra('CCCD được giải phóng sau khi DA_ROI (tái sử dụng được)',
      !!idTaiSuDung && !loiTaiSuDung, () => loiTaiSuDung && `${loiTaiSuDung.code} ${loiTaiSuDung.message}`);

    const tc1 = await client.query(
      `INSERT INTO nguoi_luu_tru (nguoi_thue_id, phong_id, nhom_khai, hinh_thuc, vai_tro, ho_ten, cccd)
       VALUES ($1, 17, 'test-tu-choi', 'GIA_DINH', 'DAI_DIEN', 'Người Bị Từ Chối', '079090000121') RETURNING id`,
      [tenant2Id]
    );
    r = await goi('PATCH', `/luu-tru/${tc1.rows[0].id}/duyet`, {
      token: admin,
      body: { trang_thai: 'TU_CHOI', ly_do: 'CCCD không khớp hộ khẩu' },
    });
    kiemTra('Chủ trọ từ chối lưu trú kèm lý do trả 200',
      r.status === 200 && r.body.trang_thai === 'TU_CHOI' && r.body.ly_do_tu_choi === 'CCCD không khớp hộ khẩu'
      && r.body.nguoi_duyet_id === adminId && r.body.duyet_luc,
      () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao?loai=LUU_TRU', { token: tenant2 });
    kiemTra('Người khai nhận thông báo từ chối kèm lý do',
      r.status === 200 && r.body.some((x) => x.doi_tuong_id === tc1.rows[0].id && /từ chối/.test(x.tieu_de) && /CCCD không khớp/.test(x.noi_dung)),
      () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao?loai=LUU_TRU', { token: admin });
    kiemTra('Chủ trọ từ chối không phát sinh thêm thông báo cho chủ trọ', r.status === 200 && r.body.length === 1, () => JSON.stringify(r.body.length));

    r = await goi('PATCH', `/luu-tru/${tc1.rows[0].id}/ngung`, { token: admin, body: {} });
    kiemTra('Không ngừng được khai báo không ở trạng thái DA_DUYET (409)', r.status === 409, () => JSON.stringify(r.body));

    // Khu B: chủ trọ khu A không nhận thông báo của khu B
    const ltB = await client.query(
      `INSERT INTO nguoi_luu_tru (nguoi_thue_id, phong_id, nhom_khai, hinh_thuc, vai_tro, ho_ten, cccd)
       VALUES ($1, $2, 'test-khu-b', 'O_GHEP', 'BAN_THAN', 'Người Khu B', '079090000131') RETURNING id`,
      [tenant2Id, phongBId]
    );
    r = await goi('PATCH', `/luu-tru/${ltB.rows[0].id}/duyet`, { token: quanLy, body: { trang_thai: 'DA_DUYET' } });
    kiemTra('Quản lý duyệt lưu trú khu B trả 200', r.status === 200 && r.body.trang_thai === 'DA_DUYET', () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao?loai=LUU_TRU', { token: chuB });
    kiemTra('Chủ trọ khu B nhận thông báo duyệt lưu trú khu B',
      r.status === 200 && r.body.length === 1 && r.body[0].doi_tuong_id === ltB.rows[0].id, () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao?loai=LUU_TRU', { token: admin });
    kiemTra('Chủ trọ khu A KHÔNG nhận thông báo lưu trú khu B',
      r.status === 200 && r.body.length === 1 && !r.body.some((x) => x.doi_tuong_id === ltB.rows[0].id),
      () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao?loai=LUU_TRU', { token: tenant2 });
    kiemTra('Người khai khu B nhận thông báo duyệt',
      r.status === 200 && r.body.some((x) => x.doi_tuong_id === ltB.rows[0].id), () => JSON.stringify(r.body));

    r = await goi('GET', '/luu-tru', { token: chuB });
    kiemTra('Chủ trọ khu B thấy khai báo lưu trú khu B',
      r.status === 200 && r.body.length === 1 && r.body[0].id === ltB.rows[0].id, () => JSON.stringify(r.body));

    r = await goi('GET', `/luu-tru/${ltB.rows[0].id}`, { token: admin });
    kiemTra('Chủ trọ khu A không xem chi tiết lưu trú khu B (403)', r.status === 403, () => JSON.stringify(r.body));

    // Helper người nhận theo khu (chạy trong transaction rồi ROLLBACK)
    const tbHelper = require(path.join(ROOT, 'src', 'utils', 'thong-bao.js'));
    const qClient = (sql, p) => client.query(sql, p);
    let helperIds = [];
    let helperRows = [];
    let helperRowsMang = [];
    await client.query('BEGIN');
    try {
      helperIds = await tbHelper.nguoiNhanTheoKhu(qClient, khuKhac.rows[0].id);
      await tbHelper.taoThongBaoKhu(qClient, khuKhac.rows[0].id, {
        loai: 'HOP_DONG',
        tieuDe: 'Helper khu B',
        noiDung: 'Kiểm thử helper',
        doiTuongId: 999,
        boQuaNguoiDungId: quanLyId,
      });
      helperRows = (await client.query(
        `SELECT nguoi_nhan_id FROM thong_bao WHERE tieu_de = 'Helper khu B' ORDER BY nguoi_nhan_id`
      )).rows;
      await tbHelper.taoThongBaoKhu(qClient, khuKhac.rows[0].id, {
        loai: 'HOP_DONG',
        tieuDe: 'Helper khu B (mảng lồng)',
        noiDung: 'Kiểm thử boQuaNguoiDungIds dạng mảng',
        doiTuongId: 999,
        boQuaNguoiDungIds: [quanLyId],
      });
      helperRowsMang = (await client.query(
        `SELECT nguoi_nhan_id FROM thong_bao WHERE tieu_de = 'Helper khu B (mảng lồng)' ORDER BY nguoi_nhan_id`
      )).rows;
    } finally {
      await client.query('ROLLBACK');
    }
    kiemTra('Helper người nhận theo khu = chủ trọ sở hữu khu + mọi QUAN_LY',
      JSON.stringify([...helperIds].sort((a, b) => a - b)) === JSON.stringify([quanLyId, chuBId].sort((a, b) => a - b)),
      () => JSON.stringify(helperIds));
    kiemTra('taoThongBaoKhu gửi chủ trọ khu B, loại trừ người thao tác QUAN_LY',
      helperRows.length === 1 && helperRows[0].nguoi_nhan_id === chuBId, () => JSON.stringify(helperRows));
    kiemTra('taoThongBaoKhu loại trừ đúng boQuaNguoiDungIds dạng mảng',
      helperRowsMang.length === 1 && helperRowsMang[0].nguoi_nhan_id === chuBId, () => JSON.stringify(helperRowsMang));

    // 19.4 Chấm dứt hợp đồng + bàn giao
    const hdChamDut = (await client.query(
      `SELECT h.id, h.phong_id, h.nguoi_thue_id, p.so_phong
         FROM hop_dong h
         JOIN phong p ON p.id = h.phong_id
         JOIN khu_tro k ON k.id = p.khu_tro_id
        WHERE h.trang_thai = 'HIEU_LUC' AND k.chu_tro_id = $1
        ORDER BY h.id LIMIT 1`,
      [adminId]
    )).rows[0];
    const ngayOffset = async (n) => (await client.query(
      `SELECT to_char(CURRENT_DATE + $1::int, 'YYYY-MM-DD') AS ngay`, [n]
    )).rows[0].ngay;
    const ngayHomNay = await ngayOffset(0);
    const ngay6 = await ngayOffset(6);
    const ngay7 = await ngayOffset(7);

    r = await goi('POST', `/hop-dong/${hdChamDut.id}/cham-dut`, { token: quanLy, body: { ngay_mong_ket_thuc: ngay7, ly_do: 'Test quyền' } });
    kiemTra('Quản lý báo chấm dứt hợp đồng bị 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('POST', `/hop-dong/${hdChamDut.id}/cham-dut`, { token: tenant, body: { ngay_mong_ket_thuc: ngay7, ly_do: 'Test quyền' } });
    kiemTra('Người thuê báo chấm dứt hợp đồng bị 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('POST', `/hop-dong/${hdChamDut.id}/cham-dut`, { token: admin, body: { ngay_mong_ket_thuc: ngay7 } });
    kiemTra('Báo chấm dứt thiếu lý do trả 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('POST', `/hop-dong/${hdChamDut.id}/cham-dut`, { token: admin, body: { ngay_mong_ket_thuc: 'khong-phai-ngay', ly_do: 'Sai ngày' } });
    kiemTra('Báo chấm dứt ngày sai định dạng trả 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('POST', `/hop-dong/${hdChamDut.id}/cham-dut`, { token: admin, body: { ngay_mong_ket_thuc: ngay6, ly_do: 'Thiếu 1 ngày' } });
    kiemTra('Báo chấm dứt thiếu 1 ngày (hôm nay + 6) trả 400', r.status === 400, () => JSON.stringify(r.body));
    const hdChuaDoi = await client.query('SELECT trang_thai, ngay_mong_ket_thuc FROM hop_dong WHERE id = $1', [hdChamDut.id]);
    kiemTra('Hợp đồng giữ nguyên HIEU_LUC khi báo thiếu ngày',
      hdChuaDoi.rows[0].trang_thai === 'HIEU_LUC' && hdChuaDoi.rows[0].ngay_mong_ket_thuc === null,
      () => JSON.stringify(hdChuaDoi.rows[0]));

    r = await goi('POST', `/hop-dong/${hdChamDut.id}/cham-dut`, { token: admin, body: { ngay_mong_ket_thuc: ngay7, ly_do: 'Chủ trọ cần lấy lại phòng' } });
    kiemTra('Báo chấm dứt đủ 7 ngày thành công (CHO_CHAM_DUT)',
      r.status === 200 && r.body.trang_thai === 'CHO_CHAM_DUT'
      && r.body.ngay_bao_cham_dut && r.body.ly_do_cham_dut === 'Chủ trọ cần lấy lại phòng'
      && r.body.nguoi_yeu_cau_id === adminId && r.body.da_ban_giao === false
      && r.body.so_ngay_toi_mong_ket_thuc === 7,
      () => JSON.stringify(r.body));

    const hdSauBao = await client.query(
      `SELECT trang_thai, to_char(ngay_bao_cham_dut, 'YYYY-MM-DD') AS bao,
              to_char(ngay_mong_ket_thuc, 'YYYY-MM-DD') AS mong, ly_do_cham_dut, nguoi_yeu_cau_id, da_ban_giao
         FROM hop_dong WHERE id = $1`,
      [hdChamDut.id]
    );
    kiemTra('CSDL ghi đúng ngày báo, ngày mong kết thúc, lý do, người yêu cầu',
      hdSauBao.rows[0].trang_thai === 'CHO_CHAM_DUT' && hdSauBao.rows[0].bao === ngayHomNay
      && hdSauBao.rows[0].mong === ngay7 && hdSauBao.rows[0].nguoi_yeu_cau_id === adminId
      && hdSauBao.rows[0].da_ban_giao === false,
      () => JSON.stringify(hdSauBao.rows[0]));

    const phongSauBao = await client.query('SELECT trang_thai FROM phong WHERE id = $1', [hdChamDut.phong_id]);
    kiemTra('Báo chấm dứt giữ phòng ở DA_THUE (chờ bàn giao)',
      phongSauBao.rows[0].trang_thai === 'DA_THUE', () => JSON.stringify(phongSauBao.rows[0]));

    const tbChamDut = await client.query(
      `SELECT * FROM thong_bao WHERE loai = 'HOP_DONG' AND doi_tuong_id = $1
         AND nguoi_nhan_id = $2 AND tieu_de = 'Thông báo chấm dứt hợp đồng'`,
      [hdChamDut.id, hdChamDut.nguoi_thue_id]
    );
    kiemTra('Hook báo chấm dứt gửi thông báo cho người thuê', tbChamDut.rows.length === 1, () => JSON.stringify(tbChamDut.rows));

    r = await goi('POST', `/hop-dong/${hdChamDut.id}/cham-dut`, { token: admin, body: { ngay_mong_ket_thuc: ngay7, ly_do: 'Báo lần 2' } });
    kiemTra('Báo chấm dứt lần 2 trả 409', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/hop-dong/${hdChamDut.id}`, { token: admin, body: { ket_thuc: '2028-01-01' } });
    kiemTra('Chặn sửa hợp đồng ở trạng thái CHO_CHAM_DUT (409)', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('GET', '/hop-dong?trangThai=CHO_CHAM_DUT', { token: admin });
    kiemTra('Lọc hợp đồng CHO_CHAM_DUT trả kèm so_ngay_toi_mong_ket_thuc',
      r.status === 200 && r.body.some((x) => x.id === hdChamDut.id && x.so_ngay_toi_mong_ket_thuc === 7),
      () => JSON.stringify(r.body && r.body.map((x) => ({ id: x.id, n: x.so_ngay_toi_mong_ket_thuc }))));

    r = await goi('GET', `/hop-dong/${hdChamDut.id}`, { token: admin });
    kiemTra('Chi tiết hợp đồng CHO_CHAM_DUT có đủ cột chấm dứt',
      r.status === 200 && r.body.trang_thai === 'CHO_CHAM_DUT' && r.body.nguoi_yeu_cau_id === adminId
      && r.body.so_ngay_toi_mong_ket_thuc === 7,
      () => JSON.stringify(r.body));

    r = await goi('POST', `/hop-dong/${hdChamDut.id}/ban-giao`, { token: quanLy, body: {} });
    kiemTra('Quản lý bàn giao phòng bị 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('POST', `/hop-dong/${hdChamDut.id}/ban-giao`, { token: tenant, body: {} });
    kiemTra('Người thuê bàn giao phòng bị 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('POST', `/hop-dong/${hdChamDut.id}/ban-giao`, { token: admin, body: {} });
    kiemTra('Bàn giao sớm (trước ngày mong kết thúc) trả 409', r.status === 409, () => JSON.stringify(r.body));
    const phongChuaGiao = await client.query('SELECT trang_thai FROM phong WHERE id = $1', [hdChamDut.phong_id]);
    kiemTra('Phòng vẫn DA_THUE khi bàn giao sớm bị từ chối',
      phongChuaGiao.rows[0].trang_thai === 'DA_THUE', () => JSON.stringify(phongChuaGiao.rows[0]));

    // Giả lập đã đến đúng ngày mong kết thúc rồi bàn giao
    await client.query('UPDATE hop_dong SET ngay_mong_ket_thuc = CURRENT_DATE WHERE id = $1', [hdChamDut.id]);
    r = await goi('POST', `/hop-dong/${hdChamDut.id}/ban-giao`, { token: admin, body: {} });
    kiemTra('Bàn giao đúng ngày thành công (DA_CHAM_DUT)',
      r.status === 200 && r.body.trang_thai === 'DA_CHAM_DUT'
      && r.body.da_ban_giao === true && r.body.ban_giao_luc && r.body.ban_giao_boi === adminId,
      () => JSON.stringify(r.body));

    const phongSauGiao = await client.query('SELECT trang_thai FROM phong WHERE id = $1', [hdChamDut.phong_id]);
    kiemTra('Bàn giao đưa phòng về TRONG', phongSauGiao.rows[0].trang_thai === 'TRONG', () => JSON.stringify(phongSauGiao.rows[0]));

    const tbBanGiao = await client.query(
      `SELECT * FROM thong_bao WHERE loai = 'HOP_DONG' AND doi_tuong_id = $1
         AND nguoi_nhan_id = $2 AND tieu_de = 'Đã bàn giao phòng'`,
      [hdChamDut.id, hdChamDut.nguoi_thue_id]
    );
    kiemTra('Hook bàn giao gửi thông báo cho người thuê', tbBanGiao.rows.length === 1, () => JSON.stringify(tbBanGiao.rows));

    r = await goi('POST', `/hop-dong/${hdChamDut.id}/ban-giao`, { token: admin, body: {} });
    kiemTra('Bàn giao lần 2 trả 409', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('PATCH', `/hop-dong/${hdChamDut.id}`, { token: admin, body: { ket_thuc: '2028-01-01' } });
    kiemTra('Chặn sửa hợp đồng ở trạng thái DA_CHAM_DUT (409)', r.status === 409, () => JSON.stringify(r.body));

    r = await goi('GET', '/hop-dong?trangThai=DA_CHAM_DUT', { token: admin });
    kiemTra('Lọc hợp đồng DA_CHAM_DUT trả về hợp đồng vừa bàn giao',
      r.status === 200 && r.body.some((x) => x.id === hdChamDut.id && x.da_ban_giao === true),
      () => JSON.stringify(r.body && r.body.length));

    const hdKhac = (await client.query(
      `SELECT h.id FROM hop_dong h
         JOIN phong p ON p.id = h.phong_id
         JOIN khu_tro k ON k.id = p.khu_tro_id
        WHERE h.trang_thai = 'HIEU_LUC' AND k.chu_tro_id = $1
        ORDER BY h.id LIMIT 1`,
      [adminId]
    )).rows[0];
    r = await goi('POST', `/hop-dong/${hdKhac.id}/ban-giao`, { token: admin, body: {} });
    kiemTra('Bàn giao hợp đồng chưa báo chấm dứt trả 409', r.status === 409, () => JSON.stringify(r.body));

    // 19.5 API thông báo của chính tài khoản đang đăng nhập
    r = await goi('GET', '/thong-bao');
    kiemTra('GET /thong-bao không token trả 401', r.status === 401, () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao?loai=KHONG_HOP_LE', { token: tenant });
    kiemTra('GET /thong-bao loại không hợp lệ trả 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao?limit=0', { token: tenant });
    kiemTra('GET /thong-bao limit ngoài khoảng trả 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao', { token: tenant });
    kiemTra('GET /thong-bao chỉ trả thông báo của chính mình',
      r.status === 200 && Array.isArray(r.body) && r.body.length >= 4
      && r.body.every((x) => x.nguoi_nhan_id === tenantId),
      () => JSON.stringify(r.body && r.body.map((x) => x.nguoi_nhan_id)));

    r = await goi('GET', '/thong-bao?limit=2', { token: tenant });
    kiemTra('GET /thong-bao tôn trọng limit', r.status === 200 && r.body.length === 2, () => JSON.stringify(r.body && r.body.length));

    r = await goi('GET', '/thong-bao?loai=LICH_XEM', { token: tenant });
    kiemTra('Lọc thông báo theo loai LICH_XEM',
      r.status === 200 && r.body.length >= 1 && r.body.every((x) => x.loai === 'LICH_XEM' && x.nguoi_nhan_id === tenantId),
      () => JSON.stringify(r.body && r.body.length));

    r = await goi('GET', '/thong-bao?chuaDoc=1&loai=LICH_XEM', { token: tenant });
    kiemTra('Lọc thông báo chưa đọc theo loại',
      r.status === 200 && r.body.length >= 1
      && r.body.every((x) => x.loai === 'LICH_XEM' && x.da_doc === false && x.nguoi_nhan_id === tenantId),
      () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao/khong-doc', { token: tenant });
    kiemTra('GET /thong-bao/khong-doc trả số lượng + danh sách chưa đọc',
      r.status === 200 && typeof r.body.so_luong === 'number' && Array.isArray(r.body.thong_bao)
      && r.body.so_luong >= r.body.thong_bao.length
      && r.body.thong_bao.every((x) => x.da_doc === false && x.nguoi_nhan_id === tenantId),
      () => JSON.stringify(r.body));
    const soChuaDocBanDau = r.body.so_luong;
    const tbChuaDoc = r.body.thong_bao[0];

    const tbAdmin = (await client.query(
      `SELECT id FROM thong_bao WHERE nguoi_nhan_id = $1 ORDER BY id LIMIT 1`, [adminId]
    )).rows[0];
    r = await goi('PATCH', `/thong-bao/${tbAdmin.id}/doc`, { token: tenant });
    kiemTra('Không đánh dấu đọc được thông báo của người khác (404)', r.status === 404, () => JSON.stringify(r.body));
    const tbAdminSau = await client.query('SELECT da_doc FROM thong_bao WHERE id = $1', [tbAdmin.id]);
    kiemTra('Thông báo người khác không bị đổi trạng thái', tbAdminSau.rows[0].da_doc === false, () => JSON.stringify(tbAdminSau.rows[0]));

    r = await goi('PATCH', `/thong-bao/${tbChuaDoc.id}/doc`, { token: tenant });
    kiemTra('Đánh dấu đã đọc 1 thông báo trả 200',
      r.status === 200 && r.body.da_doc === true && r.body.doc_luc, () => JSON.stringify(r.body));
    const docLuc1 = r.body.doc_luc;
    r = await goi('PATCH', `/thong-bao/${tbChuaDoc.id}/doc`, { token: tenant });
    kiemTra('Đánh dấu đã đọc lại là idempotent (giữ doc_luc)',
      r.status === 200 && r.body.da_doc === true && r.body.doc_luc === docLuc1, () => JSON.stringify(r.body));

    r = await goi('GET', '/thong-bao/khong-doc', { token: tenant });
    kiemTra('Số chưa đọc giảm 1 sau khi đọc',
      r.status === 200 && r.body.so_luong === soChuaDocBanDau - 1,
      () => JSON.stringify({ truoc: soChuaDocBanDau, sau: r.body.so_luong }));

    const truocTatCa = r.body.so_luong;
    r = await goi('PATCH', '/thong-bao/doc-tat-ca', { token: tenant });
    kiemTra('Đánh dấu đã đọc tất cả trả số lượng đã cập nhật',
      r.status === 200 && r.body.da_doc === truocTatCa, () => JSON.stringify({ truocTatCa, body: r.body }));

    r = await goi('GET', '/thong-bao/khong-doc', { token: tenant });
    kiemTra('Sau khi đọc tất cả, không còn thông báo chưa đọc',
      r.status === 200 && r.body.so_luong === 0 && r.body.thong_bao.length === 0, () => JSON.stringify(r.body));

    r = await goi('PATCH', '/thong-bao/doc-tat-ca', { token: tenant });
    kiemTra('Đọc tất cả lần 2 trả da_doc = 0', r.status === 200 && r.body.da_doc === 0, () => JSON.stringify(r.body));

    // ================================================================
    // 20. CẢI TIẾN PHÍA KHÁCH (C1, C4, C6, C10, C11 - khach.js)
    // ================================================================

    // 20.1 C4: GET /khu-vuc + lọc GET /phong?khuVuc= theo k.khu_vuc
    r = await goi('GET', '/khu-vuc');
    const dsKhuVuc = Array.isArray(r.body) ? r.body : [];
    kiemTra('GET /khu-vuc công khai trả khu vực không trùng và đã sắp xếp',
      r.status === 200 && dsKhuVuc.length === new Set(dsKhuVuc).size
      && ['Bình Thạnh', 'Thủ Đức', 'Gò Vấp', 'Khác'].every((x) => dsKhuVuc.includes(x))
      && dsKhuVuc.every((x, i) => i === 0 || String(dsKhuVuc[i - 1]).localeCompare(String(x), 'vi') <= 0),
      () => JSON.stringify(dsKhuVuc));

    const khuThuDucId = (await client.query(
      "SELECT id FROM khu_tro WHERE khu_vuc = 'Thủ Đức' LIMIT 1"
    )).rows[0].id;
    r = await goi('GET', `/phong?khuVuc=${encodeURIComponent('Thủ Đức')}`);
    const demTd = await client.query(
      "SELECT count(*)::int AS n FROM phong WHERE khu_tro_id = $1 AND trang_thai = 'TRONG'", [khuThuDucId]
    );
    kiemTra('GET /phong?khuVuc= lọc theo khu_tro.khu_vuc (Thủ Đức)',
      r.status === 200 && r.body.length === demTd.rows[0].n && r.body.length >= 1
      && r.body.every((x) => x.khu_tro_id === khuThuDucId),
      () => JSON.stringify({ n: r.body && r.body.length, mong: demTd.rows[0].n }));

    r = await goi('GET', `/phong?khuVuc=${encodeURIComponent('Khác')}`);
    kiemTra('GET /phong?khuVuc=Khác không trả phòng khu B đang DA_THUE',
      r.status === 200 && Array.isArray(r.body) && r.body.length === 0, () => JSON.stringify(r.body));

    const demThongThuong = demTd.rows[0].n;
    r = await goi('GET', `/phong?khuVuc=${encodeURIComponent('Thủ')}`);
    kiemTra('GET /phong?khuVuc=Thủ khớp đúng giá trị nên trả 0 phòng',
      r.status === 200 && Array.isArray(r.body) && r.body.length === 0, () => JSON.stringify(r.body && r.body.length));

    r = await goi('GET', `/phong?khuVuc=${encodeURIComponent('Thủ Đức  ')}`);
    kiemTra('GET /phong?khuVuc=Thủ Đức (kèm khoảng trắng) trả đúng số phòng như Thủ Đức',
      r.status === 200 && Array.isArray(r.body) && r.body.length === demThongThuong && r.body.length >= 1
      && r.body.every((x) => x.khu_tro_id === khuThuDucId),
      () => JSON.stringify({ n: r.body && r.body.length, mong: demThongThuong }));

    r = await goi('GET', `/phong?khuVuc=${encodeURIComponent('thủ đức')}`);
    kiemTra('GET /phong?khuVuc không phân biệt hoa thường',
      r.status === 200 && Array.isArray(r.body) && r.body.length === demThongThuong,
      () => JSON.stringify({ n: r.body && r.body.length, mong: demThongThuong }));

    r = await goi('GET', `/phong?khuVuc=${encodeURIComponent('%')}`);
    kiemTra('GET /phong?khuVuc=% không bị hiểu là wildcard LIKE',
      r.status === 200 && Array.isArray(r.body) && r.body.length === 0, () => JSON.stringify(r.body && r.body.length));

    r = await goi('GET', `/phong?khuVuc=${encodeURIComponent('Thủ_Đức')}`);
    kiemTra('GET /phong?khuVuc=Thủ_Đức không bị hiểu là wildcard _',
      r.status === 200 && Array.isArray(r.body) && r.body.length === 0, () => JSON.stringify(r.body && r.body.length));

    // 20.2 C6: GET /phong/:id trả mảng anh_phong + giữ anh_url; GET /phong giữ ảnh bìa
    r = await goi('GET', '/phong/16');
    const dsAnhSeed = Array.isArray(r.body.anh_phong) ? r.body.anh_phong : [];
    kiemTra('GET /phong/:id trả anh_phong (ảnh đại diện trước) và giữ anh_url',
      r.status === 200 && dsAnhSeed.length === 1 && !!r.body.anh_url
      && dsAnhSeed[0].la_dai_dien === true && dsAnhSeed[0].url === r.body.anh_url,
      () => JSON.stringify({ anh_url: r.body && r.body.anh_url, anh_phong: r.body && r.body.anh_phong }));

    r = await goi('GET', '/phong?trangThai=ALL&limit=100');
    kiemTra('GET /phong danh sách vẫn giữ ảnh bìa anh_url',
      r.status === 200 && r.body.length > 0 && r.body.every((x) => 'anh_url' in x)
      && r.body.some((x) => !!x.anh_url),
      () => JSON.stringify(r.body && r.body.length));

    r = await goi('POST', '/phong', {
      token: admin,
      body: { khu_tro_id: khuRongId, so_phong: 'C6-ANH', dien_tich: 22, gia_thue: 2500000, suc_chua: 2 },
    });
    const phongC6Id = r.body.id;
    r = await goi('GET', `/phong/${phongC6Id}`);
    kiemTra('Phòng chưa có ảnh trả anh_phong rỗng và anh_url null',
      r.status === 200 && Array.isArray(r.body.anh_phong) && r.body.anh_phong.length === 0 && r.body.anh_url === null,
      () => JSON.stringify({ anh_url: r.body && r.body.anh_url, anh_phong: r.body && r.body.anh_phong }));

    r = await goi('POST', `/phong/${phongC6Id}/anh`, { token: admin, body: fdAnh(anhJpeg, 'image/jpeg', 'c6a.jpg') });
    const anhC6Dau = r.body;
    r = await goi('POST', `/phong/${phongC6Id}/anh`, { token: admin, body: fdAnh(anhJpeg, 'image/jpeg', 'c6b.jpg') });
    const anhC6Hai = r.body;
    r = await goi('GET', `/phong/${phongC6Id}`);
    const dsAnhC6 = r.body.anh_phong || [];
    kiemTra('Phòng nhiều ảnh: anh_phong đủ 2 ảnh, đại diện xếp trước, theo thu_tu',
      r.status === 200 && dsAnhC6.length === 2
      && dsAnhC6[0].id === anhC6Dau.id && dsAnhC6[0].la_dai_dien === true
      && dsAnhC6[1].id === anhC6Hai.id && dsAnhC6[1].la_dai_dien === false
      && dsAnhC6[0].thu_tu === 1 && dsAnhC6[1].thu_tu === 2
      && r.body.anh_url === anhC6Dau.url,
      () => JSON.stringify({ anh_url: r.body && r.body.anh_url, ds: dsAnhC6.map((x) => ({ id: x.id, dd: x.la_dai_dien, tt: x.thu_tu })) }));

    // 20.3 C1: Khai báo lưu trú phía khách (GET cua-toi, POST, PUT)
    const hdTenant2 = (await client.query(
      `SELECT h.id, h.phong_id, p.so_phong, p.khu_tro_id, k.ten AS ten_khu
         FROM hop_dong h
         JOIN phong p ON p.id = h.phong_id
         JOIN khu_tro k ON k.id = p.khu_tro_id
        WHERE h.nguoi_thue_id = $1 AND h.trang_thai IN ('HIEU_LUC', 'CHO_CHAM_DUT')
        ORDER BY h.id LIMIT 1`,
      [tenant2Id]
    )).rows[0];
    kiemTra('Có hợp đồng hiệu lực của người thuê 02 để test lưu trú', !!hdTenant2, () => JSON.stringify(hdTenant2));

    r = await goi('GET', '/luu-tru/cua-toi');
    kiemTra('GET /luu-tru/cua-toi thiếu token trả 401', r.status === 401, () => JSON.stringify(r.body));

    r = await goi('GET', '/luu-tru/cua-toi', { token: admin });
    kiemTra('Chủ trọ gọi /luu-tru/cua-toi trả 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('GET', '/luu-tru/cua-toi', { token: tenant2 });
    const ltCuaToi = Array.isArray(r.body) ? r.body : [];
    const ltSeed = ltCuaToi.find((x) => x.nhom_khai === 'seed-o-ghep-001');
    kiemTra('GET /luu-tru/cua-toi trả khai báo của chính mình kèm phòng/khu/người duyệt',
      r.status === 200 && ltCuaToi.length >= 1
      && ltCuaToi.every((x) => x.nguoi_thue_id === tenant2Id)
      && !!ltSeed && ltSeed.so_phong === '102' && ltSeed.khu_tro_id === hdTenant2.khu_tro_id
      && ltSeed.ten_khu === hdTenant2.ten_khu && typeof ltSeed.khu_vuc === 'string'
      && 'ten_nguoi_duyet' in ltSeed
      && ltSeed.ngay_sinh === '2001-11-02'
      && ltCuaToi.every((x) => x.ngay_sinh === null || /^\d{4}-\d{2}-\d{2}$/.test(String(x.ngay_sinh))),
      () => JSON.stringify(ltCuaToi.map((x) => ({ id: x.id, nhom: x.nhom_khai, phong: x.so_phong, khu: x.ten_khu, ngay_sinh: x.ngay_sinh }))));

    r = await goi('POST', '/luu-tru', {
      token: admin,
      body: { phong_id: hdTenant2.phong_id, hinh_thuc: 'O_GHEP', ho_ten: 'Không Đúng Quyền', cccd: '079090000299' },
    });
    kiemTra('Chủ trọ gọi POST /luu-tru trả 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('POST', '/luu-tru', {
      token: tenant2,
      body: { hinh_thuc: 'O_GHEP', ho_ten: 'Thiếu Phòng', cccd: '079090000211' },
    });
    kiemTra('Khai báo lưu trú thiếu phong_id trả 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('POST', '/luu-tru', {
      token: tenant2,
      body: { phong_id: hdTenant2.phong_id, hinh_thuc: 'O_GHEP', ho_ten: 'CCCD Tám Số', cccd: '12345678' },
    });
    kiemTra('POST /luu-tru CCCD 8 số trả 400 tiếng Việt',
      r.status === 400 && /9 hoặc 12/.test(r.body.loi || ''), () => JSON.stringify(r.body));

    r = await goi('POST', '/luu-tru', {
      token: tenant2,
      body: {
        phong_id: hdTenant2.phong_id,
        hinh_thuc: 'GIA_DINH',
        dai_dien: { ho_ten: 'Trùng Trong Nhóm', cccd: '079090000212' },
        thanh_vien: [{ ho_ten: 'Cũng Trùng', cccd: '079090000212', quan_he: 'Anh em' }],
      },
    });
    kiemTra('POST /luu-tru CCCD trùng trong payload trả 400',
      r.status === 400 && /trùng/.test(r.body.loi || ''), () => JSON.stringify(r.body));

    r = await goi('POST', '/luu-tru', {
      token: tenant2,
      body: {
        phong_id: hdTenant2.phong_id,
        hinh_thuc: 'O_GHEP',
        ho_ten: 'Ở Ghép Kèm Thành Viên',
        cccd: '079090000213',
        thanh_vien: [{ ho_ten: 'Không Được Kèm', cccd: '079090000214' }],
      },
    });
    kiemTra('POST /luu-tru ở ghép kèm thành viên trả 400', r.status === 400, () => JSON.stringify(r.body));

    r = await goi('POST', '/luu-tru', {
      token: tenant2,
      body: { phong_id: hdTenant2.phong_id, hinh_thuc: 'TAP_THE', ho_ten: 'Sai Hình Thức', cccd: '079090000215' },
    });
    kiemTra('POST /luu-tru hình thức không hợp lệ trả 400', r.status === 400, () => JSON.stringify(r.body));

    const phongKhongThue = (await client.query(
      'SELECT id FROM phong WHERE id <> $1 ORDER BY id LIMIT 1', [hdTenant2.phong_id]
    )).rows[0].id;
    r = await goi('POST', '/luu-tru', {
      token: tenant2,
      body: { phong_id: phongKhongThue, hinh_thuc: 'O_GHEP', ho_ten: 'Không Thuê Phòng', cccd: '079090000216' },
    });
    kiemTra('POST /luu-tru phòng không có hợp đồng hiệu lực trả 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('POST', '/luu-tru', {
      token: tenant2,
      body: { phong_id: hdTenant2.phong_id, hinh_thuc: 'O_GHEP', ho_ten: 'Trùng CCCD Đang Ở', cccd: '079090000001' },
    });
    kiemTra('POST /luu-tru CCCD đã có người đang ở/khai báo trả 409 tiếng Việt',
      r.status === 409 && /CCCD/.test(r.body.loi || '') && /đang/.test(r.body.loi || ''),
      () => JSON.stringify(r.body));

    r = await goi('POST', '/luu-tru', {
      token: tenant2,
      body: {
        phong_id: hdTenant2.phong_id,
        hinh_thuc: 'GIA_DINH',
        dai_dien: {
          ho_ten: 'Trần Gia Đình', cccd: '079090000201', ngay_sinh: '1990-05-10',
          sdt: '0901234567', quan_he: 'Bản thân',
        },
        thanh_vien: [
          { ho_ten: 'Lê Thành Viên', cccd: '079090000202', ngay_sinh: '1992-08-20', quan_he: 'Vợ/Chồng' },
          { ho_ten: 'Trần Gia Con', cccd: '079090000203', ngay_sinh: '2015-01-01', quan_he: 'Con' },
        ],
      },
    });
    const gdC1 = r.body;
    kiemTra('POST /luu-tru GIA_DINH trả 201: sinh nhóm gd-, đủ 3 bản ghi CHO_DUYET',
      r.status === 201 && /^gd-[0-9a-f]{12}$/.test(gdC1.nhom_khai || '')
      && gdC1.hinh_thuc === 'GIA_DINH' && gdC1.phong_id === hdTenant2.phong_id
      && gdC1.so_phong === hdTenant2.so_phong && gdC1.ten_khu === hdTenant2.ten_khu
      && gdC1.so_ban_ghi === 3 && Array.isArray(gdC1.ban_ghi) && gdC1.ban_ghi.length === 3
      && gdC1.ban_ghi.every((x) => x.nhom_khai === gdC1.nhom_khai && x.trang_thai === 'CHO_DUYET' && x.nguoi_thue_id === tenant2Id)
      && gdC1.ban_ghi[0].vai_tro === 'DAI_DIEN' && gdC1.ban_ghi[0].cccd === '079090000201'
      && gdC1.ban_ghi[0].quan_he === 'Bản thân'
      && gdC1.ban_ghi[0].ngay_sinh === '1990-05-10'
      && gdC1.ban_ghi[1].vai_tro === 'THANH_VIEN' && gdC1.ban_ghi[1].cccd === '079090000202'
      && gdC1.ban_ghi[1].ngay_sinh === '1992-08-20'
      && gdC1.ban_ghi[2].vai_tro === 'THANH_VIEN' && gdC1.ban_ghi[2].cccd === '079090000203'
      && gdC1.ban_ghi[2].ngay_sinh === '2015-01-01',
      () => JSON.stringify(r.body));
    const gdC1Id = gdC1.ban_ghi[0].id;

    const tbGdC1 = await client.query(
      `SELECT nguoi_nhan_id, tieu_de, noi_dung, doi_tuong_id
         FROM thong_bao
        WHERE loai = 'LUU_TRU' AND doi_tuong_id = $1
        ORDER BY nguoi_nhan_id`,
      [gdC1Id]
    );
    kiemTra('Hook POST /luu-tru gửi 1 thông báo/nhóm cho chủ trọ + quản lý, doi_tuong_id = đại diện',
      tbGdC1.rows.length === 2
      && JSON.stringify(tbGdC1.rows.map((x) => x.nguoi_nhan_id)) === JSON.stringify([adminId, quanLyId])
      && tbGdC1.rows.every((x) => x.tieu_de === 'Khai báo lưu trú mới' && /3 người/.test(x.noi_dung)),
      () => JSON.stringify(tbGdC1.rows));

    r = await goi('POST', '/luu-tru', {
      token: tenant2,
      body: {
        phong_id: hdTenant2.phong_id,
        hinh_thuc: 'O_GHEP',
        ho_ten: 'Phạm Ở Ghép', cccd: '079090000204', ngay_sinh: '2000-02-02', sdt: '0901234568',
      },
    });
    const ogC1 = r.body;
    kiemTra('POST /luu-tru O_GHEP trả 201: sinh nhóm og-, 1 bản ghi BAN_THAN',
      r.status === 201 && /^og-[0-9a-f]{12}$/.test(ogC1.nhom_khai || '')
      && ogC1.hinh_thuc === 'O_GHEP' && ogC1.so_ban_ghi === 1
      && ogC1.ban_ghi.length === 1 && ogC1.ban_ghi[0].vai_tro === 'BAN_THAN'
      && ogC1.ban_ghi[0].cccd === '079090000204' && ogC1.ban_ghi[0].trang_thai === 'CHO_DUYET',
      () => JSON.stringify(r.body));
    const ogC1Id = ogC1.ban_ghi[0].id;
    const tbOgC1 = await client.query(
      `SELECT nguoi_nhan_id, tieu_de, doi_tuong_id FROM thong_bao
        WHERE loai = 'LUU_TRU' AND doi_tuong_id = $1 ORDER BY nguoi_nhan_id`,
      [ogC1Id]
    );
    kiemTra('Hook POST /luu-tru ở ghép báo chủ trọ + quản lý đúng bản ghi',
      tbOgC1.rows.length === 2
      && JSON.stringify(tbOgC1.rows.map((x) => x.nguoi_nhan_id)) === JSON.stringify([adminId, quanLyId])
      && tbOgC1.rows.every((x) => x.tieu_de === 'Khai báo lưu trú mới'),
      () => JSON.stringify(tbOgC1.rows));

    // Nhóm để test PUT (sửa + gửi lại)
    r = await goi('POST', '/luu-tru', {
      token: tenant2,
      body: {
        phong_id: hdTenant2.phong_id,
        hinh_thuc: 'GIA_DINH',
        dai_dien: { ho_ten: 'Ngô Văn Sửa', cccd: '079090000205' },
        thanh_vien: [{ ho_ten: 'Ngô Thị Sửa', cccd: '079090000206', quan_he: 'Vợ' }],
      },
    });
    const nhomPut = r.body.nhom_khai;
    const anchorPutId = r.body.ban_ghi[0].id;
    const thanhVienPutId = r.body.ban_ghi[1].id;
    kiemTra('Tạo nhóm GIA_DINH 2 người để test PUT trả 201',
      r.status === 201 && r.body.so_ban_ghi === 2 && /^gd-[0-9a-f]{12}$/.test(nhomPut || ''),
      () => JSON.stringify(r.body));

    const bodyPutHopLe = {
      phong_id: hdTenant2.phong_id,
      hinh_thuc: 'GIA_DINH',
      dai_dien: { ho_ten: 'Ngô Văn Sửa', cccd: '079090000205' },
      thanh_vien: [{ ho_ten: 'Ngô Thị Sửa', cccd: '079090000206', quan_he: 'Vợ' }],
    };

    r = await goi('PUT', `/luu-tru/${anchorPutId}`, { token: admin, body: bodyPutHopLe });
    kiemTra('Chủ trọ gọi PUT /luu-tru/:id trả 403', r.status === 403, () => JSON.stringify(r.body));

    r = await goi('PUT', `/luu-tru/${anchorPutId}`, { token: tenant, body: bodyPutHopLe });
    kiemTra('Người thuê khác sửa khai báo không phải của mình trả 404', r.status === 404, () => JSON.stringify(r.body));

    r = await goi('PUT', `/luu-tru/${anchorPutId}`, {
      token: tenant2,
      body: {
        phong_id: hdTenant2.phong_id,
        hinh_thuc: 'GIA_DINH',
        dai_dien: { ho_ten: 'Ngô Văn Sửa', cccd: '079090000205' },
        thanh_vien: [{ ho_ten: 'Trùng Người Khác', cccd: '079090000001' }],
      },
    });
    kiemTra('PUT /luu-tru trùng CCCD người khác trả 409',
      r.status === 409 && /CCCD/.test(r.body.loi || ''), () => JSON.stringify(r.body));

    r = await goi('PATCH', `/luu-tru/${anchorPutId}/duyet`, {
      token: admin,
      body: { trang_thai: 'TU_CHOI', ly_do: 'Thiếu giấy tờ', ca_nhom: true },
    });
    kiemTra('Chủ trọ từ chối cả nhóm 2 người trả 200', r.status === 200 && r.body.so_ban_ghi_cap_nhat === 2, () => JSON.stringify(r.body));

    r = await goi('PUT', `/luu-tru/${anchorPutId}`, {
      token: tenant2,
      body: {
        phong_id: hdTenant2.phong_id,
        hinh_thuc: 'GIA_DINH',
        dai_dien: {
          ho_ten: 'Ngô Văn Sửa', cccd: '079090000206', ngay_sinh: '1988-04-04',
          sdt: '0901111222', quan_he: 'Bản thân',
        },
        thanh_vien: [
          { ho_ten: 'Ngô Thị Sửa', cccd: '079090000205', quan_he: 'Vợ' },
          { ho_ten: 'Ngô Gia Bảo', cccd: '079090000208', ngay_sinh: '2016-06-06', quan_he: 'Con' },
        ],
      },
    });
    const putOk = r.body;
    kiemTra('PUT /luu-tru sau TU_CHOI: giữ id đại diện, đổi chéo CCCD, thêm thành viên, reset CHO_DUYET',
      r.status === 200 && putOk.nhom_khai === nhomPut && putOk.hinh_thuc === 'GIA_DINH'
      && putOk.so_ban_ghi === 3 && putOk.ban_ghi.length === 3
      && putOk.ban_ghi[0].id === anchorPutId && putOk.ban_ghi[0].vai_tro === 'DAI_DIEN'
      && putOk.ban_ghi[0].cccd === '079090000206' && putOk.ban_ghi[0].trang_thai === 'CHO_DUYET'
      && putOk.ban_ghi[0].ngay_sinh === '1988-04-04'
      && putOk.ban_ghi[1].id === thanhVienPutId && putOk.ban_ghi[1].vai_tro === 'THANH_VIEN'
      && putOk.ban_ghi[1].cccd === '079090000205' && putOk.ban_ghi[1].ngay_sinh === null
      && putOk.ban_ghi[2].vai_tro === 'THANH_VIEN' && putOk.ban_ghi[2].cccd === '079090000208'
      && putOk.ban_ghi[2].ngay_sinh === '2016-06-06'
      && putOk.ban_ghi.every((x) => x.nhom_khai === nhomPut && x.trang_thai === 'CHO_DUYET'
        && x.ly_do_tu_choi === null && x.nguoi_duyet_id === null && x.duyet_luc === null),
      () => JSON.stringify(r.body));

    const nhomSauPut = await client.query(
      `SELECT id, trang_thai, ly_do_tu_choi, cap_nhat_luc FROM nguoi_luu_tru
        WHERE nhom_khai = $1 AND phong_id = $2 ORDER BY id`, [nhomPut, hdTenant2.phong_id]
    );
    kiemTra('CSDL nhóm sau PUT còn đúng 3 dòng CHO_DUYET, không còn lý do từ chối',
      nhomSauPut.rows.length === 3 && nhomSauPut.rows.every((x) => x.trang_thai === 'CHO_DUYET' && x.ly_do_tu_choi === null),
      () => JSON.stringify(nhomSauPut.rows));

    const tbGuiLai = await client.query(
      `SELECT nguoi_nhan_id, tieu_de, noi_dung, doi_tuong_id FROM thong_bao
        WHERE loai = 'LUU_TRU' AND tieu_de = 'Khai báo lưu trú được gửi lại' AND doi_tuong_id = $1
        ORDER BY nguoi_nhan_id`,
      [anchorPutId]
    );
    kiemTra('Hook PUT /luu-tru gửi thông báo "gửi lại" cho chủ trọ + quản lý, doi_tuong_id = id đại diện',
      tbGuiLai.rows.length === 2
      && JSON.stringify(tbGuiLai.rows.map((x) => x.nguoi_nhan_id)) === JSON.stringify([adminId, quanLyId])
      && tbGuiLai.rows.every((x) => /gửi lại/.test(x.noi_dung)),
      () => JSON.stringify(tbGuiLai.rows));

    r = await goi('PUT', `/luu-tru/${anchorPutId}`, {
      token: tenant2,
      body: {
        phong_id: hdTenant2.phong_id,
        hinh_thuc: 'O_GHEP',
        ho_ten: 'Ngô Văn Ở Ghép', cccd: '079090000209', sdt: '0901111333',
      },
    });
    kiemTra('PUT /luu-tru đổi hình thức sang O_GHEP: đổi nhóm og-, giữ id đại diện, xóa thành viên cũ',
      r.status === 200 && /^og-[0-9a-f]{12}$/.test(r.body.nhom_khai || '') && r.body.nhom_khai !== nhomPut
      && r.body.hinh_thuc === 'O_GHEP' && r.body.so_ban_ghi === 1
      && r.body.ban_ghi.length === 1 && r.body.ban_ghi[0].id === anchorPutId
      && r.body.ban_ghi[0].vai_tro === 'BAN_THAN' && r.body.ban_ghi[0].cccd === '079090000209'
      && r.body.ban_ghi[0].trang_thai === 'CHO_DUYET',
      () => JSON.stringify(r.body));
    const conLai = await client.query(
      'SELECT count(*)::int AS n FROM nguoi_luu_tru WHERE nhom_khai = $1', [nhomPut]
    );
    kiemTra('Nhóm cũ không còn dòng thừa sau khi đổi hình thức', conLai.rows[0].n === 0, () => JSON.stringify(conLai.rows[0]));

    r = await goi('PATCH', `/luu-tru/${anchorPutId}/duyet`, { token: admin, body: { trang_thai: 'DA_DUYET' } });
    kiemTra('Chủ trọ duyệt khai báo ở ghép sau PUT trả 200', r.status === 200 && r.body.trang_thai === 'DA_DUYET', () => JSON.stringify(r.body));

    r = await goi('PUT', `/luu-tru/${anchorPutId}`, {
      token: tenant2,
      body: { phong_id: hdTenant2.phong_id, hinh_thuc: 'O_GHEP', ho_ten: 'Sửa Khi Đã Duyệt', cccd: '079090000209' },
    });
    kiemTra('PUT /luu-tru khai báo đã DA_DUYET trả 409',
      r.status === 409 && /không thể sửa|đã được duyệt/.test(r.body.loi || ''), () => JSON.stringify(r.body));
    const sau409 = await client.query(
      'SELECT ho_ten, trang_thai FROM nguoi_luu_tru WHERE id = $1', [anchorPutId]
    );
    kiemTra('PUT bị 409 không làm thay đổi dữ liệu (rollback)',
      sau409.rows[0].ho_ten === 'Ngô Văn Ở Ghép' && sau409.rows[0].trang_thai === 'DA_DUYET',
      () => JSON.stringify(sau409.rows[0]));

    // 20.4 C10: Hook thông báo tại lịch xem, thanh toán, sự cố (đúng khu)
    const phongTrongC10 = (await client.query(
      `SELECT p.id, p.so_phong, p.khu_tro_id, k.ten AS ten_khu
         FROM phong p JOIN khu_tro k ON k.id = p.khu_tro_id
        WHERE p.trang_thai = 'TRONG' AND k.chu_tro_id = $1
        ORDER BY p.id LIMIT 1`,
      [adminId]
    )).rows[0];
    const thoiGianC10 = new Date(Date.now() + 5 * 86400000 + 3600000).toISOString();
    r = await goi('POST', '/lich-xem-phong', { token: tenant2, body: { phong_id: phongTrongC10.id, thoi_gian: thoiGianC10 } });
    const lichC10Id = r.body && r.body.id;
    kiemTra('POST /lich-xem-phong vẫn trả 201 kèm so_phong', r.status === 201 && lichC10Id && r.body.so_phong === phongTrongC10.so_phong && r.body.trang_thai === 'CHO_XAC_NHAN', () => JSON.stringify(r.body));

    const tbLichMoi = await client.query(
      `SELECT nguoi_nhan_id, tieu_de, noi_dung, doi_tuong_id FROM thong_bao
        WHERE loai = 'LICH_XEM' AND tieu_de = 'Lịch xem phòng mới' AND doi_tuong_id = $1
        ORDER BY nguoi_nhan_id`,
      [lichC10Id]
    );
    kiemTra('Hook POST /lich-xem-phong báo chủ trọ + quản lý khu, doi_tuong_id = lịch',
      tbLichMoi.rows.length === 2
      && JSON.stringify(tbLichMoi.rows.map((x) => x.nguoi_nhan_id)) === JSON.stringify([adminId, quanLyId])
      && tbLichMoi.rows.every((x) => new RegExp(`phòng ${phongTrongC10.so_phong}`).test(x.noi_dung)
        && /\d{2}\/\d{2}\/\d{4} \d{2}:\d{2}/.test(x.noi_dung)),
      () => JSON.stringify(tbLichMoi.rows));

    r = await goi('DELETE', `/lich-xem-phong/${lichC10Id}`, { token: tenant2 });
    kiemTra('DELETE /lich-xem-phong/:id vẫn trả 200 kèm lịch đã hủy',
      r.status === 200 && r.body.da_huy === true && r.body.lich && r.body.lich.id === lichC10Id, () => JSON.stringify(r.body));

    const tbHuyLich = await client.query(
      `SELECT nguoi_nhan_id, tieu_de, noi_dung, doi_tuong_id FROM thong_bao
        WHERE loai = 'LICH_XEM' AND tieu_de = 'Khách đã hủy lịch xem phòng' AND doi_tuong_id = $1
        ORDER BY nguoi_nhan_id`,
      [lichC10Id]
    );
    kiemTra('Hook DELETE /lich-xem-phong báo chủ trọ + quản lý khu là khách đã hủy',
      tbHuyLich.rows.length === 2
      && JSON.stringify(tbHuyLich.rows.map((x) => x.nguoi_nhan_id)) === JSON.stringify([adminId, quanLyId])
      && tbHuyLich.rows.every((x) => new RegExp(`phòng ${phongTrongC10.so_phong}`).test(x.noi_dung)),
      () => JSON.stringify(tbHuyLich.rows));
    const lichDaXoa = await client.query('SELECT count(*)::int AS n FROM lich_xem_phong WHERE id = $1', [lichC10Id]);
    kiemTra('Lịch xem đã bị xóa sau khi khách hủy', lichDaXoa.rows[0].n === 0, () => JSON.stringify(lichDaXoa.rows[0]));

    r = await goi('GET', '/thong-bao?loai=LICH_XEM', { token: chuB });
    kiemTra('Chủ trọ khu B không nhận thông báo lịch xem khu A',
      r.status === 200 && Array.isArray(r.body) && !r.body.some((x) => x.doi_tuong_id === lichC10Id),
      () => JSON.stringify(r.body));

    // Thanh toán: dùng người thuê 03 (có hóa đơn còn nợ, chưa có giao dịch chờ xác nhận)
    r = await goi('POST', '/auth/dang-nhap', { body: { email: 'nguoithue03@555rental.vn', matKhau: '123456' } });
    const tenant3 = r.body.token;
    const tenant3Id = r.body.nguoiDung.id;
    kiemTra('Đăng nhập người thuê 03 trả 200', r.status === 200 && !!tenant3 && r.body.nguoiDung.vai_tro === 'NGUOI_THUE', () => JSON.stringify(r.body));

    const hdThanhToanC10 = (await client.query(
      `SELECT hd.id, hd.thang, hd.tong_tien, hd.da_thu, p.so_phong, p.khu_tro_id, k.ten AS ten_khu
         FROM hoa_don hd
         JOIN hop_dong h ON h.id = hd.hop_dong_id
         JOIN phong p ON p.id = h.phong_id
         JOIN khu_tro k ON k.id = p.khu_tro_id
        WHERE h.nguoi_thue_id = $1 AND hd.tong_tien > hd.da_thu
          AND NOT EXISTS (
            SELECT 1 FROM thanh_toan tt WHERE tt.hoa_don_id = hd.id AND tt.xac_nhan_boi IS NULL
          )
        ORDER BY hd.id DESC LIMIT 1`,
      [tenant3Id]
    )).rows[0];
    kiemTra('Có hóa đơn còn nợ của người thuê 03 để test thanh toán', !!hdThanhToanC10, () => JSON.stringify(hdThanhToanC10));

    r = await goi('POST', '/thanh-toan', {
      token: tenant3,
      body: {
        hoa_don_id: hdThanhToanC10.id, so_tien: 100000, hinh_thuc: 'CHUYEN_KHOAN',
        anh_bien_lai: 'https://picsum.photos/seed/c10-thanh-toan/600/800',
      },
    });
    kiemTra('POST /thanh-toan vẫn trả 201 đúng cấu trúc {thanh_toan, hoa_don, thong_diep}',
      r.status === 201 && r.body.thanh_toan && r.body.thanh_toan.xac_nhan_boi === null
      && r.body.thanh_toan.hoa_don_id === hdThanhToanC10.id
      && r.body.hoa_don && r.body.hoa_don.id === hdThanhToanC10.id
      && r.body.hoa_don.con_no === hdThanhToanC10.tong_tien - hdThanhToanC10.da_thu
      && typeof r.body.thong_diep === 'string',
      () => JSON.stringify(r.body));

    const tbThanhToanMoi = await client.query(
      `SELECT nguoi_nhan_id, tieu_de, noi_dung, doi_tuong_id FROM thong_bao
        WHERE loai = 'THANH_TOAN' AND tieu_de = 'Xác nhận thanh toán mới' AND doi_tuong_id = $1
        ORDER BY nguoi_nhan_id`,
      [hdThanhToanC10.id]
    );
    kiemTra('Hook POST /thanh-toan báo chủ trọ + quản lý khu, doi_tuong_id = hóa đơn',
      tbThanhToanMoi.rows.length === 2
      && JSON.stringify(tbThanhToanMoi.rows.map((x) => x.nguoi_nhan_id)) === JSON.stringify([adminId, quanLyId])
      && tbThanhToanMoi.rows.every((x) => /100000/.test(x.noi_dung)
        && x.noi_dung.includes(`phòng ${hdThanhToanC10.so_phong}`)),
      () => JSON.stringify(tbThanhToanMoi.rows));

    r = await goi('GET', '/thong-bao?loai=THANH_TOAN', { token: admin });
    kiemTra('Chủ trọ nhận thông báo xác nhận thanh toán mới qua API',
      r.status === 200 && r.body.some((x) => x.doi_tuong_id === hdThanhToanC10.id && x.tieu_de === 'Xác nhận thanh toán mới'),
      () => JSON.stringify(r.body && r.body.map((x) => ({ id: x.doi_tuong_id, td: x.tieu_de }))));
    r = await goi('GET', '/thong-bao?loai=THANH_TOAN', { token: chuB });
    kiemTra('Chủ trọ khu B không nhận thông báo thanh toán khu A',
      r.status === 200 && !r.body.some((x) => x.doi_tuong_id === hdThanhToanC10.id), () => JSON.stringify(r.body));

    r = await goi('POST', '/bao-su-co', {
      token: tenant2,
      body: {
        phong_id: hdTenant2.phong_id, loai: 'Hỏng khóa cửa',
        mo_ta: 'Cửa phòng bị kẹt khóa sau khi mưa lớn',
      },
    });
    const suCoC10 = r.body;
    kiemTra('POST /bao-su-co vẫn trả 201 bản ghi sự cố MOI',
      r.status === 201 && suCoC10 && suCoC10.trang_thai === 'MOI'
      && suCoC10.nguoi_bao_id === tenant2Id && suCoC10.phong_id === hdTenant2.phong_id,
      () => JSON.stringify(r.body));

    const tbSuCoMoi = await client.query(
      `SELECT nguoi_nhan_id, tieu_de, noi_dung, doi_tuong_id FROM thong_bao
        WHERE loai = 'SU_CO' AND tieu_de = 'Sự cố mới cần xử lý' AND doi_tuong_id = $1
        ORDER BY nguoi_nhan_id`,
      [suCoC10.id]
    );
    kiemTra('Hook POST /bao-su-co báo chủ trọ + quản lý khu, doi_tuong_id = sự cố',
      tbSuCoMoi.rows.length === 2
      && JSON.stringify(tbSuCoMoi.rows.map((x) => x.nguoi_nhan_id)) === JSON.stringify([adminId, quanLyId])
      && tbSuCoMoi.rows.every((x) => /Hỏng khóa cửa/.test(x.noi_dung)
        && x.noi_dung.includes(`phòng ${hdTenant2.so_phong}`)),
      () => JSON.stringify(tbSuCoMoi.rows));

    r = await goi('GET', '/thong-bao?loai=SU_CO', { token: quanLy });
    kiemTra('Quản lý nhận thông báo sự cố mới qua API',
      r.status === 200 && r.body.some((x) => x.doi_tuong_id === suCoC10.id && x.tieu_de === 'Sự cố mới cần xử lý'),
      () => JSON.stringify(r.body && r.body.map((x) => ({ id: x.doi_tuong_id, td: x.tieu_de }))));
    r = await goi('GET', '/thong-bao?loai=SU_CO', { token: chuB });
    kiemTra('Chủ trọ khu B không nhận thông báo sự cố khu A',
      r.status === 200 && !r.body.some((x) => x.doi_tuong_id === suCoC10.id), () => JSON.stringify(r.body));

    // 20.5 C11: GET /hop-dong/cua-toi mặc định gồm HIEU_LUC/CHO_CHAM_DUT/DA_CHAM_DUT + trường chấm dứt
    const hdTenant2C11 = (await client.query(
      `SELECT h.id, h.phong_id
         FROM hop_dong h
         JOIN phong p ON p.id = h.phong_id
         JOIN khu_tro k ON k.id = p.khu_tro_id
        WHERE h.nguoi_thue_id = $1 AND h.trang_thai = 'HIEU_LUC' AND k.chu_tro_id = $2
        ORDER BY h.id LIMIT 1`,
      [tenant2Id, adminId]
    )).rows[0];
    kiemTra('Có hợp đồng HIEU_LUC của người thuê 02 để test C11', !!hdTenant2C11, () => JSON.stringify(hdTenant2C11));

    const phongHdPhu = (await client.query(
      'SELECT id FROM phong WHERE id <> $1 ORDER BY id DESC LIMIT 1', [hdTenant2C11.phong_id]
    )).rows[0].id;
    const hdPhuC11 = (await client.query(
      `INSERT INTO hop_dong (phong_id, nguoi_thue_id, bat_dau, ket_thuc, tien_coc, so_nguoi, trang_thai)
       VALUES ($1, $2, CURRENT_DATE - 30, CURRENT_DATE + 180, 0, 1, 'HIEU_LUC') RETURNING id`,
      [phongHdPhu, tenant2Id]
    )).rows[0].id;

    r = await goi('GET', '/hop-dong/cua-toi', { token: tenant2 });
    const hdMainC11 = (r.body || []).find((x) => x.id === hdTenant2C11.id);
    const hdPhuRow = (r.body || []).find((x) => x.id === hdPhuC11);
    kiemTra('GET /hop-dong/cua-toi mặc định trả HIEU_LUC kèm đủ trường chấm dứt + so_ngay_toi_mong_ket_thuc',
      r.status === 200 && !!hdMainC11 && !!hdPhuRow && hdMainC11.trang_thai === 'HIEU_LUC'
      && hdMainC11.so_ngay_toi_mong_ket_thuc === null && hdPhuRow.so_ngay_toi_mong_ket_thuc === null
      && 'ngay_mong_ket_thuc' in hdMainC11 && 'ly_do_cham_dut' in hdMainC11
      && 'da_ban_giao' in hdMainC11 && 'ban_giao_luc' in hdMainC11 && 'ngay_bao_cham_dut' in hdMainC11
      && hdMainC11.da_ban_giao === false,
      () => JSON.stringify(hdMainC11));

    r = await goi('POST', `/hop-dong/${hdTenant2C11.id}/cham-dut`, {
      token: admin,
      body: { ngay_mong_ket_thuc: ngay7, ly_do: 'Test C11 báo trước 7 ngày' },
    });
    kiemTra('Báo chấm dứt hợp đồng người thuê 02 trả 200 (CHO_CHAM_DUT, còn 7 ngày)',
      r.status === 200 && r.body.trang_thai === 'CHO_CHAM_DUT' && r.body.so_ngay_toi_mong_ket_thuc === 7,
      () => JSON.stringify(r.body));

    r = await goi('GET', '/hop-dong/cua-toi', { token: tenant2 });
    const hdChoC11 = (r.body || []).find((x) => x.id === hdTenant2C11.id);
    const idxPhu1 = (r.body || []).findIndex((x) => x.id === hdPhuC11);
    const idxCho1 = (r.body || []).findIndex((x) => x.id === hdTenant2C11.id);
    kiemTra('Mặc định trả HĐ CHO_CHAM_DUT kèm ngày/lý do/số ngày tới mốc, xếp sau HIEU_LUC',
      r.status === 200 && r.body.length === 2 && !!hdChoC11
      && hdChoC11.trang_thai === 'CHO_CHAM_DUT' && hdChoC11.so_ngay_toi_mong_ket_thuc === 7
      && typeof hdChoC11.ngay_mong_ket_thuc === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(hdChoC11.ngay_mong_ket_thuc) && hdChoC11.ly_do_cham_dut === 'Test C11 báo trước 7 ngày'
      && hdChoC11.nguoi_yeu_cau_id === adminId && typeof hdChoC11.ngay_bao_cham_dut === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(hdChoC11.ngay_bao_cham_dut)
      && hdChoC11.da_ban_giao === false && idxPhu1 === 0 && idxCho1 === 1,
      () => JSON.stringify({ ds: (r.body || []).map((x) => ({ id: x.id, tt: x.trang_thai, n: x.so_ngay_toi_mong_ket_thuc })) }));

    await client.query('UPDATE hop_dong SET ngay_mong_ket_thuc = CURRENT_DATE WHERE id = $1', [hdTenant2C11.id]);
    r = await goi('POST', `/hop-dong/${hdTenant2C11.id}/ban-giao`, { token: admin, body: {} });
    kiemTra('Bàn giao hợp đồng người thuê 02 đúng ngày trả 200 (DA_CHAM_DUT)',
      r.status === 200 && r.body.trang_thai === 'DA_CHAM_DUT' && r.body.da_ban_giao === true,
      () => JSON.stringify(r.body));

    r = await goi('GET', '/hop-dong/cua-toi', { token: tenant2 });
    const hdDaC11 = (r.body || []).find((x) => x.id === hdTenant2C11.id);
    const idxPhu2 = (r.body || []).findIndex((x) => x.id === hdPhuC11);
    const idxDa2 = (r.body || []).findIndex((x) => x.id === hdTenant2C11.id);
    kiemTra('Mặc định trả HĐ DA_CHAM_DUT kèm bàn giao, so_ngay_toi_mong_ket_thuc = 0, xếp sau HIEU_LUC',
      r.status === 200 && r.body.length === 2 && !!hdDaC11
      && hdDaC11.trang_thai === 'DA_CHAM_DUT' && hdDaC11.so_ngay_toi_mong_ket_thuc === 0
      && hdDaC11.da_ban_giao === true && typeof hdDaC11.ban_giao_luc === 'string'
      && /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}(\.\d+)?(Z|[+-]\d{2}:\d{2})$/.test(hdDaC11.ban_giao_luc)
      && hdDaC11.ban_giao_boi === adminId
      && typeof hdDaC11.ngay_mong_ket_thuc === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(hdDaC11.ngay_mong_ket_thuc)
      && typeof hdDaC11.ngay_bao_cham_dut === 'string' && /^\d{4}-\d{2}-\d{2}$/.test(hdDaC11.ngay_bao_cham_dut)
      && idxPhu2 === 0 && idxDa2 === 1,
      () => JSON.stringify(hdDaC11));

    await client.query("UPDATE hop_dong SET trang_thai = 'DA_HUY' WHERE id = $1", [hdPhuC11]);
    r = await goi('GET', '/hop-dong/cua-toi', { token: tenant2 });
    kiemTra('GET /hop-dong/cua-toi mặc định ẩn hợp đồng DA_HUY',
      r.status === 200 && r.body.length === 1 && r.body[0].id === hdTenant2C11.id,
      () => JSON.stringify((r.body || []).map((x) => ({ id: x.id, tt: x.trang_thai }))));

    r = await goi('GET', '/hop-dong/cua-toi?tatCa=1', { token: tenant2 });
    kiemTra('GET /hop-dong/cua-toi?tatCa=1 trả cả DA_HUY, xếp DA_CHAM_DUT trước trạng thái khác',
      r.status === 200 && r.body.length === 2
      && r.body[0].id === hdTenant2C11.id && r.body[0].trang_thai === 'DA_CHAM_DUT'
      && r.body[1].id === hdPhuC11 && r.body[1].trang_thai === 'DA_HUY',
      () => JSON.stringify((r.body || []).map((x) => ({ id: x.id, tt: x.trang_thai }))));

  } catch (e) {
    console.error('LỖI TEST:', e);
    hong++;
  } finally {
    console.log(ketQua.join('\n'));
    console.log(`\n=== KẾT QUẢ: ${dat}/${dem} đạt, ${hong} hỏng ===`);
    await new Promise((resolve) => httpServer.close(resolve));
    await client.end().catch(() => {});
    const { pool } = require(path.join(ROOT, 'src', 'db.js'));
    await pool.end().catch(() => {});
    await server.stop();
    await db.close();
    process.exit(hong > 0 ? 1 : 0);
  }
})();
