# Báo cáo cá nhân M3 – Tính phí, công nợ và thanh toán

> **Người thực hiện:** ____________________  |  **Module:** Engine khoản thu, công nợ và API ghi nhận thanh toán
> Các quy tắc dưới đây là quyết định cho MVP/demo; chúng chưa đồng nghĩa với triển khai hoặc biểu phí chính thức.

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** chuyển các quy tắc thu được xác nhận thành số tiền phải nộp, số dư/công nợ và lịch sử thanh toán có thể kiểm tra.
- **Phạm vi được giao:** phí vệ sinh năm theo người; phí demo theo diện tích/xe; phí điện/nước theo chỉ số và đơn giá cấu hình; khoản đóng góp; tạo công nợ; thanh toán đúng số dư qua một QR và kế toán xác nhận thủ công.
- **Không chấp nhận:** thanh toán một phần, thiếu tiền hoặc trả thừa. Không có tích hợp ngân hàng/tự động đối soát trong MVP.

## 2. Quy tắc nghiệp vụ và đầu việc

| Loại khoản thu | Cách tính / dữ liệu cần có | Giá trị kế hoạch | Xác nhận của nhóm / trạng thái |
|---|---|---|---|
<<<<<<< HEAD
| Vệ sinh | Số người × mức theo người × 12 tháng; thu gộp mỗi năm | 6.000đ/người/tháng = 72.000đ/người/năm (demo) | PO xác nhận ngày 02/12/2026 |
| Dịch vụ | Diện tích căn hộ × mức phí theo tháng | 10.000đ/m²/tháng (demo) | PO xác nhận ngày 02/12/2026 |
| Quản lý | Diện tích căn hộ × mức phí theo tháng | 7.000đ/m²/tháng (demo) | PO xác nhận ngày 02/12/2026 |
| Gửi xe | Số lượng theo loại xe × mức phí theo tháng | Xe máy 70.000đ/xe/tháng; ô tô 1.200.000đ/xe/tháng (demo) | PO xác nhận ngày 02/12/2026 |
| Điện/nước | (Chỉ số mới − chỉ số cũ) × đơn giá cấu hình cho kỳ ghi chỉ số | Chưa có số cố định; cấu hình theo biểu giá áp dụng từng kỳ | Cách quản lý đơn giá được PO xác nhận; chờ biểu giá cụ thể |
| Đóng góp | Số tiền/đợt do kế toán nhập theo quy tắc nhóm chốt | Không mặc định bắt buộc/định kỳ | Chưa xác nhận |

Các mức được chốt để dùng cho demo và kiểm thử, không phải biểu phí chính thức. Trước khi tính hóa đơn điện/nước cần cung cấp biểu giá cụ thể cho kỳ đó. **Cần ghi trong phần báo cáo:** kỳ áp dụng; xử lý thiếu dữ liệu, số âm, thay đổi chỉ số; quy tắc làm tròn; cách cập nhật số dư. Không ghi kết quả test trước khi chạy.
=======
| Vệ sinh | Số người × 6.000đ/tháng × 12; thu một lần/năm, không prorata | 72.000đ/người/năm; người mới đến tính ở đợt ngày 28, người chuyển đi tính ngay; tối đa một lần/người/năm tính phí | PO xác nhận 03/12 |
| Dịch vụ | Diện tích căn hộ × đơn giá theo tháng | 10.000đ/m²/tháng | PO duyệt làm giá demo 03/12; không phải biểu phí chính thức |
| Quản lý | Diện tích căn hộ × đơn giá theo tháng | 7.000đ/m²/tháng | PO duyệt làm giá demo 03/12; không phải biểu phí chính thức |
| Gửi xe | Số lượng theo loại xe × đơn giá theo tháng | Xe máy 70.000đ/xe/tháng; ô tô 1.200.000đ/xe/tháng | PO duyệt làm giá demo 03/12; không phải biểu phí chính thức |
| Điện/nước | (Chỉ số mới − chỉ số trước) × đơn giá cùng đơn vị | Đơn giá cấu hình theo kỳ; không hard-code hay coi là biểu giá chính thức | Công thức được xác nhận |
| Đóng góp | Số tiền/đợt do kế toán nhập theo quy tắc nhóm chốt | Không mặc định bắt buộc/định kỳ | Chưa xác nhận |

Tiền dùng VND; đơn giá demo diện tích/xe không phải biểu phí chính thức. Tiện ích cần chỉ số và đơn giá cùng đơn vị; cấu hình QR/tài khoản được ghi tại [SRS §2.2](../docs/T03-SRS-Blue-Moon.md#22-ngoài-phạm-vi-mvp).
>>>>>>> origin/m1-app-auth-integration

### Luồng thu phí và thanh toán

Kế toán tạo khoản phải thu → hệ thống tính tiền và lưu snapshot → người nộp chuyển đúng số dư qua QR duy nhất → kế toán kiểm tra và xác nhận thủ công. Tiền thiếu/thừa hoặc phương thức khác không được xác nhận.

## 3. Kiểm thử công thức, số dư và bằng chứng

Chỉ ghi Pass khi đã chạy test thực tế; đơn giá chưa cấu hình giữ trạng thái chờ.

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

**Trạng thái hiện tại:** tài liệu đặc tả; engine khoản thu và luồng thanh toán chưa triển khai hoặc kiểm thử.
