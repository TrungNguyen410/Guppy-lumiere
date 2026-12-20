import { Badge } from '@/shared/ui/Badge'
import { THONG_TIN_THANH_TOAN, type DonHang } from '../model'

/** Nhãn tiền, tách khỏi nhãn trạng thái giao hàng: đơn đã trả tiền vẫn có thể đang chờ xác nhận. */
export function NhanThanhToan({ don }: { don: DonHang }) {
  const tt = don.thanhToan
  if (!tt) return null
  if (tt.trangThai !== 'CHUA_THANH_TOAN') return <Badge mau={tt.trangThai === 'DA_THANH_TOAN' ? 'kelp' : 'xam'}>{THONG_TIN_THANH_TOAN[tt.trangThai]}</Badge>
  if (don.trangThai === 'DA_HUY') return null
  return tt.phuongThuc === 'COD' ? <Badge mau="xam">Trả khi nhận</Badge> : <Badge mau="sun">Chờ chuyển khoản</Badge>
}
