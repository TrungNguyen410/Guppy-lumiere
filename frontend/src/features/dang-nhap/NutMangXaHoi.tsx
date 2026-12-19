import { useMutation, useQuery } from '@tanstack/react-query'
import { useEffect, useState, type ReactNode } from 'react'
import { dangNhapMangXaHoi, layCauHinhMangXaHoi } from '@/entities/nguoi-dung/api'
import type { NhaCungCapMangXaHoi, PhienDangNhap } from '@/entities/nguoi-dung/model'
import { LoiThaoTac } from '@/shared/ui/TrangThaiDuLieu'
import { taiFirebase, thongBaoLoiFirebase, type FirebaseSanSang, type KetQuaFirebase } from './dangNhapFirebase'

function BieuTuongGoogle() {
  return (
    <svg viewBox="0 0 48 48" aria-hidden="true" className="h-[18px] w-[18px]">
      <path fill="#EA4335" d="M24 9.5c3.54 0 6.71 1.22 9.21 3.6l6.85-6.85C35.9 2.38 30.47 0 24 0 14.62 0 6.51 5.38 2.56 13.22l7.98 6.19C12.43 13.72 17.74 9.5 24 9.5z" />
      <path fill="#4285F4" d="M46.98 24.55c0-1.57-.15-3.09-.38-4.55H24v9.02h12.94c-.58 2.96-2.26 5.48-4.78 7.18l7.73 6c4.51-4.18 7.09-10.36 7.09-17.65z" />
      <path fill="#FBBC05" d="M10.53 28.59c-.48-1.45-.76-2.99-.76-4.59s.27-3.14.76-4.59l-7.98-6.19C.92 16.46 0 20.12 0 24c0 3.88.92 7.54 2.56 10.78l7.97-6.19z" />
      <path fill="#34A853" d="M24 48c6.48 0 11.93-2.13 15.89-5.81l-7.73-6c-2.15 1.45-4.92 2.3-8.16 2.3-6.26 0-11.57-4.22-13.47-9.91l-7.98 6.19C6.51 42.62 14.62 48 24 48z" />
    </svg>
  )
}

function BieuTuongFacebook() {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true" className="h-[18px] w-[18px] fill-current">
      <path d="M24 12.07C24 5.4 18.63 0 12 0S0 5.4 0 12.07C0 18.1 4.39 23.1 10.13 24v-8.44H7.08v-3.49h3.05V9.41c0-3.02 1.79-4.69 4.53-4.69 1.31 0 2.68.24 2.68.24v2.97h-1.51c-1.49 0-1.96.93-1.96 1.89v2.25h3.33l-.53 3.49h-2.8V24C19.61 23.1 24 18.1 24 12.07Z" />
    </svg>
  )
}

const KIEU_NUT: Record<NhaCungCapMangXaHoi, { ten: string; bieuTuong: ReactNode; lop: string }> = {
  // Nút tối theo hướng dẫn thương hiệu của Google: nền #131314, viền #8E918F, chữ #E3E3E3
  GOOGLE: {
    ten: 'Google',
    bieuTuong: <BieuTuongGoogle />,
    lop: 'border border-[#8E918F] bg-[#131314] text-[#E3E3E3] hover:bg-[#1f1f20]',
  },
  FACEBOOK: {
    ten: 'Facebook',
    bieuTuong: <BieuTuongFacebook />,
    lop: 'bg-[#1877F2] text-white hover:bg-[#166fe0]',
  },
}

const THU_TU: NhaCungCapMangXaHoi[] = ['GOOGLE', 'FACEBOOK']

/**
 * Đăng nhập và đăng ký bằng Google/Facebook là cùng một thao tác, đi qua Firebase Authentication:
 * Firebase mở cửa sổ đăng nhập và trả ID token, backend kiểm tra token rồi cấp JWT của cửa hàng.
 * Lần đầu backend tạo tài khoản, lần sau đăng nhập vào đúng tài khoản đó. Chưa cấu hình thì nút ở trạng thái tắt.
 */
export function NutMangXaHoi({ khiThanhCong }: { khiThanhCong: (phien: PhienDangNhap) => Promise<void> }) {
  const cauHinh = useQuery({ queryKey: ['cau-hinh-mang-xa-hoi'], queryFn: layCauHinhMangXaHoi, staleTime: Infinity })
  const firebase = cauHinh.data?.firebase ?? null
  const daBat = cauHinh.data?.nhaCungCap ?? []

  const [sanSang, setSanSang] = useState<FirebaseSanSang | null>(null)
  const [loiTai, setLoiTai] = useState(false)
  const [dangMo, setDangMo] = useState<NhaCungCapMangXaHoi | null>(null)
  const [loiFirebase, setLoiFirebase] = useState<Error | null>(null)

  const guiBackend = useMutation({
    mutationFn: async ({ nhaCungCap, ketQua }: { nhaCungCap: NhaCungCapMangXaHoi; ketQua: KetQuaFirebase }) =>
      khiThanhCong(await dangNhapMangXaHoi(nhaCungCap, ketQua.idToken, ketQua.maTruyCap)),
  })

  // Tải Firebase ngay khi hiện nút để lúc bấm không phải chờ tải thư viện (chờ là trình duyệt chặn cửa sổ)
  useEffect(() => {
    if (!firebase) return
    let huy = false
    setLoiTai(false)
    taiFirebase(firebase)
      .then((s) => !huy && setSanSang(s))
      .catch(() => !huy && setLoiTai(true))
    return () => {
      huy = true
    }
  }, [firebase])

  const bam = (nhaCungCap: NhaCungCapMangXaHoi) => {
    if (!sanSang) return
    setLoiFirebase(null)
    guiBackend.reset()
    setDangMo(nhaCungCap)
    sanSang
      .dangNhap(nhaCungCap)
      .then((ketQua) => guiBackend.mutate({ nhaCungCap, ketQua }))
      .catch((loi: unknown) => {
        const thongBao = thongBaoLoiFirebase(loi)
        if (thongBao) setLoiFirebase(new Error(thongBao))
      })
      .finally(() => setDangMo(null))
  }

  if (cauHinh.isPending) return <div className="h-[92px]" aria-hidden="true" />

  const ban = dangMo !== null || guiBackend.isPending
  return (
    <div className="space-y-2">
      <div className="flex items-center gap-3 py-1 text-xs text-slate-500">
        <span className="h-px flex-1 bg-white/10" />
        hoặc
        <span className="h-px flex-1 bg-white/10" />
      </div>
      {THU_TU.map((n) =>
        firebase && daBat.includes(n) ? (
          <button
            key={n}
            type="button"
            onClick={() => bam(n)}
            disabled={!sanSang || ban}
            className={`flex h-10 w-full cursor-pointer items-center justify-center gap-2 rounded-full text-sm font-medium transition disabled:cursor-not-allowed disabled:opacity-50 ${KIEU_NUT[n].lop}`}
          >
            {KIEU_NUT[n].bieuTuong}
            {dangMo === n ? 'Đang mở cửa sổ đăng nhập…' : `Tiếp tục với ${KIEU_NUT[n].ten}`}
          </button>
        ) : (
          <NutChuaCauHinh key={n} ten={KIEU_NUT[n].ten} />
        ),
      )}
      {loiTai && <p className="text-center text-xs text-coral">Không tải được Firebase, kiểm tra kết nối mạng rồi tải lại trang.</p>}
      {guiBackend.isPending && <p className="text-center text-xs text-slate-400">Đang đăng nhập…</p>}
      <LoiThaoTac loi={loiFirebase ?? guiBackend.error} />
    </div>
  )
}

function NutChuaCauHinh({ ten }: { ten: string }) {
  return (
    <button
      type="button"
      disabled
      title={`Cửa hàng chưa cấu hình đăng nhập ${ten}`}
      className="flex h-10 w-full cursor-not-allowed items-center justify-center gap-2 rounded-full border border-white/10 text-sm text-slate-500"
    >
      Tiếp tục với {ten} <span className="text-xs">(chưa cấu hình)</span>
    </button>
  )
}
