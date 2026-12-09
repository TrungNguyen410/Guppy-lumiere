package com.guppyshop.payment.infrastructure.persistence;

import com.guppyshop.payment.domain.repository.DonHangCanThuReader;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** Đọc bảng don_hang bằng SQL để payment không phụ thuộc vào entity của module ordering. */
@Repository
class DonHangCanThuReaderJdbc implements DonHangCanThuReader {

    private final NamedParameterJdbcTemplate jdbc;

    DonHangCanThuReaderJdbc(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<DonHangCanThu> timTheoMaDon(String maDon) {
        return jdbc.query("SELECT id, ma_don, trang_thai FROM don_hang WHERE ma_don = :maDon",
                Map.of("maDon", maDon),
                (hang, i) -> new DonHangCanThu(hang.getLong("id"), hang.getString("ma_don"),
                        "DA_HUY".equals(hang.getString("trang_thai"))))
                .stream().findFirst();
    }
}
