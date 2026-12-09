package com.guppyshop.identity.infrastructure.mangxahoi;

import static com.guppyshop.identity.infrastructure.mangxahoi.HttpMangXaHoi.chuoi;

import com.fasterxml.jackson.databind.JsonNode;
import com.guppyshop.common.exception.XacThucThatBaiException;
import com.guppyshop.identity.domain.model.HoSoMangXaHoi;
import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import com.guppyshop.identity.domain.model.XacMinhMangXaHoi;
import java.util.Optional;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Kiểm tra ID token của Google Identity Services qua endpoint tokeninfo: Google kiểm tra chữ ký và hạn,
 * ở đây kiểm tra thêm token được cấp cho đúng client id của cửa hàng và email đã xác minh.
 */
@Component
class XacMinhGoogle implements XacMinhMangXaHoi {

    private static final Logger log = LoggerFactory.getLogger(XacMinhGoogle.class);
    private static final Set<String> NOI_CAP = Set.of("accounts.google.com", "https://accounts.google.com");

    private final String clientId;
    private final RestClient http;

    XacMinhGoogle(@Value("${app.mang-xa-hoi.google.client-id:}") String clientId) {
        this.clientId = clientId == null ? "" : clientId.strip();
        this.http = HttpMangXaHoi.tao("https://oauth2.googleapis.com");
    }

    @Override
    public NhaCungCapMangXaHoi nhaCungCap() {
        return NhaCungCapMangXaHoi.GOOGLE;
    }

    @Override
    public Optional<String> maCongKhai() {
        return clientId.isEmpty() ? Optional.empty() : Optional.of(clientId);
    }

    @Override
    public HoSoMangXaHoi xacMinh(String idToken) {
        if (clientId.isEmpty()) {
            throw new XacThucThatBaiException("Cửa hàng chưa bật đăng nhập bằng Google");
        }
        JsonNode thongTin = goiTokenInfo(idToken);
        if (!clientId.equals(chuoi(thongTin, "aud")) || !NOI_CAP.contains(chuoi(thongTin, "iss"))) {
            throw new XacThucThatBaiException("Token Google không dành cho Guppy Lumière");
        }
        String maNgoai = chuoi(thongTin, "sub");
        String email = chuoi(thongTin, "email");
        if (maNgoai == null || email == null || !"true".equals(chuoi(thongTin, "email_verified"))) {
            throw new XacThucThatBaiException("Tài khoản Google chưa xác minh email");
        }
        return new HoSoMangXaHoi(NhaCungCapMangXaHoi.GOOGLE, maNgoai, email, chuoi(thongTin, "name"));
    }

    private JsonNode goiTokenInfo(String idToken) {
        try {
            return http.get().uri(u -> u.path("/tokeninfo").queryParam("id_token", idToken).build())
                    .retrieve().body(JsonNode.class);
        } catch (RestClientResponseException ex) {
            // Google trả 400 khi token sai chữ ký hoặc đã hết hạn
            throw new XacThucThatBaiException("Phiên đăng nhập Google không hợp lệ hoặc đã hết hạn");
        } catch (RestClientException ex) {
            log.warn("Không gọi được Google tokeninfo", ex);
            throw new XacThucThatBaiException("Không kết nối được Google, vui lòng thử lại");
        }
    }
}
