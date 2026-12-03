# Kế hoạch 10 ngày – Web app Blue Moon

**Mục tiêu:** hoàn thành web app MVP và báo cáo trong 10 ngày, dự kiến từ **01/12/2026 đến 10/12/2026** (bao gồm cuối tuần).

## Tóm tắt đề tài và tác nhân

Đề tài xây dựng một web app quản lý căn hộ, cư dân và thu phí cho chung cư Blue Moon, nhằm thay việc theo dõi thủ công/bằng bảng tính. Hệ thống quản lý căn hộ, cư dân, xe và chỉ số điện/nước; tạo các khoản thu, tính số tiền phải nộp, ghi nhận thanh toán, theo dõi công nợ và thống kê. Báo cáo trình bày quy trình phân tích, thiết kế, xây dựng và kiểm thử theo hướng dẫn trong slide, kèm SRS, Use Case/Activity Diagram, thiết kế dữ liệu, ảnh sản phẩm và kết quả kiểm thử.

**Tác nhân trực tiếp dự kiến**

- **Trưởng Ban quản trị / quản trị viên:** quản lý tài khoản và quyền, dữ liệu căn hộ/cư dân, cấu hình khoản thu và xem báo cáo.
- **Kế toán:** tạo đợt thu, ghi nhận thanh toán, tra cứu công nợ và thống kê.
- **Cư dân/chủ căn hộ:** bên liên quan và người nộp phí; không phải tác nhân trực tiếp nếu bản đầu không có tài khoản/cổng cư dân.

**Lưu ý về phạm vi:** slide môn học nêu phí vệ sinh 6.000đ/người/tháng, thu một lần/năm. Các mức phí theo diện tích và phương tiện từng được ghi ở kế hoạch dưới dạng **giả định demo**, nhưng chưa có xác nhận PO/nhóm trong tài liệu đã kiểm tra và không phải biểu phí chính thức. Chỉ đưa vào cấu hình sau khi PO/nhóm xác nhận; không dùng như mức đã chốt. Công nghệ/stack vẫn cần nhóm xác nhận.

## 1. Phạm vi MVP

Lấy slide làm quy trình và yêu cầu nền, đồng thời đưa các khoản thu bổ sung trong bản nháp Blue Moon vào web app:

- Quản lý căn hộ, cư dân/nhân khẩu và xe đăng ký; đăng nhập, phân quyền cơ bản cho Ban quản trị/kế toán.
- Tạo khoản thu định kỳ, đợt đóng góp và ghi nhận thanh toán theo căn hộ.
- **Phí nền theo slide môn học:** vệ sinh 6.000đ/người/tháng, thu một lần mỗi năm (tương đương 72.000đ/người/năm nếu đủ 12 tháng). Ngày chốt nhân khẩu trong năm còn cần PO xác nhận.
- **Mức mở rộng chỉ là giả định chờ duyệt:** dịch vụ 10.000đ/m²/tháng; quản lý 7.000đ/m²/tháng; xe máy 70.000đ/xe/tháng; ô tô 1.200.000đ/xe/tháng. Không dùng các số này làm giá đã chốt hoặc biểu phí chính thức.
- Điện/nước: không đặt một mức cố định trong kế hoạch; đơn giá phải cấu hình theo biểu giá áp dụng cho từng kỳ ghi chỉ số.
- Đóng góp tự nguyện; tra cứu đã nộp/còn thiếu, lịch sử thanh toán và thống kê tổng thu.

**Còn cần quyết định:** stack/công nghệ; có làm QR hiển thị hướng dẫn/mã tĩnh không (hoặc chờ đến cuối nếu còn thời gian); có tích hợp cổng thanh toán không. Không coi QR hay cổng thanh toán là đã tích hợp nếu nhóm chưa xác nhận và kiểm thử.

## 2. Bảng đăng ký người nhận việc

Mỗi người nhận **một module code + một phần báo cáo/kiểm thử liên quan**. Điền tên và xác nhận tải công việc trong buổi họp đầu tiên.


| Mã                  | MSSV      | Tên người nhận      | Module code chính                                                                                                            | Phần báo cáo/kiểm thử                                                        | Hạn module |
| -------------------- | --------- | ----------------------- | ----------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------- | ----------- |
| M1 – Nhóm trưởng | 202416859 | Trương Đỗ Quốc Anh | Khung ứng dụng, đăng nhập/phân quyền; tích hợp và xử lý lỗi liên module                                         | Chốt API/tiêu chí nghiệm thu; quy trình; kiểm thử tích hợp               | 06/12       |
| M2                   | 202417085       | Lê Quốc Vững                     | Database + API căn hộ, cư dân, xe và chỉ số điện/nước                                                              | ERD; đặc tả quản lý cư dân/xe; test API dữ liệu                          | 05/12       |
| M3                   | 202417049 | Phạm Quỳnh Trang      | Engine tính phí, tạo công nợ và API ghi nhận thanh toán: theo người, diện tích, xe, điện/nước và đóng góp | Quy tắc/tình huống tính phí; use case/activity; test công thức và số dư | 05/12       |
| M4                   | 202416849       | Nguyễn Vũ Quỳnh Anh                     | UI căn hộ/cư dân/xe và nhập chỉ số điện/nước; nối API M2                                                         | Thiết kế giao diện và ảnh màn hình; test luồng quản lý                  | 06/12       |
| M5                   | 202416993 | Nguyễn Thị Minh Ngọc | UI khoản thu, thanh toán, công nợ và thống kê; nối API M3                                                             | Test case thanh toán/thống kê; kết quả test và ảnh demo                    | 06/12       |

**Nguyên tắc:** Mỗi module có một owner, tuy nhiên mọi người review chéo, M1 điều phối và tích hợp.

### Cập nhật báo cáo cá nhân

Mỗi thành viên mở và chỉ chỉnh sửa file báo cáo mang mã thành viên của mình trong thư mục `reports/`. Giữ tên thành viên trống cho đến khi nhóm phân công; cập nhật tiến độ theo ngày, chỉ ghi kết quả đã làm và bằng chứng thực tế. Với nội dung chưa thực hiện, để trạng thái chưa làm/chưa xác nhận; không điền kết quả, ảnh, đơn giá hay quyết định công nghệ giả định. Dùng liên kết dưới đây để mở đúng file:

- [Báo cáo M1 – Khung ứng dụng, xác thực và tích hợp](../reports/M1-khung-ung-dung-tich-hop.md)
- [Báo cáo M2 – Cơ sở dữ liệu và API quản lý dữ liệu](../reports/M2-du-lieu-va-api.md)
- [Báo cáo M3 – Tính phí, công nợ và thanh toán](../reports/M3-tinh-phi-cong-no-thanh-toan.md)
- [Báo cáo M4 – Giao diện quản lý căn hộ, cư dân, xe và chỉ số](../reports/M4-giao-dien-quan-ly.md)
- [Báo cáo M5 – Giao diện khoản thu, thanh toán và thống kê](../reports/M5-giao-dien-thu-phi-thong-ke.md)

## 3. Taskboard

Scrum không quy định tên cột taskboard. Nhóm thống nhất dùng một bộ trạng thái xuyên suốt:

- **To Do:** chưa bắt đầu và không bị chặn; có thể làm ngay. Ví dụ: T03.
- **In Progress:** đã bắt đầu, đang được thực hiện.
- **Blocked:** chưa thể tiếp tục; phải ghi mã việc/quyết định đang chờ và người giúp gỡ vướng. Ví dụ: T04 chờ T03 chốt schema/API.
- **Done:** đạt Definition of Done, đã tích hợp, kiểm thử và review. Ví dụ: T02.

`Ready` tương đương `To Do` trong bảng này. Không dùng `Doing` song song với `In Progress`. `Review` không phải trạng thái bắt buộc của Scrum; nhóm có thể dùng thêm cột đó nếu muốn, nhưng bản này coi review là bước trước khi chuyển sang `Done`. **Sprint Review** là sự kiện Scrum, khác với cột `Review`.


| ID  | Task                                                                                  | Owner                    | Trạng thái | Chờ task nào     | Hạn  |
| --- | ------------------------------------------------------------------------------------- | ------------------------ | ------------ | ------------------ | ----- |
| T01 | Chốt loại khoản thu, công thức và đơn giá demo | M1 + cả nhóm | In Progress — xác minh yêu cầu nền; chờ duyệt đơn giá mở rộng | — | 01/12 |
| T02 | Khởi tạo app, auth/role và API contract ban đầu                                  | M1                       | Done         | —                 | 02/12 |
| T03 | Chốt SRS, schema/ERD và wireframe                                                   | M1–M5                   | In Progress — đã có bản nháp; chờ review/quyết định | — | 02/12 |
| T04 | Database + API căn hộ/cư dân/xe/chỉ số điện nước                            | M2                       | Blocked      | T03                | 05/12 |
| T05 | Engine tính khoản thu, tạo công nợ và API ghi nhận thanh toán                 | M3                       | Blocked      | T03                | 05/12 |
| T06 | UI quản lý căn hộ/cư dân/xe và nhập chỉ số (ban đầu dùng dữ liệu mẫu) | M4                       | Blocked      | T03                | 06/12 |
| T07 | UI khoản thu, ghi nhận thanh toán và thống kê (ban đầu dùng dữ liệu mẫu)  | M5                       | Blocked      | T03                | 06/12 |
| T08 | Tích hợp luồng demo đầu-cuối                                                    | M1 + M2–M5              | Blocked      | T04, T05, T06, T07 | 06/12 |
| T09 | Kiểm thử hồi quy và sửa lỗi ưu tiên cao                                       | Cả nhóm; M5 tổng hợp | Blocked      | T08                | 08/12 |
| T10 | Hoàn thiện báo cáo bằng sơ đồ, ảnh và kết quả test                        | Cả nhóm; M1 biên tập | Blocked      | T03, T08, T09      | 09/12 |
| T11 | Demo, đóng gói source và nộp                                                     | M1 + cả nhóm           | Blocked      | T09, T10           | 10/12 |

```mermaid
flowchart LR
  T01["T01 Chốt rule"] --> T03["T03 SRS + schema + wireframe"]
  T02["T02 Khung app/auth"] --> T06["T06 UI quản lý"]
  T02 --> T07["T07 UI khoản thu"]
  T03 --> T04["T04 API cư dân/xe/điện nước"]
  T03 --> T05["T05 Engine tính phí"]
  T04 --> T08["T08 Tích hợp demo"]
  T05 --> T08
  T06 --> T08
  T07 --> T08
  T08 --> T09["T09 Kiểm thử"]
  T03 --> T10["T10 Hoàn thiện báo cáo"]
  T08 --> T10
  T09 --> T10
  T09 --> T11["T11 Nộp"]
  T10 --> T11
```

**Quy tắc chuyển trạng thái:** `Blocked` → `To Do` khi tất cả việc đang chờ đã `Done`; `To Do` → `In Progress` khi nhóm bắt đầu; chỉ chuyển sang `Done` khi thỏa Definition of Done.

### Nhật ký T03 — 03/12/2026

- Đã tạo [SRS](T03-SRS-Blue-Moon.md), [ERD khái niệm](ERD-Blue-Moon.md) và [wireframe low-fidelity](Wireframe-MVP-Blue-Moon.md); liên kết được thêm vào README.
- Đối chiếu được slide môn học: PDF p.6–7 nêu nghiệp vụ hộ/người, phí vệ sinh và đóng góp; PDF p.15–18 nêu cấu trúc SRS; slide Phần 2 PDF p.8–10, 15–18, 20 trình bày tác nhân/use case/luồng. Bốn báo cáo Blue Moon mẫu được xem đúng các trang trích dẫn tại SRS §9; chỉ dùng để rút kinh nghiệm, không lấy giá hoặc test của nhóm khác.
- SRS/ERD/wireframe là bản nháp thiết kế, chưa có module nghiệp vụ triển khai hoặc test thực tế. T01 vẫn `In Progress`: phí vệ sinh nền được xác minh từ slide, còn các mức mở rộng trong kế hoạch chưa được PO/nhóm xác nhận. Ngày chốt nhân khẩu, biểu giá điện/nước, thanh toán một phần/thừa, vòng đời hộ và ngưỡng hiệu năng cũng còn chờ quyết định.

## 4. Cách nhóm áp dụng Agile/Scrum

### Vai trò

- **Product Owner (PO):** sắp xếp Product Backlog theo giá trị và làm rõ tiêu chí.
- **Scrum Master (SM):** một thành viên giúp nhóm hiểu và thực hành Scrum, hỗ trợ gỡ blocker.
- **Developers:** thành viên tạo ra sản phẩm code, thiết kế, kiểm thử và tài liệu cần để có một Increment dùng được. Nhóm tự thống nhất ai nhận module nào; người làm PO/SM vẫn có thể đóng góp code phù hợp năng lực.

### Sản phẩm và mục tiêu

- **Product Goal:** hoàn thành web app Blue Moon có thể demo các luồng quản lý cư dân và thu phí.
- **Product Backlog:** danh sách yêu cầu/user story được sắp thứ tự ưu tiên; đây là danh sách sống, có thể được làm rõ và sắp lại trong quá trình làm.
- **Sprint Goal:** trong 10 ngày tạo được bản web app chạy được, minh họa quản lý căn hộ/cư dân, tính các khoản thu trong phạm vi, ghi nhận thanh toán và xem công nợ/thống kê.
- **Sprint Backlog:** các hạng mục được nhóm chọn cho Sprint Goal cùng kế hoạch và task thực hiện. Developers tự lập, cập nhật kế hoạch; không cần khóa mọi chi tiết task từ đầu.
- **Definition of Done:** code tích hợp chạy được; tiêu chí nghiệm thu chính đạt; có kiểm thử; được review; báo cáo/sơ đồ khớp với sản phẩm demo.

“Khóa phạm vi” ở đây nghĩa là thống nhất **mục tiêu và MVP của Sprint**, không phải đóng băng toàn bộ Product Backlog. Trong Sprint, Sprint Goal giữ ổn định; nếu phát hiện thêm việc, nhóm trao đổi với PO để điều chỉnh phạm vi mà không làm hỏng Sprint Goal.

### Sự kiện trong Sprint

1. **Sprint Planning – 01/12:** xác định vì sao Sprint có giá trị, chọn Sprint Goal, chọn user story ưu tiên và lập kế hoạch đủ để bắt đầu.
2. **Daily Scrum – mỗi ngày làm việc, tối đa 15 phút:** Developers xem tiến độ hướng tới Sprint Goal và điều chỉnh kế hoạch trong Sprint Backlog.
3. **Sprint Review – 10/12:** demo Increment cho nhóm/bên liên quan, xem kết quả so với mục tiêu và quyết định backlog cần điều chỉnh gì.
4. **Sprint Retrospective – sau Sprint Review:** nhìn lại cách phối hợp/chất lượng và chọn một hoặc hai cải tiến cụ thể.

Backlog refinement diễn ra liên tục khi nhóm làm rõ yêu cầu; Scrum Guide không quy định đây là sự kiện bắt buộc riêng. Tham khảo: [The Scrum Guide 2020](https://scrumguides.org/scrum-guide.html).

**Mẫu dùng chung:** ghi người tham dự, nội dung phối hợp cần thiết, task ID, blocker/phụ thuộc và hành động có owner/hạn trong [nhật ký Daily Scrum 15 phút](Daily-Scrum.md). Đây là ghi chú ngắn để Developers tự điều chỉnh kế hoạch, không phải báo cáo lần lượt cho SM/trưởng nhóm; báo cáo chi tiết vẫn nằm trong từng file M1–M5.

## 5. Mốc 10 ngày


| Ngày | Mốc cần đạt                                                                                                              | Bằng chứng/đầu ra                                                    |
| ----- | ---------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------ |
| 01/12 | Sprint Planning: điền owner theo thống nhất của nhóm, chọn Sprint Goal, chốt MVP/stack và ưu tiên Product Backlog | Bảng phân công, user story ưu tiên và tiêu chí nghiệm thu       |
| 02/12 | Chốt SRS tối thiểu, dữ liệu/API, Use Case/Activity và wireframe                                                        | Tài liệu yêu cầu, ERD, sơ đồ, API contract                        |
| 03/12 | Dựng khung app, database, đăng nhập; backend/frontend bắt đầu song song                                               | App chạy được, dữ liệu mẫu, giao diện khung                      |
| 04/12 | Hoàn thành phần lớn API hộ/cư dân và khoản thu; UI dùng dữ liệu mẫu                                             | Các endpoint và màn hình nháp                                       |
| 05/12 | Khóa backend chính: CRUD cư dân, khoản thu, ghi nhận tiền                                                             | API chạy với dữ liệu mẫu; kiểm thử module                         |
| 06/12 | Nối UI với API, hoàn thành demo đầu-cuối                                                                              | Tạo hộ/cư dân → tạo khoản thu → ghi nhận nộp → xem thống kê |
| 07/12 | Kiểm thử nghiệp vụ, sửa lỗi ưu tiên cao                                                                              | Danh sách test và lỗi còn mở                                        |
| 08/12 | Kiểm thử hồi quy, chụp ảnh, hoàn thành bản nháp báo cáo                                                           | Báo cáo có sơ đồ, ảnh và kết quả test                          |
| 09/12 | Đóng băng tính năng; review chéo code và báo cáo                                                                    | Bản gần cuối, chỉ còn lỗi nghiêm trọng                           |
| 10/12 | Sprint Review demo Increment; Retrospective; kiểm tra README, đóng gói và nộp                                          | Source, báo cáo, dữ liệu demo và ghi nhận cải tiến               |

## 6. Khung báo cáo chung

1. **Giới thiệu đề tài:** vấn đề, mục tiêu, phạm vi, bên liên quan.
2. **Quy trình phát triển:** các bước phân tích → thiết kế → xây dựng → kiểm thử → bảo trì; cách nhóm theo dõi công việc trong 10 ngày.
3. **Đặc tả yêu cầu (SRS):** tác nhân, chức năng, yêu cầu phi chức năng, quy tắc nghiệp vụ và tiêu chí chấp nhận.
4. **Phân tích/thiết kế:** Use Case tổng quan, đặc tả use case chính, Activity Diagram, ERD, kiến trúc và giao diện.
5. **Hiện thực:** công nghệ, cấu trúc source, các màn hình và luồng chạy được.
6. **Kiểm thử:** test case, kết quả, lỗi đã sửa và giới hạn còn lại.
7. **Kết luận:** kết quả, phần chưa làm, hướng phát triển; tài liệu tham khảo/phụ lục.

Nếu đề chính thức yêu cầu phần **AI trong vòng đời phần mềm/Scrum**, giữ phần đó trong báo cáo hiện có nhưng cập nhật số liệu và roadmap cho khớp tiến độ 10 ngày.

## 7. Quy ước làm việc

- Dùng một taskboard thống nhất: **To Do / In Progress / Blocked / Done**; task bị chặn luôn ghi rõ đang chờ ID nào và ai gỡ vướng.
- Daily Scrum tối đa 15 phút mỗi ngày làm việc để Developers kiểm tra Sprint Goal và điều chỉnh kế hoạch.
- Thống nhất schema/API trước khi làm sâu; Developers tự phối hợp, review chéo và tích hợp liên tục.
- Một task chỉ chuyển sang Done khi đáp ứng Definition of Done; một story chưa đạt DoD không được tính là Increment hoàn thành.
