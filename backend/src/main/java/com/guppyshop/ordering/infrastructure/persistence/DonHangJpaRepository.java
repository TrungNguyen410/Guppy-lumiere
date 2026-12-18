package com.guppyshop.ordering.infrastructure.persistence;

import com.guppyshop.ordering.domain.model.DonHang;
import com.guppyshop.ordering.domain.model.TrangThaiDon;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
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

    /** Điều kiện lọc dùng chung cho danh sách đơn và đếm đơn theo trạng thái. */
    String DIEU_KIEN_LOC = """
              (:mau is null
                   or lower(d.maDon) like :mau escape '\\'
                   or d.nguoiNhan.soDienThoai like :mau escape '\\'
                   or lower(d.nguoiNhan.hoTen) like :mau escape '\\')
              and (:khachHangId is null or d.khachHangId = :khachHangId)
              and (:chiVangLai = false or d.khachHangId is null)
              and (:chiThanhVien = false or d.khachHangId is not null)
              and (:thanhPho is null or d.nguoiNhan.thanhPho = :thanhPho)
              and (:tu is null or d.createdAt >= :tu)
              and (:den is null or d.createdAt < :den)
            """;

    @Query("select d from DonHang d where (:trangThai is null or d.trangThai = :trangThai) and " + DIEU_KIEN_LOC)
    Page<DonHang> timChoNhanVien(@Param("trangThai") TrangThaiDon trangThai, @Param("mau") String mau,
                                 @Param("khachHangId") Long khachHangId, @Param("chiVangLai") boolean chiVangLai,
                                 @Param("chiThanhVien") boolean chiThanhVien, @Param("thanhPho") String thanhPho,
                                 @Param("tu") LocalDateTime tu, @Param("den") LocalDateTime den, Pageable pageable);

    /** Cùng điều kiện lọc với danh sách, bỏ điều kiện trạng thái; mỗi dòng là [TrangThaiDon, Long]. */
    @Query("select d.trangThai, count(d) from DonHang d where " + DIEU_KIEN_LOC + " group by d.trangThai")
    List<Object[]> demTheoTrangThai(@Param("mau") String mau, @Param("khachHangId") Long khachHangId,
                                    @Param("chiVangLai") boolean chiVangLai, @Param("chiThanhVien") boolean chiThanhVien,
                                    @Param("thanhPho") String thanhPho, @Param("tu") LocalDateTime tu, @Param("den") LocalDateTime den);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DonHang d where d.maDon = :maDon")
    Optional<DonHang> khoaTheoMaDon(@Param("maDon") String maDon);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from DonHang d where d.id = :id")
    Optional<DonHang> khoaTheoId(@Param("id") Long id);
}
