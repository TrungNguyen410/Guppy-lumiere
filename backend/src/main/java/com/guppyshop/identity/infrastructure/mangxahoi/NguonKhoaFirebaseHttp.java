package com.guppyshop.identity.infrastructure.mangxahoi;

import com.guppyshop.common.exception.XacThucThatBaiException;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.PublicKey;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Tải các chứng chỉ X.509 Google dùng để ký ID token Firebase và giữ trong bộ nhớ đến hết max-age
 * Google báo trong Cache-Control (thường vài giờ). Gặp kid chưa biết thì tải lại, nhưng không quá một lần mỗi phút.
 */
@Component
class NguonKhoaFirebaseHttp implements NguonKhoaFirebase {

    private static final Logger log = LoggerFactory.getLogger(NguonKhoaFirebaseHttp.class);
    private static final String DUONG_DAN = "/robot/v1/metadata/x509/securetoken@system.gserviceaccount.com";
    private static final Pattern MAX_AGE = Pattern.compile("max-age=(\\d+)");
    private static final Duration GIU_MAC_DINH = Duration.ofHours(1);
    private static final Duration CACH_LAN_TAI = Duration.ofMinutes(1);

    private final RestClient http = HttpMangXaHoi.tao("https://www.googleapis.com");
    private Map<String, PublicKey> cacKhoa = Map.of();
    private Instant hetHan = Instant.EPOCH;
    private Instant lanTaiCuoi = Instant.EPOCH;

    @Override
    public synchronized Optional<PublicKey> khoa(String kid) {
        if (kid == null) {
            return Optional.empty();
        }
        Instant bayGio = Instant.now();
        boolean khoaLa = !cacKhoa.containsKey(kid) && bayGio.isAfter(lanTaiCuoi.plus(CACH_LAN_TAI));
        if (bayGio.isAfter(hetHan) || khoaLa) {
            taiLai(bayGio);
        }
        // Chưa từng tải được khóa (Google không trả lời): báo ngay, không để mỗi lượt đăng nhập chờ tải lại
        if (cacKhoa.isEmpty()) {
            throw new XacThucThatBaiException("Không kết nối được Google, vui lòng thử lại");
        }
        return Optional.ofNullable(cacKhoa.get(kid));
    }

    private void taiLai(Instant bayGio) {
        lanTaiCuoi = bayGio;
        ResponseEntity<Map<String, String>> phanHoi;
        try {
            phanHoi = http.get().uri(DUONG_DAN).retrieve().toEntity(new ParameterizedTypeReference<>() { });
        } catch (RestClientException ex) {
            log.warn("Không tải được khóa công khai của Firebase ({})", ex.getClass().getSimpleName());
            // Dùng tạm khóa cũ (nếu có), một phút sau mới thử tải lại
            hetHan = bayGio.plus(CACH_LAN_TAI);
            return;
        }
        Map<String, PublicKey> moi = new HashMap<>();
        if (phanHoi.getBody() != null) {
            phanHoi.getBody().forEach((kid, pem) -> docKhoa(pem).ifPresent(k -> moi.put(kid, k)));
        }
        cacKhoa = Map.copyOf(moi);
        Duration giu = thoiGianGiu(phanHoi.getHeaders().getCacheControl());
        hetHan = bayGio.plus(giu);
        log.info("Đã tải {} khóa công khai của Firebase, dùng trong {} phút", cacKhoa.size(), giu.toMinutes());
    }

    static Optional<PublicKey> docKhoa(String pem) {
        try {
            return Optional.of(CertificateFactory.getInstance("X.509")
                    .generateCertificate(new ByteArrayInputStream(pem.getBytes(StandardCharsets.US_ASCII)))
                    .getPublicKey());
        } catch (CertificateException | RuntimeException ex) {
            log.warn("Bỏ qua một chứng chỉ Firebase không đọc được", ex);
            return Optional.empty();
        }
    }

    static Duration thoiGianGiu(String cacheControl) {
        if (cacheControl == null) {
            return GIU_MAC_DINH;
        }
        Matcher khop = MAX_AGE.matcher(cacheControl);
        return khop.find() ? Duration.ofSeconds(Long.parseLong(khop.group(1))) : GIU_MAC_DINH;
    }
}
