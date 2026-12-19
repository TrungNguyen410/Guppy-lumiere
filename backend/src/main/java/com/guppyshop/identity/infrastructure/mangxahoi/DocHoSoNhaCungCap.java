package com.guppyshop.identity.infrastructure.mangxahoi;

import java.util.Optional;

/**
 * Hỏi thẳng Google/Facebook hồ sơ của khách bằng access token của nhà cung cấp.
 * Cần khi bật "Create multiple accounts for each identity provider" trong Firebase:
 * ở chế độ đó ID token Firebase không có email của khách.
 */
interface DocHoSoNhaCungCap {

    /** Rỗng khi token sai, hết hạn hoặc không gọi được nhà cung cấp. */
    Optional<HoSoTuNhaCungCap> doc(String maTruyCap);

    /** maNgoai phải trùng id trong ID token Firebase thì mới tin email, tên ở đây. */
    record HoSoTuNhaCungCap(String maNgoai, String email, boolean emailDaXacMinh, String hoTen) {
    }
}
