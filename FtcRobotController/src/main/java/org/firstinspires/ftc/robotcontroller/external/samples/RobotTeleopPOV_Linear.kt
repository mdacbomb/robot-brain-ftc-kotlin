/* Copyright (c) 2017 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package org.firstinspires.ftc.robotcontroller.external.samples

import com.qualcomm.robotcore.eventloop.opmode.Disabled
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.qualcomm.robotcore.eventloop.opmode.TeleOp
import com.qualcomm.robotcore.hardware.DcMotor
import com.qualcomm.robotcore.hardware.DcMotorSimple
import com.qualcomm.robotcore.hardware.Servo
import com.qualcomm.robotcore.util.Range

/*
 * This OpMode executes a POV Game style Teleop for a direct drive robot
 * The code is structured as a LinearOpMode
 *
 * In this mode the left stick moves the robot FWD and back, the Right stick turns left and right.
 * It raises and lowers the arm using the Gamepad Y and A buttons respectively.
 * It also opens and closes the claws slowly using the left and right Bumper buttons.
 *
 * Use Android Studio to Copy this Class, and Paste it into your team's code folder with a new name.
 * Remove or comment out the @Disabled line to add this OpMode to the Driver Station OpMode list
 */

@TeleOp(name = "Robot: Teleop POV (Kotlin)", group = "Robot")
@Disabled
class RobotTeleopPOV_Linear : LinearOpMode() {

    /* Declare OpMode members. */
    lateinit var leftDrive: DcMotor
    lateinit var rightDrive: DcMotor
    lateinit var leftArm: DcMotor
    lateinit var leftClaw: Servo
    lateinit var rightClaw: Servo

    var clawOffset = 0.0

    override fun runOpMode() {
        var left: Double
        var right: Double
        var drive: Double
        var turn: Double
        var max: Double

        // Define and Initialize Motors
        leftDrive = hardwareMap.get(DcMotor::class.java, "left_drive")
        rightDrive = hardwareMap.get(DcMotor::class.java, "right_drive")
        leftArm = hardwareMap.get(DcMotor::class.java, "left_arm")

        // To drive forward, most robots need the motor on one side to be reversed, because the axles point in opposite directions.
        // Pushing the left stick forward MUST make robot go forward. So adjust these two lines based on your first test drive.
        // Note: The settings here assume direct drive on left and right wheels.  Gear Reduction or 90 Deg drives may require direction flips
        leftDrive.direction = DcMotorSimple.Direction.REVERSE
        rightDrive.direction = DcMotorSimple.Direction.FORWARD

        // If there are encoders connected, switch to RUN_USING_ENCODER mode for greater accuracy
        // leftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        // rightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Define and initialize ALL installed servos.
        leftClaw = hardwareMap.get(Servo::class.java, "left_hand")
        rightClaw = hardwareMap.get(Servo::class.java, "right_hand")
        leftClaw.position = MID_SERVO
        rightClaw.position = MID_SERVO

        // Send telemetry message to signify robot waiting;
        telemetry.addData(">", "Robot Ready.  Press START.")    //
        telemetry.update()

        // Wait for the game to start (driver presses START)
        waitForStart()

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

            // Run wheels in POV mode (note: The joystick goes negative when pushed forward, so negate it)
            // In this mode the Left stick moves the robot fwd and back, the Right stick turns left and right.
            // This way it's also easy to just drive straight, or just turn.
            drive = -gamepad1.left_stick_y.toDouble()
            turn = gamepad1.right_stick_x.toDouble()

            // Combine drive and turn for blended motion.
            left = drive + turn
            right = drive - turn

            // Normalize the values so neither exceed +/- 1.0
            max = Math.max(Math.abs(left), Math.abs(right))
            if (max > 1.0) {
                left /= max
                right /= max
            }

            // Output the safe vales to the motor drives.
            leftDrive.power = left
            rightDrive.power = right

            // Use gamepad left & right Bumpers to open and close the claw
            if (gamepad1.right_bumper)
                clawOffset += CLAW_SPEED
            else if (gamepad1.left_bumper)
                clawOffset -= CLAW_SPEED

            // Move both servos to new position.  Assume servos are mirror image of each other.
            clawOffset = Range.clip(clawOffset, -0.5, 0.5)
            leftClaw.position = MID_SERVO + clawOffset
            rightClaw.position = MID_SERVO - clawOffset

            // Use gamepad buttons to move arm up (Y) and down (A)
            if (gamepad1.y)
                leftArm.power = ARM_UP_POWER
            else if (gamepad1.a)
                leftArm.power = ARM_DOWN_POWER
            else
                leftArm.power = 0.0

            // Send telemetry message to signify robot running;
            telemetry.addData("claw", "Offset = %.2f", clawOffset)
            telemetry.addData("left", "%.2f", left)
            telemetry.addData("right", "%.2f", right)
            telemetry.update()

            // Pace this loop so jaw action is reasonable speed.
            sleep(50)
        }
    }

    companion object {
        const val MID_SERVO = 0.5
        const val CLAW_SPEED = 0.02                 // sets rate to move servo
        const val ARM_UP_POWER = 0.45
        const val ARM_DOWN_POWER = -0.45
    }
}
