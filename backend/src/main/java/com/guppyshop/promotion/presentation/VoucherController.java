package com.guppyshop.promotion.presentation;

import com.guppyshop.common.config.NguoiDungXacThuc;
import com.guppyshop.common.response.ApiResponse;
import com.guppyshop.promotion.application.dto.MaGiamGiaDtos.MaGiamGiaDto;
import com.guppyshop.promotion.application.dto.MaGiamGiaDtos.VoucherCuaToiDto;
import com.guppyshop.promotion.application.usecase.TangVoucherUseCase;
import com.guppyshop.promotion.presentation.request.TangVoucherRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Voucher tặng", description = "Admin tặng voucher riêng cho khách thân thiết; khách xem voucher của mình")
@RestController
@RequestMapping("/api")
public class VoucherController {

    private final TangVoucherUseCase tangVoucher;

    public VoucherController(TangVoucherUseCase tangVoucher) {
        this.tangVoucher = tangVoucher;
    }

    @Operation(summary = "Tặng voucher cho một khách", description = "Hệ thống tự sinh mã VIP-xxxxxx, dùng được một lần, chỉ tài khoản này dùng được")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Đã tặng, trả về mã")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Khách hàng không tồn tại")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Tài khoản đang bị khóa")
    @PostMapping("/admin/khach-hang/{id}/voucher")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MaGiamGiaDto> tang(@PathVariable Long id, @Valid @RequestBody TangVoucherRequest yeuCau) {
        return ApiResponse.ok("Đã tặng voucher", tangVoucher.tang(yeuCau.sangLenh(id)));
    }

    @Operation(summary = "Voucher được tặng của tôi", description = "Còn dùng được lên đầu, sắp hết hạn trước")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Chưa đăng nhập")
    @GetMapping("/khach-hang/voucher")
    public ApiResponse<List<VoucherCuaToiDto>> cuaToi(@Parameter(hidden = true) @AuthenticationPrincipal NguoiDungXacThuc nguoiDung) {
        return ApiResponse.ok(tangVoucher.cuaKhach(nguoiDung.id()));
    }
}
