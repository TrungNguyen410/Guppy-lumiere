package com.guppyshop.identity.presentation;

import com.guppyshop.common.response.ApiResponse;
import com.guppyshop.identity.application.dto.XacThucDtos.PhienDangNhapDto;
import com.guppyshop.identity.application.dto.XacThucDtos.CauHinhMangXaHoiDto;
import com.guppyshop.identity.application.usecase.DangNhapMangXaHoiUseCase;
import com.guppyshop.identity.application.usecase.XacThucUseCase;
import com.guppyshop.identity.presentation.request.XacThucRequests.DangKyRequest;
import com.guppyshop.identity.presentation.request.XacThucRequests.DangNhapMangXaHoiRequest;
import com.guppyshop.identity.presentation.request.XacThucRequests.DangNhapRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Xác thực", description = "Đăng ký và đăng nhập")
@SecurityRequirements
@RestController
@RequestMapping("/api/auth")
public class XacThucController {

    private final XacThucUseCase xacThucUseCase;
    private final DangNhapMangXaHoiUseCase mangXaHoiUseCase;

    public XacThucController(XacThucUseCase xacThucUseCase, DangNhapMangXaHoiUseCase mangXaHoiUseCase) {
        this.xacThucUseCase = xacThucUseCase;
        this.mangXaHoiUseCase = mangXaHoiUseCase;
    }

    @Operation(summary = "Cấu hình Firebase và các nhà cung cấp đã bật để hiện nút Google/Facebook")
    @GetMapping("/mang-xa-hoi/cau-hinh")
    public ApiResponse<CauHinhMangXaHoiDto> cauHinhMangXaHoi() {
        return ApiResponse.ok(mangXaHoiUseCase.layCauHinh());
    }

    @Operation(summary = "Đăng nhập hoặc đăng ký bằng Google/Facebook",
            description = "Lần đầu tạo tài khoản khách hàng không mật khẩu; email trùng khách hàng sẵn có thì liên kết vào tài khoản đó")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công, trả về JWT")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Thiếu token hoặc mã truy cập sai định dạng")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Cửa hàng chưa bật nhà cung cấp này, "
            + "ID token Firebase không hợp lệ, mã truy cập không thuộc tài khoản trong token, không kết nối được Google/Facebook "
            + "(thử lại sau), tài khoản bị khóa hoặc là tài khoản nhân sự")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Chưa liên kết mà không lấy được "
            + "email (Facebook không chia sẻ, Google chưa xác minh), email đã gắn với tài khoản cùng nhà cung cấp khác hoặc email quá dài")
    @PostMapping("/mang-xa-hoi")
    public ApiResponse<PhienDangNhapDto> dangNhapMangXaHoi(@Valid @RequestBody DangNhapMangXaHoiRequest yeuCau) {
        return ApiResponse.ok("Đăng nhập thành công", mangXaHoiUseCase.dangNhap(yeuCau.sangLenh()));
    }

    @Operation(summary = "Đăng ký tài khoản khách hàng")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Đăng ký thành công, trả về JWT")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Email hoặc số điện thoại đã được dùng")
    @PostMapping("/dang-ky")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PhienDangNhapDto> dangKy(@Valid @RequestBody DangKyRequest yeuCau) {
        return ApiResponse.ok("Đăng ký thành công", xacThucUseCase.dangKy(yeuCau.sangLenh()));
    }

    @Operation(summary = "Đăng nhập bằng email hoặc số điện thoại")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Đăng nhập thành công, trả về JWT")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Sai thông tin hoặc tài khoản bị khóa")
    @PostMapping("/dang-nhap")
    public ApiResponse<PhienDangNhapDto> dangNhap(@Valid @RequestBody DangNhapRequest yeuCau) {
        return ApiResponse.ok("Đăng nhập thành công", xacThucUseCase.dangNhap(yeuCau.sangLenh()));
    }
}
