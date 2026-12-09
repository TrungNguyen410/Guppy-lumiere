package com.guppyshop.payment.application.usecase;

import com.guppyshop.payment.application.dto.GiaoDichDtos.GiaoDichDto;
import com.guppyshop.payment.application.dto.GiaoDichDtos.TienVaoCommand;
import com.guppyshop.payment.domain.model.GiaoDichNganHang;
import com.guppyshop.payment.domain.model.KetQuaDoiSoat;
import com.guppyshop.payment.domain.repository.DonHangCanThuReader;
import com.guppyshop.payment.domain.repository.DonHangCanThuReader.DonHangCanThu;
import com.guppyshop.payment.domain.repository.GiaoDichNganHangRepository;
import com.guppyshop.payment.domain.repository.ThanhToanRepository;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Đối soát tự động: tìm mã đơn trong nội dung chuyển khoản, để ThanhToan tự quyết định có ghi nhận không,
 * rồi lưu giao dịch kèm kết quả. Cổng gửi lại cùng một giao dịch thì chỉ xử lý lần đầu.
 */
@Service
public class DoiSoatChuyenKhoanUseCase {

    private static final Logger log = LoggerFactory.getLogger(DoiSoatChuyenKhoanUseCase.class);
    /** Mã đơn GP + 8 số; ngân hàng có thể chèn chữ trước sau hoặc đổi chữ hoa thường. */
    private static final Pattern MA_DON = Pattern.compile("GP\\d{8}", Pattern.CASE_INSENSITIVE);

    private final GiaoDichNganHangRepository giaoDichRepository;
    private final DonHangCanThuReader donHangReader;
    private final ThanhToanRepository thanhToanRepository;

    public DoiSoatChuyenKhoanUseCase(GiaoDichNganHangRepository giaoDichRepository, DonHangCanThuReader donHangReader,
                                     ThanhToanRepository thanhToanRepository) {
        this.giaoDichRepository = giaoDichRepository;
        this.donHangReader = donHangReader;
        this.thanhToanRepository = thanhToanRepository;
    }

    /** Trả về rỗng nếu giao dịch đã được xử lý trước đó. */
    @Transactional
    public Optional<KetQuaDoiSoat> xuLyTienVao(TienVaoCommand lenh) {
        if (giaoDichRepository.existsByCongAndMaGiaoDichCong(lenh.cong(), lenh.maGiaoDichCong())) {
            return Optional.empty();
        }
        Optional<DonHangCanThu> don = timMaDon(lenh.noiDung()).flatMap(donHangReader::timTheoMaDon);
        KetQuaDoiSoat ketQua = don
                .flatMap(d -> thanhToanRepository.khoaTheoDonHangId(d.id())
                        .map(tt -> tt.doiSoat(lenh.soTien(), d.daHuy())))
                .orElse(KetQuaDoiSoat.KHONG_TIM_THAY_DON);
        Long donHangId = ketQua == KetQuaDoiSoat.KHONG_TIM_THAY_DON ? null : don.map(DonHangCanThu::id).orElse(null);
        giaoDichRepository.save(new GiaoDichNganHang(lenh.cong(), lenh.maGiaoDichCong(), donHangId, lenh.soTien(),
                lenh.noiDung(), lenh.maThamChieu(), lenh.nganHang(), lenh.soTaiKhoan(), lenh.thoiDiem(), ketQua));
        if (ketQua != KetQuaDoiSoat.DA_GHI_NHAN) {
            log.warn("Giao dịch {} {} cần nhân viên xem lại: {}", lenh.cong(), lenh.maGiaoDichCong(), ketQua);
        }
        return Optional.of(ketQua);
    }

    @Transactional(readOnly = true)
    public List<GiaoDichDto> layGanDay() {
        List<GiaoDichNganHang> ds = giaoDichRepository.findTop100ByOrderByIdDesc();
        Map<Long, String> maDonTheoId = ds.stream()
                .filter(g -> g.getDonHangId() != null)
                .collect(Collectors.toMap(GiaoDichNganHang::getDonHangId,
                        g -> timMaDon(g.getNoiDung()).orElse(""), (a, b) -> a));
        return ds.stream()
                .map(g -> new GiaoDichDto(g.getId(), g.getCong(), g.getMaGiaoDichCong(),
                        g.getDonHangId() == null ? null : maDonTheoId.get(g.getDonHangId()),
                        g.getSoTien(), g.getNoiDung(), g.getMaThamChieu(), g.getNganHang(),
                        g.getThoiDiemGiaoDich(), g.getKetQua(), g.getCreatedAt()))
                .toList();
    }

    static Optional<String> timMaDon(String noiDung) {
        if (noiDung == null) {
            return Optional.empty();
        }
        Matcher khop = MA_DON.matcher(noiDung);
        return khop.find() ? Optional.of(khop.group().toUpperCase(Locale.ROOT)) : Optional.empty();
    }
}
