package com.guppyshop.payment.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.guppyshop.payment.application.dto.GiaoDichDtos.TienVaoCommand;
import com.guppyshop.payment.domain.model.GiaoDichNganHang;
import com.guppyshop.payment.domain.model.KetQuaDoiSoat;
import com.guppyshop.payment.domain.model.PhuongThucThanhToan;
import com.guppyshop.payment.domain.model.ThanhToan;
import com.guppyshop.payment.domain.model.ThanhToanFactory;
import com.guppyshop.payment.domain.model.TrangThaiThanhToan;
import com.guppyshop.payment.domain.repository.DonHangCanThuReader;
import com.guppyshop.payment.domain.repository.DonHangCanThuReader.DonHangCanThu;
import com.guppyshop.payment.domain.repository.GiaoDichNganHangRepository;
import com.guppyshop.payment.domain.repository.ThanhToanRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DoiSoatChuyenKhoanUseCaseTest {

    @Mock
    private GiaoDichNganHangRepository giaoDichRepository;
    @Mock
    private DonHangCanThuReader donHangReader;
    @Mock
    private ThanhToanRepository thanhToanRepository;

    private DoiSoatChuyenKhoanUseCase useCase;
    private ThanhToan thanhToan;

    @BeforeEach
    void setUp() {
        useCase = new DoiSoatChuyenKhoanUseCase(giaoDichRepository, donHangReader, thanhToanRepository);
        thanhToan = ThanhToanFactory.tao(PhuongThucThanhToan.CHUYEN_KHOAN, 7L, new BigDecimal("560000"));
        when(donHangReader.timTheoMaDon("GP24110927")).thenReturn(Optional.of(new DonHangCanThu(7L, "GP24110927", false)));
        when(thanhToanRepository.khoaTheoDonHangId(7L)).thenReturn(Optional.of(thanhToan));
        when(giaoDichRepository.save(any(GiaoDichNganHang.class))).thenAnswer(l -> l.getArgument(0));
    }

    private static TienVaoCommand tienVao(String maGd, String noiDung, String soTien) {
        return new TienVaoCommand("SEPAY", maGd, new BigDecimal(soTien), noiDung, null, "MBBank", "0123", null);
    }

    @Test
    void timMaDonTrongNoiDungNganHangDaBienDoi() {
        assertThat(DoiSoatChuyenKhoanUseCase.timMaDon("MBVCB.3278.gp24110927.CT tu 0123")).contains("GP24110927");
        assertThat(DoiSoatChuyenKhoanUseCase.timMaDon("chuyen tien an trua")).isEmpty();
        assertThat(DoiSoatChuyenKhoanUseCase.timMaDon(null)).isEmpty();
    }

    @Test
    void duTienThiDonDuocGhiNhanDaThanhToan() {
        var ketQua = useCase.xuLyTienVao(tienVao("1", "GP24110927 thanh toan", "560000"));

        assertThat(ketQua).contains(KetQuaDoiSoat.DA_GHI_NHAN);
        assertThat(thanhToan.getTrangThai()).isEqualTo(TrangThaiThanhToan.DA_THANH_TOAN);
        ArgumentCaptor<GiaoDichNganHang> luu = ArgumentCaptor.forClass(GiaoDichNganHang.class);
        verify(giaoDichRepository).save(luu.capture());
        assertThat(luu.getValue().getDonHangId()).isEqualTo(7L);
    }

    @Test
    void giaoDichGuiLaiThiBoQua() {
        when(giaoDichRepository.existsByCongAndMaGiaoDichCong("SEPAY", "1")).thenReturn(true);

        assertThat(useCase.xuLyTienVao(tienVao("1", "GP24110927", "560000"))).isEmpty();
        verify(giaoDichRepository, never()).save(any());
        assertThat(thanhToan.getTrangThai()).isEqualTo(TrangThaiThanhToan.CHUA_THANH_TOAN);
    }

    @Test
    void noiDungKhongCoMaDonVanLuuDeNhanVienXem() {
        var ketQua = useCase.xuLyTienVao(tienVao("2", "ung ho quy", "100000"));

        assertThat(ketQua).contains(KetQuaDoiSoat.KHONG_TIM_THAY_DON);
        ArgumentCaptor<GiaoDichNganHang> luu = ArgumentCaptor.forClass(GiaoDichNganHang.class);
        verify(giaoDichRepository).save(luu.capture());
        assertThat(luu.getValue().getDonHangId()).isNull();
    }

    @Test
    void chuyenThieuThiGiuChoThanhToan() {
        assertThat(useCase.xuLyTienVao(tienVao("3", "GP24110927", "500000"))).contains(KetQuaDoiSoat.THIEU_TIEN);
        assertThat(thanhToan.getTrangThai()).isEqualTo(TrangThaiThanhToan.CHUA_THANH_TOAN);
    }
}
