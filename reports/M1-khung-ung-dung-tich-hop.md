# Báo cáo cá nhân M1 – Khung ứng dụng, xác thực và tích hợp

> **Người thực hiện:** Trương Đỗ Quốc Anh  |  **Vai trò nhóm:** Nhóm trưởng; đang kiêm Product Owner (PO) và Scrum Master (SM)
> **Cập nhật:** 03/12/2026  |  **Trạng thái:** Nền M1 và sửa lỗi race condition đã được review, kiểm thử và push trên nhánh [`m1-app-auth-integration`](https://github.com/heckervns1/Bluemoon-software_engineering_project/tree/m1-app-auth-integration), commit [`530bc62`](https://github.com/heckervns1/Bluemoon-software_engineering_project/commit/530bc62); 14 kiểm thử backend, lint và build frontend đạt. T02 hoàn tất trên branch; tích hợp end-to-end M2–M5 và MySQL thật thuộc các bước tích hợp/triển khai tiếp theo.

## 1. Mục tiêu, phân công và phạm vi

**Mục tiêu M1:** cung cấp nền ứng dụng có thể chạy và kiểm thử, xác thực/phân quyền cơ bản cho Ban quản trị và kế toán, quy ước API/lỗi chung, tiêu chí nghiệm thu và đường tích hợp để các module M2–M5 phát triển song song.

**Phần được giao**

- Khởi tạo và ghi lại cách chạy ứng dụng; thống nhất cấu hình môi trường và nền tảng backend/frontend.
- Thiết lập đăng nhập, phiên làm việc và vai trò `ADMIN`/`ACCOUNTANT`; bảo vệ API từ phía server.
- Định nghĩa API contract chung, xác thực đầu vào và định dạng lỗi dùng thống nhất.
- Chốt tiêu chí nghiệm thu với nhóm; giữ taskboard, hỗ trợ tháo gỡ phụ thuộc và tích hợp module.
- Thiết lập kiểm thử API/tích hợp; chỉ báo module đã tích hợp khi có bằng chứng chạy thật.

**Không thuộc phần M1:** CRUD căn hộ/cư dân/xe/chỉ số (M2), nghiệp vụ tính phí/công nợ/thanh toán (M3), màn hình quản lý (M4), màn hình khoản thu/thống kê (M5). Trong trạng thái repo được khảo sát ngày 01/12/2026, các module này **chưa có trong source**, vì vậy không được tính là đã tích hợp.

## 2. Bối cảnh, người dùng và quy tắc phạm vi

### 2.1 Tóm tắt sản phẩm

Blue Moon là ứng dụng web hỗ trợ Ban quản trị/kế toán quản lý thông tin căn hộ và cư dân, tạo khoản thu, ghi nhận thanh toán, theo dõi công nợ và xem thống kê. Cư dân/chủ căn hộ là bên liên quan/người nộp tiền; họ **không** phải người dùng trực tiếp trong MVP trừ khi nhóm bổ sung cổng cư dân.

MVP theo kế hoạch nhóm có quản lý căn hộ/cư dân, xe và chỉ số điện/nước; phí theo người/diện tích/phương tiện/điện nước; khoản đóng góp; ghi nhận thanh toán và thống kê. M1 chỉ chuẩn bị nền xác thực/API cho các phần này, không tự quyết định công thức hay mức phí của M3.

### 2.2 Tác nhân và quyền ở lớp nền


| Tác nhân                                 | Mục tiêu                                                                          | Quyền nền M1                                                                                                                   |
| ------------------------------------------ | ----------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------- |
| Trưởng Ban quản trị / quản trị viên | Quản lý tài khoản và quyền; theo dõi, cấu hình các hoạt động quản lý | `ADMIN`: truy cập API đã xác thực và các API `/api/v1/admin/**`; được tạo tài khoản `ACCOUNTANT` qua API quản trị |
| Kế toán                                  | Tạo/tra cứu khoản thu, ghi nhận tiền nộp, theo dõi công nợ và thống kê  | `ACCOUNTANT`: truy cập API đã xác thực theo phân quyền từng module; không truy cập API `/api/v1/admin/**`              |
| Cư dân/chủ căn hộ                     | Nộp phí; là đối tượng dữ liệu của hệ thống                              | Ngoài phạm vi đăng nhập MVP; không tạo tài khoản cư dân mặc định                                                   |

Mọi API `/api/v1/**` yêu cầu xác thực, trừ endpoint đăng nhập và lấy CSRF token. `ADMIN` có quyền rộng hơn nhưng không thay thế kiểm tra quyền theo từng endpoint; M2–M5 phải khai báo quyền nghiệp vụ của từng API trước khi tích hợp. M1 không coi việc ẩn nút trên giao diện là kiểm soát truy cập.

### 2.3 Giả định, quyết định và nội dung chờ xác nhận


| Hạng mục                            | Quyết định/giả định cho lần hiện thực M1                                                                                                                                                                                                            | Trạng thái                                                                                                                                  |
| ------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------- |
| Stack                                 | Spring Boot backend, React + TypeScript frontend, MySQL cho môi trường triển khai; Java 17 có sẵn tại workspace. Dùng H2 riêng cho phát triển/kiểm thử cục bộ nếu MySQL chưa chạy.                                                         | Chọn để dựng nền dựa trên bản nháp trước đây; nhóm cần xác nhận người phụ trách có thể chạy stack                     |
| Xác thực                            | Phiên server-side qua cookie và CSRF cho SPA cùng origin; không lưu mật khẩu/token trong`localStorage`.                                                                                                                                               | Quyết định kỹ thuật M1; kiểm thử trong ứng dụng                                                                                      |
| Cấp tài khoản đầu tiên          | Không có tài khoản/mật khẩu mặc định trong source. Tài khoản quản trị ban đầu chỉ tạo khi biến môi trường bootstrap được cấu hình; quản trị viên tạo tài khoản kế toán sau khi đăng nhập.                               | Cần nhóm cấu hình secret ngoài Git                                                                                                       |
| Quy tắc vệ sinh và mức phí mở rộng | Slide môn học PDF p.6 nêu vệ sinh 6.000đ/người/tháng, thu một lần/năm. Các mức diện tích/xe trong kế hoạch (dịch vụ 10.000đ/m²/tháng; quản lý 7.000đ/m²/tháng; xe máy 70.000đ/xe/tháng; ô tô 1.200.000đ/xe/tháng) là giả định demo cần PO/nhóm xác nhận, không phải biểu phí chính thức. | Phí nền có căn cứ slide; mức mở rộng, ngày chốt nhân khẩu và cách xử lý thay đổi cư trú cần xác nhận trước khi M3 hiện thực |
| Điện/nước | Không chốt số cố định; dùng đơn giá cấu hình theo biểu giá áp dụng cho từng kỳ ghi chỉ số. | M2/M3 thống nhất cách lưu cấu hình và xác nhận biểu giá trước khi tính tiền |
| Cổng cư dân, QR, cổng thanh toán | Không nằm trong nền M1; không giả định đã tích hợp.                                                                                                                                                                                               | Ngoài phạm vi hiện tại/chưa quyết định                                                                                                |

### 2.4 Đối chiếu slide môn học với deliverable M1

Các trang slide được trích dưới đây đã được đối chiếu trực tiếp ngày 03/12/2026 từ file nguồn trên máy; file gốc vẫn không nằm trong repo/Library. Slide không mặc nhiên quyết định mọi chi tiết mở rộng trong kế hoạch hiện tại. M1 chịu trách nhiệm nền ứng dụng, xác thực, hợp đồng lỗi và kiểm thử tích hợp, không thay thế SRS đầy đủ hay deliverable nghiệp vụ của M2–M5.


| Nguồn / vị trí                                           | Yêu cầu hoặc phương pháp được nêu                                                                                                                 | Đối chiếu với M1 và phần còn lại                                                                                                                                                                                                                              |
| ----------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `IT3180_Pr05_Prj-C6-P1_final.pdf`, PDF p.6–7 | Phần 6 nêu 6.000đ/nhân khẩu/tháng, thu phí vệ sinh mỗi năm một lần; đóng góp không có định mức; thống kê tổng tiền, số hộ nộp và chi tiết. Phần 7 nêu hai luồng quản lý hộ/người và thu phí/đóng góp. | Đây là quy trình/định mức nền của bài tập. Mức diện tích/xe trong kế hoạch là mở rộng riêng, cần PO/nhóm xác nhận. |
| Cùng tài liệu, PDF p.15–18 | SRS có mục đích/phạm vi/thuật ngữ/tài liệu tham khảo, tổng quan/quy trình, chức năng, phi chức năng/ràng buộc; cần xác định tác nhân/use case/luồng. | Đã dùng làm cấu trúc cho [SRS T03](../docs/T03-SRS-Blue-Moon.md); tài liệu M1 không thay thế SRS toàn sản phẩm. |
| `IT3180_Pr06_Prj-C6-P2_final.pdf`, PDF p.8–10, 15–18, 20 | Kế toán là tác nhân thu phí; use case gồm đăng nhập, quản lý khoản thu/đợt thu, thống kê/tra cứu; đặc tả minh họa luồng chính/thay thế/hậu điều kiện và swimlane kế toán/hệ thống. | Đã dùng làm tham chiếu cho use case/luồng; không coi sơ đồ ví dụ là quy định công nghệ hoặc chính sách thanh toán Blue Moon. |

### 2.5 Báo cáo nhóm và sản phẩm mẫu được nhắc trong ghi chú

Các trang/đoạn được trích dưới đây đã được đọc trực tiếp ngày 03/12/2026 từ file ngoài repo. Đây là ví dụ tham khảo, không phải nguồn yêu cầu hoặc bằng chứng đã đọc toàn bộ tài liệu; không dùng nội dung/đơn giá/kết quả của nhóm khác làm đặc tả Blue Moon.


| Tài liệu / vị trí cụ thể                                                                                                             | Điểm hữu ích và giới hạn áp dụng                                                                                                                                                                                                                                                                                                                                                                                               |
| ------------------------------------------------------------------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `BaoCaoAssignmentNhom9.docx`, §3.1.5; §3.3.1–3.3.4; §3.5.1–3.5.5 | Có phân công, DoD, roadmap, mục tiêu Sprint và backlog/board, hữu ích để buộc mỗi đầu việc có owner và bằng chứng nghiệm thu. Đây là báo cáo bài tập về quy trình của nhóm 9, không phải đề bài sản phẩm; các mức 10.000đ/m² và 7.000đ/m² ở §3.1.5 là giả định của họ, không phải yêu cầu slide. Mô hình 10 tuần/5 Sprint không thể bê nguyên vào kế hoạch 10 ngày. |
| `[studocu.com] - BÁO CÁO BÀI TẬP LỚN MÔN NHẬP MÔN CÔNG NGHỆ PHẦN MỀM - BLUEMOON.pdf`, tr.7, 13, 59, 62 | Phân công vai trò và risk plan giúp làm rõ ownership/rủi ro; phần test nêu các loại kiểm thử và ví dụ nhánh tính phí. Tận dụng cách tách test theo mục tiêu, nhưng không nhập đơn giá, phạm vi hay kết quả test của báo cáo đó vào M1.                                                                                                                                                         |
| `[studocu.com] - Báo cáo BTL KTPM - Hệ thống Quản lý và Thu phí Chung cư Blue Moon.pdf`, tr.3–4, 56–63             | Mục lục có liên kết lỗi “Error! Bookmark not defined”, trong khi các bảng test nằm ở phần sau. Bài học là kiểm tra mục lục/link sau khi biên tập và kiểm tra tài liệu cuối; bảng test được báo cáo không tự chứng minh có thể tái chạy trong repo này.                                                                                                                                          |
| `[studocu.com] - Báo cáo Bài Tập Lớn IT3180 - Phần Mềm Quản Lý Chung Cư BlueMoon.pdf`, tr.46, 83–84, 97–98   | Có mô tả kiến trúc 3 tầng, ca kiểm thử đăng nhập và tổng kết 22 kịch bản E2E; đây là gợi ý tốt để nối kiến trúc với test case. Phạm vi cổng cư dân/thanh toán trực tuyến rộng hơn M1; số liệu/kết quả trong mẫu không phải kết quả đã chạy của repo hiện tại.                                                                                                                       |
| `[studocu.com] - Quản Lý Thu Phí Chung Cư BlueMoon - Nhóm 4 - Môn BTL 149468.pdf`, tr.118–125                                 | Bảng test có cả trạng thái`FAIL`. Ghi nhận lỗi/thất bại rõ ràng hữu ích hơn báo cáo chỉ có kết quả xanh; tuy nhiên mọi lỗi còn mở phải có owner và không được đánh dấu nghiệm thu xong. Không sao chép kết quả/đơn giá của nhóm khác.                                                                                                                                                     |

**Áp dụng vào M1:** duy trì chuỗi yêu cầu → tiêu chí nghiệm thu → endpoint/implementation → test; ghi rõ môi trường và lệnh chạy; giữ thất bại/blocker trong log cho tới khi giải quyết; kiểm tra liên kết/tài liệu trước khi publish. Báo cáo nhóm 9 mô tả Daily Scrum theo ba câu hỏi và phân vai PO/SM riêng (§3.3); đó là cách làm của nhóm ấy, không phải bắt buộc theo Scrum Guide. Nhóm hiện tại đang để một người kiêm PO+SM; đây là quyết định tổ chức nội bộ, không biến Daily Scrum thành buổi báo cáo cho người này. Theo Scrum Guide, Developers dùng Daily Scrum để kiểm tra tiến độ hướng tới Sprint Goal và điều chỉnh kế hoạch; format thuộc quyền Developers.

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


| Method / path              | Mục đích                                           | Xác thực / quyền                                     | Kết quả chính                                                                                    |
| -------------------------- | ----------------------------------------------------- | ------------------------------------------------------- | --------------------------------------------------------------------------------------------------- |
| `GET /api/v1/auth/csrf`    | Khởi tạo/lấy token CSRF cho SPA                    | Công khai; chỉ đọc                                  | `200`, tên header/token; cookie `XSRF-TOKEN`                                                       |
| `POST /api/v1/auth/login`  | Đăng nhập bằng username/password                  | Công khai nhưng bắt buộc CSRF                       | `200`, thông tin user/role; cookie session HttpOnly; lỗi thông tin đăng nhập trả chung `401` |
| `GET /api/v1/auth/me`      | Lấy người dùng/role phiên hiện tại             | Đã đăng nhập                                       | `200` user an toàn; chưa đăng nhập `401`                                                       |
| `POST /api/v1/auth/logout` | Kết thúc session                                    | Đã đăng nhập, CSRF hợp lệ                        | `204`; session bị vô hiệu hóa                                                                   |
| `GET /api/v1/admin/users`  | Danh sách tài khoản, không bao gồm password hash | `ADMIN`                                                 | `200`                                                                                               |
| `POST /api/v1/admin/users` | Tạo tài khoản nghiệp vụ sau bootstrap            | `ADMIN`; chỉ role `ACCOUNTANT` trong phiên bản đầu | `201`; không trả password/hash; username trùng `409`                                             |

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


| HTTP  | Dùng khi                                                                 | Ví dụ code                                                                           |
| ----- | ------------------------------------------------------------------------- | -------------------------------------------------------------------------------------- |
| `400` | JSON sai định dạng, validate thất bại                                | `VALIDATION_FAILED`, `MALFORMED_REQUEST`                                               |
| `401` | Chưa đăng nhập / thông tin đăng nhập không hợp lệ              | `UNAUTHENTICATED`, `INVALID_CREDENTIALS` (detail không phân biệt username/password) |
| `403` | Đã đăng nhập nhưng role không được phép, hoặc CSRF thiếu/sai | `FORBIDDEN`, `CSRF_INVALID`                                                            |
| `404` | Tài nguyên/route không tồn tại                                       | `NOT_FOUND`                                                                            |
| `409` | Trùng username hoặc xung đột trạng thái                             | `RESOURCE_CONFLICT`                                                                    |
| `5xx` | Lỗi bất ngờ phía server                                               | `INTERNAL_ERROR`; response không lộ chi tiết triển khai                            |

M2–M5 giữ cùng cấu trúc, thống nhất `code` trước khi tích hợp; không tự tạo format riêng cho validation/auth. Nếu thay đổi contract, owner cập nhật tài liệu và test trước khi UI dùng.

## 4. Yêu cầu và tiêu chí nghiệm thu M1

Các tiêu chí dưới đây nối nhu cầu → yêu cầu → kiểm chứng. Trước khi code/test xong, trạng thái phải là **Chưa chạy/Chưa xác nhận**; chỉ cập nhật Pass khi có test/log thực tế.


| ID    | Yêu cầu / user story                                                                                                          | Tiêu chí nghiệm thu                                                                                                                                    | Bằng chứng / trạng thái                                                                                 |
| ----- | ------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------- |
| AC-01 | Với vai trò Developer, tôi muốn khởi chạy ứng dụng từ README để cả nhóm có môi trường tích hợp thống nhất. | Lệnh cài/build/run được ghi rõ; build sạch trên môi trường yêu cầu; không cần secret commit.                                               | Maven test và frontend lint/build đạt trên workspace; clean checkout và profile MySQL chưa xác nhận |
| AC-02 | Với vai trò ADMIN/ACCOUNTANT, tôi muốn đăng nhập an toàn để dùng đúng phần được phép.                         | Tài khoản chỉ có từ bootstrap/env hoặc tạo bởi ADMIN; mật khẩu không lưu plaintext; login đúng tạo phiên; sai thông tin trả`401` chung. | Đạt trong MockMvc; bootstrap không có credential mặc định                                            |
| AC-03 | Với vai trò người dùng, tôi muốn xem phiên và đăng xuất để biết ai đang dùng hệ thống và kết thúc phiên. | `/auth/me` trả username/role, không trả password/hash; logout hủy phiên; request tiếp theo không xác thực trả `401`.                            | Đạt trong MockMvc/session test                                                                            |
| AC-04 | Với vai trò kế toán, tôi chỉ muốn dùng API nghiệp vụ chứ không quản trị tài khoản.                              | `/admin/**` trả `403` cho `ACCOUNTANT`; ADMIN được phép qua security filter; API nghiệp vụ vẫn bắt buộc login.                                  | Đạt cho quyền`/admin/users`; API nghiệp vụ M2–M5 chưa có                                            |
| AC-05 | Với vai trò API client, tôi muốn lỗi cùng format để giao diện hiển thị nhất quán.                                  | Auth/validation/not-found/conflict có status và Problem Detail/code đúng; không lộ stack trace/secret.                                              | Đạt cho lỗi auth, validation và conflict đã kiểm thử; not-found chưa có test chuyên biệt        |
| AC-06 | Với vai trò ứng dụng SPA, tôi muốn request thay đổi dữ liệu chống CSRF.                                              | Endpoint CSRF cấp token; request ghi thiếu/sai token bị từ chối; request đúng token qua security filter.                                           | Đạt trong MockMvc cho POST quản trị và logout                                                          |
| AC-07 | Với vai trò M2–M5, tôi muốn hợp đồng ổn định để phát triển song song.                                            | Endpoint/role/request/response/error được review trước nối UI; mock ghi rõ là mock; không đánh dấu module chưa có là tích hợp.           | Contract M1 được ghi lại; review với owners M2–M5 còn chờ                                           |
| AC-08 | Với vai trò nhóm Scrum, tôi muốn biết hoàn thành dựa trên DoD chứ không theo cảm giác.                            | Task chỉ`Done` khi tích hợp, tiêu chí đạt, test chạy, review xong, tài liệu khớp.                                                              | Chưa xác nhận review nhóm/DoD liên module                                                              |

## 5. Quy trình Agile/Scrum áp dụng trong 10 ngày

### 5.1 Mục tiêu và trách nhiệm

- **Sprint Goal:** tạo web app Blue Moon có thể minh họa luồng quản lý dữ liệu và thu phí trong phạm vi đã chốt, có xác thực/phân quyền, tính/ghi nhận khoản thu và xem công nợ/thống kê.
- **PO:** người dùng đang kiêm PO; tiếp tục làm rõ yêu cầu và thứ tự Product Backlog, không xem việc sắp xếp backlog ban đầu là “xong PO”.
- **SM:** người dùng đồng thời kiêm SM; hỗ trợ nhóm hiểu Scrum, giữ sự kiện/timebox, khơi thông trở ngại và giúp nhóm tự quản lý. SM không phải quản lý giao việc hoặc người nhận báo cáo cá nhân.
- **Developers:** cả 5 thành viên cùng chịu trách nhiệm tạo Increment; tự lập/cập nhật Sprint Backlog, nhận/review việc và bảo đảm DoD. M1 là owner nền/tích hợp nhưng không làm thay các owner M2–M5.

PO và SM là hai accountabilities riêng trong Scrum; nhóm nhỏ này giao cả hai cho cùng một người theo quyết định hiện tại. Để giảm xung đột vai trò, thành viên khác có thể luân phiên hỗ trợ điều phối Daily Scrum/Retrospective; quyền quyết định ưu tiên vẫn thuộc PO và Developers tự quản lý cách làm.

### 5.2 Sự kiện và taskboard


| Sự kiện                                  | Cách áp dụng                                                                                  | Phân biệt với quy ước nhóm                                                                                      |
| ------------------------------------------ | ------------------------------------------------------------------------------------------------ | --------------------------------------------------------------------------------------------------------------------- |
| Sprint Planning – 01/12                   | Thống nhất giá trị, Sprint Goal, backlog ưu tiên và kế hoạch đủ để bắt đầu       | Developers lập Sprint Backlog; PO làm rõ/ordering                                                                  |
| Daily Scrum – mỗi ngày làm việc nhóm | Tối đa 15 phút; Developers kiểm tra tiến độ tới Sprint Goal và điều chỉnh kế hoạch | **Không** phải buổi báo cáo cho M1. PO/SM tham gia với tư cách Developer nếu trực tiếp làm Sprint Backlog |
| Sprint Review – 10/12                     | Demo Increment, trao đổi với stakeholder và điều chỉnh hướng Product Backlog            | Là sự kiện inspect/adapt sản phẩm, không phải chỉ đọc báo cáo                                             |
| Sprint Retrospective – sau Review         | Nhìn lại chất lượng/cách phối hợp, chọn cải tiến cụ thể có người theo dõi       | Không gộp thành đánh giá cá nhân                                                                              |
| Refinement                                 | Làm rõ, chia nhỏ, ước lượng/sắp lại backlog khi cần                                    | Scrum Guide không quy định đây là event bắt buộc riêng                                                       |

Taskboard nhóm chọn `To Do` / `In Progress` / `Blocked` / `Done`. Đây là quy ước hiển thị công việc, **không** phải các cột Scrum bắt buộc; tránh dùng đồng thời `Ready`, `Doing`, `Review` làm status tương đương. Task `Blocked` phải nêu dependency, người hỗ trợ và bước gỡ tiếp theo. Sprint Goal ổn định; phạm vi task có thể thương lượng lại với PO mà không gây nguy hiểm cho Sprint Goal.

**Nhịp cập nhật nhóm:** mỗi owner cập nhật taskboard/log khi có thay đổi đáng kể hoặc blocker; Daily Scrum dùng board làm căn cứ để Developers tự điều chỉnh. Nhật ký 01–10/12 trong báo cáo là bằng chứng quá trình của nhóm, không phải một quy định bắt buộc thêm của Scrum.

### 5.3 Definition of Done

Một task/story chỉ `Done` khi: code đã review và tích hợp; tiêu chí nghiệm thu đạt; kiểm thử liên quan chạy và có kết quả; lỗi ưu tiên cao được xử lý/ghi nhận; docs/API contract khớp implementation; không còn secret/dữ liệu thật trong source. Task chỉ chạy với mock phải ghi rõ mock và không tính là luồng demo end-to-end.

## 6. Thiết kế kiểm thử và trạng thái tích hợp

### 6.1 Chiến lược

1. **Unit:** service validation, bootstrap account, mapping authority, formatter/error mapping.
2. **Web/security integration:** MockMvc qua Spring Security filter với H2; login/session, CSRF, 401/403, role và Problem Detail.
3. **Contract:** endpoint JSON, status, cookie/header và shape lỗi; client không nhận password/hash.
4. **Build smoke:** backend Maven wrapper test/package và frontend install/build/test.
5. **Sau khi M2–M5 sẵn sàng:** test API-to-UI từng luồng trước, sau đó luồng end-to-end và regression; ghi version/commit của module liên quan.

### 6.2 Kịch bản tích hợp M1


| ID     | Kịch bản                                              | Kỳ vọng                                                                 | Trạng thái hiện tại                                                              |
| ------ | ------------------------------------------------------- | ------------------------------------------------------------------------- | ------------------------------------------------------------------------------------ |
| INT-01 | Lấy CSRF token rồi login với user hợp lệ           | `200`, phiên tạo, body chỉ có thông tin an toàn                     | Đạt                                                                                |
| INT-02 | Login sai username/password                             | `401`, cùng thông báo an toàn, không tiết lộ tài khoản tồn tại | Đạt                                                                                |
| INT-03 | Gọi`/auth/me` khi chưa đăng nhập/đã đăng nhập | Lần đầu`401`; sau login trả username và role                         | Đạt                                                                                |
| INT-04 | ACCOUNTANT gọi`/admin/users`                           | `403`; không nhận dữ liệu quản trị                                  | Đạt                                                                                |
| INT-05 | ADMIN tạo/liệt kê ACCOUNTANT; tạo trùng username   | `201`/`200`; response không chứa password/hash; trùng trả `409`       | Đạt                                                                                |
| INT-06 | Gọi thao tác POST thiếu CSRF hoặc logout            | Request bị từ chối/phiên bị hủy theo contract                       | Đạt                                                                                |
| INT-07 | Request field sai                                       | `400 application/problem+json`, `code` và field error ổn định         | Đạt; malformed JSON chưa có test chuyên biệt                                   |
| INT-08 | Chạy build/test trên repo sạch                       | Các lệnh trong README chạy được từ clean checkout                  | Chưa chạy clean checkout; Maven test và frontend lint/build đạt trên workspace |

### 6.3 Phụ thuộc và tích hợp liên module


| Module | Bàn giao cần chốt với M1                                                             | Trạng thái repo ngày 01/12      |
| ------ | ---------------------------------------------------------------------------------------- | ---------------------------------- |
| M2     | Schema/API căn hộ, cư dân, xe, chỉ số; status/error/role của endpoint             | Chưa có source; chưa tích hợp |
| M3     | API khoản thu/công nợ/thanh toán; yêu cầu chống tạo trùng và quyền cập nhật | Chưa có source; chưa tích hợp |
| M4     | Cùng-origin API client, hợp đồng CRUD và xử lý 401/403/Problem Detail             | Chưa có source; chưa tích hợp |
| M5     | API thu tiền/công nợ/thống kê; trạng thái thanh toán và contract lỗi           | Chưa có source; chưa tích hợp |

M1 cung cấp DTO/contract và khung kiểm thử; mỗi owner vẫn phải bổ sung test cho module mình. Không tạo success-shaped mock hoặc ghi “đã nối API” khi chưa có endpoint thực. Mock phía UI phải đặt ở adapter rõ ràng để thay bằng API thật, không trộn dữ liệu mẫu vào service production.

## 7. Nhật ký công việc M1

Chỉ ghi việc đã diễn ra và bằng chứng có thể kiểm tra; ô ngày tương lai để trống. Không ghi kết quả test trước khi chạy.


| Ngày      | Công việc và bằng chứng                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                        | Trạng thái / việc tiếp theo                                                                                                                                                                                                                                                                                            |
| ---------- | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| 01/12/2026 | Kiểm tra `origin/main`, README, báo cáo M1 và cây source; xác nhận repo ban đầu chỉ có tài liệu. Chọn stack dự thảo Spring Boot + React + TypeScript + MySQL để dựng nền; đối chiếu Scrum Guide, Agile Manifesto, tài liệu Spring/OWASP và RFC 9457. Tạo scaffold backend/frontend, đăng nhập session, role ADMIN/ACCOUNTANT, CSRF, Problem Detail, bootstrap admin qua môi trường, migration người dùng và shell UI đăng nhập. Thêm test MockMvc cho auth/role/CSRF/validation và password policy. Slide/báo cáo mẫu được nhắc trong ghi chú nhưng không có file nguồn để xác minh trực tiếp. | `cd backend && ./mvnw test -q`: 9 test đạt trên H2; `cd frontend && npm run lint && npm run build`: đạt. API login thực tế dùng `application/x-www-form-urlencoded`, không phải JSON. MySQL thật, clean checkout và tích hợp/review M2–M5 chưa xác nhận. |
| 02/12/2026 | Ghi chú ban đầu mô tả các mức phí diện tích/xe trong kế hoạch như đơn giá demo đã xác nhận. Rà soát T03 ngày 03/12 không tìm thấy xác nhận PO/nhóm cho các mức mở rộng này; slide môn học chỉ xác nhận phí vệ sinh nền. | Cập nhật T01 về `In Progress` trong kế hoạch; mức diện tích/xe chờ xác nhận, không dùng để tính tiền. |
| 03/12/2026 | Review M1 phát hiện race condition khi tạo username đồng thời; sửa xử lý unique conflict và bootstrap admin, thêm test cho conflict, bootstrap cạnh tranh và constraint khác. Đối chiếu slide môn học/báo cáo mẫu cho T03, tạo SRS/ERD/wireframe bản nháp và cập nhật trạng thái đơn giá mở rộng. Push thay đổi M1 lên branch `m1-app-auth-integration` tại commit `530bc62`. | `./backend/mvnw -f backend/pom.xml test -q`: 14/14 đạt trên H2; `cd frontend && npm ci && npm run lint && npm run build`: đạt. T02 hoàn tất trên branch; API/UI M2–M5 và MySQL thật chưa kiểm thử tích hợp. |
| 04/12/2026 |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |                                                                                                                                                                                                                                                                                                                            |
| 05/12/2026 |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |                                                                                                                                                                                                                                                                                                                            |
| 06/12/2026 |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |                                                                                                                                                                                                                                                                                                                            |
| 07/12/2026 |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |                                                                                                                                                                                                                                                                                                                            |
| 08/12/2026 |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |                                                                                                                                                                                                                                                                                                                            |
| 09/12/2026 |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |                                                                                                                                                                                                                                                                                                                            |
| 10/12/2026 |                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                     |                                                                                                                                                                                                                                                                                                                            |

### Test run log


| Thời điểm | Lệnh / môi trường                                                     | Kết quả thật                                                                                                                                                            | Commit / evidence                                                                                                                                 |
| ------------ | ------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------- |
| 01/12/2026   | `cd backend && ./mvnw test -q` · Java 17 · H2 + Flyway                  | Đạt: 9/9 test; auth/session, role, CSRF, Problem Detail validation/conflict, tạo/liệt kê tài khoản không lộ password/hash và password policy. MySQL chưa chạy. | `backend/target/surefire-reports/`; commit code [`5f96794`](https://github.com/heckervns1/Bluemoon-software_engineering_project/commit/5f96794)   |
| 01/12/2026   | `cd frontend && npm run lint && npm run build` · Node/npm tại workspace | Đạt: oxlint và TypeScript/Vite production build.                                                                                                                        | Build tạo`frontend/dist/` (ignored); commit code [`5f96794`](https://github.com/heckervns1/Bluemoon-software_engineering_project/commit/5f96794) |
| 03/12/2026   | `./backend/mvnw -f backend/pom.xml test -q` · Java 17 · H2 + Flyway | Đạt: 14/14 test; bao gồm unique conflict khi insert cạnh tranh, không ánh xạ constraint khác thành duplicate, bootstrap admin cạnh tranh và xác minh constraint name thực tế H2. | Commit [`530bc62`](https://github.com/heckervns1/Bluemoon-software_engineering_project/commit/530bc62) |
| 03/12/2026   | `cd frontend && npm ci && npm run lint && npm run build` · Node/npm | Đạt: oxlint, TypeScript check và Vite production build. | Build tạo `frontend/dist/` (ignored); source frontend không đổi |

### Open risks / blockers


| Rủi ro hoặc quyết định                                                                                                                                                                                                    | Tác động                                                                                                        | Owner / cách xử lý                                                                                                                                                   | Trạng thái                                         |
| ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ | ------------------------------------------------------------------------------------------------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------------------------------------- |
| Mức diện tích/xe trong kế hoạch là giả định demo chưa được PO/nhóm xác nhận; slide nguồn đã được kiểm tra | Có thể bị hiểu nhầm là yêu cầu chính thức hoặc dùng sai cho nghiệp vụ thật | Giữ cấu hình thay vì hard-code; PO/nhóm xác nhận trước khi M3 dùng để tính; xem [SRS T03](../docs/T03-SRS-Blue-Moon.md) | Open — chờ xác nhận mức mở rộng |
| Điện/nước chưa có đơn giá số cụ thể | Không thể tính tiền đúng nếu thiếu biểu giá của kỳ | M2/M3 lưu đơn giá cấu hình theo kỳ; PO cung cấp/duyệt biểu giá trước khi tính tiền | Open – chờ biểu giá |
| Stack Spring Boot/React/MySQL là giả định triển khai của bản nháp | Thành viên có thể không chạy được môi trường | PO/nhóm xác nhận stack và thử setup trên máy thành viên | Open |
| MySQL chưa có trong môi trường hiện tại                                                                                                                                                                                 | Chưa test driver/migration MySQL thật                                                                            | Dùng H2 cho test; cần chạy MySQL profile trước demo                                                                                                                | Open                                                 |
| Tạo username đồng thời có thể vi phạm unique constraint; bootstrap admin có thể gặp cùng race | API có thể trả 500; một instance có thể fail startup | Flush insert, chỉ ánh xạ constraint username thành conflict; bootstrap đọc lại tài khoản thắng race và kiểm tra role | Đã sửa và review; 14 test H2 đạt, MySQL cần xác minh |
| M2–M5 chưa có API/UI để tích hợp                                                                                                                                                                                        | Không thể xác nhận end-to-end                                                                                  | Mỗi owner chốt contract và bàn giao theo taskboard; M1 chạy regression khi đủ module                                                                             | Blocked – phụ thuộc T04–T07                      |
| Chưa có rate limit/lockout cho đăng nhập                                                                                                                                                                                  | Không có biện pháp giảm tốc độ thử mật khẩu trong phạm vi M1 hiện tại                                | M1/nhóm đánh giá yêu cầu triển khai phù hợp trước khi đưa môi trường thật ra Internet; giữ thông báo đăng nhập chung để không lộ tài khoản | Open – cần quyết định trước production        |

## 8. Tài liệu tham khảo và khả năng truy cập

**Nguồn web phương pháp/stack/security đã đối chiếu ngày 01/12/2026**

1. **The Scrum Guide 2020**, Ken Schwaber & Jeff Sutherland: https://scrumguides.org/scrum-guide.html — trang chính thức đã mở; đối chiếu *Scrum Team*, *Accountabilities*, *Daily Scrum*, *Sprint Review*, *Sprint Retrospective*, *Sprint Backlog*. Căn cứ để phân biệt Daily Scrum của Developers với họp báo cáo, cũng như phân biệt role/accountability và board tùy biến.
2. **Manifesto for Agile Software Development:** https://agilemanifesto.org/ — trang chính thức đã mở; các giá trị về working software, collaboration và responding to change dùng làm nguyên tắc, không xem Agile là danh sách nghi thức.
3. **Spring Boot System Requirements:** https://docs.spring.io/spring-boot/system-requirements.html — trang chính thức đã mở; nêu Spring Boot 4.2.0 yêu cầu ít nhất Java 17; Java 17 có trên workspace. Mốc version/cấu hình thực tế sẽ được ghi lại sau khi scaffold.
4. **Spring Boot – Testing Spring Boot Applications:** https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html — trang chính thức đã mở; `@SpringBootTest`/MockMvc để kiểm thử Spring context và HTTP filter mà không cần server ngoài.
5. **Spring Security – PasswordEncoder:** https://docs.spring.io/spring-security/reference/servlet/authentication/passwords/password-encoder.html — nội dung được xác nhận từ kết quả tìm kiếm trang chính thức khi tải trực tiếp gặp lỗi kết nối; dùng PasswordEncoder một chiều, không lưu plaintext.
6. **Spring Security – CSRF:** https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html — trang chính thức đã mở; CSRF bảo vệ unsafe methods, cookie/header token là lựa chọn cho JavaScript SPA; không tắt CSRF chỉ để làm API dễ gọi.
7. **Spring Framework – Error Responses:** https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html — nội dung trang chính thức được xác nhận qua tìm kiếm khi tải trực tiếp gặp lỗi kết nối; Spring `ProblemDetail` hỗ trợ RFC 9457 và `application/problem+json`.
8. **OWASP REST Security Cheat Sheet:** https://cheatsheetseries.owasp.org/cheatsheets/REST_Security_Cheat_Sheet.html — trang chính thức đã mở; HTTPS cho credential/session/token, kiểm tra quyền ở từng endpoint, validate input và không đưa secret vào URL.
9. **OWASP Authentication Cheat Sheet:** https://cheatsheetseries.owasp.org/cheatsheets/Authentication_Cheat_Sheet.html — nội dung được xác nhận từ kết quả tìm kiếm trang chính thức khi tải trực tiếp gặp lỗi kết nối; lỗi login nên tránh tiết lộ username có tồn tại và cần kiểm soát rủi ro đăng nhập.
10. **Spring Initializr:** https://start.spring.io/ — metadata được truy vấn ngày 01/12/2026; scaffold ban đầu tạo tọa độ Maven `4.2.0.RELEASE` không resolve được từ Maven Central. Đã sửa POM sang `4.2.0`, xác minh tải dependency và chạy test thành công với Java 17.
11. **RFC 9457 – Problem Details for HTTP APIs:** https://www.rfc-editor.org/rfc/rfc9457.html — nội dung chuẩn IETF được xác nhận qua kết quả tìm kiếm trang chính thức; chuẩn hóa representation lỗi HTTP, không dùng `detail` để lộ thông tin triển khai/secret.

**Slide và báo cáo mẫu được nhắc trong ghi chú ngày 01/12/2026 (chưa xác minh file gốc)**

- Các file nguồn ở §2.4–§2.5 được đọc tại các trang/đoạn trích dẫn ngày 03/12/2026, nhưng không được thêm vào repo/Library. Chỉ các trang/đoạn ghi cụ thể đã được kiểm tra; ví dụ cũ không phải yêu cầu Blue Moon.

## 9. Kết luận và phần còn lại

M1 có scaffold Spring Boot/React, đăng nhập session, phân quyền nền, CSRF, hợp đồng lỗi và bootstrap admin qua môi trường. Review đã phát hiện, sửa race condition khi tạo username; branch `m1-app-auth-integration` đã push tại commit `530bc62`. Backend đạt 14/14 test trên H2; frontend lint/build đạt. **T02 Done trên branch**; tích hợp end-to-end với M2–M5 và kiểm thử MySQL thật chưa xác nhận, không đồng nghĩa toàn bộ Sprint Goal đã hoàn thành. Slide môn học p.6 đã được đối chiếu và nêu khoản vệ sinh 6.000đ/người/tháng thu một lần/năm. Các đơn giá mở rộng diện tích/xe trong kế hoạch chưa được xác nhận; điện/nước cần biểu giá theo kỳ. SRS/ERD/wireframe và các quyết định mở được theo dõi trong tài liệu T03.
