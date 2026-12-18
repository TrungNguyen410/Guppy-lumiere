package com.guppyshop.promotion.domain.model;

import com.guppyshop.common.domain.BaseEntity;
import com.guppyshop.common.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Mã giảm giá theo %, có hạn dùng và có thể giới hạn số lượt.
 * Mã có khachHangId là voucher admin tặng riêng một khách: chỉ tài khoản đó dùng được, đúng một lần.
 */
@Getter
@Entity
@Table(name = "ma_giam_gia")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MaGiamGia extends BaseEntity {

    private static final BigDecimal MOT_TRAM = BigDecimal.valueOf(100);

    @Column(name = "ma", nullable = false, updatable = false)
    private String ma;

    /** Null với mã chung mọi khách dùng được. */
    @Column(name = "khach_hang_id", updatable = false)
    private Long khachHangId;

    @Column(name = "phan_tram", nullable = false)
    private int phanTram;

    @Column(name = "ngay_bat_dau", nullable = false)
    private LocalDateTime ngayBatDau;

    @Column(name = "ngay_het_han", nullable = false)
    private LocalDateTime ngayHetHan;

    @Column(name = "so_luot_toi_da")
    private Integer soLuotToiDa;

    @Column(name = "so_luot_da_dung", nullable = false)
    private int soLuotDaDung;

    @Column(name = "kich_hoat", nullable = false)
    private boolean kichHoat;

    public MaGiamGia(String ma, int phanTram, LocalDateTime ngayBatDau, LocalDateTime ngayHetHan, Integer soLuotToiDa, boolean kichHoat) {
        this.ma = ma;
        capNhat(phanTram, ngayBatDau, ngayHetHan, soLuotToiDa, kichHoat);
    }

    /** Voucher tặng: dùng được ngay, một lần, trong soNgay ngày. */
    public static MaGiamGia tangChoKhach(String ma, Long khachHangId, int phanTram, LocalDateTime batDau, int soNgay) {
        if (khachHangId == null) {
            throw new BusinessException("Chưa chọn khách được tặng");
        }
        if (soNgay < 1) {
            throw new BusinessException("Voucher phải có hạn dùng ít nhất 1 ngày");
        }
        MaGiamGia voucher = new MaGiamGia(ma, phanTram, batDau, batDau.plusDays(soNgay), 1, true);
        voucher.khachHangId = khachHangId;
        return voucher;
    }

    public boolean laVoucherTang() {
        return khachHangId != null;
    }

    public final void capNhat(int phanTram, LocalDateTime ngayBatDau, LocalDateTime ngayHetHan, Integer soLuotToiDa, boolean kichHoat) {
        if (khachHangId != null && (soLuotToiDa == null || soLuotToiDa != 1)) {
            throw new BusinessException("Voucher tặng riêng chỉ dùng được một lần");
        }
        if (phanTram < 1 || phanTram > 100) {
            throw new BusinessException("Phần trăm giảm phải từ 1 đến 100");
        }
        if (!ngayBatDau.isBefore(ngayHetHan)) {
            throw new BusinessException("Ngày bắt đầu phải trước ngày hết hạn");
        }
        if (soLuotToiDa != null && soLuotToiDa < 1) {
            throw new BusinessException("Số lượt tối đa phải lớn hơn 0");
        }
        this.phanTram = phanTram;
        this.ngayBatDau = ngayBatDau;
        this.ngayHetHan = ngayHetHan;
        this.soLuotToiDa = soLuotToiDa;
        this.kichHoat = kichHoat;
    }

    /** Mã chung, người dùng không quan trọng. */
    public BigDecimal tinhTienGiam(BigDecimal tamTinh, LocalDateTime bayGio) {
        return tinhTienGiam(tamTinh, bayGio, null);
    }

    /**
     * Số tiền được giảm, làm tròn đến đồng; mã không dùng được thì báo lý do cụ thể.
     *
     * @param nguoiDungId khách hàng đang đặt; null với khách vãng lai
     */
    public BigDecimal tinhTienGiam(BigDecimal tamTinh, LocalDateTime bayGio, Long nguoiDungId) {
        if (khachHangId != null && nguoiDungId == null) {
            throw new BusinessException("Đây là voucher tặng riêng, vui lòng đăng nhập tài khoản được tặng để dùng");
        }
        if (khachHangId != null && !khachHangId.equals(nguoiDungId)) {
            throw new BusinessException("Voucher này được tặng cho tài khoản khác");
        }
        if (!kichHoat) {
            throw new BusinessException("Mã giảm giá không còn hoạt động");
        }
        if (bayGio.isBefore(ngayBatDau)) {
            throw new BusinessException("Mã giảm giá chưa đến thời gian sử dụng");
        }
        if (!bayGio.isBefore(ngayHetHan)) {
            throw new BusinessException("Mã giảm giá đã hết hạn");
        }
        if (soLuotToiDa != null && soLuotDaDung >= soLuotToiDa) {
            throw new BusinessException("Mã giảm giá đã hết lượt sử dụng");
        }
        return tamTinh.multiply(BigDecimal.valueOf(phanTram)).divide(MOT_TRAM, 0, RoundingMode.HALF_UP);
    }

    public void dungMotLuot() {
        soLuotDaDung++;
    }

    /** Đơn bị hủy thì trả lại lượt đã dùng. */
    public void traMotLuot() {
        if (soLuotDaDung > 0) {
            soLuotDaDung--;
        }
    }
}
