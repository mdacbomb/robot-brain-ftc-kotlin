# 📱 Hướng dẫn sử dụng & kết nối — FtcRobotController (bản Kotlin)

> Tài liệu tiếng Việt cho người mới. Áp dụng cho bản copy Kotlin này (FtcRobotController v12.0).
> Mục tiêu: hiểu cách **cài app lên điện thoại Android (làm "bộ não" robot)**, **kết nối điều khiển**, và **chạy chương trình (OpMode)**.

---

## 1. Hiểu mô hình: RC và DS

FTC dùng **2 vai trò**:

| Vai trò | Viết tắt | Là gì | Trong dự án này |
|---|---|---|---|
| **Robot Controller** | **RC** | "Bộ não" — app chạy trên điện thoại gắn trên robot, điều khiển motor/servo/cảm biến | Chính là app bạn build từ dự án này |
| **Driver Station** | **DS** | "Tay cầm" — app trên điện thoại thứ hai để chọn & bấm chạy chương trình | App riêng, hoặc dùng trình duyệt (xem Mục 4) |

```
[Điện thoại DS] ──Wi-Fi Direct──> [Điện thoại RC = app này] ──USB/cổng──> motor · servo · cảm biến
   (điều khiển)                        (bộ não)
```

---

## 2. Build & cài app RC lên điện thoại

1. Mở thư mục dự án này bằng **Android Studio** (`File ▸ Open…`).
2. Chờ **Gradle Sync** xong (Android Studio tự dùng JDK 17 bên trong nó).
3. Cắm điện thoại Android vào máy tính bằng cáp USB.
4. Trên điện thoại: bật **Chế độ nhà phát triển** → bật **USB debugging**.
   - (Bật nhà phát triển: *Cài đặt ▸ Giới thiệu điện thoại ▸ bấm "Số hiệu bản tạo" 7 lần*.)
5. Trong Android Studio: chọn cấu hình chạy **TeamCode** → bấm **▶ Run**.
6. App **"FTC Robot Controller"** được cài lên điện thoại. Mở nó lên → điện thoại này giờ là **RC (bộ não)**.

> ⚠️ Không cài app RC từ Google Play — từ 2021 FIRST đã gỡ khỏi Play. App bạn tự build chính là RC.

---

## 3. Cấu hình phần cứng (Configure Robot)

Trước khi chạy chương trình thật, RC cần biết có những thiết bị nào.

1. Mở app RC → menu **⋮ (góc trên phải)** → **Configure Robot**.
2. **New** → đặt tên (vd `test`).
3. Thêm thiết bị theo cổng, **đặt tên** cho từng cái. Ví dụ:
   - Motor port 0 → tên `left_drive`
   - Motor port 1 → tên `right_drive`
4. **Save** → **Activate** (kích hoạt).

> 📌 **Tên này rất quan trọng**: trong code Kotlin bạn gọi đúng tên đó:
> ```kotlin
> leftDrive = hardwareMap.get(DcMotor::class.java, "left_drive")
> ```
> Tên trong code và tên trong Configure Robot **phải trùng khít**, nếu sai sẽ báo lỗi "device not found".

---

## 4. Kết nối để điều khiển

### Cách A — Chỉ 1 điện thoại (dùng trình duyệt) ✅ hợp với bạn khi mới học

Không cần điện thoại DS thứ hai. Dùng **Management Console** trên trình duyệt:

1. Mở app RC trên điện thoại → nó tạo mạng **Wi-Fi Direct** tên kiểu `FTC-xxxx`.
   - Xem/đổi mật khẩu: menu **⋮ ▸ Program & Manage ▸ ...** hoặc màn hình chính hiện tên + passphrase.
2. Trên **máy tính (hoặc điện thoại khác)**: vào *Cài đặt Wi-Fi* → kết nối tới mạng `FTC-xxxx` (nhập passphrase hiện trên màn RC).
3. Mở trình duyệt → gõ địa chỉ: **`http://192.168.49.1:8080`**
4. Giao diện hiện ra, bạn có thể:
   - **Configure Robot** — cấu hình phần cứng (như Mục 3).
   - **Blocks / OnBotJava** — lập trình ngay trên trình duyệt.
   - **Manage ▸ Self Inspect** — kiểm tra trạng thái, version (phải **12.0**).
   - Xem **Logs**.

> ❗ Giới hạn: trang `:8080` **không lái robot bằng gamepad** được. Để bấm INIT/START và lái, cần app Driver Station (Cách B). Nhưng để **viết code, build, cấu hình, xem log** thì Cách A là đủ cho giai đoạn học.

### Cách B — 2 điện thoại (chuẩn thi đấu)

1. Điện thoại thứ hai: cài app **FTC Driver Station**.
   - Không có trên Google Play → tải file **APK** từ: https://github.com/FIRST-Tech-Challenge/FtcRobotController/releases (bản **v12.0**, mục *Assets*) → copy vào máy → cài (cho phép "nguồn không xác định").
   - ⚠️ Version DS **phải khớp** version RC (cùng v12.0), nếu lệch sẽ không kết nối được.
2. Mở app DS → nó tự tìm và xin ghép đôi với mạng Wi-Fi Direct của RC → **xác nhận trên màn RC**.
3. Kết nối xong → cắm **gamepad** (tay cầm) vào điện thoại DS qua cáp OTG.

---

## 5. Chạy một OpMode (chương trình)

Trên **Driver Station** (app hoặc, với vài thao tác, qua giao diện web):

1. Chọn OpMode từ menu thả xuống. Có 2 loại:
   - **TeleOp** — điều khiển tay bằng gamepad.
   - **Autonomous** — robot tự chạy theo code.
2. Bấm **INIT** → chạy phần khởi tạo (lấy hardware, v.v.).
3. Bấm **▶ START** → chương trình chạy.
4. Bấm **■ STOP** để dừng.

> Các OpMode mẫu trong bản này có đuôi **"(Kotlin)"** trong tên. Hầu hết đang để `@Disabled` (bị ẩn) — muốn hiện cái nào, mở file `.kt` đó và **xóa dòng `@Disabled`**, rồi build lại.

---

## 6. Viết OpMode Kotlin của riêng bạn

Code của bạn đặt trong module **`TeamCode`** (KHÔNG sửa module `FtcRobotController`).

- File mẫu có sẵn: `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/HelloKotlin.kt`
  → OpMode này **không có `@Disabled`** nên hiện ngay, và **chạy được dù chưa gắn phần cứng** (chỉ in telemetry).

Mẫu tối giản:
```kotlin
package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp

@TeleOp(name = "Thử nghiệm của tôi", group = "TeamCode")
class ViDuCuaToi : LinearOpMode() {
    override fun runOpMode() {
        telemetry.addData("Trạng thái", "Sẵn sàng")
        telemetry.update()

        waitForStart()               // chờ bấm START

        while (opModeIsActive()) {    // chạy đến khi bấm STOP
            telemetry.addData("Gamepad Y", gamepad1.left_stick_y)
            telemetry.update()
        }
    }
}
```

Thêm phần cứng (sau khi đã Configure Robot):
```kotlin
import com.qualcomm.robotcore.hardware.DcMotor

private lateinit var motor: DcMotor
// trong runOpMode(), trước waitForStart():
motor = hardwareMap.get(DcMotor::class.java, "left_drive")  // tên trùng Configure Robot
// trong vòng while:
motor.power = -gamepad1.left_stick_y.toDouble()
```

---

## 7. Lỗi thường gặp

| Hiện tượng | Nguyên nhân & cách xử lý |
|---|---|
| DS không kết nối được RC | Version DS ≠ RC. Cài DS đúng **v12.0**. |
| "device not found" khi chạy | Tên trong `hardwareMap.get(..., "ten")` không trùng Configure Robot, hoặc chưa Activate cấu hình. |
| Không mở được `192.168.49.1:8080` | Máy tính chưa nối đúng mạng Wi-Fi `FTC-xxxx` của RC. |
| OpMode không hiện trong danh sách | File còn dòng `@Disabled` → xóa đi, build lại. |
| App build nhưng cài không lên | Chưa bật USB debugging, hoặc chưa "Allow" trên điện thoại khi cắm cáp. |

---

## 8. Tham khảo

- Tài liệu chính thức FIRST: https://ftc-docs.firstinspires.org
- Cập nhật app DS (side-load APK): https://ftc-docs.firstinspires.org/ftc_sdk/updating/ds_app/Updating-the-DS-App.html
- Cấu hình thiết bị Android: https://ftc-docs.firstinspires.org/programming_resources/shared/configuring_android/Configuring-Your-Android-Devices.html

> Xem thêm `KOTLIN-CONVERSION.md` để biết bản này đã chuyển gì sang Kotlin, và `NGHIEN-CUU.md` cho ghi chú nghiên cứu tổng quan.
