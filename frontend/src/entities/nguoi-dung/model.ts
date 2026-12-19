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

/** Cấu hình web của Firebase, đều là giá trị công khai. */
export interface CauHinhFirebase {
  apiKey: string
  authDomain: string
  projectId: string
}

/** firebase null là cửa hàng chưa bật đăng nhập Google/Facebook; nhaCungCap là các nút được bật. */
export interface CauHinhMangXaHoi {
  firebase: CauHinhFirebase | null
  nhaCungCap: NhaCungCapMangXaHoi[]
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
  /** Số nhà, tên đường (hoặc thôn, ấp). */
  diaChi: string
  /** Phường/xã theo địa giới sau sáp nhập 01/07/2025; null với địa chỉ lưu trước đó, cần khách cập nhật. */
  phuongXa: string | null
  thanhPho: string
  macDinh: boolean
}

export type LuuDiaChi = Omit<DiaChi, 'id' | 'phuongXa'> & { phuongXa: string }

export const THANH_PHO_GIAO = ['TP. Hồ Chí Minh', 'Hà Nội', 'Đà Nẵng'] as const

export type ThanhPhoGiao = (typeof THANH_PHO_GIAO)[number]

/** Danh sách phường/xã từng thành phố giao hàng, khớp GET /api/dia-gioi/phuong-xa. */
export type PhuongXaTheoThanhPho = Record<string, string[]>

/** Dòng địa chỉ đầy đủ: "12 Lê Lợi, Phường Sài Gòn, TP. Hồ Chí Minh". */
export function diaChiDayDu(dc: { diaChi: string; phuongXa?: string | null; thanhPho: string }): string {
  return [dc.diaChi, dc.phuongXa, dc.thanhPho].filter(Boolean).join(', ')
}

export type TinhTrangVoucher = 'CON_DUNG' | 'DA_DUNG' | 'HET_HAN' | 'DA_TAT'

/** Khớp VoucherCuaToiDto: voucher cửa hàng tặng riêng cho khách đang đăng nhập. */
export interface VoucherCuaToi {
  ma: string
  phanTram: number
  ngayBatDau: string
  ngayHetHan: string
  tinhTrang: TinhTrangVoucher
}

export const laNhanSu = (vaiTro?: VaiTro) => vaiTro === 'NHAN_VIEN' || vaiTro === 'ADMIN'
