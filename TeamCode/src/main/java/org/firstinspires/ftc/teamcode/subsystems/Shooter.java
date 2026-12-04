package org.firstinspires.ftc.teamcode.subsystems;

import com.arcrobotics.ftclib.util.LUT;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.arcrobotics.ftclib.util.InterpLUT;
import com.qualcomm.robotcore.hardware.VoltageSensor;

public class Shooter {
    double shooterPowah = 0.0;
    DcMotorEx shooterMotor;
    Servo shooterServo;
    private DcMotor intakeMotor;
    private DcMotorEx intakeFlywheel;
    private final VoltageSensor voltage;
    private boolean pollenNectar = true; //pollen is true, nectar is false
    private final double pollenSpeed = 0.82;
    private final double nectarSpeed = 0.78;
    double shooterVelocitySetPoint = 0;
    double shooterMotorTicks = 28;
    private static final double F = 18.2; //The F in PID tuning
    private static final double tuningVoltage = 12.0; //The baseline voltage for tuning
    private final InterpLUT distanceTable =new InterpLUT();
///Shooter motor has 28 encoder ticks and no gear reduction, shooter flywheel diameter is 3.5 inches
    public void spin(double power) {
        intakeMotor.setPower(power);
    }


    public Shooter(DcMotorEx sMotor, DcMotor iMotor, Servo sAdjuster, DcMotorEx indexMotor, VoltageSensor inVoltage) {
        shooterMotor = sMotor;
        shooterServo = sAdjuster;
        intakeMotor = iMotor;
        intakeFlywheel = indexMotor;
        voltage = inVoltage;
        shooterMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        shooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        distanceTable.add(0.0, 1000); // MAY BE TOO LOW
        distanceTable.add(40.0, 2000);
        distanceTable.add(55.4,2500.0);
        distanceTable.add(64.0,2750.0);
        distanceTable.add(75.0, 3000.0);
        distanceTable.add(80, 3100);
        distanceTable.createLUT();
    }
    public void indexSpin(double indexSpeed){intakeFlywheel.setPower(indexSpeed);}
    /*public void shooterSpin(double rightTriggerValue){
        this.shooterPowah = rightTriggerValue;
        shooterMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
       if (pollenNectar) {
           shooterMotor.setPower(rightTriggerValue * pollenSpeed);
       }
       else {
           shooterMotor.setPower(rightTriggerValue * nectarSpeed);
       }*/
        /*if (getRPM()>1000){
            intakeFlywheel.setPower(-1.0);
        } else {
            intakeFlywheel.setPower(0.0);
        }

    };*/

    public void shooterMove(double move){
        shooterServo.setPosition(move);
    }
    public double getShooterSpeed(){
        return shooterPowah;
    }
    public int getRPM () {
        return (int)(shooterMotor.getVelocity() * 60) / 28;
    }
    //Checks if shooter is at correct RPM
    public boolean readyToShoot () {
        if (shooterVelocitySetPoint <= 0) {
            return false;
        }
        return (shooterVelocitySetPoint + 200) > getRPM() && getRPM() > (shooterVelocitySetPoint - 200);
    }
    public void shooterState(){
        this.pollenNectar = !pollenNectar;
    }
    /*Function below calculates shooter ticks per second by dividing RPM by 60 seconds and
    multiplies that result by 28, aka the shooter motor ticks per revolution*/
    public void setShooterRPM(int RPM){
        double vM = (tuningVoltage/voltage.getVoltage());

        //P was 1.17: Possible to do (F * (12 / voltage)) to compensate?
        shooterMotor.setVelocityPIDFCoefficients((F * vM) * 0.5,0.0,0.0,F * vM);
        shooterVelocitySetPoint = RPM;
        double shooterVelocity = (RPM / 60.0) * shooterMotorTicks;
        shooterMotor.setVelocity(shooterVelocity);
    }
    public double distanceToRPM(double distance){
        if (distance <= 0.0){
            return 2500.0; // Fallback RPM if no AprilTag has been seen yet
        }
        if (distance >= 80.0){
            return distanceTable.get(80.0) + 50; // Clamp to max distance in table
        }
        return distanceTable.get(distance) + 50;
    }
    public double getSetPoint(){
        return shooterVelocitySetPoint;
    }
    public void shooterStop(){
        shooterMotor.setPower(0.0);
        shooterVelocitySetPoint = 0.0;
    }
}

