# Tương thích Xiaomi / Redmi / POCO (Android 13)

Mục tiêu: ứng dụng chạy ổn định trên MIUI và HyperOS, Android 13 (API 33).

## 1. Quyền thông báo (`POST_NOTIFICATIONS`)

- Ứng dụng **không** xin quyền khi mở lần đầu.
- Quyền được xin khi người dùng tạo sự kiện có nhắc nhở, hoặc bấm "Cấp quyền" trong
  tab Sự kiện / Cài đặt.
- Có giải thích ngắn trước khi xin quyền.
- Nếu người dùng từ chối: thẻ cảnh báo vẫn hiện, có nút "Mở cài đặt" mở trang
  thông báo của ứng dụng (`ACTION_APP_NOTIFICATION_SETTINGS`), tự lùi về trang chi
  tiết ứng dụng nếu thiết bị không hỗ trợ.
- Không crash khi chưa có quyền: `NotificationHelper.show` kiểm tra quyền trước khi gửi.

## 2. Báo thức chính xác

- Khai báo `SCHEDULE_EXACT_ALARM`.
- `ReminderScheduler.canScheduleExactAlarms()` kiểm tra `AlarmManager.canScheduleExactAlarms()`
  từ Android 12.
- Có quyền: `setExactAndAllowWhileIdle`. Không có quyền: `setAndAllowWhileIdle`
  (nhắc gần đúng, có thể trễ vài phút) — không crash, không mất nhắc.
- Cài đặt hiển thị trạng thái quyền để người dùng biết vì sao nhắc có thể trễ.

## 3. Tối ưu pin

- Không xin `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`, không tự tắt tối ưu pin.
- Chỉ hiển thị hướng dẫn khi người dùng báo thông báo bị chặn.
- Không hardcode đường dẫn Settings của MIUI (tên trang khác nhau giữa MIUI và HyperOS);
  dùng intent chuẩn của Android, phần còn lại hướng dẫn bằng chữ.

## 4. Tự khởi động (Autostart)

- Không dùng API ẩn, không tự bật autostart.
- Sau khi khởi động lại, `BootReceiver` nhận `BOOT_COMPLETED` và đặt lại báo thức
  bằng WorkManager. Nếu MIUI chặn autostart, tài liệu hướng dẫn người dùng bật
  "Tự khởi động" trong cài đặt ứng dụng.

## 5. Khởi động lại thiết bị

- Trạng thái sự kiện luôn nằm trong Room, không nằm trong RAM.
- `BootReceiver` xử lý `BOOT_COMPLETED` và `MY_PACKAGE_REPLACED`, đặt lại toàn bộ nhắc.

## 6. Thực thi nền

| Nhu cầu | Công cụ |
|---|---|
| Nhắc sự kiện, mùng 1, rằm, giao thừa | AlarmManager (chính xác khi được phép) |
| Đặt lại nhắc sau reboot | WorkManager (một lần) |
| Cập nhật widget | `updatePeriodMillis` 30 phút |

Không chạy service nền liên tục, không giữ wakelock.

## 7. Thiết bị và ABI

- Ứng dụng thuần Kotlin/JVM, không có thư viện native, không dùng NDK.
- Chạy trên ARM64 và x86_64 emulator.
- Không phụ thuộc model máy cụ thể.

## 8. Cần kiểm thử trên máy thật

Những mục dưới đây không thể xác nhận chỉ bằng emulator:

1. Quyền thông báo trên MIUI (hộp thoại khác Android gốc).
2. Báo thức chính xác khi màn hình khóa và pin yếu.
3. Hành vi sau khi người dùng vuốt ứng dụng khỏi danh sách gần đây.
4. Tự khởi động sau reboot (nếu thiết bị có tùy chọn).
5. Widget cập nhật sau khi khởi động lại.
