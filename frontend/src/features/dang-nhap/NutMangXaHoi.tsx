import { useMutation, useQuery } from '@tanstack/react-query'
import { useEffect, useRef, useState } from 'react'
import { dangNhapMangXaHoi, layCauHinhMangXaHoi } from '@/entities/nguoi-dung/api'
import type { NhaCungCapMangXaHoi, PhienDangNhap } from '@/entities/nguoi-dung/model'
import { taiScript } from '@/shared/lib/taiScript'
import { LoiThaoTac } from '@/shared/ui/TrangThaiDuLieu'

/** Phần nhỏ của Google Identity Services và Facebook JS SDK mà trang này dùng. */
interface GoogleId {
  initialize(cauHinh: { client_id: string; callback: (phanHoi: { credential?: string }) => void; ux_mode?: 'popup'; context?: string }): void
  renderButton(noi: HTMLElement, tuyChon: Record<string, unknown>): void
}
interface FacebookSdk {
  init(cauHinh: { appId: string; version: string; cookie?: boolean; xfbml?: boolean }): void
  login(xuLy: (phanHoi: { authResponse?: { accessToken: string } | null; status?: string }) => void, tuyChon: { scope: string }): void
}
declare global {
  interface Window {
    google?: { accounts: { id: GoogleId } }
    FB?: FacebookSdk
  }
}

const SCRIPT_GOOGLE = 'https://accounts.google.com/gsi/client'
const SCRIPT_FACEBOOK = 'https://connect.facebook.net/vi_VN/sdk.js'
const PHIEN_BAN_FACEBOOK = 'v21.0'

function BieuTuongFacebook() {
  return (
    <svg viewBox="0 0 24 24" aria-hidden="true" className="h-[18px] w-[18px] fill-current">
      <path d="M24 12.07C24 5.4 18.63 0 12 0S0 5.4 0 12.07C0 18.1 4.39 23.1 10.13 24v-8.44H7.08v-3.49h3.05V9.41c0-3.02 1.79-4.69 4.53-4.69 1.31 0 2.68.24 2.68.24v2.97h-1.51c-1.49 0-1.96.93-1.96 1.89v2.25h3.33l-.53 3.49h-2.8V24C19.61 23.1 24 18.1 24 12.07Z" />
    </svg>
  )
}

/** Nút Google do chính Google vẽ trong iframe: không tự vẽ lại được, chỉ đặt chỗ cho nó. */
function NutGoogle({ clientId, khiCoToken }: { clientId: string; khiCoToken: (token: string) => void }) {
  const noiDat = useRef<HTMLDivElement>(null)
  const [loi, setLoi] = useState(false)
  // Giữ hàm mới nhất mà không phải khởi tạo lại Google mỗi lần component vẽ lại
  const xuLy = useRef(khiCoToken)
  xuLy.current = khiCoToken

  useEffect(() => {
    let huy = false
    taiScript(SCRIPT_GOOGLE)
      .then(() => {
        const idGoogle = window.google?.accounts.id
        if (huy || !idGoogle || !noiDat.current) return
        idGoogle.initialize({
          client_id: clientId,
          ux_mode: 'popup',
          context: 'signin',
          callback: (phanHoi) => phanHoi.credential && xuLy.current(phanHoi.credential),
        })
        idGoogle.renderButton(noiDat.current, {
          theme: 'filled_black',
          size: 'large',
          shape: 'pill',
          text: 'continue_with',
          locale: 'vi',
          width: noiDat.current.clientWidth || 320,
        })
      })
      .catch(() => !huy && setLoi(true))
    return () => {
      huy = true
    }
  }, [clientId])

  if (loi) return <p className="text-center text-xs text-coral">Không tải được nút Google, kiểm tra kết nối mạng.</p>
  return <div ref={noiDat} className="flex min-h-10 w-full justify-center" />
}

function NutFacebook({ appId, dangXuLy, khiCoToken }: { appId: string; dangXuLy: boolean; khiCoToken: (token: string) => void }) {
  const [sanSang, setSanSang] = useState(false)
  const [loi, setLoi] = useState<string | null>(null)

  useEffect(() => {
    let huy = false
    taiScript(SCRIPT_FACEBOOK)
      .then(() => {
        if (huy || !window.FB) return
        window.FB.init({ appId, version: PHIEN_BAN_FACEBOOK, cookie: false, xfbml: false })
        setSanSang(true)
      })
      .catch(() => !huy && setLoi('Không tải được Facebook, kiểm tra kết nối mạng.'))
    return () => {
      huy = true
    }
  }, [appId])

  const dangNhap = () => {
    setLoi(null)
    window.FB?.login(
      (phanHoi) => {
        const token = phanHoi.authResponse?.accessToken
        if (token) khiCoToken(token)
        else setLoi('Bạn đã đóng cửa sổ Facebook trước khi đăng nhập xong.')
      },
      { scope: 'public_profile,email' },
    )
  }

  return (
    <div className="w-full">
      <button
        type="button"
        onClick={dangNhap}
        disabled={!sanSang || dangXuLy}
        className="flex h-10 w-full cursor-pointer items-center justify-center gap-2 rounded-full bg-[#1877F2] text-sm font-medium text-white transition hover:bg-[#166fe0] disabled:cursor-not-allowed disabled:opacity-50"
      >
        <BieuTuongFacebook />
        Tiếp tục với Facebook
      </button>
      {loi && <p className="mt-1 text-center text-xs text-coral">{loi}</p>}
    </div>
  )
}

/**
 * Đăng nhập và đăng ký bằng Google/Facebook là cùng một thao tác: lần đầu backend tạo tài khoản,
 * lần sau đăng nhập vào đúng tài khoản đó. Cửa hàng chưa cấu hình thì nút hiện ở trạng thái tắt.
 */
export function NutMangXaHoi({ khiThanhCong }: { khiThanhCong: (phien: PhienDangNhap) => Promise<void> }) {
  const cauHinh = useQuery({ queryKey: ['cau-hinh-mang-xa-hoi'], queryFn: layCauHinhMangXaHoi, staleTime: Infinity })
  const thaoTac = useMutation({
    mutationFn: async ({ nhaCungCap, token }: { nhaCungCap: NhaCungCapMangXaHoi; token: string }) =>
      khiThanhCong(await dangNhapMangXaHoi(nhaCungCap, token)),
  })
  const googleId = cauHinh.data?.googleClientId
  const facebookId = cauHinh.data?.facebookAppId

  if (cauHinh.isPending) return <div className="h-[92px]" aria-hidden="true" />

  return (
    <div className="space-y-2">
      <div className="flex items-center gap-3 py-1 text-xs text-slate-500">
        <span className="h-px flex-1 bg-white/10" />
        hoặc
        <span className="h-px flex-1 bg-white/10" />
      </div>
      {googleId ? (
        <NutGoogle clientId={googleId} khiCoToken={(token) => thaoTac.mutate({ nhaCungCap: 'GOOGLE', token })} />
      ) : (
        <NutChuaCauHinh ten="Google" />
      )}
      {facebookId ? (
        <NutFacebook appId={facebookId} dangXuLy={thaoTac.isPending} khiCoToken={(token) => thaoTac.mutate({ nhaCungCap: 'FACEBOOK', token })} />
      ) : (
        <NutChuaCauHinh ten="Facebook" />
      )}
      {thaoTac.isPending && <p className="text-center text-xs text-slate-400">Đang đăng nhập…</p>}
      <LoiThaoTac loi={thaoTac.error} />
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
