package com.guppyshop.identity.application.usecase;

import com.guppyshop.common.exception.BusinessException;
import com.guppyshop.common.exception.NotFoundException;
import com.guppyshop.identity.application.dto.KhachHangDtos.CapNhatHoSoCommand;
import com.guppyshop.identity.application.dto.KhachHangDtos.DiaChiDto;
import com.guppyshop.identity.application.dto.KhachHangDtos.DiaChiGiaoCommand;
import com.guppyshop.identity.application.dto.KhachHangDtos.HoSoDto;
import com.guppyshop.identity.application.dto.KhachHangDtos.LuuDiaChiCommand;
import com.guppyshop.identity.application.dto.KhachHangDtos.TongQuanKhachHangDto;
import com.guppyshop.identity.application.mapper.NguoiDungMapper;
import com.guppyshop.identity.domain.model.DiaChi;
import com.guppyshop.identity.domain.model.LienKetMangXaHoi;
import com.guppyshop.identity.domain.model.NguoiDung;
import com.guppyshop.identity.domain.model.ThongKeMuaHang;
import com.guppyshop.identity.domain.repository.DiaChiRepository;
import com.guppyshop.identity.domain.repository.LichSuMuaHangReader;
import com.guppyshop.identity.domain.repository.LienKetMangXaHoiRepository;
import com.guppyshop.identity.domain.repository.NguoiDungRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Hồ sơ và sổ địa chỉ. Mọi truy vấn đều lọc theo id của chính khách hàng đang đăng nhập. */
@Service
@Transactional
public class KhachHangUseCase {

    /** Sổ địa chỉ tự ghi nhớ nơi giao đến khi đủ số này thì thôi, khách tự thêm tay vẫn được. */
    static final int SO_DIA_CHI_TU_GHI_NHO = 10;

    private final NguoiDungRepository nguoiDungRepository;
    private final DiaChiRepository diaChiRepository;
    private final NguoiDungMapper mapper;
    private final LichSuMuaHangReader lichSuMuaHang;
    private final LienKetMangXaHoiRepository lienKetRepository;

    public KhachHangUseCase(NguoiDungRepository nguoiDungRepository, DiaChiRepository diaChiRepository, NguoiDungMapper mapper,
                            LichSuMuaHangReader lichSuMuaHang, LienKetMangXaHoiRepository lienKetRepository) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.diaChiRepository = diaChiRepository;
        this.mapper = mapper;
        this.lichSuMuaHang = lichSuMuaHang;
        this.lienKetRepository = lienKetRepository;
    }

    /** Cùng số liệu admin thấy ở trang Khách hàng, để khách tự xem. */
    @Transactional(readOnly = true)
    public TongQuanKhachHangDto layTongQuan(Long khachHangId) {
        NguoiDung khach = layKhachHang(khachHangId);
        ThongKeMuaHang tk = lichSuMuaHang.thongKe(List.of(khachHangId)).getOrDefault(khachHangId, ThongKeMuaHang.TRONG);
        var lienKet = lienKetRepository.findByNguoiDungId(khachHangId).stream()
                .map(LienKetMangXaHoi::getNhaCungCap).distinct().sorted().toList();
        return new TongQuanKhachHangDto(khach.getHoTen(), khach.getEmail(), khach.getSoDienThoai(), khach.getCreatedAt(),
                khach.coMatKhau(), lienKet, tk.soDon(), tk.soDonHoanTat(), tk.soDonHuy(), tk.tongChiTieu(), tk.lanMuaCuoi(),
                timDiaChi(khachHangId).size());
    }

    @Transactional(readOnly = true)
    public HoSoDto layHoSo(Long khachHangId) {
        return mapper.sangHoSo(layKhachHang(khachHangId));
    }

    public HoSoDto capNhatHoSo(Long khachHangId, CapNhatHoSoCommand lenh) {
        NguoiDung khachHang = layKhachHang(khachHangId);
        if (nguoiDungRepository.existsBySoDienThoaiAndIdNot(lenh.soDienThoai(), khachHangId)) {
            throw new BusinessException("Số điện thoại đã được sử dụng");
        }
        khachHang.capNhatThongTin(lenh.hoTen().strip(), lenh.soDienThoai());
        return mapper.sangHoSo(khachHang);
    }

    @Transactional(readOnly = true)
    public List<DiaChiDto> layDiaChi(Long khachHangId) {
        return timDiaChi(khachHangId).stream().map(mapper::sangDiaChi).toList();
    }

    public DiaChiDto themDiaChi(Long khachHangId, LuuDiaChiCommand lenh) {
        List<DiaChi> hienCo = timDiaChi(khachHangId);
        DiaChi moi = diaChiRepository.save(new DiaChi(khachHangId, lenh.hoTenNhan().strip(), lenh.soDienThoai(),
                lenh.diaChi().strip(), lenh.phuongXa(), lenh.thanhPho()));
        // Địa chỉ đầu tiên luôn là mặc định
        if (lenh.macDinh() || hienCo.isEmpty()) {
            datLamMacDinh(moi, hienCo);
        }
        return mapper.sangDiaChi(moi);
    }

    public DiaChiDto suaDiaChi(Long khachHangId, Long diaChiId, LuuDiaChiCommand lenh) {
        DiaChi diaChi = layDiaChiCuaKhach(khachHangId, diaChiId);
        diaChi.capNhat(lenh.hoTenNhan().strip(), lenh.soDienThoai(), lenh.diaChi().strip(), lenh.phuongXa(), lenh.thanhPho());
        if (lenh.macDinh()) {
            datLamMacDinh(diaChi, timDiaChi(khachHangId));
        }
        return mapper.sangDiaChi(diaChi);
    }

    /**
     * Gọi khi khách đặt đơn xong. Lần mua đầu (sổ trống) thì nơi giao thành địa chỉ mặc định.
     * Giao đến nơi mới (ví dụ gửi cho người khác) thì thêm vào sổ, địa chỉ mặc định giữ nguyên.
     * Nơi giao đã có trong sổ thì không lưu trùng.
     */
    public void ghiNhoDiaChiGiao(Long khachHangId, DiaChiGiaoCommand giao) {
        List<DiaChi> hienCo = timDiaChi(khachHangId);
        String hoTen = giao.hoTenNhan().strip();
        String diaChi = giao.diaChi().strip();
        boolean daCo = hienCo.stream()
                .anyMatch(d -> d.trungVoi(hoTen, giao.soDienThoai(), diaChi, giao.phuongXa(), giao.thanhPho()));
        if (daCo || hienCo.size() >= SO_DIA_CHI_TU_GHI_NHO) {
            return;
        }
        DiaChi moi = diaChiRepository.save(new DiaChi(khachHangId, hoTen, giao.soDienThoai(), diaChi, giao.phuongXa(), giao.thanhPho()));
        if (hienCo.isEmpty()) {
            moi.datMacDinh(true);
        }
    }

    public void xoaDiaChi(Long khachHangId, Long diaChiId) {
        DiaChi diaChi = layDiaChiCuaKhach(khachHangId, diaChiId);
        boolean laMacDinh = diaChi.isMacDinh();
        diaChiRepository.delete(diaChi);
        // Xóa địa chỉ mặc định thì chuyển mặc định sang địa chỉ còn lại đầu tiên
        if (laMacDinh) {
            timDiaChi(khachHangId).stream()
                    .filter(d -> !d.getId().equals(diaChiId))
                    .findFirst()
                    .ifPresent(d -> d.datMacDinh(true));
        }
    }

    private void datLamMacDinh(DiaChi duocChon, List<DiaChi> danhSach) {
        danhSach.forEach(d -> d.datMacDinh(false));
        duocChon.datMacDinh(true);
    }

    private List<DiaChi> timDiaChi(Long khachHangId) {
        return diaChiRepository.findByKhachHangIdOrderByMacDinhDescIdAsc(khachHangId);
    }

    private DiaChi layDiaChiCuaKhach(Long khachHangId, Long diaChiId) {
        return diaChiRepository.findByIdAndKhachHangId(diaChiId, khachHangId)
                .orElseThrow(() -> new NotFoundException("Địa chỉ không tồn tại"));
    }

    private NguoiDung layKhachHang(Long id) {
        return nguoiDungRepository.findById(id).orElseThrow(() -> new NotFoundException("Khách hàng không tồn tại"));
    }
}
