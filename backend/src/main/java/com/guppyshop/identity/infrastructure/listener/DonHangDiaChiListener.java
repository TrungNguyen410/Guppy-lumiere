package com.guppyshop.identity.infrastructure.listener;

import com.guppyshop.identity.application.dto.KhachHangDtos.DiaChiGiaoCommand;
import com.guppyshop.identity.application.usecase.KhachHangUseCase;
import com.guppyshop.ordering.domain.event.DonHangDaTaoEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** OBSERVER: khách có tài khoản đặt đơn xong thì nơi giao được ghi vào sổ địa chỉ. */
@Component
class DonHangDiaChiListener {

    private final KhachHangUseCase khachHangUseCase;

    DonHangDiaChiListener(KhachHangUseCase khachHangUseCase) {
        this.khachHangUseCase = khachHangUseCase;
    }

    @EventListener
    void khiDonDuocTao(DonHangDaTaoEvent suKien) {
        DonHangDaTaoEvent.NoiGiao noiGiao = suKien.noiGiao();
        // Khách vãng lai không có sổ địa chỉ; đơn thiếu phường/xã là địa chỉ cũ, không đưa vào sổ
        if (suKien.khachHangId() == null || noiGiao == null || noiGiao.phuongXa() == null) {
            return;
        }
        khachHangUseCase.ghiNhoDiaChiGiao(suKien.khachHangId(), new DiaChiGiaoCommand(noiGiao.hoTen(), noiGiao.soDienThoai(),
                noiGiao.diaChi(), noiGiao.phuongXa(), noiGiao.thanhPho()));
    }
}
