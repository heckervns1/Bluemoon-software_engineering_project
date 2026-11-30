# Báo cáo cá nhân M5 – Giao diện khoản thu, thanh toán và thống kê

> **Người thực hiện:** ____________________  |  **Module:** UI khoản thu, thanh toán, công nợ và thống kê
> Chỉ cập nhật file M5 của bạn. Ghi kết quả kiểm thử thực tế; không tạo số liệu demo như kết quả thật và không đưa thông tin tài khoản/thanh toán thật vào báo cáo.

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** cung cấp giao diện để theo dõi khoản thu, ghi nhận tiền đã nộp/còn thiếu và xem thống kê.
- **Phạm vi được giao:** UI khoản thu/thanh toán/công nợ/thống kê; kết nối API M3 hoặc dữ liệu mẫu ban đầu; test case, kết quả test và ảnh demo.
- **Ngoài phạm vi hoặc chưa xác nhận:** cổng thanh toán/QR nếu nhóm chưa thống nhất và tích hợp; ____________________.
- **Stack/UI framework được nhóm xác nhận:** ____________________ (nếu chưa chốt, ghi rõ).

## 2. Đầu việc và nội dung cần cập nhật

| Đầu việc | Nội dung cần viết/cung cấp bằng chứng | Trạng thái |
|---|---|---|
| Màn hình khoản thu | Mô tả danh sách/chi tiết, kỳ thu, trạng thái và trường dữ liệu; chỉ thể hiện quy tắc/đơn giá đã được nhóm xác nhận. | Chưa cập nhật |
| Ghi nhận thanh toán | Ghi luồng chọn hộ/khoản thu, nhập khoản nộp, xác nhận và phản hồi lỗi; phân biệt ghi nhận thủ công với thanh toán trực tuyến. | Chưa cập nhật |
| Công nợ và lịch sử | Mô tả cách hiển thị đã nộp/còn thiếu/lịch sử, nguồn dữ liệu API và cách xử lý trạng thái rỗng/lỗi. | Chưa cập nhật |
| Thống kê | Ghi tiêu chí/lọc/kỳ thống kê, cách đối chiếu tổng với dữ liệu nguồn và giới hạn hiện tại. | Chưa cập nhật |
| Test và demo | Lập test case thanh toán/thống kê, ghi kết quả thực tế và liên kết ảnh demo đã ẩn dữ liệu nhạy cảm. | Chưa cập nhật |

### Luồng và giao diện

- **Wireframe/thiết kế (liên kết):** __________________________________________________
- **Luồng từ khoản thu đến lịch sử thanh toán/công nợ:** ______________________________
- **Các trạng thái UI (đang tải, rỗng, lỗi, thành công):** ______________________________
- **Đơn giá/quy tắc được nhóm xác nhận, nguồn xác nhận:** ______________________________
- **Screenshot thực tế (đường dẫn + caption):** ______________________________________

### Tích hợp API M3

| Màn hình/luồng | Endpoint hoặc dữ liệu | Trạng thái tích hợp (API/thử nghiệm dữ liệu mẫu/chưa làm) | Vấn đề cần phối hợp |
|---|---|---|---|
|  |  |  |  |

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

## 4. Kiểm thử thanh toán, công nợ, thống kê và bằng chứng

Điền dữ liệu giả lập/đã ẩn danh, kỳ vọng theo rule đã chốt và kết quả sau khi chạy. Nếu API hoặc đơn giá chưa xác nhận, ghi rõ và để test chờ.

| ID | Tình huống | Điều kiện/dữ liệu giả lập | Kết quả mong đợi | Kết quả thực tế | Pass/Fail/Chờ xác nhận/Chưa chạy | Bằng chứng |
|---|---|---|---|---|---|---|
| PAY-UI-01 | Ghi nhận thanh toán hợp lệ |  |  |  | Chưa chạy |  |
| PAY-UI-02 | Hiển thị khoản nộp một phần/còn thiếu |  |  |  | Chưa chạy |  |
| PAY-UI-03 | Xem lịch sử thanh toán theo hộ/khoản thu |  |  |  | Chưa chạy |  |
| STAT-01 | Tổng hợp thống kê trong kỳ |  |  |  | Chưa chạy |  |
| STAT-02 | Lọc/đối chiếu thống kê và dữ liệu nguồn |  |  |  | Chưa chạy |  |
| UI-ERR-01 | Hiển thị lỗi API hoặc dữ liệu không hợp lệ |  |  |  | Chưa chạy |  |

## 5. Blocker và phối hợp

| Ngày | Phụ thuộc (rule/API/dữ liệu) | Module/người cần phối hợp | Nội dung cần thống nhất | Trạng thái |
|---|---|---|---|---|
|  |  |  |  |  |

## 6. Tích hợp, review và phần còn lại

- **Luồng đã kết nối API M3 / phần đang dùng dữ liệu mẫu:** ___________________________
- **Review đã nhận/thực hiện và thay đổi sau review:** ________________________________
- **Việc còn lại, người phụ trách và hạn:** __________________________________________
- **Bằng chứng demo đã lưu và dữ liệu đã ẩn:** _______________________________________
- **Giới hạn hiện tại (ví dụ chưa có cổng thanh toán nếu chưa làm):** __________________
- **Bài học kinh nghiệm / tổng kết cá nhân:** _________________________________________
