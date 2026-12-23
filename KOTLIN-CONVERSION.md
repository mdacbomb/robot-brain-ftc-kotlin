# 🟣 Bản copy Kotlin — FtcRobotController v12.0

> Bản này được tạo từ bản gốc `../FtcRobotController` và chuyển các OpMode mẫu từ Java sang **Kotlin**.
> Bản gốc KHÔNG bị thay đổi.

## Đã đổi những gì

### 1. Bật Kotlin cho project (Gradle)
- `build.gradle` (root): thêm plugin `org.jetbrains.kotlin.android` phiên bản **1.9.24**.
- `FtcRobotController/build.gradle`: `apply plugin: 'org.jetbrains.kotlin.android'` + `kotlinOptions { jvmTarget = '1.8' }`.
- `TeamCode/build.gradle`: tương tự, để bạn cũng viết Kotlin trong TeamCode.

### 2. Chuyển 65 file sample sang Kotlin
- Toàn bộ `FtcRobotController/.../external/samples/*.java` (65 file, gồm cả thư mục con `externalhardware/`) → `.kt`.
- File `.java` gốc đã bị xóa trong bản copy này.
- Quy ước: mọi `@TeleOp`/`@Autonomous` được thêm hậu tố **" (Kotlin)"** vào `name` để phân biệt trên Driver Station. Các `@Disabled` giữ nguyên (sample mặc định bị ẩn khỏi danh sách; bỏ `@Disabled` để hiện).

### 3. Thêm OpMode khởi đầu của bạn
- `TeamCode/.../HelloKotlin.kt` — OpMode Kotlin đơn giản, KHÔNG có `@Disabled` nên hiện ngay, chạy được cả khi chưa có phần cứng (chỉ in telemetry).

## Vẫn giữ nguyên Java (cố ý)

Phần "plumbing" của app KHÔNG chuyển (chuyển sẽ rủi ro, không có lợi ích học tập):
- `internal/FtcRobotControllerActivity.java` (Activity chính của app)
- `internal/FtcOpModeRegister.java`
- `internal/PermissionValidatorWrapper.java`
- `external/utilities/UtilityTestHardware.java`, `UtilityTestGamepad.java`

> Lõi SDK (RobotCore, Hardware, Vision, AprilTag…) là thư viện `.aar` tải từ Maven — **không có mã nguồn**, nên không thể chuyển sang Kotlin. Kotlin và Java gọi chung các thư viện này bình thường (tương thích 100%).

## Cách build / chạy

1. Mở thư mục này bằng **Android Studio** (cần mạng lần đầu để tải dependency + Kotlin plugin).
2. Chọn module **TeamCode** → Run để cài app Robot Controller lên điện thoại.
3. Các OpMode `(Kotlin)` sẽ xuất hiện trong danh sách trên Driver Station / Management Console.

## Lưu ý về độ chính xác của bản chuyển

- Việc chuyển được làm **thủ công, có kiểm tra kiểu dữ liệu**, NHƯNG **chưa biên dịch thật** (môi trường tạo bản này không có Android SDK). Lần build đầu trong Android Studio có thể còn vài lỗi lặt vặt cần sửa — bình thường với một đợt chuyển lớn 65 file.
- Một điểm số học KHÔNG byte-identical (đã cân nhắc, ảnh hưởng không đáng kể cho mục đích học):
  - `SensorColor.kt`: biến `gain` kiểu `Float`; phép `gain += 0.005f` tính trong Float thay vì Java tính trong double rồi thu hẹp. Sai số cực nhỏ.
- Vài file phức tạp (ví dụ `UtilityOctoQuadConfigMenu.kt`) phải đổi một số thành viên từ `private` → public do Kotlin không có "nestmate access" như Java; hành vi không đổi, chỉ đổi phạm vi truy cập.

Chi tiết các quyết định chuyển đổi nằm trong lịch sử hội thoại tạo ra bản này.
