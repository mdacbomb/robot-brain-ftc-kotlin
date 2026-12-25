package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import org.firstinspires.ftc.teamcode.subsystems.MecanumDrive

/**
 * MecanumTeleOp — điều khiển robot 4 bánh Mecanum (đi được mọi hướng).
 *
 * Gamepad 1:
 *  - Cần trái (dọc) : tiến/lùi
 *  - Cần trái (ngang): đi ngang (strafe)  ← điểm đặc biệt của Mecanum
 *  - Cần phải (ngang): xoay
 *
 * Yêu cầu cấu hình 4 motor: front_left, front_right, back_left, back_right.
 */
@TeleOp(name = "Mecanum TeleOp (clean)", group = "A - Main")
class MecanumTeleOp : LinearOpMode() {

    override fun runOpMode() {
        val drive = MecanumDrive(hardwareMap, telemetry)

        telemetry.addData("Trạng thái", "Đã khởi tạo - bấm START")
        telemetry.update()

        waitForStart()

        while (opModeIsActive()) {
            val forward = -gamepad1.left_stick_y.toDouble()
            val strafe = gamepad1.left_stick_x.toDouble()
            val turn = gamepad1.right_stick_x.toDouble()

            drive.drive(forward, strafe, turn)

            drive.showTelemetry()
            telemetry.update()
        }
    }
}
