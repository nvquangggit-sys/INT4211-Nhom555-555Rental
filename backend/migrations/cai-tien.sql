-- =====================================================================
-- INT4211 - Nhóm 555 - 555Rental
-- migrations/cai-tien.sql - Nâng cấp CSDL cho 6 hạng mục cải tiến sau A15
--
-- ĐẶC ĐIỂM:
--   - KHÔNG xóa bảng/cột/dữ liệu đang có (an toàn cho production).
--   - Chạy lại nhiều lần được (idempotent).
--   - Chạy trên PostgreSQL / Supabase SQL Editor, sau khi đã backup
--     (Supabase -> Database -> Backups hoặc pg_dump).
--
-- NỘI DUNG:
--   1. khu_tro: thêm khu_vuc VARCHAR(80) NOT NULL, điền cho 3 khu hiện có
--      (Bình Thạnh, Thủ Đức, Gò Vấp).
--   2. hop_dong: thêm cột báo chấm dứt / bàn giao, nới trang_thai lên
--      VARCHAR(12) và CHECK thêm CHO_CHAM_DUT, DA_CHAM_DUT.
--   3. lich_xem_phong: thêm nguoi_dan_id, ghi_chu, CHECK thêm DA_XEM.
--   4. Tạo 3 bảng mới: nguoi_luu_tru, anh_phong, thong_bao (+ index).
--   5. Backfill anh_phong từ phong.anh_url (1 ảnh đại diện / phòng).
-- =====================================================================

BEGIN;

-- ---------------------------------------------------------------------
-- 1. khu_tro.khu_vuc
-- ---------------------------------------------------------------------
ALTER TABLE khu_tro ADD COLUMN IF NOT EXISTS khu_vuc VARCHAR(80);

UPDATE khu_tro
   SET khu_vuc = CASE
         WHEN ten ILIKE '%Bình Thạnh%' OR phuong_xa ILIKE '%Bình Thạnh%' THEN 'Bình Thạnh'
         WHEN ten ILIKE '%Thủ Đức%'    OR phuong_xa ILIKE '%Thủ Đức%'    THEN 'Thủ Đức'
         WHEN ten ILIKE '%Gò Vấp%'     OR phuong_xa ILIKE '%Gò Vấp%'     THEN 'Gò Vấp'
         ELSE COALESCE(NULLIF(btrim(phuong_xa), ''), 'Khác')
       END
 WHERE khu_vuc IS NULL OR btrim(khu_vuc) = '';

ALTER TABLE khu_tro ALTER COLUMN khu_vuc SET NOT NULL;

CREATE INDEX IF NOT EXISTS idx_khu_tro_khu_vuc ON khu_tro(khu_vuc);

-- ---------------------------------------------------------------------
-- 2. hop_dong: chấm dứt có báo trước + bàn giao
-- ---------------------------------------------------------------------
ALTER TABLE hop_dong ADD COLUMN IF NOT EXISTS ngay_bao_cham_dut  DATE;
ALTER TABLE hop_dong ADD COLUMN IF NOT EXISTS ngay_mong_ket_thuc DATE;
ALTER TABLE hop_dong ADD COLUMN IF NOT EXISTS ly_do_cham_dut     TEXT;
ALTER TABLE hop_dong ADD COLUMN IF NOT EXISTS nguoi_yeu_cau_id   INTEGER
    REFERENCES nguoi_dung(id) ON DELETE SET NULL;
ALTER TABLE hop_dong ADD COLUMN IF NOT EXISTS da_ban_giao        BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE hop_dong ADD COLUMN IF NOT EXISTS ban_giao_luc       TIMESTAMPTZ;
ALTER TABLE hop_dong ADD COLUMN IF NOT EXISTS ban_giao_boi       INTEGER
    REFERENCES nguoi_dung(id) ON DELETE SET NULL;

-- CHO_CHAM_DUT dài 12 ký tự > VARCHAR(10) cũ nên phải nới cột trước khi đổi CHECK
ALTER TABLE hop_dong ALTER COLUMN trang_thai TYPE VARCHAR(12);

ALTER TABLE hop_dong DROP CONSTRAINT IF EXISTS hop_dong_trang_thai_ck;
ALTER TABLE hop_dong ADD CONSTRAINT hop_dong_trang_thai_ck
    CHECK (trang_thai IN ('HIEU_LUC', 'HET_HAN', 'DA_HUY', 'CHO_CHAM_DUT', 'DA_CHAM_DUT'));

CREATE INDEX IF NOT EXISTS idx_hop_dong_nguoi_yeu_cau ON hop_dong(nguoi_yeu_cau_id);
CREATE INDEX IF NOT EXISTS idx_hop_dong_ban_giao_boi  ON hop_dong(ban_giao_boi);

-- ---------------------------------------------------------------------
-- 3. lich_xem_phong: người dẫn xem, ghi chú, trạng thái DA_XEM
-- ---------------------------------------------------------------------
ALTER TABLE lich_xem_phong ADD COLUMN IF NOT EXISTS nguoi_dan_id INTEGER
    REFERENCES nguoi_dung(id) ON DELETE SET NULL;
ALTER TABLE lich_xem_phong ADD COLUMN IF NOT EXISTS ghi_chu VARCHAR(500);

ALTER TABLE lich_xem_phong DROP CONSTRAINT IF EXISTS lich_xem_phong_trang_thai_ck;
ALTER TABLE lich_xem_phong ADD CONSTRAINT lich_xem_phong_trang_thai_ck
    CHECK (trang_thai IN ('CHO_XAC_NHAN', 'DA_XAC_NHAN', 'TU_CHOI', 'DA_XEM'));

CREATE INDEX IF NOT EXISTS idx_lich_xem_phong_nguoi_dan ON lich_xem_phong(nguoi_dan_id);

-- ---------------------------------------------------------------------
-- 4. Ba bảng mới
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS nguoi_luu_tru (
    id              SERIAL PRIMARY KEY,
    nguoi_thue_id   INTEGER      NOT NULL REFERENCES nguoi_dung(id) ON DELETE RESTRICT,
    phong_id        INTEGER      NOT NULL REFERENCES phong(id) ON DELETE RESTRICT,
    nhom_khai       VARCHAR(40)  NOT NULL,
    hinh_thuc       VARCHAR(10)  NOT NULL,
    vai_tro         VARCHAR(12)  NOT NULL DEFAULT 'THANH_VIEN',
    ho_ten          VARCHAR(100) NOT NULL,
    cccd            VARCHAR(12)  NOT NULL,
    ngay_sinh       DATE,
    sdt             VARCHAR(15),
    quan_he         VARCHAR(30),
    trang_thai      VARCHAR(12)  NOT NULL DEFAULT 'CHO_DUYET',
    ly_do_tu_choi   VARCHAR(500),
    nguoi_duyet_id  INTEGER REFERENCES nguoi_dung(id) ON DELETE SET NULL,
    duyet_luc       TIMESTAMPTZ,
    tao_luc         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    cap_nhat_luc    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT nguoi_luu_tru_hinh_thuc_ck
        CHECK (hinh_thuc IN ('GIA_DINH', 'O_GHEP')),
    CONSTRAINT nguoi_luu_tru_vai_tro_ck
        CHECK (vai_tro IN ('DAI_DIEN', 'THANH_VIEN', 'BAN_THAN')),
    CONSTRAINT nguoi_luu_tru_trang_thai_ck
        CHECK (trang_thai IN ('CHO_DUYET', 'DA_DUYET', 'TU_CHOI', 'DA_ROI')),
    CONSTRAINT nguoi_luu_tru_cccd_ck
        CHECK (cccd ~ '^[0-9]{9}$' OR cccd ~ '^[0-9]{12}$')
);

CREATE INDEX IF NOT EXISTS idx_nguoi_luu_tru_phong      ON nguoi_luu_tru(phong_id);
CREATE INDEX IF NOT EXISTS idx_nguoi_luu_tru_nguoi_thue ON nguoi_luu_tru(nguoi_thue_id);
CREATE INDEX IF NOT EXISTS idx_nguoi_luu_tru_nhom_khai  ON nguoi_luu_tru(nhom_khai);
CREATE INDEX IF NOT EXISTS idx_nguoi_luu_tru_trang_thai ON nguoi_luu_tru(trang_thai);
-- Chặn trùng CCCD khi đang khai báo / đang ở; CCCD giải phóng khi TU_CHOI hoặc DA_ROI
CREATE UNIQUE INDEX IF NOT EXISTS uq_nguoi_luu_tru_cccd_dang_o
    ON nguoi_luu_tru(cccd) WHERE trang_thai IN ('CHO_DUYET', 'DA_DUYET');

CREATE TABLE IF NOT EXISTS anh_phong (
    id           SERIAL PRIMARY KEY,
    phong_id     INTEGER NOT NULL REFERENCES phong(id) ON DELETE CASCADE,
    url          TEXT    NOT NULL,
    la_dai_dien  BOOLEAN NOT NULL DEFAULT FALSE,
    thu_tu       INTEGER NOT NULL DEFAULT 1,
    tao_luc      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT anh_phong_thu_tu_ck CHECK (thu_tu >= 1)
);

CREATE INDEX IF NOT EXISTS idx_anh_phong_phong ON anh_phong(phong_id, thu_tu);

CREATE TABLE IF NOT EXISTS thong_bao (
    id             SERIAL PRIMARY KEY,
    nguoi_nhan_id  INTEGER      NOT NULL REFERENCES nguoi_dung(id) ON DELETE CASCADE,
    loai           VARCHAR(30)  NOT NULL,
    tieu_de        VARCHAR(150) NOT NULL,
    noi_dung       TEXT         NOT NULL,
    doi_tuong_id   INTEGER,
    da_doc         BOOLEAN      NOT NULL DEFAULT FALSE,
    doc_luc        TIMESTAMPTZ,
    tao_luc        TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_thong_bao_nguoi_nhan ON thong_bao(nguoi_nhan_id, da_doc, tao_luc DESC);
CREATE INDEX IF NOT EXISTS idx_thong_bao_doi_tuong  ON thong_bao(loai, doi_tuong_id);

-- ---------------------------------------------------------------------
-- 5. Backfill ảnh phòng từ phòng đã có anh_url (chỉ phòng chưa có ảnh)
-- ---------------------------------------------------------------------
INSERT INTO anh_phong (phong_id, url, la_dai_dien, thu_tu)
SELECT p.id, p.anh_url, TRUE, 1
  FROM phong p
 WHERE p.anh_url IS NOT NULL
   AND btrim(p.anh_url) <> ''
   AND NOT EXISTS (SELECT 1 FROM anh_phong a WHERE a.phong_id = p.id);

-- Mỗi phòng tối đa một ảnh đại diện
CREATE UNIQUE INDEX IF NOT EXISTS uq_anh_phong_dai_dien
    ON anh_phong(phong_id) WHERE la_dai_dien;

COMMIT;
