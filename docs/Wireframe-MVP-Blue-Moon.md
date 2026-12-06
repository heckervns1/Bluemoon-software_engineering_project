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

Điều hướng theo quyền từ phiên server; API vẫn tự kiểm tra quyền. Trạng thái dùng chung: tải, rỗng, lỗi, thành công và xác nhận trước thao tác tài chính.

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
| Chủ sở hữu hiện tại [Tên người…] [Chuyển chủ] |
| Chủ mới [Tìm/chọn người…] | Ngày hiệu lực [____] |
| Lịch sử sở hữu: [Người] [Từ ngày] [Đến ngày/trạng thái] |
| Hộ cư trú [________] | Từ ngày [____] | Đến ngày [____]   |
| Cư dân: [Tên hiển thị] [Quan hệ] [Bắt đầu] [Kết thúc] [+] |
|                                      [Hủy] [Lưu thay đổi]  |
```

Mỗi căn hộ chỉ có một chủ sở hữu active tại một thời điểm; chuyển chủ kết thúc liên kết hiện tại và lưu lịch sử. Một người có thể sở hữu nhiều căn hộ đồng thời. Quan hệ sở hữu tách biệt với thành viên hộ cư trú.

Phương tiện đăng ký của hộ: `Loại xe [____]` · `Biển số [____]` (bắt buộc; tối đa 20 ký tự). Lưu biển số dạng văn bản trên phương tiện để giữ chữ và số 0 đầu; loại khoảng trắng đầu/cuối, chuẩn hóa chữ hoa/thường khi so sánh/tra cứu nhưng vẫn hiển thị định dạng dễ đọc. Quy tắc biển số có duy nhất hay không chưa được quyết định.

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

Hiển thị đơn giá/đơn vị và bản xem trước trước khi lập; đơn giá demo và quy tắc tính theo [SRS §7](T03-SRS-Blue-Moon.md#7-quy-tắc-nghiệp-vụ). Thiếu biểu giá/chỉ số thì không lập; server tính và lưu snapshot số tiền.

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

Chỉ có một kênh QR và chỉ xác nhận thủ công khi nhận đúng số dư; không có tự động đối soát, trả một phần hay trả thừa. QR đích/tài khoản và cách gộp khoản được ghi tại [SRS §2.2](T03-SRS-Blue-Moon.md#22-ngoài-phạm-vi-mvp).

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
