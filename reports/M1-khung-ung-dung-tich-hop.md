# Báo cáo cá nhân M1 – Khung ứng dụng, xác thực và tích hợp

> **Người thực hiện:** Trương Đỗ Quốc Anh
> **Cập nhật:** 03/12/2026  |  **Trạng thái:** Nền M1 và sửa lỗi xử lý xung đột username đã được kiểm thử và push trên nhánh [`m1-app-auth-integration`](https://github.com/heckervns1/Bluemoon-software_engineering_project/tree/m1-app-auth-integration); 14 kiểm thử backend đạt trên H2. Tích hợp end-to-end M2–M5 và kiểm thử MySQL thật chưa xác minh.

## 1. Mục tiêu, phân công và phạm vi

**Mục tiêu M1:** cung cấp nền ứng dụng có thể chạy và kiểm thử, xác thực/phân quyền cơ bản cho Ban quản trị và kế toán, quy ước API/lỗi chung, tiêu chí nghiệm thu và đường tích hợp để các module M2–M5 phát triển song song.

**Phần được giao**

- Khởi tạo và ghi lại cách chạy ứng dụng; thống nhất cấu hình môi trường và nền tảng backend/frontend.
- Thiết lập đăng nhập, phiên làm việc và vai trò `ADMIN`/`ACCOUNTANT`; bảo vệ API từ phía server.
- Định nghĩa API contract chung, xác thực đầu vào và định dạng lỗi dùng thống nhất.
- Thiết lập kiểm thử API/tích hợp; xác minh contract khi các module bàn giao.

**Không thuộc phần M1:** CRUD căn hộ/cư dân/xe/chỉ số (M2), nghiệp vụ tính phí/công nợ/thanh toán (M3), giao diện quản lý (M4) và khoản thu/thống kê (M5). Các module này chưa tích hợp vào nền M1.

## 2. Bối cảnh, người dùng và quy tắc phạm vi

### 2.1 Tóm tắt sản phẩm

Blue Moon là ứng dụng web hỗ trợ Ban quản trị/kế toán quản lý thông tin căn hộ và cư dân, tạo khoản thu, ghi nhận thanh toán, theo dõi công nợ và xem thống kê. Cư dân/chủ căn hộ là bên liên quan/người nộp tiền; họ **không** phải người dùng trực tiếp trong MVP trừ khi nhóm bổ sung cổng cư dân.

MVP theo kế hoạch nhóm có quản lý căn hộ/cư dân, xe và chỉ số điện/nước; phí theo người/diện tích/phương tiện/điện nước; khoản đóng góp; ghi nhận thanh toán và thống kê. M1 chỉ chuẩn bị nền xác thực/API cho các phần này, không tự quyết định công thức hay mức phí của M3.

### 2.2 Tác nhân và quyền ở lớp nền

| Tác nhân | Mục tiêu | Quyền nền M1 |
|---|---|---|
| Trưởng Ban quản trị / quản trị viên | Quản lý tài khoản và quyền; theo dõi, cấu hình các hoạt động quản lý | `ADMIN`: truy cập API đã xác thực và các API `/api/v1/admin/**`; được tạo tài khoản `ACCOUNTANT` qua API quản trị |
| Kế toán | Tạo/tra cứu khoản thu, ghi nhận tiền nộp, theo dõi công nợ và thống kê | `ACCOUNTANT`: truy cập API đã xác thực theo phân quyền từng module; không truy cập API `/api/v1/admin/**` |
| Cư dân/chủ căn hộ | Nộp phí; là đối tượng dữ liệu của hệ thống | Ngoài phạm vi đăng nhập MVP; không tạo tài khoản cư dân mặc định |

Mọi API `/api/v1/**` yêu cầu xác thực, trừ endpoint đăng nhập và lấy CSRF token. `ADMIN` có quyền rộng hơn nhưng không thay thế kiểm tra quyền theo từng endpoint; M2–M5 phải khai báo quyền nghiệp vụ của từng API trước khi tích hợp. M1 không coi việc ẩn nút trên giao diện là kiểm soát truy cập.

### 2.3 Cấu hình kỹ thuật

| Hạng mục | Quyết định M1 | Ghi chú |
|---|---|---|
| Stack | Spring Boot backend, React + TypeScript frontend, MySQL cho môi trường triển khai; Java 17 có sẵn tại workspace. Dùng H2 riêng cho phát triển/kiểm thử cục bộ nếu MySQL chưa chạy. | MySQL deployment profile chưa xác minh |
| Xác thực | Phiên server-side qua cookie và CSRF cho SPA cùng origin; không lưu mật khẩu/token trong `localStorage`. | Quyết định kỹ thuật M1; kiểm thử trong ứng dụng |
| Cấp tài khoản đầu tiên | Không có tài khoản/mật khẩu mặc định trong source. Tài khoản quản trị ban đầu chỉ tạo khi biến môi trường bootstrap được cấu hình; quản trị viên tạo tài khoản kế toán sau khi đăng nhập. | Cần nhóm cấu hình secret ngoài Git |
| Quy tắc T03 | Xem [SRS §§2.2 và 7](../docs/T03-SRS-Blue-Moon.md); module nghiệp vụ T03 không thuộc phạm vi triển khai M1. | SRS là nguồn chuẩn của các quy tắc. |

## 3. Kiến trúc và hợp đồng API M1

### 3.1 Kiến trúc mục tiêu

- **React + TypeScript:** ứng dụng trình duyệt; màn hình M4/M5 do các owner đó thực hiện. M1 chỉ cung cấp khung chạy và luồng đăng nhập tối thiểu.
- **Spring Boot / Spring Security:** API JSON, xác thực session, kiểm tra role ở server, validation và xử lý lỗi tập trung.
- **MySQL:** cơ sở dữ liệu khi chạy theo cấu hình triển khai. Dữ liệu người dùng/role thuộc nền M1; bảng nghiệp vụ căn hộ/cư dân/thu phí do M2/M3 thống nhất schema/migration sau.
- **H2:** profile phát triển/kiểm thử thay thế khi máy chưa có MySQL; không đại diện cho kiểm thử tương thích production MySQL.
- **Cùng origin:** trong dev, frontend proxy `/api` tới backend; triển khai phải phục vụ qua HTTPS, tránh CORS wildcard và không để frontend tự cấp quyền.

Sơ đồ triển khai sau khi hoàn thành M1:

```text
Trình duyệt React
  ├─ Cookie phiên HttpOnly + token CSRF cho request ghi dữ liệu
  └─ /api/v1/*  →  Spring Boot / Spring Security
                         ├─ xác thực, role, API lỗi thống nhất
                         └─ MySQL (triển khai) / H2 (dev-test)
```

### 3.2 Quy ước chung

- Base path: `/api/v1`; JSON UTF-8; ngày giờ trao đổi dùng ISO 8601/UTC; tiền dùng số nguyên VND (không dùng số thực) khi module nghiệp vụ xác nhận schema.
- Dùng HTTP method/status theo ý nghĩa: `GET` đọc, `POST` tạo/thực hiện hành động, `PUT/PATCH` cập nhật, `DELETE` xóa nếu nghiệp vụ cho phép.
- Request phải được validate ở server. Không tin quyền, số tiền, trạng thái hoặc ID chỉ vì UI đã kiểm tra.
- Mỗi API mới cần có owner, request/response, role được phép, lỗi có thể trả về và test contract trước khi UI tích hợp.
- Không ghi mật khẩu, cookie/session ID, CSRF token hay thông tin nhạy cảm vào log/URL.

### 3.3 Endpoint xác thực và quản trị tài khoản

| Method / path | Mục đích | Xác thực / quyền | Kết quả chính |
|---|---|---|---|
| `GET /api/v1/auth/csrf` | Khởi tạo/lấy token CSRF cho SPA | Công khai; chỉ đọc | `200`, tên header/token; cookie `XSRF-TOKEN` |
| `POST /api/v1/auth/login` | Đăng nhập bằng username/password | Công khai nhưng bắt buộc CSRF | `200`, thông tin user/role; cookie session HttpOnly; lỗi thông tin đăng nhập trả chung `401` |
| `GET /api/v1/auth/me` | Lấy người dùng/role phiên hiện tại | Đã đăng nhập | `200` user an toàn; chưa đăng nhập `401` |
| `POST /api/v1/auth/logout` | Kết thúc session | Đã đăng nhập, CSRF hợp lệ | `204`; session bị vô hiệu hóa |
| `GET /api/v1/admin/users` | Danh sách tài khoản, không bao gồm password hash | `ADMIN` | `200` |
| `POST /api/v1/admin/users` | Tạo tài khoản nghiệp vụ sau bootstrap | `ADMIN`; chỉ role `ACCOUNTANT` trong phiên bản đầu | `201`; không trả password/hash; username trùng `409` |

**Ví dụ login**

```http
POST /api/v1/auth/login
Content-Type: application/x-www-form-urlencoded
X-XSRF-TOKEN: <token lấy từ endpoint CSRF>
Cookie: XSRF-TOKEN=<cookie>

username=<tai-khoan>&password=<nhap-bang-secret-manager>
```

```json
{"id": 12, "username": "ke-toan-01", "role": "ACCOUNTANT"}
```

Cookie phiên do server cấp, `HttpOnly`, `SameSite` phù hợp và `Secure` khi chạy HTTPS; client không tự lưu thông tin mật khẩu hay session cookie vào `localStorage`. Các request thay đổi dữ liệu phải gửi CSRF header. Login thất bại không tiết lộ tài khoản có tồn tại hay không. Mật khẩu lưu dạng hash một chiều; tài khoản khởi tạo lấy từ biến môi trường, không commit secret hoặc tài khoản demo.

### 3.4 Hợp đồng lỗi thống nhất

Error response dùng `application/problem+json` theo RFC 9457, bổ sung `code` ổn định cho client và `fieldErrors` khi lỗi input. `detail` phải an toàn cho người dùng; stack trace/SQL/secret chỉ ở log nội bộ đã lọc.

```json
{
  "type": "about:blank",
  "title": "Validation failed",
  "status": 400,
  "detail": "Request contains invalid fields.",
  "instance": "/api/v1/admin/users",
  "code": "VALIDATION_FAILED",
  "fieldErrors": {
    "username": "must not be blank"
  }
}
```

| HTTP | Dùng khi | Ví dụ code |
|---|---|---|
| `400` | JSON sai định dạng, validate thất bại | `VALIDATION_FAILED`, `MALFORMED_REQUEST` |
| `401` | Chưa đăng nhập / thông tin đăng nhập không hợp lệ | `UNAUTHENTICATED`, `INVALID_CREDENTIALS` (detail không phân biệt username/password) |
| `403` | Đã đăng nhập nhưng role không được phép, hoặc CSRF thiếu/sai | `FORBIDDEN`, `CSRF_INVALID` |
| `404` | Tài nguyên/route không tồn tại | `NOT_FOUND` |
| `409` | Trùng username hoặc xung đột trạng thái | `RESOURCE_CONFLICT` |
| `5xx` | Lỗi bất ngờ phía server | `INTERNAL_ERROR`; response không lộ chi tiết triển khai |

M2–M5 giữ cùng cấu trúc, thống nhất `code` trước khi tích hợp; không tự tạo format riêng cho validation/auth. Nếu thay đổi contract, owner cập nhật tài liệu và test trước khi UI dùng.

## 4. Yêu cầu và tiêu chí nghiệm thu M1

Các tiêu chí dưới đây nối nhu cầu → yêu cầu → kiểm chứng. Trước khi code/test xong, trạng thái phải là **Chưa chạy/Chưa xác nhận**; chỉ cập nhật Pass khi có test/log thực tế.

| ID | Yêu cầu / user story | Tiêu chí nghiệm thu | Bằng chứng / trạng thái |
|---|---|---|---|
| AC-01 | Với vai trò Developer, tôi muốn khởi chạy ứng dụng từ README để cả nhóm có môi trường tích hợp thống nhất. | Lệnh cài/build/run được ghi rõ; build sạch trên môi trường yêu cầu; không cần secret commit. | Maven test và frontend lint/build đạt trên workspace; clean checkout và profile MySQL chưa xác nhận |
| AC-02 | Với vai trò ADMIN/ACCOUNTANT, tôi muốn đăng nhập an toàn để dùng đúng phần được phép. | Tài khoản chỉ có từ bootstrap/env hoặc tạo bởi ADMIN; mật khẩu không lưu plaintext; login đúng tạo phiên; sai thông tin trả `401` chung. | Đạt trong MockMvc; bootstrap không có credential mặc định |
| AC-03 | Với vai trò người dùng, tôi muốn xem phiên và đăng xuất để biết ai đang dùng hệ thống và kết thúc phiên. | `/auth/me` trả username/role, không trả password/hash; logout hủy phiên; request tiếp theo không xác thực trả `401`. | Đạt trong MockMvc/session test |
| AC-04 | Với vai trò kế toán, tôi chỉ muốn dùng API nghiệp vụ chứ không quản trị tài khoản. | `/admin/**` trả `403` cho `ACCOUNTANT`; ADMIN được phép qua security filter; API nghiệp vụ vẫn bắt buộc login. | Đạt cho quyền `/admin/users`; API nghiệp vụ M2–M5 chưa có |
| AC-05 | Với vai trò API client, tôi muốn lỗi cùng format để giao diện hiển thị nhất quán. | Auth/validation/not-found/conflict có status và Problem Detail/code đúng; không lộ stack trace/secret. | Đạt cho lỗi auth, validation và conflict đã kiểm thử; not-found chưa có test chuyên biệt |
| AC-06 | Với vai trò ứng dụng SPA, tôi muốn request thay đổi dữ liệu chống CSRF. | Endpoint CSRF cấp token; request ghi thiếu/sai token bị từ chối; request đúng token qua security filter. | Đạt trong MockMvc cho POST quản trị và logout |
| AC-07 | Với vai trò M2–M5, tôi muốn hợp đồng ổn định để phát triển song song. | Endpoint/role/request/response/error được ghi rõ; mock được phân biệt với API thật. | Contract M1 được ghi lại; module nghiệp vụ chưa tích hợp |
## 5. Kiểm thử và trạng thái tích hợp

### 5.1 Chiến lược

1. **Unit:** service validation, bootstrap account, mapping authority, formatter/error mapping.
2. **Web/security integration:** MockMvc qua Spring Security filter với H2; login/session, CSRF, 401/403, role và Problem Detail.
3. **Contract:** endpoint JSON, status, cookie/header và shape lỗi; client không nhận password/hash.
4. **Build smoke:** backend Maven wrapper test/package và frontend install/build/test.
5. **Sau khi M2–M5 sẵn sàng:** test API-to-UI từng luồng trước, sau đó luồng end-to-end và regression; ghi version/commit của module liên quan.

### 5.2 Kịch bản tích hợp M1

| ID | Kịch bản | Kỳ vọng | Trạng thái hiện tại |
|---|---|---|---|
| INT-01 | Lấy CSRF token rồi login với user hợp lệ | `200`, phiên tạo, body chỉ có thông tin an toàn | Đạt |
| INT-02 | Login sai username/password | `401`, cùng thông báo an toàn, không tiết lộ tài khoản tồn tại | Đạt |
| INT-03 | Gọi `/auth/me` khi chưa đăng nhập/đã đăng nhập | Lần đầu `401`; sau login trả username và role | Đạt |
| INT-04 | ACCOUNTANT gọi `/admin/users` | `403`; không nhận dữ liệu quản trị | Đạt |
| INT-05 | ADMIN tạo/liệt kê ACCOUNTANT; tạo trùng username | `201`/`200`; response không chứa password/hash; trùng trả `409` | Đạt |
| INT-06 | Gọi thao tác POST thiếu CSRF hoặc logout | Request bị từ chối/phiên bị hủy theo contract | Đạt |
| INT-07 | Request field sai | `400 application/problem+json`, `code` và field error ổn định | Đạt; malformed JSON chưa có test chuyên biệt |
| INT-08 | Chạy build/test trên repo sạch | Các lệnh trong README chạy được từ clean checkout | Chưa chạy clean checkout; Maven test và frontend lint/build đạt trên workspace |

### 5.3 Phụ thuộc và tích hợp liên module

| Module | Tích hợp hiện tại |
|---|---|---|
| M2 | Chưa tích hợp vào nền M1 |
| M3 | Chưa tích hợp vào nền M1 |
| M4 | Chưa tích hợp vào nền M1 |
| M5 | Chưa tích hợp vào nền M1 |

M1 cung cấp DTO/contract và khung kiểm thử; mỗi owner vẫn phải bổ sung test cho module mình. Không tạo success-shaped mock hoặc ghi “đã nối API” khi chưa có endpoint thực. Mock phía UI phải đặt ở adapter rõ ràng để thay bằng API thật, không trộn dữ liệu mẫu vào service production.

## 6. Kiểm thử hiện tại

| Kiểm tra | Lệnh / môi trường | Kết quả |
|---|---|---|
| Backend | `./backend/mvnw -f backend/pom.xml test -q` · Java 17 · H2 + Flyway | Đạt: 14/14 test. |
| Frontend | `cd frontend && npm run lint && npm run build` · Node/npm | Đạt: oxlint, TypeScript check và Vite production build. |
| Chưa xác minh | MySQL thật và tích hợp end-to-end M2–M5 | Phụ thuộc môi trường/module tương ứng. |

### Hạn chế tích hợp

| Hạng mục | Trạng thái |
|---|---|
| MySQL thật | Chưa chạy migration/driver trên MySQL; H2 test không thay thế xác minh này. |
| API nghiệp vụ M2–M5 | Chưa có trong source được kiểm tra; end-to-end phụ thuộc module tương ứng. |
| Quy tắc/config T03 | Xem [SRS §§2.2 và 7](../docs/T03-SRS-Blue-Moon.md); không thuộc phạm vi auth M1. |
| Giới hạn đăng nhập | Rate limiting/lockout chưa được triển khai. |

## 7. Tài liệu tham khảo kỹ thuật

1. **Spring Boot – Testing Spring Boot Applications:** https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html
2. **Spring Security – PasswordEncoder:** https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/password-encoder.html
3. **Spring Security – CSRF:** https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html
4. **Spring Framework – Error Responses:** https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html
5. **OWASP REST Security Cheat Sheet:** https://cheatsheetseries.owasp.org/cheatsheets/REST_Security_Cheat_Sheet.html
6. **OWASP Authentication Cheat Sheet:** https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html

## 8. Trạng thái

M1 cung cấp scaffold, xác thực session, phân quyền, CSRF, hợp đồng lỗi và bootstrap admin. Backend: 14/14 test trên H2; frontend lint/build đạt. MySQL thật và luồng end-to-end phụ thuộc module M2–M5 chưa được xác minh. Quy tắc T03 được duy trì tại [SRS §§2.2 và 7](../docs/T03-SRS-Blue-Moon.md).
