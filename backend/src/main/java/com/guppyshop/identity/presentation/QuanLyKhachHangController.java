package com.guppyshop.identity.presentation;

import com.guppyshop.common.domain.PhanTrang;
import com.guppyshop.common.response.ApiResponse;
import com.guppyshop.common.response.PageResponse;
import com.guppyshop.identity.application.dto.QuanLyKhachHangDtos.KhachHangChiTietDto;
import com.guppyshop.identity.application.dto.QuanLyKhachHangDtos.KhachHangQuanTriDto;
import com.guppyshop.identity.application.usecase.QuanLyKhachHangUseCase;
import com.guppyshop.identity.presentation.request.QuanLyKhachHangRequests.KhoaKhachHangRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Quản lý khách hàng", description = "Chỉ ADMIN; lịch sử đơn của khách lấy qua /api/nv/don-hang?khachHangId=")
@RestController
@RequestMapping("/api/admin/khach-hang")
public class QuanLyKhachHangController {

    private final QuanLyKhachHangUseCase quanLyKhachHang;

    public QuanLyKhachHangController(QuanLyKhachHangUseCase quanLyKhachHang) {
        this.quanLyKhachHang = quanLyKhachHang;
    }

    @Operation(summary = "Danh sách khách hàng, mới đăng ký trước", description = "tuKhoa tìm trong họ tên, email, SĐT; kichHoat bỏ trống là lấy tất cả")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Không phải admin")
    @GetMapping
    public ApiResponse<PageResponse<KhachHangQuanTriDto>> danhSach(@RequestParam(required = false) String tuKhoa,
                                                                   @RequestParam(required = false) Boolean kichHoat,
                                                                   @RequestParam(defaultValue = "0") int trang,
                                                                   @RequestParam(defaultValue = "20") int kichThuoc) {
        return ApiResponse.ok(PageResponse.tu(quanLyKhachHang.danhSach(tuKhoa, kichHoat, new PhanTrang(trang, kichThuoc))));
    }

    @Operation(summary = "Chi tiết khách hàng", description = "Hồ sơ, số liệu mua hàng và sổ địa chỉ")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Không tồn tại")
    @GetMapping("/{id}")
    public ApiResponse<KhachHangChiTietDto> chiTiet(@PathVariable Long id) {
        return ApiResponse.ok(quanLyKhachHang.chiTiet(id));
    }

    @Operation(summary = "Khóa tài khoản", description = "Bắt buộc lý do; khách bị đăng xuất ngay ở lần gọi API kế tiếp")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Đã khóa")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Đã khóa từ trước")
    @PutMapping("/{id}/khoa")
    public ApiResponse<KhachHangQuanTriDto> khoa(@PathVariable Long id, @Valid @RequestBody KhoaKhachHangRequest yeuCau) {
        return ApiResponse.ok("Đã khóa tài khoản", quanLyKhachHang.khoa(id, yeuCau.lyDo()));
    }

    @Operation(summary = "Mở khóa tài khoản")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Đã mở khóa")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Đang hoạt động")
    @PutMapping("/{id}/mo-khoa")
    public ApiResponse<KhachHangQuanTriDto> moKhoa(@PathVariable Long id) {
        return ApiResponse.ok("Đã mở khóa tài khoản", quanLyKhachHang.moKhoa(id));
    }
}
