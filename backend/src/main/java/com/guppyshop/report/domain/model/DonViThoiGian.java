package com.guppyshop.report.domain.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Đơn vị gộp doanh thu trên biểu đồ. */
public enum DonViThoiGian {
    NGAY(ChronoUnit.DAYS),
    THANG(ChronoUnit.MONTHS),
    NAM(ChronoUnit.YEARS);

    private final ChronoUnit buoc;

    DonViThoiGian(ChronoUnit buoc) {
        this.buoc = buoc;
    }

    /** Ngày đại diện của mốc chứa ngay: chính ngày đó, ngày 1 của tháng, hoặc 1/1 của năm. */
    public LocalDate mocCua(LocalDate ngay) {
        return switch (this) {
            case NGAY -> ngay;
            case THANG -> ngay.withDayOfMonth(1);
            case NAM -> ngay.withDayOfYear(1);
        };
    }

    public LocalDate mocKe(LocalDate moc) {
        return moc.plus(1, buoc);
    }
}
