package com.guppyshop.identity.application.usecase;

import com.guppyshop.common.domain.PhanTrang;
import com.guppyshop.common.domain.Trang;
import com.guppyshop.common.exception.NotFoundException;
import com.guppyshop.identity.application.dto.QuanLyKhachHangDtos.KhachHangChiTietDto;
import com.guppyshop.identity.application.dto.QuanLyKhachHangDtos.KhachHangQuanTriDto;
import com.guppyshop.identity.application.mapper.NguoiDungMapper;
import com.guppyshop.identity.domain.model.KhachHang;
import com.guppyshop.identity.domain.model.ThongKeMuaHang;
import com.guppyshop.identity.domain.repository.DiaChiRepository;
import com.guppyshop.identity.domain.repository.LichSuMuaHangReader;
import com.guppyshop.identity.domain.repository.NguoiDungRepository;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Admin xem, tìm và khóa tài khoản khách hàng. Không có xóa: khách đã có đơn, đánh giá, bảo hành
 * nên xóa sẽ làm mất lịch sử; khóa là đủ để chặn đăng nhập.
 */
@Service
@Transactional
public class QuanLyKhachHangUseCase {

    private final NguoiDungRepository nguoiDungRepository;
    private final DiaChiRepository diaChiRepository;
    private final LichSuMuaHangReader lichSuMuaHang;
    private final NguoiDungMapper mapper;

    public QuanLyKhachHangUseCase(NguoiDungRepository nguoiDungRepository, DiaChiRepository diaChiRepository,
                                  LichSuMuaHangReader lichSuMuaHang, NguoiDungMapper mapper) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.diaChiRepository = diaChiRepository;
        this.lichSuMuaHang = lichSuMuaHang;
        this.mapper = mapper;
    }

    /** Đọc số liệu đơn một lần cho cả trang để tránh N+1. */
    @Transactional(readOnly = true)
    public Trang<KhachHangQuanTriDto> danhSach(String tuKhoa, Boolean kichHoat, PhanTrang phanTrang) {
        Trang<KhachHang> trang = nguoiDungRepository.timKhachHang(tuKhoa, kichHoat, phanTrang);
        Map<Long, ThongKeMuaHang> thongKe = lichSuMuaHang.thongKe(trang.noiDung().stream().map(KhachHang::getId).toList());
        return trang.chuyenDoi(k -> sangDto(k, thongKe.getOrDefault(k.getId(), ThongKeMuaHang.TRONG)));
    }

    @Transactional(readOnly = true)
    public KhachHangChiTietDto chiTiet(Long id) {
        KhachHang khach = layKhach(id);
        return new KhachHangChiTietDto(sangDto(khach),
                diaChiRepository.findByKhachHangIdOrderByMacDinhDescIdAsc(id).stream().map(mapper::sangDiaChi).toList());
    }

    public KhachHangQuanTriDto khoa(Long id, String lyDo) {
        KhachHang khach = layKhach(id);
        khach.khoa(lyDo);
        return sangDto(nguoiDungRepository.save(khach));
    }

    public KhachHangQuanTriDto moKhoa(Long id) {
        KhachHang khach = layKhach(id);
        khach.moKhoa();
        return sangDto(nguoiDungRepository.save(khach));
    }

    private KhachHang layKhach(Long id) {
        return nguoiDungRepository.timKhachHangTheoId(id)
                .orElseThrow(() -> new NotFoundException("Khách hàng không tồn tại"));
    }

    private KhachHangQuanTriDto sangDto(KhachHang khach) {
        return sangDto(khach, lichSuMuaHang.thongKe(List.of(khach.getId())).getOrDefault(khach.getId(), ThongKeMuaHang.TRONG));
    }

    private KhachHangQuanTriDto sangDto(KhachHang k, ThongKeMuaHang t) {
        return new KhachHangQuanTriDto(k.getId(), k.getHoTen(), k.getEmail(), k.getSoDienThoai(), k.isKichHoat(), k.getLyDoKhoa(),
                k.getCreatedAt(), t.soDon(), t.soDonHoanTat(), t.soDonHuy(), t.tongChiTieu(), t.lanMuaCuoi());
    }
}
