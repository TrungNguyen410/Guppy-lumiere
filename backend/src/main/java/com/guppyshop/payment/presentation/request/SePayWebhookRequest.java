package com.guppyshop.payment.presentation.request;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Dữ liệu SePay gửi qua webhook; tên trường giữ nguyên theo tài liệu SePay. */
@Schema(description = "Biến động số dư từ SePay")
public record SePayWebhookRequest(
        @Schema(description = "Id giao dịch phía SePay", example = "92704") Long id,
        @Schema(example = "Vietcombank") String gateway,
        @Schema(example = "2026-12-02 14:02:37") String transactionDate,
        @Schema(example = "0071000777999") String accountNumber,
        @Schema(description = "Mã thanh toán SePay tự nhận diện, có thể null") String code,
        @Schema(example = "GP24110927 chuyen tien") String content,
        @Schema(description = "in là tiền vào, out là tiền ra", example = "in") String transferType,
        @Schema(example = "560000") BigDecimal transferAmount,
        @Schema(example = "MBVCB.3278907687") String referenceCode,
        String description) {

    private static final DateTimeFormatter DINH_DANG = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public boolean laTienVao() {
        return "in".equalsIgnoreCase(transferType) && transferAmount != null && transferAmount.signum() > 0;
    }

    /** Ghép mã SePay nhận diện với nội dung để tìm mã đơn ở cả hai. */
    public String noiDungDayDu() {
        String noiDung = content == null ? "" : content;
        return code == null || code.isBlank() || noiDung.contains(code) ? noiDung : code + " " + noiDung;
    }

    public LocalDateTime thoiDiem() {
        try {
            return transactionDate == null ? null : LocalDateTime.parse(transactionDate, DINH_DANG);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }
}
