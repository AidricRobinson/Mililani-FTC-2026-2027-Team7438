package org.firstinspires.ftc.teamcode.Commands.Autonomous;

import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TransferSubsystem;

public class AutoIntakeCommand {
    private final IntakeSubsystem intakeSubsystem;
    private final TransferSubsystem transferSubsystem;
    private final ElapsedTime timer = new ElapsedTime();
    private double power;
    private double durationSeconds;
    private boolean running = false;

    public AutoIntakeCommand(IntakeSubsystem intakeSubsystem, TransferSubsystem transferSubsystem) {
        this.intakeSubsystem = intakeSubsystem;
        this.transferSubsystem = transferSubsystem;
    }

    public void operate() {
        intakeSubsystem.setIntakePower(.7);
        transferSubsystem.setBottomHarvesterPower(1);
        if (!transferSubsystem.isBeamBroken()) {
            transferSubsystem.setTopHarvesterPower(1);
        }
        else {
            transferSubsystem.setTopHarvesterPower(0);
        }
    }
    public void shutdown() {
        running = false;
        intakeSubsystem.shutdown();
        transferSubsystem.shutdown();
    }
}