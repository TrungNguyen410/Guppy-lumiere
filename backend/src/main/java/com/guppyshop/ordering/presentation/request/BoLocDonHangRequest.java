package com.guppyshop.ordering.presentation.request;

import com.guppyshop.common.domain.PhanTrang;
import com.guppyshop.ordering.domain.model.BoLocDonHang;
import com.guppyshop.ordering.domain.model.BoLocDonHang.LoaiKhach;
import com.guppyshop.ordering.domain.model.TrangThaiDon;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/** Tham số lọc đơn trên URL, dùng chung cho danh sách và xuất CSV. */
@Schema(description = "Bộ lọc đơn hàng")
public record BoLocDonHangRequest(
        @Schema(description = "Bỏ trống để lấy mọi trạng thái") TrangThaiDon trangThai,
        @Schema(description = "Tìm trong mã đơn, SĐT, tên người nhận", example = "GP2411") String tuKhoa,
        @Schema(description = "Chỉ đơn của một tài khoản khách hàng") Long khachHangId,
        @Schema(description = "VANG_LAI hoặc THANH_VIEN") LoaiKhach loaiKhach,
        @Schema(example = "Hà Nội") String thanhPho,
        @Schema(description = "Ngày đặt từ, yyyy-MM-dd") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
        @Schema(description = "Ngày đặt đến, gồm cả ngày này") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
        @Schema(description = "Số trang, bắt đầu từ 0", example = "0") Integer trang,
        @Schema(description = "Tối đa 100, mặc định 50", example = "50") Integer kichThuoc) {

    private static final int KICH_THUOC_MAC_DINH = 50;

    public BoLocDonHang sangBoLoc() {
        return new BoLocDonHang(trangThai, tuKhoa, khachHangId, loaiKhach, thanhPho, tuNgay, denNgay);
    }

    public PhanTrang sangPhanTrang() {
        return new PhanTrang(trang == null ? 0 : trang, kichThuoc == null ? KICH_THUOC_MAC_DINH : kichThuoc);
    }
}
