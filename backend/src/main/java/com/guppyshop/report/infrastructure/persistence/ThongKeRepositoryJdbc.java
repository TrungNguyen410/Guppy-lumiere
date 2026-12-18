package com.guppyshop.report.infrastructure.persistence;

import com.guppyshop.report.domain.model.DonViThoiGian;
import com.guppyshop.report.domain.model.SoLieuThongKe.DemTrangThai;
import com.guppyshop.report.domain.model.SoLieuThongKe.DoanhThuMoc;
import com.guppyshop.report.domain.model.SoLieuThongKe.DoanhThuNgay;
import com.guppyshop.report.domain.model.SoLieuThongKe.DonGanDay;
import com.guppyshop.report.domain.model.SoLieuThongKe.DongBanChay;
import com.guppyshop.report.domain.model.SoLieuThongKe.KhachThanThiet;
import com.guppyshop.report.domain.model.SoLieuThongKe.TonKhoTong;
import com.guppyshop.report.domain.repository.ThongKeRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/** Truy vấn tổng hợp viết bằng SQL để CSDL tự tính, không phải nạp toàn bộ đơn vào bộ nhớ. */
@Repository
class ThongKeRepositoryJdbc implements ThongKeRepository {

    private final NamedParameterJdbcTemplate jdbc;

    ThongKeRepositoryJdbc(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<DoanhThuNgay> doanhThuTheoNgay(LocalDate tuNgay, LocalDate denNgay) {
        return jdbc.query("""
                SELECT DATE(d.hoan_tat_luc) AS ngay, SUM(d.tong_tien - COALESCE(t.so_tien_hoan, 0)) AS doanh_thu
                FROM don_hang d
                LEFT JOIN thanh_toan t ON t.don_hang_id = d.id
                WHERE d.hoan_tat_luc >= :tu AND d.hoan_tat_luc < :den AND d.trang_thai <> 'DA_HUY'
                GROUP BY DATE(d.hoan_tat_luc)
                """, Map.of("tu", tuNgay.atStartOfDay(), "den", denNgay.plusDays(1).atStartOfDay()),
                (hang, i) -> new DoanhThuNgay(hang.getDate("ngay").toLocalDate(), hang.getBigDecimal("doanh_thu")));
    }

    @Override
    public List<DoanhThuMoc> doanhThuTheo(DonViThoiGian donVi, LocalDate tuNgay, LocalDate denNgay) {
        String moc = switch (donVi) {
            case NGAY -> "DATE(d.hoan_tat_luc)";
            case THANG -> "MAKEDATE(YEAR(d.hoan_tat_luc), 1) + INTERVAL (MONTH(d.hoan_tat_luc) - 1) MONTH";
            case NAM -> "MAKEDATE(YEAR(d.hoan_tat_luc), 1)";
        };
        return jdbc.query("""
                SELECT %s AS moc, SUM(d.tong_tien - COALESCE(t.so_tien_hoan, 0)) AS doanh_thu, COUNT(*) AS so_don
                FROM don_hang d
                LEFT JOIN thanh_toan t ON t.don_hang_id = d.id
                WHERE d.hoan_tat_luc >= :tu AND d.hoan_tat_luc < :den AND d.trang_thai <> 'DA_HUY'
                GROUP BY moc
                ORDER BY moc
                """.formatted(moc), Map.of("tu", tuNgay.atStartOfDay(), "den", denNgay.plusDays(1).atStartOfDay()),
                (hang, i) -> new DoanhThuMoc(hang.getDate("moc").toLocalDate(), hang.getBigDecimal("doanh_thu"), hang.getLong("so_don")));
    }

    @Override
    public Optional<Integer> namCoDoanhThuDauTien() {
        return Optional.ofNullable(jdbc.queryForObject(
                "SELECT MIN(YEAR(hoan_tat_luc)) FROM don_hang WHERE hoan_tat_luc IS NOT NULL AND trang_thai <> 'DA_HUY'",
                Map.of(), Integer.class));
    }

    @Override
    public List<KhachThanThiet> khachThanThiet(LocalDateTime tuLuc, int gioiHan) {
        Map<String, Object> thamSo = new HashMap<>();
        thamSo.put("gioiHan", gioiHan);
        String dieuKienThoiGian = "";
        if (tuLuc != null) {
            dieuKienThoiGian = "AND d.hoan_tat_luc >= :tu";
            thamSo.put("tu", tuLuc);
        }
        // Voucher còn dùng được: đang bật, chưa dùng hết lượt, chưa hết hạn
        return jdbc.query("""
                SELECT n.id, n.ho_ten, n.email, n.so_dien_thoai,
                       COUNT(*) AS so_don,
                       SUM(d.tong_tien - COALESCE(t.so_tien_hoan, 0)) AS chi_tieu,
                       MAX(d.created_at) AS lan_cuoi,
                       (SELECT COUNT(*) FROM ma_giam_gia m
                        WHERE m.khach_hang_id = n.id AND m.kich_hoat = TRUE
                          AND m.so_luot_da_dung < m.so_luot_toi_da AND m.ngay_het_han > NOW()) AS so_voucher
                FROM don_hang d
                JOIN nguoi_dung n ON n.id = d.khach_hang_id
                LEFT JOIN thanh_toan t ON t.don_hang_id = d.id
                WHERE n.loai_nguoi_dung = 'KHACH_HANG' AND n.kich_hoat = TRUE
                  AND d.trang_thai IN ('HOAN_TAT', 'BAO_HANH') %s
                GROUP BY n.id, n.ho_ten, n.email, n.so_dien_thoai
                ORDER BY chi_tieu DESC, so_don DESC, lan_cuoi DESC
                LIMIT :gioiHan
                """.formatted(dieuKienThoiGian), thamSo, (hang, i) -> new KhachThanThiet(hang.getLong("id"),
                hang.getString("ho_ten"), hang.getString("email"), hang.getString("so_dien_thoai"), hang.getLong("so_don"),
                hang.getBigDecimal("chi_tieu"), hang.getTimestamp("lan_cuoi").toLocalDateTime(), hang.getLong("so_voucher")));
    }

    @Override
    public List<DemTrangThai> demDonTheoTrangThai() {
        return jdbc.query("SELECT trang_thai, COUNT(*) AS so_don FROM don_hang GROUP BY trang_thai",
                (hang, i) -> new DemTrangThai(hang.getString("trang_thai"), hang.getLong("so_don")));
    }

    @Override
    public TonKhoTong tonKho() {
        return jdbc.queryForObject("SELECT COUNT(*) AS so_lo, COALESCE(SUM(so_duc + so_cai + so_ca_bot), 0) AS tong_ca FROM lo_ca",
                Map.of(), (hang, i) -> new TonKhoTong(hang.getLong("so_lo"), hang.getLong("tong_ca")));
    }

    @Override
    public long haoHutTrongKhoang(LocalDate tuNgay, LocalDate denNgay) {
        Long tong = jdbc.queryForObject("""
                SELECT COALESCE(-SUM(delta_duc + delta_cai + delta_bot), 0)
                FROM bien_dong_kho
                WHERE loai = 'HAO_HUT' AND created_at >= :tu AND created_at < :den
                """, Map.of("tu", tuNgay.atStartOfDay(), "den", denNgay.plusDays(1).atStartOfDay()), Long.class);
        return tong == null ? 0 : tong;
    }

    @Override
    public List<DongBanChay> dongBanChay(int gioiHan) {
        return jdbc.query("""
                SELECT d.ten, SUM(s.da_ban) AS da_ban
                FROM dong_ca d
                JOIN ca_guppy c ON c.dong_ca_id = d.id
                JOIN san_pham s ON s.id = c.san_pham_id
                GROUP BY d.id, d.ten
                ORDER BY da_ban DESC, d.id
                LIMIT :gioiHan
                """, Map.of("gioiHan", gioiHan), (hang, i) -> new DongBanChay(hang.getString("ten"), hang.getLong("da_ban")));
    }

    @Override
    public List<DonGanDay> donGanDay(int gioiHan) {
        return jdbc.query("""
                SELECT ma_don, ho_ten_nhan, thanh_pho_nhan, tong_tien, trang_thai, created_at
                FROM don_hang
                ORDER BY created_at DESC, id DESC
                LIMIT :gioiHan
                """, Map.of("gioiHan", gioiHan), (hang, i) -> new DonGanDay(hang.getString("ma_don"), hang.getString("ho_ten_nhan"),
                hang.getString("thanh_pho_nhan"), hang.getBigDecimal("tong_tien"), hang.getString("trang_thai"),
                hang.getTimestamp("created_at").toLocalDateTime()));
    }
}
