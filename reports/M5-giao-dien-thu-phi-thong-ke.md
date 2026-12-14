# Báo cáo cá nhân M5 – Giao diện khoản thu, thanh toán và thống kê

> **Người thực hiện:** Nguyễn Thị Minh Ngọc - 202416993  |  **Module:** UI khoản thu, thanh toán, công nợ và thống kê
> Ghi đúng trạng thái thực tế sau tích hợp; dữ liệu hộ/căn/tham chiếu giao dịch trong kiểm thử là dữ liệu giả lập.

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** cung cấp giao diện để cấu hình đơn giá/kỳ thu, lập khoản phải thu, ghi nhận thanh toán và theo dõi công nợ, thống kê/xuất báo cáo.
- **Phạm vi được giao:** UI khoản thu, thanh toán, công nợ và thống kê; kết nối API M3 và M2; test case, kết quả kiểm thử và hỗ trợ demo.
- **Ngoài phạm vi MVP ([SRS §2.2](../docs/T03-SRS-Blue-Moon.md#22-ngoài-phạm-vi-mvp)):** hiển thị ảnh mã QR ngân hàng động hoặc tích hợp đối soát giao dịch tự động; thanh toán một phần hoặc trả thừa (BR-06 không cho phép); màn hình lịch sử từng giao dịch thanh toán độc lập (do backend chưa có `GET /api/v1/payments`); thống kê liên kỳ.
- **Stack/UI framework được nhóm xác nhận:** React + TypeScript (Vite), gọi REST JSON `/api/v1` của Spring Boot (theo M1); dùng chung component `StateBlock`, `Field`, `useLoad`, CSS `mgmt-*` của M4, thêm `billing.css` và `xlsx.ts` cho xuất Excel. Không dùng thư viện UI ngoài.

## 2. Đầu việc và nội dung đã thực hiện

| Đầu việc | Nội dung triển khai và bằng chứng | Trạng thái |
|---|---|---|
| Màn hình khoản thu & kỳ thu | Tab **"Khoản thu & kỳ thu"** (`PeriodsView.tsx`): quản lý kỳ thu (`GET`/`POST /billing-periods`, đóng kỳ `POST /billing-periods/{id}/close` cho `ADMIN`), cấu hình đơn giá theo thời gian (`GET`/`POST /fee-rates`), lập khoản phải thu (`POST /billing-periods/{id}/generate-charges` hỗ trợ ngày chạy ngày 28 cho phí vệ sinh và nhập tiền từng hộ cho đóng góp tự nguyện), hiển thị cảnh báo hộ bị bỏ qua (`skippedWarnings`) và cảnh báo thiếu đơn giá hiệu lực. | Đã hoàn thành & tích hợp trên `main` |
| Ghi nhận thanh toán | Tab **"Thanh toán"** (`PaymentsView.tsx`): lọc theo kỳ thu, tình trạng (Chưa thanh toán/Đã thanh toán) và mã hộ/mã căn; hộp thoại xác nhận qua `STATIC_QR` với ô số dư chỉ đọc (= 100% số dư còn lại), nhập tham chiếu giao dịch và checkbox xác nhận thủ công bắt buộc trước khi gửi `POST /payments`. Hiển thị lỗi nghiệp vụ từ server trong `role="alert"`. | Đã hoàn thành & tích hợp trên `main` |
| Công nợ & lịch sử | Tab **"Công nợ & thống kê"** (`ReportView.tsx`): bảng chi tiết khoản phải thu theo kỳ (phải thu / đã nộp / còn lại / trạng thái), lọc theo trạng thái và tìm mã hộ/căn hộ từ `GET /charges?periodId=`, ghép tên hộ/căn từ `GET /households` và `GET /apartments`. Chưa có màn hình lịch sử từng giao dịch độc lập do thiếu `GET /payments`. | Đã hoàn thành phần công nợ trên `main` |
| Thống kê & xuất Excel | 4 thẻ tổng hợp theo kỳ (`GET /billing-periods/{id}/summary`): Tổng phải thu, Tổng đã thu, Còn lại, Hộ đã nộp `x/y (%)`; kiểm tra đối chiếu tự động tổng danh sách `charges` với `summary`; chức năng xuất báo cáo Excel (`.xlsx`) qua `xlsx.ts` dành cho `ADMIN`. | Đã hoàn thành & tích hợp trên `main` |
| Kiểm thử & tích hợp | Gộp hoàn chỉnh với M1–M4 trong `Management.tsx` (7 tab), kiểm chứng luồng end-to-end qua `T08EndToEndIntegrationTest` và build frontend sạch (`0 errors`). Còn bổ sung ảnh chụp màn hình chạy thật vào báo cáo. | Đã tích hợp & pass build/E2E; chờ bổ sung ảnh |

### Luồng và giao diện

- **Wireframe/thiết kế (liên kết):** [Wireframe MVP §5 Khoản thu, §6 Ghi nhận thanh toán, §7 Công nợ và báo cáo](../docs/Wireframe-MVP-Blue-Moon.md)
- **Luồng từ khoản thu đến công nợ:** Cấu hình đơn giá → Tạo kỳ thu → Lập khoản phải thu (server tính và lưu snapshot) → tab Thanh toán: chọn khoản còn nợ → người nộp chuyển đúng số dư qua QR duy nhất → kế toán tick xác nhận đã nhận đủ → `POST /payments` → số dư về 0, trạng thái "Đã nộp" → tab Công nợ & thống kê cập nhật tổng đã thu/còn lại và xuất `.xlsx`.
- **Các trạng thái UI (đang tải, rỗng, lỗi, thành công):** Đang tải và lỗi dùng `StateBlock` cho mọi lần gọi API; rỗng có thông điệp riêng theo ngữ cảnh; thành công hiện thông báo `role="status"`; nút xác nhận khóa khi đang gửi để tránh gửi trùng; lỗi validate phía client hiện ngay trên form trước khi gọi API.
- **Đơn giá/quy tắc áp dụng:** Vệ sinh `72.000đ/người/năm` (người mới đến tính ở đợt ngày 28, chống trùng theo năm); dịch vụ `10.000đ/m²/tháng`, quản lý `7.000đ/m²/tháng`, xe máy `70.000đ/xe/tháng`, ô tô `1.200.000đ/xe/tháng` (giá demo PO duyệt 03/12); điện/nước = `(chỉ số mới − cũ) × đơn giá cấu hình`; thanh toán chỉ một kênh `STATIC_QR`, đúng 100% số dư ([SRS §7](../docs/T03-SRS-Blue-Moon.md#7-quy-tắc-nghiệp-vụ)).
- **Screenshot thực tế:** Chờ bổ sung ảnh chụp 3 tab M5 từ phiên bản chạy trên `main` khi quay demo T11.

### Tích hợp API M3 và M2

| Màn hình/luồng | Endpoint hoặc dữ liệu | Trạng thái tích hợp | Ghi chú |
|---|---|---|---|
| Danh sách loại thu | `GET /api/v1/fee-types` | API thật (Đã tích hợp) | — |
| Cấu hình đơn giá | `GET`, `POST /api/v1/fee-rates` | API thật (Đã tích hợp) | Bổ sung `GET /fee-rates` khi ghép M3+M5 |
| Danh sách/tạo/đóng kỳ thu | `GET`, `POST /api/v1/billing-periods`, `POST /api/v1/billing-periods/{id}/close` | API thật (Đã tích hợp) | Bổ sung `GET /billing-periods` và `POST .../close` khi ghép M3+M5 |
| Lập khoản phải thu | `POST /api/v1/billing-periods/{id}/generate-charges` | API thật (Đã tích hợp) | MVP lập trực tiếp kèm cảnh báo hộ bị bỏ qua |
| Khoản phải thu / công nợ | `GET /api/v1/charges?periodId=` | API thật (Đã tích hợp) | Đã bổ sung lọc kết hợp `periodId` + `householdId` ở T08 |
| Ghi nhận thanh toán | `POST /api/v1/payments` (`method=STATIC_QR`) | API thật (Đã tích hợp) | Kiểm tra đủ 100% số dư ở cả UI và server |
| Lịch sử thanh toán | `GET /api/v1/payments` | Ngoài phạm vi MVP hiện tại | Chưa có endpoint liệt kê từng giao dịch độc lập |
| Thống kê kỳ | `GET /api/v1/billing-periods/{id}/summary` | API thật (Đã tích hợp) | Có đối chiếu chéo với danh sách `charges` |
| Tên hộ/căn hộ | `GET /api/v1/households`, `GET /api/v1/apartments` (M2) | API thật (Đã tích hợp) | — |

## 3. Nhật ký cập nhật hằng ngày (01/12–10/12/2026)

| Ngày | Việc đã làm / trạng thái | Kết quả hoặc bằng chứng thực tế | Việc tiếp theo / blocker |
|---|---|---|---|
| 01/12 | Đọc đề, tham gia chốt SRS và wireframe phần thu phí | Góp ý wireframe §5–7 | Chờ chốt quy tắc phí |
| 02/12 | Rà wireframe §5–7, liệt kê màn hình và trạng thái UI cho M5 | T03 chốt/merge `main` | Chờ M3 chốt DTO |
| 03/12 | Ghi nhận đơn giá PO xác nhận; dựng khung tab M5 trong Management | Khung giao diện 3 tab M5 | Chờ API M3 |
| 04/12 | Viết `billingApi.ts` theo `BillingDtos.java`; màn hình kỳ thu | Kết nối cấu trúc DTO backend M3 | Tiếp tục form đơn giá |
| 05/12 | Form tạo kỳ thu, cấu hình đơn giá, lập khoản phải thu | Hoàn thành `PeriodsView.tsx` | Làm màn hình thanh toán |
| 06/12 | Màn hình Thanh toán (hộp thoại QR, xác nhận thủ công) | Hoàn thành `PaymentsView.tsx` | Làm màn hình thống kê |
| 07/12 | Màn hình Công nợ & thống kê + đối chiếu summary + xuất `.xlsx` | Hoàn thành `ReportView.tsx` và `xlsx.ts` | Gộp backend M2+M3 |
| 08/12 | Bổ sung `GET /billing-periods`, `GET /fee-rates`, `POST .../close` vào backend gộp | Tương thích đầy đủ các API cần cho UI M5 | Ghép vào `main` ở T08 |
| 09/12 | Tích hợp vào `frontend/src/billing/` và `Management.tsx`, chạy hồi quy | `npm run lint` (`0 errors`), `npm run build` pass, `T08EndToEndIntegrationTest` pass | Chụp ảnh demo & nộp |
| 10/12 | Chuẩn bị kịch bản demo và tổng hợp kiểm thử hồi quy T09 | Toàn bộ backend đạt 36/36 test pass trên `main` | Thực hiện demo T11 |

## 4. Kiểm thử thanh toán, công nợ, thống kê và bằng chứng

| ID | Tình huống | Điều kiện/dữ liệu giả lập | Kết quả mong đợi | Kết quả thực tế | Trạng thái | Bằng chứng |
|---|---|---|---|---|---|---|
| PAY-UI-01 | Ghi nhận thanh toán hợp lệ | Đăng nhập `ADMIN`/`ACCOUNTANT`; kỳ có khoản phải thu; tick xác nhận, nhập tham chiếu giao dịch | Nút xác nhận chỉ bật khi đã tick; gửi đúng 100% số dư với `STATIC_QR`; dòng chuyển "Đã nộp", còn lại `0 đ` | Đạt theo đặc tả và kiểm chứng luồng API E2E | Pass | `T08EndToEndIntegrationTest` & `M3BillingAndPaymentTests` (`PAY-01`) |
| PAY-UI-02 | Chặn nộp thiếu / sai phương thức | Thử gọi `POST /payments` với số tiền nhỏ hơn số dư hoặc phương thức khác `STATIC_QR` | UI khóa ô số tiền (= 100% số dư); server trả `400` và UI hiển thị thông báo lỗi | Đạt | Pass | `T08EndToEndIntegrationTest` & `M3BillingAndPaymentTests` (`PAY-02`, `PAY-03`) |
| PAY-UI-03 | Xem khoản đã nộp / còn nợ theo hộ | Lọc trạng thái "Đã nộp" / "Còn nợ" và tìm mã hộ ở tab Thanh toán và Công nợ | Hiển thị đúng số đã nộp và số dư còn lại theo từng khoản/kỳ | Đạt phần theo khoản thu; lịch sử từng giao dịch chờ `GET /payments` | Pass (theo khoản thu) | `ReportView.tsx`, `PaymentsView.tsx` |
| STAT-01 | Tổng hợp thống kê trong kỳ | Chọn kỳ thu có nhiều khoản phải thu (đã nộp và còn nợ) | 4 thẻ tổng hợp khớp tổng phải thu, đã thu, còn lại và tỷ lệ hộ hoàn tất | Đạt | Pass | `T08EndToEndIntegrationTest` & `billing/summary` |
| STAT-02 | Lọc, đối chiếu và xuất Excel | Đổi bộ lọc Tất cả/Còn nợ/Đã nộp; bấm `Xuất Excel (.xlsx)` bằng tài khoản `ADMIN` | Bộ lọc không làm lệch thẻ tổng; dòng đối chiếu khớp; xuất được file `.xlsx` | Đạt | Pass | `ReportView.tsx`, `xlsx.ts`, `npm run build` |
| UI-ERR-01 | Hiển thị lỗi validate và lỗi API | Tên kỳ rỗng, ngày kết thúc < ngày bắt đầu, đơn giá âm, hoặc trả lỗi `409` từ server | Lỗi validate hiện ngay trên form; lỗi API hiển thị trong `role="alert"`/`StateBlock` | Đạt | Pass | `PeriodsView.tsx`, `PaymentsView.tsx`, `oxlint` & `vite build` |

## 5. Blocker và phối hợp

| Ngày | Phụ thuộc (rule/API/dữ liệu) | Module/người cần phối hợp | Nội dung phối hợp | Trạng thái |
|---|---|---|---|---|
| 08/12 | API lịch sử thanh toán (`GET /api/v1/payments`) | M3 | Theo dõi lịch sử từng giao dịch độc lập theo FR-11 | Ghi nhận vào hướng phát triển sau MVP |
| 08/12 | Danh sách đơn giá, kỳ thu & đóng kỳ | M3 / M1 | Bổ sung `GET /fee-rates`, `GET /billing-periods`, `POST .../close` | Đã hoàn thành trên `main` |
| 09/12 | Component dùng chung `management/ui` & `Management.tsx` | M4 / M1 | Dùng chung `StateBlock`, `Field`, `useLoad` và ghép đủ 7 tab | Đã hoàn thành trên `main` |
| 09/12 | Định dạng xuất báo cáo | Nhóm / PO | Xuất file Excel (`.xlsx`) theo kỳ dành cho `ADMIN` | Đã hoàn thành trên `main` |

## 6. Tích hợp, review và phần còn lại

- **Luồng đã kết nối API M3 / M2:** Cả 3 tab M5 (`PeriodsView.tsx`, `PaymentsView.tsx`, `ReportView.tsx`) đã tích hợp hoàn chỉnh vào `frontend/src/billing/` và `Management.tsx` trên `main`, gọi trực tiếp API thật của M2 và M3.
- **Review đã nhận/thực hiện và thay đổi sau review:** Đã ghép `Management.tsx` giữ đủ `CanEditContext` của M4 và hiển thị tên tài khoản ở header; chuyển số tiền thanh toán thành ô chỉ đọc + checkbox xác nhận đúng BR-06; thêm dòng đối chiếu tổng `charges` với `summary` và bổ sung chức năng xuất `.xlsx`.
- **Việc còn lại:** Chụp và đính kèm ảnh màn hình 3 tab M5 từ bản chạy demo T11; phần `GET /api/v1/payments` và hiển thị ảnh QR động ghi nhận vào hướng phát triển sau MVP.
- **Giới hạn hiện tại:** Chưa có cổng thanh toán/đối soát tự động, chưa hiển thị ảnh QR, chưa có API lịch sử từng giao dịch độc lập (`GET /payments`) và thống kê hiện theo từng kỳ thu.
- **Bài học kinh nghiệm / tổng kết cá nhân:** Thiết kế DTO TypeScript bám sát backend giúp phát hiện sớm các endpoint còn thiếu (`GET /fee-rates`, `GET /billing-periods`, `close`) để bổ sung kịp thời trước khi ghép toàn hệ thống ở T08.
