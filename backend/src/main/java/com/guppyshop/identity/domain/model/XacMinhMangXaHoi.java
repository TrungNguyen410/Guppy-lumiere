package com.guppyshop.identity.domain.model;

import java.util.Optional;

/**
 * STRATEGY: mỗi nhà cung cấp có cách kiểm tra token riêng (Google kiểm tra ID token,
 * Facebook hỏi Graph API). Domain chỉ biết interface này, phần gọi HTTP nằm ở infrastructure.
 */
public interface XacMinhMangXaHoi {

    NhaCungCapMangXaHoi nhaCungCap();

    /** Mã công khai frontend cần để hiện nút đăng nhập (client id, app id); rỗng nếu chưa cấu hình. */
    Optional<String> maCongKhai();

    /**
     * Kiểm tra token do frontend nhận từ nhà cung cấp.
     * Token giả, hết hạn hoặc cấp cho ứng dụng khác thì ném XacThucThatBaiException.
     */
    HoSoMangXaHoi xacMinh(String token);
}
