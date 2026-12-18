package com.guppyshop.report.application.dto;

import com.guppyshop.report.domain.model.DonViThoiGian;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Biểu đồ doanh thu theo ngày, tháng, năm và bảng khách thân thiết. */
public final class BaoCaoDtos {

    private BaoCaoDtos() {
    }

    @Schema(description = "Một cột trên biểu đồ doanh thu")
    public record DiemDoanhThuDto(
            @Schema(description = "Nhãn ngắn trên trục", example = "T12") String nhan,
            @Schema(description = "Nhãn đầy đủ khi rê chuột", example = "Tháng 12/2026") String moTa,
            @Schema(description = "Ngày đầu của mốc") LocalDate tuNgay,
            @Schema(description = "Null với mốc chưa tới; 0 là đã tới mà không có doanh thu") BigDecimal doanhThu,
            long soDon) {
    }

    @Schema(description = "Một biểu đồ doanh thu")
    public record BieuDoDoanhThuDto(
            DonViThoiGian donVi,
            @Schema(example = "Tháng 12/2026") String tieuDe,
            List<DiemDoanhThuDto> diem,
            BigDecimal tongDoanhThu,
            long tongSoDon,
            @Schema(description = "Doanh thu cùng kỳ trước (tháng trước hoặc năm trước, cùng số ngày đã qua); null với biểu đồ theo năm") BigDecimal tongKyTruoc,
            @Schema(description = "% so với cùng kỳ trước; null khi kỳ trước không có doanh thu") BigDecimal tangTruongPhanTram) {
    }

    @Schema(description = "Một khách trong bảng xếp hạng thân thiết")
    public record KhachThanThietDto(
            @Schema(description = "Thứ hạng, bắt đầu từ 1") int hang,
            Long id,
            String hoTen,
            String email,
            String soDienThoai,
            long soDonHoanTat,
            @Schema(description = "Chi tiêu trên đơn đã giao xong trong khoảng, đã trừ tiền hoàn") BigDecimal tongChiTieu,
            LocalDateTime lanMuaCuoi,
            @Schema(description = "Số voucher tặng còn dùng được") long soVoucherConDung) {
    }
}
