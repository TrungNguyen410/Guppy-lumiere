package com.guppyshop.identity.domain.model;

import com.guppyshop.common.domain.BaseEntity;
import com.guppyshop.common.domain.DiaGioiHanhChinh;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Một địa chỉ trong sổ địa chỉ của khách hàng. */
@Getter
@Entity
@Table(name = "dia_chi")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DiaChi extends BaseEntity {

    @Column(name = "khach_hang_id", nullable = false, updatable = false)
    private Long khachHangId;

    @Column(name = "ho_ten_nhan", nullable = false)
    private String hoTenNhan;

    @Column(name = "so_dien_thoai", nullable = false)
    private String soDienThoai;

    /** Số nhà, tên đường. */
    @Column(name = "dia_chi", nullable = false)
    private String diaChi;

    /** Phường/xã theo địa giới mới; null với địa chỉ lưu trước 01/07/2025 chưa cập nhật. */
    @Column(name = "phuong_xa")
    private String phuongXa;

    @Column(name = "thanh_pho", nullable = false)
    private String thanhPho;

    @Column(name = "mac_dinh", nullable = false)
    private boolean macDinh;

    public DiaChi(Long khachHangId, String hoTenNhan, String soDienThoai, String diaChi, String phuongXa, String thanhPho) {
        this.khachHangId = khachHangId;
        capNhat(hoTenNhan, soDienThoai, diaChi, phuongXa, thanhPho);
    }

    public final void capNhat(String hoTenNhan, String soDienThoai, String diaChi, String phuongXa, String thanhPho) {
        DiaGioiHanhChinh.kiemTra(thanhPho, phuongXa);
        this.hoTenNhan = hoTenNhan;
        this.soDienThoai = soDienThoai;
        this.diaChi = diaChi;
        this.phuongXa = phuongXa;
        this.thanhPho = thanhPho;
    }

    /** Cùng người nhận và cùng nơi giao thì coi là một địa chỉ, không lưu thêm. */
    public boolean trungVoi(String hoTenNhan, String soDienThoai, String diaChi, String phuongXa, String thanhPho) {
        return this.hoTenNhan.equalsIgnoreCase(hoTenNhan) && this.soDienThoai.equals(soDienThoai)
                && this.diaChi.equalsIgnoreCase(diaChi) && phuongXa.equals(this.phuongXa) && this.thanhPho.equals(thanhPho);
    }

    public void datMacDinh(boolean macDinh) {
        this.macDinh = macDinh;
    }
}
