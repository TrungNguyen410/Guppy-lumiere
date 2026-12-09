package com.guppyshop.identity.infrastructure.mangxahoi;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.Duration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

/** RestClient có hạn chờ ngắn: nhà cung cấp chậm thì báo lỗi, không giữ luồng xử lý quá lâu. */
final class HttpMangXaHoi {

    private static final Duration HAN_CHO = Duration.ofSeconds(5);

    private HttpMangXaHoi() {
    }

    static RestClient tao(String goc) {
        SimpleClientHttpRequestFactory nhaMay = new SimpleClientHttpRequestFactory();
        nhaMay.setConnectTimeout(HAN_CHO);
        nhaMay.setReadTimeout(HAN_CHO);
        return RestClient.builder().baseUrl(goc).requestFactory(nhaMay).build();
    }

    static String chuoi(JsonNode nut, String truong) {
        JsonNode giaTri = nut == null ? null : nut.get(truong);
        return giaTri == null || giaTri.isNull() ? null : giaTri.asText();
    }
}
