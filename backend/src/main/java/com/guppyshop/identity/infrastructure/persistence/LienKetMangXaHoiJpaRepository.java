package com.guppyshop.identity.infrastructure.persistence;

import com.guppyshop.identity.domain.model.LienKetMangXaHoi;
import com.guppyshop.identity.domain.repository.LienKetMangXaHoiRepository;
import org.springframework.data.jpa.repository.JpaRepository;

interface LienKetMangXaHoiJpaRepository extends JpaRepository<LienKetMangXaHoi, Long>, LienKetMangXaHoiRepository {
}
