package com.guppyshop.identity.infrastructure.mangxahoi;

import com.fasterxml.jackson.databind.JsonNode;
import com.guppyshop.common.exception.XacThucThatBaiException;
import java.time.Duration;
import java.util.Optional;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** RestClient có hạn chờ ngắn: Google chậm thì báo lỗi, không giữ luồng xử lý quá lâu. */
final class HttpMangXaHoi {

    private static final Logger log = LoggerFactory.getLogger(HttpMangXaHoi.class);
    private static final Duration HAN_CHO = Duration.ofSeconds(5);

    private HttpMangXaHoi() {
    }

    static RestClient tao(String goc) {
        SimpleClientHttpRequestFactory nhaMay = new SimpleClientHttpRequestFactory();
        nhaMay.setConnectTimeout(HAN_CHO);
        nhaMay.setReadTimeout(HAN_CHO);
        return RestClient.builder().baseUrl(goc).requestFactory(nhaMay).build();
    }

    /**
     * Gọi API của nhà cung cấp bằng access token của khách.
     * 4xx (mã sai, hết hạn, không đủ quyền) thì coi như không đọc được; mất kết nối hay 5xx thì báo khách thử lại.
     * Không ghi thông báo lỗi gốc vì có thể chứa URL kèm access token.
     */
    static Optional<JsonNode> goi(String tenNhaCungCap, Supplier<JsonNode> yeuCau) {
        try {
            return Optional.ofNullable(yeuCau.get());
        } catch (HttpClientErrorException ex) {
            log.warn("{} từ chối mã truy cập (HTTP {})", tenNhaCungCap, ex.getStatusCode().value());
            return Optional.empty();
        } catch (RestClientException ex) {
            log.warn("Không kết nối được {} ({})", tenNhaCungCap, ex.getClass().getSimpleName());
            throw new XacThucThatBaiException("Không kết nối được " + tenNhaCungCap + ", vui lòng thử lại");
        }
    }

    static String chuoi(JsonNode nut, String truong) {
        JsonNode giaTri = nut == null ? null : nut.get(truong);
        return giaTri == null || giaTri.isNull() || giaTri.asText().isBlank() ? null : giaTri.asText();
    }
}
