package com.guppyshop.promotion;

import static org.assertj.core.api.Assertions.assertThat;

import com.guppyshop.cart.application.dto.GioHangDtos.ChuGioHang;
import com.guppyshop.common.exception.BusinessException;
import com.guppyshop.ordering.application.dto.DonHangDtos.DatHangCommand;
import com.guppyshop.ordering.application.usecase.DatHangUseCase;
import com.guppyshop.payment.domain.model.PhuongThucThanhToan;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Hai khách cùng bấm "Đặt hàng" với một mã giảm giá chỉ còn 1 lượt, chạy với MySQL thật như test tích hợp khác.
 * Đặt hàng khóa dòng mã bằng SELECT ... FOR UPDATE: đơn sau phải chờ đơn trước commit rồi mới đọc số lượt,
 * nên chỉ một đơn được giảm, đơn kia bị từ chối và rollback toàn bộ (không tạo đơn, không trừ kho, giỏ còn nguyên).
 * Test tự dọn dữ liệu đã commit nên chạy được trên CSDL dev.
 */
@Tag("tich-hop")
@SpringBootTest
class MaGiamGiaDongThoiIntegrationTest {

    private static final String MA = "TESTMOTLUOT";
    private static final String SAN_PHAM = "cam-vi-sinh-len-mau-50g";
    private static final List<String> PHIEN = List.of("test-voucher-khach-a", "test-voucher-khach-b");
    private static final String HET_LUOT = "Mã giảm giá đã hết lượt sử dụng";

    @Autowired
    private DatHangUseCase datHang;
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void haiKhachCungDungMaConMotLuotThiChiMotDonDuocGiam() throws Exception {
        Long sanPham = jdbc.queryForObject("SELECT id FROM san_pham WHERE slug = ?", Long.class, SAN_PHAM);
        int tonBanDau = tonKho(sanPham);
        // Lần chạy trước bị ngắt giữa chừng thì còn sót mã và giỏ test: dọn trước để không trùng khóa
        donDuLieuTest(sanPham, null);
        ExecutorService pool = Executors.newFixedThreadPool(PHIEN.size());
        try {
            jdbc.update("""
                    INSERT INTO ma_giam_gia (ma, phan_tram, ngay_bat_dau, ngay_het_han, so_luot_toi_da, so_luot_da_dung, kich_hoat)
                    VALUES (?, 10, NOW() - INTERVAL 1 DAY, NOW() + INTERVAL 1 DAY, 1, 0, TRUE)
                    """, MA);
            for (String phien : PHIEN) {
                jdbc.update("INSERT INTO gio_hang (session_id) VALUES (?)", phien);
                jdbc.update("""
                        INSERT INTO chi_tiet_gio_hang (gio_hang_id, san_pham_id, so_luong)
                        SELECT id, ?, 1 FROM gio_hang WHERE session_id = ?
                        """, sanPham, phien);
            }

            CountDownLatch batDau = new CountDownLatch(1);
            List<Future<String>> cacKetQua = new ArrayList<>();
            for (String phien : PHIEN) {
                cacKetQua.add(pool.submit(() -> {
                    batDau.await();
                    try {
                        datHang.datHang(new DatHangCommand(new ChuGioHang(null, phien), "Khách " + phien, "0912345678",
                                "1 Kim Mã", "Phường Ba Đình", "Hà Nội", null, PhuongThucThanhToan.COD, MA));
                        return "THANH_CONG";
                    } catch (BusinessException ex) {
                        return ex.getMessage();
                    }
                }));
            }
            batDau.countDown();
            List<String> ketQua = new ArrayList<>();
            for (Future<String> f : cacKetQua) {
                ketQua.add(f.get(60, TimeUnit.SECONDS));
            }

            assertThat(ketQua).containsExactlyInAnyOrder("THANH_CONG", HET_LUOT);
            assertThat(jdbc.queryForObject("SELECT so_luot_da_dung FROM ma_giam_gia WHERE ma = ?", Integer.class, MA)).isEqualTo(1);
            assertThat(jdbc.queryForObject("""
                    SELECT COUNT(*) FROM don_hang d JOIN ma_giam_gia m ON m.id = d.ma_giam_gia_id WHERE m.ma = ?
                    """, Integer.class, MA)).isEqualTo(1);
            // Đơn bị từ chối rollback hết: chỉ trừ kho một lần, giỏ của khách đó vẫn còn hàng để đặt lại không dùng mã
            assertThat(tonKho(sanPham)).isEqualTo(tonBanDau - 1);
            assertThat(jdbc.queryForObject("""
                    SELECT COUNT(*) FROM chi_tiet_gio_hang c JOIN gio_hang g ON g.id = c.gio_hang_id
                    WHERE g.session_id IN (?, ?)
                    """, Integer.class, PHIEN.get(0), PHIEN.get(1))).isEqualTo(1);
        } finally {
            pool.shutdownNow();
            pool.awaitTermination(30, TimeUnit.SECONDS);
            donDuLieuTest(sanPham, tonBanDau);
        }
    }

    /** Xóa đơn, biến động kho, giỏ và mã của test theo mã và phiên (không cần id); tonBanDau khác null thì trả lại kho. */
    private void donDuLieuTest(Long sanPham, Integer tonBanDau) {
        String donCuaMa = "SELECT d.id FROM don_hang d JOIN ma_giam_gia m ON m.id = d.ma_giam_gia_id WHERE m.ma = ?";
        jdbc.update("DELETE FROM bien_dong_kho WHERE don_hang_id IN (SELECT id FROM (" + donCuaMa + ") x)", MA);
        jdbc.update("DELETE FROM don_hang WHERE id IN (SELECT id FROM (" + donCuaMa + ") x)", MA);
        if (tonBanDau != null) {
            jdbc.update("UPDATE phu_kien SET ton_kho = ? WHERE san_pham_id = ?", tonBanDau, sanPham);
        }
        jdbc.update("DELETE FROM gio_hang WHERE session_id IN (?, ?)", PHIEN.get(0), PHIEN.get(1));
        jdbc.update("DELETE FROM ma_giam_gia WHERE ma = ?", MA);
    }

    private int tonKho(Long sanPham) {
        return jdbc.queryForObject("SELECT ton_kho FROM phu_kien WHERE san_pham_id = ?", Integer.class, sanPham);
    }
}
