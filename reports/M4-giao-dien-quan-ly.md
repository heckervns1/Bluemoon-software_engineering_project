# Báo cáo cá nhân M4 – Giao diện quản lý căn hộ, cư dân, xe và chỉ số

> **Người thực hiện:** [Họ tên – MSSV]  |  **Module:** UI quản lý dữ liệu, kết nối API M2
> Chỉ cập nhật file M4 của bạn. Chỉ đính kèm ảnh/screenshot có dữ liệu giả lập hoặc đã ẩn thông tin cá nhân; không khẳng định luồng hoạt động nếu chưa chạy thử.

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** giúp người dùng quản lý căn hộ/cư dân, phương tiện và nhập/tra cứu chỉ số điện/nước.
- **Phạm vi được giao:** thiết kế và triển khai giao diện quản lý; trạng thái tải/rỗng/lỗi/validate; kết nối API M2 hoặc dữ liệu mẫu theo kế hoạch; kiểm thử luồng quản lý.
- **Ngoài phạm vi hoặc chưa xác nhận:**
  - Tạo kỳ thu, lập khoản thu, thanh toán và thống kê: thuộc M3 và giao diện thu phí của M5.
  - Endpoint liệt kê kỳ thu: chưa có (M3 chỉ có tạo kỳ và thống kê `summary` tình trạng nộp của hộ trong một kỳ).
  - Phân quyền ở phía server theo từng endpoint: do M2 phụ trách; giao diện chỉ ẩn các nút ghi theo vai trò.
- **Stack/UI framework được nhóm xác nhận:** React + TypeScript + Vite theo bộ khung `src` do nhóm cung cấp; CSS thuần, dùng chung bảng màu với trang đăng nhập; không dùng thư viện UI hay router (điều hướng bằng tab trong một màn hình sau khi đăng nhập). Backend Java Spring Boot do M1/M2 phụ trách.

## 2. Đầu việc và nội dung cần cập nhật

| Đầu việc | Nội dung cần viết/cung cấp bằng chứng | Trạng thái |
|---|---|---|
| Thiết kế giao diện | Người dùng mục tiêu: quản trị viên và kế toán. Một màn hình quản lý với 4 tab (Căn hộ, Cư dân, Xe đăng ký, Chỉ số điện/nước); mỗi tab gồm thanh tìm kiếm/lọc, bảng dữ liệu và form thêm/sửa hiện ngay phía trên bảng. Tham chiếu wireframe low-fidelity của nhóm (mục 1 và mục 4); chưa có wireframe riêng cho Phương tiện và Chỉ số điện/nước. | Đã có cấu trúc màn hình trong code; chưa có screenshot |
| Căn hộ/cư dân | Căn hộ: xem danh sách có cột chủ sở hữu, hộ hiện tại, số cư dân; tìm theo mã/tòa và lọc theo tòa, trạng thái; thêm, sửa, ngừng hoạt động và kích hoạt lại; quản lý chủ sở hữu (xem lịch sử, kết thúc sở hữu, thêm chủ mới). Cư dân: chọn căn hộ, tạo hộ nếu chưa có, thêm cư dân vào hộ kèm quan hệ (nhập tự do) và ngày bắt đầu cư trú, không cho thêm trùng người đang ở trong hộ; kết thúc cư trú bằng ngày (giữ lịch sử) hoặc chuyển cư dân sang căn hộ khác; quản lý danh sách nhân khẩu (tìm, thêm, ngừng). Có trạng thái đang tải, rỗng, lỗi và validate. | Đã triển khai; đã chạy test với dữ liệu mẫu, đạt (mục 4) |
| Xe đăng ký | Đăng ký xe cho hộ đang hoạt động của căn hộ, chọn loại xe (xe máy hoặc ô tô) và nhập biển số; tìm theo biển số; sửa và ngừng đăng ký. Biển số trùng xe đang hoạt động do server từ chối (mô phỏng trong dữ liệu mẫu). | Đã triển khai; đã chạy test với dữ liệu mẫu, đạt (mục 4) |
| Chỉ số điện/nước | Chọn kỳ thu và loại chỉ số (chỉ điện và nước), nhập chỉ số cũ/mới và ngày ghi; chỉ số cũ được gợi ý từ kỳ liền trước; hiện lượng tiêu thụ ngay khi nhập; từ chối chỉ số mới nhỏ hơn chỉ số cũ và trùng kỳ. Dữ liệu này là đầu vào để M3 tính phí điện/nước theo công thức (chỉ số mới − chỉ số trước) × đơn giá. | Đã triển khai; đã chạy test với dữ liệu mẫu, đạt (mục 4) |
| Screenshot và test | Đã chạy các kịch bản UI-01 đến UI-07 với dữ liệu mẫu, kết quả ở mục 4. Cần chèn screenshot đánh số hình kèm caption. | Đã chạy test; còn bổ sung screenshot |

### Thiết kế và màn hình

- **Wireframe/thiết kế (liên kết):** `Wireframe-MVP-Blue-Moon.md` (tài liệu T03 của nhóm): mục 1 (khung ứng dụng) và mục 4 (căn hộ và cư dân). Màn hình Phương tiện và Chỉ số điện/nước chưa có wireframe riêng trong tài liệu này nên bố cục hiện tại là thiết kế của M4.
- **Khác biệt so với wireframe nhóm:** giao diện hiện dùng thẻ tab ngang (4 mục) thay vì menu bên trái; Căn hộ và Cư dân tách thành hai tab thay vì một màn hình có panel chi tiết; chủ sở hữu được quản lý trong một panel riêng mở từ danh sách căn hộ; không hiển thị tên tài khoản ở đầu trang.
- **Màn hình và mục đích:**
  - Căn hộ: quản lý mã, tòa, tầng, diện tích, trạng thái của căn hộ.
  - Cư dân: gắn nhân khẩu vào căn hộ thông qua hộ; mỗi căn hộ có một hộ đang hoạt động.
  - Xe đăng ký: đăng ký và tra cứu xe theo hộ/căn hộ.
  - Chỉ số điện/nước: nhập và tra cứu chỉ số theo kỳ thu và loại phí.
- **Quy tắc hiển thị/validate và khả năng truy cập đã cân nhắc:**
  - Căn hộ: mã, tòa và tầng bắt buộc (để trống thì báo lỗi ngay tại ô, quy tắc này do giao diện đặt, chưa xác nhận với M2); tầng là số nguyên không âm; diện tích lớn hơn 0.
  - Chủ sở hữu: bắt buộc chọn người và ngày bắt đầu; căn hộ đã có chủ sở hữu hiện hành thì phải kết thúc sở hữu trước khi thêm người mới; ngày kết thúc không trước ngày bắt đầu.
  - Cư dân: bắt buộc chọn nhân khẩu, nhập quan hệ và ngày bắt đầu cư trú (ngày này ảnh hưởng tới phí vệ sinh do M3 tính); người đang ở trong hộ bị làm mờ và chặn thêm trùng. Kết thúc cư trú: ngày không được trước ngày bắt đầu cư trú; khi chuyển căn hộ phải nhập quan hệ ở hộ mới, căn hộ đích phải có hộ đang hoạt động và người đó chưa ở đó.
  - Xe: bắt buộc chọn căn hộ, loại xe và biển số (4–15 ký tự gồm chữ, số, dấu cách, dấu chấm hoặc gạch ngang).
  - Chỉ số: chỉ số cũ không âm; chỉ số mới lớn hơn hoặc bằng chỉ số cũ; bắt buộc có ngày ghi; không nhập trùng căn hộ + loại phí + kỳ.
  - Phân quyền hiển thị: `ADMIN` được thêm/sửa/ngừng ở mọi tab; `ACCOUNTANT` chỉ xem ở các tab Căn hộ, Cư dân, Xe đăng ký (ẩn nút thêm, sửa, ngừng, kết thúc cư trú) nhưng được nhập và sửa chỉ số ở tab Chỉ số điện/nước; vai trò hiển thị ở đầu trang.
  - Lỗi từ server hiển thị chung trong form; lỗi validate hiển thị ngay dưới từng ô.
  - Truy cập: nhãn gắn với từng ô nhập, vùng lỗi dùng `role="alert"`, trạng thái tải dùng `role="status"`, tab dùng `role="tablist"`/`aria-selected`, có viền focus khi dùng bàn phím, bảng cuộn ngang trên màn hình nhỏ, hỏi xác nhận trước khi ngừng hoạt động. Chưa kiểm tra bằng trình đọc màn hình.
- **Screenshot thực tế (đường dẫn + caption):** [Bổ sung đường dẫn và caption cho ảnh UI-01 đến UI-07, chụp từ lượt chạy với dữ liệu mẫu]

### Tích hợp API M2

Trạng thái hiện tại của mọi luồng: **thử nghiệm dữ liệu mẫu**. Đã viết sẵn hàm gọi API thật nhưng chưa chạy với backend. Chuyển giữa hai nguồn bằng biến `VITE_USE_MOCK`.

| Màn hình/luồng | Endpoint hoặc dữ liệu | Trạng thái tích hợp (API/thử nghiệm dữ liệu mẫu/chưa làm) | Vấn đề cần phối hợp |
|---|---|---|---|
| Căn hộ | `GET/POST /apartments`, `PUT /apartments/{id}`, `PATCH /apartments/{id}/deactivate` | Thử nghiệm dữ liệu mẫu | M2 ghi chưa chuẩn hóa mã lỗi 404/409 và phân quyền theo endpoint; giả định danh sách trả về mảng, chưa rõ phân trang; M2 xác nhận căn hộ đã ngừng có thể kích hoạt lại và dữ liệu có biến `active`; giao diện gửi cả `status` và `active` và chấp nhận cả hai khi đọc, chờ xác nhận ví dụ JSON và cách kích hoạt lại |
| Chủ sở hữu căn hộ | `GET /apartment-owners` (hoặc `GET /apartments/{id}/owners`), `POST /apartment-owners`, `PATCH /apartment-owners/{apartmentId}/{personId}/end` | Thử nghiệm dữ liệu mẫu | Chưa xác nhận `GET /apartment-owners` có trả toàn bộ không và cách gửi ngày khi kết thúc sở hữu (đang gửi `?activeTo=`); mỗi căn hộ chỉ có một chủ sở hữu hiện hành |
| Nhân khẩu | `GET /persons?q=`, `POST /persons`, `PATCH /persons/{id}/deactivate` | Thử nghiệm dữ liệu mẫu | Như trên |
| Hộ và cư dân của hộ | `GET/POST /households` (lọc `?apartmentId=`), `GET /households/{id}/residents`, `POST /household-residents`, kết thúc cư trú: `PATCH /household-residents/{householdId}/{personId}?activeFrom=&activeTo=` (M2 xác nhận, tham số truyền trên query) | Thử nghiệm dữ liệu mẫu | Cư dân của hộ không có thao tác ngừng hoạt động, chỉ có `activeFrom`/`activeTo`; khóa bản ghi gồm `householdId`, `personId`, `activeFrom`; người quay lại ở được thêm bằng bản ghi mới; endpoint ghi này chỉ cho `ADMIN`; chưa rõ một người có được đang ở hai hộ cùng lúc không; giá trị `relationship` nhập tự do, chưa thống nhất |
| Xe đăng ký | `GET/POST /vehicles`, `PUT /vehicles/{id}`, `PATCH /vehicles/{id}/deactivate` | Thử nghiệm dữ liệu mẫu | M2 ghi bộ lọc kết hợp còn lỗi nên giao diện lọc biển số ở phía client; `vehicleType` dùng `MOTORBIKE`/`CAR` theo M3 (giao diện chỉ cho chọn hai giá trị này); M2 cho nhập tự do nên cần xác nhận M2 có validate cùng giá trị |
| Chỉ số điện/nước | `GET/POST /meter-readings`, `PUT /meter-readings/{id}` | Thử nghiệm dữ liệu mẫu | M2 ghi còn thiếu kiểm tra `PER_USAGE` và chặn sửa kỳ đã đóng |
| Loại phí | `GET /fee-types` (M3) | Thử nghiệm dữ liệu mẫu | Các trường `code`, `name`, `unit` đã xác nhận khớp với giao diện (lọc điện/nước theo `code`, hiện `name` và `unit`) |
| Chọn kỳ khi nhập chỉ số (chỉ đọc danh sách kỳ, M4 không tạo hay quản lý kỳ thu) | Chưa có endpoint liệt kê kỳ; M3 có `POST /billing-periods` và `GET /billing-periods/{id}/summary` (thống kê tình trạng nộp, không dùng để chọn kỳ) | Thử nghiệm dữ liệu mẫu | Cần M2/M3 bổ sung endpoint trả `id`, tên kỳ, loại thu, khoảng ngày; chỉ số của M2 bắt buộc có `periodId` |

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

Môi trường: trình duyệt trên máy cá nhân, dữ liệu mẫu (`VITE_USE_MOCK=true`); kịch bản UI-07 dùng vai trò kế toán. Các kịch bản UI-01 đến UI-07 đã chạy và đạt kết quả mong đợi; UI-08 (chủ sở hữu, cột và bộ lọc) mới bổ sung, chưa chạy. Chưa chạy với API thật nên chưa có kết luận về tích hợp M2 (xem mục 6).

| ID | Luồng/kịch bản | Bước và điều kiện | Kết quả mong đợi | Kết quả thực tế | Pass/Fail/Chưa chạy | Bằng chứng |
|---|---|---|---|---|---|---|
| UI-01 | Tìm/xem danh sách căn hộ và cư dân | Mở tab Căn hộ, nhập từ khóa vào ô tìm; mở tab Cư dân, chọn một căn hộ có hộ và một căn hộ chưa có hộ | Bảng căn hộ lọc đúng theo từ khóa, từ khóa không khớp hiện thông báo rỗng; căn hộ có hộ hiện danh sách cư dân, căn hộ chưa có hộ hiện form tạo hộ | Đúng như mong đợi: danh sách căn hộ lọc theo từ khóa, từ khóa không khớp hiện thông báo rỗng; căn hộ có hộ hiện danh sách cư dân, căn hộ chưa có hộ hiện form tạo hộ. | Pass |  |
| UI-02 | Thêm/sửa dữ liệu cư dân và căn hộ | Thêm căn hộ hợp lệ, sửa căn hộ đó; thêm nhân khẩu, tạo hộ, thêm cư dân vào hộ | Bản ghi mới xuất hiện trong danh sách, thông tin sửa được lưu; mã căn hộ trùng bị báo lỗi | Đúng như mong đợi: căn hộ, nhân khẩu, hộ và cư dân mới xuất hiện trong danh sách, thông tin sửa được lưu; mã căn hộ trùng bị báo lỗi. | Pass |  |
| UI-03 | Đăng ký/tra cứu xe | Đăng ký xe cho căn hộ có hộ, tìm theo biển số, sửa loại xe, ngừng đăng ký; thử đăng ký trùng biển số | Xe hiển thị biển số đã chuẩn hóa, tìm đúng, sửa/ngừng thành công; biển số trùng bị từ chối với thông báo rõ ràng | Đúng như mong đợi: đăng ký, sửa, ngừng xe thành công, tìm theo biển số đúng; biển số trùng bị từ chối kèm thông báo. | Pass |  |
| UI-04 | Nhập chỉ số điện/nước hợp lệ | Chọn kỳ và loại điện, chọn căn hộ, nhập chỉ số mới lớn hơn hoặc bằng chỉ số cũ, lưu | Chỉ số cũ được gợi ý từ kỳ trước, hiện lượng tiêu thụ, lưu thành công và bảng cập nhật | Đúng như mong đợi: chỉ số cũ được gợi ý, hiện lượng tiêu thụ, lưu thành công và bảng cập nhật. | Pass |  |
| UI-05 | Hiển thị lỗi/validate khi nhập không hợp lệ | Để trống mã căn hộ, tòa hoặc tầng, diện tích 0, chỉ số mới nhỏ hơn chỉ số cũ, nhập trùng kỳ, biển số sai định dạng | Thông báo lỗi hiện dưới đúng ô, không gửi yêu cầu lưu; lỗi từ server hiện trong form | Đúng như mong đợi: ô nhập sai hiện lỗi đúng chỗ và không gửi yêu cầu lưu; lỗi trùng kỳ, trùng biển số hiện trong form. | Pass |  |
| UI-06 | Kết thúc cư trú và chuyển căn hộ | Ở tab Cư dân, kết thúc cư trú một người; chuyển một người sang căn hộ đã có hộ; thử chuyển sang căn hộ chưa có hộ; thử thêm lại người đang ở trong hộ | Người được kết thúc có ngày kết thúc và không còn nút kết thúc; người chuyển xuất hiện ở hộ mới với quan hệ đã nhập; căn hộ chưa có hộ báo lỗi và không đổi dữ liệu; người đang ở bị làm mờ trong ô chọn | Đúng như mong đợi: kết thúc cư trú và chuyển căn hộ hoạt động; căn hộ chưa có hộ báo lỗi và không đổi dữ liệu; người đang ở bị làm mờ trong ô chọn. | Pass |  |
| UI-07 | Phân quyền của kế toán (chỉ xem, trừ chỉ số điện/nước) | Đăng nhập bằng tài khoản kế toán (hoặc dữ liệu mẫu với `VITE_MOCK_ROLE=ACCOUNTANT`), mở lần lượt 4 tab, thử nhập và sửa một chỉ số | Xem được danh sách ở cả 4 tab; ở Căn hộ, Cư dân, Xe đăng ký không thấy nút thêm, sửa, ngừng, kết thúc cư trú; ở Chỉ số điện/nước vẫn thấy và dùng được nút nhập, sửa chỉ số; vai trò hiển thị là Kế toán | Đúng như mong đợi: kế toán chỉ xem ở Căn hộ, Cư dân, Xe đăng ký; vẫn nhập và sửa được chỉ số ở tab Chỉ số điện/nước. | Pass |  |
| UI-08 | Chủ sở hữu căn hộ, các cột và bộ lọc danh sách căn hộ | Ở tab Căn hộ: lọc theo tòa và trạng thái; mở panel Chủ sở hữu của căn hộ có chủ, kết thúc sở hữu rồi thêm người khác; thử thêm chủ khi căn hộ đã có chủ | Cột Chủ sở hữu, Hộ hiện tại, Số cư dân hiển thị đúng, bộ lọc thu hẹp danh sách; đổi chủ thành công và lịch sử giữ cả hai người; căn hộ đã có chủ không có form thêm |  | Chưa chạy |  |

## 5. Blocker và phối hợp

| Ngày | Phụ thuộc (API/schema/wireframe) | Module/người cần phối hợp | Nội dung cần thống nhất | Trạng thái |
|---|---|---|---|---|
|  | Endpoint liệt kê kỳ thu (hiện M3 chỉ có tạo kỳ và thống kê `summary`) và cấu trúc kỳ thu | M2, M3 | Bổ sung `GET /billing-periods` trả `id`, tên kỳ, loại thu, từ ngày, đến ngày để chọn kỳ khi nhập chỉ số; kỳ có gắn với loại phí không | Chưa xác nhận |
|  | Các trường của `GET /fee-types` (`code`, `name`, `unit`) | M3 | Tên và kiểu trường để lọc loại điện/nước và hiển thị đơn vị: `code`, `name`, `unit` | Đã xác nhận |
|  | Giá trị `vehicleType` | M2, M3 | Giao diện dùng `MOTORBIKE`/`CAR` theo M3; M2 cho nhập tự do nên cần xác nhận M2 có validate cùng giá trị | Chưa xác nhận |
|  | Định dạng lỗi validate và mã `404`/`409` | M2 | Có trả lỗi theo từng trường không, để gắn thông báo vào đúng ô | Chưa xác nhận |
|  | Phân quyền `ADMIN`/`ACCOUNTANT` theo endpoint | M1, M2 | Kế toán chỉ có quyền xem, riêng chỉ số điện/nước được nhập và sửa (theo xác nhận của nhóm), nên endpoint ghi `meter-readings` phải cho cả `ADMIN` và `ACCOUNTANT`; một số endpoint ghi (ví dụ ngừng nhân khẩu, kết thúc cư trú) đã chỉ cho `ADMIN`; cần M2 áp dụng cho tất cả endpoint ghi | Đã xác nhận quy tắc; chờ M2 hoàn thiện ở server |
|  | Cách kết thúc cư trú của cư dân trong hộ | M2 | Dùng `PATCH` với tham số query `activeFrom` (bắt buộc), `activeTo`, `relationship`; không có ngừng hoạt động cho cư dân của hộ | Đã xác nhận (M2 phản hồi) |
|  | `GET /apartment-owners` lấy toàn bộ và cách kết thúc sở hữu | M2 | Có endpoint lấy tất cả chủ sở hữu không; `PATCH .../end` nhận ngày kết thúc qua tham số nào | Chưa xác nhận |
|  | Bàn giao backend chạy cục bộ và tài khoản đăng nhập dev | M1, M2 | Nhánh/repo, cổng, tài khoản thử, dữ liệu mẫu ban đầu | Chưa xác nhận |

## 6. Tích hợp, review và phần còn lại

- **Luồng đã kết nối API M2 / phần đang dùng dữ liệu mẫu:** Chưa có luồng nào chạy với API thật. Toàn bộ 4 màn hình (căn hộ, cư dân, xe, chỉ số điện/nước) đang dùng dữ liệu mẫu và đã chạy test UI-01 đến UI-07 với dữ liệu mẫu (đạt); hàm gọi API thật đã viết sẵn theo báo cáo M2 và M3 nhưng chưa kiểm chứng với backend.
- **Review đã nhận/thực hiện và thay đổi sau review:** Chưa có.
- **Việc còn lại, người phụ trách và hạn:**
  - Chèn screenshot đánh số hình cho UI-01 đến UI-07 vào báo cáo (người phụ trách: [Họ tên]; hạn: chưa xác nhận).
  - Chạy thử UI-08 (chủ sở hữu, cột và bộ lọc mới) và ghi kết quả vào mục 4 (người phụ trách: [Họ tên]; hạn: chưa xác nhận).
  - Chạy backend cục bộ và nối API thật, đối chiếu cấu trúc response với kiểu dữ liệu trong giao diện và chạy lại UI-01 đến UI-07 (người phụ trách: [Họ tên]; hạn: chưa xác nhận).
  - Thống nhất với M2/M3 các điểm ở mục 5 (người phụ trách: [Họ tên]; hạn: chưa xác nhận).
  - Đối chiếu giao diện với wireframe T03 và thống nhất các khác biệt đã nêu ở mục 2 (người phụ trách: [Họ tên]; hạn: chưa xác nhận).
- **Giới hạn UI đã biết:**
  - Dữ liệu mẫu nằm trong bộ nhớ nên mất khi tải lại trang.
  - Kết quả Pass ở mục 4 chỉ áp dụng cho lượt chạy với dữ liệu mẫu, chưa kiểm chứng với API thật.
  - Giả định các API danh sách trả về mảng đầy đủ, chưa có phân trang.
  - Tìm căn hộ và biển số xe thực hiện ở phía giao diện nên chỉ phù hợp với lượng dữ liệu nhỏ.
  - Các cột chủ sở hữu, hộ hiện tại, số cư dân cần nhiều yêu cầu (một yêu cầu cho mỗi hộ đang hoạt động) nên chỉ phù hợp với số lượng căn hộ nhỏ.
  - Việc ẩn nút theo vai trò chỉ để thuận tiện; quyền thật vẫn do server kiểm soát. Chưa chặn sửa chỉ số của kỳ đã đóng (phụ thuộc M2).
  - Chuyển căn hộ gồm hai bước (kết thúc ở hộ cũ rồi thêm vào hộ mới); nếu bước hai lỗi thì dữ liệu ở trạng thái dở dang và phải thêm thủ công.
  - Chưa kiểm tra người đang ở một căn hộ khác khi thêm cư dân mới (phụ thuộc luật của server).
  - Gợi ý chỉ số cũ giả định mã kỳ tăng dần theo thời gian.
- **Bài học kinh nghiệm / tổng kết cá nhân:** [Bản nháp, hãy sửa theo trải nghiệm của bạn] Tách lớp gọi API thành một giao diện chung (`ManagementApi`) với hai bản cài đặt, dữ liệu mẫu và API thật, giúp làm giao diện song song khi backend chưa sẵn sàng mà không phải sửa lại các màn hình khi nối API. Cần chốt sớm hợp đồng dữ liệu với M2 và M3 (đặc biệt là kỳ thu và loại phí) để tránh phải sửa kiểu dữ liệu về sau.