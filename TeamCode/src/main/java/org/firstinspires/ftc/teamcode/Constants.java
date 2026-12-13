package org.firstinspires.ftc.teamcode;


import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

public class Constants {
    public static class PinpointConstants {

        public static final double kPodXOffset = -3.817; // in inches
        public static final double kPodYOffset = -(2.4-3.798); // in inches
        public static final GoBildaPinpointDriver.EncoderDirection kPodXDirection = GoBildaPinpointDriver.EncoderDirection.FORWARD;
        public static final GoBildaPinpointDriver.EncoderDirection kPodYDirection = GoBildaPinpointDriver.EncoderDirection.REVERSED;

        public static final double kOmniDiameter = 60; // in mm
        public static final double kOmniCircumference = kOmniDiameter * Math.PI;
        public static final double kEncoderCountsPerRevolution = 8192;
        public static final double kEncoderResolution = kEncoderCountsPerRevolution / kOmniCircumference;


        public static final double kRobotWidth = 8; // placeholder, in inches
        public static final double kRobotLength = 9; // placeholder in inches
        public static final double kLimelightToFieldOffsetX = 72;
        public static final double kLimelightToFieldOffsetY = 72;

//        public static final double[] kBLcorner = {0, 0};
//        public static final double[] kBRcorner = {144, 0};
//        public static final double[] kTLcorner = {144, 0};
//        public static final double[] kTRcorner = {144, 144};

        public static final double[] kTopRedHive = {57.924, 84.847984}; // in inches
        public static final double[] kBottomRedHive = {57.924, 56.500017};  // in inches
        public static final double[] kTopBlueHive = {83.424, 84.847984};  // in inches
        public static final double[] kBottomBlueHive = {83.424, 56.500017};  // in inches

        public static final String blueAlliance = "BLUE";
        public static final String redAlliance = "RED";



        public static final double kLimeA = -387.4555905;
        public static final double kLimeB = 396.5906755;
        public static final double kLimeC = 1665.035999;


        public static final double kPoseA = 1;
        public static final double kPoseB = 1;
        public static final double kPoseC = 1;



    }

    public static class PIDConstants {
        public static final PIDController kAlignPID = new PIDController(.05, .05);
        public static final PIDController kMovePID = new PIDController(0, 0);
        public static final SpeedPIDController kShooterPID = new SpeedPIDController(0.0025, 0.0002);
        public static final SpeedPIDController kIntakePID = new SpeedPIDController(0, 0);
        public static final SpeedPIDController kStoragePID = new SpeedPIDController(0, 0);
    }
    public static class EncoderConstants{
        public static final double kCOUNTS_PER_ROTATION = 28;
        public static final double kGEAR_DRIVE_REDUCTION = 20;//idk
        public static final double kWHEEL_DIAMETER = 4.094;
        public static final double kWHEEL_CIRCUMFERENCE = kWHEEL_DIAMETER * Math.PI;
        public static final double kCOUNTS_PER_INCH = (kCOUNTS_PER_ROTATION * kGEAR_DRIVE_REDUCTION) / kWHEEL_CIRCUMFERENCE;
    }
    public static class AprilTagConstants {

    }

    public static class PayloadConstants {
        public static final DcMotorEx.Direction kStorageMotorDirection = DcMotorEx.Direction.REVERSE
                ;
        public static final CRServo.Direction kSpindexerDirection = CRServo.Direction.FORWARD;
//        public static final DcMotorEx.Direction kNectarShooterDirection = DcMotorEx.Direction.FORWARD;
//        public static final DcMotorEx.Direction kPollenShooterDirection = DcMotorEx.Direction.FORWARD;
    public static final DcMotorEx.Direction kLeftFlywheelDirection = DcMotorEx.Direction.FORWARD;
        public static final DcMotorEx.Direction kRightFlywheelDirection = DcMotorEx.Direction.REVERSE;
        public static final DcMotorEx.Direction kIntakeMotorDirection = DcMotorEx.Direction.FORWARD;

        public static final DcMotorEx.ZeroPowerBehavior kLeftFlywheelZeroPowerMode = DcMotorEx.ZeroPowerBehavior.FLOAT;
        public static final double kShooterTicksPerRev = 28;
        public static final DcMotorEx.ZeroPowerBehavior kRightFlywheelZeroPowerMode = DcMotorEx.ZeroPowerBehavior.FLOAT;
        public static final DcMotorEx.ZeroPowerBehavior kStorageZeroPowerMode = DcMotorEx.ZeroPowerBehavior.BRAKE;
        public static final DcMotorEx.ZeroPowerBehavior kIntakeMotorZeroPowerMode = DcMotorEx.ZeroPowerBehavior.BRAKE;
    }
}
