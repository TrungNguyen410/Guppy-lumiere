package com.guppyshop.identity;

import static org.assertj.core.api.Assertions.assertThat;

import com.guppyshop.ordering.domain.event.DonHangDaTaoEvent;
import com.guppyshop.ordering.domain.event.DonHangDaTaoEvent.NoiGiao;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Sự kiện đơn đã tạo đi qua Spring tới listener của identity và ghi vào bảng dia_chi thật.
 * Chạy trong transaction rồi rollback nên CSDL dev giữ nguyên; lệnh chạy xem README.
 */
@Tag("tich-hop")
@SpringBootTest
class GhiNhoDiaChiIntegrationTest {

    private static final String EMAIL_KHACH = "quocbao@example.com";

    @Autowired
    private ApplicationEventPublisher publisher;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private TransactionTemplate transaction;

    private void phatDonDaTao(Long khachHangId, String maDon, NoiGiao noiGiao) {
        publisher.publishEvent(new DonHangDaTaoEvent(null, maDon, List.of(), khachHangId, noiGiao));
        entityManager.flush();
    }

    @Test
    void lanMuaDauLaMacDinhGiaoNguoiKhacThemDiaChiMoi() {
        transaction.executeWithoutResult(trangThai -> {
            Long khach = jdbc.queryForObject("SELECT id FROM nguoi_dung WHERE email = ?", Long.class, EMAIL_KHACH);
            jdbc.update("DELETE FROM dia_chi WHERE khach_hang_id = ?", khach);

            phatDonDaTao(khach, "GP99000101", new NoiGiao("Bảo", "0912345678", "12 Lê Lợi", "Phường Sài Gòn", "TP. Hồ Chí Minh"));
            phatDonDaTao(khach, "GP99000102", new NoiGiao("Mẹ Bảo", "0987654321", "9 Kim Mã", "Phường Giảng Võ", "Hà Nội"));
            phatDonDaTao(khach, "GP99000103", new NoiGiao("Bảo", "0912345678", "12 lê lợi", "Phường Sài Gòn", "TP. Hồ Chí Minh"));

            List<Map<String, Object>> so = jdbc.queryForList(
                    "SELECT dia_chi, phuong_xa, thanh_pho, mac_dinh FROM dia_chi WHERE khach_hang_id = ? ORDER BY id", khach);
            assertThat(so).hasSize(2);
            assertThat(so.get(0)).containsEntry("phuong_xa", "Phường Sài Gòn").containsEntry("mac_dinh", true);
            assertThat(so.get(1)).containsEntry("phuong_xa", "Phường Giảng Võ").containsEntry("mac_dinh", false);
            trangThai.setRollbackOnly();
        });
    }
}
