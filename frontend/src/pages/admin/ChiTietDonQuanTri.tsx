import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ArrowLeft, ArrowRight, Landmark, MapPin, Phone, ShieldCheck, StickyNote, UserRound, X } from 'lucide-react'
import { useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { chuyenTrangThaiDon, layChiTietDonNhanVien, xacNhanDaNhanTien } from '@/entities/don-hang/api'
import { HUY_DUOC_O, THONG_TIN_THANH_TOAN, THONG_TIN_TRANG_THAI, type TrangThaiDon, type YeuCauBaoHanh } from '@/entities/don-hang/model'
import { NhanTrangThai } from '@/entities/don-hang/ui/NhanTrangThai'
import { usePhienStore } from '@/entities/nguoi-dung/phien'
import { tenLuaChon } from '@/entities/san-pham/model'
import { buocTiep, KHOA_DON_NV, useThaoTacDon } from '@/features/duyet-don/useDuyetDon'
import { ModalHuyDon } from '@/features/huy-don/ModalHuyDon'
import { ModalXuLyBaoHanh } from '@/features/xu-ly-bao-hanh/ModalXuLyBaoHanh'
import { DUONG_DAN } from '@/shared/lib/duongDan'
import { formatNgayGio } from '@/shared/lib/formatNgay'
import { formatTien } from '@/shared/lib/formatTien'
import { Badge } from '@/shared/ui/Badge'
import { Button } from '@/shared/ui/Button'
import { TieuDeQuanTri } from '@/shared/ui/TieuDe'
import { diaChiDayDu } from '@/entities/nguoi-dung/model'
import { BaoLoi, DangTai, LoiThaoTac } from '@/shared/ui/TrangThaiDuLieu'

/** Chi tiết một đơn cho nhân viên và admin: dòng đơn, tiền, thanh toán, lịch sử kèm ghi chú và các thao tác hợp lệ. */
export function ChiTietDonQuanTri() {
  const { maDon = '' } = useParams()
  const laAdmin = usePhienStore((s) => s.phien?.vaiTro === 'ADMIN')
  const queryClient = useQueryClient()
  const [moHuy, setMoHuy] = useState(false)
  const khoa = [...KHOA_DON_NV, 'chi-tiet', maDon]
  const don = useQuery({ queryKey: khoa, queryFn: () => layChiTietDonNhanVien(maDon) })
  const lamMoi = () => queryClient.invalidateQueries({ queryKey: KHOA_DON_NV })
  const chuyen = useMutation({
    mutationFn: ({ trangThai, ghiChu }: { trangThai: TrangThaiDon; ghiChu?: string }) => chuyenTrangThaiDon(don.data!.id, trangThai, ghiChu),
    onSuccess: lamMoi,
  })
  const nhanTien = useMutation({ mutationFn: () => xacNhanDaNhanTien(don.data!.id), onSuccess: lamMoi })
  const { baoHanh, xuLy } = useThaoTacDon()
  const [dangXuLy, setDangXuLy] = useState<YeuCauBaoHanh | null>(null)

  if (don.isPending) return <DangTai />
  if (don.isError) return <BaoLoi loi={don.error} thuLai={() => don.refetch()} />
  const d = don.data
  const tiep = buocTiep(d.trangThai)
  const huyDuoc = HUY_DUOC_O.includes(d.trangThai)
  const canNhanTien = d.thanhToan?.phuongThuc === 'CHUYEN_KHOAN' && d.thanhToan.trangThai === 'CHUA_THANH_TOAN' && d.trangThai !== 'DA_HUY'
  const dangThaoTac = chuyen.isPending || nhanTien.isPending
  const yeuCau = d.trangThai === 'BAO_HANH' ? baoHanh.data?.noiDung.find((y) => y.maDon === d.maDon && !y.xuLyLuc) : undefined

  return (
    <div>
      <Link to={DUONG_DAN.quanTriDon} className="mb-4 inline-flex items-center gap-2 text-sm text-slate-400 hover:text-white">
        <ArrowLeft className="h-4 w-4" /> Danh sách đơn
      </Link>
      <TieuDeQuanTri nhanPhu="Chi tiết đơn" tieuDe={d.maDon} moTa={`Đặt lúc ${formatNgayGio(d.taoLuc)}`}>
        <div className="flex flex-wrap items-center gap-2">
          <NhanTrangThai trangThai={d.trangThai} />
          {d.khachVangLai ? <Badge mau="xam">Vãng lai</Badge> : <Badge mau="orchid">Thành viên</Badge>}
        </div>
      </TieuDeQuanTri>

      <div className="mb-4 flex flex-wrap gap-2">
        {canNhanTien && (
          <Button kieu="vien" disabled={dangThaoTac} onClick={() => nhanTien.mutate()}>
            <Landmark className="h-4 w-4" /> Đã nhận tiền chuyển khoản
          </Button>
        )}
        {tiep && (
          <Button disabled={dangThaoTac} onClick={() => chuyen.mutate({ trangThai: tiep })}>
            Chuyển sang {THONG_TIN_TRANG_THAI[tiep].nhan} <ArrowRight className="h-4 w-4" />
          </Button>
        )}
        {huyDuoc && (
          <Button kieu="nguyHiem" disabled={dangThaoTac} onClick={() => setMoHuy(true)}>
            <X className="h-4 w-4" /> Hủy đơn
          </Button>
        )}
        {yeuCau && (
          <Button onClick={() => setDangXuLy(yeuCau)}>
            <ShieldCheck className="h-4 w-4" /> Xử lý bảo hành
          </Button>
        )}
      </div>
      <div className="mb-4 empty:hidden">
        <LoiThaoTac loi={moHuy ? nhanTien.error : (chuyen.error ?? nhanTien.error)} />
      </div>

      <div className="grid gap-6 lg:grid-cols-[1.4fr_1fr]">
        <section className="glass rounded-[28px] p-6">
          <h2 className="font-display text-lg font-semibold">Sản phẩm</h2>
          <div className="mt-4 divide-y divide-white/5 text-sm">
            {d.chiTiet.map((c) => (
              <div key={`${c.sanPhamId}-${c.donVi}-${c.gioiTinh}`} className="flex items-center justify-between gap-3 py-3">
                <div>
                  <p>{c.tenSanPham}</p>
                  <p className="text-xs text-slate-500">
                    {tenLuaChon(c.donVi, c.gioiTinh)} · {formatTien(c.donGia)} × {c.soLuong}
                  </p>
                </div>
                <span className="font-semibold">{formatTien(c.thanhTien)}</span>
              </div>
            ))}
          </div>
          <dl className="mt-4 space-y-2 border-t border-white/10 pt-4 text-sm">
            <div className="flex justify-between text-slate-400">
              <dt>Tạm tính</dt>
              <dd>{formatTien(d.tamTinh)}</dd>
            </div>
            {d.giamGia > 0 && (
              <div className="flex justify-between text-kelp">
                <dt>Giảm giá</dt>
                <dd>−{formatTien(d.giamGia)}</dd>
              </div>
            )}
            <div className="flex justify-between text-slate-400">
              <dt>Phí giao</dt>
              <dd>{d.phiGiao ? formatTien(d.phiGiao) : 'Miễn phí'}</dd>
            </div>
            <div className="flex justify-between text-lg font-semibold">
              <dt>Tổng tiền</dt>
              <dd>{formatTien(d.tongTien)}</dd>
            </div>
          </dl>

          <h2 className="mt-8 font-display text-lg font-semibold">Lịch sử trạng thái</h2>
          <ol className="mt-4 space-y-3 border-l border-white/10 pl-5 text-sm">
            {d.lichSu.map((l, i) => (
              <li key={i} className="relative">
                <span className="absolute top-1.5 -left-[25px] h-2.5 w-2.5 rounded-full" style={{ background: THONG_TIN_TRANG_THAI[l.trangThai].mau }} />
                <p className="font-medium">{THONG_TIN_TRANG_THAI[l.trangThai].nhan}</p>
                <p className="text-xs text-slate-500">{formatNgayGio(l.thoiDiem)}</p>
                {l.ghiChu && <p className="mt-1 text-slate-300">{l.ghiChu}</p>}
              </li>
            ))}
          </ol>
        </section>

        <div className="space-y-6">
          <section className="glass rounded-[28px] p-6 text-sm">
            <h2 className="font-display text-lg font-semibold">Người nhận</h2>
            <div className="mt-4 space-y-2 text-slate-300">
              <p className="flex gap-2">
                <UserRound className="h-4 w-4 shrink-0 text-aqua" /> {d.hoTenNhan}
              </p>
              <p className="flex gap-2">
                <Phone className="h-4 w-4 shrink-0 text-aqua" /> {d.sdtNhan}
              </p>
              <p className="flex gap-2">
                <MapPin className="h-4 w-4 shrink-0 text-aqua" /> {diaChiDayDu({ diaChi: d.diaChiNhan, phuongXa: d.phuongXaNhan, thanhPho: d.thanhPhoNhan })}
              </p>
              {d.ghiChu && (
                <p className="flex gap-2">
                  <StickyNote className="h-4 w-4 shrink-0 text-aqua" /> {d.ghiChu}
                </p>
              )}
            </div>
            {laAdmin && d.khachHangId && (
              <Link to={`${DUONG_DAN.quanTriKhachHang}?id=${d.khachHangId}`} className="mt-4 inline-block text-aqua hover:underline">
                Xem hồ sơ khách hàng
              </Link>
            )}
          </section>

          <section className="glass rounded-[28px] p-6 text-sm">
            <h2 className="font-display text-lg font-semibold">Thanh toán</h2>
            {d.thanhToan ? (
              <dl className="mt-4 space-y-2 text-slate-300">
                <div className="flex justify-between">
                  <dt className="text-slate-500">Phương thức</dt>
                  <dd>{d.thanhToan.phuongThuc === 'COD' ? 'Thanh toán khi nhận' : 'Chuyển khoản'}</dd>
                </div>
                <div className="flex justify-between">
                  <dt className="text-slate-500">Trạng thái</dt>
                  <dd>{THONG_TIN_THANH_TOAN[d.thanhToan.trangThai]}</dd>
                </div>
                {d.thanhToan.daTraLuc && (
                  <div className="flex justify-between">
                    <dt className="text-slate-500">Thu tiền lúc</dt>
                    <dd>{formatNgayGio(d.thanhToan.daTraLuc)}</dd>
                  </div>
                )}
                {d.thanhToan.noiDungChuyenKhoan && (
                  <div className="flex justify-between">
                    <dt className="text-slate-500">Nội dung CK</dt>
                    <dd className="font-mono">{d.thanhToan.noiDungChuyenKhoan}</dd>
                  </div>
                )}
                {Boolean(d.thanhToan.soTienHoan) && (
                  <div className="flex justify-between text-kelp">
                    <dt>Đã hoàn</dt>
                    <dd>{formatTien(d.thanhToan.soTienHoan!)}</dd>
                  </div>
                )}
              </dl>
            ) : (
              <p className="mt-4 text-slate-500">Không có thông tin thanh toán</p>
            )}
          </section>
        </div>
      </div>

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
      <ModalHuyDon
        don={moHuy ? d : null}
        dangHuy={chuyen.isPending}
        loi={moHuy ? chuyen.error : null}
        khiDong={() => {
          setMoHuy(false)
          chuyen.reset()
        }}
        khiHuy={(lyDo) => chuyen.mutate({ trangThai: 'DA_HUY', ghiChu: lyDo }, { onSuccess: () => setMoHuy(false) })}
      />
    </div>
  )
}
