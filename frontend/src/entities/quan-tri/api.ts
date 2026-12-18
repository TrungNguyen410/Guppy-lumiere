import { axiosClient } from '@/shared/api/axiosClient'
import type { ApiResponse, PageResponse } from '@/shared/types/ApiResponse'
import type { TrangThaiDon } from '@/entities/don-hang/model'
import type { BoLocSanPham, DongCa, HoaTiet, LoaiPhuKien, SanPhamChiTiet, SanPhamTomTat, DonViBan, GioiTinh, KieuDuoi, NhanSanPham } from '@/entities/san-pham/model'

export interface DiemDoanhThu {
  ngay: string
  nhan: string
  doanhThu: number
}

/** Khớp ThongKeDto của backend. */
export interface ThongKe {
  ngay: string
  doanhThuHomNay: number
  doanhThuHomQua: number
  tangTruongPhanTram: number | null
  doanhThu7Ngay: DiemDoanhThu[]
  tongDoanhThu7Ngay: number
  donChoXacNhan: number
  donTheoTrangThai: { trangThai: TrangThaiDon; soDon: number }[]
  tongCaTon: number
  soLoDangNuoi: number
  haoHutThangNay: number
  tiLeHaoHutPhanTram: number
  dongBanChay: { tenDong: string; daBan: number }[]
  donMoiNhat: { maDon: string; hoTen: string; thanhPho: string; tongTien: number; trangThai: TrangThaiDon; taoLuc: string }[]
}

export async function layThongKe(): Promise<ThongKe> {
  const { data } = await axiosClient.get<ApiResponse<ThongKe>>('/admin/thong-ke')
  return data.duLieu
}

export type DonViThoiGian = 'NGAY' | 'THANG' | 'NAM'

/** Khớp DiemDoanhThuDto: doanhThu null là mốc chưa tới. */
export interface DiemBieuDo {
  nhan: string
  moTa: string
  tuNgay: string
  doanhThu: number | null
  soDon: number
}

/** Khớp BieuDoDoanhThuDto của backend. */
export interface BieuDoDoanhThu {
  donVi: DonViThoiGian
  tieuDe: string
  diem: DiemBieuDo[]
  tongDoanhThu: number
  tongSoDon: number
  tongKyTruoc: number | null
  tangTruongPhanTram: number | null
}

/** thang dạng yyyy-MM. */
export async function layDoanhThuTheoNgay(thang: string): Promise<BieuDoDoanhThu> {
  const { data } = await axiosClient.get<ApiResponse<BieuDoDoanhThu>>('/admin/thong-ke/doanh-thu/ngay', { params: { thang } })
  return data.duLieu
}

export async function layDoanhThuTheoThang(nam: number): Promise<BieuDoDoanhThu> {
  const { data } = await axiosClient.get<ApiResponse<BieuDoDoanhThu>>('/admin/thong-ke/doanh-thu/thang', { params: { nam } })
  return data.duLieu
}

export async function layDoanhThuTheoNam(): Promise<BieuDoDoanhThu> {
  const { data } = await axiosClient.get<ApiResponse<BieuDoDoanhThu>>('/admin/thong-ke/doanh-thu/nam')
  return data.duLieu
}

export type KhoangXepHang = 'NGAY_30' | 'NGAY_90' | 'NGAY_365' | 'TAT_CA'

export const NHAN_KHOANG_XEP_HANG: Record<KhoangXepHang, string> = {
  NGAY_30: '30 ngày',
  NGAY_90: '90 ngày',
  NGAY_365: '12 tháng',
  TAT_CA: 'Từ trước tới nay',
}

/** Khớp KhachThanThietDto của backend. */
export interface KhachThanThiet {
  hang: number
  id: number
  hoTen: string
  email: string
  soDienThoai: string | null
  soDonHoanTat: number
  tongChiTieu: number
  lanMuaCuoi: string
  soVoucherConDung: number
}

export async function layKhachThanThiet(khoang: KhoangXepHang, gioiHan = 10): Promise<KhachThanThiet[]> {
  const { data } = await axiosClient.get<ApiResponse<KhachThanThiet[]>>('/admin/thong-ke/khach-than-thiet', { params: { khoang, gioiHan } })
  return data.duLieu
}

export interface LuuCaGuppy {
  loai: 'CA_GUPPY'
  ten: string
  moTa?: string
  nhan: NhanSanPham[]
  dongCaId: number
  kieuDuoi: KieuDuoi
  mauSac: string
  thuanChung: boolean
  kichThuoc: string
  tuoiTuan: number
  soConMoiLo: number
  nhietDoMin: number
  nhietDoMax: number
  phMin: number
  phMax: number
  doCung: string
  /** 0–90, áp cho mọi đơn vị bán. */
  phanTramGiam: number
  bangGia: { donVi: DonViBan; gioiTinh?: GioiTinh; gia: number }[]
}

export interface LuuPhuKien {
  loai: 'PHU_KIEN'
  ten: string
  moTa?: string
  nhan: NhanSanPham[]
  loaiPhuKien: LoaiPhuKien
  gia: number
  tonKho: number
  phanTramGiam: number
}

export type LuuSanPham = LuuCaGuppy | LuuPhuKien

export async function laySanPhamQuanTri(boLoc: BoLocSanPham): Promise<PageResponse<SanPhamTomTat>> {
  const { data } = await axiosClient.get<ApiResponse<PageResponse<SanPhamTomTat>>>('/admin/san-pham', { params: boLoc })
  return data.duLieu
}

export async function layChiTietQuanTri(id: number): Promise<SanPhamChiTiet> {
  const { data } = await axiosClient.get<ApiResponse<SanPhamChiTiet>>(`/admin/san-pham/${id}`)
  return data.duLieu
}

export async function taoSanPham(duLieu: LuuSanPham): Promise<void> {
  await axiosClient.post('/admin/san-pham', duLieu)
}

export async function suaSanPham(id: number, duLieu: LuuSanPham): Promise<void> {
  await axiosClient.put(`/admin/san-pham/${id}`, duLieu)
}

export async function ngungBanSanPham(id: number): Promise<void> {
  await axiosClient.delete(`/admin/san-pham/${id}`)
}

export async function moBanSanPham(id: number): Promise<void> {
  await axiosClient.put(`/admin/san-pham/${id}/mo-ban`)
}

export type LuuDongCa = Omit<DongCa, 'id' | 'hoaTiet'> & { hoaTiet: HoaTiet }

export async function taoDongCa(duLieu: LuuDongCa): Promise<void> {
  await axiosClient.post('/admin/dong-ca', duLieu)
}

export async function suaDongCa(id: number, duLieu: LuuDongCa): Promise<void> {
  await axiosClient.put(`/admin/dong-ca/${id}`, duLieu)
}

export async function xoaDongCa(id: number): Promise<void> {
  await axiosClient.delete(`/admin/dong-ca/${id}`)
}

export interface MaGiamGia {
  id: number
  ma: string
  phanTram: number
  ngayBatDau: string
  ngayHetHan: string
  soLuotToiDa: number | null
  soLuotDaDung: number
  kichHoat: boolean
  /** Voucher tặng riêng: khách được tặng. Null với mã chung. */
  khachHangId: number | null
  tenKhachHang: string | null
}

export type LuuMaGiamGia = Omit<MaGiamGia, 'id' | 'soLuotDaDung' | 'khachHangId' | 'tenKhachHang'>

/** Tặng một voucher dùng một lần cho khách; mã do hệ thống sinh (VIP-xxxxxx). */
export async function tangVoucher(khachHangId: number, duLieu: { phanTram: number; soNgay: number }): Promise<MaGiamGia> {
  const { data } = await axiosClient.post<ApiResponse<MaGiamGia>>(`/admin/khach-hang/${khachHangId}/voucher`, duLieu)
  return data.duLieu
}

export async function layMaGiamGia(): Promise<MaGiamGia[]> {
  const { data } = await axiosClient.get<ApiResponse<MaGiamGia[]>>('/admin/ma-giam-gia')
  return data.duLieu
}

export async function taoMaGiamGia(duLieu: LuuMaGiamGia): Promise<void> {
  await axiosClient.post('/admin/ma-giam-gia', duLieu)
}

export async function suaMaGiamGia(id: number, duLieu: LuuMaGiamGia): Promise<void> {
  await axiosClient.put(`/admin/ma-giam-gia/${id}`, duLieu)
}

export async function xoaMaGiamGia(id: number): Promise<void> {
  await axiosClient.delete(`/admin/ma-giam-gia/${id}`)
}

export interface NhanVien {
  id: number
  hoTen: string
  email: string
  soDienThoai: string | null
  kichHoat: boolean
}

export async function layNhanVien(): Promise<NhanVien[]> {
  const { data } = await axiosClient.get<ApiResponse<NhanVien[]>>('/admin/nhan-vien')
  return data.duLieu
}

export async function taoNhanVien(duLieu: { hoTen: string; email: string; soDienThoai: string; matKhau: string }): Promise<void> {
  await axiosClient.post('/admin/nhan-vien', duLieu)
}

export async function suaNhanVien(id: number, duLieu: { hoTen: string; soDienThoai: string; kichHoat: boolean; matKhauMoi?: string }): Promise<void> {
  await axiosClient.put(`/admin/nhan-vien/${id}`, duLieu)
}

export async function xoaNhanVien(id: number): Promise<void> {
  await axiosClient.delete(`/admin/nhan-vien/${id}`)
}

/** Khớp KhachHangQuanTriDto của backend. */
export interface KhachHangQuanTri {
  id: number
  hoTen: string
  email: string
  soDienThoai: string | null
  kichHoat: boolean
  lyDoKhoa: string | null
  ngayDangKy: string
  soDon: number
  soDonHoanTat: number
  soDonHuy: number
  tongChiTieu: number
  lanMuaCuoi: string | null
}

export interface DiaChiKhach {
  id: number
  hoTenNhan: string
  soDienThoai: string
  diaChi: string
  /** Null với địa chỉ lưu trước khi sáp nhập, cần khách cập nhật. */
  phuongXa: string | null
  thanhPho: string
  macDinh: boolean
}

export interface KhachHangChiTiet {
  thongTin: KhachHangQuanTri
  soDiaChi: DiaChiKhach[]
}

export async function layKhachHang(thamSo: { tuKhoa?: string; kichHoat?: boolean; trang?: number; kichThuoc?: number }): Promise<PageResponse<KhachHangQuanTri>> {
  const { data } = await axiosClient.get<ApiResponse<PageResponse<KhachHangQuanTri>>>('/admin/khach-hang', { params: thamSo })
  return data.duLieu
}

export async function layChiTietKhachHang(id: number): Promise<KhachHangChiTiet> {
  const { data } = await axiosClient.get<ApiResponse<KhachHangChiTiet>>(`/admin/khach-hang/${id}`)
  return data.duLieu
}

export async function khoaKhachHang(id: number, lyDo: string): Promise<KhachHangQuanTri> {
  const { data } = await axiosClient.put<ApiResponse<KhachHangQuanTri>>(`/admin/khach-hang/${id}/khoa`, { lyDo })
  return data.duLieu
}

export async function moKhoaKhachHang(id: number): Promise<KhachHangQuanTri> {
  const { data } = await axiosClient.put<ApiResponse<KhachHangQuanTri>>(`/admin/khach-hang/${id}/mo-khoa`)
  return data.duLieu
}
