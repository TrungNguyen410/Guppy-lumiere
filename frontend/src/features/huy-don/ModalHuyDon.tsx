import { useEffect, useState } from 'react'
import { LY_DO_HUY_MAU, type DonHang } from '@/entities/don-hang/model'
import { formatTien } from '@/shared/lib/formatTien'
import { Button } from '@/shared/ui/Button'
import { Textarea, Truong } from '@/shared/ui/Input'
import { Modal } from '@/shared/ui/Modal'
import { LoiThaoTac } from '@/shared/ui/TrangThaiDuLieu'

interface Props {
  don: DonHang | null
  dangHuy: boolean
  loi: unknown
  khiDong: () => void
  khiHuy: (lyDo: string) => void
}

/** Hủy đơn phía cửa hàng: bắt buộc lý do, ghi vào lịch sử đơn để khách tra cứu thấy. */
export function ModalHuyDon({ don, dangHuy, loi, khiDong, khiHuy }: Props) {
  const [lyDo, setLyDo] = useState('')
  useEffect(() => setLyDo(''), [don?.id])
  const daThu = don?.thanhToan?.trangThai === 'DA_THANH_TOAN'
  return (
    <Modal mo={don !== null} khiDoi={(mo) => !mo && khiDong()} tieuDe={`Hủy đơn · ${don?.maDon ?? ''}`}>
      <form
        className="space-y-4"
        onSubmit={(su) => {
          su.preventDefault()
          khiHuy(lyDo.trim())
        }}
      >
        <p className="text-sm text-slate-400">
          Cá trong đơn được trả lại lô nuôi{daThu && <>, khách được hoàn {formatTien(don?.thanhToan?.soTien ?? 0)}</>}. Thao tác này không hoàn tác được.
        </p>
        <div className="flex flex-wrap gap-2">
          {LY_DO_HUY_MAU.map((mau) => (
            <button key={mau} type="button" onClick={() => setLyDo(mau)} className="cursor-pointer rounded-full border border-white/10 px-3 py-1 text-xs text-slate-300 hover:border-coral/60">
              {mau}
            </button>
          ))}
        </div>
        <Truong nhan="Lý do hủy *">
          <Textarea required maxLength={255} value={lyDo} onChange={(su) => setLyDo(su.target.value)} placeholder="Ghi rõ để khách tra cứu đơn thấy được" />
        </Truong>
        <LoiThaoTac loi={loi} />
        <Button type="submit" kieu="nguyHiem" className="w-full" disabled={dangHuy || !lyDo.trim()}>
          {dangHuy ? 'Đang hủy…' : 'Xác nhận hủy đơn'}
        </Button>
      </form>
    </Modal>
  )
}
