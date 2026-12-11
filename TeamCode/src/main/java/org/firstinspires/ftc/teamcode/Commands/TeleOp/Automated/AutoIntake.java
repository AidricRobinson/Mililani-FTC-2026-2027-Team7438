package org.firstinspires.ftc.teamcode.Commands.TeleOp.Automated;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TransferSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TransferSubsystem;

public class AutoIntake {
    private IntakeSubsystem intakeSubsystem;
    private TransferSubsystem transferSubsystem;
    private Gamepad gamepad;
    public AutoIntake(IntakeSubsystem intakeSubsystem, TransferSubsystem transferSubsystem, Gamepad gamepad) {
        this.intakeSubsystem = intakeSubsystem;
        this.transferSubsystem = transferSubsystem;
        this.gamepad = gamepad;
    }

    public void operate() {
        if (gamepad.left_trigger_pressed) {
            intakeSubsystem.requestPower(0.75);

            transferSubsystem.requestBottomHarvester(1);
            if (transferSubsystem.isBeamBroken()) {
//                transferSubsystem.requestTopHarvester(.05);
            }
            else {
                transferSubsystem.requestTopHarvester(.75);
            }
        }
        else if (gamepad.left_bumper) {
            intakeSubsystem.requestPower(-.5);
        }
        else if (gamepad.a) {
            intakeSubsystem.requestPower(.75);
        }
        else if (gamepad.dpad_down) {
            intakeSubsystem.requestPower(-1);
        }
    }
    public void shutdown() {
        intakeSubsystem.shutdown();
//        storageSubsystem.shutdown();
        transferSubsystem.shutdown();
    }

}
