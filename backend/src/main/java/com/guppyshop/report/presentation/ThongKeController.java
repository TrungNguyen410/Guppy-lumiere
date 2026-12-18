package com.guppyshop.report.presentation;

import com.guppyshop.common.response.ApiResponse;
import com.guppyshop.report.application.dto.BaoCaoDtos.BieuDoDoanhThuDto;
import com.guppyshop.report.application.dto.BaoCaoDtos.KhachThanThietDto;
import com.guppyshop.report.application.dto.ThongKeDto;
import com.guppyshop.report.application.usecase.DoanhThuUseCase;
import com.guppyshop.report.application.usecase.KhachThanThietUseCase;
import com.guppyshop.report.application.usecase.ThongKeUseCase;
import com.guppyshop.report.domain.model.KhoangXepHang;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.YearMonth;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Admin - Thống kê", description = "Số liệu trang Tổng quan")
@RestController
@RequestMapping("/api/admin/thong-ke")
@Validated
public class ThongKeController {

    private static final String MO_TA_DOANH_THU = "Doanh thu tính theo ngày đơn hoàn tất lần đầu, bỏ đơn hủy, đã trừ tiền hoàn";

    private final ThongKeUseCase thongKeUseCase;
    private final DoanhThuUseCase doanhThuUseCase;
    private final KhachThanThietUseCase khachThanThietUseCase;

    public ThongKeController(ThongKeUseCase thongKeUseCase, DoanhThuUseCase doanhThuUseCase,
                             KhachThanThietUseCase khachThanThietUseCase) {
        this.thongKeUseCase = thongKeUseCase;
        this.doanhThuUseCase = doanhThuUseCase;
        this.khachThanThietUseCase = khachThanThietUseCase;
    }

    @Operation(summary = "Số liệu tổng quan cửa hàng", description = "Doanh thu tính theo ngày đơn hoàn tất lần đầu")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Không phải admin")
    @GetMapping
    public ApiResponse<ThongKeDto> tongQuan() {
        return ApiResponse.ok(thongKeUseCase.layTongQuan());
    }

    @Operation(summary = "Doanh thu từng ngày trong một tháng", description = MO_TA_DOANH_THU + ". So với cùng kỳ tháng trước")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @GetMapping("/doanh-thu/ngay")
    public ApiResponse<BieuDoDoanhThuDto> doanhThuTheoNgay(
            @Parameter(description = "yyyy-MM, bỏ trống là tháng này", example = "2026-12")
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM") YearMonth thang) {
        return ApiResponse.ok(doanhThuUseCase.theoNgay(thang));
    }

    @Operation(summary = "Doanh thu từng tháng trong một năm", description = MO_TA_DOANH_THU + ". So với cùng kỳ năm trước")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @GetMapping("/doanh-thu/thang")
    public ApiResponse<BieuDoDoanhThuDto> doanhThuTheoThang(
            @Parameter(description = "Bỏ trống là năm nay", example = "2026")
            @RequestParam(required = false) @Min(2000) @Max(2100) Integer nam) {
        return ApiResponse.ok(doanhThuUseCase.theoThang(nam));
    }

    @Operation(summary = "Doanh thu từng năm", description = MO_TA_DOANH_THU + ". Tối thiểu 5 năm, tối đa 10 năm gần nhất")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @GetMapping("/doanh-thu/nam")
    public ApiResponse<BieuDoDoanhThuDto> doanhThuTheoNam() {
        return ApiResponse.ok(doanhThuUseCase.theoNam());
    }

    @Operation(summary = "Xếp hạng khách thân thiết", description = "Khách có tài khoản đang hoạt động, xếp theo chi tiêu trên đơn đã giao xong trong khoảng thời gian, đã trừ tiền hoàn")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @GetMapping("/khach-than-thiet")
    public ApiResponse<List<KhachThanThietDto>> khachThanThiet(
            @Parameter(description = "NGAY_30, NGAY_90, NGAY_365 hoặc TAT_CA") @RequestParam(defaultValue = "NGAY_365") KhoangXepHang khoang,
            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int gioiHan) {
        return ApiResponse.ok(khachThanThietUseCase.xepHang(khoang, gioiHan));
    }
}
