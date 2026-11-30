package com.guppyshop.ordering.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.guppyshop.common.exception.BusinessException;
import com.guppyshop.ordering.application.dto.DonHangDtos.ChuyenTrangThaiCommand;
import com.guppyshop.ordering.application.mapper.DonHangMapper;
import com.guppyshop.ordering.domain.model.BoLocDonHang;
import com.guppyshop.ordering.domain.model.TrangThaiDon;
import com.guppyshop.ordering.domain.repository.DonHangRepository;
import com.guppyshop.payment.application.usecase.ThanhToanUseCase;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

class QuanLyDonHangUseCaseTest {

    private final DonHangRepository repository = mock(DonHangRepository.class);
    private final QuanLyDonHangUseCase useCase = new QuanLyDonHangUseCase(repository, mock(ThanhToanUseCase.class),
            mock(DonHangMapper.class), mock(ApplicationEventPublisher.class));

    @Test
    void nhanVienHuyDonPhaiCoLyDo() {
        assertThatThrownBy(() -> useCase.nhanVienChuyenTrangThai(1L, new ChuyenTrangThaiCommand(TrangThaiDon.DA_HUY, "  ")))
                .isInstanceOf(BusinessException.class).hasMessageContaining("lý do");
        // Từ chối trước khi khóa đơn nên không đụng tới CSDL
        verify(repository, never()).khoaTheoId(any());
    }

    @Test
    void boLocTuChoiKhoangNgayNguocVaChuanHoaChuoiRong() {
        assertThatThrownBy(() -> new BoLocDonHang(null, null, null, null, null, LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 19)))
                .isInstanceOf(BusinessException.class);

        BoLocDonHang boLoc = new BoLocDonHang(null, "  ", null, null, " Hà Nội ", LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 20));
        assertThat(boLoc.tuKhoa()).isNull();
        assertThat(boLoc.thanhPho()).isEqualTo("Hà Nội");
    }

    @Test
    void oCsvChongChenCongThucVaThoatNgoacKep() {
        assertThat(XuatDonHangCsvUseCase.o("=HYPERLINK(\"x\")")).isEqualTo("\"'=HYPERLINK(\"\"x\"\")\"");
        assertThat(XuatDonHangCsvUseCase.o("+84")).isEqualTo("\"'+84\"");
        assertThat(XuatDonHangCsvUseCase.o("12 Lê Lợi, Q.1")).isEqualTo("\"12 Lê Lợi, Q.1\"");
        assertThat(XuatDonHangCsvUseCase.o(null)).isEqualTo("\"\"");
    }
}
