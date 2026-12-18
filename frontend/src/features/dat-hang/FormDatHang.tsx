import { LOI_SDT, REGEX_SDT } from '@/shared/lib/soDienThoai'
import { zodResolver } from '@hookform/resolvers/zod'
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { motion } from 'framer-motion'
import { Banknote, Check, Landmark, MapPin, Plus, Tag, Ticket, TriangleAlert, X } from 'lucide-react'
import { useEffect, useState } from 'react'
import { useForm } from 'react-hook-form'
import { z } from 'zod'
import { datHang, kiemTraMaGiamGia } from '@/entities/don-hang/api'
import type { DonHang, KetQuaApMa, PhuongThucThanhToan } from '@/entities/don-hang/model'
import { layHoSo, laySoDiaChi, layVoucherCuaToi } from '@/entities/nguoi-dung/api'
import { diaChiDayDu, THANH_PHO_GIAO, type DiaChi } from '@/entities/nguoi-dung/model'
import { ChonPhuongXa } from '@/entities/nguoi-dung/ui/ChonPhuongXa'
import { usePhienStore } from '@/entities/nguoi-dung/phien'
import { cn } from '@/shared/lib/cn'
import { Button } from '@/shared/ui/Button'
import { Input, Textarea, Truong } from '@/shared/ui/Input'
import { LoiThaoTac } from '@/shared/ui/TrangThaiDuLieu'

const luocDo = z.object({
  hoTen: z.string().trim().min(1, 'Vui lòng nhập họ tên').max(120),
  soDienThoai: z.string().regex(REGEX_SDT, LOI_SDT),
  diaChi: z.string().trim().min(1, 'Vui lòng nhập số nhà, tên đường').max(255),
  phuongXa: z.string().min(1, 'Vui lòng chọn phường/xã').max(60),
  thanhPho: z.enum(THANH_PHO_GIAO),
  ghiChu: z.string().max(500).optional(),
  phuongThuc: z.enum(['COD', 'CHUYEN_KHOAN']),
})

type DuLieu = z.infer<typeof luocDo>

/** Địa chỉ đã lưu đang chọn, hoặc 'moi' là nhập địa chỉ khác. */
type LuaChonNoiGiao = number | 'moi'

const NOI_GIAO_TRONG = { hoTen: '', soDienThoai: '', diaChi: '', phuongXa: '', thanhPho: THANH_PHO_GIAO[0] } as const

function tuSoDiaChi(dc: DiaChi): Pick<DuLieu, 'hoTen' | 'soDienThoai' | 'diaChi' | 'phuongXa' | 'thanhPho'> {
  return { hoTen: dc.hoTenNhan, soDienThoai: dc.soDienThoai, diaChi: dc.diaChi, phuongXa: dc.phuongXa ?? '', thanhPho: dc.thanhPho as DuLieu['thanhPho'] }
}

/** Mặc định chọn địa chỉ mặc định đã có phường/xã; địa chỉ cũ thiếu phường/xã thì mở form điền sẵn để khách chọn lại. */
function luaChonBanDau(soDiaChi: DiaChi[]): LuaChonNoiGiao {
  const macDinh = soDiaChi.find((d) => d.macDinh)
  if (macDinh?.phuongXa) return macDinh.id
  return soDiaChi.find((d) => d.phuongXa)?.id ?? 'moi'
}

const CAC_PHUONG_THUC: { ma: PhuongThucThanhToan; icon: typeof Banknote; ten: string; moTa: string }[] = [
  { ma: 'COD', icon: Banknote, ten: 'Thanh toán khi nhận (COD)', moTa: 'Kiểm tra cá còn khỏe rồi mới trả tiền' },
  { ma: 'CHUYEN_KHOAN', icon: Landmark, ten: 'Chuyển khoản ngân hàng', moTa: 'Quét mã QR, đơn được ghi nhận thanh toán khi tiền về' },
]

interface Props {
  tamTinh: number
  coTheDat: boolean
  khiApMa: (ketQua: KetQuaApMa | null) => void
  khiThanhCong: (don: DonHang) => void
}

export function FormDatHang({ tamTinh, coTheDat, khiApMa, khiThanhCong }: Props) {
  const laThanhVien = usePhienStore((s) => s.phien?.vaiTro === 'KHACH_HANG')
  const queryClient = useQueryClient()
  const [maNhap, setMaNhap] = useState('')
  const [maDaAp, setMaDaAp] = useState<KetQuaApMa | null>(null)
  const {
    register,
    handleSubmit,
    setValue,
    watch,
    reset,
    formState: { errors },
  } = useForm<DuLieu>({
    resolver: zodResolver(luocDo),
    defaultValues: { ...NOI_GIAO_TRONG, ghiChu: '', phuongThuc: 'COD' },
  })
  const thanhPho = watch('thanhPho')
  const phuongXa = watch('phuongXa')
  const phuongThuc = watch('phuongThuc')

  // Thành viên chọn trong sổ địa chỉ; lần mua đầu thì điền sẵn họ tên, SĐT từ hồ sơ
  const hoSo = useQuery({ queryKey: ['ho-so'], queryFn: layHoSo, enabled: laThanhVien })
  const soDiaChi = useQuery({ queryKey: ['dia-chi'], queryFn: laySoDiaChi, enabled: laThanhVien })
  const voucher = useQuery({ queryKey: ['voucher-cua-toi'], queryFn: layVoucherCuaToi, enabled: laThanhVien })
  const voucherDungDuoc = (voucher.data ?? []).filter((v) => v.tinhTrang === 'CON_DUNG')
  const [noiGiao, setNoiGiao] = useState<LuaChonNoiGiao>('moi')
  const daLuu = soDiaChi.data ?? []

  useEffect(() => {
    if (!hoSo.data || !soDiaChi.data) return
    const chon = luaChonBanDau(soDiaChi.data)
    setNoiGiao(chon)
    const macDinh = soDiaChi.data.find((d) => d.macDinh)
    const goc = typeof chon === 'number' ? soDiaChi.data.find((d) => d.id === chon) : macDinh
    reset((cu) => ({
      ...cu,
      ...(goc ? tuSoDiaChi(goc) : { hoTen: hoSo.data.hoTen, soDienThoai: hoSo.data.soDienThoai ?? '' }),
    }))
  }, [hoSo.data, soDiaChi.data, reset])

  function chonNoiGiao(chon: LuaChonNoiGiao) {
    const dc = typeof chon === 'number' ? daLuu.find((d) => d.id === chon) : undefined
    // Địa chỉ cũ chưa có phường/xã: mở form điền sẵn để khách chọn lại phường/xã
    setNoiGiao(dc && !dc.phuongXa ? 'moi' : chon)
    reset((cu) => ({ ...cu, ...(dc ? tuSoDiaChi(dc) : NOI_GIAO_TRONG) }), { keepDefaultValues: true })
  }

  const hienFormNhap = !laThanhVien || daLuu.length === 0 || noiGiao === 'moi'
  const loiDiaChiDaLuu = !hienFormNhap && (errors.hoTen || errors.soDienThoai || errors.diaChi || errors.phuongXa)

  const apMa = useMutation({
    mutationFn: (ma: string) => kiemTraMaGiamGia(ma.trim(), tamTinh),
    onSuccess: (ketQua) => {
      setMaDaAp(ketQua)
      khiApMa(ketQua)
    },
  })

  // Giỏ đổi thì số tiền giảm cũ không còn đúng, tính lại theo tạm tính mới
  useEffect(() => {
    if (!maDaAp) return
    kiemTraMaGiamGia(maDaAp.ma, tamTinh).then(khiApMa).catch(() => boMa())
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [tamTinh])

  function boMa() {
    setMaDaAp(null)
    setMaNhap('')
    khiApMa(null)
    apMa.reset()
  }

  const dat = useMutation({
    mutationFn: (d: DuLieu) => datHang({ ...d, ghiChu: d.ghiChu || undefined, maGiamGia: maDaAp?.ma }),
    onSuccess: async (don) => {
      await queryClient.invalidateQueries({ queryKey: ['gio-hang'] })
      khiThanhCong(don)
    },
  })

  return (
    <form onSubmit={handleSubmit((d) => dat.mutate(d))} className="space-y-6" noValidate>
      <div className="glass rounded-[28px] p-6">
        <p className="mb-5 flex items-center gap-3 font-display text-lg font-semibold">
          <span className="grid h-7 w-7 place-items-center rounded-full bg-aqua/15 text-sm text-aqua">1</span> Thông tin nhận cá
        </p>
        {laThanhVien && daLuu.length > 0 && (
          <div className="mb-5 space-y-2" role="radiogroup" aria-label="Chọn nơi giao">
            {daLuu.map((dc) => (
              <button
                type="button"
                role="radio"
                key={dc.id}
                aria-checked={noiGiao === dc.id}
                onClick={() => chonNoiGiao(dc.id)}
                className={cn(
                  'flex w-full cursor-pointer items-start gap-3 rounded-2xl border px-4 py-3 text-left text-sm transition',
                  noiGiao === dc.id ? 'border-aqua/60 bg-aqua/10' : 'border-white/10 hover:border-white/25',
                )}
              >
                <MapPin className={cn('mt-0.5 h-4 w-4 shrink-0', noiGiao === dc.id ? 'text-aqua' : 'text-slate-500')} />
                <span className="min-w-0 flex-1">
                  <span className="font-semibold text-white">{dc.hoTenNhan}</span>
                  <span className="text-slate-400"> · {dc.soDienThoai}</span>
                  {dc.macDinh && <span className="ml-2 rounded-full bg-kelp/15 px-2 py-0.5 text-[11px] text-kelp">Mặc định</span>}
                  <span className="block text-slate-400">{diaChiDayDu(dc)}</span>
                  {!dc.phuongXa && <span className="mt-1 block text-xs text-sun">Địa chỉ theo địa giới cũ, cần chọn lại phường/xã</span>}
                </span>
                {noiGiao === dc.id && <Check className="h-4 w-4 shrink-0 text-aqua" />}
              </button>
            ))}
            <button
              type="button"
              role="radio"
              aria-checked={noiGiao === 'moi'}
              onClick={() => chonNoiGiao('moi')}
              className={cn(
                'flex w-full cursor-pointer items-center gap-3 rounded-2xl border border-dashed px-4 py-3 text-left text-sm transition',
                noiGiao === 'moi' ? 'border-aqua/60 bg-aqua/10 text-white' : 'border-white/15 text-slate-300 hover:border-white/30',
              )}
            >
              <Plus className="h-4 w-4 shrink-0" /> Giao đến địa chỉ khác (gửi cho người thân, bạn bè…)
            </button>
          </div>
        )}
        {loiDiaChiDaLuu && (
          <p className="mb-4 flex gap-2 rounded-2xl bg-coral/10 p-3 text-xs text-coral" role="alert">
            <TriangleAlert className="h-4 w-4 shrink-0" /> Địa chỉ đã lưu này thiếu thông tin. Hãy chọn “Giao đến địa chỉ khác” hoặc sửa trong Sổ địa chỉ.
          </p>
        )}
        <div className="grid gap-4 md:grid-cols-2">
          {hienFormNhap && (
            <>
              {laThanhVien && (
                <p className="text-xs text-slate-400 md:col-span-2">
                  {daLuu.length === 0
                    ? 'Lần mua đầu tiên: địa chỉ này sẽ được lưu làm địa chỉ mặc định. Từ 01/07/2025 địa chỉ chỉ còn phường/xã và tỉnh/thành, không ghi quận/huyện.'
                    : 'Địa chỉ này được thêm vào sổ địa chỉ để lần sau chọn nhanh, địa chỉ mặc định giữ nguyên.'}
                </p>
              )}
              <Truong nhan="Họ và tên người nhận *" loi={errors.hoTen?.message}>
                <Input placeholder="Nguyễn Văn A" autoComplete="name" {...register('hoTen')} />
              </Truong>
              <Truong nhan="Số điện thoại *" goiY="dùng để tra cứu đơn" loi={errors.soDienThoai?.message}>
                <Input placeholder="09xx xxx xxx" autoComplete="tel" {...register('soDienThoai')} />
              </Truong>
              <div className="md:col-span-2">
                <p className="mb-1.5 flex items-center justify-between text-xs font-medium text-slate-300">
                  Tỉnh / Thành phố *<span className="font-normal text-slate-500">cá sống chỉ giao hỏa tốc 3 thành phố</span>
                </p>
                <div className="grid grid-cols-3 gap-2">
                  {THANH_PHO_GIAO.map((tp) => (
                    <button
                      type="button"
                      key={tp}
                      aria-pressed={thanhPho === tp}
                      onClick={() => setValue('thanhPho', tp)}
                      className={cn('cursor-pointer rounded-2xl border px-3 py-3 text-sm transition', thanhPho === tp ? 'border-aqua/60 bg-aqua/10 text-white' : 'border-white/10 text-slate-400 hover:border-white/25')}
                    >
                      {tp}
                    </button>
                  ))}
                </div>
              </div>
              <Truong nhan="Phường / Xã *" goiY="địa giới mới" loi={errors.phuongXa?.message}>
                <ChonPhuongXa thanhPho={thanhPho} value={phuongXa} onChange={(px) => setValue('phuongXa', px, { shouldValidate: Boolean(errors.phuongXa) || px !== '' })} coLoi={Boolean(errors.phuongXa)} />
              </Truong>
              <Truong nhan="Số nhà, tên đường *" loi={errors.diaChi?.message}>
                <Input placeholder="Ví dụ: 12 Lê Lợi" autoComplete="address-line1" {...register('diaChi')} />
              </Truong>
            </>
          )}
          <Truong nhan="Ghi chú" goiY="không bắt buộc" className="md:col-span-2" loi={errors.ghiChu?.message}>
            <Textarea placeholder="Giao giờ hành chính, gọi trước 15 phút…" {...register('ghiChu')} />
          </Truong>
        </div>
      </div>

      <div className="glass rounded-[28px] p-6">
        <p className="mb-5 flex items-center gap-3 font-display text-lg font-semibold">
          <span className="grid h-7 w-7 place-items-center rounded-full bg-aqua/15 text-sm text-aqua">2</span> Phương thức thanh toán
        </p>
        <div className="grid gap-3 md:grid-cols-2">
          {CAC_PHUONG_THUC.map(({ ma, icon: Icon, ten, moTa }) => (
            <button
              type="button"
              key={ma}
              aria-pressed={phuongThuc === ma}
              onClick={() => setValue('phuongThuc', ma)}
              className={cn('relative flex cursor-pointer items-start gap-4 rounded-2xl border p-4 text-left transition', phuongThuc === ma ? 'border-transparent bg-white/[.05]' : 'border-white/10 hover:border-white/25')}
            >
              {phuongThuc === ma && <motion.span layoutId="vien-thanh-toan" className="border-iridescent absolute inset-0 rounded-2xl" />}
              <span className="relative grid h-11 w-11 shrink-0 place-items-center rounded-xl bg-white/5">
                <Icon className="h-5 w-5 text-aqua" />
              </span>
              <span className="relative">
                <span className="block text-sm font-semibold">{ten}</span>
                <span className="text-xs text-slate-400">{moTa}</span>
              </span>
              {phuongThuc === ma && <Check className="relative ml-auto h-5 w-5 shrink-0 text-aqua" />}
            </button>
          ))}
        </div>
        {phuongThuc === 'CHUYEN_KHOAN' && <p className="mt-3 text-xs text-slate-400">Mã QR và nội dung chuyển khoản hiện ngay sau khi đặt hàng, kèm mã đơn của bạn.</p>}
      </div>

      <div className="glass rounded-[28px] p-6">
        <p className="mb-3 flex items-center gap-2 text-sm font-semibold">
          <Tag className="h-4 w-4 text-aqua" /> Mã giảm giá
        </p>
        {maDaAp ? (
          <p className="flex items-center justify-between rounded-2xl border border-kelp/30 bg-kelp/10 px-4 py-3 text-sm text-kelp">
            <span>
              Đã áp mã <b>{maDaAp.ma}</b> (giảm {maDaAp.phanTram}%)
            </span>
            <button type="button" aria-label="Bỏ mã giảm giá" onClick={boMa} className="cursor-pointer hover:text-white">
              <X className="h-4 w-4" />
            </button>
          </p>
        ) : (
          <div className="flex gap-2">
            <Input aria-label="Mã giảm giá" value={maNhap} onChange={(su) => setMaNhap(su.target.value)} placeholder="Nhập mã nếu có" className="uppercase placeholder:normal-case" />
            <Button kieu="vien" disabled={!maNhap.trim() || apMa.isPending || tamTinh === 0} onClick={() => apMa.mutate(maNhap)} className="h-auto shrink-0">
              Áp dụng
            </Button>
          </div>
        )}
        {!maDaAp && voucherDungDuoc.length > 0 && (
          <div className="mt-3 flex flex-wrap items-center gap-2">
            <span className="text-xs text-slate-400">Voucher của bạn:</span>
            {voucherDungDuoc.map((v) => (
              <button
                key={v.ma}
                type="button"
                disabled={apMa.isPending || tamTinh === 0}
                onClick={() => {
                  setMaNhap(v.ma)
                  apMa.mutate(v.ma)
                }}
                className="inline-flex cursor-pointer items-center gap-1.5 rounded-full border border-orchid/40 bg-orchid/10 px-3 py-1 text-xs text-white hover:border-orchid disabled:opacity-50"
              >
                <Ticket className="h-3 w-3 text-orchid" /> {v.ma} · giảm {v.phanTram}%
              </button>
            ))}
          </div>
        )}
        {apMa.error && <p className="mt-2 text-xs text-coral">{apMa.error.message}</p>}
      </div>

      <LoiThaoTac loi={dat.error} />
      <Button type="submit" coNut="lon" className="w-full" disabled={dat.isPending || !coTheDat}>
        {dat.isPending ? 'Đang đặt hàng…' : 'Đặt hàng ngay'}
      </Button>
    </form>
  )
}
