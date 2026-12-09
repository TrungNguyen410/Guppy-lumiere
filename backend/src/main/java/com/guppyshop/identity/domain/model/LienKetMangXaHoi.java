package com.guppyshop.identity.domain.model;

import com.guppyshop.common.domain.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Gắn một tài khoản Google/Facebook với một khách hàng; không đổi sau khi tạo. */
@Getter
@Entity
@Table(name = "lien_ket_mang_xa_hoi")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LienKetMangXaHoi extends BaseEntity {

    @Column(name = "nguoi_dung_id", nullable = false, updatable = false)
    private Long nguoiDungId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "nha_cung_cap", nullable = false, updatable = false)
    private NhaCungCapMangXaHoi nhaCungCap;

    @Column(name = "ma_ngoai", nullable = false, updatable = false)
    private String maNgoai;

    public LienKetMangXaHoi(Long nguoiDungId, NhaCungCapMangXaHoi nhaCungCap, String maNgoai) {
        this.nguoiDungId = nguoiDungId;
        this.nhaCungCap = nhaCungCap;
        this.maNgoai = maNgoai;
    }
}
