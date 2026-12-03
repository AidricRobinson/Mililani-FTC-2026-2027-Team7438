package org.firstinspires.ftc.teamcode.Commands.TeleOp.Manual;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.SpeedPIDController;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TransferSubsystem;

public class ManualScoreCommand {
    private TransferSubsystem transferSubsystem;
    private ShooterSubsystem shooterSubsystem;
    private SpeedPIDController pidController;
    private Gamepad gamepad;

    public ManualScoreCommand (TransferSubsystem transferSubsystem,
                               ShooterSubsystem shooterSubsystem,
                               Gamepad gamepad) {
        this.shooterSubsystem = shooterSubsystem;
        this.transferSubsystem = transferSubsystem;
        this.gamepad = gamepad;

        pidController = Constants.PIDConstants.kShooterPID;
    }

    public void operate(Telemetry telemetry) {
        pidController.createSetPoint(1700);
        pidController.setProcessVariable(shooterSubsystem.getRPM());
        if (gamepad.left_trigger > 0.2) {

            shooterSubsystem.requestPower(pidController.getOutput());
//            shooterSubsystem.requestPower(.2);
        }
        if (gamepad.left_bumper) {
            transferSubsystem.requestBottomHarvester(1);
            transferSubsystem.requestTopHarvester(1);
        }

//        telemetry.addData("SetPoint: ", 1600);
//        telemetry.addData("RPM: ", shooterSubsystem.getRPM());
//        telemetry.addData("Error: ", pidController.getError());
//        telemetry.addData("Output: ", pidController.getOutput());
//        telemetry.update();

    }
    public void shutdown() {
        shooterSubsystem.shutdown();
        transferSubsystem.shutdown();
    }
}
