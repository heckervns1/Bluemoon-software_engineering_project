# Wireframe low-fidelity — Blue Moon MVP

**Phiên bản:** Bản nháp T03, cập nhật quyết định PO 03/12/2026

**Lưu ý:** Đây là bố cục chức năng để M4/M5 review, **không phải giao diện đã cài đặt**. Tên menu, trường và dữ liệu đều là bản nháp; dùng dữ liệu giả lập, không nhập thông tin cư dân thật.

## 1. Khung ứng dụng sau đăng nhập

```text
+--------------------------------------------------------------------------------------+
| BM  Blue Moon | Quản lý căn hộ & thu phí                 [Tên tài khoản] [Đăng xuất] |
+---------------------+----------------------------------------------------------------+
| Tổng quan           | Tiêu đề màn hình                         [Hành động chính]     |
| Căn hộ & cư dân     | Breadcrumb / bộ lọc / nội dung / thông báo                               |
| Phương tiện         |                                                                        |
| Chỉ số điện nước    |                                                                        |
| Khoản thu & kỳ thu  |                                                                        |
| Thanh toán          |                                                                        |
| Công nợ & báo cáo   |                                                                        |
+---------------------+----------------------------------------------------------------+
| MVP Blue Moon • Chỉ người dùng nội bộ • Dữ liệu demo khi chưa tích hợp API             |
+--------------------------------------------------------------------------------------+
```

Điều hướng hiển thị theo quyền đã lấy từ phiên server. API vẫn phải kiểm tra quyền; giao diện không thay thế kiểm soát truy cập. Trạng thái dùng chung: tải, rỗng, lỗi có thể thử lại, thành công, xác nhận trước hành động tài chính.

## 2. Đăng nhập (nền M1)

```text
+----------------------------------------------------+
| Blue Moon                         MVP              |
|                                                    |
| Quản lý rõ ràng, vận hành an tâm                   |
| Không gian làm việc của Ban quản trị và kế toán    |
|                                                    |
|              +-------------------------+           |
|              | Đăng nhập               |           |
|              | Tên đăng nhập [______]  |           |
|              | Mật khẩu      [______]  |           |
|              | [Đăng nhập]             |           |
|              | Lỗi chung / lỗi mạng    |           |
|              | Tài khoản do admin cấp  |           |
|              +-------------------------+           |
+----------------------------------------------------+
```

- Khớp nền M1: kiểm tra phiên, username/password, vai trò `ADMIN`/`ACCOUNTANT`, lỗi an toàn và đăng xuất.
- Không có đăng ký công khai hoặc cổng cư dân trong MVP.

## 3. Tổng quan

```text
Tổng quan kỳ [01–31/12/2026 ▾]                             [Tạo kỳ thu]

+--------------------+ +--------------------+ +--------------------+
| Căn hộ đang dùng   | | Phải thu kỳ này    | | Đã thu kỳ này      |
|       —            | |      — VND         | |      — VND         |
+--------------------+ +--------------------+ +--------------------+
| Còn dư nợ          | | Hộ đã nộp          | | Tiến độ thu        |
|       — VND        | |       — / —        | | Chưa có dữ liệu    |
+--------------------+ +--------------------+ +--------------------+

Khoản thu gần đây
| Kỳ / khoản thu | Hộ phải nộp | Đã thu | Còn lại | Trạng thái | [Mở] |
```

Hiển thị “—/chưa có dữ liệu” khi chưa tích hợp; không tạo số liệu mẫu giống kết quả vận hành thực tế.

## 4. Căn hộ và cư dân

```text
Căn hộ & cư dân                                      [Thêm căn hộ] [Thêm cư dân]
[Tìm mã căn/họ tên...] [Tòa ▾] [Trạng thái ▾] [Lọc]

| Mã căn | Tầng | Diện tích | Chủ sở hữu | Hộ hiện tại | Số cư dân | Trạng thái | [Chi tiết] |
|--------|------|-----------|-------------|-----------|------------|------------|

Chi tiết căn hộ (panel/modal)
| Mã căn [________] | Tòa/tầng [____] | Diện tích m² [____] |
| Chủ sở hữu [Tìm/chọn người…] [+] (một người có thể sở hữu nhiều căn) |
| Hộ cư trú [________] | Từ ngày [____] | Đến ngày [____]   |
| Cư dân: [Tên hiển thị] [Quan hệ] [Bắt đầu] [Kết thúc] [+] |
|                                      [Hủy] [Lưu thay đổi]  |
```

Validation hiển thị tại trường; xác nhận trước khi ngừng liên kết; không xóa cứng hồ sơ gắn khoản thu lịch sử.
Liên kết chủ sở hữu tách biệt với thành viên hộ cư trú; đồng sở hữu và giới hạn hộ active/căn hộ cần PO/nhóm chốt.

## 5. Khoản thu, biểu giá và lập kỳ

```text
Khoản thu & kỳ thu                                       [Tạo kỳ thu]
[Kỳ ▾] [Loại khoản thu ▾] [Trạng thái ▾] [Tìm kiếm] [Lọc]

| Tên kỳ/đợt | Loại thu | Thời gian | Số hộ | Phải thu | Trạng thái | [Chi tiết] |

Tạo kỳ thu
| Tên kỳ [________________]   Loại thu [Chọn khoản thu ▾]   |
| Từ ngày [____]             Đến ngày [____]                 |
| Biểu giá [Chọn rate đang hiệu lực ▾] (mức/đơn vị/hiệu lực) |
| Nguồn tính [Số người/diện tích/xe/chỉ số/nhập theo hộ]     |
| Vệ sinh năm: 72.000đ/người, không prorata; người mới đến ở đợt ngày 28 |
| [Xem trước danh sách + tổng] [Hủy] [Lưu nháp]              |

Xem trước: Hộ | Quantity | Đơn vị giá | Thành tiền | Cảnh báo dữ liệu
                                      [Xác nhận lập khoản phải thu]
```

Giá demo được PO xác nhận cho MVP: dịch vụ 10.000đ/m²/tháng, quản lý 7.000đ/m²/tháng, xe máy 70.000đ/xe/tháng, ô tô 1.200.000đ/xe/tháng; không phải biểu phí chính thức. Điện/nước tính theo lượng tiêu thụ × đơn giá có cùng đơn vị, đơn giá là cấu hình theo kỳ. Thiếu biểu giá/chỉ số → không thể lập. Khi chuyển đi, lập phí vệ sinh đủ năm ngay; kiểm tra người đó chưa bị thu trong cùng năm. Số tiền do server tính và lưu snapshot.

## 6. Ghi nhận thanh toán

```text
Thanh toán                                                [Ghi nhận tiền]
[Tìm mã căn/hộ...] [Kỳ thu ▾] [Tình trạng ▾] [Lọc]

Khoản phải thu của hộ được chọn
| Khoản thu | Kỳ | Phải thu | Đã phân bổ | Còn lại | [Chọn phân bổ] |

Thanh toán qua QR duy nhất
| Hộ/khoản phải thu [readonly] | Số dư chính xác [____ VND]      |
|                     +-------------------------+                    |
|                     | QR chuyển khoản duy nhất|                    |
|                     | Quét và chuyển đúng số  |                    |
|                     +-------------------------+                    |
| Tham chiếu giao dịch [___________] (nếu có)                         |
| Kế toán: [Xác nhận đã nhận đúng số tiền] [Từ chối]                  |
```

Chỉ cho phép một kênh QR; không có lựa chọn tiền mặt/khác, trả một phần hay trả thừa. Kế toán xác nhận thủ công sau khi kiểm tra đã nhận đúng số dư; wireframe không hàm ý ngân hàng tự đối soát. QR đích/tài khoản, cách xử lý chuyển sai số tiền và một lần chuyển xử lý nhiều khoản phải thu vẫn cần cấu hình/PO chốt. Chỉnh sửa/hủy sau xác nhận phải theo bút toán đảo/điều chỉnh có audit log; quy trình, quyền là đề xuất chờ duyệt.

## 7. Công nợ và báo cáo

```text
Công nợ & báo cáo
[Kỳ ▾] [Khoản thu ▾] [Tòa ▾] [Trạng thái ▾] [Tìm hộ/căn] [Lọc]

Tổng phải thu [—]     Tổng đã thu [—]     Còn lại [—]     Hộ đã nộp [—/—]

| Mã căn | Hộ | Khoản thu | Phải thu | Đã nộp | Còn lại | Cập nhật gần nhất |
|--------|----|-----------|----------|--------|---------|--------------------|
| [Mở chi tiết] — lịch sử khoản phải thu và giao dịch đã phân bổ           |

[Xuất báo cáo] (chỉ bật khi định dạng và quyền được nhóm xác nhận)
```

Báo cáo lọc theo kỳ/đợt, tổng tiền và số hộ đã nộp; không gộp giá trị kỳ chưa xác nhận hoặc số liệu không có trong API.

## 8. Luồng review

- **M4:** review menu, căn hộ/cư dân/phương tiện/chỉ số, validation và trạng thái màn hình.
- **M5:** review tạo kỳ/preview, ghi nhận payment, công nợ và tổng hợp.
- **M1/M2/M3:** chốt contract API, quyền, trường bắt buộc, rate/billing rules và trạng thái lỗi trước khi thay wireframe bằng implementation.

Các wireframe trên không khẳng định mọi màn hình sẽ vào Sprint; PO/Developers cần đặt ưu tiên và rà soát phần phí demo trước khi làm sâu.
