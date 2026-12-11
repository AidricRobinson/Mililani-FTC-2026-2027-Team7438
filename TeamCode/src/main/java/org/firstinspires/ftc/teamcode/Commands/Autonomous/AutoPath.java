package org.firstinspires.ftc.teamcode.Commands.Autonomous;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Localization;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.Subsystems.MecanumDriveSubsystem;

public class AutoPath {
    private MecanumDriveSubsystem mecanumDriveSubsystem;
    private LinearOpMode linearOpMode;
    private PinpointLocalizer pinpointLocalizer;

    private static final double movekp = 0;
    private static final double movekff = 0;

    private static final double turnkp = .01;
    private static final double turnkff = .08;



    public void operate(Pose2D newPose, AutoIntakeCommand autoIntakeCommand, boolean intaking) {
        pinpointLocalizer.update();
        double yError = newPose.getY(DistanceUnit.INCH) - pinpointLocalizer.getY();
        double xError = newPose.getX(DistanceUnit.INCH) - pinpointLocalizer.getX();
        double rError = Localization.getAngleError(newPose.getHeading(AngleUnit.DEGREES), pinpointLocalizer.getHeading());

        double xOutput = 0;
        double yOutput = 0;
        double rOutput = 0;
        while (Math.abs(xError) <= 0.25 && Math.abs(yError) <= 0.25 && Math.abs(rError) <= 0.5) {
            pinpointLocalizer.update();
            yError = newPose.getY(DistanceUnit.INCH) - pinpointLocalizer.getY();
            xError = newPose.getX(DistanceUnit.INCH) - pinpointLocalizer.getX();
            rError = Localization.getAngleError(newPose.getHeading(AngleUnit.DEGREES), pinpointLocalizer.getHeading());

            xOutput = movekp * xError + Math.copySign(movekff, xError);
            yOutput = movekp * yError + Math.copySign(movekff, yError);
            rOutput = turnkp * rError + Math.copySign(turnkff, rError);


            double botHeading = pinpointLocalizer.getHeading();
            double rotX = xOutput * Math.cos(botHeading) - yOutput* Math.sin(botHeading);
            double rotY = xOutput * Math.sin(botHeading) + yOutput * Math.cos(botHeading);
            double denominator = Math.max(Math.abs(yOutput) + Math.abs(xOutput) + Math.abs(rOutput), 1);
            mecanumDriveSubsystem.setLeftFrontPower((rotY + rotX - rOutput) / denominator);
            mecanumDriveSubsystem.setLeftBackPower((rotY - rotX - rOutput) / denominator);
            mecanumDriveSubsystem.setRightFrontPower((rotY - rotX + rOutput) / denominator);
            mecanumDriveSubsystem.setRightBackPower((rotY + rotX + rOutput) / denominator);

            if (intaking) {
                autoIntakeCommand.operate();
            }
        }
        autoIntakeCommand.shutdown();
        mecanumDriveSubsystem.shutdown();
    }
}
