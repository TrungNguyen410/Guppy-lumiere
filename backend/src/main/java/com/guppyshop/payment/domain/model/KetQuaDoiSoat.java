package com.guppyshop.payment.domain.model;

/** Kết quả khớp một khoản tiền vào tài khoản với đơn hàng. Chỉ DA_GHI_NHAN làm đơn chuyển sang đã thanh toán. */
public enum KetQuaDoiSoat {
    /** Đủ tiền, đơn chuyển sang đã thanh toán. */
    DA_GHI_NHAN,
    /** Chuyển thiếu: giữ chờ thanh toán, nhân viên liên hệ khách. */
    THIEU_TIEN,
    /** Đơn đã được ghi nhận thanh toán trước đó: khách chuyển trùng, cần hoàn lại. */
    DA_THANH_TOAN_TRUOC,
    /** Đơn đã hủy: tiền phải hoàn cho khách. */
    DON_DA_HUY,
    /** Đơn chọn trả tiền khi nhận hàng nhưng khách vẫn chuyển khoản. */
    DON_COD,
    /** Nội dung chuyển khoản không có mã đơn nào của cửa hàng. */
    KHONG_TIM_THAY_DON
}
