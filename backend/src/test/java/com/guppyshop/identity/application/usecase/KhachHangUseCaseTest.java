package com.guppyshop.identity.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.guppyshop.common.exception.BusinessException;
import com.guppyshop.identity.application.dto.KhachHangDtos.DiaChiGiaoCommand;
import com.guppyshop.identity.application.dto.KhachHangDtos.LuuDiaChiCommand;
import com.guppyshop.identity.application.mapper.NguoiDungMapper;
import com.guppyshop.identity.domain.model.DiaChi;
import com.guppyshop.identity.domain.repository.DiaChiRepository;
import com.guppyshop.identity.domain.repository.LichSuMuaHangReader;
import com.guppyshop.identity.domain.repository.LienKetMangXaHoiRepository;
import com.guppyshop.identity.domain.repository.NguoiDungRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;

class KhachHangUseCaseTest {

    private static final Long KHACH = 5L;
    private static final DiaChiGiaoCommand GIAO_NHA = new DiaChiGiaoCommand("Bảo", "0912345678", "88 Trần Phú", "Phường Hải Châu", "Đà Nẵng");

    private DiaChiRepository diaChiRepository;
    private KhachHangUseCase useCase;
    private List<DiaChi> soDiaChi;

    @BeforeEach
    void setUp() {
        diaChiRepository = mock(DiaChiRepository.class);
        soDiaChi = new ArrayList<>();
        when(diaChiRepository.findByKhachHangIdOrderByMacDinhDescIdAsc(KHACH)).thenAnswer(lenh -> List.copyOf(soDiaChi));
        when(diaChiRepository.save(any(DiaChi.class))).thenAnswer(lenh -> {
            DiaChi moi = lenh.getArgument(0);
            soDiaChi.add(moi);
            return moi;
        });
        useCase = new KhachHangUseCase(mock(NguoiDungRepository.class), diaChiRepository, Mappers.getMapper(NguoiDungMapper.class),
                mock(LichSuMuaHangReader.class), mock(LienKetMangXaHoiRepository.class));
    }

    @Test
    void lanMuaDauNoiGiaoThanhDiaChiMacDinh() {
        useCase.ghiNhoDiaChiGiao(KHACH, GIAO_NHA);

        assertThat(soDiaChi).singleElement().satisfies(d -> {
            assertThat(d.isMacDinh()).isTrue();
            assertThat(d.getPhuongXa()).isEqualTo("Phường Hải Châu");
        });
    }

    @Test
    void giaoChoNguoiKhacThiThemDiaChiMoiMacDinhGiuNguyen() {
        useCase.ghiNhoDiaChiGiao(KHACH, GIAO_NHA);
        useCase.ghiNhoDiaChiGiao(KHACH, new DiaChiGiaoCommand("Mẹ Bảo", "0987654321", "9 Kim Mã", "Phường Giảng Võ", "Hà Nội"));

        assertThat(soDiaChi).hasSize(2);
        assertThat(soDiaChi.get(0).isMacDinh()).isTrue();
        assertThat(soDiaChi.get(0).getDiaChi()).isEqualTo("88 Trần Phú");
        assertThat(soDiaChi.get(1).isMacDinh()).isFalse();
    }

    @Test
    void noiGiaoDaCoTrongSoThiKhongLuuTrung() {
        useCase.ghiNhoDiaChiGiao(KHACH, GIAO_NHA);
        useCase.ghiNhoDiaChiGiao(KHACH, new DiaChiGiaoCommand(" bảo ", "0912345678", " 88 trần phú ", "Phường Hải Châu", "Đà Nẵng"));

        assertThat(soDiaChi).hasSize(1);
    }

    @Test
    void soDayThiThoiTuGhiNho() {
        IntStream.range(0, KhachHangUseCase.SO_DIA_CHI_TU_GHI_NHO).forEach(i ->
                soDiaChi.add(new DiaChi(KHACH, "K" + i, "0912345678", i + " Lê Lợi", "Phường Sài Gòn", "TP. Hồ Chí Minh")));

        useCase.ghiNhoDiaChiGiao(KHACH, GIAO_NHA);

        verify(diaChiRepository, never()).save(any());
    }

    @Test
    void themDiaChiPhaiCoPhuongXaDungThanhPho() {
        assertThatThrownBy(() -> useCase.themDiaChi(KHACH, new LuuDiaChiCommand("A", "0912345678", "1 Lê Lợi", "Phường Hoàn Kiếm",
                "TP. Hồ Chí Minh", false))).isInstanceOf(BusinessException.class).hasMessageContaining("không thuộc");

        useCase.themDiaChi(KHACH, new LuuDiaChiCommand("A", "0912345678", "1 Lê Lợi", "Phường Sài Gòn", "TP. Hồ Chí Minh", false));
        ArgumentCaptor<DiaChi> daLuu = ArgumentCaptor.forClass(DiaChi.class);
        verify(diaChiRepository).save(daLuu.capture());
        assertThat(daLuu.getValue().isMacDinh()).isTrue();
    }
}
