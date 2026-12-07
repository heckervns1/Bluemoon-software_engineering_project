# Báo cáo cá nhân M2 – Cơ sở dữ liệu và API quản lý dữ liệu

> **Người thực hiện:** Lê Quốc Vững  |  **Module:** Database và API căn hộ, cư dân, xe, chỉ số điện/nước
> Chỉ cập nhật file M2 của bạn. Ghi đúng trạng thái thực tế; chưa có thì ghi “Chưa thực hiện/Chưa xác nhận”. Không đưa dữ liệu cư dân thật vào ảnh/log báo cáo.

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** cung cấp mô hình dữ liệu và API nhất quán cho các thông tin căn hộ, cư dân/nhân khẩu, xe đăng ký và chỉ số điện/nước.
- **Phạm vi được giao:** schema/database; CRUD/API dữ liệu; xác thực dữ liệu; kiểm thử API; phối hợp hợp đồng với M1, M3 và M4.
- **Ngoài phạm vi hoặc chưa xác nhận:** Chưa xác nhận
- **Stack/cơ sở dữ liệu được nhóm xác nhận:** Java 17 + Spring Boot + Flyway migration (`V1`, `V2`); PostgreSQL cho môi trường triển khai (theo T03/M1) và H2 in-memory (`jdbc:h2:mem:bluemoon`) cho phát triển/kiểm thử cục bộ.

## 2. Đầu việc và nội dung cần cập nhật

| Đầu việc | Nội dung cần viết/cung cấp bằng chứng | Trạng thái |
|---|---|---|
| ERD và schema | Đã hoàn thiện DDL 14 bảng và 6 index qua Flyway migration (`V2`); đã có `M2DatabaseSchemaIntegrationTest` kiểm tra bảng, ràng buộc `CHECK`/`UNIQUE` và `ON DELETE RESTRICT`. Cần bổ sung liên kết/ảnh ERD và xác nhận stack DB chung. | Đã hoàn thành ngày 6/12 (bổ sung test DB ngày 7/12) |
| Quản lý căn hộ/cư dân | Đã hoàn thiện schema và API căn hộ (`apartments`), nhân khẩu/cư dân (`persons`, `apartment_owners`, `households`, `household_residents`); đã có `M2ApiIntegrationTest` (`api01`, `api02`, `api03`). | Đã hoàn thành ngày 6/12 |
| Quản lý xe | Đã có bảng `vehicles` (`household_id`, `vehicle_type`, `plate_number`, `status`) và test `api04_vehicleNormalizationAndActiveUniqueness`; cần bổ sung mô tả chi tiết quy tắc chuẩn hóa/kiểm tra xe đã thống nhất. | Đã có schema & test (chờ bổ sung đặc tả chi tiết) |
| Chỉ số điện/nước | Đã có bảng `meter_readings` (`apartment_id`, `fee_type_id`, `period_id`, `previous_value`, `current_value`, `read_at`, `recorded_by`) cùng ràng buộc `current_value >= previous_value`, unique `(apartment_id, fee_type_id, period_id)` và test `api05_meterReadingUsageAndValidation`. | Đã có schema & test (chờ bổ sung đặc tả chi tiết) |
| Đặc tả API và test | Đã chạy bộ test tích hợp `M2ApiIntegrationTest` (5/5 pass) và `M2DatabaseSchemaIntegrationTest` (4/4 pass); cần điền đầy đủ bảng đặc tả endpoint/request/response/mã lỗi thực tế. | Đang cập nhật (đã chạy test ngày 7/12) |

### Đặc tả dữ liệu / ERD

- **Liên kết ERD hoặc vị trí sơ đồ:** [ERD và mô hình dữ liệu Blue Moon](../docs/ERD-Blue-Moon.md) và Flyway migration `backend/src/main/resources/db/migration/V2__blue_moon_schema.sql`.
- **Thực thể và quan hệ chính:** 14 bảng cốt lõi gồm `apartments`, `persons`, `apartment_owners`, `households`, `household_residents`, `vehicles`, `fee_types`, `fee_rates`, `billing_periods`, `meter_readings`, `charges`, `charge_residents`, `payments`, `payment_allocations` (liên kết khóa ngoại với `ON DELETE RESTRICT` và tham chiếu `app_users` ở các bảng ghi nhận/tạo).
- **Ràng buộc/validate quan trọng:**
  - `apartments`: `uk_apartments_code`, `chk_apartments_area_m2` (`area_m2 > 0`), `chk_apartments_status` (`ACTIVE`, `INACTIVE`).
  - `apartment_owners`, `households`, `household_residents`: kiểm tra khoảng ngày hiệu lực (`active_to IS NULL OR active_to >= active_from`), trạng thái hộ (`ACTIVE`, `INACTIVE`), và quy tắc chủ hộ/cư dân/hộ active theo nghiệp vụ.
  - `vehicles`: `chk_vehicles_status` (`ACTIVE`, `INACTIVE`), chuẩn hóa biển số và tính duy nhất xe đang hoạt động.
  - `meter_readings`: `uk_meter_readings_apt_fee_period`, `chk_meter_readings_prev` (`previous_value >= 0`), `chk_meter_readings_curr` (`current_value >= previous_value`).
  - `charges`, `charge_residents`, `payments`, `payment_allocations`: kiểm tra số lượng/đơn giá/số tiền (`>= 0` hoặc `> 0`), `uk_charges_household_fee_period`, `billing_year >= 2000`, `method = 'QR'`, và `ON DELETE RESTRICT` chặn xóa cứng bản ghi đang được tham chiếu.
- **Quyết định còn chờ xác nhận/hoàn thiện:** Chuẩn hóa mã lỗi `404`/`409` theo contract M1, bổ sung phân quyền `ADMIN`/`ACCOUNTANT` theo từng endpoint và smoke-test migration `V2` trên PostgreSQL thật.

### API quản lý dữ liệu

| Tài nguyên/endpoint | Phương thức | Request/response chính | Validate và lỗi | Người dùng module | Trạng thái |
|---|---|---|---|---|---|
| `/api/v1/apartments`, `/api/v1/apartments/{id}`, `/api/v1/apartments/{id}/deactivate` | `GET`, `POST`, `PUT`, `PATCH` | `code`, `building`, `floor`, `areaM2`, `status`; trả về `ApartmentResponse` | `code` không rỗng & không trùng (chuẩn hóa chữ hoa), `areaM2 > 0`, `status` (`ACTIVE`/`INACTIVE`) | M4, M3 | Đã cài đặt & pass `api01` (cần chuẩn hóa mã lỗi & role) |
| `/api/v1/persons`, `/api/v1/persons/{id}`, `/api/v1/persons/{id}/deactivate` | `GET (?q=)`, `POST`, `PUT`, `PATCH` | `displayName`, `status`; trả về `PersonResponse` | `displayName` không rỗng, `status` (`ACTIVE`/`INACTIVE`) | M4, M3 | Đã cài đặt & pass `api02` (cần chuẩn hóa mã lỗi & role) |
| `/api/v1/apartment-owners`, `/api/v1/apartment-owners/{apartmentId}/{personId}/end`, `/api/v1/apartments/{apartmentId}/owners`, `/api/v1/persons/{personId}/owned-apartments` | `GET`, `POST`, `PATCH` | `apartmentId`, `personId`, `activeFrom`, `activeTo`; trả về `ApartmentOwnerResponse` | Kiểm tra `activeTo >= activeFrom`, chặn trùng khóa và chỉ 1 chủ sở hữu hiện hành/căn hộ | M4 | Đã cài đặt & pass `api02` (cần chuẩn hóa mã lỗi & role) |
| `/api/v1/households`, `/api/v1/households/{id}`, `/api/v1/households/{id}/deactivate`, `/api/v1/households/{householdId}/residents`, `/api/v1/household-residents`, `/api/v1/household-residents/{householdId}/{personId}` | `GET (?apartmentId=)`, `POST`, `PUT`, `PATCH` | Hộ: `apartmentId`, `householdCode`, `activeFrom`, `activeTo`, `status`; Cư dân: `householdId`, `personId`, `relationship`, `activeFrom`, `activeTo` | Kiểm tra khoảng ngày hiệu lực, chỉ 1 hộ `ACTIVE`/căn hộ, không trùng bản ghi cư dân cùng `activeFrom` | M4, M3 | Đã cài đặt & pass `api03` (cần chuẩn hóa mã lỗi & role) |
| `/api/v1/vehicles`, `/api/v1/vehicles/{id}`, `/api/v1/vehicles/{id}/deactivate` | `GET (?householdId=&plate=)`, `POST`, `PUT`, `PATCH` | `householdId`, `vehicleType`, `plateNumber`, `status`; trả về `VehicleResponse` | Chuẩn hóa biển số (chữ hoa, bỏ ký tự đặc biệt), không trùng biển số `ACTIVE` | M4, M3 | Đã cài đặt & pass `api04` (cần sửa filter kết hợp, validate `vehicleType`, mã lỗi & role) |
| `/api/v1/meter-readings`, `/api/v1/meter-readings/{id}` | `GET (?periodId=&apartmentId=)`, `POST`, `PUT` | `apartmentId`, `feeTypeId`, `periodId`, `previousValue`, `currentValue`, `readAt`; trả về `MeterReadingResponse` kèm `usage` và `recordedBy` | `previousValue >= 0`, `currentValue >= previousValue`, unique `(apartmentId, feeTypeId, periodId)` | M4, M3 | Đã cài đặt & pass `api05` (cần check `PER_USAGE`, chặn sửa kỳ đóng, mã lỗi & role) |

## 3. Nhật ký cập nhật hằng ngày (01/12–10/12/2026)

| Ngày | Việc đã làm / trạng thái | Kết quả hoặc bằng chứng thực tế | Việc tiếp theo / blocker |
|---|---|---|---|
| 01/12 | Chưa thực hiện | Chưa có | Chưa có |
| 02/12 | Thảo luận và chốt phương án làm việc | Đã chốt thành công công nghệ sử dụng | Xây dựng database |
| 03/12 | Bắt đầu xây dựng database và các API | Đã khởi tạo công việc database và API | Tiếp tục hoàn thiện database và API |
| 04/12 | Chưa cập nhật | Chưa có | Tiếp tục hoàn thiện database và API |
| 05/12 | Chưa cập nhật | Chưa có | Hoàn thiện database và API |
| 06/12 | Xây dựng xong Database và API căn hộ | Hoàn thiện DDL 14 bảng + 6 index (`V2`) và các chức năng/API cốt lõi | Hoàn thiện các API còn lại và chạy kiểm thử tích hợp |
| 07/12 | Hoàn thiện xong API và chạy test tích hợp DB + API | `M2ApiIntegrationTest` (5/5) và `M2DatabaseSchemaIntegrationTest` (4/4) pass sau khi đồng bộ truy vấn metadata `INFORMATION_SCHEMA` cho H2 2.5 | Bàn giao/phối hợp với nhóm và bổ sung đầy đủ đặc tả API/ERD vào báo cáo |
| 08/12 | Chưa thực hiện | Chưa có | Chưa có |
| 09/12 | Chưa thực hiện | Chưa có | Chưa có |
| 10/12 | Chưa thực hiện | Chưa có | Chưa có |

## 4. Kiểm thử API và bằng chứng

Chỉ cập nhật kết quả sau khi thực thi test. Ghi rõ dữ liệu kiểm thử, mã phản hồi và bằng chứng; không dùng thông tin cá nhân thực.

| ID | API/kịch bản | Dữ liệu/điều kiện | Kết quả mong đợi | Kết quả thực tế | Pass/Fail/Chưa chạy | Bằng chứng |
|---|---|---|---|---|---|---|
| API-01 | Tạo và đọc căn hộ (`api01_apartmentCrudAndConstraints`) | Dữ liệu mẫu căn hộ qua MockMvc với quyền `ADMIN` và CSRF | Tạo thành công (`201`), đọc danh sách/chi tiết (`200`), cập nhật/patch thành công, từ chối dữ liệu/ràng buộc không hợp lệ | Pass theo kết quả `M2ApiIntegrationTest` (5/5 test pass) | Pass | Log `.\mvnw.cmd test` ngày 07/12/2026 (`M2ApiIntegrationTest`: 5 ran, 0 failures, 0 errors) |
| API-02 | Thêm/sửa cư dân, kiểm tra liên kết căn hộ (`api02_personAndSingleCurrentOwnerRule`) | Dữ liệu mẫu nhân khẩu, căn hộ và chủ sở hữu hiện tại qua MockMvc | Thực thi đúng nghiệp vụ nhân khẩu và quy tắc chủ sở hữu hiện tại | Pass theo kết quả `M2ApiIntegrationTest` (5/5 test pass) | Pass | Log `.\mvnw.cmd test` ngày 07/12/2026 (`M2ApiIntegrationTest`: 5 ran, 0 failures, 0 errors) |
| API-03 | Quản lý hộ và cư dân (`api03_householdSingleActiveAndResidents`) | Dữ liệu mẫu hộ gia đình và cư dân qua MockMvc | Đảm bảo quy tắc hộ active và liên kết cư dân | Pass theo kết quả `M2ApiIntegrationTest` (5/5 test pass) | Pass | Log `.\mvnw.cmd test` ngày 07/12/2026 (`M2ApiIntegrationTest`: 5 ran, 0 failures, 0 errors) |
| API-04 | Đăng ký/tra cứu xe (`api04_vehicleNormalizationAndActiveUniqueness`) | Dữ liệu mẫu xe qua MockMvc | Chuẩn hóa thông tin xe và kiểm soát tính duy nhất khi đang active | Pass theo kết quả `M2ApiIntegrationTest` (5/5 test pass) | Pass | Log `.\mvnw.cmd test` ngày 07/12/2026 (`M2ApiIntegrationTest`: 5 ran, 0 failures, 0 errors) |
| API-05 | Ghi nhận chỉ số điện/nước & kiểm tra sai/trùng (`api05_meterReadingUsageAndValidation`) | Dữ liệu mẫu chỉ số điện/nước (`previous_value`, `current_value`, kỳ ghi nhận) | Tính lượng tiêu thụ đúng và từ chối chỉ số sai (`current_value < previous_value`) hoặc trùng kỳ | Pass theo kết quả `M2ApiIntegrationTest` (5/5 test pass) | Pass | Log `.\mvnw.cmd test` ngày 07/12/2026 (`M2ApiIntegrationTest`: 5 ran, 0 failures, 0 errors) |

*(Ghi chú thêm: `M2DatabaseSchemaIntegrationTest` cũng đã chạy và pass 4/4 test `db01`–`db04` xác minh 14 bảng, 6 index, ràng buộc `CHECK`/`UNIQUE` và khóa ngoại `ON DELETE RESTRICT` trên H2 2.5.)*

## 5. Blocker và phối hợp

| Ngày | Phụ thuộc (task/API/schema) | Module/người cần phối hợp | Nội dung cần thống nhất | Trạng thái |
|---|---|---|---|---|
| 07/12 | Schema `meter_readings`, `charges`, `fee_rates`, `billing_periods` & API dữ liệu | M1, M3, M4 (Chưa xác nhận chi tiết từng đầu mối) | Hợp đồng dữ liệu, cấu trúc payload/response và môi trường DB dùng chung | Chưa xác nhận |

## 6. Tích hợp, review và phần còn lại

- **API/schema đã bàn giao cho M1/M3/M4:** Đã hoàn thiện schema 14 bảng + 6 index và các API/test module M2 ở nhánh làm việc; chi tiết bàn giao từng đầu mối với M1/M3/M4: Chưa xác nhận.
- **Review đã nhận/thực hiện và thay đổi sau review:** Đã rà soát DDL 14 bảng và cập nhật truy vấn kiểm tra metadata schema/index (`UPPER(...)`) trong `M2DatabaseSchemaIntegrationTest` để tương thích H2 2.5; review từ thành viên khác: Chưa có / Chưa xác nhận.
- **Việc còn lại, người phụ trách và hạn:**
  - Bổ sung liên kết/ảnh ERD, bảng đặc tả endpoint/payload/mã lỗi chi tiết và xác nhận hợp đồng với M1/M3/M4 (người phụ trách: Lê Quốc Vững; hạn: Chưa xác nhận).
  - Push code lên branch và kiểm tra CI pipeline (người phụ trách: Lê Quốc Vững; hạn: 07/12/2026).
- **Bài học kinh nghiệm / giới hạn của mô hình dữ liệu:** Cần phân biệt rõ lỗi logic schema/API với sự khác biệt metadata của phiên bản thư viện test (như H2 2.5); các bảng lịch sử (`apartment_owners`, `household_residents`, `households`) cần quản lý chặt chẽ khoảng thời gian hiệu lực và trạng thái để tránh xung đột dữ liệu.
- **Tổng kết cá nhân:** Đã xây dựng xong schema cơ sở dữ liệu 14 bảng, 6 index cùng các ràng buộc toàn vẹn cốt lõi và hoàn thiện các API cùng bộ test tích hợp API & DB của module M2; các mục còn thiếu thông tin thống nhất với nhóm/tài liệu ngoài được ghi nhận rõ trạng thái chờ xác nhận để tiếp tục hoàn thiện.