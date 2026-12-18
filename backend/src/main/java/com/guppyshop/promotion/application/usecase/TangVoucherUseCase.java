package com.guppyshop.promotion.application.usecase;

import com.guppyshop.common.exception.BusinessException;
import com.guppyshop.common.exception.NotFoundException;
import com.guppyshop.identity.domain.model.KhachHang;
import com.guppyshop.identity.domain.repository.NguoiDungRepository;
import com.guppyshop.promotion.application.dto.MaGiamGiaDtos.MaGiamGiaDto;
import com.guppyshop.promotion.application.dto.MaGiamGiaDtos.TangVoucherCommand;
import com.guppyshop.promotion.application.dto.MaGiamGiaDtos.TinhTrangVoucher;
import com.guppyshop.promotion.application.dto.MaGiamGiaDtos.VoucherCuaToiDto;
import com.guppyshop.promotion.application.mapper.MaGiamGiaMapper;
import com.guppyshop.promotion.domain.model.MaGiamGia;
import com.guppyshop.promotion.domain.repository.MaGiamGiaRepository;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.random.RandomGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Admin tặng voucher riêng cho khách thân thiết; khách xem voucher của mình. */
@Service
@Transactional
public class TangVoucherUseCase {

    static final String TIEN_TO = "VIP-";
    /** Bỏ 0, O, 1, I để khách đọc mã qua điện thoại không nhầm. */
    private static final String KY_TU = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int DO_DAI = 6;
    private static final int SO_LAN_THU = 10;

    private final MaGiamGiaRepository maGiamGiaRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final MaGiamGiaMapper mapper;
    private final Clock dongHo;
    private final RandomGenerator ngauNhien;

    @Autowired
    public TangVoucherUseCase(MaGiamGiaRepository maGiamGiaRepository, NguoiDungRepository nguoiDungRepository,
                              MaGiamGiaMapper mapper) {
        this(maGiamGiaRepository, nguoiDungRepository, mapper, Clock.systemDefaultZone(), new SecureRandom());
    }

    TangVoucherUseCase(MaGiamGiaRepository maGiamGiaRepository, NguoiDungRepository nguoiDungRepository,
                       MaGiamGiaMapper mapper, Clock dongHo, RandomGenerator ngauNhien) {
        this.maGiamGiaRepository = maGiamGiaRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.mapper = mapper;
        this.dongHo = dongHo;
        this.ngauNhien = ngauNhien;
    }

    public MaGiamGiaDto tang(TangVoucherCommand lenh) {
        KhachHang khach = nguoiDungRepository.timKhachHangTheoId(lenh.khachHangId())
                .orElseThrow(() -> new NotFoundException("Khách hàng không tồn tại"));
        if (!khach.isKichHoat()) {
            throw new BusinessException("Tài khoản đang bị khóa, không tặng voucher được");
        }
        MaGiamGia voucher = maGiamGiaRepository.save(MaGiamGia.tangChoKhach(taoMaMoi(), khach.getId(), lenh.phanTram(),
                LocalDateTime.now(dongHo), lenh.soNgay()));
        return mapper.sangDtoKemTen(voucher, khach.getHoTen());
    }

    /** Voucher còn dùng được lên đầu, sắp hết hạn trước; còn lại mới tặng trước. */
    @Transactional(readOnly = true)
    public List<VoucherCuaToiDto> cuaKhach(Long khachHangId) {
        LocalDateTime bayGio = LocalDateTime.now(dongHo);
        return maGiamGiaRepository.findByKhachHangIdOrderByIdDesc(khachHangId).stream()
                .map(m -> new VoucherCuaToiDto(m.getMa(), m.getPhanTram(), m.getNgayBatDau(), m.getNgayHetHan(), tinhTrang(m, bayGio)))
                .sorted(Comparator.comparing((VoucherCuaToiDto v) -> v.tinhTrang() != TinhTrangVoucher.CON_DUNG)
                        .thenComparing(v -> v.tinhTrang() == TinhTrangVoucher.CON_DUNG ? v.ngayHetHan() : LocalDateTime.MIN))
                .toList();
    }

    static TinhTrangVoucher tinhTrang(MaGiamGia m, LocalDateTime bayGio) {
        if (!m.isKichHoat()) {
            return TinhTrangVoucher.DA_TAT;
        }
        if (m.getSoLuotToiDa() != null && m.getSoLuotDaDung() >= m.getSoLuotToiDa()) {
            return TinhTrangVoucher.DA_DUNG;
        }
        return bayGio.isBefore(m.getNgayHetHan()) ? TinhTrangVoucher.CON_DUNG : TinhTrangVoucher.HET_HAN;
    }

    private String taoMaMoi() {
        for (int lan = 0; lan < SO_LAN_THU; lan++) {
            StringBuilder ma = new StringBuilder(TIEN_TO);
            for (int i = 0; i < DO_DAI; i++) {
                ma.append(KY_TU.charAt(ngauNhien.nextInt(KY_TU.length())));
            }
            if (!maGiamGiaRepository.existsByMa(ma.toString())) {
                return ma.toString();
            }
        }
        throw new BusinessException("Không tạo được mã voucher, vui lòng thử lại");
    }
}
