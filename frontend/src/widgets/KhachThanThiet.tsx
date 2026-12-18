import { keepPreviousData, useQuery } from '@tanstack/react-query'
import { Crown, Gift } from 'lucide-react'
import { useState } from 'react'
import { Link } from 'react-router-dom'
import { layKhachThanThiet, NHAN_KHOANG_XEP_HANG, type KhachThanThiet, type KhoangXepHang } from '@/entities/quan-tri/api'
import { ModalTangVoucher } from '@/features/tang-voucher/ModalTangVoucher'
import { cn } from '@/shared/lib/cn'
import { DUONG_DAN } from '@/shared/lib/duongDan'
import { formatNgay } from '@/shared/lib/formatNgay'
import { formatTien } from '@/shared/lib/formatTien'
import { Badge } from '@/shared/ui/Badge'
import { Button } from '@/shared/ui/Button'
import { BaoLoi, DangTai } from '@/shared/ui/TrangThaiDuLieu'

function Hang({ hang }: { hang: number }) {
  return (
    <span
      className={cn(
        'grid h-7 w-7 place-items-center rounded-full text-xs font-semibold tabular-nums',
        hang <= 3 ? 'bg-sun/15 text-sun ring-1 ring-sun/40' : 'bg-white/5 text-slate-400',
      )}
      aria-label={`Hạng ${hang}`}
    >
      {hang}
    </span>
  )
}

function SoVoucher({ so }: { so: number }) {
  return so > 0 ? <Badge mau="orchid">{so} chưa dùng</Badge> : <span className="text-xs text-slate-600">—</span>
}

const KHOANG: KhoangXepHang[] = ['NGAY_30', 'NGAY_90', 'NGAY_365', 'TAT_CA']
const SO_DONG = [10, 20, 50]

/** Bảng xếp hạng đầy đủ ở trang Khách hàng: chọn khoảng thời gian, số khách, tặng voucher từng người. */
export function BangKhachThanThiet({ moHoSo }: { moHoSo: (id: number) => void }) {
  const [khoang, setKhoang] = useState<KhoangXepHang>('NGAY_365')
  const [gioiHan, setGioiHan] = useState(10)
  const [tangCho, setTangCho] = useState<KhachThanThiet | null>(null)
  const danhSach = useQuery({
    queryKey: ['khach-than-thiet', khoang, gioiHan],
    queryFn: () => layKhachThanThiet(khoang, gioiHan),
    placeholderData: keepPreviousData,
  })

  return (
    <div>
      <div className="flex flex-wrap items-center gap-2">
        <span className="text-sm text-slate-400">Chi tiêu trong</span>
        {KHOANG.map((k) => (
          <button
            key={k}
            type="button"
            onClick={() => setKhoang(k)}
            aria-pressed={khoang === k}
            className={cn(
              'cursor-pointer rounded-full border px-3 py-1 text-xs transition',
              khoang === k ? 'border-aqua/60 bg-aqua/15 text-aqua' : 'border-white/10 text-slate-300 hover:border-white/30',
            )}
          >
            {NHAN_KHOANG_XEP_HANG[k]}
          </button>
        ))}
        <label className="ml-auto flex items-center gap-2 text-sm text-slate-400">
          Hiện
          <select
            value={gioiHan}
            onChange={(su) => setGioiHan(Number(su.target.value))}
            className="cursor-pointer rounded-xl border border-white/10 bg-white/5 px-2 py-1 text-sm text-white [color-scheme:dark]"
          >
            {SO_DONG.map((n) => (
              <option key={n} value={n}>
                Top {n}
              </option>
            ))}
          </select>
        </label>
      </div>
      <p className="mt-3 text-xs text-slate-500">
        Xếp theo tiền đã chi trên đơn giao xong (đã trừ tiền hoàn), bằng nhau thì nhiều đơn hơn đứng trước. Chỉ tính tài khoản đang hoạt động.
      </p>
      <div className={cn('mt-4 transition-opacity', danhSach.isPlaceholderData && 'opacity-50')}>
        {danhSach.isPending ? (
          <DangTai />
        ) : danhSach.isError ? (
          <BaoLoi loi={danhSach.error} thuLai={() => danhSach.refetch()} />
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full min-w-[540px] text-sm">
              <thead>
                <tr className="text-left text-xs text-slate-500">
                  <th className="w-10 py-2 pr-4 font-medium">Hạng</th>
                  <th className="py-2 pr-4 font-medium">Khách hàng</th>
                  <th className="py-2 pr-4 text-right font-medium" title="Số đơn đã giao xong">Đơn</th>
                  <th className="py-2 pr-4 text-right font-medium">Chi tiêu</th>
                  <th className="py-2 pr-4 font-medium">Mua gần nhất</th>
                  <th className="py-2 pr-4 font-medium">Voucher</th>
                  <th className="py-2" />
                </tr>
              </thead>
              <tbody>
                {danhSach.data.map((k) => (
                  <tr key={k.id} className="border-t border-white/5 hover:bg-white/[.025]">
                    <td className="py-2.5 pr-4">
                      <Hang hang={k.hang} />
                    </td>
                    <td className="w-full max-w-0 py-2.5 pr-4">
                      <button type="button" onClick={() => moHoSo(k.id)} className="block max-w-full cursor-pointer text-left">
                        <p className="truncate font-medium text-white hover:text-aqua">{k.hoTen}</p>
                        <p className="truncate text-xs text-slate-500">
                          {k.email}
                          {k.soDienThoai && ` · ${k.soDienThoai}`}
                        </p>
                      </button>
                    </td>
                    <td className="py-2.5 pr-4 text-right tabular-nums">{k.soDonHoanTat}</td>
                    <td className="py-2.5 pr-4 text-right font-semibold whitespace-nowrap tabular-nums">{formatTien(k.tongChiTieu)}</td>
                    <td className="py-2.5 pr-4 whitespace-nowrap text-slate-400">{formatNgay(k.lanMuaCuoi)}</td>
                    <td className="py-2.5 pr-4 whitespace-nowrap">
                      <SoVoucher so={k.soVoucherConDung} />
                    </td>
                    <td className="py-2.5 text-right">
                      <Button coNut="nho" kieu="vien" onClick={() => setTangCho(k)}>
                        <Gift className="h-3.5 w-3.5" /> Tặng voucher
                      </Button>
                    </td>
                  </tr>
                ))}
                {danhSach.data.length === 0 && (
                  <tr>
                    <td colSpan={7} className="border-t border-white/5 py-10 text-center text-slate-500">
                      Chưa có khách nào mua thành công trong khoảng này
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>
      <ModalTangVoucher khach={tangCho} khiDong={() => setTangCho(null)} />
    </div>
  )
}

/** Thẻ top 5 ở trang Tổng quan, tính 12 tháng gần nhất. */
export function TheKhachThanThiet() {
  const [tangCho, setTangCho] = useState<KhachThanThiet | null>(null)
  const danhSach = useQuery({ queryKey: ['khach-than-thiet', 'NGAY_365', 5], queryFn: () => layKhachThanThiet('NGAY_365', 5) })
  return (
    <div className="rounded-3xl border border-white/10 bg-white/[.03] p-6">
      <div className="flex items-start justify-between gap-3">
        <div>
          <p className="flex items-center gap-2 font-display font-semibold">
            <Crown className="h-4 w-4 text-sun" /> Khách thân thiết
          </p>
          <p className="text-xs text-slate-500">Chi tiêu 12 tháng gần nhất</p>
        </div>
        <Link to={`${DUONG_DAN.quanTriKhachHang}?tab=than-thiet`} className="text-xs text-aqua hover:underline">
          Xem tất cả
        </Link>
      </div>
      <div className="mt-4">
        {danhSach.isPending ? (
          <div className="h-48 animate-pulse rounded-2xl bg-white/[.03]" />
        ) : danhSach.isError ? (
          <BaoLoi loi={danhSach.error} thuLai={() => danhSach.refetch()} />
        ) : danhSach.data.length === 0 ? (
          <p className="py-10 text-center text-sm text-slate-500">Chưa có khách nào mua thành công trong 12 tháng</p>
        ) : (
          <ul className="divide-y divide-white/5">
            {danhSach.data.map((k) => (
              <li key={k.id} className="flex items-center gap-3 py-2.5">
                <Hang hang={k.hang} />
                <div className="min-w-0 flex-1">
                  <Link to={`${DUONG_DAN.quanTriKhachHang}?tab=than-thiet&id=${k.id}`} className="block truncate text-sm font-medium text-white hover:text-aqua">
                    {k.hoTen}
                  </Link>
                  <p className="text-xs text-slate-500">
                    {k.soDonHoanTat} đơn{k.soVoucherConDung > 0 && ` · ${k.soVoucherConDung} voucher chưa dùng`}
                  </p>
                </div>
                <span className="text-sm font-semibold tabular-nums">{formatTien(k.tongChiTieu)}</span>
                <button
                  type="button"
                  onClick={() => setTangCho(k)}
                  title={`Tặng voucher cho ${k.hoTen}`}
                  aria-label={`Tặng voucher cho ${k.hoTen}`}
                  className="grid h-8 w-8 cursor-pointer place-items-center rounded-full border border-white/10 text-slate-300 hover:border-orchid/60 hover:text-orchid"
                >
                  <Gift className="h-4 w-4" />
                </button>
              </li>
            ))}
          </ul>
        )}
      </div>
      <ModalTangVoucher khach={tangCho} khiDong={() => setTangCho(null)} />
    </div>
  )
}
