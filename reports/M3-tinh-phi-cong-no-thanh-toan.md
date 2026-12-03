# Báo cáo cá nhân M3 – Tính phí, công nợ và thanh toán

> **Người thực hiện:** ____________________  |  **Module:** Engine khoản thu, công nợ và API ghi nhận thanh toán
> **Cập nhật quyết định PO T03: 03/12/2026.** Các quy tắc dưới đây là quyết định cho MVP/demo, không đồng nghĩa đã triển khai hoặc là biểu phí chính thức. Không bịa kết quả test.

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** chuyển các quy tắc thu được xác nhận thành số tiền phải nộp, số dư/công nợ và lịch sử thanh toán có thể kiểm tra.
- **Phạm vi được giao:** phí vệ sinh năm theo người; phí demo theo diện tích/xe; phí điện/nước theo chỉ số và đơn giá cấu hình; khoản đóng góp; tạo công nợ; thanh toán đúng số dư qua một QR và kế toán xác nhận thủ công.
- **Không chấp nhận:** thanh toán một phần, thiếu tiền hoặc trả thừa. Không có tích hợp ngân hàng/tự động đối soát trong MVP.
- **Còn chờ:** ranh giới năm tính phí; QR đích/tài khoản và reference; xử lý khoản chuyển sai số tiền; một QR thanh toán một hay nhiều khoản; quy trình/quyền đảo giao dịch sai và audit log; biểu giá/đơn vị điện nước.
- **Stack/công nghệ được nhóm xác nhận:** ____________________ (chưa chốt thì ghi “Chưa xác nhận”).

## 2. Quy tắc nghiệp vụ và đầu việc

| Loại khoản thu | Cách tính / dữ liệu cần có | Giá trị kế hoạch | Xác nhận của nhóm / trạng thái |
|---|---|---|---|
| Vệ sinh | Số người × 6.000đ/tháng × 12; thu một lần/năm, không prorata | 72.000đ/người/năm; người mới đến tính ở đợt ngày 28, người chuyển đi tính ngay; tối đa một lần/người/năm tính phí | PO xác nhận 03/12; ranh giới năm tính phí còn mở |
| Dịch vụ | Diện tích căn hộ × đơn giá theo tháng | 10.000đ/m²/tháng | PO duyệt làm giá demo 03/12; không phải biểu phí chính thức |
| Quản lý | Diện tích căn hộ × đơn giá theo tháng | 7.000đ/m²/tháng | PO duyệt làm giá demo 03/12; không phải biểu phí chính thức |
| Gửi xe | Số lượng theo loại xe × đơn giá theo tháng | Xe máy 70.000đ/xe/tháng; ô tô 1.200.000đ/xe/tháng | PO duyệt làm giá demo 03/12; không phải biểu phí chính thức |
| Điện/nước | (Chỉ số mới − chỉ số trước) × đơn giá cùng đơn vị | Đơn giá cấu hình theo kỳ; không hard-code hay coi là biểu giá chính thức | Công thức được xác nhận; đơn giá/đơn vị cụ thể còn chờ cấu hình |
| Đóng góp | Số tiền/đợt do kế toán nhập theo quy tắc nhóm chốt | Không mặc định bắt buộc/định kỳ | Chưa xác nhận |

Các mức dịch vụ/quản lý/xe được PO xác nhận chỉ để demo. Điện/nước tính theo lượng tiêu thụ nhân đơn giá cấu hình đúng đơn vị (ví dụ kWh hoặc m³); phải có chỉ số và đơn giá hợp lệ trước khi lập. Với phí vệ sinh, kiểm tra đã có charge cho người đó trong năm tính phí chưa, kể cả khi chuyển căn hộ/hộ. **Cần ghi trong phần báo cáo:** kỳ áp dụng; xử lý thiếu dữ liệu, số âm, đổi công-tơ; quy tắc làm tròn; cách cập nhật số dư. Không ghi kết quả test trước khi chạy.

### Công thức và giả định đã xác nhận

- **Quy tắc đã chốt:** vệ sinh 72.000đ/người/năm, đủ năm khi chuyển đến/chuyển đi, không prorata, một lần/người/năm; dịch vụ 10.000đ/m²/tháng; quản lý 7.000đ/m²/tháng; xe máy 70.000đ/xe/tháng; ô tô 1.200.000đ/xe/tháng (các mức diện tích/xe là giá demo).
- **Điện/nước:** (chỉ số mới − chỉ số trước) × đơn giá cấu hình cùng đơn vị.
- **Cách tạo khoản phải thu/công nợ:** ______________________________________________
- **Thanh toán:** một QR; số chuyển phải đúng bằng số dư; không trả thiếu/thừa/một phần; kế toán xác nhận thủ công.
- **Chính sách đơn vị tiền tệ/làm tròn:** ____________________________________________
- **Quyết định còn chờ:** năm tính phí; QR đích/reference; nhiều charge trên một lần chuyển; đảo/điều chỉnh và quyền; biểu giá cụ thể.

### Use Case / Activity

- **Use Case chính:** tác nhân, tiền điều kiện, luồng chính, luồng thay thế/lỗi và hậu điều kiện:
  Kế toán lập kỳ → hệ thống tính phí vệ sinh/dịch vụ/quản lý/xe/tiện ích theo rule và lưu snapshot → người nộp chuyển đúng số dư qua QR duy nhất → kế toán kiểm tra và xác nhận thủ công. Số thiếu/thừa hoặc phương thức khác không được xác nhận.
- **Activity Diagram (liên kết/ảnh):** _______________________________________________
- **Liên kết API, schema đầu vào và bên sử dụng:** ____________________________________

## 3. Nhật ký cập nhật hằng ngày (01/12–10/12/2026)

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

## 4. Kiểm thử công thức, số dư và bằng chứng

Ghi đầu vào, kết quả kỳ vọng dựa trên quy tắc đã chốt, kết quả thực tế từ lần chạy và bằng chứng. Nếu đơn giá chưa chốt, ghi “Chờ xác nhận”, không ghi Pass.

| ID | Tình huống | Đầu vào/rule đã xác nhận | Kết quả mong đợi | Kết quả thực tế | Pass/Fail/Chờ xác nhận/Chưa chạy | Bằng chứng |
|---|---|---|---|---|---|---|
| FEE-01 | Tính phí vệ sinh đủ năm; không prorata khi chuyển đến/đi; không trùng cùng người/năm | 72.000đ/người/năm; người mới đến ở đợt ngày 28, người chuyển đi tính ngay |  |  | Chưa chạy |  |
| FEE-02 | Tính phí theo diện tích | 10.000đ/m²/tháng dịch vụ; 7.000đ/m²/tháng quản lý (giá demo) |  |  | Chưa chạy |  |
| FEE-03 | Tính phí theo số lượng/loại xe | 70.000đ/xe máy/tháng; 1.200.000đ/ô tô/tháng (giá demo) |  |  | Chưa chạy |  |
| FEE-04 | Tính điện/nước từ hai chỉ số và đơn giá cùng đơn vị | (mới − trước) × đơn giá đã cấu hình |  |  | Chờ cấu hình đơn giá |  |
| FEE-05 | Tính khoản đóng góp được nhập |  |  |  | Chưa chạy |  |
| PAY-01 | Xác nhận chuyển QR đúng toàn bộ số dư, kế toán ghi nhận thủ công | Một QR; số tiền đúng chính xác toàn bộ số dư |  |  | Chưa chạy |  |
| PAY-02 | Từ chối thiếu tiền, trả thừa, trả một phần hoặc phương thức khác | Số tiền khác số dư chính xác hoặc phương thức khác QR duy nhất |  |  | Chưa chạy |  |
| PAY-03 | Không thu phí vệ sinh trùng khi người chuyển hộ/căn hộ trong cùng năm | Một bản ghi cho mỗi người + loại phí + năm tính phí |  |  | Chưa chạy |  |

## 5. Blocker và phụ thuộc

| Ngày | Blocker/quyết định cần có | Phụ thuộc (M1/M2/M5 hoặc task) | Người cần phản hồi | Trạng thái |
|---|---|---|---|---|
|  |  |  |  |  |

## 6. Tích hợp, review và phần còn lại

- **API/logic đã bàn giao cho M1/M5:** ______________________________________________
- **Review đã nhận/thực hiện và sửa đổi:** ___________________________________________
- **Việc còn lại, người phụ trách và hạn:** __________________________________________
- **Giới hạn hiện tại:** QR đích chưa cấu hình, xác nhận chuyển khoản thủ công, không có tự động đối soát; luồng nghiệp vụ chưa triển khai/kiểm thử.
- **Bài học kinh nghiệm / tổng kết cá nhân:** _________________________________________
