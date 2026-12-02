package com.guppyshop.identity.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.guppyshop.common.config.JwtTokenProvider;
import com.guppyshop.common.exception.XacThucThatBaiException;
import com.guppyshop.identity.application.dto.XacThucDtos.DangNhapMangXaHoiCommand;
import com.guppyshop.identity.domain.model.HoSoMangXaHoi;
import com.guppyshop.identity.domain.model.KhachHang;
import com.guppyshop.identity.domain.model.LienKetMangXaHoi;
import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import com.guppyshop.identity.domain.model.NhanVien;
import com.guppyshop.identity.domain.model.XacMinhMangXaHoi;
import com.guppyshop.identity.domain.repository.LienKetMangXaHoiRepository;
import com.guppyshop.identity.domain.repository.NguoiDungRepository;
import java.util.List;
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
class DangNhapMangXaHoiUseCaseTest {

    @Mock
    private NguoiDungRepository nguoiDungRepository;
    @Mock
    private LienKetMangXaHoiRepository lienKetRepository;
    @Mock
    private JwtTokenProvider jwt;
    @Mock
    private XacMinhMangXaHoi google;

    private DangNhapMangXaHoiUseCase useCase;
    private final DangNhapMangXaHoiCommand lenh = new DangNhapMangXaHoiCommand(NhaCungCapMangXaHoi.GOOGLE, "id-token");

    @BeforeEach
    void setUp() {
        when(google.nhaCungCap()).thenReturn(NhaCungCapMangXaHoi.GOOGLE);
        when(google.maCongKhai()).thenReturn(Optional.of("client-id"));
        when(google.xacMinh("id-token")).thenReturn(
                new HoSoMangXaHoi(NhaCungCapMangXaHoi.GOOGLE, "sub-1", "Khach@Gmail.com", "Nguyễn Khách"));
        when(jwt.taoToken(any(), any(), anyString())).thenReturn("token");
        when(nguoiDungRepository.save(any(KhachHang.class))).thenAnswer(l -> l.getArgument(0));
        useCase = new DangNhapMangXaHoiUseCase(List.of(google), nguoiDungRepository, lienKetRepository, jwt);
    }

    @Test
    void lanDauTaoKhachHangKhongMatKhauVaLienKet() {
        var phien = useCase.dangNhap(lenh);

        ArgumentCaptor<KhachHang> moi = ArgumentCaptor.forClass(KhachHang.class);
        verify(nguoiDungRepository).save(moi.capture());
        assertThat(moi.getValue().getEmail()).isEqualTo("khach@gmail.com");
        assertThat(moi.getValue().coMatKhau()).isFalse();
        assertThat(moi.getValue().getSoDienThoai()).isNull();
        verify(lienKetRepository).save(any(LienKetMangXaHoi.class));
        assertThat(phien.token()).isEqualTo("token");
        assertThat(phien.hoTen()).isEqualTo("Nguyễn Khách");
    }

    @Test
    void emailTrungKhachHangSanCoThiLienKetVaoTaiKhoanDo() {
        KhachHang coSan = new KhachHang("Khách cũ", "khach@gmail.com", "0901234567", "hash");
        when(nguoiDungRepository.findByEmail("khach@gmail.com")).thenReturn(Optional.of(coSan));

        var phien = useCase.dangNhap(lenh);

        verify(nguoiDungRepository, never()).save(any());
        verify(lienKetRepository).save(any(LienKetMangXaHoi.class));
        assertThat(phien.hoTen()).isEqualTo("Khách cũ");
    }

    @Test
    void emailCuaNhanSuThiTuChoi() {
        when(nguoiDungRepository.findByEmail("khach@gmail.com"))
                .thenReturn(Optional.of(new NhanVien("NV", "khach@gmail.com", "0901234567", "hash")));

        assertThatThrownBy(() -> useCase.dangNhap(lenh)).isInstanceOf(XacThucThatBaiException.class);
        verify(lienKetRepository, never()).save(any());
    }

    @Test
    void taiKhoanBiKhoaThiKhongDangNhapDuoc() {
        KhachHang biKhoa = new KhachHang("Khách", "khach@gmail.com", null, null);
        biKhoa.khoa("Bom hàng");
        when(lienKetRepository.findByNhaCungCapAndMaNgoai(NhaCungCapMangXaHoi.GOOGLE, "sub-1"))
                .thenReturn(Optional.of(new LienKetMangXaHoi(5L, NhaCungCapMangXaHoi.GOOGLE, "sub-1")));
        when(nguoiDungRepository.findById(5L)).thenReturn(Optional.of(biKhoa));

        assertThatThrownBy(() -> useCase.dangNhap(lenh))
                .isInstanceOf(XacThucThatBaiException.class)
                .hasMessageContaining("khóa");
    }

    @Test
    void cauHinhChiTraMaCongKhaiDaCo() {
        var cauHinh = useCase.layCauHinh();

        assertThat(cauHinh.googleClientId()).isEqualTo("client-id");
        assertThat(cauHinh.facebookAppId()).isNull();
    }
}
