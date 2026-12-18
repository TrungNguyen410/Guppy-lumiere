package com.guppyshop.promotion.presentation.request;

import com.guppyshop.promotion.application.dto.MaGiamGiaDtos.TangVoucherCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Schema(description = "Tặng voucher cho khách")
public record TangVoucherRequest(
        @Schema(example = "15") @Min(value = 1, message = "Phần trăm từ 1 đến 100") @Max(value = 100, message = "Phần trăm từ 1 đến 100") int phanTram,
        @Schema(description = "Số ngày dùng được tính từ lúc tặng", example = "30")
        @Min(value = 1, message = "Hạn dùng từ 1 đến 365 ngày") @Max(value = 365, message = "Hạn dùng từ 1 đến 365 ngày") int soNgay) {

    public TangVoucherCommand sangLenh(Long khachHangId) {
        return new TangVoucherCommand(khachHangId, phanTram, soNgay);
    }
}
