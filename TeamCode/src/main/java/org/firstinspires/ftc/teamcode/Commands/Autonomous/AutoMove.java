package org.firstinspires.ftc.teamcode.Commands.Autonomous;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.PIDController;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.Subsystems.MecanumDriveSubsystem;

public class AutoMove {
    private MecanumDriveSubsystem mecanumDriveSubsystem;
    private LinearOpMode linearOpMode;
    private PinpointLocalizer pinpointLocalizer;

    private static final double kP = 0.01;
    private static final double kFF = 0.15;

    public AutoMove(MecanumDriveSubsystem mecanumDriveSubsystem, LinearOpMode linearOpMode, PinpointLocalizer pinpointLocalizer) {
        this.mecanumDriveSubsystem = mecanumDriveSubsystem;
        this.linearOpMode = linearOpMode;
        this.pinpointLocalizer = pinpointLocalizer;
    }

    public void operate(Pose2D newPose, AutoIntakeCommand autoIntakeCommand, boolean intaking) {
        pinpointLocalizer.update();
        double yError = newPose.getY(DistanceUnit.INCH) - pinpointLocalizer.getY();
        double xError = newPose.getX(DistanceUnit.INCH) - pinpointLocalizer.getX();

        double xOutput = 0;
        double yOutput = 0;

        while (Math.abs(xError) <= 0.25 && Math.abs(yError) <= 0.25) {
            pinpointLocalizer.update();
            yError = newPose.getY(DistanceUnit.INCH) - pinpointLocalizer.getY();
            xError = newPose.getX(DistanceUnit.INCH) - pinpointLocalizer.getX();

            xOutput = kP * xError + Math.copySign(kFF, xError);
            yOutput = kP * yError + Math.copySign(kFF, yError);


            double botHeading = pinpointLocalizer.getHeading();
            double rotX = xOutput * Math.cos(botHeading) - yOutput* Math.sin(botHeading);
            double rotY = xOutput * Math.sin(botHeading) + yOutput * Math.cos(botHeading);
            double denominator = Math.max(Math.abs(yOutput) + Math.abs(xOutput), 1);
            mecanumDriveSubsystem.setLeftFrontPower((rotY + rotX) / denominator);
            mecanumDriveSubsystem.setLeftBackPower((rotY - rotX) / denominator);
            mecanumDriveSubsystem.setRightFrontPower((rotY - rotX) / denominator);
            mecanumDriveSubsystem.setRightBackPower((rotY + rotX) / denominator);

            if (intaking) {
                autoIntakeCommand.operate();
            }
        }
        autoIntakeCommand.shutdown();
        mecanumDriveSubsystem.shutdown();
    }




}
