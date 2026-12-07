package org.firstinspires.ftc.teamcode.Commands.Test;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Localization;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.Subsystems.MecanumDriveSubsystem;

public class TestAutoAlign {
    private MecanumDriveSubsystem mecanumDriveSubsystem;
    private Gamepad gamepad;

    private double targetRotation = 0;
    private double error;


    public TestAutoAlign(MecanumDriveSubsystem mecanumDriveSubsystem, Gamepad gamepad) {
        this.mecanumDriveSubsystem = mecanumDriveSubsystem;
        this.gamepad = gamepad;
//        kP = .005; // CALCULATED REALISTIC MAX KP (MAX ERROR 180)
//        kFF = .05;
    }

    public void operate(String alliance, PinpointLocalizer pinpointLocalizer, double kP, double kFF) {
        Localization.update(pinpointLocalizer);
        double distanceT;
        double distanceB;
        double min;
        double output;


        if (gamepad.left_bumper && alliance.equals(Constants.PinpointConstants.redAlliance)) {
            distanceT = Localization.getDistance(Localization.predictedX(), Localization.predictedY(), Constants.PinpointConstants.kTopRedHive[0], Constants.PinpointConstants.kTopRedHive[1]);
            distanceB = Localization.getDistance(Localization.predictedX(), Localization.predictedY(), Constants.PinpointConstants.kBottomRedHive[0], Constants.PinpointConstants.kBottomRedHive[1]);
            min = Math.min(distanceT, distanceB);
            if (min == distanceT) {
                targetRotation = Localization.getTargetRotation(Localization.predictedX(), Localization.predictedY(),Constants.PinpointConstants.kTopRedHive[0], Constants.PinpointConstants.kTopRedHive[1]);

            }
            if (min == distanceB) {
                targetRotation = Localization.getTargetRotation(Localization.predictedX(), Localization.predictedY(),Constants.PinpointConstants.kBottomRedHive[0], Constants.PinpointConstants.kBottomRedHive[1]);
            }

        }
        if (gamepad.left_bumper && alliance.equals(Constants.PinpointConstants.blueAlliance)) {
            distanceT = Localization.getDistance(Localization.predictedX(), Localization.predictedY(), Constants.PinpointConstants.kTopBlueHive[0], Constants.PinpointConstants.kTopBlueHive[1]);
            distanceB = Localization.getDistance(Localization.predictedX(), Localization.predictedY(), Constants.PinpointConstants.kBottomBlueHive[0], Constants.PinpointConstants.kBottomBlueHive[1]);
            min = Math.min(distanceT, distanceB);
            if (min == distanceT) {
                targetRotation = Localization.getTargetRotation(Localization.predictedX(), Localization.predictedY(),Constants.PinpointConstants.kTopBlueHive[0], Constants.PinpointConstants.kTopBlueHive[1]);
            }
            if (min == distanceB) {
                targetRotation = Localization.getTargetRotation(Localization.predictedX(), Localization.predictedY(),Constants.PinpointConstants.kBottomBlueHive[0], Constants.PinpointConstants.kBottomBlueHive[1]);
            }

        }

//        targetRotation = Localization.getTargetRotation(72, 72, pinpoint);

        error = Localization.getAngleError(targetRotation, Localization.predictedHeading());

        if (gamepad.left_bumper) {
            if (Math.abs(error) > 0.5) {
                error = Localization.getAngleError(targetRotation, Localization.predictedHeading());
                output = kP * error + Math.copySign(kFF, error);
                mecanumDriveSubsystem.requestRightFront(-output);
                mecanumDriveSubsystem.requestRightBack(-output);
                mecanumDriveSubsystem.requestLeftFront(+output);
                mecanumDriveSubsystem.requestLeftBack(+output);
            }
            else {
                mecanumDriveSubsystem.shutdown();
            }

        }
        if (gamepad.leftBumperWasReleased()) {
            mecanumDriveSubsystem.shutdown();
        }

    }

    public void shutdown() {
        mecanumDriveSubsystem.shutdown();
    }



}
