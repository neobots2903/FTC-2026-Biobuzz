package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.Robot;

@TeleOp(name = "Main TeleOp", group = "Competition")
public class TeleOpMain extends LinearOpMode {
    private final Robot robot = new Robot();

    @Override
    public void runOpMode() {
         robot.init(hardwareMap);

        // telemetry.addData("Status", "Initialized");
        // telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            //Resets forward to where ever the robot is facing
            robot.Apriltag.telemetryAprilTag(telemetry);
            if (gamepad1.options){
                robot.drive.yawReset();
            }
            //Drive function
            robot.drive.drive(gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);
            //These 2 spin the intake
            //Output
            if (gamepad2.a){
                robot.shooter.spin(1.0);
            }
            //Intake
            if (gamepad2.x){
                robot.shooter.spin(-1.0);
            }
            //If spin intake button is released, spot spinning intake
            if (gamepad2.aWasReleased()||gamepad2.xWasReleased()){
                robot.shooter.spin(0.0);
            }
            //Shooter control
            if (gamepad2.left_trigger > 0.05){ // maybe make this an else-if under the right trigger?
            robot.shooter.setShooterRPM((int)(3000.0 * gamepad2.left_trigger));
            }
            //Shooting function
            if (gamepad2.right_trigger_pressed){
                double distanceFromHive = robot.Apriltag.getDistanceFromHiveStructure();
                double RPM = robot.shooter.distanceToRPM(distanceFromHive);
                telemetry.addData("\n==== (Right trigger distance %d)", distanceFromHive);
                telemetry.addData("\n==== (Right trigger RPM: %d) ", RPM);
                robot.shooter.setShooterRPM((int)RPM);
            } else {
                robot.shooter.shooterStop();
            }
//            if (robot.shooter.getRPM()>500){
//                robot.Apriltag.setEnabled(false);
//            } else {
//                robot.Apriltag.setEnabled(true);
//            }
            //These 2 set position for shooter
            if (gamepad2.b){
                robot.shooter.shooterMove(0.25);
                //we gotta find the numbers later
            }
            if (gamepad2.y){
                robot.shooter.shooterMove(1.0);
                // find the numbers later
            }
            //Spins index wheel
            if (gamepad2.right_bumper){
                robot.shooter.indexSpin(-1.0);
                //robot.shooter.shooterState();
            } else {
                robot.shooter.indexSpin(0.0);
            }
            // https://gm0.org/en/latest/docs/software/tutorials/gamepad.html
            // robot.drive.driveCartesian(
            //     -gamepad1.left_stick_y,
            //      gamepad1.left_stick_x,
            //      gamepad1.right_stick_x
            // );

            // 2. Arm Trigger (One button kick-starts the state machine)
            // if (gamepad1.y) {
            //     robot.arm.scoreHigh();
            // } else if (gamepad1.b) {
            //     robot.arm.stow();
            // }

            // 3. Heartbeat: advances all subsystem timers & state machines
            // robot.update();

            // 4. Telemetry
            // https://gm0.org/en/latest/docs/software/tutorials/using-telemetry.html
            // telemetry.addData("Arm State", robot.arm.getState());
            // telemetry.update();
            //These show the shooter speed on the driver station
            double shooterSpeed = robot.shooter.getRPM();
            telemetry.addLine(String.format("\n==== (Shooter actual RPM: %d) ", robot.shooter.getRPM()));
            telemetry.addLine(String.format("\n==== (Distance: %.1f)", robot.Apriltag.getDistanceFromHiveStructure()));
            telemetry.addLine(String.format("\n==== (Set point RPM: %.1f) ", robot.shooter.getSetPoint()));
            telemetry.update();
        }
    }
}
