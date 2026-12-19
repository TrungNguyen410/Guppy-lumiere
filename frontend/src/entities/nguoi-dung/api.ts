import { axiosClient } from '@/shared/api/axiosClient'
import type { ApiResponse } from '@/shared/types/ApiResponse'
import type { CauHinhMangXaHoi, DangKy, DiaChi, HoSo, LuuDiaChi, NhaCungCapMangXaHoi, PhienDangNhap, PhuongXaTheoThanhPho, TongQuanKhachHang, VaiTro, VoucherCuaToi } from './model'

export async function dangNhap(tenDangNhap: string, matKhau: string): Promise<PhienDangNhap> {
  const { data } = await axiosClient.post<ApiResponse<PhienDangNhap>>('/auth/dang-nhap', { tenDangNhap, matKhau })
  return data.duLieu
}

export async function dangKy(duLieu: DangKy): Promise<PhienDangNhap> {
  const { data } = await axiosClient.post<ApiResponse<PhienDangNhap>>('/auth/dang-ky', duLieu)
  return data.duLieu
}

export async function layCauHinhMangXaHoi(): Promise<CauHinhMangXaHoi> {
  const { data } = await axiosClient.get<ApiResponse<CauHinhMangXaHoi>>('/auth/mang-xa-hoi/cau-hinh')
  return data.duLieu
}

/**
 * Gửi ID token Firebase nhận sau khi đăng nhập Google/Facebook; backend tự kiểm tra chữ ký của token.
 * maTruyCap là access token của nhà cung cấp, backend dùng để hỏi email khi ID token không có.
 */
export async function dangNhapMangXaHoi(
  nhaCungCap: NhaCungCapMangXaHoi,
  token: string,
  maTruyCap: string | null,
): Promise<PhienDangNhap> {
  const { data } = await axiosClient.post<ApiResponse<PhienDangNhap>>('/auth/mang-xa-hoi', { nhaCungCap, token, maTruyCap })
  return data.duLieu
}

export async function layHoSo(): Promise<HoSo> {
  const { data } = await axiosClient.get<ApiResponse<HoSo>>('/khach-hang/ho-so')
  return data.duLieu
}

export async function capNhatHoSo(duLieu: { hoTen: string; soDienThoai: string }): Promise<HoSo> {
  const { data } = await axiosClient.put<ApiResponse<HoSo>>('/khach-hang/ho-so', duLieu)
  return data.duLieu
}

export async function layTongQuanKhachHang(): Promise<TongQuanKhachHang> {
  const { data } = await axiosClient.get<ApiResponse<TongQuanKhachHang>>('/khach-hang/tong-quan')
  return data.duLieu
}

export async function laySoDiaChi(): Promise<DiaChi[]> {
  const { data } = await axiosClient.get<ApiResponse<DiaChi[]>>('/khach-hang/dia-chi')
  return data.duLieu
}

export async function themDiaChi(duLieu: LuuDiaChi): Promise<DiaChi> {
  const { data } = await axiosClient.post<ApiResponse<DiaChi>>('/khach-hang/dia-chi', duLieu)
  return data.duLieu
}

export async function suaDiaChi(id: number, duLieu: LuuDiaChi): Promise<DiaChi> {
  const { data } = await axiosClient.put<ApiResponse<DiaChi>>(`/khach-hang/dia-chi/${id}`, duLieu)
  return data.duLieu
}

export async function xoaDiaChi(id: number): Promise<void> {
  await axiosClient.delete(`/khach-hang/dia-chi/${id}`)
}

/** Danh sách cố định theo địa giới mới, không cần đăng nhập. */
export async function layPhuongXa(): Promise<PhuongXaTheoThanhPho> {
  const { data } = await axiosClient.get<ApiResponse<PhuongXaTheoThanhPho>>('/dia-gioi/phuong-xa')
  return data.duLieu
}

export async function layVoucherCuaToi(): Promise<VoucherCuaToi[]> {
  const { data } = await axiosClient.get<ApiResponse<VoucherCuaToi[]>>('/khach-hang/voucher')
  return data.duLieu
}

/** Khớp TaiKhoanDto: tài khoản đang đăng nhập, mọi vai trò. */
export interface TaiKhoan {
  id: number
  hoTen: string
  email: string
  soDienThoai: string | null
  vaiTro: VaiTro
  coMatKhau: boolean
}

export async function layTaiKhoan(): Promise<TaiKhoan> {
  const { data } = await axiosClient.get<ApiResponse<TaiKhoan>>('/tai-khoan')
  return data.duLieu
}

export async function capNhatTaiKhoan(duLieu: { hoTen: string; soDienThoai: string }): Promise<TaiKhoan> {
  const { data } = await axiosClient.put<ApiResponse<TaiKhoan>>('/tai-khoan', duLieu)
  return data.duLieu
}

export async function doiMatKhau(duLieu: { matKhauHienTai?: string; matKhauMoi: string }): Promise<void> {
  await axiosClient.put('/tai-khoan/mat-khau', duLieu)
}
