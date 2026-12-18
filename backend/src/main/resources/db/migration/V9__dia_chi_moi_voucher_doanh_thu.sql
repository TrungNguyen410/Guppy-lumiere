-- Địa chỉ theo địa giới mới (từ 01/07/2025 bỏ cấp quận/huyện), voucher tặng riêng khách thân thiết
-- và chỉ mục cho biểu đồ doanh thu theo ngày, tháng, năm.

-- ===== Địa chỉ: số nhà, đường + phường/xã + thành phố =====
-- Null với địa chỉ và đơn tạo trước khi có cột này; địa chỉ mới bắt buộc có phường/xã ở tầng ứng dụng
ALTER TABLE dia_chi ADD COLUMN phuong_xa VARCHAR(60) NULL AFTER dia_chi;
ALTER TABLE don_hang ADD COLUMN phuong_xa_nhan VARCHAR(60) NULL AFTER dia_chi_nhan;

-- ===== Voucher tặng: mã gắn với một tài khoản khách hàng, chỉ người đó dùng được và chỉ một lần =====
ALTER TABLE ma_giam_gia
    ADD COLUMN khach_hang_id BIGINT NULL AFTER ma,
    ADD KEY idx_ma_giam_gia_khach (khach_hang_id),
    ADD CONSTRAINT fk_ma_giam_gia_khach FOREIGN KEY (khach_hang_id) REFERENCES nguoi_dung (id),
    ADD CONSTRAINT ck_ma_giam_gia_tang CHECK (khach_hang_id IS NULL OR so_luot_toi_da = 1);

-- ===== Doanh thu tính theo ngày đơn hoàn tất lần đầu =====
CREATE INDEX idx_don_hang_hoan_tat ON don_hang (hoan_tat_luc);
