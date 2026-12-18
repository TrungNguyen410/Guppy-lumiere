package com.guppyshop.ordering.application.usecase;

import com.guppyshop.common.domain.PhanTrang;
import com.guppyshop.common.domain.Trang;
import com.guppyshop.common.exception.BusinessException;
import com.guppyshop.ordering.application.dto.DonHangDtos.DonHangDto;
import com.guppyshop.ordering.domain.model.BoLocDonHang;
import com.guppyshop.ordering.domain.model.TrangThaiDon;
import com.guppyshop.payment.application.dto.ThanhToanDto;
import com.guppyshop.payment.domain.model.PhuongThucThanhToan;
import com.guppyshop.payment.domain.model.TrangThaiThanhToan;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Xuất danh sách đơn theo bộ lọc ra CSV để admin đối soát bằng Excel. */
@Service
@Transactional(readOnly = true)
public class XuatDonHangCsvUseCase {

    /** Giới hạn để một lần xuất không đọc cả bảng đơn vào bộ nhớ. */
    static final int SO_DON_TOI_DA = 5000;

    private static final int CO_TRANG = 100;
    private static final DateTimeFormatter NGAY_GIO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    /** BOM giúp Excel nhận đúng UTF-8 khi mở tệp có tiếng Việt. */
    private static final String BOM = "﻿";

    private static final Map<TrangThaiDon, String> TEN_TRANG_THAI = Map.of(
            TrangThaiDon.CHO_XAC_NHAN, "Chờ xác nhận", TrangThaiDon.DA_XAC_NHAN, "Đã xác nhận",
            TrangThaiDon.DANG_DONG_GOI, "Đang đóng gói", TrangThaiDon.DANG_GIAO, "Đang giao",
            TrangThaiDon.HOAN_TAT, "Hoàn tất", TrangThaiDon.DA_HUY, "Đã hủy", TrangThaiDon.BAO_HANH, "Bảo hành");
    private static final Map<TrangThaiThanhToan, String> TEN_THANH_TOAN = Map.of(
            TrangThaiThanhToan.CHUA_THANH_TOAN, "Chưa thanh toán", TrangThaiThanhToan.DA_THANH_TOAN, "Đã thanh toán",
            TrangThaiThanhToan.DA_HOAN_TIEN, "Đã hoàn tiền");

    private final QuanLyDonHangUseCase quanLyDonHang;

    public XuatDonHangCsvUseCase(QuanLyDonHangUseCase quanLyDonHang) {
        this.quanLyDonHang = quanLyDonHang;
    }

    public byte[] xuat(BoLocDonHang boLoc) {
        List<DonHangDto> cacDon = new ArrayList<>();
        int trang = 0;
        Trang<DonHangDto> ketQua;
        do {
            ketQua = quanLyDonHang.danhSachChoNhanVien(boLoc, new PhanTrang(trang++, CO_TRANG));
            if (ketQua.tongPhanTu() > SO_DON_TOI_DA) {
                throw new BusinessException("Có " + ketQua.tongPhanTu() + " đơn, vượt " + SO_DON_TOI_DA
                        + " đơn mỗi lần xuất. Vui lòng thu hẹp khoảng ngày");
            }
            cacDon.addAll(ketQua.noiDung());
        } while (cacDon.size() < ketQua.tongPhanTu() && !ketQua.noiDung().isEmpty());

        StringBuilder csv = new StringBuilder(BOM);
        dong(csv, List.of("Mã đơn", "Ngày đặt", "Người nhận", "Loại khách", "Số điện thoại", "Địa chỉ", "Phường/xã", "Thành phố",
                "Trạng thái", "Phương thức", "Thanh toán", "Tạm tính", "Giảm giá", "Phí giao", "Tổng tiền", "Đã hoàn", "Sản phẩm"));
        for (DonHangDto d : cacDon) {
            ThanhToanDto tt = d.thanhToan();
            dong(csv, List.of(d.maDon(), d.taoLuc() == null ? "" : d.taoLuc().format(NGAY_GIO), d.hoTenNhan(),
                    d.khachVangLai() ? "Vãng lai" : "Thành viên", d.sdtNhan(), d.diaChiNhan(),
                    d.phuongXaNhan() == null ? "" : d.phuongXaNhan(), d.thanhPhoNhan(),
                    TEN_TRANG_THAI.get(d.trangThai()),
                    tt == null ? "" : tt.phuongThuc() == PhuongThucThanhToan.COD ? "COD" : "Chuyển khoản",
                    tt == null || tt.trangThai() == null ? "" : TEN_THANH_TOAN.get(tt.trangThai()),
                    so(d.tamTinh()), so(d.giamGia()), so(d.phiGiao()), so(d.tongTien()),
                    so(tt == null ? null : tt.soTienHoan()),
                    d.chiTiet().stream().map(c -> c.tenSanPham() + " x" + c.soLuong()).collect(Collectors.joining("; "))));
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private static String so(BigDecimal giaTri) {
        return giaTri == null ? "0" : giaTri.toPlainString();
    }

    private static void dong(StringBuilder csv, List<String> o) {
        csv.append(o.stream().map(XuatDonHangCsvUseCase::o).collect(Collectors.joining(","))).append("\r\n");
    }

    /**
     * Bọc mọi ô trong ngoặc kép. Ô bắt đầu bằng = + - @ được thêm dấu ' phía trước
     * để Excel không chạy nội dung khách nhập (tên, địa chỉ) như công thức.
     */
    static String o(String giaTri) {
        String s = giaTri == null ? "" : giaTri;
        if (!s.isEmpty() && "=+-@\t\r".indexOf(s.charAt(0)) >= 0) {
            s = "'" + s;
        }
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}
