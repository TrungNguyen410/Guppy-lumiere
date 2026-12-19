package com.guppyshop.identity.infrastructure.mangxahoi;

import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/** Đăng nhập Google qua Firebase. Chỉ nhận email có email_verified = true. */
@Component
class XacMinhGoogle extends XacMinhQuaFirebase {

    XacMinhGoogle(ThietLapFirebase thietLap, KiemTraTokenFirebase kiemTra,
                  @Qualifier("docHoSoGoogle") DocHoSoNhaCungCap docHoSo) {
        super(NhaCungCapMangXaHoi.GOOGLE, "google.com", "Google", thietLap, kiemTra, docHoSo);
    }

    /** Đổi email tài khoản Firebase thì email_verified về false, nên email đã xác minh trong token là của Google. */
    @Override
    protected boolean tinEmailTrongToken() {
        return true;
    }

    @Override
    protected String chonEmail(String email, boolean daXacMinh) {
        return email == null || email.isBlank() || !daXacMinh ? null : email;
    }
}
