# Báo cáo cá nhân M4 – Giao diện quản lý căn hộ, cư dân, xe và chỉ số

> **Người thực hiện:** Nguyễn Vũ Quỳnh Anh  |  **Module:** UI quản lý dữ liệu, kết nối API M2
> Chỉ cập nhật file M4 của bạn. Chỉ đính kèm ảnh/screenshot có dữ liệu giả lập hoặc đã ẩn thông tin cá nhân; không khẳng định luồng hoạt động nếu chưa chạy thử.

## 1. Mục tiêu và phạm vi
 
- **Mục tiêu:** giúp người dùng quản lý căn hộ/cư dân, phương tiện và nhập/tra cứu chỉ số điện/nước.
- **Phạm vi được giao:** thiết kế và triển khai giao diện quản lý; trạng thái tải/rỗng/lỗi/validate; kết nối API M2 hoặc dữ liệu mẫu theo kế hoạch; kiểm thử luồng quản lý.
- **Ngoài phạm vi hoặc chưa xác nhận:**
  - Quản lý chủ sở hữu căn hộ (`apartment-owners`) và kết thúc cư trú của cư dân (đặt `activeTo`): chưa làm trong bản hiện tại.
  - Tạo kỳ thu, lập khoản thu, thanh toán và thống kê: thuộc M3 và giao diện thu phí của M5.
  - Endpoint liệt kê kỳ thu (`GET /billing-periods`): M3 mới có `POST`, chưa xác nhận.
  - Phân quyền `ADMIN`/`ACCOUNTANT` theo từng màn hình: M2 ghi chưa hoàn thiện theo từng endpoint, giao diện chưa phân biệt vai trò.
  - Wireframe: chưa có.
- **Stack/UI framework được nhóm xác nhận:** React + TypeScript + Vite theo bộ khung `src` do nhóm cung cấp; CSS thuần, dùng chung bảng màu với trang đăng nhập; không dùng thư viện UI hay router (điều hướng bằng tab trong một màn hình sau khi đăng nhập). Backend Java Spring Boot do M1/M2 phụ trách.
 
## 2. Đầu việc và nội dung cần cập nhật
 
| Đầu việc | Nội dung cần viết/cung cấp bằng chứng | Trạng thái |
|---|---|---|
| Thiết kế giao diện | Người dùng mục tiêu: quản trị viên và kế toán. Một màn hình quản lý với 4 tab (Căn hộ, Cư dân, Xe đăng ký, Chỉ số điện/nước); mỗi tab gồm thanh tìm kiếm/lọc, bảng dữ liệu và form thêm/sửa hiện ngay phía trên bảng. Chưa có wireframe. | Đã có cấu trúc màn hình trong code; chưa có wireframe và screenshot |
| Căn hộ/cư dân | Căn hộ: xem danh sách, tìm theo mã/tòa, thêm, sửa, ngừng hoạt động. Cư dân: chọn căn hộ, tạo hộ nếu chưa có, thêm cư dân vào hộ kèm quan hệ và ngày bắt đầu cư trú; quản lý danh sách nhân khẩu (tìm, thêm, ngừng). Có trạng thái đang tải, rỗng, lỗi và validate. | Đã viết code với dữ liệu mẫu; chưa chạy thử trên trình duyệt |
| Xe đăng ký | Đăng ký xe cho hộ đang hoạt động của căn hộ, chọn loại xe (xe máy/ô tô) và nhập biển số; tìm theo biển số; sửa và ngừng đăng ký. Biển số trùng xe đang hoạt động do server từ chối (mô phỏng trong dữ liệu mẫu). | Đã viết code với dữ liệu mẫu; chưa chạy thử trên trình duyệt |
| Chỉ số điện/nước | Chọn kỳ thu và loại chỉ số (chỉ điện và nước), nhập chỉ số cũ/mới và ngày ghi; chỉ số cũ được gợi ý từ kỳ liền trước; hiện lượng tiêu thụ ngay khi nhập; từ chối chỉ số mới nhỏ hơn chỉ số cũ và trùng kỳ. Dữ liệu này là đầu vào để M3 tính phí điện/nước theo công thức (chỉ số mới − chỉ số trước) × đơn giá. | Đã viết code với dữ liệu mẫu; chưa chạy thử trên trình duyệt |
| Screenshot và test | Chưa chèn ảnh; mục 4 chưa có kết quả chạy. | Chưa thực hiện |
 
### Thiết kế và màn hình
 
- **Wireframe/thiết kế (liên kết):** Chưa có.
- **Màn hình và mục đích:**
  - Căn hộ: quản lý mã, tòa, tầng, diện tích, trạng thái của căn hộ.
  - Cư dân: gắn nhân khẩu vào căn hộ thông qua hộ; mỗi căn hộ có một hộ đang hoạt động.
  - Xe đăng ký: đăng ký và tra cứu xe theo hộ/căn hộ.
  - Chỉ số điện/nước: nhập và tra cứu chỉ số theo kỳ thu và loại phí.
- **Quy tắc hiển thị/validate và khả năng truy cập đã cân nhắc:**
  - Căn hộ: mã bắt buộc; tầng là số nguyên không âm; diện tích lớn hơn 0.
  - Cư dân: bắt buộc chọn nhân khẩu, nhập quan hệ và ngày bắt đầu cư trú (ngày này ảnh hưởng tới phí vệ sinh do M3 tính).
  - Xe: bắt buộc chọn căn hộ, loại xe và biển số (4–15 ký tự gồm chữ, số, dấu cách, dấu chấm hoặc gạch ngang).
  - Chỉ số: chỉ số cũ không âm; chỉ số mới lớn hơn hoặc bằng chỉ số cũ; bắt buộc có ngày ghi; không nhập trùng căn hộ + loại phí + kỳ.
  - Lỗi từ server hiển thị chung trong form; lỗi validate hiển thị ngay dưới từng ô.
  - Truy cập: nhãn gắn với từng ô nhập, vùng lỗi dùng `role="alert"`, trạng thái tải dùng `role="status"`, tab dùng `role="tablist"`/`aria-selected`, có viền focus khi dùng bàn phím, bảng cuộn ngang trên màn hình nhỏ, hỏi xác nhận trước khi ngừng hoạt động. Chưa kiểm tra bằng trình đọc màn hình.
- **Screenshot thực tế (đường dẫn + caption):** Chưa có.
 
### Tích hợp API M2
 
Trạng thái hiện tại của mọi luồng: **thử nghiệm dữ liệu mẫu**. Đã viết sẵn hàm gọi API thật nhưng chưa chạy với backend. Chuyển giữa hai nguồn bằng biến `VITE_USE_MOCK`.
 
| Màn hình/luồng | Endpoint hoặc dữ liệu | Trạng thái tích hợp (API/thử nghiệm dữ liệu mẫu/chưa làm) | Vấn đề cần phối hợp |
|---|---|---|---|
| Căn hộ | `GET/POST /apartments`, `PUT /apartments/{id}`, `PATCH /apartments/{id}/deactivate` | Thử nghiệm dữ liệu mẫu | M2 ghi chưa chuẩn hóa mã lỗi 404/409 và phân quyền theo endpoint; giả định danh sách trả về mảng, chưa rõ phân trang |
| Nhân khẩu | `GET /persons?q=`, `POST /persons`, `PATCH /persons/{id}/deactivate` | Thử nghiệm dữ liệu mẫu | Như trên |
| Hộ và cư dân của hộ | `GET/POST /households` (lọc `?apartmentId=`), `GET /households/{id}/residents`, `POST /household-residents` | Thử nghiệm dữ liệu mẫu | Giá trị trường `relationship` chưa thống nhất; chưa có luồng kết thúc cư trú |
| Xe đăng ký | `GET/POST /vehicles`, `PUT /vehicles/{id}`, `PATCH /vehicles/{id}/deactivate` | Thử nghiệm dữ liệu mẫu | M2 ghi bộ lọc kết hợp còn lỗi nên giao diện lọc biển số ở phía client; `vehicleType` dùng `MOTORBIKE`/`CAR` theo M3, cần M2 xác nhận và validate cùng giá trị |
| Chỉ số điện/nước | `GET/POST /meter-readings`, `PUT /meter-readings/{id}` | Thử nghiệm dữ liệu mẫu | M2 ghi còn thiếu kiểm tra `PER_USAGE` và chặn sửa kỳ đã đóng |
| Loại phí | `GET /fee-types` (M3) | Thử nghiệm dữ liệu mẫu | Cần đối chiếu các trường `code`, `name`, `unit` với response thật |
| Kỳ thu | `GET /billing-periods` | Chưa làm (endpoint chưa xác nhận) | M3 chỉ có `POST /billing-periods`; cần endpoint liệt kê và cấu trúc kỳ thu (kỳ có gắn với loại phí hay không) |
 
## 3. Nhật ký cập nhật hằng ngày (01/12–10/12/2026)
 
> Ghi đúng việc thực tế của từng ngày; ngày không làm ghi "Chưa thực hiện".
 
| Ngày | Việc đã làm / trạng thái | Kết quả hoặc bằng chứng thực tế | Việc tiếp theo / blocker |
|---|---|---|---|
| 01/12 |  |  |  |
| 02/12 |  |  |  |
| 03/12 |  |  |  |
| 04/12 |  |  |  |
| 05/12 |  |  |  |
| 06/12 |  |  |  |
| 07/12 |  |  |  |
| 08/12 |  |  |  |
| 09/12 |  |  |  |
| 10/12 |  |  |  |
 
## 4. Kiểm thử luồng quản lý và bằng chứng
 
Môi trường dự kiến: trình duyệt trên máy cá nhân, dữ liệu mẫu (`VITE_USE_MOCK=true`); bổ sung một lượt chạy với API thật khi M2 sẵn sàng. Chưa có luồng nào được chạy thử nên tất cả giữ trạng thái "Chưa chạy"; điền kết quả thực tế, trạng thái và bằng chứng sau khi chạy.
 
| ID | Luồng/kịch bản | Bước và điều kiện | Kết quả mong đợi | Kết quả thực tế | Pass/Fail/Chưa chạy | Bằng chứng |
|---|---|---|---|---|---|---|
| UI-01 | Tìm/xem danh sách căn hộ và cư dân | Mở tab Căn hộ, nhập từ khóa vào ô tìm; mở tab Cư dân, chọn một căn hộ có hộ và một căn hộ chưa có hộ | Bảng căn hộ lọc đúng theo từ khóa, từ khóa không khớp hiện thông báo rỗng; căn hộ có hộ hiện danh sách cư dân, căn hộ chưa có hộ hiện form tạo hộ |  | Chưa chạy |  |
| UI-02 | Thêm/sửa dữ liệu cư dân và căn hộ | Thêm căn hộ hợp lệ, sửa căn hộ đó; thêm nhân khẩu, tạo hộ, thêm cư dân vào hộ | Bản ghi mới xuất hiện trong danh sách, thông tin sửa được lưu; mã căn hộ trùng bị báo lỗi |  | Chưa chạy |  |
| UI-03 | Đăng ký/tra cứu xe | Đăng ký xe cho căn hộ có hộ, tìm theo biển số, sửa loại xe, ngừng đăng ký; thử đăng ký trùng biển số | Xe hiển thị biển số đã chuẩn hóa, tìm đúng, sửa/ngừng thành công; biển số trùng bị từ chối với thông báo rõ ràng |  | Chưa chạy |  |
| UI-04 | Nhập chỉ số điện/nước hợp lệ | Chọn kỳ và loại điện, chọn căn hộ, nhập chỉ số mới lớn hơn hoặc bằng chỉ số cũ, lưu | Chỉ số cũ được gợi ý từ kỳ trước, hiện lượng tiêu thụ, lưu thành công và bảng cập nhật |  | Chưa chạy |  |
| UI-05 | Hiển thị lỗi/validate khi nhập không hợp lệ | Để trống mã căn hộ, diện tích 0, chỉ số mới nhỏ hơn chỉ số cũ, nhập trùng kỳ, biển số sai định dạng | Thông báo lỗi hiện dưới đúng ô, không gửi yêu cầu lưu; lỗi từ server hiện trong form |  | Chưa chạy |  |
| UI-06 | Kết thúc cư trú và chuyển căn hộ | Ở tab Cư dân, kết thúc cư trú một người; chuyển một người sang căn hộ đã có hộ; thử chuyển sang căn hộ chưa có hộ; thử thêm lại người đang ở trong hộ | Người được kết thúc có ngày kết thúc và không còn nút kết thúc; người chuyển xuất hiện ở hộ mới với quan hệ đã nhập; căn hộ chưa có hộ báo lỗi và không đổi dữ liệu; người đang ở bị làm mờ trong ô chọn |  | Chưa chạy |  |
 
## 5. Blocker và phối hợp
 
| Ngày | Phụ thuộc (API/schema/wireframe) | Module/người cần phối hợp | Nội dung cần thống nhất | Trạng thái |
|---|---|---|---|---|
|  | Endpoint liệt kê kỳ thu `GET /billing-periods` và cấu trúc kỳ thu | M3 | Trả về những trường nào; kỳ thu có gắn với loại phí không để quyết định có giữ ô chọn loại phí riêng trên trang chỉ số | Chưa xác nhận |
|  | Các trường của `GET /fee-types` (`code`, `name`, `unit`) | M3 | Tên và kiểu trường để lọc loại điện/nước và hiển thị đơn vị | Chưa xác nhận |
|  | Giá trị `vehicleType` | M2, M3 | Dùng `MOTORBIKE`/`CAR` như M3; M2 xác nhận và validate cùng giá trị | Chưa xác nhận |
|  | Định dạng lỗi validate và mã `404`/`409` | M2 | Có trả lỗi theo từng trường không, để gắn thông báo vào đúng ô | Chưa xác nhận |
|  | Phân quyền `ADMIN`/`ACCOUNTANT` theo endpoint | M1, M2 | Vai trò nào được thêm/sửa/xem từng nhóm dữ liệu | Chưa xác nhận |
|  | Bàn giao backend chạy cục bộ và tài khoản đăng nhập dev | M1, M2 | Nhánh/repo, cổng, tài khoản thử, dữ liệu mẫu ban đầu | Chưa xác nhận |

## 5. Blocker và phối hợp
 
| Ngày | Phụ thuộc (API/schema/wireframe) | Module/người cần phối hợp | Nội dung cần thống nhất | Trạng thái |
|---|---|---|---|---|
|  | Endpoint liệt kê kỳ thu `GET /billing-periods` và cấu trúc kỳ thu | M3 | Trả về những trường nào; kỳ thu có gắn với loại phí không để quyết định có giữ ô chọn loại phí riêng trên trang chỉ số | Chưa xác nhận |
|  | Các trường của `GET /fee-types` (`code`, `name`, `unit`) | M3 | Tên và kiểu trường để lọc loại điện/nước và hiển thị đơn vị | Chưa xác nhận |
|  | Giá trị `vehicleType` | M2, M3 | Dùng `MOTORBIKE`/`CAR` như M3; M2 xác nhận và validate cùng giá trị | Chưa xác nhận |
|  | Định dạng lỗi validate và mã `404`/`409` | M2 | Có trả lỗi theo từng trường không, để gắn thông báo vào đúng ô | Chưa xác nhận |
|  | Phân quyền `ADMIN`/`ACCOUNTANT` theo endpoint | M1, M2 | Vai trò nào được thêm/sửa/xem từng nhóm dữ liệu | Chưa xác nhận |
|  | Bàn giao backend chạy cục bộ và tài khoản đăng nhập dev | M1, M2 | Nhánh/repo, cổng, tài khoản thử, dữ liệu mẫu ban đầu | Chưa xác nhận |
 
## 6. Tích hợp, review và phần còn lại
 
- **Luồng đã kết nối API M2 / phần đang dùng dữ liệu mẫu:** Chưa có luồng nào chạy với API thật. Toàn bộ 4 màn hình (căn hộ, cư dân, xe, chỉ số điện/nước) đang dùng dữ liệu mẫu; hàm gọi API thật đã viết sẵn theo báo cáo M2 và M3 nhưng chưa kiểm chứng với backend.
- **Review đã nhận/thực hiện và thay đổi sau review:** Chưa có.
- **Việc còn lại, người phụ trách và hạn:**
  - Chạy thử UI-01 đến UI-05 và chụp screenshot bằng dữ liệu giả (người phụ trách: [Họ tên]; hạn: chưa xác nhận).
  - Chạy backend cục bộ và nối API thật, đối chiếu cấu trúc response với kiểu dữ liệu trong giao diện (người phụ trách: [Họ tên]; hạn: chưa xác nhận).
  - Thống nhất với M2/M3 các điểm ở mục 5 (người phụ trách: [Họ tên]; hạn: chưa xác nhận).
  - Bổ sung wireframe nếu nhóm yêu cầu (người phụ trách: [Họ tên]; hạn: chưa xác nhận).
- **Giới hạn UI đã biết:**
  - Dữ liệu mẫu nằm trong bộ nhớ nên mất khi tải lại trang.
  - Giả định các API danh sách trả về mảng đầy đủ, chưa có phân trang.
  - Tìm căn hộ và biển số xe thực hiện ở phía giao diện nên chỉ phù hợp với lượng dữ liệu nhỏ.
  - Chưa có quản lý chủ sở hữu căn hộ và kết thúc cư trú.
  - Giao diện chưa phân quyền theo vai trò và chưa chặn sửa chỉ số của kỳ đã đóng (phụ thuộc M2).
  - Gợi ý chỉ số cũ giả định mã kỳ tăng dần theo thời gian.
- **Bài học kinh nghiệm / tổng kết cá nhân:** [Bản nháp, hãy sửa theo trải nghiệm của bạn] Tách lớp gọi API thành một giao diện chung (`ManagementApi`) với hai bản cài đặt, dữ liệu mẫu và API thật, giúp làm giao diện song song khi backend chưa sẵn sàng mà không phải sửa lại các màn hình khi nối API. Cần chốt sớm hợp đồng dữ liệu với M2 và M3 (đặc biệt là kỳ thu và loại phí) để tránh phải sửa kiểu dữ liệu về sau.