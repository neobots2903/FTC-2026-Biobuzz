package org.firstinspires.ftc.teamcode.opmodes.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import org.firstinspires.ftc.teamcode.Robot;

@Autonomous(name = "AutoCornerShoot", group = "Competition")
public class AutoCornerShoot extends LinearOpMode {
    private final Robot robot = new Robot();
// blue auto 1 is 80 inches forward
// blue auto 2 is 23 inches forward, and we need to move to the right a little
    int shotCount = 0;
    @Override
    public void runOpMode() {
        robot.init(hardwareMap);
        robot.Apriltag.telemetryAprilTag(telemetry);
        robot.drive.stop();
        // telemetry.addData("Status", "Initialized");
        // telemetry.update();

        waitForStart();
        robot.drive.leftAndRight(-60.0);
        while (robot.drive.areWeDone()) {
            idle();
            ///Spin shooter up to speed, then spin indexer to feed shooter and then idle
        }
        double distanceFromHive = robot.Apriltag.getDistanceFromHiveStructure();
        double RPM = robot.shooter.distanceToRPM(distanceFromHive);
        robot.shooter.setShooterRPM((int)RPM);
        while (!robot.shooter.readyToShoot()){
            idle();
        }
        robot.shooter.indexSpin(-1.0);
        robot.shooter.spin(-1.0);
        while (shotCount < 4) {
            if (robot.shooter.getRPM() < (RPM - 200)) {
                shotCount++;
            }
        }
        robot.shooter.indexSpin(0.0);
        robot.shooter.shooterStop();
        robot.shooter.spin(0.0);
        //This is where the shooting would happen
        //This is where shooter idle function would happen
        robot.drive.leftAndRight(48.0);
        while (robot.drive.areWeDone()) {
            idle();

        }
        robot.drive.inchesToTicks(-80.0);
        while (robot.drive.areWeDone()) {
            idle();
        }

    }
}
