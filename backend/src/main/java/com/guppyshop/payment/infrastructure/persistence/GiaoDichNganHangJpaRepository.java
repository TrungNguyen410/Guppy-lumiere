package com.guppyshop.payment.infrastructure.persistence;

import com.guppyshop.payment.domain.model.GiaoDichNganHang;
import com.guppyshop.payment.domain.repository.GiaoDichNganHangRepository;
import org.springframework.data.jpa.repository.JpaRepository;

interface GiaoDichNganHangJpaRepository extends JpaRepository<GiaoDichNganHang, Long>, GiaoDichNganHangRepository {
}
