package com.guppyshop.identity.presentation.request;

import com.guppyshop.identity.application.dto.TaiKhoanDtos.DoiMatKhauCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class TaiKhoanRequests {

    private TaiKhoanRequests() {
    }

    @Schema(description = "Đổi mật khẩu; cùng quy tắc mật khẩu như khi đăng ký")
    public record DoiMatKhauRequest(
            @Schema(description = "Bỏ trống nếu tài khoản chưa có mật khẩu (đăng ký bằng Google/Facebook)", example = "Admin@123")
            @Size(max = 72) String matKhauHienTai,
            @Schema(example = "MatKhauMoi@2026") @NotBlank(message = "Mật khẩu mới không được trống")
            @Size(min = 8, max = 72, message = "Mật khẩu từ 8 đến 72 ký tự")
            @Pattern(regexp = "\\p{ASCII}*", message = "Mật khẩu không dùng ký tự có dấu") String matKhauMoi) {

        public DoiMatKhauCommand sangLenh() {
            return new DoiMatKhauCommand(matKhauHienTai, matKhauMoi);
        }
    }
}
