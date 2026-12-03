# SRS — Hệ thống quản lý chung cư Blue Moon

**Phiên bản:** Bản nháp T03, 03/12/2026

**Trạng thái:** Đủ cấu trúc để nhóm review; các quyết định ghi ở §10 chưa được coi là đã chốt.
**Tài liệu liên quan:** [ERD và mô hình dữ liệu](ERD-Blue-Moon.md) · [Wireframe MVP](Wireframe-MVP-Blue-Moon.md) · [Kế hoạch 10 ngày](Ke-hoach-10-ngay-Blue-Moon.md)

## 1. Mục đích và quy ước

Tài liệu mô tả yêu cầu có thể kiểm chứng cho MVP quản lý căn hộ, hộ/cư dân và khoản thu Blue Moon. Mã `FR-*`, `NFR-*`, `UC-*` và `AC-*` là định danh để nối yêu cầu với thiết kế, triển khai và kiểm thử. Những nội dung ghi **Chờ xác nhận** là quyết định mở, không phải quy tắc đã được PO/nhóm phê duyệt.

## 2. Bối cảnh, phạm vi và nguồn

Hệ thống thay thế việc lưu rời rạc thông tin hộ/cư dân và theo dõi tiền thu bằng sổ hoặc bảng tính. Phạm vi vận hành dự kiến là một khu chung cư Blue Moon; người dùng nội bộ quản lý dữ liệu căn hộ, lập khoản phải thu, ghi nhận tiền đã nhận và tra cứu tổng thu/số dư.

Tài liệu môn học mô tả **hệ thống quản lý hộ khẩu/nhân khẩu và thu phí ở tổ dân phố**, không phải đặc tả sẵn của chung cư. SRS này giữ nghiệp vụ nền có thể áp dụng (quản lý hộ/người, thu bắt buộc và đóng góp, thống kê/tra cứu), rồi biểu diễn đối tượng bằng căn hộ/hộ cư trú. Các phí diện tích, phương tiện và tiện ích là phần mở rộng theo kế hoạch dự án, cần được PO/nhóm xác nhận trước khi tính tiền.

### 2.1 Trong phạm vi MVP

- Đăng nhập và đăng xuất tài khoản nội bộ; quyền `ADMIN` và `ACCOUNTANT` theo nền M1.
- Quản lý căn hộ, hộ cư trú, cư dân và phương tiện đăng ký.
- Ghi chỉ số điện/nước theo căn hộ và kỳ.
- Khai báo loại khoản thu, đơn giá có hiệu lực theo thời gian; lập kỳ thu và tạo khoản phải thu cho hộ.
- Ghi nhận khoản tiền thực thu, tra cứu công nợ/lịch sử, xem tổng hợp theo kỳ và loại thu.
- Lưu dữ liệu demo giả lập; kiểm tra hợp lệ phía máy chủ và hiển thị lỗi nhất quán.

### 2.2 Ngoài phạm vi MVP

- Tài khoản/cổng tự phục vụ cư dân, thông báo SMS/email, ứng dụng di động.
- Tích hợp ngân hàng, cổng thanh toán, QR thanh toán hoặc tự động đối soát.
- Tự động tính thuế, hóa đơn điện tử, kế toán tổng hợp, phân hệ bảo trì/tài sản.
- Biểu giá điện/nước bậc thang, thu hồi công nợ tự động và các chính sách pháp lý/chung cư chưa được cung cấp.

## 3. Tác nhân và quyền

| Tác nhân | Mục tiêu | Quyền dự kiến |
|---|---|---|
| Quản trị viên/Ban quản trị (`ADMIN`) | Quản lý tài khoản và dữ liệu vận hành, cấu hình các loại thu, xem tổng hợp | API đã xác thực; quản lý tài khoản theo contract M1; thao tác nghiệp vụ theo quyền endpoint |
| Kế toán (`ACCOUNTANT`) | Lập kỳ thu, ghi nhận tiền, tra cứu số dư và thống kê | API nghiệp vụ đã xác thực; không truy cập API quản trị tài khoản |
| Cư dân/chủ hộ | Là người được quản lý và người nộp khoản thu | Bên liên quan; không có tài khoản trong MVP |

M1 xác nhận enum vai trò `ADMIN`/`ACCOUNTANT` và luồng phiên đăng nhập; phân quyền cụ thể cho từng API nghiệp vụ cần được các owner thống nhất. Không coi việc ẩn nút trên giao diện là kiểm soát quyền.

## 4. Quy trình nghiệp vụ mục tiêu

1. Quản trị viên/kế toán đăng nhập.
2. Nhân viên cập nhật căn hộ, hộ cư trú, cư dân, phương tiện và chỉ số đo trong kỳ.
3. Kế toán cấu hình/chọn loại thu và kỳ; hệ thống lấy dữ liệu nguồn thích hợp, tính số phải thu và lưu số lượng, đơn giá, số tiền tại thời điểm lập.
4. Kế toán ghi nhận giao dịch tiền đã nhận, liên kết giao dịch với một hay nhiều khoản phải thu theo chính sách được duyệt.
5. Hệ thống cập nhật số đã phân bổ/số dư, tra cứu lịch sử và tổng hợp số hộ đã nộp/tổng tiền theo kỳ hoặc khoản thu.

## 5. Yêu cầu chức năng

| ID | Yêu cầu | Ưu tiên |
|---|---|---|
| FR-01 | Người dùng nội bộ đăng nhập/đăng xuất; giao diện truy vấn phiên hiện tại qua contract xác thực M1. | Must |
| FR-02 | Hệ thống từ chối truy cập chưa xác thực và kiểm tra quyền theo vai trò ở server; `ACCOUNTANT` không được gọi API quản trị tài khoản. | Must |
| FR-03 | `ADMIN` quản lý hồ sơ căn hộ gồm mã, tầng, diện tích sử dụng và trạng thái; mã căn hộ không trùng. | Must |
| FR-04 | Người dùng được phép quản lý hộ cư trú, thông tin cư dân và thời gian cư trú; hỗ trợ tra cứu theo căn hộ/hộ. | Must |
| FR-05 | Người dùng được phép đăng ký, cập nhật và ngừng theo dõi phương tiện của hộ; biển số/loại xe phải hợp lệ và không đăng ký trùng theo chính sách nhóm. | Must nếu thu phí xe được duyệt |
| FR-06 | Kế toán/người được phân quyền ghi nhận chỉ số điện/nước cho căn hộ, loại tiện ích và kỳ; chỉ số hiện tại không nhỏ hơn chỉ số trước. | Must nếu thu tiện ích trong demo |
| FR-07 | `ADMIN`/người được phân quyền khai báo loại thu và đơn giá theo đơn vị cùng khoảng hiệu lực; thay đổi đơn giá không được làm đổi khoản phải thu đã lập. | Must |
| FR-08 | Kế toán tạo kỳ thu với tên, loại thu, ngày bắt đầu/kết thúc và trạng thái; hệ thống từ chối kỳ không hợp lệ hoặc tạo trùng theo khóa nghiệp vụ đã thống nhất. | Must |
| FR-09 | Kế toán lập khoản phải thu cho hộ; hệ thống xác định dữ liệu đầu vào theo phương pháp tính, lưu lượng tính/đơn giá áp dụng/số tiền và báo lỗi khi thiếu dữ liệu. | Must |
| FR-10 | Kế toán ghi nhận khoản tiền đã nhận với số tiền, thời điểm, người ghi nhận và phương thức; lưu phân bổ tới khoản phải thu mà không vượt quy tắc phân bổ đã duyệt. | Must |
| FR-11 | Người dùng được quyền xem khoản phải thu, số đã phân bổ, số còn lại và lịch sử thanh toán theo hộ/kỳ/loại thu. | Must |
| FR-12 | Kế toán xem tổng tiền đã thu, số hộ đã nộp và chi tiết khoản đã nộp theo kỳ/đợt thu. | Must |
| FR-13 | Các thao tác ghi dữ liệu kiểm tra đầu vào ở server, trả lỗi theo `application/problem+json` và mã lỗi contract M1; không trả thông tin nội bộ nhạy cảm. | Must |
| FR-14 | Khoản đóng góp được tạo theo từng đợt; hệ thống không tự áp một đơn giá bắt buộc chung cho mọi hộ nếu chưa có chính sách được duyệt. | Must |

## 6. Yêu cầu phi chức năng

| ID | Yêu cầu | Cách kiểm chứng / ghi chú |
|---|---|---|
| NFR-01 — Bảo mật | Dùng phiên server-side và CSRF theo nền M1; mật khẩu không lưu plaintext; mọi API nghiệp vụ kiểm tra quyền ở server. | Kiểm thử 401/403, CSRF và kiểm tra response không có password/hash. |
| NFR-02 — Toàn vẹn | Khoản đã lập giữ nguyên số lượng, đơn giá và số tiền snapshot; tiền lưu số nguyên VND; các tổng phải nhất quán với giao dịch/phân bổ. | Kiểm thử thay đổi đơn giá sau khi lập và đối chiếu tổng. |
| NFR-03 — Riêng tư | Chỉ thu thập trường cá nhân cần cho nghiệp vụ; không đưa thông tin cư dân thật vào fixture, ảnh, log hoặc báo cáo công khai. | Review schema, test data và log. |
| NFR-04 — Tính dễ sử dụng | Biểu mẫu có nhãn, đơn vị, xác nhận thao tác tạo kỳ/ghi tiền; hiển thị trạng thái tải, rỗng, lỗi và thành công. | Review wireframe và kiểm thử luồng người dùng. |
| NFR-05 — Khả năng tương thích | API nghiệp vụ dùng JSON tại `/api/v1`; đăng nhập theo contract M1 dùng form-urlencoded, session/CSRF và lỗi Problem Details; ngày dùng ISO 8601, tiền VND số nguyên. | Contract test giữa client/API. |
| NFR-06 — Hiệu năng | Mục tiêu thời gian phản hồi và quy mô dữ liệu chưa được nhóm chốt; không công bố cam kết hiệu năng trước khi có ngưỡng và phép đo. | **Chờ xác nhận** ngưỡng, môi trường và dữ liệu tải. |

## 7. Quy tắc nghiệp vụ

| ID | Quy tắc |
|---|---|
| BR-01 | Slide Project môn học ghi khoản vệ sinh bắt buộc ở mức 6.000 VND/người/tháng và thu một lần mỗi năm. Mức tính năm tương đương 12 × mức tháng × số nhân khẩu; nhóm cần chốt ngày chụp số nhân khẩu làm căn cứ cho kỳ. |
| BR-02 | Khoản đóng góp theo đợt không có định mức cố định chung; số phải thu theo hộ cần nhập hoặc cấu hình theo quyết định riêng của đợt. |
| BR-03 | Khoản phí theo diện tích, phương tiện, điện/nước là mở rộng MVP. Không mã hóa mức demo trong chương trình; chỉ dùng biểu giá có trạng thái được PO/nhóm xác nhận và thời hạn hiệu lực phù hợp. |
| BR-04 | Đơn giá được snapshot vào khoản phải thu; thay đổi biểu giá chỉ ảnh hưởng kỳ/chứng từ tạo sau đó, trừ khi có thao tác điều chỉnh được phê duyệt và lưu dấu vết. |
| BR-05 | Điện/nước tính theo chênh lệch chỉ số không âm nhân đơn giá phù hợp kỳ; cách xử lý biểu giá nhiều bậc/đổi công-tơ chờ xác nhận. |
| BR-06 | Số dư là số phải thu trừ số đã phân bổ; trạng thái “đã nộp/một phần/còn thiếu” được xác định từ dữ liệu phân bổ, không nhập tay độc lập. Chính sách cho phép trả một phần, tiền thừa và thứ tự phân bổ cần nhóm duyệt. |
| BR-07 | Phân biệt “kỳ thu” với “giao dịch thanh toán”; nhiều khoản phải thu có thể thuộc một kỳ và một khoản thanh toán có thể được phân bổ theo chính sách đã chốt. |
| BR-08 | Không xóa cứng giao dịch tài chính đã ghi nhận; nếu cần sửa/hủy phải có quy trình điều chỉnh, quyền và dấu vết. Quy trình cụ thể cần chốt trước khi triển khai thanh toán thực. |

## 8. Use case và tiêu chí chấp nhận

### UC-01 — Lập khoản phải thu cho kỳ

- **Tác nhân chính:** Kế toán.
- **Tiền điều kiện:** Đã đăng nhập và có quyền; kỳ thu tồn tại; loại thu, biểu giá và dữ liệu nguồn đã được duyệt.
- **Luồng chính:** Chọn kỳ/loại thu → hệ thống hiển thị căn hộ/hộ đủ điều kiện và dữ liệu tính → kế toán xem trước tổng → xác nhận lập → hệ thống lưu từng khoản với quantity/rate/amount snapshot → hiển thị kết quả và tổng.
- **Luồng thay thế/lỗi:** Thiếu biểu giá hoặc chỉ số/hồ sơ → không tạo khoản cho đối tượng lỗi, nêu rõ lý do; kỳ đã lập → từ chối tạo trùng hoặc yêu cầu quy trình điều chỉnh; quyền thiếu → 403.
- **Hậu điều kiện:** Có thể truy vấn danh sách khoản phải thu và giá trị snapshot; thao tác lặp không nhân đôi khoản thu.

### UC-02 — Ghi nhận tiền đã nhận

- **Tác nhân chính:** Kế toán.
- **Tiền điều kiện:** Đã đăng nhập; hộ và khoản phải thu tồn tại; người dùng có quyền ghi nhận.
- **Luồng chính:** Tra cứu hộ/khoản phải thu → nhập số tiền/thời điểm/phương thức → chọn phân bổ → xác nhận → hệ thống lưu giao dịch và allocation trong một lần nguyên tử → cập nhật số đã nộp/số dư → hiển thị biên nhận nội bộ.
- **Luồng thay thế/lỗi:** Số tiền không hợp lệ hoặc phân bổ vượt giới hạn/chính sách → từ chối toàn bộ và giữ nguyên số dư; xung đột đồng thời → trả lỗi có thể nhận biết, yêu cầu tải lại.
- **Hậu điều kiện:** Lịch sử giao dịch và số dư có thể đối chiếu. Không có tích hợp ngân hàng/cổng thanh toán trong MVP.

### UC-03 — Quản lý căn hộ và cư dân

- **Tác nhân chính:** Quản trị viên hoặc người được phân quyền.
- **Tiền điều kiện:** Đã đăng nhập và có quyền nghiệp vụ.
- **Luồng chính:** Tìm căn hộ → xem/sửa thông tin căn hộ → thêm/sửa/ngừng liên kết cư dân với hộ và ngày hiệu lực → lưu → hệ thống xác thực mã căn hộ và quan hệ cư trú.
- **Luồng thay thế/lỗi:** Mã trùng hoặc ngày hiệu lực sai → hiển thị lỗi theo trường; bản ghi có liên quan đến khoản đã lập → không xóa cứng dữ liệu làm mất lịch sử.
- **Hậu điều kiện:** Dữ liệu hiện hành dùng cho kỳ mới; khoản cũ vẫn giữ snapshot.

### Tiêu chí nghiệm thu tổng hợp

| ID | Điều kiện đạt |
|---|---|
| AC-01 | Người chưa đăng nhập không xem được màn hình/API nghiệp vụ; quyền được kiểm tra tại server. |
| AC-02 | Tạo căn hộ có mã hợp lệ thành công; mã trùng bị từ chối với lỗi rõ ràng. |
| AC-03 | Tạo khoản vệ sinh năm cho hộ dùng đúng số nhân khẩu tại thời điểm căn cứ × mức tháng × 12; đầu vào và tổng khớp. |
| AC-04 | Thay đổi đơn giá sau khi lập không thay đổi khoản cũ; kỳ mới chỉ dùng rate hợp lệ cho ngày áp dụng. |
| AC-05 | Ghi nhận giao dịch hợp lệ cập nhật allocations và số dư nhất quán; giao dịch sai không làm thay đổi dữ liệu. |
| AC-06 | Báo cáo theo kỳ thể hiện đúng tổng đã nhận, số hộ có thanh toán và chi tiết theo hộ/loại thu. |
| AC-07 | Không tạo khoản trùng khi gửi lại yêu cầu lập kỳ; API trả lỗi theo contract M1. |
| AC-08 | Không có màn hình/luồng QR, ngân hàng hay portal cư dân được mô tả như tính năng đã triển khai. |

## 9. Truy vết yêu cầu và căn cứ

| Nguồn và vị trí | Nội dung đã xác minh | Yêu cầu/thiết kế tương ứng |
|---|---|---|
| `IT3180_Pr05_Prj-C6-P1_final.pdf`, PDF p.6–7 | Phần 6: quản lý thu phí/đóng góp; vệ sinh 6.000 VND/nhân khẩu/tháng, thu một lần/năm; đóng góp không định mức; thống kê tổng tiền, số hộ nộp và chi tiết. Phần 7: hai luồng quản lý hộ/người và thu phí/đóng góp. | FR-04, FR-09, FR-12, FR-14; BR-01–02. |
| Cùng tài liệu, PDF p.15–18 | Cấu trúc SRS gồm mục đích/phạm vi/thuật ngữ/tài liệu tham khảo, tổng quan/quy trình, chức năng, phi chức năng/ràng buộc; yêu cầu xác định tác nhân, use case, luồng và đặc tả. | Cấu trúc các §1–10, UC và truy vết. |
| `IT3180_Pr06_Prj-C6-P2_final.pdf`, PDF p.8–10, 15–18, 20 | Kế toán là tác nhân của phân hệ thu; use case gồm đăng nhập, quản lý khoản thu, đợt thu, thống kê/tra cứu; ví dụ chi tiết có luồng chính, thay thế và hậu điều kiện; Activity dùng swimlane kế toán/hệ thống. | Tác nhân, UC-01/02 và luồng thay thế. |
| `BaoCaoAssignmentNhom9.docx`, §3.1.5; §3.3.1–3.3.4; §3.5.1–3.5.5 | Báo cáo nhóm mẫu mô tả giả định nghiệp vụ và kế hoạch Scrum dài 10 tuần/5 Sprint; mức diện tích 10.000/7.000 VND/m² là giả định ở báo cáo đó, không phải yêu cầu môn học. | Chỉ tham khảo cách tách giả định, owner và nghiệm thu; không nhập roadmap/giá của báo cáo vào quy định Blue Moon. |
| `[studocu.com] - BÁO CÁO BÀI TẬP LỚN MÔN NHẬP MÔN CÔNG NGHỆ PHẦN MỀM - BLUEMOON.pdf`, tr.7, 13, 59, 62 | Có phân công, risk plan, bảng kiểm thử và ví dụ phân nhánh công thức; đó là tài liệu nhóm khác, không phải yêu cầu hoặc bằng chứng test của dự án này. | Giữ traceability và test theo loại nghiệp vụ; không sao chép giá/kết quả. |
| `[studocu.com] - Báo cáo BTL KTPM - Hệ thống Quản lý và Thu phí Chung cư Blue Moon.pdf`, tr.3–4, 56–63 | Mục lục có liên kết lỗi bookmark; các trang sau có bảng kiểm thử nhiều phân hệ. | Kiểm tra liên kết tài liệu; test cần có bằng chứng tái chạy, không sao chép kết quả. |
| `[studocu.com] - Báo cáo Bài Tập Lớn IT3180 - Phần Mềm Quản Lý Chung Cư BlueMoon.pdf`, tr.46, 83–84, 97–98 | Có mô tả kiến trúc 3 tầng và test đăng nhập/E2E; số liệu 22 test và các luồng cư dân/cổng điện tử thuộc tài liệu mẫu, không phải trạng thái repo hiện tại. | Ưu tiên nối yêu cầu ↔ contract ↔ test; không trình bày kết quả mẫu như kết quả dự án. |
| `[studocu.com] - Quản Lý Thu Phí Chung Cư BlueMoon - Nhóm 4 - Môn BTL 149468.pdf`, tr.118–125 | Bảng test có cả trạng thái `FAIL`. | Báo cáo fail/blocked thật cùng owner, không làm đẹp kết quả. |
| `reports/M1-khung-ung-dung-tich-hop.md`, §2–4; mã nguồn branch `m1-app-auth-integration` | Contract ghi `ADMIN`/`ACCOUNTANT`, phiên người dùng, CSRF, `/api/v1` và `application/problem+json`; module nghiệp vụ M2–M5 chưa tích hợp trong nhánh đó. | FR-01–02, FR-13, NFR-01/NFR-05; wireframe đăng nhập bám M1. |

### Bài học và rủi ro từ tài liệu tham khảo

- Giữ chuỗi yêu cầu → tiêu chí nghiệm thu → endpoint/schema → test, đồng thời ghi môi trường/kết quả thật.
- Không nhập roadmap 10 tuần, role Scrum của nhóm khác, giá demo, hoặc số liệu test mẫu vào kế hoạch 10 ngày này.
- Tài liệu mẫu có lỗi bookmark và test `FAIL`; review đường dẫn, báo lỗi thật và không coi bảng kết quả cũ là bằng chứng thực thi.
- ERD chỉ mô hình hóa dữ liệu phục vụ MVP và lịch sử tài chính; các biểu đồ chi tiết có thể tách riêng thay vì nhồi mọi trường/quy trình vào một hình.

## 10. Quyết định còn chờ PO/nhóm

1. Xác nhận các mức diện tích/xe trong kế hoạch hiện có là **giá demo được phép dùng** hay chỉ là ví dụ; đây không phải biểu phí chính thức. Các giá hiện xuất hiện trong kế hoạch là dịch vụ 10.000 VND/m²/tháng, quản lý 7.000 VND/m²/tháng, xe máy 70.000 VND/xe/tháng và ô tô 1.200.000 VND/xe/tháng.
2. Xác nhận thu phí vệ sinh dựa trên số cư dân tại ngày nào của kỳ; cách xử lý người chuyển đến/chuyển đi trong năm.
3. Chốt kỳ thu của phí diện tích/xe; kiểu biểu giá điện/nước, đơn vị, thời điểm chốt chỉ số và xử lý đổi công-tơ.
4. Chốt quy tắc thanh toán một phần, trả thừa, hủy/điều chỉnh giao dịch và thứ tự phân bổ.
5. Chốt giới hạn một hộ đang hoạt động trên một căn hộ, định danh/biển số duy nhất và lưu lịch sử chuyển hộ.
6. Chốt ngưỡng hiệu năng và bộ dữ liệu kiểm thử; hiện chưa có phép đo/target được nhóm phê duyệt.
7. Review API nghiệp vụ và quyền endpoint giữa M2–M5 với contract M1 trước khi coi schema hoặc luồng là hợp đồng tích hợp cuối cùng.

**Trạng thái thực tế ngày 03/12/2026:** SRS, ERD khái niệm và wireframe bản nháp đã được viết; chưa xác nhận các quyết định liệt kê trên, chưa triển khai module nghiệp vụ và chưa chạy kiểm thử cho các màn hình/luồng này.
