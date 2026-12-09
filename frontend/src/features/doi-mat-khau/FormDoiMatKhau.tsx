import { useMutation } from '@tanstack/react-query'
import { useState } from 'react'
import { doiMatKhau } from '@/entities/nguoi-dung/api'
import { Button } from '@/shared/ui/Button'
import { Input, Truong } from '@/shared/ui/Input'
import { LoiThaoTac } from '@/shared/ui/TrangThaiDuLieu'

interface Props {
  /** false: tài khoản chỉ đăng nhập bằng Google/Facebook, đặt mật khẩu lần đầu không cần mật khẩu cũ. */
  coMatKhau: boolean
  khiXong?: () => void
}

/** Đổi mật khẩu của chính người đang đăng nhập, dùng cho cả khách hàng và nhân sự. */
export function FormDoiMatKhau({ coMatKhau, khiXong }: Props) {
  const [hienTai, setHienTai] = useState('')
  const [moi, setMoi] = useState('')
  const [nhapLai, setNhapLai] = useState('')
  const [daDoi, setDaDoi] = useState(false)
  const khongKhop = nhapLai.length > 0 && moi !== nhapLai
  const doi = useMutation({
    mutationFn: () => doiMatKhau({ matKhauHienTai: coMatKhau ? hienTai : undefined, matKhauMoi: moi }),
    onSuccess: () => {
      setHienTai('')
      setMoi('')
      setNhapLai('')
      setDaDoi(true)
      khiXong?.()
    },
  })
  const nhap = (dat: (v: string) => void) => (v: string) => {
    setDaDoi(false)
    dat(v)
  }
  return (
    <form
      className="space-y-4"
      onSubmit={(su) => {
        su.preventDefault()
        if (!khongKhop) doi.mutate()
      }}
    >
      {!coMatKhau && <p className="rounded-2xl bg-white/[.04] px-4 py-3 text-sm text-slate-300">Tài khoản đang đăng nhập bằng Google/Facebook và chưa có mật khẩu. Đặt mật khẩu để đăng nhập được bằng email hoặc số điện thoại.</p>}
      {coMatKhau && (
        <Truong nhan="Mật khẩu hiện tại *">
          <Input required type="password" autoComplete="current-password" maxLength={72} value={hienTai} onChange={(su) => nhap(setHienTai)(su.target.value)} />
        </Truong>
      )}
      <Truong nhan="Mật khẩu mới *" goiY="8–72 ký tự, không dấu">
        <Input required type="password" autoComplete="new-password" minLength={8} maxLength={72} pattern="[\x00-\x7F]*" title="Mật khẩu không dùng ký tự có dấu" value={moi} onChange={(su) => nhap(setMoi)(su.target.value)} />
      </Truong>
      <Truong nhan="Nhập lại mật khẩu mới *" loi={khongKhop ? 'Hai mật khẩu chưa khớp' : undefined}>
        <Input required type="password" autoComplete="new-password" maxLength={72} value={nhapLai} onChange={(su) => nhap(setNhapLai)(su.target.value)} />
      </Truong>
      <LoiThaoTac loi={doi.error} />
      {daDoi && (
        <p className="rounded-2xl border border-kelp/30 bg-kelp/10 px-4 py-3 text-sm text-kelp" role="status">
          {coMatKhau ? 'Đã đổi mật khẩu. Lần đăng nhập sau dùng mật khẩu mới.' : 'Đã đặt mật khẩu.'}
        </p>
      )}
      <Button type="submit" disabled={doi.isPending || khongKhop}>
        {doi.isPending ? 'Đang lưu…' : coMatKhau ? 'Đổi mật khẩu' : 'Đặt mật khẩu'}
      </Button>
    </form>
  )
}
