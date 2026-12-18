import { axiosClient } from '@/shared/api/axiosClient'
import type { ApiResponse, PageResponse } from '@/shared/types/ApiResponse'
import type { BoLocDonHang, DatHang, DonHang, KetQuaApMa, TrangThaiDon, ThanhToan, XuLyBaoHanh, YeuCauBaoHanh } from './model'

export async function datHang(duLieu: DatHang): Promise<DonHang> {
  const { data } = await axiosClient.post<ApiResponse<DonHang>>('/don-hang', duLieu)
  return data.duLieu
}

export async function traCuuDon(maDon: string, sdt: string): Promise<DonHang> {
  const { data } = await axiosClient.get<ApiResponse<DonHang>>('/don-hang/tra-cuu', { params: { maDon, sdt } })
  return data.duLieu
}

export async function khachHuyDon(maDon: string, soDienThoai: string): Promise<DonHang> {
  const { data } = await axiosClient.put<ApiResponse<DonHang>>(`/don-hang/${encodeURIComponent(maDon)}/huy`, { soDienThoai })
  return data.duLieu
}

export async function kiemTraMaGiamGia(ma: string, tamTinh: number): Promise<KetQuaApMa> {
  const { data } = await axiosClient.get<ApiResponse<KetQuaApMa>>('/ma-giam-gia/kiem-tra', { params: { ma, tamTinh } })
  return data.duLieu
}

export async function layDonChoNhanVien(thamSo: BoLocDonHang & { trang?: number; kichThuoc?: number }): Promise<PageResponse<DonHang>> {
  const { data } = await axiosClient.get<ApiResponse<PageResponse<DonHang>>>('/nv/don-hang', { params: thamSo })
  return data.duLieu
}

/** Số đơn mỗi trạng thái theo cùng bộ lọc (bỏ qua trangThai), để hiện trên các tab. */
export async function demDonTheoTrangThai(boLoc: Omit<BoLocDonHang, 'trangThai'>): Promise<{ trangThai: TrangThaiDon; soDon: number }[]> {
  const { data } = await axiosClient.get<ApiResponse<{ trangThai: TrangThaiDon; soDon: number }[]>>('/nv/don-hang/dem-trang-thai', { params: boLoc })
  return data.duLieu
}

export async function layChiTietDonNhanVien(maDon: string): Promise<DonHang> {
  const { data } = await axiosClient.get<ApiResponse<DonHang>>(`/nv/don-hang/ma/${encodeURIComponent(maDon)}`)
  return data.duLieu
}

/** Hủy đơn phải kèm ghiChu là lý do, backend từ chối nếu thiếu. */
export async function chuyenTrangThaiDon(id: number, trangThai: TrangThaiDon, ghiChu?: string): Promise<DonHang> {
  const { data } = await axiosClient.put<ApiResponse<DonHang>>(`/nv/don-hang/${id}/trang-thai`, { trangThai, ghiChu })
  return data.duLieu
}

/** Tải CSV theo bộ lọc hiện tại; trình duyệt lưu tệp bằng liên kết tạm. */
export async function xuatDonCsv(boLoc: BoLocDonHang): Promise<void> {
  const phanHoi = await axiosClient.get<Blob>('/admin/don-hang/xuat-csv', { params: boLoc, responseType: 'blob' })
  const tenTep = /filename="?([^";]+)"?/.exec(String(phanHoi.headers['content-disposition'] ?? ''))?.[1] ?? 'don-hang.csv'
  const duongDan = URL.createObjectURL(phanHoi.data)
  const lienKet = document.createElement('a')
  lienKet.href = duongDan
  lienKet.download = tenTep
  lienKet.click()
  URL.revokeObjectURL(duongDan)
}

export async function xacNhanDaNhanTien(id: number): Promise<ThanhToan> {
  const { data } = await axiosClient.put<ApiResponse<ThanhToan>>(`/nv/don-hang/${id}/thanh-toan`)
  return data.duLieu
}

export async function layLichSuDon(): Promise<PageResponse<DonHang>> {
  const { data } = await axiosClient.get<ApiResponse<PageResponse<DonHang>>>('/khach-hang/don-hang', { params: { kichThuoc: 50 } })
  return data.duLieu
}

export async function guiDanhGia(duLieu: { maDon: string; sanPhamId: number; soSao: number; noiDung?: string }): Promise<void> {
  await axiosClient.post('/danh-gia', duLieu)
}

export async function guiBaoHanh(duLieu: { maDon: string; moTa: string; duongDanVideo: string; soCaChet: number }): Promise<YeuCauBaoHanh> {
  const { data } = await axiosClient.post<ApiResponse<YeuCauBaoHanh>>('/bao-hanh', duLieu)
  return data.duLieu
}

export async function layBaoHanhCuaToi(): Promise<PageResponse<YeuCauBaoHanh>> {
  const { data } = await axiosClient.get<ApiResponse<PageResponse<YeuCauBaoHanh>>>('/khach-hang/bao-hanh', { params: { kichThuoc: 50 } })
  return data.duLieu
}

export async function layBaoHanhChoXuLy(): Promise<PageResponse<YeuCauBaoHanh>> {
  const { data } = await axiosClient.get<ApiResponse<PageResponse<YeuCauBaoHanh>>>('/nv/bao-hanh', { params: { chuaXuLy: true, kichThuoc: 100 } })
  return data.duLieu
}

export async function xuLyBaoHanh(id: number, ketQua: XuLyBaoHanh): Promise<YeuCauBaoHanh> {
  const { data } = await axiosClient.put<ApiResponse<YeuCauBaoHanh>>(`/nv/bao-hanh/${id}/xu-ly`, ketQua)
  return data.duLieu
}
