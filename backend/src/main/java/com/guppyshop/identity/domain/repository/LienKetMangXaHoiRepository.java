package com.guppyshop.identity.domain.repository;

import com.guppyshop.identity.domain.model.LienKetMangXaHoi;
import com.guppyshop.identity.domain.model.NhaCungCapMangXaHoi;
import java.util.Optional;

public interface LienKetMangXaHoiRepository {

    Optional<LienKetMangXaHoi> findByNhaCungCapAndMaNgoai(NhaCungCapMangXaHoi nhaCungCap, String maNgoai);

    boolean existsByNguoiDungIdAndNhaCungCap(Long nguoiDungId, NhaCungCapMangXaHoi nhaCungCap);

    <S extends LienKetMangXaHoi> S save(S lienKet);
}
