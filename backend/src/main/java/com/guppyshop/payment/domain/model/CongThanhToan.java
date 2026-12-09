package com.guppyshop.payment.domain.model;

import java.math.BigDecimal;

/** Tác nhân Cổng thanh toán. Domain chỉ biết interface này, có thể thay bằng cổng thật mà không sửa nghiệp vụ. */
public interface CongThanhToan {

    record ThongTinChuyenKhoan(String nganHang, String soTaiKhoan, String chuTaiKhoan) {
    }

    ThongTinChuyenKhoan thongTinNhanTien();

    /** Nội dung khách phải ghi khi chuyển khoản để đối soát với đơn. */
    String taoNoiDung(String maDon, String soDienThoai);

    /** Ảnh QR VietQR đã điền sẵn số tiền và nội dung; null nếu cổng không tạo được QR thật. */
    default String duongDanQr(BigDecimal soTien, String noiDung) {
        return null;
    }
}
