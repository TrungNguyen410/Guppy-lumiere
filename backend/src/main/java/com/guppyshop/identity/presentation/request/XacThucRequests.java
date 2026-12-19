package com.guppyshop.identity.presentation.request;

import com.guppyshop.common.domain.SoDienThoai;
import com.guppyshop.identity.application.dto.XacThucDtos.DangKyCommand;
import com.guppyshop.identity.application.dto.XacThucDtos.DangNhapCommand;
import com.guppyshop.identity.application.dto.XacThucDtos.DangNhapMangXaHoiCommand;
import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class XacThucRequests {

    private XacThucRequests() {
    }

    @Schema(description = "Thông tin đăng ký tài khoản khách hàng")
    public record DangKyRequest(
            @Schema(example = "Nguyễn Văn A") @NotBlank(message = "Họ tên không được trống") @Size(max = 120) String hoTen,
            @Schema(example = "khach@example.com") @NotBlank(message = "Email không được trống") @Email(message = "Email không hợp lệ") @Size(max = 160) String email,
            @Schema(example = "0901234567") @NotBlank(message = "Số điện thoại không được trống") @Pattern(regexp = SoDienThoai.REGEX, message = SoDienThoai.THONG_BAO) String soDienThoai,
            @Schema(example = "MatKhau@123") @NotBlank(message = "Mật khẩu không được trống") @Size(min = 8, max = 72, message = "Mật khẩu từ 8 đến 72 ký tự") @Pattern(regexp = "\\p{ASCII}*", message = "Mật khẩu không dùng ký tự có dấu") String matKhau) {

        public DangKyCommand sangLenh() {
            return new DangKyCommand(hoTen, email, soDienThoai, matKhau);
        }
    }

    @Schema(description = "Thông tin đăng nhập")
    public record DangNhapRequest(
            @Schema(description = "Email hoặc số điện thoại", example = "admin@guppylumiere.vn") @NotBlank(message = "Tên đăng nhập không được trống") @Size(max = 160, message = "Tên đăng nhập tối đa 160 ký tự") String tenDangNhap,
            @Schema(example = "Admin@123") @NotBlank(message = "Mật khẩu không được trống") @Size(max = 72, message = "Mật khẩu tối đa 72 ký tự") String matKhau) {

        public DangNhapCommand sangLenh() {
            return new DangNhapCommand(tenDangNhap, matKhau);
        }
    }

    @Schema(description = "Đăng nhập hoặc đăng ký bằng Google/Facebook")
    public record DangNhapMangXaHoiRequest(
            @NotNull(message = "Chưa chọn nhà cung cấp") NhaCungCapMangXaHoi nhaCungCap,
            @Schema(description = "ID token Firebase nhận được sau khi đăng nhập bằng Google/Facebook")
            @NotBlank(message = "Thiếu token đăng nhập") @Size(max = 4096, message = "Token không hợp lệ") String token,
            @Schema(description = "Access token của Google/Facebook (Firebase trả kèm), để đọc email khi ID token không có")
            @Size(max = 4096, message = "Mã truy cập không hợp lệ")
            @Pattern(regexp = "[A-Za-z0-9._~+/=-]*", message = "Mã truy cập không hợp lệ") String maTruyCap) {
        public DangNhapMangXaHoiCommand sangLenh() {
            return new DangNhapMangXaHoiCommand(nhaCungCap, token, maTruyCap);
        }
    }
}
