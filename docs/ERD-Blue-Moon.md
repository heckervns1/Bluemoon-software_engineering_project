# ERD và mô hình dữ liệu — Blue Moon

**Phiên bản:** Bản nháp T03, 03/12/2026

**Trạng thái:** Mô hình khái niệm để M2/M3 review; chưa phải migration/schema đã triển khai.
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
    HOUSEHOLD {
        bigint id PK
        bigint apartment_id FK
        string household_code
        date active_from
        date active_to
        string status
    }
    RESIDENT {
        bigint id PK
        string display_name
        string status
    }
    HOUSEHOLD_RESIDENT {
        bigint household_id PK, FK
        bigint resident_id PK, FK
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
    HOUSEHOLD ||--o{ HOUSEHOLD_RESIDENT : includes
    RESIDENT ||--o{ HOUSEHOLD_RESIDENT : occupies
    HOUSEHOLD ||--o{ VEHICLE : registers
    FEE_TYPE ||--o{ FEE_RATE : has_versions
    APARTMENT ||--o{ METER_READING : has
    FEE_TYPE ||--o{ METER_READING : measures
    BILLING_PERIOD ||--o{ METER_READING : contains
    HOUSEHOLD ||--o{ CHARGE : owes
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
| `HOUSEHOLD` | Một giai đoạn hộ cư trú gắn căn hộ; cho phép lưu lịch sử khi đổi hộ. | PK `id`; FK căn hộ; ngày kết thúc không trước ngày bắt đầu; cần chốt có tối đa một hộ active/căn hộ hay không. |
| `RESIDENT` | Hồ sơ cư dân tối thiểu dùng cho nghiệp vụ. | PK `id`; chỉ lưu dữ liệu cần thiết, không yêu cầu số giấy tờ tùy thân trong MVP. |
| `HOUSEHOLD_RESIDENT` | Quan hệ cư dân–hộ và khoảng thời gian cư trú. | PK ghép `(household_id, resident_id, active_from)` hoặc id riêng; lưu lịch sử; không đếm thành viên đã hết hiệu lực cho kỳ hiện tại. |
| `VEHICLE` | Phương tiện thuộc hộ, loại xe, biển số, trạng thái. | PK `id`; FK hộ; chuẩn hóa biển số trước khi so trùng; phạm vi uniqueness theo toàn hệ thống/hộ cần PO xác nhận. |
| `FEE_TYPE` | Danh mục khoản thu và căn cứ tính (`PER_PERSON`, `PER_AREA`, `PER_VEHICLE`, `PER_USAGE`, `VOLUNTARY`). | PK `id`; unique `code`; loại đóng góp không mặc định bắt buộc/đơn giá. |
| `FEE_RATE` | Phiên bản đơn giá và đơn vị theo khoảng hiệu lực. | PK `id`; FK loại thu; VND là số nguyên không âm; khoảng hiệu lực không chồng lấn với cùng tổ hợp loại/loại xe/đơn vị; không có mức giá cố định trong DDL. |
| `BILLING_PERIOD` | Kỳ/đợt thu dùng để gom khoản phải thu và báo cáo. | PK `id`; ngày bắt đầu ≤ ngày kết thúc; trạng thái dự kiến `DRAFT/OPEN/CLOSED`; khóa chống lập trùng cần được chốt theo loại thu. |
| `METER_READING` | Chỉ số trước/sau theo căn hộ, tiện ích và kỳ. | PK `id`; FK căn hộ/loại thu/kỳ; chỉ số hiện tại ≥ chỉ số trước; unique `(apartment_id, fee_type_id, period_id)` nếu mỗi tiện ích có một lần chốt/kỳ. |
| `CHARGE` | Khoản phải thu của một hộ trong kỳ. Lưu `quantity`, đơn giá snapshot và tổng VND. | PK `id`; FK hộ/loại thu/kỳ; unique `(household_id, fee_type_id, period_id)` cho lần lập thường; `amount_due_vnd >= 0`; điều chỉnh tạo bản ghi có truy vết thay vì sửa âm thầm. |
| `PAYMENT` | Một lần kế toán ghi nhận tiền đã nhận của hộ. | PK `id`; FK hộ/người ghi; amount > 0; `method` là ghi nhận thủ công trong MVP; không coi đây là giao dịch ngân hàng đã đối soát. |
| `PAYMENT_ALLOCATION` | Phân bổ một lần nộp vào một hay nhiều khoản phải thu. | PK ghép `(payment_id, charge_id)`; allocation > 0; tổng allocation không vượt payment; allocation cho charge cùng hộ; không vượt số dư nếu chính sách không cho trả thừa. |

## 3. Bất biến và cách tính

- Tiền VND lưu số nguyên; số lượng/diện tích/chỉ số dùng kiểu decimal có độ chính xác cấu hình, không dùng float cho tiền.
- `amount_due_vnd` được tính ở server và snapshot vào `CHARGE`; UI không được quyết định số tiền cuối cùng.
- Vệ sinh theo quy tắc course: `số nhân khẩu áp dụng × 6.000 × 12` cho một kỳ năm. Cần xác định snapshot cư dân tại ngày nào trước khi xây engine.
- Phí diện tích: `area_m2 × unit_rate`; phí xe: `số xe theo loại × unit_rate`; tiện ích: `(current_value - previous_value) × rate`. Các biểu giá là dữ liệu cấu hình/versioned, không phải hằng số trong schema hoặc source.
- Đóng góp: amount theo hộ/đợt; không tự gán rate mặc định toàn hộ.
- Số dư một charge = `amount_due_vnd - SUM(PAYMENT_ALLOCATION.allocated_amount_vnd)`. Chặn allocation vượt charge khi nhóm chọn chính sách không trả thừa.
- Thao tác ghi payment và allocation phải atomic; tổng báo cáo phải lấy từ các bản ghi giao dịch/phân bổ còn hiệu lực.
- Rate/quantity snapshot bảo đảm bản ghi lịch sử không đổi khi hồ sơ hoặc đơn giá hiện tại thay đổi.

## 4. Quyết định cần M2/M3/PO review

1. Mô hình một hộ active trên một căn hộ và vòng đời đổi chủ/đổi hộ; cư dân có thể đồng thời là thành viên nhiều hộ không.
2. Ngày chốt nhân khẩu cho phí năm; quy tắc xe ngừng hoạt động/chuyển hộ giữa kỳ.
3. Độ chính xác/đơn vị diện tích và chỉ số; đơn giá điện/nước một bậc hay nhiều bậc.
4. Khóa chống trùng kỳ thu, xử lý lập lại kỳ và cách điều chỉnh khoản đã phát hành.
5. Cho phép trả một phần, trả thừa/tín dụng, hoàn tiền, xóa/hủy giao dịch và thứ tự phân bổ.
6. Dữ liệu cá nhân nào thật sự bắt buộc; thời gian lưu hồ sơ/giao dịch và audit log.
7. Quyền endpoint cụ thể và tên/trường request-response API phải được thống nhất với M1 trước tích hợp.

**Không phải schema đã triển khai:** repo `main` tại thời điểm soạn chỉ chứa báo cáo/plan; mã nguồn M1 nằm trên `m1-app-auth-integration` và chỉ có nền auth. Sơ đồ này là thiết kế đề xuất cho T03, không phải migration, API hoàn tất hoặc kết quả test.
