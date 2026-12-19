package com.guppyshop.identity.domain.model;

import java.util.Optional;

/**
 * STRATEGY: mỗi nhà cung cấp có cách kiểm tra riêng (Google, Facebook). Domain chỉ biết interface này;
 * phần kiểm tra ID token Firebase nằm ở infrastructure.
 */
public interface XacMinhMangXaHoi {

    NhaCungCapMangXaHoi nhaCungCap();

    /** Cấu hình công khai để frontend mở cửa sổ đăng nhập; rỗng nếu cửa hàng chưa bật nhà cung cấp này. */
    Optional<CauHinhFirebase> cauHinhCongKhai();

    /**
     * Kiểm tra ID token Firebase do frontend nhận sau khi khách đăng nhập.
     * Token giả, hết hạn, cấp cho project khác hoặc của nhà cung cấp khác thì ném XacThucThatBaiException.
     *
     * @param maTruyCap access token của chính nhà cung cấp (Firebase trả kèm), có thể null;
     *                  dùng để hỏi email, tên khi ID token không có
     */
    HoSoMangXaHoi xacMinh(String token, String maTruyCap);
}
