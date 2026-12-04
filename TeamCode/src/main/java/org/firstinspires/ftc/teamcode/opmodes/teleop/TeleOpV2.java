package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.Robot;

/*
 * === CONTROLS ===
 *
 * Controller 1 (Driver):
 *   Left Stick       - Drive / Strafe (field-centric)
 *   Right Stick X    - Rotate
 *   Options / Start  - Reset field-centric forward heading (yaw)
 *
 * Controller 2 (Operator):
 *   Right Trigger    - Auto-Shoot (spin flywheel to AprilTag RPM + trim, auto-feed when ready)
 *   Right Bumper     - Force Feed (manual indexer override)
 *   Left Trigger     - Intake
 *   Left Bumper      - Unjam / Outtake (reverse intake + indexer)
 *   Y                - Toggle shooter servo (0.25 <-> 1.0)
 *   D-Pad Up / Down  - Trim shooter RPM (+50 / -50)
 *   D-Pad Left       - Reset RPM trim to 0
 */
@TeleOp(name = "Main TeleOp V2", group = "Competition")
public class TeleOpV2 extends LinearOpMode {
    private final Robot robot = new Robot();

    @Override
    public void runOpMode() {
        robot.init(hardwareMap);

        int rpmTrim = 0;
        boolean shooterServoHigh = false;

        waitForStart();

        while (opModeIsActive()) {
            // Update AprilTag vision
            robot.Apriltag.telemetryAprilTag(telemetry);

            // --- CONTROLLER 1 (DRIVER) ---
            // Resets forward to wherever the robot is facing
            if (gamepad1.options) {
                robot.drive.yawReset();
            }
            robot.drive.drive(gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);

            // --- CONTROLLER 2 (OPERATOR) ---

            // D-Pad: Trim shooter RPM up/down by 50 (Left resets trim to 0)
            if (gamepad2.dpadUpWasPressed()) {
                rpmTrim += 50;
            }
            if (gamepad2.dpadDownWasPressed()) {
                rpmTrim -= 50;
            }
            if (gamepad2.dpadLeftWasPressed()) {
                rpmTrim = 0;
            }

            // Y: Toggle shooter servo between 0.25 and 1.0
            if (gamepad2.yWasPressed()) {
                shooterServoHigh = !shooterServoHigh;
                if (shooterServoHigh) {
                    robot.shooter.shooterMove(1.0);
                } else {
                    robot.shooter.shooterMove(0.25);
                }
            }

            // Left Bumper = Unjam (reverse intake + indexer), Left Trigger = Intake
            if (gamepad2.left_bumper) {
                robot.shooter.spin(1.0);
            } else if (gamepad2.left_trigger > 0.1) {
                robot.shooter.spin(-1.0);
            } else {
                robot.shooter.spin(0.0);
            }

            // Right Trigger = One-Button Auto-Shoot (spin flywheel to AprilTag RPM + trim)
            boolean autoShootHeld = gamepad2.right_trigger > 0.1;
            double distanceFromHive = robot.Apriltag.getDistanceFromHiveStructure();

            if (autoShootHeld) {
                int targetRPM = (int) robot.shooter.distanceToRPM(distanceFromHive) + rpmTrim;
                if (targetRPM < 0) {
                    targetRPM = 0;
                }
                robot.shooter.setShooterRPM(targetRPM);
            } else {
                robot.shooter.shooterStop();
            }

            // Indexer: LB = Unjam reverse, RB = Force feed, RT + readyToShoot = Auto-feed
            if (gamepad2.left_bumper) {
                robot.shooter.indexSpin(-1.0);
            } else if (gamepad2.right_bumper) {
                robot.shooter.indexSpin(1.0);
            } else if (autoShootHeld && robot.shooter.readyToShoot()) {
                robot.shooter.indexSpin(1.0);
            } else {
                robot.shooter.indexSpin(0.0);
            }

            // Telemetry
            telemetry.addData("Shooter Actual RPM", robot.shooter.getRPM());
            telemetry.addData("Target RPM", "%.0f (Trim: %+d)", robot.shooter.getSetPoint(), rpmTrim);
            telemetry.addData("Ready To Shoot", robot.shooter.readyToShoot());
            if (distanceFromHive <= 0.0) {
                telemetry.addData("Distance", "NO TAG (Using default 2500 RPM)");
            } else {
                telemetry.addData("Distance", "%.1f in", distanceFromHive);
            }
            telemetry.addData("Shooter Servo", shooterServoHigh ? "1.0" : "0.25");
            telemetry.update();
        }
    }
}
