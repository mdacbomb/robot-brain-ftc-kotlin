package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.hardware.Robot

/**
 * MainAutonomous — OpMode tự hành đơn giản, cũng dùng chung các subsystem.
 *
 * Ví dụ: tiến thẳng 1 giây rồi dừng. Thay phần "// KỊCH BẢN" bằng chuỗi lệnh
 * của bạn (dùng robot.drivetrain / robot.arm).
 */
@Autonomous(name = "Main Autonomous (clean)", group = "A - Main")
class MainAutonomous : LinearOpMode() {

    override fun runOpMode() {
        val robot = Robot(hardwareMap, telemetry)

        telemetry.addData("Trạng thái", "Sẵn sàng tự hành - bấm START")
        telemetry.update()

        waitForStart()
        if (isStopRequested) return

        // --- KỊCH BẢN tự hành ---
        robot.drivetrain.setPower(0.5, 0.5)   // tiến
        sleep(1000)                           // trong 1 giây
        robot.drivetrain.stop()               // dừng
    }
}
