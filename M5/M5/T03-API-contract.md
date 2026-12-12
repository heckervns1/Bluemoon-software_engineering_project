# API contract nghiệp vụ — bản nháp T03

**Phiên bản:** 0.2, 04/12/2026 (bổ sung ánh xạ lỗi PostgreSQL) · **Trạng thái:** Đề xuất để M2/M3 (backend) và M4/M5 (UI) thống nhất trước khi code. Chưa endpoint nào được hiện thực.
**Liên quan:** [SRS](T03-SRS-Blue-Moon.md) · [ERD](ERD-Blue-Moon.md) · contract nền ở `reports/M1-khung-ung-dung-tich-hop.md` §3

## 1. Quy ước chung (kế thừa M1)

- Base path `/api/v1`; JSON UTF-8. Mọi request ghi (`POST/PUT/PATCH/DELETE`) phải gửi header CSRF `X-XSRF-TOKEN`.
- Ngày dùng `YYYY-MM-DD`; thời điểm dùng ISO 8601 UTC. Tiền là **số nguyên VND** (`amountVnd: 750000`); số lượng/chỉ số là chuỗi số thập phân hoặc number có tối đa 2 chữ số lẻ.
- Danh sách: `?page=0&size=20&sort=code,asc` → `{"items": [...], "page": 0, "size": 20, "totalItems": 135}`.
- Lỗi: `application/problem+json` với `code` (xem §4). Quyền: **A** = ADMIN, **K** = ACCOUNTANT; *đọc* = cả hai vai trò được gọi `GET`.
- Mã trạng thái và enum dùng đúng giá trị trong schema (`CHUA_NOP`, `DA_NOP`, `XE_MAY`…).

## 2. Dữ liệu cư trú (owner backend M2, UI M4)

| Method & path | Quyền | Mục đích / body chính | Lỗi đặc thù |
|---|---|---|---|
| `GET /apartments?q=&status=` | đọc | Danh sách căn hộ kèm `ownerNames`, `currentHouseholdCode`, `memberCount` | |
| `POST /apartments` | A | `{code, building, floorNo, areaM2, status}` → `201` | `409` mã trùng |
| `GET /apartments/{id}` | đọc | Chi tiết: chủ sở hữu, hộ hiện tại, nhân khẩu, xe | `404` |
| `PUT /apartments/{id}` | A | Cập nhật thông tin căn hộ | `400`, `409` |
| `POST /apartments/{id}/owners` | A | `{personId, activeFrom}` | `400` |
| `PATCH /apartment-owners/{id}` | A | `{activeTo}`: kết thúc sở hữu | |
| `GET /persons?q=&residenceType=` | đọc | Tra cứu nhân khẩu (FR-21) | |
| `POST /persons`, `PUT /persons/{id}` | A | Các trường theo FR-16 | `409` CCCD trùng |
| `POST /households` | A | `{code, apartmentId, activeFrom, head: {personId, residenceType}}` → tạo hộ kèm chủ hộ | `409 HOUSEHOLD_ACTIVE_EXISTS` |
| `GET /households/{id}` | đọc | Hộ, thành viên (đang ở + lịch sử), xe, tạm vắng | |
| `POST /households/{id}/members` | A | Chuyển đến/thêm: `{personId, relationship, residenceType, activeFrom}` | `409 PERSON_ALREADY_IN_HOUSEHOLD` |
| `POST /households/{id}/members/{memberId}/move-out` | A | `{activeTo}`. Response có `sanitationPending: true` nếu người này chưa bị tính phí vệ sinh năm nay (UC-04 2a) | |
| `POST /households/{id}/change-head` | A | `{newHeadPersonId, effectiveFrom}` | `400` |
| `POST /persons/{id}/absences` | A | Tạm vắng `{fromDate, toDate, reason}` | |
| `GET /vehicles?q=&type=` · `POST /households/{id}/vehicles` · `PATCH /vehicles/{id}` | đọc · A · A | `{vehicleType, plateNumber, activeFrom}`; `PATCH {activeTo}` để ngừng theo dõi | `400` biển số rỗng |
| `GET /meter-readings?periodId=&feeTypeCode=DIEN` | đọc | Bảng chỉ số kỳ: mỗi căn có `previousValue` gợi ý và `currentValue` (nếu đã nhập) | |
| `POST /meter-readings` | A, K | `{apartmentId, feeTypeCode, periodId, previousValue?, currentValue, readOn}`; bỏ `previousValue` thì server lấy lần ghi trước | `400 READING_DECREASED`, `409` đã ghi |

## 3. Thu phí (owner backend M3, UI M5)

| Method & path | Quyền | Mục đích / body chính | Lỗi đặc thù |
|---|---|---|---|
| `GET /fee-types` | đọc | 8 loại thu kèm `currentRate` | |
| `POST /fee-types` · `PUT /fee-types/{id}` | A, K | Thêm/sửa loại thu (chủ yếu dùng cho loại đóng góp) | `409` code trùng |
| `GET /fee-types/{id}/rates` · `POST /fee-types/{id}/rates` | đọc · A, K | `{unit, amountVnd, effectiveFrom, effectiveTo?}`. Server tự đóng `effectiveTo` của đơn giá trước | `409 RATE_OVERLAP` |
| `GET /billing-periods?type=&status=` | đọc | Danh sách kỳ kèm `totalDueVnd`, `totalPaidVnd` | |
| `POST /billing-periods` | K | `{name, periodType, startsOn, endsOn, billingYear, minContributionVnd?}` | `409` tên trùng |
| `PATCH /billing-periods/{id}` | K | `{status: "DONG"}` | |
| `POST /billing-periods/{id}/charge-runs/preview` | K | `{feeTypeCode, runKind}` → `{lines:[{householdId, householdCode, apartmentCode, quantity, months, unitRateVnd, amountDueVnd}], skipped:[{householdCode, reason}], totalVnd}`. **Không ghi DB** | `400 RATE_NOT_FOUND` |
| `POST /billing-periods/{id}/charge-runs` | K | Cùng body; server **tính lại**, không tin số từ client → `201 {runId, createdCount, skipped, totalVnd}` | `409` lần lập chính đã có |
| `GET /charges?householdId=&periodId=&feeTypeCode=&status=` | đọc | Khoản phải thu (công nợ khi lọc `status=CHUA_NOP`) | |
| `POST /billing-periods/{id}/contributions` | K | Đợt đóng góp: `{householdId, amountVnd}` → tạo khoản bằng đúng số tiền (FR-17) | `400 BELOW_MINIMUM`, `409` |
| `POST /payments/qr-request` | K | `{householdId, chargeIds:[…]}` → `{amountVnd, transferNote:"BM A-1203 H001 #<chargeIds>", qrImageUrl}`. Không ghi DB | `400` khoản khác hộ hoặc đã nộp |
| `POST /payments` | K | `{householdId, chargeIds, amountVnd, bankReference?, receivedOn}` → `201` biên nhận. Server kiểm tra `amountVnd` = tổng thành tiền và các khoản còn `CHUA_NOP` | `400 AMOUNT_MISMATCH`, `409 CHARGE_ALREADY_PAID` |
| `GET /payments?householdId=&periodId=&status=` · `GET /payments/{id}` | đọc | Lịch sử giao dịch kèm danh sách khoản | |
| `POST /payments/{id}/void` | K | `{reason}` (bắt buộc) → giao dịch `DA_HUY`, khoản trở về `CHUA_NOP` | `409` đã hủy |
| `GET /reports/periods/{id}/summary` | đọc | `{totalDueVnd, totalPaidVnd, remainingVnd, householdCount, paidHouseholdCount, byFeeType:[…]}` | |
| `GET /reports/periods/{id}/households` | đọc | Bảng theo hộ: các khoản phải thu, đã nộp, còn lại | |
| `GET /reports/residents/summary` | đọc | Số nhân khẩu theo thường trú/tạm trú/tạm vắng (FR-21) | |

`qrImageUrl` trỏ tới ảnh QR tĩnh đã cấu hình ngoài source (biến môi trường/thư mục cấu hình). Trong demo dùng ảnh QR giả có chữ "DEMO". Hệ thống không gọi API ngân hàng.

## 4. Mã lỗi nghiệp vụ bổ sung

Các mã chung của M1 giữ nguyên (`VALIDATION_FAILED`, `UNAUTHENTICATED`, `FORBIDDEN`, `NOT_FOUND`, `RESOURCE_CONFLICT`…). Bổ sung:

| HTTP | `code` | Khi nào |
|---|---|---|
| 400 | `RATE_NOT_FOUND` | Không có đơn giá hiệu lực tại ngày bắt đầu kỳ |
| 400 | `READING_DECREASED` | Chỉ số mới < chỉ số trước |
| 400 | `AMOUNT_MISMATCH` | Số tiền xác nhận ≠ tổng thành tiền các khoản |
| 400 | `BELOW_MINIMUM` | Tiền ủng hộ < mức tối thiểu của đợt hoặc ≤ 0 |
| 409 | `HOUSEHOLD_ACTIVE_EXISTS` | Căn hộ đã có hộ đang ở |
| 409 | `PERSON_ALREADY_IN_HOUSEHOLD` | Người đang thuộc một hộ khác |
| 409 | `RATE_OVERLAP` | Khoảng hiệu lực đơn giá bị chồng |
| 409 | `CHARGE_RUN_EXISTS` | Lần lập chính của kỳ + loại thu đã có |
| 409 | `CHARGE_ALREADY_PAID` | Có khoản đã được người khác xác nhận (xung đột đồng thời) |

**Ánh xạ lỗi từ PostgreSQL:** service nên kiểm tra trước để trả `code` ở trên. Nếu vẫn bị CSDL chặn (do request chạy đồng thời), handler chung chuyển SQLSTATE `23505` (unique) và `23P01` (exclusion) thành `409`, dựa vào tên constraint: `uk_run_seq` → `CHARGE_RUN_EXISTS`, `ex_rate_overlap` → `RATE_OVERLAP`, `ux_households_one_active` → `HOUSEHOLD_ACTIVE_EXISTS`, `ux_members_person_active` → `PERSON_ALREADY_IN_HOUSEHOLD`. SQLSTATE `23514` (check) chuyển thành `400 VALIDATION_FAILED`. Không trả nguyên văn thông báo lỗi SQL về client.

## 5. Ví dụ: xác nhận thanh toán

```http
POST /api/v1/payments
Content-Type: application/json
X-XSRF-TOKEN: <token>

{"householdId": 12, "chargeIds": [301, 302], "amountVnd": 1275000,
 "bankReference": "FT-DEMO-0001", "receivedOn": "2026-12-05"}
```

```json
{"id": 88, "householdId": 12, "amountVnd": 1275000, "status": "DA_XAC_NHAN",
 "charges": [{"id": 301, "feeTypeCode": "DICH_VU", "amountVnd": 750000},
             {"id": 302, "feeTypeCode": "QUAN_LY", "amountVnd": 525000}],
 "confirmedBy": "ke-toan-01", "confirmedAt": "2026-12-05T03:10:00Z"}
```

Ví dụ dùng dữ liệu giả lập và giá demo BR-03 (căn 75 m²).
