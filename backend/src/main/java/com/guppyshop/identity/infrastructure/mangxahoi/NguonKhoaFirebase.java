package com.guppyshop.identity.infrastructure.mangxahoi;

import java.security.PublicKey;
import java.util.Optional;

/** Nơi lấy khóa công khai Google dùng để ký ID token Firebase, tìm theo kid trong header của token. */
interface NguonKhoaFirebase {

    Optional<PublicKey> khoa(String kid);
}
