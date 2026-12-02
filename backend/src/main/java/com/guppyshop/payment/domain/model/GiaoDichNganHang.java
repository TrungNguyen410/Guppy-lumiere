package com.guppyshop.payment.domain.model;

import com.guppyshop.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Một khoản tiền vào tài khoản cửa hàng do cổng thanh toán báo về; chỉ ghi, không sửa. */
@Getter
@Entity
@Table(name = "giao_dich_ngan_hang")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GiaoDichNganHang extends BaseEntity {

    public static final String CONG_SEPAY = "SEPAY";

    @Column(name = "cong", nullable = false, updatable = false)
    private String cong;

    @Column(name = "ma_giao_dich_cong", nullable = false, updatable = false)
    private String maGiaoDichCong;

    @Column(name = "don_hang_id", updatable = false)
    private Long donHangId;

    @Column(name = "so_tien", nullable = false, updatable = false)
    private BigDecimal soTien;

    @Column(name = "noi_dung", updatable = false)
    private String noiDung;

    @Column(name = "ma_tham_chieu", updatable = false)
    private String maThamChieu;

    @Column(name = "ngan_hang", updatable = false)
    private String nganHang;

    @Column(name = "so_tai_khoan", updatable = false)
    private String soTaiKhoan;

    @Column(name = "thoi_diem_gd", updatable = false)
    private LocalDateTime thoiDiemGiaoDich;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "ket_qua", nullable = false, updatable = false)
    private KetQuaDoiSoat ketQua;

    public GiaoDichNganHang(String cong, String maGiaoDichCong, Long donHangId, BigDecimal soTien, String noiDung,
                            String maThamChieu, String nganHang, String soTaiKhoan, LocalDateTime thoiDiemGiaoDich,
                            KetQuaDoiSoat ketQua) {
        this.cong = cong;
        this.maGiaoDichCong = maGiaoDichCong;
        this.donHangId = donHangId;
        this.soTien = soTien;
        this.noiDung = catNgan(noiDung, 500);
        this.maThamChieu = catNgan(maThamChieu, 80);
        this.nganHang = catNgan(nganHang, 60);
        this.soTaiKhoan = catNgan(soTaiKhoan, 30);
        this.thoiDiemGiaoDich = thoiDiemGiaoDich;
        this.ketQua = ketQua;
    }

    private static String catNgan(String chuoi, int toiDa) {
        return chuoi == null || chuoi.length() <= toiDa ? chuoi : chuoi.substring(0, toiDa);
    }
}
