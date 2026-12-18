import { keepPreviousData, useQuery, type UseQueryResult } from '@tanstack/react-query'
import { BarChart3, Table2 } from 'lucide-react'
import { useState } from 'react'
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
}

function TheBieuDo({ tieuDe, truyVan, kyTruoc, dangChon, khiChon, cao = 'h-56', goiY }: TheBieuDoProps) {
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
 * Ba biểu đồ doanh thu dùng chung một bộ chọn kỳ: chọn tháng thì biểu đồ ngày hiện tháng đó,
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

      <TheBieuDo tieuDe="Theo ngày" truyVan={theoNgay} kyTruoc="cùng kỳ tháng trước" cao="h-60" />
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
