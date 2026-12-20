import { LOI_SDT, MAU_SDT } from '@/shared/lib/soDienThoai'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { Check, Copy, KeyRound, LogOut, MapPin, MessageSquareText, Package, Pencil, ShieldCheck, Star, Ticket, Trash2, TriangleAlert, UserRound, Video } from 'lucide-react'
import { useState, type FormEvent } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { layBaoHanhCuaToi, layLichSuDon } from '@/entities/don-hang/api'
import { dangChoTienVe, TEN_HINH_THUC_BAO_HANH } from '@/entities/don-hang/model'
import { NhanThanhToan } from '@/entities/don-hang/ui/NhanThanhToan'
import { NhanTrangThai } from '@/entities/don-hang/ui/NhanTrangThai'
import { capNhatHoSo, layHoSo, laySoDiaChi, layTongQuanKhachHang, layVoucherCuaToi, suaDiaChi, themDiaChi, xoaDiaChi } from '@/entities/nguoi-dung/api'
import { diaChiDayDu, laNhanSu, THANH_PHO_GIAO, type DiaChi, type LuuDiaChi, type TinhTrangVoucher } from '@/entities/nguoi-dung/model'
import { ChonPhuongXa } from '@/entities/nguoi-dung/ui/ChonPhuongXa'
import { usePhienStore } from '@/entities/nguoi-dung/phien'
import { tenLuaChon } from '@/entities/san-pham/model'
import { FormBaoHanh } from '@/features/bao-hanh/FormBaoHanh'
import { FormDanhGia, type MucDanhGia } from '@/features/danh-gia/FormDanhGia'
import { FormDoiMatKhau } from '@/features/doi-mat-khau/FormDoiMatKhau'
import { chepVanBan } from '@/shared/lib/chepVanBan'
import { cn } from '@/shared/lib/cn'
import { DUONG_DAN } from '@/shared/lib/duongDan'
import { formatNgay, formatNgayGio } from '@/shared/lib/formatNgay'
import { formatTien } from '@/shared/lib/formatTien'
import { Badge, type MauNhan } from '@/shared/ui/Badge'
import { Button } from '@/shared/ui/Button'
import { Input, Select, Truong } from '@/shared/ui/Input'
import { Modal } from '@/shared/ui/Modal'
import { DauTrang } from '@/shared/ui/TieuDe'
import { BaoLoi, DangTai, LoiThaoTac, Trong } from '@/shared/ui/TrangThaiDuLieu'


const KHOA_TONG_QUAN = ['khach-hang', 'tong-quan']

function TheThongTin() {
  const tongQuan = useQuery({ queryKey: KHOA_TONG_QUAN, queryFn: layTongQuanKhachHang })
  if (tongQuan.isPending) return <DangTai />
  if (tongQuan.isError) return <BaoLoi loi={tongQuan.error} thuLai={() => tongQuan.refetch()} />
  const t = tongQuan.data
  const soLieu = [
    { nhan: 'Đơn đã đặt', giaTri: String(t.soDon) },
    { nhan: 'Đơn hoàn tất', giaTri: String(t.soDonHoanTat) },
    { nhan: 'Đơn đã hủy', giaTri: String(t.soDonHuy) },
    { nhan: 'Tổng chi tiêu', giaTri: formatTien(t.tongChiTieu) },
  ]
  return (
    <section className="glass rounded-[28px] p-6">
      <div className="flex flex-wrap items-center gap-4">
        <span className="grid h-14 w-14 place-items-center rounded-2xl bg-[linear-gradient(135deg,#22d3ee,#c084fc)] font-display text-xl font-bold text-abyss">{t.hoTen.trim().charAt(0).toUpperCase()}</span>
        <div className="min-w-0 flex-1">
          <p className="truncate font-display text-xl font-semibold">{t.hoTen}</p>
          <p className="truncate text-sm text-slate-400">{t.email}</p>
        </div>
        <div className="flex flex-wrap gap-2">
          {t.lienKet.map((n) => (
            <Badge key={n} mau="aqua">
              Đã liên kết {n === 'GOOGLE' ? 'Google' : 'Facebook'}
            </Badge>
          ))}
          {!t.coMatKhau && <Badge mau="sun">Chưa đặt mật khẩu</Badge>}
        </div>
      </div>
      <dl className="mt-6 grid grid-cols-2 gap-3 md:grid-cols-4">
        {soLieu.map((m) => (
          <div key={m.nhan} className="rounded-2xl bg-white/[.04] p-4">
            <dt className="text-xs text-slate-500">{m.nhan}</dt>
            <dd className="mt-1 font-display text-lg font-semibold">{m.giaTri}</dd>
          </div>
        ))}
      </dl>
      <dl className="mt-4 grid gap-x-6 gap-y-2 text-sm sm:grid-cols-2">
        <div className="flex justify-between gap-3 border-b border-white/5 py-2">
          <dt className="text-slate-500">Số điện thoại</dt>
          <dd>{t.soDienThoai ?? 'Chưa có'}</dd>
        </div>
        <div className="flex justify-between gap-3 border-b border-white/5 py-2">
          <dt className="text-slate-500">Thành viên từ</dt>
          <dd>{formatNgay(t.ngayDangKy)}</dd>
        </div>
        <div className="flex justify-between gap-3 border-b border-white/5 py-2">
          <dt className="text-slate-500">Lần mua gần nhất</dt>
          <dd>{t.lanMuaCuoi ? formatNgayGio(t.lanMuaCuoi) : 'Chưa mua'}</dd>
        </div>
        <div className="flex justify-between gap-3 border-b border-white/5 py-2">
          <dt className="text-slate-500">Địa chỉ đã lưu</dt>
          <dd>{t.soDiaChi}</dd>
        </div>
      </dl>
      <p className="mt-3 text-xs text-slate-500">Tổng chi tiêu chỉ tính đơn đã giao xong, đã trừ tiền hoàn.</p>
    </section>
  )
}

function FormHoSo() {
  const queryClient = useQueryClient()
  const doiHoTen = usePhienStore((s) => s.doiHoTen)
  const hoSo = useQuery({ queryKey: ['ho-so'], queryFn: layHoSo })
  const [nhap, setNhap] = useState<{ hoTen: string; soDienThoai: string } | null>(null)
  const luu = useMutation({
    mutationFn: capNhatHoSo,
    onSuccess: async (moi) => {
      doiHoTen(moi.hoTen)
      await queryClient.invalidateQueries({ queryKey: ['ho-so'] })
      await queryClient.invalidateQueries({ queryKey: KHOA_TONG_QUAN })
      setNhap(null)
    },
  })
  if (hoSo.isPending) return <DangTai />
  if (hoSo.isError) return <BaoLoi loi={hoSo.error} thuLai={() => hoSo.refetch()} />
  const giaTri = nhap ?? { hoTen: hoSo.data.hoTen, soDienThoai: hoSo.data.soDienThoai ?? '' }
  return (
    <form
      className="glass space-y-4 rounded-[28px] p-6"
      onSubmit={(su) => {
        su.preventDefault()
        luu.mutate(giaTri)
      }}
    >
      <p className="font-display text-lg font-semibold">Sửa thông tin</p>
      <Truong nhan="Email" goiY="không đổi được">
        <Input value={hoSo.data.email} disabled className="opacity-60" />
      </Truong>
      <Truong nhan="Họ và tên *">
        <Input required maxLength={120} value={giaTri.hoTen} onChange={(su) => setNhap({ ...giaTri, hoTen: su.target.value })} />
      </Truong>
      <Truong nhan="Số điện thoại *">
        <Input required pattern={MAU_SDT} title={LOI_SDT} value={giaTri.soDienThoai} onChange={(su) => setNhap({ ...giaTri, soDienThoai: su.target.value })} />
      </Truong>
      <LoiThaoTac loi={luu.error} />
      {luu.isSuccess && !nhap && <p className="text-sm text-kelp">Đã lưu hồ sơ.</p>}
      <Button type="submit" disabled={!nhap || luu.isPending}>
        Lưu thay đổi
      </Button>
    </form>
  )
}

function TabHoSo() {
  return (
    <div className="grid gap-6 lg:grid-cols-[1.4fr_1fr]">
      <TheThongTin />
      <FormHoSo />
    </div>
  )
}

function TabMatKhau() {
  const queryClient = useQueryClient()
  const tongQuan = useQuery({ queryKey: KHOA_TONG_QUAN, queryFn: layTongQuanKhachHang })
  if (tongQuan.isPending) return <DangTai />
  if (tongQuan.isError) return <BaoLoi loi={tongQuan.error} thuLai={() => tongQuan.refetch()} />
  return (
    <div className="glass max-w-xl rounded-[28px] p-6">
      <p className="mb-4 font-display text-lg font-semibold">{tongQuan.data.coMatKhau ? 'Đổi mật khẩu' : 'Đặt mật khẩu'}</p>
      <FormDoiMatKhau coMatKhau={tongQuan.data.coMatKhau} khiXong={() => queryClient.invalidateQueries({ queryKey: KHOA_TONG_QUAN })} />
    </div>
  )
}

const DIA_CHI_TRONG: LuuDiaChi = { hoTenNhan: '', soDienThoai: '', diaChi: '', phuongXa: '', thanhPho: THANH_PHO_GIAO[0], macDinh: false }

function ModalDiaChi({ dangSua, mo, khiDong }: { dangSua: DiaChi | null; mo: boolean; khiDong: () => void }) {
  const queryClient = useQueryClient()
  const [d, setD] = useState<LuuDiaChi>(dangSua ? { ...dangSua, phuongXa: dangSua.phuongXa ?? '' } : DIA_CHI_TRONG)
  const [thieuPhuongXa, setThieuPhuongXa] = useState(false)
  const luu = useMutation({
    mutationFn: () => (dangSua ? suaDiaChi(dangSua.id, d) : themDiaChi(d)),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['dia-chi'] })
      khiDong()
    },
  })
  const gui = (su: FormEvent) => {
    su.preventDefault()
    if (!d.phuongXa) {
      setThieuPhuongXa(true)
      return
    }
    luu.mutate()
  }
  return (
    <Modal mo={mo} khiDoi={(m) => !m && khiDong()} tieuDe={dangSua ? 'Sửa địa chỉ' : 'Thêm địa chỉ'}>
      <form className="space-y-4" onSubmit={gui}>
        {dangSua && !dangSua.phuongXa && (
          <p className="flex gap-2 rounded-2xl bg-sun/10 p-3 text-xs text-sun">
            <TriangleAlert className="h-4 w-4 shrink-0" />
            Địa chỉ này lưu theo địa giới cũ. Chọn lại phường/xã mới và bỏ tên quận/huyện khỏi dòng số nhà.
          </p>
        )}
        <div className="grid grid-cols-2 gap-3">
          <Truong nhan="Người nhận *">
            <Input required maxLength={120} value={d.hoTenNhan} onChange={(su) => setD({ ...d, hoTenNhan: su.target.value })} />
          </Truong>
          <Truong nhan="Số điện thoại *">
            <Input required pattern={MAU_SDT} title={LOI_SDT} value={d.soDienThoai} onChange={(su) => setD({ ...d, soDienThoai: su.target.value })} />
          </Truong>
        </div>
        <Truong nhan="Tỉnh/thành phố *" goiY="cá sống chỉ giao 3 thành phố">
          <Select value={d.thanhPho} onChange={(su) => setD({ ...d, thanhPho: su.target.value })}>
            {THANH_PHO_GIAO.map((tp) => (
              <option key={tp}>{tp}</option>
            ))}
          </Select>
        </Truong>
        <Truong nhan="Phường/xã *" goiY="địa giới mới từ 01/07/2025" loi={thieuPhuongXa && !d.phuongXa ? 'Vui lòng chọn phường/xã' : undefined}>
          <ChonPhuongXa thanhPho={d.thanhPho} value={d.phuongXa} onChange={(phuongXa) => setD((cu) => ({ ...cu, phuongXa }))} coLoi={thieuPhuongXa && !d.phuongXa} />
        </Truong>
        <Truong nhan="Số nhà, tên đường *">
          <Input required maxLength={255} placeholder="Ví dụ: 12 Lê Lợi" value={d.diaChi} onChange={(su) => setD({ ...d, diaChi: su.target.value })} />
        </Truong>
        <label className="flex items-center gap-2 text-sm text-slate-300">
          <input type="checkbox" className="accent-aqua" checked={d.macDinh} onChange={(su) => setD({ ...d, macDinh: su.target.checked })} /> Đặt làm mặc định
        </label>
        <LoiThaoTac loi={luu.error} />
        <Button type="submit" className="w-full" disabled={luu.isPending}>
          Lưu địa chỉ
        </Button>
      </form>
    </Modal>
  )
}

function TabDiaChi() {
  const queryClient = useQueryClient()
  const diaChi = useQuery({ queryKey: ['dia-chi'], queryFn: laySoDiaChi })
  const [moForm, setMoForm] = useState(false)
  const [dangSua, setDangSua] = useState<DiaChi | null>(null)
  const xoa = useMutation({ mutationFn: xoaDiaChi, onSuccess: () => queryClient.invalidateQueries({ queryKey: ['dia-chi'] }) })
  if (diaChi.isPending) return <DangTai />
  if (diaChi.isError) return <BaoLoi loi={diaChi.error} thuLai={() => diaChi.refetch()} />
  return (
    <div className="space-y-4">
      <Button
        onClick={() => {
          setDangSua(null)
          setMoForm(true)
        }}
      >
        Thêm địa chỉ
      </Button>
      <p className="text-sm text-slate-400">
        Địa chỉ giao của lần mua đầu tiên được lưu làm mặc định. Khi gửi cá cho người khác, địa chỉ mới được thêm vào sổ, địa chỉ mặc định giữ nguyên.
      </p>
      <LoiThaoTac loi={xoa.error} />
      {diaChi.data.length === 0 && <Trong noiDung="Bạn chưa lưu địa chỉ nào." />}
      <div className="grid gap-4 md:grid-cols-2">
        {diaChi.data.map((d) => (
          <article key={d.id} className="glass rounded-3xl p-5 text-sm">
            <div className="flex items-start justify-between gap-2">
              <p className="font-semibold">{d.hoTenNhan}</p>
              <span className="flex flex-wrap justify-end gap-1">
                {d.macDinh && <Badge mau="kelp">Mặc định</Badge>}
                {!d.phuongXa && <Badge mau="sun">Cần cập nhật phường/xã</Badge>}
              </span>
            </div>
            <p className="mt-2 text-slate-400">{d.soDienThoai}</p>
            <p className="text-slate-400">{diaChiDayDu(d)}</p>
            <div className="mt-4 flex gap-2">
              <Button
                kieu="vien"
                coNut="nho"
                onClick={() => {
                  setDangSua(d)
                  setMoForm(true)
                }}
              >
                <Pencil className="h-3 w-3" /> Sửa
              </Button>
              <Button kieu="nguyHiem" coNut="nho" disabled={xoa.isPending} onClick={() => xoa.mutate(d.id)}>
                <Trash2 className="h-3 w-3" /> Xóa
              </Button>
            </div>
          </article>
        ))}
      </div>
      {moForm && <ModalDiaChi key={dangSua?.id ?? 'moi'} dangSua={dangSua} mo={moForm} khiDong={() => setMoForm(false)} />}
    </div>
  )
}

/** Danh sách nặng hơn một đơn nên hỏi lại thưa hơn trang tra cứu. */
const CHU_KY_DANH_SACH_MS = 10_000

function TabDonHang() {
  const queryClient = useQueryClient()
  const don = useQuery({
    queryKey: ['lich-su-don'],
    queryFn: layLichSuDon,
    // Vừa trả tiền xong mở trang này phải thấy ngay, không dùng bản nhớ tạm 30 giây trước
    refetchOnMount: 'always',
    refetchInterval: (q) => (q.state.data?.noiDung.some(dangChoTienVe) ? CHU_KY_DANH_SACH_MS : false),
  })
  const [danhGia, setDanhGia] = useState<MucDanhGia | null>(null)
  const [maBaoHanh, setMaBaoHanh] = useState<string | null>(null)
  if (don.isPending) return <DangTai />
  if (don.isError) return <BaoLoi loi={don.error} thuLai={() => don.refetch()} />
  if (don.data.noiDung.length === 0) {
    return (
      <Trong noiDung="Bạn chưa có đơn hàng nào.">
        <Link to={DUONG_DAN.danhSachCa}>
          <Button>Chọn cá ngay</Button>
        </Link>
      </Trong>
    )
  }
  return (
    <div className="glass divide-y divide-white/5 rounded-[28px]">
      {don.data.noiDung.map((d) => (
        <article key={d.maDon} className="grid gap-3 px-5 py-4 md:grid-cols-[150px_1fr_auto] md:items-center md:gap-6">
          <div>
            <Link to={`${DUONG_DAN.traCuuDon}?maDon=${d.maDon}&sdt=${d.sdtNhan}`} className="font-mono text-sm font-semibold hover:text-aqua">
              {d.maDon}
            </Link>
            <p className="text-xs text-slate-500">{formatNgayGio(d.taoLuc)}</p>
          </div>
          <ul className="min-w-0 space-y-1 text-sm">
            {d.chiTiet.map((dong) => (
              <li key={`${dong.sanPhamId}-${dong.donVi}-${dong.gioiTinh}`} className="flex items-center gap-2">
                <span className="truncate">
                  {dong.tenSanPham}{' '}
                  <span className="text-slate-500">
                    · {tenLuaChon(dong.donVi, dong.gioiTinh)} × {dong.soLuong}
                  </span>
                </span>
                {d.trangThai === 'HOAN_TAT' && (
                  <button
                    type="button"
                    onClick={() => setDanhGia({ maDon: d.maDon, sanPhamId: dong.sanPhamId, tenSanPham: dong.tenSanPham })}
                    className="inline-flex shrink-0 cursor-pointer items-center gap-1 text-xs text-sun hover:underline"
                  >
                    <Star className="h-3 w-3" /> Đánh giá
                  </button>
                )}
              </li>
            ))}
          </ul>
          <div className="flex flex-wrap items-center gap-3 md:justify-end">
            <span className="font-semibold tabular-nums">{formatTien(d.tongTien)}</span>
            <NhanThanhToan don={d} />
            <NhanTrangThai trangThai={d.trangThai} />
            {d.conHanBaoHanh && (
              <Button kieu="vien" coNut="nho" onClick={() => setMaBaoHanh(d.maDon)}>
                <Video className="h-3 w-3" /> Báo cá chết (24h)
              </Button>
            )}
          </div>
        </article>
      ))}
      <FormDanhGia muc={danhGia} khiDong={() => setDanhGia(null)} />
      <FormBaoHanh maDon={maBaoHanh} khiDong={() => setMaBaoHanh(null)} khiXong={() => queryClient.invalidateQueries({ queryKey: ['lich-su-don'] })} />
    </div>
  )
}

const TINH_TRANG_VOUCHER: Record<TinhTrangVoucher, { nhan: string; mau: MauNhan }> = {
  CON_DUNG: { nhan: 'Dùng được', mau: 'kelp' },
  DA_DUNG: { nhan: 'Đã dùng', mau: 'xam' },
  HET_HAN: { nhan: 'Hết hạn', mau: 'coral' },
  DA_TAT: { nhan: 'Đã thu hồi', mau: 'xam' },
}

function TheVoucher({ ma, phanTram, ngayHetHan, tinhTrang }: { ma: string; phanTram: number; ngayHetHan: string; tinhTrang: TinhTrangVoucher }) {
  const [daChep, setDaChep] = useState(false)
  const conDung = tinhTrang === 'CON_DUNG'
  return (
    <article className={cn('glass flex items-center gap-4 rounded-3xl p-5', !conDung && 'opacity-60')}>
      <span className="grid h-14 w-16 shrink-0 place-items-center rounded-2xl bg-orchid/15 font-display text-base font-bold text-orchid">-{phanTram}%</span>
      <div className="min-w-0 flex-1">
        <p className="font-mono font-semibold tracking-wider">{ma}</p>
        <p className="text-xs text-slate-400">
          {conDung ? 'Hạn dùng đến' : 'Hạn'} {formatNgay(ngayHetHan)} · dùng 1 lần
        </p>
        <Badge mau={TINH_TRANG_VOUCHER[tinhTrang].mau} className="mt-2">
          {TINH_TRANG_VOUCHER[tinhTrang].nhan}
        </Badge>
      </div>
      {conDung && (
        <Button
          kieu="vien"
          coNut="nho"
          onClick={async () => {
            if (await chepVanBan(ma)) setDaChep(true)
          }}
        >
          {daChep ? <Check className="h-3 w-3" /> : <Copy className="h-3 w-3" />} {daChep ? 'Đã chép' : 'Chép mã'}
        </Button>
      )}
    </article>
  )
}

function TabVoucher() {
  const voucher = useQuery({ queryKey: ['voucher-cua-toi'], queryFn: layVoucherCuaToi })
  if (voucher.isPending) return <DangTai />
  if (voucher.isError) return <BaoLoi loi={voucher.error} thuLai={() => voucher.refetch()} />
  if (voucher.data.length === 0) return <Trong noiDung="Bạn chưa có voucher nào. Cửa hàng tặng voucher riêng cho khách mua thường xuyên." />
  return (
    <div className="space-y-4">
      <p className="text-sm text-slate-400">Voucher cửa hàng tặng riêng cho bạn. Mã tự hiện ở bước thanh toán khi bạn đăng nhập.</p>
      <div className="grid gap-4 md:grid-cols-2">
        {voucher.data.map((v) => (
          <TheVoucher key={v.ma} {...v} />
        ))}
      </div>
    </div>
  )
}

function TabBaoHanh() {
  const baoHanh = useQuery({ queryKey: ['bao-hanh'], queryFn: layBaoHanhCuaToi })
  if (baoHanh.isPending) return <DangTai />
  if (baoHanh.isError) return <BaoLoi loi={baoHanh.error} thuLai={() => baoHanh.refetch()} />
  if (baoHanh.data.noiDung.length === 0) return <Trong noiDung="Bạn chưa có yêu cầu bảo hành nào." />
  return (
    <div className="grid gap-4 md:grid-cols-2">
      {baoHanh.data.noiDung.map((y) => (
        <article key={y.id} className="glass rounded-3xl p-5 text-sm">
          <div className="flex items-center justify-between gap-2">
            <p className="font-display font-semibold">{y.maDon}</p>
            {y.xuLyLuc ? <Badge mau="kelp">Đã xử lý</Badge> : <Badge mau="sun">Đang chờ</Badge>}
          </div>
          <p className="mt-2 text-slate-300">{y.moTa}</p>
          <p className="mt-1 text-xs text-slate-500">Báo {y.soCaChet} cá chết</p>
          {y.hinhThuc && (
            <p className="mt-2 font-semibold text-white">
              {TEN_HINH_THUC_BAO_HANH[y.hinhThuc]}
              {y.hinhThuc === 'HOAN_TIEN' && y.soTienHoan ? ` · ${formatTien(y.soTienHoan)}` : y.hinhThuc === 'DOI_CA' ? ` · ${y.soCaChet} con` : ''}
            </p>
          )}
          {y.ketQua && (
            <p className="mt-2 flex gap-2 text-kelp">
              <MessageSquareText className="h-4 w-4 shrink-0" />
              {y.ketQua}
            </p>
          )}
          <p className="mt-2 text-xs text-slate-500">Gửi lúc {formatNgayGio(y.taoLuc)}</p>
        </article>
      ))}
    </div>
  )
}

const CAC_TAB = [
  { ma: 'don', nhan: 'Đơn hàng', icon: Package },
  { ma: 'ho-so', nhan: 'Thông tin', icon: UserRound },
  { ma: 'mat-khau', nhan: 'Đổi mật khẩu', icon: KeyRound },
  { ma: 'dia-chi', nhan: 'Sổ địa chỉ', icon: MapPin },
  { ma: 'voucher', nhan: 'Voucher', icon: Ticket },
  { ma: 'bao-hanh', nhan: 'Bảo hành', icon: ShieldCheck },
] as const

export function TaiKhoan() {
  const phien = usePhienStore((s) => s.phien)
  const dangXuat = usePhienStore((s) => s.dangXuat)
  const queryClient = useQueryClient()
  const dieuHuong = useNavigate()
  const viTri = useLocation()
  const [tab, setTab] = useState<(typeof CAC_TAB)[number]['ma']>('don')

  if (!phien) return <Navigate to={DUONG_DAN.dangNhap} state={{ tu: viTri.pathname }} replace />
  if (laNhanSu(phien.vaiTro)) return <Navigate to={DUONG_DAN.quanTri} replace />

  return (
    <>
      <DauTrang
        nhanPhu="Tài khoản"
        tieuDe={
          <>
            Chào <span className="text-iridescent">{phien.hoTen}</span>
          </>
        }
      >
        <div className="mt-8 flex flex-wrap items-center gap-2">
          {CAC_TAB.map(({ ma, nhan, icon: Icon }) => (
            <button key={ma} type="button" aria-pressed={tab === ma} onClick={() => setTab(ma)} className={cn('flex cursor-pointer items-center gap-2 rounded-full border px-4 py-2 text-sm transition', tab === ma ? 'border-aqua/60 bg-aqua/10 text-white' : 'border-white/10 text-slate-400 hover:text-white')}>
              <Icon className="h-4 w-4" /> {nhan}
            </button>
          ))}
          <button
            type="button"
            onClick={() => {
              dangXuat()
              queryClient.clear()
              dieuHuong(DUONG_DAN.trangChu)
            }}
            className="ml-auto flex cursor-pointer items-center gap-2 text-sm text-slate-400 hover:text-coral"
          >
            <LogOut className="h-4 w-4" /> Đăng xuất
          </button>
        </div>
      </DauTrang>
      <div className="mx-auto max-w-7xl px-6">
        {tab === 'don' && <TabDonHang />}
        {tab === 'ho-so' && <TabHoSo />}
        {tab === 'mat-khau' && <TabMatKhau />}
        {tab === 'dia-chi' && <TabDiaChi />}
        {tab === 'voucher' && <TabVoucher />}
        {tab === 'bao-hanh' && <TabBaoHanh />}
      </div>
    </>
  )
}
