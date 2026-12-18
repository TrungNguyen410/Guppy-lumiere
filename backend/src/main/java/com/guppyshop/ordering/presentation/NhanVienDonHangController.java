package com.guppyshop.ordering.presentation;

import com.guppyshop.common.response.ApiResponse;
import com.guppyshop.common.response.PageResponse;
import com.guppyshop.ordering.application.dto.DonHangDtos.DemTrangThaiDto;
import com.guppyshop.ordering.application.dto.DonHangDtos.DonHangDto;
import com.guppyshop.ordering.application.usecase.QuanLyDonHangUseCase;
import com.guppyshop.ordering.presentation.request.BoLocDonHangRequest;
import com.guppyshop.ordering.presentation.request.DonHangRequests.ChuyenTrangThaiRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Nhân viên - Đơn hàng", description = "Xem và xử lý đơn hàng")
@RestController
@RequestMapping("/api/nv/don-hang")
public class NhanVienDonHangController {

    private final QuanLyDonHangUseCase quanLyDonHang;

    public NhanVienDonHangController(QuanLyDonHangUseCase quanLyDonHang) {
        this.quanLyDonHang = quanLyDonHang;
    }

    @Operation(summary = "Danh sách đơn, mới nhất trước", description = "Mọi điều kiện lọc đều không bắt buộc; tuKhoa tìm theo mã đơn, SĐT hoặc tên người nhận")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Không phải nhân viên")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Ngày bắt đầu sau ngày kết thúc")
    @GetMapping
    public ApiResponse<PageResponse<DonHangDto>> danhSach(@ParameterObject BoLocDonHangRequest boLoc) {
        return ApiResponse.ok(PageResponse.tu(quanLyDonHang.danhSachChoNhanVien(boLoc.sangBoLoc(), boLoc.sangPhanTrang())));
    }

    @Operation(summary = "Số đơn của từng trạng thái", description = "Cùng bộ lọc với danh sách nhưng bỏ qua trangThai, trang, kichThuoc; đủ 7 trạng thái")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Không phải nhân viên")
    @GetMapping("/dem-trang-thai")
    public ApiResponse<List<DemTrangThaiDto>> demTheoTrangThai(@ParameterObject BoLocDonHangRequest boLoc) {
        return ApiResponse.ok(quanLyDonHang.demTheoTrangThai(boLoc.sangBoLoc()));
    }

    @Operation(summary = "Chi tiết đơn theo mã", description = "Gồm dòng đơn, lịch sử trạng thái và thanh toán")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Thành công")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Không tồn tại")
    @GetMapping("/ma/{maDon}")
    public ApiResponse<DonHangDto> chiTiet(@PathVariable String maDon) {
        return ApiResponse.ok(quanLyDonHang.chiTietChoNhanVien(maDon));
    }

    @Operation(summary = "Chuyển trạng thái đơn", description = "Hủy được ở CHO_XAC_NHAN, DA_XAC_NHAN, DANG_GIAO, bắt buộc ghiChu là lý do; hủy sẽ trả tồn và hoàn tiền nếu đã thu")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Đã chuyển")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Đơn không tồn tại")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Không được chuyển sang trạng thái này")
    @PutMapping("/{id}/trang-thai")
    public ApiResponse<DonHangDto> chuyenTrangThai(@PathVariable Long id, @Valid @RequestBody ChuyenTrangThaiRequest yeuCau) {
        return ApiResponse.ok(quanLyDonHang.nhanVienChuyenTrangThai(id, yeuCau.sangLenh()));
    }
}
