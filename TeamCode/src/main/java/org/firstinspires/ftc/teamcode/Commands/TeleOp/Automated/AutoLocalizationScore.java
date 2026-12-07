package org.firstinspires.ftc.teamcode.Commands.TeleOp.Automated;


import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.Localization;
import org.firstinspires.ftc.teamcode.PIDController;
import org.firstinspires.ftc.teamcode.PinpointLocalizer;
import org.firstinspires.ftc.teamcode.SpeedPIDController;
import org.firstinspires.ftc.teamcode.Subsystems.MecanumDriveSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TransferSubsystem;

public class AutoLocalizationScore {
    private ShooterSubsystem shooterSubsystem;
    private MecanumDriveSubsystem mecanumDriveSubsystem;
    private TransferSubsystem transferSubsystem;
    private PinpointLocalizer pinpointLocalizer;
    private double error;
    private double kFF;
    private double kP;
    private double output;
    private double targetRotation;
    private SpeedPIDController pidController = Constants.PIDConstants.kShooterPID;
    private double x;
    private double distanceT;
    private double distanceB;
    private double min;
    public AutoLocalizationScore(ShooterSubsystem shooterSubsystem, PinpointLocalizer pinpointLocalizer, MecanumDriveSubsystem mecanumDriveSubsystem, TransferSubsystem transferSubsystem) {
        this.shooterSubsystem = shooterSubsystem;
        this.pinpointLocalizer = pinpointLocalizer;
        this.mecanumDriveSubsystem = mecanumDriveSubsystem;
        this.transferSubsystem = transferSubsystem;


        kP = 0.005;
        kFF = 0.05;
        x = 0;
        targetRotation = 0;
    }
    public void operate(String alliance, double dt) {
        if (alliance.equals("RED")) {
            distanceT = Localization.getDistance(Localization.predictedX(), Localization.predictedY(), Constants.PinpointConstants.kTopRedHive[0], Constants.PinpointConstants.kTopRedHive[1]);
            distanceB = Localization.getDistance(Localization.predictedX(), Localization.predictedY(), Constants.PinpointConstants.kBottomRedHive[0], Constants.PinpointConstants.kBottomRedHive[1]);
            min = Math.min(distanceT, distanceB);
            x = min;
            if (min == distanceT) {
                targetRotation = Localization.getTargetRotation(Localization.predictedX(), Localization.predictedY(),Constants.PinpointConstants.kTopRedHive[0], Constants.PinpointConstants.kTopRedHive[1]);
            }
            if (min == distanceB) {
                targetRotation = Localization.getTargetRotation(Localization.predictedX(), Localization.predictedY(),Constants.PinpointConstants.kBottomRedHive[0], Constants.PinpointConstants.kBottomRedHive[1]);
            }

        }
        if (alliance.equals("BLUE")) {
            distanceT = Localization.getDistance(Localization.predictedX(), Localization.predictedY(), Constants.PinpointConstants.kTopBlueHive[0], Constants.PinpointConstants.kTopBlueHive[1]);
            distanceB = Localization.getDistance(Localization.predictedX(), Localization.predictedY(), Constants.PinpointConstants.kBottomBlueHive[0], Constants.PinpointConstants.kBottomBlueHive[1]);
            min = Math.min(distanceT, distanceB);
            x = min;
            if (min == distanceT) {
                targetRotation = Localization.getTargetRotation(Localization.predictedX(), Localization.predictedY(),Constants.PinpointConstants.kTopBlueHive[0], Constants.PinpointConstants.kTopBlueHive[1]);
            }
            if (min == distanceB) {
                targetRotation = Localization.getTargetRotation(Localization.predictedX(), Localization.predictedY(),Constants.PinpointConstants.kBottomBlueHive[0], Constants.PinpointConstants.kBottomBlueHive[1]);
            }

        }
        pidController.createSetPoint(Constants.PinpointConstants.kPoseA * Math.pow(x, 2)
        + Constants.PinpointConstants.kPoseB * x
        + Constants.PinpointConstants.kPoseC);
        pidController.setProcessVariable(shooterSubsystem.getRPM());
        shooterSubsystem.requestPower(pidController.getOutput());



        double error = Localization.getAngleError(targetRotation, Localization.predictedHeading());
        if (Math.abs(error) >= 0.5) {
            error = Localization.getAngleError(targetRotation, Localization.predictedHeading());
            output = kP * error + Math.copySign(kFF, error);
            mecanumDriveSubsystem.requestRightFront(output);
            mecanumDriveSubsystem.requestRightBack(output);
            mecanumDriveSubsystem.requestLeftFront(-output);
            mecanumDriveSubsystem.requestLeftBack(-output);

            mecanumDriveSubsystem.setBrakePosition(0);
        } else {
            if(Math.abs(pidController.getError()) <= 100) {
                mecanumDriveSubsystem.shutdown();
                mecanumDriveSubsystem.setBrakePosition(1);
                transferSubsystem.requestTopHarvester(1);
                transferSubsystem.requestBottomHarvester(1);
            }
        }
    }
    public void shutdown() {
        shooterSubsystem.shutdown();
        transferSubsystem.shutdown();
        mecanumDriveSubsystem.shutdown();
    }
}
