package com.guppyshop.setting.domain.repository;

import com.guppyshop.setting.domain.model.CaiDatCuaHang;
import java.util.Optional;

public interface CaiDatCuaHangRepository {

    Optional<CaiDatCuaHang> findById(Long id);
}
