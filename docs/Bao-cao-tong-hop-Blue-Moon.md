# Báo cáo tổng hợp bài tập lớn — Hệ thống quản lý chung cư và thu phí Blue Moon

> **Học phần:** Nhập môn Công nghệ Phần mềm (IT3180)
> **Đề tài:** Xây dựng Web app quản lý căn hộ, cư dân và thu phí chung cư Blue Moon (MVP)
> **Ngày hoàn thiện tích hợp:** 13/12/2026
> **Nhóm thực hiện:** 5 thành viên (M1–M5)

---

## 1. Giới thiệu đề tài

### 1.1 Bài toán và mục tiêu
Tại chung cư Blue Moon, việc quản lý hồ sơ căn hộ, chủ sở hữu, hộ cư trú, phương tiện, chỉ số điện/nước và theo dõi thu phí/công nợ bằng sổ sách hoặc bảng tính rời rạc dễ sai sót, khó đối chiếu lịch sử khi cư dân chuyển đến/chuyển đi hoặc khi thay đổi biểu giá.

Mục tiêu của dự án là xây dựng một **ứng dụng web MVP nội bộ** giúp Ban quản trị và kế toán:
- Quản lý tập trung căn hộ, quan hệ sở hữu (giữ lịch sử chuyển chủ), hộ cư trú, nhân khẩu, phương tiện đăng ký và chỉ số điện/nước.
- Cấu hình đơn giá có hiệu lực theo thời gian, tạo kỳ thu và tự động tính toán khoản phải thu theo nhiều căn cứ tính phí (lưu snapshot bất biến).
- Ghi nhận thanh toán chính xác 100% số dư qua một kênh QR duy nhất (kế toán xác nhận thủ công), theo dõi công nợ và thống kê/xuất báo cáo theo kỳ.

### 1.2 Phạm vi MVP và ngoài phạm vi
- **Trong phạm vi MVP:** Đăng nhập/đăng xuất và phân quyền `ADMIN`/`ACCOUNTANT` ở phía server; quản lý căn hộ, chủ sở hữu, hộ cư trú, cư dân, xe đăng ký, chỉ số điện/nước; khai báo biểu giá & kỳ thu; tính phí vệ sinh năm, dịch vụ, quản lý, gửi xe, điện/nước và đóng góp tự nguyện; xác nhận thanh toán thủ công qua 1 kênh `STATIC_QR`; thống kê công nợ theo kỳ và xuất file Excel (`.xlsx`).
- **Ngoài phạm vi MVP ([SRS §2.2](T03-SRS-Blue-Moon.md#22-ngoài-phạm-vi-mvp)):** Cổng tự phục vụ/tài khoản cho cư dân, ứng dụng di động, thông báo SMS/email, tích hợp API ngân hàng/đối soát giao dịch tự động, hóa đơn điện tử và biểu giá điện/nước bậc thang.

### 1.3 Các bên liên quan và tác nhân trực tiếp
- **Trưởng Ban quản trị / Quản trị viên (`ADMIN`):** Quản lý tài khoản nội bộ (`/api/v1/admin/users`), quản lý dữ liệu căn hộ, chủ sở hữu, hộ cư trú, nhân khẩu, phương tiện, chỉ số tiện ích; cấu hình đơn giá, tạo kỳ thu, lập khoản phải thu, đóng kỳ thu và xem thống kê/xuất báo cáo.
- **Kế toán (`ACCOUNTANT`):** Xem dữ liệu căn hộ/chủ sở hữu/hộ/cư dân/xe; nhập và sửa chỉ số điện/nước (FR-06); tạo kỳ thu, cấu hình đơn giá, ghi nhận thanh toán QR đúng 100% số dư và xem thống kê công nợ. Không được truy cập `/api/v1/admin/**` hoặc thay đổi hồ sơ căn hộ/cư dân/xe.
- **Cư dân / Chủ căn hộ:** Bên liên quan và người nộp phí; không có tài khoản đăng nhập trong bản MVP.

---

## 2. Quy trình phát triển và phân công công việc

### 2.1 Áp dụng Agile/Scrum rút gọn
Nhóm vận hành theo 1 Sprint MVP với đầy đủ các quy ước:
- **Vai trò:** Nhóm trưởng (M1) kiêm Product Owner (PO) và Scrum Master (SM); cả 5 thành viên là Developers trực tiếp code, kiểm thử và viết tài liệu cho module của mình.
- **Taskboard thống nhất 4 trạng thái:** `To Do`, `In Progress`, `Blocked` (luôn ghi rõ task phụ thuộc), `Done` (chỉ chuyển khi đạt Definition of Done: code tích hợp chạy được, test pass, review xong và tài liệu khớp implementation).
- **Phát triển song song theo contract:** M1 chốt khung ứng dụng, xác thực, định dạng lỗi RFC 9457 và API contract ban đầu ở T02; cả nhóm chốt SRS/ERD/Wireframe ở T03; sau đó M2, M3, M4 và M5 triển khai song song trên các nhánh độc lập trước khi M1 rà soát và tích hợp ở T08–T09.

### 2.2 Bảng phân công thành viên

| Mã | MSSV | Thành viên | Module chính | Báo cáo cá nhân |
|---|---|---|---|---|
| **M1** (Nhóm trưởng) | 202416859 | Trương Đỗ Quốc Anh | Khung ứng dụng full-stack, xác thực/phân quyền, xử lý lỗi chuẩn, điều phối & tích hợp T08–T10 | [M1-khung-ung-dung-tich-hop.md](../reports/M1-khung-ung-dung-tich-hop.md) |
| **M2** | 202417085 | Lê Quốc Vững | Thiết kế DDL/ERD 14 bảng & 6 nhóm API căn hộ, chủ sở hữu, hộ/cư dân, xe, chỉ số điện/nước | [M2-du-lieu-va-api.md](../reports/M2-du-lieu-va-api.md) |
| **M3** | 202417049 | Phạm Quỳnh Trang | Engine tính phí 5 căn cứ, snapshot đơn giá, chống trùng vệ sinh năm, API công nợ & thanh toán QR | [M3-tinh-phi-cong-no-thanh-toan.md](../reports/M3-tinh-phi-cong-no-thanh-toan.md) |
| **M4** | 202416849 | Nguyễn Vũ Quỳnh Anh | Giao diện quản lý 4 tab (Căn hộ + Chủ sở hữu + bộ lọc, Cư dân/Hộ, Xe đăng ký, Chỉ số điện/nước) | [M4-giao-dien-quan-ly.md](../reports/M4-giao-dien-quan-ly.md) |
| **M5** | 202416993 | Nguyễn Thị Minh Ngọc | Giao diện 3 tab (Khoản thu & kỳ thu, Thanh toán QR, Công nợ & thống kê kèm xuất `.xlsx`), gộp nháp BE M2+M3 | [M5-giao-dien-thu-phi-thong-ke.md](../reports/M5-giao-dien-thu-phi-thong-ke.md) |

### 2.3 Tiến độ các hạng mục T01–T11
Toàn bộ các hạng mục từ **T01 đến T10** đã hoàn tất và tích hợp kiểm chứng (chi tiết bảng taskboard tại [Ke-hoach-10-ngay-Blue-Moon.md](Ke-hoach-10-ngay-Blue-Moon.md)); hạng mục **T11** sẵn sàng cho buổi thuyết trình demo và đóng gói nộp bài.

---

## 3. Đặc tả yêu cầu (SRS tóm tắt)

Đặc tả chi tiết được lưu tại [T03-SRS-Blue-Moon.md](T03-SRS-Blue-Moon.md). Các quy tắc nghiệp vụ cốt lõi đã được PO xác nhận và cài đặt kiểm chứng gồm:

- **BR-01 (Phí vệ sinh năm):** `6.000 VND/người/tháng`, thu gộp một lần mỗi năm là `72.000 VND/người/năm`, không tính prorata. Người chuyển đi được lập ngay; người mới đến được đưa vào đợt chạy từ ngày 28. Mỗi nhân khẩu chỉ bị tính tối đa 1 lần trong cùng năm tính phí (bảo đảm bằng khóa chính ghép `charge_residents(person_id, fee_type_id, billing_year)` dù chuyển căn hộ).
- **BR-02 & FR-14 (Đóng góp tự nguyện):** Không áp đơn giá bắt buộc chung; số tiền đóng góp được nhập riêng cho từng hộ theo từng đợt.
- **BR-03 (Đơn giá demo PO chốt cho MVP):** Dịch vụ `10.000 VND/m²/tháng`, Quản lý `7.000 VND/m²/tháng`, Xe máy `70.000 VND/xe/tháng`, Ô tô `1.200.000 VND/xe/tháng`. Tất cả lưu trong bảng cấu hình `fee_rates` có ngày hiệu lực, không hard-code và không phải biểu phí chính thức.
- **BR-04 & NFR-02 (Snapshot bất biến & tiền tệ số nguyên):** Tiền VND lưu kiểu `BIGINT` số nguyên (không dùng số thực). Khoản phải thu lưu cứng `quantity`, `unit_rate_snapshot_vnd` và `amount_due_vnd` tại thời điểm lập; thay đổi đơn giá về sau không làm thay đổi các khoản đã lập.
- **BR-05 & FR-06 (Điện/nước):** Tính theo `(chỉ số mới − chỉ số cũ) × đơn giá cấu hình theo kỳ`, yêu cầu `current_value >= previous_value`. `ACCOUNTANT` và `ADMIN` đều được ghi/sửa chỉ số khi kỳ chưa đóng (`CLOSED`).
- **BR-06 & AC-05 (Thanh toán 1 kênh QR duy nhất):** Chỉ chấp nhận phương thức `STATIC_QR` với số tiền khớp chính xác 100% số dư còn lại; từ chối trả thiếu, trả thừa, trả một phần hoặc phương thức khác. Kế toán xác nhận thủ công.
- **BR-08 & AC-10 (Sở hữu độc lập với cư trú):** Một căn hộ có tối đa một chủ sở hữu đang hoạt động (`active_to IS NULL`) tại một thời điểm; một người có thể đồng thời sở hữu nhiều căn hộ. Chuyển chủ bằng cách kết thúc liên kết cũ và tạo liên kết mới, giữ nguyên toàn bộ lịch sử.

---

## 4. Phân tích và thiết kế hệ thống

### 4.1 Kiến trúc tổng thể và bảo mật (M1)
```mermaid
flowchart LR
    Browser["Trình duyệt (React 19 + TS + Vite)"]
    Proxy["Vite Proxy / Same-Origin (/api/v1)"]
    Sec["Spring Security (Session Cookie HttpOnly + CSRF + @PreAuthorize)"]
    Ctrl["REST Controllers (Auth, M2 Data, M3/M5 Billing)"]
    Svc["Service Layer & Fee Engine"]
    DB[("PostgreSQL (Triển khai) / H2 2.5 (Dev & Test) + Flyway V1, V2")]

    Browser --> Proxy --> Sec --> Ctrl --> Svc --> DB
```

- **Xác thực & CSRF:** Dùng phiên phía server với cookie `JSESSIONID` (`HttpOnly`, `SameSite=Lax`, `Secure` qua HTTPS) thay vì lưu token ở `localStorage`. Các thao tác ghi (`POST/PUT/PATCH`) bắt buộc kèm CSRF cookie `XSRF-TOKEN` và header `X-XSRF-TOKEN` cấp từ `GET /api/v1/auth/csrf`.
- **Quản lý mật khẩu & bootstrap:** Mật khẩu băm một chiều bằng `BCryptPasswordEncoder(12)` kèm kiểm tra giới hạn 72 byte UTF-8. Không lưu credential mặc định trong Git; tài khoản `ADMIN` đầu tiên được khởi tạo qua biến môi trường `BLUEMOON_ADMIN_USERNAME` và `BLUEMOON_ADMIN_PASSWORD`.
- **Chuẩn lỗi thống nhất:** Toàn bộ lỗi validation (`400`), chưa đăng nhập (`401`), sai quyền/CSRF (`403`), không tìm thấy (`404`), xung đột nghiệp vụ (`409`) và lỗi server (`500`) đều trả về `application/problem+json` (RFC 9457) với mã lỗi `code` ổn định và `fieldErrors`.

### 4.2 Luồng nghiệp vụ đầu-cuối
```mermaid
sequenceDiagram
    actor Admin as Quản trị viên (ADMIN)
    actor Acc as Kế toán (ACCOUNTANT)
    participant FE as Web App (M4 + M5)
    participant BE as Spring Boot API (M1 + M2 + M3)

    Admin->>FE: Đăng nhập (CSRF + Session Cookie)
    Admin->>BE: Tạo tài khoản ACCOUNTANT (/admin/users)
    Admin->>BE: Tạo Căn hộ, Chủ sở hữu, Hộ, Cư dân, Xe
    Acc->>FE: Đăng nhập với vai trò Kế toán
    Acc->>BE: Cấu hình đơn giá & Tạo kỳ thu (/fee-rates, /billing-periods)
    Acc->>BE: Ghi nhận chỉ số điện/nước (/meter-readings)
    Admin->>BE: Lập khoản phải thu snapshot (/billing-periods/{id}/generate-charges)
    Acc->>BE: Xác nhận thanh toán đúng 100% qua STATIC_QR (/payments)
    Acc->>BE: Xem công nợ, thống kê kỳ (/summary) & xuất Excel (.xlsx)
    Admin->>BE: Đóng kỳ thu (/billing-periods/{id}/close)
```

### 4.3 Thiết kế cơ sở dữ liệu (ERD)
Mô hình dữ liệu chi tiết được đặc tả tại [ERD-Blue-Moon.md](ERD-Blue-Moon.md) và triển khai thống nhất qua 2 bản Flyway migration:
- `V1__create_app_users.sql`: bảng `app_users` (tài khoản và vai trò `ADMIN`/`ACCOUNTANT`).
- `V2__blue_moon_schema.sql`: 14 bảng nghiệp vụ (`apartments`, `persons`, `apartment_owners`, `households`, `household_residents`, `vehicles`, `fee_types`, `fee_rates`, `billing_periods`, `meter_readings`, `charges`, `charge_residents`, `payments`, `payment_allocations`), 6 index tra cứu cốt lõi, khóa ngoại `ON DELETE RESTRICT` bảo vệ lịch sử, cùng dữ liệu seed 7 loại khoản thu và 5 đơn giá demo đã được PO xác nhận.

Sơ đồ ERD do M2 tổng hợp được lưu tại [blue-moon-erd.png](../backend/src/main/resources/db/ERD%20image/blue-moon-erd.png).

### 4.4 Thiết kế giao diện (M4 + M5)
Dựa trên [Wireframe-MVP-Blue-Moon.md](Wireframe-MVP-Blue-Moon.md), nhóm thống nhất giao diện một ứng dụng duy nhất sau khi đăng nhập gồm **7 tab chức năng** dùng chung hệ thống kiểu CSS (`App.css`, `management.css`, `billing.css`) và component dùng chung (`StateBlock`, `Field`, `useLoad`):
1. **Căn hộ (M4):** Danh sách kèm cột Chủ sở hữu, Hộ hiện tại, Số cư dân; lọc theo từ khóa, Tòa và Trạng thái; thêm/sửa/ngừng/kích hoạt lại căn hộ; panel xem lịch sử và chuyển Chủ sở hữu.
2. **Cư dân (M4):** Quản lý nhân khẩu, tạo hộ theo căn hộ, thêm cư dân vào hộ, kết thúc cư trú (giữ lịch sử) hoặc chuyển cư dân sang căn hộ khác.
3. **Xe đăng ký (M4):** Đăng ký xe (`MOTORBIKE`/`CAR`), chuẩn hóa biển số, tìm kiếm, cập nhật và ngừng đăng ký.
4. **Chỉ số điện/nước (M4):** Chọn kỳ thu & loại chỉ số (Điện `kWh` / Nước `m³`), tự động gợi ý chỉ số cũ từ kỳ trước, tính lượng tiêu thụ tức thời; mở quyền nhập/sửa cho cả `ADMIN` và `ACCOUNTANT`.
5. **Khoản thu & kỳ thu (M5):** Xem/cấu hình đơn giá theo thời gian, tạo kỳ thu, đóng kỳ thu (`ADMIN`), lập khoản phải thu (hỗ trợ `runDate` ngày 28 và đóng góp tự nguyện theo hộ), hiển thị cảnh báo hộ bị bỏ qua.
6. **Thanh toán (M5):** Tra cứu khoản còn nợ theo kỳ, hộp thoại xác nhận thu tiền qua `STATIC_QR` với ô số dư chỉ đọc (= 100% số dư) và checkbox xác nhận thủ công.
7. **Công nợ & thống kê (M5):** Tổng hợp tổng phải thu, tổng đã thu, dư nợ, số hộ đã hoàn tất, đối chiếu tổng theo kỳ và xuất báo cáo Excel `.xlsx` (`xlsx.ts`).

---

## 5. Hiện thực hệ thống

### 5.1 Công nghệ sử dụng
- **Backend:** Java 17, Spring Boot 4.2.0, Spring Security, Spring Data JPA/Hibernate 7, Flyway, PostgreSQL Driver (`postgresql` profile), H2 2.5 (dev/test).
- **Frontend:** React 19.3, TypeScript, Vite 8.4, Oxlint, CSS thuần (không phụ thuộc thư viện UI ngoài).

### 5.2 Cấu trúc mã nguồn sau tích hợp
- `backend/src/main/java/vn/bluemoon/api/`:
  - `auth/`, `security/`, `common/`: xác thực, quản trị user, CSRF, phân quyền, `ApiExceptionHandler` (M1).
  - `apartment/`, `resident/owner/`, `resident/person/`, `resident/household/`, `vehicle/`, `meter/`: 6 nhóm CRUD dữ liệu (M2 + bổ sung `GET /api/v1/apartment-owners` khi tích hợp).
  - `billing/`: `domain/`, `dto/`, `repository/`, `service/FeeBillingService.java`, `web/BillingController.java` (M3 + bổ sung `GET /fee-rates`, `GET /billing-periods`, `POST /billing-periods/{id}/close` từ M5).
- `frontend/src/`:
  - `App.tsx`, `api.ts`: khung đăng nhập, CSRF client, kiểu dữ liệu & hàm gọi API M1/M2.
  - `management/`: `Management.tsx` (khung 7 tab + `CanEditContext`), `ApartmentsView.tsx`, `ResidentsView.tsx`, `VehiclesView.tsx`, `MeterReadingsView.tsx`, `ui.tsx`, `mock.ts`, `client.ts`.
  - `billing/`: `PeriodsView.tsx`, `PaymentsView.tsx`, `ReportView.tsx`, `billingApi.ts`, `shared.tsx`, `xlsx.ts`, `billing.css`.

### 5.3 Hướng dẫn chạy nhanh để demo
Xem chi tiết tại [README.md](../README.md):
1. Chạy backend: `cd backend && BLUEMOON_ADMIN_USERNAME=admin BLUEMOON_ADMIN_PASSWORD='<mat-khau-tu-12-ky-tu>' ./mvnw spring-boot:run`
2. Chạy frontend: `cd frontend && npm ci && npm run dev` (mở trình duyệt tại URL Vite hiển thị; Vite tự proxy `/api` sang `http://localhost:8080`).

---

## 6. Kiểm thử và kết quả hồi quy (T09)

### 6.1 Kết quả chạy kiểm thử tự động thực tế (13/12/2026)

| Hạng mục kiểm thử | Lệnh thực thi | Kết quả thật | Phạm vi bao phủ |
|---|---|---|---|
| **Backend Unit & Security (M1)** | `cd backend && ./mvnw test` | **Pass 14/14** (`BluemoonApiApplicationTests`: 10, `BootstrapAdminTests`: 2, `AppUserServiceTests`: 2) | Auth session, CSRF, BCrypt 72-byte policy, RBAC `/admin/users`, duplicate username race, RFC 9457 |
| **Backend DB Schema (M2)** | `cd backend && ./mvnw test` | **Pass 4/4** (`M2DatabaseSchemaIntegrationTest`) | 14 bảng, 6 index, ràng buộc `CHECK`/`UNIQUE`, `ON DELETE RESTRICT` |
| **Backend API dữ liệu (M2)** | `cd backend && ./mvnw test` | **Pass 10/10** (`M2ApiIntegrationTest`) | CRUD căn hộ, nhân khẩu, chủ sở hữu, hộ/cư dân, chuẩn hóa biển số xe, chỉ số điện/nước & phân quyền |
| **Backend Engine phí & Thanh toán (M3 + M5)** | `cd backend && ./mvnw test` | **Pass 7/7** (`M3BillingAndPaymentTests`) | `FEE-01..05`, `PAY-01..03` (vệ sinh ngày 28/chống trùng năm, snapshot, xe, điện/nước, đóng góp, `STATIC_QR`, đóng kỳ `CLOSED`) |
| **Backend End-to-End tích hợp (T08)** | `cd backend && ./mvnw test` | **Pass 1/1** (`T08EndToEndIntegrationTest`) | Luồng khép kín 15 bước: tạo `ACCOUNTANT` → căn hộ/chủ sở hữu (`GET /apartment-owners`, chuyển chủ) → hộ/cư dân/xe → `ACCOUNTANT` bị chặn admin/căn hộ nhưng nhập được chỉ số điện → `ADMIN` lập phí → lọc kết hợp `charges` → từ chối thiếu/CASH, nhận đúng `STATIC_QR` → đối chiếu summary → đóng kỳ chặn sửa chỉ số |
| **Tổng Backend** | **`./mvnw test`** | **Pass 36/36 (0 failures, 0 errors)** | Toàn bộ backend hợp nhất M1–M5 trên H2 2.5 + Flyway |
| **Frontend Lint & Production Build** | `cd frontend && npm run lint && npm run build` | **Pass (0 errors)** | 18 file TS/TSX (gồm toàn bộ M1 + M4 + M5), TypeScript `tsc -b` + Vite bundle |
| **Kiểm thử UI quản lý (M4)** | Chạy trình duyệt trên dữ liệu mẫu | **Pass 8/8 (`UI-01..UI-08`)** | 15 ảnh bằng chứng đính kèm tại [báo cáo M4](../reports/M4-giao-dien-quan-ly.md) |

### 6.2 Các lỗi tích hợp đã phát hiện và xử lý trong T08–T09
1. **Xung đột Flyway `V2` và lệch schema giữa M2 và M3:** Hợp nhất về một file `V2__blue_moon_schema.sql` duy nhất (giữ 14 bảng chuẩn M2 + `billing_periods.fee_type_id`, `charges.status`, `payments.method = 'STATIC_QR'`, seed `fee_types`/`fee_rates`), cập nhật lại test M2/M3 tương ứng.
2. **Thiếu endpoint danh sách cho UI M4/M5:** Bổ sung `GET /api/v1/billing-periods`, `GET /api/v1/fee-rates`, `POST /api/v1/billing-periods/{id}/close` (từ nhánh M5) và `GET /api/v1/apartment-owners` (tại T08 để bảng Căn hộ M4 hiển thị Chủ sở hữu không gặp lỗi 404).
3. **Lệch tham số kết thúc sở hữu (`endOwner`) ở M4:** Cập nhật `api.ts` và `ApartmentsView.tsx` gửi đủ cả `activeFrom` và `activeTo` trên query params khớp `ApartmentOwnerController`.
4. **Lệch tên trường kỳ thu/đơn vị & quyền `ACCOUNTANT` ở tab Chỉ số:** Đồng bộ `BillingPeriod.name`, fallback đơn vị `kWh`/`m³` cho `FeeType`, mở quyền nhập/sửa tab Chỉ số cho `ACCOUNTANT` đúng FR-06.
5. **Mất `CanEditContext` khi ghép `Management.tsx` giữa M4 và M5:** Hợp nhất `Management.tsx` giữ đủ `CanEditContext.Provider` cho 4 tab M4 (và quyền riêng cho tab Chỉ số) đồng thời tích hợp đủ 3 tab M5 và hiển thị `username` ở header.
6. **Lọc kết hợp `GET /api/v1/charges?periodId=&householdId=` và đóng hiệu lực đơn giá cùng ngày:** Đưa bản vá `findByPeriodIdAndHouseholdId` của M3 vào bản tích hợp và chặn `effectiveTo < effectiveFrom` trong `FeeBillingService.createFeeRate`.

### 6.3 Giới hạn còn lại đã ghi nhận
- Chưa có endpoint `GET /api/v1/payments` để xem lịch sử từng giao dịch thanh toán độc lập (hiện theo dõi số đã nộp và còn thiếu theo khoản thu/kỳ).
- Chưa có hình ảnh mã QR thật hay đối soát ngân hàng tự động (nằm ngoài phạm vi MVP theo SRS §2.2).
- Các API danh sách hiện trả mảng đầy đủ (chưa phân trang), phù hợp quy mô demo MVP.
- Bộ 36/36 test đã chạy và đạt trên H2 2.5; trước khi triển khai chính thức trên server cần chạy lại smoke-test migration `V2` với PostgreSQL thật.
- Báo cáo cá nhân M5 cần bổ sung thêm ảnh chụp màn hình chạy thật sau khi chạy bản hợp nhất trên `main`.

---

## 7. Kết luận và hướng phát triển

Dự án đã hoàn thành mục tiêu MVP của học phần: xây dựng được ứng dụng web quản lý căn hộ, cư dân và thu phí Blue Moon hoàn chỉnh từ tầng cơ sở dữ liệu, bảo mật, nghiệp vụ tính phí/thanh toán đến giao diện 7 màn hình dùng chung, với **36/36 kiểm thử tự động backend pass** và **build frontend sạch không lỗi**.

**Hướng phát triển tiếp theo:**
- Bổ sung `GET /api/v1/payments` cho màn hình lịch sử giao dịch chi tiết và chế độ xem trước (preview) trước khi lập khoản phải thu.
- Tích hợp sinh mã VietQR động theo số tiền và đối soát giao dịch qua webhook ngân hàng.
- Mở rộng cổng thông tin cư dân (tra cứu hóa đơn, lịch sử nộp phí, nhận thông báo email/Zalo).
- Bổ sung phân trang server-side, rate limiting đăng nhập và pipeline CI tự động chạy test trên PostgreSQL container.
