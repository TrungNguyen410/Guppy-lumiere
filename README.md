# Guppy Lumière

Website bán cá bảy màu, đồ án môn Xây dựng Phát triển Ứng dụng Hướng đối tượng.

Khách xem và lọc cá, đặt hàng không cần tài khoản rồi tra cứu đơn bằng mã đơn và số điện thoại. Nhân viên xử lý đơn và quản lý lô cá. Admin quản lý sản phẩm, khuyến mãi, nhân viên và xem thống kê.

## Công nghệ
- **Backend:** Java 21, Spring Boot 3, JPA, Spring Security + JWT, Flyway, MySQL 8, springdoc, JUnit 5 + Mockito
- **Frontend:** React 18, TypeScript, Vite, Tailwind, shadcn/ui, React Router, TanStack Query, Zustand, React Hook Form + Zod, Three.js, Framer Motion, Recharts
- **Triển khai:** Docker Compose, Nginx

## Chạy dự án
Chỉ cần Docker Desktop đang chạy; không cần cài Java, Node hay MySQL. Các cổng 3000, 8080, 8081 và 3306 phải còn trống.

**PowerShell:**
```powershell
Copy-Item .env.example .env
docker compose up -d --build
```

**Git Bash, macOS, Linux:**
```bash
cp .env.example .env
docker compose up -d --build
```

Khi chạy thật cần đổi các mật khẩu và `JWT_SECRET` trong `.env`; để chấm đồ án trên máy cá nhân thì giữ nguyên giá trị mẫu vẫn chạy được.

| Dịch vụ | Địa chỉ |
|---|---|
| Website | http://localhost:3000 |
| Swagger | http://localhost:8080/swagger-ui.html |
| phpMyAdmin | http://localhost:8081, đăng nhập bằng `DB_USER` / `DB_PASS` trong `.env` |

Backend cần thêm khoảng nửa phút sau khi lệnh trên kết thúc để tạo bảng và nạp dữ liệu mẫu. Nếu web chưa có dữ liệu, chờ một lát rồi tải lại trang.

Dừng dự án: `docker compose down`. Xóa cả dữ liệu để về dữ liệu mẫu ban đầu: `docker compose down -v`.

## Tài khoản demo
| Vai trò | Email | Mật khẩu |
|---|---|---|
| Admin | admin@guppylumiere.vn | Admin@123 |
| Nhân viên | nhanvien@guppylumiere.vn | Nhanvien@123 |
| Khách hàng | quocbao@example.com (cũng có giahuy, ngocmai, mylinh) | Khach@123 |

Trang quản trị nằm ở http://localhost:3000/quan-tri.

- **Tổng quan** (chỉ admin): số liệu hôm nay, doanh thu theo ngày dạng lưới lịch (mỗi ngày một ô, tháng đang chạy dừng ở hôm nay), theo tháng (trong năm) và theo năm (5–10 năm gần nhất), mỗi biểu đồ có bảng số liệu và so với cùng kỳ trước. Chọn tháng ở ô *Kỳ xem*; bấm một cột tháng hoặc năm để xem chi tiết kỳ đó. Doanh thu tính theo ngày đơn giao xong, không tính đơn hủy, đã trừ tiền hoàn. Thẻ *Khách thân thiết* hiện top 5 của 12 tháng gần nhất.
- **Đơn hàng** (nhân viên và admin): một bảng gọn, tab trạng thái có số đơn (Chờ xác nhận, Đã xác nhận, Đang đóng gói, Đang giao, Bảo hành, Hoàn tất, Đã hủy), một hàng lọc theo từ khóa, loại khách, thành phố, ngày đặt. Mỗi dòng có nút làm bước kế tiếp (Xác nhận, Đóng gói, Giao đi, Đã giao), nút đã nhận tiền chuyển khoản, nút hủy và nút xử lý bảo hành. Bấm mã đơn để xem chi tiết. Hủy đơn bắt buộc ghi lý do; khách tra cứu đơn thấy lý do này. Chỉ admin xuất được CSV (tối đa 5000 đơn mỗi lần).
- **Khách hàng** (chỉ admin): tìm theo tên, email, SĐT; xem số đơn, chi tiêu, sổ địa chỉ, đơn gần đây. Khóa tài khoản phải ghi lý do và có hiệu lực ngay. Tab *Khách thân thiết* xếp hạng khách theo tiền đã chi trên đơn giao xong (30 ngày, 90 ngày, 12 tháng hoặc từ trước tới nay) và có nút *Tặng voucher*.
- **Nhân viên** (chỉ admin): tạo, sửa, khóa tài khoản nhân viên.
- **Sản phẩm** (chỉ admin): ô *Giảm giá (%)* (0–90) áp cho mọi đơn vị bán; bảng giá nhập là giá gốc, giá bán do hệ thống tính.
- **Cài đặt**: admin sửa logo (ảnh dưới 512 KB), tên, khẩu hiệu, hotline, email, địa chỉ, giờ mở cửa, Facebook của cửa hàng; mọi nhân sự sửa họ tên, SĐT và đổi mật khẩu của mình.

Trang chủ có ba hàng sản phẩm lấy thẳng từ dữ liệu: *Cá mới về* (sản phẩm cá thêm gần nhất), *Được săn đón nhất* (điểm = số đã bán × 10 + lượt xem; mỗi trình duyệt tính một lượt xem cho mỗi sản phẩm trong một phiên) và *Đang giảm giá* (mức giảm cao nhất trước, ẩn khi không có sản phẩm nào giảm).

Khách hàng đăng nhập vào **Tài khoản** để xem đơn, sổ địa chỉ, voucher được tặng, bảo hành; tab *Thông tin* hiện số đơn, tổng chi tiêu, mạng xã hội đã liên kết và cho sửa họ tên, SĐT; tab *Đổi mật khẩu* đổi mật khẩu (tài khoản tạo bằng Google/Facebook thì đặt mật khẩu lần đầu, không cần mật khẩu cũ).

Tra cứu đơn mẫu: `GP24110931` / `0901234567`, `GP24110927` / `0912345678`, `GP24110899` / `0944777999`.

Mã giảm giá mẫu: `GUPPY10`, `KHAITRUONG20` dùng được; `HETHAN15` đã hết hạn; `TAMDUNG5` đang tắt. Mặc định cổng thanh toán là giả lập, không nhận tiền thật; bật SePay theo mục dưới để nhận tiền thật.

## Đăng nhập bằng Google, Facebook qua Firebase (tùy chọn)
Khách bấm "Tiếp tục với Google/Facebook" ở trang Đăng nhập hoặc Đăng ký. Firebase Authentication mở cửa sổ đăng nhập và trả về ID token; backend kiểm tra chữ ký token bằng khóa công khai của Google rồi cấp JWT của cửa hàng (không cần Firebase Admin SDK hay service account). Lần đầu hệ thống tạo tài khoản khách hàng không mật khẩu; nếu email đã có tài khoản khách hàng thì gắn vào tài khoản đó. Tài khoản nhân viên, admin không đăng nhập được bằng cách này. Chưa cấu hình thì nút hiện "chưa cấu hình".

1. **Tạo project:** vào console.firebase.google.com → *Create a project*. Trong project mở *Project settings → General → Your apps → Add app → Web* (`</>`), đặt tên, không cần Hosting. Chép `projectId` và `apiKey` trong đoạn `firebaseConfig`.
2. **Bật Google:** *Build → Authentication → Get started → Sign-in method → Google → Enable*, chọn email hỗ trợ rồi *Save*.
3. **Một email dùng được cả Google lẫn Facebook:** *Authentication → Settings → User account linking* chọn *Create multiple accounts for each identity provider*. Để mặc định thì khách đã vào bằng Google mà bấm Facebook cùng email sẽ bị Firebase chặn; việc gắn hai cách đăng nhập vào cùng tài khoản đã do backend làm theo email. Ở chế độ này ID token của Facebook không có email, nên frontend gửi kèm access token của Google/Facebook và backend tự hỏi email (Graph API `/me`, Google `userinfo`), chỉ nhận khi id trả về trùng id trong ID token. Với Facebook, backend luôn lấy email từ Graph API chứ không tin email trong ID token, vì đó là email của tài khoản Firebase mà khách tự đổi được.
4. **Tên miền:** *Authentication → Settings → Authorized domains* có sẵn `localhost`. Chạy ở tên miền khác (tên miền thật, đường hầm cloudflared/ngrok) thì thêm tên miền đó.
5. **Facebook (nếu cần):** đã có khách từng đăng nhập Facebook bằng app cũ (biến `FACEBOOK_APP_ID` trước đây) thì dùng lại đúng app đó, vì Facebook cấp cho mỗi app một id khác nhau cho cùng một người: đổi app thì các khách này không đăng nhập Facebook được nữa. Chưa có thì ở developers.facebook.com tạo app với use case *Authenticate and request data from users with Facebook Login*, thêm quyền `email` trong phần *Permissions* của use case đó. Chép App ID, App Secret ở *App settings → Basic* vào *Sign-in method → Facebook* của Firebase; chép *OAuth redirect URI* Firebase hiện ra (dạng `https://<project-id>.firebaseapp.com/__/auth/handler`) vào *Valid OAuth Redirect URIs* trong phần *Settings* của use case Facebook Login. App ở chế độ Development chỉ cho tài khoản có vai trò trong app đăng nhập. Để tắt *Require App Secret* (*App settings → Advanced*) vì backend gọi Graph API bằng access token, không kèm appsecret_proof. Tài khoản Facebook đăng ký bằng số điện thoại không có email: lần đầu khách sẽ được báo đăng ký bằng email; khách đã từng bỏ quyền email thì bấm lại nút, Facebook sẽ hỏi lại quyền.
6. Điền `.env`: `FIREBASE_PROJECT_ID`, `FIREBASE_API_KEY`, `FIREBASE_NHA_CUNG_CAP=GOOGLE` (hoặc `GOOGLE,FACEBOOK`). `FIREBASE_AUTH_DOMAIN` để trống là dùng `<project-id>.firebaseapp.com`.
7. Chạy lại `docker compose up -d backend` (không cần build lại frontend: frontend lấy cấu hình từ `GET /api/auth/mang-xa-hoi/cau-hinh`).

API key web của Firebase là giá trị công khai (vốn nằm trong mã trang), không phải bí mật.

## Thanh toán chuyển khoản tự động qua SePay (tùy chọn)
SePay theo dõi tài khoản ngân hàng của cửa hàng và gọi webhook mỗi khi có tiền vào. Khách đặt đơn chuyển khoản sẽ thấy mã VietQR thật đã điền sẵn số tiền và nội dung là mã đơn; tiền về thì đơn tự chuyển sang *Đã thanh toán*, hộp đặt hàng thành công tự cập nhật.

1. Đăng ký my.sepay.vn, liên kết tài khoản ngân hàng nhận tiền.
2. Trong SePay vào *Tích hợp → Webhooks → Thêm webhook*: URL `https://<địa-chỉ-công-khai>/api/thanh-toan/sepay/webhook`, sự kiện *Tiền vào*, Content-Type `application/json`, tắt *Bỏ qua giao dịch không có mã* (hệ thống tự tìm mã đơn), xác thực *API Key*, tự đặt một khóa.
3. Điền vào `.env`: `SEPAY_BAT=true`, `SEPAY_API_KEY` (đúng khóa ở bước 2), `SEPAY_NGAN_HANG` (tên ngân hàng theo VietQR, ví dụ `MBBank`, `Vietcombank`), `SEPAY_SO_TAI_KHOAN`, `SEPAY_CHU_TAI_KHOAN`. Bật mà thiếu giá trị nào thì backend dừng ngay khi khởi động và báo thiếu gì.
4. Chạy lại `docker compose up -d backend`.

Máy cá nhân không có địa chỉ công khai thì mở đường hầm ngrok, có sẵn trong `docker-compose.yml`:

1. Đăng ký ngrok (miễn phí), chép mã ở dashboard.ngrok.com → *Your Authtoken* vào `NGROK_AUTHTOKEN` trong `.env`, đặt `COMPOSE_PROFILES=ngrok`.
2. `docker compose up -d --build`, rồi mở http://localhost:4040 để lấy địa chỉ `https://….ngrok-free.app` (hoặc `.dev`). Mỗi tài khoản miễn phí có một địa chỉ cố định nên chỉ phải khai webhook một lần. Trang này cũng hiện từng lần SePay gọi tới.
3. Thử xong thì `docker compose stop ngrok`: khi đường hầm mở, ai có địa chỉ cũng vào được web, kể cả bằng tài khoản demo ở trên.

Thử webhook không cần chuyển tiền thật (PowerShell, thay mã đơn và số tiền của một đơn chuyển khoản đang chờ):
```powershell
curl.exe -X POST http://localhost:8080/api/thanh-toan/sepay/webhook -H "Authorization: Apikey <SEPAY_API_KEY>" -H "Content-Type: application/json" -d '{\"id\":1001,\"gateway\":\"MBBank\",\"transactionDate\":\"2026-12-02 10:00:00\",\"accountNumber\":\"0123\",\"content\":\"GP24110927\",\"transferType\":\"in\",\"transferAmount\":560000,\"referenceCode\":\"FT1\"}'
```

Quy tắc đối soát: tìm mã `GP` + 8 số trong nội dung; đủ tiền thì ghi nhận. Mọi giao dịch đều được lưu ở bảng `giao_dich_ngan_hang` kèm kết quả. Các trường hợp chuyển thiếu, chuyển trùng, đơn đã hủy, đơn COD, nội dung không có mã đơn không tự ghi nhận; nhân viên xem ở `GET /api/nv/don-hang/giao-dich-ngan-hang` và xử lý tay. SePay gửi lại cùng một giao dịch thì chỉ xử lý lần đầu.

## Quy tắc nghiệp vụ chính
- **Dòng cá:** 10 dòng, họa tiết theo các lớp màu IFGA: đồng màu, Mosaic, Grass, Koi, Tuxedo (Half Black), da rắn (Cobra), vảy rồng. Có 8 kiểu đuôi, tính cả đuôi kim (pintail) và đuôi cờ (flagtail).
- **Đơn vị bán:** con lẻ theo giới tính, cặp (1 đực + 1 cái), bộ ba (1 đực + 2 cái), lô cá bột. Giá cặp và bộ ba không được cao hơn tổng giá mua lẻ từng con.
- **Số điện thoại:** số di động 10 số, đầu 03, 05, 07, 08 hoặc 09.
- **Giảm giá sản phẩm:** 0–90%, áp đều cho mọi đơn vị bán, làm tròn lên tới đồng. Mã giảm giá áp tiếp trên tiền hàng đã giảm.
- **Phí giao:** 50.000đ, miễn phí khi tiền hàng sau giảm giá từ 500.000đ.
- **Địa chỉ giao:** theo địa giới hành chính sau sáp nhập (từ 01/07/2025): số nhà, tên đường + phường/xã + tỉnh/thành, không còn quận/huyện. Phường/xã chọn từ danh sách (TP. Hồ Chí Minh 167, Hà Nội 126, Đà Nẵng 93; không gồm đặc khu Côn Đảo, Hoàng Sa), backend kiểm tra phường/xã thuộc đúng thành phố. Địa chỉ và đơn cũ lưu trước thay đổi này vẫn giữ, sổ địa chỉ đánh dấu *Cần cập nhật phường/xã*.
- **Ghi nhớ địa chỉ:** lần mua đầu tiên của khách có tài khoản, nơi giao được lưu làm địa chỉ mặc định. Các lần sau chọn địa chỉ đã lưu, hoặc *Giao đến địa chỉ khác* để gửi cho người khác: địa chỉ mới được thêm vào sổ, địa chỉ mặc định giữ nguyên. Không lưu trùng, tự ghi nhớ tối đa 10 địa chỉ.
- **Voucher tặng:** admin tặng khách một mã `VIP-xxxxxx` giảm 1–100%, hạn 1–365 ngày, dùng 1 lần, chỉ tài khoản được tặng dùng được (phải đăng nhập). Khách thấy mã ở tab *Voucher* và bấm chọn ngay ở bước thanh toán.
- **Bảo hành cá chết:** chỉ cho khách có tài khoản, trong 24 giờ sau khi đơn hoàn tất, phải gửi đường dẫn video mở hộp và số cá chết. Nhân viên chọn một trong ba cách:
  - Đổi cá: hệ thống xuất cá từ chính các lô đã bán cho đơn, không quá số cá đã bán.
  - Hoàn tiền cá: không vượt tiền hàng sau giảm giá, không hoàn phí giao, cho phép hoàn một phần.
  - Từ chối: bắt buộc ghi lý do.

## Kiến trúc
Backend chia 10 module theo nghiệp vụ, thêm `common` dùng chung: `identity`, `catalog`, `inventory`, `cart`, `ordering`, `payment`, `promotion`, `review`, `report`, `setting`. Trong mỗi module, phụ thuộc đi theo một chiều:

```
presentation → application → domain ← infrastructure
```

Frontend theo chiều `pages → widgets → features → entities → shared`.

## OOP và mẫu thiết kế
| Kỹ thuật | Áp dụng | Vị trí |
|---|---|---|
| Kế thừa, abstract | `NguoiMua`, `NhanSu`, `SanPham`, `ThanhToan` | `identity`, `catalog`, `payment` (`domain/model`) |
| JPA Inheritance | `SINGLE_TABLE` cho `NguoiDung`, `ThanhToan`; `JOINED` cho `SanPham` | như trên |
| Aggregate Root | `DonHang` gồm `ChiTietDonHang`, `ThongTinNguoiNhan` | `ordering/domain/model` |
| State | Chuyển trạng thái đơn | `ordering/domain/state/TrangThaiState.java` |
| Strategy + Factory | Giá và tồn theo đơn vị bán | `catalog/domain/model/ChienLuocBan.java`, `ChienLuocBanFactory.java` |
| Strategy + Factory | Phương thức thanh toán | `payment/domain/model/ThanhToan.java`, `ThanhToanFactory.java` |
| Observer | Tạo đơn thì giữ tồn và ghi nhớ địa chỉ giao, hủy đơn thì trả tồn và trả lượt mã | `ordering/domain/event`, các `infrastructure/listener` |
| Builder | Tạo đơn hàng, sản phẩm cá | `DonHang.java`, `CaGuppy.java` |
| Repository | Domain chỉ biết interface | `domain/repository`, hiện thực ở `infrastructure/persistence` |
| Template Method | Trình tự CRUD dùng chung | `common/application/BaseCrudService.java` |

## Kiểm thử
Unit test chạy tự động khi build image backend; test lỗi thì build dừng lại. Chạy riêng từ thư mục gốc dự án:

```powershell
docker run --rm -v "${PWD}\backend:/app" -w /app maven:3.9-eclipse-temurin-21 mvn -B test
```

Trên macOS, Linux thay `${PWD}\backend` bằng `"$PWD/backend"`.

Các test nghiệp vụ chính:
- `DatHangUseCaseTest`: đặt hàng cho khách vãng lai và khách hàng, giá, mã giảm giá, voucher tặng, phường/xã sai thành phố, lỗi thiếu hàng
- `KhachHangUseCaseTest`: lần mua đầu thành địa chỉ mặc định, giao người khác thêm địa chỉ mới, không lưu trùng
- `DoanhThuUseCaseTest`: ba biểu đồ doanh thu, mốc chưa tới, so cùng kỳ
- `MaGiamGiaTest`: mã chung và voucher tặng riêng một khách
- `TrangThaiStateTest`: toàn bộ các cặp chuyển trạng thái đơn
- `ChienLuocBanTest`: giá, tồn khả dụng và số cá xuất kho theo từng đơn vị bán

Test giữ và trả tồn, ghi nhớ địa chỉ (`GiuTraTonIntegrationTest`, `GhiNhoDiaChiIntegrationTest`) cần MySQL thật nên không chạy khi build image; chúng tự rollback nên chạy được trên CSDL dev. Cần các dịch vụ đang chạy với dữ liệu mới seed, rồi chạy từ thư mục gốc dự án (PowerShell). Tên mạng `guppy_default` lấy theo tên thư mục dự án, đổi lại nếu bạn đặt thư mục tên khác. Ví dụ clone repo về thư mục `Guppy-lumiere` thì tên mạng là `guppy-lumiere_default`; xem tên đúng bằng `docker network ls`:

```powershell
docker run --rm --network guppy_default --env-file .env -v "${PWD}\backend:/app" -w /app maven:3.9-eclipse-temurin-21 mvn -B test "-Dgroups=tich-hop" "-DexcludedGroups=khong-co"
```

## CI/CD (GitHub Actions)
Tệp `.github/workflows/ci-cd.yml` chạy mỗi lần push hoặc mở PR vào `main`, xem kết quả ở tab **Actions** của repo:

| Bước | Nội dung |
|---|---|
| Backend - unit test | `mvn -B test` |
| Backend - test tích hợp | MySQL 8 tạm của CI, Flyway nạp dữ liệu mẫu, chạy nhóm test `tich-hop` |
| Frontend | `npm ci` rồi `npm run build` (kiểm tra TypeScript và build Vite) |
| Docker | Build image backend, frontend; chỉ chạy khi ba bước trên đều qua |

Khi push lên `main` và mọi bước đều qua, image được đẩy lên GitHub Container Registry: `ghcr.io/trungnguyen410/guppy-lumiere-backend` và `ghcr.io/trungnguyen410/guppy-lumiere-frontend`, tag `latest` và mã commit. Test lỗi thì báo cáo surefire được lưu thành artifact của lần chạy. Chạy tay: tab Actions → CI/CD → *Run workflow*.

## Xử lý sự cố
- **Backend báo sai checksum Flyway:** file migration đã bị sửa sau khi CSDL được tạo. Chạy `docker compose down -v` rồi `docker compose up -d --build`. Lệnh này xóa toàn bộ dữ liệu MySQL của dự án.
- **Báo trùng cổng:** tắt chương trình đang dùng cổng 3000, 8080, 8081 hoặc 3306.
- **phpMyAdmin báo `network ... not found`:** container cũ còn trỏ vào mạng đã bị xóa (bản trước để phpMyAdmin trong profile nên `docker compose down` không gỡ nó). Chạy `docker rm -f guppy-phpmyadmin-1` rồi `docker compose up -d`.
- **Không thấy cảnh 3D:** máy hoặc trình duyệt không hỗ trợ WebGL, web tự chuyển sang ảnh tĩnh.

## Tài liệu
- Sơ đồ (kiến trúc, use case, ERD, lớp, trạng thái, tuần tự, hoạt động, CI/CD): `docs/so-do/README.md`
- Kế hoạch Jira: `docs/jira/jira-plan.md`, tệp nhập: `docs/jira/jira-import.csv`
- Đối chiếu đề bài với thiết kế: `docs/jira/doi-chieu-de-bai-thiet-ke.md`
