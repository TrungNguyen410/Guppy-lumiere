package com.guppyshop.identity.presentation;

import com.guppyshop.common.config.NguoiDungXacThuc;
import com.guppyshop.common.response.ApiResponse;
import com.guppyshop.identity.application.dto.TaiKhoanDtos.TaiKhoanDto;
import com.guppyshop.identity.application.usecase.TaiKhoanUseCase;
import com.guppyshop.identity.presentation.request.KhachHangRequests.CapNhatHoSoRequest;
import com.guppyshop.identity.presentation.request.TaiKhoanRequests.DoiMatKhauRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Tài khoản", description = "Hồ sơ và mật khẩu của người đang đăng nhập, mọi vai trò")
@RestController
@RequestMapping("/api/tai-khoan")
public class TaiKhoanController {

    private final TaiKhoanUseCase taiKhoan;

    public TaiKhoanController(TaiKhoanUseCase taiKhoan) {
        this.taiKhoan = taiKhoan;
    }

    @Operation(summary = "Xem tài khoản đang đăng nhập")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Chưa đăng nhập")
    @GetMapping
    public ApiResponse<TaiKhoanDto> lay(@Parameter(hidden = true) @AuthenticationPrincipal NguoiDungXacThuc nguoiDung) {
        return ApiResponse.ok(taiKhoan.lay(nguoiDung.id()));
    }

    @Operation(summary = "Sửa họ tên và số điện thoại")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Đã lưu")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Số điện thoại đã được dùng")
    @PutMapping
    public ApiResponse<TaiKhoanDto> capNhat(@Parameter(hidden = true) @AuthenticationPrincipal NguoiDungXacThuc nguoiDung,
                                            @Valid @RequestBody CapNhatHoSoRequest yeuCau) {
        return ApiResponse.ok("Đã lưu thông tin", taiKhoan.capNhatHoSo(nguoiDung.id(), yeuCau.sangLenh()));
    }

    @Operation(summary = "Đổi mật khẩu")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Đã đổi")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Mật khẩu mới không hợp lệ")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Mật khẩu hiện tại không đúng hoặc trùng mật khẩu cũ")
    @PutMapping("/mat-khau")
    public ApiResponse<Void> doiMatKhau(@Parameter(hidden = true) @AuthenticationPrincipal NguoiDungXacThuc nguoiDung,
                                        @Valid @RequestBody DoiMatKhauRequest yeuCau) {
        taiKhoan.doiMatKhau(nguoiDung.id(), yeuCau.sangLenh());
        return ApiResponse.ok("Đã đổi mật khẩu", null);
    }
}
