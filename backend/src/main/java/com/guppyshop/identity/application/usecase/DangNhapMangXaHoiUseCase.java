package com.guppyshop.identity.application.usecase;

import com.guppyshop.common.config.JwtTokenProvider;
import com.guppyshop.common.exception.BusinessException;
import com.guppyshop.common.exception.XacThucThatBaiException;
import com.guppyshop.identity.application.dto.XacThucDtos.CauHinhFirebaseDto;
import com.guppyshop.identity.application.dto.XacThucDtos.CauHinhMangXaHoiDto;
import com.guppyshop.identity.application.dto.XacThucDtos.DangNhapMangXaHoiCommand;
import com.guppyshop.identity.application.dto.XacThucDtos.PhienDangNhapDto;
import com.guppyshop.identity.domain.model.CauHinhFirebase;
import com.guppyshop.identity.domain.model.HoSoMangXaHoi;
import com.guppyshop.identity.domain.model.KhachHang;
import com.guppyshop.identity.domain.model.LienKetMangXaHoi;
import com.guppyshop.identity.domain.model.NguoiDung;
import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import com.guppyshop.identity.domain.model.XacMinhMangXaHoi;
import com.guppyshop.identity.domain.repository.LienKetMangXaHoiRepository;
import com.guppyshop.identity.domain.repository.NguoiDungRepository;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Đăng ký và đăng nhập bằng Google hoặc Facebook (qua Firebase Authentication) trong cùng một bước:
 * đã liên kết thì đăng nhập (không cần email); email trùng một khách hàng sẵn có thì liên kết vào tài khoản đó;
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
    private final TransactionTemplate giaoDich;

    public DangNhapMangXaHoiUseCase(List<XacMinhMangXaHoi> cacCachXacMinh, NguoiDungRepository nguoiDungRepository,
                                    LienKetMangXaHoiRepository lienKetRepository, JwtTokenProvider jwt,
                                    TransactionTemplate giaoDich) {
        cacCachXacMinh.forEach(x -> this.cacCachXacMinh.put(x.nhaCungCap(), x));
        this.nguoiDungRepository = nguoiDungRepository;
        this.lienKetRepository = lienKetRepository;
        this.jwt = jwt;
        this.giaoDich = giaoDich;
    }

    /** Nhà cung cấp đã bật theo thứ tự của enum (Google trước), kèm cấu hình Firebase chung để mở cửa sổ đăng nhập. */
    public CauHinhMangXaHoiDto layCauHinh() {
        CauHinhFirebase firebase = null;
        List<NhaCungCapMangXaHoi> daBat = new ArrayList<>();
        for (XacMinhMangXaHoi xacMinh : cacCachXacMinh.values()) {
            Optional<CauHinhFirebase> cauHinh = xacMinh.cauHinhCongKhai();
            if (cauHinh.isPresent()) {
                firebase = cauHinh.get();
                daBat.add(xacMinh.nhaCungCap());
            }
        }
        CauHinhFirebaseDto congKhai = firebase == null ? null
                : new CauHinhFirebaseDto(firebase.apiKey(), firebase.authDomain(), firebase.projectId());
        return new CauHinhMangXaHoiDto(congKhai, daBat);
    }

    /**
     * Kiểm tra token (có thể gọi Google/Facebook, chờ tới vài giây) trước khi mở giao dịch,
     * để lúc nhà cung cấp chậm không giữ kết nối CSDL.
     */
    public PhienDangNhapDto dangNhap(DangNhapMangXaHoiCommand lenh) {
        XacMinhMangXaHoi xacMinh = cacCachXacMinh.get(lenh.nhaCungCap());
        if (xacMinh == null) {
            throw new BusinessException("Chưa hỗ trợ đăng nhập bằng " + lenh.nhaCungCap());
        }
        HoSoMangXaHoi hoSo = xacMinh.xacMinh(lenh.token(), lenh.maTruyCap());
        return giaoDich.execute(trangThai -> capPhien(hoSo));
    }

    private PhienDangNhapDto capPhien(HoSoMangXaHoi hoSo) {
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

    /** Chưa liên kết thì cần email để gắn vào tài khoản sẵn có hoặc tạo tài khoản mới. */
    private NguoiDung lienKetHoacTaoMoi(HoSoMangXaHoi hoSo) {
        if (hoSo.email() == null || hoSo.email().isBlank()) {
            throw new BusinessException(thieuEmail(hoSo.nhaCungCap()));
        }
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

    private static String thieuEmail(NhaCungCapMangXaHoi nhaCungCap) {
        return nhaCungCap == NhaCungCapMangXaHoi.FACEBOOK
                ? "Facebook không chia sẻ email của bạn (tài khoản đăng ký bằng số điện thoại hoặc đã bỏ quyền email). "
                  + "Bấm lại \"Tiếp tục với Facebook\" và giữ quyền email, hoặc đăng ký bằng email"
                : "Tài khoản Google chưa có email đã xác minh, vui lòng đăng ký bằng email";
    }

    private static String tenHienThi(NhaCungCapMangXaHoi nhaCungCap) {
        return nhaCungCap == NhaCungCapMangXaHoi.GOOGLE ? "Google" : "Facebook";
    }
}
