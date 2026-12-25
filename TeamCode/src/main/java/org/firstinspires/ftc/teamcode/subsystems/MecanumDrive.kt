package org.firstinspires.ftc.teamcode.subsystems

import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.HardwareMap
import org.firstinspires.ftc.robotcore.external.Telemetry
import kotlin.math.abs
import kotlin.math.max

/**
 * MecanumDrive — subsystem di chuyển cho robot 4 bánh Mecanum.
 *
 * Khác bánh thường: Mecanum cho phép **đi ngang (strafe)** mà không cần xoay.
 *
 * Thiết bị cần có trong "Configure Robot" (4 DcMotor):
 *  - "front_left"  "front_right"  "back_left"  "back_right"
 *
 * Hỗ trợ 2 chế độ:
 *  - TeleOp: [drive] — trộn 3 trục (tiến/ngang/xoay).
 *  - Autonomous: [startDriveInches] + [isBusy] — chạy đúng số inch bằng encoder.
 *
 * ⚠️ Các hằng số encoder bên dưới là CHO MOTOR CỤ THỂ. Sửa lại cho đúng motor
 *    của bạn (xem thông số nhà sản xuất), nếu không robot chạy sai khoảng cách.
 */
class MecanumDrive(hardwareMap: HardwareMap, private val telemetry: Telemetry) {

    private val frontLeft: DcMotor = hardwareMap.get(DcMotor::class.java, "front_left")
    private val frontRight: DcMotor = hardwareMap.get(DcMotor::class.java, "front_right")
    private val backLeft: DcMotor = hardwareMap.get(DcMotor::class.java, "back_left")
    private val backRight: DcMotor = hardwareMap.get(DcMotor::class.java, "back_right")

    private val motors = listOf(frontLeft, frontRight, backLeft, backRight)

    companion object {
        // --- Thông số encoder (ví dụ: goBILDA 5202, 312 RPM). SỬA cho motor của bạn. ---
        const val COUNTS_PER_MOTOR_REV = 537.7      // xung encoder / 1 vòng trục ra
        const val DRIVE_GEAR_REDUCTION = 1.0        // tỉ số giảm tốc ngoài (nếu có)
        const val WHEEL_DIAMETER_INCHES = 3.78      // đường kính bánh (inch), 96mm ≈ 3.78"
        const val COUNTS_PER_INCH =
            COUNTS_PER_MOTOR_REV * DRIVE_GEAR_REDUCTION / (WHEEL_DIAMETER_INCHES * Math.PI)
    }

    init {
        // Bên trái đảo chiều để tiến thẳng. (Tùy cách lắp, có thể phải đổi.)
        frontLeft.direction = DcMotorSimple.Direction.REVERSE
        backLeft.direction = DcMotorSimple.Direction.REVERSE
        frontRight.direction = DcMotorSimple.Direction.FORWARD
        backRight.direction = DcMotorSimple.Direction.FORWARD

        motors.forEach { it.zeroPowerBehavior = DcMotor.ZeroPowerBehavior.BRAKE }
        resetEncoders()
    }

    /** Về 0 encoder rồi chuyển sang chế độ chạy có encoder (dùng cho TeleOp). */
    fun resetEncoders() {
        motors.forEach { it.mode = DcMotor.RunMode.STOP_AND_RESET_ENCODER }
        motors.forEach { it.mode = DcMotor.RunMode.RUN_USING_ENCODER }
    }

    /**
     * TeleOp — trộn 3 trục điều khiển:
     *  @param forward tiến (+) / lùi (-)
     *  @param strafe  sang phải (+) / trái (-)
     *  @param turn    xoay phải (+) / trái (-)
     * Giá trị thường lấy từ cần gamepad (-1.0 .. 1.0).
     */
    fun drive(forward: Double, strafe: Double, turn: Double) {
        if (frontLeft.mode == DcMotor.RunMode.RUN_TO_POSITION) {
            motors.forEach { it.mode = DcMotor.RunMode.RUN_USING_ENCODER }
        }
        var fl = forward + strafe + turn
        var fr = forward - strafe - turn
        var bl = forward - strafe + turn
        var br = forward + strafe - turn

        // Chuẩn hóa để không vượt quá 1.0 (giữ đúng tỉ lệ giữa các bánh).
        val maxMag = max(1.0, max(abs(fl), max(abs(fr), max(abs(bl), abs(br)))))
        fl /= maxMag; fr /= maxMag; bl /= maxMag; br /= maxMag

        frontLeft.power = fl
        frontRight.power = fr
        backLeft.power = bl
        backRight.power = br
    }

    /**
     * Autonomous — bắt đầu chạy THẲNG đúng [inches] inch bằng encoder.
     * Gọi hàm này một lần, sau đó lặp `while (opModeIsActive() && drive.isBusy())`.
     * @param inches số inch (dương = tiến, âm = lùi)
     * @param speed  tốc độ 0.0 .. 1.0
     */
    fun startDriveInches(inches: Double, speed: Double) {
        val delta = (inches * COUNTS_PER_INCH).toInt()
        motors.forEach {
            it.targetPosition = it.currentPosition + delta
            it.mode = DcMotor.RunMode.RUN_TO_POSITION
            it.power = abs(speed)
        }
    }

    /** Còn bánh nào đang chạy tới đích không? */
    fun isBusy(): Boolean = motors.any { it.isBusy }

    /** Dừng và trả về chế độ TeleOp bình thường. */
    fun stop() {
        motors.forEach { it.power = 0.0 }
        motors.forEach { it.mode = DcMotor.RunMode.RUN_USING_ENCODER }
    }

    fun showTelemetry() {
        telemetry.addData("Mecanum pos", "FL %d | FR %d | BL %d | BR %d",
            frontLeft.currentPosition, frontRight.currentPosition,
            backLeft.currentPosition, backRight.currentPosition)
    }
}
