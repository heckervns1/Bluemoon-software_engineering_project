# Báo cáo cá nhân M5 – Giao diện khoản thu, thanh toán và thống kê

> **Người thực hiện:** Nguyễn Thị Minh Ngọc  |  **Module:** UI khoản thu, thanh toán, công nợ và thống kê
> Chỉ cập nhật file M5 của bạn. Ghi kết quả kiểm thử thực tế; không tạo số liệu demo như kết quả thật và không đưa thông tin tài khoản/thanh toán thật vào báo cáo.

<!--
GỢI Ý ĐIỀN (Claude soạn từ code src_m5_frontend/billing, BillingController/FeeBillingService của M3,
SRS T03 và Wireframe MVP). Những chỗ đánh dấu [CẦN BẠN XÁC NHẬN] là thông tin mình không thể biết từ repo
(ngày làm thật, kết quả chạy test, đường dẫn ảnh). Mọi test đang để "Chưa chạy": chỉ đổi sang Pass/Fail
sau khi bạn chạy thật. Xoá khối chú thích này khi nộp.
-->

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** cung cấp giao diện để theo dõi khoản thu, ghi nhận tiền đã nộp/còn thiếu và xem thống kê.
- **Phạm vi được giao:** UI khoản thu/thanh toán/công nợ/thống kê; kết nối API M3 hoặc dữ liệu mẫu ban đầu; test case, kết quả test và ảnh demo.
- **Ngoài phạm vi hoặc chưa xác nhận:** cổng thanh toán/QR nếu nhóm chưa thống nhất và tích hợp; hiển thị ảnh mã QR thật (UI chỉ mô tả kênh QR duy nhất, chưa có ảnh QR/tài khoản đích); tự động đối soát ngân hàng; thanh toán một phần/trả thừa (BR-06 không cho phép); xuất báo cáo (nút để disabled, chờ nhóm chốt định dạng); đóng/mở kỳ thu từ UI; màn hình lịch sử giao dịch chi tiết (M3 chưa có API `GET /payments`).
- **Stack/UI framework được nhóm xác nhận:** React + TypeScript (Vite), gọi REST JSON `/api/v1` của Spring Boot (theo M1); dùng chung component `StateBlock`, `Field`, `useLoad`, CSS `mgmt-*` của M4, thêm `billing.css` riêng cho M5. Không dùng thư viện UI ngoài.

## 2. Đầu việc và nội dung cần cập nhật

| Đầu việc | Nội dung cần viết/cung cấp bằng chứng | Trạng thái |
|---|---|---|
| Màn hình khoản thu | Tab **"Khoản thu & kỳ thu"** (`PeriodsView.tsx`): danh sách kỳ thu (tên, loại thu, từ–đến ngày, trạng thái Nháp/Đang thu/Đã đóng); form **Tạo kỳ thu** (tên, loại khoản thu, từ/đến ngày, kiểm tra tên rỗng và ngày kết thúc < ngày bắt đầu); form **Cấu hình đơn giá** (loại thu, loại xe nếu là phí xe, đơn vị, đơn giá VND nguyên không âm, hiệu lực từ); **Lập khoản phải thu** (ngày chạy – ảnh hưởng quy tắc ngày 28 của phí vệ sinh; khoản đóng góp nhập số tiền theo từng hộ); bảng khoản phải thu: căn hộ, hộ, số lượng, đơn giá snapshot, phải thu, đã nộp, còn lại, trạng thái; hiển thị cảnh báo hộ bị bỏ qua (`skippedWarnings`). Đơn giá chỉ hiển thị theo dữ liệu server (giá demo đã được PO duyệt 03/12), UI không hard-code. | Đã làm, chờ chạy test |
| Ghi nhận thanh toán | Tab **"Thanh toán"** (`PaymentsView.tsx`): chọn kỳ → danh sách khoản còn nợ (tìm theo mã hộ/mã căn, tuỳ chọn hiện cả khoản đã nộp) → "Ghi nhận tiền" → hộp thoại số dư **chỉ đọc** (= 100% số dư còn lại), tham chiếu giao dịch tuỳ chọn, checkbox "Tôi đã kiểm tra và nhận đúng …" bắt buộc trước khi nút xác nhận được bật → `POST /payments` với `method = STATIC_QR` → thông báo thành công và tải lại danh sách. Lỗi từ server (`EXACT_AMOUNT_REQUIRED`, `CHARGE_ALREADY_PAID`, `CHARGE_NOT_FOUND`, `CSRF_INVALID`…) hiển thị trong `role="alert"`. Đây là **ghi nhận thủ công** của kế toán, không phải thanh toán trực tuyến. | Đã làm, chờ chạy test |
| Công nợ và lịch sử | Tab **"Công nợ & thống kê"** (`ReportView.tsx`): bảng theo kỳ gồm phải thu / đã nộp (`allocatedAmountVnd`) / còn lại / trạng thái Còn nợ–Đã nộp, lọc theo trạng thái và tìm hộ/căn. Nguồn: `GET /charges?periodId=`; mã hộ/mã căn tra từ `GET /households`, `GET /apartments` của M2. Trạng thái rỗng: "Kỳ này chưa có khoản phải thu" / "Không có khoản nào khớp bộ lọc"; lỗi API hiển thị qua `StateBlock`. **Chưa có** xem lịch sử từng giao dịch thanh toán (thiếu API). | Làm một phần |
| Thống kê | Theo **kỳ thu** (chọn kỳ): 4 thẻ Tổng phải thu, Tổng đã thu, Còn lại, Hộ đã nộp x/y (%), lấy từ `GET /billing-periods/{id}/summary`. **Đối chiếu tự động**: UI cộng lại `amountDueVnd` và `allocatedAmountVnd` từ danh sách charges và so với summary của server, hiện thông báo khớp/không khớp. Giới hạn: chưa lọc theo tòa/loại thu nhiều kỳ, chưa thống kê liên kỳ, chưa xuất báo cáo. | Đã làm, chờ chạy test |
| Test và demo | Test case PAY-UI-01..03, STAT-01..02, UI-ERR-01 ở mục 4; ảnh demo lưu tại [CẦN BẠN XÁC NHẬN: ví dụ `M5/screenshots/`], dữ liệu hộ/căn là dữ liệu giả lập. | Chưa chạy |

### Luồng và giao diện

- **Wireframe/thiết kế (liên kết):** [Wireframe MVP §5 Khoản thu, §6 Ghi nhận thanh toán, §7 Công nợ và báo cáo](../Bluemoon-moi/docs/Wireframe-MVP-Blue-Moon.md)
- **Luồng từ khoản thu đến lịch sử thanh toán/công nợ:** Cấu hình đơn giá → Tạo kỳ thu → Lập khoản phải thu (server tính và lưu snapshot) → tab Thanh toán: chọn kỳ, chọn hộ còn nợ → người nộp chuyển đúng số dư qua QR duy nhất → kế toán tick xác nhận đã nhận đủ → `POST /payments` → số dư về 0, trạng thái "Đã nộp" → tab Công nợ & thống kê cập nhật tổng đã thu/còn lại và số hộ đã nộp.
- **Các trạng thái UI (đang tải, rỗng, lỗi, thành công):** đang tải và lỗi dùng `StateBlock` cho mọi lần gọi API; rỗng có thông điệp riêng ("Chưa có kỳ thu nào…", "Kỳ này chưa có khoản phải thu", "Không còn khoản nào cần thu khớp bộ lọc"); thành công: thông báo `role="status"` sau khi ghi nhận tiền; nút xác nhận hiện "Đang ghi nhận…" và bị khoá khi đang gửi để tránh gửi trùng; lỗi validate phía client hiện ngay trên form trước khi gọi API.
- **Đơn giá/quy tắc được nhóm xác nhận, nguồn xác nhận:** vệ sinh 72.000đ/người/năm, người mới đến tính ở đợt ngày 28 (PO xác nhận 03/12); dịch vụ 10.000đ/m²/tháng, quản lý 7.000đ/m²/tháng, xe máy 70.000đ, ô tô 1.200.000đ/xe/tháng (giá demo PO duyệt 03/12, không phải biểu phí chính thức); điện/nước = (chỉ số mới − cũ) × đơn giá cấu hình; thanh toán chỉ một kênh `STATIC_QR`, đúng 100% số dư (BR-06). Nguồn: báo cáo M3 §2, SRS T03 §7.
- **Screenshot thực tế (đường dẫn + caption):** [CẦN BẠN XÁC NHẬN] gợi ý chụp: Hình 1 – Tạo kỳ thu & cấu hình đơn giá; Hình 2 – Kết quả lập khoản phải thu (có cảnh báo hộ bị bỏ qua nếu có); Hình 3 – Hộp thoại ghi nhận thanh toán QR; Hình 4 – Thông báo ghi nhận thành công; Hình 5 – Thẻ thống kê + dòng đối chiếu khớp; Hình 6 – Thông báo lỗi khi API trả lỗi.

### Tích hợp API M3

| Màn hình/luồng | Endpoint hoặc dữ liệu | Trạng thái tích hợp (API/thử nghiệm dữ liệu mẫu/chưa làm) | Vấn đề cần phối hợp |
|---|---|---|---|
| Danh sách loại thu | `GET /api/v1/fee-types` | API | — |
| Cấu hình đơn giá | `POST /api/v1/fee-rates` | API (ADMIN/ACCOUNTANT) | Chưa có API xem danh sách đơn giá đang hiệu lực để hiển thị trong form (wireframe §5) |
| Danh sách/tạo kỳ thu | `GET`, `POST /api/v1/billing-periods` | API | Chưa có API đóng/mở kỳ thu |
| Lập khoản phải thu | `POST /api/v1/billing-periods/{id}/generate-charges` | API | Wireframe yêu cầu "Xem trước" trước khi lập; M3 chưa có endpoint preview nên UI lập trực tiếp |
| Khoản phải thu / công nợ | `GET /api/v1/charges?periodId=` | API | — |
| Ghi nhận thanh toán | `POST /api/v1/payments` (`method=STATIC_QR`) | API | Chưa có thông tin QR/tài khoản đích để hiển thị |
| Lịch sử thanh toán | (chưa có `GET /api/v1/payments`) | Chưa làm | Cần M3 bổ sung API liệt kê payment theo hộ/charge (FR-11) |
| Thống kê kỳ | `GET /api/v1/billing-periods/{id}/summary` | API | Chưa có thống kê theo tòa/nhiều kỳ |
| Tên hộ/căn hộ | `GET /api/v1/households`, `GET /api/v1/apartments` (M2) | API | — |

## 3. Nhật ký cập nhật hằng ngày (01/12–10/12/2026)

<!-- [CẦN BẠN XÁC NHẬN] Đây là khung gợi ý theo kế hoạch 10 ngày (T03 chốt 02/12, T07 hạn 06/12, T08/T09).
     Sửa lại đúng ngày bạn thực sự làm và thêm bằng chứng (commit, PR, ảnh). -->

| Ngày | Việc đã làm / trạng thái | Kết quả hoặc bằng chứng thực tế | Việc tiếp theo / blocker |
|---|---|---|---|
| 01/12 | Đọc đề, tham gia chốt SRS và wireframe phần thu phí | Góp ý wireframe §5–7 | Chờ chốt quy tắc phí |
| 02/12 | Rà wireframe §5–7, liệt kê màn hình và trạng thái UI cho M5 | T03 chốt/merge `main` | Chờ M3 chốt DTO |
| 03/12 | Ghi nhận đơn giá PO xác nhận; dựng khung tab M5 trong Management | | Chờ API M3 |
| 04/12 | Viết `billingApi.ts` theo `BillingDtos.java`; màn hình kỳ thu | | |
| 05/12 | Form tạo kỳ thu, cấu hình đơn giá, lập khoản phải thu | | |
| 06/12 | Màn hình Thanh toán (hộp thoại QR, xác nhận thủ công) | | Hạn T07 |
| 07/12 | Màn hình Công nợ & thống kê + đối chiếu summary | | Chờ backend gộp M2+M3 |
| 08/12 | Tích hợp với backend gộp, chạy luồng đầu-cuối | | T08/T09 |
| 09/12 | Chạy test case M5, sửa lỗi | | |
| 10/12 | Chụp ảnh demo, hoàn thiện báo cáo | | |

## 4. Kiểm thử thanh toán, công nợ, thống kê và bằng chứng

Điền dữ liệu giả lập/đã ẩn danh, kỳ vọng theo rule đã chốt và kết quả sau khi chạy. Nếu API hoặc đơn giá chưa xác nhận, ghi rõ và để test chờ.

| ID | Tình huống | Điều kiện/dữ liệu giả lập | Kết quả mong đợi | Kết quả thực tế | Pass/Fail/Chờ xác nhận/Chưa chạy | Bằng chứng |
|---|---|---|---|---|---|---|
| PAY-UI-01 | Ghi nhận thanh toán hợp lệ | Đăng nhập ACCOUNTANT; kỳ "Phí dịch vụ T12/2026", căn giả lập 60 m² → phải thu 600.000đ; tick xác nhận, tham chiếu "TEST-001" | Nút xác nhận chỉ bật khi đã tick; gửi đúng 600.000đ; hiện "Đã ghi nhận 600.000 đ cho …"; dòng chuyển "Đã nộp", còn lại 0 đ |  | Chưa chạy |  |
| PAY-UI-02 | Hiển thị khoản nộp một phần/còn thiếu | Cùng kỳ, một hộ đã nộp, một hộ chưa nộp; thử gọi API với số tiền ≠ số dư (vd 300.000đ) | UI không cho nhập số tiền (chỉ đọc = số dư); hộ chưa nộp hiện "Còn nợ" và số còn lại; API từ chối `400 EXACT_AMOUNT_REQUIRED`, UI hiện thông báo lỗi |  | Chưa chạy |  |
| PAY-UI-03 | Xem lịch sử thanh toán theo hộ/khoản thu | Hộ đã nộp ở PAY-UI-01 | Tab Công nợ: lọc "Đã nộp" + tìm mã hộ thấy đúng dòng, đã nộp = phải thu. Lịch sử từng giao dịch: chưa có API | | Chờ xác nhận (thiếu API `GET /payments`) |  |
| STAT-01 | Tổng hợp thống kê trong kỳ | Kỳ có 3 khoản phải thu giả lập, 1 khoản đã nộp | Tổng phải thu = tổng 3 khoản; Tổng đã thu = khoản đã nộp; Còn lại = hiệu; "Hộ đã nộp 1/3 (33%)" |  | Chưa chạy |  |
| STAT-02 | Lọc/đối chiếu thống kê và dữ liệu nguồn | Kỳ ở STAT-01; đổi bộ lọc Tất cả/Còn nợ/Đã nộp | Bộ lọc chỉ đổi bảng, không đổi thẻ tổng; dòng đối chiếu hiện "khớp" (tổng từ `/charges` = `/summary`) |  | Chưa chạy |  |
| UI-ERR-01 | Hiển thị lỗi API hoặc dữ liệu không hợp lệ | (a) tắt backend rồi mở tab; (b) tạo kỳ thu tên rỗng hoặc ngày kết thúc < bắt đầu; (c) đơn giá âm/không nguyên; (d) ghi nhận lại khoản đã nộp ở tab khác | (a) thông báo lỗi tải, không trắng trang; (b)(c) lỗi validate ngay trên form, không gọi API; (d) `409 CHARGE_ALREADY_PAID` hiển thị trong hộp thoại |  | Chưa chạy |  |

## 5. Blocker và phối hợp

<!-- [CẦN BẠN XÁC NHẬN] ngày ghi nhận -->

| Ngày | Phụ thuộc (rule/API/dữ liệu) | Module/người cần phối hợp | Nội dung cần thống nhất | Trạng thái |
|---|---|---|---|---|
| __/12 | API lịch sử thanh toán | M3 | Bổ sung `GET /api/v1/payments?householdId=&chargeId=` cho FR-11 | Đang chờ |
| __/12 | Preview khoản phải thu | M3 | Endpoint xem trước trước khi lập (wireframe §5) hay chấp nhận lập trực tiếp cho MVP | Đang chờ |
| __/12 | Thông tin QR/tài khoản đích | PO / M3 | Ảnh QR và tài khoản hiển thị trên hộp thoại thanh toán (SRS §2.2) | Chưa xác nhận |
| __/12 | Component dùng chung `management/ui` | M4 | M5 import `StateBlock`, `Field`, `useLoad`, `errorMessage` từ code M4 | Đã dùng chung |
| __/12 | Backend gộp M2+M3 | M1 / M2 / M3 | Schema gộp, `payments.method = STATIC_QR`, thêm `GET /billing-periods` | Đã gộp, chờ M2/M3 xác nhận test |
| __/12 | Định dạng xuất báo cáo | Nhóm / PO | CSV hay PDF, quyền xuất | Chưa xác nhận |

## 6. Tích hợp, review và phần còn lại

- **Luồng đã kết nối API M3 / phần đang dùng dữ liệu mẫu:** cả 3 tab M5 gọi API thật (fee-types, fee-rates, billing-periods, generate-charges, charges, payments, summary) và API M2 (households, apartments); không còn dữ liệu mẫu cứng trong UI. Code nằm ở `src_m5_frontend/` và **chưa gộp** vào `Bluemoon-moi/frontend/src` [CẦN BẠN XÁC NHẬN trạng thái merge].
- **Review đã nhận/thực hiện và thay đổi sau review:** [CẦN BẠN XÁC NHẬN] ví dụ: đổi số tiền thanh toán thành ô chỉ đọc + checkbox xác nhận để đúng BR-06; hiển thị mã hộ/mã căn thay cho id; thêm dòng đối chiếu tổng.
- **Việc còn lại, người phụ trách và hạn:** gộp M5 vào frontend chính (M5 + M1); màn hình lịch sử giao dịch khi M3 có API (M5 + M3); xem trước khi lập khoản thu (M3 + M5); hiển thị QR (PO + M5); xuất báo cáo (nhóm chốt). Hạn: [CẦN BẠN XÁC NHẬN].
- **Bằng chứng demo đã lưu và dữ liệu đã ẩn:** [CẦN BẠN XÁC NHẬN đường dẫn ảnh]; dữ liệu hộ/căn/tham chiếu giao dịch là giả lập, không có tài khoản ngân hàng hay thông tin cá nhân thật.
- **Giới hạn hiện tại (ví dụ chưa có cổng thanh toán nếu chưa làm):** không có cổng thanh toán/đối soát tự động; chưa hiển thị ảnh QR; không nhận trả thiếu/thừa/một phần (đúng thiết kế); chưa có lịch sử giao dịch chi tiết; chưa có xem trước khi lập khoản thu; chưa đóng/mở kỳ; thống kê chỉ theo từng kỳ, chưa lọc theo tòa/loại thu nhiều kỳ; nút xuất báo cáo đang tắt.
- **Bài học kinh nghiệm / tổng kết cá nhân:** [CẦN BẠN VIẾT BẰNG LỜI MÌNH] gợi ý ý: viết kiểu dữ liệu TypeScript bám theo DTO backend giúp phát hiện sớm lệch contract; quy tắc nghiệp vụ (BR-06) nên được ép ở cả UI lẫn server; cần chốt danh sách endpoint (lịch sử, preview) sớm hơn để UI không bị thiếu chức năng so với wireframe.
