# Ràng buộc dữ liệu theo từng tầng

Mỗi quy tắc được chặn ở nhiều tầng, từ thấp đến cao:

1. **CSDL** (Flyway, `CHECK`, `UNIQUE`, `FOREIGN KEY`): lớp chặn cuối, kể cả khi dữ liệu không đi qua ứng dụng.
2. **Domain** (entity, value object): bất biến nghiệp vụ, ném `BusinessException` (HTTP 422).
3. **API** (Bean Validation trên request): sai định dạng trả HTTP 400 kèm lỗi từng trường.
4. **Giao diện** (Zod, thuộc tính HTML): báo lỗi ngay khi nhập, không thay thế các tầng dưới.

## Bảng đối chiếu

| Quy tắc | CSDL | Domain | API | Giao diện |
|---|---|---|---|---|
| SĐT di động 10 số, đầu 03/05/07/08/09 | `ck_nguoi_dung_sdt`, `ck_dia_chi_sdt`, `ck_don_hang_sdt` (V7) | | `@Pattern(SoDienThoai.REGEX)` | `REGEX_SDT` |
| Email chữ thường, không trùng | `uk_nguoi_dung_email`, `ck_nguoi_dung_email` (V7) | chuẩn hóa khi đăng ký, tạo NV, đăng nhập MXH | `@Email`, `@Size(160)` | `z.email` |
| Nhân sự luôn có mật khẩu và SĐT | `ck_nguoi_dung_nhan_su` (V7) | | `@NotBlank` khi tạo NV | |
| Lý do khóa chỉ khi bị khóa, chỉ với khách | `ck_nguoi_dung_ly_do_khoa` (V6), `ck_nguoi_dung_ly_do_khoa_khach` (V7) | `KhachHang.khoa/moKhoa` | `@NotBlank` lý do | |
| Một tài khoản Google/Facebook gắn một người | `uk_lien_ket_ma_ngoai`, `uk_lien_ket_nguoi_dung` (V7) | `DangNhapMangXaHoiUseCase` | | |
| Thành phố giao: HCM, Hà Nội, Đà Nẵng | `ck_don_hang_thanh_pho` (V1), `ck_dia_chi_thanh_pho` (V7) | | `@Pattern(ThanhPhoGiao.REGEX)` | `z.enum(THANH_PHO_GIAO)` |
| Màu dòng cá `#rrggbb`, mã dòng | `ck_dong_ca_mau`, `ck_dong_ca_ma` (V7) | | `@Pattern` | |
| Nhiệt độ 22–28°C, pH 6.8–7.8, min < max | `ck_ca_guppy_nhiet_do`, `ck_ca_guppy_ph` (V1) | `ThongSoNuoc` | `@NotNull` | |
| Giá > 0; CON_LE có giới tính, đơn vị khác thì không | `ck_gia_ban_ca_*` (V1) | `CaGuppy` (giá cặp, bộ ba ≤ mua lẻ) | `@DecimalMin(1)` | |
| Điểm đánh giá 0–5, số đã bán ≥ 0 | `ck_san_pham_so_lieu` (V7) | | | |
| Số cá trong lô không âm; mã lô | `ck_lo_ca_so_luong` (V1), `ck_lo_ca_ma` (V7) | `LoCa` | `@Min(0)`, `@Pattern` | |
| Nhật ký kho đúng chiều tăng/giảm theo loại | `ck_bien_dong_chieu`, `ck_bien_dong_don` (V7) | `LoCa` tạo dòng nhật ký | | |
| Mã giảm 1–100%, bắt đầu < hết hạn, lượt > 0 | `ck_ma_giam_gia_*` (V1, V7) | `MaGiamGia.capNhat` | `@Min/@Max` | |
| Giỏ thuộc đúng một chủ (session hoặc tài khoản) | `ck_gio_hang_mot_chu` (V7) | `GioHang.choSession/choKhachHang` | | |
| Số lượng mỗi dòng giỏ 1–999 | `ck_chi_tiet_gio_so_luong` (V7) | `ChiTietGioHang.doiSoLuong` (kể cả cộng dồn) | `@Min(1) @Max(999)` | `ChonSoLuong` |
| Tổng tiền = tạm tính − giảm + phí giao; giảm ≤ tạm tính | `ck_don_hang_tien`, `ck_don_hang_giam_gia_co_ma` (V7) | hàm dựng `DonHang` | giá lấy từ server, không nhận từ client | |
| Đơn hoàn tất có mốc hoàn tất | `ck_don_hang_hoan_tat` (V7) | `DonHang.chuyenTrangThai` | | |
| Chuyển trạng thái hợp lệ | `ck_don_hang_trang_thai`, `ck_lich_su_trang_thai` (V7) | `TrangThaiState` | `@NotNull` | chỉ hiện nút hợp lệ |
| Thanh toán: đã thu thì có thời điểm thu; hoàn ≤ đã thu | `ck_thanh_toan_hoan*` (V4), `ck_thanh_toan_da_tra`, `ck_thanh_toan_so_tien` (V7) | `ThanhToan` | | |
| Không ghi nhận một giao dịch ngân hàng hai lần | `uk_giao_dich_cong` (V7) | `DoiSoatChuyenKhoanUseCase` | API key webhook | |
| Mỗi đơn một yêu cầu bảo hành, xử lý có hình thức | `uk_bao_hanh_don`, `ck_bao_hanh_*` (V4) | `YeuCauBaoHanh` | `@NotNull`, `@Pattern` video | `FormBaoHanh` |
| Đánh giá 1–5 sao, mỗi sản phẩm mỗi đơn một lần | `ck_danh_gia_so_sao`, `uk_danh_gia` (V1) | `DanhGiaUseCase` | `@Min(1) @Max(5)` | |

## Chưa đặt ở CSDL và lý do

- **Ngày nở lô không ở tương lai:** MySQL không cho dùng `CURDATE()` trong `CHECK`. Chặn ở `LoCa.capNhatThongTin`.
- **Mỗi khách một địa chỉ mặc định:** khóa duy nhất trên cột sinh ra sẽ vướng thứ tự Hibernate cập nhật khi đổi mặc định. Chặn ở `KhachHangUseCase`.
- **Số lượt đã dùng ≤ số lượt tối đa:** admin được phép hạ số lượt xuống dưới số đã dùng để ngừng mã.
- **Form quản trị** (sản phẩm, lô, mã giảm giá) dùng thuộc tính HTML thay vì Zod; API vẫn kiểm tra đầy đủ và trả lỗi từng trường.
