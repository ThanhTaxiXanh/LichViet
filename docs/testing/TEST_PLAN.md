# Kế hoạch kiểm thử

## 1. Unit tests

### `calendar-engine` (`./gradlew :calendar-engine:test`)

| Nhóm | Nội dung | Tệp |
|---|---|---|
| Lịch âm | Dương → âm theo bảng đối chiếu, Tết 2014–2030, tháng nhuận, độ dài tháng, vòng tròn 1900–2100, lưới tháng | `LunarCalendarTest.kt` |
| Can Chi | Ngày, năm, tháng, giờ, nạp âm, tam hợp, lục hợp, xung, hại, hồ sơ tuổi | `GanzhiTest.kt` |
| Giờ hoàng đạo | Bảng giờ tốt, đủ 6 giờ tốt/ngày, khoảng giờ, giờ hiện tại, giờ tốt kế tiếp | `AuspiciousHoursTest.kt` |
| Tiết khí + DayInfo | 24 tiết khí theo ngày công bố, DayInfo tổng hợp | `SolarTermAndDayInfoTest.kt` |

### `app` (`./gradlew :app:testDebugUnitTest`)

| Nhóm | Nội dung | Tệp |
|---|---|---|
| Sự kiện lặp | Lặp năm âm, tháng nhuận, ngày 30 → 29, 29/2, lặp ngày/tuần/tháng/năm | `RecurrenceEngineTest.kt` |
| Nội dung | Ngày lễ, Tết, văn khấn, tìm kiếm, thay placeholder, format ngày | `ContentTest.kt` |

## 2. Instrumented tests (emulator)

| Tệp | Nội dung |
|---|---|
| `NavigationTest.kt` | Khởi động, 5 tab, chuyển tháng |
| `EventAndSettingsTest.kt` | Tạo sự kiện âm lịch, đổi màu chủ đạo, tìm và mở văn khấn |

Chạy: `.github/workflows/android-emulator.yml` (API 33 và API 35, workflow_dispatch + cron).

## 3. Ma trận thiết bị

| Nền tảng | API | Mục đích | Trạng thái |
|---|---|---|---|
| Emulator | 33 | Tương thích Android 13 | Chờ CI xác nhận |
| Emulator | 35 | Tương thích Android 15 | Chờ CI xác nhận |
| Xiaomi / Redmi / POCO thật | 33 | Kiểm thử thực tế | Cần người dùng |
| Emulator | 36 | Android 16 | Chưa bật: image runner chưa xác minh |

## 4. Checklist thiết bị thật

1. Cài APK debug, mở ứng dụng, kiểm tra không crash và font hiển thị đúng.
2. Chuyển đủ 5 tab rồi quay lại Hôm nay.
3. Đối chiếu ngày âm của 3 ngày bất kỳ với lịch giấy; kiểm tra mùng 1, rằm, tháng nhuận.
4. Tạo sự kiện âm lịch, đặt nhắc trước 1 ngày, kiểm tra thông báo.
5. Tắt mạng, mở lại ứng dụng: lịch, sự kiện, văn khấn vẫn hoạt động.
6. Khởi động lại máy, kiểm tra nhắc nhở được đặt lại.
7. Trên Xiaomi: kiểm tra quyền thông báo, báo thức chính xác, tối ưu pin, tự khởi động.
8. Thêm widget ra màn hình chính, kiểm tra nội dung và cập nhật.

## 5. Quy tắc hồi quy

- Mỗi lần sửa engine lịch phải chạy lại toàn bộ unit test của `calendar-engine`.
- Không xóa hay nới lỏng test để CI xanh.
- Nếu test thất bại do dữ liệu tham chiếu sai, sửa dữ liệu kèm nguồn đối chiếu.
