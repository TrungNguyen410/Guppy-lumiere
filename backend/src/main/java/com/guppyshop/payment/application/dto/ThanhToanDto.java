package com.guppyshop.payment.application.dto;

import com.guppyshop.payment.domain.model.PhuongThucThanhToan;
import com.guppyshop.payment.domain.model.TrangThaiThanhToan;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Thanh toán của đơn; các trường ngân hàng chỉ có với chuyển khoản")
public record ThanhToanDto(
        PhuongThucThanhToan phuongThuc,
        TrangThaiThanhToan trangThai,
        BigDecimal soTien,
        LocalDateTime daTraLuc,
        @Schema(description = "Tổng tiền đã hoàn cho khách") BigDecimal soTienHoan,
        String noiDungChuyenKhoan,
        String nganHang,
        String soTaiKhoan,
        String chuTaiKhoan,
        @Schema(description = "Ảnh VietQR đã điền số tiền và nội dung; null khi dùng cổng giả lập") String duongDanQr) {
}
