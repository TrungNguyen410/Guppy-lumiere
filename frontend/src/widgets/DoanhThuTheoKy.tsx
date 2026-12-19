import { keepPreviousData, useQuery, type UseQueryResult } from '@tanstack/react-query'
import { BarChart3, Table2 } from 'lucide-react'
import { useState, type ReactNode } from 'react'
import { Bar, BarChart, CartesianGrid, Cell, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts'
import {
  layDoanhThuTheoNam,
  layDoanhThuTheoNgay,
  layDoanhThuTheoThang,
  type BieuDoDoanhThu,
  type DiemBieuDo,
} from '@/entities/quan-tri/api'
import { cn } from '@/shared/lib/cn'
import { formatTien } from '@/shared/lib/formatTien'
import { BaoLoi } from '@/shared/ui/TrangThaiDuLieu'

/** Một chuỗi số mỗi biểu đồ nên chỉ một màu; #0ea5e9 qua kiểm tra độ sáng và tương phản trên nền tối. */
const MAU_COT = '#0ea5e9'
const MAU_LUOI = 'rgb(255 255 255 / 0.07)'

/** Trục tung gọn: 500k, 2,5 tr, 1,2 tỷ. */
function soGon(so: number): string {
  const f = (x: number) => x.toLocaleString('vi-VN', { maximumFractionDigits: 1 })
  if (Math.abs(so) >= 1e9) return `${f(so / 1e9)} tỷ`
  if (Math.abs(so) >= 1e6) return `${f(so / 1e6)} tr`
  if (Math.abs(so) >= 1e3) return `${f(so / 1e3)}k`
  return String(so)
}

/** Vạch trục tung tròn số (bước 1, 2, 2,5 hoặc 5 × 10ⁿ), khoảng 4 khoảng chia. */
function vachChia(lonNhat: number): number[] {
  if (lonNhat <= 0) return [0]
  const tho = lonNhat / 4
  const mu = 10 ** Math.floor(Math.log10(tho))
  const buoc = [1, 2, 2.5, 5, 10].map((h) => h * mu).find((b) => b >= tho) ?? 10 * mu
  return Array.from({ length: Math.ceil(lonNhat / buoc) + 1 }, (_, i) => i * buoc)
}

function thangHienTai(): string {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
}

function homNayISO(): string {
  const d = new Date()
  return `${thangHienTai()}-${String(d.getDate()).padStart(2, '0')}`
}

const TEN_THU = ['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN']

/**
 * Bậc màu tuần tự một sắc độ (sky) cho nền tối: doanh thu càng cao ô càng sáng.
 * Chữ trên ô tối dùng màu sáng, trên ô sáng dùng màu tối để đủ tương phản.
 */
const BAC_MAU = [
  { nen: '#0c4a6e', chu: 'text-sky-50' },
  { nen: '#0369a1', chu: 'text-white' },
  { nen: '#0ea5e9', chu: 'text-[#04111f]' },
  { nen: '#7dd3fc', chu: 'text-[#04111f]' },
]

function bacCua(doanhThu: number, lonNhat: number): number {
  if (doanhThu <= 0 || lonNhat <= 0) return -1
  return Math.min(BAC_MAU.length - 1, Math.ceil((doanhThu / lonNhat) * BAC_MAU.length) - 1)
}

/** Lịch dạng lưới của một tháng, hàng là tuần (T2 → CN), chỉ có ô tới hôm nay. */
function LuoiNgay({ bieuDo }: { bieuDo: BieuDoDoanhThu }) {
  const diem = bieuDo.diem
  if (diem.length === 0) {
    return <p className="py-10 text-center text-sm text-slate-500">Tháng này chưa bắt đầu.</p>
  }
  const [nam, thang, ngay] = diem[0].tuNgay.split('-').map(Number)
  const lech = (new Date(nam, thang - 1, ngay).getDay() + 6) % 7
  const lonNhat = Math.max(0, ...diem.map((d) => d.doanhThu ?? 0))
  const caoNhat = diem.find((d) => lonNhat > 0 && d.doanhThu === lonNhat)
  const homNay = homNayISO()

  return (
    <div>
      <div className="grid grid-cols-7 gap-1.5 text-center text-[11px] font-medium text-slate-500" aria-hidden>
        {TEN_THU.map((t) => (
          <span key={t}>{t}</span>
        ))}
      </div>
      <div className="mt-1.5 grid grid-cols-7 gap-1.5" role="list" aria-label={`Doanh thu từng ngày ${bieuDo.tieuDe}`}>
        {Array.from({ length: lech }, (_, i) => (
          <div key={`trong-${i}`} aria-hidden />
        ))}
        {diem.map((d, i) => {
          const tien = d.doanhThu ?? 0
          const bac = bacCua(tien, lonNhat)
          const cot = (lech + i) % 7
          const laHomNay = d.tuNgay === homNay
          return (
            <div
              key={d.tuNgay}
              role="listitem"
              tabIndex={0}
              aria-label={`${d.moTa}: ${formatTien(tien)}, ${d.soDon} đơn`}
              className={cn(
                'group relative flex h-14 flex-col justify-between rounded-lg px-1.5 py-1 outline-none sm:h-16 sm:px-2',
                'focus-visible:ring-2 focus-visible:ring-aqua',
                bac < 0 ? 'border border-white/[.06] bg-white/[.03] text-slate-500' : BAC_MAU[bac].chu,
                laHomNay && 'ring-2 ring-white/80',
              )}
              style={bac < 0 ? undefined : { backgroundColor: BAC_MAU[bac].nen }}
            >
              <span className="text-[11px] font-medium leading-none sm:text-xs">{d.nhan}</span>
              <span className="hidden truncate text-right text-[11px] font-semibold tabular-nums sm:block sm:text-xs">
                {tien > 0 ? soGon(tien) : ''}
              </span>
              <div
                role="tooltip"
                className={cn(
                  'pointer-events-none absolute bottom-full z-20 mb-2 hidden w-max group-hover:block group-focus-visible:block',
                  cot < 2 ? 'left-0' : cot > 4 ? 'right-0' : 'left-1/2 -translate-x-1/2',
                )}
              >
                <NoiDungTooltip diem={d} />
              </div>
            </div>
          )
        })}
      </div>
      <div className="mt-3 flex flex-wrap items-center gap-x-5 gap-y-2 text-[11px] text-slate-500">
        <span className="flex items-center gap-1.5">
          Ít
          {BAC_MAU.map((b) => (
            <span key={b.nen} className="h-3 w-5 rounded-sm" style={{ backgroundColor: b.nen }} />
          ))}
          Nhiều
        </span>
        <span className="flex items-center gap-1.5">
          <span className="h-3 w-5 rounded-sm border border-white/[.06] bg-white/[.03]" />
          Không có doanh thu
        </span>
        {caoNhat && (
          <span className="sm:ml-auto">
            Cao nhất {caoNhat.moTa.split(', ')[1]?.slice(0, 5)}: <span className="text-slate-300">{formatTien(lonNhat)}</span>
          </span>
        )}
      </div>
    </div>
  )
}

interface PhanBieuDo {
  /** Nhãn mốc đang chọn, được làm nổi; các cột khác nhạt đi. */
  dangChon?: string
  khiChon?: (diem: DiemBieuDo) => void
}

function NoiDungTooltip({ diem }: { diem: DiemBieuDo }) {
  return (
    <div className="rounded-lg border border-white/15 bg-[#0c2340] px-3 py-2 text-xs shadow-xl">
      <p className="text-sm font-semibold text-white">{diem.doanhThu === null ? 'Chưa tới' : formatTien(diem.doanhThu)}</p>
      <p className="text-slate-400">
        {diem.moTa}
        {diem.doanhThu !== null && ` · ${diem.soDon} đơn`}
      </p>
    </div>
  )
}

function BangSoLieu({ bieuDo }: { bieuDo: BieuDoDoanhThu }) {
  return (
    <div className="max-h-64 overflow-y-auto">
      <table className="w-full text-sm tabular-nums">
        <thead className="sticky top-0 bg-[#071226]">
          <tr className="text-left text-xs text-slate-500">
            <th className="py-2 font-medium">Mốc</th>
            <th className="py-2 text-right font-medium">Doanh thu</th>
            <th className="py-2 text-right font-medium">Số đơn</th>
          </tr>
        </thead>
        <tbody>
          {bieuDo.diem.map((d) => (
            <tr key={d.tuNgay} className="border-t border-white/5">
              <td className="py-1.5 text-slate-300">{d.moTa}</td>
              <td className="py-1.5 text-right">{d.doanhThu === null ? <span className="text-slate-600">—</span> : formatTien(d.doanhThu)}</td>
              <td className="py-1.5 text-right text-slate-400">{d.doanhThu === null ? '' : d.soDon}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}

function SoSanh({ bieuDo, kyTruoc }: { bieuDo: BieuDoDoanhThu; kyTruoc?: string }) {
  if (!kyTruoc) return <p className="text-xs text-slate-500">{bieuDo.tongSoDon} đơn hoàn tất</p>
  if (bieuDo.tangTruongPhanTram === null) {
    return <p className="text-xs text-slate-500">{bieuDo.tongSoDon} đơn · {kyTruoc} chưa có doanh thu để so</p>
  }
  const tang = bieuDo.tangTruongPhanTram >= 0
  return (
    <p className="text-xs text-slate-400">
      {bieuDo.tongSoDon} đơn ·{' '}
      <span className={tang ? 'text-emerald-300' : 'text-rose-300'}>
        {tang ? '▲' : '▼'} {Math.abs(bieuDo.tangTruongPhanTram).toLocaleString('vi-VN')}%
      </span>{' '}
      so với {kyTruoc}
    </p>
  )
}

interface TheBieuDoProps extends PhanBieuDo {
  tieuDe: string
  truyVan: UseQueryResult<BieuDoDoanhThu>
  /** Ví dụ "cùng kỳ tháng trước"; bỏ trống thì không so. */
  kyTruoc?: string
  cao?: string
  goiY?: string
  /** Vẽ thay cho biểu đồ cột mặc định. */
  noiDung?: (bieuDo: BieuDoDoanhThu) => ReactNode
}

function TheBieuDo({ tieuDe, truyVan, kyTruoc, dangChon, khiChon, cao = 'h-56', goiY, noiDung }: TheBieuDoProps) {
  const [xemBang, setXemBang] = useState(false)
  const bieuDo = truyVan.data
  const vach = vachChia(Math.max(0, ...(bieuDo?.diem ?? []).map((d) => d.doanhThu ?? 0)))
  return (
    <section className="rounded-3xl border border-white/10 bg-white/[.03] p-5" aria-label={tieuDe}>
      <div className="flex items-start justify-between gap-3">
        <div className="min-w-0">
          <p className="font-display font-semibold">
            {tieuDe}
            {bieuDo && <span className="ml-2 text-sm font-normal text-slate-400">{bieuDo.tieuDe}</span>}
          </p>
          {bieuDo && (
            <div className="mt-1">
              <p className="text-2xl font-semibold">{formatTien(bieuDo.tongDoanhThu)}</p>
              <SoSanh bieuDo={bieuDo} kyTruoc={kyTruoc} />
            </div>
          )}
        </div>
        <button
          type="button"
          onClick={() => setXemBang((v) => !v)}
          className="inline-flex shrink-0 cursor-pointer items-center gap-1.5 rounded-lg border border-white/10 px-2.5 py-1.5 text-xs text-slate-300 hover:border-white/25"
          aria-pressed={xemBang}
        >
          {xemBang ? <BarChart3 className="h-3.5 w-3.5" /> : <Table2 className="h-3.5 w-3.5" />}
          {xemBang ? 'Biểu đồ' : 'Bảng số liệu'}
        </button>
      </div>

      <div className={cn('mt-4 transition-opacity', truyVan.isFetching && truyVan.isPlaceholderData && 'opacity-50')}>
        {truyVan.isError ? (
          <BaoLoi loi={truyVan.error} thuLai={() => truyVan.refetch()} />
        ) : !bieuDo ? (
          <div className={cn(cao, 'animate-pulse rounded-2xl bg-white/[.03]')} />
        ) : xemBang ? (
          <BangSoLieu bieuDo={bieuDo} />
        ) : noiDung ? (
          noiDung(bieuDo)
        ) : (
          <div className={cao}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart
                data={bieuDo.diem}
                margin={{ top: 4, right: 4, bottom: 0, left: 0 }}
                onClick={(trangThai) => {
                  const i = Number(trangThai?.activeTooltipIndex)
                  const diem = Number.isInteger(i) ? bieuDo.diem[i] : undefined
                  if (diem && diem.doanhThu !== null) khiChon?.(diem)
                }}
                className={khiChon ? 'cursor-pointer' : undefined}
              >
                <CartesianGrid vertical={false} stroke={MAU_LUOI} />
                <XAxis dataKey="nhan" axisLine={{ stroke: MAU_LUOI }} tickLine={false} tick={{ fill: '#94a3b8', fontSize: 11 }} minTickGap={4} />
                <YAxis axisLine={false} tickLine={false} width={56} tick={{ fill: '#64748b', fontSize: 10 }} tickFormatter={soGon} ticks={vach} domain={[0, vach[vach.length - 1] || 1]} interval={0} />
                <Tooltip
                  cursor={{ fill: 'rgb(255 255 255 / 0.05)' }}
                  content={({ active, payload }) => {
                    const diem = payload?.[0]?.payload as DiemBieuDo | undefined
                    return active && diem ? <NoiDungTooltip diem={diem} /> : null
                  }}
                />
                <Bar dataKey="doanhThu" maxBarSize={24} radius={[4, 4, 0, 0]} isAnimationActive={false}>
                  {bieuDo.diem.map((d) => (
                    <Cell key={d.tuNgay} fill={MAU_COT} fillOpacity={dangChon && d.nhan !== dangChon ? 0.5 : 1} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>
        )}
      </div>
      {goiY && !xemBang && bieuDo && <p className="mt-2 text-[11px] text-slate-500">{goiY}</p>}
    </section>
  )
}

/**
 * Ba biểu đồ doanh thu dùng chung một bộ chọn kỳ: chọn tháng thì lưới ngày hiện tháng đó (tới hôm nay),
 * biểu đồ tháng hiện năm của tháng đó và làm nổi tháng đang xem, biểu đồ năm làm nổi năm đang xem.
 * Bấm một cột tháng hoặc năm để chuyển kỳ.
 */
export function DoanhThuTheoKy() {
  const [thang, setThang] = useState(thangHienTai)
  const nam = Number(thang.slice(0, 4))
  const soThang = Number(thang.slice(5, 7))
  const homNay = thangHienTai()

  const theoNgay = useQuery({ queryKey: ['doanh-thu', 'ngay', thang], queryFn: () => layDoanhThuTheoNgay(thang), placeholderData: keepPreviousData })
  const theoThang = useQuery({ queryKey: ['doanh-thu', 'thang', nam], queryFn: () => layDoanhThuTheoThang(nam), placeholderData: keepPreviousData })
  const theoNam = useQuery({ queryKey: ['doanh-thu', 'nam'], queryFn: layDoanhThuTheoNam })

  const chonThang = (giaTri: string) => setThang(giaTri > homNay ? homNay : giaTri)

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-3">
        <h2 className="font-display text-lg font-semibold">Doanh thu</h2>
        <label className="ml-auto flex items-center gap-2 text-sm text-slate-400">
          Kỳ xem
          <input
            type="month"
            value={thang}
            max={homNay}
            onChange={(e) => e.target.value && chonThang(e.target.value)}
            className="rounded-xl border border-white/10 bg-white/5 px-3 py-1.5 text-sm text-white [color-scheme:dark] focus:border-aqua/60 focus:outline-none"
          />
        </label>
        {thang !== homNay && (
          <button type="button" onClick={() => setThang(homNay)} className="cursor-pointer text-sm text-aqua hover:underline">
            Tháng này
          </button>
        )}
      </div>
      <p className="-mt-2 text-xs text-slate-500">Tính theo ngày đơn giao xong, không tính đơn hủy, đã trừ tiền hoàn cho khách.</p>

      <TheBieuDo
        tieuDe="Theo ngày"
        truyVan={theoNgay}
        kyTruoc="cùng kỳ tháng trước"
        cao="h-72"
        noiDung={(bieuDo) => <LuoiNgay bieuDo={bieuDo} />}
      />
      <div className="grid gap-4 xl:grid-cols-[1.5fr_1fr]">
        <TheBieuDo
          tieuDe="Theo tháng"
          truyVan={theoThang}
          kyTruoc="cùng kỳ năm trước"
          dangChon={`T${soThang}`}
          khiChon={(d) => chonThang(d.tuNgay.slice(0, 7))}
          goiY="Bấm một tháng để xem doanh thu từng ngày của tháng đó."
        />
        <TheBieuDo
          tieuDe="Theo năm"
          truyVan={theoNam}
          dangChon={String(nam)}
          khiChon={(d) => chonThang(`${d.tuNgay.slice(0, 4)}-${String(soThang).padStart(2, '0')}`)}
          goiY="Bấm một năm để xem các tháng của năm đó."
        />
      </div>
    </div>
  )
}
