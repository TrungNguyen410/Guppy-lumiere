package com.guppyshop.report.application.usecase;

import com.guppyshop.report.application.dto.BaoCaoDtos.BieuDoDoanhThuDto;
import com.guppyshop.report.application.dto.BaoCaoDtos.DiemDoanhThuDto;
import com.guppyshop.report.domain.model.DonViThoiGian;
import com.guppyshop.report.domain.model.SoLieuThongKe.DoanhThuMoc;
import com.guppyshop.report.domain.repository.ThongKeRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ba biểu đồ doanh thu: từng ngày của một tháng, từng tháng của một năm, từng năm.
 * Doanh thu tính như trang Tổng quan: theo ngày đơn hoàn tất lần đầu, bỏ đơn hủy, trừ tiền đã hoàn.
 */
@Service
@Transactional(readOnly = true)
public class DoanhThuUseCase {

    /** Biểu đồ theo năm hiện ít nhất chừng này năm để có cái so, nhiều nhất 10 năm. */
    static final int SO_NAM_TOI_THIEU = 5;
    static final int SO_NAM_TOI_DA = 10;

    private static final BigDecimal MOT_TRAM = BigDecimal.valueOf(100);
    private static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ThongKeRepository thongKeRepository;
    private final Clock dongHo;

    @Autowired
    public DoanhThuUseCase(ThongKeRepository thongKeRepository) {
        this(thongKeRepository, Clock.systemDefaultZone());
    }

    DoanhThuUseCase(ThongKeRepository thongKeRepository, Clock dongHo) {
        this.thongKeRepository = thongKeRepository;
        this.dongHo = dongHo;
    }

    /**
     * Mỗi ngày một ô, chỉ tới hôm nay: tháng đang chạy dừng ở ngày hiện tại, tháng đã qua đủ mọi ngày,
     * tháng chưa tới không có ngày nào. thang null là tháng này.
     */
    public BieuDoDoanhThuDto theoNgay(YearMonth thangChon) {
        YearMonth thang = thangChon == null ? YearMonth.now(dongHo) : thangChon;
        LocalDate dau = thang.atDay(1);
        LocalDate cuoi = min(thang.atEndOfMonth(), LocalDate.now(dongHo));
        List<DiemDoanhThuDto> diem = taoDiem(DonViThoiGian.NGAY, dau, cuoi,
                ngay -> String.valueOf(ngay.getDayOfMonth()),
                ngay -> tenThu(ngay.getDayOfWeek()) + ", " + ngay.format(NGAY));
        return ketQua(DonViThoiGian.NGAY, "Tháng " + thang.getMonthValue() + "/" + thang.getYear(), diem, dau, cuoi);
    }

    /** Mỗi tháng một cột; tháng chưa tới có doanh thu null. namChon null là năm nay. */
    public BieuDoDoanhThuDto theoThang(Integer namChon) {
        int nam = namChon == null ? LocalDate.now(dongHo).getYear() : namChon;
        LocalDate dau = Year.of(nam).atDay(1);
        LocalDate cuoi = dau.withMonth(12).withDayOfMonth(31);
        List<DiemDoanhThuDto> diem = taoDiem(DonViThoiGian.THANG, dau, cuoi,
                moc -> "T" + moc.getMonthValue(),
                moc -> "Tháng " + moc.getMonthValue() + "/" + moc.getYear());
        return ketQua(DonViThoiGian.THANG, "Năm " + nam, diem, dau, cuoi);
    }

    /** Từ năm có doanh thu đầu tiên tới năm nay, tối thiểu 5 năm, tối đa 10 năm gần nhất. */
    public BieuDoDoanhThuDto theoNam() {
        int namNay = LocalDate.now(dongHo).getYear();
        int namDau = thongKeRepository.namCoDoanhThuDauTien().orElse(namNay);
        namDau = Math.max(Math.min(namDau, namNay - SO_NAM_TOI_THIEU + 1), namNay - SO_NAM_TOI_DA + 1);
        LocalDate dau = Year.of(namDau).atDay(1);
        LocalDate cuoi = Year.of(namNay).atDay(1).withMonth(12).withDayOfMonth(31);
        List<DiemDoanhThuDto> diem = taoDiem(DonViThoiGian.NAM, dau, cuoi,
                moc -> String.valueOf(moc.getYear()), moc -> "Năm " + moc.getYear());
        BigDecimal tong = tong(diem);
        return new BieuDoDoanhThuDto(DonViThoiGian.NAM, namDau + " – " + namNay, diem, tong,
                diem.stream().mapToLong(DiemDoanhThuDto::soDon).sum(), null, null);
    }

    private List<DiemDoanhThuDto> taoDiem(DonViThoiGian donVi, LocalDate dau, LocalDate cuoi,
                                          Function<LocalDate, String> nhan, Function<LocalDate, String> moTa) {
        LocalDate homNay = LocalDate.now(dongHo);
        Map<LocalDate, DoanhThuMoc> theoMoc = homNay.isBefore(dau) ? Map.of()
                : thongKeRepository.doanhThuTheo(donVi, dau, min(cuoi, homNay)).stream()
                .collect(Collectors.toMap(DoanhThuMoc::moc, Function.identity()));
        List<DiemDoanhThuDto> diem = new ArrayList<>();
        for (LocalDate moc = dau; !moc.isAfter(cuoi); moc = donVi.mocKe(moc)) {
            DoanhThuMoc soLieu = theoMoc.get(moc);
            BigDecimal doanhThu = moc.isAfter(homNay) ? null : soLieu == null ? BigDecimal.ZERO : soLieu.doanhThu();
            diem.add(new DiemDoanhThuDto(nhan.apply(moc), moTa.apply(moc), moc, doanhThu, soLieu == null ? 0 : soLieu.soDon()));
        }
        return diem;
    }

    /**
     * So với cùng kỳ trước có cùng độ dài: tháng đang chạy tới ngày 18 thì so với 18 ngày đầu tháng trước,
     * năm đang chạy tới 18/12 thì so với 1/1–18/12 năm trước. Kỳ đã qua trọn vẹn thì so trọn kỳ.
     */
    private BieuDoDoanhThuDto ketQua(DonViThoiGian donVi, String tieuDe, List<DiemDoanhThuDto> diem, LocalDate dau, LocalDate cuoi) {
        LocalDate homNay = LocalDate.now(dongHo);
        BigDecimal tong = tong(diem);
        long soDon = diem.stream().mapToLong(DiemDoanhThuDto::soDon).sum();
        if (homNay.isBefore(dau)) {
            return new BieuDoDoanhThuDto(donVi, tieuDe, diem, tong, soDon, null, null);
        }
        LocalDate den = min(cuoi, homNay);
        LocalDate dauTruoc = donVi == DonViThoiGian.NGAY ? dau.minusMonths(1) : dau.minusYears(1);
        LocalDate denTruoc = donVi == DonViThoiGian.NGAY ? den.minusMonths(1) : den.minusYears(1);
        BigDecimal kyTruoc = thongKeRepository.doanhThuTheo(donVi == DonViThoiGian.NGAY ? DonViThoiGian.THANG : DonViThoiGian.NAM,
                        dauTruoc, denTruoc).stream()
                .map(DoanhThuMoc::doanhThu).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new BieuDoDoanhThuDto(donVi, tieuDe, diem, tong, soDon, kyTruoc, tangTruong(tong, kyTruoc));
    }

    private static BigDecimal tong(List<DiemDoanhThuDto> diem) {
        return diem.stream().map(DiemDoanhThuDto::doanhThu).filter(d -> d != null).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private static BigDecimal tangTruong(BigDecimal nay, BigDecimal truoc) {
        if (truoc.signum() == 0) {
            return null;
        }
        return nay.subtract(truoc).multiply(MOT_TRAM).divide(truoc, 1, RoundingMode.HALF_UP);
    }

    private static LocalDate min(LocalDate a, LocalDate b) {
        return a.isBefore(b) ? a : b;
    }

    private static String tenThu(DayOfWeek thu) {
        return switch (thu) {
            case MONDAY -> "Thứ Hai";
            case TUESDAY -> "Thứ Ba";
            case WEDNESDAY -> "Thứ Tư";
            case THURSDAY -> "Thứ Năm";
            case FRIDAY -> "Thứ Sáu";
            case SATURDAY -> "Thứ Bảy";
            case SUNDAY -> "Chủ nhật";
        };
    }
}
