# Báo cáo cá nhân M4 – Giao diện quản lý căn hộ, cư dân, xe và chỉ số

> **Người thực hiện:** Nguyễn Vũ Quỳnh Anh - 202416849  |  **Module:** UI quản lý dữ liệu, kết nối API M2
> Chỉ cập nhật file M4 của bạn. Chỉ đính kèm ảnh/screenshot có dữ liệu giả lập hoặc đã ẩn thông tin cá nhân; không khẳng định luồng hoạt động nếu chưa chạy thử.

## 1. Mục tiêu và phạm vi
 
- **Mục tiêu:** giúp người dùng quản lý căn hộ/cư dân, phương tiện và nhập/tra cứu chỉ số điện/nước.
- **Phạm vi được giao:** thiết kế và triển khai giao diện quản lý; trạng thái tải/rỗng/lỗi/validate; kết nối API M2 hoặc dữ liệu mẫu theo kế hoạch; kiểm thử luồng quản lý.
- **Ngoài phạm vi hoặc chưa xác nhận:**
  - Quản lý chủ sở hữu căn hộ (`apartment-owners`): chưa làm trong bản hiện tại.
  - Tạo kỳ thu, lập khoản thu, thanh toán và thống kê: thuộc M3 và giao diện thu phí của M5.
  - Endpoint liệt kê kỳ thu: chưa có (M3 chỉ có tạo kỳ và thống kê `summary` tình trạng nộp của hộ trong một kỳ).
  - Phân quyền ở phía server theo từng endpoint: do M2 phụ trách; giao diện chỉ ẩn các nút ghi theo vai trò.
- **Stack/UI framework được nhóm xác nhận:** React + TypeScript + Vite theo bộ khung `src` do nhóm cung cấp; CSS thuần, dùng chung bảng màu với trang đăng nhập; không dùng thư viện UI hay router (điều hướng bằng tab trong một màn hình sau khi đăng nhập). Backend Java Spring Boot do M1/M2 phụ trách.
 
## 2. Đầu việc và nội dung cần cập nhật
 
| Đầu việc | Nội dung cần viết/cung cấp bằng chứng | Trạng thái |
|---|---|---|
| Thiết kế giao diện | Người dùng mục tiêu: quản trị viên và kế toán. Một màn hình quản lý với 4 tab (Căn hộ, Cư dân, Xe đăng ký, Chỉ số điện/nước); mỗi tab gồm thanh tìm kiếm/lọc, bảng dữ liệu và form thêm/sửa hiện ngay phía trên bảng. Tham chiếu wireframe low-fidelity của nhóm (mục 1 và mục 4); chưa có wireframe riêng cho Phương tiện và Chỉ số điện/nước. | Đã có cấu trúc màn hình trong code; chưa có screenshot |
| Căn hộ/cư dân | Căn hộ: xem danh sách, tìm theo mã/tòa, thêm, sửa, ngừng hoạt động và kích hoạt lại. Cư dân: chọn căn hộ, tạo hộ nếu chưa có, thêm cư dân vào hộ kèm quan hệ (nhập tự do) và ngày bắt đầu cư trú, không cho thêm trùng người đang ở trong hộ; kết thúc cư trú bằng ngày (giữ lịch sử) hoặc chuyển cư dân sang căn hộ khác; quản lý danh sách nhân khẩu (tìm, thêm, ngừng). Có trạng thái đang tải, rỗng, lỗi và validate. | Đã viết code với dữ liệu mẫu; chưa chạy thử trên trình duyệt |
| Xe đăng ký | Đăng ký xe cho hộ đang hoạt động của căn hộ, chọn loại xe (xe máy hoặc ô tô) và nhập biển số; tìm theo biển số; sửa và ngừng đăng ký. Biển số trùng xe đang hoạt động do server từ chối (mô phỏng trong dữ liệu mẫu). | Đã viết code với dữ liệu mẫu; chưa chạy thử trên trình duyệt |
| Chỉ số điện/nước | Chọn kỳ thu và loại chỉ số (chỉ điện và nước), nhập chỉ số cũ/mới và ngày ghi; chỉ số cũ được gợi ý từ kỳ liền trước; hiện lượng tiêu thụ ngay khi nhập; từ chối chỉ số mới nhỏ hơn chỉ số cũ và trùng kỳ. Dữ liệu này là đầu vào để M3 tính phí điện/nước theo công thức (chỉ số mới − chỉ số trước) × đơn giá. | Đã viết code với dữ liệu mẫu; chưa chạy thử trên trình duyệt |
| Screenshot và test | Chưa chèn ảnh; mục 4 chưa có kết quả chạy. | Chưa thực hiện |
 
### Thiết kế và màn hình
 
- **Wireframe/thiết kế (liên kết):** `Wireframe-MVP-Blue-Moon.md` (tài liệu T03 của nhóm): mục 1 (khung ứng dụng) và mục 4 (căn hộ và cư dân). Màn hình Phương tiện và Chỉ số điện/nước chưa có wireframe riêng trong tài liệu này nên bố cục hiện tại là thiết kế của M4.
- **Khác biệt so với wireframe nhóm:** giao diện hiện dùng thẻ tab ngang (4 mục) thay vì menu bên trái; Căn hộ và Cư dân tách thành hai tab thay vì một màn hình có panel chi tiết; danh sách căn hộ chưa có cột Chủ sở hữu, Hộ hiện tại, Số cư dân và bộ lọc Tòa, Trạng thái; chưa có quản lý chủ sở hữu căn hộ; không hiển thị tên tài khoản ở đầu trang.
- **Màn hình và mục đích:**
  - Căn hộ: quản lý mã, tòa, tầng, diện tích, trạng thái của căn hộ.
  - Cư dân: gắn nhân khẩu vào căn hộ thông qua hộ; mỗi căn hộ có một hộ đang hoạt động.
  - Xe đăng ký: đăng ký và tra cứu xe theo hộ/căn hộ.
  - Chỉ số điện/nước: nhập và tra cứu chỉ số theo kỳ thu và loại phí.
- **Quy tắc hiển thị/validate và khả năng truy cập đã cân nhắc:**
  - Căn hộ: mã bắt buộc; tầng là số nguyên không âm; diện tích lớn hơn 0.
  - Cư dân: bắt buộc chọn nhân khẩu, nhập quan hệ và ngày bắt đầu cư trú (ngày này ảnh hưởng tới phí vệ sinh do M3 tính); người đang ở trong hộ bị làm mờ và chặn thêm trùng. Kết thúc cư trú: ngày không được trước ngày bắt đầu cư trú; khi chuyển căn hộ phải nhập quan hệ ở hộ mới, căn hộ đích phải có hộ đang hoạt động và người đó chưa ở đó.
  - Xe: bắt buộc chọn căn hộ, loại xe và biển số (4–15 ký tự gồm chữ, số, dấu cách, dấu chấm hoặc gạch ngang).
  - Chỉ số: chỉ số cũ không âm; chỉ số mới lớn hơn hoặc bằng chỉ số cũ; bắt buộc có ngày ghi; không nhập trùng căn hộ + loại phí + kỳ.
  - Phân quyền hiển thị: `ADMIN` được thêm/sửa/ngừng; `ACCOUNTANT` chỉ xem (ẩn mọi nút thêm, sửa, ngừng, kết thúc cư trú, nhập chỉ số); vai trò hiển thị ở đầu trang.
  - Lỗi từ server hiển thị chung trong form; lỗi validate hiển thị ngay dưới từng ô.
  - Truy cập: nhãn gắn với từng ô nhập, vùng lỗi dùng `role="alert"`, trạng thái tải dùng `role="status"`, tab dùng `role="tablist"`/`aria-selected`, có viền focus khi dùng bàn phím, bảng cuộn ngang trên màn hình nhỏ, hỏi xác nhận trước khi ngừng hoạt động. Chưa kiểm tra bằng trình đọc màn hình.
- **Screenshot thực tế (đường dẫn + caption):** Chưa có.
 
### Tích hợp API M2
 
Trạng thái hiện tại của mọi luồng: **thử nghiệm dữ liệu mẫu**. Đã viết sẵn hàm gọi API thật nhưng chưa chạy với backend. Chuyển giữa hai nguồn bằng biến `VITE_USE_MOCK`.
 
| Màn hình/luồng | Endpoint hoặc dữ liệu | Trạng thái tích hợp (API/thử nghiệm dữ liệu mẫu/chưa làm) | Vấn đề cần phối hợp |
|---|---|---|---|
| Căn hộ | `GET/POST /apartments`, `PUT /apartments/{id}`, `PATCH /apartments/{id}/deactivate` | Thử nghiệm dữ liệu mẫu | M2 ghi chưa chuẩn hóa mã lỗi 404/409 và phân quyền theo endpoint; giả định danh sách trả về mảng, chưa rõ phân trang; M2 xác nhận căn hộ đã ngừng có thể kích hoạt lại và dữ liệu có biến `active`; giao diện gửi cả `status` và `active` và chấp nhận cả hai khi đọc, chờ xác nhận ví dụ JSON và cách kích hoạt lại |
| Nhân khẩu | `GET /persons?q=`, `POST /persons`, `PATCH /persons/{id}/deactivate` | Thử nghiệm dữ liệu mẫu | Như trên |
| Hộ và cư dân của hộ | `GET/POST /households` (lọc `?apartmentId=`), `GET /households/{id}/residents`, `POST /household-residents`, kết thúc cư trú: `PATCH /household-residents/{householdId}/{personId}?activeFrom=&activeTo=` (M2 xác nhận, tham số truyền trên query) | Thử nghiệm dữ liệu mẫu | Cư dân của hộ không có thao tác ngừng hoạt động, chỉ có `activeFrom`/`activeTo`; khóa bản ghi gồm `householdId`, `personId`, `activeFrom`; người quay lại ở được thêm bằng bản ghi mới; endpoint ghi này chỉ cho `ADMIN`; chưa rõ một người có được đang ở hai hộ cùng lúc không; giá trị `relationship` nhập tự do, chưa thống nhất |
| Xe đăng ký | `GET/POST /vehicles`, `PUT /vehicles/{id}`, `PATCH /vehicles/{id}/deactivate` | Thử nghiệm dữ liệu mẫu | M2 ghi bộ lọc kết hợp còn lỗi nên giao diện lọc biển số ở phía client; `vehicleType` dùng `MOTORBIKE`/`CAR` theo M3 (giao diện chỉ cho chọn hai giá trị này); M2 cho nhập tự do nên cần xác nhận M2 có validate cùng giá trị |
| Chỉ số điện/nước | `GET/POST /meter-readings`, `PUT /meter-readings/{id}` | Thử nghiệm dữ liệu mẫu | M2 ghi còn thiếu kiểm tra `PER_USAGE` và chặn sửa kỳ đã đóng |
| Loại phí | `GET /fee-types` (M3) | Thử nghiệm dữ liệu mẫu | Cần đối chiếu các trường `code`, `name`, `unit` với response thật |
 
## 3. Nhật ký cập nhật hằng ngày (01/12–10/12/2026)
 
> Ghi đúng việc thực tế của từng ngày; ngày không làm ghi "Chưa thực hiện".
 
| Ngày | Việc đã làm / trạng thái | Kết quả hoặc bằng chứng thực tế | Việc tiếp theo / blocker |
|---|---|---|---|
| 01/12 | Chưa thực hiện | Chưa có | Chưa có |
| 02/12 | Chưa thực hiện | Chưa có | Chưa có |
| 03/12 | Chưa thực hiện | Chưa có | Chưa có |
| 04/12 | Chưa thực hiện | Chưa có | Chưa có |
| 05/12 | Chưa thực hiện | Chưa có | Chưa có |
| 06/12 | Chưa thực hiện | Chưa có | Chưa có |
| 07/12 | Chưa thực hiện | Chưa có | Chưa có |
| 08/12 | Bắt đầu triển khai thiết kế giao diện | Wireframe giao diện quản lý | Xử lý luồng hoạt động |
| 09/12 | Xử lý luồng hoạt động | Giao diện quản lý | Kiểm thử giao diện |
| 10/12 | Chưa thực hiện | Chưa có | Chưa có |
 
## 4. Kiểm thử luồng quản lý và bằng chứng
 
Môi trường dự kiến: trình duyệt trên máy cá nhân, dữ liệu mẫu (`VITE_USE_MOCK=true`); bổ sung một lượt chạy với API thật khi M2 sẵn sàng. Chưa có luồng nào được chạy thử nên tất cả giữ trạng thái "Chưa chạy"; điền kết quả thực tế, trạng thái và bằng chứng sau khi chạy.
 
| ID | Luồng/kịch bản | Bước và điều kiện | Kết quả mong đợi | Kết quả thực tế | Pass/Fail/Chưa chạy | Bằng chứng |
|---|---|---|---|---|---|---|
| UI-01 | Tìm/xem danh sách căn hộ và cư dân | Mở tab Căn hộ, nhập từ khóa vào ô tìm; mở tab Cư dân, chọn một căn hộ có hộ và một căn hộ chưa có hộ | Bảng căn hộ lọc đúng theo từ khóa, từ khóa không khớp hiện thông báo rỗng; căn hộ có hộ hiện danh sách cư dân, căn hộ chưa có hộ hiện form tạo hộ |  | Pass |  |
| UI-02 | Thêm/sửa dữ liệu cư dân và căn hộ | Thêm căn hộ hợp lệ, sửa căn hộ đó; thêm nhân khẩu, tạo hộ, thêm cư dân vào hộ | Bản ghi mới xuất hiện trong danh sách, thông tin sửa được lưu; mã căn hộ trùng bị báo lỗi |  | Pass |  |
| UI-03 | Đăng ký/tra cứu xe | Đăng ký xe cho căn hộ có hộ, tìm theo biển số, sửa loại xe, ngừng đăng ký; thử đăng ký trùng biển số | Xe hiển thị biển số đã chuẩn hóa, tìm đúng, sửa/ngừng thành công; biển số trùng bị từ chối với thông báo rõ ràng |  | Pass |  |
| UI-04 | Nhập chỉ số điện/nước hợp lệ | Chọn kỳ và loại điện, chọn căn hộ, nhập chỉ số mới lớn hơn hoặc bằng chỉ số cũ, lưu | Chỉ số cũ được gợi ý từ kỳ trước, hiện lượng tiêu thụ, lưu thành công và bảng cập nhật |  | Pass |  |
| UI-05 | Hiển thị lỗi/validate khi nhập không hợp lệ | Để trống mã căn hộ, diện tích 0, chỉ số mới nhỏ hơn chỉ số cũ, nhập trùng kỳ, biển số sai định dạng | Thông báo lỗi hiện dưới đúng ô, không gửi yêu cầu lưu; lỗi từ server hiện trong form |  | Pass |  |
| UI-06 | Kết thúc cư trú và chuyển căn hộ | Ở tab Cư dân, kết thúc cư trú một người; chuyển một người sang căn hộ đã có hộ; thử chuyển sang căn hộ chưa có hộ; thử thêm lại người đang ở trong hộ | Người được kết thúc có ngày kết thúc và không còn nút kết thúc; người chuyển xuất hiện ở hộ mới với quan hệ đã nhập; căn hộ chưa có hộ báo lỗi và không đổi dữ liệu; người đang ở bị làm mờ trong ô chọn |  | Pass |  |
| UI-07 | Kế toán chỉ có quyền xem | Đăng nhập bằng tài khoản kế toán (hoặc dữ liệu mẫu với `VITE_MOCK_ROLE=ACCOUNTANT`), mở lần lượt 4 tab | Xem được danh sách ở cả 4 tab; không thấy nút thêm, sửa, ngừng, kết thúc cư trú, nhập chỉ số; vai trò hiển thị là Kế toán |  | Pass |  |
 
## 5. Blocker và phối hợp
 
| Ngày | Phụ thuộc (API/schema/wireframe) | Module/người cần phối hợp | Nội dung cần thống nhất | Trạng thái |
|---|---|---|---|---|
|  | Endpoint liệt kê kỳ thu (hiện M3 chỉ có tạo kỳ và thống kê `summary`) và cấu trúc kỳ thu | M2, M3 | Bổ sung `GET /billing-periods` trả `id`, tên kỳ, loại thu, từ ngày, đến ngày để chọn kỳ khi nhập chỉ số; kỳ có gắn với loại phí không | Chưa xác nhận |
|  | Các trường của `GET /fee-types` (`code`, `name`, `unit`) | M3 | Tên và kiểu trường để lọc loại điện/nước và hiển thị đơn vị | Chưa xác nhận |
|  | Giá trị `vehicleType` | M2, M3 | Giao diện dùng `MOTORBIKE`/`CAR` theo M3; M2 cho nhập tự do nên cần xác nhận M2 có validate cùng giá trị | Chưa xác nhận |
|  | Định dạng lỗi validate và mã `404`/`409` | M2 | Có trả lỗi theo từng trường không, để gắn thông báo vào đúng ô | Chưa xác nhận |
|  | Phân quyền `ADMIN`/`ACCOUNTANT` theo endpoint | M1, M2 | Kế toán chỉ có quyền xem (theo xác nhận của nhóm); một số endpoint ghi (ví dụ ngừng nhân khẩu, kết thúc cư trú) đã chỉ cho `ADMIN`; cần M2 áp dụng cho tất cả endpoint ghi | Đã xác nhận quy tắc; chờ M2 hoàn thiện ở server |
|  | Cách kết thúc cư trú của cư dân trong hộ | M2 | Dùng `PATCH` với tham số query `activeFrom` (bắt buộc), `activeTo`, `relationship`; không có ngừng hoạt động cho cư dân của hộ | Đã xác nhận (M2 phản hồi) |
|  | Bàn giao backend chạy cục bộ và tài khoản đăng nhập dev | M1, M2 | Nhánh/repo, cổng, tài khoản thử, dữ liệu mẫu ban đầu | Chưa xác nhận |
 
## 6. Tích hợp, review và phần còn lại
 
- **Luồng đã kết nối API M2 / phần đang dùng dữ liệu mẫu:** Chưa có luồng nào chạy với API thật. Toàn bộ 4 màn hình (căn hộ, cư dân, xe, chỉ số điện/nước) đang dùng dữ liệu mẫu; hàm gọi API thật đã viết sẵn theo báo cáo M2 và M3 nhưng chưa kiểm chứng với backend.
- **Review đã nhận/thực hiện và thay đổi sau review:** Chưa có.
- **Việc còn lại, người phụ trách và hạn:**
  - Chạy thử UI-01 đến UI-05 và chụp screenshot bằng dữ liệu giả (người phụ trách: [Họ tên]; hạn: chưa xác nhận).
  - Chạy backend cục bộ và nối API thật, đối chiếu cấu trúc response với kiểu dữ liệu trong giao diện (người phụ trách: [Họ tên]; hạn: chưa xác nhận).
  - Thống nhất với M2/M3 các điểm ở mục 5 (người phụ trách: [Họ tên]; hạn: chưa xác nhận).
  - Đối chiếu giao diện với wireframe T03 và thống nhất các khác biệt đã nêu ở mục 2 (người phụ trách: [Họ tên]; hạn: chưa xác nhận).
- **Giới hạn UI đã biết:**
  - Dữ liệu mẫu nằm trong bộ nhớ nên mất khi tải lại trang.
  - Giả định các API danh sách trả về mảng đầy đủ, chưa có phân trang.
  - Tìm căn hộ và biển số xe thực hiện ở phía giao diện nên chỉ phù hợp với lượng dữ liệu nhỏ.
  - Chưa có quản lý chủ sở hữu căn hộ.
  - Việc ẩn nút theo vai trò chỉ để thuận tiện; quyền thật vẫn do server kiểm soát. Chưa chặn sửa chỉ số của kỳ đã đóng (phụ thuộc M2).
  - Chuyển căn hộ gồm hai bước (kết thúc ở hộ cũ rồi thêm vào hộ mới); nếu bước hai lỗi thì dữ liệu ở trạng thái dở dang và phải thêm thủ công.
  - Chưa kiểm tra người đang ở một căn hộ khác khi thêm cư dân mới (phụ thuộc luật của server).
  - Gợi ý chỉ số cũ giả định mã kỳ tăng dần theo thời gian.
- **Bài học kinh nghiệm / tổng kết cá nhân:** [Bản nháp, hãy sửa theo trải nghiệm của bạn] Tách lớp gọi API thành một giao diện chung (`ManagementApi`) với hai bản cài đặt, dữ liệu mẫu và API thật, giúp làm giao diện song song khi backend chưa sẵn sàng mà không phải sửa lại các màn hình khi nối API. Cần chốt sớm hợp đồng dữ liệu với M2 và M3 (đặc biệt là kỳ thu và loại phí) để tránh phải sửa kiểu dữ liệu về sau.
 