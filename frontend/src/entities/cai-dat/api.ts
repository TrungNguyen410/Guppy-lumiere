import { useQuery } from '@tanstack/react-query'
import { axiosClient } from '@/shared/api/axiosClient'
import type { ApiResponse } from '@/shared/types/ApiResponse'

/** Khớp CaiDatCuaHangDto của backend. */
export interface CaiDatCuaHang {
  tenCuaHang: string
  khauHieu: string
  /** Data URL của ảnh; null là dùng biểu tượng mặc định. */
  logo: string | null
  hotline: string
  emailLienHe: string
  diaChi: string
  gioMoCua: string
  facebookUrl: string | null
}

/** Hiện ngay khi trang vừa mở, trước khi API trả về, để đầu trang không bị nhảy. */
export const CAI_DAT_MAC_DINH: CaiDatCuaHang = {
  tenCuaHang: 'Guppy Lumière',
  khauHieu: 'Cá bảy màu thuần chủng',
  logo: null,
  hotline: '0909 000 777',
  emailLienHe: 'lienhe@guppylumiere.vn',
  diaChi: '123 Nguyễn Văn Cừ, Q.5, TP.HCM',
  gioMoCua: '8:00 – 21:00 mỗi ngày',
  facebookUrl: null,
}

export const KHOA_CAI_DAT = ['cai-dat']

export async function layCaiDat(): Promise<CaiDatCuaHang> {
  const { data } = await axiosClient.get<ApiResponse<CaiDatCuaHang>>('/cai-dat')
  return data.duLieu
}

export async function luuCaiDat(duLieu: CaiDatCuaHang): Promise<CaiDatCuaHang> {
  const { data } = await axiosClient.put<ApiResponse<CaiDatCuaHang>>('/admin/cai-dat', duLieu)
  return data.duLieu
}

export const useCaiDat = () => useQuery({ queryKey: KHOA_CAI_DAT, queryFn: layCaiDat, staleTime: 5 * 60_000, placeholderData: CAI_DAT_MAC_DINH })
