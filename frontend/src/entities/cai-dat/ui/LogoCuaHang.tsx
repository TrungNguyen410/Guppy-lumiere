import { useEffect } from 'react'
import { Logo } from '@/shared/ui/Logo'
import { useCaiDat } from '../api'

/** Logo lấy tên, khẩu hiệu và ảnh từ cài đặt cửa hàng. */
export function LogoCuaHang() {
  const { data } = useCaiDat()
  return <Logo ten={data?.tenCuaHang} khauHieu={data?.khauHieu} anh={data?.logo} />
}

/** Đổi biểu tượng tab trình duyệt theo logo admin đã tải lên; không có logo thì giữ favicon.svg. */
export function DongBoFavicon() {
  const { data } = useCaiDat()
  const logo = data?.logo
  useEffect(() => {
    const the = document.querySelector<HTMLLinkElement>('link[rel="icon"]')
    if (!the) return
    const goc = '/favicon.svg'
    the.href = logo ?? goc
    the.type = logo ? (logo.slice(5, logo.indexOf(';')) || 'image/png') : 'image/svg+xml'
  }, [logo])
  return null
}
