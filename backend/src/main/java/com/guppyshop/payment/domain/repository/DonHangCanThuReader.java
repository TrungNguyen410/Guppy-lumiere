package com.guppyshop.payment.domain.repository;

import java.util.Optional;

/** Payment chỉ cần biết id và đơn đã hủy chưa; đọc thẳng bảng don_hang để không phụ thuộc module ordering. */
public interface DonHangCanThuReader {

    record DonHangCanThu(Long id, String maDon, boolean daHuy) {
    }

    Optional<DonHangCanThu> timTheoMaDon(String maDon);
}
