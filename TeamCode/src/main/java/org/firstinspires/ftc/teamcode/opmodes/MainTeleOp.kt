package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.hardware.Robot

/**
 * MainTeleOp — OpMode điều khiển tay, viết theo mô hình Subsystem.
 *
 * Để ý: OpMode này rất GỌN vì mọi logic phần cứng đã nằm trong các subsystem.
 * OpMode chỉ làm 1 việc: đọc gamepad -> gọi lệnh subsystem.
 *
 * Gamepad 1:
 *  - Cần trái (dọc) : tiến/lùi
 *  - Cần phải (ngang): xoay
 *  - Bumper phải/trái: nâng/hạ tay
 *  - A / B: mở / đóng kẹp
 */
@TeleOp(name = "Main TeleOp (clean)", group = "A - Main")
class MainTeleOp : LinearOpMode() {

    override fun runOpMode() {
        val robot = Robot(hardwareMap, telemetry)

        telemetry.addData("Trạng thái", "Đã khởi tạo - bấm START")
        telemetry.update()

        waitForStart()

        while (opModeIsActive()) {
            // --- Di chuyển ---
            val drive = -gamepad1.left_stick_y.toDouble()
            val turn = gamepad1.right_stick_x.toDouble()
            robot.drivetrain.drivePOV(drive, turn)

            // --- Tay ---
            when {
                gamepad1.right_bumper -> robot.arm.setPower(0.5)
                gamepad1.left_bumper -> robot.arm.setPower(-0.5)
                else -> robot.arm.setPower(0.0)
            }

            // --- Kẹp ---
            if (gamepad1.a) robot.arm.openClaw()
            if (gamepad1.b) robot.arm.closeClaw()

            // --- Telemetry ---
            robot.drivetrain.showTelemetry()
            robot.arm.showTelemetry()
            telemetry.update()
        }
    }
}
