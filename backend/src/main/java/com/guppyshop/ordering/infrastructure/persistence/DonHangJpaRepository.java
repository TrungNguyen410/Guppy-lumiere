package com.guppyshop.ordering.infrastructure.persistence;

import com.guppyshop.ordering.domain.model.DonHang;
import com.guppyshop.ordering.domain.model.TrangThaiDon;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface DonHangJpaRepository extends JpaRepository<DonHang, Long> {

    boolean existsByMaDon(String maDon);

    Optional<DonHang> findByMaDon(String maDon);

    Page<DonHang> findByKhachHangId(Long khachHangId, Pageable pageable);

    @Query("""
            select d from DonHang d
            where (:trangThai is null or d.trangThai = :trangThai)
              and (:mau is null
                   or lower(d.maDon) like :mau escape '\\'
                   or d.nguoiNhan.soDienThoai like :mau escape '\\'
                   or lower(d.nguoiNhan.hoTen) like :mau escape '\\')
              and (:khachHangId is null or d.khachHangId = :khachHangId)
              and (:chiVangLai = false or d.khachHangId is null)
              and (:chiThanhVien = false or d.khachHangId is not null)
              and (:thanhPho is null or d.nguoiNhan.thanhPho = :thanhPho)
              and (:tu is null or d.createdAt >= :tu)
              and (:den is null or d.createdAt < :den)
            """)
    Page<DonHang> timChoNhanVien(@Param("trangThai") TrangThaiDon trangThai, @Param("mau") String mau,
                                 @Param("khachHangId") Long khachHangId, @Param("chiVangLai") boolean chiVangLai,
                                 @Param("chiThanhVien") boolean chiThanhVien, @Param("thanhPho") String thanhPho,
                                 @Param("tu") LocalDateTime tu, @Param("den") LocalDateTime den, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DonHang d where d.maDon = :maDon")
    Optional<DonHang> khoaTheoMaDon(@Param("maDon") String maDon);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DonHang d where d.id = :id")
    Optional<DonHang> khoaTheoId(@Param("id") Long id);
}
