# Báo cáo cá nhân M2 – Cơ sở dữ liệu và API quản lý dữ liệu

> **Người thực hiện:** Lê Quốc Vững  |  **Module:** Database và API căn hộ, cư dân, xe, chỉ số điện/nước
> Chỉ cập nhật file M2 của bạn. Ghi đúng trạng thái thực tế; chưa có thì ghi “Chưa thực hiện/Chưa xác nhận”. Không đưa dữ liệu cư dân thật vào ảnh/log báo cáo.

## 1. Mục tiêu và phạm vi

- **Mục tiêu:** cung cấp mô hình dữ liệu và API nhất quán cho các thông tin căn hộ, cư dân/nhân khẩu, xe đăng ký và chỉ số điện/nước.
- **Phạm vi được giao:** schema/database; CRUD/API dữ liệu; xác thực dữ liệu; kiểm thử API; phối hợp hợp đồng với M1, M3 và M4.
- **Ngoài phạm vi hoặc chưa xác nhận:**  Chưa xác nhận 
- **Stack/cơ sở dữ liệu được nhóm xác nhận:** Chưa xác nhận  (nếu chưa chốt, ghi rõ).

## 2. Đầu việc và nội dung cần cập nhật

| Đầu việc | Nội dung cần viết/cung cấp bằng chứng | Trạng thái |
|---|---|---|
| ERD và schema | Chèn liên kết/ảnh ERD; giải thích thực thể, khóa, quan hệ, ràng buộc và quyết định dữ liệu; che dữ liệu mẫu nhạy cảm. | Chưa cập nhật |
| Quản lý căn hộ/cư dân | Mô tả trường dữ liệu, quy tắc thêm/sửa/xóa, quan hệ căn hộ–cư dân và kiểm tra đầu vào. | Chưa cập nhật |
| Quản lý xe | Nêu dữ liệu xe, loại xe, liên kết cư dân/căn hộ và các quy tắc kiểm tra đã thống nhất. | Chưa cập nhật |
| Chỉ số điện/nước | Nêu cách lưu kỳ ghi nhận, chỉ số trước/sau, kiểm tra tính hợp lệ và dữ liệu dùng cho M3 tính tiền. | Chưa cập nhật |
| Đặc tả API và test | Ghi endpoint thực tế, request/response, mã lỗi, quyền truy cập và test API đã chạy. | Chưa cập nhật |

### Đặc tả dữ liệu / ERD

- **Liên kết ERD hoặc vị trí sơ đồ:** ________________________________________________
- **Thực thể và quan hệ chính:** ____________________________________________________
- **Ràng buộc/validate quan trọng:** _________________________________________________
- **Quyết định còn chờ nhóm xác nhận:** ______________________________________________

### API quản lý dữ liệu

| Tài nguyên/endpoint | Phương thức | Request/response chính | Validate và lỗi | Người dùng module | Trạng thái |
|---|---|---|---|---|---|
|  |  |  |  |  | Chưa xác nhận |

## 3. Nhật ký cập nhật hằng ngày (01/12–10/12/2026)

| Ngày | Việc đã làm / trạng thái | Kết quả hoặc bằng chứng thực tế | Việc tiếp theo / blocker |
|---|---|---|---|
| 01/12 |  |  |  |
| 02/12 | Thảo luận và chốt phương án làm việc  | đã chốt thành công Công nghệ sử dụng | Xây dựng database (đang chờ T03) |
| 03/12 | Bắt đầu xây dựng database và các API|  |  |
| 04/12 |  |  |  |
| 05/12 |  |  |  |
| 06/12 | Xây dựng xong Database và API căn hộ|  | hoàn thiện nốt các API còn lại |
| 07/12 |  |  |  |
| 08/12 |  |  |  |
| 09/12 |  |  |  |
| 10/12 |  |  |  |

## 4. Kiểm thử API và bằng chứng

Chỉ cập nhật kết quả sau khi thực thi test. Ghi rõ dữ liệu kiểm thử, mã phản hồi và bằng chứng; không dùng thông tin cá nhân thực.

| ID | API/kịch bản | Dữ liệu/điều kiện | Kết quả mong đợi | Kết quả thực tế | Pass/Fail/Chưa chạy | Bằng chứng |
|---|---|---|---|---|---|---|
| API-01 | Tạo và đọc căn hộ |  |  |  | Chưa chạy |  |
| API-02 | Thêm/sửa cư dân, kiểm tra liên kết căn hộ |  |  |  | Chưa chạy |  |
| API-03 | Đăng ký/tra cứu xe |  |  |  | Chưa chạy |  |
| API-04 | Ghi nhận chỉ số điện/nước hợp lệ |  |  |  | Chưa chạy |  |
| API-05 | Từ chối dữ liệu sai hoặc trùng theo quy tắc |  |  |  | Chưa chạy |  |

## 5. Blocker và phối hợp

| Ngày | Phụ thuộc (task/API/schema) | Module/người cần phối hợp | Nội dung cần thống nhất | Trạng thái |
|---|---|---|---|---|
|  |  |  |  |  |

## 6. Tích hợp, review và phần còn lại

- **API/schema đã bàn giao cho M1/M3/M4:** __________________________________________
- **Review đã nhận/thực hiện và thay đổi sau review:** ________________________________
- **Việc còn lại, người phụ trách và hạn:** __________________________________________
- **Bài học kinh nghiệm / giới hạn của mô hình dữ liệu:** _____________________________
- **Tổng kết cá nhân:** ______________________________________________________________
