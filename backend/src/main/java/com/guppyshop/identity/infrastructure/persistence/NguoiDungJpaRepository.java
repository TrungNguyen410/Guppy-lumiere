package com.guppyshop.identity.infrastructure.persistence;

import com.guppyshop.common.domain.PhanTrang;
import com.guppyshop.common.domain.Trang;
import com.guppyshop.identity.domain.model.KhachHang;
import com.guppyshop.identity.domain.model.NguoiDung;
import com.guppyshop.identity.domain.model.NhanVien;
import com.guppyshop.identity.domain.repository.NguoiDungRepository;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Spring Data tự hiện thực các phương thức của interface domain. */
interface NguoiDungJpaRepository extends JpaRepository<NguoiDung, Long>, NguoiDungRepository {

    @Override
    @Query("select n from NhanVien n order by n.id")
    List<NhanVien> timTatCaNhanVien();

    @Override
    @Query("select n from NhanVien n where n.id = :id")
    Optional<NhanVien> timNhanVienTheoId(@Param("id") Long id);

    @Override
    @Query("select k from KhachHang k where k.id = :id")
    Optional<KhachHang> timKhachHangTheoId(@Param("id") Long id);

    @Query("""
            select k from KhachHang k
            where (:kichHoat is null or k.kichHoat = :kichHoat)
              and (:mau is null
                   or lower(k.hoTen) like :mau escape '\\'
                   or lower(k.email) like :mau escape '\\'
                   or k.soDienThoai like :mau escape '\\')
            """)
    Page<KhachHang> timKhachHangTheoTrang(@Param("mau") String mau, @Param("kichHoat") Boolean kichHoat, Pageable pageable);

    @Override
    default Trang<KhachHang> timKhachHang(String tuKhoa, Boolean kichHoat, PhanTrang phanTrang) {
        String mau = null;
        if (tuKhoa != null && !tuKhoa.isBlank()) {
            // Thoát ký tự đặc biệt của LIKE để từ khóa "%" không khớp mọi dòng
            mau = "%" + tuKhoa.strip().toLowerCase(Locale.ROOT)
                    .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        }
        Page<KhachHang> trang = timKhachHangTheoTrang(mau, kichHoat,
                PageRequest.of(phanTrang.trang(), phanTrang.kichThuoc(), Sort.by(Sort.Direction.DESC, "id")));
        return new Trang<>(trang.getContent(), trang.getNumber(), trang.getSize(), trang.getTotalElements());
    }
}
