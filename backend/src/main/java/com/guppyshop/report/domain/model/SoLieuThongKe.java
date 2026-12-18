package com.guppyshop.report.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Các dòng số liệu đọc từ CSDL. */
public final class SoLieuThongKe {

    private SoLieuThongKe() {
    }

    public record TonKhoTong(long soLo, long tongCa) {
    }

    public record DoanhThuNgay(java.time.LocalDate ngay, BigDecimal doanhThu) {
    }

    /**
     * Doanh thu một mốc thời gian: một ngày, một tháng (moc là ngày 1) hoặc một năm (moc là 1/1).
     * Mốc không có đơn sẽ không có trong kết quả đọc từ CSDL.
     */
    public record DoanhThuMoc(java.time.LocalDate moc, BigDecimal doanhThu, long soDon) {
    }

    /** Khách có tài khoản đang hoạt động, xếp theo chi tiêu trên các đơn đã giao xong. */
    public record KhachThanThiet(long khachHangId, String hoTen, String email, String soDienThoai, long soDonHoanTat,
                                 BigDecimal tongChiTieu, LocalDateTime lanMuaCuoi, long soVoucherConDung) {
    }

    public record DemTrangThai(String trangThai, long soDon) {
    }

    public record DongBanChay(String tenDong, long daBan) {
    }

    public record DonGanDay(String maDon, String hoTen, String thanhPho, BigDecimal tongTien, String trangThai, LocalDateTime taoLuc) {
    }
}
