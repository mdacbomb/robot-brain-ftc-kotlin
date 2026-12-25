package org.firstinspires.ftc.teamcode.opmodes

import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import org.firstinspires.ftc.teamcode.subsystems.MecanumDrive

/**
 * AutoDriveByEncoder — tự hành chạy ĐÚNG khoảng cách bằng encoder.
 *
 * Mẫu kịch bản: tiến 24 inch → lùi 12 inch → dừng.
 * Encoder giúp robot đi đúng quãng đường bất kể pin mạnh/yếu (chính xác hơn
 * cách "chạy theo thời gian").
 *
 * Yêu cầu cấu hình 4 motor có encoder: front_left, front_right, back_left, back_right.
 */
@Autonomous(name = "Auto Drive By Encoder (clean)", group = "A - Main")
class AutoDriveByEncoder : LinearOpMode() {

    override fun runOpMode() {
        val drive = MecanumDrive(hardwareMap, telemetry)

        telemetry.addData("Trạng thái", "Sẵn sàng - bấm START")
        telemetry.update()

        waitForStart()
        if (isStopRequested) return

        driveInchesBlocking(drive, 24.0, 0.5)   // tiến 24 inch
        driveInchesBlocking(drive, -12.0, 0.5)  // lùi 12 inch

        telemetry.addData("Trạng thái", "Hoàn tất")
        telemetry.update()
    }

    /** Ra lệnh chạy [inches] inch rồi CHỜ tới khi xong (hoặc bị STOP). */
    private fun driveInchesBlocking(drive: MecanumDrive, inches: Double, speed: Double) {
        drive.startDriveInches(inches, speed)
        while (opModeIsActive() && drive.isBusy()) {
            drive.showTelemetry()
            telemetry.addData("Đang chạy tới", "%.1f inch", inches)
            telemetry.update()
        }
        drive.stop()
    }
}
