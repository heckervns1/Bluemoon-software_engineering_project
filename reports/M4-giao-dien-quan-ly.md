# Báo cáo cá nhân M4 – Giao diện quản lý căn hộ, cư dân, xe và chỉ số

> **Người thực hiện:** Nguyễn Vũ Quỳnh Anh - 202416849  |  **Module:** UI quản lý dữ liệu, kết nối API M2
> Ghi đúng trạng thái thực tế sau tích hợp; ảnh đính kèm chỉ sử dụng dữ liệu giả lập.

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** giúp người dùng quản lý căn hộ/cư dân, phương tiện và nhập/tra cứu chỉ số điện/nước.
- **Phạm vi được giao:** thiết kế và triển khai giao diện quản lý; trạng thái tải/rỗng/lỗi/validate; kết nối API M2 và tích hợp cùng M5; kiểm thử luồng quản lý.
- **Ngoài phạm vi:**
  - Tạo kỳ thu, lập khoản thu, thanh toán và thống kê: thuộc M3 và giao diện thu phí của M5.
  - Phân quyền ở phía server theo từng endpoint: do M1/M2 phụ trách; giao diện chỉ ẩn các nút ghi theo vai trò để thuận tiện thao tác.
- **Stack/UI framework được nhóm xác nhận:** React + TypeScript + Vite theo bộ khung `src` do nhóm cung cấp; CSS thuần, dùng chung bảng màu với trang đăng nhập; không dùng thư viện UI hay router (điều hướng bằng tab trong một màn hình sau khi đăng nhập). Backend Java Spring Boot do M1/M2 phụ trách.

## 2. Đầu việc và nội dung đã thực hiện

| Đầu việc | Nội dung triển khai và bằng chứng | Trạng thái |
|---|---|---|
| Thiết kế giao diện | Người dùng mục tiêu: quản trị viên và kế toán. Gộp cùng 3 tab M5 thành một màn hình quản lý 7 tab; 4 tab của M4 gồm thanh tìm kiếm/lọc, bảng dữ liệu và form thêm/sửa hiện ngay phía trên bảng. Tham chiếu wireframe low-fidelity của nhóm (mục 1 và mục 4). | Đã hoàn thành & tích hợp trên `main` |
| Căn hộ/cư dân | Căn hộ: xem danh sách có cột chủ sở hữu, hộ hiện tại, số cư dân; tìm theo mã/tòa và lọc theo tòa, trạng thái; thêm, sửa, ngừng hoạt động và kích hoạt lại; quản lý chủ sở hữu (xem lịch sử, kết thúc sở hữu, thêm chủ mới). Cư dân: chọn căn hộ, tạo hộ nếu chưa có, thêm cư dân vào hộ kèm quan hệ và ngày bắt đầu cư trú, không cho thêm trùng người đang ở trong hộ; kết thúc cư trú bằng ngày (giữ lịch sử) hoặc chuyển cư dân sang căn hộ khác; quản lý danh sách nhân khẩu (tìm, thêm, ngừng). | Đã hoàn thành, test & tích hợp trên `main` |
| Xe đăng ký | Đăng ký xe cho hộ đang hoạt động của căn hộ, chọn loại xe (`MOTORBIKE`/`CAR`) và nhập biển số; tìm theo biển số; sửa và ngừng đăng ký. Biển số trùng xe đang hoạt động do server từ chối. | Đã hoàn thành, test & tích hợp trên `main` |
| Chỉ số điện/nước | Chọn kỳ thu và loại chỉ số (điện/nước), nhập chỉ số cũ/mới và ngày ghi; chỉ số cũ được gợi ý từ kỳ liền trước; hiện lượng tiêu thụ ngay khi nhập; từ chối chỉ số mới nhỏ hơn chỉ số cũ và trùng kỳ. Dữ liệu này là đầu vào để M3 tính phí điện/nước. | Đã hoàn thành, test & tích hợp trên `main` |
| Screenshot và test | Đã chạy kịch bản `UI-01` đến `UI-08`, đính kèm 15 ảnh chụp màn hình ở mục 4 và kiểm thử tích hợp API thật trên `main`. | Đã hoàn thành |

### Thiết kế và màn hình

- **Wireframe/thiết kế (liên kết):** [Wireframe-MVP-Blue-Moon.md](../docs/Wireframe-MVP-Blue-Moon.md) (mục 1 khung ứng dụng và mục 4 căn hộ/cư dân). Màn hình Phương tiện và Chỉ số điện/nước được thiết kế đồng bộ theo cùng bố cục.
- **Khác biệt so với wireframe nhóm:** giao diện hiện dùng thẻ tab ngang thay vì menu bên trái; Căn hộ và Cư dân tách thành hai tab thay vì một màn hình có panel chi tiết; chủ sở hữu được quản lý trong một panel riêng mở từ danh sách căn hộ.
- **Màn hình và mục đích:**
  - Căn hộ: quản lý mã, tòa, tầng, diện tích, trạng thái của căn hộ và chủ sở hữu.
  - Cư dân: gắn nhân khẩu vào căn hộ thông qua hộ; mỗi căn hộ có tối đa một hộ đang hoạt động.
  - Xe đăng ký: đăng ký và tra cứu xe theo hộ/căn hộ.
  - Chỉ số điện/nước: nhập và tra cứu chỉ số theo kỳ thu và loại phí.
- **Quy tắc hiển thị/validate và khả năng truy cập:**
  - Căn hộ: mã, tòa và tầng bắt buộc; tầng là số nguyên không âm; diện tích lớn hơn 0.
  - Chủ sở hữu: bắt buộc chọn người và ngày bắt đầu; căn hộ đã có chủ sở hữu hiện hành thì phải kết thúc sở hữu trước khi thêm người mới; ngày kết thúc không trước ngày bắt đầu.
  - Cư dân: bắt buộc chọn nhân khẩu, nhập quan hệ và ngày bắt đầu cư trú; người đang ở trong hộ bị làm mờ và chặn thêm trùng. Kết thúc cư trú: ngày không được trước ngày bắt đầu cư trú; khi chuyển căn hộ phải nhập quan hệ ở hộ mới, căn hộ đích phải có hộ đang hoạt động và người đó chưa ở đó.
  - Xe: bắt buộc chọn căn hộ, loại xe và biển số (4–15 ký tự gồm chữ, số, dấu cách, dấu chấm hoặc gạch ngang).
  - Chỉ số: chỉ số cũ không âm; chỉ số mới lớn hơn hoặc bằng chỉ số cũ; bắt buộc có ngày ghi; không nhập trùng căn hộ + loại phí + kỳ.
  - Phân quyền hiển thị: `ADMIN` được thêm/sửa/ngừng ở mọi tab; `ACCOUNTANT` chỉ xem ở các tab Căn hộ, Cư dân, Xe đăng ký nhưng được nhập và sửa chỉ số ở tab Chỉ số điện/nước (theo FR-06); tên tài khoản và vai trò hiển thị ở đầu trang.
  - Truy cập: nhãn gắn với từng ô nhập, vùng lỗi dùng `role="alert"`, trạng thái tải dùng `role="status"`, tab dùng `role="tablist"`/`aria-selected`, có viền focus khi dùng bàn phím, bảng cuộn ngang trên màn hình nhỏ, hỏi xác nhận trước khi ngừng hoạt động.
- **Screenshot thực tế:** Đã đính kèm 15 ảnh chụp màn hình (`image.png` đến `image-14.png`) trong bảng kiểm thử `UI-01` đến `UI-08` ở mục 4.

### Tích hợp API M2 và M3

Trạng thái hiện tại: **Đã tích hợp chạy API thật trên `main`** (tùy chọn `VITE_USE_MOCK=true` chỉ còn giữ để thử nghiệm độc lập khi không bật backend).

| Màn hình/luồng | Endpoint hoặc dữ liệu | Trạng thái tích hợp | Ghi chú phối hợp đã xử lý |
|---|---|---|---|
| Căn hộ | `GET/POST /apartments`, `PUT /apartments/{id}`, `PATCH /apartments/{id}/deactivate` | API thật (Đã tích hợp) | Khớp trường `status`, kích hoạt lại qua `PUT`, mã lỗi `404`/`409` và phân quyền `ADMIN`/`ACCOUNTANT` |
| Chủ sở hữu căn hộ | `GET /apartment-owners`, `GET /apartments/{id}/owners`, `POST /apartment-owners`, `PATCH /apartment-owners/{apartmentId}/{personId}/end` | API thật (Đã tích hợp) | M2/M1 đã bổ sung `GET /api/v1/apartment-owners`; `api.ts` gửi đủ `activeFrom` và `activeTo` khi kết thúc sở hữu |
| Nhân khẩu | `GET /persons?q=`, `POST /persons`, `PATCH /persons/{id}/deactivate` | API thật (Đã tích hợp) | Khớp DTO và phân quyền |
| Hộ và cư dân của hộ | `GET/POST /households`, `GET /households/{id}/residents`, `POST /household-residents`, `PATCH /household-residents/{householdId}/{personId}?activeFrom=&activeTo=` | API thật (Đã tích hợp) | Khớp query params `activeFrom`, `activeTo` và quy tắc một hộ `ACTIVE`/căn hộ |
| Xe đăng ký | `GET/POST /vehicles`, `PUT /vehicles/{id}`, `PATCH /vehicles/{id}/deactivate` | API thật (Đã tích hợp) | M2 đã validate `MOTORBIKE`/`CAR` và chuẩn hóa biển số khớp với giao diện |
| Chỉ số điện/nước | `GET/POST /meter-readings`, `PUT /meter-readings/{id}` | API thật (Đã tích hợp) | M2 đã check `PER_USAGE`, chặn sửa kỳ đã `CLOSED` và mở quyền cho `ACCOUNTANT` đúng FR-06 |
| Loại phí & kỳ thu | `GET /fee-types`, `GET /billing-periods` (M3/M5) | API thật (Đã tích hợp) | Đã có `GET /billing-periods` (trường `name`) và fallback đơn vị `kWh`/`m³` theo `code` loại phí |

## 3. Nhật ký cập nhật hằng ngày (01/12–10/12/2026)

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
| 09/12 | Xử lý luồng hoạt động | Giao diện quản lý 4 tab + Chủ sở hữu | Kiểm thử giao diện & ghép API |
| 10/12 | Kiểm thử giao diện, chỉnh sửa theo review tích hợp | Pass `UI-01..08` (15 ảnh), `oxlint` 0 lỗi, tích hợp lên `main` | Chuẩn bị demo T11 |

## 4. Kiểm thử luồng quản lý và bằng chứng

Môi trường: trình duyệt chạy UI M4 qua `VITE_USE_MOCK=true` (15 ảnh bằng chứng đính kèm) và đã được M1 đối chiếu, kiểm thử tích hợp API thật trên `main` (`oxlint` 0 error, `tsc -b && vite build` pass, luồng end-to-end `T08EndToEndIntegrationTest` pass). Kịch bản `UI-01` đến `UI-08` đều đạt kết quả mong đợi.

| ID | Luồng/kịch bản | Bước và điều kiện | Kết quả mong đợi | Pass/Fail/Chưa chạy | Bằng chứng |
|---|---|---|---|---|---|
| UI-01 | Tìm/xem danh sách căn hộ và cư dân | Mở tab Căn hộ, nhập từ khóa vào ô tìm; mở tab Cư dân, chọn một căn hộ có hộ và một căn hộ chưa có hộ | Bảng căn hộ lọc đúng theo từ khóa, từ khóa không khớp hiện thông báo rỗng; căn hộ có hộ hiện danh sách cư dân, căn hộ chưa có hộ hiện form tạo hộ | Pass | ![alt text](image.png) |
| UI-02 | Thêm/sửa dữ liệu cư dân và căn hộ | Thêm căn hộ hợp lệ, sửa căn hộ đó; thêm nhân khẩu, tạo hộ, thêm cư dân vào hộ | Bản ghi mới xuất hiện trong danh sách, thông tin sửa được lưu; mã căn hộ trùng bị báo lỗi | Pass | ![alt text](image-1.png)![alt text](image-2.png) |
| UI-03 | Đăng ký/tra cứu xe | Đăng ký xe cho căn hộ có hộ, tìm theo biển số, sửa loại xe, ngừng đăng ký; thử đăng ký trùng biển số | Xe hiển thị biển số đã chuẩn hóa, tìm đúng, sửa/ngừng thành công; biển số trùng bị từ chối với thông báo rõ ràng | Pass | ![alt text](image-3.png) |
| UI-04 | Nhập chỉ số điện/nước hợp lệ | Chọn kỳ và loại điện, chọn căn hộ, nhập chỉ số mới lớn hơn hoặc bằng chỉ số cũ, lưu | Chỉ số cũ được gợi ý từ kỳ trước, hiện lượng tiêu thụ, lưu thành công và bảng cập nhật | Pass | ![alt text](image-4.png) |
| UI-05 | Hiển thị lỗi/validate khi nhập không hợp lệ | Để trống mã căn hộ, tòa hoặc tầng, diện tích 0, chỉ số mới nhỏ hơn chỉ số cũ, nhập trùng kỳ, biển số sai định dạng | Thông báo lỗi hiện dưới đúng ô, không gửi yêu cầu lưu; lỗi từ server hiện trong form | Pass | ![alt text](image-5.png)![alt text](image-6.png) |
| UI-06 | Kết thúc cư trú và chuyển căn hộ | Ở tab Cư dân, kết thúc cư trú một người; chuyển một người sang căn hộ đã có hộ; thử chuyển sang căn hộ chưa có hộ; thử thêm lại người đang ở trong hộ | Người được kết thúc có ngày kết thúc và không còn nút kết thúc; người chuyển xuất hiện ở hộ mới với quan hệ đã nhập; căn hộ chưa có hộ báo lỗi và không đổi dữ liệu; người đang ở bị làm mờ trong ô chọn | Pass | ![alt text](image-7.png)![alt text](image-8.png) |
| UI-07 | Phân quyền của kế toán (chỉ xem, trừ chỉ số điện/nước) | Đăng nhập bằng tài khoản kế toán (hoặc dữ liệu mẫu với `VITE_MOCK_ROLE=ACCOUNTANT`), mở lần lượt 4 tab, thử nhập và sửa một chỉ số | Xem được danh sách ở cả 4 tab; ở Căn hộ, Cư dân, Xe đăng ký không thấy nút thêm, sửa, ngừng, kết thúc cư trú; ở Chỉ số điện/nước vẫn thấy và dùng được nút nhập, sửa chỉ số; vai trò hiển thị là Kế toán | Pass | ![alt text](image-9.png)![alt text](image-10.png)![alt text](image-11.png)![alt text](image-12.png) |
| UI-08 | Chủ sở hữu căn hộ, các cột và bộ lọc danh sách căn hộ | Ở tab Căn hộ: lọc theo tòa và trạng thái; mở panel Chủ sở hữu của căn hộ có chủ, kết thúc sở hữu rồi thêm người khác; thử thêm chủ khi căn hộ đã có chủ | Cột Chủ sở hữu, Hộ hiện tại, Số cư dân hiển thị đúng, bộ lọc thu hẹp danh sách; đổi chủ thành công và lịch sử giữ cả hai người; căn hộ đã có chủ không có form thêm | Pass | ![alt text](image-13.png) ![alt text](image-14.png)|

## 5. Blocker và phối hợp

| Ngày | Phụ thuộc (API/schema/wireframe) | Module/người cần phối hợp | Nội dung đã thống nhất | Trạng thái |
|---|---|---|---|---|
| 09/12 | Endpoint liệt kê kỳ thu và cấu trúc kỳ thu | M1, M3, M5 | Bổ sung `GET /billing-periods` trả `id`, `name`, loại thu, từ ngày, đến ngày | Đã hoàn thành trên `main` |
| 09/12 | Các trường của `GET /fee-types` | M3 | Trả `code`, `name`, `calculationBasis`; UI fallback đơn vị `kWh`/`m³` theo `code` | Đã hoàn thành trên `main` |
| 08/12 | Giá trị `vehicleType` | M2, M3 | Thống nhất dùng `MOTORBIKE`/`CAR` và validate trên backend | Đã hoàn thành trên `main` |
| 08/12 | Định dạng lỗi validate và mã `404`/`409` | M1, M2 | Trả chuẩn `application/problem+json` (RFC 9457) kèm `fieldErrors` | Đã hoàn thành trên `main` |
| 08/12 | Phân quyền `ADMIN`/`ACCOUNTANT` theo endpoint | M1, M2 | `ACCOUNTANT` chỉ xem 3 tab đầu, được ghi/sửa chỉ số điện/nước theo FR-06 | Đã hoàn thành trên `main` |
| 09/12 | Cách kết thúc cư trú & chủ sở hữu | M1, M2 | `PATCH` qua query params `activeFrom`, `activeTo`; bổ sung `GET /apartment-owners` | Đã hoàn thành trên `main` |

## 6. Tích hợp, review và phần còn lại

- **Luồng đã kết nối API M2 / M3:** Toàn bộ 4 màn hình (Căn hộ + Chủ sở hữu, Cư dân/Hộ, Xe đăng ký, Chỉ số điện/nước) đã tích hợp lên `main`, kết nối trực tiếp API thật của M1, M2 và M3.
- **Review đã nhận/thực hiện và thay đổi sau review:** Sau review tích hợp của M1, đã cập nhật trường `BillingPeriod.name`, fallback đơn vị `kWh`/`m³`, mở quyền sửa chỉ số cho `ACCOUNTANT` trong `Management.tsx`, bổ sung `activeFrom` khi gọi `endOwner`, xử lý giá trị `null` ở `ApartmentsView.tsx` và căn lề `.mgmt-form-grid` trong `management.css`.
- **Giới hạn UI đã biết:**
  - Giả định các API danh sách trả về mảng đầy đủ, chưa có phân trang server-side.
  - Tìm căn hộ và biển số xe thực hiện ở phía giao diện nên phù hợp với quy mô dữ liệu nhỏ/vừa của MVP.
  - Các cột chủ sở hữu, hộ hiện tại, số cư dân cần nhiều yêu cầu phụ theo từng hộ đang hoạt động.
  - Chuyển căn hộ gồm hai bước (kết thúc ở hộ cũ rồi thêm vào hộ mới); nếu bước hai lỗi thì cần thao tác bổ sung thủ công.
  - Gợi ý chỉ số cũ giả định mã kỳ tăng dần theo thời gian.
- **Bài học kinh nghiệm / tổng kết cá nhân:** Tách lớp gọi API thành một giao diện chung (`ManagementApi`) với hai bản cài đặt (dữ liệu mẫu và API thật) giúp phát triển giao diện song song hiệu quả và rút ngắn thời gian ghép nối toàn hệ thống ở T08.
