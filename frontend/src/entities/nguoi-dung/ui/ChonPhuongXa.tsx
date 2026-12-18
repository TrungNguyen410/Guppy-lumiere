import { useQuery } from '@tanstack/react-query'
import { ChevronDown, Loader2 } from 'lucide-react'
import { useEffect, useId, useMemo, useRef, useState } from 'react'
import { cn } from '@/shared/lib/cn'
import { Input } from '@/shared/ui/Input'
import { layPhuongXa } from '../api'

const SAP_XEP = new Intl.Collator('vi')

/** "Phường Bến Thành" thành "phuong ben thanh" để gõ không dấu vẫn tìm được. */
function boDau(chuoi: string): string {
  return chuoi
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/đ/g, 'd')
    .replace(/Đ/g, 'D')
    .toLowerCase()
}

export function usePhuongXa() {
  return useQuery({ queryKey: ['dia-gioi', 'phuong-xa'], queryFn: layPhuongXa, staleTime: Infinity, gcTime: Infinity })
}

interface Props {
  thanhPho: string
  value: string
  onChange: (phuongXa: string) => void
  coLoi?: boolean
  id?: string
}

/**
 * Ô chọn phường/xã của một thành phố theo địa giới sau sáp nhập (không còn quận/huyện).
 * Gõ để lọc, không cần dấu; mũi tên lên xuống và Enter để chọn.
 */
export function ChonPhuongXa({ thanhPho, value, onChange, coLoi, id }: Props) {
  const dsId = useId()
  const phuongXa = usePhuongXa()
  const [mo, setMo] = useState(false)
  const [tuKhoa, setTuKhoa] = useState('')
  const [viTri, setViTri] = useState(0)
  const danhSachRef = useRef<HTMLUListElement>(null)

  const tatCa = useMemo(() => [...(phuongXa.data?.[thanhPho] ?? [])].sort(SAP_XEP.compare), [phuongXa.data, thanhPho])
  const loc = useMemo(() => {
    const k = boDau(tuKhoa.trim())
    return k ? tatCa.filter((px) => boDau(px).includes(k)) : tatCa
  }, [tatCa, tuKhoa])

  // Đổi thành phố thì phường/xã cũ không còn đúng
  useEffect(() => {
    if (phuongXa.data && value && !tatCa.includes(value)) onChange('')
  }, [tatCa])

  useEffect(() => {
    danhSachRef.current?.querySelector(`[data-vi-tri="${viTri}"]`)?.scrollIntoView({ block: 'nearest' })
  }, [viTri])

  const chon = (px: string) => {
    onChange(px)
    setMo(false)
    setTuKhoa('')
  }

  return (
    <div className="relative">
      <Input
        id={id}
        role="combobox"
        aria-expanded={mo}
        aria-controls={dsId}
        aria-autocomplete="list"
        aria-activedescendant={mo && loc[viTri] ? `${dsId}-${viTri}` : undefined}
        aria-invalid={coLoi || undefined}
        autoComplete="off"
        placeholder={phuongXa.isPending ? 'Đang tải danh sách…' : 'Gõ tên phường/xã'}
        value={mo ? tuKhoa : value}
        onFocus={() => {
          setMo(true)
          setTuKhoa('')
          setViTri(Math.max(0, tatCa.indexOf(value)))
        }}
        onBlur={() => setMo(false)}
        onChange={(su) => {
          setTuKhoa(su.target.value)
          setViTri(0)
          if (!mo) setMo(true)
        }}
        onKeyDown={(su) => {
          if (su.key === 'ArrowDown') {
            su.preventDefault()
            setMo(true)
            setViTri((v) => Math.min(v + 1, loc.length - 1))
          } else if (su.key === 'ArrowUp') {
            su.preventDefault()
            setViTri((v) => Math.max(v - 1, 0))
          } else if (su.key === 'Enter' && mo) {
            su.preventDefault()
            if (loc[viTri]) chon(loc[viTri])
          } else if (su.key === 'Escape') {
            setMo(false)
          }
        }}
        className={cn('pr-10', coLoi && 'border-coral/60')}
      />
      <span className="pointer-events-none absolute top-1/2 right-4 -translate-y-1/2 text-slate-500">
        {phuongXa.isFetching ? <Loader2 className="h-4 w-4 animate-spin" /> : <ChevronDown className="h-4 w-4" />}
      </span>
      {mo && (
        <ul
          id={dsId}
          ref={danhSachRef}
          role="listbox"
          className="absolute z-30 mt-2 max-h-64 w-full overflow-y-auto rounded-2xl border border-white/10 bg-[#0c1a2e] p-1 shadow-2xl"
        >
          {phuongXa.isError && <li className="px-3 py-2 text-sm text-coral">Không tải được danh sách phường/xã</li>}
          {phuongXa.data && loc.length === 0 && <li className="px-3 py-2 text-sm text-slate-500">Không có phường/xã nào khớp “{tuKhoa}”</li>}
          {loc.map((px, i) => (
            <li
              key={px}
              id={`${dsId}-${i}`}
              data-vi-tri={i}
              role="option"
              aria-selected={px === value}
              onMouseDown={(su) => su.preventDefault()}
              onClick={() => chon(px)}
              onMouseEnter={() => setViTri(i)}
              className={cn(
                'cursor-pointer rounded-xl px-3 py-2 text-sm',
                i === viTri ? 'bg-white/10 text-white' : 'text-slate-300',
                px === value && 'font-semibold text-aqua',
              )}
            >
              {px}
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
