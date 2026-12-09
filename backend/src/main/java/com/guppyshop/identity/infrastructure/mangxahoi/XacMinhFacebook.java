package com.guppyshop.identity.infrastructure.mangxahoi;

import static com.guppyshop.identity.infrastructure.mangxahoi.HttpMangXaHoi.chuoi;

import com.fasterxml.jackson.databind.JsonNode;
import com.guppyshop.common.exception.BusinessException;
import com.guppyshop.common.exception.XacThucThatBaiException;
import com.guppyshop.identity.domain.model.HoSoMangXaHoi;
import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import com.guppyshop.identity.domain.model.XacMinhMangXaHoi;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;
import java.util.Optional;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Kiểm tra access token của Facebook Login: debug_token xác nhận token còn hiệu lực và cấp cho đúng app,
 * sau đó đọc id, tên, email từ /me. Facebook chỉ trả email đã xác nhận.
 */
@Component
class XacMinhFacebook implements XacMinhMangXaHoi {

    private static final Logger log = LoggerFactory.getLogger(XacMinhFacebook.class);

    private final String appId;
    private final String appSecret;
    private final RestClient http;

    XacMinhFacebook(@Value("${app.mang-xa-hoi.facebook.app-id:}") String appId,
                    @Value("${app.mang-xa-hoi.facebook.app-secret:}") String appSecret) {
        this.appId = appId == null ? "" : appId.strip();
        this.appSecret = appSecret == null ? "" : appSecret.strip();
        this.http = HttpMangXaHoi.tao("https://graph.facebook.com/v21.0");
    }

    @Override
    public NhaCungCapMangXaHoi nhaCungCap() {
        return NhaCungCapMangXaHoi.FACEBOOK;
    }

    /** Thiếu app secret thì không kiểm tra được token nên coi như chưa cấu hình. */
    @Override
    public Optional<String> maCongKhai() {
        return appId.isEmpty() || appSecret.isEmpty() ? Optional.empty() : Optional.of(appId);
    }

    @Override
    public HoSoMangXaHoi xacMinh(String accessToken) {
        if (maCongKhai().isEmpty()) {
            throw new XacThucThatBaiException("Cửa hàng chưa bật đăng nhập bằng Facebook");
        }
        JsonNode kiemTra = goi("/debug_token", "input_token", accessToken, "access_token", appId + "|" + appSecret)
                .path("data");
        if (!kiemTra.path("is_valid").asBoolean(false) || !appId.equals(chuoi(kiemTra, "app_id"))) {
            throw new XacThucThatBaiException("Phiên đăng nhập Facebook không hợp lệ hoặc đã hết hạn");
        }
        JsonNode toi = goi("/me", "fields", "id,name,email", "access_token", accessToken,
                "appsecret_proof", bangChungBiMat(accessToken));
        String maNgoai = chuoi(toi, "id");
        if (maNgoai == null || !maNgoai.equals(chuoi(kiemTra, "user_id"))) {
            throw new XacThucThatBaiException("Phiên đăng nhập Facebook không hợp lệ");
        }
        String email = chuoi(toi, "email");
        if (email == null) {
            throw new BusinessException("Tài khoản Facebook chưa có email hoặc chưa cho phép chia sẻ email, vui lòng đăng ký bằng email");
        }
        return new HoSoMangXaHoi(NhaCungCapMangXaHoi.FACEBOOK, maNgoai, email, chuoi(toi, "name"));
    }

    private JsonNode goi(String duongDan, String... thamSo) {
        try {
            JsonNode ketQua = http.get().uri(u -> {
                u.path(duongDan);
                for (int i = 0; i < thamSo.length; i += 2) {
                    u.queryParam(thamSo[i], thamSo[i + 1]);
                }
                return u.build();
            }).retrieve().body(JsonNode.class);
            if (ketQua == null) {
                throw new XacThucThatBaiException("Facebook không trả về dữ liệu");
            }
            return ketQua;
        } catch (RestClientResponseException ex) {
            throw new XacThucThatBaiException("Phiên đăng nhập Facebook không hợp lệ hoặc đã hết hạn");
        } catch (RestClientException ex) {
            log.warn("Không gọi được Facebook Graph API", ex);
            throw new XacThucThatBaiException("Không kết nối được Facebook, vui lòng thử lại");
        }
    }

    /** appsecret_proof: chứng minh lời gọi đến từ máy chủ giữ app secret, token bị lộ không dùng được ở nơi khác. */
    private String bangChungBiMat(String accessToken) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(accessToken.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("Không tạo được appsecret_proof", ex);
        }
    }
}
