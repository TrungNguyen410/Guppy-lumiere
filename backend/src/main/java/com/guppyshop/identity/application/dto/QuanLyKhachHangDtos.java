package com.guppyshop.identity.application.dto;

import com.guppyshop.identity.application.dto.KhachHangDtos.DiaChiDto;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Dữ liệu admin quản lý khách hàng. */
public final class QuanLyKhachHangDtos {

    private QuanLyKhachHangDtos() {
    }

    @Schema(description = "Một khách hàng trong danh sách quản trị")
    public record KhachHangQuanTriDto(Long id, String hoTen, String email, String soDienThoai, boolean kichHoat,
                                      @Schema(description = "Chỉ có khi tài khoản bị khóa") String lyDoKhoa,
                                      LocalDateTime ngayDangKy, long soDon, long soDonHoanTat, long soDonHuy,
                                      @Schema(description = "Tổng tiền đơn đã giao xong, đã trừ tiền hoàn") BigDecimal tongChiTieu,
                                      LocalDateTime lanMuaCuoi) {
    }

    @Schema(description = "Chi tiết khách hàng kèm sổ địa chỉ")
    public record KhachHangChiTietDto(KhachHangQuanTriDto thongTin, List<DiaChiDto> soDiaChi) {
    }
}
