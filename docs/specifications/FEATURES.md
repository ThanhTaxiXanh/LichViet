# Đặc tả tính năng

## Tab 1 — Hôm nay

- Thẻ ngày: thứ, ngày/tháng/năm dương, ngày/tháng/năm âm, Can Chi ngày, tiết khí.
  Nút ngày trước/ngày sau, vuốt ngang để đổi ngày, nút "Về hôm nay".
- Thẻ thời tiết: địa điểm, nhiệt độ, trạng thái, cao/thấp, AQI, độ ẩm, gió,
  thời điểm cập nhật, trạng thái tải/lỗi, dữ liệu lưu khi offline.
- Giờ hoàng đạo: đủ 12 giờ địa chi, đánh dấu hoàng đạo/hắc đạo, giờ hiện tại,
  giờ hoàng đạo tiếp theo.
- Can Chi và tiết khí: ngày/tháng/năm, con giáp, tiết khí, độ dài tháng âm,
  tam hợp, lục hợp, xung, hại.
- Sự kiện sắp tới: sự kiện cá nhân, ngày lễ, mùng 1, rằm, kèm đếm ngược.
- Danh sách ngày lễ của ngày đang chọn và sự kiện riêng của ngày đó.

## Tab 2 — Lịch

- Lưới 7 cột, đủ 5–6 tuần, có ngày đệm của tháng trước/sau.
- Hiển thị ngày dương (số lớn) và ngày âm (số nhỏ; mùng 1 hiện dạng `1/tháng`).
- Đánh dấu: hôm nay, ngày đang chọn, mùng 1, rằm, ngày lễ (chấm đỏ), có sự kiện (chấm màu).
- Chủ nhật có màu khác. Chuyển tháng trước/sau, nút "Hôm nay".
- Bên dưới: thông tin ngày âm, Can Chi, tiết khí, ngày lễ, sự kiện của ngày đang chọn.
- Tháng nhuận hiển thị ghi chú "Năm âm lịch có tháng X nhuận".

## Tab 3 — Thời tiết

- Tìm địa điểm (geocoding Open-Meteo), chọn địa điểm và lưu.
- Dùng GPS khi có quyền; không có quyền thì dùng địa điểm đã lưu hoặc TP. Hồ Chí Minh.
- Hiện tại: nhiệt độ, cảm giác như, mô tả, cao/thấp, độ ẩm, gió, UV, AQI + nhãn chất lượng.
- Dự báo theo giờ (24 giờ) và 7 ngày.
- Làm mới, cache 30 phút, xử lý lỗi mạng, không hiển thị số liệu giả.

## Tab 4 — Sự kiện

- Danh sách "Sắp tới" và "Đã qua", nút thêm sự kiện (FAB), sửa và xóa.
- Trường: tên, loại lịch (dương/âm), ngày, tháng, năm (để trống = hằng năm),
  tháng nhuận, lặp lại, nhắc nhở (trước N ngày, giờ, phút), ghi chú.
- Lưu vào Room, sau đó đặt lại báo thức cho sự kiện.

### Quy tắc lặp

| Loại | Quy tắc |
|---|---|
| Không lặp | Chỉ ngày gốc |
| Hằng ngày | Mỗi ngày từ ngày gốc |
| Hằng tuần | Cách 7 ngày từ ngày gốc |
| Hằng tháng | Cùng ngày mỗi tháng; lịch âm dùng cùng ngày âm mỗi tháng âm |
| Hằng năm | Cùng ngày dương mỗi năm, hoặc cùng ngày âm mỗi năm âm |

Với lịch âm:

- Sự kiện lưu ngày âm gốc, mỗi năm quy đổi lại ra dương lịch.
- Nếu chọn tháng nhuận mà năm đó không có tháng nhuận cùng số, dùng tháng thường.
- Nếu ngày âm không tồn tại (ngày 30 của tháng 29 ngày), dùng ngày cuối tháng.

## Tab 5 — Cài đặt

- Giao diện: 8 màu chủ đạo, Sáng/Tối/Theo hệ thống.
- Cấu hình lịch: bắt đầu tuần, tên tháng cổ, múi giờ Asia/Ho_Chi_Minh, ngôn ngữ.
- Tuổi của bạn: nhập ngày sinh dương, lưu, xem Can Chi, con giáp, ngũ hành,
  tam hợp, lục hợp, xung, hại.
- Mở ứng dụng vào: Hôm nay / Lịch / Thời tiết / Sự kiện.
- Thông báo: giờ nhắc mặc định, nhắc mùng 1, rằm, giao thừa, cấp quyền, trạng thái
  báo thức chính xác, đặt lại nhắc nhở.
- Văn khấn: tên chủ lễ, địa chỉ.
- Thông tin ứng dụng: phiên bản, chính sách riêng tư, giấy phép, nhà phát triển.

## Văn khấn (8 bài)

Mùng 1 và rằm, ngày giỗ, ông Công ông Táo, giao thừa ngoài trời, mùng 1 Tết,
Rằm tháng Giêng, Rằm tháng Bảy, Thanh minh.

Mỗi bài có tiêu đề, mô tả, thời điểm dùng, nội dung, biến `{chu_le}`, `{dia_chi}`,
`{ngay_am}`, `{nam_can_chi}`, `{ho}`, `{nguoi_gio}`. Hỗ trợ tìm kiếm, xem, sao chép, chia sẻ.

## Hệ quy tắc phong thủy (ghi rõ)

- Can Chi năm theo năm âm lịch.
- Ngũ hành dùng **nạp âm** của năm sinh (bảng 60 năm), không dùng ngũ hành bản mệnh
  theo chi hay theo quái.
- Tam hợp: Tý–Thìn–Thân, Sửu–Tỵ–Dậu, Dần–Ngọ–Tuất, Mão–Mùi–Hợi.
- Lục hợp: Tý–Sửu, Dần–Hợi, Mão–Tuất, Thìn–Dậu, Tỵ–Thân, Ngọ–Mùi.
- Lục xung: cách 6 chi (Tý–Ngọ, ...).
- Lục hại: Tý–Mùi, Sửu–Ngọ, Dần–Tỵ, Mão–Thìn, Thân–Hợi, Dậu–Tuất.
- Giờ hoàng đạo: 12 thần luân chuyển cố định, Thanh Long khởi tại chi
  (8 + 2 × (chi ngày mod 6)) mod 12; 6 thần tốt: Thanh Long, Minh Đường, Kim Quỹ,
  Bảo Quang, Ngọc Đường, Tư Mệnh.

Các trường phái khác (bát tự, phong thủy nhà ở, chọn ngày theo trực) không nằm trong
phạm vi phiên bản này và không được giả lập.
