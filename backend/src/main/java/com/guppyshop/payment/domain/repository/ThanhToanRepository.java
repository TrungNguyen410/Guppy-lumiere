package com.guppyshop.payment.domain.repository;

import com.guppyshop.payment.domain.model.ThanhToan;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ThanhToanRepository {

    Optional<ThanhToan> findByDonHangId(Long donHangId);

    /** Khóa dòng: webhook và nhân viên xác nhận cùng lúc không thể cùng ghi nhận tiền. */
    Optional<ThanhToan> khoaTheoDonHangId(Long donHangId);

    List<ThanhToan> findByDonHangIdIn(Collection<Long> donHangIds);

    <S extends ThanhToan> S save(S thanhToan);
}
