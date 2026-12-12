package org.firstinspires.ftc.teamcode.Commands.Autonomous;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.robotcore.external.Telemetry;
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

    private static final double movekp = .025; // .025
    private static final double movekff = 0.175; // .

    private static final double strafekp = 0.04; // ?
    private static final double strafekff = 0.225; // .25

    private static final double turnkp = 0.01; // .01
    private static final double turnkff = 0.08; // .08

    public AutoPath(MecanumDriveSubsystem mecanumDriveSubsystem, PinpointLocalizer pinpointLocalizer, LinearOpMode linearOpMode) {
        this.mecanumDriveSubsystem = mecanumDriveSubsystem;
        this.pinpointLocalizer = pinpointLocalizer;
        this.linearOpMode = linearOpMode;
    }



    public void operate(Pose2D newPose, AutoIntakeCommand autoIntakeCommand, boolean intaking, Telemetry telemetry) {
        pinpointLocalizer.update();
        double yError = newPose.getY(DistanceUnit.INCH) - pinpointLocalizer.getY();
        double xError = newPose.getX(DistanceUnit.INCH) - pinpointLocalizer.getX();
        double rError = Localization.getAngleError(newPose.getHeading(AngleUnit.DEGREES), pinpointLocalizer.getHeading());

        double xOutput = 0;
        double yOutput = 0;
        double rOutput = 0;
        while ((Math.abs(xError) >= 0.5 || Math.abs(yError) >= 0.5 || Math.abs(rError) >= 1) && linearOpMode.opModeIsActive()) {
            pinpointLocalizer.update();
            yError = newPose.getY(DistanceUnit.INCH) - pinpointLocalizer.getY();
            xError = newPose.getX(DistanceUnit.INCH) - pinpointLocalizer.getX();
            rError = Localization.getAngleError(newPose.getHeading(AngleUnit.DEGREES), pinpointLocalizer.getHeading());

            telemetry.addData("Y Error: ", yError);
            telemetry.addData("X Error: ", xError);
            telemetry.addData("Heading Error: ", rError);

            if (Math.abs(xError) >= 0.5) {
                xOutput = strafekp * xError + Math.copySign(strafekff, xError);
            }
            else {
                xOutput = 0;
            }
            if (Math.abs(yError) >= 0.5) {
                yOutput = movekp * yError + Math.copySign(movekff, yError);
                yOutput = -yOutput;
            }
            else {
                yOutput = 0;
            }
            if (Math.abs(rError) >= 1) {
                rOutput = turnkp * rError + Math.copySign(turnkff, rError);
            }
            else {
                rOutput = 0;
            }

            telemetry.addData("X output: ", xOutput);
            telemetry.addData("Y output: ", yOutput);
            telemetry.addData("R output: ", rOutput);





            double botHeading = pinpointLocalizer.getHeading();
            double rotX = xOutput * Math.cos(Math.toRadians(botHeading)) - yOutput * Math.sin(Math.toRadians(botHeading));
            double rotY = xOutput * Math.sin(Math.toRadians(botHeading)) + yOutput * Math.cos(Math.toRadians(botHeading));
            double denominator = Math.max(Math.abs(yOutput) + Math.abs(xOutput) + Math.abs(rOutput), 1);

            double lf = rotY + rotX + rOutput;
            double lb = rotY - rotX + rOutput;
            double rf = rotY + rotX - rOutput;
            double rb = rotY - rotX - rOutput;
            mecanumDriveSubsystem.setLeftFrontPower(lf/ denominator);
            mecanumDriveSubsystem.setLeftBackPower(lb / denominator);
            mecanumDriveSubsystem.setRightFrontPower(rf / denominator);
            mecanumDriveSubsystem.setRightBackPower(rb / denominator);

            if (intaking) {
                autoIntakeCommand.operate();
            }

            telemetry.addData("LF: ", lf);
            telemetry.addData("LB: ", lb);
            telemetry.addData("RF: ", rf);
            telemetry.addData("RB: ", rb);
            telemetry.update();
        }
        autoIntakeCommand.shutdown();
        mecanumDriveSubsystem.shutdown();
    }
}
