package com.guppyshop.identity.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Số liệu mua hàng của một khách để admin đánh giá khách. Chi tiêu chỉ tính đơn đã giao xong
 * (hoàn tất hoặc đang bảo hành), đã trừ tiền hoàn.
 */
public record ThongKeMuaHang(long soDon, long soDonHoanTat, long soDonHuy, BigDecimal tongChiTieu, LocalDateTime lanMuaCuoi) {

    public static final ThongKeMuaHang TRONG = new ThongKeMuaHang(0, 0, 0, BigDecimal.ZERO, null);
}
