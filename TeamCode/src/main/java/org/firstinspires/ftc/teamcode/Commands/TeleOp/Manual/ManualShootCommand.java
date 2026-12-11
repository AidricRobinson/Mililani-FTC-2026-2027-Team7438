package org.firstinspires.ftc.teamcode.Commands.TeleOp.Manual;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.Constants;
import org.firstinspires.ftc.teamcode.PIDController;
import org.firstinspires.ftc.teamcode.SpeedPIDController;
import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;

public class ManualShootCommand {
    private ShooterSubsystem shooterSubsystem;
    private Gamepad gamepad;
    private SpeedPIDController pidController;
    public ManualShootCommand(ShooterSubsystem shooterSubsystem, Gamepad gamepad) {
        this.shooterSubsystem = shooterSubsystem;
        this.gamepad = gamepad;

        pidController = Constants.PIDConstants.kShooterPID;

    }
    public void operate() {
//        if (gamepad.y) {
//            shooterSubsystem.requestPower(.375);
//        }
        if (gamepad.dpad_up) {
            shooterSubsystem.requestPower(-.01);
        }
        else if (gamepad.right_trigger_pressed) {
            shooterSubsystem.requestPower(-.5);
        }
    }
    public void shutdown() {
        shooterSubsystem.shutdown();
    }
}
