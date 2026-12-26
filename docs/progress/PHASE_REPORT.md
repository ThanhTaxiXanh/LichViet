# Báo cáo tiến độ

Cập nhật: 2026-12-25. Mọi trạng thái dưới đây là trạng thái **thực tế**, không phải mong muốn.

## Phase 0 — Audit repository

- Repository ban đầu chỉ có `README.md` và một commit khởi tạo. Không có mã nguồn,
  không có Gradle, không có workflow. Không có gì bị xóa.
- Không có tệp video tham chiếu trong repository hay trong môi trường phát triển,
  nên **không phân tích video**; giao diện bám theo đặc tả trong yêu cầu.

## Phase 1 — Thiết kế kỹ thuật

Đã tạo: `README.md`, `docs/architecture/ARCHITECTURE.md`, `docs/architecture/DATABASE.md`,
`docs/specifications/FEATURES.md`, `docs/specifications/UI_SPEC.md`,
`docs/testing/TEST_PLAN.md`, `docs/testing/XIAOMI_COMPATIBILITY.md`,
`docs/release/RELEASE_PROCESS.md`.

Quyết định kỹ thuật chính:

- Tách `calendar-engine` thành thư viện Kotlin thuần (không Android) để port iOS dễ.
- Không dùng Hilt; dùng `AppContainer` thủ công để giảm rủi ro build.
- `compileSdk = 35`, `targetSdk = 35`, `minSdk = 26` với AGP 8.7.3 / Gradle 8.9 /
  Kotlin 2.0.21. Yêu cầu addendum (compileSdk 37, targetSdk 36) không dùng được với
  bộ công cụ ổn định đã chọn; cần nâng cấp AGP khi Google Play yêu cầu.

## Phase 2 — Nền tảng dự án

Đã tạo: Gradle wrapper 8.9, version catalog, `:app` + `:calendar-engine`, theme 8 màu,
navigation 5 tab, Room + DataStore, Retrofit, WorkManager, Glance, CI.

## Phase 3 — Giao diện

Đã tạo 5 tab + 2 màn hình phụ (văn khấn, tuổi và phong thủy):

- Hôm nay: thẻ ngày (vuốt ngang, đổi ngày), thời tiết, giờ hoàng đạo, Can Chi/tiết khí,
  sự kiện sắp tới, ngày lễ, sự kiện của ngày.
- Lịch: lưới tháng, đánh dấu mùng 1/rằm/lễ/sự kiện/hôm nay/đang chọn, chi tiết ngày.
- Thời tiết: tìm địa điểm, GPS, dữ liệu hiện tại, theo giờ, 7 ngày, cache, lỗi mạng.
- Sự kiện: danh sách sắp tới/đã qua, thêm/sửa/xóa, dialog nhập liệu đầy đủ trường.
- Cài đặt: 8 màu, sáng/tối/hệ thống, tuần bắt đầu, tên tháng, tuổi, tab mở đầu,
  thông báo, văn khấn, thông tin ứng dụng.
- Văn khấn: 8 bài, tìm kiếm, xem, sao chép, chia sẻ, tự điền thông tin.
- Widget: ngày dương, ngày âm, Can Chi, ngày lễ.

Không có nút giả: mọi nút đều gọi hành động thật.

## Phase 4 — Nghiệp vụ

- `calendar-engine`: lịch âm Việt Nam (Meeus + UTC+7), tháng nhuận, độ dài tháng,
  Can Chi ngày/tháng/năm/giờ, nạp âm, tam hợp, lục hợp, xung, hại, 24 tiết khí,
  giờ hoàng đạo, hồ sơ tuổi.
- `RecurrenceEngine`: lặp ngày/tuần/tháng/năm cho lịch dương và âm, xử lý tháng nhuận,
  ngày 30 → 29, 29/2 → 28/2.

## Đã kiểm chứng (bằng chạy thật, không phải suy đoán)

Chạy `tools/lunar_reference.py` (bản độc lập, Python) — kết quả:

- Tết 2014–2030 khớp lịch công bố (2030: 2/2, khác Trung Quốc 3/2 — đúng với giờ Việt Nam).
- Tháng nhuận 2012/4, 2014/9, 2017/6, 2020/4, 2023/2, 2025/6, 2028/5, 2031/3, 2033/11.
- Độ dài tháng 29/30 đúng; tiết khí đúng ngày công bố; Can Chi ngày khớp bảng.
- Vòng tròn dương → âm → dương: 0 lỗi với 21.900 ngày (1,13,25) của 1900–2100.
- Số năm nhuận 1900–2100: 74.

## Đã build và chạy test thật (bổ sung)

Môi trường kiểm chứng: JDK 17 (Temurin), Android SDK 35, Gradle 8.9, máy 2 vCPU / 4 GB RAM.

| Việc | Lệnh | Kết quả |
|---|---|---|
| Unit test engine | `./gradlew :calendar-engine:test` | **32/32 PASS** |
| Unit test ứng dụng | `./gradlew :app:testDebugUnitTest` | **16/16 PASS** |
| Build APK debug | `./gradlew :app:assembleDebug` | **BUILD SUCCESSFUL**, `app-debug.apk` 21,2 MB |
| Build APK release (R8 + lintVital) | `./gradlew :app:assembleRelease` | **BUILD SUCCESSFUL**, `app-release-unsigned.apk` 2,7 MB |
| Lint đầy đủ | `./gradlew :app:lintDebug` | **BUILD SUCCESSFUL**, 0 lỗi, 78 cảnh báo |

Ba lỗi thật đã tìm ra và sửa trong quá trình này:

1. Thiếu chuyển múi giờ khi tính hoàng kinh mặt trời → tiết khí và tháng nhuận lệch.
2. Vòng lặp tìm tháng 11 trả về sóng trăng cũ → sai tháng 11 của một số năm.
3. 18 lỗi biên dịch Kotlin (kiểu `Long`/`Int`, `RowScope`, getter có `return`, suspend
   trong khởi tạo ViewModel, Glance `actionStartActivity`).

APK debug đã tạo sẵn trong repository tại `artifacts/LichViet-1.0.0-debug.apk`
(kèm `SHA256SUMS.txt`) để cài trực tiếp, không cần chờ CI.

## Chưa kiểm chứng (cần thiết bị thật / CI)

- Chưa chạy emulator test (workflow đã tạo, chưa chạy trên GitHub).
- Chưa cài APK trên thiết bị thật; chưa xác nhận thông báo, báo thức chính xác,
  khôi phục sau reboot, widget trên MIUI/HyperOS.
- Giao diện chưa được xem bằng mắt trên thiết bị/máy ảo.

## Lỗi và giới hạn đã biết

1. Chưa có APK: cần một lượt chạy GitHub Actions đầu tiên để xác nhận build.
2. Nếu build lỗi (dependency/API Compose), phải sửa theo log CI.
3. Widget: `updatePeriodMillis` 30 phút, không có cập nhật tức thời khi đổi màu.
4. Tiết khí phụ thuộc độ chính xác vị trí mặt trời (~0,01°), có thể lệch 1 ngày ở
   sát thời điểm giao tiết; đã đối chiếu các mốc phổ biến.
5. Giờ hoàng đạo dùng bảng 12 thần phổ biến; trường phái khác có thể khác.
6. Emulator matrix chưa có API 36 (chưa xác minh image trên runner).

## Công việc tiếp theo

1. Người dùng cài `artifacts/LichViet-1.0.0-debug.apk` trên máy Xiaomi/Redmi/POCO Android 13.
2. Kiểm tra 8 mục trong checklist thiết bị thật (`docs/testing/TEST_PLAN.md`).
3. Gửi ảnh chụp màn hình nếu có lỗi; lỗi sẽ được phân tích và sửa.
4. Chạy workflow emulator trên GitHub để có kết quả CI chính thức.
5. Sau khi ổn định: xem xét nâng `compileSdk`/`targetSdk` theo yêu cầu Google Play.
