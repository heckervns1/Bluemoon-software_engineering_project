# SRS — Hệ thống quản lý chung cư Blue Moon

**Phiên bản:** 0.3 — 04/12/2026, CSDL đổi sang PostgreSQL; bản hoàn thiện T03 (kế thừa bản nháp 0.1 của M1 ngày 03/12/2026 trên nhánh `m1-app-auth-integration`)
**Trạng thái:** Chờ cả nhóm review. Mục nào ghi **[Đề xuất]** là đề xuất thiết kế, chưa phải quyết định của PO; các câu hỏi cần chốt nằm ở §10.
**Tài liệu liên quan:** [ERD và schema](ERD-Blue-Moon.md) · [Schema PostgreSQL bản nháp](schema-draft-mysql.sql) · [Danh sách API](T03-API-contract.md) · [Wireframe MVP](Wireframe-MVP-Blue-Moon.md) · [Kế hoạch 10 ngày](Ke-hoach-10-ngay-Blue-Moon.md)

Bố cục theo khung SRS trong slide `IT3180_Pr05_Prj-C6-P1_final.pdf` (tr.15–19): giới thiệu → tổng quan và quy trình nghiệp vụ → đặc tả chức năng (use case) → phi chức năng và ràng buộc.

---

## 1. Giới thiệu

### 1.1 Mục đích

Tài liệu mô tả các yêu cầu có thể kiểm chứng cho MVP web app quản lý căn hộ, hộ cư trú/nhân khẩu và thu phí của chung cư Blue Moon. Đây là căn cứ để M2–M5 thiết kế dữ liệu, API, giao diện và test case. Các mã `FR-*`, `NFR-*`, `BR-*`, `UC-*` và `AC-*` dùng để truy vết từ yêu cầu → thiết kế → kiểm thử.

### 1.2 Phạm vi

Hệ thống thay việc ghi sổ và dùng bảng tính rời rạc. Người dùng là Ban quản trị và kế toán của **một** khu chung cư. Phạm vi gồm hai luồng nghiệp vụ, theo slide Pr05 tr.7: (1) quản lý thông tin hộ và nhân khẩu; (2) quản lý thu phí và đóng góp. Nhóm mở rộng thêm căn hộ, xe, chỉ số điện/nước và thanh toán QR.

**Trong phạm vi MVP**

- Đăng nhập/đăng xuất bằng tài khoản nội bộ, với hai vai trò `ADMIN` và `ACCOUNTANT` (đã có trong nền M1).
- Quản lý căn hộ, chủ sở hữu, hộ cư trú, nhân khẩu và biến đổi nhân khẩu (chuyển đến, chuyển đi, tạm trú, tạm vắng), phương tiện đăng ký.
- Ghi chỉ số điện/nước theo căn hộ và kỳ.
- Khai báo loại khoản thu và đơn giá có hiệu lực theo thời gian; tạo kỳ/đợt thu; lập khoản phải thu cho từng hộ.
- Tạo đợt đóng góp tự nguyện và ghi nhận số tiền ủng hộ.
- Hiển thị **một** mã QR chuyển khoản với đúng số tiền phải trả; kế toán xác nhận thủ công là đã nhận tiền.
- Tra cứu công nợ và lịch sử thanh toán; thống kê theo đợt và theo loại thu.

**Ngoài phạm vi MVP**

- Tài khoản/cổng tự phục vụ cho cư dân; thông báo SMS/email; ứng dụng di động.
- Tích hợp API ngân hàng/cổng thanh toán, tự động đối soát giao dịch.
- Thuế, hóa đơn điện tử, kế toán tổng hợp, quản lý bảo trì/tài sản.
- Biểu giá điện/nước bậc thang; nhắc nợ/thu hồi công nợ tự động.

**Cấu hình trước khi chạy demo:** năm tính phí vệ sinh, đơn giá điện/nước theo kỳ, tài khoản/ảnh QR đích. Không đưa tài khoản ngân hàng hay QR thật vào source hoặc báo cáo.

### 1.3 Từ điển thuật ngữ

| Thuật ngữ | Định nghĩa trong hệ thống |
|---|---|
| Căn hộ | Đơn vị ở có mã duy nhất (ví dụ `A-1203`), có tầng, diện tích sử dụng (m²) và trạng thái. |
| Chủ sở hữu | Người có quyền sở hữu căn hộ. Một người có thể sở hữu nhiều căn hộ. Sở hữu **không** đồng nghĩa với cư trú. |
| Hộ cư trú (hộ) | Nhóm người cùng sinh sống tại một căn hộ trong một khoảng thời gian; tương ứng "hộ gia đình" trong slide. Hộ là đối tượng phải nộp các khoản thu. |
| Chủ hộ | Nhân khẩu đại diện cho hộ, có quan hệ `CHU_HO`. |
| Nhân khẩu | Người được ghi nhận trong hệ thống (cư dân, chủ sở hữu). |
| Thường trú / Tạm trú | Hình thức cư trú của nhân khẩu trong hộ. |
| Tạm vắng | Nhân khẩu vẫn thuộc hộ nhưng tạm thời không ở trong một khoảng ngày. |
| Loại khoản thu | Danh mục thu (vệ sinh, dịch vụ, quản lý, gửi xe máy, gửi ô tô, điện, nước, đóng góp) kèm căn cứ tính. |
| Đơn giá | Mức tiền theo đơn vị (người/tháng, m²/tháng, xe/tháng, kWh, m³) và khoảng ngày hiệu lực. |
| Kỳ thu / Đợt thu | Khoảng thời gian hoặc chiến dịch để gom khoản phải thu và báo cáo: kỳ tháng, kỳ năm (vệ sinh) hoặc đợt đóng góp. |
| Lần lập | Một lần chạy lập khoản phải thu cho một loại thu trong một kỳ. Riêng phí vệ sinh có lần lập bổ sung (ngày 28, chuyển đi). |
| Khoản phải thu | Số tiền một hộ phải nộp cho một loại thu trong một lần lập. Lưu snapshot số lượng, đơn giá và thành tiền. |
| Công nợ | Tổng các khoản phải thu chưa thanh toán của hộ. |
| Giao dịch thanh toán | Một lần kế toán xác nhận đã nhận tiền qua QR cho một hoặc nhiều khoản phải thu. |

### 1.4 Tài liệu tham khảo

- `IT3180_Pr05_Prj-C6-P1_final.pdf`: đề bài (tr.5–7), tác nhân (tr.9), luồng nghiệp vụ và phân rã chức năng (tr.10–13), khung SRS (tr.15–19).
- `IT3180_Pr06_Prj-C6-P2_final.pdf`: use case thu phí (tr.8–13), đặc tả UC Tạo khoản thu (tr.15–18), activity diagram có swimlane (tr.20–22).
- `IT3180_0705`/`0707` (wireframe, Lo-Fi prototype); `IT3180_0604`, `0704` (ERD, mô hình quan hệ).
- `reports/M1-khung-ung-dung-tich-hop.md` §3 (contract API/lỗi) và code nhánh `m1-app-auth-integration`.
- Báo cáo mẫu của các nhóm khác chỉ được dùng để tham khảo cách trình bày. Không lấy đơn giá hay kết quả test từ các báo cáo đó (xem bản 0.1 §9).

---

## 2. Tổng quan hệ thống và quy trình nghiệp vụ

### 2.1 Bối cảnh và tác nhân

Slide Pr05 tr.9 nêu hai tác nhân: *Tổ trưởng/Tổ phó* (quản lý nhân khẩu, phân quyền) và *Kế toán* (thu phí). Blue Moon ánh xạ hai tác nhân này như sau:

| Tác nhân | Vai trò hệ thống | Mục tiêu |
|---|---|---|
| Ban quản trị / quản trị viên | `ADMIN` | Quản lý tài khoản; dữ liệu căn hộ, hộ, nhân khẩu, xe; cấu hình loại thu và đơn giá; xem báo cáo. |
| Kế toán | `ACCOUNTANT` | Ghi chỉ số, tạo kỳ thu và lập khoản phải thu, ghi nhận thanh toán và đóng góp, tra cứu và thống kê. |
| Cư dân / chủ hộ | — (không đăng nhập) | Bên liên quan: là đối tượng được quản lý và là người nộp tiền. |

### 2.2 Ma trận quyền [Đề xuất]

Server kiểm tra quyền ở từng endpoint. Việc ẩn nút trên UI không được coi là kiểm soát truy cập. ✔ = đọc và ghi; 👁 = chỉ đọc; ✖ = không có quyền.

| Nhóm chức năng | ADMIN | ACCOUNTANT |
|---|---|---|
| Tài khoản người dùng | ✔ | ✖ |
| Căn hộ, chủ sở hữu, hộ, nhân khẩu, biến đổi nhân khẩu | ✔ | 👁 |
| Phương tiện | ✔ | 👁 |
| Chỉ số điện/nước | ✔ | ✔ |
| Loại khoản thu, đơn giá | ✔ | ✔ (slide Pr06 tr.10 giao "tạo/sửa/xóa khoản thu" cho kế toán) |
| Kỳ thu, lập khoản phải thu, đợt đóng góp | 👁 | ✔ |
| Xác nhận / hủy giao dịch thanh toán | 👁 | ✔ |
| Công nợ, lịch sử, thống kê | 👁 | 👁 |

### 2.3 Quy trình nghiệp vụ thu phí (theo slide Pr05 Hình 2.3, điều chỉnh cho QR)

```mermaid
flowchart TB
  subgraph KT["Kế toán"]
    A([Bắt đầu]) --> B[Lập kỳ/đợt thu]
    B --> C[Lập danh sách khoản phải thu<br/>hoặc mở đợt đóng góp]
    C --> D[Mở khoản phải thu của hộ<br/>hiển thị QR + số tiền]
    G[Đối chiếu tiền đã nhận] --> H{Đúng số tiền?}
    H -- Có --> I[Xác nhận giao dịch]
    H -- Không --> J[Từ chối, giữ nguyên công nợ]
    I --> K[Thống kê, tra cứu]
    K --> Z([Kết thúc])
  end
  subgraph HO["Hộ gia đình"]
    E[Xem thông tin phí] --> F{Loại khoản thu}
    F -- Bắt buộc --> F2[Chuyển khoản qua QR]
    F -- Đóng góp --> F1{Đồng ý ủng hộ?}
    F1 -- Có, báo số tiền --> F2
    F1 -- Không --> Z2([Kết thúc])
  end
  D --> E
  F2 --> G
```

### 2.4 Phân rã chức năng

```mermaid
flowchart TB
  R[Hệ thống Blue Moon]
  R --> Q1[1. Quản lý hộ và nhân khẩu]
  R --> Q2[2. Quản lý thu phí và đóng góp]
  R --> Q3[3. Quản lý tài khoản]
  Q1 --> Q11[1.1 Căn hộ & chủ sở hữu]
  Q1 --> Q12[1.2 Hộ cư trú & nhân khẩu]
  Q1 --> Q13[1.3 Biến đổi nhân khẩu:<br/>chuyển đến/đi, tạm trú, tạm vắng]
  Q1 --> Q14[1.4 Phương tiện]
  Q1 --> Q15[1.5 Chỉ số điện/nước]
  Q1 --> Q16[1.6 Tra cứu & thống kê nhân khẩu]
  Q2 --> Q21[2.1 Loại khoản thu & đơn giá]
  Q2 --> Q22[2.2 Kỳ thu & lập danh sách phải thu]
  Q2 --> Q23[2.3 Đợt đóng góp]
  Q2 --> Q24[2.4 Ghi nhận thanh toán QR]
  Q2 --> Q25[2.5 Công nợ & lịch sử]
  Q2 --> Q26[2.6 Thống kê theo đợt]
  Q3 --> Q31[3.1 Đăng nhập/đăng xuất]
  Q3 --> Q32[3.2 Tạo/liệt kê tài khoản kế toán]
```

---

## 3. Use case tổng quan

```mermaid
flowchart LR
  AD["👤 Ban quản trị<br/>(ADMIN)"]
  KT["👤 Kế toán<br/>(ACCOUNTANT)"]
  subgraph SYS["Hệ thống Blue Moon"]
    U0([UC-00 Đăng nhập / đăng xuất])
    U10([UC-10 Quản lý tài khoản])
    U03([UC-03 Quản lý căn hộ & cư dân])
    U04([UC-04 Biến đổi nhân khẩu])
    U05([UC-05 Quản lý phương tiện])
    U06([UC-06 Ghi chỉ số điện/nước])
    U07([UC-07 Quản lý loại thu & đơn giá])
    U08([UC-08 Tạo kỳ thu])
    U01([UC-01 Lập khoản phải thu])
    U09([UC-09 Đợt đóng góp & ghi nhận ủng hộ])
    U02([UC-02 Ghi nhận thanh toán QR])
    U11([UC-11 Hủy giao dịch đã xác nhận])
    U12([UC-12 Tra cứu công nợ & lịch sử])
    U13([UC-13 Thống kê thu theo đợt])
  end
  AD --- U0 & U10 & U03 & U04 & U05 & U06 & U07 & U12 & U13
  KT --- U0 & U06 & U07 & U08 & U01 & U09 & U02 & U11 & U12 & U13
```

Mermaid không có ký hiệu UML use case chuẩn. Khi đưa vào báo cáo, nên vẽ lại sơ đồ này bằng Astah hoặc draw.io với cùng ID. Lập khoản phải thu (UC-01) cần có kỳ thu từ UC-08; quan hệ này được ghi ở tiền điều kiện của UC-01, không vẽ thành `include`.

### Danh sách use case

| UC | Tên | Tác nhân chính | Ưu tiên | Owner thiết kế/code |
|---|---|---|---|---|
| UC-00 | Đăng nhập / đăng xuất | ADMIN, ACCOUNTANT | Must | M1 (đã có) |
| UC-10 | Quản lý tài khoản kế toán | ADMIN | Must | M1 (đã có) |
| UC-03 | Quản lý căn hộ, chủ sở hữu, hộ, nhân khẩu | ADMIN | Must | M2 / M4 |
| UC-04 | Biến đổi nhân khẩu (chuyển đến/đi, tạm trú, tạm vắng) | ADMIN | Must | M2 / M4 |
| UC-05 | Quản lý phương tiện | ADMIN | Must | M2 / M4 |
| UC-06 | Ghi chỉ số điện/nước | ADMIN, ACCOUNTANT | Must | M2 / M4 |
| UC-07 | Quản lý loại khoản thu & đơn giá | ADMIN, ACCOUNTANT | Must | M3 / M5 |
| UC-08 | Tạo kỳ thu | ACCOUNTANT | Must | M3 / M5 |
| UC-01 | Lập khoản phải thu cho kỳ | ACCOUNTANT | Must | M3 / M5 |
| UC-09 | Tạo đợt đóng góp & ghi nhận ủng hộ | ACCOUNTANT | Must | M3 / M5 |
| UC-02 | Ghi nhận thanh toán qua QR | ACCOUNTANT | Must | M3 / M5 |
| UC-11 | Hủy giao dịch đã xác nhận (có lý do) | ACCOUNTANT | Should [Đề xuất] | M3 / M5 |
| UC-12 | Tra cứu công nợ & lịch sử theo hộ | ADMIN, ACCOUNTANT | Must | M3 / M5 |
| UC-13 | Thống kê thu theo đợt / loại thu | ADMIN, ACCOUNTANT | Must | M3 / M5 |

---

## 4. Yêu cầu chức năng

Giữ nguyên FR-01…FR-14 của bản 0.1, có chỉnh sửa nhỏ (đánh dấu *sửa*). Bổ sung từ FR-15.

| ID | Yêu cầu | Ưu tiên | UC |
|---|---|---|---|
| FR-01 | Người dùng nội bộ đăng nhập/đăng xuất; giao diện truy vấn phiên hiện tại qua contract xác thực của M1. | Must | UC-00 |
| FR-02 | Từ chối truy cập chưa xác thực (`401`) và kiểm tra quyền theo vai trò ở server (`403`) theo ma trận §2.2. | Must | Tất cả |
| FR-03 | Quản lý hồ sơ căn hộ (mã, tòa, tầng, diện tích m², trạng thái); mã căn hộ không được trùng. Quan hệ sở hữu lưu riêng, có ngày hiệu lực; một người có thể sở hữu nhiều căn. | Must | UC-03 |
| FR-04 | Quản lý hộ cư trú gắn với căn hộ và nhân khẩu trong hộ (quan hệ với chủ hộ, ngày bắt đầu/kết thúc). Tra cứu được theo căn hộ, hộ, họ tên. Chuyển đến/chuyển đi không làm mất lịch sử. *(sửa)* Mỗi căn hộ có tối đa **một** hộ đang hoạt động [Đề xuất]. | Must | UC-03, UC-04 |
| FR-05 | Đăng ký, cập nhật và ngừng theo dõi phương tiện của hộ; loại xe thuộc `XE_MAY`/`O_TO`; biển số bắt buộc, được chuẩn hóa (bỏ khoảng trắng, chữ in hoa). | Must | UC-05 |
| FR-06 | Ghi chỉ số điện/nước theo căn hộ, loại tiện ích và kỳ. Chỉ số trước tự lấy từ lần ghi gần nhất (lần đầu nhập tay); chỉ số mới phải ≥ chỉ số trước. Mỗi căn hộ chỉ có một lần ghi cho mỗi tiện ích trong một kỳ. | Must | UC-06 |
| FR-07 | Khai báo loại thu và đơn giá theo đơn vị, kèm khoảng hiệu lực. Các khoảng hiệu lực của cùng một loại thu không được chồng nhau. Gửi xe máy và gửi ô tô là hai loại thu riêng. Sửa đơn giá không làm thay đổi khoản phải thu đã lập. | Must | UC-07 |
| FR-08 | Tạo kỳ thu (tên, loại kỳ `THANG`/`NAM`/`DOT_DONG_GOP`, ngày bắt đầu/kết thúc, năm tính phí). Từ chối kỳ có ngày không hợp lệ hoặc trùng tên. | Must | UC-08 |
| FR-09 | Lập khoản phải thu: chọn kỳ và loại thu → hệ thống tính số tiền **ở server**, hiển thị bản xem trước (hộ, số lượng, đơn giá, thành tiền, cảnh báo) → kế toán xác nhận → lưu snapshot. Hộ thiếu dữ liệu sẽ bị bỏ qua và nêu rõ lý do. | Must | UC-01 |
| FR-10 | Hiển thị **một** mã QR chuyển khoản đã cấu hình và đúng số tiền còn phải trả của các khoản đã chọn. Kế toán chỉ xác nhận khi đã nhận đúng số tiền; không có thanh toán một phần, trả thừa hay phương thức khác. | Must | UC-02 |
| FR-11 | Xem khoản phải thu, trạng thái (chưa nộp/đã nộp), số còn lại và lịch sử giao dịch theo hộ/kỳ/loại thu. | Must | UC-12 |
| FR-12 | Thống kê theo kỳ/đợt: tổng phải thu, tổng đã thu, số hộ đã nộp/tổng số hộ, chi tiết từng hộ đã nộp những khoản nào. | Must | UC-13 |
| FR-13 | Mọi thao tác ghi đều validate ở server và trả lỗi dạng `application/problem+json` với `code` ổn định theo contract M1. | Must | Tất cả |
| FR-14 | Khoản đóng góp được tạo theo từng đợt; không áp một mức bắt buộc chung cho mọi hộ. | Must | UC-09 |
| FR-15 | Biến đổi nhân khẩu: thêm nhân khẩu mới; chuyển đến/chuyển đi (đóng `active_to`); đăng ký tạm trú; ghi tạm vắng có khoảng ngày; đổi chủ hộ. Mỗi thao tác có ngày hiệu lực và người ghi. | Must | UC-04 |
| FR-16 | Hồ sơ nhân khẩu có các trường theo slide Pr05 tr.5: họ tên, bí danh, ngày sinh, giới tính, nơi sinh, nguyên quán, dân tộc, nghề nghiệp, nơi làm việc, số CCCD (tùy chọn), ngày cấp, nơi cấp, nơi thường trú trước khi chuyển đến. Chỉ bắt buộc họ tên, ngày sinh, giới tính. | Must | UC-03 |
| FR-17 | Đợt đóng góp: kế toán nhập số tiền một hộ ủng hộ (≥ mức tối thiểu của đợt, mặc định 0đ, và phải > 0). Hệ thống tạo khoản phải thu bằng đúng số đó rồi đi tiếp luồng thanh toán QR như FR-10. [Đề xuất — xem Q1 §10] | Must | UC-09 |
| FR-18 | Một giao dịch QR được trả **nhiều khoản phải thu của cùng một hộ**; số tiền giao dịch = tổng số tiền các khoản đã chọn. [Đề xuất — xem Q2 §10] | Should | UC-02 |
| FR-19 | Hủy giao dịch đã xác nhận: bắt buộc nhập lý do; giao dịch chuyển sang `DA_HUY`, các khoản liên quan trở về `CHUA_NOP`; không xóa cứng. [Đề xuất, kế thừa BR-07] | Should | UC-11 |
| FR-20 | Gửi lại cùng một yêu cầu (lập khoản, xác nhận thanh toán) không tạo bản ghi trùng; lần sau trả `409 RESOURCE_CONFLICT`. | Must | UC-01, UC-02 |
| FR-21 | Tra cứu nhân khẩu theo họ tên/căn hộ; thống kê số nhân khẩu theo trạng thái cư trú (thường trú, tạm trú, tạm vắng). | Should | UC-03 |

---

## 5. Đặc tả use case chính

Khung bảng theo slide Pr06 tr.14–18: tác nhân, tiền điều kiện, luồng chính, luồng thay thế/lỗi, hậu điều kiện.

### UC-01 — Lập khoản phải thu cho kỳ

| Mục | Nội dung |
|---|---|
| Tác nhân chính | Kế toán |
| Tiền điều kiện | Đã đăng nhập với vai trò `ACCOUNTANT`; kỳ thu tồn tại và đang mở; loại thu có đơn giá hiệu lực trong kỳ. |
| Luồng chính | 1. Kế toán chọn *Khoản thu & kỳ thu → Lập khoản phải thu*. 2. Hệ thống hiển thị form chọn kỳ và loại thu. 3. Kế toán chọn kỳ và loại thu bắt buộc. 4. Hệ thống lấy dữ liệu nguồn theo căn cứ tính (số nhân khẩu, diện tích, số xe, chỉ số). 5. Hệ thống tính số tiền cho từng hộ và trả bản xem trước gồm danh sách, tổng tiền và cảnh báo. 6. Kế toán kiểm tra và chọn *Xác nhận lập*. 7. Hệ thống lưu một *lần lập* và các khoản phải thu kèm snapshot số lượng/đơn giá/thành tiền. 8. Hệ thống hiển thị kết quả: số hộ đã lập, số hộ bị bỏ qua và lý do. |
| Luồng thay thế | 3a. Loại thu là vệ sinh → bước 4 chỉ đếm nhân khẩu **chưa** bị tính trong năm tính phí (BR-01). 3b. Loại thu là điện/nước → bước 4 lấy chỉ số kỳ; căn hộ chưa có chỉ số bị bỏ qua (AC-09). |
| Luồng lỗi | 5e. Không có đơn giá hiệu lực → `400 RATE_NOT_FOUND`, không lưu gì. 7e. Lần lập chính của kỳ/loại thu này đã tồn tại → `409`, không nhân đôi khoản thu. Sai quyền → `403`. |
| Hậu điều kiện | Các khoản phải thu ở trạng thái `CHUA_NOP` và truy vấn được; đơn giá về sau có đổi thì khoản cũ vẫn giữ nguyên. |

### UC-02 — Ghi nhận thanh toán qua QR

| Mục | Nội dung |
|---|---|
| Tác nhân chính | Kế toán |
| Tiền điều kiện | Đã đăng nhập `ACCOUNTANT`; hộ có ít nhất một khoản `CHUA_NOP`; QR đích đã được cấu hình. |
| Luồng chính | 1. Kế toán tìm hộ (mã căn/chủ hộ) trong *Thanh toán*. 2. Hệ thống hiển thị các khoản chưa nộp của hộ. 3. Kế toán chọn một hoặc nhiều khoản. 4. Hệ thống tính tổng và hiển thị QR duy nhất kèm **đúng số tiền** và nội dung chuyển khoản gợi ý. 5. Người nộp chuyển khoản. 6. Kế toán kiểm tra tài khoản nhận và thấy đúng số tiền. 7. Kế toán nhập mã tham chiếu giao dịch (nếu có) và chọn *Xác nhận đã nhận đúng số tiền*. 8. Hệ thống ghi giao dịch `DA_XAC_NHAN`, đánh dấu các khoản `DA_NOP` và hiển thị biên nhận nội bộ. |
| Luồng thay thế | 6a. Số tiền nhận được khác tổng yêu cầu → kế toán chọn *Từ chối*; hệ thống không ghi giao dịch, công nợ giữ nguyên. Việc hoàn tiền xử lý ngoài hệ thống. |
| Luồng lỗi | 8e. Một khoản vừa được người khác xác nhận (xung đột đồng thời) → `409`, UI yêu cầu tải lại. Số tiền gửi lên khác tổng server tính → `400 AMOUNT_MISMATCH`. |
| Hậu điều kiện | Lịch sử giao dịch và công nợ đối chiếu được với nhau; thống kê đợt cập nhật ngay. Không có đối soát ngân hàng tự động. |

### UC-03 — Quản lý căn hộ và cư dân

| Mục | Nội dung |
|---|---|
| Tác nhân chính | Ban quản trị (`ADMIN`) |
| Tiền điều kiện | Đã đăng nhập `ADMIN`. |
| Luồng chính | 1. Tìm căn hộ. 2. Xem chi tiết: chủ sở hữu, hộ đang ở, nhân khẩu, xe. 3. Thêm/sửa căn hộ, chủ sở hữu, hộ, nhân khẩu. 4. Lưu. 5. Hệ thống validate mã căn, diện tích > 0, ngày hiệu lực và quan hệ chủ hộ, rồi lưu. |
| Luồng lỗi | Mã căn trùng → `409`; ngày kết thúc trước ngày bắt đầu → `400` kèm lỗi theo trường; xóa bản ghi đã dùng trong khoản phải thu → từ chối, chỉ cho phép ngừng hoạt động. |
| Hậu điều kiện | Dữ liệu hiện hành được dùng cho các lần lập sau; khoản đã lập giữ snapshot. |

### UC-04 — Biến đổi nhân khẩu

| Mục | Nội dung |
|---|---|
| Tác nhân chính | Ban quản trị |
| Luồng chính | 1. Mở hộ. 2. Chọn thao tác: *Thêm nhân khẩu / Chuyển đến / Chuyển đi / Tạm trú / Tạm vắng / Đổi chủ hộ*. 3. Nhập ngày hiệu lực và thông tin liên quan. 4. Hệ thống kiểm tra (một người chỉ thuộc một hộ đang hoạt động tại một thời điểm; hộ luôn có đúng một chủ hộ) rồi lưu. |
| Luồng thay thế | 2a. *Chuyển đi* với người **chưa** bị tính phí vệ sinh năm hiện tại → hệ thống báo cho kế toán biết cần lập khoản vệ sinh cho người đó ngay (BR-01). |
| Hậu điều kiện | Có lịch sử cư trú; người chuyển đến được xét trong lần lập vệ sinh ngày 28. |

### UC-09 — Đợt đóng góp và ghi nhận ủng hộ [Đề xuất luồng]

| Mục | Nội dung |
|---|---|
| Tác nhân chính | Kế toán |
| Luồng chính | 1. Tạo đợt (kỳ loại `DOT_DONG_GOP`): tên chiến dịch (ví dụ "Ủng hộ ngày thương binh – liệt sỹ 27/07"), thời gian, mức tối thiểu (mặc định 0đ). 2. Khi một hộ đồng ý ủng hộ, kế toán chọn hộ và nhập số tiền. 3. Hệ thống tạo khoản phải thu bằng đúng số tiền đó. 4. Tiếp tục UC-02 từ bước 4. |
| Luồng thay thế | Theo slide Pr06 tr.16 (4a–9a): nhập tên khoản thu và số tiền tối thiểu khi tạo loại đóng góp. |
| Luồng lỗi | Số tiền < mức tối thiểu hoặc ≤ 0 → `400`; hộ đã có bản ghi ủng hộ trong đợt → `409` [Đề xuất: mỗi hộ ghi một lần trong một đợt]. |

### UC-12 / UC-13 — Tra cứu và thống kê (tóm tắt)

- **UC-12:** chọn hộ → danh sách khoản phải thu (kỳ, loại, thành tiền, trạng thái) và giao dịch (ngày, số tiền, mã tham chiếu, người xác nhận, trạng thái).
- **UC-13:** chọn kỳ/đợt (và loại thu) → tổng phải thu, tổng đã thu, còn lại, số hộ đã nộp/tổng số hộ, bảng chi tiết theo hộ. Số liệu chỉ tính từ giao dịch `DA_XAC_NHAN`.

---

## 6. Activity diagram

### 6.1 UC-01 Lập khoản phải thu (swimlane Kế toán / Hệ thống; theo slide Pr06 tr.20–22)

```mermaid
flowchart TB
  subgraph KT["Kế toán"]
    a1([Bắt đầu]) --> a2[Chọn chức năng Lập khoản phải thu]
    a4[Chọn kỳ + loại thu]
    a8[Xem trước danh sách & tổng]
    a8 --> a9{Đồng ý?}
    a9 -- Không --> a4
    a9 -- Có --> a10[Xác nhận lập]
    a13[Xem kết quả] --> a14([Kết thúc])
  end
  subgraph HT["Hệ thống"]
    a3[Hiển thị form] 
    a5{Loại thu là<br/>đóng góp?}
    a5 -- Có --> a5b[Chuyển sang UC-09]
    a5 -- Không --> a6{Có đơn giá<br/>hiệu lực?}
    a6 -- Không --> a6e[Báo lỗi RATE_NOT_FOUND]
    a6 -- Có --> a7[Lấy dữ liệu nguồn,<br/>tính tiền từng hộ,<br/>đánh dấu hộ thiếu dữ liệu]
    a11{Lần lập chính<br/>đã tồn tại?}
    a11 -- Có --> a11e[409 – không tạo trùng]
    a11 -- Không --> a12[Lưu lần lập + khoản phải thu<br/>kèm snapshot]
  end
  a2 --> a3 --> a4 --> a5
  a7 --> a8
  a6e --> a4
  a10 --> a11
  a12 --> a13
  a11e --> a13
```

### 6.2 UC-02 Ghi nhận thanh toán QR

```mermaid
flowchart TB
  subgraph KT["Kế toán"]
    b1([Bắt đầu]) --> b2[Tìm hộ]
    b4[Chọn khoản cần thu]
    b7[Kiểm tra tài khoản nhận]
    b7 --> b8{Nhận đúng<br/>số tiền?}
    b8 -- Không --> b9[Từ chối] --> b15([Kết thúc])
    b8 -- Có --> b10[Nhập mã tham chiếu,<br/>bấm Xác nhận]
    b14[Xem biên nhận] --> b15
  end
  subgraph HO["Người nộp"]
    b6[Quét QR, chuyển khoản]
  end
  subgraph HT["Hệ thống"]
    b3[Hiển thị khoản chưa nộp]
    b5[Tính tổng, hiển thị QR + số tiền]
    b11{Khoản còn CHUA_NOP<br/>và tổng khớp?}
    b11 -- Không --> b12[409 / 400 – yêu cầu tải lại]
    b11 -- Có --> b13[Ghi giao dịch DA_XAC_NHAN,<br/>đánh dấu khoản DA_NOP]
  end
  b2 --> b3 --> b4 --> b5 --> b6 --> b7
  b10 --> b11
  b13 --> b14
  b12 --> b2
```

---

## 7. Quy tắc nghiệp vụ

BR-01…BR-07 giữ nguyên theo quyết định PO ngày 03/12 (bản 0.1). BR-08 trở đi là phần bổ sung.

| ID | Quy tắc |
|---|---|
| BR-01 | Phí vệ sinh 6.000 VND/người/tháng, thu gộp một lần mỗi năm: **72.000 VND/người/năm**. Lần lập chính tính cho mọi nhân khẩu đang ở; người chuyển đến được đưa vào lần lập bổ sung **ngày 28** hằng tháng; người chuyển đi bị lập ngay. Không tính theo tỷ lệ (prorata). Mỗi người chỉ bị tính tối đa một lần cho mỗi năm tính phí, kể cả khi chuyển hộ/căn hộ. Khoản phí được ghi cho hộ mà người đó đang ở tại thời điểm lập. |
| BR-02 | Khoản đóng góp theo đợt không có định mức chung; số tiền theo từng hộ. |
| BR-03 | Giá demo PO xác nhận ngày 03/12 (không phải biểu phí chính thức; lưu ở dạng cấu hình, không hard-code): dịch vụ 10.000 VND/m²/tháng; quản lý 7.000 VND/m²/tháng; xe máy 70.000 VND/xe/tháng; ô tô 1.200.000 VND/xe/tháng. |
| BR-04 | Đơn giá được snapshot vào khoản phải thu; biểu giá mới chỉ áp dụng cho các lần lập sau. |
| BR-05 | Điện/nước = (chỉ số mới − chỉ số trước) × đơn giá cùng đơn vị (kWh hoặc m³). Đơn giá do nhóm cấu hình khi chạy demo. |
| BR-06 | Thanh toán chỉ qua một QR đã cấu hình; số tiền phải khớp chính xác; không có trả thiếu/thừa/một phần; kế toán xác nhận thủ công. |
| BR-07 | [Đề xuất] Sửa sai giao dịch đã xác nhận bằng thao tác hủy có lý do và lưu dấu vết, không xóa cứng (FR-19). |
| BR-08 | [Đề xuất] Phí theo tháng (dịch vụ, quản lý, gửi xe) lập theo **kỳ tháng**: thành tiền = căn cứ × đơn giá × 1 tháng. Căn cứ lấy tại ngày bắt đầu kỳ: diện tích hiện hành của căn hộ; số xe đang theo dõi của hộ theo từng loại. |
| BR-09 | [Đề xuất] Nhân khẩu `TAM_VANG` vẫn bị tính phí vệ sinh (vẫn thuộc hộ). Nhân khẩu `TAM_TRU` cũng bị tính. Cần PO xác nhận (Q4). |
| BR-10 | Tiền là số nguyên VND, không âm; mọi phép tính thực hiện ở server. Số lượng/chỉ số dùng kiểu decimal. Thành tiền của điện/nước được làm tròn **xuống** đến đồng [Đề xuất]. |
| BR-11 | Khoản phải thu có hai trạng thái `CHUA_NOP` → `DA_NOP`. Vì không thanh toán một phần, "đã nộp" của khoản luôn bằng thành tiền hoặc bằng 0. |
| BR-12 | Hộ đang có khoản `CHUA_NOP` hoặc lịch sử thanh toán thì không được xóa, chỉ cho phép kết thúc (`active_to`). |

---

## 8. Yêu cầu phi chức năng và ràng buộc

| ID | Yêu cầu | Cách kiểm chứng |
|---|---|---|
| NFR-01 Bảo mật | Phiên server-side + CSRF theo nền M1; mật khẩu được hash; kiểm tra quyền ở server theo §2.2. | Test 401/403/CSRF; response không có password/hash. |
| NFR-02 Toàn vẹn | Snapshot đơn giá/thành tiền; tiền là số nguyên VND; các tổng thống kê khớp với giao dịch; ràng buộc UNIQUE, partial unique và `EXCLUDE` của PostgreSQL chặn lập trùng, hộ/người trùng và đơn giá chồng hiệu lực; xác nhận thanh toán dùng khóa dòng hoặc optimistic lock. | Test đổi đơn giá sau khi lập; test gửi trùng; đối chiếu tổng. |
| NFR-03 Riêng tư | Chỉ dùng dữ liệu giả lập trong fixture/ảnh/báo cáo; CCCD là trường tùy chọn; không ghi dữ liệu cá nhân vào log. | Review seed data, log, ảnh chụp. |
| NFR-04 Dễ sử dụng | Form có nhãn, đơn vị, lỗi hiển thị ngay tại trường; mọi màn có 4 trạng thái tải/rỗng/lỗi/thành công; hỏi xác nhận trước thao tác tài chính; giao diện tiếng Việt, tiền hiển thị dạng `1.234.000 ₫`. | Review wireframe; test luồng UI. |
| NFR-05 Tương thích | API JSON tại `/api/v1`; login form-urlencoded theo M1; ngày dạng ISO 8601; chạy trên Chrome/Edge bản hiện hành, màn hình ≥ 1280 px. | Contract test; chạy thử trình duyệt. |
| NFR-06 Hiệu năng | Không đặt chỉ tiêu định lượng cho MVP; danh sách có phân trang (mặc định 20 dòng/trang); có index cho các cột lọc/join. | Review schema/API. |
| NFR-07 Ràng buộc công nghệ | CSDL: **PostgreSQL 15+**, xác nhận ngày 04/12/2026, cần extension `btree_gist`; migration bằng Flyway. Backend/frontend theo code M1: Spring Boot 4.2 (Java 17), React + TypeScript (Vite). Cấu hình CSDL trong code M1 sẽ được M1 chuyển sang PostgreSQL riêng. | README/CI. |

---

## 9. Tiêu chí chấp nhận

AC-01…AC-10 giữ nguyên theo bản 0.1; bổ sung từ AC-11. Mỗi AC sẽ có test case tương ứng ở báo cáo M2–M5.

| ID | Điều kiện đạt | FR | Test dự kiến |
|---|---|---|---|
| AC-01 | Người chưa đăng nhập không xem được màn hình/API nghiệp vụ; quyền được kiểm tra ở server. | FR-01, 02 | INT-03/04 (M1) |
| AC-02 | Tạo căn hộ có mã hợp lệ thành công; mã trùng bị từ chối với lỗi rõ ràng. | FR-03 | M2 API, UI-02 |
| AC-03 | Phí vệ sinh 72.000 VND/người cho cả năm; người mới đến vào lần lập ngày 28, người chuyển đi bị lập ngay, không prorata; một người không bị tính hai lần trong một năm tính phí. | FR-09, BR-01 | FEE-01 |
| AC-04 | Đổi đơn giá sau khi lập không làm thay đổi khoản cũ; kỳ mới chỉ dùng đơn giá có hiệu lực tại ngày áp dụng. | FR-07 | FEE-02 |
| AC-05 | Chỉ hiển thị một QR; giao dịch chỉ được xác nhận khi đúng số tiền; giao dịch bị từ chối không làm đổi số dư. | FR-10 | PAY-01, PAY-UI-01 |
| AC-06 | Báo cáo kỳ đúng tổng đã thu, số hộ đã nộp và chi tiết theo hộ/loại thu. | FR-12 | STAT-01/02 |
| AC-07 | Gửi lại yêu cầu lập kỳ không tạo khoản trùng; lỗi trả theo contract M1. | FR-20 | FEE-06 |
| AC-08 | QR được mô tả là kênh chuyển khoản có xác nhận thủ công; không tuyên bố đã tích hợp ngân hàng. | FR-10 | Review |
| AC-09 | Điện/nước = chênh lệch chỉ số × đơn giá cùng đơn vị; thiếu chỉ số hoặc đơn giá thì không lập. | FR-06, 09 | FEE-04 |
| AC-10 | Một người sở hữu được nhiều căn; sở hữu không tự động tạo quan hệ cư trú. | FR-03 | M2 API |
| AC-11 | Chỉ số mới < chỉ số trước bị từ chối với `400`; ghi lần thứ hai cho cùng căn/tiện ích/kỳ bị `409`. | FR-06 | UI-04/05 |
| AC-12 | Phí dịch vụ căn 75 m² trong một kỳ tháng = 750.000 VND; phí quản lý = 525.000 VND (theo giá demo BR-03). | FR-09, BR-08 | FEE-02 |
| AC-13 | Hộ có 2 xe máy và 1 ô tô: khoản gửi xe máy 140.000 VND + khoản gửi ô tô 1.200.000 VND = 1.340.000 VND/tháng. | FR-09 | FEE-03 |
| AC-14 | Ghi ủng hộ 200.000 VND cho một hộ tạo khoản 200.000 VND; xác nhận QR đúng số đó → thống kê đợt tăng 200.000 VND và tăng 1 hộ. | FR-17 | FEE-05, STAT-01 |
| AC-15 | Hủy giao dịch có lý do → khoản quay lại `CHUA_NOP`, thống kê giảm tương ứng, lịch sử vẫn hiển thị giao dịch đã hủy. | FR-19 | PAY-02 |
| AC-16 | `ACCOUNTANT` gọi API ghi dữ liệu nhân khẩu nhận `403`; `ADMIN` gọi API xác nhận thanh toán nhận `403`. | FR-02 | INT (M1) |
| AC-17 | Mọi danh sách UI có trạng thái rỗng và trạng thái lỗi API dễ hiểu (không lộ chi tiết kỹ thuật). | NFR-04 | UI-ERR-01 |

Ví dụ ở AC-12 và AC-13 dùng giá demo, không phải số liệu vận hành thật.

---

## 10. Câu hỏi cần PO/nhóm chốt trước khi chuyển T03 sang Done

| # | Câu hỏi | Đề xuất trong bản này | Ảnh hưởng |
|---|---|---|---|
| Q1 | Đóng góp tự nguyện không có số tiền định trước, trong khi BR-06 bắt buộc QR đúng số. Áp dụng thế nào? | Kế toán nhập số tiền ủng hộ → tạo khoản bằng đúng số đó → QR (FR-17). | M3, M5 |
| Q2 | Một lần chuyển QR có được trả nhiều khoản của cùng hộ không? | Có, tổng phải khớp (FR-18). | M3, M5 |
| Q3 | Mỗi căn hộ chỉ có một hộ đang hoạt động? | Có (FR-04). | M2, M4 |
| Q4 | Nhân khẩu tạm trú/tạm vắng có bị tính phí vệ sinh không? | Có, cả hai (BR-09). | M3 |
| Q5 | Ma trận quyền §2.2, đặc biệt kế toán có được sửa đơn giá và ghi chỉ số không? | Như bảng §2.2. | M1, M2, M3 |
| Q6 | ~~Chọn CSDL~~ **Đã chốt 04/12: PostgreSQL.** Còn cần xác nhận phần còn lại của stack (Spring Boot + React/TS như code M1). | Giữ nguyên. | Cả nhóm |
| Q7 | Đơn giá điện/nước dùng cho demo bao nhiêu? | Để nhóm cấu hình; không đưa con số vào tài liệu khi chưa chốt. | M3, test |
| Q8 | Có cần hủy giao dịch (UC-11) trong MVP không? | Should — làm nếu còn thời gian sau 06/12. | M3, M5 |

## 11. Lịch sử thay đổi

**0.3 (04/12):** CSDL chuyển sang PostgreSQL (NFR-02, NFR-07, Q6). Không đổi yêu cầu chức năng.

**0.2 so với 0.1 (03/12):**

- Bổ sung: từ điển thuật ngữ, ma trận quyền, sơ đồ quy trình/phân rã chức năng, use case tổng quan (14 UC), đặc tả UC-04 và UC-09, hai activity diagram, FR-15…21, BR-08…12, NFR-07, AC-11…17 và danh sách câu hỏi §10.
- Sửa: FR-04 thêm ràng buộc một hộ đang hoạt động trên một căn [Đề xuất]; FR-06/FR-07 ghi rõ cách lấy chỉ số trước và cấm khoảng hiệu lực chồng nhau; UC-02 tách luồng từ chối và luồng xung đột.
- Mô hình dữ liệu tương ứng đã được cập nhật trong [ERD-Blue-Moon.md](ERD-Blue-Moon.md), có giải thích từng thay đổi.

**Trạng thái:** Tài liệu đặc tả và thiết kế T03; module nghiệp vụ chưa triển khai và chưa AC nào được kiểm thử.
