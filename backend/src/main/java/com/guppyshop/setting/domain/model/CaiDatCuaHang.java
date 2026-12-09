package com.guppyshop.setting.domain.model;

import com.guppyshop.common.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.regex.Pattern;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Thông tin hiển thị của cửa hàng: tên, logo, liên hệ. Bảng chỉ có đúng một dòng id = 1,
 * được tạo sẵn ở V8, nên entity không có hàm tạo công khai.
 */
@Getter
@Entity
@Table(name = "cai_dat_cua_hang")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CaiDatCuaHang {

    public static final long ID_DUY_NHAT = 1L;

    /** Khoảng 512 KB ảnh gốc sau khi mã hóa base64. */
    public static final int DO_DAI_LOGO_TOI_DA = 700_000;

    private static final Pattern MAU_LOGO =
            Pattern.compile("^data:image/(png|jpeg|webp|gif|svg\\+xml);base64,[A-Za-z0-9+/]+={0,2}$");

    @Id
    private Long id;

    @Column(name = "ten_cua_hang", nullable = false)
    private String tenCuaHang;

    @Column(name = "khau_hieu", nullable = false)
    private String khauHieu;

    @Column(name = "logo", columnDefinition = "mediumtext")
    private String logo;

    @Column(name = "hotline", nullable = false)
    private String hotline;

    @Column(name = "email_lien_he", nullable = false)
    private String emailLienHe;

    @Column(name = "dia_chi", nullable = false)
    private String diaChi;

    @Column(name = "gio_mo_cua", nullable = false)
    private String gioMoCua;

    @Column(name = "facebook_url")
    private String facebookUrl;

    @Column(name = "updated_at", nullable = false, insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public void capNhatThongTin(String tenCuaHang, String khauHieu, String hotline, String emailLienHe,
                                String diaChi, String gioMoCua, String facebookUrl) {
        this.tenCuaHang = tenCuaHang;
        this.khauHieu = khauHieu;
        this.hotline = hotline;
        this.emailLienHe = emailLienHe;
        this.diaChi = diaChi;
        this.gioMoCua = gioMoCua;
        this.facebookUrl = facebookUrl;
    }

    /** Null là bỏ logo, giao diện quay về biểu tượng mặc định. */
    public void doiLogo(String logo) {
        if (logo != null) {
            if (logo.length() > DO_DAI_LOGO_TOI_DA) {
                throw new BusinessException("Logo quá lớn, chọn ảnh dưới 512 KB");
            }
            if (!MAU_LOGO.matcher(logo).matches()) {
                throw new BusinessException("Logo phải là ảnh PNG, JPG, WEBP, GIF hoặc SVG");
            }
        }
        this.logo = logo;
    }
}
