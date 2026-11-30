package com.guppyshop.ordering.domain.model;

import com.guppyshop.common.exception.BusinessException;
import java.time.LocalDate;

/**
 * Điều kiện lọc đơn cho nhân viên và admin; trường null là bỏ qua điều kiện đó.
 * tuKhoa tìm trong mã đơn, SĐT và tên người nhận; khoảng ngày tính theo ngày đặt, gồm cả hai đầu.
 */
public record BoLocDonHang(TrangThaiDon trangThai, String tuKhoa, Long khachHangId, LoaiKhach loaiKhach,
                           String thanhPho, LocalDate tuNgay, LocalDate denNgay) {

    public enum LoaiKhach { VANG_LAI, THANH_VIEN }

    public BoLocDonHang {
        if (tuNgay != null && denNgay != null && tuNgay.isAfter(denNgay)) {
            throw new BusinessException("Ngày bắt đầu phải trước hoặc bằng ngày kết thúc");
        }
        tuKhoa = tuKhoa == null || tuKhoa.isBlank() ? null : tuKhoa.strip();
        thanhPho = thanhPho == null || thanhPho.isBlank() ? null : thanhPho.strip();
    }

    public static BoLocDonHang theoTrangThai(TrangThaiDon trangThai, String tuKhoa) {
        return new BoLocDonHang(trangThai, tuKhoa, null, null, null, null, null);
    }
}
