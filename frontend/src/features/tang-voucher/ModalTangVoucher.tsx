import { useMutation, useQueryClient } from '@tanstack/react-query'
import { Check, Copy, Gift } from 'lucide-react'
import { useState } from 'react'
import { tangVoucher, type MaGiamGia } from '@/entities/quan-tri/api'
import { chepVanBan } from '@/shared/lib/chepVanBan'
import { cn } from '@/shared/lib/cn'
import { formatNgay } from '@/shared/lib/formatNgay'
import { Button } from '@/shared/ui/Button'
import { Input, Truong } from '@/shared/ui/Input'
import { Modal } from '@/shared/ui/Modal'
import { LoiThaoTac } from '@/shared/ui/TrangThaiDuLieu'

const MUC_GIAM = [5, 10, 15, 20]
const SO_NGAY = [7, 30, 90]

interface Props {
  khach: { id: number; hoTen: string } | null
  khiDong: () => void
}

function NutChon({ dangChon, onClick, children }: { dangChon: boolean; onClick: () => void; children: string }) {
  return (
    <button
      type="button"
      onClick={onClick}
      aria-pressed={dangChon}
      className={cn(
        'cursor-pointer rounded-full border px-3 py-1 text-xs transition',
        dangChon ? 'border-aqua/60 bg-aqua/15 text-aqua' : 'border-white/10 text-slate-300 hover:border-white/30',
      )}
    >
      {children}
    </button>
  )
}

function DaTang({ voucher, khiDong }: { voucher: MaGiamGia; khiDong: () => void }) {
  const [daChep, setDaChep] = useState(false)
  return (
    <div className="space-y-4 text-sm">
      <div className="rounded-2xl border border-kelp/30 bg-kelp/10 p-4 text-center">
        <p className="text-slate-300">
          Đã tặng <b className="text-white">{voucher.tenKhachHang}</b> voucher giảm {voucher.phanTram}%
        </p>
        <p className="mt-3 font-mono text-2xl font-semibold tracking-widest text-white">{voucher.ma}</p>
        <p className="mt-2 text-xs text-slate-400">
          Dùng 1 lần, hạn đến {formatNgay(voucher.ngayHetHan)}. Khách thấy mã ở mục Voucher trong tài khoản và khi thanh toán.
        </p>
      </div>
      <div className="flex gap-2">
        <Button
          kieu="vien"
          className="flex-1"
          onClick={async () => {
            if (await chepVanBan(voucher.ma)) setDaChep(true)
          }}
        >
          {daChep ? <Check className="h-4 w-4" /> : <Copy className="h-4 w-4" />}
          {daChep ? 'Đã chép mã' : 'Chép mã'}
        </Button>
        <Button className="flex-1" onClick={khiDong}>
          Xong
        </Button>
      </div>
    </div>
  )
}

/** Tặng một voucher riêng cho khách thân thiết: chỉ tài khoản đó dùng được, một lần. */
export function ModalTangVoucher({ khach, khiDong }: Props) {
  const queryClient = useQueryClient()
  const [phanTram, setPhanTram] = useState(10)
  const [soNgay, setSoNgay] = useState(30)
  const tang = useMutation({
    mutationFn: () => tangVoucher(khach!.id, { phanTram, soNgay }),
    onSuccess: () =>
      Promise.all([
        queryClient.invalidateQueries({ queryKey: ['khach-than-thiet'] }),
        queryClient.invalidateQueries({ queryKey: ['ma-giam-gia'] }),
      ]),
  })
  const dong = () => {
    tang.reset()
    setPhanTram(10)
    setSoNgay(30)
    khiDong()
  }
  const hopLe = phanTram >= 1 && phanTram <= 100 && soNgay >= 1 && soNgay <= 365

  return (
    <Modal mo={khach !== null} khiDoi={(mo) => !mo && dong()} tieuDe={tang.data ? 'Đã tặng voucher' : `Tặng voucher cho ${khach?.hoTen ?? ''}`}>
      {tang.data ? (
        <DaTang voucher={tang.data} khiDong={dong} />
      ) : (
        <form
          className="space-y-4"
          onSubmit={(su) => {
            su.preventDefault()
            if (hopLe) tang.mutate()
          }}
        >
          <Truong nhan="Giảm (%)" goiY="1–100">
            <div className="flex items-center gap-2">
              <Input type="number" min={1} max={100} required value={phanTram} onChange={(su) => setPhanTram(Number(su.target.value))} className="w-24" />
              {MUC_GIAM.map((m) => (
                <NutChon key={m} dangChon={phanTram === m} onClick={() => setPhanTram(m)}>{`${m}%`}</NutChon>
              ))}
            </div>
          </Truong>
          <Truong nhan="Dùng được trong (ngày)" goiY="1–365, tính từ bây giờ">
            <div className="flex items-center gap-2">
              <Input type="number" min={1} max={365} required value={soNgay} onChange={(su) => setSoNgay(Number(su.target.value))} className="w-24" />
              {SO_NGAY.map((n) => (
                <NutChon key={n} dangChon={soNgay === n} onClick={() => setSoNgay(n)}>{`${n} ngày`}</NutChon>
              ))}
            </div>
          </Truong>
          <p className="text-xs text-slate-400">Hệ thống tự sinh mã dạng VIP-XXXXXX. Mã chỉ dùng được 1 lần và chỉ khi khách đăng nhập đúng tài khoản này.</p>
          <LoiThaoTac loi={tang.error} />
          <div className="flex gap-2">
            <Button kieu="vien" className="flex-1" onClick={dong}>
              Thôi
            </Button>
            <Button type="submit" className="flex-1" disabled={!hopLe || tang.isPending}>
              <Gift className="h-4 w-4" /> Tặng voucher
            </Button>
          </div>
        </form>
      )}
    </Modal>
  )
}
