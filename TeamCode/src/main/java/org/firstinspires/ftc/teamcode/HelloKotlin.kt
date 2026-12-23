package org.firstinspires.ftc.teamcode

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.util.ElapsedTime

/**
 * OpMode Kotlin khởi đầu cho đội của bạn.
 *
 * - Đây là nơi bạn viết code (module TeamCode), KHÔNG sửa module FtcRobotController.
 * - Bỏ chú thích @Disabled đã không có ở đây nên OpMode này HIỆN NGAY trong danh sách Driver Station.
 * - Không cần phần cứng thật: OpMode này chỉ in telemetry (chữ hiển thị) nên chạy được cả khi
 *   chưa gắn motor/cảm biến.
 *
 * Cách thêm phần cứng sau này (khi đã cấu hình robot):
 *     private lateinit var motor: DcMotor
 *     motor = hardwareMap.get(DcMotor::class.java, "ten_motor_trong_config")
 *     motor.power = -gamepad1.left_stick_y.toDouble()
 */
@TeleOp(name = "Hello Kotlin", group = "TeamCode")
class HelloKotlin : LinearOpMode() {

    private val runtime = ElapsedTime()

    override fun runOpMode() {
        telemetry.addData("Status", "Đã khởi tạo - bấm START để chạy")
        telemetry.update()

        // Chờ người lái bấm START
        waitForStart()
        runtime.reset()

        // Chạy đến khi bấm STOP
        while (opModeIsActive()) {
            telemetry.addData("Trạng thái", "Đang chạy bằng Kotlin!")
            telemetry.addData("Thời gian", "%.1f giây", runtime.seconds())
            telemetry.addData("Gamepad trái Y", "%.2f", gamepad1.left_stick_y)
            telemetry.update()
        }
    }
}
