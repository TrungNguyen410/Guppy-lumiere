package com.guppyshop.identity.infrastructure.mangxahoi;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/** Đọc sub, email, email_verified, name từ endpoint userinfo của Google bằng OAuth access token. */
@Component
class DocHoSoGoogle implements DocHoSoNhaCungCap {

    private final RestClient http = HttpMangXaHoi.tao("https://openidconnect.googleapis.com");

    @Override
    public Optional<HoSoTuNhaCungCap> doc(String maTruyCap) {
        return HttpMangXaHoi.goi("Google", () -> http.get().uri("/v1/userinfo")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + maTruyCap)
                        .retrieve().body(JsonNode.class))
                .filter(hoSo -> HttpMangXaHoi.chuoi(hoSo, "sub") != null)
                .map(hoSo -> new HoSoTuNhaCungCap(HttpMangXaHoi.chuoi(hoSo, "sub"), HttpMangXaHoi.chuoi(hoSo, "email"),
                        hoSo.path("email_verified").asBoolean(false), HttpMangXaHoi.chuoi(hoSo, "name")));
    }
}
