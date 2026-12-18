import { Link } from 'react-router-dom'
import { DUONG_DAN } from '@/shared/lib/duongDan'
import { useQuery } from '@tanstack/react-query'
import { motion } from 'framer-motion'
import { Fish, ShoppingCart, Skull, TrendingUp } from 'lucide-react'
import { THONG_TIN_TRANG_THAI } from '@/entities/don-hang/model'
import { NhanTrangThai } from '@/entities/don-hang/ui/NhanTrangThai'
import { layThongKe, type ThongKe } from '@/entities/quan-tri/api'
import { formatTien } from '@/shared/lib/formatTien'
import { Table } from '@/shared/ui/Table'
import { TieuDeQuanTri } from '@/shared/ui/TieuDe'
import { BaoLoi, DangTai } from '@/shared/ui/TrangThaiDuLieu'
import { DoanhThuTheoKy } from '@/widgets/DoanhThuTheoKy'
import { TheKhachThanThiet } from '@/widgets/KhachThanThiet'

interface OChiSoProps {
  icon: typeof Fish
  nhan: string
  giaTri: string
  phu: string
  mau: string
  thuTu: number
}

function OChiSo({ icon: Icon, nhan, giaTri, phu, mau, thuTu }: OChiSoProps) {
  return (
    <motion.div initial={{ opacity: 0, y: 20 }} animate={{ opacity: 1, y: 0 }} transition={{ delay: thuTu * 0.08 }} className="relative overflow-hidden rounded-3xl border border-white/10 bg-white/[.03] p-5">
      <div className="absolute -top-6 -right-6 h-24 w-24 rounded-full opacity-25 blur-2xl" style={{ background: mau }} />
      <span className="grid h-10 w-10 place-items-center rounded-xl" style={{ background: `${mau}22` }}>
        <Icon className="h-5 w-5" style={{ color: mau }} />
      </span>
      <p className="mt-4 text-xs text-slate-400">{nhan}</p>
      <p className="font-display text-2xl font-semibold">{giaTri}</p>
      <p className="mt-1 text-xs text-slate-400">{phu}</p>
    </motion.div>
  )
}

function moTaTangTruong(phanTram: number | null): string {
  if (phanTram === null) return 'Hôm qua chưa có doanh thu'
  return `${phanTram >= 0 ? '▲' : '▼'} ${Math.abs(phanTram).toLocaleString('vi-VN')}% so với hôm qua`
}

function DonTheoTrangThai({ thongKe }: { thongKe: ThongKe }) {
  const lonNhat = Math.max(1, ...thongKe.donTheoTrangThai.map((d) => d.soDon))
  return (
    <div className="rounded-3xl border border-white/10 bg-white/[.03] p-6">
      <p className="font-display font-semibold">Đơn theo trạng thái</p>
      <div className="mt-5 space-y-3.5">
        {thongKe.donTheoTrangThai.map(({ trangThai, soDon }, i) => {
          const thongTin = THONG_TIN_TRANG_THAI[trangThai]
          return (
            <div key={trangThai} className="grid grid-cols-[110px_1fr_24px] items-center gap-3 text-sm" title={`${thongTin.nhan}: ${soDon} đơn`}>
              <span className="text-slate-300">{thongTin.nhan}</span>
              <div className="h-2.5 rounded-full bg-white/5">
                <motion.div initial={{ width: 0 }} animate={{ width: `${(soDon / lonNhat) * 100}%` }} transition={{ delay: 0.2 + i * 0.08, duration: 0.8 }} className="h-full rounded-full" style={{ background: thongTin.mau }} />
              </div>
              <span className="text-right font-semibold">{soDon}</span>
            </div>
          )
        })}
      </div>
    </div>
  )
}

function DongBanChay({ thongKe }: { thongKe: ThongKe }) {
  const lonNhat = Math.max(1, ...thongKe.dongBanChay.map((d) => d.daBan))
  return (
    <div className="rounded-3xl border border-white/10 bg-white/[.03] p-6">
      <p className="font-display font-semibold">Dòng cá bán chạy</p>
      <p className="text-xs text-slate-500">Số cá đã bán</p>
      <div className="mt-5 space-y-3">
        {thongKe.dongBanChay.map((d, i) => (
          <div key={d.tenDong} title={`${d.tenDong}: ${d.daBan}`}>
            <div className="mb-1 flex justify-between text-sm">
              <span className="text-slate-300">{d.tenDong}</span>
              <span className="font-semibold">{d.daBan}</span>
            </div>
            <div className="h-2 rounded-full bg-white/5">
              <motion.div initial={{ width: 0 }} animate={{ width: `${(d.daBan / lonNhat) * 100}%` }} transition={{ delay: i * 0.08, duration: 0.8 }} className="h-full rounded-full bg-orchid" />
            </div>
          </div>
        ))}
      </div>
    </div>
  )
}

export function TongQuan() {
  const thongKe = useQuery({ queryKey: ['thong-ke'], queryFn: layThongKe })
  if (thongKe.isPending) return <DangTai />
  if (thongKe.isError) return <BaoLoi loi={thongKe.error} thuLai={() => thongKe.refetch()} />
  const tk = thongKe.data
  const ngayHienThi = new Date(tk.ngay).toLocaleDateString('vi-VN', { weekday: 'long', day: '2-digit', month: '2-digit', year: 'numeric' })
  return (
    <div className="space-y-6">
      <TieuDeQuanTri nhanPhu={ngayHienThi} tieuDe="Tổng quan cửa hàng" />
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <OChiSo thuTu={0} icon={TrendingUp} nhan="Doanh thu hôm nay" giaTri={formatTien(tk.doanhThuHomNay)} phu={moTaTangTruong(tk.tangTruongPhanTram)} mau="#22d3ee" />
        <OChiSo thuTu={1} icon={ShoppingCart} nhan="Đơn chờ xác nhận" giaTri={String(tk.donChoXacNhan)} phu="Cần xử lý trong 15 phút" mau="#fbbf24" />
        <OChiSo thuTu={2} icon={Fish} nhan="Cá tồn trong các lô" giaTri={tk.tongCaTon.toLocaleString('vi-VN')} phu={`${tk.soLoDangNuoi} lô đang nuôi`} mau="#c084fc" />
        <OChiSo thuTu={3} icon={Skull} nhan="Hao hụt tháng này" giaTri={`${tk.haoHutThangNay} con`} phu={`≈ ${tk.tiLeHaoHutPhanTram.toLocaleString('vi-VN')}% tổng đàn`} mau="#fb7185" />
      </div>
      <DoanhThuTheoKy />
      <div className="grid gap-6 xl:grid-cols-2">
        <DonTheoTrangThai thongKe={tk} />
        <TheKhachThanThiet />
      </div>
      <div className="grid gap-6 xl:grid-cols-[1fr_1.6fr]">
        <DongBanChay thongKe={tk} />
        <div className="rounded-3xl border border-white/10 bg-white/[.03] p-6">
          <p className="mb-4 font-display font-semibold">Đơn mới nhất</p>
          <Table
            dong={tk.donMoiNhat}
            khoaDong={(d) => d.maDon}
            cot={[
              { tieuDe: 'Mã đơn', hienThi: (d) => <Link to={DUONG_DAN.quanTriChiTietDon(d.maDon)} className="font-mono text-xs text-aqua hover:underline">{d.maDon}</Link> },
              {
                tieuDe: 'Khách',
                hienThi: (d) => (
                  <>
                    {d.hoTen}
                    <span className="block text-xs text-slate-500">{d.thanhPho}</span>
                  </>
                ),
              },
              { tieuDe: 'Tổng', hienThi: (d) => <span className="font-medium">{formatTien(d.tongTien)}</span> },
              { tieuDe: 'Trạng thái', hienThi: (d) => <NhanTrangThai trangThai={d.trangThai} /> },
            ]}
          />
        </div>
      </div>
    </div>
  )
}
