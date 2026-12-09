package com.guppyshop.identity.application.usecase;

import com.guppyshop.common.exception.BusinessException;
import com.guppyshop.common.exception.NotFoundException;
import com.guppyshop.identity.application.dto.KhachHangDtos.CapNhatHoSoCommand;
import com.guppyshop.identity.application.dto.TaiKhoanDtos.DoiMatKhauCommand;
import com.guppyshop.identity.application.dto.TaiKhoanDtos.TaiKhoanDto;
import com.guppyshop.identity.domain.model.NguoiDung;
import com.guppyshop.identity.domain.repository.NguoiDungRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Người đang đăng nhập tự xem, sửa hồ sơ và đổi mật khẩu của mình. */
@Service
@Transactional
public class TaiKhoanUseCase {

    private final NguoiDungRepository nguoiDungRepository;
    private final PasswordEncoder passwordEncoder;

    public TaiKhoanUseCase(NguoiDungRepository nguoiDungRepository, PasswordEncoder passwordEncoder) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public TaiKhoanDto lay(Long nguoiDungId) {
        return sangDto(layNguoiDung(nguoiDungId));
    }

    public TaiKhoanDto capNhatHoSo(Long nguoiDungId, CapNhatHoSoCommand lenh) {
        NguoiDung nguoiDung = layNguoiDung(nguoiDungId);
        if (nguoiDungRepository.existsBySoDienThoaiAndIdNot(lenh.soDienThoai(), nguoiDungId)) {
            throw new BusinessException("Số điện thoại đã được sử dụng");
        }
        nguoiDung.capNhatThongTin(lenh.hoTen().strip(), lenh.soDienThoai());
        return sangDto(nguoiDung);
    }

    /**
     * Tài khoản đã có mật khẩu phải nhập đúng mật khẩu hiện tại. Sai thì trả 422, không trả 401,
     * vì 401 làm giao diện tưởng phiên đã hết hạn và tự đăng xuất.
     */
    public void doiMatKhau(Long nguoiDungId, DoiMatKhauCommand lenh) {
        NguoiDung nguoiDung = layNguoiDung(nguoiDungId);
        if (nguoiDung.coMatKhau()) {
            String hienTai = lenh.matKhauHienTai() == null ? "" : lenh.matKhauHienTai();
            if (!passwordEncoder.matches(hienTai, nguoiDung.getMatKhauHash())) {
                throw new BusinessException("Mật khẩu hiện tại không đúng");
            }
            if (passwordEncoder.matches(lenh.matKhauMoi(), nguoiDung.getMatKhauHash())) {
                throw new BusinessException("Mật khẩu mới phải khác mật khẩu hiện tại");
            }
        }
        nguoiDung.doiMatKhau(passwordEncoder.encode(lenh.matKhauMoi()));
    }

    private NguoiDung layNguoiDung(Long id) {
        return nguoiDungRepository.findById(id).orElseThrow(() -> new NotFoundException("Tài khoản không tồn tại"));
    }

    private static TaiKhoanDto sangDto(NguoiDung n) {
        return new TaiKhoanDto(n.getId(), n.getHoTen(), n.getEmail(), n.getSoDienThoai(), n.layVaiTro(), n.coMatKhau());
    }
}
