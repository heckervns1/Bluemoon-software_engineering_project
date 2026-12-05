# Blue Moon — quản lý căn hộ và thu phí

Web app MVP cho Ban quản trị và kế toán quản lý căn hộ/cư dân, các khoản thu, thanh toán, công nợ và thống kê.

## Kế hoạch và báo cáo

Tài liệu T03: [SRS Blue Moon](docs/T03-SRS-Blue-Moon.md), [ERD và mô hình dữ liệu](docs/ERD-Blue-Moon.md), [wireframe low-fidelity MVP](docs/Wireframe-MVP-Blue-Moon.md). Đây là bản nháp để review; các quyết định đang chờ PO/nhóm được liệt kê trong từng tài liệu.

- [Kế hoạch 10 ngày](docs/Ke-hoach-10-ngay-Blue-Moon.md)
- [Báo cáo M1 — khung ứng dụng, xác thực và tích hợp](reports/M1-khung-ung-dung-tich-hop.md)
- [Báo cáo M2 — database và API quản lý dữ liệu](reports/M2-du-lieu-va-api.md)
- [Báo cáo M3 — tính phí, công nợ và thanh toán](reports/M3-tinh-phi-cong-no-thanh-toan.md)
- [Báo cáo M4 — giao diện quản lý](reports/M4-giao-dien-quan-ly.md)
- [Báo cáo M5 — giao diện thu phí và thống kê](reports/M5-giao-dien-thu-phi-thong-ke.md)

Mỗi thành viên chỉ cập nhật báo cáo mang mã của mình; chỉ ghi test/kết quả đã chạy và bằng chứng thật. Phí ngoài nội dung đã được nhóm xác nhận vẫn là giả định demo. Không commit mật khẩu, token hay dữ liệu cư dân/thanh toán thật.

Báo cáo M1 ghi phạm vi, hợp đồng API, tiêu chí nghiệm thu và kết quả kiểm thử; tài liệu T03 mới đối chiếu các trang liên quan của slide và báo cáo mẫu (xem [SRS §9](docs/T03-SRS-Blue-Moon.md#9-truy-vết-yêu-cầu-và-căn-cứ)). T02 hoàn tất trên nhánh [`m1-app-auth-integration`](https://github.com/heckervns1/Bluemoon-software_engineering_project/tree/m1-app-auth-integration) tại commit [`530bc62`](https://github.com/heckervns1/Bluemoon-software_engineering_project/commit/530bc62); branch chưa merge vào `main`. Slide môn học nêu phí vệ sinh 6.000đ/người/tháng, thu một lần/năm. Các mức phí diện tích và xe trong kế hoạch hiện là giả định demo chưa được PO/nhóm xác nhận; không phải biểu phí chính thức. Stack được chốt cho T02 là PostgreSQL và Java 17; điện/nước cần biểu giá theo kỳ.

## Stack và trạng thái

- **API:** Java 17, Spring Boot 4.2, Spring Security, JPA/Flyway.
- **Web:** React, TypeScript, Vite.
- **Database:** PostgreSQL cho profile triển khai; H2 trong bộ nhớ để phát triển/kiểm thử cục bộ.
- **Trạng thái hiện tại:** M1 xây nền ứng dụng/xác thực/API lỗi; các module nghiệp vụ M2–M5 được phát triển riêng, chưa giả định đã tích hợp.

## Yêu cầu môi trường

- JDK 17 (Maven wrapper được cung cấp; không cần cài Maven toàn hệ thống).
- Node.js phù hợp với Vite hiện hành (Node 20.19+ hoặc 22.12+); npm.
- PostgreSQL chỉ cần khi chạy profile `postgresql`; test mặc định dùng H2.

## Chạy backend

```bash
cd backend
export BLUEMOON_ADMIN_USERNAME='<ten-quan-tri-vien>'
export BLUEMOON_ADMIN_PASSWORD='<mat-khau-ngau-nhien-tu-12-ky-tu-tro-len>'
./mvnw spring-boot:run
```

Tài khoản bootstrap chỉ được tạo khi có **cả hai** biến môi trường và chưa tồn tại. Không có tài khoản/mật khẩu mặc định trong source. Chạy mặc định dùng H2 in-memory; dữ liệu sẽ mất khi backend khởi động lại.

Chạy profile PostgreSQL cần tự cung cấp `DATABASE_URL` (dạng `jdbc:postgresql://...`), `DATABASE_USERNAME`, `DATABASE_PASSWORD` và bật `SPRING_PROFILES_ACTIVE=postgresql`. Dùng secret manager hoặc biến môi trường, không ghi credential vào Git. Môi trường triển khai phải phục vụ qua HTTPS để cookie session có thuộc tính `Secure`.

Kiểm thử backend:

```bash
cd backend
./mvnw test
```

## Chạy frontend

Ở terminal khác, tại thư mục repo:

```bash
cd frontend
npm ci
npm run dev
```

Vite proxy `/api` tới backend tại `http://localhost:8080`. Frontend/backend phải cùng origin qua proxy; CORS wildcard không được cấu hình.

Build/kiểm tra frontend:

```bash
cd frontend
npm run lint
npm run build
```

## Hợp đồng M1

- API prefix `/api/v1`; đăng nhập trả session cookie HttpOnly, request thay đổi dữ liệu cần CSRF header.
- `ADMIN` quản lý user; `ACCOUNTANT` không truy cập `/api/v1/admin/**`. Tất cả API khác cũng yêu cầu đăng nhập; mỗi module phải chốt quyền cụ thể trước tích hợp.
- Lỗi API dùng `application/problem+json` theo RFC 9457, bổ sung `code` và `fieldErrors` khi có.
- Điểm vào: `GET /api/v1/auth/csrf`, `POST /api/v1/auth/login`, `GET /api/v1/auth/me`, `POST /api/v1/auth/logout`; API quản trị: `/api/v1/admin/users`.

Xem contract, acceptance criteria, Scrum process, test matrix, blocker và nguồn tham khảo tại [báo cáo M1](reports/M1-khung-ung-dung-tich-hop.md).
