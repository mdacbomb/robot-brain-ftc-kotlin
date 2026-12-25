package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.HardwareMap
import com.qualcomm.robotcore.hardware.Servo
import org.firstinspires.ftc.robotcore.external.Telemetry

/**
 * Arm — subsystem ví dụ: một cánh tay (motor) + một kẹp (servo).
 *
 * Thiết bị cần có trong "Configure Robot":
 *  - DcMotor tên "arm"
 *  - Servo   tên "claw"
 *
 * 👉 Nếu robot của bạn CHƯA có tay/kẹp, hãy bỏ subsystem này khỏi Robot.kt
 *    (xóa dòng `val arm = ...`) để tránh lỗi "device not found" khi chạy.
 */
class Arm(hardwareMap: HardwareMap, private val telemetry: Telemetry) {

    private val armMotor: DcMotor = hardwareMap.get(DcMotor::class.java, "arm")
    private val claw: Servo = hardwareMap.get(Servo::class.java, "claw")

    companion object {
        const val CLAW_OPEN = 0.6     // vị trí servo khi mở kẹp
        const val CLAW_CLOSED = 0.2   // vị trí servo khi đóng kẹp
    }

    init {
        // Giữ tay đứng yên khi công suất = 0 (thay vì thả trôi).
        armMotor.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE
        closeClaw()
    }

    /** Điều khiển tay lên/xuống bằng công suất (-1.0 .. 1.0). */
    fun setPower(power: Double) {
        armMotor.power = power
    }

    fun openClaw() {
        claw.position = CLAW_OPEN
    }

    fun closeClaw() {
        claw.position = CLAW_CLOSED
    }

    fun showTelemetry() {
        telemetry.addData("Arm", "power %.2f | claw %.2f", armMotor.power, claw.position)
    }
}
