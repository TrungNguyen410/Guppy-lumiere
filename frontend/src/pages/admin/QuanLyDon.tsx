import { Columns3, List } from 'lucide-react'
import { useSearchParams } from 'react-router-dom'
import { usePhienStore } from '@/entities/nguoi-dung/phien'
import { cn } from '@/shared/lib/cn'
import { TieuDeQuanTri } from '@/shared/ui/TieuDe'
import { BangDonHang } from '@/widgets/BangDonHang'
import { DanhSachDonQuanTri } from '@/widgets/DanhSachDonQuanTri'

const CHE_DO = [
  { ma: 'bang', nhan: 'Bảng xử lý', icon: Columns3 },
  { ma: 'danh-sach', nhan: 'Danh sách', icon: List },
] as const

export function QuanLyDon() {
  const [thamSo, setThamSo] = useSearchParams()
  const laAdmin = usePhienStore((s) => s.phien?.vaiTro === 'ADMIN')
  const tuKhoa = thamSo.get('tuKhoa') ?? ''
  const cheDo = thamSo.get('xem') === 'danh-sach' ? 'danh-sach' : 'bang'
  return (
    <div>
      <TieuDeQuanTri
        nhanPhu="Xử lý đơn"
        tieuDe={cheDo === 'bang' ? 'Bảng đơn hàng' : 'Danh sách đơn hàng'}
        moTa={
          cheDo === 'danh-sach'
            ? 'Lọc theo trạng thái, loại khách, thành phố và ngày đặt. Bấm mã đơn để xem chi tiết.'
            : tuKhoa
              ? `Kết quả tìm kiếm cho "${tuKhoa}".`
              : 'Chờ xác nhận → Đã xác nhận → Đang đóng gói → Đang giao → Hoàn tất. Hủy được ở Chờ xác nhận, Đã xác nhận và Đang giao, phải ghi lý do.'
        }
      >
        <div role="tablist" aria-label="Kiểu xem" className="flex rounded-full border border-white/10 p-1">
          {CHE_DO.map((c) => (
            <button
              key={c.ma}
              role="tab"
              type="button"
              aria-selected={cheDo === c.ma}
              onClick={() => {
                const moi = new URLSearchParams(tuKhoa ? { tuKhoa } : {})
                if (c.ma === 'danh-sach') moi.set('xem', 'danh-sach')
                setThamSo(moi)
              }}
              className={cn('flex cursor-pointer items-center gap-2 rounded-full px-4 py-1.5 text-sm transition', cheDo === c.ma ? 'bg-aqua/15 text-white' : 'text-slate-400 hover:text-white')}
            >
              <c.icon className="h-4 w-4" /> {c.nhan}
            </button>
          ))}
        </div>
      </TieuDeQuanTri>
      {cheDo === 'bang' ? <BangDonHang tuKhoa={tuKhoa} /> : <DanhSachDonQuanTri laAdmin={laAdmin} />}
    </div>
  )
}
