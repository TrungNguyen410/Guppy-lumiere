package com.guppyshop.report.application.usecase;

import com.guppyshop.report.application.dto.BaoCaoDtos.KhachThanThietDto;
import com.guppyshop.report.domain.model.KhoangXepHang;
import com.guppyshop.report.domain.model.SoLieuThongKe.KhachThanThiet;
import com.guppyshop.report.domain.repository.ThongKeRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Xếp hạng khách thân thiết để admin chọn người tặng voucher. Chỉ khách có tài khoản đang hoạt động,
 * xếp theo chi tiêu trên đơn đã giao xong, bằng nhau thì nhiều đơn hơn đứng trước, rồi mua gần đây hơn.
 */
@Service
@Transactional(readOnly = true)
public class KhachThanThietUseCase {

    private final ThongKeRepository thongKeRepository;
    private final Clock dongHo;

    @Autowired
    public KhachThanThietUseCase(ThongKeRepository thongKeRepository) {
        this(thongKeRepository, Clock.systemDefaultZone());
    }

    KhachThanThietUseCase(ThongKeRepository thongKeRepository, Clock dongHo) {
        this.thongKeRepository = thongKeRepository;
        this.dongHo = dongHo;
    }

    public List<KhachThanThietDto> xepHang(KhoangXepHang khoang, int gioiHan) {
        List<KhachThanThiet> cacKhach = thongKeRepository.khachThanThiet(khoang.tuLuc(LocalDate.now(dongHo)), gioiHan);
        List<KhachThanThietDto> ketQua = new ArrayList<>();
        for (int i = 0; i < cacKhach.size(); i++) {
            KhachThanThiet k = cacKhach.get(i);
            ketQua.add(new KhachThanThietDto(i + 1, k.khachHangId(), k.hoTen(), k.email(), k.soDienThoai(), k.soDonHoanTat(),
                    k.tongChiTieu(), k.lanMuaCuoi(), k.soVoucherConDung()));
        }
        return ketQua;
    }
}
