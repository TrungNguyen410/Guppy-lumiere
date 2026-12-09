-- Giảm giá theo sản phẩm, lượt xem để xếp hạng "được săn đón nhất" và bảng cài đặt cửa hàng.

-- ===== san_pham =====
-- phan_tram_giam áp dụng đều cho mọi đơn vị bán của sản phẩm; gia_thap_nhat luôn là giá sau giảm
ALTER TABLE san_pham
    ADD COLUMN phan_tram_giam INT NOT NULL DEFAULT 0 AFTER gia_thap_nhat,
    ADD COLUMN luot_xem INT NOT NULL DEFAULT 0 AFTER da_ban;

-- Một lượt mua tính bằng 10 lượt xem. Cột sinh tự động nên da_ban và luot_xem đổi là điểm đổi theo
ALTER TABLE san_pham
    ADD COLUMN diem_san_don INT GENERATED ALWAYS AS (da_ban * 10 + luot_xem) STORED AFTER luot_xem;

ALTER TABLE san_pham
    ADD CONSTRAINT ck_san_pham_giam_gia CHECK (phan_tram_giam BETWEEN 0 AND 90),
    ADD CONSTRAINT ck_san_pham_luot_xem CHECK (luot_xem >= 0),
    ADD KEY idx_san_pham_san_don (diem_san_don),
    ADD KEY idx_san_pham_giam (phan_tram_giam),
    ADD KEY idx_san_pham_tao (created_at);

-- Dữ liệu mẫu: lượt xem gần với số đã bán, vài sản phẩm đang giảm giá
UPDATE san_pham SET luot_xem = da_ban * 3 + MOD(id * 37, 200);

UPDATE san_pham s
JOIN (VALUES
    ROW('blue-grass-duoi-quat', 15),
    ROW('black-mosaic-duoi-quat', 25),
    ROW('koi-tricolor-duoi-quat', 10),
    ROW('cam-vi-sinh-len-mau-50g', 20),
    ROW('loc-vi-sinh-mini', 30)
) AS v (slug, phan_tram) ON s.slug = v.slug
SET s.phan_tram_giam = v.phan_tram;

-- Tính lại giá thấp nhất sau giảm, cùng công thức làm tròn lên như SanPham.apDungGiam
UPDATE san_pham s
JOIN (SELECT ca_guppy_id, MIN(gia) AS gia FROM gia_ban_ca GROUP BY ca_guppy_id) g ON g.ca_guppy_id = s.id
SET s.gia_thap_nhat = CEIL(g.gia * (100 - s.phan_tram_giam) / 100)
WHERE s.phan_tram_giam > 0;

UPDATE san_pham s
JOIN phu_kien p ON p.san_pham_id = s.id
SET s.gia_thap_nhat = CEIL(p.gia * (100 - s.phan_tram_giam) / 100)
WHERE s.phan_tram_giam > 0;

-- ===== cai_dat_cua_hang: đúng một dòng, admin sửa ở trang Cài đặt =====
CREATE TABLE cai_dat_cua_hang (
    id            BIGINT       NOT NULL,
    ten_cua_hang  VARCHAR(80)  NOT NULL,
    khau_hieu     VARCHAR(120) NOT NULL,
    -- Ảnh logo dạng data URL (base64), giới hạn ở tầng ứng dụng khoảng 512 KB ảnh gốc
    logo          MEDIUMTEXT   NULL,
    hotline       VARCHAR(20)  NOT NULL,
    email_lien_he VARCHAR(160) NOT NULL,
    dia_chi       VARCHAR(255) NOT NULL,
    gio_mo_cua    VARCHAR(60)  NOT NULL,
    facebook_url  VARCHAR(255) NULL,
    updated_at    DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT ck_cai_dat_mot_dong CHECK (id = 1),
    CONSTRAINT ck_cai_dat_hotline CHECK (REGEXP_LIKE(hotline, '^[0-9][0-9 .]{7,19}$')),
    CONSTRAINT ck_cai_dat_logo CHECK (logo IS NULL OR logo LIKE 'data:image/%'),
    CONSTRAINT ck_cai_dat_facebook CHECK (facebook_url IS NULL OR facebook_url LIKE 'https://%')
);

INSERT INTO cai_dat_cua_hang (id, ten_cua_hang, khau_hieu, logo, hotline, email_lien_he, dia_chi, gio_mo_cua, facebook_url)
VALUES (1, 'Guppy Lumière', 'Cá bảy màu thuần chủng', NULL, '0909 000 777', 'lienhe@guppylumiere.vn',
        '123 Nguyễn Văn Cừ, Q.5, TP.HCM', '8:00 – 21:00 mỗi ngày', NULL);
