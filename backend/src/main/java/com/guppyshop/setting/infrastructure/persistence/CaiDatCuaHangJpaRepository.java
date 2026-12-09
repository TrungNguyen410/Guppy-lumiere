package com.guppyshop.setting.infrastructure.persistence;

import com.guppyshop.setting.domain.model.CaiDatCuaHang;
import com.guppyshop.setting.domain.repository.CaiDatCuaHangRepository;
import org.springframework.data.jpa.repository.JpaRepository;

interface CaiDatCuaHangJpaRepository extends JpaRepository<CaiDatCuaHang, Long>, CaiDatCuaHangRepository {
}
