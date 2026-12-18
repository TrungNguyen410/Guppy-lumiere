package com.guppyshop.promotion.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class MaGiamGiaDtos {

    private MaGiamGiaDtos() {
    }

    public record LuuMaGiamGiaCommand(String ma, int phanTram, LocalDateTime ngayBatDau, LocalDateTime ngayHetHan,
                                      Integer soLuotToiDa, boolean kichHoat) {
    }

    @Schema(description = "Mã giảm giá")
    public record MaGiamGiaDto(Long id, String ma, int phanTram, LocalDateTime ngayBatDau, LocalDateTime ngayHetHan,
                               @Schema(description = "Null là không giới hạn") Integer soLuotToiDa,
                               int soLuotDaDung, boolean kichHoat,
                               @Schema(description = "Khách được tặng; null với mã chung") Long khachHangId,
                               @Schema(description = "Họ tên khách được tặng; null với mã chung") String tenKhachHang) {
    }

    public record TangVoucherCommand(Long khachHangId, int phanTram, int soNgay) {
    }

    public enum TinhTrangVoucher { CON_DUNG, DA_DUNG, HET_HAN, DA_TAT }

    @Schema(description = "Voucher được tặng của khách đang đăng nhập")
    public record VoucherCuaToiDto(String ma, int phanTram, LocalDateTime ngayBatDau, LocalDateTime ngayHetHan,
                                   @Schema(description = "CON_DUNG: dùng được ngay khi đặt hàng") TinhTrangVoucher tinhTrang) {
    }

    @Schema(description = "Kết quả áp mã")
    public record KetQuaApMaDto(@Schema(hidden = true) Long id, String ma, int phanTram, BigDecimal tienGiam,
                                @Schema(description = "Phí giao sau khi áp mã; mốc miễn phí xét trên tiền hàng sau giảm") BigDecimal phiGiao) {
    }
}
