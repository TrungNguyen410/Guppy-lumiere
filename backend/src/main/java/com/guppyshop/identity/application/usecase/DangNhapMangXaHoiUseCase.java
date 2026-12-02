package com.guppyshop.identity.application.usecase;

import com.guppyshop.common.config.JwtTokenProvider;
import com.guppyshop.common.exception.BusinessException;
import com.guppyshop.common.exception.XacThucThatBaiException;
import com.guppyshop.identity.application.dto.XacThucDtos.CauHinhMangXaHoiDto;
import com.guppyshop.identity.application.dto.XacThucDtos.DangNhapMangXaHoiCommand;
import com.guppyshop.identity.application.dto.XacThucDtos.PhienDangNhapDto;
import com.guppyshop.identity.domain.model.HoSoMangXaHoi;
import com.guppyshop.identity.domain.model.KhachHang;
import com.guppyshop.identity.domain.model.LienKetMangXaHoi;
import com.guppyshop.identity.domain.model.NguoiDung;
import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import com.guppyshop.identity.domain.model.XacMinhMangXaHoi;
import com.guppyshop.identity.domain.repository.LienKetMangXaHoiRepository;
import com.guppyshop.identity.domain.repository.NguoiDungRepository;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Đăng ký và đăng nhập bằng Google hoặc Facebook trong cùng một bước:
 * đã liên kết thì đăng nhập; email trùng một khách hàng sẵn có thì liên kết vào tài khoản đó;
 * còn lại tạo khách hàng mới không mật khẩu. Nhân sự chỉ được đăng nhập bằng mật khẩu.
 */
@Service
public class DangNhapMangXaHoiUseCase {

    private static final int HO_TEN_TOI_DA = 120;
    private static final int EMAIL_TOI_DA = 160;

    /** STRATEGY: chọn cách kiểm tra token theo nhà cung cấp. */
    private final Map<NhaCungCapMangXaHoi, XacMinhMangXaHoi> cacCachXacMinh = new EnumMap<>(NhaCungCapMangXaHoi.class);
    private final NguoiDungRepository nguoiDungRepository;
    private final LienKetMangXaHoiRepository lienKetRepository;
    private final JwtTokenProvider jwt;

    public DangNhapMangXaHoiUseCase(List<XacMinhMangXaHoi> cacCachXacMinh, NguoiDungRepository nguoiDungRepository,
                                    LienKetMangXaHoiRepository lienKetRepository, JwtTokenProvider jwt) {
        cacCachXacMinh.forEach(x -> this.cacCachXacMinh.put(x.nhaCungCap(), x));
        this.nguoiDungRepository = nguoiDungRepository;
        this.lienKetRepository = lienKetRepository;
        this.jwt = jwt;
    }

    public CauHinhMangXaHoiDto layCauHinh() {
        return new CauHinhMangXaHoiDto(maCongKhai(NhaCungCapMangXaHoi.GOOGLE), maCongKhai(NhaCungCapMangXaHoi.FACEBOOK));
    }

    @Transactional
    public PhienDangNhapDto dangNhap(DangNhapMangXaHoiCommand lenh) {
        XacMinhMangXaHoi xacMinh = cacCachXacMinh.get(lenh.nhaCungCap());
        if (xacMinh == null) {
            throw new BusinessException("Chưa hỗ trợ đăng nhập bằng " + lenh.nhaCungCap());
        }
        HoSoMangXaHoi hoSo = xacMinh.xacMinh(lenh.token());
        NguoiDung nguoiDung = lienKetRepository.findByNhaCungCapAndMaNgoai(hoSo.nhaCungCap(), hoSo.maNgoai())
                .map(lk -> nguoiDungRepository.findById(lk.getNguoiDungId())
                        .orElseThrow(() -> new XacThucThatBaiException("Tài khoản liên kết không còn tồn tại")))
                .orElseGet(() -> lienKetHoacTaoMoi(hoSo));
        if (!(nguoiDung instanceof KhachHang)) {
            throw new XacThucThatBaiException("Tài khoản nhân sự chỉ đăng nhập bằng email và mật khẩu");
        }
        if (!nguoiDung.isKichHoat()) {
            throw new XacThucThatBaiException("Tài khoản đã bị khóa");
        }
        String token = jwt.taoToken(nguoiDung.getId(), nguoiDung.getEmail(), nguoiDung.layVaiTro().name());
        return new PhienDangNhapDto(token, nguoiDung.getHoTen(), nguoiDung.getEmail(), nguoiDung.layVaiTro());
    }

    private NguoiDung lienKetHoacTaoMoi(HoSoMangXaHoi hoSo) {
        String email = hoSo.email().strip().toLowerCase(Locale.ROOT);
        if (email.length() > EMAIL_TOI_DA) {
            throw new BusinessException("Email quá dài, vui lòng đăng ký bằng email khác");
        }
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email)
                .map(coSan -> kiemTraCoTheLienKet(coSan, hoSo.nhaCungCap()))
                .orElseGet(() -> nguoiDungRepository.save(new KhachHang(hoTen(hoSo, email), email, null, null)));
        lienKetRepository.save(new LienKetMangXaHoi(nguoiDung.getId(), hoSo.nhaCungCap(), hoSo.maNgoai()));
        return nguoiDung;
    }

    /** Email đã được nhà cung cấp xác minh nên gắn vào khách hàng cùng email là an toàn. */
    private NguoiDung kiemTraCoTheLienKet(NguoiDung coSan, NhaCungCapMangXaHoi nhaCungCap) {
        if (!(coSan instanceof KhachHang)) {
            throw new XacThucThatBaiException("Tài khoản nhân sự chỉ đăng nhập bằng email và mật khẩu");
        }
        if (lienKetRepository.existsByNguoiDungIdAndNhaCungCap(coSan.getId(), nhaCungCap)) {
            throw new BusinessException("Email này đã gắn với một tài khoản " + tenHienThi(nhaCungCap) + " khác");
        }
        return coSan;
    }

    private static String hoTen(HoSoMangXaHoi hoSo, String email) {
        String ten = hoSo.hoTen() == null || hoSo.hoTen().isBlank() ? email.substring(0, email.indexOf('@')) : hoSo.hoTen().strip();
        return ten.length() > HO_TEN_TOI_DA ? ten.substring(0, HO_TEN_TOI_DA) : ten;
    }

    private String maCongKhai(NhaCungCapMangXaHoi nhaCungCap) {
        XacMinhMangXaHoi xacMinh = cacCachXacMinh.get(nhaCungCap);
        return xacMinh == null ? null : xacMinh.maCongKhai().orElse(null);
    }

    private static String tenHienThi(NhaCungCapMangXaHoi nhaCungCap) {
        return nhaCungCap == NhaCungCapMangXaHoi.GOOGLE ? "Google" : "Facebook";
    }
}
