package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.util.Range
import org.firstinspires.ftc.robotcore.external.Telemetry

/**
 * Drivetrain — subsystem di chuyển cho robot 2 bánh (tank/arcade).
 *
 * Thiết bị cần có trong "Configure Robot":
 *  - DcMotor tên "left_drive"
 *  - DcMotor tên "right_drive"
 */
class Drivetrain(hardwareMap: HardwareMap, private val telemetry: Telemetry) {

    private val leftDrive: DcMotor = hardwareMap.get(DcMotor::class.java, "left_drive")
    private val rightDrive: DcMotor = hardwareMap.get(DcMotor::class.java, "right_drive")

    init {
        // Một bên đảo chiều để đẩy cần trái lên = robot tiến thẳng.
        leftDrive.direction = DcMotorSimple.Direction.REVERSE
        rightDrive.direction = DcMotorSimple.Direction.FORWARD
        stop()
    }

    /**
     * Lái kiểu POV: [drive] = tiến/lùi, [turn] = xoay trái/phải.
     * Giá trị nên trong khoảng -1.0 .. 1.0 (lấy từ cần gamepad).
     */
    fun drivePOV(drive: Double, turn: Double) {
        val left = Range.clip(drive + turn, -1.0, 1.0)
        val right = Range.clip(drive - turn, -1.0, 1.0)
        setPower(left, right)
    }

    /** Đặt công suất trực tiếp cho hai bánh. */
    fun setPower(left: Double, right: Double) {
        leftDrive.power = left
        rightDrive.power = right
    }

    /** Dừng cả hai bánh. */
    fun stop() = setPower(0.0, 0.0)

    /** In telemetry trạng thái (gọi trong vòng lặp nếu cần). */
    fun showTelemetry() {
        telemetry.addData("Drivetrain", "L %.2f | R %.2f", leftDrive.power, rightDrive.power)
    }
}
