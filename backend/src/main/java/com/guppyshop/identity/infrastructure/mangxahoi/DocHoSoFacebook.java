package com.guppyshop.identity.infrastructure.mangxahoi;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.Optional;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Đọc id, tên, email từ Graph API /me bằng access token Facebook. Facebook chỉ trả email khi tài khoản có email
 * và khách cho phép quyền email. id ở đây là id theo app, trùng id Firebase ghi trong ID token.
 */
@Component
class DocHoSoFacebook implements DocHoSoNhaCungCap {

    private final RestClient http = HttpMangXaHoi.tao("https://graph.facebook.com/v21.0");

    @Override
    public Optional<HoSoTuNhaCungCap> doc(String maTruyCap) {
        // Truyền token qua biến URI để được mã hóa, ký tự lạ như { } không làm hỏng đường dẫn
        return HttpMangXaHoi.goi("Facebook", () -> http.get()
                        .uri(u -> u.path("/me").queryParam("fields", "id,name,email")
                                .queryParam("access_token", "{maTruyCap}").build(maTruyCap))
                        .retrieve().body(JsonNode.class))
                .filter(hoSo -> HttpMangXaHoi.chuoi(hoSo, "id") != null)
                // Email lấy thẳng từ Facebook (không phải email khách tự sửa được trong Firebase)
                .map(hoSo -> new HoSoTuNhaCungCap(HttpMangXaHoi.chuoi(hoSo, "id"), HttpMangXaHoi.chuoi(hoSo, "email"),
                        false, HttpMangXaHoi.chuoi(hoSo, "name")));
    }
}
