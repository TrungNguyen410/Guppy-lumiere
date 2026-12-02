package com.guppyshop.payment.application.dto;

import com.guppyshop.payment.domain.model.KetQuaDoiSoat;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class GiaoDichDtos {

    private GiaoDichDtos() {
    }

    /** Một khoản tiền vào tài khoản, đã chuẩn hóa từ dữ liệu riêng của từng cổng. */
    public record TienVaoCommand(String cong, String maGiaoDichCong, BigDecimal soTien, String noiDung,
                                 String maThamChieu, String nganHang, String soTaiKhoan, LocalDateTime thoiDiem) {
    }

    @Schema(description = "Giao dịch ngân hàng do cổng thanh toán báo về")
    public record GiaoDichDto(Long id, String cong, String maGiaoDichCong,
                              @Schema(description = "Null khi nội dung không có mã đơn") String maDon,
                              BigDecimal soTien, String noiDung, String maThamChieu, String nganHang,
                              LocalDateTime thoiDiem, KetQuaDoiSoat ketQua, LocalDateTime nhanLuc) {
    }
}
