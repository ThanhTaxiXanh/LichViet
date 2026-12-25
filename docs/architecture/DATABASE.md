# Cơ sở dữ liệu và lưu trữ

## 1. Room (`lichviet.db`, version 1)

### Bảng `events`

| Cột | Kiểu | Ý nghĩa |
|---|---|---|
| id | INTEGER PK autoincrement | Khóa chính |
| title | TEXT | Tên sự kiện |
| calendarType | TEXT | `SOLAR` hoặc `LUNAR` |
| day | INTEGER | Ngày dương hoặc ngày âm (1..31) |
| month | INTEGER | Tháng dương hoặc tháng âm (1..12) |
| year | INTEGER NULL | Năm gốc; NULL = lặp hằng năm |
| isLeapMonth | BOOLEAN | Tháng nhuận (chỉ với lịch âm) |
| recurrence | TEXT | `NONE`, `DAILY`, `WEEKLY`, `MONTHLY`, `YEARLY` |
| reminderDaysBefore | INTEGER | 0 = đúng ngày, 1..30 = nhắc trước |
| reminderHour | INTEGER | 0..23 |
| reminderMinute | INTEGER | 0..59 |
| reminderEnabled | BOOLEAN | Bật nhắc |
| note | TEXT | Ghi chú |
| createdAt | INTEGER | Thời điểm tạo (ms) |

DAO: `observeAll()`, `getAll()`, `getById()`, `insert()`, `update()`, `delete()`,
`deleteById()`. Không có truy vấn nặng trên main thread; mọi thao tác qua coroutine.

### Bảng `weather_cache`

| Cột | Kiểu | Ý nghĩa |
|---|---|---|
| key | TEXT PK | Khóa theo tọa độ (làm tròn 0.01°) |
| payload | TEXT | JSON `WeatherSnapshot` |
| savedAt | INTEGER | Thời điểm lưu |

Dùng cho chế độ offline: khi mạng lỗi, ứng dụng đọc bản lưu và hiển thị nhãn
"Dữ liệu đã lưu".

## 2. DataStore (`lichviet_settings`)

| Khóa | Kiểu | Mặc định |
|---|---|---|
| theme_color | String | JADE |
| theme_mode | String | SYSTEM |
| week_starts_monday | Boolean | true |
| traditional_month_names | Boolean | false |
| start_tab | String | TODAY |
| reminder_hour / reminder_minute | Int | 8 / 0 |
| notify_first_day / notify_full_moon / notify_new_year | Boolean | true |
| birth_day / birth_month / birth_year | Int | 0 |
| prayer_officiant / prayer_address | String | "" |
| weather_name / weather_lat / weather_lon | String / Double | "" / null |
| onboarding_done | Boolean | false |

## 3. Quy ước

- Ngày lễ không lưu trong database: tính từ `calendar-engine` mỗi lần cần, nên luôn
  đúng cho mọi năm mà không cần cập nhật dữ liệu.
- Văn khấn là dữ liệu tĩnh trong `PrayerLibrary`, không cần bảng riêng.
- Dữ liệu cá nhân (ngày sinh, địa chỉ, tên chủ lễ) chỉ nằm trên thiết bị.
- Backup chỉ gồm database và DataStore, không có tệp ngoài.
