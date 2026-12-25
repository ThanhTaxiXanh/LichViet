# Lịch Việt (LichViet)

Ứng dụng lịch Việt Nam cho Android: lịch âm dương, Can Chi, giờ hoàng đạo, tiết khí,
thời tiết, sự kiện và văn khấn. Ứng dụng chạy offline cho lịch, sự kiện và văn khấn;
chỉ phần thời tiết cần Internet.

- Ngôn ngữ: tiếng Việt.
- Nền tảng: Android 8.0 (API 26) trở lên, tối ưu cho Android 13 (Xiaomi / Redmi / POCO).
- Không đăng nhập, không backend, không thu thập dữ liệu cá nhân.
- Toàn bộ việc build chạy trên GitHub Actions — không cần máy tính.

## APK có sẵn

Bản APK debug đã build và kiểm thử trong repository:
[LichViet-1.0.0-debug.apk](artifacts/LichViet-1.0.0-debug.apk) (21 MB, checksum trong
`artifacts/SHA256SUMS.txt`). Tải trực tiếp và cài, không cần chờ CI.

Trạng thái build gần nhất: 32/32 unit test engine PASS, 16/16 unit test ứng dụng PASS,
APK debug và APK release (R8) build thành công.

## Cách lấy APK từ GitHub Actions (chỉ dùng điện thoại)

1. Mở trang repository trên GitHub.
2. Vào tab **Actions**.
3. Chọn workflow **LichViet Android CI** (hoặc **LichViet Manual APK Build**).
4. Bấm **Run workflow** ở workflow thủ công, chọn `debug`, rồi bấm chạy.
5. Khi chạy xong, mở lượt chạy đó, kéo xuống mục **Artifacts**, tải `LichViet-debug-apk`.
6. Giải nén tệp zip, cài `app-debug.apk` (bật "Cài ứng dụng không rõ nguồn gốc" cho trình duyệt).

APK debug cài trực tiếp và dùng được ngay. Release APK chỉ có khi đã thêm signing secrets
(xem `docs/release/RELEASE_PROCESS.md`).

## Cấu trúc

```
app/                 Ứng dụng Android: giao diện, dữ liệu, thông báo, widget
calendar-engine/     Thư viện Kotlin thuần: lịch âm Việt Nam, Can Chi, tiết khí, giờ hoàng đạo
tools/               Bộ kiểm chứng lịch âm độc lập (Python), dùng để đối chiếu số liệu
docs/                Kiến trúc, đặc tả, kiểm thử, phát hành, báo cáo tiến độ
.github/workflows/   CI, emulator tests, build APK, release
```

## Kiểm thử

```bash
./gradlew testDebugUnitTest      # unit tests (lịch âm, Can Chi, giờ hoàng đạo, sự kiện)
./gradlew lintDebug
./gradlew assembleDebug
```

Instrumented tests chạy trên GitHub Actions: `.github/workflows/android-emulator.yml`.

## Tài liệu

- [Kiến trúc](docs/architecture/ARCHITECTURE.md)
- [Cơ sở dữ liệu](docs/architecture/DATABASE.md)
- [Tính năng](docs/specifications/FEATURES.md)
- [Đặc tả giao diện](docs/specifications/UI_SPEC.md)
- [Kế hoạch kiểm thử](docs/testing/TEST_PLAN.md)
- [Tương thích Xiaomi](docs/testing/XIAOMI_COMPATIBILITY.md)
- [Quy trình phát hành](docs/release/RELEASE_PROCESS.md)
- [Báo cáo tiến độ](docs/progress/PHASE_REPORT.md)

## Giới hạn đã biết

- Chưa phân tích video tham chiếu (không có tệp video trong môi trường phát triển);
  giao diện bám theo đặc tả trong yêu cầu dự án.
- APK do CI tạo ra cần được cài trên thiết bị thật để xác nhận các phần phụ thuộc
  thiết bị (thông báo, báo thức chính xác, khởi động lại, widget).
