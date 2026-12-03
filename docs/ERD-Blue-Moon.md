# ERD và mô hình dữ liệu — Blue Moon

**Phiên bản:** Bản nháp T03, 03/12/2026

**Trạng thái:** Mô hình khái niệm cập nhật theo quyết định PO 03/12/2026 để M2/M3 review; chưa phải migration/schema đã triển khai.
**SRS:** [Yêu cầu hệ thống](T03-SRS-Blue-Moon.md) · **Wireframe:** [MVP](Wireframe-MVP-Blue-Moon.md)

## 1. ERD khái niệm

```mermaid
erDiagram
    APP_USER {
        bigint id PK
        string username UK
        string role "ADMIN | ACCOUNTANT"
        string status
    }
    APARTMENT {
        bigint id PK
        string code UK
        string building
        int floor
        decimal area_m2
        string status
    }
    APARTMENT_OWNER {
        bigint apartment_id PK, FK
        bigint person_id PK, FK
        date active_from
        date active_to
    }
    HOUSEHOLD {
        bigint id PK
        bigint apartment_id FK
        string household_code
        date active_from
        date active_to
        string status
    }
    PERSON {
        bigint id PK
        string display_name
        string status
    }
    HOUSEHOLD_RESIDENT {
        bigint household_id PK, FK
        bigint person_id PK, FK
        string relationship
        date active_from
        date active_to
    }
    VEHICLE {
        bigint id PK
        bigint household_id FK
        string vehicle_type
        string plate_number
        string status
    }
    FEE_TYPE {
        bigint id PK
        string code UK
        string name
        string calculation_basis
        boolean mandatory
    }
    FEE_RATE {
        bigint id PK
        bigint fee_type_id FK
        string vehicle_type
        string unit
        bigint amount_vnd
        date effective_from
        date effective_to
        string status
    }
    BILLING_PERIOD {
        bigint id PK
        string name
        date starts_on
        date ends_on
        string status
        bigint created_by FK
    }
    METER_READING {
        bigint id PK
        bigint apartment_id FK
        bigint fee_type_id FK
        bigint period_id FK
        decimal previous_value
        decimal current_value
        date read_at
        bigint recorded_by FK
    }
    CHARGE {
        bigint id PK
        bigint household_id FK
        bigint fee_type_id FK
        bigint period_id FK
        bigint fee_rate_id FK
        bigint meter_reading_id FK
        decimal quantity
        bigint unit_rate_snapshot_vnd
        bigint amount_due_vnd
        date created_at
        bigint created_by FK
    }
    CHARGE_RESIDENT {
        bigint person_id PK, FK
        bigint fee_type_id PK, FK
        int billing_year PK
        bigint charge_id FK
        bigint amount_due_vnd
    }
    PAYMENT {
        bigint id PK
        bigint household_id FK
        bigint received_amount_vnd
        datetime received_at
        string method
        string reference
        bigint recorded_by FK
    }
    PAYMENT_ALLOCATION {
        bigint payment_id PK, FK
        bigint charge_id PK, FK
        bigint allocated_amount_vnd
    }

    APP_USER ||--o{ BILLING_PERIOD : creates
    APP_USER ||--o{ METER_READING : records
    APP_USER ||--o{ CHARGE : generates
    APP_USER ||--o{ PAYMENT : records
    APARTMENT ||--o{ HOUSEHOLD : has_occupancy_history
    APARTMENT ||--o{ APARTMENT_OWNER : owned_by
    PERSON ||--o{ APARTMENT_OWNER : owns
    HOUSEHOLD ||--o{ HOUSEHOLD_RESIDENT : includes
    PERSON ||--o{ HOUSEHOLD_RESIDENT : occupies
    HOUSEHOLD ||--o{ VEHICLE : registers
    FEE_TYPE ||--o{ FEE_RATE : has_versions
    APARTMENT ||--o{ METER_READING : has
    FEE_TYPE ||--o{ METER_READING : measures
    BILLING_PERIOD ||--o{ METER_READING : contains
    HOUSEHOLD ||--o{ CHARGE : owes
    CHARGE ||--o{ CHARGE_RESIDENT : covers_person_year
    PERSON ||--o{ CHARGE_RESIDENT : charged_for_year
    FEE_TYPE ||--o{ CHARGE_RESIDENT : bills_for
    FEE_TYPE ||--o{ CHARGE : classifies
    BILLING_PERIOD ||--o{ CHARGE : groups
    FEE_RATE o|--o{ CHARGE : snapshots_from
    METER_READING o|--o| CHARGE : may_generate
    HOUSEHOLD ||--o{ PAYMENT : makes
    PAYMENT ||--o{ PAYMENT_ALLOCATION : allocates
    CHARGE ||--o{ PAYMENT_ALLOCATION : settled_by
```

## 2. Thực thể và ràng buộc chính

| Thực thể | Vai trò / trường trọng tâm | Khóa và ràng buộc đề xuất |
|---|---|---|
| `APP_USER` | Tài khoản nền M1; username, role, trạng thái. | PK `id`; unique username; role giữ đúng enum hiện tại `ADMIN`/`ACCOUNTANT`; không nhân bản thông tin mật khẩu ở bảng nghiệp vụ. |
| `APARTMENT` | Căn hộ và diện tích dùng cho nghiệp vụ. | PK `id`; unique mã căn; diện tích > 0 nếu phí theo diện tích được bật. |
| `APARTMENT_OWNER` | Quan hệ sở hữu căn hộ độc lập với việc người đó đang cư trú ở đâu. | PK ghép `(apartment_id, person_id, active_from)`; một người có thể sở hữu nhiều căn hộ (đã xác nhận); đồng sở hữu và hiệu lực pháp lý chưa chốt. |
| `HOUSEHOLD` | Một giai đoạn hộ cư trú gắn căn hộ; cho phép lưu lịch sử khi đổi hộ. | PK `id`; FK căn hộ; ngày kết thúc không trước ngày bắt đầu; một hộ active/căn hộ là giả định chờ review. |
| `PERSON` | Hồ sơ định danh nội bộ của người; vai trò chủ sở hữu tách biệt khỏi việc họ có đang cư trú hay không. | PK `id`; chỉ lưu dữ liệu cần thiết; yêu cầu định danh công dân duy nhất chưa được PO xác nhận. |
| `HOUSEHOLD_RESIDENT` | Quan hệ người–hộ và khoảng thời gian cư trú. | PK ghép `(household_id, person_id, active_from)` hoặc id riêng; lưu lịch sử; không đếm thành viên đã hết hiệu lực cho kỳ hiện tại. |
| `VEHICLE` | Phương tiện thuộc hộ, loại xe, biển số, trạng thái. | PK `id`; FK hộ; chuẩn hóa biển số trước khi so trùng; phạm vi uniqueness theo toàn hệ thống/hộ cần PO xác nhận. |
| `FEE_TYPE` | Danh mục khoản thu và căn cứ tính (`PER_PERSON`, `PER_AREA`, `PER_VEHICLE`, `PER_USAGE`, `VOLUNTARY`). | PK `id`; unique `code`; loại đóng góp không mặc định bắt buộc/đơn giá. |
| `FEE_RATE` | Phiên bản đơn giá và đơn vị theo khoảng hiệu lực. | PK `id`; FK loại thu; VND là số nguyên không âm; đơn vị phải khớp dữ liệu tính (ví dụ VND/kWh hoặc VND/m³); giá demo diện tích/xe được xác nhận cho MVP nhưng không phải biểu phí chính thức. |
| `BILLING_PERIOD` | Kỳ/đợt thu dùng để gom khoản phải thu và báo cáo. | PK `id`; ngày bắt đầu ≤ ngày kết thúc; trạng thái dự kiến `DRAFT/OPEN/CLOSED`; ngày bắt đầu/kết thúc của năm tính phí vệ sinh còn mở. |
| `METER_READING` | Chỉ số trước/sau theo căn hộ, tiện ích và kỳ. | PK `id`; FK căn hộ/loại thu/kỳ; chỉ số hiện tại ≥ chỉ số trước; unique `(apartment_id, fee_type_id, period_id)` nếu mỗi tiện ích có một lần chốt/kỳ. |
| `CHARGE` | Khoản phải thu của một hộ trong kỳ. Lưu `quantity`, đơn giá snapshot và tổng VND. | PK `id`; FK hộ/loại thu/kỳ; unique `(household_id, fee_type_id, period_id)` cho lần lập thường; `amount_due_vnd >= 0`; điều chỉnh tạo bản ghi có truy vết thay vì sửa âm thầm. |
| `CHARGE_RESIDENT` | Dòng tính phí vệ sinh theo từng người trong một năm tính phí, gắn vào charge của hộ hiện tại tại thời điểm phát sinh. | PK/unique `(person_id, fee_type_id, billing_year)` để một người không bị tính hai lần trong năm dù chuyển căn hộ/hộ; `amount_due_vnd` là đủ 72.000 VND; năm tính phí cần được định nghĩa. |
| `PAYMENT` | Một lần kế toán ghi nhận tiền đã nhận qua QR. | PK `id`; FK hộ/người xác nhận; amount phải khớp chính xác số dư được yêu cầu; method chỉ là QR được cấu hình; xác nhận thủ công, không phải giao dịch tự động đối soát. |
| `PAYMENT_ALLOCATION` | Liên kết giao dịch với khoản phải thu đã được thanh toán đủ. | PK ghép `(payment_id, charge_id)`; allocation phải bằng toàn bộ số dư cần trả của khoản được thanh toán; không nhận trả một phần hay thừa. Việc một payment có thể cover nhiều charge còn chờ PO. |

## 3. Bất biến và cách tính

- Tiền VND lưu số nguyên; số lượng/diện tích/chỉ số dùng kiểu decimal có độ chính xác cấu hình, không dùng float cho tiền.
- `amount_due_vnd` được tính ở server và snapshot vào `CHARGE`; UI không được quyết định số tiền cuối cùng.
- Phí vệ sinh: `số người đủ điều kiện × 6.000 × 12 = 72.000 VND/người/năm`, thu một lần và không prorata. Người mới đến được xét ở đợt chạy ngày 28; người chuyển đi được lập ngay; unique `(person_id, fee_type_id, billing_year)` ngăn thu trùng sau khi chuyển hộ/căn hộ. Ngày ranh giới năm tính phí vẫn cần chốt.
- Giá demo đã được PO xác nhận cho MVP: dịch vụ 10.000 VND/m²/tháng, quản lý 7.000 VND/m²/tháng, xe máy 70.000 VND/xe/tháng, ô tô 1.200.000 VND/xe/tháng. Đây không phải biểu phí chính thức. Phí diện tích: `area_m2 × unit_rate`; phí xe: `số xe theo loại × unit_rate`.
- Điện/nước: `(current_value - previous_value) × configured_unit_rate`; đơn vị chỉ số và đơn giá phải khớp (ví dụ kWh hoặc m³). Đơn giá theo kỳ vẫn là cấu hình/demo, không mặc định là biểu phí chính thức.
- Đóng góp: amount theo hộ/đợt; không tự gán rate mặc định toàn hộ.
- Payment chỉ được xác nhận khi chuyển qua QR duy nhất và số tiền bằng chính xác số dư được yêu cầu; không có trả thiếu/thừa/một phần. Xác nhận do kế toán thực hiện thủ công; không có đối soát tự động.
- Tổng báo cáo lấy từ giao dịch đã xác nhận. Nếu cần sửa/hủy giao dịch đã xác nhận, đề xuất dùng bút toán đảo/điều chỉnh có audit log; quyền và quy trình chưa được PO chốt.
- Rate/quantity snapshot bảo đảm bản ghi lịch sử không đổi khi hồ sơ hoặc đơn giá hiện tại thay đổi.

## 4. Index cơ bản và quyết định còn mở

Chỉ đề xuất index cho bộ lọc/join thường gặp; đây không phải cam kết hoặc kết quả benchmark hiệu năng:

- `HOUSEHOLD(apartment_id, status, active_from, active_to)` và `HOUSEHOLD_RESIDENT(person_id, active_from, active_to, household_id)` để tìm hộ/cư dân đang hoạt động.
- `APARTMENT_OWNER(person_id, apartment_id)` để tra các căn hộ thuộc một người.
- `CHARGE(billing_period_id, household_id, fee_type_id)` và `PAYMENT_ALLOCATION(charge_id, payment_id)` để tra công nợ theo kỳ.
- `METER_READING(apartment_id, fee_type_id, period_id)` để lấy cặp chỉ số theo kỳ.

Các index cụ thể cần được M2 kiểm tra theo query thực tế; không cần đặt SLA hoặc tạo thêm index chỉ để tuyên bố hiệu năng.

1. Năm tính phí vệ sinh bắt đầu/kết thúc ngày nào; ngày 28 là ngày chạy hàng tháng hay chu kỳ đặc biệt nào.
2. QR đích/tài khoản, cách ghi tham chiếu và xử lý khoản chuyển sai số tiền; một lần chuyển có thể thanh toán một hay nhiều charge.
3. Quy trình/quyền đảo hoặc điều chỉnh payment sai cùng yêu cầu audit; hiện chỉ là đề xuất.
4. Đồng sở hữu, cardinality hộ active/căn hộ, người có thể thuộc nhiều hộ, và unique ID cư dân/biển số.
5. Đơn vị/chính sách biểu giá điện nước theo kỳ, gồm nhiều bậc hoặc đổi công-tơ.
6. Dữ liệu cá nhân bắt buộc và thời gian lưu hồ sơ/giao dịch.
7. Quyền endpoint cụ thể và tên/trường request-response API cần M1/M2/M3 thống nhất trước tích hợp.

**Không phải schema đã triển khai:** repo `main` tại thời điểm soạn chỉ chứa báo cáo/plan; mã nguồn M1 nằm trên `m1-app-auth-integration` và chỉ có nền auth. Sơ đồ này là thiết kế đề xuất cho T03, không phải migration, API hoàn tất hoặc kết quả test.
