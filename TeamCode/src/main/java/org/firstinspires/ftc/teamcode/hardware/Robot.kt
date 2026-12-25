package org.firstinspires.ftc.teamcode.hardware

import com.qualcomm.robotcore.hardware.HardwareMap
import org.firstinspires.ftc.robotcore.external.Telemetry
import org.firstinspires.ftc.teamcode.subsystems.Arm
import org.firstinspires.ftc.teamcode.subsystems.Drivetrain

/**
 * Robot — lớp "Hardware Class": gom TẤT CẢ subsystem vào MỘT chỗ.
 *
 * Mô hình: Subsystem + Hardware Class
 *  - OpMode KHÔNG trực tiếp đụng tới motor/servo.
 *  - OpMode chỉ tạo `val robot = Robot(hardwareMap, telemetry)` rồi gọi
 *    `robot.drivetrain.drivePOV(...)`, `robot.arm.openClaw()`, v.v.
 *
 * Tạo đối tượng này trong `runOpMode()` (trước `waitForStart()`); khi đó
 * `hardwareMap` đã sẵn sàng, các subsystem sẽ tự lấy phần cứng trong `init`.
 *
 * ⚠️ Tên thiết bị dùng trong các subsystem PHẢI trùng với tên bạn đặt ở
 *    "Configure Robot" trên app Robot Controller (xem HUONG-DAN-SU-DUNG.md mục 3).
 */
class Robot(hardwareMap: HardwareMap, val telemetry: Telemetry) {

    val drivetrain = Drivetrain(hardwareMap, telemetry)
    val arm = Arm(hardwareMap, telemetry)
}
