import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { chuyenTrangThaiDon, layBaoHanhChoXuLy, xacNhanDaNhanTien, xuLyBaoHanh } from '@/entities/don-hang/api'
import { LUONG_TRANG_THAI, type TrangThaiDon, type XuLyBaoHanh } from '@/entities/don-hang/model'

export const KHOA_DON_NV = ['nv-don-hang']

/** Bước kế tiếp trên luồng chính; undefined khi đơn đã hoàn tất, hủy hoặc đang bảo hành. */
export function buocTiep(trangThai: TrangThaiDon): TrangThaiDon | undefined {
  const i = LUONG_TRANG_THAI.indexOf(trangThai)
  return i >= 0 ? LUONG_TRANG_THAI[i + 1] : undefined
}

/** Tên nút chuyển bước, đặt theo việc nhân viên làm ở trạng thái hiện tại. */
export const TEN_BUOC_TIEP: Partial<Record<TrangThaiDon, string>> = {
  CHO_XAC_NHAN: 'Xác nhận',
  DA_XAC_NHAN: 'Đóng gói',
  DANG_DONG_GOI: 'Giao đi',
  DANG_GIAO: 'Đã giao',
}

/** Thao tác của nhân viên trên đơn; xong việc nào cũng tải lại danh sách, số đếm và chi tiết đơn. */
export function useThaoTacDon() {
  const queryClient = useQueryClient()
  const lamMoi = () => queryClient.invalidateQueries({ queryKey: KHOA_DON_NV })

  const baoHanh = useQuery({ queryKey: [...KHOA_DON_NV, 'bao-hanh'], queryFn: layBaoHanhChoXuLy })
  const chuyen = useMutation({
    mutationFn: ({ id, trangThai, ghiChu }: { id: number; trangThai: TrangThaiDon; ghiChu?: string }) => chuyenTrangThaiDon(id, trangThai, ghiChu),
    onSuccess: lamMoi,
  })
  const nhanTien = useMutation({ mutationFn: (id: number) => xacNhanDaNhanTien(id), onSuccess: lamMoi })
  const xuLy = useMutation({
    mutationFn: ({ id, ketQua }: { id: number; ketQua: XuLyBaoHanh }) => xuLyBaoHanh(id, ketQua),
    onSuccess: lamMoi,
  })

  return { baoHanh, chuyen, nhanTien, xuLy }
}
