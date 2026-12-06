# Kế hoạch 10 ngày – Web app Blue Moon

**Mục tiêu:** hoàn thành web app MVP và báo cáo trong 10 ngày, dự kiến từ **01/12/2026 đến 10/12/2026** (bao gồm cuối tuần).

## Tóm tắt đề tài và tác nhân

Đề tài xây dựng một web app quản lý căn hộ, cư dân và thu phí cho chung cư Blue Moon, nhằm thay việc theo dõi thủ công/bằng bảng tính. Hệ thống quản lý căn hộ, cư dân, xe và chỉ số điện/nước; tạo các khoản thu, tính số tiền phải nộp, ghi nhận thanh toán, theo dõi công nợ và thống kê. Báo cáo trình bày quy trình phân tích, thiết kế, xây dựng và kiểm thử theo hướng dẫn trong slide, kèm SRS, Use Case/Activity Diagram, thiết kế dữ liệu, ảnh sản phẩm và kết quả kiểm thử.

**Tác nhân trực tiếp dự kiến**

- **Trưởng Ban quản trị / quản trị viên:** quản lý tài khoản và quyền, dữ liệu căn hộ/cư dân, cấu hình khoản thu và xem báo cáo.
- **Kế toán:** tạo đợt thu, ghi nhận thanh toán, tra cứu công nợ và thống kê.
- **Cư dân/chủ căn hộ:** bên liên quan và người nộp phí; không phải tác nhân trực tiếp nếu bản đầu không có tài khoản/cổng cư dân.

<<<<<<< HEAD
**Lưu ý về phạm vi:** ngày 02/12/2026, nhóm chốt các mức dưới đây làm **đơn giá demo của dự án**, không khẳng định đây là biểu phí chính thức của chung cư. Công nghệ/stack vẫn cần nhóm xác nhận; không trình bày giả định là lựa chọn đã thống nhất.

## 1. Phạm vi MVP

Lấy slide làm quy trình và yêu cầu nền, đồng thời đưa các khoản thu bổ sung trong bản nháp Blue Moon vào web app:

- Quản lý căn hộ, cư dân/nhân khẩu và xe đăng ký; đăng nhập, phân quyền cơ bản cho Ban quản trị/kế toán.
- Tạo khoản thu định kỳ, đợt đóng góp và ghi nhận thanh toán theo căn hộ.
- **Đơn giá demo nhóm đã chốt (02/12/2026):** vệ sinh 6.000đ/người/tháng, thu gộp mỗi năm (72.000đ/người/năm); dịch vụ 10.000đ/m²/tháng; quản lý 7.000đ/m²/tháng; xe máy 70.000đ/xe/tháng; ô tô 1.200.000đ/xe/tháng.
- Điện/nước: không đặt một mức cố định trong kế hoạch; đơn giá phải cấu hình theo biểu giá áp dụng cho từng kỳ ghi chỉ số.
- Đóng góp tự nguyện; tra cứu đã nộp/còn thiếu, lịch sử thanh toán và thống kê tổng thu.

**Còn cần quyết định:** stack/công nghệ; có làm QR hiển thị hướng dẫn/mã tĩnh không (hoặc chờ đến cuối nếu còn thời gian); có tích hợp cổng thanh toán không. Không coi QR hay cổng thanh toán là đã tích hợp nếu nhóm chưa xác nhận và kiểm thử.
=======
**Quyết định PO T03 ngày 03/12/2026:** các quy tắc đã xác nhận được ghi tại [SRS §7](T03-SRS-Blue-Moon.md#7-quy-tắc-nghiệp-vụ); cấu hình cần thiết được tóm tắt tại [SRS §2.2](T03-SRS-Blue-Moon.md#22-ngoài-phạm-vi-mvp).

## 1. Phạm vi MVP

Lấy slide làm yêu cầu nền; MVP quản lý căn hộ/chủ sở hữu/hộ cư trú/cư dân/xe, chỉ số tiện ích, khoản thu, thanh toán và báo cáo. Một người có thể sở hữu nhiều căn hộ; quan hệ sở hữu độc lập với cư trú. Quy tắc tính phí, QR và hiệu năng theo [SRS §7](T03-SRS-Blue-Moon.md#7-quy-tắc-nghiệp-vụ). Cấu hình vận hành chưa có giá trị cụ thể được ghi tại [SRS §2.2](T03-SRS-Blue-Moon.md#22-ngoài-phạm-vi-mvp).
>>>>>>> origin/m1-app-auth-integration

## 2. Bảng đăng ký người nhận việc

Mỗi người nhận **một module code + một phần báo cáo/kiểm thử liên quan**. Điền tên và xác nhận tải công việc trong buổi họp đầu tiên.

<<<<<<< HEAD

| Mã                  | MSSV      | Tên người nhận      | Module code chính                                                                                                            | Phần báo cáo/kiểm thử                                                        | Hạn module |
| -------------------- | --------- | ----------------------- | ----------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------- | ----------- |
| M1 – Nhóm trưởng | 202416859 | Trương Đỗ Quốc Anh | Khung ứng dụng, đăng nhập/phân quyền; tích hợp và xử lý lỗi liên module                                         | Chốt API/tiêu chí nghiệm thu; quy trình; kiểm thử tích hợp               | 06/12       |
| M2                   | 202417085       | Lê Quốc Vững                     | Database + API căn hộ, cư dân, xe và chỉ số điện/nước                                                              | ERD; đặc tả quản lý cư dân/xe; test API dữ liệu                          | 05/12       |
| M3                   | 202417049 | Phạm Quỳnh Trang      | Engine tính phí, tạo công nợ và API ghi nhận thanh toán: theo người, diện tích, xe, điện/nước và đóng góp | Quy tắc/tình huống tính phí; use case/activity; test công thức và số dư | 05/12       |
| M4                   | 202416849       | Nguyễn Vũ Quỳnh Anh                     | UI căn hộ/cư dân/xe và nhập chỉ số điện/nước; nối API M2                                                         | Thiết kế giao diện và ảnh màn hình; test luồng quản lý                  | 06/12       |
| M5                   | 202416993 | Nguyễn Thị Minh Ngọc | UI khoản thu, thanh toán, công nợ và thống kê; nối API M3                                                             | Test case thanh toán/thống kê; kết quả test và ảnh demo                    | 06/12       |
=======
| Mã | Tên người nhận | Module code chính | Phần báo cáo/kiểm thử | Hạn module |
|---|---|---|---|---|
| M1 – Nhóm trưởng | --- | Khung ứng dụng, đăng nhập/phân quyền; tích hợp và xử lý lỗi liên module | Chốt API/tiêu chí nghiệm thu; quy trình; kiểm thử tích hợp | 06/12 |
| M2 | --- | Database + API căn hộ, chủ sở hữu, cư dân, xe và chỉ số điện/nước | ERD; đặc tả quản lý cư dân/xe; test API dữ liệu | 05/12 |
| M3 | --- | Engine tính phí, tạo công nợ và ghi nhận thanh toán chính xác qua QR: theo người, diện tích, xe, điện/nước và đóng góp | Quy tắc/tình huống tính phí; use case/activity; test công thức, chống trùng và số dư | 05/12 |
| M4 | --- | UI căn hộ/cư dân/xe và nhập chỉ số điện/nước; nối API M2 | Thiết kế giao diện và ảnh màn hình; test luồng quản lý | 06/12 |
| M5 | --- | UI khoản thu, thanh toán, công nợ và thống kê; nối API M3 | Test case thanh toán/thống kê; kết quả test và ảnh demo | 06/12 |
>>>>>>> origin/m1-app-auth-integration

**Nguyên tắc:** Mỗi module có một owner, tuy nhiên mọi người review chéo, M1 điều phối và tích hợp.

## 3. Taskboard
| ID  | Task                                                                                  | Owner                    | Trạng thái | Chờ task nào     | Hạn  |
| --- | ------------------------------------------------------------------------------------- | ------------------------ | ------------ | ------------------ | ----- |
| T01 | Chốt loại khoản thu, công thức và đơn giá demo | M1 + cả nhóm | In Progress — quy tắc tại SRS §7; cấu hình tại §2.2 | — | 01/12 |
| T02 | Khởi tạo app, auth/role và API contract ban đầu (Java 17, PostgreSQL) | M1 | Done | — | 02/12 |
| T03 | Chốt SRS, schema/ERD và wireframe                                                   | M1–M5                   | In Progress — bản nháp hoàn tất, chờ review nhóm | — | 02/12 |
| T04 | Database + API căn hộ/cư dân/xe/chỉ số điện nước                            | M2                       | Blocked      | T03                | 05/12 |
| T05 | Engine tính khoản thu, tạo công nợ và API ghi nhận thanh toán                 | M3                       | Blocked      | T03                | 05/12 |
| T06 | UI quản lý căn hộ/cư dân/xe và nhập chỉ số (ban đầu dùng dữ liệu mẫu) | M4                       | Blocked      | T03                | 06/12 |
| T07 | UI khoản thu, ghi nhận thanh toán và thống kê (ban đầu dùng dữ liệu mẫu)  | M5                       | Blocked      | T03                | 06/12 |
| T08 | Tích hợp luồng demo đầu-cuối                                                    | M1 + M2–M5              | Blocked      | T04, T05, T06, T07 | 06/12 |
| T09 | Kiểm thử hồi quy và sửa lỗi ưu tiên cao                                       | Cả nhóm; M5 tổng hợp | Blocked      | T08                | 08/12 |
| T10 | Hoàn thiện báo cáo bằng sơ đồ, ảnh và kết quả test                        | Cả nhóm; M1 biên tập | Blocked      | T03, T08, T09      | 09/12 |
| T11 | Demo, đóng gói source và nộp                                                     | M1 + cả nhóm           | Blocked      | T09, T10           | 10/12 |

## 4. Mốc 10 ngày

| Ngày | Mốc cần đạt | Bằng chứng/đầu ra |
|---|---|---|
| 01/12 | Sprint Planning: điền owner theo thống nhất của nhóm, chọn Sprint Goal, chốt MVP/stack và ưu tiên Product Backlog | Bảng phân công, user story ưu tiên và tiêu chí nghiệm thu |
| 02/12 | Chốt SRS tối thiểu, dữ liệu/API, Use Case/Activity và wireframe | Tài liệu yêu cầu, ERD, sơ đồ, API contract |
| 03/12 | Dựng khung app, database, đăng nhập; backend/frontend bắt đầu song song | App chạy được, dữ liệu mẫu, giao diện khung |
| 04/12 | Hoàn thành phần lớn API hộ/cư dân và khoản thu; UI dùng dữ liệu mẫu | Các endpoint và màn hình nháp |
| 05/12 | Khóa backend chính: CRUD cư dân, khoản thu, ghi nhận tiền | API chạy với dữ liệu mẫu; kiểm thử module |
| 06/12 | Nối UI với API, hoàn thành demo đầu-cuối | Tạo hộ/cư dân → tạo khoản thu → ghi nhận nộp → xem thống kê |
| 07/12 | Kiểm thử nghiệp vụ, sửa lỗi ưu tiên cao | Danh sách test và lỗi còn mở |
| 08/12 | Kiểm thử hồi quy, chụp ảnh, hoàn thành bản nháp báo cáo | Báo cáo có sơ đồ, ảnh và kết quả test |
| 09/12 | Đóng băng tính năng; review chéo code và báo cáo | Bản gần cuối, chỉ còn lỗi nghiêm trọng |
| 10/12 | Sprint Review demo Increment; Retrospective; kiểm tra README, đóng gói và nộp | Source, báo cáo, dữ liệu demo và ghi nhận cải tiến |
