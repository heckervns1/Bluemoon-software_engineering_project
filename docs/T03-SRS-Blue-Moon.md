# SRS — Hệ thống quản lý chung cư Blue Moon

**Phiên bản:** Bản nháp T03, 03/12/2026

**Trạng thái:** Bản nháp cập nhật theo quyết định PO ngày 03/12/2026.
**Tài liệu liên quan:** [ERD và mô hình dữ liệu](ERD-Blue-Moon.md) · [Wireframe MVP](Wireframe-MVP-Blue-Moon.md) · [Kế hoạch 10 ngày](Ke-hoach-10-ngay-Blue-Moon.md)

## 1. Mục đích và quy ước

Tài liệu mô tả yêu cầu có thể kiểm chứng cho MVP quản lý căn hộ, hộ/cư dân và khoản thu Blue Moon. Mã `FR-*`, `NFR-*`, `UC-*` và `AC-*` nối yêu cầu với thiết kế và kiểm thử.

## 2. Bối cảnh, phạm vi và nguồn

Hệ thống thay thế việc lưu rời rạc thông tin hộ/cư dân và theo dõi tiền thu bằng sổ hoặc bảng tính. Phạm vi vận hành dự kiến là một khu chung cư Blue Moon; người dùng nội bộ quản lý dữ liệu căn hộ, lập khoản phải thu, ghi nhận tiền đã nhận và tra cứu tổng thu/số dư.

Tài liệu môn học mô tả **hệ thống quản lý hộ khẩu/nhân khẩu và thu phí ở tổ dân phố**, không phải đặc tả sẵn của chung cư. SRS này giữ nghiệp vụ nền có thể áp dụng (quản lý hộ/người, thu bắt buộc và đóng góp, thống kê/tra cứu), rồi biểu diễn đối tượng bằng căn hộ/hộ cư trú. PO xác nhận các mức diện tích/phương tiện là giá demo để dùng trong MVP, không phải biểu phí chính thức. Tiện ích tính theo mức tiêu thụ và đơn giá cấu hình tương ứng; mức giá cụ thể vẫn là dữ liệu cấu hình.

### 2.1 Trong phạm vi MVP

- Đăng nhập và đăng xuất tài khoản nội bộ; quyền `ADMIN` và `ACCOUNTANT` theo nền M1.
- Quản lý căn hộ, hộ cư trú, cư dân và phương tiện đăng ký.
- Quản lý quan hệ sở hữu căn hộ tách biệt với quan hệ cư trú; mỗi căn hộ có tối đa một chủ sở hữu active tại một thời điểm, còn một người có thể đồng thời sở hữu nhiều căn hộ. Chuyển chủ giữ lại lịch sử liên kết.
- Ghi chỉ số điện/nước theo căn hộ và kỳ.
- Khai báo loại khoản thu, đơn giá có hiệu lực theo thời gian; lập kỳ thu và tạo khoản phải thu cho hộ.
- Hiển thị một mã QR thanh toán; yêu cầu chuyển đúng số tiền còn phải nộp. Kế toán xác nhận thủ công việc đã nhận tiền; không tự động đối soát ngân hàng.
- Tra cứu công nợ/lịch sử và xem tổng hợp theo kỳ, loại thu.
- Lưu dữ liệu demo giả lập; kiểm tra hợp lệ phía máy chủ và hiển thị lỗi nhất quán.

### 2.2 Ngoài phạm vi MVP

- Tài khoản/cổng tự phục vụ cư dân, thông báo SMS/email, ứng dụng di động.
- Tích hợp API ngân hàng/cổng thanh toán, tự động đối soát và cổng tự phục vụ cư dân. MVP chỉ thiết kế một mã QR chuyển khoản và xác nhận thủ công, chưa tích hợp kiểm tra giao dịch tự động.
- Tự động tính thuế, hóa đơn điện tử, kế toán tổng hợp, phân hệ bảo trì/tài sản.
- Biểu giá điện/nước bậc thang, thu hồi công nợ tự động và các chính sách pháp lý/chung cư chưa được cung cấp.

**Cấu hình trước khi sử dụng:** xác định năm tính phí vệ sinh, đơn giá tiện ích theo kỳ và đích/tài khoản của QR duy nhất. Không ghi thông tin tài khoản hoặc QR thật vào source. Bản nháp này không quy định gộp nhiều khoản phải thu vào một lần chuyển.

**Stack:** backend Java 17; PostgreSQL là cơ sở dữ liệu triển khai, H2 chỉ dùng cho phát triển/kiểm thử cục bộ.

## 3. Tác nhân và quyền

| Tác nhân | Mục tiêu | Quyền dự kiến |
|---|---|---|
| Quản trị viên/Ban quản trị (`ADMIN`) | Quản lý tài khoản và dữ liệu vận hành, cấu hình các loại thu, xem tổng hợp | API đã xác thực; quản lý tài khoản theo contract M1; thao tác nghiệp vụ theo quyền endpoint |
| Kế toán (`ACCOUNTANT`) | Lập kỳ thu, ghi nhận tiền, tra cứu số dư và thống kê | API nghiệp vụ đã xác thực; không truy cập API quản trị tài khoản |
| Cư dân/chủ hộ | Là người được quản lý và người nộp khoản thu | Bên liên quan; không có tài khoản trong MVP |

M1 xác nhận enum vai trò `ADMIN`/`ACCOUNTANT` và luồng phiên đăng nhập; phân quyền cụ thể cho từng API nghiệp vụ cần được các owner thống nhất. Không coi việc ẩn nút trên giao diện là kiểm soát quyền.

## 4. Quy trình nghiệp vụ mục tiêu

1. Quản trị viên/kế toán đăng nhập.
2. Nhân viên cập nhật căn hộ, hộ cư trú, cư dân, phương tiện và chỉ số đo trong kỳ. Mỗi căn hộ chỉ có tối đa một chủ sở hữu active; khi chuyển chủ, kết thúc liên kết cũ và tạo liên kết mới, không xóa lịch sử. Mọi phương tiện đăng ký phải có biển số.
3. Kế toán cấu hình/chọn loại thu và kỳ; hệ thống lấy dữ liệu nguồn thích hợp, tính số phải thu và lưu số lượng, đơn giá, số tiền tại thời điểm lập. Với phí vệ sinh năm, phí của người chuyển đi được lập ngay; người mới đến được đưa vào đợt chạy ngày 28. Mỗi người chỉ chịu một khoản vệ sinh năm cho mỗi năm tính phí, không tính prorata.
4. Người nộp chuyển đúng số dư phải thanh toán qua mã QR duy nhất được cấu hình. Kế toán kiểm tra và xác nhận thủ công tiền đã nhận; hệ thống chỉ ghi nhận giao dịch đúng số tiền.
5. Hệ thống cập nhật số đã phân bổ/số dư, tra cứu lịch sử và tổng hợp số hộ đã nộp/tổng tiền theo kỳ hoặc khoản thu.

## 5. Yêu cầu chức năng

| ID | Yêu cầu | Ưu tiên |
|---|---|---|
| FR-01 | Người dùng nội bộ đăng nhập/đăng xuất; giao diện truy vấn phiên hiện tại qua contract xác thực M1. | Must |
| FR-02 | Hệ thống từ chối truy cập chưa xác thực và kiểm tra quyền theo vai trò ở server; `ACCOUNTANT` không được gọi API quản trị tài khoản. | Must |
| FR-03 | `ADMIN` quản lý hồ sơ căn hộ gồm mã, tầng, diện tích sử dụng và trạng thái; mã căn hộ không trùng. Quan hệ sở hữu được lưu riêng với quan hệ cư trú. Mỗi căn hộ có tối đa một chủ sở hữu active tại một thời điểm; một người có thể đồng thời sở hữu nhiều căn hộ. Khi chuyển chủ, liên kết cũ được kết thúc và liên kết mới được tạo, đồng thời giữ lại lịch sử. | Must |
| FR-04 | Người dùng được phép quản lý hộ cư trú, thông tin cư dân và thời gian cư trú; hỗ trợ tra cứu theo căn hộ/hộ. Việc chuyển đến/chuyển đi không làm mất lịch sử hoặc tạo khoản vệ sinh năm trùng cho cùng người. | Must |
| FR-05 | Người dùng được phép đăng ký, cập nhật và ngừng theo dõi phương tiện của hộ; mọi xe đăng ký bắt buộc có biển số và loại xe. Lưu biển số tại `VEHICLE.plate_number` dưới dạng PostgreSQL `VARCHAR(20) NOT NULL` để giữ chữ và số 0 đầu; ứng dụng loại khoảng trắng đầu/cuối, chuẩn hóa chữ hoa/thường khi so sánh/tra cứu nhưng hiển thị định dạng dễ đọc, không áp đặt mẫu regex chặt. Chính sách uniqueness biển số chưa được xác nhận. | Must nếu thu phí xe được duyệt |
| FR-06 | Kế toán/người được phân quyền ghi nhận chỉ số điện/nước cho căn hộ, loại tiện ích và kỳ; chỉ số hiện tại không nhỏ hơn chỉ số trước. Số tiền = (chỉ số mới − chỉ số trước) × đơn giá cấu hình có đơn vị tương ứng. | Must nếu thu tiện ích trong demo |
| FR-07 | `ADMIN`/người được phân quyền khai báo loại thu và đơn giá theo đơn vị cùng khoảng hiệu lực; thay đổi đơn giá không được làm đổi khoản phải thu đã lập. | Must |
| FR-08 | Kế toán tạo kỳ thu với tên, loại thu, ngày bắt đầu/kết thúc và trạng thái; hệ thống từ chối kỳ không hợp lệ hoặc tạo trùng theo khóa nghiệp vụ đã thống nhất. | Must |
| FR-09 | Kế toán lập khoản phải thu cho hộ; hệ thống xác định dữ liệu đầu vào theo phương pháp tính, lưu lượng tính/đơn giá áp dụng/số tiền và báo lỗi khi thiếu dữ liệu. | Must |
| FR-10 | Hệ thống hiển thị một mã QR chuyển khoản duy nhất và số dư chính xác cần trả. Kế toán chỉ ghi nhận sau khi xác nhận thủ công đã nhận đúng số tiền; từ chối thanh toán một phần, thừa hoặc qua phương thức khác. | Must |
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
| NFR-06 — Hiệu năng | Không đặt mục tiêu định lượng cho MVP; tạo index cơ bản trên các cột lọc/join thường dùng. | |

## 7. Quy tắc nghiệp vụ

| ID | Quy tắc |
|---|---|
| BR-01 | Phí vệ sinh là 6.000 VND/người/tháng, thu gộp một lần mỗi năm: 72.000 VND/người/năm. Người chuyển đến được đưa vào đợt chạy ngày 28; người chuyển đi bị tính ngay. Không prorata: mỗi người chịu đủ phí năm, nhưng chỉ tối đa một lần cho mỗi năm tính phí dù chuyển hộ/căn hộ. |
| BR-02 | Khoản đóng góp theo đợt không có định mức cố định chung; số phải thu theo hộ cần nhập hoặc cấu hình theo quyết định riêng của đợt. |
| BR-03 | Giá demo đã được PO xác nhận ngày 03/12: dịch vụ 10.000 VND/m²/tháng; quản lý 7.000 VND/m²/tháng; xe máy 70.000 VND/xe/tháng; ô tô 1.200.000 VND/xe/tháng. Đây chỉ là giá demo, không phải biểu phí chính thức; lưu dưới dạng cấu hình có hiệu lực, không hard-code. |
| BR-04 | Đơn giá được snapshot vào khoản phải thu; thay đổi biểu giá chỉ ảnh hưởng kỳ/chứng từ tạo sau đó, trừ khi có thao tác điều chỉnh được phê duyệt và lưu dấu vết. |
| BR-05 | Điện/nước tính theo `(chỉ số mới − chỉ số trước) × đơn giá cấu hình`, với đơn vị đo và đơn giá phải khớp (ví dụ kWh hoặc m³). Giá trị đơn giá vẫn là cấu hình/demo, không mặc định là biểu giá chính thức. |
| BR-06 | Thanh toán chỉ qua một QR đã cấu hình và phải khớp chính xác số dư yêu cầu. Không chấp nhận trả thiếu, trả thừa hay trả một phần; kế toán xác nhận thủ công, không có tự động đối soát ngân hàng trong MVP. |
| BR-07 | Đề xuất, chưa phải quy tắc PO: nếu phải sửa/hủy giao dịch đã xác nhận, dùng điều chỉnh có audit trail thay vì xóa cứng. Quy trình/quyền không thuộc T03. |
| BR-08 | Mỗi căn hộ có tối đa một chủ sở hữu active tại cùng thời điểm; một người có thể sở hữu nhiều căn hộ đồng thời. Chuyển chủ kết thúc liên kết sở hữu hiện tại và tạo liên kết mới theo ngày hiệu lực, không xóa lịch sử. Mỗi phương tiện đăng ký phải có biển số lưu tại `VEHICLE`; chưa đặt quy tắc biển số phải duy nhất. |

## 8. Use case và tiêu chí chấp nhận

### UC-01 — Lập khoản phải thu cho kỳ

- **Tác nhân chính:** Kế toán.
- **Tiền điều kiện:** Đã đăng nhập và có quyền; kỳ thu tồn tại; loại thu, biểu giá và dữ liệu nguồn đã được duyệt.
- **Luồng chính:** Chọn kỳ/loại thu → hệ thống hiển thị căn hộ/hộ đủ điều kiện và dữ liệu tính → với phí vệ sinh, áp dụng quy tắc năm và chống trùng theo người/năm tính phí → kế toán xem trước tổng → xác nhận lập → hệ thống lưu quantity/rate/amount snapshot → hiển thị kết quả.
- **Luồng thay thế/lỗi:** Thiếu biểu giá hoặc chỉ số/hồ sơ → không tạo khoản cho đối tượng lỗi, nêu rõ lý do; kỳ đã lập → từ chối tạo trùng hoặc yêu cầu quy trình điều chỉnh; quyền thiếu → 403.
- **Hậu điều kiện:** Có thể truy vấn danh sách khoản phải thu và giá trị snapshot; thao tác lặp không nhân đôi khoản thu.

### UC-02 — Ghi nhận tiền đã nhận

- **Tác nhân chính:** Kế toán.
- **Tiền điều kiện:** Đã đăng nhập; hộ và khoản phải thu tồn tại; người dùng có quyền ghi nhận.
- **Luồng chính:** Tra cứu khoản phải thu → hệ thống hiển thị QR duy nhất và đúng số tiền còn phải trả → người nộp chuyển khoản → kế toán kiểm tra và xác nhận thủ công → hệ thống ghi nhận giao dịch và cập nhật số dư → hiển thị biên nhận nội bộ.
- **Luồng thay thế/lỗi:** Số tiền chuyển không bằng số dư chính xác hoặc phương thức không phải QR được chỉ định → không xác nhận giao dịch và giữ nguyên số dư; xung đột đồng thời → trả lỗi có thể nhận biết, yêu cầu tải lại.
- **Hậu điều kiện:** Lịch sử giao dịch và số dư có thể đối chiếu. Không có tích hợp ngân hàng/đối soát tự động trong MVP.

### UC-03 — Quản lý căn hộ và cư dân

- **Tác nhân chính:** Quản trị viên hoặc người được phân quyền.
- **Tiền điều kiện:** Đã đăng nhập và có quyền nghiệp vụ.
- **Luồng chính:** Tìm căn hộ → xem/sửa thông tin căn hộ → cập nhật chủ sở hữu (nếu chuyển chủ, kết thúc liên kết active cũ và tạo liên kết mới theo ngày hiệu lực) → thêm/sửa/ngừng liên kết cư dân với hộ và ngày hiệu lực → lưu → hệ thống xác thực mã căn hộ, không có hai chủ sở hữu active cùng lúc và quan hệ cư trú.
- **Luồng thay thế/lỗi:** Mã trùng hoặc ngày hiệu lực sai → hiển thị lỗi theo trường; bản ghi có liên quan đến khoản đã lập → không xóa cứng dữ liệu làm mất lịch sử.
- **Hậu điều kiện:** Dữ liệu hiện hành dùng cho kỳ mới; khoản cũ vẫn giữ snapshot.

### Tiêu chí nghiệm thu tổng hợp

| ID | Điều kiện đạt |
|---|---|
| AC-01 | Người chưa đăng nhập không xem được màn hình/API nghiệp vụ; quyền được kiểm tra tại server. |
| AC-02 | Tạo căn hộ có mã hợp lệ thành công; mã trùng bị từ chối với lỗi rõ ràng. |
| AC-03 | Phí vệ sinh là 72.000 VND/người cho đủ năm; người mới đến được đưa vào đợt ngày 28, người chuyển đi bị tính ngay, không prorata. Một người không bị tính hai lần trong cùng năm tính phí dù chuyển hộ/căn hộ. |
| AC-04 | Thay đổi đơn giá sau khi lập không thay đổi khoản cũ; kỳ mới chỉ dùng rate hợp lệ cho ngày áp dụng. |
| AC-05 | Chỉ một QR được hiển thị; giao dịch chỉ được xác nhận thủ công khi số chuyển đúng chính xác số dư, không thiếu/thừa/một phần. Giao dịch sai không làm đổi số dư. |
| AC-06 | Báo cáo theo kỳ thể hiện đúng tổng đã nhận, số hộ có thanh toán và chi tiết theo hộ/loại thu. |
| AC-07 | Không tạo khoản trùng khi gửi lại yêu cầu lập kỳ; API trả lỗi theo contract M1. |
| AC-08 | QR được mô tả là một kênh chuyển khoản với xác nhận thủ công; không tuyên bố tích hợp ngân hàng/đối soát tự động hoặc portal cư dân. |
| AC-09 | Tính tiêu thụ điện/nước theo chênh lệch chỉ số nhân đơn giá cùng đơn vị; thiếu chỉ số/đơn giá thì không lập khoản phải thu. |
| AC-10 | Một người có thể đồng thời sở hữu nhiều căn hộ; một căn hộ không thể có hơn một chủ sở hữu active tại cùng thời điểm. Chuyển chủ kết thúc liên kết cũ, tạo liên kết mới theo ngày hiệu lực và vẫn truy vấn được lịch sử; sở hữu không tự động tạo quan hệ cư trú/hộ. |
| AC-11 | Tạo phương tiện đăng ký mà thiếu biển số bị từ chối; biển số được lưu tại `VEHICLE.plate_number` kiểu PostgreSQL `VARCHAR(20) NOT NULL`, được loại khoảng trắng đầu/cuối và chuẩn hóa chữ hoa/thường khi tra cứu. Không áp đặt uniqueness biển số cho đến khi có quyết định nghiệp vụ. |

## 9. Truy vết yêu cầu và căn cứ

| Nguồn và vị trí | Nội dung đã xác minh | Yêu cầu/thiết kế tương ứng |
|---|---|---|
| `IT3180_Pr05_Prj-C6-P1_final.pdf`, PDF p.6–7 | Phí vệ sinh, đóng góp và thống kê thu phí; hai luồng quản lý hộ/người và thu phí/đóng góp. | BR-01–02; FR-04, FR-09, FR-12, FR-14. |
| Cùng tài liệu, PDF p.15–18 | Cấu trúc SRS và yêu cầu xác định tác nhân, use case, luồng, chức năng, phi chức năng, ràng buộc. | Bố cục §§1–9, UC và truy vết. |
| `IT3180_Pr06_Prj-C6-P2_final.pdf`, PDF p.8–10, 15–18, 20 | Tác nhân kế toán, use case thu phí/tra cứu, luồng chính/thay thế, hậu điều kiện và swimlane. | UC-01/02. |
| `BaoCaoAssignmentNhom9.docx`, §3.1.5; §3.3.1–3.3.4; §3.5.1–3.5.5 | Ví dụ phân công, DoD, roadmap và backlog; giá 10.000/7.000 VND/m² thuộc báo cáo mẫu, không phải yêu cầu môn học. | Chỉ tham khảo cấu trúc; không sao chép giả định hoặc roadmap. |
| `[studocu.com] - BÁO CÁO BÀI TẬP LỚN MÔN NHẬP MÔN CÔNG NGHỆ PHẦN MỀM - BLUEMOON.pdf`, tr.7, 13, 59, 62 | Phân công, risk plan và test. | Tài liệu tham khảo, không dùng làm bằng chứng dự án. |
| `[studocu.com] - Báo cáo BTL KTPM - Hệ thống Quản lý và Thu Phí Chung Cư Blue Moon.pdf`, tr.3–4, 56–63 | Mục lục và bảng kiểm thử. | Tài liệu tham khảo, không dùng kết quả test của nhóm khác. |
| `[studocu.com] - Báo cáo Bài Tập Lớn IT3180 - Phần Mềm Quản Lý Chung Cư BlueMoon.pdf`, tr.46, 83–84, 97–98 | Kiến trúc ba tầng và ví dụ test đăng nhập/E2E. | Tham khảo traceability, không dùng kết quả mẫu. |
| `[studocu.com] - Quản Lý Thu Phí Chung Cư BlueMoon - Nhóm 4 - Môn BTL 149468.pdf`, tr.118–125 | Bảng test có cả trạng thái `FAIL`. | Tham khảo cách ghi test. |
| `reports/M1-khung-ung-dung-tich-hop.md`, §2–4; mã nguồn branch `m1-app-auth-integration` | Contract gồm `ADMIN`/`ACCOUNTANT`, phiên người dùng, CSRF, `/api/v1` và `application/problem+json`; module nghiệp vụ M2–M5 chưa tích hợp. | FR-01–02, FR-13, NFR-01/NFR-05. |

**Trạng thái:** Đây là đặc tả và thiết kế T03; module nghiệp vụ chưa triển khai, các AC chưa được kiểm thử.
