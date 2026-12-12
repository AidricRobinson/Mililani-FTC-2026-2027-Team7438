package org.firstinspires.ftc.teamcode.Subsystems;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.*;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;


public class MecanumDriveSubsystem {
    //Make 4 motors (the four corne`rs)
//    BHI260AP imu;
    private DcMotorEx leftFront;
    private DcMotorEx leftBack;
    private DcMotorEx rightFront;
    private DcMotorEx rightBack;

    private Servo brake;



//    DcMotorEx xThroughbore;
//    DcMotorEx yThroughbore;
    double heading;

    private double lfRequestedPower = 0;
    private double lbRequestedPower = 0;
    private double rfRequestedPower = 0;
    private double rbRequestedPower = 0;

    private double rotX;
    private double rotY;





    private boolean slowModeOn;
   public MecanumDriveSubsystem(HardwareMap hardwareMap, OpMode opMode){

//       brake = hardwareMap.get(Servo.class, "brake");



       leftFront = hardwareMap.get(DcMotorEx.class, "leftFront");
       leftBack = hardwareMap.get(DcMotorEx.class, "leftBack");
       rightFront = hardwareMap.get(DcMotorEx.class, "rightFront");
       rightBack = hardwareMap.get(DcMotorEx.class, "rightBack");





//       xThroughbore = hardwareMap.get(DcMotorEx.class, "xThroughbore");
//       yThroughbore = hardwareMap.get(DcMotorEx.class, "yThroughbore");



       leftFront.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
       leftBack.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
       rightFront.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);
       rightBack.setMode(DcMotorEx.RunMode.RUN_WITHOUT_ENCODER);

       leftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
       leftBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
       rightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
       rightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

       leftFront.setDirection(DcMotorEx.Direction.FORWARD);
       leftBack.setDirection(DcMotorEx.Direction.REVERSE);
       rightFront.setDirection(DcMotorEx.Direction.REVERSE);
       rightBack.setDirection(DcMotorEx.Direction.FORWARD);


   }
   public void operate(Gamepad gamepad, Telemetry telemetry, String alliance, PinpointLocalizer pinpointLocalizer) {

//        telemetry.addData("Pose X: ", pinpointLocalizer.getX());
//        telemetry.addData("Pose Y: ", pinpointLocalizer.getY());
//        telemetry.addData("Rotation: ", pinpointLocalizer.getHeading());

       telemetry.update();
       heading = pinpointLocalizer.getHeadingRadians();
       if (alliance.equals(Constants.PinpointConstants.blueAlliance)) {
           heading = Math.toDegrees(heading);
           heading += 180;
           if (heading >= 180) {
               heading -= 360;
           }
           heading = Math.toRadians(heading);
       }


       double y = gamepad.left_stick_y;
       double x = gamepad.left_stick_x;
       double rx = gamepad.right_stick_x;


       double botHeading = heading;
       rotX = x * Math.cos(botHeading) - y * Math.sin(botHeading);
       rotY = x * Math.sin(botHeading) + y * Math.cos(botHeading);
       double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);




//         slowmode - disabled for showcasing

//        if (gamepad.right_trigger > 0.2) {
//
//            leftFront.setPower((rotY + rotX - rx) / denominator * 0.5);
//            leftBack.setPower((rotY - rotX - rx) / denominator * 0.5);
//            rightFront.setPower((rotY - rotX + rx) / denominator * 0.5);
//            rightBack.setPower((rotY + rotX + rx)/ denominator * 0.5);
//        }

       //Field oriented version
       double lf = (rotY + rotX - rx) / denominator;
       double lb = (rotY - rotX - rx) / denominator;
       double rf = (rotY + rotX + rx) / denominator;
       double rb = (rotY - rotX + rx) / denominator;
       if (gamepad.right_trigger_pressed) {
           requestLeftFront(lf * 0.4);
           requestLeftBack(lb * 0.4);
           requestRightFront(rf * 0.4);
           requestRightBack(rb * 0.4);
       }
       else if (gamepad.left_trigger_pressed || gamepad.left_bumper) {
           requestLeftFront(lf * 0.85);
           requestLeftBack(lb * 0.85);
           requestRightFront(rf * 0.85);
           requestRightBack(rb * 0.85);
       }
       else {
           requestLeftFront(lf);
           requestLeftBack(lb);
           requestRightFront(rf);
           requestRightBack(rb);
       }
       if (gamepad.dpad_right) {
           if (alliance.equals(Constants.PinpointConstants.redAlliance)) {
               pinpointLocalizer.setHeading(0);
           }
           else {
               pinpointLocalizer.setHeading(179.99);
           }
       }

       //Robot oriented - retired and is no longer needed

//            leftFront.setPower((y + x - rx) / denominator);
//            leftBack.setPower((y - x - rx) / denominator);
//            rightFront.setPower((y - x + rx) / denominator);
//            rightBack.setPower((y + x + rx)/ denominator);


   }
   public double getRotX() {
       return rotX;
   }
   public double getRotY() {
       return rotY;
   }

   public void setBrakePosition(int position) {
       brake.setPosition(position);
   }



    public void setLeftBackPower(double power){
       leftBack.setPower(power);
    }
    public void setRightBackPower(double power){
       rightBack.setPower(power);
    }
    public void setLeftFrontPower(double power){
        leftFront.setPower(power);
    }
    public void setRightFrontPower(double power){
        rightFront.setPower(power);
    }

    public void requestLeftFront(double power) {
       lfRequestedPower = power;
    }
    public void requestLeftBack(double power) {
       lbRequestedPower = power;
    }
    public void requestRightFront(double power) {
       rfRequestedPower = power;
    }
    public void requestRightBack(double power) {
       rbRequestedPower = power;
    }
    public void update() {
       setLeftFrontPower(lfRequestedPower);
       setLeftBackPower(lbRequestedPower);
       setRightFrontPower(rfRequestedPower);
       setRightBackPower(rbRequestedPower);

       lfRequestedPower = 0;
       lbRequestedPower = 0;
       rfRequestedPower = 0;
       rbRequestedPower = 0;
    }

    public double[] encoderReading () {
        double[] encoderReading = new double[4];
        encoderReading[0] = leftFront.getCurrentPosition();
        encoderReading[1] = leftBack.getCurrentPosition();
        encoderReading[2] = rightFront.getCurrentPosition();
        encoderReading[3] = rightBack.getCurrentPosition();

        return encoderReading;
    }



    public void shutdown() {
       leftFront.setPower(0);
       leftBack.setPower(0);
       rightFront.setPower(0);
       rightBack.setPower(0);
    }


    private double brakeRequest = 0;
    private boolean hasBrakeRequest = false;

    public void requestBrake(double position) {
        brakeRequest = position;
        hasBrakeRequest = true;
    }

    /** Call once at the END of loop(). Safe if the brake servo isn't installed. */
    public void updateBrake() {
        if (brake != null && hasBrakeRequest) {
            brake.setPosition(brakeRequest);
        }
        hasBrakeRequest = false;
    }
}
