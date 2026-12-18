import { keepPreviousData, useMutation, useQuery } from '@tanstack/react-query'
import { ArrowRight, ChevronLeft, ChevronRight, Download, Landmark, RotateCcw, Search, ShieldCheck, X } from 'lucide-react'
import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import { demDonTheoTrangThai, layDonChoNhanVien, xuatDonCsv } from '@/entities/don-hang/api'
import { HUY_DUOC_O, THONG_TIN_TRANG_THAI, type BoLocDonHang, type DonHang, type LoaiKhach, type TrangThaiDon, type YeuCauBaoHanh } from '@/entities/don-hang/model'
import { NhanTrangThai } from '@/entities/don-hang/ui/NhanTrangThai'
import { diaChiDayDu, THANH_PHO_GIAO } from '@/entities/nguoi-dung/model'
import { tenNganLuaChon } from '@/entities/san-pham/model'
import { buocTiep, KHOA_DON_NV, TEN_BUOC_TIEP, useThaoTacDon } from '@/features/duyet-don/useDuyetDon'
import { ModalHuyDon } from '@/features/huy-don/ModalHuyDon'
import { ModalXuLyBaoHanh } from '@/features/xu-ly-bao-hanh/ModalXuLyBaoHanh'
import { cn } from '@/shared/lib/cn'
import { DUONG_DAN } from '@/shared/lib/duongDan'
import { formatNgayGio } from '@/shared/lib/formatNgay'
import { formatTien } from '@/shared/lib/formatTien'
import { Button } from '@/shared/ui/Button'
import { BaoLoi, DangTai, LoiThaoTac } from '@/shared/ui/TrangThaiDuLieu'

const KICH_THUOC = 20
const CAC_LOC = ['trangThai', 'tuKhoa', 'loaiKhach', 'thanhPho', 'tuNgay', 'denNgay'] as const
/** Thứ tự tab theo việc cần làm: đơn chờ xử lý đứng trước, đơn đã xong đứng sau. */
const THU_TU_TAB: TrangThaiDon[] = ['CHO_XAC_NHAN', 'DA_XAC_NHAN', 'DANG_DONG_GOI', 'DANG_GIAO', 'BAO_HANH', 'HOAN_TAT', 'DA_HUY']
const O_NHO =
  'h-9 rounded-xl border border-white/10 bg-white/[.04] px-3 text-sm text-white outline-none transition [color-scheme:dark] focus:border-aqua/60 disabled:opacity-50'

function TabTrangThai({ nhan, soDon, mau, dangChon, onClick }: { nhan: string; soDon?: number; mau?: string; dangChon: boolean; onClick: () => void }) {
  return (
    <button
      type="button"
      role="tab"
      aria-selected={dangChon}
      onClick={onClick}
      className={cn(
        'flex shrink-0 cursor-pointer items-center gap-2 rounded-xl px-3 py-2 text-sm transition',
        dangChon ? 'bg-white/10 text-white ring-1 ring-white/15' : 'text-slate-400 hover:bg-white/[.04] hover:text-white',
      )}
    >
      {mau && <span className="h-2 w-2 rounded-full" style={{ background: mau }} />}
      {nhan}
      <span className={cn('min-w-6 rounded-full px-1.5 text-center text-xs tabular-nums', dangChon ? 'bg-white/15' : 'bg-white/5')}>{soDon ?? '…'}</span>
    </button>
  )
}

function TomTatSanPham({ don }: { don: DonHang }) {
  const [dau, ...conLai] = don.chiTiet
  const tatCa = don.chiTiet.map((c) => `${c.tenSanPham} (${tenNganLuaChon(c.donVi, c.gioiTinh)} ×${c.soLuong})`).join('\n')
  if (!dau) return null
  return (
    <div title={tatCa} className="min-w-0">
      <p className="truncate">
        {dau.tenSanPham} <span className="text-slate-500">{tenNganLuaChon(dau.donVi, dau.gioiTinh)}×{dau.soLuong}</span>
      </p>
      {conLai.length > 0 && <p className="text-xs text-slate-500">+{conLai.length} sản phẩm khác</p>}
    </div>
  )
}

function ThanhToanNgan({ don }: { don: DonHang }) {
  const tt = don.thanhToan
  if (!tt) return <span className="text-slate-500">—</span>
  const chuaTra = tt.phuongThuc === 'CHUYEN_KHOAN' && tt.trangThai === 'CHUA_THANH_TOAN' && don.trangThai !== 'DA_HUY'
  return (
    <p className="text-xs whitespace-nowrap text-slate-500">
      {tt.phuongThuc === 'CHUYEN_KHOAN' ? 'CK' : 'COD'} ·{' '}
      <span className={cn(chuaTra ? 'text-sun' : tt.trangThai === 'DA_THANH_TOAN' && 'text-emerald-300')}>
        {tt.trangThai === 'DA_THANH_TOAN' ? 'Đã trả' : tt.trangThai === 'DA_HOAN_TIEN' ? 'Đã hoàn tiền' : chuaTra ? 'Chờ tiền về' : 'Thu khi giao'}
      </span>
    </p>
  )
}

interface ThaoTacProps {
  don: DonHang
  yeuCau?: YeuCauBaoHanh
  dangBan: boolean
  khiChuyen: (trangThai: TrangThaiDon) => void
  khiNhanTien: () => void
  khiHuy: () => void
  khiXuLyBaoHanh: (yeuCau: YeuCauBaoHanh) => void
}

function ThaoTac({ don, yeuCau, dangBan, khiChuyen, khiNhanTien, khiHuy, khiXuLyBaoHanh }: ThaoTacProps) {
  const tiep = buocTiep(don.trangThai)
  const canNhanTien = don.thanhToan?.phuongThuc === 'CHUYEN_KHOAN' && don.thanhToan.trangThai === 'CHUA_THANH_TOAN' && don.trangThai !== 'DA_HUY'
  return (
    <div className="flex items-center justify-end gap-1.5">
      {canNhanTien && (
        <button
          type="button"
          disabled={dangBan}
          onClick={khiNhanTien}
          title="Đã nhận tiền chuyển khoản"
          aria-label={`Đã nhận tiền đơn ${don.maDon}`}
          className="grid h-8 w-8 cursor-pointer place-items-center rounded-full border border-sun/40 text-sun hover:bg-sun/10 disabled:opacity-40"
        >
          <Landmark className="h-3.5 w-3.5" />
        </button>
      )}
      {tiep && (
        <button
          type="button"
          disabled={dangBan}
          onClick={() => khiChuyen(tiep)}
          title={`Chuyển sang ${THONG_TIN_TRANG_THAI[tiep].nhan}`}
          className="inline-flex h-8 cursor-pointer items-center gap-1 rounded-full border border-aqua/40 bg-aqua/10 px-3 text-xs font-medium whitespace-nowrap text-aqua hover:bg-aqua/20 disabled:opacity-40"
        >
          {TEN_BUOC_TIEP[don.trangThai]} <ArrowRight className="h-3 w-3" />
        </button>
      )}
      {yeuCau && (
        <button
          type="button"
          onClick={() => khiXuLyBaoHanh(yeuCau)}
          className="inline-flex h-8 cursor-pointer items-center gap-1 rounded-full border border-pink-400/40 bg-pink-400/10 px-3 text-xs font-medium whitespace-nowrap text-pink-300 hover:bg-pink-400/20"
        >
          <ShieldCheck className="h-3 w-3" /> Xử lý bảo hành
        </button>
      )}
      {HUY_DUOC_O.includes(don.trangThai) && (
        <button
          type="button"
          disabled={dangBan}
          onClick={khiHuy}
          title="Hủy đơn"
          aria-label={`Hủy đơn ${don.maDon}`}
          className="grid h-8 w-8 cursor-pointer place-items-center rounded-full text-slate-500 hover:bg-coral/10 hover:text-coral disabled:opacity-40"
        >
          <X className="h-3.5 w-3.5" />
        </button>
      )}
    </div>
  )
}

/**
 * Trang đơn hàng của nhân viên và admin: tab trạng thái kèm số đơn, một hàng bộ lọc, bảng gọn
 * và thao tác ngay trên từng dòng. Bộ lọc nằm trên URL để tải lại hoặc gửi đường dẫn vẫn giữ.
 */
export function DanhSachDonQuanTri({ laAdmin }: { laAdmin: boolean }) {
  const [thamSo, setThamSo] = useSearchParams()
  const trang = Number(thamSo.get('trang') ?? 0)
  const boLocChung: Omit<BoLocDonHang, 'trangThai'> = {
    tuKhoa: thamSo.get('tuKhoa') || undefined,
    loaiKhach: (thamSo.get('loaiKhach') as LoaiKhach) || undefined,
    thanhPho: thamSo.get('thanhPho') || undefined,
    tuNgay: thamSo.get('tuNgay') || undefined,
    denNgay: thamSo.get('denNgay') || undefined,
  }
  const trangThai = (thamSo.get('trangThai') as TrangThaiDon) || undefined
  const boLoc: BoLocDonHang = { ...boLocChung, trangThai }
  const sai = Boolean(boLoc.tuNgay && boLoc.denNgay && boLoc.tuNgay > boLoc.denNgay)
  const coLoc = CAC_LOC.some((k) => k !== 'trangThai' && thamSo.get(k))

  const danhSach = useQuery({
    queryKey: [...KHOA_DON_NV, 'danh-sach', boLoc, trang],
    queryFn: () => layDonChoNhanVien({ ...boLoc, trang, kichThuoc: KICH_THUOC }),
    placeholderData: keepPreviousData,
    enabled: !sai,
  })
  const dem = useQuery({
    queryKey: [...KHOA_DON_NV, 'dem', boLocChung],
    queryFn: () => demDonTheoTrangThai(boLocChung),
    placeholderData: keepPreviousData,
    enabled: !sai,
  })
  const soDon = (t: TrangThaiDon) => dem.data?.find((d) => d.trangThai === t)?.soDon
  const tongSoDon = dem.data?.reduce((tong, d) => tong + d.soDon, 0)

  const { baoHanh, chuyen, nhanTien, xuLy } = useThaoTacDon()
  const [dangHuy, setDangHuy] = useState<DonHang | null>(null)
  const [dangXuLy, setDangXuLy] = useState<YeuCauBaoHanh | null>(null)
  const xuat = useMutation({ mutationFn: () => xuatDonCsv(boLoc) })

  const doiLoc = (khoa: (typeof CAC_LOC)[number], giaTri: string) => {
    const moi = new URLSearchParams(thamSo)
    if (giaTri) moi.set(khoa, giaTri)
    else moi.delete(khoa)
    moi.delete('trang')
    setThamSo(moi, { replace: true })
  }
  const datLai = () => {
    const moi = new URLSearchParams()
    if (trangThai) moi.set('trangThai', trangThai)
    setThamSo(moi, { replace: true })
  }
  const denTrang = (moi: number) => {
    const ts = new URLSearchParams(thamSo)
    ts.set('trang', String(moi))
    setThamSo(ts)
  }

  // Gõ xong 0,3 giây mới tìm; ô tìm ở thanh trên cùng đổi URL thì ô này theo
  const tuKhoaUrl = thamSo.get('tuKhoa') ?? ''
  const [tuKhoaNhap, setTuKhoaNhap] = useState(tuKhoaUrl)
  useEffect(() => setTuKhoaNhap((cu) => (cu.trim() === tuKhoaUrl ? cu : tuKhoaUrl)), [tuKhoaUrl])
  useEffect(() => {
    const hen = setTimeout(() => {
      if (tuKhoaNhap.trim() !== tuKhoaUrl) doiLoc('tuKhoa', tuKhoaNhap.trim())
    }, 300)
    return () => clearTimeout(hen)
  }, [tuKhoaNhap])

  const yeuCauCuaDon = (don: DonHang) => (don.trangThai === 'BAO_HANH' ? baoHanh.data?.noiDung.find((y) => y.maDon === don.maDon && !y.xuLyLuc) : undefined)
  const dangBan = (id: number) => (chuyen.isPending && chuyen.variables?.id === id) || (nhanTien.isPending && nhanTien.variables === id)
  const trang0 = danhSach.data
  const tuDong = trang0 && trang0.tongPhanTu > 0 ? trang * KICH_THUOC + 1 : 0
  const denDong = trang0 ? Math.min((trang + 1) * KICH_THUOC, trang0.tongPhanTu) : 0

  return (
    <div className="glass rounded-[28px] p-4 md:p-5">
      <div role="tablist" aria-label="Lọc theo trạng thái" className="flex flex-wrap gap-1">
        <TabTrangThai nhan="Tất cả" soDon={tongSoDon} dangChon={!trangThai} onClick={() => doiLoc('trangThai', '')} />
        {THU_TU_TAB.map((t) => (
          <TabTrangThai key={t} nhan={THONG_TIN_TRANG_THAI[t].nhan} mau={THONG_TIN_TRANG_THAI[t].mau} soDon={soDon(t)} dangChon={trangThai === t} onClick={() => doiLoc('trangThai', t)} />
        ))}
      </div>

      <div className="mt-3 flex flex-wrap items-center gap-2 border-t border-white/5 pt-3">
        <div className="relative min-w-56 flex-1">
          <Search className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-slate-500" />
          <input
            aria-label="Tìm đơn"
            value={tuKhoaNhap}
            onChange={(su) => setTuKhoaNhap(su.target.value)}
            placeholder="Mã đơn, số điện thoại, tên người nhận"
            className={cn(O_NHO, 'w-full pl-9')}
          />
        </div>
        <select aria-label="Loại khách" value={boLoc.loaiKhach ?? ''} onChange={(su) => doiLoc('loaiKhach', su.target.value)} className={cn(O_NHO, 'cursor-pointer')}>
          <option value="">Mọi loại khách</option>
          <option value="THANH_VIEN">Thành viên</option>
          <option value="VANG_LAI">Vãng lai</option>
        </select>
        <select aria-label="Thành phố" value={boLoc.thanhPho ?? ''} onChange={(su) => doiLoc('thanhPho', su.target.value)} className={cn(O_NHO, 'cursor-pointer')}>
          <option value="">Mọi thành phố</option>
          {THANH_PHO_GIAO.map((tp) => (
            <option key={tp} value={tp}>
              {tp}
            </option>
          ))}
        </select>
        <div className="flex items-center gap-1.5">
          <input type="date" aria-label="Đặt từ ngày" value={boLoc.tuNgay ?? ''} max={boLoc.denNgay} onChange={(su) => doiLoc('tuNgay', su.target.value)} className={cn(O_NHO, sai && 'border-coral/60')} />
          <span className="text-slate-500">–</span>
          <input type="date" aria-label="Đặt đến ngày" value={boLoc.denNgay ?? ''} min={boLoc.tuNgay} onChange={(su) => doiLoc('denNgay', su.target.value)} className={cn(O_NHO, sai && 'border-coral/60')} />
        </div>
        {coLoc && (
          <button type="button" onClick={datLai} className="inline-flex h-9 cursor-pointer items-center gap-1.5 rounded-xl px-2 text-sm text-slate-400 hover:text-white">
            <RotateCcw className="h-3.5 w-3.5" /> Bỏ lọc
          </button>
        )}
        {laAdmin && (
          <Button kieu="vien" coNut="nho" className="ml-auto h-9" disabled={xuat.isPending || sai || !trang0?.tongPhanTu} onClick={() => xuat.mutate()}>
            <Download className="h-3.5 w-3.5" /> {xuat.isPending ? 'Đang xuất…' : 'Xuất CSV'}
          </Button>
        )}
      </div>
      {sai && <p className="mt-2 text-xs text-coral">Ngày bắt đầu phải trước hoặc bằng ngày kết thúc</p>}
      <div className="mt-3 space-y-2 empty:hidden">
        <LoiThaoTac loi={xuat.error} />
        {!dangHuy && <LoiThaoTac loi={chuyen.error ?? nhanTien.error} />}
      </div>

      <div className={cn('mt-3 overflow-x-auto transition-opacity', danhSach.isPlaceholderData && 'opacity-50')}>
        {danhSach.isPending && !sai ? (
          <DangTai />
        ) : danhSach.isError ? (
          <BaoLoi loi={danhSach.error} thuLai={() => danhSach.refetch()} />
        ) : (
          <table className="w-full min-w-[600px] text-sm">
            <thead>
              <tr className="text-left text-xs text-slate-500">
                <th className="py-2 pr-3 font-medium">Đơn</th>
                <th className="py-2 pr-3 font-medium">Người nhận</th>
                <th className="hidden py-2 pr-3 font-medium xl:table-cell">Sản phẩm</th>
                <th className="py-2 pr-3 text-right font-medium">Tổng tiền</th>
                <th className="py-2 pr-3 font-medium">Trạng thái</th>
                <th className="py-2 text-right font-medium">Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {(trang0?.noiDung ?? []).map((d) => (
                <tr key={d.id} className="border-t border-white/5 align-middle hover:bg-white/[.025]">
                  <td className="py-2.5 pr-3 whitespace-nowrap">
                    <Link to={DUONG_DAN.quanTriChiTietDon(d.maDon)} className="font-mono text-[13px] text-aqua hover:underline">
                      {d.maDon}
                    </Link>
                    <p className="text-xs text-slate-500">{formatNgayGio(d.taoLuc)}</p>
                  </td>
                  <td className="w-[45%] max-w-0 py-2.5 pr-3 xl:w-[30%]" title={diaChiDayDu({ diaChi: d.diaChiNhan, phuongXa: d.phuongXaNhan, thanhPho: d.thanhPhoNhan })}>
                    <p className="truncate">
                      {d.hoTenNhan}
                      {!d.khachVangLai && <span className="ml-1.5 rounded-full bg-orchid/15 px-1.5 py-px text-[10px] text-orchid">Thành viên</span>}
                    </p>
                    <p className="truncate text-xs text-slate-500">
                      {d.sdtNhan} · {[d.phuongXaNhan, d.thanhPhoNhan].filter(Boolean).join(', ')}
                    </p>
                  </td>
                  <td className="hidden w-[30%] max-w-0 py-2.5 pr-3 xl:table-cell">
                    <TomTatSanPham don={d} />
                  </td>
                  <td className="py-2.5 pr-3 text-right">
                    <p className="font-semibold whitespace-nowrap tabular-nums">{formatTien(d.tongTien)}</p>
                    <ThanhToanNgan don={d} />
                  </td>
                  <td className="py-2.5 pr-3 whitespace-nowrap">
                    <NhanTrangThai trangThai={d.trangThai} />
                  </td>
                  <td className="py-2.5">
                    <ThaoTac
                      don={d}
                      yeuCau={yeuCauCuaDon(d)}
                      dangBan={dangBan(d.id)}
                      khiChuyen={(moi) => chuyen.mutate({ id: d.id, trangThai: moi })}
                      khiNhanTien={() => nhanTien.mutate(d.id)}
                      khiHuy={() => setDangHuy(d)}
                      khiXuLyBaoHanh={setDangXuLy}
                    />
                  </td>
                </tr>
              ))}
              {trang0 && trang0.noiDung.length === 0 && (
                <tr>
                  <td colSpan={7} className="border-t border-white/5 py-12 text-center text-slate-500">
                    Không có đơn nào khớp bộ lọc
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        )}
      </div>

      {trang0 && trang0.tongPhanTu > 0 && (
        <div className="mt-3 flex items-center justify-between gap-3 border-t border-white/5 pt-3 text-sm text-slate-400">
          <span>
            {tuDong}–{denDong} trong <b className="text-white">{trang0.tongPhanTu}</b> đơn
          </span>
          {trang0.tongTrang > 1 && (
            <nav aria-label="Phân trang" className="flex items-center gap-1">
              <button type="button" aria-label="Trang trước" disabled={trang === 0} onClick={() => denTrang(trang - 1)} className="grid h-8 w-8 cursor-pointer place-items-center rounded-lg hover:bg-white/5 disabled:cursor-not-allowed disabled:opacity-30">
                <ChevronLeft className="h-4 w-4" />
              </button>
              <span className="px-2 tabular-nums">
                {trang + 1} / {trang0.tongTrang}
              </span>
              <button type="button" aria-label="Trang sau" disabled={trang + 1 >= trang0.tongTrang} onClick={() => denTrang(trang + 1)} className="grid h-8 w-8 cursor-pointer place-items-center rounded-lg hover:bg-white/5 disabled:cursor-not-allowed disabled:opacity-30">
                <ChevronRight className="h-4 w-4" />
              </button>
            </nav>
          )}
        </div>
      )}

      <ModalHuyDon
        don={dangHuy}
        dangHuy={chuyen.isPending}
        loi={dangHuy ? chuyen.error : null}
        khiDong={() => {
          setDangHuy(null)
          chuyen.reset()
        }}
        khiHuy={(lyDo) => {
          if (dangHuy) chuyen.mutate({ id: dangHuy.id, trangThai: 'DA_HUY', ghiChu: lyDo }, { onSuccess: () => setDangHuy(null) })
        }}
      />
      <ModalXuLyBaoHanh
        yeuCau={dangXuLy}
        khiDong={() => {
          setDangXuLy(null)
          xuLy.reset()
        }}
        dangLuu={xuLy.isPending}
        loi={xuLy.error}
        khiLuu={(ketQua) => {
          if (dangXuLy) xuLy.mutate({ id: dangXuLy.id, ketQua }, { onSuccess: () => setDangXuLy(null) })
        }}
      />
    </div>
  )
}
