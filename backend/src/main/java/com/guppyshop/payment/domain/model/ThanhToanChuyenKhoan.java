package com.guppyshop.payment.domain.model;

import com.guppyshop.common.exception.BusinessException;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.math.BigDecimal;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Chuyển khoản: tạo nội dung đối soát lúc đặt, nhân viên xác nhận khi tiền về. */
@Entity
@DiscriminatorValue("CHUYEN_KHOAN")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ThanhToanChuyenKhoan extends ThanhToan {

    public ThanhToanChuyenKhoan(Long donHangId, BigDecimal soTien) {
        super(donHangId, soTien);
    }

    @Override
    public PhuongThucThanhToan layPhuongThuc() {
        return PhuongThucThanhToan.CHUYEN_KHOAN;
    }

    @Override
    public void thucHien(CongThanhToan cong, String maDon, String soDienThoai) {
        datNoiDungChuyenKhoan(cong.taoNoiDung(maDon, soDienThoai));
    }

    @Override
    public void xacNhanDaNhanTien() {
        if (getTrangThai() != TrangThaiThanhToan.CHUA_THANH_TOAN) {
            throw new BusinessException("Đơn này không ở trạng thái chờ thanh toán");
        }
        danhDauDaTra();
    }

    /** Cổng thanh toán báo có tiền vào: đủ tiền và đơn còn hiệu lực thì tự ghi nhận, không cần nhân viên. */
    @Override
    public KetQuaDoiSoat doiSoat(BigDecimal soTienNhan, boolean donDaHuy) {
        if (donDaHuy) {
            return KetQuaDoiSoat.DON_DA_HUY;
        }
        if (getTrangThai() != TrangThaiThanhToan.CHUA_THANH_TOAN) {
            return KetQuaDoiSoat.DA_THANH_TOAN_TRUOC;
        }
        if (soTienNhan.compareTo(getSoTien()) < 0) {
            return KetQuaDoiSoat.THIEU_TIEN;
        }
        danhDauDaTra();
        return KetQuaDoiSoat.DA_GHI_NHAN;
    }

    @Override
    public void khiDonHoanTat() {
        // Tiền chuyển khoản do nhân viên xác nhận riêng, giao xong không tự coi là đã nhận
    }
}
