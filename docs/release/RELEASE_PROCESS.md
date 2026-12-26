# Quy trình phát hành

## 1. Build APK để thử (không cần máy tính)

1. GitHub → tab **Actions** → **LichViet Manual APK Build** → **Run workflow**.
2. Chọn `build_type = debug`, bấm chạy.
3. Tải artifact `LichViet-debug-1` (hoặc số lượt chạy tương ứng).
4. Giải nén, cài `LichViet-debug.apk` trên điện thoại.

Workflow **LichViet Android CI** cũng tạo artifact `LichViet-debug-apk` sau mỗi lần push.

## 2. Ký bản release (GitHub Secrets)

Cần một keystore. Nếu chưa có, dùng điện thoại để tạo bằng một ứng dụng tạo keystore,
hoặc nhờ một lần chạy CI có sẵn công cụ `keytool` (thêm bước tạm). Sau khi có tệp `.jks`:

1. Mã hóa base64 tệp keystore trên điện thoại (ứng dụng base64).
2. GitHub → **Settings → Secrets and variables → Actions → New repository secret**:

| Secret | Nội dung |
|---|---|
| `LICHVIET_KEYSTORE_BASE64` | Nội dung base64 của tệp `.jks` |
| `LICHVIET_KEYSTORE_PASSWORD` | Mật khẩu keystore |
| `LICHVIET_KEY_ALIAS` | Alias khóa |
| `LICHVIET_KEY_PASSWORD` | Mật khẩu khóa |

Không đưa khóa ký vào repository. Không dán khóa vào chat.

3. Chạy **LichViet Manual APK Build** với `build_type = release` (và bật `build_aab` nếu cần).
4. Kết quả: `LichViet-release.apk`, `LichViet.aab`.

Khi chưa có secrets: APK release tạo ra sẽ **không được ký** và không cài được.
Workflow sẽ in cảnh báo rõ ràng; ứng dụng không giả mạo chữ ký release.

## 3. Tạo bản phát hành

- Gắn tag `v1.0.0` và push → workflow **LichViet Release** tạo GitHub Release kèm
  APK debug, APK release (nếu có khóa) và AAB.
- Không tự động đăng lên Google Play. Việc đăng tải do người dùng thực hiện.

## 4. Cổng chất lượng trước khi phát hành

Không phát hành nếu:

- Unit test thất bại.
- Lint có lỗi chặn.
- APK không cài được.
- Lịch âm sai so với bảng đối chiếu.
- Sự kiện không lưu được, hoặc mất sau khi khởi động lại.
- Thông báo gây crash.

Mỗi bản APK phải ghi: version name, version code, ngày build, commit SHA, build type,
trạng thái test (xem mục artifact và log của lượt chạy).

## 5. Cài đặt trên điện thoại

1. Tải artifact, giải nén tệp `.apk`.
2. Mở tệp, cho phép "Cài ứng dụng không rõ nguồn gốc" cho ứng dụng đang mở tệp.
3. Nếu đã cài bản cũ, cài đè được khi cùng khóa ký (debug cài đè debug).
4. Nếu báo "Ứng dụng chưa được cài đặt": gỡ bản cũ rồi cài lại.
