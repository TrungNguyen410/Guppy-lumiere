package com.guppyshop.identity.domain.model;

import com.guppyshop.common.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Khách có tài khoản: mua hàng như khách vãng lai, thêm hồ sơ, sổ địa chỉ, đánh giá, bảo hành. */
@Getter
@Entity
@DiscriminatorValue("KHACH_HANG")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class KhachHang extends NguoiMua {

    /** Lý do admin khóa tài khoản; null khi đang hoạt động. */
    @Column(name = "ly_do_khoa")
    private String lyDoKhoa;

    public KhachHang(String hoTen, String email, String soDienThoai, String matKhauHash) {
        super(hoTen, email, soDienThoai, matKhauHash);
    }

    @Override
    public VaiTro layVaiTro() {
        return VaiTro.KHACH_HANG;
    }

    @Override
    public boolean laKhachVangLai() {
        return false;
    }

    /** Khóa có hiệu lực ngay: mọi token của khách bị từ chối ở lần gọi API kế tiếp. */
    public void khoa(String lyDo) {
        if (!isKichHoat()) {
            throw new BusinessException("Tài khoản này đã bị khóa");
        }
        if (lyDo == null || lyDo.isBlank()) {
            throw new BusinessException("Vui lòng nhập lý do khóa tài khoản");
        }
        datKichHoat(false);
        this.lyDoKhoa = lyDo.strip();
    }

    public void moKhoa() {
        if (isKichHoat()) {
            throw new BusinessException("Tài khoản này đang hoạt động");
        }
        datKichHoat(true);
        this.lyDoKhoa = null;
    }
}
