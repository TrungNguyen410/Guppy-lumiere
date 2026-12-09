package com.guppyshop.payment.domain.repository;

import com.guppyshop.payment.domain.model.GiaoDichNganHang;
import java.util.List;

public interface GiaoDichNganHangRepository {

    boolean existsByCongAndMaGiaoDichCong(String cong, String maGiaoDichCong);

    List<GiaoDichNganHang> findTop100ByOrderByIdDesc();

    <S extends GiaoDichNganHang> S save(S giaoDich);
}
