package com.guppyshop.identity.infrastructure.mangxahoi;

import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

/**
 * Đăng nhập Facebook qua Firebase. Với Facebook, email_verified trong ID token luôn false, nên email trong token
 * có thể là email khách tự đặt cho tài khoản Firebase. Chỉ dùng email đọc từ Graph API /me (cùng id với token).
 * Tài khoản đăng ký bằng số điện thoại hoặc khách bỏ quyền email thì không có email.
 */
@Component
class XacMinhFacebook extends XacMinhQuaFirebase {

    XacMinhFacebook(ThietLapFirebase thietLap, KiemTraTokenFirebase kiemTra,
                    @Qualifier("docHoSoFacebook") DocHoSoNhaCungCap docHoSo) {
        super(NhaCungCapMangXaHoi.FACEBOOK, "facebook.com", "Facebook", thietLap, kiemTra, docHoSo);
    }

    @Override
    protected boolean tinEmailTrongToken() {
        return false;
    }

    /** Email đến đây chỉ có thể từ Graph API /me của Facebook. */
    @Override
    protected String chonEmail(String email, boolean daXacMinh) {
        return email == null || email.isBlank() ? null : email;
    }
}
