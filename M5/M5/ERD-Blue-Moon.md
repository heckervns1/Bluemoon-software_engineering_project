# ERD và mô hình dữ liệu — Blue Moon

**Phiên bản:** 0.3 — 04/12/2026, chuyển sang **PostgreSQL** (bản 0.2 viết cho MySQL; kế thừa bản nháp 0.1 của M1 ngày 03/12)
**Trạng thái:** Chờ M2/M3 review. Đây là thiết kế, **chưa** phải migration đã merge. Schema SQL tương ứng (PostgreSQL 15+): [schema-draft-mysql.sql](schema-draft-mysql.sql). Tên file vẫn giữ để không đổi đường dẫn đã chia sẻ, nhưng nội dung đã là PostgreSQL.
**Liên quan:** [SRS](T03-SRS-Blue-Moon.md) · [API](T03-API-contract.md) · [Wireframe](Wireframe-MVP-Blue-Moon.md)

Cách trình bày theo slide C7.4 (tr.14–15): mô hình khái niệm bằng ERD → mô hình logic bằng bảng quan hệ. Tên bảng/cột dùng tiếng Anh snake_case cho khớp `app_users` (V1 của M1). Giá trị trạng thái là mã tiếng Việt không dấu, viết hoa.

## 1. ERD

```mermaid
erDiagram
    APP_USERS ||--o{ BILLING_PERIODS : "tạo"
    APP_USERS ||--o{ PAYMENTS : "xác nhận"
    APARTMENTS ||--o{ APARTMENT_OWNERS : "được sở hữu"
    PERSONS ||--o{ APARTMENT_OWNERS : "sở hữu"
    APARTMENTS ||--o{ HOUSEHOLDS : "có lịch sử hộ ở"
    HOUSEHOLDS ||--|{ HOUSEHOLD_MEMBERS : "gồm"
    PERSONS ||--o{ HOUSEHOLD_MEMBERS : "cư trú"
    PERSONS ||--o{ TEMPORARY_ABSENCES : "tạm vắng"
    HOUSEHOLDS ||--o{ VEHICLES : "đăng ký"
    APARTMENTS ||--o{ METER_READINGS : "có chỉ số"
    FEE_TYPES ||--o{ FEE_RATES : "có đơn giá"
    FEE_TYPES ||--o{ METER_READINGS : "tiện ích"
    BILLING_PERIODS ||--o{ METER_READINGS : "kỳ ghi"
    BILLING_PERIODS ||--o{ CHARGE_RUNS : "có lần lập"
    FEE_TYPES ||--o{ CHARGE_RUNS : "lập cho"
    CHARGE_RUNS ||--o{ CHARGES : "sinh ra"
    HOUSEHOLDS ||--o{ CHARGES : "phải nộp"
    FEE_RATES |o--o{ CHARGES : "snapshot từ"
    METER_READINGS |o--o| CHARGES : "tính từ"
    CHARGES ||--o{ CHARGE_PERSONS : "chi tiết theo người"
    PERSONS ||--o{ CHARGE_PERSONS : "bị tính vệ sinh"
    HOUSEHOLDS ||--o{ PAYMENTS : "thanh toán"
    PAYMENTS ||--|{ PAYMENT_ALLOCATIONS : "trả cho"
    CHARGES ||--o{ PAYMENT_ALLOCATIONS : "được trả bởi"

    APARTMENTS {
        bigint id PK
        varchar code UK "A-1203"
        varchar building
        int floor_no
        decimal area_m2 "> 0"
        varchar status "DANG_SU_DUNG|TRONG|NGUNG_SU_DUNG"
    }
    PERSONS {
        bigint id PK
        varchar full_name
        varchar alias_name
        date date_of_birth
        varchar gender "NAM|NU|KHAC"
        varchar birthplace
        varchar native_place
        varchar ethnicity
        varchar occupation
        varchar workplace
        varchar citizen_id UK "tùy chọn"
        date citizen_id_issued_on
        varchar citizen_id_issued_place
        varchar previous_address
    }
    APARTMENT_OWNERS {
        bigint id PK
        bigint apartment_id FK
        bigint person_id FK
        date active_from
        date active_to
    }
    HOUSEHOLDS {
        bigint id PK
        varchar code UK
        bigint apartment_id FK
        date active_from
        date active_to "NULL = đang ở"
    }
    HOUSEHOLD_MEMBERS {
        bigint id PK
        bigint household_id FK
        bigint person_id FK
        varchar relationship "CHU_HO|VO_CHONG|CON|..."
        varchar residence_type "THUONG_TRU|TAM_TRU"
        date active_from
        date active_to
    }
    TEMPORARY_ABSENCES {
        bigint id PK
        bigint person_id FK
        date from_date
        date to_date
        varchar reason
    }
    VEHICLES {
        bigint id PK
        bigint household_id FK
        varchar vehicle_type "XE_MAY|O_TO"
        varchar plate_number
        date active_from
        date active_to
    }
    FEE_TYPES {
        bigint id PK
        varchar code UK "VE_SINH|DICH_VU|GUI_XE_MAY|..."
        varchar name
        varchar basis "THEO_NGUOI_NAM|THEO_DIEN_TICH|THEO_XE|THEO_CHI_SO|TU_NGUYEN"
        boolean mandatory
        varchar vehicle_type "chỉ với THEO_XE"
    }
    FEE_RATES {
        bigint id PK
        bigint fee_type_id FK
        varchar unit "VND_NGUOI_THANG|VND_M2_THANG|..."
        bigint amount_vnd
        date effective_from
        date effective_to
    }
    BILLING_PERIODS {
        bigint id PK
        varchar name UK
        varchar period_type "THANG|NAM|DOT_DONG_GOP"
        date starts_on
        date ends_on
        smallint billing_year
        bigint min_contribution_vnd
        varchar status "MO|DONG"
    }
    METER_READINGS {
        bigint id PK
        bigint apartment_id FK
        bigint fee_type_id FK "DIEN|NUOC"
        bigint period_id FK
        decimal previous_value
        decimal current_value
        date read_on
    }
    CHARGE_RUNS {
        bigint id PK
        bigint period_id FK
        bigint fee_type_id FK
        int run_seq "1 = lần lập chính"
        varchar run_kind "CHINH|BO_SUNG_NGAY_28|CHUYEN_DI|DONG_GOP"
        date run_on
    }
    CHARGES {
        bigint id PK
        bigint charge_run_id FK
        bigint household_id FK
        bigint period_id FK
        bigint fee_type_id FK
        bigint fee_rate_id FK
        bigint meter_reading_id FK
        decimal quantity
        smallint months
        bigint unit_rate_snapshot_vnd
        bigint amount_due_vnd
        varchar status "CHUA_NOP|DA_NOP"
        int version
    }
    CHARGE_PERSONS {
        bigint id PK
        bigint charge_id FK
        bigint person_id FK
        bigint fee_type_id FK
        smallint billing_year
        bigint amount_due_vnd "72.000"
    }
    PAYMENTS {
        bigint id PK
        bigint household_id FK
        bigint amount_vnd
        varchar method "QR"
        varchar bank_reference
        date received_on
        varchar status "DA_XAC_NHAN|DA_HUY"
        bigint confirmed_by FK
        varchar void_reason
    }
    PAYMENT_ALLOCATIONS {
        bigint payment_id PK
        bigint charge_id PK
        bigint amount_vnd
    }
    APP_USERS {
        bigint id PK
        varchar username UK
        varchar role "ADMIN|ACCOUNTANT"
    }
```

Để sơ đồ dễ đọc, ERD trên lược bớt các quan hệ `created_by`/`recorded_by` tới `APP_USERS`; schema SQL vẫn có đủ khóa ngoại cho các cột này.

## 2. Thực thể và ràng buộc

| Bảng | Ý nghĩa | Khóa / ràng buộc chính | Owner |
|---|---|---|---|
| `apartments` | Căn hộ | UK `code`; `area_m2 > 0` | M2 |
| `persons` | Nhân khẩu, đủ các trường theo slide Pr05 tr.5 | UK `citizen_id` (cho phép NULL); `gender` trong tập cho phép | M2 |
| `apartment_owners` | Sở hữu, tách khỏi cư trú; một người có thể sở hữu nhiều căn | UK `(apartment_id, person_id, active_from)`; ngày hợp lệ | M2 |
| `households` | Một giai đoạn hộ ở tại căn hộ | UK `code`; **partial unique** `ux_households_one_active`: tối đa 1 hộ có `active_to IS NULL` trên mỗi căn | M2 |
| `household_members` | Người thuộc hộ, quan hệ với chủ hộ, thường trú/tạm trú | UK `(household_id, person_id, active_from)`; partial unique `ux_members_person_active` (1 người ≤ 1 hộ đang hoạt động) và `ux_members_one_head` (≤ 1 chủ hộ đang hoạt động/hộ); "ít nhất 1 chủ hộ" kiểm tra ở service | M2 |
| `temporary_absences` | Tạm vắng | Ngày hợp lệ | M2 |
| `vehicles` | Xe của hộ | `vehicle_type ∈ {XE_MAY, O_TO}`; biển số được chuẩn hóa ở service | M2 |
| `meter_readings` | Chỉ số điện/nước | UK `(apartment_id, fee_type_id, period_id)`; `current ≥ previous ≥ 0` | M2 (dùng bởi M3) |
| `fee_types` | Danh mục loại thu, seed sẵn 8 loại; gửi xe máy và gửi ô tô là hai loại riêng | UK `code`; `basis` trong tập cho phép; `vehicle_type` bắt buộc khi và chỉ khi `basis = THEO_XE` | M3 |
| `fee_rates` | Đơn giá có hiệu lực | `amount_vnd ≥ 0`; UK `(fee_type_id, effective_from)`; **`EXCLUDE USING gist`** `ex_rate_overlap` chặn hai khoảng hiệu lực chồng nhau (cần extension `btree_gist`) | M3 |
| `billing_periods` | Kỳ tháng / năm / đợt đóng góp | UK `name`; `ends_on ≥ starts_on` | M3 |
| `charge_runs` | Một lần lập cho (kỳ, loại thu) | **UK `(period_id, fee_type_id, run_seq)`**; `run_seq = 1` là lần lập chính → chặn lập trùng | M3 |
| `charges` | Khoản phải thu của hộ | UK `(charge_run_id, household_id)`; UK `meter_reading_id`; snapshot số lượng/đơn giá/số tháng/thành tiền; `status`, `version` | M3 |
| `charge_persons` | Chi tiết phí vệ sinh theo người | **UK `(person_id, fee_type_id, billing_year)`** → không tính một người hai lần trong năm | M3 |
| `payments` | Giao dịch QR đã xác nhận / đã hủy | `amount_vnd > 0`; `method = 'QR'`; hủy thì bắt buộc có lý do và người hủy | M3 |
| `payment_allocations` | Giao dịch trả cho những khoản nào | PK `(payment_id, charge_id)`; số tiền = thành tiền của khoản; tổng = `payments.amount_vnd` (service) | M3 |

## 3. Cách tính và bất biến

| Loại thu (`basis`) | `quantity` | `months` | `amount_due_vnd` |
|---|---|---|---|
| Vệ sinh (`THEO_NGUOI_NAM`) | số nhân khẩu được tính trong lần lập | 12 | quantity × 6.000 × 12 → 72.000/người; mỗi người có một dòng `charge_persons` |
| Dịch vụ, quản lý (`THEO_DIEN_TICH`) | `area_m2` tại ngày bắt đầu kỳ | 1 | quantity × đơn giá |
| Gửi xe máy / ô tô (`THEO_XE`) | số xe đang theo dõi của hộ thuộc loại xe của loại thu | 1 | quantity × đơn giá |
| Điện, nước (`THEO_CHI_SO`) | `current − previous` | 1 | làm tròn xuống đến đồng (quantity × đơn giá) |
| Đóng góp (`TU_NGUYEN`) | 1 | 1 | số tiền kế toán nhập (≥ `min_contribution_vnd`, > 0) |

**Các bất biến**

1. Tiền luôn là số nguyên VND. Mọi phép tính làm ở server; UI không quyết định thành tiền.
2. Khoản phải thu đã lập không đổi khi đơn giá, diện tích hay nhân khẩu thay đổi về sau (snapshot).
3. Không thanh toán một phần: mỗi khoản chỉ ở `CHUA_NOP` hoặc `DA_NOP`. Khi xác nhận, service khóa các khoản (`SELECT … FOR UPDATE` hoặc so `version`), kiểm tra tất cả còn `CHUA_NOP` và tổng thành tiền = số tiền của giao dịch, rồi ghi `payments`, `payment_allocations` và đổi trạng thái **trong một transaction**.
4. Hủy giao dịch: `payments.status = DA_HUY` kèm lý do; các khoản liên quan trở về `CHUA_NOP`; dòng `payment_allocations` vẫn giữ để lưu lịch sử.
5. Thống kê chỉ cộng các dòng `payment_allocations` có giao dịch `DA_XAC_NHAN`.
6. Lập vệ sinh: ghi `charge_runs`, `charges` và `charge_persons` trong **một transaction**. Nếu vi phạm `uk_cp_person_year` thì rollback cả lần lập, tránh để lại khoản thừa.

**Truy vấn thống kê mẫu (UC-13)**

```sql
SELECT c.fee_type_id,
       SUM(c.amount_due_vnd)                                   AS tong_phai_thu,
       SUM(CASE WHEN c.status = 'DA_NOP' THEN c.amount_due_vnd ELSE 0 END) AS tong_da_thu,
       COUNT(DISTINCT c.household_id)                          AS so_ho,
       COUNT(DISTINCT CASE WHEN c.status = 'DA_NOP' THEN c.household_id END) AS so_ho_da_nop
FROM charges c
WHERE c.period_id = :periodId
GROUP BY c.fee_type_id;
```

## 4. Thay đổi so với bản 0.1 và lý do

| Thay đổi | Lý do |
|---|---|
| Thêm `charge_runs`; UK của `charges` đổi từ `(household, fee_type, period)` thành `(charge_run_id, household_id)` | Bản 0.1 có mâu thuẫn: BR-01 yêu cầu lần lập vệ sinh bổ sung ngày 28 và khi chuyển đi trong cùng năm, nhưng UK cũ chỉ cho mỗi hộ một khoản vệ sinh trong kỳ. Giờ đây chống trùng lần lập chính nhờ `run_seq = 1`, chống trùng theo người nhờ `charge_persons`. |
| Đổi tên `CHARGE_RESIDENT` → `charge_persons`, thêm `id` | Rõ nghĩa hơn; giữ nguyên UK theo người/năm. |
| `charges` thêm `months`, `status`, `version` | Thể hiện công thức × số tháng (vệ sinh 12 tháng); trạng thái nộp; khóa lạc quan khi xác nhận. |
| `payments` thêm `status`, thông tin hủy và `CHECK` | Hỗ trợ BR-07/FR-19, không xóa cứng. |
| `persons` thêm các trường nhân khẩu; thêm `temporary_absences`; `household_members.residence_type` | Đề bài (slide Pr05 tr.5) yêu cầu quản lý nhân khẩu, tạm trú, tạm vắng. |
| `billing_periods` thêm `period_type`, `billing_year`, `min_contribution_vnd` | Phân biệt kỳ tháng/năm/đợt đóng góp; slide Pr06 tr.16 có "số tiền tối thiểu". |
| Gửi xe tách thành hai loại thu `GUI_XE_MAY`, `GUI_O_TO`; bỏ `fee_rates.vehicle_type` | Mỗi loại xe có lần lập chính riêng, nên UK `(charge_run_id, household_id)` vẫn đúng và snapshot giữ đúng đơn giá gốc. Ở bản 0.1, khoản gửi xe chỉ snapshot được một đơn giá trong khi hộ có thể có cả xe máy lẫn ô tô. |
| **0.3:** chuyển sang PostgreSQL: `GENERATED ALWAYS AS IDENTITY`, `TIMESTAMPTZ DEFAULT now()` | Nhóm dùng PostgreSQL. |
| **0.3:** thêm 4 partial unique index và ràng buộc `EXCLUDE` cho đơn giá | PostgreSQL chặn được ngay trong CSDL các quy tắc mà bản MySQL phải để service kiểm tra (FR-04, FR-07, UC-04). Service vẫn nên kiểm tra trước để trả mã lỗi dễ hiểu. |
| `apartment_owners` dùng khóa thay thế `id` | Bản 0.1 ghi PK ghép ở hai chỗ khác nhau (có và không có `active_from`). |
| Sửa tên cột trong mục index (`billing_period_id` → `period_id`) | Thống nhất với ERD. |

## 5. Đã kiểm chứng gì

Ngày 04/12/2026, schema được nạp vào **PostgreSQL 16.15** trong môi trường thử. Bảng `app_users` dùng một bản tạm viết lại theo V1 của M1 cho PostgreSQL, chỉ để chạy thử, không phải file của dự án. Cả 17 bảng đều tạo thành công và seed 8 loại thu. Các ràng buộc sau đã được thử với dữ liệu giả lập và chạy đúng như kỳ vọng:

| Thử | Kết quả |
|---|---|
| Lập lần chính thứ hai cho cùng kỳ + loại thu | Bị chặn bởi `uk_run_seq` |
| Tính phí vệ sinh cùng một người hai lần trong năm 2026 qua lần lập ngày 28 | Bị chặn bởi `uk_cp_person_year` |
| Chỉ số mới < chỉ số trước | Bị chặn bởi `chk_reading_values` |
| Diện tích căn hộ = 0 | Bị chặn bởi `chk_apartments_area` |
| Giao dịch `DA_HUY` không có lý do | Bị chặn bởi `chk_payment_void` |
| Đơn giá mới có hiệu lực chồng lên đơn giá đang dùng | Bị chặn bởi `ex_rate_overlap` |
| Đóng đơn giá cũ (`effective_to`) rồi thêm đơn giá nối tiếp | Thành công |
| Căn hộ có thêm hộ thứ hai đang ở | Bị chặn bởi `ux_households_one_active` |
| Người đang ở hộ này được thêm vào hộ khác | Bị chặn bởi `ux_members_person_active` |
| Thêm chủ hộ thứ hai cho cùng một hộ | Bị chặn bởi `ux_members_one_head` |
| Ghi chuyển đi (`active_to`) rồi thêm vào hộ mới | Thành công |
| Ghi giao dịch hợp lệ trong transaction có `SELECT … FOR UPDATE` | Khoản chuyển sang `DA_NOP`; thống kê kỳ = 144.000 |
| Chèn `id` thủ công | Bị chặn (`GENERATED ALWAYS AS IDENTITY`) |
| Loại thu `THEO_XE` thiếu loại xe; loại thu theo diện tích lại có loại xe | Bị chặn bởi `chk_fee_types_vehicle` |
| Hộ có 2 xe máy + 1 ô tô (hai khoản gửi xe) | 140.000 + 1.200.000 = 1.340.000 (khớp AC-13) |
| Phí dịch vụ căn 75 m² × 10.000 | 750.000 (khớp AC-12) |

**Chưa kiểm chứng:** chưa chạy qua Flyway/Spring trong `./mvnw test` (môi trường kiểm tra không tải được Maven), và V1 thật của M1 cho PostgreSQL chưa có. M2 cần chạy lại khi đưa schema vào migration. Các quy tắc còn ghi "kiểm tra ở service" chưa có code.
