package com.guppyshop.common.domain;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.guppyshop.common.exception.BusinessException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Phường, xã của 3 thành phố giao cá theo địa giới mới từ 01/07/2025: chính quyền hai cấp, không còn quận, huyện.
 * Nguồn: Nghị quyết 1656 (Hà Nội), 1659 (Đà Nẵng), 1685 (TP. Hồ Chí Minh) /NQ-UBTVQH15 ngày 16/6/2025.
 * Bỏ đặc khu Côn Đảo và Hoàng Sa vì không giao hỏa tốc cá sống ra đảo được.
 */
public final class DiaGioiHanhChinh {

    private static final String TEP = "/dia-gioi/phuong-xa-2025.json";

    /** Đọc một lần khi lớp được dùng lần đầu; thứ tự thành phố giữ như trong tệp. */
    private static final Map<String, List<String>> PHUONG_XA = docTep();

    private DiaGioiHanhChinh() {
    }

    public static Map<String, List<String>> tatCa() {
        return PHUONG_XA;
    }

    public static boolean thuoc(String thanhPho, String phuongXa) {
        return phuongXa != null && PHUONG_XA.getOrDefault(thanhPho, List.of()).contains(phuongXa);
    }

    /** Địa chỉ mới luôn phải có phường/xã thuộc đúng thành phố đã chọn. */
    public static void kiemTra(String thanhPho, String phuongXa) {
        if (phuongXa == null || phuongXa.isBlank()) {
            throw new BusinessException("Vui lòng chọn phường/xã");
        }
        if (!thuoc(thanhPho, phuongXa)) {
            throw new BusinessException(phuongXa + " không thuộc " + thanhPho + " theo địa giới mới");
        }
    }

    private static Map<String, List<String>> docTep() {
        try (InputStream vao = DiaGioiHanhChinh.class.getResourceAsStream(TEP)) {
            if (vao == null) {
                throw new IllegalStateException("Thiếu tệp danh mục phường/xã " + TEP);
            }
            Map<String, List<String>> doc = new ObjectMapper().readValue(vao, new TypeReference<LinkedHashMap<String, List<String>>>() {
            });
            Map<String, List<String>> ketQua = new LinkedHashMap<>();
            doc.forEach((thanhPho, ds) -> ketQua.put(thanhPho, List.copyOf(ds)));
            return Collections.unmodifiableMap(ketQua);
        } catch (IOException loi) {
            throw new UncheckedIOException("Không đọc được " + TEP, loi);
        }
    }
}
