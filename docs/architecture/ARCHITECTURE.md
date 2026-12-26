# Kiến trúc LichViet

## 1. Tổng quan

```
app/                     Ứng dụng Android (Kotlin + Jetpack Compose)
  src/main/kotlin/com/lichviet/calendar/
    ui/                  Theme, navigation, component dùng chung
    feature/             Màn hình theo tính năng (today, calendar, weather, events, settings, prayers)
    domain/events/       Mô hình sự kiện và công thức lặp (Kotlin thuần)
    data/                Room, DataStore, mạng, vị trí, ngày lễ, văn khấn
    notifications/       Kênh thông báo, AlarmManager, receiver, worker
    widget/              Widget Glance
calendar-engine/         Thư viện Kotlin thuần, không phụ thuộc Android
  src/main/kotlin/com/lichviet/calendar/engine/
    Astronomy.kt         Thiên văn: sóng trăng mới, vị trí mặt trời, Delta T
    LunarCalendar.kt     Lịch âm Việt Nam, tháng nhuận, độ dài tháng
    Ganzhi.kt            Can Chi, nạp âm, tam hợp, lục hợp, xung, hại
    SolarTerm.kt         24 tiết khí
    AuspiciousHours.kt   12 giờ địa chi, giờ hoàng đạo
    Astrology.kt         Hồ sơ tuổi
    VietnameseCalendar.kt Facade DayInfo + lưới lịch tháng
```

## 2. Lựa chọn kỹ thuật

| Hạng mục | Lựa chọn | Lý do |
|---|---|---|
| Ngôn ngữ | Kotlin 2.0.21 | Bản ổn định, hỗ trợ Compose Compiler plugin chính thức |
| UI | Jetpack Compose + Material 3 | Không dùng theme mặc định, theme riêng 8 màu |
| Build | AGP 8.7.3 + Gradle 8.9 + JDK 17 | Tổ hợp đã phát hành ổn định, không dùng preview |
| Database | Room 2.6.1 (KSP) | Nguồn dữ liệu chính cho sự kiện và cache thời tiết |
| Cấu hình | DataStore Preferences | Theme, tuổi, thông báo, văn khấn, địa điểm |
| Mạng | Retrofit 2.11 + OkHttp 4.12 + kotlinx.serialization | API Open-Meteo không cần key |
| Thông báo | AlarmManager + WorkManager | Báo thức chính xác khi được phép, hàng đợi khi không |
| Widget | Glance 1.1.1 | Cùng nguồn dữ liệu với ứng dụng |
| DI | Container thủ công (`AppContainer`) | Ít rủi ro build, dễ kiểm thử, không cần codegen |

Không dùng Hilt: mọi phụ thuộc được tạo tường minh trong `AppContainer`, tránh thêm
codegen và plugin vào CI. Có thể chuyển sang Hilt sau mà không đổi logic nghiệp vụ.

## 3. Nguyên tắc tách lớp

- Toàn bộ thuật toán lịch nằm trong `calendar-engine`, không phụ thuộc Android,
  không dùng `Context`, không dùng `java.time` cho phép tính ngày. Vì vậy có thể
  dùng lại cho iOS (Swift) bằng cách port 1:1.
- Không có logic nghiệp vụ trong Composable. ViewModel giữ trạng thái, repository
  là nguồn dữ liệu.
- `RecurrenceEngine` là Kotlin thuần, có unit test, không phụ thuộc Room.

## 4. Thuật toán lịch âm

Quy tắc (lịch Việt Nam, múi giờ UTC+7):

1. Sóng trăng mới tính theo Meeus chương 49 (đủ 14 hạng thức hành tinh), trừ Delta T
   theo đa thức Espenak–Meeus, cộng 7 giờ để ra ngày âm lịch địa phương.
2. Tháng 11 là tháng chứa tiết Đông chí (mặt trời đạt 270°).
3. Một năm âm lịch có 12 hoặc 13 tháng giữa hai tháng 11 liên tiếp.
4. Nếu có 13 tháng, tháng nhuận là tháng không chứa ngày tiết khí bội số 30°
   ("trung khí"). Tháng nhuận mang số của tháng đứng trước.
5. Độ dài tháng là 29 hoặc 30 ngày, không giả định trước.
6. Can Chi ngày: chỉ số can = (JDN + 9) mod 10, chỉ số chi = (JDN + 1) mod 12.
7. Can Chi tháng: can = (can năm × 2 + tháng + 1) mod 10, chi = (tháng + 1) mod 12.
8. Tiết khí: chỉ số 24 phần của hoàng kinh mặt trời, tính tại cuối ngày địa phương.

## 5. Kiểm chứng độ chính xác

Đã đối chiếu với lịch công bố (lichviet.app, thientue.vn, lichngaytot.com) và với
bản tham chiếu độc lập `tools/lunar_reference.py` (cùng thuật toán, viết riêng bằng Python).

Kết quả đã kiểm tra:

- Tết 2014–2030 khớp lịch công bố, gồm năm 2030 (Việt Nam là 2/2, Trung Quốc là 3/2).
- Tháng nhuận: 2012 (4), 2014 (9), 2017 (6), 2020 (4), 2023 (2), 2025 (6), 2028 (5),
  2031 (3), 2033 (11, bắt đầu 22/12/2033 — trường hợp "2033 problem" được xử lý đúng).
- Ngày mùng 1 và rằm, độ dài tháng 29/30, tiết khí, Can Chi ngày — khớp bảng đối chiếu.
- Chuyển đổi vòng tròn dương → âm → dương: 0 lỗi với mọi ngày 1..28 của 1900–2100.
- Số năm có tháng nhuận 1900–2100: 74 (đúng tỉ lệ chu kỳ Meton).

Phạm vi tin cậy: 1900–2100. Ngoài phạm vi này Delta T kém chính xác hơn, engine vẫn
chạy nhưng chưa đối chiếu.

## 6. Luồng dữ liệu

```
Compose Screen → ViewModel → Repository → Room / DataStore / Retrofit
                                  ↘ ReminderScheduler → AlarmManager → Receiver → Notification
Widget (Glance) → AppContainer → calendar-engine + Room
```

## 7. Ghi chú cho iOS

- `calendar-engine` không có API Android; port sang Swift chỉ cần giữ nguyên công thức.
- `RecurrenceEngine` cũng là Kotlin thuần; logic tương tự áp dụng cho Swift.
- Dữ liệu dùng mô hình đơn giản (JSON-serializable), không phụ thuộc Room ở tầng domain.
