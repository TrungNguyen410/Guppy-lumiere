package com.guppyshop.identity.application.dto;

import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Dữ liệu hồ sơ và sổ địa chỉ của khách hàng. */
public final class KhachHangDtos {

    private KhachHangDtos() {
    }

    public record CapNhatHoSoCommand(String hoTen, String soDienThoai) {
    }

    public record LuuDiaChiCommand(String hoTenNhan, String soDienThoai, String diaChi, String phuongXa, String thanhPho, boolean macDinh) {
    }

    @Schema(description = "Hồ sơ khách hàng")
    public record HoSoDto(Long id, String hoTen, String email, String soDienThoai) {
    }

    @Schema(description = "Thông tin tài khoản và số liệu mua hàng của khách đang đăng nhập")
    public record TongQuanKhachHangDto(
            String hoTen,
            String email,
            String soDienThoai,
            LocalDateTime ngayDangKy,
            @Schema(description = "false: chỉ đăng nhập bằng Google/Facebook, đặt mật khẩu không cần mật khẩu cũ") boolean coMatKhau,
            @Schema(description = "Các mạng xã hội đã liên kết") List<NhaCungCapMangXaHoi> lienKet,
            long soDon,
            long soDonHoanTat,
            long soDonHuy,
            @Schema(description = "Chỉ tính đơn đã giao xong, đã trừ tiền hoàn") BigDecimal tongChiTieu,
            LocalDateTime lanMuaCuoi,
            int soDiaChi) {
    }

    /** Nơi giao của một đơn vừa đặt, để ghi nhớ vào sổ địa chỉ. */
    public record DiaChiGiaoCommand(String hoTenNhan, String soDienThoai, String diaChi, String phuongXa, String thanhPho) {
    }

    @Schema(description = "Địa chỉ trong sổ địa chỉ")
    public record DiaChiDto(Long id, String hoTenNhan, String soDienThoai,
                            @Schema(description = "Số nhà, tên đường") String diaChi,
                            @Schema(description = "Phường/xã theo địa giới mới; null là địa chỉ cũ chưa cập nhật") String phuongXa,
                            String thanhPho, boolean macDinh) {
    }
}
