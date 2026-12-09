package com.guppyshop.setting.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public final class CaiDatDtos {

    private CaiDatDtos() {
    }

    @Schema(description = "Thông tin cửa hàng hiển thị ở đầu trang, chân trang")
    public record CaiDatCuaHangDto(
            String tenCuaHang,
            String khauHieu,
            @Schema(description = "Data URL của ảnh logo, null là dùng biểu tượng mặc định") String logo,
            String hotline,
            String emailLienHe,
            String diaChi,
            String gioMoCua,
            String facebookUrl) {
    }

    public record LuuCaiDatCommand(String tenCuaHang, String khauHieu, String logo, String hotline, String emailLienHe,
                                   String diaChi, String gioMoCua, String facebookUrl) {
    }
}
