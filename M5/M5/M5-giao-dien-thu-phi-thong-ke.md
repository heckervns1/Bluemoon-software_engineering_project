# Báo cáo cá nhân M5 – Giao diện khoản thu, thanh toán và thống kê

> **Người thực hiện:** Nguyễn Thị Minh Ngọc  |  **Module:** UI khoản thu, thanh toán, công nợ và thống kê

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** cung cấp giao diện để theo dõi khoản thu, ghi nhận tiền đã nộp/còn thiếu và xem thống kê.
- **Phạm vi được giao:** UI khoản thu/thanh toán/công nợ/thống kê; kết nối API M3 hoặc dữ liệu mẫu ban đầu; test case, kết quả test và ảnh demo.
- **Ngoài phạm vi hoặc chưa xác nhận:** chưa tích hợp cổng thanh toán/QR, không cho phép thanh toán một phần/trả thừa (BR-06 không cho phép); màn hình lịch sử giao dịch chi tiết (M3 chưa có API `GET /payments`).
- **Stack/UI framework được nhóm xác nhận:** React + TypeScript (Vite), gọi REST JSON `/api/v1` của Spring Boot (theo M1); dùng chung component `StateBlock`, `Field`, `useLoad`, CSS `mgmt-*` của M4, thêm `billing.css` riêng cho M5.

## 2. Đầu việc và nội dung cần cập nhật

| Đầu việc | Nội dung cần viết/cung cấp bằng chứng | Trạng thái |
|---|---|---|
| Màn hình khoản thu | Tab **"Khoản thu & kỳ thu"** (`PeriodsView.tsx`): danh sách kỳ thu (tên, loại thu, từ–đến ngày, trạng thái Đang thu/Đã đóng – kỳ mới tạo ở trạng thái Đang thu; cột **Khoản phải thu** hiện "Đã lập · n khoản" / "Chưa lập", kèm nhãn "Thiếu đơn giá" nếu chưa có đơn giá hiệu lực tại ngày bắt đầu kỳ; nút "Xem khoản thu" chỉ hiện khi kỳ đã lập); form **Tạo kỳ thu** (tên, loại khoản thu, từ/đến ngày, kiểm tra tên rỗng và ngày kết thúc < ngày bắt đầu); form **Cấu hình đơn giá** (loại thu, loại xe nếu là phí xe, đơn vị – tự điền theo loại phí, đơn giá VND nguyên không âm, hiệu lực từ; hiện khung cảnh báo khi "Hiệu lực từ" muộn hơn ngày bắt đầu của kỳ chưa lập, liệt kê các kỳ sẽ không lập được); **Lập khoản phải thu** (ngày chạy – ảnh hưởng quy tắc ngày 28 của phí vệ sinh; khoản đóng góp nhập số tiền theo từng hộ); bảng khoản phải thu: căn hộ, hộ, số lượng, đơn giá snapshot, phải thu, đã nộp, còn lại, trạng thái; hiển thị cảnh báo hộ bị bỏ qua (`skippedWarnings`). Bảng đơn giá lấy từ `GET /fee-rates` (Đang áp dụng / Sắp áp dụng / Hết hiệu lực / Đã thay thế), UI không hard-code giá. Lập khoản phải thu và **Đóng kỳ** chỉ hiện cho tài khoản ADMIN.<br><br>![Danh sách kỳ thu.](image/Screenshot%202026-12-13%20163220.png)<br>*Hình 1 – Danh sách kỳ thu.*<br><br>![Form tạo kỳ thu.](image/Screenshot%202026-12-13%20163934.png)<br>*Hình 2 – Form tạo kỳ thu.*<br><br>![Bảng xem khoản phải thu sau khi lập.](image/Screenshot%202026-12-13%20163907.png)<br>*Hình 3 – Bảng xem khoản phải thu sau khi lập.*<br><br>![Form cấu hình đơn giá và cảnh báo.](image/Screenshot%202026-12-13%20163959.png)<br>*Hình 4 – Form cấu hình đơn giá và cảnh báo.*<br><br>![Lưu ý về điều kiện.](image/Screenshot%202026-12-13%20164017.png)<br>*Hình 5 – Lưu ý về điều kiện.*<br><br>![Bảng đơn giá gồm cả đơn giá cũ.](image/Screenshot%202026-12-13%20164031.png)<br>*Hình 6 – Bảng đơn giá gồm cả đơn giá cũ.* | Đã làm, đã chạy test |
| Ghi nhận thanh toán | Tab **"Thanh toán"** (`PaymentsView.tsx`): mặc định hiện khoản phải thu của **tất cả kỳ**, mọi tình trạng; 3 bộ lọc **Kỳ thu** (Tất cả kỳ thu / từng kỳ), **Tình trạng** (Tất cả / Chưa thanh toán / Đã thanh toán), **Căn hộ / hộ** (mã căn hoặc mã hộ), áp dụng khi bấm "Tìm kiếm", bỏ bằng "Xóa lọc"; dòng tổng "n khoản · x chưa thanh toán · y đã thanh toán"; khoản chưa nộp xếp lên đầu → khoản còn nợ có nút "Ghi nhận tiền" → hộp thoại số dư **chỉ đọc** (= 100% số dư còn lại), tham chiếu giao dịch tuỳ chọn, checkbox "Tôi đã kiểm tra và nhận đúng …" bắt buộc trước khi nút xác nhận được bật → `POST /payments` với `method = STATIC_QR` → thông báo thành công và tải lại danh sách. Lỗi từ server (`EXACT_AMOUNT_REQUIRED`, `CHARGE_ALREADY_PAID`, `CHARGE_NOT_FOUND`, `CSRF_INVALID`…) hiển thị trong `role="alert"`. Đây là **ghi nhận thủ công** của kế toán, không phải thanh toán trực tuyến.<br><br>![Danh sách khoản cần thanh toán](image/Screenshot%202026-12-13%20164050.png)<br>*Hình 7 – Tab Thanh toán.*<br><br>![Lọc theo một kỳ thu](image/Screenshot%202026-12-13%20164109.png)<br>*Hình 8 – Lọc theo kỳ "Phí quản lý T12/2026".* | Đã làm, đã chạy test |
| Công nợ & thống kê | Tab **"Công nợ & thống kê"** (`ReportView.tsx`). **Công nợ:** bảng theo kỳ gồm phải thu / đã nộp (`allocatedAmountVnd`) / còn lại / trạng thái Còn nợ–Đã nộp, lọc theo trạng thái và tìm hộ/căn. Nguồn: `GET /charges?periodId=`; mã hộ/mã căn tra từ `GET /households`, `GET /apartments` của M2. Trạng thái rỗng: "Kỳ này chưa có khoản phải thu" / "Không có khoản nào khớp bộ lọc"; lỗi API hiển thị qua `StateBlock`. **Chưa có** xem lịch sử từng giao dịch thanh toán (thiếu API).<br>**Thống kê:** theo **kỳ thu** (chọn kỳ): 4 thẻ Tổng phải thu, Tổng đã thu, Còn lại, Hộ đã nộp x/y (%), lấy từ `GET /billing-periods/{id}/summary` (thẻ "Hộ đã nộp" thực chất đếm số khoản phải thu đã nộp đủ / tổng số khoản – `paidHouseholdsCount`/`totalChargesCount`; bằng số hộ vì backend lập đúng một khoản cho mỗi hộ trong một kỳ). **Đối chiếu tự động**: UI cộng lại `amountDueVnd` và `allocatedAmountVnd` từ danh sách charges và so với summary của server, hiện thông báo khớp/không khớp. **Xuất Excel (.xlsx)** báo cáo công nợ của kỳ (chỉ ADMIN), file tạo ngay trên trình duyệt từ `/charges` + `/summary` (`xlsx.ts`, không dùng thư viện ngoài). Giới hạn: chưa lọc theo tòa/loại thu nhiều kỳ, chưa thống kê liên kỳ.<br><br>![Công nợ và thống kê theo kỳ](image/Screenshot%202026-12-13%20164137.png)<br>*Hình 9 – Tab Công nợ & thống kê.*<br><br>![File Excel báo cáo công nợ](image/BaoCao_Phi_ve_sinh_2026_dot_20_12_demo_20261213.png)<br>*Hình 10 – File Excel xuất ra ([BaoCao_Phi_ve_sinh_2026_dot_20_12_demo_20261213.xlsx](image/BaoCao_Phi_ve_sinh_2026_dot_20_12_demo_20261213.xlsx)).* | Đã làm, đã chạy test (chưa có lịch sử giao dịch) |

### Luồng và giao diện

- **Wireframe/thiết kế (liên kết):** [Wireframe MVP §5 Khoản thu, §6 Ghi nhận thanh toán, §7 Công nợ và báo cáo](../../Bluemoon-moi/docs/Wireframe-MVP-Blue-Moon.md)
- **Luồng từ khoản thu đến lịch sử thanh toán/công nợ:** Cấu hình đơn giá → Tạo kỳ thu → Lập khoản phải thu (server tính và lưu snapshot) → tab Thanh toán: chọn kỳ, chọn hộ còn nợ → người nộp chuyển đúng số dư qua QR duy nhất → kế toán tick xác nhận đã nhận đủ → `POST /payments` → số dư về 0, trạng thái "Đã nộp" → tab Công nợ & thống kê cập nhật tổng đã thu/còn lại và số hộ đã nộp.
  Minh hoạ theo từng bước của luồng:

  ![Cấu hình đơn giá](image/Screenshot%202026-12-13%20163959.png)
  *Bước 1 – Cấu hình đơn giá (tab Khoản thu & kỳ thu › Cấu hình đơn giá).*

  ![Tạo kỳ thu](image/Screenshot%202026-12-13%20163934.png)
  *Bước 2 – Tạo kỳ thu.*

  ![Lập khoản phải thu](image/Screenshot%202026-12-13%20163220.png)
  *Bước 3 – Danh sách kỳ thu, bấm "Lập khoản phải thu".*

  ![Khoản phải thu đã lập](image/Screenshot%202026-12-13%20163907.png)
  *Bước 4 – Khoản phải thu đã lập, đơn giá lưu snapshot.*

  ![Chọn kỳ ở tab Thanh toán](image/Screenshot%202026-12-13%20164109.png)
  *Bước 5 – Tab Thanh toán: lọc theo kỳ (và tình trạng/căn hộ nếu cần), bấm "Tìm kiếm", chọn hộ còn nợ, bấm "Ghi nhận tiền"; hộ đã nộp hiện "Đã nộp" và xếp cuối danh sách.*

  ![Công nợ & thống kê](image/Screenshot%202026-12-13%20164137.png)
  *Bước 6 – Tab Công nợ & thống kê cập nhật tổng đã thu/còn lại, số hộ đã nộp.*

  ![Báo cáo Excel](image/BaoCao_Phi_ve_sinh_2026_dot_20_12_demo_20261213.png)
  *Bước 7 – Báo cáo công nợ xuất Excel.*

- **Các trạng thái UI (đang tải, rỗng, lỗi, thành công):** đang tải và lỗi dùng `StateBlock` cho mọi lần gọi API; rỗng có thông điệp riêng ("Chưa có kỳ thu nào…", "Kỳ này chưa có khoản phải thu", "Không có khoản nào khớp bộ lọc" ở tab Công nợ; "Chưa có khoản phải thu nào. Lập khoản phải thu ở tab “Khoản thu & kỳ thu”." và "Không có khoản nào khớp điều kiện tìm kiếm." ở tab Thanh toán); thành công: thông báo `role="status"` sau khi ghi nhận tiền; nút xác nhận hiện "Đang ghi nhận…" và bị khoá khi đang gửi để tránh gửi trùng; lỗi validate phía client hiện ngay trên form trước khi gọi API.
- **Đơn giá/quy tắc được nhóm xác nhận, nguồn xác nhận:** vệ sinh 72.000đ/người/năm, người mới đến tính ở đợt ngày 28 (PO xác nhận 03/12); dịch vụ 10.000đ/m²/tháng, quản lý 7.000đ/m²/tháng, xe máy 70.000đ, ô tô 1.200.000đ/xe/tháng (giá demo PO duyệt 03/12, không phải biểu phí chính thức); điện/nước = (chỉ số mới − cũ) × đơn giá cấu hình; thanh toán chỉ một kênh `STATIC_QR`, đúng 100% số dư (BR-06). Nguồn: [báo cáo M3 §2](../../reports/M3-tinh-phi-cong-no-thanh-toan.md), SRS T03 §7. Đây là đơn giá chuẩn nạp sẵn trong migration `V2__blue_moon_schema.sql`; khi chạy demo ngày 13/12, nhóm đã nhập thêm đơn giá thử qua UI (vd phí vệ sinh 11.000 đ và 10.000 đ – xem Hình 6), nên số liệu ở test STAT-01/02/03 (Hình 9, 10) tính theo **đơn giá demo 11.000 đ/người**, không phải 72.000 đ.

  ![Lưu ý về kỳ thu](image/Screenshot%202026-12-13%20164017.png)
  *Quy tắc lập khoản phải thu hiển thị trong mục "Lưu ý về kỳ thu".*

  ![Bảng đơn giá](image/Screenshot%202026-12-13%20164031.png)
  *Bảng đơn giá demo (Đang áp dụng / Sắp áp dụng / Hết hiệu lực / Đã thay thế).*

- **Screenshot thực tế (đường dẫn + caption):** ảnh lưu trong thư mục [`M5/image/`](image/), chú thích ở bảng mục 2 (Hình 1–10) và các bước luồng ở trên. Chưa có ảnh: hộp thoại ghi nhận thanh toán QR, thông báo ghi nhận thành công, thông báo lỗi API.

### Tích hợp API M3

| Màn hình/luồng | Endpoint hoặc dữ liệu | Trạng thái tích hợp (API/thử nghiệm dữ liệu mẫu/chưa làm) | Vấn đề cần phối hợp |
|---|---|---|---|
| Danh sách loại thu | `GET /api/v1/fee-types` | API | — |
| Cấu hình đơn giá | `POST /api/v1/fee-rates` | API (ADMIN/ACCOUNTANT) | Đã có `GET /api/v1/fee-rates` để hiển thị bảng đơn giá (Hình 4, 6) |
| Danh sách/tạo/đóng kỳ thu | `GET`, `POST /api/v1/billing-periods`; `POST /api/v1/billing-periods/{id}/close` | API (đóng kỳ: chỉ ADMIN) | Chưa có API mở lại kỳ đã đóng |
| Lập khoản phải thu | `POST /api/v1/billing-periods/{id}/generate-charges` | API (chỉ ADMIN) | Wireframe yêu cầu "Xem trước" trước khi lập; M3 chưa có endpoint preview nên UI lập trực tiếp |
| Khoản phải thu / công nợ | `GET /api/v1/charges?periodId=` (bỏ `periodId` để lấy tất cả kỳ) | API | — |
| Ghi nhận thanh toán | `POST /api/v1/payments` (`method=STATIC_QR`) | API | Chưa có thông tin QR/tài khoản đích để hiển thị |
| Lịch sử thanh toán | (chưa có `GET /api/v1/payments`) | Chưa làm | Cần M3 bổ sung API liệt kê payment theo hộ/charge (FR-11) |
| Thống kê kỳ | `GET /api/v1/billing-periods/{id}/summary` | API | Chưa có thống kê theo tòa/nhiều kỳ |
| Xuất báo cáo Excel | Dữ liệu từ `GET /charges?periodId=` + `/summary`, tạo file `.xlsx` trên trình duyệt | API (chỉ ADMIN) | — |
| Tên hộ/căn hộ | `GET /api/v1/households`, `GET /api/v1/apartments` (M2) | API | — |

## 3. Nhật ký cập nhật hằng ngày (01/12–13/12/2026)

| Ngày | Việc đã làm / trạng thái | Kết quả hoặc bằng chứng thực tế | Việc tiếp theo / blocker |
|---|---|---|---|
| 01/12 | Đọc đề, tham gia chốt SRS và wireframe phần thu phí | Góp ý wireframe §5–7 | Chờ chốt quy tắc phí |
| 02/12 | Rà wireframe §5–7, liệt kê màn hình và trạng thái UI cho M5 | T03 chốt/merge `main` | Chờ M3 chốt DTO |
| 03/12 | Ghi nhận đơn giá PO xác nhận; dựng khung tab M5 trong Management | Đã làm: 3 tab Khoản thu & kỳ thu, Thanh toán, Công nợ & thống kê (`management/Management.tsx`) | Chờ API M3 |
| 04/12 | Viết `billingApi.ts` theo `BillingDtos.java`; màn hình kỳ thu | Đã làm: `billing/billingApi.ts`, `billing/PeriodsView.tsx` – danh sách kỳ thu (Hình 1) |  |
| 05/12 | Form tạo kỳ thu, cấu hình đơn giá, lập khoản phải thu | Đã làm: form tạo kỳ (Hình 2), cấu hình/bảng đơn giá (Hình 4, 6), lưu ý kỳ thu (Hình 5), bảng khoản phải thu (Hình 3) |  |
| 06/12 | Màn hình Thanh toán (hộp thoại QR, xác nhận thủ công) | Đã làm: `billing/PaymentsView.tsx` – lọc kỳ/tình trạng/hộ, ghi nhận tiền (Hình 7, 8) | Hạn T07 |
| 07/12 | Màn hình Công nợ & thống kê + đối chiếu summary | Đã làm: `billing/ReportView.tsx` – 4 thẻ tổng hợp, dòng đối chiếu khớp, bảng công nợ (Hình 9) | Chờ backend gộp M2+M3 |
| 08/12 | Tích hợp với backend gộp, chạy luồng đầu-cuối | Đã chạy luồng: đơn giá → kỳ thu → lập khoản phải thu → ghi nhận tiền → công nợ & thống kê (mục Luồng và giao diện, bước 1–7) | T08/T09 |
| 09/12 | Chạy test case M5, sửa lỗi | Đã chạy test các màn hình khoản thu, thanh toán, công nợ & thống kê | Còn thiếu API lịch sử giao dịch (`GET /payments`) |
| 10/12 | Hoàn thiện báo cáo | Cập nhật mục 2 và luồng giao diện |  |
| 13/12 | Chụp ảnh demo; xuất báo cáo Excel | 10 ảnh trong `M5/image/` (Hình 1–10); file `BaoCao_Phi_ve_sinh_2026_dot_20_12_demo_20261213.xlsx` (Hình 10); trạng thái mục 2: Đã làm, đã chạy test | Bổ sung ảnh hộp thoại QR, thông báo thành công/lỗi |

## 4. Kiểm thử thanh toán, công nợ, thống kê và bằng chứng

Dữ liệu là dữ liệu demo giả lập (kỳ có hậu tố "(demo)", hộ HH-xxxx), chạy trên giao diện ngày 13/12/2026 bằng tài khoản admin; ảnh bằng chứng trong thư mục [`image/`](image/).

| ID | Tình huống | Điều kiện/dữ liệu giả lập | Kết quả mong đợi | Kết quả thực tế | Pass/Fail/Chờ xác nhận/Chưa chạy | Bằng chứng |
|---|---|---|---|---|---|---|
| CHG-01 | Lập khoản phải thu theo diện tích × đơn giá snapshot | Kỳ "Phí quản lý T12/2026 (demo)", đơn giá Phí quản lý vận hành 7.000 đ/m²/tháng (hiệu lực 01/01/2026); 7 căn: A-1001 62,5 m², A-1002 75 m², A-1101 80,5 m², A-1102 95 m², B-1001 55 m², B-1002 68,4 m², B-1101 120 m² | Kỳ chuyển "Đã lập · 7 khoản"; mỗi dòng phải thu = diện tích × 7.000 đ, đơn giá snapshot 7.000 đ | Đúng 7 khoản: 437.500 / 525.000 / 563.500 / 665.000 / 385.000 / 478.800 / 840.000 đ; danh sách kỳ hiện "Đã lập · 7 khoản" | Pass | [Hình 1](image/Screenshot%202026-12-13%20163220.png), [Hình 3](image/Screenshot%202026-12-13%20163907.png) |
| PAY-UI-01 | Ghi nhận thanh toán hợp lệ | Kỳ "Phí quản lý T12/2026 (demo)", hộ HH-A1102 (căn A-1102), phải thu 665.000 đ; kế toán bấm "Ghi nhận tiền", tick xác nhận đã nhận đủ | Ghi nhận đúng 665.000 đ (= 100% số dư); dòng chuyển "Đã nộp", đã nộp 665.000 đ, còn lại 0 đ, không còn nút "Ghi nhận tiền" | HH-A1102: đã nộp 665.000 đ, còn lại 0 đ, trạng thái "Đã nộp", không còn nút ghi nhận. Chưa chụp ảnh hộp thoại xác nhận | Pass | [Hình 3](image/Screenshot%202026-12-13%20163907.png), [Hình 8](image/Screenshot%202026-12-13%20164109.png) |
| PAY-UI-02 | Hiển thị khoản còn thiếu/còn nợ | (a) Kỳ "Phí quản lý T12/2026 (demo)": 6 hộ chưa nộp; (b) bộ lọc "Tất cả kỳ thu", Tình trạng "Tất cả" | Hộ chưa nộp hiện "Còn nợ", còn lại = phải thu, có nút "Ghi nhận tiền"; dòng tổng đếm đúng số khoản chưa/đã thanh toán; không có ô nhập số tiền (không nhận nộp một phần) | (a) "7 khoản · 6 chưa thanh toán · 1 đã thanh toán", 6 hộ Còn nợ (vd A-1001 còn 437.500 đ); (b) "20 khoản · 15 chưa thanh toán · 5 đã thanh toán" | Pass | [Hình 7](image/Screenshot%202026-12-13%20164050.png), [Hình 8](image/Screenshot%202026-12-13%20164109.png) |
| PAY-UI-03 | Xem lịch sử thanh toán theo hộ/khoản thu | Hộ HH-A1102 đã nộp ở PAY-UI-01 | Lọc theo kỳ thấy đúng dòng đã nộp, đã nộp = phải thu; xem được từng giao dịch | Lọc theo kỳ thấy HH-A1102 đã nộp 665.000 đ = phải thu. Lịch sử từng giao dịch: chưa có API | Chờ xác nhận (thiếu API `GET /payments`) | [Hình 8](image/Screenshot%202026-12-13%20164109.png) |
| STAT-01 | Tổng hợp thống kê trong kỳ | Kỳ "Phí vệ sinh 2026 - đợt 20/12 (demo)": 6 hộ, phải thu 33.000 / 22.000 / 33.000 / 11.000 / 22.000 / 11.000 đ (số người × đơn giá demo 11.000 đ/người, không phải đơn giá chuẩn 72.000 đ), chưa hộ nào nộp | Tổng phải thu 132.000 đ; Tổng đã thu 0 đ; Còn lại 132.000 đ; Hộ đã nộp 0/6 (0%) | 4 thẻ hiện đúng: 132.000 đ / 0 đ / 132.000 đ / 0/6 – 0% đã hoàn tất | Pass | [Hình 9](image/Screenshot%202026-12-13%20164137.png) |
| STAT-02 | Lọc/đối chiếu thống kê và dữ liệu nguồn | Kỳ ở STAT-01, trạng thái "Tất cả" | Bảng công nợ liệt kê đủ 6 hộ; dòng đối chiếu báo khớp (tổng từ `/charges` = `/summary`) | Bảng có 6 hộ "Còn nợ", tổng cột phải thu 132.000 đ; hiện "Đối chiếu: tổng tính từ danh sách khoản phải thu khớp với số liệu thống kê." | Pass | [Hình 9](image/Screenshot%202026-12-13%20164137.png) |
| STAT-03 | Xuất báo cáo công nợ ra Excel | Kỳ ở STAT-01, bấm "Xuất Excel (.xlsx)" (tài khoản admin) | File gồm thông tin kỳ, A. căn chưa đóng, B. căn đã đóng đủ, C. tổng kết; số liệu trùng với màn hình thống kê | File xuất lúc 13/12/2026 16:41: A. 6 căn chưa đóng, cộng 132.000 đ; B. 0 căn; C. tổng phải thu 132.000, đã thu 0, còn thiếu 132.000, đã đóng đủ 0/6 – khớp Hình 9 | Pass | [Hình 10](image/BaoCao_Phi_ve_sinh_2026_dot_20_12_demo_20261213.png), [file .xlsx](image/BaoCao_Phi_ve_sinh_2026_dot_20_12_demo_20261213.xlsx) |
| UI-ERR-01 | Hiển thị lỗi API hoặc dữ liệu không hợp lệ | (a) Kỳ "Phí dịch vụ T12/2026 (demo)" bắt đầu 01/12 nhưng đơn giá phí dịch vụ 10.000 đ hết hiệu lực 14/12, đơn giá 15.000 đ từ 15/12; (b) nhập đơn giá với "Hiệu lực từ" 13/12 muộn hơn ngày bắt đầu kỳ Tiền điện T12; (c) tắt backend / tạo kỳ tên rỗng / ghi nhận lại khoản đã nộp | (a) kỳ bị gắn cảnh báo "Thiếu đơn giá", bảng đơn giá báo chưa có đơn giá áp dụng; (b) form cảnh báo trước khi lưu; (c) thông báo lỗi, không trắng trang | (a) Danh sách kỳ hiện "Chưa lập" + "Thiếu đơn giá"; bảng đơn giá ghi "Chưa có đơn giá đang áp dụng cho: Phí dịch vụ chung cư"; (b) form hiện khung cảnh báo nêu kỳ Tiền điện T12/2026 sẽ không lập được; (c) chưa có ảnh | Pass (a)(b); (c) chưa có ảnh | [Hình 1](image/Screenshot%202026-12-13%20163220.png), [Hình 4](image/Screenshot%202026-12-13%20163959.png), [Hình 6](image/Screenshot%202026-12-13%20164031.png) |

## 5. Blocker và phối hợp

| Ngày | Phụ thuộc (rule/API/dữ liệu) | Module/người cần phối hợp | Nội dung cần thống nhất | Trạng thái |
|---|---|---|---|---|
| 01/12 | Quy tắc phí và đơn giá demo | PO / M3 | Đơn giá từng loại phí, quy tắc người mới đến tính ở đợt ngày 28 (phí vệ sinh), thanh toán đúng 100% số dư (BR-06) | Đã chốt 03/12 (PO duyệt giá demo) |
| 02/12 | DTO/contract API thu phí | M3 | Kiểu dữ liệu theo `BillingDtos.java` và T03 API contract để viết `billingApi.ts` | Đã chốt, dùng từ 04/12 |
| 03/12 | Component dùng chung `management/ui` | M4 | M5 import `StateBlock`, `Field`, `useLoad`, `errorMessage` và CSS `mgmt-*` từ code M4 | Đã dùng chung |
| 03/12 | API M3 cho các màn hình M5 | M3 | `fee-types`, `fee-rates`, `billing-periods`, `generate-charges`, `charges`, `payments`, `summary` | Đã có, tích hợp 04–07/12 |
| 05/12 | Preview khoản phải thu | M3 | Endpoint xem trước trước khi lập (wireframe §5) hay chấp nhận lập trực tiếp cho MVP | Đang chờ; MVP lập trực tiếp |
| 06/12 | Thông tin QR/tài khoản đích | PO / M3 | Ảnh QR và tài khoản hiển thị trên hộp thoại thanh toán (SRS §2.2) | Chưa xác nhận; UI chỉ ghi nhận thủ công |
| 07/12 | Backend gộp M2+M3 | M1 / M2 / M3 | Schema gộp, `payments.method = STATIC_QR`, thêm `GET /billing-periods`; dữ liệu hộ/căn từ M2 | Đã gộp, chạy luồng đầu-cuối 08/12 |
| 09/12 | API lịch sử thanh toán | M3 | Bổ sung `GET /api/v1/payments?householdId=&chargeId=` cho FR-11 (test PAY-UI-03) | Đang chờ |
| 13/12 | Định dạng xuất báo cáo | Nhóm / PO | Xuất Excel `.xlsx` theo kỳ, chỉ ADMIN được xuất | Đã chốt, đã làm (Hình 10) |
| 13/12 | Phân quyền và endpoint mới | Nhóm / M3 | Lập khoản phải thu, đóng kỳ, xuất Excel chỉ ADMIN; thêm `GET /fee-rates`, `POST /billing-periods/{id}/close` | Đã có trong `M5/backend`; chờ đồng bộ sang `backend-integration` (M3 + M1) |
| 13/12 | Dữ liệu demo đơn giá | M3 / M5 | Một số đơn giá demo nhập tay qua UI ghi sai đơn vị (phí gửi xe, phí vệ sinh đang là VND/kWh; đơn giá gốc trong migration đúng đơn vị), cần sửa rồi chụp lại Hình 4, 6 | Đang xử lý |
| 13/12 | Thay thế đơn giá cũ khi thêm đơn giá mới | M3 / M5 | Hình 6 có 2 đơn giá "Đang áp dụng" cùng lúc cho cùng loại phí (tiền điện 3.000 và 3.500 đ; phí vệ sinh 10.000 và 11.000 đ) và dòng hiệu lực "01/12/2026 – 30/11/2026". Nguyên nhân: `createFeeRate` chỉ thay thế đơn giá còn hiệu lực tại ngày bắt đầu của đơn giá mới, còn engine lấy đơn giá đầu tiên trong danh sách | Đã sửa trong `M5/backend` (thay thế mọi đơn giá ACTIVE cùng loại/loại xe, không đặt ngày kết thúc trước ngày bắt đầu); cần dọn dữ liệu demo và đồng bộ sang `backend-integration` |

## 6. Tích hợp, review và phần còn lại

- **Luồng đã kết nối API M3 / phần đang dùng dữ liệu mẫu:** cả 3 tab M5 gọi API thật của M3 (`fee-types`, `fee-rates`, `billing-periods`, `close`, `generate-charges`, `charges`, `payments`, `summary`) và M2 (`households`, `apartments`); không còn dữ liệu cứng trong UI, dữ liệu hiển thị là dữ liệu demo nạp vào database. Code ở `M5/src/billing/` và `M5/src/management/Management.tsx`; bản giống hệt đã có trong frontend chung `m4/frontend/src/billing/`. Backend chạy demo: `M5/backend`.
- **Review đã nhận/thực hiện và thay đổi sau review:** ô số tiền thanh toán chỉ đọc + checkbox xác nhận để đúng BR-06; hiển thị mã hộ/mã căn thay cho id; thêm dòng đối chiếu tổng; hiển thị chi tiết bảng đơn giá và mục "Lưu ý về kỳ thu" (commit `2a62866`); sửa giao diện thanh toán – lọc theo kỳ/tình trạng/hộ, xem tất cả kỳ (`2ae3b1e`, `1319c5d`); lập khoản phải thu, đóng kỳ và xuất Excel chỉ cho ADMIN theo quyết định nhóm (`62e30a8`, `8007fa0`).
- **Việc còn lại, người phụ trách và hạn:** đồng bộ `GET /fee-rates`, `close`, phân quyền ADMIN và bản sửa thay thế đơn giá cũ từ `M5/backend` sang `backend-integration` (M3 + M1); dọn các đơn giá demo đang trùng "Đang áp dụng" (M5); màn hình lịch sử giao dịch khi có `GET /payments` (M3 + M5); xem trước khi lập khoản thu (M3 + M5); hiển thị QR (PO + M5); sửa đơn vị đơn giá demo bị nhập sai (phí gửi xe, phí vệ sinh đang ghi VND/kWh) rồi chụp lại Hình 4, 6 (M5); chụp bổ sung hộp thoại ghi nhận tiền, thông báo thành công/lỗi (M5).
- **Bằng chứng demo đã lưu và dữ liệu đã ẩn:** ảnh trong [`image/`](image/) (Hình 1–10, chụp 13/12/2026) và file báo cáo [`BaoCao_Phi_ve_sinh_2026_dot_20_12_demo_20261213.xlsx`](image/BaoCao_Phi_ve_sinh_2026_dot_20_12_demo_20261213.xlsx); dữ liệu kỳ thu/hộ/căn là dữ liệu demo giả lập (hậu tố "(demo)", mã HH-xxxx), không có tài khoản ngân hàng hay thông tin cá nhân thật.
- **Giới hạn hiện tại (ví dụ chưa có cổng thanh toán nếu chưa làm):** không có cổng thanh toán/đối soát tự động; chưa hiển thị ảnh QR; không nhận trả thiếu/thừa/một phần (đúng thiết kế BR-06); chưa có lịch sử giao dịch chi tiết; chưa có xem trước khi lập khoản thu; đóng kỳ được nhưng chưa mở lại kỳ; thống kê và xuất Excel chỉ theo từng kỳ, chưa lọc theo tòa/nhiều kỳ.
- **Bài học kinh nghiệm / tổng kết cá nhân:** viết kiểu dữ liệu TypeScript bám theo DTO backend giúp phát hiện sớm lệch contract; quy tắc nghiệp vụ (BR-06) nên được ép ở cả UI lẫn server; cần chốt danh sách endpoint (lịch sử, preview) sớm hơn để UI không bị thiếu chức năng so với wireframe.
