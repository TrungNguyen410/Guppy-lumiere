package com.guppyshop.promotion.application.mapper;

import com.guppyshop.promotion.application.dto.MaGiamGiaDtos.MaGiamGiaDto;
import com.guppyshop.promotion.domain.model.MaGiamGia;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface MaGiamGiaMapper {

    /** Tên khách thuộc module identity, use case điền sau khi tra một lần cho cả danh sách. */
    @Mapping(target = "tenKhachHang", ignore = true)
    MaGiamGiaDto sangDto(MaGiamGia maGiamGia);

    default MaGiamGiaDto sangDtoKemTen(MaGiamGia maGiamGia, String tenKhachHang) {
        MaGiamGiaDto dto = sangDto(maGiamGia);
        return new MaGiamGiaDto(dto.id(), dto.ma(), dto.phanTram(), dto.ngayBatDau(), dto.ngayHetHan(), dto.soLuotToiDa(),
                dto.soLuotDaDung(), dto.kichHoat(), dto.khachHangId(), tenKhachHang);
    }
}
