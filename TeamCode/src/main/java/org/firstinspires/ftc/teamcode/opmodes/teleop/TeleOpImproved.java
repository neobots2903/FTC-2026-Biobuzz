package org.firstinspires.ftc.teamcode.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.Robot;

@TeleOp(name = "Improved TeleOp", group = "Competition")
public class TeleOpImproved extends LinearOpMode {
    private final Robot robot = new Robot();


    @Override
    public void runOpMode() {
         robot.init(hardwareMap);
         //shooter state (POLLEN vs NECTAR)
         boolean shooterStateSwap = false;
         int shooterFlywheelRPM = 0;



        // telemetry.addData("Status", "Initialized");
        // telemetry.update();

        waitForStart();
        robot.shooter.shooterMove(0.25);
        while (opModeIsActive()) {
            //Resets forward to where ever the robot is facing
            robot.Apriltag.telemetryAprilTag(telemetry);
            if (gamepad1.options){
                robot.drive.yawReset();
            }
            //Drive function
            robot.drive.drive(gamepad1.left_stick_y, -gamepad1.left_stick_x, -gamepad1.right_stick_x);
            //Intake spinner controls
            if (gamepad2.right_trigger_pressed && robot.shooter.readyToShoot()){
                robot.shooter.spin(-1.0);
            } else if(gamepad2.left_bumper) {
                robot.shooter.spin(1.0);
            } else if(gamepad2.left_trigger_pressed){
                robot.shooter.spin(-1.0);
            } else {
                robot.shooter.spin(0.0);
            }
            //indexer controls
            if (gamepad2.right_trigger_pressed && robot.shooter.readyToShoot()){
                robot.shooter.indexSpin(1.0);
            } else if(gamepad2.left_bumper){
                robot.shooter.indexSpin(-1.0);
            } else if(gamepad2.right_bumper){
                robot.shooter.indexSpin(1.0);
            } else {
                robot.shooter.indexSpin(0.0);
            }

            //Shooter flywheel controls
            if (gamepad2.right_trigger_pressed){
                double distanceFromHive = robot.Apriltag.getDistanceFromHiveStructure();
                double RPM = robot.shooter.distanceToRPM(distanceFromHive) + shooterFlywheelRPM;
                telemetry.addData("\n==== (Right trigger distance %d)", distanceFromHive);
                telemetry.addData("\n==== (Right trigger RPM: %d) ", RPM);
                robot.shooter.setShooterRPM((int)RPM);
            } else if(gamepad2.left_bumper){
                robot.shooter.setShooterRPM(-10000);
            } else {
                robot.shooter.shooterStop();
            }
//split if statements based on mechanisim, not button press

//            if (robot.shooter.getRPM()>500){
//                robot.Apriltag.setEnabled(false);
//            } else {
//                robot.Apriltag.setEnabled(true);
//            }
            //These 2 set position for shooter
            if (gamepad2.yWasPressed()){
                shooterStateSwap = !shooterStateSwap;
                if(shooterStateSwap) {
                    robot.shooter.shooterMove(1.0);
                } else {
                    robot.shooter.shooterMove(0.25);
                }
            }
            //Spins index wheel

            if(gamepad2.dpad_up){
                shooterFlywheelRPM = shooterFlywheelRPM + 50;
            } else if(gamepad2.dpad_down) {
                shooterFlywheelRPM = shooterFlywheelRPM - 50;
            } else if(gamepad2.dpad_left){
                shooterFlywheelRPM = 0;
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
