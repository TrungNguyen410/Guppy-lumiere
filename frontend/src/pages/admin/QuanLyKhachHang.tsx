import { keepPreviousData, useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Crown, Lock, LockOpen, MapPin, Search, Users } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { layDonChoNhanVien } from '@/entities/don-hang/api'
import { NhanTrangThai } from '@/entities/don-hang/ui/NhanTrangThai'
import { khoaKhachHang, layChiTietKhachHang, layKhachHang, moKhoaKhachHang, type KhachHangQuanTri } from '@/entities/quan-tri/api'
import { DUONG_DAN } from '@/shared/lib/duongDan'
import { formatNgay, formatNgayGio } from '@/shared/lib/formatNgay'
import { formatTien } from '@/shared/lib/formatTien'
import { Badge } from '@/shared/ui/Badge'
import { Button } from '@/shared/ui/Button'
import { Input, Select, Textarea, Truong } from '@/shared/ui/Input'
import { Modal } from '@/shared/ui/Modal'
import { PhanTrang } from '@/shared/ui/PhanTrang'
import { Table, type CotBang } from '@/shared/ui/Table'
import { TieuDeQuanTri } from '@/shared/ui/TieuDe'
import { BaoLoi, DangTai, LoiThaoTac } from '@/shared/ui/TrangThaiDuLieu'
import { cn } from '@/shared/lib/cn'
import { BangKhachThanThiet } from '@/widgets/KhachThanThiet'

const KHOA = ['quan-tri-khach-hang']
const KICH_THUOC = 20

function TheSo({ nhan, giaTri }: { nhan: string; giaTri: string | number }) {
  return (
    <div className="rounded-2xl bg-white/[.04] p-3">
      <p className="text-xs text-slate-500">{nhan}</p>
      <p className="mt-1 font-display text-lg font-semibold">{giaTri}</p>
    </div>
  )
}

/** Hồ sơ, số liệu, sổ địa chỉ, đơn gần đây và khóa/mở khóa của một khách. */
function ChiTietKhach({ id, khiDong }: { id: number; khiDong: () => void }) {
  const queryClient = useQueryClient()
  const [lyDo, setLyDo] = useState('')
  const [dangKhoa, setDangKhoa] = useState(false)
  const chiTiet = useQuery({ queryKey: [...KHOA, id], queryFn: () => layChiTietKhachHang(id) })
  const donGanDay = useQuery({ queryKey: [...KHOA, id, 'don'], queryFn: () => layDonChoNhanVien({ khachHangId: id, kichThuoc: 5 }) })
  const lamMoi = () => queryClient.invalidateQueries({ queryKey: KHOA })
  const khoa = useMutation({
    mutationFn: () => khoaKhachHang(id, lyDo.trim()),
    onSuccess: async () => {
      setDangKhoa(false)
      setLyDo('')
      await lamMoi()
    },
  })
  const moKhoa = useMutation({ mutationFn: () => moKhoaKhachHang(id), onSuccess: lamMoi })

  if (chiTiet.isPending) return <DangTai />
  if (chiTiet.isError) return <BaoLoi loi={chiTiet.error} thuLai={() => chiTiet.refetch()} />
  const k = chiTiet.data.thongTin
  return (
    <div className="space-y-5 text-sm">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div>
          <p className="font-semibold text-white">{k.email}</p>
          <p className="text-slate-400">
            {k.soDienThoai ?? 'Chưa có SĐT'} · đăng ký {formatNgay(k.ngayDangKy)}
          </p>
        </div>
        {k.kichHoat ? <Badge mau="kelp">Đang hoạt động</Badge> : <Badge mau="coral">Đã khóa</Badge>}
      </div>
      {!k.kichHoat && k.lyDoKhoa && <p className="rounded-2xl bg-coral/10 p-3 text-coral">Lý do khóa: {k.lyDoKhoa}</p>}

      <div className="grid grid-cols-2 gap-3 sm:grid-cols-4">
        <TheSo nhan="Số đơn" giaTri={k.soDon} />
        <TheSo nhan="Đã giao xong" giaTri={k.soDonHoanTat} />
        <TheSo nhan="Đã hủy" giaTri={k.soDonHuy} />
        <TheSo nhan="Chi tiêu" giaTri={formatTien(k.tongChiTieu)} />
      </div>

      <div>
        <p className="mb-2 font-semibold">Sổ địa chỉ</p>
        {chiTiet.data.soDiaChi.length === 0 ? (
          <p className="text-slate-500">Chưa lưu địa chỉ nào</p>
        ) : (
          <ul className="space-y-2">
            {chiTiet.data.soDiaChi.map((dc) => (
              <li key={dc.id} className="flex gap-2 text-slate-300">
                <MapPin className="mt-0.5 h-4 w-4 shrink-0 text-aqua" />
                <span>
                  {dc.hoTenNhan} · {dc.soDienThoai} · {[dc.diaChi, dc.phuongXa, dc.thanhPho].filter(Boolean).join(', ')}{' '}
                  {dc.macDinh && <Badge mau="aqua">Mặc định</Badge>}{' '}
                  {!dc.phuongXa && <Badge mau="sun">Địa chỉ cũ, chưa có phường/xã</Badge>}
                </span>
              </li>
            ))}
          </ul>
        )}
      </div>

      <div>
        <div className="mb-2 flex items-center justify-between">
          <p className="font-semibold">Đơn gần đây</p>
          {k.soDon > 0 && <span className="text-xs text-slate-500">5 đơn mới nhất</span>}
        </div>
        {donGanDay.isPending ? (
          <DangTai />
        ) : donGanDay.data?.noiDung.length ? (
          <ul className="divide-y divide-white/5">
            {donGanDay.data.noiDung.map((d) => (
              <li key={d.id} className="flex items-center justify-between gap-2 py-2">
                <Link to={DUONG_DAN.quanTriChiTietDon(d.maDon)} className="font-mono text-aqua hover:underline">
                  {d.maDon}
                </Link>
                <span className="text-xs text-slate-500">{formatNgayGio(d.taoLuc)}</span>
                <NhanTrangThai trangThai={d.trangThai} />
                <span className="font-semibold">{formatTien(d.tongTien)}</span>
              </li>
            ))}
          </ul>
        ) : (
          <p className="text-slate-500">Khách chưa đặt đơn nào</p>
        )}
      </div>

      <div className="border-t border-white/10 pt-4">
        {k.kichHoat ? (
          dangKhoa ? (
            <form
              className="space-y-3"
              onSubmit={(su) => {
                su.preventDefault()
                khoa.mutate()
              }}
            >
              <Truong nhan="Lý do khóa *" goiY="khách bị đăng xuất ngay">
                <Textarea required maxLength={255} value={lyDo} onChange={(su) => setLyDo(su.target.value)} placeholder="Ví dụ: bom hàng nhiều lần" />
              </Truong>
              <LoiThaoTac loi={khoa.error} />
              <div className="flex gap-2">
                <Button kieu="vien" className="flex-1" onClick={() => setDangKhoa(false)}>
                  Thôi
                </Button>
                <Button type="submit" kieu="nguyHiem" className="flex-1" disabled={khoa.isPending || !lyDo.trim()}>
                  <Lock className="h-4 w-4" /> Khóa tài khoản
                </Button>
              </div>
            </form>
          ) : (
            <Button kieu="nguyHiem" className="w-full" onClick={() => setDangKhoa(true)}>
              <Lock className="h-4 w-4" /> Khóa tài khoản
            </Button>
          )
        ) : (
          <>
            <LoiThaoTac loi={moKhoa.error} />
            <Button className="w-full" disabled={moKhoa.isPending} onClick={() => moKhoa.mutate()}>
              <LockOpen className="h-4 w-4" /> Mở khóa tài khoản
            </Button>
          </>
        )}
      </div>
      <Button kieu="vien" className="w-full" onClick={khiDong}>
        Đóng
      </Button>
    </div>
  )
}

const COT = (moChiTiet: (id: number) => void): CotBang<KhachHangQuanTri>[] => [
  {
    tieuDe: 'Khách hàng',
    hienThi: (k) => (
      <button type="button" onClick={() => moChiTiet(k.id)} className="cursor-pointer text-left">
        <p className="font-medium text-white hover:text-aqua">{k.hoTen}</p>
        <p className="text-xs text-slate-500">{k.email}</p>
      </button>
    ),
  },
  { tieuDe: 'Số điện thoại', hienThi: (k) => k.soDienThoai ?? '—' },
  { tieuDe: 'Đăng ký', hienThi: (k) => <span className="text-slate-400">{formatNgay(k.ngayDangKy)}</span> },
  {
    tieuDe: 'Đơn',
    hienThi: (k) => (
      <span title={`${k.soDonHoanTat} giao xong, ${k.soDonHuy} đã hủy`}>
        {k.soDon} {k.soDonHuy > 0 && <span className="text-xs text-coral">({k.soDonHuy} hủy)</span>}
      </span>
    ),
  },
  { tieuDe: 'Chi tiêu', hienThi: (k) => <span className="font-semibold">{formatTien(k.tongChiTieu)}</span> },
  { tieuDe: 'Mua gần nhất', hienThi: (k) => <span className="text-slate-400">{k.lanMuaCuoi ? formatNgay(k.lanMuaCuoi) : '—'}</span> },
  { tieuDe: 'Trạng thái', hienThi: (k) => (k.kichHoat ? <Badge mau="kelp">Hoạt động</Badge> : <Badge mau="coral">Đã khóa</Badge>) },
]

/** Admin quản lý khách hàng: tìm, lọc theo trạng thái, xem chi tiết và khóa tài khoản. */
export function QuanLyKhachHang() {
  const [thamSo, setThamSo] = useSearchParams()
  const [tuKhoaNhap, setTuKhoaNhap] = useState(thamSo.get('tuKhoa') ?? '')
  const tuKhoa = thamSo.get('tuKhoa') ?? ''
  const trangThai = thamSo.get('trangThai') ?? ''
  const trang = Number(thamSo.get('trang') ?? 0)
  const idMo = Number(thamSo.get('id')) || null
  const tab = thamSo.get('tab') === 'than-thiet' ? 'than-thiet' : 'tat-ca'

  const doi = (khoa: string, giaTri: string | null) => {
    const moi = new URLSearchParams(thamSo)
    if (giaTri) moi.set(khoa, giaTri)
    else moi.delete(khoa)
    if (khoa !== 'trang' && khoa !== 'id') moi.delete('trang')
    if (khoa === 'tab') moi.delete('id')
    setThamSo(moi, { replace: khoa !== 'trang' })
  }
  // Gõ xong 0,3 giây mới tìm để không gọi API theo từng phím
  useEffect(() => {
    const hen = setTimeout(() => {
      if (tuKhoaNhap.trim() !== tuKhoa) doi('tuKhoa', tuKhoaNhap.trim())
    }, 300)
    return () => clearTimeout(hen)
  }, [tuKhoaNhap])

  const danhSach = useQuery({
    queryKey: [...KHOA, tuKhoa, trangThai, trang],
    queryFn: () => layKhachHang({ tuKhoa: tuKhoa || undefined, kichHoat: trangThai === '' ? undefined : trangThai === 'hoat-dong', trang, kichThuoc: KICH_THUOC }),
    placeholderData: keepPreviousData,
    enabled: tab === 'tat-ca',
  })

  return (
    <div>
      <TieuDeQuanTri nhanPhu="Khách hàng" tieuDe="Quản lý khách hàng" moTa="Khách có tài khoản. Chi tiêu chỉ tính đơn đã giao xong và đã trừ tiền hoàn. Khóa tài khoản phải ghi lý do." />
      <div role="tablist" className="mb-4 inline-flex rounded-full border border-white/10 bg-white/[.03] p-1">
        {(
          [
            ['tat-ca', 'Tất cả khách', Users],
            ['than-thiet', 'Khách thân thiết', Crown],
          ] as const
        ).map(([gt, nhan, Icon]) => (
          <button
            key={gt}
            type="button"
            role="tab"
            aria-selected={tab === gt}
            onClick={() => doi('tab', gt === 'tat-ca' ? null : gt)}
            className={cn(
              'inline-flex cursor-pointer items-center gap-2 rounded-full px-4 py-1.5 text-sm transition',
              tab === gt ? 'bg-white/10 text-white' : 'text-slate-400 hover:text-white',
            )}
          >
            <Icon className="h-4 w-4" /> {nhan}
          </button>
        ))}
      </div>
      {tab === 'than-thiet' ? (
        <div className="glass rounded-[28px] p-6">
          <BangKhachThanThiet moHoSo={(id) => doi('id', String(id))} />
        </div>
      ) : (
      <div className="glass rounded-[28px] p-6">
        <div className="flex flex-wrap items-end gap-3">
          <Truong nhan="Tìm kiếm" className="min-w-64 flex-1">
            <div className="relative">
              <Search className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-slate-500" />
              <Input className="pl-9" value={tuKhoaNhap} onChange={(su) => setTuKhoaNhap(su.target.value)} placeholder="Họ tên, email hoặc số điện thoại" />
            </div>
          </Truong>
          <Truong nhan="Trạng thái">
            <Select value={trangThai} onChange={(su) => doi('trangThai', su.target.value)}>
              <option value="">Tất cả</option>
              <option value="hoat-dong">Đang hoạt động</option>
              <option value="da-khoa">Đã khóa</option>
            </Select>
          </Truong>
        </div>
        <p className="mt-4 text-sm text-slate-400">{danhSach.data && <>Có <b className="text-white">{danhSach.data.tongPhanTu}</b> khách hàng</>}</p>
        <div className="mt-4">
          {danhSach.isPending ? (
            <DangTai />
          ) : danhSach.isError ? (
            <BaoLoi loi={danhSach.error} thuLai={() => danhSach.refetch()} />
          ) : (
            <Table cot={COT((id) => doi('id', String(id)))} dong={danhSach.data.noiDung} khoaDong={(k) => k.id} thongBaoTrong="Không có khách hàng nào khớp" />
          )}
        </div>
        <PhanTrang trang={trang} tongTrang={danhSach.data?.tongTrang ?? 0} khiDoi={(moi) => doi('trang', String(moi))} />
      </div>
      )}
      <Modal mo={idMo !== null} khiDoi={(mo) => !mo && doi('id', null)} tieuDe="Hồ sơ khách hàng">
        {idMo !== null && <ChiTietKhach id={idMo} khiDong={() => doi('id', null)} />}
      </Modal>
    </div>
  )
}
