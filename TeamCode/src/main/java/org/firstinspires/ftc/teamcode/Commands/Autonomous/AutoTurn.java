package org.firstinspires.ftc.teamcode.Commands.Autonomous;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Localization;
import org.firstinspires.ftc.teamcode.PIDController;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.Subsystems.MecanumDriveSubsystem;

public class AutoTurn {
    private MecanumDriveSubsystem mecanumDriveSubsystem;
    private PinpointLocalizer pinpointLocalizer;
    private LinearOpMode linearOpMode;
    private final double kP = .01;
    private final double kFF = .1;
    private double error = 180;
    public AutoTurn(MecanumDriveSubsystem mecanumDriveSubsystem, PinpointLocalizer pinpointLocalizer, LinearOpMode linearOpMode) {
        this.mecanumDriveSubsystem = mecanumDriveSubsystem;
        this.linearOpMode = linearOpMode;
        this.pinpointLocalizer = pinpointLocalizer;
    }
    public void operate(double targetRotation) {
        pinpointLocalizer.update();
        error = Localization.getAngleError(targetRotation, pinpointLocalizer.getHeading());
        double x = pinpointLocalizer.getX();
        double y = pinpointLocalizer.getY();
        while (linearOpMode.opModeIsActive()) {
            double output = 0;
            pinpointLocalizer.update();
            error = Localization.getAngleError(targetRotation, pinpointLocalizer.getHeading());
            output = kP * error + Math.copySign(kFF, error);

            mecanumDriveSubsystem.setRightFrontPower(-output);
            mecanumDriveSubsystem.setRightBackPower(-output);
            mecanumDriveSubsystem.setLeftFrontPower(+output);
            mecanumDriveSubsystem.setLeftBackPower(+output);

            if (Math.abs(error) <= 0.5) {
                break;
            }
        }
        mecanumDriveSubsystem.shutdown();
        pinpointLocalizer.setPosX(x);
        pinpointLocalizer.setPosY(y);
    }
    public void shutdown() {
        mecanumDriveSubsystem.shutdown();
    }
}
