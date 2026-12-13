package org.firstinspires.ftc.teamcode.Commands.Autonomous;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.Subsystems.TransferSubsystem;

public class AutonomousIntake {
    private IntakeSubsystem intakeSubsystem;
    private TransferSubsystem transferSubsystem;
    private LinearOpMode linearOpMode;
    private ElapsedTime elapsedTime = new ElapsedTime();
    private double power;
    private double durationSeconds;
    private boolean running = false;

    public AutonomousIntake(IntakeSubsystem intakeSubsystem, TransferSubsystem transferSubsystem, LinearOpMode linearOpMode, ElapsedTime elapsedTime) {
        this.intakeSubsystem = intakeSubsystem;
        this.transferSubsystem = transferSubsystem;
        this.elapsedTime = elapsedTime;
        this.linearOpMode = linearOpMode;
    }

    public void operate(double time) {
        double endTime = time + elapsedTime.seconds();
        while(elapsedTime.seconds() <= endTime && linearOpMode.opModeIsActive()) {
            intakeSubsystem.setIntakePower(.7);
            transferSubsystem.setBottomHarvesterPower(1);
            if (!transferSubsystem.isBeamBroken()) {
                transferSubsystem.setTopHarvesterPower(1);
            }
            else {
                transferSubsystem.setTopHarvesterPower(0);
            }
        }

    }
    public void shutdown() {
        running = false;
        intakeSubsystem.shutdown();
        transferSubsystem.shutdown();
    }
}