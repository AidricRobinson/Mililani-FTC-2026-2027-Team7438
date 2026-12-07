package org.firstinspires.ftc.teamcode.Commands.TeleOp.Manual;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Localization;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.Subsystems.MecanumDriveSubsystem;

public class ManualJankyAlign {
    private MecanumDriveSubsystem mecanumDriveSubsystem;
    private PinpointLocalizer pinpointLocalizer;
    private Gamepad gamepad;


    private final double kP = .0125;
    private final double kFF = .075;
    private double setPoint;
    private double error = 180;

    public ManualJankyAlign (MecanumDriveSubsystem mecanumDriveSubsystem, PinpointLocalizer pinpointLocalizer, Gamepad gamepad) {
        this.mecanumDriveSubsystem = mecanumDriveSubsystem;
        this.pinpointLocalizer = pinpointLocalizer;
        this.gamepad = gamepad;


    }
    public void operate(String alliance) {
        Localization.update(pinpointLocalizer);
        double rx = 0;
        double output = 0;
        if ((gamepad.left_bumper && alliance.equals(Constants.PinpointConstants.redAlliance))
        || (gamepad.right_bumper && alliance.equals(Constants.PinpointConstants.blueAlliance))) {
            setPoint = -90;
        }
        else if ((gamepad.right_bumper && alliance.equals(Constants.PinpointConstants.redAlliance))
        || (gamepad.left_bumper && alliance.equals(Constants.PinpointConstants.blueAlliance))) {
            setPoint = 90;
        }
        if (gamepad.left_bumper || gamepad.right_bumper) {
//            mecanumDriveSubsystem.shutdown();
            error = Localization.getAngleError(setPoint, Localization.predictedHeading());
            pinpointLocalizer.update();
            rx = kP * error + Math.copySign(kFF, error);

            double denominator = Math.max(Math.abs(mecanumDriveSubsystem.getRotX())
                    + Math.abs(mecanumDriveSubsystem.getRotY()) + Math.abs(rx), 1);
            mecanumDriveSubsystem.requestRightFront((mecanumDriveSubsystem.getRotY() + mecanumDriveSubsystem.getRotX() +rx) / denominator);
            mecanumDriveSubsystem.requestRightBack((mecanumDriveSubsystem.getRotY() - mecanumDriveSubsystem.getRotX() +rx) / denominator);
            mecanumDriveSubsystem.requestLeftFront((mecanumDriveSubsystem.getRotY() - mecanumDriveSubsystem.getRotX() -rx)/ denominator);
            mecanumDriveSubsystem.requestLeftBack((mecanumDriveSubsystem.getRotY() + mecanumDriveSubsystem.getRotX() -rx)/ denominator);
        }


    }
    public void shutdown() {
        mecanumDriveSubsystem.shutdown();
    }
}
