# Gộp backend M2 + M3

Nền: nhánh `main` (đã có M1 + M2). Thêm phần M3 từ nhánh `m3`.

## Thay đổi
1. Chép package `billing` (main + test) từ nhánh `m3`.
2. `db/migration/V2__blue_moon_schema.sql`: gộp một file duy nhất.
   - Bảng căn hộ/nhân khẩu/chủ sở hữu/hộ/cư dân/xe/chỉ số: theo M2.
   - Bảng loại thu/đơn giá/kỳ thu/khoản phải thu/thanh toán: theo M3 (billing_periods có fee_type_id, charges có status).
   - payments.method chỉ nhận 'STATIC_QR' (BR-06); giữ CHECK billing_year >= 2000.
   - Seed fee_types + fee_rates demo của M3. Bỏ file V2 billing riêng của M3.
3. `common/ApiExceptionHandler.java`: bản M2 + handler `BillingBusinessException` của M3.
4. Thêm `GET /api/v1/billing-periods` (BillingController + FeeBillingService).
5. Sửa test cho khớp schema gộp:
   - M3BillingAndPaymentTests: xóa meter_readings trước billing_periods, thêm apartment_owners.
   - M2ApiIntegrationTest / M2DatabaseSchemaIntegrationTest: insert billing_periods có fee_type_id; 'QR' -> 'STATIC_QR'.

Cần M2, M3 xác nhận các chỗ sửa test thuộc module của mình.
