package com.guppyshop.setting.application.usecase;

import com.guppyshop.common.exception.NotFoundException;
import com.guppyshop.setting.application.dto.CaiDatDtos.CaiDatCuaHangDto;
import com.guppyshop.setting.application.dto.CaiDatDtos.LuuCaiDatCommand;
import com.guppyshop.setting.domain.model.CaiDatCuaHang;
import com.guppyshop.setting.domain.repository.CaiDatCuaHangRepository;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Khách đọc thông tin cửa hàng, admin sửa ở trang Cài đặt. */
@Service
@Transactional
public class CaiDatCuaHangUseCase {

    private final CaiDatCuaHangRepository repository;

    public CaiDatCuaHangUseCase(CaiDatCuaHangRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public CaiDatCuaHangDto lay() {
        return sangDto(layBanGhi());
    }

    public CaiDatCuaHangDto capNhat(LuuCaiDatCommand lenh) {
        CaiDatCuaHang caiDat = layBanGhi();
        caiDat.capNhatThongTin(lenh.tenCuaHang().strip(), lenh.khauHieu().strip(), lenh.hotline().strip(),
                lenh.emailLienHe().strip().toLowerCase(Locale.ROOT), lenh.diaChi().strip(), lenh.gioMoCua().strip(),
                rongThanhNull(lenh.facebookUrl()));
        caiDat.doiLogo(rongThanhNull(lenh.logo()));
        return sangDto(caiDat);
    }

    private CaiDatCuaHang layBanGhi() {
        return repository.findById(CaiDatCuaHang.ID_DUY_NHAT)
                .orElseThrow(() -> new NotFoundException("Chưa có cài đặt cửa hàng"));
    }

    private static String rongThanhNull(String giaTri) {
        return giaTri == null || giaTri.isBlank() ? null : giaTri.strip();
    }

    private static CaiDatCuaHangDto sangDto(CaiDatCuaHang c) {
        return new CaiDatCuaHangDto(c.getTenCuaHang(), c.getKhauHieu(), c.getLogo(), c.getHotline(), c.getEmailLienHe(),
                c.getDiaChi(), c.getGioMoCua(), c.getFacebookUrl());
    }
}
