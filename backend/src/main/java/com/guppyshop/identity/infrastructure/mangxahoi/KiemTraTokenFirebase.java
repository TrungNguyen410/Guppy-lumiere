package com.guppyshop.identity.infrastructure.mangxahoi;

import com.guppyshop.common.exception.XacThucThatBaiException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Header;
import io.jsonwebtoken.JwsHeader;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.UnsupportedJwtException;
import java.security.Key;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Kiểm tra ID token Firebase theo đúng các điều kiện Firebase yêu cầu, không cần Firebase Admin SDK:
 * ký RS256 bằng một khóa Google đang công bố, iss là https://securetoken.google.com/&lt;project-id&gt;,
 * aud là project id, còn hạn, iat và auth_time không ở tương lai, sub khác rỗng.
 */
@Component
class KiemTraTokenFirebase {

    private static final Duration LECH_GIO = Duration.ofMinutes(1);
    private static final int SUB_TOI_DA = 128;

    private final ThietLapFirebase thietLap;
    private final NguonKhoaFirebase nguonKhoa;

    KiemTraTokenFirebase(ThietLapFirebase thietLap, NguonKhoaFirebase nguonKhoa) {
        this.thietLap = thietLap;
        this.nguonKhoa = nguonKhoa;
    }

    TokenFirebase kiemTra(String idToken) {
        String projectId = thietLap.projectId();
        Claims claims;
        try {
            claims = Jwts.parser()
                    .keyLocator(this::timKhoa)
                    .requireIssuer("https://securetoken.google.com/" + projectId)
                    .requireAudience(projectId)
                    .clockSkewSeconds(LECH_GIO.toSeconds())
                    .build()
                    .parseSignedClaims(idToken)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new XacThucThatBaiException("Phiên đăng nhập không hợp lệ hoặc đã hết hạn, vui lòng thử lại");
        }
        Instant gioiHan = Instant.now().plus(LECH_GIO);
        Date phatHanh = claims.getIssuedAt();
        long dangNhapLuc = soNguyen(claims.get("auth_time"));
        String sub = claims.getSubject();
        if (phatHanh == null || phatHanh.toInstant().isAfter(gioiHan)
                || dangNhapLuc <= 0 || Instant.ofEpochSecond(dangNhapLuc).isAfter(gioiHan)
                || sub == null || sub.isBlank() || sub.length() > SUB_TOI_DA) {
            throw new XacThucThatBaiException("Phiên đăng nhập không hợp lệ, vui lòng thử lại");
        }
        Map<?, ?> firebase = claims.get("firebase") instanceof Map<?, ?> m ? m : Map.of();
        String nhaCungCap = firebase.get("sign_in_provider") instanceof String s ? s : null;
        return new TokenFirebase(nhaCungCap, maNgoai(firebase, nhaCungCap),
                claims.get("email", String.class), Boolean.TRUE.equals(claims.get("email_verified")),
                claims.get("name", String.class));
    }

    /** Chỉ nhận RS256 kèm kid: chặn token tự ký HS256 hoặc không ký. */
    private Key timKhoa(Header header) {
        if (!(header instanceof JwsHeader jws) || !"RS256".equals(jws.getAlgorithm()) || jws.getKeyId() == null) {
            throw new UnsupportedJwtException("ID token Firebase phải ký RS256 và có kid");
        }
        return nguonKhoa.khoa(jws.getKeyId())
                .orElseThrow(() -> new UnsupportedJwtException("Khóa ký không thuộc Firebase"));
    }

    /** firebase.identities: {"google.com": ["1078..."], "email": ["..."]}; lấy id của đúng nhà cung cấp đã đăng nhập. */
    private static String maNgoai(Map<?, ?> firebase, String nhaCungCap) {
        if (nhaCungCap == null || !(firebase.get("identities") instanceof Map<?, ?> danhTinh)
                || !(danhTinh.get(nhaCungCap) instanceof List<?> cacMa) || cacMa.isEmpty() || cacMa.getFirst() == null) {
            return null;
        }
        return String.valueOf(cacMa.getFirst());
    }

    private static long soNguyen(Object giaTri) {
        return giaTri instanceof Number so ? so.longValue() : -1;
    }
}
