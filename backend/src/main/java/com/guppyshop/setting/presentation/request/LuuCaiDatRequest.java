package com.guppyshop.setting.presentation.request;

import com.guppyshop.setting.application.dto.CaiDatDtos.LuuCaiDatCommand;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Sửa thông tin cửa hàng")
public record LuuCaiDatRequest(
        @Schema(example = "Guppy Lumière") @NotBlank(message = "Tên cửa hàng không được trống") @Size(max = 80, message = "Tên cửa hàng tối đa 80 ký tự") String tenCuaHang,
        @Schema(example = "Cá bảy màu thuần chủng") @NotBlank(message = "Khẩu hiệu không được trống") @Size(max = 120, message = "Khẩu hiệu tối đa 120 ký tự") String khauHieu,
        @Schema(description = "Data URL base64 của ảnh; bỏ trống là dùng biểu tượng mặc định") String logo,
        @Schema(example = "0909 000 777") @NotBlank(message = "Hotline không được trống") @Pattern(regexp = "^[0-9][0-9 .]{7,19}$", message = "Hotline chỉ gồm chữ số, khoảng trắng hoặc dấu chấm, 8–20 ký tự") String hotline,
        @NotBlank(message = "Email liên hệ không được trống") @Email(message = "Email không hợp lệ") @Size(max = 160) String emailLienHe,
        @NotBlank(message = "Địa chỉ không được trống") @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự") String diaChi,
        @Schema(example = "8:00 – 21:00 mỗi ngày") @NotBlank(message = "Giờ mở cửa không được trống") @Size(max = 60, message = "Giờ mở cửa tối đa 60 ký tự") String gioMoCua,
        @Schema(example = "https://facebook.com/guppylumiere") @Size(max = 255) @Pattern(regexp = "^$|^https://\\S+$", message = "Đường dẫn Facebook phải bắt đầu bằng https://") String facebookUrl) {

    public LuuCaiDatCommand sangLenh() {
        return new LuuCaiDatCommand(tenCuaHang, khauHieu, logo, hotline, emailLienHe, diaChi, gioMoCua, facebookUrl);
    }
}
