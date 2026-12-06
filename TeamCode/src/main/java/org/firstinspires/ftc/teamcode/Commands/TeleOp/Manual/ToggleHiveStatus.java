package org.firstinspires.ftc.teamcode.Commands.TeleOp.Manual;

import com.qualcomm.robotcore.hardware.Gamepad;

import org.firstinspires.ftc.teamcode.Subsystems.ShooterSubsystem;

public class ToggleHiveStatus {
    private ShooterSubsystem shooterSubsystem;
    private Gamepad gamepad;
    public ToggleHiveStatus (ShooterSubsystem shooterSubsystem, Gamepad gamepad) {
        this.shooterSubsystem = shooterSubsystem;
        this.gamepad = gamepad;
    }

    public void operate() {
        if (gamepad.x) {
            shooterSubsystem.activateLeftHive();
        }
        else if (gamepad.b){
            shooterSubsystem.activateRightHive();
        }
    }
}
