# Báo cáo cá nhân M3 – Tính phí, công nợ và thanh toán

> **Người thực hiện:** ____________________  |  **Module:** Engine khoản thu, công nợ và API ghi nhận thanh toán
> Chỉ cập nhật file M3 của bạn. Slide môn học nêu mức vệ sinh 6.000đ/người/tháng, thu một lần/năm. Các mức phí diện tích/xe dưới đây là giả định demo trong kế hoạch, chưa có xác nhận PO/nhóm và không phải biểu phí chính thức. Không bịa kết quả test.

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** chuyển các quy tắc thu được xác nhận thành số tiền phải nộp, số dư/công nợ và lịch sử thanh toán có thể kiểm tra.
- **Phạm vi được giao:** phí theo người, diện tích, phương tiện, điện/nước; khoản đóng góp; tạo công nợ/đợt thu; API ghi nhận thanh toán; test công thức và số dư.
- **Ngoài phạm vi hoặc chưa xác nhận:** tích hợp cổng thanh toán/QR, chính sách làm tròn, phân bổ khoản nộp thiếu/thừa: ____________________.
- **Stack/công nghệ được nhóm xác nhận:** ____________________ (chưa chốt thì ghi “Chưa xác nhận”).

## 2. Quy tắc nghiệp vụ và đầu việc

| Loại khoản thu | Cách tính / dữ liệu cần có | Giá trị kế hoạch | Xác nhận của nhóm / trạng thái |
|---|---|---|---|
| Vệ sinh | Số người × mức theo người × 12 tháng; thu một lần mỗi năm | 6.000đ/người/tháng = 72.000đ/người/năm nếu đủ 12 tháng | Slide môn học PDF p.6; ngày chốt số người còn chờ PO |
| Dịch vụ | Diện tích căn hộ × mức phí theo tháng | 10.000đ/m²/tháng (giả định demo trong kế hoạch) | Chờ PO/nhóm xác nhận |
| Quản lý | Diện tích căn hộ × mức phí theo tháng | 7.000đ/m²/tháng (giả định demo trong kế hoạch) | Chờ PO/nhóm xác nhận |
| Gửi xe | Số lượng theo loại xe × mức phí theo tháng | Xe máy 70.000đ/xe/tháng; ô tô 1.200.000đ/xe/tháng (giả định demo trong kế hoạch) | Chờ PO/nhóm xác nhận |
| Điện/nước | (Chỉ số mới − chỉ số cũ) × đơn giá cấu hình cho kỳ ghi chỉ số | Chưa có số cố định; cấu hình theo biểu giá áp dụng từng kỳ | Cách quản lý đơn giá được PO xác nhận; chờ biểu giá cụ thể |
| Đóng góp | Số tiền/đợt do kế toán nhập theo quy tắc nhóm chốt | Không mặc định bắt buộc/định kỳ | Chưa xác nhận |

Chỉ mức vệ sinh có căn cứ tại slide môn học; những mức mở rộng trong kế hoạch chưa được duyệt để dùng tính phí. Báo cáo M1 ghi PO xác nhận các mức mở rộng làm giá demo ngày 02/12/2026; rà soát T03 ngày 03/12 không tìm thấy xác nhận đó trong tài liệu đã kiểm tra, nên cần đối chiếu lại trước khi triển khai. Trước khi tính hóa đơn điện/nước cần cung cấp biểu giá cụ thể cho kỳ đó. **Cần ghi trong phần báo cáo:** kỳ áp dụng; xử lý thiếu dữ liệu, số âm, thay đổi chỉ số; quy tắc làm tròn; cách cập nhật số dư. Không ghi kết quả test trước khi chạy.

### Công thức và giả định đã xác nhận

- **Quy tắc tính theo từng loại phí:** _______________________________________________
- **Cách tạo khoản phải thu/công nợ:** ______________________________________________
- **Cách ghi nhận một phần/toàn phần và tính số dư:** __________________________________
- **Chính sách đơn vị tiền tệ/làm tròn:** ____________________________________________
- **Quyết định còn chờ:** ____________________________________________________________

### Use Case / Activity

- **Use Case chính:** tác nhân, tiền điều kiện, luồng chính, luồng thay thế/lỗi và hậu điều kiện:
  _________________________________________________________________________________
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
| FEE-01 | Tính phí theo số người |  |  |  | Chưa chạy |  |
| FEE-02 | Tính phí theo diện tích |  |  |  | Chưa chạy |  |
| FEE-03 | Tính phí theo số lượng/loại xe |  |  |  | Chưa chạy |  |
| FEE-04 | Tính điện/nước từ hai chỉ số và đơn giá |  |  |  | Chờ xác nhận |  |
| FEE-05 | Tính khoản đóng góp được nhập |  |  |  | Chưa chạy |  |
| PAY-01 | Ghi nhận thanh toán một phần/toàn phần và cập nhật số dư |  |  |  | Chưa chạy |  |
| PAY-02 | Từ chối giao dịch/dữ liệu không hợp lệ theo rule |  |  |  | Chưa chạy |  |

## 5. Blocker và phụ thuộc

| Ngày | Blocker/quyết định cần có | Phụ thuộc (M1/M2/M5 hoặc task) | Người cần phản hồi | Trạng thái |
|---|---|---|---|---|
|  |  |  |  |  |

## 6. Tích hợp, review và phần còn lại

- **API/logic đã bàn giao cho M1/M5:** ______________________________________________
- **Review đã nhận/thực hiện và sửa đổi:** ___________________________________________
- **Việc còn lại, người phụ trách và hạn:** __________________________________________
- **Giới hạn hiện tại (ví dụ chưa có cổng thanh toán nếu chưa làm):** __________________
- **Bài học kinh nghiệm / tổng kết cá nhân:** _________________________________________
