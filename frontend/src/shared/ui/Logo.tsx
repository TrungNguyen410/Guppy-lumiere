import { Fish } from 'lucide-react'
import { Link } from 'react-router-dom'
import { DUONG_DAN } from '@/shared/lib/duongDan'

interface LogoProps {
  ten?: string
  khauHieu?: string
  /** Ảnh logo (URL hoặc data URL); không có thì dùng biểu tượng cá. */
  anh?: string | null
}

/** Tách từ cuối để tô màu óng ánh, ví dụ "Guppy" + "Lumière". */
function tachTen(ten: string): [string, string] {
  const viTri = ten.trimEnd().lastIndexOf(' ')
  return viTri <= 0 ? ['', ten] : [ten.slice(0, viTri + 1), ten.slice(viTri + 1)]
}

export function Logo({ ten = 'Guppy Lumière', khauHieu = 'Cá bảy màu thuần chủng', anh }: LogoProps) {
  const [dau, cuoi] = tachTen(ten)
  return (
    <Link to={DUONG_DAN.trangChu} className="group flex items-center gap-2.5">
      {anh ? (
        <img src={anh} alt="" className="h-10 w-10 shrink-0 rounded-2xl object-contain transition-transform duration-500 group-hover:rotate-[8deg]" />
      ) : (
        <span className="relative grid h-10 w-10 shrink-0 place-items-center rounded-2xl bg-[conic-gradient(from_200deg,#22d3ee,#c084fc,#fb7185,#fbbf24,#22d3ee)] shadow-[0_0_25px_rgb(34_211_238/0.5)] transition-transform duration-500 group-hover:rotate-[20deg]">
          <span className="absolute inset-[2px] rounded-[14px] bg-abyss" />
          <Fish className="relative h-5 w-5 text-aqua" />
        </span>
      )}
      <span className="leading-none max-[430px]:hidden">
        <span className="block max-w-[14rem] truncate font-display text-base font-semibold tracking-tight">
          {dau}
          <span className="text-iridescent">{cuoi}</span>
        </span>
        {/* Màn hình hẹp bỏ dòng phụ để còn chỗ cho nút giỏ hàng trên Header */}
        <span className="hidden max-w-[14rem] truncate text-[10px] tracking-[.2em] whitespace-nowrap text-slate-500 uppercase sm:block">{khauHieu}</span>
      </span>
    </Link>
  )
}
