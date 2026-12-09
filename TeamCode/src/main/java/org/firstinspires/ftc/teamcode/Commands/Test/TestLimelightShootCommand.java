package org.firstinspires.ftc.teamcode.Commands.Test;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.Gamepad;


import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.PIDController;
import org.firstinspires.ftc.teamcode.SpeedPIDController;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TransferSubsystem;

public class TestLimelightShootCommand {
    private ShooterSubsystem shooterSubsystem;
    private TransferSubsystem transferSubsystem;
    private Limelight3A limelight;
    private Gamepad gamepad;
    private LLResult result;
    private SpeedPIDController pidController;
    double x;
    double ta;

    public TestLimelightShootCommand(ShooterSubsystem shooterSubsystem,
                                     TransferSubsystem transferSubsystem,
                                     Limelight3A limelight,
                                     Gamepad gamepad) {
        this.shooterSubsystem = shooterSubsystem;
        this.transferSubsystem = transferSubsystem;
        this.limelight = limelight;
        this.gamepad = gamepad;

        pidController = Constants.PIDConstants.kShooterPID;
        x = 0;
        ta = 0;
    }
    public void operate(Telemetry telemetry) {
       result = limelight.getLatestResult();

       if (result != null) {
           if (result.isValid()) {
               ta = result.getTa();
           }
       }
        double rpm = Constants.PinpointConstants.kLimeA*Math.pow(ta, 2)
                + Constants.PinpointConstants.kLimeB * ta
                + Constants.PinpointConstants.kLimeC;

        pidController.createSetPoint(rpm);
        pidController.setProcessVariable(shooterSubsystem.getRPM());
        if (gamepad.left_trigger_pressed) {

            shooterSubsystem.requestPower(pidController.getOutput());
        }
        if (gamepad.left_bumper) {
            transferSubsystem.requestBottomHarvester(1);
            transferSubsystem.requestTopHarvester(1);
        }
        if (gamepad.y) {
            rpm += 20;
        }
        if (gamepad.a) {
            rpm -= 10;
        }
        telemetry.addData("rpm: ", rpm);
        telemetry.addData("ta: ", ta);
        telemetry.update();
    }


}
