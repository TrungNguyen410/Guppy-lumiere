-- Lý do admin khóa tài khoản khách hàng; null khi tài khoản đang hoạt động.
ALTER TABLE nguoi_dung ADD COLUMN ly_do_khoa VARCHAR(255) NULL AFTER kich_hoat;

-- Tìm đơn theo khoảng ngày đặt và theo khách hàng nhanh hơn khi bảng đơn lớn
CREATE INDEX idx_don_hang_ngay_dat ON don_hang (created_at);
CREATE INDEX idx_don_hang_khach ON don_hang (khach_hang_id, created_at);

-- Tài khoản đang hoạt động thì không có lý do khóa
ALTER TABLE nguoi_dung ADD CONSTRAINT ck_nguoi_dung_ly_do_khoa CHECK (kich_hoat = FALSE OR ly_do_khoa IS NULL);
