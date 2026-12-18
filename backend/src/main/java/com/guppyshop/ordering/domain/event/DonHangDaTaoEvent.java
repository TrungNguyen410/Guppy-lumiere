package com.guppyshop.ordering.domain.event;

import java.util.List;

/**
 * OBSERVER: đơn mới được tạo. Module khác lắng nghe mà module ordering không cần biết đến họ:
 * kho giữ tồn theo chiTiet, sổ địa chỉ của khách ghi nhớ noiGiao.
 *
 * @param khachHangId null với khách vãng lai
 */
public record DonHangDaTaoEvent(Long donHangId, String maDon, List<DongDonHang> chiTiet, Long khachHangId, NoiGiao noiGiao) {

    /** Chỉ cần các dòng đơn, như khi kho giữ tồn. */
    public DonHangDaTaoEvent(Long donHangId, String maDon, List<DongDonHang> chiTiet) {
        this(donHangId, maDon, chiTiet, null, null);
    }

    /** Người nhận và nơi giao của đơn. phuongXa null với đơn tạo trước khi có địa giới mới. */
    public record NoiGiao(String hoTen, String soDienThoai, String diaChi, String phuongXa, String thanhPho) {
    }
}
