# Sơ đồ dự án Guppy Lumière

Mỗi sơ đồ có hai tệp cùng tên:

- `*.drawio`: bản gốc, mở bằng draw.io (desktop hoặc https://app.diagrams.net) để sửa.
- `*.drawio.png`: ảnh để xem hoặc chèn vào báo cáo. Ảnh có nhúng sẵn sơ đồ, kéo thả vào draw.io là sửa tiếp được.

Sơ đồ vẽ theo mã nguồn hiện tại (backend `com.guppyshop.*`, frontend `frontend/src`, Flyway V1–V9). Đổi code thì nhớ sửa lại sơ đồ tương ứng.

## Kiến trúc

| Sơ đồ | Nội dung |
|---|---|
| [01 – Triển khai](01-kien-truc-trien-khai.drawio.png) | Docker Compose: nginx, Spring Boot, MySQL, phpMyAdmin; dịch vụ ngoài Firebase Auth, khóa công khai Google, SePay; luồng CI → GHCR |
| [02 – Kiến trúc backend](02-kien-truc-backend.drawio.png) | Các tầng của một module (presentation → application → domain ← infrastructure) và phụ thuộc giữa 10 module, kể cả sự kiện miền |
| [03 – Kiến trúc frontend](03-kien-truc-frontend.drawio.png) | Các lớp Feature-Sliced Design: app → pages → widgets → features → entities → shared |
| [17 – CI/CD](17-ci-cd.drawio.png) | Các job GitHub Actions và thứ tự chạy |

## Yêu cầu

| Sơ đồ | Nội dung |
|---|---|
| [04 – Use case khách](04-use-case-khach.drawio.png) | Khách vãng lai, khách hàng; đăng nhập mạng xã hội, thanh toán VietQR |
| [05 – Use case quản trị](05-use-case-quan-tri.drawio.png) | Nhân viên, admin; webhook SePay |

## Dữ liệu và lớp

| Sơ đồ | Nội dung |
|---|---|
| [06 – ERD](06-erd-co-so-du-lieu.drawio.png) | 22 bảng MySQL và 26 khóa ngoại, tô màu theo module |
| [07a – Lớp: người dùng](07a-lop-nguoi-dung.drawio.png) | Cây kế thừa NguoiDung, địa chỉ, liên kết Google/Facebook, xác minh ID token Firebase (Strategy + Template Method) |
| [07b – Lớp: sản phẩm và kho](07b-lop-san-pham-kho.drawio.png) | SanPham/CaGuppy/PhuKien, Strategy đơn vị bán, lô cá và biến động kho |
| [07c – Lớp: đơn hàng và thanh toán](07c-lop-don-hang-thanh-toan.drawio.png) | DonHang, State, sự kiện miền (Observer), ThanhToan và Factory, cổng thanh toán |
| [07d – Lớp: giỏ, khuyến mãi, đánh giá…](07d-lop-gio-khuyen-mai-danh-gia.drawio.png) | GioHang, MaGiamGia, DanhGia, YeuCauBaoHanh, CaiDatCuaHang, thống kê |

## Hành vi

| Sơ đồ | Nội dung |
|---|---|
| [08 – Trạng thái](08-trang-thai-don-hang-thanh-toan.drawio.png) | Máy trạng thái đơn hàng và thanh toán |
| [09 – Tuần tự: đặt hàng](09-tuan-tu-dat-hang.drawio.png) | Từ form đặt hàng tới giữ tồn và ghi nhớ địa chỉ |
| [10 – Tuần tự: thanh toán SePay](10-tuan-tu-thanh-toan-sepay.drawio.png) | Quét QR, webhook, đối soát, trang thanh toán tự cập nhật |
| [11 – Tuần tự: đăng nhập Google/Facebook qua Firebase](11-tuan-tu-dang-nhap-mang-xa-hoi.drawio.png) | Firebase mở cửa sổ đăng nhập, backend kiểm tra ID token, thiếu email thì hỏi Google/Facebook bằng access token, liên kết hoặc tạo tài khoản, cấp JWT |
| [12 – Tuần tự: xử lý đơn](12-tuan-tu-xu-ly-don.drawio.png) | Nhân viên hủy đơn, kiểm tra trạng thái, phát sự kiện |
| [13 – Tuần tự: bảo hành](13-tuan-tu-bao-hanh.drawio.png) | Khách gửi yêu cầu, nhân viên đổi cá / hoàn tiền / từ chối |
| [14 – Tuần tự: tặng voucher](14-tuan-tu-tang-voucher.drawio.png) | Admin tặng voucher cho khách thân thiết, khách xem ở tab Voucher |
| [15 – Hoạt động: đặt hàng](15-hoat-dong-dat-hang.drawio.png) | Theo làn khách / hệ thống / ngân hàng / nhân viên |
| [16 – Hoạt động: bảo hành](16-hoat-dong-bao-hanh.drawio.png) | Theo làn khách hàng / hệ thống / nhân viên |
