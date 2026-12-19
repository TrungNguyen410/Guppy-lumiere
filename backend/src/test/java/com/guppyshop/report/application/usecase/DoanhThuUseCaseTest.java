package com.guppyshop.report.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.guppyshop.report.application.dto.BaoCaoDtos.BieuDoDoanhThuDto;
import com.guppyshop.report.application.dto.BaoCaoDtos.DiemDoanhThuDto;
import com.guppyshop.report.domain.model.DonViThoiGian;
import com.guppyshop.report.domain.model.SoLieuThongKe.DoanhThuMoc;
import com.guppyshop.report.domain.repository.ThongKeRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DoanhThuUseCaseTest {

    private static final ZoneId VN = ZoneId.of("Asia/Ho_Chi_Minh");
    /** Thứ Sáu 18/12/2026. */
    private static final LocalDate HOM_NAY = LocalDate.of(2026, 12, 18);

    private ThongKeRepository repository;
    private DoanhThuUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = mock(ThongKeRepository.class);
        useCase = new DoanhThuUseCase(repository, Clock.fixed(HOM_NAY.atTime(12, 0).atZone(VN).toInstant(), VN));
        when(repository.doanhThuTheo(any(), any(), any())).thenReturn(List.of());
    }

    private static DoanhThuMoc moc(LocalDate ngay, String tien, long soDon) {
        return new DoanhThuMoc(ngay, new BigDecimal(tien), soDon);
    }

    @Test
    void theoNgayThangDangChayDungOHomNay() {
        when(repository.doanhThuTheo(DonViThoiGian.NGAY, LocalDate.of(2026, 12, 1), HOM_NAY))
                .thenReturn(List.of(moc(LocalDate.of(2026, 12, 2), "300000", 2), moc(HOM_NAY, "100000", 1)));

        BieuDoDoanhThuDto ketQua = useCase.theoNgay(YearMonth.of(2026, 12));

        assertThat(ketQua.diem()).hasSize(18);
        assertThat(ketQua.tieuDe()).isEqualTo("Tháng 12/2026");
        assertThat(ketQua.diem().get(0).doanhThu()).isEqualByComparingTo("0");
        assertThat(ketQua.diem().get(1).doanhThu()).isEqualByComparingTo("300000");
        assertThat(ketQua.diem().get(17).moTa()).isEqualTo("Thứ Sáu, 18/12/2026");
        assertThat(ketQua.diem().get(17).doanhThu()).isEqualByComparingTo("100000");
        assertThat(ketQua.tongDoanhThu()).isEqualByComparingTo("400000");
        assertThat(ketQua.tongSoDon()).isEqualTo(3);
    }

    @Test
    void thangDaQuaDuMoiNgay() {
        BieuDoDoanhThuDto ketQua = useCase.theoNgay(YearMonth.of(2026, 11));

        assertThat(ketQua.diem()).hasSize(30).allSatisfy(d -> assertThat(d.doanhThu()).isNotNull());
    }

    @Test
    void thangDangChaySoVoiCungSoNgayThangTruoc() {
        when(repository.doanhThuTheo(DonViThoiGian.NGAY, LocalDate.of(2026, 12, 1), HOM_NAY))
                .thenReturn(List.of(moc(HOM_NAY, "300000", 1)));
        when(repository.doanhThuTheo(DonViThoiGian.THANG, LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 18)))
                .thenReturn(List.of(moc(LocalDate.of(2026, 11, 1), "200000", 1)));

        BieuDoDoanhThuDto ketQua = useCase.theoNgay(YearMonth.of(2026, 12));

        assertThat(ketQua.tongKyTruoc()).isEqualByComparingTo("200000");
        assertThat(ketQua.tangTruongPhanTram()).isEqualByComparingTo("50.0");
    }

    @Test
    void thangTuongLaiKhongDocCsdl() {
        BieuDoDoanhThuDto ketQua = useCase.theoNgay(YearMonth.of(2027, 2));

        assertThat(ketQua.diem()).isEmpty();
        assertThat(ketQua.tangTruongPhanTram()).isNull();
        verify(repository, never()).doanhThuTheo(any(), any(), any());
    }

    @Test
    void theoThangDuMuoiHaiThangNhanT1DenT12() {
        when(repository.doanhThuTheo(DonViThoiGian.THANG, LocalDate.of(2026, 1, 1), HOM_NAY))
                .thenReturn(List.of(moc(LocalDate.of(2026, 3, 1), "1000000", 4)));

        BieuDoDoanhThuDto ketQua = useCase.theoThang(2026);

        assertThat(ketQua.diem()).extracting(DiemDoanhThuDto::nhan).containsExactly("T1", "T2", "T3", "T4", "T5", "T6",
                "T7", "T8", "T9", "T10", "T11", "T12");
        assertThat(ketQua.diem().get(2).doanhThu()).isEqualByComparingTo("1000000");
        assertThat(ketQua.diem().get(11).doanhThu()).isEqualByComparingTo("0");
        verify(repository).doanhThuTheo(DonViThoiGian.NAM, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 18));
    }

    @Test
    void theoNamItNhatNamNamGanNhat() {
        when(repository.namCoDoanhThuDauTien()).thenReturn(Optional.of(2026));

        BieuDoDoanhThuDto ketQua = useCase.theoNam();

        assertThat(ketQua.diem()).extracting(DiemDoanhThuDto::nhan).containsExactly("2022", "2023", "2024", "2025", "2026");
        assertThat(ketQua.tangTruongPhanTram()).isNull();
    }

    @Test
    void theoNamToiDaMuoiNam() {
        when(repository.namCoDoanhThuDauTien()).thenReturn(Optional.of(2001));

        assertThat(useCase.theoNam().diem()).hasSize(DoanhThuUseCase.SO_NAM_TOI_DA).first()
                .extracting(DiemDoanhThuDto::nhan).isEqualTo("2017");
        verify(repository).doanhThuTheo(eq(DonViThoiGian.NAM), eq(LocalDate.of(2017, 1, 1)), eq(HOM_NAY));
    }
}
