# Báo cáo cá nhân M5 – Giao diện khoản thu, thanh toán và thống kê

> **Người thực hiện:** Nguyễn Thị Minh Ngọc  |  **Module:** UI khoản thu, thanh toán, công nợ và thống kê
> Chỉ cập nhật file M5 của bạn. Ghi kết quả kiểm thử thực tế; không tạo số liệu demo như kết quả thật và không đưa thông tin tài khoản/thanh toán thật vào báo cáo.

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** cung cấp giao diện để theo dõi khoản thu, ghi nhận tiền đã nộp/còn thiếu và xem thống kê.
- **Phạm vi được giao:** UI khoản thu/thanh toán/công nợ/thống kê; kết nối API M3 hoặc dữ liệu mẫu ban đầu; test case, kết quả test và ảnh demo.
- **Ngoài phạm vi hoặc chưa xác nhận:** cổng thanh toán/QR nếu nhóm chưa thống nhất và tích hợp; <span style="color:red">hiển thị ảnh mã QR thật (UI chỉ mô tả kênh QR duy nhất, chưa có ảnh QR/tài khoản đích); tự động đối soát ngân hàng; thanh toán một phần/trả thừa (BR-06 không cho phép); xuất báo cáo (nút để disabled, chờ nhóm chốt định dạng); đóng/mở kỳ thu từ UI; màn hình lịch sử giao dịch chi tiết (M3 chưa có API `GET /payments`).</span>
- **Stack/UI framework được nhóm xác nhận:** <span style="color:red">React + TypeScript (Vite), gọi REST JSON `/api/v1` của Spring Boot (theo M1); dùng chung component `StateBlock`, `Field`, `useLoad`, CSS `mgmt-*` của M4, thêm `billing.css` riêng cho M5. Không dùng thư viện UI ngoài.</span>

## 2. Đầu việc và nội dung cần cập nhật

| Đầu việc | Nội dung cần viết/cung cấp bằng chứng | Trạng thái |
|---|---|---|
| Màn hình khoản thu | <span style="color:red">Tab **"Khoản thu & kỳ thu"** (`PeriodsView.tsx`): danh sách kỳ thu (tên, loại thu, từ–đến ngày, trạng thái Nháp/Đang thu/Đã đóng); form **Tạo kỳ thu** (tên, loại khoản thu, từ/đến ngày, kiểm tra tên rỗng và ngày kết thúc < ngày bắt đầu); form **Cấu hình đơn giá** (loại thu, loại xe nếu là phí xe, đơn vị, đơn giá VND nguyên không âm, hiệu lực từ); **Lập khoản phải thu** (ngày chạy – ảnh hưởng quy tắc ngày 28 của phí vệ sinh; khoản đóng góp nhập số tiền theo từng hộ); bảng khoản phải thu: căn hộ, hộ, số lượng, đơn giá snapshot, phải thu, đã nộp, còn lại, trạng thái; hiển thị cảnh báo hộ bị bỏ qua (`skippedWarnings`). Đơn giá chỉ hiển thị theo dữ liệu server (giá demo đã được PO duyệt 03/12), UI không hard-code.</span> | <span style="color:red">Đã làm, chờ chạy test</span> |
| Ghi nhận thanh toán | <span style="color:red">Tab **"Thanh toán"** (`PaymentsView.tsx`): chọn kỳ → danh sách khoản còn nợ (tìm theo mã hộ/mã căn, tuỳ chọn hiện cả khoản đã nộp) → "Ghi nhận tiền" → hộp thoại số dư **chỉ đọc** (= 100% số dư còn lại), tham chiếu giao dịch tuỳ chọn, checkbox "Tôi đã kiểm tra và nhận đúng …" bắt buộc trước khi nút xác nhận được bật → `POST /payments` với `method = STATIC_QR` → thông báo thành công và tải lại danh sách. Lỗi từ server (`EXACT_AMOUNT_REQUIRED`, `CHARGE_ALREADY_PAID`, `CHARGE_NOT_FOUND`, `CSRF_INVALID`…) hiển thị trong `role="alert"`. Đây là **ghi nhận thủ công** của kế toán, không phải thanh toán trực tuyến.</span> | <span style="color:red">Đã làm, chờ chạy test</span> |
| Công nợ và lịch sử | <span style="color:red">Tab **"Công nợ & thống kê"** (`ReportView.tsx`): bảng theo kỳ gồm phải thu / đã nộp (`allocatedAmountVnd`) / còn lại / trạng thái Còn nợ–Đã nộp, lọc theo trạng thái và tìm hộ/căn. Nguồn: `GET /charges?periodId=`; mã hộ/mã căn tra từ `GET /households`, `GET /apartments` của M2. Trạng thái rỗng: "Kỳ này chưa có khoản phải thu" / "Không có khoản nào khớp bộ lọc"; lỗi API hiển thị qua `StateBlock`. **Chưa có** xem lịch sử từng giao dịch thanh toán (thiếu API).</span> | <span style="color:red">Làm một phần</span> |
| Thống kê | <span style="color:red">Theo **kỳ thu** (chọn kỳ): 4 thẻ Tổng phải thu, Tổng đã thu, Còn lại, Hộ đã nộp x/y (%), lấy từ `GET /billing-periods/{id}/summary`. **Đối chiếu tự động**: UI cộng lại `amountDueVnd` và `allocatedAmountVnd` từ danh sách charges và so với summary của server, hiện thông báo khớp/không khớp. Giới hạn: chưa lọc theo tòa/loại thu nhiều kỳ, chưa thống kê liên kỳ, chưa xuất báo cáo.</span> | <span style="color:red">Đã làm, chờ chạy test</span> |
| Test và demo | <span style="color:red">Test case PAY-UI-01..03, STAT-01..02, UI-ERR-01 ở mục 4; ảnh demo lưu tại [CẦN BẠN XÁC NHẬN: ví dụ `M5/screenshots/`], dữ liệu hộ/căn là dữ liệu giả lập.</span> | <span style="color:red">Chưa chạy</span> |

### Luồng và giao diện

- **Wireframe/thiết kế (liên kết):** <span style="color:red">[Wireframe MVP §5 Khoản thu, §6 Ghi nhận thanh toán, §7 Công nợ và báo cáo](../Bluemoon-moi/docs/Wireframe-MVP-Blue-Moon.md)</span>
- **Luồng từ khoản thu đến lịch sử thanh toán/công nợ:** <span style="color:red">Cấu hình đơn giá → Tạo kỳ thu → Lập khoản phải thu (server tính và lưu snapshot) → tab Thanh toán: chọn kỳ, chọn hộ còn nợ → người nộp chuyển đúng số dư qua QR duy nhất → kế toán tick xác nhận đã nhận đủ → `POST /payments` → số dư về 0, trạng thái "Đã nộp" → tab Công nợ & thống kê cập nhật tổng đã thu/còn lại và số hộ đã nộp.</span>
- **Các trạng thái UI (đang tải, rỗng, lỗi, thành công):** <span style="color:red">đang tải và lỗi dùng `StateBlock` cho mọi lần gọi API; rỗng có thông điệp riêng ("Chưa có kỳ thu nào…", "Kỳ này chưa có khoản phải thu", "Không còn khoản nào cần thu khớp bộ lọc"); thành công: thông báo `role="status"` sau khi ghi nhận tiền; nút xác nhận hiện "Đang ghi nhận…" và bị khoá khi đang gửi để tránh gửi trùng; lỗi validate phía client hiện ngay trên form trước khi gọi API.</span>
- **Đơn giá/quy tắc được nhóm xác nhận, nguồn xác nhận:** <span style="color:red">vệ sinh 72.000đ/người/năm, người mới đến tính ở đợt ngày 28 (PO xác nhận 03/12); dịch vụ 10.000đ/m²/tháng, quản lý 7.000đ/m²/tháng, xe máy 70.000đ, ô tô 1.200.000đ/xe/tháng (giá demo PO duyệt 03/12, không phải biểu phí chính thức); điện/nước = (chỉ số mới − cũ) × đơn giá cấu hình; thanh toán chỉ một kênh `STATIC_QR`, đúng 100% số dư (BR-06). Nguồn: báo cáo M3 §2, SRS T03 §7.</span>
- **Screenshot thực tế (đường dẫn + caption):** <span style="color:red">[CẦN BẠN XÁC NHẬN] gợi ý chụp: Hình 1 – Tạo kỳ thu & cấu hình đơn giá; Hình 2 – Kết quả lập khoản phải thu (có cảnh báo hộ bị bỏ qua nếu có); Hình 3 – Hộp thoại ghi nhận thanh toán QR; Hình 4 – Thông báo ghi nhận thành công; Hình 5 – Thẻ thống kê + dòng đối chiếu khớp; Hình 6 – Thông báo lỗi khi API trả lỗi.</span>

### Tích hợp API M3

| Màn hình/luồng | Endpoint hoặc dữ liệu | Trạng thái tích hợp (API/thử nghiệm dữ liệu mẫu/chưa làm) | Vấn đề cần phối hợp |
|---|---|---|---|
| <span style="color:red">Danh sách loại thu</span> | <span style="color:red">`GET /api/v1/fee-types`</span> | <span style="color:red">API</span> | <span style="color:red">—</span> |
| <span style="color:red">Cấu hình đơn giá</span> | <span style="color:red">`POST /api/v1/fee-rates`</span> | <span style="color:red">API (ADMIN/ACCOUNTANT)</span> | <span style="color:red">Chưa có API xem danh sách đơn giá đang hiệu lực để hiển thị trong form (wireframe §5)</span> |
| <span style="color:red">Danh sách/tạo kỳ thu</span> | <span style="color:red">`GET`, `POST /api/v1/billing-periods`</span> | <span style="color:red">API</span> | <span style="color:red">Chưa có API đóng/mở kỳ thu</span> |
| <span style="color:red">Lập khoản phải thu</span> | <span style="color:red">`POST /api/v1/billing-periods/{id}/generate-charges`</span> | <span style="color:red">API</span> | <span style="color:red">Wireframe yêu cầu "Xem trước" trước khi lập; M3 chưa có endpoint preview nên UI lập trực tiếp</span> |
| <span style="color:red">Khoản phải thu / công nợ</span> | <span style="color:red">`GET /api/v1/charges?periodId=`</span> | <span style="color:red">API</span> | <span style="color:red">—</span> |
| <span style="color:red">Ghi nhận thanh toán</span> | <span style="color:red">`POST /api/v1/payments` (`method=STATIC_QR`)</span> | <span style="color:red">API</span> | <span style="color:red">Chưa có thông tin QR/tài khoản đích để hiển thị</span> |
| <span style="color:red">Lịch sử thanh toán</span> | <span style="color:red">(chưa có `GET /api/v1/payments`)</span> | <span style="color:red">Chưa làm</span> | <span style="color:red">Cần M3 bổ sung API liệt kê payment theo hộ/charge (FR-11)</span> |
| <span style="color:red">Thống kê kỳ</span> | <span style="color:red">`GET /api/v1/billing-periods/{id}/summary`</span> | <span style="color:red">API</span> | <span style="color:red">Chưa có thống kê theo tòa/nhiều kỳ</span> |
| <span style="color:red">Tên hộ/căn hộ</span> | <span style="color:red">`GET /api/v1/households`, `GET /api/v1/apartments` (M2)</span> | <span style="color:red">API</span> | <span style="color:red">—</span> |

## 3. Nhật ký cập nhật hằng ngày (01/12–10/12/2026)

<!-- [CẦN BẠN XÁC NHẬN] Khung gợi ý theo kế hoạch 10 ngày (T03 chốt 02/12, T07 hạn 06/12, T08/T09). Sửa lại đúng ngày thực sự làm và thêm bằng chứng (commit, PR, ảnh). -->

| Ngày | Việc đã làm / trạng thái | Kết quả hoặc bằng chứng thực tế | Việc tiếp theo / blocker |
|---|---|---|---|
| 01/12 | <span style="color:red">Đọc đề, tham gia chốt SRS và wireframe phần thu phí</span> | <span style="color:red">Góp ý wireframe §5–7</span> | <span style="color:red">Chờ chốt quy tắc phí</span> |
| 02/12 | <span style="color:red">Rà wireframe §5–7, liệt kê màn hình và trạng thái UI cho M5</span> | <span style="color:red">T03 chốt/merge `main`</span> | <span style="color:red">Chờ M3 chốt DTO</span> |
| 03/12 | <span style="color:red">Ghi nhận đơn giá PO xác nhận; dựng khung tab M5 trong Management</span> |  | <span style="color:red">Chờ API M3</span> |
| 04/12 | <span style="color:red">Viết `billingApi.ts` theo `BillingDtos.java`; màn hình kỳ thu</span> |  |  |
| 05/12 | <span style="color:red">Form tạo kỳ thu, cấu hình đơn giá, lập khoản phải thu</span> |  |  |
| 06/12 | <span style="color:red">Màn hình Thanh toán (hộp thoại QR, xác nhận thủ công)</span> |  | <span style="color:red">Hạn T07</span> |
| 07/12 | <span style="color:red">Màn hình Công nợ & thống kê + đối chiếu summary</span> |  | <span style="color:red">Chờ backend gộp M2+M3</span> |
| 08/12 | <span style="color:red">Tích hợp với backend gộp, chạy luồng đầu-cuối</span> |  | <span style="color:red">T08/T09</span> |
| 09/12 | <span style="color:red">Chạy test case M5, sửa lỗi</span> |  |  |
| 10/12 | <span style="color:red">Chụp ảnh demo, hoàn thiện báo cáo</span> |  |  |

## 4. Kiểm thử thanh toán, công nợ, thống kê và bằng chứng

Điền dữ liệu giả lập/đã ẩn danh, kỳ vọng theo rule đã chốt và kết quả sau khi chạy. Nếu API hoặc đơn giá chưa xác nhận, ghi rõ và để test chờ.

| ID | Tình huống | Điều kiện/dữ liệu giả lập | Kết quả mong đợi | Kết quả thực tế | Pass/Fail/Chờ xác nhận/Chưa chạy | Bằng chứng |
|---|---|---|---|---|---|---|
| PAY-UI-01 | Ghi nhận thanh toán hợp lệ | <span style="color:red">Đăng nhập ACCOUNTANT; kỳ "Phí dịch vụ T12/2026", căn giả lập 60 m² → phải thu 600.000đ; tick xác nhận, tham chiếu "TEST-001"</span> | <span style="color:red">Nút xác nhận chỉ bật khi đã tick; gửi đúng 600.000đ; hiện "Đã ghi nhận 600.000 đ cho …"; dòng chuyển "Đã nộp", còn lại 0 đ</span> |  | Chưa chạy |  |
| PAY-UI-02 | Hiển thị khoản nộp một phần/còn thiếu | <span style="color:red">Cùng kỳ, một hộ đã nộp, một hộ chưa nộp; thử gọi API với số tiền ≠ số dư (vd 300.000đ)</span> | <span style="color:red">UI không cho nhập số tiền (chỉ đọc = số dư); hộ chưa nộp hiện "Còn nợ" và số còn lại; API từ chối `400 EXACT_AMOUNT_REQUIRED`, UI hiện thông báo lỗi</span> |  | Chưa chạy |  |
| PAY-UI-03 | Xem lịch sử thanh toán theo hộ/khoản thu | <span style="color:red">Hộ đã nộp ở PAY-UI-01</span> | <span style="color:red">Tab Công nợ: lọc "Đã nộp" + tìm mã hộ thấy đúng dòng, đã nộp = phải thu. Lịch sử từng giao dịch: chưa có API</span> |  | <span style="color:red">Chờ xác nhận (thiếu API `GET /payments`)</span> |  |
| STAT-01 | Tổng hợp thống kê trong kỳ | <span style="color:red">Kỳ có 3 khoản phải thu giả lập, 1 khoản đã nộp</span> | <span style="color:red">Tổng phải thu = tổng 3 khoản; Tổng đã thu = khoản đã nộp; Còn lại = hiệu; "Hộ đã nộp 1/3 (33%)"</span> |  | Chưa chạy |  |
| STAT-02 | Lọc/đối chiếu thống kê và dữ liệu nguồn | <span style="color:red">Kỳ ở STAT-01; đổi bộ lọc Tất cả/Còn nợ/Đã nộp</span> | <span style="color:red">Bộ lọc chỉ đổi bảng, không đổi thẻ tổng; dòng đối chiếu hiện "khớp" (tổng từ `/charges` = `/summary`)</span> |  | Chưa chạy |  |
| UI-ERR-01 | Hiển thị lỗi API hoặc dữ liệu không hợp lệ | <span style="color:red">(a) tắt backend rồi mở tab; (b) tạo kỳ thu tên rỗng hoặc ngày kết thúc < bắt đầu; (c) đơn giá âm/không nguyên; (d) ghi nhận lại khoản đã nộp ở tab khác</span> | <span style="color:red">(a) thông báo lỗi tải, không trắng trang; (b)(c) lỗi validate ngay trên form, không gọi API; (d) `409 CHARGE_ALREADY_PAID` hiển thị trong hộp thoại</span> |  | Chưa chạy |  |

## 5. Blocker và phối hợp

| Ngày | Phụ thuộc (rule/API/dữ liệu) | Module/người cần phối hợp | Nội dung cần thống nhất | Trạng thái |
|---|---|---|---|---|
| <span style="color:red">__/12</span> | <span style="color:red">API lịch sử thanh toán</span> | <span style="color:red">M3</span> | <span style="color:red">Bổ sung `GET /api/v1/payments?householdId=&chargeId=` cho FR-11</span> | <span style="color:red">Đang chờ</span> |
| <span style="color:red">__/12</span> | <span style="color:red">Preview khoản phải thu</span> | <span style="color:red">M3</span> | <span style="color:red">Endpoint xem trước trước khi lập (wireframe §5) hay chấp nhận lập trực tiếp cho MVP</span> | <span style="color:red">Đang chờ</span> |
| <span style="color:red">__/12</span> | <span style="color:red">Thông tin QR/tài khoản đích</span> | <span style="color:red">PO / M3</span> | <span style="color:red">Ảnh QR và tài khoản hiển thị trên hộp thoại thanh toán (SRS §2.2)</span> | <span style="color:red">Chưa xác nhận</span> |
| <span style="color:red">__/12</span> | <span style="color:red">Component dùng chung `management/ui`</span> | <span style="color:red">M4</span> | <span style="color:red">M5 import `StateBlock`, `Field`, `useLoad`, `errorMessage` từ code M4</span> | <span style="color:red">Đã dùng chung</span> |
| <span style="color:red">__/12</span> | <span style="color:red">Backend gộp M2+M3</span> | <span style="color:red">M1 / M2 / M3</span> | <span style="color:red">Schema gộp, `payments.method = STATIC_QR`, thêm `GET /billing-periods`</span> | <span style="color:red">Đã gộp, chờ M2/M3 xác nhận test</span> |
| <span style="color:red">__/12</span> | <span style="color:red">Định dạng xuất báo cáo</span> | <span style="color:red">Nhóm / PO</span> | <span style="color:red">CSV hay PDF, quyền xuất</span> | <span style="color:red">Chưa xác nhận</span> |

## 6. Tích hợp, review và phần còn lại

- **Luồng đã kết nối API M3 / phần đang dùng dữ liệu mẫu:** <span style="color:red">cả 3 tab M5 gọi API thật (fee-types, fee-rates, billing-periods, generate-charges, charges, payments, summary) và API M2 (households, apartments); không còn dữ liệu mẫu cứng trong UI. Code nằm ở `src_m5_frontend/` và **chưa gộp** vào `Bluemoon-moi/frontend/src` [CẦN BẠN XÁC NHẬN trạng thái merge].</span>
- **Review đã nhận/thực hiện và thay đổi sau review:** <span style="color:red">[CẦN BẠN XÁC NHẬN] ví dụ: đổi số tiền thanh toán thành ô chỉ đọc + checkbox xác nhận để đúng BR-06; hiển thị mã hộ/mã căn thay cho id; thêm dòng đối chiếu tổng.</span>
- **Việc còn lại, người phụ trách và hạn:** <span style="color:red">gộp M5 vào frontend chính (M5 + M1); màn hình lịch sử giao dịch khi M3 có API (M5 + M3); xem trước khi lập khoản thu (M3 + M5); hiển thị QR (PO + M5); xuất báo cáo (nhóm chốt). Hạn: [CẦN BẠN XÁC NHẬN].</span>
- **Bằng chứng demo đã lưu và dữ liệu đã ẩn:** <span style="color:red">[CẦN BẠN XÁC NHẬN đường dẫn ảnh]; dữ liệu hộ/căn/tham chiếu giao dịch là giả lập, không có tài khoản ngân hàng hay thông tin cá nhân thật.</span>
- **Giới hạn hiện tại (ví dụ chưa có cổng thanh toán nếu chưa làm):** <span style="color:red">không có cổng thanh toán/đối soát tự động; chưa hiển thị ảnh QR; không nhận trả thiếu/thừa/một phần (đúng thiết kế); chưa có lịch sử giao dịch chi tiết; chưa có xem trước khi lập khoản thu; chưa đóng/mở kỳ; thống kê chỉ theo từng kỳ, chưa lọc theo tòa/loại thu nhiều kỳ; nút xuất báo cáo đang tắt.</span>
- **Bài học kinh nghiệm / tổng kết cá nhân:** <span style="color:red">[CẦN BẠN VIẾT BẰNG LỜI MÌNH] gợi ý ý: viết kiểu dữ liệu TypeScript bám theo DTO backend giúp phát hiện sớm lệch contract; quy tắc nghiệp vụ (BR-06) nên được ép ở cả UI lẫn server; cần chốt danh sách endpoint (lịch sử, preview) sớm hơn để UI không bị thiếu chức năng so với wireframe.</span>
