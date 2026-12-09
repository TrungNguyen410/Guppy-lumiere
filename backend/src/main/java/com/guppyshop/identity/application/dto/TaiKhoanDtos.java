package com.guppyshop.identity.application.dto;

import com.guppyshop.identity.domain.model.VaiTro;
import io.swagger.v3.oas.annotations.media.Schema;

/** Tài khoản của chính người đang đăng nhập, dùng chung cho mọi vai trò. */
public final class TaiKhoanDtos {

    private TaiKhoanDtos() {
    }

    @Schema(description = "Tài khoản đang đăng nhập")
    public record TaiKhoanDto(Long id, String hoTen, String email, String soDienThoai, VaiTro vaiTro,
                              @Schema(description = "false với tài khoản chỉ đăng nhập bằng Google/Facebook") boolean coMatKhau) {
    }

    public record DoiMatKhauCommand(String matKhauHienTai, String matKhauMoi) {
    }
}
