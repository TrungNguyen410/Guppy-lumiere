package com.guppyshop.payment.infrastructure.persistence;

import com.guppyshop.payment.domain.model.ThanhToan;
import com.guppyshop.payment.domain.repository.ThanhToanRepository;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ThanhToanJpaRepository extends JpaRepository<ThanhToan, Long>, ThanhToanRepository {

    @Override
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from ThanhToan t where t.donHangId = :donHangId")
    Optional<ThanhToan> khoaTheoDonHangId(@Param("donHangId") Long donHangId);
}
