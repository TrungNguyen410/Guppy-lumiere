package com.guppyshop.identity.infrastructure.persistence;

import com.guppyshop.identity.domain.model.ThongKeMuaHang;
import com.guppyshop.identity.domain.repository.LichSuMuaHangReader;
import java.sql.Timestamp;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** Đọc bảng don_hang, thanh_toan bằng SQL để identity không phụ thuộc vào entity của ordering, payment. */
@Repository
class LichSuMuaHangReaderJdbc implements LichSuMuaHangReader {

    private final NamedParameterJdbcTemplate jdbc;

    LichSuMuaHangReaderJdbc(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Map<Long, ThongKeMuaHang> thongKe(Collection<Long> khachHangIds) {
        Map<Long, ThongKeMuaHang> ketQua = new HashMap<>();
        if (khachHangIds.isEmpty()) {
            return ketQua;
        }
        jdbc.query("""
                SELECT d.khach_hang_id,
                       COUNT(*) AS so_don,
                       SUM(d.trang_thai IN ('HOAN_TAT', 'BAO_HANH')) AS so_hoan_tat,
                       SUM(d.trang_thai = 'DA_HUY') AS so_huy,
                       COALESCE(SUM(CASE WHEN d.trang_thai IN ('HOAN_TAT', 'BAO_HANH')
                                         THEN d.tong_tien - COALESCE(t.so_tien_hoan, 0) END), 0) AS chi_tieu,
                       MAX(d.created_at) AS lan_cuoi
                FROM don_hang d
                LEFT JOIN thanh_toan t ON t.don_hang_id = d.id
                WHERE d.khach_hang_id IN (:ids)
                GROUP BY d.khach_hang_id
                """, Map.of("ids", khachHangIds), hang -> {
            Timestamp lanCuoi = hang.getTimestamp("lan_cuoi");
            ketQua.put(hang.getLong("khach_hang_id"), new ThongKeMuaHang(hang.getLong("so_don"), hang.getLong("so_hoan_tat"),
                    hang.getLong("so_huy"), hang.getBigDecimal("chi_tieu"), lanCuoi == null ? null : lanCuoi.toLocalDateTime()));
        });
        return ketQua;
    }
}
