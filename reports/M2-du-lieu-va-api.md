# Báo cáo cá nhân M2 – Cơ sở dữ liệu và API quản lý dữ liệu

> **Người thực hiện:** Lê Quốc Vững - 202417085  |  **Module:** Database và API căn hộ, cư dân, xe, chỉ số điện/nước
> Ghi đúng trạng thái thực tế sau tích hợp; không đưa dữ liệu cư dân thật vào ảnh/log báo cáo.

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** cung cấp mô hình dữ liệu và API nhất quán cho các thông tin căn hộ, cư dân/nhân khẩu, xe đăng ký và chỉ số điện/nước.
- **Phạm vi được giao:** schema/database; CRUD/API dữ liệu; xác thực dữ liệu; kiểm thử API; phối hợp hợp đồng với M1, M3 và M4.
- **Ngoài phạm vi:** Cổng cư dân, thanh toán trực tuyến/đối soát ngân hàng tự động và biểu giá bậc thang (theo [SRS §2.2](../docs/T03-SRS-Blue-Moon.md#22-ngoài-phạm-vi-mvp)); phần tính phí/công nợ/thanh toán thuộc M3.
- **Stack/cơ sở dữ liệu được nhóm xác nhận:** Java 17 + Spring Boot + Flyway migration (`V1`, `V2`); PostgreSQL cho môi trường triển khai (theo T03/M1) và H2 in-memory (`jdbc:h2:mem:bluemoon`) cho phát triển/kiểm thử cục bộ.

## 2. Đầu việc và nội dung đã hoàn thành

| Đầu việc | Nội dung triển khai và bằng chứng | Trạng thái |
|---|---|---|
| ERD và schema | Đã hoàn thiện DDL 14 bảng và 6 index qua Flyway migration (`V2`); đã có `M2DatabaseSchemaIntegrationTest` (4/4 pass) kiểm tra bảng, ràng buộc `CHECK`/`UNIQUE` và `ON DELETE RESTRICT`; ảnh ERD lưu tại `backend/src/main/resources/db/ERD image/blue-moon-erd.png`. | Đã hoàn thành & tích hợp lên `main` |
| Quản lý căn hộ/cư dân | Đã hoàn thiện schema và API căn hộ (`apartments`), nhân khẩu/cư dân (`persons`, `apartment_owners`, `households`, `household_residents`), bổ sung `GET /api/v1/apartment-owners` khi tích hợp T08. | Đã hoàn thành & tích hợp lên `main` |
| Quản lý xe | Đã có bảng `vehicles` (`household_id`, `vehicle_type`, `plate_number`, `status`), chuẩn hóa biển số, validate `MOTORBIKE`/`CAR`, lọc kết hợp `householdId` + `plate`. | Đã hoàn thành & tích hợp lên `main` |
| Chỉ số điện/nước | Đã có bảng `meter_readings` cùng ràng buộc `current_value >= previous_value`, kiểm tra `PER_USAGE`, chặn sửa kỳ đã `CLOSED` hoặc đã sinh `charges`, mở quyền ghi/sửa cho `ADMIN` và `ACCOUNTANT`. | Đã hoàn thành & tích hợp lên `main` |
| Đặc tả API và test | Đã hoàn thiện bảng đặc tả endpoint/request/response/mã lỗi (`400`/`404`/`409`) và pass 10/10 test `M2ApiIntegrationTest` + 4/4 `M2DatabaseSchemaIntegrationTest`. | Đã hoàn thành & tích hợp lên `main` |

### Đặc tả dữ liệu / ERD

- **Liên kết ERD hoặc vị trí sơ đồ:** [ERD và mô hình dữ liệu Blue Moon](../docs/ERD-Blue-Moon.md) và Flyway migration `backend/src/main/resources/db/migration/V2__blue_moon_schema.sql`.
- **Thực thể và quan hệ chính:** 14 bảng cốt lõi gồm `apartments`, `persons`, `apartment_owners`, `households`, `household_residents`, `vehicles`, `fee_types`, `fee_rates`, `billing_periods`, `meter_readings`, `charges`, `charge_residents`, `payments`, `payment_allocations` (liên kết khóa ngoại với `ON DELETE RESTRICT` và tham chiếu `app_users` ở các bảng ghi nhận/tạo).
- **Ràng buộc/validate quan trọng:**
  - `apartments`: `uk_apartments_code`, `chk_apartments_area_m2` (`area_m2 > 0`), `chk_apartments_status` (`ACTIVE`, `INACTIVE`).
  - `apartment_owners`, `households`, `household_residents`: kiểm tra khoảng ngày hiệu lực (`active_to IS NULL OR active_to >= active_from`), trạng thái hộ (`ACTIVE`, `INACTIVE`), và quy tắc chủ hộ/cư dân/hộ active theo nghiệp vụ.
  - `vehicles`: `chk_vehicles_status` (`ACTIVE`, `INACTIVE`), chuẩn hóa biển số và tính duy nhất xe đang hoạt động.
  - `meter_readings`: `uk_meter_readings_apt_fee_period`, `chk_meter_readings_prev` (`previous_value >= 0`), `chk_meter_readings_curr` (`current_value >= previous_value`).
  - `charges`, `charge_residents`, `payments`, `payment_allocations`: kiểm tra số lượng/đơn giá/số tiền (`>= 0` hoặc `> 0`), `uk_charges_household_fee_period`, `billing_year >= 2000`, `method = 'STATIC_QR'`, và `ON DELETE RESTRICT` chặn xóa cứng bản ghi đang được tham chiếu.
- **Tình trạng chuẩn hóa & tương thích:** Đã chuẩn hóa mã lỗi `400`/`404`/`409` theo RFC 9457, bổ sung phân quyền `@PreAuthorize` (`ADMIN`/`ACCOUNTANT`) ở cả 6 controller; cần chạy thêm smoke-test migration `V2` trên PostgreSQL thật khi triển khai server.

### API quản lý dữ liệu

| Tài nguyên/endpoint | Phương thức | Request/response chính | Validate và lỗi | Người dùng module | Trạng thái |
|---|---|---|---|---|---|
| `/api/v1/apartments`, `/api/v1/apartments/{id}`, `/api/v1/apartments/{id}/deactivate` | `GET`, `POST`, `PUT`, `PATCH` | `code`, `building`, `floor`, `areaM2`, `status`; trả về `ApartmentResponse` | `code` không rỗng & không trùng (chuẩn hóa chữ hoa), `areaM2 > 0`, `status` (`ACTIVE`/`INACTIVE`); `404`/`409` | M4, M3, M5 | Đã hoàn thiện & tích hợp lên `main` |
| `/api/v1/persons`, `/api/v1/persons/{id}`, `/api/v1/persons/{id}/deactivate` | `GET (?q=)`, `POST`, `PUT`, `PATCH` | `displayName`, `status`; trả về `PersonResponse` | `displayName` không rỗng, `status` (`ACTIVE`/`INACTIVE`); `404`/`409` | M4, M3 | Đã hoàn thiện & tích hợp lên `main` |
| `/api/v1/apartment-owners`, `/api/v1/apartment-owners/{apartmentId}/{personId}/end`, `/api/v1/apartments/{apartmentId}/owners`, `/api/v1/persons/{personId}/owned-apartments` | `GET`, `POST`, `PATCH` | `apartmentId`, `personId`, `activeFrom`, `activeTo`; trả về `ApartmentOwnerResponse` | Kiểm tra `activeTo >= activeFrom`, chặn trùng khóa và chỉ 1 chủ sở hữu hiện hành/căn hộ | M4 | Đã hoàn thiện & tích hợp lên `main` |
| `/api/v1/households`, `/api/v1/households/{id}`, `/api/v1/households/{id}/deactivate`, `/api/v1/households/{householdId}/residents`, `/api/v1/household-residents`, `/api/v1/household-residents/{householdId}/{personId}` | `GET (?apartmentId=)`, `POST`, `PUT`, `PATCH` | Hộ: `apartmentId`, `householdCode`, `activeFrom`, `activeTo`, `status`; Cư dân: `householdId`, `personId`, `relationship`, `activeFrom`, `activeTo` | Kiểm tra khoảng ngày hiệu lực, chỉ 1 hộ `ACTIVE`/căn hộ, không trùng bản ghi cư dân cùng `activeFrom` | M4, M3, M5 | Đã hoàn thiện & tích hợp lên `main` |
| `/api/v1/vehicles`, `/api/v1/vehicles/{id}`, `/api/v1/vehicles/{id}/deactivate` | `GET (?householdId=&plate=)`, `POST`, `PUT`, `PATCH` | `householdId`, `vehicleType`, `plateNumber`, `status`; trả về `VehicleResponse` | Chuẩn hóa biển số, validate `MOTORBIKE`/`CAR`, lọc kết hợp `householdId` + `plate`, không trùng biển số `ACTIVE` | M4, M3 | Đã hoàn thiện & tích hợp lên `main` |
| `/api/v1/meter-readings`, `/api/v1/meter-readings/{id}` | `GET (?periodId=&apartmentId=)`, `POST`, `PUT` | `apartmentId`, `feeTypeId`, `periodId`, `previousValue`, `currentValue`, `readAt`; trả về `MeterReadingResponse` kèm `usage` và `recordedBy` | Check `PER_USAGE`, `previousValue >= 0`, `currentValue >= previousValue`, chặn sửa kỳ `CLOSED`/đã có `charges`, mở quyền `ACCOUNTANT` | M4, M3 | Đã hoàn thiện & tích hợp lên `main` |

## 3. Nhật ký cập nhật hằng ngày (01/12–10/12/2026)

| Ngày | Việc đã làm / trạng thái | Kết quả hoặc bằng chứng thực tế | Việc tiếp theo / blocker |
|---|---|---|---|
| 01/12 | Tham gia Sprint Planning | Thống nhất phạm vi MVP và phân công module M2 | Chờ chốt công nghệ và ERD |
| 02/12 | Thảo luận và chốt phương án làm việc | Đã chốt stack Java 17 / Spring Boot / PostgreSQL + Flyway | Xây dựng database |
| 03/12 | Bắt đầu xây dựng database và các API | Đã khởi tạo migration `V2` và các entity/repository | Tiếp tục hoàn thiện database và API |
| 04/12 | Tiếp tục xây dựng các nhóm API căn hộ, cư dân, hộ, xe | Hoàn thành CRUD lõi các bảng chính | Bổ sung API chủ sở hữu và chỉ số điện/nước |
| 05/12 | Hoàn thiện API chỉ số điện/nước và ràng buộc dữ liệu | Đủ 6 nhóm controller/service theo ERD | Viết test tích hợp DB và API |
| 06/12 | Xây dựng xong Database và API căn hộ | Hoàn thiện DDL 14 bảng + 6 index (`V2`) và các chức năng/API cốt lõi | Chạy kiểm thử tích hợp |
| 07/12 | Hoàn thiện xong API và chạy test tích hợp DB + API | `M2ApiIntegrationTest` (5/5) và `M2DatabaseSchemaIntegrationTest` (4/4) pass sau khi đồng bộ truy vấn metadata `INFORMATION_SCHEMA` cho H2 2.5 | Review với M1 và sửa lỗi contract/phân quyền |
| 08/12 | Sửa review từ M1 và gộp lên `main` | Thêm `404`/`409` trong `ApiExceptionHandler`, gắn `@PreAuthorize`, sửa `MeterReadingService`/`VehicleService`, pass 10/10 `M2ApiIntegrationTest`, mở quyền `ACCOUNTANT` cho chỉ số (`46c4cf0`, `f77c34d`) | Hỗ trợ M3, M4, M5 tích hợp |
| 09/12 | Phối hợp tích hợp T08–T09 | Đồng bộ `V2__blue_moon_schema.sql` với M3 và bổ sung `GET /api/v1/apartment-owners` cho M4 | Chạy hồi quy toàn hệ thống |
| 10/12 | Hoàn tất kiểm thử hồi quy và chốt báo cáo | Pass 36/36 test backend trên `main` (`2e5a8f7`) | Chuẩn bị demo T11 |

## 4. Kiểm thử API và bằng chứng

| ID | API/kịch bản | Dữ liệu/điều kiện | Kết quả mong đợi | Kết quả thực tế | Pass/Fail/Chưa chạy | Bằng chứng |
|---|---|---|---|---|---|---|
| API-01 | Tạo và đọc căn hộ (`api01_apartmentCrudAndConstraints`) | Dữ liệu mẫu căn hộ qua MockMvc với quyền `ADMIN` và CSRF | Tạo thành công (`201`), đọc danh sách/chi tiết (`200`), cập nhật/patch thành công, từ chối dữ liệu/ràng buộc không hợp lệ (`400`/`409`) | Pass trong `M2ApiIntegrationTest` | Pass | Log `./mvnw test` (`M2ApiIntegrationTest`: 10 ran, 0 failures, 0 errors) |
| API-02 | Thêm/sửa cư dân, kiểm tra liên kết căn hộ (`api02_personAndSingleCurrentOwnerRule`) | Dữ liệu mẫu nhân khẩu, căn hộ và chủ sở hữu hiện tại qua MockMvc | Thực thi đúng nghiệp vụ nhân khẩu và quy tắc chủ sở hữu hiện tại | Pass trong `M2ApiIntegrationTest` | Pass | Log `./mvnw test` (`M2ApiIntegrationTest`) |
| API-03 | Quản lý hộ và cư dân (`api03_householdSingleActiveAndResidents`) | Dữ liệu mẫu hộ gia đình và cư dân qua MockMvc | Đảm bảo quy tắc hộ active và liên kết cư dân | Pass trong `M2ApiIntegrationTest` | Pass | Log `./mvnw test` (`M2ApiIntegrationTest`) |
| API-04 | Đăng ký/tra cứu xe (`api04_vehicleNormalizationAndActiveUniqueness`) | Dữ liệu mẫu xe qua MockMvc | Chuẩn hóa biển số, validate `MOTORBIKE`/`CAR`, lọc kết hợp và kiểm soát tính duy nhất khi active | Pass trong `M2ApiIntegrationTest` | Pass | Log `./mvnw test` (`M2ApiIntegrationTest`) |
| API-05 | Ghi nhận chỉ số điện/nước & kiểm tra sai/trùng (`api05_meterReadingUsageAndValidation`) | Dữ liệu mẫu chỉ số điện/nước (`previous_value`, `current_value`, kỳ ghi nhận) | Tính lượng tiêu thụ đúng, từ chối chỉ số sai (`current_value < previous_value`), trùng kỳ, hoặc kỳ đã `CLOSED` | Pass trong `M2ApiIntegrationTest` | Pass | Log `./mvnw test` (`M2ApiIntegrationTest`) |

*(Ghi chú thêm: Sau review và tích hợp, `M2ApiIntegrationTest` đã mở rộng lên **10/10 test pass** gồm `API-06`, `API-07` và `SEC-01..03` kiểm tra `401`/`403`/CSRF và quyền `ACCOUNTANT` trên chỉ số điện/nước; `M2DatabaseSchemaIntegrationTest` pass **4/4** test `db01`–`db04` trên H2 2.5.)*

## 5. Blocker và phối hợp

| Ngày | Phụ thuộc (task/API/schema) | Module/người cần phối hợp | Nội dung cần thống nhất | Trạng thái |
|---|---|---|---|---|
| 07/12 | Schema `meter_readings`, `charges`, `fee_rates`, `billing_periods` & API dữ liệu | M1, M3, M4 | Hợp đồng dữ liệu, mã lỗi RFC 9457, phân quyền endpoint và schema `V2` dùng chung | Đã thống nhất và tích hợp lên `main` |

## 6. Tích hợp, review và phần còn lại

- **API/schema đã bàn giao cho M1/M3/M4:** Đã hoàn thiện schema `V2` (14 bảng + 6 index), 6 nhóm API quản lý dữ liệu và bộ test tích hợp; đã gộp lên `main` phục vụ đầy đủ M3, M4 và M5.
- **Review đã nhận/thực hiện và thay đổi sau review:** Đã nhận review từ M1 về mã lỗi `404`/`409`, phân quyền `@PreAuthorize`, kiểm tra `PER_USAGE`/chặn sửa kỳ `CLOSED` trong `MeterReadingService`, sửa bộ lọc & validate `MOTORBIKE`/`CAR` trong `VehicleService`, đồng bộ `V2` với M3 và bổ sung `GET /api/v1/apartment-owners` cho M4.
- **Việc còn lại, người phụ trách và hạn:** Chạy smoke-test migration `V2` trên PostgreSQL thật khi triển khai server (M1 + M2, giai đoạn bàn giao T11).
- **Bài học kinh nghiệm / giới hạn của mô hình dữ liệu:** Cần phân biệt rõ lỗi logic schema/API với sự khác biệt metadata của phiên bản thư viện test (như H2 2.5); các bảng lịch sử (`apartment_owners`, `household_residents`, `households`) cần quản lý chặt chẽ khoảng thời gian hiệu lực và trạng thái để tránh xung đột dữ liệu.
- **Tổng kết cá nhân:** Đã hoàn thành toàn bộ database schema 14 bảng, 6 index, 6 nhóm API quản lý dữ liệu và 14 test tích hợp của module M2, vượt qua kiểm thử hồi quy T09 (36/36 test backend pass) trên nhánh `main`.
