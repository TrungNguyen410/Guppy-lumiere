import { useEffect, useState } from 'react'
import { TEN_HINH_THUC_BAO_HANH, type HinhThucBaoHanh, type XuLyBaoHanh, type YeuCauBaoHanh } from '@/entities/don-hang/model'
import { formatTien } from '@/shared/lib/formatTien'
import { Button } from '@/shared/ui/Button'
import { Input, Select, Textarea, Truong } from '@/shared/ui/Input'
import { Modal } from '@/shared/ui/Modal'
import { LoiThaoTac } from '@/shared/ui/TrangThaiDuLieu'

/** Nhân viên xem video, chọn đổi cá, hoàn tiền hoặc từ chối một yêu cầu bảo hành. */
export function ModalXuLyBaoHanh({ yeuCau, khiDong, khiLuu, dangLuu, loi }: { yeuCau: YeuCauBaoHanh | null; khiDong: () => void; khiLuu: (ketQua: XuLyBaoHanh) => void; dangLuu: boolean; loi: unknown }) {
  const [ketQua, setKetQua] = useState('')
  const [hinhThuc, setHinhThuc] = useState<HinhThucBaoHanh>('DOI_CA')
  const [soTien, setSoTien] = useState(0)
  // Mở yêu cầu khác thì làm mới form; lưu lỗi thì giữ nguyên để nhân viên sửa
  useEffect(() => {
    setKetQua('')
    setHinhThuc('DOI_CA')
    setSoTien(0)
  }, [yeuCau?.id])
  return (
    <Modal mo={yeuCau !== null} khiDoi={(mo) => !mo && khiDong()} tieuDe={`Bảo hành · ${yeuCau?.maDon ?? ''}`}>
      <div className="space-y-4">
        <p className="rounded-2xl bg-white/[.04] p-3 text-sm text-slate-300">{yeuCau?.moTa}</p>
        {/^https?:\/\//.test(yeuCau?.duongDanVideo ?? '') && (
          <a href={yeuCau?.duongDanVideo ?? undefined} target="_blank" rel="noopener noreferrer" className="block text-sm text-aqua hover:underline">
            Xem video mở hàng
          </a>
        )}
        <p className="text-sm text-slate-400">Khách báo {yeuCau?.soCaChet} cá chết · tiền hàng tối đa được hoàn {formatTien(yeuCau?.tienHoanToiDa ?? 0)} (không gồm phí giao)</p>
        <Truong nhan="Hình thức xử lý *">
          <Select value={hinhThuc} onChange={(su) => setHinhThuc(su.target.value as HinhThucBaoHanh)}>
            {(Object.keys(TEN_HINH_THUC_BAO_HANH) as HinhThucBaoHanh[]).map((h) => (
              <option key={h} value={h}>{TEN_HINH_THUC_BAO_HANH[h]}</option>
            ))}
          </Select>
        </Truong>
        {hinhThuc === 'DOI_CA' && <p className="text-xs text-slate-400">Hệ thống xuất {yeuCau?.soCaChet} cá từ chính các lô đã bán cho đơn này.</p>}
        {hinhThuc === 'HOAN_TIEN' && (
          <Truong nhan="Số tiền hoàn *">
            <Input type="number" min={1} max={yeuCau?.tienHoanToiDa} value={soTien || ''} onChange={(su) => setSoTien(Number(su.target.value))} />
          </Truong>
        )}
        <Truong nhan={hinhThuc === 'TU_CHOI' ? 'Lý do từ chối *' : 'Ghi chú'}>
          <Textarea maxLength={200} value={ketQua} onChange={(su) => setKetQua(su.target.value)} placeholder="Video không quay liền mạch" />
        </Truong>
        <LoiThaoTac loi={loi} />
        <Button
          className="w-full"
          disabled={dangLuu || (hinhThuc === 'TU_CHOI' && !ketQua.trim()) || (hinhThuc === 'HOAN_TIEN' && soTien <= 0)}
          onClick={() => {
            khiLuu({ hinhThuc, soTienHoan: hinhThuc === 'HOAN_TIEN' ? soTien : undefined, ghiChu: ketQua.trim() || undefined })
          }}
        >
          Hoàn tất bảo hành
        </Button>
      </div>
    </Modal>
  )
}
