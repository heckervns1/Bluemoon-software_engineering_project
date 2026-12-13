# Báo cáo cá nhân M3 – Tính phí, công nợ và thanh toán

> **Người thực hiện:** Phạm Quỳnh Trang (MSSV: 202417049)  |  **Module:** Engine khoản thu, công nợ và API ghi nhận thanh toán
> **Cập nhật:** 13/12/2026
> Các quy tắc dưới đây là quyết định cho MVP/demo; chúng chưa đồng nghĩa với triển khai hoặc biểu phí chính thức.

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** chuyển các quy tắc thu được xác nhận trong T03 thành engine tính số tiền phải nộp, quản lý snapshot đơn giá, theo dõi số dư/công nợ và API ghi nhận thanh toán có thể kiểm chứng.
- **Phạm vi được giao:** phí vệ sinh năm theo người; phí demo theo diện tích/xe; phí điện/nước theo chỉ số và đơn giá cấu hình; khoản đóng góp tự nguyện; tạo công nợ theo kỳ; thanh toán đúng 100% số dư qua một kênh QR duy nhất và kế toán xác nhận thủ công.
- **Không chấp nhận:** thanh toán một phần, thiếu tiền hoặc trả thừa. Không có tích hợp ngân hàng/tự động đối soát trong MVP.

## 2. Quy tắc nghiệp vụ và đầu việc

| Loại khoản thu | Cách tính / dữ liệu cần có | Giá trị kế hoạch | Xác nhận của nhóm / trạng thái |
|---|---|---|---|
| Vệ sinh (`SANITATION`) | Số người đủ điều kiện × 6.000đ/tháng × 12; thu một lần/năm, không prorata | 72.000đ/người/năm; người mới đến tính ở đợt ngày 28, người chuyển đi tính ngay; tối đa một lần/người/năm tính phí (`charge_residents`) | PO xác nhận 03/12 — Đã cài đặt |
| Dịch vụ (`SERVICE`) | Diện tích căn hộ (`area_m2`) × đơn giá theo tháng | 10.000đ/m²/tháng | PO duyệt làm giá demo 03/12; không phải biểu phí chính thức — Đã cài đặt |
| Quản lý (`MANAGEMENT`) | Diện tích căn hộ (`area_m2`) × đơn giá theo tháng | 7.000đ/m²/tháng | PO duyệt làm giá demo 03/12; không phải biểu phí chính thức — Đã cài đặt |
| Gửi xe (`PARKING`) | Số lượng theo loại xe (`MOTORBIKE`, `CAR`) × đơn giá theo tháng | Xe máy 70.000đ/xe/tháng; ô tô 1.200.000đ/xe/tháng | PO duyệt làm giá demo 03/12; không phải biểu phí chính thức — Đã cài đặt |
| Điện/nước (`ELECTRICITY`, `WATER`) | (Chỉ số mới − chỉ số trước) × đơn giá cấu hình cùng đơn vị | Đơn giá cấu hình qua `POST /api/v1/fee-rates` theo kỳ; không hard-code | Công thức được xác nhận — Đã cài đặt |
| Đóng góp (`CONTRIBUTION`) | Số tiền/đợt do kế toán nhập riêng theo từng hộ (`voluntaryAmountsByHousehold`) | Không mặc định bắt buộc/định kỳ | Đã cài đặt theo FR-14 & BR-02 |

### Hợp đồng API Module M3 (kế thừa nền M1 và bàn giao M5)

Tất cả endpoint sử dụng prefix `/api/v1`, yêu cầu phiên đăng nhập (`ADMIN` hoặc `ACCOUNTANT`), bảo vệ CSRF (`X-XSRF-TOKEN`) cho các request `POST` và trả lỗi chuẩn `application/problem+json` (RFC 9457):

| Method & Endpoint | Quyền | Chức năng & quy tắc đầu vào/ra |
|---|---|---|
| `GET /api/v1/fee-types` | Đã đăng nhập | Lấy danh sách 7 loại khoản thu đã seed (`SANITATION`, `SERVICE`, `MANAGEMENT`, `PARKING`, `ELECTRICITY`, `WATER`, `CONTRIBUTION`). |
| `POST /api/v1/fee-rates` | `ADMIN`, `ACCOUNTANT` | Cấu hình đơn giá mới theo khoảng hiệu lực (`effectiveFrom`, `effectiveTo`); tự động đóng hiệu lực biểu giá cũ và bảo toàn snapshot các khoản đã lập. Với `PARKING`, `vehicleType` nhận cố định `MOTORBIKE` hoặc `CAR`. |
| `POST /api/v1/billing-periods` | `ADMIN`, `ACCOUNTANT` | Tạo kỳ/đợt thu; từ chối trùng tên + loại thu với HTTP `409 DUPLICATE_BILLING_PERIOD`. |
| `POST /api/v1/billing-periods/{periodId}/generate-charges` | `ADMIN`, `ACCOUNTANT` | Tính phí, lưu snapshot `quantity`, `unitRateSnapshotVnd`, `amountDueVnd` vào `charges` và khóa chống trùng năm ở `charge_residents`. Hỗ trợ `runDate` (đợt ngày 28 phí vệ sinh) và `voluntaryAmountsByHousehold` (đóng góp tự nguyện). |
| `GET /api/v1/charges` | Đã đăng nhập | Tra cứu danh sách khoản phải thu, số đã phân bổ và số dư còn lại; hỗ trợ lọc theo `?periodId=`, `?householdId=` hoặc kết hợp đồng thời `?periodId=...&householdId=...`. |
| `POST /api/v1/payments` | `ADMIN`, `ACCOUNTANT` | Kế toán xác nhận thủ công giao dịch thanh toán qua `STATIC_QR` với điều kiện khớp chính xác 100% số dư còn lại. |
| `GET /api/v1/billing-periods/{periodId}/summary` | Đã đăng nhập | Thống kê tổng phải thu, tổng đã thu, dư nợ và số hộ đã hoàn tất nộp phí trong kỳ. |

### Luồng thu phí và thanh toán

Kế toán tạo kỳ thu → hệ thống truy vấn dữ liệu nguồn (căn hộ, nhân khẩu, phương tiện, chỉ số), tính tiền và lưu snapshot → người nộp chuyển đúng số dư qua QR duy nhất → kế toán kiểm tra và xác nhận thủ công qua `POST /api/v1/payments`. Tiền thiếu/thừa (`EXACT_AMOUNT_REQUIRED`) hoặc phương thức khác (`INVALID_PAYMENT_METHOD`) bị từ chối với HTTP `400`.

## 3. Kiểm thử công thức, số dư và bằng chứng

| ID | Tình huống | Đầu vào/rule đã xác nhận | Kết quả mong đợi | Kết quả thực tế | Pass/Fail/Chờ xác nhận/Chưa chạy | Bằng chứng |
|---|---|---|---|---|---|---|
| FEE-01 | Tính phí vệ sinh đủ năm; không prorata khi chuyển đến/đi; không trùng cùng người/năm | 72.000đ/người/năm; người mới đến ở đợt ngày 28, người chuyển đi tính ngay | Đợt chạy 20/12 tính 2 người (đang ở + chuyển đi) = 144.000đ; đợt chạy 28/12 tính thêm 1 người mới đến = 72.000đ | Đợt 20/12 tạo khoản thu `quantity=2`, `amountDueVnd=144000`; đợt 28/12 tạo `quantity=1`, `amountDueVnd=72000` | Pass | `M3BillingAndPaymentTests#fee01_and_pay03_sanitationAnnualRuleDay28MoveOutAndNoDuplicatePerYear` (`.\mvnw.cmd test`, 20/20 pass) |
| FEE-02 | Tính phí theo diện tích và kiểm tra bất biến snapshot | 10.000đ/m²/tháng dịch vụ; 7.000đ/m²/tháng quản lý (giá demo); đổi giá sau khi lập không đổi khoản cũ | Căn 80,5 m² tính phí dịch vụ = 805.000đ; sau khi đổi giá lên 15.000đ/m², khoản cũ giữ nguyên 805.000đ | Hệ thống lưu `amountDueVnd=805000`, `unitRateSnapshotVnd=10000` và giữ nguyên sau `POST /api/v1/fee-rates` mới | Pass | `M3BillingAndPaymentTests#fee02_areaFeesAndSnapshotImmutability` (`.\mvnw.cmd test`, 20/20 pass) |
| FEE-03 | Tính phí theo số lượng/loại xe | 70.000đ/xe máy/tháng; 1.200.000đ/ô tô/tháng (giá demo) | Hộ có 2 xe máy + 1 ô tô = 1.340.000đ | Tạo khoản thu `quantity=3`, `amountDueVnd=1340000` | Pass | `M3BillingAndPaymentTests#fee03_vehicleFeesByType` (`.\mvnw.cmd test`, 20/20 pass) |
| FEE-04 | Tính điện/nước từ hai chỉ số và đơn giá cùng đơn vị | (mới − trước) × đơn giá đã cấu hình (3.000đ/kWh) | Chỉ số 1000 → 1150 (150 kWh) × 3.000đ = 450.000đ | Tạo khoản thu `quantity=150`, `amountDueVnd=450000` | Pass | `M3BillingAndPaymentTests#fee04_utilityUsageWithConfiguredRate` (`.\mvnw.cmd test`, 20/20 pass) |
| FEE-05 | Tính khoản đóng góp được nhập | Số tiền tự nguyện theo hộ (`500.000đ`) | Tạo khoản đóng góp 500.000đ cho hộ được nhập, bỏ qua hộ không nhập | Tạo 1 khoản thu `amountDueVnd=500000` cho hộ hợp lệ | Pass | `M3BillingAndPaymentTests#fee05_voluntaryContributionPerHousehold` (`.\mvnw.cmd test`, 20/20 pass) |
| PAY-01 | Xác nhận chuyển QR đúng toàn bộ số dư, kế toán ghi nhận thủ công | Một QR (`STATIC_QR`); số tiền đúng chính xác toàn bộ số dư (`563.500đ`) | HTTP `201`, lưu giao dịch và phân bổ, số dư hộ về `0`, tổng dư nợ kỳ giảm tương ứng | Trả về `201 Created`, `receivedAmountVnd=563500`, `totalRemainingVnd=420000` (dư nợ hộ còn lại), `paidHouseholdsCount=1` | Pass | `M3BillingAndPaymentTests#pay01_and_pay02_exactQrPaymentAcceptedWhilePartialOverpayAndWrongMethodRejected` |
| PAY-02 | Từ chối thiếu tiền, trả thừa, trả một phần hoặc phương thức khác | Số tiền khác số dư chính xác hoặc phương thức `CASH` khác `STATIC_QR` | HTTP `400 application/problem+json` với mã lỗi rõ ràng, không đổi số dư | Trả về `400` (`EXACT_AMOUNT_REQUIRED` khi nộp 500.000đ/600.000đ; `INVALID_PAYMENT_METHOD` khi dùng `CASH`) | Pass | `M3BillingAndPaymentTests#pay01_and_pay02_exactQrPaymentAcceptedWhilePartialOverpayAndWrongMethodRejected` |
| PAY-03 | Không thu phí vệ sinh trùng khi người chuyển hộ/căn hộ trong cùng năm | Khóa chính `(person_id, fee_type_id, billing_year)` trong `charge_residents` | Cư dân A đã đóng năm 2026 ở hộ HH-101 chuyển sang HH-102 không bị tính phí vệ sinh lần 2 | Cư dân A bị lọc bỏ khi lập kỳ thu mới cho HH-102 trong năm 2026 | Pass | `M3BillingAndPaymentTests#fee01_and_pay03_sanitationAnnualRuleDay28MoveOutAndNoDuplicatePerYear` |

**Trạng thái hiện tại:** Đã hoàn thành triển khai Flyway migration (`V2`), engine tính phí, quản lý công nợ (hỗ trợ lọc kết hợp kỳ và hộ), API thanh toán và kiểm thử tích hợp cục bộ trên H2 (`.\mvnw.cmd test` đạt 20/20 test pass). Sẵn sàng tích hợp với M2 (dữ liệu thực) và M5 (giao diện thu phí/thống kê) ở bước T08.