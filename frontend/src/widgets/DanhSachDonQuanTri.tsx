import { keepPreviousData, useMutation, useQuery } from '@tanstack/react-query'
import { Download, RotateCcw } from 'lucide-react'
import { Link, useSearchParams } from 'react-router-dom'
import { layDonChoNhanVien, xuatDonCsv } from '@/entities/don-hang/api'
import { THONG_TIN_THANH_TOAN, THONG_TIN_TRANG_THAI, type BoLocDonHang, type DonHang, type LoaiKhach, type TrangThaiDon } from '@/entities/don-hang/model'
import { NhanTrangThai } from '@/entities/don-hang/ui/NhanTrangThai'
import { THANH_PHO_GIAO } from '@/entities/nguoi-dung/model'
import { KHOA_DON_NV } from '@/features/duyet-don/useDuyetDon'
import { DUONG_DAN } from '@/shared/lib/duongDan'
import { formatNgayGio } from '@/shared/lib/formatNgay'
import { formatTien } from '@/shared/lib/formatTien'
import { Badge } from '@/shared/ui/Badge'
import { Button } from '@/shared/ui/Button'
import { Input, Select, Truong } from '@/shared/ui/Input'
import { PhanTrang } from '@/shared/ui/PhanTrang'
import { Table, type CotBang } from '@/shared/ui/Table'
import { BaoLoi, DangTai, LoiThaoTac } from '@/shared/ui/TrangThaiDuLieu'

const KICH_THUOC = 20
const CAC_LOC = ['trangThai', 'tuKhoa', 'loaiKhach', 'thanhPho', 'tuNgay', 'denNgay'] as const

const COT: CotBang<DonHang>[] = [
  {
    tieuDe: 'Mã đơn',
    hienThi: (d) => (
      <Link to={DUONG_DAN.quanTriChiTietDon(d.maDon)} className="font-mono text-aqua hover:underline">
        {d.maDon}
      </Link>
    ),
  },
  { tieuDe: 'Ngày đặt', hienThi: (d) => <span className="text-slate-400">{formatNgayGio(d.taoLuc)}</span> },
  {
    tieuDe: 'Người nhận',
    hienThi: (d) => (
      <div>
        <p>{d.hoTenNhan}</p>
        <p className="text-xs text-slate-500">
          {d.sdtNhan} · {d.thanhPhoNhan}
        </p>
      </div>
    ),
  },
  { tieuDe: 'Khách', hienThi: (d) => (d.khachVangLai ? <Badge mau="xam">Vãng lai</Badge> : <Badge mau="orchid">Thành viên</Badge>) },
  { tieuDe: 'Trạng thái', hienThi: (d) => <NhanTrangThai trangThai={d.trangThai} /> },
  {
    tieuDe: 'Thanh toán',
    hienThi: (d) => (
      <span className="text-xs text-slate-400">
        {d.thanhToan?.phuongThuc === 'CHUYEN_KHOAN' ? 'Chuyển khoản' : 'COD'}
        {d.thanhToan && ` · ${THONG_TIN_THANH_TOAN[d.thanhToan.trangThai]}`}
      </span>
    ),
  },
  { tieuDe: 'Tổng tiền', hienThi: (d) => <span className="font-semibold">{formatTien(d.tongTien)}</span> },
]

/** Danh sách đơn có lọc và phân trang; bộ lọc nằm trên URL để chia sẻ hoặc tải lại vẫn giữ. */
export function DanhSachDonQuanTri({ laAdmin, khachHangId }: { laAdmin: boolean; khachHangId?: number }) {
  const [thamSo, setThamSo] = useSearchParams()
  const trang = Number(thamSo.get('trang') ?? 0)
  const boLoc: BoLocDonHang = {
    trangThai: (thamSo.get('trangThai') as TrangThaiDon) || undefined,
    tuKhoa: thamSo.get('tuKhoa') || undefined,
    loaiKhach: (thamSo.get('loaiKhach') as LoaiKhach) || undefined,
    thanhPho: thamSo.get('thanhPho') || undefined,
    tuNgay: thamSo.get('tuNgay') || undefined,
    denNgay: thamSo.get('denNgay') || undefined,
    khachHangId,
  }
  const sai = boLoc.tuNgay && boLoc.denNgay && boLoc.tuNgay > boLoc.denNgay

  const danhSach = useQuery({
    queryKey: [...KHOA_DON_NV, 'danh-sach', boLoc, trang],
    queryFn: () => layDonChoNhanVien({ ...boLoc, trang, kichThuoc: KICH_THUOC }),
    placeholderData: keepPreviousData,
    enabled: !sai,
  })
  const xuat = useMutation({ mutationFn: () => xuatDonCsv(boLoc) })

  const doiLoc = (khoa: (typeof CAC_LOC)[number], giaTri: string) => {
    const moi = new URLSearchParams(thamSo)
    if (giaTri) moi.set(khoa, giaTri)
    else moi.delete(khoa)
    moi.delete('trang')
    setThamSo(moi, { replace: true })
  }
  const datLai = () => {
    const moi = new URLSearchParams(thamSo)
    CAC_LOC.forEach((k) => moi.delete(k))
    moi.delete('trang')
    setThamSo(moi, { replace: true })
  }

  return (
    <div className="glass rounded-[28px] p-6">
      <div className="grid gap-3 md:grid-cols-3 xl:grid-cols-6">
        <Truong nhan="Từ khóa">
          <Input value={boLoc.tuKhoa ?? ''} onChange={(su) => doiLoc('tuKhoa', su.target.value)} placeholder="Mã đơn, SĐT, tên" />
        </Truong>
        <Truong nhan="Trạng thái">
          <Select value={boLoc.trangThai ?? ''} onChange={(su) => doiLoc('trangThai', su.target.value)}>
            <option value="">Tất cả</option>
            {(Object.keys(THONG_TIN_TRANG_THAI) as TrangThaiDon[]).map((t) => (
              <option key={t} value={t}>
                {THONG_TIN_TRANG_THAI[t].nhan}
              </option>
            ))}
          </Select>
        </Truong>
        <Truong nhan="Loại khách">
          <Select value={boLoc.loaiKhach ?? ''} onChange={(su) => doiLoc('loaiKhach', su.target.value)} disabled={khachHangId !== undefined}>
            <option value="">Tất cả</option>
            <option value="THANH_VIEN">Thành viên</option>
            <option value="VANG_LAI">Vãng lai</option>
          </Select>
        </Truong>
        <Truong nhan="Thành phố">
          <Select value={boLoc.thanhPho ?? ''} onChange={(su) => doiLoc('thanhPho', su.target.value)}>
            <option value="">Tất cả</option>
            {THANH_PHO_GIAO.map((tp) => (
              <option key={tp} value={tp}>
                {tp}
              </option>
            ))}
          </Select>
        </Truong>
        <Truong nhan="Từ ngày">
          <Input type="date" value={boLoc.tuNgay ?? ''} max={boLoc.denNgay} onChange={(su) => doiLoc('tuNgay', su.target.value)} />
        </Truong>
        <Truong nhan="Đến ngày">
          <Input type="date" value={boLoc.denNgay ?? ''} min={boLoc.tuNgay} onChange={(su) => doiLoc('denNgay', su.target.value)} />
        </Truong>
      </div>
      <div className="mt-4 flex flex-wrap items-center justify-between gap-3">
        <p className="text-sm text-slate-400">
          {sai ? <span className="text-coral">Ngày bắt đầu phải trước hoặc bằng ngày kết thúc</span> : danhSach.data && <>Tìm thấy <b className="text-white">{danhSach.data.tongPhanTu}</b> đơn</>}
        </p>
        <div className="flex gap-2">
          <Button kieu="vien" coNut="nho" onClick={datLai}>
            <RotateCcw className="h-3 w-3" /> Đặt lại
          </Button>
          {laAdmin && (
            <Button coNut="nho" disabled={xuat.isPending || Boolean(sai) || !danhSach.data?.tongPhanTu} onClick={() => xuat.mutate()}>
              <Download className="h-3 w-3" /> {xuat.isPending ? 'Đang xuất…' : 'Xuất CSV'}
            </Button>
          )}
        </div>
      </div>
      <div className="mt-2 empty:hidden">
        <LoiThaoTac loi={xuat.error} />
      </div>
      <div className="mt-5">
        {danhSach.isPending && !sai ? (
          <DangTai />
        ) : danhSach.isError ? (
          <BaoLoi loi={danhSach.error} thuLai={() => danhSach.refetch()} />
        ) : (
          <Table cot={COT} dong={danhSach.data?.noiDung ?? []} khoaDong={(d) => d.id} thongBaoTrong="Không có đơn nào khớp bộ lọc" />
        )}
      </div>
      <PhanTrang
        trang={trang}
        tongTrang={danhSach.data?.tongTrang ?? 0}
        khiDoi={(moi) => {
          const ts = new URLSearchParams(thamSo)
          ts.set('trang', String(moi))
          setThamSo(ts)
        }}
      />
    </div>
  )
}
