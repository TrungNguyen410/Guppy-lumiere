import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { ImagePlus, KeyRound, Store, Trash2, UserRound } from 'lucide-react'
import { useEffect, useState, type ChangeEvent, type FormEvent, type ReactNode } from 'react'
import { KHOA_CAI_DAT, luuCaiDat, useCaiDat, type CaiDatCuaHang } from '@/entities/cai-dat/api'
import { capNhatTaiKhoan, doiMatKhau, layTaiKhoan, type TaiKhoan } from '@/entities/nguoi-dung/api'
import { usePhienStore } from '@/entities/nguoi-dung/phien'
import { LOI_SDT, MAU_SDT } from '@/shared/lib/soDienThoai'
import { Button } from '@/shared/ui/Button'
import { Input, Truong } from '@/shared/ui/Input'
import { Logo } from '@/shared/ui/Logo'
import { TieuDeQuanTri } from '@/shared/ui/TieuDe'
import { BaoLoi, DangTai, LoiThaoTac } from '@/shared/ui/TrangThaiDuLieu'

/** Khớp DO_DAI_LOGO_TOI_DA ở backend: ảnh 512 KB thành khoảng 700.000 ký tự base64. */
const LOGO_TOI_DA_BYTE = 512 * 1024
const KIEU_LOGO = ['image/png', 'image/jpeg', 'image/webp', 'image/gif', 'image/svg+xml']

function KhoiCaiDat({ icon: Icon, tieuDe, moTa, children }: { icon: typeof Store; tieuDe: string; moTa: string; children: ReactNode }) {
  return (
    <section className="rounded-3xl border border-white/10 bg-white/[.03] p-6">
      <div className="mb-5 flex items-start gap-3">
        <span className="grid h-10 w-10 shrink-0 place-items-center rounded-2xl bg-aqua/10 text-aqua">
          <Icon className="h-5 w-5" />
        </span>
        <div>
          <h2 className="font-display text-lg font-semibold">{tieuDe}</h2>
          <p className="text-sm text-slate-400">{moTa}</p>
        </div>
      </div>
      {children}
    </section>
  )
}

function ThongBaoThanhCong({ noiDung }: { noiDung: string | null }) {
  if (!noiDung) return null
  return (
    <p className="rounded-2xl border border-kelp/30 bg-kelp/10 px-4 py-3 text-sm text-kelp" role="status">
      {noiDung}
    </p>
  )
}

function docAnh(tep: File): Promise<string> {
  return new Promise((xong, loi) => {
    const doc = new FileReader()
    doc.onload = () => xong(String(doc.result))
    doc.onerror = () => loi(new Error('Không đọc được tệp ảnh'))
    doc.readAsDataURL(tep)
  })
}

function FormCuaHang({ banDau }: { banDau: CaiDatCuaHang }) {
  const queryClient = useQueryClient()
  const [d, setD] = useState<CaiDatCuaHang>(banDau)
  const [loiAnh, setLoiAnh] = useState<string | null>(null)
  const [daLuu, setDaLuu] = useState<string | null>(null)
  const luu = useMutation({
    mutationFn: () => luuCaiDat({ ...d, facebookUrl: d.facebookUrl?.trim() || null }),
    onSuccess: (moi) => {
      queryClient.setQueryData(KHOA_CAI_DAT, moi)
      setD(moi)
      setDaLuu('Đã lưu. Đầu trang, chân trang và biểu tượng tab đã đổi theo.')
    },
  })
  const doi = (khoa: keyof CaiDatCuaHang) => (su: ChangeEvent<HTMLInputElement>) => {
    setDaLuu(null)
    setD({ ...d, [khoa]: su.target.value })
  }

  const chonAnh = async (su: ChangeEvent<HTMLInputElement>) => {
    const tep = su.target.files?.[0]
    su.target.value = ''
    if (!tep) return
    setDaLuu(null)
    if (!KIEU_LOGO.includes(tep.type)) return setLoiAnh('Chỉ nhận ảnh PNG, JPG, WEBP, GIF hoặc SVG')
    if (tep.size > LOGO_TOI_DA_BYTE) return setLoiAnh('Ảnh quá lớn, chọn ảnh dưới 512 KB')
    try {
      setD({ ...d, logo: await docAnh(tep) })
      setLoiAnh(null)
    } catch (loi) {
      setLoiAnh((loi as Error).message)
    }
  }

  const gui = (su: FormEvent) => {
    su.preventDefault()
    luu.mutate()
  }

  return (
    <form onSubmit={gui} className="space-y-5">
      <div className="flex flex-wrap items-center gap-5 rounded-2xl border border-white/10 bg-abyss/40 p-4">
        <div className="pointer-events-none">
          <Logo ten={d.tenCuaHang || ' '} khauHieu={d.khauHieu} anh={d.logo} />
        </div>
        <div className="ml-auto flex flex-wrap gap-2">
          <label className="inline-flex h-10 cursor-pointer items-center gap-2 rounded-full border border-white/15 px-5 text-sm transition hover:border-aqua/60 hover:text-aqua">
            <ImagePlus className="h-4 w-4" /> {d.logo ? 'Đổi logo' : 'Tải logo lên'}
            <input type="file" accept={KIEU_LOGO.join(',')} className="sr-only" onChange={chonAnh} />
          </label>
          {d.logo && (
            <Button
              kieu="nguyHiem"
              onClick={() => {
                setDaLuu(null)
                setD({ ...d, logo: null })
              }}
            >
              <Trash2 className="h-4 w-4" /> Bỏ logo
            </Button>
          )}
        </div>
        <p className="w-full text-xs text-slate-500">Ảnh vuông, tối đa 512 KB. Bỏ logo thì dùng biểu tượng cá mặc định. Bấm Lưu để áp dụng.</p>
        {loiAnh && <p className="w-full text-xs text-coral">{loiAnh}</p>}
      </div>
      <div className="grid gap-4 md:grid-cols-2">
        <Truong nhan="Tên cửa hàng *" goiY="từ cuối được tô màu">
          <Input required maxLength={80} value={d.tenCuaHang} onChange={doi('tenCuaHang')} />
        </Truong>
        <Truong nhan="Khẩu hiệu *">
          <Input required maxLength={120} value={d.khauHieu} onChange={doi('khauHieu')} />
        </Truong>
        <Truong nhan="Hotline *">
          <Input required pattern="[0-9][0-9 .]{7,19}" title="Chữ số, khoảng trắng hoặc dấu chấm, 8–20 ký tự" value={d.hotline} onChange={doi('hotline')} />
        </Truong>
        <Truong nhan="Email liên hệ *">
          <Input required type="email" maxLength={160} value={d.emailLienHe} onChange={doi('emailLienHe')} />
        </Truong>
        <Truong nhan="Địa chỉ *" className="md:col-span-2">
          <Input required maxLength={255} value={d.diaChi} onChange={doi('diaChi')} />
        </Truong>
        <Truong nhan="Giờ mở cửa *">
          <Input required maxLength={60} value={d.gioMoCua} onChange={doi('gioMoCua')} />
        </Truong>
        <Truong nhan="Trang Facebook" goiY="không bắt buộc">
          <Input type="url" pattern="https://.*" title="Bắt đầu bằng https://" maxLength={255} placeholder="https://facebook.com/…" value={d.facebookUrl ?? ''} onChange={doi('facebookUrl')} />
        </Truong>
      </div>
      <LoiThaoTac loi={luu.error} />
      <ThongBaoThanhCong noiDung={daLuu} />
      <Button type="submit" disabled={luu.isPending}>
        {luu.isPending ? 'Đang lưu…' : 'Lưu thông tin cửa hàng'}
      </Button>
    </form>
  )
}

function FormHoSo({ taiKhoan }: { taiKhoan: TaiKhoan }) {
  const queryClient = useQueryClient()
  const doiHoTen = usePhienStore((s) => s.doiHoTen)
  const [hoTen, setHoTen] = useState(taiKhoan.hoTen)
  const [soDienThoai, setSoDienThoai] = useState(taiKhoan.soDienThoai ?? '')
  const [daLuu, setDaLuu] = useState<string | null>(null)
  const luu = useMutation({
    mutationFn: () => capNhatTaiKhoan({ hoTen, soDienThoai }),
    onSuccess: (moi) => {
      queryClient.setQueryData(['tai-khoan'], moi)
      doiHoTen(moi.hoTen)
      setDaLuu('Đã lưu thông tin tài khoản.')
    },
  })
  return (
    <form
      className="space-y-4"
      onSubmit={(su) => {
        su.preventDefault()
        luu.mutate()
      }}
    >
      <Truong nhan="Email đăng nhập" goiY="không đổi được">
        <Input disabled value={taiKhoan.email} />
      </Truong>
      <Truong nhan="Họ tên *">
        <Input
          required
          maxLength={120}
          value={hoTen}
          onChange={(su) => {
            setDaLuu(null)
            setHoTen(su.target.value)
          }}
        />
      </Truong>
      <Truong nhan="Số điện thoại *">
        <Input
          required
          pattern={MAU_SDT}
          title={LOI_SDT}
          inputMode="numeric"
          value={soDienThoai}
          onChange={(su) => {
            setDaLuu(null)
            setSoDienThoai(su.target.value.trim())
          }}
        />
      </Truong>
      <LoiThaoTac loi={luu.error} />
      <ThongBaoThanhCong noiDung={daLuu} />
      <Button type="submit" disabled={luu.isPending}>
        {luu.isPending ? 'Đang lưu…' : 'Lưu thông tin'}
      </Button>
    </form>
  )
}

function FormDoiMatKhau({ coMatKhau }: { coMatKhau: boolean }) {
  const [hienTai, setHienTai] = useState('')
  const [moi, setMoi] = useState('')
  const [nhapLai, setNhapLai] = useState('')
  const [daDoi, setDaDoi] = useState<string | null>(null)
  const khongKhop = nhapLai.length > 0 && moi !== nhapLai
  const doi = useMutation({
    mutationFn: () => doiMatKhau({ matKhauHienTai: coMatKhau ? hienTai : undefined, matKhauMoi: moi }),
    onSuccess: () => {
      setHienTai('')
      setMoi('')
      setNhapLai('')
      setDaDoi('Đã đổi mật khẩu. Lần đăng nhập sau dùng mật khẩu mới.')
    },
  })
  useEffect(() => {
    if (hienTai || moi || nhapLai) setDaDoi(null)
  }, [hienTai, moi, nhapLai])
  return (
    <form
      className="space-y-4"
      onSubmit={(su) => {
        su.preventDefault()
        if (!khongKhop) doi.mutate()
      }}
    >
      {coMatKhau && (
        <Truong nhan="Mật khẩu hiện tại *">
          <Input required type="password" autoComplete="current-password" maxLength={72} value={hienTai} onChange={(su) => setHienTai(su.target.value)} />
        </Truong>
      )}
      <Truong nhan="Mật khẩu mới *" goiY="8–72 ký tự, không dấu">
        <Input required type="password" autoComplete="new-password" minLength={8} maxLength={72} pattern="[\x00-\x7F]*" title="Mật khẩu không dùng ký tự có dấu" value={moi} onChange={(su) => setMoi(su.target.value)} />
      </Truong>
      <Truong nhan="Nhập lại mật khẩu mới *" loi={khongKhop ? 'Hai mật khẩu chưa khớp' : undefined}>
        <Input required type="password" autoComplete="new-password" maxLength={72} value={nhapLai} onChange={(su) => setNhapLai(su.target.value)} />
      </Truong>
      <LoiThaoTac loi={doi.error} />
      <ThongBaoThanhCong noiDung={daDoi} />
      <Button type="submit" disabled={doi.isPending || khongKhop}>
        {doi.isPending ? 'Đang đổi…' : 'Đổi mật khẩu'}
      </Button>
    </form>
  )
}

/** Admin sửa thông tin cửa hàng; mọi nhân sự sửa hồ sơ và mật khẩu của chính mình. */
export function CaiDat() {
  const laAdmin = usePhienStore((s) => s.phien?.vaiTro === 'ADMIN')
  const caiDat = useCaiDat()
  const taiKhoan = useQuery({ queryKey: ['tai-khoan'], queryFn: layTaiKhoan })
  // placeholderData là giá trị mặc định, chờ dữ liệu thật để form không bị ghi đè bằng giá trị mẫu
  const caiDatThat = caiDat.isPlaceholderData ? undefined : caiDat.data

  return (
    <div>
      <TieuDeQuanTri nhanPhu="Hệ thống" tieuDe="Cài đặt" moTa={laAdmin ? 'Thông tin cửa hàng hiển thị cho khách, và tài khoản của bạn.' : 'Thông tin và mật khẩu tài khoản của bạn.'} />
      <div className="grid gap-6 xl:grid-cols-[1.4fr_1fr]">
        {laAdmin && (
          <KhoiCaiDat icon={Store} tieuDe="Thông tin cửa hàng" moTa="Logo, tên và liên hệ hiện ở đầu trang, chân trang của website.">
            {caiDat.isError && <BaoLoi loi={caiDat.error} thuLai={() => caiDat.refetch()} />}
            {!caiDat.isError && !caiDatThat && <DangTai />}
            {caiDatThat && <FormCuaHang banDau={caiDatThat} />}
          </KhoiCaiDat>
        )}
        <div className="space-y-6">
          <KhoiCaiDat icon={UserRound} tieuDe="Tài khoản của tôi" moTa="Họ tên hiện ở góc menu quản trị.">
            {taiKhoan.isPending && <DangTai />}
            {taiKhoan.isError && <BaoLoi loi={taiKhoan.error} thuLai={() => taiKhoan.refetch()} />}
            {taiKhoan.data && <FormHoSo key={taiKhoan.data.id} taiKhoan={taiKhoan.data} />}
          </KhoiCaiDat>
          <KhoiCaiDat icon={KeyRound} tieuDe="Đổi mật khẩu" moTa="Nên đổi mật khẩu mẫu ngay khi đưa vào dùng thật.">
            {taiKhoan.data && <FormDoiMatKhau coMatKhau={taiKhoan.data.coMatKhau} />}
          </KhoiCaiDat>
        </div>
      </div>
    </div>
  )
}
