export type VaiTro = 'KHACH_HANG' | 'NHAN_VIEN' | 'ADMIN'

/** Khớp PhienDangNhapDto của backend. */
export interface PhienDangNhap {
  token: string
  hoTen: string
  email: string
  vaiTro: VaiTro
}

export interface DangKy {
  hoTen: string
  email: string
  soDienThoai: string
  matKhau: string
}

export type NhaCungCapMangXaHoi = 'GOOGLE' | 'FACEBOOK'

/** Mã công khai để hiện nút; null là cửa hàng chưa cấu hình. */
export interface CauHinhMangXaHoi {
  googleClientId: string | null
  facebookAppId: string | null
}

export interface HoSo {
  id: number
  hoTen: string
  email: string
  soDienThoai: string | null
}

/** Khớp TongQuanKhachHangDto: thông tin và số liệu mua hàng của khách đang đăng nhập. */
export interface TongQuanKhachHang {
  hoTen: string
  email: string
  soDienThoai: string | null
  ngayDangKy: string
  coMatKhau: boolean
  lienKet: NhaCungCapMangXaHoi[]
  soDon: number
  soDonHoanTat: number
  soDonHuy: number
  tongChiTieu: number
  lanMuaCuoi: string | null
  soDiaChi: number
}

export interface DiaChi {
  id: number
  hoTenNhan: string
  soDienThoai: string
  diaChi: string
  thanhPho: string
  macDinh: boolean
}

export type LuuDiaChi = Omit<DiaChi, 'id'>

export const THANH_PHO_GIAO = ['TP. Hồ Chí Minh', 'Hà Nội', 'Đà Nẵng'] as const

export const laNhanSu = (vaiTro?: VaiTro) => vaiTro === 'NHAN_VIEN' || vaiTro === 'ADMIN'
