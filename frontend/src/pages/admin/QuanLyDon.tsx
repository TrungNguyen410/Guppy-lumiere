import { usePhienStore } from '@/entities/nguoi-dung/phien'
import { TieuDeQuanTri } from '@/shared/ui/TieuDe'
import { DanhSachDonQuanTri } from '@/widgets/DanhSachDonQuanTri'

export function QuanLyDon() {
  const laAdmin = usePhienStore((s) => s.phien?.vaiTro === 'ADMIN')
  return (
    <div>
      <TieuDeQuanTri
        nhanPhu="Xử lý đơn"
        tieuDe="Đơn hàng"
        moTa="Chờ xác nhận → Đã xác nhận → Đang đóng gói → Đang giao → Hoàn tất. Hủy được ở Chờ xác nhận, Đã xác nhận và Đang giao, phải ghi lý do. Bấm mã đơn để xem chi tiết."
      />
      <DanhSachDonQuanTri laAdmin={laAdmin} />
    </div>
  )
}
