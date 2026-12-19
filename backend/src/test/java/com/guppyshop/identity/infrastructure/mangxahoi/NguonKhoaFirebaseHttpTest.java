package com.guppyshop.identity.infrastructure.mangxahoi;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class NguonKhoaFirebaseHttpTest {

    /** Chứng chỉ công khai thật Google từng công bố để ký ID token Firebase (đã hết dùng cũng không sao, chỉ thử cách đọc). */
    @Test
    void docDuocKhoaRsaTuChungChiPem() throws IOException {
        String pem;
        try (InputStream vao = getClass().getResourceAsStream("/firebase/chung-chi-google.pem")) {
            assertThat(vao).isNotNull();
            pem = new String(vao.readAllBytes(), StandardCharsets.US_ASCII);
        }

        assertThat(NguonKhoaFirebaseHttp.docKhoa(pem)).hasValueSatisfying(k -> assertThat(k).isInstanceOf(RSAPublicKey.class));
    }

    @Test
    void chungChiHongThiBoQua() {
        assertThat(NguonKhoaFirebaseHttp.docKhoa("-----BEGIN CERTIFICATE-----\nhong\n-----END CERTIFICATE-----\n")).isEmpty();
    }

    @Test
    void giuKhoaTheoMaxAgeCuaGoogle() {
        assertThat(NguonKhoaFirebaseHttp.thoiGianGiu("public, max-age=21945, must-revalidate, no-transform"))
                .isEqualTo(Duration.ofSeconds(21945));
        assertThat(NguonKhoaFirebaseHttp.thoiGianGiu(null)).isEqualTo(Duration.ofHours(1));
    }
}
