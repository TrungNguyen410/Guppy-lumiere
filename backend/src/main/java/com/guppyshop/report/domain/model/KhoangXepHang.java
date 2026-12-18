package com.guppyshop.report.domain.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Khoảng thời gian tính chi tiêu khi xếp hạng khách thân thiết. */
public enum KhoangXepHang {
    NGAY_30(30),
    NGAY_90(90),
    NGAY_365(365),
    TAT_CA(0);

    private final int soNgay;

    KhoangXepHang(int soNgay) {
        this.soNgay = soNgay;
    }

    /** Đầu khoảng, tính trọn ngày; null với TAT_CA. Ví dụ 30 ngày gồm hôm nay và 29 ngày trước. */
    public LocalDateTime tuLuc(LocalDate homNay) {
        return soNgay == 0 ? null : homNay.minusDays(soNgay - 1L).atStartOfDay();
    }
}
