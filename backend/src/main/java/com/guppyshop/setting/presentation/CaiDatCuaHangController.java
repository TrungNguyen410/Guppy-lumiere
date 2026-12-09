package com.guppyshop.setting.presentation;

import com.guppyshop.common.response.ApiResponse;
import com.guppyshop.setting.application.dto.CaiDatDtos.CaiDatCuaHangDto;
import com.guppyshop.setting.application.usecase.CaiDatCuaHangUseCase;
import com.guppyshop.setting.presentation.request.LuuCaiDatRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Cài đặt cửa hàng", description = "Tên, logo và thông tin liên hệ của cửa hàng")
@RestController
@RequestMapping("/api")
public class CaiDatCuaHangController {

    private final CaiDatCuaHangUseCase caiDat;

    public CaiDatCuaHangController(CaiDatCuaHangUseCase caiDat) {
        this.caiDat = caiDat;
    }

    @Operation(summary = "Xem thông tin cửa hàng", description = "Công khai, dùng cho đầu trang và chân trang")
    @SecurityRequirements
    @GetMapping("/cai-dat")
    public ApiResponse<CaiDatCuaHangDto> lay() {
        return ApiResponse.ok(caiDat.lay());
    }

    @Operation(summary = "Sửa thông tin cửa hàng và logo")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Đã lưu")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Dữ liệu không hợp lệ")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Không phải admin")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Logo sai định dạng hoặc quá lớn")
    @PutMapping("/admin/cai-dat")
    public ApiResponse<CaiDatCuaHangDto> capNhat(@Valid @RequestBody LuuCaiDatRequest yeuCau) {
        return ApiResponse.ok("Đã lưu cài đặt", caiDat.capNhat(yeuCau.sangLenh()));
    }
}
