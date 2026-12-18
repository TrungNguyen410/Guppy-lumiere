package com.guppyshop.report.domain.repository;

import com.guppyshop.report.domain.model.DonViThoiGian;
import com.guppyshop.report.domain.model.SoLieuThongKe.DemTrangThai;
import com.guppyshop.report.domain.model.SoLieuThongKe.DoanhThuMoc;
import com.guppyshop.report.domain.model.SoLieuThongKe.DoanhThuNgay;
import com.guppyshop.report.domain.model.SoLieuThongKe.DonGanDay;
import com.guppyshop.report.domain.model.SoLieuThongKe.DongBanChay;
import com.guppyshop.report.domain.model.SoLieuThongKe.KhachThanThiet;
import com.guppyshop.report.domain.model.SoLieuThongKe.TonKhoTong;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/** Chỉ đọc. Module report không có entity riêng, số liệu tổng hợp từ bảng của các module khác. */
public interface ThongKeRepository {

    /** Doanh thu tính theo ngày đơn hoàn tất lần đầu; ngày không có đơn sẽ không có trong kết quả. */
    List<DoanhThuNgay> doanhThuTheoNgay(LocalDate tuNgay, LocalDate denNgay);

    /** Doanh thu gộp theo ngày, tháng hoặc năm trong khoảng [tuNgay, denNgay]; cùng cách tính với doanhThuTheoNgay. */
    List<DoanhThuMoc> doanhThuTheo(DonViThoiGian donVi, LocalDate tuNgay, LocalDate denNgay);

    /** Năm đầu tiên có đơn hoàn tất; rỗng khi cửa hàng chưa có doanh thu. */
    Optional<Integer> namCoDoanhThuDauTien();

    /**
     * Khách hàng đang hoạt động chi tiêu nhiều nhất trên các đơn đã giao xong (hoàn tất hoặc bảo hành), đã trừ tiền hoàn.
     *
     * @param tuLuc chỉ tính đơn hoàn tất từ lúc này; null là toàn bộ lịch sử
     */
    List<KhachThanThiet> khachThanThiet(LocalDateTime tuLuc, int gioiHan);

    List<DemTrangThai> demDonTheoTrangThai();

    TonKhoTong tonKho();

    long haoHutTrongKhoang(LocalDate tuNgay, LocalDate denNgay);

    List<DongBanChay> dongBanChay(int gioiHan);

    List<DonGanDay> donGanDay(int gioiHan);
}
