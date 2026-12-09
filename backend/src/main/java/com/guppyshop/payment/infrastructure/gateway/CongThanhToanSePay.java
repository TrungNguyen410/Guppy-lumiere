package com.guppyshop.payment.infrastructure.gateway;

import com.guppyshop.payment.domain.model.CongThanhToan;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Cổng SePay: khách quét VietQR của tài khoản ngân hàng thật, SePay theo dõi biến động số dư
 * và gọi webhook của cửa hàng khi có tiền vào (xem SePayWebhookController).
 * Bật bằng SEPAY_BAT=true; thiếu cấu hình thì ứng dụng dừng ngay lúc khởi động.
 */
@Component
@ConditionalOnProperty(prefix = "app.sepay", name = "bat", havingValue = "true")
class CongThanhToanSePay implements CongThanhToan {

    private final ThongTinChuyenKhoan taiKhoan;

    CongThanhToanSePay(@Value("${app.sepay.ngan-hang:}") String nganHang,
                       @Value("${app.sepay.so-tai-khoan:}") String soTaiKhoan,
                       @Value("${app.sepay.chu-tai-khoan:}") String chuTaiKhoan,
                       @Value("${app.sepay.api-key:}") String apiKey) {
        if (nganHang.isBlank() || soTaiKhoan.isBlank() || chuTaiKhoan.isBlank() || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "SEPAY_BAT=true cần đủ SEPAY_NGAN_HANG, SEPAY_SO_TAI_KHOAN, SEPAY_CHU_TAI_KHOAN, SEPAY_API_KEY");
        }
        this.taiKhoan = new ThongTinChuyenKhoan(nganHang.strip(), soTaiKhoan.strip(), chuTaiKhoan.strip());
    }

    @Override
    public ThongTinChuyenKhoan thongTinNhanTien() {
        return taiKhoan;
    }

    /** Chỉ mã đơn, không dấu cách: ngân hàng hay cắt ký tự đặc biệt, mã đơn liền mạch vẫn đọc lại được. */
    @Override
    public String taoNoiDung(String maDon, String soDienThoai) {
        return maDon;
    }

    @Override
    public String duongDanQr(BigDecimal soTien, String noiDung) {
        return UriComponentsBuilder.fromUriString("https://qr.sepay.vn/img")
                .queryParam("acc", taiKhoan.soTaiKhoan().replace(" ", ""))
                .queryParam("bank", taiKhoan.nganHang())
                .queryParam("amount", soTien.toPlainString())
                .queryParam("des", noiDung)
                .queryParam("template", "compact")
                .encode()
                .toUriString();
    }
}
