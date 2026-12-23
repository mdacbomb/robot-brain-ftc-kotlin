# 📒 Tài liệu nghiên cứu — FtcRobotController (Điện thoại Android làm "bộ não" robot)

> File này do Claude Code tạo để phục vụ việc nghiên cứu, không phải tài liệu gốc của FIRST.
> Đặt ngang hàng với 2 module `TeamCode/` và `FtcRobotController/`.

---

## 0. NGUỒN SOURCE CODE (ghi lại rõ ràng)

| Mục | Giá trị |
|---|---|
| **Dự án** | FtcRobotController (FIRST Tech Challenge SDK) |
| **Nguồn** | GitHub — chính thức của tổ chức FIRST |
| **URL** | https://github.com/FIRST-Tech-Challenge/FtcRobotController.git |
| **Cách tải** | `git clone --depth 1` (shallow, chỉ lấy bản mới nhất) |
| **Branch** | `master` |
| **Tag / phiên bản** | `v12.0` |
| **Commit** | `e14c2aeb33e84d4ea21697beeea9ac49557be870` |
| **Commit cuối (ngày)** | 2026-09-12 |
| **Tải về lúc** | 2026-12-22 (UTC) |
| **Vị trí trên máy** | `/home/dac-dev/robot-brain-study/FtcRobotController` |
| **Giấy phép** | BSD-style (Copyright © 2014–2022 FIRST. All rights reserved.) — xem `LICENSE` |
| **Dung lượng ban đầu** | ~clone shallow, nhẹ (lịch sử git bị cắt) |

> Để lấy đầy đủ lịch sử git sau này: `git fetch --unshallow`.

---

## 1. VÌ SAO CHỌN DỰ ÁN NÀY

Mục tiêu của bạn: **dùng điện thoại Android làm bộ não cho robot** (ý tưởng ban đầu với Samsung Galaxy A31).

FtcRobotController là ví dụ **thực tế, chính thống và được bảo trì** đúng mô hình đó:

- Điện thoại Android chạy app này → **chính là bộ não** điều phối robot.
- **KHÔNG cần unlock bootloader, KHÔNG cần custom OS** → phù hợp với A31 đang bị khóa bootloader.
- Dạy đúng kiến trúc trong lộ trình 6 tháng của bạn: **Não (Android) ↔ Phần cứng (motor/servo/cảm biến)**.
- Có sẵn **thị giác máy** (AprilTag/camera) = chạm tới phần Edge AI.

### ⚠️ Làm rõ: đây là APP, KHÔNG phải OS

Bạn nói muốn "custom một OS". Cần phân biệt dứt khoát:

| | FtcRobotController (dự án này) | Custom OS thật (AOSP / Linux) |
|---|---|---|
| Bản chất | **App Android** (Gradle) | **Hệ điều hành** |
| Mở bằng | ✅ Android Studio | ❌ Không — build bằng `soong`/`make`/Yocto trên CLI |
| Đụng bootloader? | Không | Có (phải unlock) |
| Độ khó | Vừa | Rất cao |
| Hợp với A31 khóa boot? | ✅ Có | ❌ Không |

👉 **Khuyến nghị:** học mô hình "app làm não" (dự án này) trước. Hướng "OS thật" để sau, khi đã nắm chắc và có thiết bị mở được bootloader (không phải A31 hiện tại).

---

## 2. KIẾN TRÚC TỔNG QUAN

```
   ┌─────────────────────────────┐        USB / Wi-Fi
   │   ĐIỆN THOẠI ANDROID (Não)  │◄──────────────────────┐
   │   - Chạy app FtcRobotCtrl   │                        │
   │   - Chọn & chạy "OpMode"    │        ┌───────────────┴──────────────┐
   │   - Xử lý logic, camera AI  │        │  REV Control/Expansion Hub   │
   └──────────────┬──────────────┘        │  (vi điều khiển realtime)    │
                  │ USB-OTG / Wi-Fi Direct │  - Lái motor, đọc cảm biến   │
                  └────────────────────────┤  - PWM servo                 │
                                           └──────────────────────────────┘
```

**Đối chiếu với kế hoạch robot của bạn:** điện thoại = "não" (như board Linux trong lộ trình),
REV Hub = "tủy sống" realtime (như ESP32). Cùng một tư duy kiến trúc.

> Không có REV Hub thật vẫn **đọc hiểu code và chạy app trên điện thoại** được; chỉ là không điều khiển phần cứng thật.

---

## 3. BẢN ĐỒ THƯ MỤC

```
FtcRobotController/                 ← GỐC repo (file này ở đây)
├── NGHIEN-CUU.md                   ← tài liệu này
├── build.gradle                    ← cấu hình Gradle gốc (AGP 8.13.2)
├── build.common.gradle             ← compileSdk 30, minSdk 24, Java 8
├── build.dependencies.gradle       ← khai báo thư viện FTC 12.0.0
├── settings.gradle                 ← khai báo 2 module
├── local.properties                ← đường dẫn SDK (máy bạn; KHÔNG commit)
├── gradlew / gradlew.bat           ← Gradle wrapper (9.1.0)
│
├── TeamCode/                       ← 🟢 NƠI BẠN VIẾT CODE
│   └── src/main/java/org/firstinspires/ftc/teamcode/
│       └── readme.md               ← hướng dẫn thêm OpMode của bạn
│
└── FtcRobotController/             ← 🔵 KHUNG APP (ít khi sửa)
    └── src/main/java/org/firstinspires/ftc/robotcontroller/
        └── external/samples/       ← ⭐ KHO VÍ DỤ ĐỂ HỌC (quan trọng nhất)
```

**Quy tắc vàng của FTC:** code của bạn **chỉ nằm trong `TeamCode/`**. Module `FtcRobotController/` là khung hệ thống — đọc để hiểu, hạn chế sửa.

---

## 4. KHÁI NIỆM CỐT LÕI (phải nắm)

| Khái niệm | Là gì |
|---|---|
| **OpMode** | Một "chương trình điều khiển robot". Trên điện thoại: chọn OpMode từ menu → bấm Start. Đây là đơn vị code chính bạn viết. |
| **`LinearOpMode`** | Kiểu OpMode viết tuần tự (có `waitForStart()` rồi vòng `while(opModeIsActive())`). Dễ hiểu nhất — **học cái này trước**. |
| **`OpMode` (iterative)** | Kiểu gọi lại `loop()` liên tục (giống Arduino `loop()`). |
| **`HardwareMap`** | Sổ danh bạ phần cứng: lấy motor/servo/cảm biến ra theo **tên** đã khai báo trong app config. VD: `hardwareMap.get(DcMotor.class, "left_drive")`. |
| **`Telemetry`** | Gửi dữ liệu/log lên màn hình điện thoại (giám sát realtime). |
| **`Gamepad`** | Tay cầm điều khiển (gamepad1/gamepad2). |
| **`@TeleOp` / `@Autonomous`** | Annotation đánh dấu OpMode để nó hiện trong menu (điều khiển tay / tự hành). |

---

## 5. LỘ TRÌNH ĐỌC CODE (theo thứ tự)

Đường dẫn gốc samples:
`FtcRobotController/src/main/java/org/firstinspires/ftc/robotcontroller/external/samples/`

| Bước | File | Học được gì |
|---|---|---|
| 1 | **`BasicOpMode_Linear.java`** | ⭐ Bắt đầu ở đây. Vòng điều khiển cơ bản: gamepad → 2 motor. Hiểu `hardwareMap`, `waitForStart`, `opModeIsActive`, `setPower`. |
| 2 | `BasicOpMode_Iterative.java` | Cùng việc trên nhưng theo kiểu `init()/loop()`. So sánh 2 phong cách. |
| 3 | `ConceptTelemetry.java` | Gửi dữ liệu lên màn hình → nền tảng để debug/giám sát. |
| 4 | `ConceptScanServo.java` | Điều khiển servo (PWM) — giống tuần 8 trong lộ trình. |
| 5 | `BasicOmniOpMode_Linear.java` | Robot 4 bánh đa hướng (mecanum/omni). Toán điều khiển chuyển động. |
| 6 | `ConceptRampMotorSpeed.java` | Tăng/giảm tốc mượt (tránh giật). |
| 7 | `SensorREVColorDistance.java` *(nếu có)* | Đọc cảm biến màu/khoảng cách. |
| 8 | **`ConceptAprilTagEasy.java`** | ⭐ Thị giác máy: camera nhận diện mốc AprilTag → chạm tới Edge AI/vision trong lộ trình. |
| 9 | `ConceptAprilTag.java` | Bản đầy đủ: ước lượng vị trí/khoảng cách từ camera. |
| 10 | `RobotAutoDriveByGyro_Linear.java` *(nếu có)* | Tự hành dùng IMU/gyro — vòng điều khiển có phản hồi. |

> Mẹo: trong Android Studio nhấn `Shift+Shift` (Search Everywhere) gõ tên file để mở nhanh.

---

## 6. TOOLCHAIN & PHIÊN BẢN (đã kiểm tra trên máy bạn)

| Thành phần | Dự án yêu cầu | Máy bạn | Trạng thái |
|---|---|---|---|
| Gradle | 9.1.0 (wrapper) | wrapper tự tải | ✅ |
| Android Gradle Plugin | 8.13.2 | — | ✅ |
| FTC SDK libs | 12.0.0 | tải từ maven | ✅ |
| compileSdk | 30 | android-30 đã cài | ✅ |
| minSdk | 24 (Android 7.0) | A31 là Android 11+ | ✅ hợp lệ |
| targetSdk | 28 | — | ✅ |
| Java (source/target) | 8 | — | ✅ |
| **JDK để build** | 17+ (do AGP 8.13) | Studio JBR **21** ✅ / JDK hệ thống 11 ❌ | ⚠️ xem mục 7 |

**Điểm mấu chốt:** AGP 8.13 cần **JDK 17 trở lên**. JDK hệ thống của bạn là 11 (quá cũ).
→ Build **qua Android Studio luôn ổn** (Studio dùng JBR 21 đi kèm).
→ Build **bằng dòng lệnh** phải trỏ `JAVA_HOME` sang JBR 21 (đã làm sẵn trong script mục 8).

---

## 7. CHUẨN BỊ CẤU HÌNH (đã làm sẵn)

- ✅ `local.properties` đã có, trỏ đúng SDK: `/home/dac-dev/Android/Sdk`
- ✅ SDK Platform 30 đã cài (khớp compileSdk).
- ✅ Script build CLI đặt sẵn ở **thư mục cha** (tách khỏi source, an toàn):
  `/home/dac-dev/robot-brain-study/build-a31.sh`
- ✅ ADB có sẵn: `/home/dac-dev/Android/Sdk/platform-tools/adb` (A31 là thiết bị test ADB của bạn).

> Lưu ý bảo mật thư viện: lần build đầu Gradle sẽ **tải dependencies từ Internet** (maven/google).
> Đây là repo chính thức của FIRST nên đáng tin, nhưng cứ ý thức rằng build = chạy script của bên thứ ba.

---

## 8. CÁCH BUILD & CHẠY LÊN A31

### Cách A — Android Studio (khuyên dùng, dễ nhất)
1. Đợi **Gradle sync** xong (góc dưới phải).
2. Cắm **A31 qua USB**, bật **USB debugging** (Settings → Developer options).
3. Trên thanh công cụ chọn thiết bị A31, chọn cấu hình chạy **`FtcRobotController`**.
4. Bấm **Run ▶**. App cài lên A31 và mở.

### Cách B — Dòng lệnh (dùng script đã chuẩn bị)
```bash
cd /home/dac-dev/robot-brain-study

# Chỉ build file APK:
./build-a31.sh build

# Build + cài thẳng lên A31 (A31 phải đang cắm + bật USB debugging):
./build-a31.sh install
```
Script tự đặt `JAVA_HOME` sang JBR 21 của Studio để tránh lỗi JDK 11.

### Kiểm tra thiết bị
```bash
/home/dac-dev/Android/Sdk/platform-tools/adb devices
```
(Hiện chưa thấy thiết bị nào — cắm A31 và cho phép USB debugging thì sẽ hiện.)

---

## 9. ĐỐI CHIẾU VỚI LỘ TRÌNH 6 THÁNG CỦA BẠN

| Phần trong lộ trình | Tương ứng ở dự án này |
|---|---|
| Não ↔ MCU (Tháng 4) | Điện thoại ↔ REV Hub |
| Điều khiển motor/servo/PWM (Tháng 2) | `BasicOpMode`, `ConceptScanServo` |
| Giao diện giám sát (Flutter, Tháng 4) | `Telemetry` (ở đây là màn hình native; bạn có thể tự viết app Flutter thay thế sau) |
| Edge AI / vision (Tháng 5) | `ConceptAprilTag*` (Vision 12.0.0) |
| Vòng điều khiển có phản hồi (robot thật, Tháng 6) | OpMode tự hành + IMU/gyro |

> Dự án này là **bản tham chiếu**. Lộ trình vẫn đi theo board Linux + ESP32 vì linh hoạt hơn cho sản phẩm riêng;
> FTC giúp bạn thấy một hệ "điện thoại-làm-não" hoàn chỉnh trông như thế nào.

---

## 10. XỬ LÝ LỖI THƯỜNG GẶP

| Triệu chứng | Nguyên nhân | Cách xử lý |
|---|---|---|
| Sync báo lỗi JDK / "Unsupported class file" | Dùng JDK 11 | Dùng Studio (JBR 21); CLI thì chạy `build-a31.sh` |
| "SDK location not found" | Thiếu `local.properties` | Đã có sẵn; nếu mất, tạo lại dòng `sdk.dir=/home/dac-dev/Android/Sdk` |
| Gradle tải chậm/lỗi mạng | Lần đầu tải dependencies | Kiểm tra mạng, chạy lại; Gradle sẽ cache |
| adb không thấy A31 | Chưa bật USB debugging / chưa "Allow" | Bật Developer options → USB debugging, rút cắm lại, bấm Allow trên máy |
| AGP đòi version cao hơn Studio | Studio quá cũ so với AGP 8.13 | Cập nhật Android Studio, hoặc hạ AGP (hỏi lại để chỉnh an toàn) |

---

## 11. BƯỚC TIẾP THEO GỢI Ý

1. Đọc `BasicOpMode_Linear.java` — hiểu từng dòng (có thể nhờ Claude giải thích).
2. Copy một sample vào `TeamCode/` và đổi tên → OpMode đầu tiên của bạn.
3. Build lên A31 bằng Cách A hoặc B.
4. (Về sau) thay phần giám sát bằng **app Flutter** của bạn, nói chuyện qua Wi-Fi.

---

*Tạo bởi Claude Code — 2026-12-22. Nguồn: FIRST-Tech-Challenge/FtcRobotController @ v12.0.*
