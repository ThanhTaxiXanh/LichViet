# Đặc tả giao diện

## Phong cách

- Lịch Việt hiện đại, sạch, thoáng, thẻ bo tròn 20–24dp, đổ bóng nhẹ.
- Nền sáng `#F8F6F3`, mặt thẻ `#FFFFFF`; nền tối `#12100E`, mặt thẻ `#1D1A17`.
- Chữ: SansSerif hệ thống; tiêu đề lớn đậm, nội dung 15sp, nhãn 13sp.
- Khoảng cách: lề ngoài 16dp, khoảng giữa các khối 12dp, trong thẻ 16dp.
- Không dùng Material 3 mặc định: toàn bộ màu đi qua `ThemePalette` theo 8 màu chủ đạo.
- Edge-to-edge: `enableEdgeToEdge()`, `Scaffold` xử lý insets; nội dung không bị
  camera cutout hay thanh điều hướng che.

## Màu chủ đạo

Đỏ son, Hổ phách, Hồng sen, Tím Huế, Xanh lam, Xanh ngọc (mặc định), Xanh trúc, Nâu trầm.
Mỗi màu có bộ sáng và tối; áp dụng cho bottom navigation, nút, ngày đang chọn,
thẻ, icon, dialog và widget.

## Bố cục

### Hôm nay

```
[Thẻ ngày: thứ · ngày dương · âm lịch · Can Chi · tiết khí · nút < > · Về hôm nay]
[Thẻ thời tiết: icon, nhiệt độ, địa điểm, cao/thấp, chip AQI/độ ẩm/gió, thời điểm]
[Thẻ giờ hoàng đạo: lưới 4 hàng × 3 cột, giờ hiện tại tô màu chính]
[Thẻ Can Chi và tiết khí: các dòng nhãn–giá trị]
[Thẻ sự kiện sắp tới: 5 mục + nút Tất cả]
[Thẻ ngày lễ hôm nay]
[Thẻ sự kiện của ngày đang chọn]
```

### Lịch

```
[Tiêu đề tháng + nút < > + năm nhuận]
[Hàng thứ trong tuần: CN/T2... hoặc T2...CN theo cài đặt]
[Lưới ngày: số dương, số âm, chấm sự kiện/lễ, tô màu ngày chọn/hôm nay]
[Nút Hôm nay]
[Thẻ chi tiết ngày đang chọn]
[Thẻ sự kiện của ngày + nút Thêm sự kiện]
```

### Thời tiết

```
[Thẻ tìm địa điểm: ô nhập, danh sách kết quả, nút Vị trí của tôi / Xóa địa điểm]
[Thẻ hiện tại: icon lớn, nhiệt độ, mô tả, chip Độ ẩm/Gió/UV/AQI/Chất lượng]
[Thẻ dự báo theo giờ: LazyRow]
[Thẻ dự báo 7 ngày]
```

### Sự kiện

```
[Thẻ quyền thông báo nếu chưa cấp]
[Chip Sắp tới / Đã qua]
[Danh sách thẻ sự kiện: tên, ngày dương, ngày âm, ghi chú, chip lặp/nhắc, nút sửa/xóa]
[FAB thêm sự kiện] → Dialog nhập liệu (cuộn được)
```

### Cài đặt

Các nhóm: Giao diện, Cấu hình lịch, Tuổi của bạn, Mở ứng dụng vào, Thông báo,
Văn khấn, Thông tin ứng dụng.

## Trạng thái

- Tải: vòng tròn nhỏ + chữ "Đang tải…".
- Lỗi: hộp màu error container + nút "Thử lại".
- Rỗng: chữ nhắc màu phụ, canh giữa.
- Offline: hiện nhãn "Dữ liệu đã lưu · thời điểm".

## Tương tác

- Bottom navigation 5 tab, giữ trạng thái khi chuyển tab.
- Vuốt ngang trên thẻ ngày để đổi ngày.
- Nhấn ngày trên lưới để chọn; dữ liệu chi tiết cập nhật ngay.
- Accessibility: mọi icon có `contentDescription`; chữ theo font scale hệ thống;
  chạm tối thiểu 44dp cho ô ngày và nút chính.

## Widget

Widget 4×2: thứ + ngày dương, ngày âm, Can Chi ngày và năm, tên ngày lễ đầu tiên.
Nền theo màu chủ đạo, chữ trắng, nhấn mở ứng dụng.
