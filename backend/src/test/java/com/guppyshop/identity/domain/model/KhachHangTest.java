package com.guppyshop.identity.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.guppyshop.common.exception.BusinessException;
import org.junit.jupiter.api.Test;

class KhachHangTest {

    private static KhachHang khach() {
        return new KhachHang("Gia Huy", "giahuy@example.com", "0912345678", "hash");
    }

    @Test
    void khoaPhaiCoLyDoVaMoKhoaXoaLyDo() {
        KhachHang khach = khach();
        assertThatThrownBy(() -> khach.khoa("  ")).isInstanceOf(BusinessException.class).hasMessageContaining("lý do");
        assertThat(khach.isKichHoat()).isTrue();

        khach.khoa("  Bom hàng nhiều lần ");
        assertThat(khach.isKichHoat()).isFalse();
        assertThat(khach.getLyDoKhoa()).isEqualTo("Bom hàng nhiều lần");

        khach.moKhoa();
        assertThat(khach.isKichHoat()).isTrue();
        assertThat(khach.getLyDoKhoa()).isNull();
    }

    @Test
    void khongKhoaHaiLanVaKhongMoKhoaTaiKhoanDangHoatDong() {
        KhachHang khach = khach();
        assertThatThrownBy(khach::moKhoa).isInstanceOf(BusinessException.class);
        khach.khoa("Spam");
        assertThatThrownBy(() -> khach.khoa("Lần hai")).isInstanceOf(BusinessException.class);
    }
}
