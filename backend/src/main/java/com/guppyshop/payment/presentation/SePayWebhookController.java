package com.guppyshop.payment.presentation;

import com.guppyshop.payment.application.dto.GiaoDichDtos.TienVaoCommand;
import com.guppyshop.payment.application.usecase.DoiSoatChuyenKhoanUseCase;
import com.guppyshop.payment.domain.model.GiaoDichNganHang;
import com.guppyshop.payment.presentation.request.SePayWebhookRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SePay gọi endpoint này mỗi khi tài khoản nhận tiền có biến động. Xác thực bằng header
 * "Authorization: Apikey ..." khớp SEPAY_API_KEY. Trả {"success": true} để SePay không gửi lại;
 * giao dịch không khớp đơn vẫn được lưu để nhân viên xem.
 */
@Tag(name = "Thanh toán - SePay", description = "Webhook nhận biến động số dư từ SePay")
@SecurityRequirements
@RestController
@RequestMapping("/api/thanh-toan/sepay")
public class SePayWebhookController {

    private static final String TIEN_TO = "Apikey ";
    private static final Map<String, Object> THANH_CONG = Map.of("success", true);

    private final DoiSoatChuyenKhoanUseCase doiSoat;
    private final boolean bat;
    private final byte[] apiKey;

    public SePayWebhookController(DoiSoatChuyenKhoanUseCase doiSoat,
                                  @Value("${app.sepay.bat:false}") boolean bat,
                                  @Value("${app.sepay.api-key:}") String apiKey) {
        this.doiSoat = doiSoat;
        this.bat = bat;
        this.apiKey = apiKey.strip().getBytes(StandardCharsets.UTF_8);
    }

    @Operation(summary = "SePay báo có giao dịch", description = "Chỉ xử lý tiền vào (transferType = in); gửi lại cùng id thì bỏ qua")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Đã nhận")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Sai API key")
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Cửa hàng chưa bật SePay")
    @PostMapping("/webhook")
    public ResponseEntity<Map<String, Object>> nhan(
            @Parameter(description = "Apikey <SEPAY_API_KEY>") @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String xacThuc,
            @RequestBody SePayWebhookRequest yeuCau) {
        if (!bat) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("success", false));
        }
        if (!dungKhoa(xacThuc)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("success", false));
        }
        if (yeuCau.id() == null || !yeuCau.laTienVao()) {
            return ResponseEntity.ok(THANH_CONG);
        }
        doiSoat.xuLyTienVao(new TienVaoCommand(GiaoDichNganHang.CONG_SEPAY, String.valueOf(yeuCau.id()),
                yeuCau.transferAmount(), yeuCau.noiDungDayDu(), yeuCau.referenceCode(), yeuCau.gateway(),
                yeuCau.accountNumber(), yeuCau.thoiDiem()));
        return ResponseEntity.ok(THANH_CONG);
    }

    /** So sánh thời gian hằng để không đoán được khóa qua độ trễ phản hồi. */
    private boolean dungKhoa(String xacThuc) {
        if (apiKey.length == 0 || xacThuc == null || !xacThuc.regionMatches(true, 0, TIEN_TO, 0, TIEN_TO.length())) {
            return false;
        }
        byte[] guiLen = xacThuc.substring(TIEN_TO.length()).strip().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(apiKey, guiLen);
    }
}
