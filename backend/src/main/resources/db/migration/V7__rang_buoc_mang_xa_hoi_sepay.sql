-- Siết ràng buộc còn thiếu ở tầng CSDL, thêm đăng nhập Google/Facebook và đối soát chuyển khoản tự động qua SePay.
-- Mọi ràng buộc dưới đây đều đã được tầng ứng dụng kiểm tra; CSDL là lớp chặn cuối khi dữ liệu đi đường khác.

-- ===== nguoi_dung =====
-- Khách đăng ký bằng Google/Facebook không có mật khẩu và có thể chưa có SĐT
ALTER TABLE nguoi_dung MODIFY mat_khau_hash VARCHAR(100) NULL;
ALTER TABLE nguoi_dung
    ADD CONSTRAINT ck_nguoi_dung_sdt CHECK (so_dien_thoai IS NULL OR REGEXP_LIKE(so_dien_thoai, '^0[35789][0-9]{8}$')),
    -- Email luôn lưu chữ thường; collation ai_ci so sánh không phân biệt hoa thường nên phải so nhị phân
    ADD CONSTRAINT ck_nguoi_dung_email CHECK (
        CAST(email AS BINARY) = CAST(LOWER(email) AS BINARY)
        AND REGEXP_LIKE(email, '^[^@[:space:]]+@[^@[:space:]]+[.][^@[:space:]]+$')),
    -- Nhân viên và admin chỉ đăng nhập bằng mật khẩu, luôn có SĐT liên hệ
    ADD CONSTRAINT ck_nguoi_dung_nhan_su CHECK (
        loai_nguoi_dung = 'KHACH_HANG' OR (mat_khau_hash IS NOT NULL AND so_dien_thoai IS NOT NULL)),
    -- Lý do khóa chỉ dùng cho khách hàng
    ADD CONSTRAINT ck_nguoi_dung_ly_do_khoa_khach CHECK (ly_do_khoa IS NULL OR loai_nguoi_dung = 'KHACH_HANG');

-- ===== dia_chi: cùng quy tắc SĐT và thành phố giao như đơn hàng =====
ALTER TABLE dia_chi
    ADD CONSTRAINT ck_dia_chi_sdt CHECK (REGEXP_LIKE(so_dien_thoai, '^0[35789][0-9]{8}$')),
    ADD CONSTRAINT ck_dia_chi_thanh_pho CHECK (thanh_pho IN ('TP. Hồ Chí Minh', 'Hà Nội', 'Đà Nẵng'));

-- ===== catalog =====
ALTER TABLE dong_ca
    ADD CONSTRAINT ck_dong_ca_ma CHECK (REGEXP_LIKE(ma, '^[a-z0-9-]{1,40}$', 'c')),
    ADD CONSTRAINT ck_dong_ca_mau CHECK (
        REGEXP_LIKE(mau_than, '^#[0-9a-fA-F]{6}$') AND REGEXP_LIKE(mau_duoi_1, '^#[0-9a-fA-F]{6}$')
        AND REGEXP_LIKE(mau_duoi_2, '^#[0-9a-fA-F]{6}$') AND REGEXP_LIKE(mau_nhan, '^#[0-9a-fA-F]{6}$'));

ALTER TABLE san_pham
    ADD CONSTRAINT ck_san_pham_so_lieu CHECK (
        diem_danh_gia BETWEEN 0 AND 5 AND so_danh_gia >= 0 AND da_ban >= 0 AND gia_thap_nhat >= 0);

ALTER TABLE lo_ca
    ADD CONSTRAINT ck_lo_ca_ma CHECK (REGEXP_LIKE(ma_lo, '^[A-Za-z0-9-]{1,30}$'));

-- ===== promotion =====
ALTER TABLE ma_giam_gia
    ADD CONSTRAINT ck_ma_giam_gia_ma CHECK (REGEXP_LIKE(ma, '^[A-Za-z0-9-]{1,30}$')),
    ADD CONSTRAINT ck_ma_giam_gia_luot CHECK (
        (so_luot_toi_da IS NULL OR so_luot_toi_da > 0) AND so_luot_da_dung >= 0);

-- ===== cart: giỏ thuộc đúng một chủ, session hoặc tài khoản =====
ALTER TABLE gio_hang
    ADD CONSTRAINT ck_gio_hang_mot_chu CHECK ((session_id IS NULL) <> (khach_hang_id IS NULL));

ALTER TABLE chi_tiet_gio_hang DROP CHECK ck_chi_tiet_gio_so_luong;
ALTER TABLE chi_tiet_gio_hang
    ADD CONSTRAINT ck_chi_tiet_gio_so_luong CHECK (so_luong BETWEEN 1 AND 999),
    ADD CONSTRAINT ck_chi_tiet_gio_lua_chon CHECK (
        (don_vi = 'CON_LE' AND gioi_tinh IN ('DUC', 'CAI'))
        OR (don_vi IN ('CAP', 'BO_BA', 'LO_CA_BOT', 'KHONG_AP_DUNG') AND gioi_tinh = 'KHONG_AP_DUNG'));

-- ===== ordering =====
ALTER TABLE don_hang
    ADD CONSTRAINT ck_don_hang_ma CHECK (REGEXP_LIKE(ma_don, '^GP[0-9]{8}$', 'c')),
    ADD CONSTRAINT ck_don_hang_sdt CHECK (REGEXP_LIKE(sdt_nhan, '^0[35789][0-9]{8}$')),
    -- Tổng tiền luôn khớp công thức trong DonHang: tạm tính − giảm giá + phí giao
    ADD CONSTRAINT ck_don_hang_tien CHECK (
        tam_tinh > 0 AND giam_gia >= 0 AND giam_gia <= tam_tinh AND phi_giao >= 0
        AND tong_tien = tam_tinh - giam_gia + phi_giao),
    ADD CONSTRAINT ck_don_hang_giam_gia_co_ma CHECK (giam_gia = 0 OR ma_giam_gia_id IS NOT NULL),
    -- Đơn đã hoàn tất (kể cả đang bảo hành) phải có mốc hoàn tất để tính hạn bảo hành 24h
    ADD CONSTRAINT ck_don_hang_hoan_tat CHECK (trang_thai NOT IN ('HOAN_TAT', 'BAO_HANH') OR hoan_tat_luc IS NOT NULL);

ALTER TABLE chi_tiet_don_hang
    ADD CONSTRAINT ck_chi_tiet_don_gia CHECK (don_gia > 0),
    ADD CONSTRAINT ck_chi_tiet_don_lua_chon CHECK (
        (don_vi = 'CON_LE' AND gioi_tinh IN ('DUC', 'CAI'))
        OR (don_vi IN ('CAP', 'BO_BA', 'LO_CA_BOT', 'KHONG_AP_DUNG') AND gioi_tinh = 'KHONG_AP_DUNG'));

ALTER TABLE lich_su_trang_thai
    ADD CONSTRAINT ck_lich_su_trang_thai CHECK (trang_thai IN
        ('CHO_XAC_NHAN', 'DA_XAC_NHAN', 'DANG_DONG_GOI', 'DANG_GIAO', 'HOAN_TAT', 'DA_HUY', 'BAO_HANH'));

-- ===== inventory: chiều tăng giảm của nhật ký kho theo loại =====
ALTER TABLE bien_dong_kho
    ADD CONSTRAINT ck_bien_dong_chieu CHECK (
        (loai IN ('NHAP_DE', 'TRA_TON') AND delta_duc >= 0 AND delta_cai >= 0 AND delta_bot >= 0)
        OR (loai IN ('HAO_HUT', 'BAN', 'BAO_HANH') AND delta_duc <= 0 AND delta_cai <= 0 AND delta_bot <= 0)
        OR (loai = 'PHAN_GIOI' AND delta_duc >= 0 AND delta_cai >= 0 AND delta_bot = -(delta_duc + delta_cai))),
    -- Bán, trả tồn và xuất bảo hành luôn gắn với một đơn; nhập đẻ, phân giới, hao hụt thì không
    ADD CONSTRAINT ck_bien_dong_don CHECK ((loai IN ('BAN', 'TRA_TON', 'BAO_HANH')) = (don_hang_id IS NOT NULL));

-- ===== payment =====
ALTER TABLE thanh_toan
    ADD CONSTRAINT ck_thanh_toan_so_tien CHECK (so_tien > 0),
    -- Đã thu (kể cả đã hoàn sau đó) thì có thời điểm thu, chưa thu thì không
    ADD CONSTRAINT ck_thanh_toan_da_tra CHECK ((trang_thai = 'CHUA_THANH_TOAN') = (da_tra_luc IS NULL));

-- ===== Liên kết tài khoản Google/Facebook =====
CREATE TABLE lien_ket_mang_xa_hoi (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    nguoi_dung_id  BIGINT       NOT NULL,
    nha_cung_cap   VARCHAR(20)  NOT NULL,
    ma_ngoai       VARCHAR(100) NOT NULL,
    created_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at     DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    -- Một tài khoản Google/Facebook chỉ gắn với một người dùng, mỗi người dùng một liên kết mỗi nhà cung cấp
    UNIQUE KEY uk_lien_ket_ma_ngoai (nha_cung_cap, ma_ngoai),
    UNIQUE KEY uk_lien_ket_nguoi_dung (nguoi_dung_id, nha_cung_cap),
    CONSTRAINT fk_lien_ket_nguoi_dung FOREIGN KEY (nguoi_dung_id) REFERENCES nguoi_dung (id) ON DELETE CASCADE,
    CONSTRAINT ck_lien_ket_nha_cung_cap CHECK (nha_cung_cap IN ('GOOGLE', 'FACEBOOK'))
);

-- ===== Giao dịch ngân hàng do SePay gửi về qua webhook =====
CREATE TABLE giao_dich_ngan_hang (
    id                BIGINT         NOT NULL AUTO_INCREMENT,
    cong              VARCHAR(20)    NOT NULL DEFAULT 'SEPAY',
    ma_giao_dich_cong VARCHAR(40)    NOT NULL,
    don_hang_id       BIGINT         NULL,
    so_tien           DECIMAL(12, 0) NOT NULL,
    noi_dung          VARCHAR(500)   NULL,
    ma_tham_chieu     VARCHAR(80)    NULL,
    ngan_hang         VARCHAR(60)    NULL,
    so_tai_khoan      VARCHAR(30)    NULL,
    thoi_diem_gd      DATETIME(6)    NULL,
    ket_qua           VARCHAR(30)    NOT NULL,
    created_at        DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at        DATETIME(6)    NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    -- SePay gửi lại webhook khi không nhận được phản hồi: khóa này chặn ghi nhận tiền hai lần
    UNIQUE KEY uk_giao_dich_cong (cong, ma_giao_dich_cong),
    KEY idx_giao_dich_don (don_hang_id),
    CONSTRAINT fk_giao_dich_don FOREIGN KEY (don_hang_id) REFERENCES don_hang (id),
    CONSTRAINT ck_giao_dich_cong CHECK (cong IN ('SEPAY')),
    CONSTRAINT ck_giao_dich_so_tien CHECK (so_tien > 0),
    CONSTRAINT ck_giao_dich_ket_qua CHECK (ket_qua IN
        ('DA_GHI_NHAN', 'THIEU_TIEN', 'DA_THANH_TOAN_TRUOC', 'DON_DA_HUY', 'DON_COD', 'KHONG_TIM_THAY_DON')),
    CONSTRAINT ck_giao_dich_co_don CHECK ((ket_qua = 'KHONG_TIM_THAY_DON') = (don_hang_id IS NULL))
);
