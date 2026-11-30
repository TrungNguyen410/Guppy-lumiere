package com.guppyshop.identity.presentation.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class QuanLyKhachHangRequests {

    private QuanLyKhachHangRequests() {
    }

    @Schema(description = "Khóa tài khoản khách hàng")
    public record KhoaKhachHangRequest(
            @Schema(example = "Bom hàng 3 đơn liên tiếp") @NotBlank(message = "Vui lòng nhập lý do khóa")
            @Size(max = 255, message = "Lý do tối đa 255 ký tự") String lyDo) {
    }
}
