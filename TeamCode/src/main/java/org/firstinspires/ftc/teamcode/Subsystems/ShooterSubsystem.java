package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.Constants;

public class ShooterSubsystem {
    private DcMotorEx leftFlywheel;
    private DcMotorEx rightFlywheel;
    private double testRPM;
    private double testPower;
    private double currentPosition;
    private double lastPosition;
    private double requestedPower;
    private static boolean manualToggle = false;

    private boolean leftHiveStatus = false;
    private boolean rightHiveStatus = true;


    public ShooterSubsystem (OpMode opMode) {
        leftFlywheel = opMode.hardwareMap.get(DcMotorEx.class, "leftFlywheel");
        rightFlywheel = opMode.hardwareMap.get(DcMotorEx.class, "rightFlywheel");

        leftFlywheel.setDirection(Constants.PayloadConstants.kLeftFlywheelDirection);
        rightFlywheel.setDirection(Constants.PayloadConstants.kRightFlywheelDirection);

        leftFlywheel.setZeroPowerBehavior(Constants.PayloadConstants.kLeftFlywheelZeroPowerMode);
        rightFlywheel.setZeroPowerBehavior(Constants.PayloadConstants.kRightFlywheelZeroPowerMode);

        leftFlywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightFlywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }
    //RPM
    public void increaseRPM(double rpm) {
        testRPM += rpm;
    }
    public void decreaseRPM(double rpm) {
        testRPM -= rpm;
    }
    public void setTestRPM(double rpm) {
        testRPM = rpm;
    }
    public double getTestRPM() {
        return testRPM;
    }
    public double getRPM() {
        return getLeftVelocity() * 60 /28;
    }
    public void setRPM(double rpm) {
        leftFlywheel.setVelocity(rpm * 28 / 60);
        rightFlywheel.setVelocity(rpm * 28 / 60);
    }

    //VELOCITY
    public double getLeftVelocity() {
        return leftFlywheel.getVelocity();
    }
    public double getRightVelocity() {
        return rightFlywheel.getVelocity();
    }
    public void setVelocity(double velocity) {
        leftFlywheel.setVelocity(velocity);
        rightFlywheel.setVelocity(velocity);
    }

    //POWER
    public void setPower(double power) {
        leftFlywheel.setPower(power);
        rightFlywheel.setPower(power);
    }
    public void setLeftFlywheelPower(double power) {
        leftFlywheel.setPower(power);
    }
    public void setRightFlywheel(double power) {
        rightFlywheel.setPower(power);
    }
    public void increasePower(double power) {
        testPower += power;
    }
    public void decreasePower(double power) {
        testPower -= power;
    }
    public void setTestPower(double power) {
        testPower = power;
    }
    public double getTestPower() {
        return testPower;
    }

    //POSITION
    public double getLeftCP() {
        return leftFlywheel.getCurrentPosition();
    }
    public double getRightCP() {
        return rightFlywheel.getCurrentPosition();
    }

    //REQUEST POWER AND TOGGLE
    public void requestPower(double power) {
        requestedPower = power;
    }
    public void setManualToggle(boolean toggle) {
        manualToggle = toggle;
    }
    public boolean getManualToggle() {
        return manualToggle;
    }


    public void shutdown() {
        leftFlywheel.setPower(0);
        rightFlywheel.setPower(0);
    }

    /** Call once at the END of loop(). Applies the last request (0 if none). */
    public void update() {
        leftFlywheel.setPower(requestedPower);
        rightFlywheel.setPower(requestedPower);
        requestedPower = 0;
    }

    public boolean leftHiveTipped() {
        return leftHiveStatus;
    }
    public boolean rightHiveTipped() {
        return rightHiveStatus;
    }
    public void activateLeftHive() {
        leftHiveStatus = true;
        rightHiveStatus = false;
    }
    public void activateRightHive() {
        leftHiveStatus = false;
        rightHiveStatus = true;
    }
}
