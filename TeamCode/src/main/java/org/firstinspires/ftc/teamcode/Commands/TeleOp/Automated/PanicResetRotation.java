package org.firstinspires.ftc.teamcode.Commands.TeleOp.Automated;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Localization;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;

public class PanicResetRotation {
    private Gamepad gamepad;
    private double xOffset;
    private double yOffset;
    private double angle = 0;

    public PanicResetRotation(Gamepad gamepad) {
        this.gamepad = gamepad;
    }
    public void operate(Localization localization, PinpointLocalizer pinpointLocalizer, String alliance) {
        xOffset = 0;
        yOffset = 0;

        if (gamepad.dpad_left || gamepad.dpad_right) {
            angle = 90 * (Math.round(pinpointLocalizer.getHeading() / 90));
            if (Math.abs(angle) == 0 || Math.abs(angle) == 90) {
                xOffset = Constants.PinpointConstants.kRobotLength;
                yOffset = Constants.PinpointConstants.kRobotWidth;
            }
            else if (Math.abs(angle) == 90) {
                xOffset = Constants.PinpointConstants.kRobotWidth;
                yOffset = Constants.PinpointConstants.kRobotLength;
            }
        }
        if (gamepad.dpad_left) {
            if (alliance.equals(Constants.PinpointConstants.redAlliance)) {
                pinpointLocalizer.setPose(new Pose2D(DistanceUnit.INCH, 0 + xOffset, 144 - yOffset, AngleUnit.DEGREES, angle));
            }
            else {
                pinpointLocalizer.setPose(new Pose2D(DistanceUnit.INCH, 144 - xOffset, 0 + yOffset, AngleUnit.DEGREES, angle));
            }
            localization.update(pinpointLocalizer);
        }
        else if (gamepad.dpad_right) {
            if (alliance.equals(Constants.PinpointConstants.redAlliance)) {
                pinpointLocalizer.setPose(new Pose2D(DistanceUnit.INCH, 0 + xOffset, 0 + yOffset, AngleUnit.DEGREES, angle));
            }
            else {
                pinpointLocalizer.setPose(new Pose2D(DistanceUnit.INCH, 144 - xOffset, 144 - yOffset, AngleUnit.DEGREES, angle));
            }
            localization.update(pinpointLocalizer);
        }
    }
}
