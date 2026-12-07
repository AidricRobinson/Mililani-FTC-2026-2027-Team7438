package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.Position;

public class Localization {
    private LimelightLocalizer limelight;
    private PinpointLocalizer pinpoint;


    private LLResult result;
    private static Pose2D estimatedPose  =
            new Pose2D(DistanceUnit.INCH, 12, 12, AngleUnit.DEGREES, 90);;
    private static Pose3D mt1Pose;
    private static Pose3D mt2Pose;
    private static Pose2D predictedPose;
    private static Pose2D initialPose;
    private PoseEKF ekf;

    public Localization (PinpointLocalizer pinpoint, LimelightLocalizer limelight, OpMode opMode, Pose2D startingPose) {
        this.pinpoint = pinpoint;
        this.limelight = limelight;

        initialPose = startingPose;
        ekf = new PoseEKF(initialPose);
        pinpoint.setPose(initialPose);
    }


    public void operate(double dt) {
        // Pinpoint is updated once per loop by the OpMode

        ekf.setPose(pinpoint.getPose());
        ekf.addProcessNoise(dt);

        limelight.update(pinpoint);
        result = limelight.getLatestResult();

        estimatedPose = pinpoint.getPose();

        if (result != null && result.isValid()) {
            mt1Pose = result.getBotpose();
            mt2Pose = result.getBotpose_MT2();
            if (mt2Pose != null && isPoseSafe(mt2Pose) && limelight.getTagCount() >= 2) {
                Position visionPos = mt2Pose.getPosition().toUnit(DistanceUnit.INCH);
                double visionX = visionPos.x + Constants.PinpointConstants.kLimelightToFieldOffsetX;
                double visionY = visionPos.y + Constants.PinpointConstants.kLimelightToFieldOffsetY;
                double visionHeading = mt2Pose.getOrientation()
                        .getYaw(AngleUnit.DEGREES);

                ekf.update(visionX, visionY, visionHeading);
                estimatedPose = ekf.getPose();
                pinpoint.setPose(ekf.getPose());
            }
        }



    }
    public static double getAngleError(double target, double current) {
        return (((target - current + 180) % 360.0) - 180);

    }

    // PINPOINT METHODS
    public void resetRotation(double degrees) {
        estimatedPose = new Pose2D(DistanceUnit.INCH,
                estimatedPose.getX(DistanceUnit.INCH),
                estimatedPose.getY(DistanceUnit.INCH),
                AngleUnit.DEGREES,
                degrees);
        pinpoint.setHeading(degrees);
    }
    public static Pose2D getRobotPose() {
        return estimatedPose;
    }
    public static double getPoseX() {
        return estimatedPose.getX(DistanceUnit.INCH);
    }
    public static double getPoseY() {
        return estimatedPose.getY(DistanceUnit.INCH);
    }
    public static double getPoseRotation() {
        return estimatedPose.getHeading(AngleUnit.DEGREES);
    }
    public double getRotationRadians() {
        return pinpoint.getHeading();
    }

    public static void setPose2d(double x, double y) {
        estimatedPose = new Pose2D(DistanceUnit.INCH, x, y, AngleUnit.DEGREES, getPoseRotation());
//        pinpoint.setPosX(x);
////        pinpoint.setPosY(y);
    }
    public static void setEstimatedPose(Pose2D pose) {
        estimatedPose = pose;
    }

    public static double getDistance(double currentX, double currentY, double targetX, double targetY) {
        return Math.sqrt(
                Math.pow(Math.abs(targetX - currentX), 2)
                        + Math.pow(Math.abs(targetY - currentY), 2)
        );
    }

    public static double getTargetRotation(double currentX, double currentY, double targetX, double targetY) {
        double changeX = targetX - currentX;
        double changeY = targetY - currentY;
//        double changeX = targetX - pinpoint.getPosX(DistanceUnit.INCH);
//        double changeY = targetY - pinpoint.getPosY(DistanceUnit.INCH);

        return Math.toDegrees(Math.atan2(changeY, changeX));
    }

    // LIMELIGHT METHODS

    public Pose3D getMT1() {
        return result.getBotpose();
    }
    public Pose3D getMT2() {
        return result.getBotpose_MT2();
    }
    public boolean isPoseSafe(Pose3D pose) {
        if (pose == null) {
            return false;
        }

        if (Math.abs(pinpoint.getVelocityX()) > 40 ||
                Math.abs(pinpoint.getVelocityY()) > 40 ||
                Math.abs(pinpoint.getHeadingVelocity()) > 360) {
            return false;
        }

        double roll = pose.getOrientation()
                .getRoll(AngleUnit.DEGREES);

        double pitch = pose.getOrientation()
                .getPitch(AngleUnit.DEGREES);

        double z = pose.getPosition().toUnit(DistanceUnit.INCH).z;

        if (Math.abs(roll) > 15 ||
                Math.abs(pitch) > 15 ||
                Math.abs(z) > 1) {
            return false;
        }

        return true;
    }


    public static Pose2D predictedPose(PinpointLocalizer pinpoint, double dt) {
        double predictedX = pinpoint.getX();
        double predictedY = pinpoint.getY();
        double predictedTheta = pinpoint.getHeading();

        predictedX += pinpoint.getFieldXVelocity() * dt;
        predictedY += pinpoint.getFieldYVelocity() * dt;
        predictedTheta += pinpoint.getHeadingVelocity() * dt;

        return new Pose2D(DistanceUnit.INCH, predictedX, predictedY, AngleUnit.DEGREES, predictedTheta);
    }
    public static double predictedX() {
        return predictedPose.getX(DistanceUnit.INCH);
    }
    public static double predictedY() {
        return predictedPose.getY(DistanceUnit.INCH);
    }
    public static double predictedHeading() {
        return predictedPose.getHeading(AngleUnit.DEGREES);
    }

    public static void update(PinpointLocalizer pinpointLocalizer) {
        estimatedPose = pinpointLocalizer.getPose();
        predictedPose = predictedPose(pinpointLocalizer, .02);
    }

}
